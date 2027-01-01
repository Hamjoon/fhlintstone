// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@code ConceptPropertyComponentAccessorR4B#getValue()}.
 *
 * <p>The concrete value[x] carrier type of the wrapped component is resolved reflectively
 * from the accessor's constructor, therefore this test does not depend on the exact
 * (possibly nested) model class name of the wrapped component.</p>
 */
public class ConceptPropertyComponentAccessorR4B_getValue_2_STest {

    @Test
    public void testGetValue() throws Exception {
        // a component that carries no value[x] at all
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        Constructor<?> constructor = resolveConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        Object component = null;

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (IAccessorCache.class.isAssignableFrom(parameterType)) {
                arguments[i] = accessorCache;
            } else if (parameterType.isPrimitive() || parameterType == Class.class) {
                arguments[i] = defaultValueFor(parameterType);
            } else {
                component = Mockito.mock(parameterType);
                arguments[i] = component;
            }
        }

        ConceptPropertyComponentAccessorR4B accessor =
                (ConceptPropertyComponentAccessorR4B) instantiate(constructor, arguments);

        Optional<?> value = accessor.getValue();

        // getValue() must never return null, it signals "nothing bound" with an empty Optional
        assertNotNull("getValue() must always return an Optional", value);
        assertFalse("getValue() must be empty while no value[x] is set", value.isPresent());
        assertEquals(Optional.empty(), value);

        // the accessor reads the value[x] slot of the wrapped component ...
        if (component != null) {
            assertTrue("the accessor must read the value[x] slot of the wrapped component",
                    invokedWith(component, "getValue"));
        }

        // ... and must not bother the cache while nothing is bound
        assertTrue("the accessor must not touch the cache while nothing is bound",
                Mockito.mockingDetails(accessorCache).getInvocations().isEmpty());
    }

    private static boolean invokedWith(Object mock, String methodName) {
        List<Invocation> invocations = Mockito.mockingDetails(mock).getInvocations();
        for (Invocation invocation : invocations) {
            if (invocation.getMethod() != null
                    && methodName.equals(invocation.getMethod().getName())) {
                return true;
            }
        }
        return false;
    }

    private static Object instantiate(Constructor<?> constructor, Object[] arguments)
            throws InstantiationException, IllegalAccessException, InvocationTargetException {
        try {
            return constructor.newInstance(arguments);
        } catch (IllegalArgumentException e) {
            throw new InstantiationException(e.getMessage());
        }
    }

    private static Constructor<?> resolveConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> constructor : ConceptPropertyComponentAccessorR4B.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
            } catch (RuntimeException ignored) {
                // not accessible, keep looking
            }
            if (takesCache(constructor)) {
                return constructor;
            }
            if (fallback == null) {
                fallback = constructor;
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException(
                "ConceptPropertyComponentAccessorR4B exposes no usable constructor");
    }

    private static boolean takesCache(Constructor<?> constructor) {
        for (Class<?> type : constructor.getParameterTypes()) {
            if (IAccessorCache.class.isAssignableFrom(type)) {
                return true;
            }
        }
        return false;
    }

    private static Object defaultValueFor(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0.0f;
        }
        if (type == double.class) {
            return 0.0d;
        }
        if (type == char.class) {
            return (char) 0;
        }
        return null;
    }
}
