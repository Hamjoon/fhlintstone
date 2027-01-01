package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class CanonicalTypeAccessorR4BTest {

    /**
     * Minimal stub implementation of {@link IAccessorCache}. The accessor cache is not used by
     * {@link CanonicalTypeAccessorR4B} for the behaviour we are testing, therefore the methods can
     * safely return {@code null}.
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

    /**
     * Helper that creates a {@link CanonicalTypeAccessorR4B} wrapping a fresh {@link CanonicalType}
     * instance.
     *
     * @param value the value to set on the underlying {@link CanonicalType}; may be {@code null}
     * @return a new accessor instance
     */
    private CanonicalTypeAccessorR4B createAccessor(String value) {
        CanonicalType canonical = new CanonicalType();
        if (value != null) {
            canonical.setValue(value);
        }
        return new CanonicalTypeAccessorR4B(dummyCache, canonical);
    }

    @Test
    public void getValue_returnsOptionalWithValue_whenCanonicalHasValue() {
        CanonicalTypeAccessorR4B accessor = createAccessor("http://example.org/fhir/StructureDefinition/MyProfile");
        Optional<String> result = accessor.getValue();

        assertTrue("Expected Optional to be present", result.isPresent());
        assertEquals("http://example.org/fhir/StructureDefinition/MyProfile", result.get());
    }

    @Test
    public void getValue_returnsEmptyOptional_whenCanonicalHasNoValue() {
        // Create a CanonicalType without calling setValue – hasValue() will be false.
        CanonicalTypeAccessorR4B accessor = createAccessor(null);
        Optional<String> result = accessor.getValue();

        assertFalse("Expected Optional to be empty", result.isPresent());
    }

    @Test
    public void getValue_returnsEmptyString_whenCanonicalValueIsEmptyString() {
        CanonicalTypeAccessorR4B accessor = createAccessor("");
        Optional<String> result = accessor.getValue();

        // An empty string is a valid value – hasValue() returns true, so Optional should be present.
        assertTrue("Expected Optional to be present for empty string", result.isPresent());
        assertEquals("", result.get());
    }

    @Test
    public void getValue_reflectsChangesToUnderlyingCanonicalType() {
        CanonicalType canonical = new CanonicalType();
        canonical.setValue("first/value");
        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(dummyCache, canonical);

        // Initial read
        assertEquals(Optional.of("first/value"), accessor.getValue());

        // Mutate the wrapped CanonicalType
        canonical.setValue("second/value");

        // Accessor should see the updated value because it keeps a reference, not a copy.
        assertEquals(Optional.of("second/value"), accessor.getValue());
    }

    @Test
    public void constructor_acceptsNonNullCache_andDoesNotThrow() {
        // The cache is required by the superclass chain; we simply verify that construction succeeds.
        CanonicalType canonical = new CanonicalType();
        canonical.setValue("some/value");
        CanonicalTypeAccessorR4B accessor = new CanonicalTypeAccessorR4B(dummyCache, canonical);
        assertNotNull("Accessor should be instantiated", accessor);
        // Verify that getValue works after construction
        assertEquals(Optional.of("some/value"), accessor.getValue());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNullPointerException_whenCanonicalIsNull() {
        // The superclass expects a non‑null DataType; passing null should trigger a NPE.
        new CanonicalTypeAccessorR4B(dummyCache, null);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNullPointerException_whenCacheIsNull() {
        // The superclass constructor checks the cache argument.
        new CanonicalTypeAccessorR4B(null, new CanonicalType());
    }
}
