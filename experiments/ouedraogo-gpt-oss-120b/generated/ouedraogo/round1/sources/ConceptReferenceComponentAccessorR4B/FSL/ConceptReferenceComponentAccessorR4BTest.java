package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ConceptReferenceComponentAccessorR4B}.
 *
 * The tests cover all public behaviour of the class:
 * <ul>
 *   <li>{@link ConceptReferenceComponentAccessorR4B#getCode()}</li>
 *   <li>{@link ConceptReferenceComponentAccessorR4B#getDisplay()}</li>
 * </ul>
 *
 * A very small {@link IAccessorCache} implementation is provided locally
 * because the library does not ship a concrete cache implementation.
 * The cache is not used by the methods under test, but the accessor
 * constructor requires a non‑null instance.
 */
public class ConceptReferenceComponentAccessorR4BTest {

    /** Minimal stub that satisfies {@link IAccessorCache} contract. */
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

    /** Helper to create a fresh accessor with a fresh {@link DummyAccessorCache}. */
    private ConceptReferenceComponentAccessorR4B createAccessor(ConceptReferenceComponent component) {
        return new ConceptReferenceComponentAccessorR4B(new DummyAccessorCache(), component);
    }

    /* --------------------------------------------------------------------- */
    /*  getCode()                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void getCode_shouldReturnPresentOptional_whenCodeIsSet() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("example-code");

        ConceptReferenceComponentAccessorR4B accessor = createAccessor(component);
        Optional<String> result = accessor.getCode();

        assertTrue("Expected Optional to be present when code is set", result.isPresent());
        assertEquals("example-code", result.get());
    }

    @Test
    public void getCode_shouldReturnEmptyOptional_whenCodeIsNotSet() {
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no code set

        ConceptReferenceComponentAccessorR4B accessor = createAccessor(component);
        Optional<String> result = accessor.getCode();

        assertFalse("Expected Optional to be empty when code is not set", result.isPresent());
    }

    @Test
    public void getCode_shouldReturnEmptyOptional_whenCodeIsSetToEmptyString() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode(""); // empty string – FHIR treats this as “not present”

        ConceptReferenceComponentAccessorR4B accessor = createAccessor(component);
        Optional<String> result = accessor.getCode();

        // The underlying model reports hasCode() == false for an empty string.
        // The accessor therefore must return Optional.empty().
        assertFalse("Empty string should be treated as absent code", result.isPresent());
    }

    /* --------------------------------------------------------------------- */
    /*  getDisplay()                                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void getDisplay_shouldReturnPresentOptional_whenDisplayIsSet() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay("Human readable label");

        ConceptReferenceComponentAccessorR4B accessor = createAccessor(component);
        Optional<String> result = accessor.getDisplay();

        assertTrue("Expected Optional to be present when display is set", result.isPresent());
        assertEquals("Human readable label", result.get());
    }

    @Test
    public void getDisplay_shouldReturnEmptyOptional_whenDisplayIsNotSet() {
        ConceptReferenceComponent component = new ConceptReferenceComponent(); // no display set

        ConceptReferenceComponentAccessorR4B accessor = createAccessor(component);
        Optional<String> result = accessor.getDisplay();

        assertFalse("Expected Optional to be empty when display is not set", result.isPresent());
    }

    @Test
    public void getDisplay_shouldReturnEmptyOptional_whenDisplayIsSetToEmptyString() {
        ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setDisplay(""); // empty string – considered “not present”

        ConceptReferenceComponentAccessorR4B accessor = createAccessor(component);
        Optional<String> result = accessor.getDisplay();

        // As with code, an empty display is not reported as present by the model.
        assertFalse("Empty string should be treated as absent display", result.isPresent());
    }

    /* --------------------------------------------------------------------- */
    /*  Defensive checks (optional, but useful for future maintenance)      */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_shouldThrowNPE_whenCacheIsNull() {
        new ConceptReferenceComponentAccessorR4B(null, new ConceptReferenceComponent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_shouldThrowNPE_whenComponentIsNull() {
        new ConceptReferenceComponentAccessorR4B(new DummyAccessorCache(), null);
    }
}
