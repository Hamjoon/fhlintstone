package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.IAccessor;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Resource;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ResourceAccessorR5}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Typical case – a resource that has an ID.</li>
 *   <li>Edge case – a resource without an ID.</li>
 *   <li>Error scenario – passing {@code null} as the wrapped resource.</li>
 * </ul>
 */
public class ResourceAccessorR5Test {

    /**
     * Very small stub implementation of {@link IAccessorCache} that does nothing.
     * The accessor under test does not interact with the cache, so returning {@code null}
     * is sufficient for the purposes of these unit tests.
     */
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
     * Verify that {@link ResourceAccessorR5#getId()} returns the ID wrapped in an {@link Optional}
     * when the underlying {@link Resource} actually has an ID.
     */
    @Test
    public void testGetId_WhenResourceHasId_ReturnsOptionalWithId() {
        // Arrange: create a concrete FHIR resource (Patient) and set an ID.
        Patient patient = new Patient();
        String expectedId = "patient-123";
        patient.setId(expectedId);

        // Act: create the accessor and ask for the ID.
        ResourceAccessorR5 accessor = new ResourceAccessorR5(dummyCache, patient);
        Optional<String> actual = accessor.getId();

        // Assert: the optional is present and contains the expected ID.
        assertTrue("ID should be present", actual.isPresent());
        assertEquals("Returned ID should match the one set on the resource", expectedId, actual.get());
    }

    /**
     * Verify that {@link ResourceAccessorR5#getId()} returns {@link Optional#empty()}
     * when the underlying {@link Resource} does not have an ID.
     */
    @Test
    public void testGetId_WhenResourceHasNoId_ReturnsEmptyOptional() {
        // Arrange: a Patient without calling setId().
        Patient patient = new Patient();

        // Act: create the accessor and query for the ID.
        ResourceAccessorR5 accessor = new ResourceAccessorR5(dummyCache, patient);
        Optional<String> actual = accessor.getId();

        // Assert: the optional must be empty.
        assertFalse("ID should be absent when the resource has no ID", actual.isPresent());
    }

    /**
     * Verify that the constructor throws a {@link NullPointerException} when a {@code null}
     * {@link Resource} is supplied. This is the expected behaviour because the superclass
     * {@code BaseAccessorR5} expects a non‑null {@code Base} argument.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullResource_ThrowsNullPointerException() {
        // Act: attempt to create the accessor with a null resource.
        new ResourceAccessorR5(dummyCache, null);
        // The test will pass only if a NullPointerException is thrown.
    }
}
