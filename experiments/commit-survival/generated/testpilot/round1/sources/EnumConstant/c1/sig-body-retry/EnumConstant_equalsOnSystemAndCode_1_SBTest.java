// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.valueset.EnumConstant;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.valueset.EnumConstant
// public boolean equalsOnSystemAndCode(EnumConstant other)
public class EnumConstant_equalsOnSystemAndCode_1_SBTest {

    @Test
    public void testEqualsOnSystemAndCode() throws Exception {
        // --- identical constants -------------------------------------------------------------
        EnumConstant base = constant("SYSTEM_A", "CODE_1", "Display 1", "CONSTANT_ONE");
        EnumConstant twin = constant("SYSTEM_A", "CODE_1", "Display 1", "CONSTANT_ONE");

        assertNotNull(base);
        assertNotNull(twin);
        assertTrue("identical constants must be equal on system and code",
                base.equalsOnSystemAndCode(twin));
        assertTrue("equalsOnSystemAndCode must be reflexive",
                base.equalsOnSystemAndCode(base));
        assertTrue(twin.equalsOnSystemAndCode(base));

        // --- same system and code, but different display / constantName ---------------------
        EnumConstant otherDisplay = constant("SYSTEM_A", "CODE_1", "Completely different display", "CONSTANT_ONE");
        EnumConstant otherName = constant("SYSTEM_A", "CODE_1", "Display 1", "SOME_OTHER_CONSTANT");
        EnumConstant bothDiffer = constant("SYSTEM_A", "CODE_1", "Other display", "OTHER_NAME");

        assertTrue("only system and code are relevant", base.equalsOnSystemAndCode(otherDisplay));
        assertTrue("only system and code are relevant", base.equalsOnSystemAndCode(otherName));
        assertTrue("only system and code are relevant", base.equalsOnSystemAndCode(bothDiffer));
        assertTrue(bothDiffer.equalsOnSystemAndCode(base));

        // --- different system ----------------------------------------------------------------
        EnumConstant otherSystem = constant("SYSTEM_B", "CODE_1", "Display 1", "CONSTANT_ONE");
        assertFalse("a different system must not be equal", base.equalsOnSystemAndCode(otherSystem));
        assertFalse(otherSystem.equalsOnSystemAndCode(base));

        // --- different code ------------------------------------------------------------------
        EnumConstant otherCode = constant("SYSTEM_A", "CODE_2", "Display 1", "CONSTANT_ONE");
        assertFalse("a different code must not be equal", base.equalsOnSystemAndCode(otherCode));
        assertFalse(otherCode.equalsOnSystemAndCode(base));

        // --- system and code differ at the same time -----------------------------------------
        EnumConstant completelyDifferent = constant("SYSTEM_B", "CODE_2", "Other display", "OTHER_NAME");
        assertFalse(base.equalsOnSystemAndCode(completelyDifferent));
        assertFalse(completelyDifferent.equalsOnSystemAndCode(base));

        // --- transitivity over three constants sharing system and code -----------------------
        EnumConstant third = constant("SYSTEM_A", "CODE_1", "Yet another display", "YET_ANOTHER_NAME");
        assertTrue(base.equalsOnSystemAndCode(third));
        assertTrue(third.equalsOnSystemAndCode(otherDisplay));
        assertFalse(third.equalsOnSystemAndCode(otherCode));
    }

    // ----------------------------------------------------------------------------------------
    // helpers: build EnumConstant instances without depending on the concrete constructor
    // ----------------------------------------------------------------------------------------

    private static EnumConstant constant(String system, String code, String display, String constantName)
            throws Exception {
        Map<String, String> wanted = new HashMap<>();
        wanted.put("system", system);
        wanted.put("code", code);
        wanted.put("display", display);
        wanted.put("constantName", constantName);

        List<Field> fields = instanceFields();
        String[] positional = new String[]{system, code, display, constantName};

        Constructor<?> constructor = pickConstructor(fields.size());
        constructor.setAccessible(true);

        Parameter[] parameters = constructor.getParameters();
        Object[] arguments = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            String parameterName = parameters[i].isNamePresent() ? parameters[i].getName() : null;
            String value = parameterName != null ? wanted.get(parameterName) : null;
            if (value == null && i < positional.length) {
                value = positional[i];
            }
            arguments[i] = convert(parameters[i].getType(), value);
        }

        EnumConstant result = (EnumConstant) constructor.newInstance(arguments);
        applyMissingValues(result, wanted, fields);
        return result;
    }

    private static Constructor<?> pickConstructor(int fieldCount) {
        Constructor<?>[] constructors = EnumConstant.class.getDeclaredConstructors();
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterCount() == fieldCount) {
                return constructor;
            }
        }
        Constructor<?> smallest = null;
        for (Constructor<?> constructor : constructors) {
            if (smallest == null || constructor.getParameterCount() < smallest.getParameterCount()) {
                smallest = constructor;
            }
        }
        if (smallest == null) {
            throw new IllegalStateException("No constructor found for " + EnumConstant.class.getName());
        }
        return smallest;
    }

    private static List<Field> instanceFields() {
        List<Field> fields = new ArrayList<>();
        for (Class<?> type = EnumConstant.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                fields.add(field);
            }
        }
        return fields;
    }

    private static void applyMissingValues(EnumConstant target, Map<String, String> wanted, List<Field> fields) {
        for (Field field : fields) {
            try {
                field.setAccessible(true);
                Object current = field.get(target);
                String value = wanted.get(field.getName());
                if (value == null) {
                    // never leave an Optional field null - equalsOnSystemAndCode calls .equals on it
                    if (current == null && field.getType() == Optional.class) {
                        field.set(target, Optional.empty());
                    }
                    continue;
                }
                if (Objects.equals(current, value)
                        || (current instanceof Optional && value.equals(((Optional<?>) current).orElse(null)))) {
                    continue;
                }
                field.set(target, convert(field.getType(), value));
            } catch (RuntimeException | IllegalAccessException ignored) {
                // immutable fields (e.g. records) cannot be rewritten - the constructor call was sufficient
            }
        }
    }

    private static Object convert(Class<?> type, String value) {
        if (type == Optional.class) {
            return value == null ? Optional.empty() : Optional.of(value);
        }
        if (value == null) {
            return defaultValue(type);
        }
        if (type == String.class || type == CharSequence.class || type == Object.class) {
            return value;
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[Math.abs(value.hashCode()) % constants.length];
            }
            return null;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.valueOf(!value.isEmpty());
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(Math.abs(value.hashCode()));
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(Math.abs((long) value.hashCode()));
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(Math.abs((double) value.hashCode()));
        }
        return null;
    }

    private static Object defaultValue(Class<?> type) {
        if (type == Optional.class) {
            return Optional.empty();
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
        return null;
    }
}
