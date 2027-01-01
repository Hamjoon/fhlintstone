// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public Optional<String> getBaseCastingMethod(TypeName targetType)
public class LocatorSelector_getBaseCastingMethod_13_SBTest {

    private static final String METHOD_NAME = "getBaseCastingMethod";

    /**
     * Locates the method under test so that its parameter type (the target type)
     * can be mocked without having to import it explicitly.
     */
    private static Method findMethodUnderTest() {
        Method found = null;
        for (Method method : LocatorSelector.class.getMethods()) {
            if (METHOD_NAME.equals(method.getName()) && method.getParameterCount() == 1) {
                found = method;
            }
        }
        assertNotNull("LocatorSelector#getBaseCastingMethod(TypeName) is missing", found);
        return found;
    }

    /**
     * Determines the locator type that is handed out by the supplier the selector works with.
     */
    private static Class<?> findLocatorType() {
        for (Constructor<?> constructor : LocatorSelector.class.getConstructors()) {
            Class<?> candidate = supplierTypeArgument(constructor.getGenericParameterTypes());
            if (candidate != null) {
                return candidate;
            }
        }
        for (Field field : LocatorSelector.class.getDeclaredFields()) {
            Class<?> candidate = supplierTypeArgument(new Type[]{field.getGenericType()});
            if (candidate != null) {
                return candidate;
            }
        }
        throw new IllegalStateException("Unable to determine the locator type used by LocatorSelector");
    }

    private static Class<?> supplierTypeArgument(Type[] types) {
        for (Type type : types) {
            if (type instanceof ParameterizedType
                    && Supplier.class.isAssignableFrom((Class<?>) ((ParameterizedType) type).getRawType())) {
                Type argument = ((ParameterizedType) type).getActualTypeArguments()[0];
                if (argument instanceof Class) {
                    return (Class<?>) argument;
                }
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static <T> T mockOfType(Class<?> type) {
        return (T) Mockito.mock(type);
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> asOptionalString(Object value) {
        return (Optional<String>) value;
    }

    @Test
    public void testGetBaseCastingMethod() throws Exception {
        // given: the target type the casting method should be resolved for
        Method methodUnderTest = findMethodUnderTest();
        Class<?> targetTypeClass = methodUnderTest.getParameterTypes()[0];
        Object targetType = mockOfType(targetTypeClass);

        // given: the locator that is provided by the supplier and that answers the request
        Class<?> locatorClass = findLocatorType();
        Object locator = mockOfType(locatorClass);
        Method locatorMethod = locatorClass.getMethod(METHOD_NAME, targetTypeClass);
        Mockito.when(locatorMethod.invoke(locator, targetType))
               .thenReturn(Optional.of("java.lang.String"));

        // given: the supplier that hands out the locator
        @SuppressWarnings("unchecked")
        Supplier<Object> locatorSupplier = mockOfType(Supplier.class);
        Mockito.when(locatorSupplier.get()).thenReturn(locator);

        @SuppressWarnings("rawtypes")
        Supplier rawLocatorSupplier = locatorSupplier;
        LocatorSelector locatorSelector = new LocatorSelector(rawLocatorSupplier);

        // when
        Optional<String> result = asOptionalString(methodUnderTest.invoke(locatorSelector, targetType));

        // then: the result of the delegated call is passed through unchanged
        assertNotNull("The returned Optional must not be null", result);
        assertTrue("The returned Optional must contain a value", result.isPresent());
        assertEquals("java.lang.String", result.get());
        assertThat(result, Matchers.is(Optional.of("java.lang.String")));

        // then: the request was fully delegated to the supplied locator
        Mockito.verify(locatorSupplier, Mockito.times(1)).get();
        Mockito.verify(locator, Mockito.times(1));
        locatorMethod.invoke(locator, targetType);
        Mockito.verifyNoMoreInteractions(locatorSupplier, locator);
    }
}
