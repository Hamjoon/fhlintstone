package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Resource;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ResourceAccessorR4Test {

    /** Simple in‑memory cache that does nothing – sufficient for the tests. */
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
     * Verify that {@link ResourceAccessorR4#getId()} returns a non‑empty {@link Optional}
     * when the wrapped {@link Resource} has an identifier.
     */
    @Test
    public void testGetId_Present() {
        // arrange
        Patient patient = new Patient();
        patient.setId("patient-123");               // set a valid id
        ResourceAccessorR4 accessor = new ResourceAccessorR4(dummyCache, patient);

        // act
        Optional<String> idOpt = accessor.getId();

        // assert
        assertTrue("Expected id to be present", idOpt.isPresent());
        assertEquals("patient-123", idOpt.get());
    }

    /**
     * Verify that {@link ResourceAccessorR4#getId()} returns {@link Optional#empty()}
     * when the wrapped {@link Resource} does not have an identifier.
     */
    @Test
    public void testGetId_Absent() {
        // arrange
        Patient patient = new Patient(); // no id set
        ResourceAccessorR4 accessor = new ResourceAccessorR4(dummyCache, patient);

        // act
        Optional<String> idOpt = accessor.getId();

        // assert
        assertFalse("Expected id to be absent", idOpt.isPresent());
    }

    /**
     * The constructor must reject a {@code null} {@link Resource}.
     * This is an error scenario – we expect a {@link NullPointerException}
     * because the superclass {@code BaseAccessorR4} stores the resource
     * and later methods (e.g., {@code getId}) would dereference it.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullResource() {
        // act
        new ResourceAccessorR4(dummyCache, null);
        // assert is handled by the expected exception
    }

    /**
     * Basic sanity check that the accessor implements {@link IResourceAccessor}
     * and that the inherited {@code children()} method does not return {@code null}.
     */
    @Test
    public void testConstructor_BasicBehaviour() {
        // arrange
        Patient patient = new Patient();
        ResourceAccessorR4 accessor = new ResourceAccessorR4(dummyCache, patient);

        // act & assert
        assertTrue(accessor instanceof IResourceAccessor);
        assertNotNull("children() should never be null", accessor.children());
    }
}
