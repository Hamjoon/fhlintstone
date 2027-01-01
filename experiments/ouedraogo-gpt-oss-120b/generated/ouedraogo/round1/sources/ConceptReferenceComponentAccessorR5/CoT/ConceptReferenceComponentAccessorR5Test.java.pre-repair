package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptReferenceComponentAccessorR5Test {

    /*** -----------------------------------------------------------------------
     *  Helper stub for IAccessorCache – the accessor under test does not use the
     *  cache, therefore a minimal implementation is sufficient.
     *  ----------------------------------------------------------------------- */
    private static class DummyAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    /*** -----------------------------------------------------------------------
     *  Public methods extracted from ConceptReferenceComponentAccessorR5
     *
     *  1. public ConceptReferenceComponentAccessorR5(IAccessorCache cache,
     *                                                ConceptReferenceComponent component)
     *
     *  2. public Optional<String> getCode()
     *
     *  3. public Optional<String> getDisplay()
     *  ----------------------------------------------------------------------- */

    /* -----------------------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetCode_whenCodeIsPresent_returnsOptionalWithValue() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("test-code");
        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(new DummyAccessorCache(), component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertTrue("Expected code to be present", result.isPresent());
        assertEquals("test-code", result.get());
    }

    @Test
    public void testGetCode_whenCodeIsAbsent_returnsEmptyOptional() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no code set
        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(new DummyAccessorCache(), component);

        // act
        Optional<String> result = accessor.getCode();

        // assert
        assertFalse("Expected code to be absent", result.isPresent());
    }

    @Test
    public void testGetDisplay_whenDisplayIsPresent_returnsOptionalWithValue() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("display-text");
        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(new DummyAccessorCache(), component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertTrue("Expected display to be present", result.isPresent());
        assertEquals("display-text", result.get());
    }

    @Test
    public void testGetDisplay_whenDisplayIsAbsent_returnsEmptyOptional() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no display set
        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(new DummyAccessorCache(), component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertFalse("Expected display to be absent", result.isPresent());
    }

    /* -----------------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * ----------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_whenCacheIsNull_throwsNPE() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("code");

        // act – should throw NPE because the super constructor expects a non‑null cache
        new ConceptReferenceComponentAccessorR5(null, component);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_whenComponentIsNull_throwsNPE() {
        // arrange
        IAccessorCache cache = new DummyAccessorCache();

        // act – should throw NPE (the field is final and later used without null‑check)
        new ConceptReferenceComponentAccessorR5(cache, null);
    }

    @Test
    public void testGetCode_whenCodeIsEmptyString_returnsEmptyOptional() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode(""); // empty string – FHIR model treats this as “not present”
        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(new DummyAccessorCache(), component);

        // act
        Optional<String> result = accessor.getCode();

        // assert – the accessor should treat an empty string as absent
        assertFalse("Empty string should be considered absent", result.isPresent());
    }

    @Test
    public void testGetDisplay_whenDisplayIsEmptyString_returnsEmptyOptional() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay(""); // empty string – treated as not present
        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(new DummyAccessorCache(), component);

        // act
        Optional<String> result = accessor.getDisplay();

        // assert
        assertFalse("Empty string should be considered absent", result.isPresent());
    }

    /* -----------------------------------------------------------------------
     *  Additional sanity check – ensure that the same accessor instance can be
     *  reused without side effects.
     * ----------------------------------------------------------------------- */
    @Test
    public void testRepeatedCallsReturnConsistentResults() {
        // arrange
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("repeat-code");
        component.setDisplay("repeat-display");
        ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(new DummyAccessorCache(), component);

        // act & assert – call several times
        for (int i = 0; i < 5; i++) {
            Optional<String> code = accessor.getCode();
            Optional<String> display = accessor.getDisplay();

            assertTrue(code.isPresent());
            assertEquals("repeat-code", code.get());

            assertTrue(display.isPresent());
            assertEquals("repeat-display", display.get());
        }
    }
}
