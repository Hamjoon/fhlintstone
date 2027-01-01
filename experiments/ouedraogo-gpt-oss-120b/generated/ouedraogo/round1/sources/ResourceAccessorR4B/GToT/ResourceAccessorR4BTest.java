/**
 * JUnit‑4 test suite for {@link de.fhlintstone.accessors.model.ResourceAccessorR4B}.
 *
 * The tests cover:
 *   1. Normal behaviour of {@code getId()} when the wrapped {@link org.hl7.fhir.r4b.model.Resource}
 *      contains an identifier.
 *   2. Edge‑case where the wrapped resource has no identifier – the method must return
 *      {@link java.util.Optional#empty()}.
 *   3. Defensive checks for the constructor when {@code null} arguments are supplied.
 *
 * No external mocking frameworks are used; a tiny concrete implementation of
 * {@link de.fhlintstone.accessors.IAccessorCache} is provided so that the accessor can be
 * instantiated without involving the real cache implementation.
 */
package de.fhlintstone.accessors.model;
import de.fhlintstone.accessors.IAccessor;


import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.Resource;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ResourceAccessorR4BTest {

    /** Simple, no‑op cache implementation used only for construction of the accessor. */
    private static class DummyCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null; // not needed for these tests
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null; // not needed for these tests
        }
    }

    private static final IAccessorCache DUMMY_CACHE = new DummyCache();

    /**
     * Verify that {@code getId()} returns the identifier that is present on the wrapped
     * {@link Resource}.
     */
    @Test
    public void testGetId_WithId_ReturnsOptionalWithValue() {
        // Arrange: create a concrete FHIR resource (Patient) and assign an id.
        Resource patient = new Patient();
        patient.setId("patient-123");

        // Act: wrap the resource with the accessor under test.
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(DUMMY_CACHE, patient);
        Optional<String> result = accessor.getId();

        // Assert: the optional is present and contains the exact id we set.
        assertTrue("Expected an id to be present", result.isPresent());
        assertEquals("patient-123", result.get());
    }

    /**
     * Verify that {@code getId()} returns {@link Optional#empty()} when the wrapped
     * {@link Resource} does not have an identifier.
     */
    @Test
    public void testGetId_WithoutId_ReturnsEmptyOptional() {
        // Arrange: a fresh Patient instance has no id by default.
        Resource patient = new Patient();

        // Act:
        ResourceAccessorR4B accessor = new ResourceAccessorR4B(DUMMY_CACHE, patient);
        Optional<String> result = accessor.getId();

        // Assert:
        assertFalse("Expected no id to be present", result.isPresent());
    }

    /**
     * The constructor should reject a {@code null} cache argument.
     * The expected behaviour (as per typical Java defensive coding) is a
     * {@link NullPointerException}. If the implementation changes, this test will
     * highlight the regression.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullCache_ThrowsNPE() {
        // Arrange:
        Resource patient = new Patient();

        // Act: pass a null cache – the BaseAccessorR4B constructor ultimately
        // calls {@code Objects.requireNonNull(cache)} (implicitly via super‑call).
        new ResourceAccessorR4B(null, patient);
    }

    /**
     * The constructor should reject a {@code null} resource argument.
     * This also results in a {@link NullPointerException} because the super‑class
     * expects a non‑null {@link org.hl7.fhir.r4b.model.Base}.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructor_NullResource_ThrowsNPE() {
        // Act: supply a valid cache but a null resource.
        new ResourceAccessorR4B(DUMMY_CACHE, null);
    }
}
