// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import org.junit.Test;
import org.mockito.invocation.Invocation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.RETURNS_DEFAULTS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public Optional<TypeName> determineType(URI resourceURI)
// @Override
//     public Optional<TypeName> determineType(URI resourceURI) {
//         return this.locatorSupplier.get().determineType(resourceURI);
//     }
public class LocatorSelector_determineType_1_SBTest {

    @Test
    public void testDetermineType() throws Exception {
        final URI resourceURI = URI.create("Patient/4711");

        // The locator that is handed out by the supplier the selector delegates to.
        Field locatorSupplierField = findField(LocatorSelector.class, "locatorSupplier");
        Class<?> locatorType = firstTypeArgument(locatorSupplierField.getGenericType());

        // The answer of the stubbed locator - it is switched further down.
        final Object[] locatorAnswer = new Object[]{Optional.empty()};

        Object locator = mock(locatorType, invocation -> {
            Method method = invocation.getMethod();
            if (Optional.class.equals(method.getReturnType())) {
                return locatorAnswer[0];
            }
            return RETURNS_DEFAULTS.answer(invocation);
        });

        // A supplier that always hands out the locator above.
        Object locatorSupplier = Proxy.newProxyInstance(
                LocatorSelector_determineType_1_SBTest.class.getClassLoader(),
                new Class<?>[]{locatorSupplierField.getType()},
                (proxy, method, arguments) -> locator);

        LocatorSelector selector = newSelector(locatorSupplierField.getType(), locatorSupplier);

        // 1) An empty result is passed through unchanged.
        Optional<?> result = selector.determineType(resourceURI);
        assertNotNull("determineType must not return null", result);
        assertFalse("an empty Optional must be passed through", result.isPresent());

        // 2) A present result is passed through unchanged, too.
        Object typeName = sampleTypeName();
        locatorAnswer[0] = Optional.of(typeName);

        Optional<?> presentResult = selector.determineType(resourceURI);
        assertNotNull("determineType must not return null", presentResult);
        assertTrue("a present Optional must be passed through", presentResult.isPresent());
        assertSame("the Optional of the locator must be returned as it is", typeName, presentResult.get());

        // 3) The locator has been asked exactly twice - always for the given URI.
        int queries = 0;
        for (Invocation invocation : mockingDetails(locator).getInvocations()) {
            if ("determineType".equals(invocation.getMethod().getName())) {
                queries++;
                Object[] arguments = invocation.getArguments();
                assertEquals("the resource URI must be handed to the locator", 1, arguments.length);
                assertEquals(resourceURI, arguments[0]);
            }
        }
        assertEquals("the locator must be asked exactly twice", 2, queries);
    }

    /** Builds the object under test with the given (stubbed) locator supplier. */
    private static LocatorSelector newSelector(Class<?> supplierType, Object supplier) throws Exception {
        for (Constructor<?> constructor : LocatorSelector.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isInstance(supplier)) {
                constructor.setAccessible(true);
                return (LocatorSelector) constructor.newInstance(supplier);
            }
        }
        // Fallback: instantiate without a constructor and inject the supplier.
        LocatorSelector selector = mock(LocatorSelector.class, CALLS_REAL_METHODS);
        Field field = findField(LocatorSelector.class, "locatorSupplier");
        field.setAccessible(true);
        field.set(selector, supplier);
        return selector;
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Class<?> firstTypeArgument(Type genericType) {
        if (genericType instanceof ParameterizedType) {
            Type argument = ((ParameterizedType) genericType).getActualTypeArguments()[0];
            if (argument instanceof ParameterizedType) {
                argument = ((ParameterizedType) argument).getRawType();
            }
            if (argument instanceof Class) {
                return (Class<?>) argument;
            }
        }
        return Object.class;
    }

    /** A stand-in for the type name the locator would report. */
    private static Object sampleTypeName() {
        try {
            Type returnType = LocatorSelector.class.getMethod("determineType", URI.class).getGenericReturnType();
            return mock(firstTypeArgument(returnType));
        } catch (Throwable ignored) {
            return new Object(); // type erasure makes any payload usable
        }
    }
}
