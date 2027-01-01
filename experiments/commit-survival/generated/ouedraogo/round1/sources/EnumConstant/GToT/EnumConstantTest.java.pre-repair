package de.fhlintstone.generator.valueset;

import java.util.Optional;

import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit 4 test suite for {@link EnumConstant}.
 *
 * <p>Covers the generated builder/getter API ({@code @Builder}, {@code @Getter}),
 * the hand written {@code equalsOnSystemAndCode(..)} contract including its
 * warning branch and its {@link NullPointerException} behaviour, and the
 * generated value semantics ({@code equals}, {@code hashCode}, {@code toString}).</p>
 *
 * <p>No mocks are used: {@link EnumConstant} is a concrete immutable value object
 * that is instantiated through its generated factory method.</p>
 */
public class EnumConstantTest {

    private static final String SYSTEM = "http://terminology.hl7.org/CodeSystem/v2-0001";
    private static final String OTHER_SYSTEM = "http://terminology.hl7.org/CodeSystem/v3-ActCode";
    private static final String CODE = "A";
    private static final String OTHER_CODE = "B";
    private static final String CONSTANT_NAME = "CODE_A";
    private static final String OTHER_CONSTANT_NAME = "CODE_B";
    private static final String DISPLAY = "Display A";
    private static final String OTHER_DISPLAY = "Display B";

    // ----------------------------------------------------------------------------------
    // helpers
    // ----------------------------------------------------------------------------------

    /** Builds a constant without any display text (exercises {@code @Builder.Default}). */
    private static EnumConstant constant(String constantName, String code, String system) {
        return EnumConstant.builder()
                .withConstantName(constantName)
                .withCode(code)
                .withSystem(system)
                .build();
    }

    /** Builds a constant with an explicit display container. */
    private static EnumConstant constant(String constantName, String code, String system,
                                         Optional<String> display) {
        return EnumConstant.builder()
                .withConstantName(constantName)
                .withCode(code)
                .withSystem(system)
                .withDisplay(display)
                .build();
    }

    /** A fully populated, representative instance. */
    private static EnumConstant sample() {
        return constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));
    }

    // ----------------------------------------------------------------------------------
    // builder() / withXxx(..) / build()
    // ----------------------------------------------------------------------------------

    @Test
    public void builderCreatesPopulatedInstance() {
        EnumConstant constant = sample();

        assertNotNull("builder() must never return null", constant);
        assertEquals(CONSTANT_NAME, constant.getConstantName());
        assertEquals(CODE, constant.getCode());
        assertEquals(SYSTEM, constant.getSystem());
        assertEquals(Optional.of(DISPLAY), constant.getDisplay());
    }

    @Test
    public void builderCanBeReusedAndBuiltInstancesAreSnapshots() {
        EnumConstant.EnumConstantBuilder builder = EnumConstant.builder()
                .withConstantName(CONSTANT_NAME)
                .withCode(CODE)
                .withSystem(SYSTEM);

        EnumConstant first = builder.build();
        EnumConstant second = builder.withCode(OTHER_CODE).build();

        assertEquals("the first built instance must not be mutated", CODE, first.getCode());
        assertEquals(OTHER_CODE, second.getCode());
        assertNotEquals(first, second);
    }

    @Test
    public void builderPerformsNoValidationOnNullValues() {
        EnumConstant broken = constant(null, null, null);

        assertNull(broken.getConstantName());
        assertNull(broken.getCode());
        assertNull(broken.getSystem());
        assertFalse("display must fall back to the builder default", broken.getDisplay().isPresent());
    }

    // ----------------------------------------------------------------------------------
    // getters
    // ----------------------------------------------------------------------------------

    @Test
    public void gettersReturnTheValuesSuppliedToTheBuilder() {
        EnumConstant constant = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));

        assertEquals(CONSTANT_NAME, constant.getConstantName());
        assertEquals(CODE, constant.getCode());
        assertEquals(SYSTEM, constant.getSystem());
        assertTrue(constant.getDisplay().isPresent());
        assertEquals(DISPLAY, constant.getDisplay().get());
    }

    @Test
    public void displayDefaultsToEmptyOptionalWhenNotProvided() {
        EnumConstant constant = constant(CONSTANT_NAME, CODE, SYSTEM);

        assertNotNull("getDisplay() must never return null", constant.getDisplay());
        assertFalse(constant.getDisplay().isPresent());
        assertThat(constant.getDisplay(), Matchers.equalTo(Optional.<String>empty()));
    }

    @Test
    public void gettersAreStableAcrossRepeatedCalls() {
        EnumConstant constant = sample();

        assertSame(constant.getDisplay(), constant.getDisplay());
        assertEquals(CONSTANT_NAME, constant.getConstantName());
        assertEquals(CODE, constant.getCode());
        assertEquals(SYSTEM, constant.getSystem());
    }

    // ----------------------------------------------------------------------------------
    // equalsOnSystemAndCode(..) - typical use cases
    // ----------------------------------------------------------------------------------

    @Test
    public void equalsOnSystemAndCodeReturnsTrueForEqualSystemAndCode() {
        EnumConstant left = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));
        EnumConstant right = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));

        assertTrue(left.equalsOnSystemAndCode(right));
        assertThat(left.equalsOnSystemAndCode(right), Matchers.is(true));
    }

    @Test
    public void equalsOnSystemAndCodeIsReflexive() {
        EnumConstant constant = sample();

        assertTrue(constant.equalsOnSystemAndCode(constant));
    }

    @Test
    public void equalsOnSystemAndCodeIsSymmetric() {
        EnumConstant left = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));
        EnumConstant right = constant(OTHER_CONSTANT_NAME, CODE, SYSTEM, Optional.of(OTHER_DISPLAY));

        assertEquals(left.equalsOnSystemAndCode(right), right.equalsOnSystemAndCode(left));
    }

    @Test
    public void equalsOnSystemAndCodeReturnsTrueWhenOnlyDisplayDiffers() {
        EnumConstant left = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));
        EnumConstant right = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(OTHER_DISPLAY));

        // the warn branch is executed, the result stays true and nothing is thrown
        assertTrue(left.equalsOnSystemAndCode(right));
        assertTrue(right.equalsOnSystemAndCode(left));
    }

    @Test
    public void equalsOnSystemAndCodeReturnsTrueWhenOnlyConstantNameDiffers() {
        EnumConstant left = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));
        EnumConstant right = constant(OTHER_CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));

        assertTrue(left.equalsOnSystemAndCode(right));
    }

    @Test
    public void equalsOnSystemAndCodeIgnoresMissingDisplay() {
        EnumConstant withoutDisplay = constant(CONSTANT_NAME, CODE, SYSTEM);
        EnumConstant withDisplay = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));

        assertTrue(withoutDisplay.equalsOnSystemAndCode(withDisplay));
        assertTrue(withDisplay.equalsOnSystemAndCode(withoutDisplay));
    }

    @Test
    public void equalsOnSystemAndCodeReturnsFalseWhenCodeDiffers() {
        EnumConstant left = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));
        EnumConstant right = constant(CONSTANT_NAME, OTHER_CODE, SYSTEM, Optional.of(DISPLAY));

        assertFalse(left.equalsOnSystemAndCode(right));
    }

    @Test
    public void equalsOnSystemAndCodeReturnsFalseWhenSystemDiffers() {
        EnumConstant left = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));
        EnumConstant right = constant(CONSTANT_NAME, CODE, OTHER_SYSTEM, Optional.of(DISPLAY));

        assertFalse(left.equalsOnSystemAndCode(right));
    }

    @Test
    public void equalsOnSystemAndCodeReturnsFalseWhenBothDiffer() {
        EnumConstant left = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));
        EnumConstant right = constant(OTHER_CONSTANT_NAME, OTHER_CODE, OTHER_SYSTEM, Optional.of(OTHER_DISPLAY));

        assertFalse(left.equalsOnSystemAndCode(right));
    }

    // ----------------------------------------------------------------------------------
    // equalsOnSystemAndCode(..) - boundary values
    // ----------------------------------------------------------------------------------

    @Test
    public void equalsOnSystemAndCodeComparesCaseSensitively() {
        EnumConstant upper = constant(CONSTANT_NAME, "CODE", SYSTEM);
        EnumConstant lower = constant(CONSTANT_NAME, "code", SYSTEM);

        assertFalse(upper.equalsOnSystemAndCode(lower));
        assertFalse(lower.equalsOnSystemAndCode(upper));
    }

    @Test
    public void equalsOnSystemAndCodeTreatsEmptyStringsAsEqual() {
        EnumConstant left = constant("", "", "");
        EnumConstant right = constant("", "", "");

        assertTrue(left.equalsOnSystemAndCode(right));
    }

    @Test
    public void equalsOnSystemAndCodeDistinguishesEmptyFromNonEmpty() {
        EnumConstant empty = constant(CONSTANT_NAME, "", SYSTEM);
        EnumConstant filled = constant(CONSTANT_NAME, CODE, SYSTEM);

        assertFalse(empty.equalsOnSystemAndCode(filled));
    }

    // ----------------------------------------------------------------------------------
    // equalsOnSystemAndCode(..) - error scenarios (NullPointerException paths)
    // ----------------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void equalsOnSystemAndCodeThrowsWhenOtherIsNull() {
        sample().equalsOnSystemAndCode(null);
    }

    @Test(expected = NullPointerException.class)
    public void equalsOnSystemAndCodeThrowsWhenOwnSystemIsNull() {
        EnumConstant broken = constant(CONSTANT_NAME, CODE, null);

        assertNull(broken.getSystem());
        broken.equalsOnSystemAndCode(sample());
    }

    @Test(expected = NullPointerException.class)
    public void equalsOnSystemAndCodeThrowsWhenOwnCodeIsNullAndSystemsMatch() {
        EnumConstant broken = constant(CONSTANT_NAME, null, SYSTEM);

        assertNull(broken.getCode());
        broken.equalsOnSystemAndCode(constant(OTHER_CONSTANT_NAME, OTHER_CODE, SYSTEM));
    }

    @Test(expected = NullPointerException.class)
    public void equalsOnSystemAndCodeThrowsWhenConstantNameIsNull() {
        EnumConstant broken = constant(null, CODE, SYSTEM);
        EnumConstant intact = constant(CONSTANT_NAME, CODE, SYSTEM);

        assertNull(broken.getConstantName());
        broken.equalsOnSystemAndCode(intact);
    }

    @Test(expected = NullPointerException.class)
    public void equalsOnSystemAndCodeThrowsWhenDisplayContainerIsNull() {
        EnumConstant left = constant(CONSTANT_NAME, CODE, SYSTEM, (Optional<String>) null);
        EnumConstant right = constant(CONSTANT_NAME, CODE, SYSTEM, (Optional<String>) null);

        left.equalsOnSystemAndCode(right);
    }

    // ----------------------------------------------------------------------------------
    // equalsOnSystemAndCode(..) - short circuiting behaviour
    // ----------------------------------------------------------------------------------

    @Test
    public void equalsOnSystemAndCodeNeverTouchesCodeWhenSystemsDiffer() {
        EnumConstant left = constant(CONSTANT_NAME, null, SYSTEM);
        EnumConstant right = constant(OTHER_CONSTANT_NAME, OTHER_CODE, OTHER_SYSTEM);

        assertNull(left.getCode());
        assertFalse("differing systems must short circuit the code comparison",
                left.equalsOnSystemAndCode(right));
    }

    @Test
    public void equalsOnSystemAndCodeNeverTouchesDisplayWhenSystemOrCodeDiffer() {
        EnumConstant left = constant(CONSTANT_NAME, CODE, SYSTEM, (Optional<String>) null);
        EnumConstant right = constant(CONSTANT_NAME, OTHER_CODE, SYSTEM, (Optional<String>) null);

        assertFalse(left.equalsOnSystemAndCode(right));
    }

    // ----------------------------------------------------------------------------------
    // equals / hashCode (value semantics of @EqualsAndHashCode)
    // ----------------------------------------------------------------------------------

    @Test
    public void equalsIsReflexiveAndConsistentWithHashCode() {
        EnumConstant constant = sample();

        assertEquals(constant, constant);
        assertEquals(constant.hashCode(), constant.hashCode());
    }

    @Test
    public void equalsRecognisesStructurallyIdenticalConstants() {
        EnumConstant left = sample();
        EnumConstant right = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));

        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
    }

    @Test
    public void equalsRejectsNullAndForeignTypes() {
        EnumConstant constant = sample();

        assertFalse(constant.equals(null));
        assertNotEquals(constant, null);
        assertFalse(constant.equals("EnumConstant"));
        assertFalse(constant.equals(new Object()));
    }

    @Test
    public void equalsDetectsADifferenceInEverySingleField() {
        EnumConstant base = sample();

        assertNotEquals(base, constant(OTHER_CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY)));
        assertNotEquals(base, constant(CONSTANT_NAME, OTHER_CODE, SYSTEM, Optional.of(DISPLAY)));
        assertNotEquals(base, constant(CONSTANT_NAME, CODE, OTHER_SYSTEM, Optional.of(DISPLAY)));
        assertNotEquals(base, constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(OTHER_DISPLAY)));
        assertNotEquals(base, constant(CONSTANT_NAME, CODE, SYSTEM, Optional.empty()));
    }

    @Test
    public void constantsMayShareSystemAndCodeAndStillBeUnequal() {
        EnumConstant left = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));
        EnumConstant right = constant(OTHER_CONSTANT_NAME, CODE, SYSTEM, Optional.of(OTHER_DISPLAY));

        assertTrue("identifying parts match", left.equalsOnSystemAndCode(right));
        assertNotEquals("full value equality also covers display and constantName", left, right);
    }

    // ----------------------------------------------------------------------------------
    // toString (@ToString)
    // ----------------------------------------------------------------------------------

    @Test
    public void toStringMentionsClassAndAllFields() {
        String rendered = sample().toString();

        assertThat(rendered, Matchers.startsWith("EnumConstant("));
        assertThat(rendered, Matchers.containsString("constantName=" + CONSTANT_NAME));
        assertThat(rendered, Matchers.containsString("code=" + CODE));
        assertThat(rendered, Matchers.containsString("system=" + SYSTEM));
        assertThat(rendered, Matchers.containsString("display=" + Optional.of(DISPLAY)));
    }

    @Test
    public void toStringRendersEmptyDisplay() {
        String rendered = constant(CONSTANT_NAME, CODE, SYSTEM).toString();

        assertThat(rendered, Matchers.containsString("display=" + Optional.empty()));
        assertThat(rendered, Matchers.containsString("code=" + CODE));
    }
}
