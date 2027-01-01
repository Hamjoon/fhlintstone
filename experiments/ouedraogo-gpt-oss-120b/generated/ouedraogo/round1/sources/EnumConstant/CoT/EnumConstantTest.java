package de.fhlintstone.generator.valueset;

import org.junit.Test;
import java.util.Optional;
import static org.junit.Assert.*;

public class EnumConstantTest {

    /* ----------------------------------------------------------------------
     * Helper method to build an EnumConstant with the supplied values.
     * ---------------------------------------------------------------------- */
    private EnumConstant build(String constantName,
                               String code,
                               String system,
                               Optional<String> display) {
        // Lombok @Builder creates a builder with the prefix "with"
        EnumConstant.EnumConstantBuilder builder = EnumConstant.builder()
                .withConstantName(constantName)
                .withCode(code)
                .withSystem(system);
        if (display != null) {
            builder.withDisplay(display);
        }
        return builder.build();
    }

    /* --------------------------- Basic functionality --------------------- */

    @Test
    public void testGetters() {
        EnumConstant ec = build("CONST_A", "001", "http://example.org/system",
                Optional.of("Display A"));

        assertEquals("CONST_A", ec.getConstantName());
        assertEquals("001", ec.getCode());
        assertEquals("http://example.org/system", ec.getSystem());
        assertTrue(ec.getDisplay().isPresent());
        assertEquals("Display A", ec.getDisplay().get());
    }

    @Test
    public void testEqualsOnSystemAndCode_TrueSameValues() {
        EnumConstant a = build("CONST_A", "001", "http://example.org/system",
                Optional.of("Display A"));
        EnumConstant b = build("CONST_A", "001", "http://example.org/system",
                Optional.of("Display A"));

        assertTrue(a.equalsOnSystemAndCode(b));
        assertTrue(b.equalsOnSystemAndCode(a));
    }

    @Test
    public void testEqualsOnSystemAndCode_FalseDifferentSystem() {
        EnumConstant a = build("CONST_A", "001", "http://example.org/system1",
                Optional.of("Display"));
        EnumConstant b = build("CONST_A", "001", "http://example.org/system2",
                Optional.of("Display"));

        assertFalse(a.equalsOnSystemAndCode(b));
    }

    @Test
    public void testEqualsOnSystemAndCode_FalseDifferentCode() {
        EnumConstant a = build("CONST_A", "001", "http://example.org/system",
                Optional.of("Display"));
        EnumConstant b = build("CONST_A", "002", "http://example.org/system",
                Optional.of("Display"));

        assertFalse(a.equalsOnSystemAndCode(b));
    }

    @Test
    public void testEqualsOnSystemAndCode_TrueDifferentDisplayOrName() {
        // Same system & code, different display
        EnumConstant a = build("CONST_A", "001", "http://example.org/system",
                Optional.of("Display A"));
        EnumConstant b = build("CONST_A", "001", "http://example.org/system",
                Optional.of("Display B"));
        assertTrue(a.equalsOnSystemAndCode(b));

        // Same system & code, different constantName
        EnumConstant c = build("CONST_X", "001", "http://example.org/system",
                Optional.of("Display A"));
        assertTrue(a.equalsOnSystemAndCode(c));
    }

    @Test
    public void testGetDisplay_EmptyWhenNotProvided() {
        EnumConstant ec = build("CONST_A", "001", "http://example.org/system", null);
        assertNotNull(ec.getDisplay());
        assertFalse(ec.getDisplay().isPresent());
    }

    /* --------------------------- Edge / Exception cases ------------------- */

    @Test(expected = NullPointerException.class)
    public void testEqualsOnSystemAndCode_NullArgument() {
        EnumConstant ec = build("CONST_A", "001", "http://example.org/system", Optional.empty());
        ec.equalsOnSystemAndCode(null); // should NPE
    }

    @Test(expected = NullPointerException.class)
    public void testEqualsOnSystemAndCode_NullSystemInThis() {
        EnumConstant ecWithNullSystem = build("CONST_A", "001", null, Optional.empty());
        EnumConstant other = build("CONST_B", "001", "http://example.org/system", Optional.empty());
        ecWithNullSystem.equalsOnSystemAndCode(other); // NPE when accessing this.system
    }

    @Test(expected = NullPointerException.class)
    public void testEqualsOnSystemAndCode_NullSystemInOther() {
        EnumConstant ec = build("CONST_A", "001", "http://example.org/system", Optional.empty());
        EnumConstant otherWithNullSystem = build("CONST_B", "001", null, Optional.empty());
        ec.equalsOnSystemAndCode(otherWithNullSystem); // NPE when accessing other.system
    }

    @Test
    public void testEqualsOnSystemAndCode_SameInstance() {
        EnumConstant ec = build("CONST_A", "001", "http://example.org/system", Optional.of("Disp"));
        // comparing to itself must be true
        assertTrue(ec.equalsOnSystemAndCode(ec));
    }

    @Test
    public void testEqualsOnSystemAndCode_TrueDifferentDisplay() {
        EnumConstant a = build("CONST_A", "001", "http://example.org/system",
                Optional.of("Display A"));
        EnumConstant b = build("CONST_A", "001", "http://example.org/system",
                Optional.of("Display B"));
        assertTrue(a.equalsOnSystemAndCode(b));
    }

    @Test
    public void testEqualsOnSystemAndCode_TrueDifferentConstantName() {
        EnumConstant a = build("CONST_A", "001", "http://example.org/system",
                Optional.of("Display"));
        EnumConstant b = build("CONST_B", "001", "http://example.org/system",
                Optional.of("Display"));
        assertTrue(a.equalsOnSystemAndCode(b));
    }
}
