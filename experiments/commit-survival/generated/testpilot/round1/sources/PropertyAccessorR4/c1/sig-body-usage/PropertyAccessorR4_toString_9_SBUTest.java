// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4;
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
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String toString()
// @Override
//     public String toString() {
//         return this.property.toString();
//     }
public class PropertyAccessorR4_toString_9_SBUTest {

    /**
     * {@code PropertyAccessorR4#toString()} delegates to the {@code toString()} of the wrapped
     * property, therefore the rendered text has to be exactly the property's own representation.
     */
    @Test
    public void testToString() throws Exception {
        final PropertyAccessorR4 accessor = newAccessor();

        final Field propertyField = findField(PropertyAccessorR4.class, "property");
        assertNotNull("PropertyAccessorR4 has to expose the rendered 'property'", propertyField);
        propertyField.setAccessible(true);

        Object property = propertyField.get(accessor);
        if (property == null) {
            property = sampleOf(propertyField.getType());
            propertyField.set(accessor, property);
        }
        assertNotNull("the property rendered by toString() must not be null", property);

        final String expected = property.toString();
        final String actual = accessor.toString();

        assertThat(actual, Matchers.equalTo(expected));
        assertThat(actual, Matchers.is(property.toString()));
        assertThat(actual, Matchers.notNullValue());
        // rendering must be repeatable and must not depend on any further state
        assertThat(accessor.toString(), Matchers.equalTo(actual));
    }

    /** Creates an instance without relying on a specific constructor signature. */
    private static PropertyAccessorR4 newAccessor() throws Exception {
        final Constructor<?>[] constructors = PropertyAccessorR4.class.getDeclaredConstructors();
        Arrays.sort(constructors, (left, right) -> Integer.compare(left.getParameterCount(), right.getParameterCount()));

        final List<String> problems = new ArrayList<>();
        for (final Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);

            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean complete = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                final Object argument = placeholder(parameterTypes[i]);
                if (argument == null) {
                    complete = false;
                    break;
                }
                arguments[i] = argument;
            }
            if (!complete) {
                problems.add("no usable value for the parameters of " + constructor);
                continue;
            }

            try {
                return (PropertyAccessorR4) constructor.newInstance(arguments);
            } catch (final Exception failure) {
                problems.add(constructor + " -> " + failure);
            }
        }
        throw new AssertionError("Unable to create a PropertyAccessorR4 instance: " + problems);
    }

    /** A dummy value that can be handed over to a constructor / stored in a field. */
    private static Object placeholder(final Class<?> type) {
        if (type.isPrimitive()) {
            return defaultValue(type);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type == String.class) {
            return "";
        }
        if (!Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (final Throwable ignored) {
                // fall back to a default constructed instance
            }
        }
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final Exception ignored) {
            return null;
        }
    }

    /** A representative value used to populate the rendered property. */
    private static Object sampleOf(final Class<?> type) {
        if (type == String.class) {
            return "urn:fhlintstone:accessors:model:PropertyAccessorR4";
        }
        if (type.isEnum()) {
            final Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        return placeholder(type);
    }

    private static Object defaultValue(final Class<?> type) {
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
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        return null;
    }

    private static Field findField(final Class<?> type, final String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (final NoSuchFieldException ignored) {
                // continue with the next entry of the hierarchy
            }
        }
        return null;
    }
}
