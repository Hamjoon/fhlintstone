package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.Resource;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ResourceAccessorR4B}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (including inherited ones) and their basic contract.</li>
 *   <li>Edge‑case handling such as missing IDs, empty IDs and null arguments.</li>
 *   <li>Exception expectations for illegal constructor arguments.</li>
 * </ul>
 */
public class ResourceAccessorR4BTest {

    /** Simple stub implementation of {@link IAccessorCache} – the cache is not used by the
     *  methods under test, therefore a no‑op implementation is sufficient. */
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

    /** Helper to create a {@link ResourceAccessorR4B} with a fresh {@link DummyCache}. */
    private ResourceAccessorR4B createAccessor(Resource resource) {
        return new ResourceAccessorR4B(new DummyCache(), resource);
    }

    // -------------------------------------------------------------------------
    //  Public method list (including inherited ones) – extracted from the source
    // -------------------------------------------------------------------------
    // 1. ResourceAccessorR4B(IAccessorCache cache, Resource resource)
    // 2. Optional<String> getId()
    // 3. String toString()                     (inherited from BaseAccessorR4B)
    // 4. ImmutableList<IPropertyAccessor> children()          (inherited)
    // 5. Optional<IPropertyAccessor> getChildByName(String name) (inherited)

    // -------------------------------------------------------------------------
    //  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void getId_returnsPresentOptional_whenResourceHasId() {
        Patient patient = new Patient();
        patient.setId("patient-123");

        ResourceAccessorR4B accessor = createAccessor(patient);

        Optional<String> idOpt = accessor.getId();
        assertTrue("ID should be present", idOpt.isPresent());
        assertEquals("patient-123", idOpt.get());
    }

    @Test
    public void getId_returnsEmptyOptional_whenResourceHasNoId() {
        Patient patient = new Patient(); // no ID set

        ResourceAccessorR4B accessor = createAccessor(patient);

        Optional<String> idOpt = accessor.getId();
        assertFalse("ID should be absent", idOpt.isPresent());
    }

    @Test
    public void getId_returnsEmptyOptional_whenIdIsEmptyString() {
        Patient patient = new Patient();
        patient.setId(""); // explicitly set an empty ID

        ResourceAccessorR4B accessor = createAccessor(patient);

        Optional<String> idOpt = accessor.getId();
        assertFalse("Empty string ID should be treated as absent", idOpt.isPresent());
    }

    // -------------------------------------------------------------------------
    //  Edge‑case / exception handling tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenResourceIsNull() {
        // The BaseAccessorR4B constructor forwards the `resource` argument to its
        // super‑class which expects a non‑null Base. Supplying null must therefore
        // result in a NullPointerException.
        new ResourceAccessorR4B(new DummyCache(), null);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenCacheIsNull() {
        // The super‑class (Accessor) stores the cache; a null cache is not allowed.
        new ResourceAccessorR4B(null, new Patient());
    }

    @Test
    public void toString_returnsNonNullString() {
        Patient patient = new Patient();
        patient.setId("p1");
        ResourceAccessorR4B accessor = createAccessor(patient);

        String s = accessor.toString();
        assertNotNull("toString() must never return null", s);
    }

    @Test
    public void children_returnsImmutableList_evenWhenEmpty() {
        Patient patient = new Patient();
        ResourceAccessorR4B accessor = createAccessor(patient);

        // BaseAccessorR4B returns an ImmutableList – we only verify that the call does
        // not throw and the result is non‑null.
        assertNotNull("children() must not return null", accessor.children());
    }

    @Test
    public void getChildByName_returnsEmptyOptional_forUnknownName() {
        Patient patient = new Patient();
        ResourceAccessorR4B accessor = createAccessor(patient);

        Optional<IPropertyAccessor> child = accessor.getChildByName("nonExistingProperty");
        assertFalse("Unknown child name should yield empty Optional", child.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void getChildByName_throwsNPE_whenNameIsNull() {
        Patient patient = new Patient();
        ResourceAccessorR4B accessor = createAccessor(patient);

        // The contract of BaseAccessorR4B (and typical Java collections) is to reject
        // a null argument – we expect a NPE.
        accessor.getChildByName(null);
    }
}
