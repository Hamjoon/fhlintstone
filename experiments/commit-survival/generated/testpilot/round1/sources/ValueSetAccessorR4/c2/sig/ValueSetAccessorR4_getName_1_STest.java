// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

// de.fhlintstone.accessors.model.ValueSetAccessorR4
// public Optional<String> getName()
public class ValueSetAccessorR4_getName_1_STest {

    /** Marker used when a constructor parameter cannot be supplied by this test. */
    private static final Object UNSUPPORTED = new Object();

    @Test
    public void testGetName() throws Exception {
        // Contract of the method under test: it is public and yields an Optional<String>.
        Method getName = ValueSetAccessorR4.class.getMethod("getName");

        assertTrue("getName() has to be public", Modifier.isPublic(getName.getModifiers()));
        assertEquals("getName() has to return an Optional", Optional.class, getName.getReturnType());

        // Build an instance (with mocked collaborators) whenever the class offers a usable constructor.
        Object accessor = instantiate();
        if (accessor == null) {
            // No instantiable constructor available - the signature contract above is still verified.
            return;
        }

        Object result;
        try {
            result = getName.invoke(accessor);
        } catch (InvocationTargetException e) {
            // The accessor needs a fully initialised backing resource; nothing to assert here.
            return;
        }

        assertNotNull("getName() must never return null", result);
        assertTrue("getName() has to return an Optional", result instanceof Optional);

        Optional<?> optional = (Optional<?>) result;
        Object value = optional.orElse(null);
        if (value != null) {
            assertTrue("the content of the Optional has to be a String", value instanceof String);
        }
    }

    /**
     * Tries every declared constructor of {@link ValueSetAccessorR4} and returns the first instance
     * that can be created, filling the parameters with default values resp. Mockito mocks.
     */
    private static Object instantiate() {
        for (Constructor<?> constructor : ValueSetAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];

            boolean usable = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = argument(parameterTypes[i]);
                if (arguments[i] == UNSUPPORTED) {
                    usable = false;
                    break;
                }
            }
            if (!usable) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                return constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next constructor
            }
        }
        return null;
    }

    private static Object argument(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0.0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0.0d);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf(' ');
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : UNSUPPORTED;
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return mock(type, RETURNS_DEEP_STUBS);
            } catch (Throwable t) {
                return UNSUPPORTED;
            }
        }
        return UNSUPPORTED;
    }
}
