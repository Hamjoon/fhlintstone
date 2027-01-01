// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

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
// public boolean equalsOnSystemAndCode(EnumConstant other) {
//         final var equalOnSystemAndCode = this.system.equals(other.system) && this.code.equals(other.code);
//         if (equalOnSystemAndCode
//                 && (!this.display.equals(other.display) || !this.constantName.equals(other.constantName))) {
//             logger.warn(
//                     "EnumConstant {} and EnumConstant {} equal in system and code but differ in display or constantName",
//                     this,
//                     other);
//         }
//         return equalOnSystemAndCode;
//     }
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
        } catch (NoSuchMethodException noNoArgConstructor) {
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

    private static void setStringField(final Object target, final String fieldName, final String value)
            throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                final Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                if (!field.getType().isAssignableFrom(value.getClass())) {
                    throw new IllegalStateException(
                            "Field " + type.getName() + "#" + fieldName + " is not a character sequence.");
                }
                field.set(target, value);
                return;
            } catch (NoSuchFieldException notDeclaredHere) {
                // keep looking in the next type of the hierarchy
            }
        }
        throw new NoSuchFieldException(fieldName);
    }
}
