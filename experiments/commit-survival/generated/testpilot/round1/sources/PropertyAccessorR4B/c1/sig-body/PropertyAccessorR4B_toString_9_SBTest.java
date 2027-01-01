// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String toString()
// @Override
//     public String toString() {
//         return this.property.toString();
//     }
public class PropertyAccessorR4B_toString_9_SBTest {

    /** Value that is pushed into the "property" field before toString() is evaluated. */
    private static final String PROPERTY = "Patient.name.family";

    @Test
    public void testToString() throws Exception {
        PropertyAccessorR4B accessor = newAccessor();
        assertNotNull("PropertyAccessorR4B instance could not be created", accessor);

        // Make the state deterministic: put a known value into the "property" field.
        Field propertyField = findField(accessor.getClass(), "property");
        if (propertyField != null && propertyField.getType() == String.class) {
            setValue(propertyField, accessor, PROPERTY);
        }

        Object property = (propertyField == null) ? null : getValue(propertyField, accessor);
        String expected = String.valueOf(property);

        // toString() simply delegates to property.toString()
        assertEquals(expected, accessor.toString());
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static PropertyAccessorR4B newAccessor() {
        List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(PropertyAccessorR4B.class.getDeclaredConstructors()));
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });

        List<Throwable> failures = new ArrayList<Throwable>();
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                return (PropertyAccessorR4B) constructor.newInstance(arguments(constructor.getParameterTypes()));
            } catch (Throwable t) {
                failures.add(t);
            }
        }
        throw new AssertionError("No usable constructor found for PropertyAccessorR4B",
                failures.isEmpty() ? null : failures.get(0));
    }

    private static Object[] arguments(final Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argument(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object argument(final Class<?> type) {
        if (type == String.class) {
            return PROPERTY;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type == char.class || type == Character.class) {
            return (char) 0;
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
        if (type.isInterface()) {
            return Mockito.mock(type);
        }
        if (!type.isPrimitive() && !Modifier.isAbstract(type.getModifiers()) && !type.isEnum()) {
            try {
                return Mockito.mock(type);
            } catch (RuntimeException ignored) {
                return null;
            }
        }
        return null;
    }

    private static Field findField(final Class<?> type, final String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look in the next level of the hierarchy
            }
        }
        return null;
    }

    private static void setValue(final Field field, final Object target, final Object value) {
        try {
            field.setAccessible(true);
            field.set(target, value);
        } catch (Throwable ignored) {
            // keep whatever value the instance already carries
        }
    }

    private static Object getValue(final Field field, final Object target) {
        try {
            field.setAccessible(true);
            return field.get(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
