package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Patient;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ResourceAccessorR5}.
 *
 * Public API extracted from the class:
 * <ul>
 *   <li>public ResourceAccessorR5(IAccessorCache cache, Resource resource)</li>
 *   <li>public Optional&lt;String&gt; getId()</li>
 * </ul>
 *
 * The class also inherits the following public methods from {@link BaseAccessorR5}:
 * <ul>
 *   <li>public String toString()</li>
 *   <li>public com.google.common.collect.ImmutableList&lt;IPropertyAccessor&gt; children()</li>
 *   <li>public Optional&lt;IPropertyAccessor&gt; getChildByName(String name)</li>
 * </ul>
 *
 * The tests below focus on the behaviour of {@code getId()} and on the constructor’s
 * handling of null arguments.  The inherited methods are not exercised because they
 * delegate to the base class which is outside the scope of this test suite.
 */
public class ResourceAccessorR5Test {

    /** Simple stub implementation of {@link IAccessorCache} – it is not used by the
     *  methods under test, but the constructor of {@link ResourceAccessorR5}
     *  requires a non‑null instance. */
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

    /** -----------------------------------------------------------------------
     *  Basic functionality tests for {@code getId()}
     *  ---------------------------------------------------------------------*/

    @Test
    public void getId_returnsIdWhenResourceHasId() {
        // Arrange – create a concrete Resource (Patient) and set an ID
        Patient patient = new Patient();
        patient.setId("patient-123");

        ResourceAccessorR5 accessor = new ResourceAccessorR5(dummyCache, patient);

        // Act
        Optional<String> result = accessor.getId();

        // Assert
        assertTrue("Expected Optional to be present", result.isPresent());
        assertEquals("patient-123", result.get());
    }

    @Test
    public void getId_returnsEmptyWhenResourceHasNoId() {
        // Arrange – Patient without an ID
        Patient patient = new Patient(); // no call to setId()

        ResourceAccessorR5 accessor = new ResourceAccessorR5(dummyCache, patient);

        // Act
        Optional<String> result = accessor.getId();

        // Assert
        assertFalse("Expected Optional to be empty", result.isPresent());
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case / exception handling tests
     *  ---------------------------------------------------------------------*/

    @Test
    public void getId_returnsEmptyWhenIdIsExplicitlySetToNull() {
        // Some FHIR implementations treat a null id as “no id”.  We simulate this
        // by creating a Patient and clearing the id after setting it.
        Patient patient = new Patient();
        patient.setId("temp-id");
        patient.setId(null); // clear the id – hasId() should now be false

        ResourceAccessorR5 accessor = new ResourceAccessorR5(dummyCache, patient);
        Optional<String> result = accessor.getId();

        assertFalse("Expected Optional to be empty after clearing the id", result.isPresent());
    }

    @Test
    public void getId_returnsEmptyWhenIdIsEmptyString() {
        // An empty string is a valid value for the underlying FHIR model but
        // {@code hasId()} returns false for it.  Verify that the accessor mirrors
        // that behaviour.
        Patient patient = new Patient();
        patient.setId(""); // set to empty string

        ResourceAccessorR5 accessor = new ResourceAccessorR5(dummyCache, patient);
        Optional<String> result = accessor.getId();

        // Depending on the FHIR library, hasId() may be false for empty strings.
        // The contract of ResourceAccessorR5 is to return Optional.empty() when
        // hasId() is false.
        assertFalse("Expected Optional to be empty for empty-string id", result.isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenCacheIsNull() {
        // The base class does not guard against a null cache, so a NPE is expected
        // when the super‑constructor tries to store the cache.
        new ResourceAccessorR5(null, new Patient());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_throwsNPE_whenResourceIsNull() {
        // Passing a null Resource should cause a NPE when the accessor attempts to
        // use the resource (e.g., in getId()).
        new ResourceAccessorR5(dummyCache, null);
    }

    @Test
    public void getId_multipleCalls_consistentResult() {
        Patient patient = new Patient();
        patient.setId("consistent-id");

        ResourceAccessorR5 accessor = new ResourceAccessorR5(dummyCache, patient);

        // Call getId() several times and ensure the same Optional is returned each time.
        for (int i = 0; i < 5; i++) {
            Optional<String> opt = accessor.getId();
            assertTrue(opt.isPresent());
            assertEquals("consistent-id", opt.get());
        }
    }
}
