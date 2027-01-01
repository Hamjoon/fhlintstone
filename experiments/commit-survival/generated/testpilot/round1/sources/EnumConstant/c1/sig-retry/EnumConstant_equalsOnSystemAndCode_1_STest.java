// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.valueset;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.valueset.EnumConstant;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.generator.valueset.EnumConstant
// public boolean equalsOnSystemAndCode(EnumConstant other)
public class EnumConstant_equalsOnSystemAndCode_1_STest {

    private static final String SYSTEM_A = "http://fhir.de/CodeSystem/bfarm/atc";
    private static final String SYSTEM_B = "http://www.whocc.no/atc";

    private static final String CODE_X = "N04BA";
    private static final String CODE_Y = "N05AB";

    @Test
    public void testEqualsOnSystemAndCode() {
        // reference constant: system A / code X
        EnumConstant constant = new EnumConstant(SYSTEM_A, CODE_X, "Antidepressiva", Optional.of("Antidepressiva"));

        // an object is always equal to itself on system and code
        assertTrue("constant must be equal to itself", constant.equalsOnSystemAndCode(constant));

        // identical system and code, but a different additional attribute (e.g. display/name)
        // -> still equal, because only system and code are taken into account
        EnumConstant sameSystemAndCode = new EnumConstant(SYSTEM_A, CODE_X, "Anderer Text", Optional.of("Anderer Text"));
        assertTrue("same system and code must be equal although the other attribute differs",
                constant.equalsOnSystemAndCode(sameSystemAndCode));
        assertTrue("the comparison must be symmetric",
                sameSystemAndCode.equalsOnSystemAndCode(constant));

        // same system, but a different code -> not equal
        EnumConstant otherCode = new EnumConstant(SYSTEM_A, CODE_Y, "Antidepressiva", Optional.of("Antidepressiva"));
        assertFalse("a different code must not be equal", constant.equalsOnSystemAndCode(otherCode));
        assertFalse("a different code must not be equal (symmetric)",
                otherCode.equalsOnSystemAndCode(constant));

        // same code, but a different system -> not equal
        EnumConstant otherSystem = new EnumConstant(SYSTEM_B, CODE_X, "Antidepressiva", Optional.of("Antidepressiva"));
        assertFalse("a different system must not be equal", constant.equalsOnSystemAndCode(otherSystem));
        assertFalse("a different system must not be equal (symmetric)",
                otherSystem.equalsOnSystemAndCode(constant));

        // both system and code differ -> not equal
        EnumConstant everythingElse = new EnumConstant(SYSTEM_B, CODE_Y, "Anderer Text", Optional.of("Anderer Text"));
        assertFalse("a different system and code must not be equal",
                constant.equalsOnSystemAndCode(everythingElse));
    }
}
