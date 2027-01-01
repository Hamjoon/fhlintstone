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
import java.lang.reflect.Field;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String toString()
// @Override
//     public String toString() {
//         return this.property.toString();
//     }
public class PropertyAccessorR5_toString_9_SBUTest {

    @Test
    public void testToString() throws Exception {
        final PropertyAccessorR5 accessor = newPropertyAccessor();
        assertNotNull("Unable to create an instance of PropertyAccessorR5.", accessor);

        final Field propertyField = findField(PropertyAccessorR5.class, "property");
        assertNotNull("PropertyAccessorR5 does not declare a 'property' field.", propertyField);
        propertyField.setAccessible(true);

        Object property = propertyField.get(accessor);
        if (property == null) {
            property = createValue(propertyField.getType(), "urn:fhlintstone:test:property");
            assertNotNull("Unable to create a value for the 'property' field.", property);
            propertyField.set(accessor, property);
        }

        final String expected = property.toString();
        final String actual = accessor.toString();

        assertThat("toString() must delegate to the wrapped property.", actual, Matchers.equalTo(expected));
    }

    private static PropertyAccessorR5 newPropertyAccessor() {
        try {
            final Constructor<?> constructor = PropertyAccessorR5.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            return (PropertyAccessorR5) constructor.newInstance();
        } catch (Throwable ignored) {
            // no usable no-arg constructor
        }

        for (final Constructor<?> constructor : PropertyAccessorR5.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                final Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = createValue(parameterTypes[i], "");
                }
                return (PropertyAccessorR5) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }

        try {
            return Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object createValue(final Class<?> type, final String stringValue) {
        if (type == String.class) {
            return stringValue;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.TRUE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('x');
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 1);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 1);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(1);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(1L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(1.0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(1.0d);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            final Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        if (type.isInterface()) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return null;
            }
        }
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            // fall through to a mock below
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Field findField(final Class<?> type, final String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // keep searching in the super class
            }
        }
        return null;
    }
}
