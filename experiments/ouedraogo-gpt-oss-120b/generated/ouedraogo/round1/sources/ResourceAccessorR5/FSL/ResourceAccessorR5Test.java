package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Patient;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ResourceAccessorR5Test {

    /**
     * Helper method to create a {@link ResourceAccessorR5} with a {@code null}
     * {@link IAccessorCache}. The cache is not used by the logic under test,
     * therefore a real implementation is unnecessary.
     */
    private ResourceAccessorR5 createAccessor(Patient patient) {
        IAccessorCache dummyCache = null; // acceptable for current behaviour
        return new ResourceAccessorR5(dummyCache, patient);
    }

    @Test
    public void getId_returnsEmptyOptionalWhenResourceHasNoId() {
        // Arrange: a Patient without an explicit id
        Patient patient = new Patient();

        ResourceAccessorR5 accessor = createAccessor(patient);

        // Act
        Optional<String> result = accessor.getId();

        // Assert
        assertNotNull("Resulting Optional must not be null", result);
        assertFalse("Optional should be empty when the resource has no id", result.isPresent());
    }

    @Test
    public void getId_returnsIdWhenResourceHasId() {
        // Arrange: a Patient with a known id
        Patient patient = new Patient();
        String expectedId = "patient-123";
        patient.setId(expectedId);

        ResourceAccessorR5 accessor = createAccessor(patient);

        // Act
        Optional<String> result = accessor.getId();

        // Assert
        assertNotNull("Resulting Optional must not be null", result);
        assertTrue("Optional should contain a value when the resource has an id", result.isPresent());
        assertEquals("Returned id should match the id set on the underlying resource",
                expectedId, result.get());
    }

    @Test
    public void getId_isIdempotentAcrossMultipleCalls() {
        // Arrange
        Patient patient = new Patient();
        String id = "id-456";
        patient.setId(id);
        ResourceAccessorR5 accessor = createAccessor(patient);

        // Act & Assert: call getId repeatedly and verify consistent outcome
        for (int i = 0; i < 5; i++) {
            Optional<String> opt = accessor.getId();
            assertTrue("Call #" + i + " should return a present Optional", opt.isPresent());
            assertEquals("Call #" + i + " should return the same id", id, opt.get());
        }
    }

    @Test
    public void toString_doesNotThrowAndReturnsNonNull() {
        // Arrange
        Patient patient = new Patient();
        ResourceAccessorR5 accessor = createAccessor(patient);

        // Act
        String text = accessor.toString();

        // Assert
        assertNotNull("toString() must not return null", text);
        // The exact format is implementation‑dependent; we only guarantee it is non‑empty
        assertFalse("toString() should return a non‑empty string", text.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void getId_throwsWhenUnderlyingResourceIsNull() {
        // Arrange: explicitly pass a null resource – this is not a supported use‑case
        // but we verify that the class fails fast rather than silently swallowing NPEs.
        ResourceAccessorR5 accessor = new ResourceAccessorR5(null, null);

        // Act
        accessor.getId(); // should raise NPE because `resource` is null
    }
}
