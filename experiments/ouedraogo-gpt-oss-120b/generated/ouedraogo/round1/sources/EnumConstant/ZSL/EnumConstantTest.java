package de.fhlintstone.generator.valueset;

import de.fhlintstone.generator.valueset.EnumConstant;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Optional;

/**
 * Unit tests for {@link EnumConstant}.
 *
 * The tests cover:
 * <ul>
 *   <li>Builder creation and default values.</li>
 *   <li>Getter correctness.</li>
 *   <li>Behaviour of {@code equalsOnSystemAndCode} for all relevant scenarios,
 *       including when only the identifying fields match.</li>
 *   <li>Null handling of the method argument.</li>
 * </ul>
 */
public class EnumConstantTest {

    private static final String NAME_A = "CONST_A";
    private static final String NAME_B = "CONST_B";
    private static final String CODE_X = "codeX";
    private static final String CODE_Y = "codeY";
    private static final String SYSTEM_S = "systemS";
    private static final String SYSTEM_T = "systemT";
    private static final String DISPLAY_1 = "Display One";
    private static final String DISPLAY_2 = "Display Two";

    /**
     * Verify that the builder correctly assigns all supplied fields and that
     * the {@code display} field defaults to {@link Optional#empty()} when not set.
     */
    @Test
    public void testBuilderCreatesObjectWithGivenValues() {
        EnumConstant ec = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_X)
                .withSystem(SYSTEM_S)
                .withDisplay(Optional.of(DISPLAY_1))
                .build();

        assertEquals(NAME_A, ec.getConstantName());
        assertEquals(CODE_X, ec.getCode());
        assertEquals(SYSTEM_S, ec.getSystem());
        assertTrue(ec.getDisplay().isPresent());
        assertEquals(DISPLAY_1, ec.getDisplay().get());
    }

    /**
     * When the {@code display} attribute is omitted, the builder should set it
     * to {@link Optional#empty()} (the Lombok default).
     */
    @Test
    public void testDisplayDefaultIsEmpty() {
        EnumConstant ec = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_X)
                .withSystem(SYSTEM_S)
                .build();

        assertEquals(NAME_A, ec.getConstantName());
        assertEquals(CODE_X, ec.getCode());
        assertEquals(SYSTEM_S, ec.getSystem());
        assertNotNull(ec.getDisplay());
        assertFalse(ec.getDisplay().isPresent());
    }

    /**
     * {@code equalsOnSystemAndCode} must return {@code true} when both
     * {@code system} and {@code code} match, irrespective of the other fields.
     */
    @Test
    public void testEqualsOnSystemAndCodeTrueWhenOnlySystemAndCodeMatch() {
        EnumConstant ec1 = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_X)
                .withSystem(SYSTEM_S)
                .withDisplay(Optional.of(DISPLAY_1))
                .build();

        EnumConstant ec2 = EnumConstant.builder()
                .withConstantName(NAME_B)               // different name
                .withCode(CODE_X)                       // same code
                .withSystem(SYSTEM_S)                   // same system
                .withDisplay(Optional.of(DISPLAY_2))    // different display
                .build();

        assertTrue(ec1.equalsOnSystemAndCode(ec2));
        assertTrue(ec2.equalsOnSystemAndCode(ec1));
    }

    /**
     * When all identifying fields match, the method must also return {@code true}.
     */
    @Test
    public void testEqualsOnSystemAndCodeTrueWhenAllFieldsMatch() {
        EnumConstant ec1 = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_X)
                .withSystem(SYSTEM_S)
                .withDisplay(Optional.of(DISPLAY_1))
                .build();

        EnumConstant ec2 = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_X)
                .withSystem(SYSTEM_S)
                .withDisplay(Optional.of(DISPLAY_1))
                .build();

        assertTrue(ec1.equalsOnSystemAndCode(ec2));
    }

    /**
     * Different {@code system} values must cause the comparison to return {@code false}.
     */
    @Test
    public void testEqualsOnSystemAndCodeFalseWhenSystemDiffers() {
        EnumConstant ec1 = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_X)
                .withSystem(SYSTEM_S)
                .build();

        EnumConstant ec2 = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_X)
                .withSystem(SYSTEM_T)   // different system
                .build();

        assertFalse(ec1.equalsOnSystemAndCode(ec2));
    }

    /**
     * Different {@code code} values must cause the comparison to return {@code false}.
     */
    @Test
    public void testEqualsOnSystemAndCodeFalseWhenCodeDiffers() {
        EnumConstant ec1 = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_X)
                .withSystem(SYSTEM_S)
                .build();

        EnumConstant ec2 = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_Y)      // different code
                .withSystem(SYSTEM_S)
                .build();

        assertFalse(ec1.equalsOnSystemAndCode(ec2));
    }

    /**
     * The method should throw a {@link NullPointerException} when the argument is {@code null},
     * because it dereferences the argument without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testEqualsOnSystemAndCodeThrowsOnNullArgument() {
        EnumConstant ec = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_X)
                .withSystem(SYSTEM_S)
                .build();

        ec.equalsOnSystemAndCode(null);
    }

    /**
     * Even when one constant has a present {@code display} and the other has an empty
     * {@code display}, the comparison should be based solely on {@code system} and {@code code}.
     */
    @Test
    public void testEqualsOnSystemAndCodeIgnoresDisplayPresence() {
        EnumConstant ecWithDisplay = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_X)
                .withSystem(SYSTEM_S)
                .withDisplay(Optional.of(DISPLAY_1))
                .build();

        EnumConstant ecWithoutDisplay = EnumConstant.builder()
                .withConstantName(NAME_A)
                .withCode(CODE_X)
                .withSystem(SYSTEM_S)
                // display omitted -> Optional.empty()
                .build();

        assertTrue(ecWithDisplay.equalsOnSystemAndCode(ecWithoutDisplay));
    }
}
