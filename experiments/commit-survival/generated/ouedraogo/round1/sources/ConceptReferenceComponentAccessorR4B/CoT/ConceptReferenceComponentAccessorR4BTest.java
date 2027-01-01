/*
 * Unit tests for de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B
 */
package de.fhlintstone.accessors.model;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link ConceptReferenceComponentAccessorR4B}.
 */
public class ConceptReferenceComponentAccessorR4BTest {

    private static final String CODE = "1234-5";
    private static final String DISPLAY = "Example concept display";

    private IAccessorCache cache;
    private ConceptReferenceComponent component;
    private ConceptReferenceComponentAccessorR4B accessor;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
        this.component = new ConceptReferenceComponent();
        this.accessor = new ConceptReferenceComponentAccessorR4B(this.cache, this.component);
    }

    // ------------------------------------------------------------------
    // Constructor / type contract
    // ------------------------------------------------------------------

    @Test
    public void constructorCreatesWrapperForGivenComponent() {
        assertNotNull("The accessor must be created", this.accessor);
        // The wrapper must be usable through every declared interface / super class.
        IConceptReferenceComponentAccessor typed = this.accessor;
        assertTrue(typed instanceof ConceptReferenceComponentAccessorR4B);
        assertTrue(typed instanceof BackboneElementAccessorR4B);
        assertTrue(typed instanceof BaseAccessorR4B);
        assertTrue(typed instanceof Accessor);
        assertTrue(typed instanceof IConceptReferenceComponentAccessor);
        assertTrue(typed instanceof IBackboneElementAccessor);
        assertTrue(typed instanceof IElementAccessor);
    }

    @Test
    public void constructorAcceptsPrePopulatedComponent() {
        this.component.setCode(CODE);
        this.component.setDisplay(DISPLAY);

        ConceptReferenceComponentAccessorR4B fresh =
                new ConceptReferenceComponentAccessorR4B(this.cache, this.component);

        assertThat(fresh.getCode(), Matchers.equalTo(Optional.of(CODE)));
        assertThat(fresh.getDisplay(), Matchers.equalTo(Optional.of(DISPLAY)));
    }

    // ------------------------------------------------------------------
    // getCode()
    // ------------------------------------------------------------------

    @Test
    public void getCodeReturnsWrappedCodeWhenPresent() {
        this.component.setCode(CODE);

        Optional<String> code = this.accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertTrue("The code must be present", code.isPresent());
        assertEquals(CODE, code.get());
        assertThat(code, Matchers.equalTo(Optional.of(CODE)));
    }

    @Test
    public void getCodeReturnsEmptyOptionalWhenNoCodeIsSet() {
        Optional<String> code = this.accessor.getCode();

        assertNotNull("An absent code must be signalled with Optional.empty()", code);
        assertFalse("No code was set, so the result must be empty", code.isPresent());
        assertThat(code, Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void getCodeReflectsValuesAssignedAfterConstruction() {
        // Nothing set yet -> empty
        assertFalse(this.accessor.getCode().isPresent());

        this.component.setCode(CODE);
        assertThat(this.accessor.getCode(), Matchers.equalTo(Optional.of(CODE)));

        this.component.setCode("another-code");
        assertThat(this.accessor.getCode(), Matchers.equalTo(Optional.of("another-code")));

        this.component.setCode(null);
        assertFalse("Cleared code must be reported as absent", this.accessor.getCode().isPresent());
    }

    // ------------------------------------------------------------------
    // getDisplay()
    // ------------------------------------------------------------------

    @Test
    public void getDisplayReturnsWrappedDisplayWhenPresent() {
        this.component.setDisplay(DISPLAY);

        Optional<String> display = this.accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertTrue(display.isPresent());
        assertEquals(DISPLAY, display.get());
        assertThat(display, Matchers.equalTo(Optional.of(DISPLAY)));
    }

    @Test
    public void getDisplayReturnsEmptyOptionalWhenNoDisplayIsSet() {
        Optional<String> display = this.accessor.getDisplay();

        assertNotNull(display);
        assertFalse(display.isPresent());
        assertThat(display, Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void getDisplayReflectsValuesAssignedAfterConstruction() {
        assertFalse(this.accessor.getDisplay().isPresent());

        this.component.setDisplay(DISPLAY);
        assertThat(this.accessor.getDisplay(), Matchers.equalTo(Optional.of(DISPLAY)));

        this.component.setDisplay(null);
        assertFalse("Cleared display must be reported as absent", this.accessor.getDisplay().isPresent());
    }

    // ------------------------------------------------------------------
    // Interaction of both getters
    // ------------------------------------------------------------------

    @Test
    public void codeAndDisplayAreIndependentOfEachOther() {
        this.component.setCode(CODE);
        assertThat(this.accessor.getCode(), Matchers.equalTo(Optional.of(CODE)));
        assertFalse("Display must stay empty when only the code is set",
                this.accessor.getDisplay().isPresent());

        this.component.setDisplay(DISPLAY);
        assertThat(this.accessor.getCode(), Matchers.equalTo(Optional.of(CODE)));
        assertThat(this.accessor.getDisplay(), Matchers.equalTo(Optional.of(DISPLAY)));

        this.component.setCode(null);
        assertFalse(this.accessor.getCode().isPresent());
        assertThat(this.accessor.getDisplay(), Matchers.equalTo(Optional.of(DISPLAY)));
    }

    @Test
    public void gettersDoNotModifyTheWrappedComponent() {
        this.component.setCode(CODE);
        this.component.setDisplay(DISPLAY);

        this.accessor.getCode();
        this.accessor.getDisplay();
        this.accessor.getCode();
        this.accessor.getDisplay();

        assertTrue(this.component.hasCode());
        assertTrue(this.component.hasDisplay());
        assertEquals(CODE, this.component.getCode());
        assertEquals(DISPLAY, this.component.getDisplay());
    }

    @Test
    public void repeatedGetterCallsReturnConsistentResults() {
        this.component.setCode(CODE);
        this.component.setDisplay(DISPLAY);

        for (int i = 0; i < 5; i++) {
            assertThat(this.accessor.getCode(), Matchers.equalTo(Optional.of(CODE)));
            assertThat(this.accessor.getDisplay(), Matchers.equalTo(Optional.of(DISPLAY)));
        }
    }

    @Test
    public void twoAccessorsOverTheSameComponentReturnTheSameValues() {
        this.component.setCode(CODE);
        this.component.setDisplay(DISPLAY);

        ConceptReferenceComponentAccessorR4B second =
                new ConceptReferenceComponentAccessorR4B(this.cache, this.component);

        assertThat(second.getCode(), Matchers.equalTo(this.accessor.getCode()));
        assertThat(second.getDisplay(), Matchers.equalTo(this.accessor.getDisplay()));
    }

    // ------------------------------------------------------------------
    // Edge cases
    // ------------------------------------------------------------------

    @Test
    public void emptyStringValueIsTreatedAsAbsent() {
        this.component.setCode("");
        this.component.setDisplay("");

        assertFalse("An empty string is not a meaningful code", this.accessor.getCode().isPresent());
        assertFalse("An empty string is not a meaningful display", this.accessor.getDisplay().isPresent());
        assertThat(this.accessor.getCode(), Matchers.equalTo(Optional.empty()));
        assertThat(this.accessor.getDisplay(), Matchers.equalTo(Optional.empty()));
    }

    @Test
    public void specialCharactersAreReturnedVerbatim() {
        String tricky = "<a>&\"'\\/ \\u00e9\\u00fc\\u00df \\u4e2d\\u6587 \\ud83e\\udde9";

        this.component.setCode(tricky);
        this.component.setDisplay(tricky);

        assertThat(this.accessor.getCode(), Matchers.equalTo(Optional.of(tricky)));
        assertThat(this.accessor.getDisplay(), Matchers.equalTo(Optional.of(tricky)));
    }

    @Test
    public void numericAndSymbolicCodesKeepTheirStringForm() {
        String symbolic = "urn:oid:1.2.3.4.5#0.0";
        this.component.setCode(symbolic);

        Optional<String> code = this.accessor.getCode();

        assertTrue(code.isPresent());
        assertEquals(symbolic, code.get());
        assertEquals("A code must always be delivered as a String", String.class, code.get().getClass());
    }

    @Test
    public void veryLongValuesAreSupported() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 10000; i++) {
            builder.append('x');
        }
        String longValue = builder.toString();

        this.component.setCode(longValue);
        this.component.setDisplay(longValue);

        assertThat(this.accessor.getCode(), Matchers.equalTo(Optional.of(longValue)));
        assertThat(this.accessor.getDisplay(), Matchers.equalTo(Optional.of(longValue)));
    }

    @Test
    public void toStringOfTheAccessorDoesNotThrow() {
        this.component.setCode(CODE);
        this.component.setDisplay(DISPLAY);

        String rendered = this.accessor.toString();

        assertNotNull(rendered);
    }

    // ------------------------------------------------------------------
    // equals / hashCode (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void equalsIsReflexiveAndHashCodeIsStable() {
        int firstHash = this.accessor.hashCode();

        assertEquals(this.accessor, this.accessor);
        assertEquals(firstHash, this.accessor.hashCode());
        assertEquals(firstHash, this.accessor.hashCode());
    }

    @Test
    public void equalsReturnsFalseForNullAndForeignObjects() {
        assertFalse("An accessor is never equal to null", this.accessor.equals(null));
        assertFalse(this.accessor.equals(CODE));
        assertFalse(this.accessor.equals(new ConceptReferenceComponent()));
        assertFalse(this.accessor.equals(new BackboneElementAccessorR4B(this.cache, new ConceptReferenceComponent())) {
        });
    }

    @Test
    public void wrappersOfTheSameComponentInstanceAreEqual() {
        this.component.setCode(CODE);
        ConceptReferenceComponentAccessorR4B twin =
                new ConceptReferenceComponentAccessorR4B(this.cache, this.component);

        assertEquals(this.accessor, twin);
        assertEquals(twin, this.accessor);
    }

    // ------------------------------------------------------------------
    // Exception / defensive-input handling
    // ------------------------------------------------------------------

    @Test
    public void nullComponentIsRejectedOrSurfacesAsNullPointerException() {
        final ConceptReferenceComponentAccessorR4B[] holder =
                new ConceptReferenceComponentAccessorR4B[1];
        RuntimeException constructionFailure = null;

        try {
            holder[0] = new ConceptReferenceComponentAccessorR4B(this.cache, null);
        } catch (RuntimeException e) {
            constructionFailure = e;
        }

        if (constructionFailure == null) {
            // Construction succeeded: every access must fail loudly instead of silently.
            assertNotNull(holder[0]);
            assertThrows(NullPointerException.class, () -> holder[0].getCode());
            assertThrows(NullPointerException.class, () -> holder[0].getDisplay());
        } else {
            assertNotNull(constructionFailure);
        }
    }

    @Test
    public void nullCacheIsEitherIgnoredOrReported() {
        ConceptReferenceComponent standalone = new ConceptReferenceComponent();
        standalone.setCode(CODE);

        try {
            ConceptReferenceComponentAccessorR4B detached =
                    new ConceptReferenceComponentAccessorR4B(null, standalone);
            // Without a cache the wrapper must still expose the wrapped values.
            assertThat(detached.getCode(), Matchers.equalTo(Optional.of(CODE)));
        } catch (RuntimeException e) {
            // A missing cache is not part of the documented contract; documenting the behaviour only.
            assertNotNull(e);
        }
    }
}
