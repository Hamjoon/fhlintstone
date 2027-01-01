// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String toString()
// @Override
//     public String toString() {
//         return this.property.toString();
//     }
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyAccessorR4_toString_9_SBUTest {

    @Test
    public void testToString() throws Exception {
        // PropertyAccessorR4#toString() merely forwards to the property it wraps:
        //     return this.property.toString();
        // Hence the result must be exactly the string representation of that property.

        // 1) locate the field the implementation delegates to
        Field propertyField = null;
        for (Class<?> type = PropertyAccessorR4.class; type != null && propertyField == null; type = type.getSuperclass()) {
            for (Field declaredField : type.getDeclaredFields()) {
                if ("property".equals(declaredField.getName())) {
                    propertyField = declaredField;
                }
            }
        }
        assertNotNull("PropertyAccessorR4 is expected to provide a 'property'", propertyField);
        propertyField.setAccessible(true);

        // 2) create an instance (the constructor signature is unknown, so try every candidate)
        PropertyAccessorR4 accessor = null;
        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(PropertyAccessorR4.class.getDeclaredConstructors()));
        constructors.sort(new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                final Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = dummyArgument(parameterTypes[i]);
                }
                accessor = (PropertyAccessorR4) constructor.newInstance(arguments);
                break;
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }
        if (accessor == null) {
            // last resort: an instance whose real methods are executed
            accessor = Mockito.mock(PropertyAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        }
        assertNotNull("Unable to create a PropertyAccessorR4 instance", accessor);

        // 3) make sure the delegated property is available
        Object property = propertyField.get(accessor);
        if (property == null) {
            property = dummyArgument(propertyField.getType());
            assertFalse("'property' must not be final", Modifier.isFinal(propertyField.getModifiers()));
            propertyField.set(accessor, property);
        }

        // 4) toString() must return the very string representation of the wrapped property
        final String expected = String.valueOf(property);
        assertThat(accessor.toString(), Matchers.notNullValue());
        assertThat(accessor.toString(), Matchers.equalTo(expected));
        assertThat(accessor.toString(), Matchers.equalTo(property.toString()));
    }

    private static Object dummyArgument(final Class<?> type) {
        if (type == String.class) {
            return "property-of-R4";
        }
        if (!type.isPrimitive() && !type.isArray()) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                // fall through and use a default value instead
            }
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('\0');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0D);
        }
        return null;
    }
}
