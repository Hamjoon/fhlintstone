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
        PropertyAccessorR5 accessor = newPropertyAccessor();

        // toString() simply delegates to the wrapped property, therefore the
        // property has to be populated with a known collaborator first.
        Field propertyField = findPropertyField();
        propertyField.setAccessible(true);

        Object property = sampleValue(propertyField.getType());
        propertyField.set(accessor, property);

        String expected = property.toString();

        assertThat(accessor.toString(), Matchers.notNullValue(String.class));
        assertThat(accessor.toString(), Matchers.equalTo(expected));
        assertThat(accessor.toString(), Matchers.is(property.toString()));
    }

    /**
     * Creates an instance of the class under test without knowing its exact
     * constructor signature (falls back to a real-method mock if needed).
     */
    private static PropertyAccessorR5 newPropertyAccessor() {
        Constructor<?> smallest = null;
        for (Constructor<?> candidate : PropertyAccessorR5.class.getDeclaredConstructors()) {
            if (smallest == null || candidate.getParameterCount() < smallest.getParameterCount()) {
                smallest = candidate;
            }
        }

        if (smallest != null) {
            smallest.setAccessible(true);
            Class<?>[] parameterTypes = smallest.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = sampleValue(parameterTypes[i]);
            }
            try {
                return (PropertyAccessorR5) smallest.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException e) {
                // fall back to the mock based instantiation below
            }
        }

        return Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);
    }

    /**
     * Locates the {@code property} field which backs {@code toString()}.
     */
    private static Field findPropertyField() throws NoSuchFieldException {
        for (Class<?> type = PropertyAccessorR5.class; type != null; type = type.getSuperclass()) {
            try {
                return type.getDeclaredField("property");
            } catch (NoSuchFieldException ignored) {
                // keep searching in the super classes
            }
        }
        throw new NoSuchFieldException("PropertyAccessorR5.property");
    }

    /**
     * Builds a harmless stand-in value for the given type.
     */
    private static Object sampleValue(Class<?> type) {
        if (type == String.class) {
            return "urn:fhlintstone:accessors:model:PropertyAccessorR5";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.TRUE;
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
        if (type == char.class || type == Character.class) {
            return Character.valueOf('p');
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        try {
            return Mockito.mock(type);
        } catch (RuntimeException | LinkageError e) {
            return null;
        }
    }
}
