package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Resource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ResourceAccessorR5Test {

    /**
     * Helper to retrieve the private {@code resource} field from {@link ResourceAccessorR5}
     * using reflection. This confirms that the constructor stores the exact instance
     * that was supplied.
     */
    private static Resource getUnderlyingResource(ResourceAccessorR5 accessor) throws Exception {
        Field field = ResourceAccessorR5.class.getDeclaredField("resource");
        field.setAccessible(true);
        return (Resource) field.get(accessor);
    }

    /**
     * Creates a minimal {@link IAccessorCache} mock. The cache is not used by the
     * current implementation of {@link ResourceAccessorR5}, but the constructor
     * requires a non‑null instance.
     */
    private static IAccessorCache createCacheMock() {
        return Mockito.mock(IAccessorCache.class);
    }

    @Test
    public void constructor_ShouldStoreGivenResource() throws Exception {
        IAccessorCache cache = createCacheMock();
        Patient patient = new Patient(); // concrete subclass of Resource
        patient.setId("patient-123");

        ResourceAccessorR5 accessor = new ResourceAccessorR5(cache, patient);

        // Verify that the private field holds the exact same object we passed in.
        Resource underlying = getUnderlyingResource(accessor);
        assertSame("The accessor should keep a reference to the supplied Resource", patient, underlying);
    }

    @Test
    public void getId_ShouldReturnEmpty_WhenResourceHasNoId() {
        IAccessorCache cache = createCacheMock();
        Patient patient = new Patient(); // no id set => hasId() == false

        ResourceAccessorR5 accessor = new ResourceAccessorR5(cache, patient);

        Optional<String> idOpt = accessor.getId();
        assertNotNull("Optional must never be null", idOpt);
        assertFalse("Expected empty Optional when resource has no id", idOpt.isPresent());
    }

    @Test
    public void getId_ShouldReturnId_WhenResourceHasId() {
        IAccessorCache cache = createCacheMock();
        Patient patient = new Patient();
        patient.setId("patient-456");

        ResourceAccessorR5 accessor = new ResourceAccessorR5(cache, patient);

        Optional<String> idOpt = accessor.getId();
        assertTrue("Expected Optional to be present when id is set", idOpt.isPresent());
        assertEquals("Returned id should match the one set on the resource", "patient-456", idOpt.get());
    }

    @Test
    public void getId_ShouldReturnIdExactlyAsStored_EvenIfIdContainsSpecialChars() {
        IAccessorCache cache = createCacheMock();
        Patient patient = new Patient();
        String complexId = "Pat!ent_#789@?&";
        patient.setId(complexId);

        ResourceAccessorR5 accessor = new ResourceAccessorR5(cache, patient);

        Optional<String> idOpt = accessor.getId();
        assertThat("Complex id should be returned unchanged", idOpt, is(Optional.of(complexId)));
    }

    @Test
    public void childrenAndGetChildByName_ShouldDelegateToBaseAccessorWithoutFailure() {
        // The BaseAccessorR5 implementation is not part of the test scope,
        // but we can at least ensure the methods are callable and return sensible defaults.
        IAccessorCache cache = createCacheMock();
        Patient patient = new Patient();

        ResourceAccessorR5 accessor = new ResourceAccessorR5(cache, patient);

        // children() should never be null – the contract returns an ImmutableList (possibly empty)
        assertNotNull("children() must not return null", accessor.children());

        // getChildByName for an arbitrary name should return an empty Optional (no children in a plain Resource)
        Optional<IPropertyAccessor> child = accessor.getChildByName("nonExisting");
        assertNotNull("getChildByName must never return null", child);
        assertFalse("Expected empty Optional for unknown child name", child.isPresent());
    }

    @Test
    public void toString_ShouldContainResourceClassName() {
        IAccessorCache cache = createCacheMock();
        Patient patient = new Patient();
        patient.setId("p1");

        ResourceAccessorR5 accessor = new ResourceAccessorR5(cache, patient);

        String str = accessor.toString();
        assertThat("toString() should contain the concrete Resource class name",
                str, containsString(Patient.class.getSimpleName()));
        assertThat("toString() should contain the id if present",
                str, containsString("p1"));
    }
}
