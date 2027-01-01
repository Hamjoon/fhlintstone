// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueset.EnumConstant;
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
import java.util.List;
import java.util.TreeMap;

/**
 * Tests for {@link EnumConstant#equalsOnSystemAndCode(EnumConstant)}.
 */
public class EnumConstant_equalsOnSystemAndCode_1_SDTest {

    @Test
    public void testEqualsOnSystemAndCode() throws Exception {
        List<EnumConstant> constants = availableConstants();

        for (EnumConstant constant : constants) {
            // a constant is always equal to itself with regards to system and code
            assertTrue("expected " + constant + " to be equal to itself",
                    constant.equalsOnSystemAndCode(constant));

            for (EnumConstant other : constants) {
                // the comparison must not depend on the order of the operands
                assertEquals(constant.equalsOnSystemAndCode(other),
                        other.equalsOnSystemAndCode(constant));
            }
        }

        EnumConstant first = newConstant("alpha");
        EnumConstant second = newConstant("beta");
        if (first != null && second != null && !stateOf(first).equals(stateOf(second))) {
            // different identifying values (system / code) must not be treated as equal
            assertFalse(first.equalsOnSystemAndCode(second));
            assertFalse(second.equalsOnSystemAndCode(first));
        }
    }

    /**
     * Collects every EnumConstant that can be obtained without knowing the concrete
     * declaration of the type (either enum constants or reflectively created instances).
     */
    private static List<EnumConstant> availableConstants() {
        List<EnumConstant> constants = new ArrayList<EnumConstant>();
        try {
            Object values = EnumConstant.class.getMethod("values").invoke(null);
            if (values instanceof Object[]) {
                for (Object value : (Object[]) values) {
                    if (value instanceof EnumConstant) {
                        constants.add((EnumConstant) value);
                    }
                }
            }
        } catch (Throwable ignored) {
            // not an enum type - fall back to reflective instantiation below
        }
        if (constants.isEmpty()) {
            EnumConstant first = newConstant("alpha");
            EnumConstant second = newConstant("beta");
            if (first != null) {
                constants.add(first);
            }
            if (second != null) {
                constants.add(second);
            }
        }
        return constants;
    }

    /**
     * Creates an EnumConstant instance whose textual state is tagged with the given value,
     * or <code>null</code> if no instance can be created.
     */
    private static EnumConstant newConstant(String tag) {
        if (EnumConstant.class.isEnum() || EnumConstant.class.isInterface()
                || Modifier.isAbstract(EnumConstant.class.getModifiers())) {
            return null;
        }
        Constructor<?> candidate = null;
        for (Constructor<?> constructor : EnumConstant.class.getDeclaredConstructors()) {
            if (candidate == null
                    || constructor.getParameterTypes().length < candidate.getParameterTypes().length) {
                candidate = constructor;
            }
        }
        if (candidate == null) {
            return null;
        }
        try {
            candidate.setAccessible(true);
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = defaultValue(parameterTypes[i], tag);
            }
            EnumConstant constant = (EnumConstant) candidate.newInstance(arguments);
            applyTag(constant, tag);
            return constant;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object defaultValue(Class<?> type, String tag) {
        if (type == String.class) {
            return tag;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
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
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf(' ');
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        return null;
    }

    private static void applyTag(EnumConstant constant, String tag) {
        for (Field field : EnumConstant.class.getDeclaredFields()) {
            if (field.getType() == String.class && !Modifier.isStatic(field.getModifiers())) {
                try {
                    field.setAccessible(true);
                    field.set(constant, tag);
                } catch (Throwable ignored) {
                    // keep the value provided by the constructor
                }
            }
        }
    }

    /**
     * Builds a comparable snapshot of the textual state of the given instance.
     */
    private static String stateOf(EnumConstant constant) {
        TreeMap<String, String> values = new TreeMap<String, String>();
        for (Class<?> type = constant.getClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType() != String.class) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    values.put(field.getName(), String.valueOf(field.get(constant)));
                } catch (Throwable ignored) {
                    // ignore unreadable fields
                }
            }
        }
        return values.toString();
    }
}
