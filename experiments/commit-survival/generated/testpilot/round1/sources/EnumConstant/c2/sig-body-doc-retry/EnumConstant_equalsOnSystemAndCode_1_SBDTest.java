// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import de.fhlintstone.generator.valueset.EnumConstant;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// /**
//      * Determines whether two enum constants are equal with regards to the identifying portions system and code.
//      * This method will issue a warning if system and code are equal, but display or constantName are different.
//      * @param other the EnumConstant to compare to
//      * @return <code>true</code> if the two enum constants are equal in system and code
//      */
// de.fhlintstone.generator.valueset.EnumConstant
// public boolean equalsOnSystemAndCode(EnumConstant other)
public class EnumConstant_equalsOnSystemAndCode_1_SBDTest {

    private static final String SYSTEM_A = "SYSTEM_A";
    private static final String SYSTEM_B = "SYSTEM_B";
    private static final String CODE_1 = "CODE_1";
    private static final String CODE_2 = "CODE_2";
    private static final String DISPLAY_1 = "Display One";
    private static final String DISPLAY_2 = "Display Two";
    private static final String CONSTANT_NAME_1 = "CONSTANT_ONE";
    private static final String CONSTANT_NAME_2 = "CONSTANT_TWO";

    @Test
    public void testEqualsOnSystemAndCode() throws Exception {
        final EnumConstant base = newEnumConstant(SYSTEM_A, CODE_1, DISPLAY_1, CONSTANT_NAME_1);
        final EnumConstant identical = newEnumConstant(SYSTEM_A, CODE_1, DISPLAY_1, CONSTANT_NAME_1);
        // same system and code, but a different display and constantName -> still equal (only a warning is issued)
        final EnumConstant sameSystemAndCodeOtherRest = newEnumConstant(SYSTEM_A, CODE_1, DISPLAY_2, CONSTANT_NAME_2);
        // same system, different code
        final EnumConstant differentCode = newEnumConstant(SYSTEM_A, CODE_2, DISPLAY_1, CONSTANT_NAME_1);
        // different system, same code
        final EnumConstant differentSystem = newEnumConstant(SYSTEM_B, CODE_1, DISPLAY_1, CONSTANT_NAME_1);
        // both system and code differ
        final EnumConstant differentInBoth = newEnumConstant(SYSTEM_B, CODE_2, DISPLAY_2, CONSTANT_NAME_2);

        assertTrue("An enum constant must be equal to itself.", base.equalsOnSystemAndCode(base));
        assertTrue("Identical system and code must be reported as equal.", base.equalsOnSystemAndCode(identical));
        assertTrue("Equal system and code are equal even if display or constantName differ.",
                base.equalsOnSystemAndCode(sameSystemAndCodeOtherRest));
        assertTrue("The comparison must be symmetric for equal system and code.",
                sameSystemAndCodeOtherRest.equalsOnSystemAndCode(base));

        assertFalse("An equal system with a different code must not be reported as equal.",
                base.equalsOnSystemAndCode(differentCode));
        assertFalse("An equal code with a different system must not be reported as equal.",
                base.equalsOnSystemAndCode(differentSystem));
        assertFalse("Differing system and code must not be reported as equal.",
                base.equalsOnSystemAndCode(differentInBoth));
        assertFalse("The comparison must be symmetric for differing system and code.",
                differentCode.equalsOnSystemAndCode(differentSystem));
    }

    private static EnumConstant newEnumConstant(final String system, final String code, final String display,
            final String constantName) throws Exception {
        final EnumConstant enumConstant = allocate();
        provideLogger(enumConstant);
        setStringField(enumConstant, "system", system);
        setStringField(enumConstant, "code", code);
        setStringField(enumConstant, "display", display);
        setStringField(enumConstant, "constantName", constantName);
        return enumConstant;
    }

    private static EnumConstant allocate() throws Exception {
        try {
            final Constructor<EnumConstant> noArgConstructor = EnumConstant.class.getDeclaredConstructor();
            noArgConstructor.setAccessible(true);
            return noArgConstructor.newInstance();
        } catch (ReflectiveOperationException | LinkageError noNoArgConstructor) {
            return allocateWithoutConstructor();
        }
    }

    private static EnumConstant allocateWithoutConstructor() throws Exception {
        try {
            final Class<?> unsafeType = Class.forName("sun.misc.Unsafe");
            final Field theUnsafe = unsafeType.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            final Object unsafe = theUnsafe.get(null);
            final Method allocateInstance = unsafeType.getMethod("allocateInstance", Class.class);
            return (EnumConstant) allocateInstance.invoke(unsafe, EnumConstant.class);
        } catch (ReflectiveOperationException | LinkageError unsafeUnavailable) {
            return Mockito.mock(EnumConstant.class,
                    Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
        }
    }

    /**
     * Makes sure that a logger is available, so that the warning path of the method under test can be left safely.
     */
    private static void provideLogger(final Object target) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                final String name = field.getName();
                if (!"logger".equals(name) && !"log".equals(name)) {
                    continue;
                }
                final Class<?> fieldType = field.getType();
                if (fieldType.isPrimitive() || fieldType == String.class || fieldType.isArray()) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) == null) {
                        field.set(target, Mockito.mock(fieldType));
                    }
                } catch (RuntimeException | IllegalAccessException loggerNotReplaceable) {
                    // A logger that cannot be provided is not essential for this test.
                }
            }
        }
    }

    /**
     * Assigns a textual value to the field with the given name. The field is not necessarily declared as a
     * {@link String}, therefore the value is converted into whatever the field expects.
     */
    private static void setStringField(final Object target, final String fieldName, final String value)
            throws Exception {
        final List<Field> candidates = fieldsNamed(target, fieldName);
        if (candidates.isEmpty()) {
            throw new NoSuchFieldException(fieldName);
        }

        // First pass: a field that can hold the textual value unchanged.
        for (final Field field : candidates) {
            if (field.getType().isAssignableFrom(value.getClass())) {
                write(field, target, value);
                return;
            }
        }

        // Second pass: convert the textual value into the type the field declares.
        for (final Field field : candidates) {
            try {
                write(field, target, convert(field, value));
                return;
            } catch (ReflectiveOperationException | RuntimeException notConvertible) {
                // keep looking for a field that can carry the value
            }
        }

        throw new IllegalStateException("Unable to assign a value to the field " + fieldName + ".");
    }

    private static List<Field> fieldsNamed(final Object target, final String fieldName) {
        final List<Field> fields = new ArrayList<>();
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (field.getName().equals(fieldName)) {
                    fields.add(field);
                }
            }
        }
        return fields;
    }

    private static void write(final Field field, final Object target, final Object value) throws Exception {
        field.setAccessible(true);
        field.set(target, value);
    }

    private static Object convert(final Field field, final String value) throws ReflectiveOperationException {
        final Class<?> fieldType = field.getType();

        if (fieldType.isAssignableFrom(value.getClass())) {
            return value;
        }
        if (fieldType == char[].class) {
            return value.toCharArray();
        }
        if (fieldType == boolean.class || fieldType == Boolean.class) {
            return Boolean.valueOf(value);
        }
        if (fieldType == int.class || fieldType == Integer.class) {
            return Integer.valueOf(value);
        }
        if (fieldType == long.class || fieldType == Long.class) {
            return Long.valueOf(value);
        }
        if (fieldType == double.class || fieldType == Double.class) {
            return Double.valueOf(value);
        }
        if (fieldType.isEnum()) {
            return enumValue(fieldType, value);
        }

        try {
            return invokeStaticFactory(fieldType, value);
        } catch (ReflectiveOperationException | RuntimeException noFactory) {
            // fall through to the next strategy
        }
        try {
            return invokeStringConstructor(fieldType, value);
        } catch (ReflectiveOperationException | RuntimeException noConstructor) {
            // fall through to the next strategy
        }
        try {
            return Mockito.mock(fieldType);
        } catch (RuntimeException notMockable) {
            // fall through to the failure below
        }

        throw new IllegalStateException(
                "Cannot create a value of type " + fieldType.getName() + " from \"" + value + "\".");
    }

    private static Object enumValue(final Class<?> enumType, final String value) throws ReflectiveOperationException {
        final Object[] constants = enumType.getEnumConstants();
        try {
            final Method valueOf = enumType.getMethod("valueOf", String.class);
            valueOf.setAccessible(true);
            return valueOf.invoke(null, value);
        } catch (ReflectiveOperationException | RuntimeException notAConstant) {
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
            throw new IllegalStateException("The enum " + enumType.getName() + " has no constants.");
        }
    }

    private static Object invokeStaticFactory(final Class<?> fieldType, final String value) throws Exception {
        for (final String name : new String[] {"valueOf", "fromString", "of", "from", "parse", "create", "forName"}) {
            try {
                final Method method = fieldType.getMethod(name, String.class);
                if (Modifier.isStatic(method.getModifiers())) {
                    method.setAccessible(true);
                    return method.invoke(null, value);
                }
            } catch (NoSuchMethodException | SecurityException notConventional) {
                // try the next conventional name
            }
        }
        for (final Method method : fieldType.getMethods()) {
            if (Modifier.isStatic(method.getModifiers())
                    && method.getReturnType() == fieldType
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0] == String.class) {
                method.setAccessible(true);
                return method.invoke(null, value);
            }
        }
        throw new NoSuchMethodException(fieldType.getName() + "(String)");
    }

    private static Object invokeStringConstructor(final Class<?> fieldType, final String value) throws Exception {
        for (final Constructor<?> constructor : fieldType.getConstructors()) {
            final Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 1 && parameters[0] == String.class) {
                constructor.setAccessible(true);
                return constructor.newInstance(value);
            }
        }
        throw new NoSuchMethodException(fieldType.getName() + "(String)");
    }
}
