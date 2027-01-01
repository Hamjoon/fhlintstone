package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Resource;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ResourceAccessorR5}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal behaviour of {@link ResourceAccessorR5#getId()} when the wrapped resource
 *       has an id;</li>
 *   <li>behaviour when the wrapped resource has no id (empty {@link Optional});</li>
 *   <li>edge cases such as an empty string id, {@code null} cache, and {@code null}
 *       resource arguments.</li>
 * </ul>
 *
 * No external mocking frameworks are used – a tiny concrete implementation of
 * {@link IAccessorCache} is provided inside the test class.
 */
public class ResourceAccessorR5Test {

    /** Minimal stub for {@link IAccessorCache}. All methods return {@code null}. */
    private static class DummyCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    private final IAccessorCache dummyCache = new DummyCache();

    /** -------------------------------------------------------------------------
     *  1. Normal case – resource has a non‑empty id.
     * -------------------------------------------------------------------------
     */
    @Test
    public void getId_returnsId_whenResourceHasId() {
        // arrange
        Patient patient = new Patient();
        patient.setId("patient-123");               // set a valid id
        ResourceAccessorR5 accessor = new ResourceAccessorR5(dummyCache, patient);

        // act
        Optional<String> idOpt = accessor.getId();

        // assert
        assertTrue("Optional should be present when resource has an id", idOpt.isPresent());
        assertEquals("patient-123", idOpt.get());
    }

    /** -------------------------------------------------------------------------
     *  2. Edge case – resource has no id (hasId() == false).
     * -------------------------------------------------------------------------
     */
    @Test
    public void getId_returnsEmptyOptional_whenResourceHasNoId() {
        // arrange
        Patient patient = new Patient();            // no id set
        ResourceAccessorR5 accessor = new ResourceAccessorR5(dummyCache, patient);

        // act
        Optional<String> idOpt = accessor.getId();

        // assert
        assertFalse("Optional should be empty when resource has no id", idOpt.isPresent());
    }

    /** -------------------------------------------------------------------------
     *  3. Edge case – resource id is an empty string.
     *      According to the FHIR model {@code hasId()} returns {@code false}
     *      for an empty id, therefore we expect an empty {@link Optional}.
     * -------------------------------------------------------------------------
     */
    @Test
    public void getId_returnsEmptyOptional_whenIdIsEmptyString() {
        // arrange
        Patient patient = new Patient();
        patient.setId("");                          // empty string id
        ResourceAccessorR5 accessor = new ResourceAccessorR5(dummyCache, patient);

        // act
        Optional<String> idOpt = accessor.getId();

        // assert
        assertFalse("Empty string id should be treated as no id", idOpt.isPresent());
    }

    /** -------------------------------------------------------------------------
     *  4. Edge case – constructor receives a {@code null} cache.
     *      The class does not dereference the cache, so construction must succeed.
     * -------------------------------------------------------------------------
     */
    @Test
    public void constructor_allowsNullCache() {
        // arrange
        Patient patient = new Patient();
        patient.setId("null-cache-test");

        // act
        ResourceAccessorR5 accessor = new ResourceAccessorR5(null, patient);

        // assert
        assertNotNull("Accessor should be created even when cache is null", accessor);
        assertEquals("null-cache-test", accessor.getId().orElse(null));
    }

    /** -------------------------------------------------------------------------
     *  5. Error scenario – constructor receives a {@code null} resource.
     *      Subsequent calls to {@code getId()} would dereference the resource,
     *      so the constructor is expected to throw a {@link NullPointerException}.
     * -------------------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenResourceIsNull() {
        // act
        new ResourceAccessorR5(dummyCache, null);
        // NPE is expected; test passes because of the @Test(expected=…) annotation.
    }
}
