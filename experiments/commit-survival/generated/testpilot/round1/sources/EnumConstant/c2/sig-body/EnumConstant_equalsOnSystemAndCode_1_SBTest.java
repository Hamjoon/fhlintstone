// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueset.EnumConstant;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

// de.fhlintstone.generator.valueset.EnumConstant
// public boolean equalsOnSystemAndCode(EnumConstant other)
public class EnumConstant_equalsOnSystemAndCode_1_SBTest {

    private static final String SYSTEM = "http://terminology.example.org/CodeSystem/test-system";
    private static final String OTHER_SYSTEM = "http://terminology.example.org/CodeSystem/other-system";
    private static final String CODE = "active";
    private static final String OTHER_CODE = "inactive";

    @Test
    public void testEqualsOnSystemAndCode() throws Exception {
        // same system + same code, but different display and constantName
        EnumConstant base = newEnumConstant(SYSTEM, CODE, "Active", "ACTIVE");
        EnumConstant sameSystemAndCode = newEnumConstant(SYSTEM, CODE, "Something else", "SOMETHING_ELSE");

        // different code
        EnumConstant otherCode = newEnumConstant(SYSTEM, OTHER_CODE, "Active", "ACTIVE");

        // different system
        EnumConstant otherSystem = newEnumConstant(OTHER_SYSTEM, CODE, "Active", "ACTIVE");

        // different system and different code
        EnumConstant otherSystemAndCode = newEnumConstant(OTHER_SYSTEM, OTHER_CODE, "Active", "ACTIVE");

        // reflexive: an instance is always equal to itself on system and code
        assertTrue("An EnumConstant must be equal to itself on system and code",
                base.equalsOnSystemAndCode(base));

        // system and code match -> true, even though display/constantName differ
        assertTrue("Equal system and code must be reported as equal",
                base.equalsOnSystemAndCode(sameSystemAndCode));
        assertTrue("The comparison must be symmetric",
                sameSystemAndCode.equalsOnSystemAndCode(base));

        // only the code differs -> false
        assertFalse("A different code must not be equal",
                base.equalsOnSystemAndCode(otherCode));
        assertFalse("A different code must not be equal (symmetric)",
                otherCode.equalsOnSystemAndCode(base));

        // only the system differs -> false
        assertFalse("A different system must not be equal",
                base.equalsOnSystemAndCode(otherSystem));
        assertFalse("A different system must not be equal (symmetric)",
                otherSystem.equalsOnSystemAndCode(base));

        // both differ -> false
        assertFalse("A different system and code must not be equal",
                base.equalsOnSystemAndCode(otherSystemAndCode));
        assertFalse(otherSystemAndCode.equalsOnSystemAndCode(base));

        // sanity check on the fixtures used above
        assertFalse("Fixture sanity: codes must differ", CODE.equals(OTHER_CODE));
        assertFalse("Fixture sanity: systems must differ", SYSTEM.equals(OTHER_SYSTEM));
    }

    /**
     * Creates an EnumConstant with the given values, independent of the exact
     * constructor signature (falls back to field injection if needed).
     */
    private static EnumConstant newEnumConstant(String system, String code, String display, String constantName)
            throws Exception {
        try {
            Constructor<EnumConstant> constructor = EnumConstant.class.getDeclaredConstructor(
                    String.class, String.class, String.class, String.class);
            constructor.setAccessible(true);
            return constructor.newInstance(system, code, display, constantName);
        } catch (NoSuchMethodException ignored) {
            Constructor<EnumConstant> constructor = EnumConstant.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            EnumConstant instance = constructor.newInstance();
            setValue(instance, "system", system);
            setValue(instance, "code", code);
            setValue(instance, "display", display);
            setValue(instance, "constantName", constantName);
            return instance;
        }
    }

    private static void setValue(EnumConstant target, String fieldName, Object value) throws Exception {
        Field field = EnumConstant.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
