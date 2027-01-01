// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String toString()
public class PropertyAccessorR5_toString_9_STest {

    @Test
    public void testToString() throws Exception {
        PropertyAccessorR5 accessor = newPropertyAccessor();

        String result = accessor.toString();

        assertThat("PropertyAccessorR5#toString() must not return null",
                result, Matchers.notNullValue());
        assertNotNull("PropertyAccessorR5#toString() must not return null", result);
        assertFalse("PropertyAccessorR5#toString() must not return an empty string",
                result.isEmpty());
    }

    /**
     * Creates a usable {@link PropertyAccessorR5} instance without depending on one
     * special constructor signature: every public constructor is tried (the one with
     * the fewest parameters first) and the first instance whose {@code toString()}
     * delivers a value is used. As a last resort a real-method mock is returned.
     */
    private static PropertyAccessorR5 newPropertyAccessor() throws Exception {
        List<Constructor<?>> constructors = new ArrayList<Constructor<?>>(
                Arrays.asList(PropertyAccessorR5.class.getConstructors()));
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                PropertyAccessorR5 accessor = (PropertyAccessorR5) constructor
                        .newInstance(argumentsFor(constructor.getParameterTypes()));
                if (accessor.toString() != null) {
                    return accessor;
                }
            } catch (Exception | LinkageError ignored) {
                // try the next candidate constructor
            }
        }

        return Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Object[] argumentsFor(final Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = valueFor(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object valueFor(final Class<?> type) {
        if (type == String.class) {
            return "property";
        }
        if (type == Class.class) {
            return String.class;
        }
        if (type == IAccessorCache.class) {
            return Mockito.mock(IAccessorCache.class);
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('x');
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        return null;
    }
}
