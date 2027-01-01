package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link CanonicalTypeAccessorR4}.
 *
 * The tests verify the behaviour of the {@code getValue()} method under various
 * conditions and also ensure that the constructor can be invoked without
 * requiring a real {@link IAccessorCache} implementation (the cache is not used
 * by the current logic).
 */
public class CanonicalTypeAccessorR4Test {

    /**
     * Helper method that creates a {@link CanonicalTypeAccessorR4} with a
     * {@code null} cache (acceptable because the cache is not accessed by the
     * methods under test) and the supplied {@link CanonicalType}.
     */
    private CanonicalTypeAccessorR4 createAccessor(CanonicalType canonical) {
        // The cache parameter is unused in the current implementation, so we
        // safely pass {@code null} to keep the test simple and independent of any
        // concrete cache implementation.
        return new CanonicalTypeAccessorR4((IAccessorCache) null, canonical);
    }

    @Test
    public void testGetValueWhenValueIsPresent() {
        // Arrange
        CanonicalType canonical = new CanonicalType();
        String expected = "http://example.org/fhir/StructureDefinition/MyProfile";
        canonical.setValue(expected);

        CanonicalTypeAccessorR4 accessor = createAccessor(canonical);

        // Act
        Optional<String> result = accessor.getValue();

        // Assert
        assertTrue("Expected value to be present", result.isPresent());
        assertEquals("Returned value does not match the canonical's value", expected, result.get());
    }

    @Test
    public void testGetValueWhenValueIsAbsent() {
        // Arrange: a fresh CanonicalType with no value set
        CanonicalType canonical = new CanonicalType();

        CanonicalTypeAccessorR4 accessor = createAccessor(canonical);

        // Act
        Optional<String> result = accessor.getValue();

        // Assert
        assertFalse("Expected value to be absent when canonical has no value", result.isPresent());
    }

    @Test
    public void testGetValueReflectsLaterChangesToUnderlyingCanonical() {
        // Arrange
        CanonicalType canonical = new CanonicalType(); // initially empty
        CanonicalTypeAccessorR4 accessor = createAccessor(canonical);

        // Verify empty initially
        assertFalse("Initially, value should be absent", accessor.getValue().isPresent());

        // Act: set a value after the accessor has been created
        String laterValue = "urn:example:later";
        canonical.setValue(laterValue);

        // Assert
        Optional<String> result = accessor.getValue();
        assertTrue("Value should be present after setting it on the underlying CanonicalType", result.isPresent());
        assertEquals("Accessor did not reflect the updated value", laterValue, result.get());
    }

    @Test
    public void testConstructorDoesNotThrowWithNullCache() {
        // Arrange
        CanonicalType canonical = new CanonicalType();

        // Act & Assert: construction should succeed and not throw any exception
        try {
            new CanonicalTypeAccessorR4((IAccessorCache) null, canonical);
        } catch (Exception e) {
            fail("Constructor threw an unexpected exception: " + e);
        }
    }

    @Test
    public void testImplementsICanonicalTypeAccessor() {
        // Arrange
        CanonicalType canonical = new CanonicalType();

        // Act
        CanonicalTypeAccessorR4 accessor = createAccessor(canonical);

        // Assert
        assertTrue("Accessor should implement ICanonicalTypeAccessor",
                accessor instanceof ICanonicalTypeAccessor);
    }
}
