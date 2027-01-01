package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class CanonicalTypeAccessorR5Test {

    /**
     * Minimal stub implementation of {@link IAccessorCache}. The accessor cache is not
     * used by {@link CanonicalTypeAccessorR5#getValue()}, therefore a no‑op implementation
     * is sufficient for the tests.
     */
    private static class DummyAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache dummyCache = new DummyAccessorCache();

    @Test
    public void getValue_returnsEmptyOptionalWhenCanonicalHasNoValue() {
        // Arrange: a fresh CanonicalType without any value set
        CanonicalType canonical = new CanonicalType();

        // Act: create the accessor and query the value
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(dummyCache, canonical);
        Optional<String> result = accessor.getValue();

        // Assert: the result must be empty
        assertNotNull("Optional must not be null", result);
        assertFalse("Optional should be empty when CanonicalType has no value", result.isPresent());
    }

    @Test
    public void getValue_returnsPresentOptionalWhenCanonicalHasNonEmptyValue() {
        // Arrange: set a non‑empty value on the CanonicalType
        CanonicalType canonical = new CanonicalType();
        String expected = "http://example.org/fhir/StructureDefinition/MyProfile";
        canonical.setValue(expected);

        // Act
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(dummyCache, canonical);
        Optional<String> result = accessor.getValue();

        // Assert
        assertTrue("Optional should be present when CanonicalType has a value", result.isPresent());
        assertEquals("Returned value must match the one stored in CanonicalType", expected, result.get());
    }

    @Test
    public void getValue_returnsPresentOptionalWhenCanonicalHasEmptyStringValue() {
        // Arrange: set an empty string as the value. According to the FHIR model,
        // an empty string is still considered a value (hasValue() returns true).
        CanonicalType canonical = new CanonicalType();
        canonical.setValue("");

        // Act
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(dummyCache, canonical);
        Optional<String> result = accessor.getValue();

        // Assert
        assertTrue("Optional should be present for an empty string value", result.isPresent());
        assertEquals("Returned value must be the empty string", "", result.get());
    }

    @Test
    public void getValue_isIdempotentAndDoesNotMutateUnderlyingCanonical() {
        // Arrange
        CanonicalType canonical = new CanonicalType();
        String value = "urn:uuid:1234-5678-90ab-cdef";
        canonical.setValue(value);
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(dummyCache, canonical);

        // Act & Assert: call getValue multiple times and verify the same result each time
        for (int i = 0; i < 3; i++) {
            Optional<String> result = accessor.getValue();
            assertTrue("Result should stay present on repeated calls", result.isPresent());
            assertEquals("Value must stay unchanged across calls", value, result.get());
        }

        // Verify that the underlying CanonicalType still holds the original value
        assertEquals("Underlying CanonicalType must retain its original value", value, canonical.getValue());
    }

    @Test(expected = NullPointerException.class)
    public void constructorThrowsWhenCanonicalIsNull() {
        // The super class expects a non‑null DataType; passing null should trigger NPE
        new CanonicalTypeAccessorR5(dummyCache, null);
    }

    @Test
    public void constructorAcceptsNullCacheWhenCacheIsNotUsedByGetValue() {
        // Arrange: a valid CanonicalType with a value
        CanonicalType canonical = new CanonicalType();
        canonical.setValue("http://example.org/valid");

        // Act: pass null as the cache (the accessor does not dereference it in getValue)
        CanonicalTypeAccessorR5 accessor = new CanonicalTypeAccessorR5(null, canonical);
        Optional<String> result = accessor.getValue();

        // Assert
        assertTrue("Accessor should still work with a null cache", result.isPresent());
        assertEquals("Returned value must match the canonical's value", "http://example.org/valid", result.get());
    }
}
