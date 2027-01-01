package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConceptReferenceComponentAccessorR4Test {

    /** Helper that creates a minimal, non‑null cache mock (the cache is not used by the class under test). */
    private static IAccessorCache dummyCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    /* ----------------------------------------------------------------------
     *  Tests for getCode()
     * ---------------------------------------------------------------------- */

    @Test
    public void getCode_returnsPresentOptional_whenCodeIsSet() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("ABC123");               // set a non‑null, non‑empty code
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(dummyCache(), component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Optional should be present", result.isPresent());
        assertEquals("ABC123", result.get());
    }

    @Test
    public void getCode_returnsEmptyOptional_whenCodeIsNotSet() {
        // arrange – component without a code
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(dummyCache(), component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Optional should be empty", result.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void getCode_throwsNPE_whenComponentIsNull() {
        // arrange – construct accessor with a null component (allowed by the constructor,
        // but any method call will dereference the null field)
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(dummyCache(), null);

        // act – this should trigger a NPE because `component` is null
        accessor.getCode();
    }

    @Test
    public void getCode_returnsEmptyOptional_whenCodeIsExplicitlySetToEmptyString() {
        // arrange – FHIR's hasCode() returns true only if the value is non‑empty.
        // Setting an empty string should therefore result in an empty Optional.
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("");                     // empty string
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(dummyCache(), component);

        // act
        Optional<String> result = accessor.getCode();

        // assert – the implementation checks hasCode(), which returns false for empty strings
        assertFalse("Optional should be empty for empty string code", result.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for getDisplay()
     * ---------------------------------------------------------------------- */

    @Test
    public void getDisplay_returnsPresentOptional_whenDisplayIsSet() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Test display");
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(dummyCache(), component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertTrue(result.isPresent());
        assertEquals("Test display", result.get());
    }

    @Test
    public void getDisplay_returnsEmptyOptional_whenDisplayIsNotSet() {
        // arrange – component without a display
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(dummyCache(), component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertFalse(result.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void getDisplay_throwsNPE_whenComponentIsNull() {
        // arrange
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(dummyCache(), null);

        // act – NPE expected
        accessor.getDisplay();
    }

    @Test
    public void getDisplay_returnsEmptyOptional_whenDisplayIsExplicitlySetToEmptyString() {
        // arrange – empty string should be treated as “not set” by hasDisplay()
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("");
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(dummyCache(), component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertFalse("Empty string display should yield empty Optional", result.isPresent());
    }

    /* ----------------------------------------------------------------------
     *  Tests for constructor edge cases
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenCacheIsNull() {
        // The superclass constructor stores the cache but does not validate it.
        // Accessor methods do not use the cache, however the contract of the library
        // expects a non‑null cache. Supplying null should cause a NPE in the super‑call.
        new ConceptReferenceComponentAccessorR4(null, new ConceptReferenceComponent());
    }

    @Test
    public void accessor_toString_isInheritedAndDoesNotThrow() {
        // This test simply ensures that the inherited toString() works without throwing.
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(dummyCache(), component);

        String s = accessor.toString();
        assertThat(s, notNullValue());
        // No further expectations – the exact format is defined in the superclass.
    }
}
