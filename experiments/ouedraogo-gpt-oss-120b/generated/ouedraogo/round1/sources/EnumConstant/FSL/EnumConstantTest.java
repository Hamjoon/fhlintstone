package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueset.EnumConstant;
import org.junit.Test;
import java.util.Optional;
import static org.junit.Assert.*;

public class EnumConstantTest {

    /** Helper to create an EnumConstant with the given fields. */
    private static EnumConstant create(String name, String code, String system, Optional<String> display) {
        EnumConstant.Builder builder = EnumConstant.builder()
                .withConstantName(name)
                .withCode(code)
                .withSystem(system);
        // Lombok's @Builder will ignore a null Optional, so we only set it when present
        if (display != null) {
            builder.withDisplay(display);
        }
        return builder.build();
    }

    @Test
    public void equalsOnSystemAndCode_ReturnsTrueWhenAllFieldsMatch() {
        EnumConstant a = create("CONST_A", "001", "http://example.org/system", Optional.of("Display A"));
        EnumConstant b = create("CONST_A", "001", "http://example.org/system", Optional.of("Display A"));

        assertTrue("Identical constants should be equal on system and code", a.equalsOnSystemAndCode(b));
        assertTrue("Symmetric check should also be true", b.equalsOnSystemAndCode(a));
    }

    @Test
    public void equalsOnSystemAndCode_ReturnsTrueWhenSystemAndCodeMatchButDisplayOrNameDiffer() {
        // Different constantName, same code/system/display
        EnumConstant a = create("CONST_A", "001", "http://example.org/system", Optional.of("Display"));
        EnumConstant b = create("CONST_B", "001", "http://example.org/system", Optional.of("Display"));

        assertTrue("Should be true when only constantName differs", a.equalsOnSystemAndCode(b));

        // Different display, same code/system/constantName
        EnumConstant c = create("CONST_A", "001", "http://example.org/system", Optional.of("Display 1"));
        EnumConstant d = create("CONST_A", "001", "http://example.org/system", Optional.of("Display 2"));

        assertTrue("Should be true when only display differs", c.equalsOnSystemAndCode(d));

        // One has empty display, the other has a value
        EnumConstant e = create("CONST_A", "001", "http://example.org/system", Optional.empty());
        EnumConstant f = create("CONST_A", "001", "http://example.org/system", Optional.of("Display"));

        assertTrue("Should be true when one display is empty and the other is present", e.equalsOnSystemAndCode(f));
    }

    @Test
    public void equalsOnSystemAndCode_ReturnsFalseWhenSystemDiffers() {
        EnumConstant a = create("CONST", "001", "http://example.org/system1", Optional.empty());
        EnumConstant b = create("CONST", "001", "http://example.org/system2", Optional.empty());

        assertFalse("Different systems must result in false", a.equalsOnSystemAndCode(b));
    }

    @Test
    public void equalsOnSystemAndCode_ReturnsFalseWhenCodeDiffers() {
        EnumConstant a = create("CONST", "001", "http://example.org/system", Optional.empty());
        EnumConstant b = create("CONST", "002", "http://example.org/system", Optional.empty());

        assertFalse("Different codes must result in false", a.equalsOnSystemAndCode(b));
    }

    @Test(expected = NullPointerException.class)
    public void equalsOnSystemAndCode_NullArgumentThrowsNPE() {
        EnumConstant a = create("CONST", "001", "http://example.org/system", Optional.empty());
        // This should throw NPE because the method dereferences 'other' without a null check
        a.equalsOnSystemAndCode(null);
    }

    @Test
    public void builder_DefaultDisplayIsEmptyOptional() {
        EnumConstant constant = EnumConstant.builder()
                .withConstantName("CONST")
                .withCode("001")
                .withSystem("http://example.org/system")
                .build();

        assertNotNull("Display Optional must never be null", constant.getDisplay());
        assertFalse("Default display should be empty", constant.getDisplay().isPresent());
    }

    @Test
    public void builder_AllFieldsProvided() {
        EnumConstant constant = EnumConstant.builder()
                .withConstantName("CONST")
                .withCode("001")
                .withSystem("http://example.org/system")
                .withDisplay(Optional.of("My Display"))
                .build();

        assertEquals("CONST", constant.getConstantName());
        assertEquals("001", constant.getCode());
        assertEquals("http://example.org/system", constant.getSystem());
        assertTrue("Display should be present", constant.getDisplay().isPresent());
        assertEquals("My Display", constant.getDisplay().get());
    }
}
