package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getCodingType()
// @Override
//     public TypeName getCodingType() {
//         return this.locatorSupplier.get().getCodingType();
//     }
public class LocatorSelector_getCodingType_10_SBTest {

    @Test
    public void testGetCodingType() throws Exception {
        // given: the context provider (supplier) that LocatorSelector expects in its constructor.
        // Its concrete type is taken from the constructor itself, so the test does not depend on
        // the exact package/name of that interface (the previous version used a plain
        // Supplier<IElementDefinitionAccessor>, which neither fits the constructor nor offers
        // getCodingType()).
        Constructor<?> constructor = findSuitableConstructor();
        assertNotNull("LocatorSelector must provide a constructor taking a context provider",
                constructor);
        constructor.setAccessible(true);

        Class<?> providerType = constructor.getParameterTypes()[0];
        Object provider = Mockito.mock(providerType, Mockito.RETURNS_DEEP_STUBS);

        LocatorSelector selector = (LocatorSelector) constructor.newInstance(provider);

        // when: the coding type is requested from the selector
        Object actual = selector.getCodingType();

        // then: the selector asks the provider for the accessor and forwards the call
        assertTrue("LocatorSelector#getCodingType() must ask the context provider for the accessor",
                wasCalled(provider, "get"));

        Object supplied = providerType.getMethod("get").invoke(provider);
        assertNotNull("the context provider must hand out an accessor", supplied);

        assertTrue("LocatorSelector#getCodingType() must ask the supplied accessor for its coding type",
                wasCalled(supplied, "getCodingType"));

        Method getCodingType = supplied.getClass().getMethod("getCodingType");
        getCodingType.setAccessible(true);
        Object expected = getCodingType.invoke(supplied);

        // the selector must return exactly what the supplied accessor delivers
        assertEquals("LocatorSelector#getCodingType() must return the coding type of the supplied accessor",
                expected, actual);
    }

    private static boolean wasCalled(Object mock, String methodName) {
        for (Invocation invocation : Mockito.mockingDetails(mock).getInvocations()) {
            if (invocation.getMethod().getName().equals(methodName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Picks the constructor whose single parameter is a provider offering a {@code get()} method
     * returning something that knows {@code getCodingType()}.
     */
    private static Constructor<?> findSuitableConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : LocatorSelector.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 1 && isProvider(parameterTypes[0])) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        return fallback;
    }

    private static boolean isProvider(Class<?> type) {
        try {
            Method get = type.getMethod("get");
            get.getReturnType().getMethod("getCodingType");
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
