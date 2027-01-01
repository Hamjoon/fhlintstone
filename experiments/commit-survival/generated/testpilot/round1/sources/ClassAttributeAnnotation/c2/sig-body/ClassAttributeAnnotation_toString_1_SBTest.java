// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation
// public String toString()
// @Override
//     public String toString() {
//         return "ClassAttributeAnnotation [annotation=" + this.annotation + ", parameters=" + this.parameters + "]";
//     }
public class ClassAttributeAnnotation_toString_1_SBTest {

    @Test
    public void testToString() throws Exception {
        ClassAttributeAnnotation target = createInstance();
        assertNotNull("no usable instance of ClassAttributeAnnotation could be created", target);

        String actual = target.toString();
        assertNotNull("toString() must not return null", actual);

        // The documented format is derived from the very fields that were stored in the instance.
        String expected = "ClassAttributeAnnotation [annotation=" + readField(target, "annotation")
                + ", parameters=" + readField(target, "parameters") + "]";

        assertEquals(expected, actual);

        assertThat(actual, Matchers.startsWith("ClassAttributeAnnotation [annotation="));
        assertThat(actual, Matchers.containsString(", parameters="));
        assertThat(actual, Matchers.endsWith("]"));
    }

    /**
     * Creates an instance using the shortest available constructor, filling every parameter
     * with a reasonable default value (falling back to {@code null} for unknown types).
     */
    private static ClassAttributeAnnotation createInstance() {
        Constructor<?>[] constructors = ClassAttributeAnnotation.class.getDeclaredConstructors();
        Arrays.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(final Constructor<?> left, final Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        List<Throwable> failures = new ArrayList<Throwable>();
        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
            } catch (RuntimeException ex) {
                failures.add(ex);
                continue;
            }
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[][] argumentSets = new Object[][] { guessArguments(parameterTypes), nulls(parameterTypes) };
            for (Object[] arguments : argumentSets) {
                try {
                    return (ClassAttributeAnnotation) constructor.newInstance(arguments);
                } catch (Throwable ex) {
                    failures.add(ex);
                }
            }
        }
        throw new AssertionError("Unable to instantiate ClassAttributeAnnotation",
                failures.isEmpty() ? null : failures.get(0));
    }

    private static Object[] guessArguments(final Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = guessArgument(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object[] nulls(final Class<?>[] parameterTypes) {
        return new Object[parameterTypes.length];
    }

    private static Object guessArgument(final Class<?> type) {
        if (type == String.class) {
            return "";
        }
        if (Map.class.isAssignableFrom(type)) {
            return new LinkedHashMap<String, String>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<String>();
        }
        if (List.class.isAssignableFrom(type) || Iterable.class.isAssignableFrom(type)) {
            return new ArrayList<String>();
        }
        if (type.isPrimitive()) {
            if (type == boolean.class) {
                return Boolean.FALSE;
            }
            if (type == char.class) {
                return Character.valueOf('\0');
            }
            if (type == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (type == short.class) {
                return Short.valueOf((short) 0);
            }
            if (type == int.class) {
                return Integer.valueOf(0);
            }
            if (type == long.class) {
                return Long.valueOf(0L);
            }
            if (type == float.class) {
                return Float.valueOf(0.0f);
            }
            if (type == double.class) {
                return Double.valueOf(0.0d);
            }
        }
        return null;
    }

    private static String readField(final Object target, final String name) throws Exception {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return String.valueOf(field.get(target));
            } catch (NoSuchFieldException ignored) {
                // look further up the hierarchy
            }
        }
        fail("field '" + name + "' not found on " + target.getClass().getName());
        return null;
    }
}
