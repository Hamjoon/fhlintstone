package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BackboneElementAccessorR5;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

/**
 * Test suite for {@link ConceptReferenceComponentAccessorR5}.
 *
 * <p>Public surface under test (declared by the class itself):</p>
 * <ul>
 *   <li>{@code ConceptReferenceComponentAccessorR5(IAccessorCache, ValueSet.ConceptReferenceComponent)}</li>
 *   <li>{@code Optional<String> getCode()}</li>
 *   <li>{@code Optional<String> getDisplay()}</li>
 * </ul>
 *
 * <p>Inherited members ({@code toString()}, {@code children()}, {@code getChildByName(String)}) are
 * not re-tested here; they are contributed unchanged by {@code BaseAccessorR5}.</p>
 */
public class ConceptReferenceComponentAccessorR5Test {

    private static final String CODE = "271649006";
    private static final String DISPLAY = "Systolic heart failure";

    private IAccessorCache cache;
    private ValueSet.ConceptReferenceComponent component;
    private ConceptReferenceComponentAccessorR5 accessor;

    @Before
    public void setUp() {
        // The accessor is final and the cache has no public implementation, so the cache is the
        // only collaborator that has to be stubbed. The wrapped FHIR model is always a real object.
        this.cache = Mockito.mock(IAccessorCache.class);
        this.component = new ValueSet.ConceptReferenceComponent();
        this.accessor = new ConceptReferenceComponentAccessorR5(cache, component);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorWrapsGivenComponentAndIsUsable() {
        assertNotNull(accessor);

        // Concrete type and the full interface chain it must satisfy.
        assertTrue(accessor instanceof ConceptReferenceComponentAccessorR5);
        assertTrue(accessor instanceof IConceptReferenceComponentAccessor);
        assertTrue(accessor instanceof IBackboneElementAccessor);
        assertTrue(accessor instanceof IElementAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);

        // R5 inheritance chain (BackboneElementAccessorR5 -> ElementAccessorR5 -> BaseAccessorR5).
        assertTrue(accessor instanceof BackboneElementAccessorR5);
        assertTrue(accessor instanceof ElementAccessorR5);
        assertTrue(accessor instanceof BaseAccessorR5);

        // A freshly wrapped, untouched component exposes no code and no display.
        assertThat(accessor.getCode(), is(Optional.<String>empty()));
        assertThat(accessor.getDisplay(), is(Optional.<String>empty()));
    }

    @Test
    public void constructorCreatesIndependentWrapperPerInstance() {
        ConceptReferenceComponentAccessorR5 second =
                new ConceptReferenceComponentAccessorR5(cache, component);

        assertNotNull(second);
        assertNotSame(accessor, second);

        // Wrapping the very same component twice must yield consistent read results.
        component.setCode(CODE);
        assertEquals(accessor.getCode(), second.getCode());
        assertEquals(accessor.getDisplay(), second.getDisplay());
    }

    // ------------------------------------------------------------------
    // getCode() - happy path
    // ------------------------------------------------------------------

    @Test
    public void getCodeReturnsWrappedCodeWhenSet() {
        component.setCode(CODE);

        Optional<String> code = accessor.getCode();

        assertNotNull(code);
        assertTrue(code.isPresent());
        assertEquals(CODE, code.get());
        assertThat(code, is(Optional.of(CODE)));
        assertThat(code, is(not(nullValue())));
        assertThat(code.get(), is(equalTo(CODE)));
    }

    // ------------------------------------------------------------------
    // getCode() - negative branch
    // ------------------------------------------------------------------

    @Test
    public void getCodeReturnsEmptyOptionalWhenNotSet() {
        Optional<String> code = accessor.getCode();

        assertNotNull("getCode() must never return null", code);
        assertFalse(code.isPresent());
        assertThat(code, is(Optional.<String>empty()));
        assertThat(code, is(equalTo(Optional.empty())));
    }

    // ------------------------------------------------------------------
    // getDisplay() - happy path
    // ------------------------------------------------------------------

    @Test
    public void getDisplayReturnsWrappedDisplayWhenSet() {
        component.setDisplay(DISPLAY);

        Optional<String> display = accessor.getDisplay();

        assertNotNull(display);
        assertTrue(display.isPresent());
        assertEquals(DISPLAY, display.get());
        assertThat(display, is(Optional.of(DISPLAY)));
        assertThat(display.get(), is(equalTo(DISPLAY)));
    }

    // ------------------------------------------------------------------
    // getDisplay() - negative branch
    // ------------------------------------------------------------------

    @Test
    public void getDisplayReturnsEmptyOptionalWhenNotSet() {
        Optional<String> display = accessor.getDisplay();

        assertNotNull("getDisplay() must never return null", display);
        assertFalse(display.isPresent());
        assertThat(display, is(Optional.<String>empty()));
        assertThat(display, is(equalTo(Optional.empty())));
    }

    // ------------------------------------------------------------------
    // Edge cases: independence of the two properties
    // ------------------------------------------------------------------

    @Test
    public void codeAndDisplayAreIndependentProperties() {
        component.setCode(CODE);

        assertThat(accessor.getCode(), is(Optional.of(CODE)));
        assertThat(accessor.getDisplay(), is(Optional.<String>empty()));

        component.setDisplay(DISPLAY);

        assertThat(accessor.getCode(), is(Optional.of(CODE)));
        assertThat(accessor.getDisplay(), is(Optional.of(DISPLAY)));
    }

    @Test
    public void accessorsOverDifferentComponentsDoNotLeakState() {
        component.setCode(CODE);
        component.setDisplay(DISPLAY);

        ValueSet.ConceptReferenceComponent otherComponent = new ValueSet.ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR5 otherAccessor =
                new ConceptReferenceComponentAccessorR5(cache, otherComponent);

        assertThat(otherAccessor.getCode(), is(Optional.<String>empty()));
        assertThat(otherAccessor.getDisplay(), is(Optional.<String>empty()));

        // ... and the first accessor is unaffected by the second one being read.
        otherAccessor.getCode();
        otherAccessor.getDisplay();
        assertThat(accessor.getCode(), is(Optional.of(CODE)));
        assertThat(accessor.getDisplay(), is(Optional.of(DISPLAY)));
    }

    // ------------------------------------------------------------------
    // Edge cases: verbatim values, no trimming / normalisation
    // ------------------------------------------------------------------

    @Test
    public void getCodeAndDisplayAreReturnedVerbatimWithoutTrimming() {
        String paddedCode = "  " + CODE + "  ";
        String paddedDisplay = "\t" + DISPLAY + "\n";
        component.setCode(paddedCode);
        component.setDisplay(paddedDisplay);

        assertThat(accessor.getCode(), is(Optional.of(paddedCode)));
        assertThat(accessor.getDisplay(), is(Optional.of(paddedDisplay)));
    }

    @Test
    public void getCodeAndDisplaySupportUnicodeAndSpecialCharacters() {
        String unicodeCode = "code/\u00e4\u00f6\u00fc\u00df";
        String unicodeDisplay = "Myocardial\u00a0infarct \u2013 \u2713 (acute)";
        component.setCode(unicodeCode);
        component.setDisplay(unicodeDisplay);

        assertThat(accessor.getCode(), is(Optional.of(unicodeCode)));
        assertThat(accessor.getDisplay(), is(Optional.of(unicodeDisplay)));
    }

    @Test
    public void getCodeAndDisplaySupportVeryLongValues() {
        StringBuilder longValue = new StringBuilder();
        for (int i = 0; i < 500; i++) {
            longValue.append("x");
        }
        component.setCode(longValue.toString());
        component.setDisplay(longValue.toString());

        assertThat(accessor.getCode(), is(Optional.of(longValue.toString())));
        assertThat(accessor.getDisplay(), is(Optional.of(longValue.toString())));
    }

    // ------------------------------------------------------------------
    // Edge cases: clearing / resetting values
    // ------------------------------------------------------------------

    @Test
    public void getCodeReturnsEmptyOptionalAfterCodeIsCleared() {
        component.setCode(CODE);
        assertThat(accessor.getCode(), is(Optional.of(CODE)));

        component.setCode(null);

        assertThat(accessor.getCode(), is(Optional.<String>empty()));
        // Display is untouched by clearing the code.
        assertThat(accessor.getDisplay(), is(Optional.<String>empty()));
    }

    @Test
    public void getDisplayReturnsEmptyOptionalAfterDisplayIsCleared() {
        component.setDisplay(DISPLAY);
        assertThat(accessor.getDisplay(), is(Optional.of(DISPLAY)));

        component.setDisplay(null);

        assertThat(accessor.getDisplay(), is(Optional.<String>empty()));
        assertThat(accessor.getCode(), is(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // Edge cases: statelessness / idempotency
    // ------------------------------------------------------------------

    @Test
    public void repeatedCallsAreIdempotent() {
        component.setCode(CODE);
        component.setDisplay(DISPLAY);

        Optional<String> firstCode = accessor.getCode();
        Optional<String> firstDisplay = accessor.getDisplay();

        for (int i = 0; i < 3; i++) {
            assertThat(accessor.getCode(), is(equalTo(firstCode)));
            assertThat(accessor.getDisplay(), is(equalTo(firstDisplay)));
        }

        assertThat(accessor.getCode(), is(Optional.of(CODE)));
        assertThat(accessor.getDisplay(), is(Optional.of(DISPLAY)));
    }

    @Test
    public void gettersDoNotMutateTheWrappedComponent() {
        component.setCode(CODE);
        component.setDisplay(DISPLAY);

        accessor.getCode();
        accessor.getDisplay();
        accessor.getCode();

        assertTrue(component.hasCode());
        assertEquals(CODE, component.getCode());
        assertTrue(component.hasDisplay());
        assertEquals(DISPLAY, component.getDisplay());
    }

    // ------------------------------------------------------------------
    // Edge cases: the accessor is a live view, not a defensive copy
    // ------------------------------------------------------------------

    @Test
    public void accessorReflectsLaterChangesOfTheWrappedComponent() {
        assertThat(accessor.getCode(), is(Optional.<String>empty()));
        assertThat(accessor.getDisplay(), is(Optional.<String>empty()));

        component.setCode(CODE);
        assertThat(accessor.getCode(), is(Optional.of(CODE)));

        component.setCode("42875005");
        assertThat(accessor.getCode(), is(Optional.of("42875005")));

        component.setDisplay(DISPLAY);
        assertThat(accessor.getDisplay(), is(Optional.of(DISPLAY)));

        component.setDisplay(null);
        assertThat(accessor.getDisplay(), is(Optional.<String>empty()));
    }
}
