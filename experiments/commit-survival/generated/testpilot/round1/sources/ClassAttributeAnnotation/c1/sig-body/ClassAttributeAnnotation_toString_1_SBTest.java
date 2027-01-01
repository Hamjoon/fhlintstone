// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;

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
    public void testToString() {
        ClassAttributeAnnotation target = createTarget();

        String result = target.toString();

        // toString() must never return null and must follow the documented layout
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.startsWith("ClassAttributeAnnotation [annotation="));
        assertThat(result, Matchers.endsWith("]"));
        assertThat(result, Matchers.containsString(", parameters="));

        // if the known state fields exist, the rendered values must match them exactly
        if (declaresField("annotation") && declaresField("parameters")) {
            String expected = "ClassAttributeAnnotation [annotation="
                    + readField(target, "annotation")
                    + ", parameters="
                    + readField(target, "parameters")
                    + "]";
            assertEquals(expected, result);
        }
    }

    /**
     * Creates an instance without depending on a concrete constructor signature:
     * the shortest available constructor is used, falling back to a mock that
     * delegates to the real implementation.
     */
    private static ClassAttributeAnnotation createTarget() {
        Constructor<?>[] constructors = ClassAttributeAnnotation.class.getDeclaredConstructors();
        Arrays.sort(constructors, new java.util.Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return left.getParameterTypes().length - right.getParameterTypes().length;
            }
        });

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Object instance = constructor.newInstance(defaultValues(constructor.getParameterTypes()));
                if (instance instanceof ClassAttributeAnnotation) {
                    return (ClassAttributeAnnotation) instance;
                }
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }

        return Mockito.mock(ClassAttributeAnnotation.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Object[] defaultValues(Class<?>[] parameterTypes) {
        Object[] values = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            values[i] = defaultValue(parameterTypes[i]);
        }
        return values;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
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
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }

    private static boolean declaresField(String name) {
        try {
            ClassAttributeAnnotation.class.getDeclaredField(name);
            return true;
        } catch (NoSuchFieldException noSuchField) {
            return false;
        }
    }

    private static String readField(Object target, String name) {
        try {
            Field field = ClassAttributeAnnotation.class.getDeclaredField(name);
            field.setAccessible(true);
            Object value = field.get(target);
            return value == null ? "null" : String.valueOf(value);
        } catch (Throwable failure) {
            return "null";
        }
    }
}
