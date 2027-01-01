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

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String toString()
// @Override
//     public String toString() {
//         return this.property.toString();
//     }
public class PropertyAccessorR5_toString_9_SBTest {

    /** The value that is pushed into the internal "property" field before calling toString(). */
    private static final String PROPERTY_NAME = "thePropertyName";

    @Test
    public void testToString() throws Exception {
        PropertyAccessorR5 accessor = newAccessor();
        assertNotNull("PropertyAccessorR5 instance could not be created", accessor);

        // Put a known value into the internal property so that toString() is deterministic.
        String expected = overrideProperty(accessor);

        if (expected != null) {
            // toString() must simply delegate to the property's toString()
            assertThat(accessor.toString(), Matchers.is(expected));
        } else {
            // Fallback: toString() must at least deliver a usable representation
            assertThat(accessor.toString(), Matchers.notNullValue());
        }
    }

    /**
     * Creates a PropertyAccessorR5 instance without knowing the exact constructor signature:
     * every declared constructor is tried (fewest parameters first) and missing arguments are
     * filled with dummy values (mocks for reference types, defaults for primitives).
     */
    private static PropertyAccessorR5 newAccessor() {
        List<Constructor<?>> constructors =
                new ArrayList<Constructor<?>>(Arrays.asList(PropertyAccessorR5.class.getDeclaredConstructors()));
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = dummyArgument(parameterTypes[i]);
                }
                return (PropertyAccessorR5) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }
        return null;
    }

    private static Object dummyArgument(Class<?> type) {
        if (type == String.class) {
            return PROPERTY_NAME;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf('x');
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        if (isMockable(type)) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    private static boolean isMockable(Class<?> type) {
        return !type.isPrimitive()
                && !type.isArray()
                && !Modifier.isFinal(type.getModifiers())
                && !Object.class.equals(type);
    }

    /**
     * Replaces the internal "property" field with a known value and returns the string that
     * {@code toString()} is expected to deliver, or {@code null} if no such field could be used.
     */
    private static String overrideProperty(Object target) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!"property".equals(field.getName()) || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Class<?> fieldType = field.getType();
                    Object value;
                    String expected;
                    if (String.class.equals(fieldType) || Object.class.equals(fieldType)) {
                        value = PROPERTY_NAME;
                        expected = PROPERTY_NAME;
                    } else if (isMockable(fieldType)) {
                        value = Mockito.mock(fieldType);
                        expected = String.valueOf(value);
                    } else {
                        continue;
                    }
                    field.set(target, value);
                    return expected;
                } catch (Throwable ignored) {
                    // try the next candidate field / hierarchy level
                }
            }
        }
        return null;
    }
}
