package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.DocumentReference;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Resource;
import org.junit.Test;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import org.mockito.Mockito;

/**
 * Comprehensive unit tests for {@link ResourceAccessorR4}.
 */
public class ResourceAccessorR4Test {

    /**
     * Creates a test cache. The accessor only stores the cache, therefore a
     * simple stub is sufficient for all tests below.
     */
    private IAccessorCache newCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // Construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        Patient patient = new Patient();
        patient.setId("patient-1");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        assertNotNull("The accessor must be created", accessor);
    }

    @Test
    public void testConstructorStoresTheGivenResource() {
        Patient patient = new Patient();
        patient.setId("patient-2");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        // The wrapped resource is exposed through getId()
        assertTrue(accessor.getId().isPresent());
        assertEquals("patient-2", accessor.getId().get());
    }

    @Test
    public void testAccessorIsInstanceOfExpectedTypes() {
        Patient patient = new Patient();
        patient.setId("patient-3");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        assertTrue(accessor instanceof ResourceAccessorR4);
        assertTrue(accessor instanceof IResourceAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
        assertTrue(accessor instanceof IAccessor);
        assertTrue(accessor instanceof BaseAccessorR4);
        assertTrue(accessor instanceof Accessor);
    }

    @Test
    public void testConstructorAcceptsDifferentResourceTypes() {
        IAccessorCache cache = newCache();

        Patient patient = new Patient();
        patient.setId("p-1");
        Observation observation = new Observation();
        observation.setId("o-1");
        Bundle bundle = new Bundle();
        bundle.setId("b-1");
        DocumentReference documentReference = new DocumentReference();
        documentReference.setId("dr-1");

        assertEquals(Optional.of("p-1"), new ResourceAccessorR4(cache, patient).getId());
        assertEquals(Optional.of("o-1"), new ResourceAccessorR4(cache, observation).getId());
        assertEquals(Optional.of("b-1"), new ResourceAccessorR4(cache, bundle).getId());
        assertEquals(Optional.of("dr-1"), new ResourceAccessorR4(cache, documentReference).getId());
    }

    // ------------------------------------------------------------------
    // getId()
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReturnsIdWhenResourceHasId() {
        Patient patient = new Patient();
        patient.setId("12345");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        Optional<String> id = accessor.getId();
        assertTrue("getId() must return a present Optional", id.isPresent());
        assertEquals("12345", id.get());
    }

    @Test
    public void testGetIdReturnsEmptyWhenResourceHasNoId() {
        Patient patient = new Patient();

        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        Optional<String> id = accessor.getId();
        assertNotNull("getId() must never return null", id);
        assertFalse("getId() must be empty for a resource without id", id.isPresent());
    }

    @Test
    public void testGetIdReturnsEmptyWhenIdIsExplicitlyNull() {
        Patient patient = new Patient();
        patient.setId("to-be-removed");
        patient.setId((String) null);

        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        assertFalse(accessor.getId().isPresent());
    }

    @Test
    public void testGetIdReturnsEmptyWhenIdIsEmptyString() {
        Patient patient = new Patient();
        patient.setId("");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        assertFalse("An empty id is not a valid id", accessor.getId().isPresent());
    }

    @Test
    public void testGetIdIsStableAcrossMultipleCalls() {
        Observation observation = new Observation();
        observation.setId("obs-stable");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), observation);

        Optional<String> first = accessor.getId();
        Optional<String> second = accessor.getId();
        Optional<String> third = accessor.getId();

        assertEquals(first, second);
        assertEquals(second, third);
        assertEquals(Optional.of("obs-stable"), first);
    }

    @Test
    public void testGetIdReflectsIdAssignedAfterConstruction() {
        Patient patient = new Patient();
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        assertFalse(accessor.getId().isPresent());

        patient.setId("late-id");

        assertTrue(accessor.getId().isPresent());
        assertEquals("late-id", accessor.getId().get());
    }

    @Test
    public void testGetIdReflectsIdChangedAfterConstruction() {
        Patient patient = new Patient();
        patient.setId("first");
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        assertEquals(Optional.of("first"), accessor.getId());

        patient.setId("second");

        assertEquals(Optional.of("second"), accessor.getId());
    }

    @Test
    public void testGetIdHandlesIdWithSpecialCharacters() {
        Patient patient = new Patient();
        patient.setId("urn:uuid:1d0f509c-c8b1-4ac2-b3a0-db53c10be7a9");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        assertEquals(Optional.of("urn:uuid:1d0f509c-c8b1-4ac2-b3a0-db53c10be7a9"), accessor.getId());
    }

    @Test
    public void testGetIdMatchesResourceGetId() {
        IAccessorCache cache = newCache();

        Resource[] resources = new Resource[] {
                newPatientWithId("a"),
                newObservationWithId("b"),
                newBundleWithId("c")
        };

        for (Resource resource : resources) {
            ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, resource);
            assertTrue(accessor.getId().isPresent());
            assertEquals(resource.getId(), accessor.getId().get());
        }
    }

    @Test
    public void testTwoAccessorsForSameResourceReturnSameId() {
        IAccessorCache cache = newCache();
        Patient patient = new Patient();
        patient.setId("shared");

        ResourceAccessorR4 first = new ResourceAccessorR4(cache, patient);
        ResourceAccessorR4 second = new ResourceAccessorR4(cache, patient);

        assertEquals(first.getId(), second.getId());
        assertEquals(Optional.of("shared"), first.getId());
    }

    // ------------------------------------------------------------------
    // equals()/hashCode() (Lombok @EqualsAndHashCode(callSuper = true))
    // ------------------------------------------------------------------

    @Test
    public void testEqualsIsReflexive() {
        Patient patient = new Patient();
        patient.setId("reflexive");
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        assertEquals(accessor, accessor);
    }

    @Test
    public void testEqualsReturnsFalseForNull() {
        Patient patient = new Patient();
        patient.setId("null-check");
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        assertNotEquals(null, accessor);
        assertFalse(accessor.equals(null));
    }

    @Test
    public void testEqualsReturnsFalseForOtherType() {
        Patient patient = new Patient();
        patient.setId("type-check");
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        assertFalse(accessor.equals("type-check"));
        assertFalse(accessor.equals(patient));
        assertNotEquals(accessor, patient);
    }

    @Test
    public void testEqualsIsFalseForDifferentAccessorInstance() {
        IAccessorCache cache = newCache();
        Patient patient = new Patient();
        patient.setId("instance");

        ResourceAccessorR4 first = new ResourceAccessorR4(cache, patient);
        ResourceAccessorR4 second = new ResourceAccessorR4(cache, patient);

        // Identity based comparison (callSuper = true) -> different instances are not equal
        assertNotEquals(first, second);
    }

    @Test
    public void testHashCodeIsStable() {
        Patient patient = new Patient();
        patient.setId("hash");
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        int first = accessor.hashCode();
        int second = accessor.hashCode();

        assertEquals(first, second);
    }

    @Test
    public void testEqualInstancesHaveEqualHashCodes() {
        Patient patient = new Patient();
        patient.setId("hash-equal");
        ResourceAccessorR4 accessor = new ResourceAccessorR4(newCache(), patient);

        assertEquals(accessor.hashCode(), accessor.hashCode());
    }

    // ------------------------------------------------------------------
    // Helper factory methods
    // ------------------------------------------------------------------

    private Patient newPatientWithId(String id) {
        Patient patient = new Patient();
        patient.setId(id);
        return patient;
    }

    private Observation newObservationWithId(String id) {
        Observation observation = new Observation();
        observation.setId(id);
        return observation;
    }

    private Bundle newBundleWithId(String id) {
        Bundle bundle = new Bundle();
        bundle.setId(id);
        return bundle;
    }
}
