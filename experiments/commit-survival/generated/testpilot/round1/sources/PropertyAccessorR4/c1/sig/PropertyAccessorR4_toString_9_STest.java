// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;

import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String toString()
public class PropertyAccessorR4_toString_9_STest {

    @Test
    public void testToString() throws Exception {
        PropertyAccessorR4 accessor = newPropertyAccessorR4();

        String result = accessor.toString();

        // toString() must always deliver a usable String ...
        assertNotNull("toString() must never return null", result);
        assertFalse("toString() must not return an empty String", result.trim().isEmpty());

        // ... and it must be stable, i.e. repeated calls deliver the same value.
        assertEquals("toString() must return the same value on repeated calls",
                result, accessor.toString());
    }

    /**
     * Creates an instance of the class under test without depending on a
     * concrete constructor signature (the no-arg constructor is used if it
     * exists, otherwise the first constructor that can be fed with default
     * values is used).
     */
    private static PropertyAccessorR4 newPropertyAccessorR4() throws Exception {
        for (Constructor<?> constructor : PropertyAccessorR4.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = defaultValueFor(parameterTypes[i]);
                }
                return (PropertyAccessorR4) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next declared constructor
            }
        }
        throw new IllegalStateException("Unable to instantiate " + PropertyAccessorR4.class.getName());
    }

    private static Object defaultValueFor(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        return Double.valueOf(0d);
    }
}
