package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptReferenceComponentAccessorR4BTest {

    /**
     * Minimal stub implementation of {@link IAccessorCache}. The accessor cache is not used by the
     * methods under test, therefore a no‑op implementation is sufficient.
     */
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

    private final IAccessorCache dummyCache = new DummyAccessorCache();

    /* --------------------------------------------------------------------- */
    /*  Public method signatures (extracted from the class under test)      */
    /* --------------------------------------------------------------------- */
    // public ConceptReferenceComponentAccessorR4B(IAccessorCache cache,
    //                                            ConceptReferenceComponent component)
    // public Optional<String> getCode()
    // public Optional<String> getDisplay()

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetCode_WhenCodeIsPresent_ReturnsOptionalWithValue() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("test-code");

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(dummyCache, component);

        Optional<String> result = accessor.getCode();

        assertTrue("Expected Optional to be present", result.isPresent());
        assertEquals("test-code", result.get());
    }

    @Test
    public void testGetCode_WhenCodeIsAbsent_ReturnsEmptyOptional() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        // No code set – hasCode() will be false

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(dummyCache, component);

        Optional<String> result = accessor.getCode();

        assertFalse("Expected Optional to be empty", result.isPresent());
    }

    @Test
    public void testGetCode_WhenCodeIsEmptyString_ReturnsEmptyOptional() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode(""); // empty string – FHIR's hasCode() treats this as absent

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(dummyCache, component);

        Optional<String> result = accessor.getCode();

        assertFalse("Empty string should be treated as absent", result.isPresent());
    }

    @Test
    public void testGetDisplay_WhenDisplayIsPresent_ReturnsOptionalWithValue() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Test Display");

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(dummyCache, component);

        Optional<String> result = accessor.getDisplay();

        assertTrue("Expected Optional to be present", result.isPresent());
        assertEquals("Test Display", result.get());
    }

    @Test
    public void testGetDisplay_WhenDisplayIsAbsent_ReturnsEmptyOptional() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        // No display set

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(dummyCache, component);

        Optional<String> result = accessor.getDisplay();

        assertFalse("Expected Optional to be empty", result.isPresent());
    }

    @Test
    public void testGetDisplay_WhenDisplayIsEmptyString_ReturnsEmptyOptional() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay(""); // empty string should be considered absent

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(dummyCache, component);

        Optional<String> result = accessor.getDisplay();

        assertFalse("Empty string should be treated as absent", result.isPresent());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case / exception tests                                         */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullComponent_ThrowsNPE() {
        // The super constructor (BackboneElementAccessorR4B) expects a non‑null BackboneElement.
        new ConceptReferenceComponentAccessorR4B(dummyCache, null);
    }

    @Test
    public void testConstructor_NullCache_AllowsCreation() {
        // The accessor cache is stored in the superclass but is not used by the methods we test.
        // Passing null should not cause a failure during object construction.
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("code");

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(null, component);

        // Verify that the accessor still works correctly even when the cache is null.
        Optional<String> code = accessor.getCode();
        assertTrue("Code should be present even with null cache", code.isPresent());
        assertEquals("code", code.get());
    }
}
