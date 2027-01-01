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

// /**
//      * Determines whether two enum constants are equal with regards to the identifying portions system and code.
//      * This method will issue a warning if system and code are equal, but display or constantName are different.
//      * @param other the EnumConstant to compare to
//      * @return <code>true</code> if the two enum constants are equal in system and code
//      */
// de.fhlintstone.generator.valueset.EnumConstant
// public boolean equalsOnSystemAndCode(EnumConstant other)
public class EnumConstant_equalsOnSystemAndCode_1_SBDTest {

    @Test
    public void testEqualsOnSystemAndCode() throws Exception {
        // The identifying (and non identifying) portions read by equalsOnSystemAndCode(..).
        final String[] fieldNames = {"system", "code", "display", "constantName"};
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
            Object instance = null;

            // Try to build a real EnumConstant through one of its constructors.
            for (Constructor<?> constructor : EnumConstant.class.getDeclaredConstructors()) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                boolean usable = true;
                int stringParameter = 0;
                for (int p = 0; p < parameterTypes.length && usable; p++) {
                    if (String.class.equals(parameterTypes[p])) {
                        arguments[p] = fixtures[i][stringParameter++ % fixtures[i].length];
                    } else if (parameterTypes[p] == int.class || parameterTypes[p] == Integer.class) {
                        arguments[p] = Integer.valueOf(0);
                    } else if (parameterTypes[p] == boolean.class) {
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
                    instance = constructor.newInstance(arguments);
                    break;
                } catch (ReflectiveOperationException | RuntimeException notUsable) {
                    instance = null;
                }
            }

            // Fall back to a mock that delegates to the real implementation.
            if (instance == null) {
                instance = Mockito.mock(EnumConstant.class,
                        Mockito.withSettings().defaultAnswer(Mockito.CALLS_REAL_METHODS));
            }

            // Make sure the compared portions carry the fixture values.
            for (int f = 0; f < fieldNames.length; f++) {
                Class<?> declaringClass = instance.getClass();
                while (declaringClass != null) {
                    try {
                        Field field = declaringClass.getDeclaredField(fieldNames[f]);
                        field.setAccessible(true);
                        if (String.class.equals(field.getType())) {
                            field.set(instance, fixtures[i][f]);
                        }
                        break;
                    } catch (NoSuchFieldException noSuchField) {
                        declaringClass = declaringClass.getSuperclass();
                    } catch (RuntimeException | IllegalAccessException inaccessible) {
                        break;
                    }
                }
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
}
