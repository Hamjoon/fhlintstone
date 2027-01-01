// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.valueset.EnumConstant;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

// /**
//      * Determines whether two enum constants are equal with regards to the identifying portions system and code.
//      * This method will issue a warning if system and code are equal, but display or constantName are different.
//      * @param other the EnumConstant to compare to
//      * @return <code>true</code> if the two enum constants are equal in system and code
//      */
// de.fhlintstone.generator.valueset.EnumConstant
// public boolean equalsOnSystemAndCode(EnumConstant other)
public class EnumConstant_equalsOnSystemAndCode_1_SBDTest {

    /** The identifying (and non identifying) portions read by equalsOnSystemAndCode(..). */
    private static final String[] FIELD_NAMES = {"system", "code", "display", "constantName"};

    @Test
    public void testEqualsOnSystemAndCode() throws Exception {
        // {system, code, display, constantName}
        final String[][] fixtures = {
                {"SYSTEM_A", "CODE_1", "Display one", "FIRST"},    // reference constant
                {"SYSTEM_A", "CODE_1", "Another display", "SECOND"}, // same system+code, other display/constantName
                {"SYSTEM_A", "CODE_1", "Display one", "FIRST"},    // completely identical
                {"SYSTEM_A", "CODE_2", "Display two", "THIRD"},    // other code
                {"SYSTEM_B", "CODE_1", "Display one", "FIRST"}     // other system
        };

        EnumConstant[] constants = new EnumConstant[fixtures.length];
        for (int i = 0; i < fixtures.length; i++) {
            Object instance = createInstance(fixtures[i]);

            // Make sure every compared portion carries the fixture value, no matter whether
            // it is stored as a plain String, as an Optional, as a number or as a boolean.
            for (int f = 0; f < FIELD_NAMES.length; f++) {
                assign(instance, FIELD_NAMES[f], fixtures[i][f]);
            }

            constants[i] = (EnumConstant) instance;
        }

        EnumConstant reference = constants[0];

        // Equal system and code are reported as equal, even though display/constantName differ.
        assertTrue("Constants equal in system and code must be reported as equal",
                reference.equalsOnSystemAndCode(constants[1]));
        // Completely identical constants are equal.
        assertTrue("Identical constants must be reported as equal",
                reference.equalsOnSystemAndCode(constants[2]));
        // Reflexivity.
        assertTrue("A constant is always equal to itself",
                reference.equalsOnSystemAndCode(reference));
        // A different code breaks the equality.
        assertFalse("A different code must not be reported as equal",
                reference.equalsOnSystemAndCode(constants[3]));
        // A different system breaks the equality.
        assertFalse("A different system must not be reported as equal",
                reference.equalsOnSystemAndCode(constants[4]));
    }

    /**
     * Builds a real EnumConstant through one of its constructors if possible and falls back to a
     * mock that delegates to the real implementation otherwise.
     */
    private static Object createInstance(String[] fixture) {
        for (Constructor<?> constructor : EnumConstant.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;
            int stringParameter = 0;
            for (int p = 0; p < parameterTypes.length && usable; p++) {
                Class<?> parameterType = parameterTypes[p];
                if (String.class.equals(parameterType)) {
                    arguments[p] = fixture[stringParameter++ % fixture.length];
                } else if (Optional.class.isAssignableFrom(parameterType)) {
                    arguments[p] = Optional.of(fixture[stringParameter++ % fixture.length]);
                } else if (parameterType == int.class || parameterType == Integer.class) {
                    arguments[p] = Integer.valueOf(0);
                } else if (parameterType == boolean.class || parameterType == Boolean.class) {
                    arguments[p] = Boolean.FALSE;
                } else {
                    usable = false;
                }
            }
            if (!usable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException notUsable) {
                // try the next constructor
            }
        }

        return Mockito.mock(EnumConstant.class,
                Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
    }

    /**
     * Writes the fixture value into the given field, converting it to the declared field type.
     * Optional fields (e.g. the display portion) are wrapped into an Optional so that they are
     * never left null.
     */
    private static void assign(Object target, String fieldName, String value) {
        Class<?> declaringClass = target.getClass();
        while (declaringClass != null) {
            Field field;
            try {
                field = declaringClass.getDeclaredField(fieldName);
            } catch (NoSuchFieldException noSuchField) {
                declaringClass = declaringClass.getSuperclass();
                continue;
            }
            try {
                field.setAccessible(true);
                Object converted = convert(value, field.getType());
                if (converted != null || !field.getType().isPrimitive()) {
                    field.set(target, converted);
                }
            } catch (RuntimeException | IllegalAccessException inaccessible) {
                // the field cannot be written - keep whatever value the instance already carries
            }
            return;
        }
    }

    /** Converts the fixture value into a value that fits the given field/parameter type. */
    private static Object convert(String value, Class<?> type) {
        if (String.class.equals(type)) {
            return value;
        }
        if (Optional.class.isAssignableFrom(type)) {
            return Optional.of(value);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type.isEnum()) {
            Object[] enumConstants = type.getEnumConstants();
            return (enumConstants != null && enumConstants.length > 0) ? enumConstants[0] : null;
        }
        return null;
    }
}
