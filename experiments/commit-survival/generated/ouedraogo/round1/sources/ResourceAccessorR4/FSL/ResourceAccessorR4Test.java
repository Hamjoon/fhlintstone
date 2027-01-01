
package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Patient;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.ResourceAccessorR4;

/**
 * Tests for {@link ResourceAccessorR4}.
 */
public class ResourceAccessorR4Test {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        cache = Mockito.mock(IAccessorCache.class);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesWorkingAccessor() {
        Patient patient = new Patient();
        patient.setId("123");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);

        assertNotNull(accessor);
        assertTrue("accessor must implement IResourceAccessor", accessor instanceof IResourceAccessor);
        assertTrue("accessor must be a BaseAccessorR4", accessor instanceof BaseAccessorR4);
    }

    @Test
    public void testConstructorCreatesDistinctInstances() {
        Patient first = new Patient();
        first.setId("1");
        Patient second = new Patient();
        second.setId("1");

        ResourceAccessorR4 accessorOne = new ResourceAccessorR4(cache, first);
        ResourceAccessorR4 accessorTwo = new ResourceAccessorR4(cache, second);

        assertNotNull(accessorOne);
        assertNotNull(accessorTwo);
        assertNotSame(accessorOne, accessorTwo);
    }

    // ------------------------------------------------------------------
    // getId()
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReturnsIdWhenIdIsSet() {
        Patient patient = new Patient();
        patient.setId("123");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);

        Optional<String> id = accessor.getId();
        assertNotNull("getId() must never return null", id);
        assertTrue("id must be present", id.isPresent());
        assertEquals("123", id.get());
    }

    @Test
    public void testGetIdStripsTypeNamePrefixFromId() {
        Patient patient = new Patient();
        patient.setId("Patient/abc-42");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);

        Optional<String> id = accessor.getId();
        assertTrue(id.isPresent());
        assertEquals("abc-42", id.get());
    }

    @Test
    public void testGetIdReturnsEmptyOptionalWhenNoIdIsSet() {
        Patient patient = new Patient();

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);

        Optional<String> id = accessor.getId();
        assertNotNull("getId() must never return null", id);
        assertFalse("id must not be present", id.isPresent());
        assertEquals(Optional.empty(), id);
    }

    @Test
    public void testGetIdReturnsEmptyOptionalWhenIdIsEmpty() {
        Patient patient = new Patient();
        patient.setId("");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);

        Optional<String> id = accessor.getId();
        assertNotNull(id);
        assertFalse("empty id must not be reported as present", id.isPresent());
        assertEquals(Optional.empty(), id);
    }

    @Test
    public void testGetIdWorksForOtherResourceTypes() {
        Observation observation = new Observation();
        observation.setId("Observation/7");
        assertEquals("7", new ResourceAccessorR4(cache, observation).getId().orElse(null));

        Bundle bundle = new Bundle();
        bundle.setId("bundle-1");
        assertEquals("bundle-1", new ResourceAccessorR4(cache, bundle).getId().orElse(null));
    }

    @Test
    public void testGetIdIsNotCachedAndReflectsChangesOfWrappedResource() {
        Patient patient = new Patient();
        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);

        assertFalse("resource without id must yield empty optional", accessor.getId().isPresent());

        patient.setId("999");
        Optional<String> id = accessor.getId();
        assertTrue(id.isPresent());
        assertEquals("999", id.get());
    }

    @Test
    public void testGetIdHandlesSpecialCharactersInId() {
        Patient patient = new Patient();
        patient.setId("a1b2-C3.d_4");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);

        assertEquals("a1b2-C3.d_4", accessor.getId().orElse(null));
    }

    @Test
    public void testGetIdIsRepeatable() {
        Patient patient = new Patient();
        patient.setId("Patient/repeat");
        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);

        assertEquals(Optional.of("repeat"), accessor.getId());
        assertEquals(Optional.of("repeat"), accessor.getId());
        assertEquals(Optional.of("repeat"), accessor.getId());
    }
}

