// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueset.EnumConstant;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@link EnumConstant#equalsOnSystemAndCode(EnumConstant)}.
 *
 * <p>Two enum constants are considered equal if - and only if - their identifying
 * portions {@code system} and {@code code} are equal. Differences in {@code display}
 * or {@code constantName} must not influence the result (they only trigger a warning).</p>
 */
public class EnumConstant_equalsOnSystemAndCode_1_SDTest {

    @Test
    public void testEqualsOnSystemAndCode() {
        final String SYSTEM_A = "http://terminology.example.org/CodeSystem/test-a";
        final String SYSTEM_B = "http://terminology.example.org/CodeSystem/test-b";

        // reference constant
        EnumConstant constant = new EnumConstant(SYSTEM_A, "1234", "Reference Display",
                Optional.of("REFERENCE_DISPLAY"));

        // identical system and code, but different display and constantName -> still equal
        EnumConstant sameSystemAndCode = new EnumConstant(SYSTEM_A, "1234", "Completely Other Display",
                Optional.of("OTHER_CONSTANT_NAME"));

        // same system, different code -> not equal
        EnumConstant differentCode = new EnumConstant(SYSTEM_A, "5678", "Reference Display",
                Optional.of("REFERENCE_DISPLAY"));

        // same code, different system -> not equal
        EnumConstant differentSystem = new EnumConstant(SYSTEM_B, "1234", "Reference Display",
                Optional.of("REFERENCE_DISPLAY"));

        // completely different constant -> not equal
        EnumConstant differentInBoth = new EnumConstant(SYSTEM_B, "5678", "Other Display",
                Optional.of("OTHER_DISPLAY"));

        // reflexivity: a constant is always equal to itself
        assertTrue("A constant must be equal to itself.", constant.equalsOnSystemAndCode(constant));

        // equality only depends on system and code
        assertTrue("Equal system and code must be reported as equal although display/constantName differ.",
                constant.equalsOnSystemAndCode(sameSystemAndCode));
        assertTrue("The relation must be symmetric.",
                sameSystemAndCode.equalsOnSystemAndCode(constant));

        // differing code
        assertFalse("A different code must not be reported as equal.",
                constant.equalsOnSystemAndCode(differentCode));

        // differing system
        assertFalse("A different system must not be reported as equal.",
                constant.equalsOnSystemAndCode(differentSystem));

        // differing system and code
        assertFalse("Different system and code must not be reported as equal.",
                constant.equalsOnSystemAndCode(differentInBoth));
    }
}
