package de.fhlintstone.generator.valueset;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Optional;

/**
 * JUnit‑4 test suite for {@link EnumConstant}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Object construction via the Lombok builder (all fields supplied and default display).</li>
 *   <li>Correct behaviour of {@link EnumConstant#equalsOnSystemAndCode(EnumConstant)} for
 *       matching and non‑matching {@code system}/{@code code} pairs.</li>
 *   <li>Edge‑cases such as {@code null} arguments and differing auxiliary fields that trigger
 *       the warning path.</li>
 * </ul>
 *
 * <p>Only the public API of {@code EnumConstant} and standard JDK classes are used – no mocks
 * or external libraries beyond JUnit‑4 and Hamcrest (which are already on the class‑path).</p>
 */
public class EnumConstantTest {

    /** Helper to create a fully populated {@link EnumConstant}. */
    private EnumConstant createFull(String name, String code, String system, String display) {
        return EnumConstant.builder()
                .withConstantName(name)
                .withCode(code)
                .withSystem(system)
                .withDisplay(Optional.of(display))
                .build();
    }

    /** Helper to create a minimal {@link EnumConstant} (display defaults to {@link Optional#empty()}). */
    private EnumConstant createMinimal(String name, String code, String system) {
        return EnumConstant.builder()
                .withConstantName(name)
                .withCode(code)
                .withSystem(system)
                .build(); // display defaults to Optional.empty()
    }

    /** Verifies that the builder correctly assigns all supplied fields, including a non‑empty display. */
    @Test
    public void testBuilder_AllFieldsProvided() {
        EnumConstant ec = createFull("CONST_A", "codeA", "systemX", "Display A");

        assertEquals("CONST_A", ec.getConstantName());
        assertEquals("codeA", ec.getCode());
        assertEquals("systemX", ec.getSystem());
        assertTrue(ec.getDisplay().isPresent());
        assertEquals("Display A", ec.getDisplay().get());
    }

    /** Verifies that the {@code display} field defaults to {@link Optional#empty()} when not supplied. */
    @Test
    public void testBuilder_DefaultDisplayIsEmpty() {
        EnumConstant ec = createMinimal("CONST_B", "codeB", "systemY");

        assertEquals("CONST_B", ec.getConstantName());
        assertEquals("codeB", ec.getCode());
        assertEquals("systemY", ec.getSystem());
        assertNotNull(ec.getDisplay());
        assertFalse(ec.getDisplay().isPresent());
    }

    /** Two constants with identical {@code system} and {@code code} must be equal on those fields,
     *  even if {@code constantName} and {@code display} differ. */
    @Test
    public void testEqualsOnSystemAndCode_SameSystemAndCode_DifferentOtherFields() {
        EnumConstant ec1 = createFull("CONST_1", "CODE123", "SYS1", "Display One");
        EnumConstant ec2 = createFull("CONST_2", "CODE123", "SYS1", "Display Two");

        // The method should return true (they are equal on system & code)
        assertTrue(ec1.equalsOnSystemAndCode(ec2));
    }

    /** Different {@code system} values -> not equal on system & code. */
    @Test
    public void testEqualsOnSystemAndCode_DifferentSystem() {
        EnumConstant ec1 = createFull("CONST_1", "CODE123", "SYS1", "Display");
        EnumConstant ec2 = createFull("CONST_1", "CODE123", "SYS2", "Display");

        assertFalse(ec1.equalsOnSystemAndCode(ec2));
    }

    /** Different {@code code} values -> not equal on system & code. */
    @Test
    public void testEqualsOnSystemAndCode_DifferentCode() {
        EnumConstant ec1 = createFull("CONST_1", "CODE123", "SYS1", "Display");
        EnumConstant ec2 = createFull("CONST_1", "CODE999", "SYS1", "Display");

        assertFalse(ec1.equalsOnSystemAndCode(ec2));
    }

    /** When {@code other} is {@code null} a {@link NullPointerException} is expected,
     *  because the implementation dereferences {@code other.system}. */
    @Test(expected = NullPointerException.class)
    public void testEqualsOnSystemAndCode_NullArgumentThrowsNPE() {
        EnumConstant ec = createMinimal("CONST", "CODE", "SYS");
        ec.equalsOnSystemAndCode(null);
    }

    /** Identical objects (same reference) must also return true. */
    @Test
    public void testEqualsOnSystemAndCode_SameInstance() {
        EnumConstant ec = createMinimal("CONST", "CODE", "SYS");
        assertTrue(ec.equalsOnSystemAndCode(ec));
    }
}
