package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Resource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;

public class ResourceAccessorR4Test {

    /** --------------------------------------------------------------------
     *  Public methods of {@link ResourceAccessorR4}
     *
     *  1. ResourceAccessorR4(IAccessorCache cache, Resource resource)
     *  2. Optional<String> getId()
     *
     *  (Inherited public methods from BaseAccessorR4 are not the focus of this
     *   test suite because their behaviour is defined in the superclass.)
     *  --------------------------------------------------------------------
     */

    /**
     * Helper that creates a dummy {@link IAccessorCache}.  The cache is not used
     * by the methods we are testing, therefore a simple Mockito mock is enough.
     */
    private IAccessorCache dummyCache() {
        return Mockito.mock(IAccessorCache.class);
    }

    /** --------------------------------------------------------------
     *  Basic constructor test – ensures that an instance can be created
     *  without throwing and that the wrapped resource is stored.
     *  -------------------------------------------------------------- */
    @Test
    public void testConstructorCreatesInstance() {
        IAccessorCache cache = dummyCache();
        Patient patient = new Patient();
        patient.setId("patient-001");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);
        assertNotNull("Accessor instance should not be null", accessor);
    }

    /** --------------------------------------------------------------
     *  getId() – normal case: the underlying resource has an ID.
     *  -------------------------------------------------------------- */
    @Test
    public void testGetIdWhenIdIsPresent() {
        IAccessorCache cache = dummyCache();
        Patient patient = new Patient();
        patient.setId("patient-123");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);
        Optional<String> idOpt = accessor.getId();

        assertTrue("Optional should be present when resource has an ID", idOpt.isPresent());
        assertEquals("Returned ID must match the resource's ID", "patient-123", idOpt.get());
    }

    /** --------------------------------------------------------------
     *  getId() – edge case: the underlying resource does NOT have an ID.
     *  -------------------------------------------------------------- */
    @Test
    public void testGetIdWhenIdIsAbsent() {
        IAccessorCache cache = dummyCache();
        Patient patient = new Patient(); // no ID set

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);
        Optional<String> idOpt = accessor.getId();

        assertFalse("Optional should be empty when resource has no ID", idOpt.isPresent());
    }

    /** --------------------------------------------------------------
     *  getId() – edge case: resource has an empty string as ID.
     *  According to the FHIR model, hasId() returns false for an empty ID,
     *  therefore getId() should return Optional.empty().
     *  -------------------------------------------------------------- */
    @Test
    public void testGetIdWhenIdIsEmptyString() {
        IAccessorCache cache = dummyCache();
        Patient patient = new Patient();
        patient.setId(""); // explicitly set an empty ID

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, patient);
        Optional<String> idOpt = accessor.getId();

        assertFalse("Optional should be empty when resource ID is an empty string", idOpt.isPresent());
    }

    /** --------------------------------------------------------------
     *  Constructor edge case: passing a null Resource should result in
     *  a NullPointerException (the superclass expects a non‑null Base).
     *  -------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullResourceThrows() {
        IAccessorCache cache = dummyCache();
        new ResourceAccessorR4(cache, null);
    }

    /** --------------------------------------------------------------
     *  Constructor edge case: passing a null IAccessorCache.
     *  The superclass stores the cache but does not dereference it in
     *  getId(), therefore the construction should succeed.  This test
     *  verifies that no unexpected exception is thrown.
     *  -------------------------------------------------------------- */
    @Test
    public void testConstructorWithNullCacheSucceeds() {
        Patient patient = new Patient();
        patient.setId("id-with-null-cache");

        ResourceAccessorR4 accessor = new ResourceAccessorR4(null, patient);
        assertNotNull("Accessor should be created even when cache is null", accessor);
        assertEquals("ID should still be retrievable", Optional.of("id-with-null-cache"), accessor.getId());
    }
}
