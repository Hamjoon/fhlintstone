// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.generator.valueset.EnumConstant
// public boolean equalsOnSystemAndCode(EnumConstant other)
public class EnumConstant_equalsOnSystemAndCode_1_STest {

    private static final String SYSTEM_A = "http://example.org/CodeSystem/a";
    private static final String SYSTEM_B = "http://example.org/CodeSystem/b";
    private static final String CODE_A = "code-a";
    private static final String CODE_B = "code-b";

    @Test
    public void testEqualsOnSystemAndCode() throws Exception {
        EnumConstant first = constant("FIRST_CONSTANT", SYSTEM_A, CODE_A);
        EnumConstant sameSystemAndCode = constant("SECOND_CONSTANT", SYSTEM_A, CODE_A);
        EnumConstant otherSystem = constant("THIRD_CONSTANT", SYSTEM_B, CODE_A);
        EnumConstant otherCode = constant("FOURTH_CONSTANT", SYSTEM_A, CODE_B);

        assertTrue("an enum constant is always equal to itself",
                first.equalsOnSystemAndCode(first));
        assertTrue("only system and code are compared, the name is ignored",
                first.equalsOnSystemAndCode(sameSystemAndCode));
        assertTrue("the comparison must be symmetric",
                sameSystemAndCode.equalsOnSystemAndCode(first));
        assertFalse("a different system must not be equal",
                first.equalsOnSystemAndCode(otherSystem));
        assertFalse("a different code must not be equal",
                first.equalsOnSystemAndCode(otherCode));
        assertFalse("different systems and different codes must not be equal",
                otherSystem.equalsOnSystemAndCode(otherCode));
    }

    /**
     * Creates an {@link EnumConstant} carrying the given name, system and code.
     * All remaining properties receive harmless "empty" values (for example
     * {@link Optional#empty()} for optional properties) so that no property of
     * the created instance stays {@code null}.
     */
    private static EnumConstant constant(String name, String system, String code) throws Exception {
        EnumConstant constant = newInstance();
        setStringProperty(constant, "name", name);
        setStringProperty(constant, "system", system);
        setStringProperty(constant, "code", code);
        replaceNullPropertiesWithEmptyValues(constant);
        return constant;
    }

    private static EnumConstant newInstance() throws Exception {
        Constructor<?>[] constructors = EnumConstant.class.getDeclaredConstructors();
        Arrays.sort(constructors,
                (left, right) -> Integer.compare(right.getParameterCount(), left.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = defaultValueOf(parameterTypes[i]);
                }
                return (EnumConstant) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next constructor
            }
        }
        return Mockito.mock(EnumConstant.class, Mockito.CALLS_REAL_METHODS);
    }

    private static void setStringProperty(Object target, String propertyName, String value) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        || field.isSynthetic()
                        || !field.getType().isInstance(value)
                        || !field.getName().toLowerCase(Locale.ROOT).contains(propertyName)) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(target, value);
                } catch (IllegalAccessException | IllegalArgumentException | RuntimeException ignored) {
                    // ignore properties that cannot be written
                }
            }
        }
    }

    /**
     * Replaces every still {@code null} instance property with an empty value of
     * its type. Without this step properties such as an {@code Optional} display
     * would remain {@code null} and lead to a {@link NullPointerException} as soon
     * as the code under test dereferences them.
     */
    private static void replaceNullPropertiesWithEmptyValues(Object target) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) != null) {
                        continue;
                    }
                    Object emptyValue = emptyValueOf(field.getType());
                    if (emptyValue != null) {
                        field.set(target, emptyValue);
                    }
                } catch (ReflectiveOperationException | IllegalArgumentException | RuntimeException ignored) {
                    // properties that cannot be written simply stay untouched
                }
            }
        }
    }

    private static Object defaultValueOf(Class<?> type) {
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
            return Character.valueOf('\0');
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
        return emptyValueOf(type);
    }

    private static Object emptyValueOf(Class<?> type) {
        if (type == String.class) {
            return "";
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type.isEnum() || type.isPrimitive()) {
            return null;
        }
        if (Set.class.isAssignableFrom(type)) {
            return new LinkedHashSet<>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new LinkedHashMap<>();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }
}
