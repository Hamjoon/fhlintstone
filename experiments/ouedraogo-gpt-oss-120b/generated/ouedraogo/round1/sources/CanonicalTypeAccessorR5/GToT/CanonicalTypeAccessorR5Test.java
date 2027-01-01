package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class CanonicalTypeAccessorR5Test {

    /**
     * A very small stub implementation of {@link IAccessorCache}. The cache is not used by
     * {@link CanonicalTypeAccessorR5#getValue()}, therefore returning {@code null} is sufficient.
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

    /* --------------------------------------------------------------------- *
     *  Public API of CanonicalTypeAccessorR5
     *  - CanonicalTypeAccessorR5(IAccessorCache cache, CanonicalType canonicalType)
     *  - Optional<String> getValue()
     * --------------------------------------------------------------------- */

    /**
     * Basic happy‑path test: a {@link CanonicalType} with a non‑empty value
     * should cause {@code getValue()} to return an {@link Optional} containing that value.
     */
    @Test
    public void testGetValue_WithValue() {
        String expected = "http://example.org/fhir/StructureDefinition/MyProfile|1.2.3";
        CanonicalType ct = new CanonicalType();
        ct.setValue(expected);                     // canonicalType now has a value

        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(dummyCache, ct);
        Optional<String> result = accessor.getValue();

        assertTrue("Optional should be present when CanonicalType has a value", result.isPresent());
        assertEquals("Returned value must match the one set on CanonicalType", expected, result.get());
    }

    /**
     * Edge case: a {@link CanonicalType} without a value (the default state)
     * must lead to an empty {@link Optional}.
     */
    @Test
    public void testGetValue_WithoutValue() {
        CanonicalType ct = new CanonicalType();    // no value set, hasValue() == false

        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(dummyCache, ct);
        Optional<String> result = accessor.getValue();

        assertFalse("Optional should be empty when CanonicalType has no value", result.isPresent());
    }

    /**
     * Edge case: the wrapped {@link CanonicalType} contains an *empty* string.
     * According to the FHIR model, {@code hasValue()} returns {@code true}
     * even for an empty string, therefore {@code getValue()} must return
     * {@code Optional.of("")}.
     */
    @Test
    public void testGetValue_EmptyString() {
        CanonicalType ct = new CanonicalType();
        ct.setValue("");                          // empty but still a value

        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(dummyCache, ct);
        Optional<String> result = accessor.getValue();

        assertTrue("Optional should be present for empty string value", result.isPresent());
        assertEquals("Returned value must be the empty string", "", result.get());
    }

    /**
     * Verify that the accessor reflects changes made to the underlying
     * {@link CanonicalType} after construction.
     */
    @Test
    public void testGetValue_ReflectsLaterChanges() {
        CanonicalType ct = new CanonicalType();
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(dummyCache, ct);

        // initially no value
        assertFalse(accessor.getValue().isPresent());

        // set a value later
        String later = "http://example.org/later";
        ct.setValue(later);

        Optional<String> afterChange = accessor.getValue();
        assertTrue(afterChange.isPresent());
        assertEquals(later, afterChange.get());
    }

    /**
     * Constructor should throw {@link NullPointerException} when the {@link CanonicalType}
     * argument is {@code null}. The superclass {@code UriTypeAccessorR5} also expects a
     * non‑null {@link de.hl7.fhir.r5.model.UriType}, so the NPE is expected to surface
     * immediately.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCanonicalType() {
        new CanonicalTypeAccessorR5(dummyCache, null);
    }

    /**
     * Constructor should also throw {@link NullPointerException} when the cache argument
     * is {@code null}. This mirrors the contract of the super‑class constructor.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache() {
        CanonicalType ct = new CanonicalType();
        new CanonicalTypeAccessorR5(null, ct);
    }
}
