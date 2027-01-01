// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassAttributeAnnotation_toString_1_SBUTest {

    @Test
    public void testToString() throws Exception {
        // Build the object under test without relying on a concrete constructor signature.
        final ClassAttributeAnnotation instance = createInstance();
        assertNotNull("Could not create an instance of ClassAttributeAnnotation.", instance);

        // Populate the state that is rendered by toString().
        final Object annotation = applyValue(instance, "annotation", "Deprecated");
        final Object parameters = applyValue(instance, "parameters", Arrays.asList("since", "deprecated"));

        final String result = instance.toString();

        // The rendering follows the pattern
        // "ClassAttributeAnnotation [annotation=<annotation>, parameters=<parameters>]".
        assertThat(result, Matchers.startsWith("ClassAttributeAnnotation [annotation="));
        assertThat(result, Matchers.containsString(", parameters="));
        assertThat(result, Matchers.endsWith("]"));
        assertThat(result,
                Matchers.is("ClassAttributeAnnotation [annotation=" + annotation + ", parameters=" + parameters + "]"));
    }

    /**
     * Creates an instance using the first constructor that can be satisfied, preferring a no-argument constructor.
     */
    private static ClassAttributeAnnotation createInstance() throws Exception {
        final List<Constructor<?>> candidates = new ArrayList<>();
        for (final Constructor<?> constructor : ClassAttributeAnnotation.class.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 0) {
                candidates.add(0, constructor);
            } else {
                candidates.add(constructor);
            }
        }

        for (final Constructor<?> constructor : candidates) {
            constructor.setAccessible(true);
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = defaultValue(parameterTypes[i]);
            }
            try {
                return (ClassAttributeAnnotation) constructor.newInstance(arguments);
            } catch (final ReflectiveOperationException | RuntimeException ignored) {
                // Try the next candidate constructor.
            }
        }
        return null;
    }

    /**
     * Writes the given value into the declared field if the field can accept it and returns the effective value.
     */
    private static Object applyValue(final Object target, final String fieldName, final Object preferred) throws Exception {
        final Field field = ClassAttributeAnnotation.class.getDeclaredField(fieldName);
        field.setAccessible(true);

        final Class<?> type = field.getType();
        Object candidate = preferred;
        if (preferred instanceof List) {
            final List<?> values = (List<?>) preferred;
            if (Set.class.isAssignableFrom(type)) {
                candidate = new LinkedHashSet<>(values);
            } else if (type.isArray()) {
                final Object array = Array.newInstance(type.getComponentType(), values.size());
                for (int i = 0; i < values.size(); i++) {
                    Array.set(array, i, values.get(i));
                }
                candidate = array;
            }
        }

        if (!type.isInstance(candidate)) {
            return field.get(target);
        }

        try {
            field.set(target, candidate);
        } catch (final IllegalAccessException | IllegalArgumentException e) {
            return field.get(target);
        }
        return candidate;
    }

    private static Object defaultValue(final Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class) {
            return Double.valueOf(0D);
        }
        if (type == String.class) {
            return "";
        }
        if (List.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new LinkedHashSet<>();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        return null;
    }
}
