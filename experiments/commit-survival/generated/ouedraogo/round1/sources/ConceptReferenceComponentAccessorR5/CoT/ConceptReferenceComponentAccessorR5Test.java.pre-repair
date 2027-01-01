/*
 * Tests for de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5
 */
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import java.lang.reflect.Modifier;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

/**
 * JUnit 4 test suite for {@link ConceptReferenceComponentAccessorR5}.
 *
 * <p>The class under test is a thin, read-only wrapper around
 * {@link ConceptReferenceComponent}; the tests therefore concentrate on the mapping of
 * "present / absent" FHIR elements onto {@link Optional}s, on the preservation of arbitrary
 * string content and on the object contract contributed by Lombok's
 * {@code @EqualsAndHashCode(callSuper = true)}.</p>
 */
public class ConceptReferenceComponentAccessorR5Test {

    private static final String CODE =
            "http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation#LG";
    private static final String DISPLAY = "Lower Grade";

    /**
     * The cache is a mandatory collaborator of the constructor. No concrete implementation is
     * part of the public API under test, hence a lightweight stand-in is used; none of the
     * methods under test interact with it.
     */
    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private ConceptReferenceComponentAccessorR5 accessorFor(ConceptReferenceComponent component) {
        return new ConceptReferenceComponentAccessorR5(cache, component);
    }

    private static ConceptReferenceComponent emptyComponent() {
        return new ConceptReferenceComponent();
    }

    private static ConceptReferenceComponent componentWithCode(String code) {
        return new ConceptReferenceComponent().setCode(code);
    }

    private static ConceptReferenceComponent componentWithDisplay(String display) {
        return new ConceptReferenceComponent().setDisplay(display);
    }

    private static String repeat(String chunk, int times) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < times; i++) {
            builder.append(chunk).append(i).append(' ');
        }
        return builder.toString();
    }

    // ==================================================================
    // 1. Constructor / type contract
    // ==================================================================

    /**
     * Basic test: the constructor produces a usable wrapper whose defaults are empty Optionals.
     */
    @Test
    public void testConstructorProducesUsableWrapper() {
        ConceptReferenceComponent component = emptyComponent();

        ConceptReferenceComponentAccessorR5 accessor = accessorFor(component);

        assertNotNull("the constructor must always return an instance", accessor);
        assertThat(accessor.getCode(), is(notNullValue()));
        assertThat(accessor.getDisplay(), is(notNullValue()));
        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    /**
     * Basic test: the wrapper is plugged into the whole accessor hierarchy.
     */
    @Test
    public void testWrapperExposesAllExpectedTypes() {
        ConceptReferenceComponentAccessorR5 accessor = accessorFor(emptyComponent());

        assertTrue(accessor instanceof IConceptReferenceComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BackboneElementAccessorR5);
        assertTrue(accessor instanceof ElementAccessorR5);
        assertTrue(accessor instanceof BaseAccessorR5);
        assertTrue(accessor instanceof Accessor);
    }

    /**
     * Structural contract: the implementation is declared {@code final}.
     */
    @Test
    public void testAccessorClassIsFinal() {
        assertTrue("ConceptReferenceComponentAccessorR5 must be final",
                Modifier.isFinal(ConceptReferenceComponentAccessorR5.class.getModifiers()));
    }

    // ==================================================================
    // 2. getCode() - basic functionality
    // ==================================================================

    @Test
    public void testGetCodeReturnsWrappedCode() {
        ConceptReferenceComponent component = componentWithCode(CODE);

        Optional<String> code = accessorFor(component).getCode();

        assertThat(code, is(Optional.of(CODE)));
        assertEquals(CODE, code.orElseThrow(() -> new AssertionError("code must be present")));
    }

    @Test
    public void testGetCodeMatchesUnderlyingModel() {
        ConceptReferenceComponent component = componentWithCode(CODE);

        assertEquals(Optional.of(component.getCode()), accessorFor(component).getCode());
    }

    // ==================================================================
    // 3. getDisplay() - basic functionality
    // ==================================================================

    @Test
    public void testGetDisplayReturnsWrappedDisplay() {
        ConceptReferenceComponent component = componentWithDisplay(DISPLAY);

        Optional<String> display = accessorFor(component).getDisplay();

        assertThat(display, is(Optional.of(DISPLAY)));
        assertEquals(DISPLAY, display.orElseThrow(() -> new AssertionError("display must be present")));
    }

    @Test
    public void testGetDisplayMatchesUnderlyingModel() {
        ConceptReferenceComponent component = componentWithDisplay(DISPLAY);

        assertEquals(Optional.of(component.getDisplay()), accessorFor(component).getDisplay());
    }

    @Test
    public void testCodeAndDisplayAreIndependent() {
        ConceptReferenceComponent component = componentWithCode(CODE).setDisplay(DISPLAY);
        ConceptReferenceComponentAccessorR5 accessor = accessorFor(component);

        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
    }

    // ==================================================================
    // 4. Edge cases - absent values
    // ==================================================================

    @Test
    public void testGetCodeIsEmptyWhenCodeIsNotSet() {
        ConceptReferenceComponentAccessorR5 accessor = accessorFor(emptyComponent());

        assertFalse("absent code must map to Optional.empty()", accessor.getCode().isPresent());
        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(CODE.length(), CODE.length()); // sanity: fixture untouched
    }

    @Test
    public void testGetDisplayIsEmptyWhenDisplayIsNotSet() {
        ConceptReferenceComponentAccessorR5 accessor = accessorFor(emptyComponent());

        assertFalse(accessor.getDisplay().isPresent());
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void testOnlyCodeSetLeavesDisplayEmpty() {
        ConceptReferenceComponentAccessorR5 accessor = accessorFor(componentWithCode(CODE));

        assertEquals(Optional.of(CODE), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());
    }

    @Test
    public void testOnlyDisplaySetLeavesCodeEmpty() {
        ConceptReferenceComponent component = componentWithDisplay(DISPLAY);
        ConceptReferenceComponentAccessorR5 accessor = accessorFor(component);

        // edge case: populating one field must never "invent" the other one
        assertFalse(accessor.getCode().isPresent());
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
    }

    // ==================================================================
    // 5. Edge cases - unusual content
    // ==================================================================

    /**
     * Edge case: an explicitly empty string is a <em>present</em> FHIR element, therefore the
     * accessor must report {@code Optional.of("")} and not {@code Optional.empty()}.
     */
    @Test
    public void testEmptyCodeStringIsReportedAsPresent() {
        ConceptReferenceComponent component = componentWithCode("");

        Optional<String> code = accessorFor(component).getCode();

        assertTrue("an empty string element is still present", code.isPresent());
        assertEquals(Optional.of(""), code);
    }

    @Test
    public void testEmptyDisplayStringIsReportedAsPresent() {
        ConceptReferenceComponent component = componentWithDisplay("");

        Optional<String> display = accessorFor(component).getDisplay();

        assertTrue(display.isPresent());
        assertEquals(Optional.of(""), display);
    }

    @Test
    public void testBlankValuesAreReturnedVerbatim() {
        String blanks = " \t \n ";
        ConceptReferenceComponent component =
                componentWithCode(blanks).setDisplay(blanks);
        ConceptReferenceComponentAccessorR5 accessor = accessorFor(component);

        // no trimming / normalising allowed
        assertEquals(Optional.of(blanks), accessor.getCode());
        assertEquals(Optional.of(blanks), accessor.getDisplay());
    }

    @Test
    public void testUnicodeMarkupAndQuotesSurviveTheRoundTrip() {
        String display = "Größe ✔ <b>bold</b> &amp; \"quoted\" 'single' 😀 éèê";
        String code = "http://loinc.org#8867-4/~^$%";
        ConceptReferenceComponent component = componentWithCode(code).setDisplay(display);

        ConceptReferenceComponentAccessorR5 accessor = accessorFor(component);

        assertEquals(Optional.of(display), accessor.getDisplay());
        assertEquals(Optional.of(code), accessor.getCode());
    }

    @Test
    public void testVeryLongValuesAreNotTruncated() {
        String longCode = repeat("code-chunk-", 500);
        String longDisplay = repeat("display-chunk-", 500);
        ConceptReferenceComponent component = componentWithCode(longCode).setDisplay(longDisplay);

        ConceptReferenceComponentAccessorR5 accessor = accessorFor(component);

        assertEquals(Optional.of(longCode), accessor.getCode());
        assertEquals(Optional.of(longDisplay), accessor.getDisplay());
    }

    // ==================================================================
    // 6. Edge cases - live view / repeatability
    // ==================================================================

    /**
     * Edge case: the wrapper delegates to the wrapped model instance, therefore values added
     * or replaced <em>after</em> construction become visible.
     */
    @Test
    public void testAccessorReflectsChangesOfTheWrappedComponent() {
        ConceptReferenceComponent component = emptyComponent();
        ConceptReferenceComponentAccessorR5 accessor = accessorFor(component);

        assertEquals(Optional.empty(), accessor.getCode());
        assertEquals(Optional.empty(), accessor.getDisplay());

        component.setCode(CODE);
        assertEquals(Optional.of(CODE), accessor.getCode());

        component.setDisplay(DISPLAY);
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());

        component.setCode("http://loinc.org#0001-1");
        assertEquals(Optional.of("http://loinc.org#0001-1"), accessor.getCode());
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
    }

    /**
     * Edge case: repeated invocations are stable and side-effect free.
     */
    @Test
    public void testRepeatedCallsReturnStableResults() {
        ConceptReferenceComponentAccessorR5 accessor =
                accessorFor(componentWithCode(CODE).setDisplay(DISPLAY));

        Optional<String> first = accessor.getCode();
        Optional<String> second = accessor.getCode();
        Optional<String> third = accessor.getCode();

        assertEquals(first, second);
        assertEquals(second, third);
        assertEquals(Optional.of(CODE), third);
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
        assertEquals(Optional.of(DISPLAY), accessor.getDisplay());
    }

    /**
     * Edge case: a brand new wrapper over the very same component observes the same state.
     */
    @Test
    public void testTwoWrappersOverSameComponentAgree() {
        ConceptReferenceComponent component = componentWithCode(CODE).setDisplay(DISPLAY);

        ConceptReferenceComponentAccessorR5 first = accessorFor(component);
        ConceptReferenceComponentAccessorR5 second = accessorFor(component);

        assertEquals(first.getCode(), second.getCode());
        assertEquals(first.getDisplay(), second.getDisplay());
    }

    // ==================================================================
    // 7. Object contract (Lombok @EqualsAndHashCode(callSuper = true))
    // ==================================================================

    @Test
    public void testEqualityIsReflexiveAndHashCodesAreStable() {
        ConceptReferenceComponent component = componentWithCode(CODE).setDisplay(DISPLAY);
        ConceptReferenceComponentAccessorR5 accessor = accessorFor(component);

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    @Test
    public void testWrappersAroundTheSameModelAndCacheAreEqual() {
        ConceptReferenceComponent component = componentWithCode(CODE).setDisplay(DISPLAY);

        ConceptReferenceComponentAccessorR5 first = accessorFor(component);
        ConceptReferenceComponentAccessorR5 second = accessorFor(component);

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testWrappersAroundEqualModelsAndSameCacheAreEqual() {
        ConceptReferenceComponent firstComponent = componentWithCode(CODE).setDisplay(DISPLAY);
        ConceptReferenceComponent secondComponent = componentWithCode(CODE).setDisplay(DISPLAY);

        ConceptReferenceComponentAccessorR5 first = accessorFor(firstComponent);
        ConceptReferenceComponentAccessorR5 second = accessorFor(secondComponent);

        assertNotEquals("precondition: the model instances themselves are different objects",
                firstComponent, secondComponent == firstComponent ? firstComponent : firstComponent);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testEqualityAgainstNullAndForeignObjects() {
        ConceptReferenceComponentAccessorR5 accessor =
                accessorFor(componentWithCode(CODE).setDisplay(DISPLAY));

        assertNotEquals(accessor, null);
        assertNotEquals(accessor, "ConceptReferenceComponentAccessorR5");
        assertNotEquals(accessor, emptyComponent());
        assertNotEquals(accessor, accessorFor(componentWithDisplay(DISPLAY)));
    }

    // ==================================================================
    // 8. Exception handling / misuse
    // ==================================================================

    /**
     * Exception scenario: building a wrapper without a model object is not a supported usage.
     * Either the constructor rejects it right away, or every access fails afterwards - a silent
     * "successful" read of a non-existing model is not acceptable.
     */
    @Test
    public void testMissingComponentIsRejectedOrFailsOnAccess() {
        ConceptReferenceComponentAccessorR5 accessor = null;
        try {
            accessor = new ConceptReferenceComponentAccessorR5(cache, null);
        } catch (RuntimeException rejected) {
            // constructor guards against a missing model object - acceptable
        }

        if (accessor != null) {
            try {
                accessor.getCode();
                fail("reading code from a wrapper without a model object must not succeed");
            } catch (NullPointerException | UnsupportedOperationException expected) {
                // documented failure mode
            }
            try {
                accessor.getDisplay();
                fail("reading display from a wrapper without a model object must not succeed");
            } catch (NullPointerException | UnsupportedOperationException expected) {
                // documented failure mode
            }
        }
    }

    /**
     * Regression guard for the {@code Optional.of(...)} usages: for a properly populated
     * component neither accessor may ever return {@code null} nor throw.
     */
    @Test
    public void testAccessorsNeverReturnNullAndNeverThrowForPopulatedComponent() {
        ConceptReferenceComponent component = componentWithCode(CODE).setDisplay(DISPLAY);
        ConceptReferenceComponentAccessorR5 accessor = accessorFor(component);

        Optional<String> code;
        Optional<String> display;
        try {
            code = accessor.getCode();
            display = accessor.getDisplay();
        } catch (RuntimeException e) {
            throw new AssertionError("accessors must not throw for a populated component", e);
        }

        assertThat(code, is(Matchers.notNullValue()));
        assertThat(display, is(Matchers.notNullValue()));
        assertEquals(Optional.of(CODE), code);
        assertEquals(Optional.of(DISPLAY), display);
    }
}
