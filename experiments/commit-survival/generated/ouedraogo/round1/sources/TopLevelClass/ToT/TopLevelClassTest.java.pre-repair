package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link TopLevelClass}.
 *
 * <p>Note: {@code INestedClass} has neither a public constructor nor a factory method in the
 * available API, and library interfaces/abstract classes must not be mocked or implemented in
 * these tests. Therefore {@code addNestedClass(..)} / {@code getNestedClasses()} are verified
 * along the observable dimensions only: cardinality, duplicate handling, null tolerance,
 * defensive copying, immutability and per-instance isolation.</p>
 */
public class TopLevelClassTest {

    private static final String OUTPUT_PATH = "de/fhlintstone/generated/Patient.java";
    private static final String OTHER_OUTPUT_PATH = "de/fhlintstone/generated/Encounter.java";
    private static final String DESCRIPTION = "The FHIR Patient resource.";

    /**
     * Creates a subject through the Lombok {@code @SuperBuilder(setterPrefix = "with")} builder.
     * The description is always supplied explicitly, because an unset {@code Optional} field
     * would simply remain {@code null}.
     */
    private static TopLevelClass topLevelClass(final String outputPath, final Optional<String> description) {
        return TopLevelClass.builder()
                .withOutputPath(outputPath)
                .withDescription(description)
                .build();
    }

    // ------------------------------------------------------------------
    // getOutputPath()
    // ------------------------------------------------------------------

    @Test
    public void getOutputPathShouldReturnValueProvidedByBuilder() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertEquals(OUTPUT_PATH, underTest.getOutputPath());
    }

    @Test
    public void getOutputPathShouldReturnProvidedValueUnchanged() {
        final String unusualPath = "  ./generated/../out/Patient.x-y_z.java  ";
        final TopLevelClass underTest = topLevelClass(unusualPath, Optional.of(DESCRIPTION));

        assertEquals(unusualPath, underTest.getOutputPath());
    }

    @Test
    public void getOutputPathShouldSupportEmptyString() {
        final TopLevelClass underTest = topLevelClass("", Optional.of(DESCRIPTION));

        assertEquals("", underTest.getOutputPath());
        assertNotNull(underTest.getOutputPath());
    }

    // ------------------------------------------------------------------
    // getDescription()
    // ------------------------------------------------------------------

    @Test
    public void getDescriptionShouldReturnValueProvidedByBuilder() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertEquals(Optional.of(DESCRIPTION), underTest.getDescription());
        assertTrue(underTest.getDescription().isPresent());
        assertEquals(DESCRIPTION, underTest.getDescription().get());
    }

    @Test
    public void getDescriptionShouldReturnEmptyOptionalIfNoneWasProvided() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.empty());

        assertNotNull(underTest.getDescription());
        assertFalse(underTest.getDescription().isPresent());
        assertEquals(Optional.empty(), underTest.getDescription());
    }

    @Test
    public void getDescriptionShouldPreserveEmptyDescriptionText() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(""));

        assertTrue(underTest.getDescription().isPresent());
        assertEquals("", underTest.getDescription().get());
    }

    @Test
    public void getDescriptionShouldPreserveLongDescriptionText() {
        final StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            longText.append("lorem ipsum dolor sit amet ");
        }
        final String description = longText.toString();

        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(description));

        assertEquals(Optional.of(description), underTest.getDescription());
    }

    // ------------------------------------------------------------------
    // getNestedClasses()
    // ------------------------------------------------------------------

    @Test
    public void getNestedClassesShouldBeEmptyForFreshlyCreatedInstance() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        final ImmutableList<INestedClass> nestedClasses = underTest.getNestedClasses();

        assertNotNull(nestedClasses);
        assertThat(nestedClasses, Matchers.hasSize(0));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void getNestedClassesShouldReturnImmutableList() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        underTest.getNestedClasses().add(null);
    }

    @Test
    public void getNestedClassesShouldReturnConsistentContentOnRepeatedCalls() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        underTest.addNestedClass(null);

        assertEquals(underTest.getNestedClasses(), underTest.getNestedClasses());
        assertThat(underTest.getNestedClasses(), Matchers.hasSize(1));
    }

    @Test
    public void getNestedClassesShouldReturnDefensiveCopy() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        // Snapshot taken before any mutation.
        final List<INestedClass> snapshot = underTest.getNestedClasses();

        underTest.addNestedClass(null);
        underTest.addNestedClass(null);

        // The previously handed out list must not see later mutations.
        assertThat(snapshot, Matchers.hasSize(0));
        assertThat(underTest.getNestedClasses(), Matchers.hasSize(2));
    }

    // ------------------------------------------------------------------
    // addNestedClass(..)
    // ------------------------------------------------------------------

    @Test
    public void addNestedClassShouldAppendEveryInvocationIncludingDuplicates() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        underTest.addNestedClass(null);
        underTest.addNestedClass(null);
        underTest.addNestedClass(null);

        assertThat(underTest.getNestedClasses(), Matchers.hasSize(3));
    }

    @Test
    public void addNestedClassShouldGrowListStepByStep() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        for (int i = 1; i <= 5; i++) {
            underTest.addNestedClass(null);
            assertThat(underTest.getNestedClasses(), Matchers.hasSize(i));
        }
    }

    @Test
    public void addNestedClassShouldTolerateNullArgument() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        underTest.addNestedClass(null);

        final ImmutableList<INestedClass> nestedClasses = underTest.getNestedClasses();
        assertThat(nestedClasses, Matchers.hasSize(1));
        assertTrue(nestedClasses.contains(null));
    }

    @Test
    public void addNestedClassShouldOnlyAffectTheReceivingInstance() {
        final TopLevelClass first = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final TopLevelClass second = topLevelClass(OTHER_OUTPUT_PATH, Optional.of("The FHIR Encounter resource."));

        first.addNestedClass(null);

        assertThat(first.getNestedClasses(), Matchers.hasSize(1));
        assertThat(second.getNestedClasses(), Matchers.hasSize(0));
    }

    // ------------------------------------------------------------------
    // Interface contract, equals(..) and hashCode()
    // ------------------------------------------------------------------

    @Test
    public void topLevelClassShouldFulfilITopLevelClassContract() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertTrue(underTest instanceof ITopLevelClass);

        final ITopLevelClass asInterface = underTest;
        assertEquals(OUTPUT_PATH, asInterface.getOutputPath());
        assertEquals(Optional.of(DESCRIPTION), asInterface.getDescription());
        assertThat(asInterface.getNestedClasses(), Matchers.hasSize(0));
    }

    @Test
    public void equalsShouldBeReflexiveAndHashCodeShouldBeStable() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertEquals(underTest, underTest);
        assertEquals(underTest.hashCode(), underTest.hashCode());
    }

    @Test
    public void equalsShouldRejectNullAndForeignObjects() {
        final TopLevelClass underTest = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertFalse(underTest.equals(null));
        assertNotEquals(underTest, null);
        assertNotEquals(underTest, new Object());
    }

    @Test
    public void equalsShouldDistinguishInstancesByOutputPath() {
        final TopLevelClass left = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final TopLevelClass right = topLevelClass(OTHER_OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertNotEquals(left, right);
        assertNotEquals(right, left);
    }

    @Test
    public void equalsShouldDistinguishInstancesByDescription() {
        final TopLevelClass left = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));
        final TopLevelClass right = topLevelClass(OUTPUT_PATH, Optional.of("Something else."));

        assertNotEquals(left, right);
    }

    @Test
    public void equalsShouldDistinguishInstancesByEmptyVersusPresentDescription() {
        final TopLevelClass withoutDescription = topLevelClass(OUTPUT_PATH, Optional.empty());
        final TopLevelClass withDescription = topLevelClass(OUTPUT_PATH, Optional.of(DESCRIPTION));

        assertNotEquals(withoutDescription, withDescription);
        assertNotEquals(withDescription, withoutDescription);
    }
}
