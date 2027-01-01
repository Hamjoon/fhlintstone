package de.fhlintstone.generator.valueset;

import java.util.Optional;

import de.fhlintstone.generator.valueset.EnumConstant;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Tests for {@link EnumConstant}.
 *
 * <p>Nothing is mocked: every instance under test is produced through the
 * Lombok generated builder ({@code EnumConstant.builder()} with the
 * {@code with} setter prefix).
 */
public class EnumConstantTest {

    private static final String CONSTANT_NAME = "ACTIVE";
    private static final String CODE = "active";
    private static final String SYSTEM = "http://hl7.org/fhir/publication-status";
    private static final String DISPLAY = "Active";

    private static final String OTHER_CONSTANT_NAME = "PUBLISHED";
    private static final String OTHER_CODE = "published";
    private static final String OTHER_SYSTEM = "http://fhlintstone.example.org/publication-status";

    // ------------------------------------------------------------------ helpers

    private static EnumConstant constant(final String constantName,
                                         final String code,
                                         final String system,
                                         final Optional<String> display) {
        return EnumConstant.builder()
                .withConstantName(constantName)
                .withCode(code)
                .withSystem(system)
                .withDisplay(display)
                .build();
    }

    private static EnumConstant active() {
        return constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY));
    }

    private static EnumConstant activeWithoutDisplay() {
        return EnumConstant.builder()
                .withConstantName(CONSTANT_NAME)
                .withCode(CODE)
                .withSystem(SYSTEM)
                .build();
    }

    // ------------------------------------------------------- builder + getters

    @Test
    public void builderMapsEverySetterOntoTheCorrespondingGetter() {
        final EnumConstant cut = active();

        assertEquals(CONSTANT_NAME, cut.getConstantName());
        assertEquals(CODE, cut.getCode());
        assertEquals(SYSTEM, cut.getSystem());
        assertThat(cut.getDisplay(), Matchers.is(Optional.of(DISPLAY)));
    }

    @Test
    public void builderKeepsTheVerySameInstancesThatWerePassedIn() {
        final Optional<String> display = Optional.of(DISPLAY);

        final EnumConstant cut = EnumConstant.builder()
                .withConstantName(CONSTANT_NAME)
                .withCode(CODE)
                .withSystem(SYSTEM)
                .withDisplay(display)
                .build();

        assertSame(CONSTANT_NAME, cut.getConstantName());
        assertSame(CODE, cut.getCode());
        assertSame(SYSTEM, cut.getSystem());
        assertSame(display, cut.getDisplay());
    }

    @Test
    public void displayFallsBackToAnEmptyOptionalWhenItIsNotSet() {
        final EnumConstant cut = activeWithoutDisplay();

        assertThat(cut.getDisplay(), Matchers.is(Optional.empty()));
        assertFalse(cut.getDisplay().isPresent());
    }

    @Test
    public void displayAcceptsAnExplicitlyEmptyOptional() {
        final EnumConstant cut = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.empty());

        assertThat(cut.getDisplay(), Matchers.is(Optional.empty()));
        assertFalse(cut.getDisplay().isPresent());
    }

    @Test
    public void gettersAreIndependentForTwoSeparatelyBuiltInstances() {
        final EnumConstant first = active();
        final EnumConstant second = constant(OTHER_CONSTANT_NAME, OTHER_CODE, OTHER_SYSTEM,
                Optional.of("Published"));

        assertEquals(CONSTANT_NAME, first.getConstantName());
        assertEquals(OTHER_CONSTANT_NAME, second.getConstantName());
        assertEquals(CODE, first.getCode());
        assertEquals(OTHER_CODE, second.getCode());
        assertEquals(SYSTEM, first.getSystem());
        assertEquals(OTHER_SYSTEM, second.getSystem());
        assertThat(first.getDisplay(), Matchers.is(Optional.of(DISPLAY)));
        assertThat(second.getDisplay(), Matchers.is(Optional.of("Published")));
    }

    // ------------------------------------------- equals / hashCode (Lombok)

    @Test
    public void twoConstantsWithIdenticalPropertiesAreEqual() {
        final EnumConstant cut = active();
        final EnumConstant twin = active();

        assertEquals(cut, cut);
        assertEquals(cut, twin);
        assertEquals(twin, cut);
        assertEquals(cut.hashCode(), twin.hashCode());
        assertEquals(cut.hashCode(), cut.hashCode());
    }

    @Test
    public void equalsHandlesNullAndForeignTypesGracefully() {
        final EnumConstant cut = active();

        assertNotEquals(cut, null);
        assertNotEquals(cut, "active");
        assertFalse(cut.equals(null));
    }

    @Test
    public void everySinglePropertyTakesPartInEqualsAndHashCode() {
        final EnumConstant cut = active();

        assertNotEquals(cut, constant(OTHER_CONSTANT_NAME, CODE, SYSTEM, Optional.of(DISPLAY)));
        assertNotEquals(cut, constant(CONSTANT_NAME, OTHER_CODE, SYSTEM, Optional.of(DISPLAY)));
        assertNotEquals(cut, constant(CONSTANT_NAME, CODE, OTHER_SYSTEM, Optional.of(DISPLAY)));
        assertNotEquals(cut, constant(CONSTANT_NAME, CODE, SYSTEM, Optional.empty()));
        assertNotEquals(cut, constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of("Other")));
    }

    @Test
    public void constantsWithoutADisplayAreStillComparable() {
        final EnumConstant first = activeWithoutDisplay();
        final EnumConstant second = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.empty());

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertTrue(first.equalsOnSystemAndCode(second));
    }

    // ------------------------------------------------------------ toString

    @Test
    public void toStringListsAllFourProperties() {
        final String representation = active().toString();

        assertThat(representation, Matchers.containsString("EnumConstant"));
        assertThat(representation, Matchers.containsString("constantName=" + CONSTANT_NAME));
        assertThat(representation, Matchers.containsString("code=" + CODE));
        assertThat(representation, Matchers.containsString("system=" + SYSTEM));
        assertThat(representation, Matchers.containsString("display="));
    }

    // ----------------------------------------------- equalsOnSystemAndCode

    @Test
    public void equalsOnSystemAndCodeIsTrueForTwoIdenticalConstants() {
        final EnumConstant cut = active();

        assertTrue(cut.equalsOnSystemAndCode(cut));
        assertTrue(cut.equalsOnSystemAndCode(active()));
        // repeated invocation must not change the outcome
        assertTrue(cut.equalsOnSystemAndCode(active()));
    }

    @Test
    public void equalsOnSystemAndCodeIsTrueWhenOnlyTheDisplayDiffers() {
        final EnumConstant cut = active();
        final EnumConstant other = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.of("Active (deprecated)"));

        // full equality is deliberately *not* the semantics of this method
        assertNotEquals(cut, other);

        assertTrue(cut.equalsOnSystemAndCode(other));
        assertTrue(other.equalsOnSystemAndCode(cut));
    }

    @Test
    public void equalsOnSystemAndCodeIsTrueWhenOnlyTheConstantNameDiffers() {
        final EnumConstant cut = active();
        final EnumConstant other = constant("ACTIVE_ALIAS", CODE, SYSTEM, Optional.of(DISPLAY));

        assertNotEquals(cut, other);
        assertTrue(cut.equalsOnSystemAndCode(other));
        assertTrue(other.equalsOnSystemAndCode(cut));
    }

    @Test
    public void equalsOnSystemAndCodeIsTrueWhenOnlyOneSideCarriesADisplay() {
        final EnumConstant withDisplay = active();
        final EnumConstant withoutDisplay = constant(CONSTANT_NAME, CODE, SYSTEM, Optional.empty());

        assertTrue(withDisplay.equalsOnSystemAndCode(withoutDisplay));
        assertTrue(withoutDisplay.equalsOnSystemAndCode(withDisplay));
    }

    @Test
    public void equalsOnSystemAndCodeIsFalseWhenTheCodeDiffers() {
        final EnumConstant cut = active();
        final EnumConstant other = constant(CONSTANT_NAME, OTHER_CODE, SYSTEM, Optional.of(DISPLAY));

        assertFalse(cut.equalsOnSystemAndCode(other));
        assertFalse(other.equalsOnSystemAndCode(cut));
    }

    @Test
    public void equalsOnSystemAndCodeIsFalseWhenTheSystemDiffers() {
        final EnumConstant cut = active();
        final EnumConstant other = constant(CONSTANT_NAME, CODE, OTHER_SYSTEM, Optional.of(DISPLAY));

        assertFalse(cut.equalsOnSystemAndCode(other));
        assertFalse(other.equalsOnSystemAndCode(cut));
    }

    @Test
    public void equalsOnSystemAndCodeIsFalseWhenSystemAndCodeBothDiffer() {
        final EnumConstant cut = active();
        final EnumConstant other = constant(OTHER_CONSTANT_NAME, OTHER_CODE, OTHER_SYSTEM,
                Optional.of("Published"));

        assertFalse(cut.equalsOnSystemAndCode(other));
    }

    @Test
    public void equalsOnSystemAndCodeIsFalseWhenTheOtherSystemIsNull() {
        final EnumConstant other = constant(CONSTANT_NAME, CODE, null, Optional.of(DISPLAY));

        // String#equals(null) is false, so no exception is raised here
        assertFalse(active().equalsOnSystemAndCode(other));
    }

    @Test
    public void equalsOnSystemAndCodeFailsWhenTheOwnSystemIsMissing() {
        final EnumConstant cut = constant(CONSTANT_NAME, CODE, null, Optional.of(DISPLAY));

        try {
            cut.equalsOnSystemAndCode(active());
            fail("Expected a NullPointerException because the receiver has no system.");
        } catch (final NullPointerException expected) {
            // expected: this.system is dereferenced without a null check
        }
    }

    @Test
    public void equalsOnSystemAndCodeFailsWhenTheOtherConstantIsNull() {
        try {
            active().equalsOnSystemAndCode(null);
            fail("Expected a NullPointerException for a null argument.");
        } catch (final NullPointerException expected) {
            // expected: other.system is dereferenced without a null check
        }
    }
}
