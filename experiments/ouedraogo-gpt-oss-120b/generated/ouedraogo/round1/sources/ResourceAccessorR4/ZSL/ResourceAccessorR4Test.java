package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Resource;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class ResourceAccessorR4Test {

    /**
     * Minimal {@link IAccessorCache} implementation required for constructing
     * {@link ResourceAccessorR4}. The cache is not used by the methods we test,
     * so the implementation can safely return {@code null}.
     */
    private static class SimpleAccessorCache implements IAccessorCache {
        @Override
        public IAccessor getAccessor(Object modelObject) {
            return null;
        }

        @Override
        public <T extends IAccessor> T getAccessor(Object modelObject, Class<T> accessorType) {
            return null;
        }
    }

    /**
     * Concrete subclass of the abstract {@link Resource} class.
     * Only {@link #getResourceType()} is required to be implemented.
     * The returned {@code null} value is acceptable for the current test
     * suite because the type is never inspected by the code under test.
     */
    private static class DummyResource extends Resource {
        @Override
        public ResourceType getResourceType() {
            // Not relevant for the tests – returning {@code null} is sufficient.
            return null;
        }
    }

    /**
     * Verifies that {@link ResourceAccessorR4#getId()} returns an empty
     * {@link Optional} when the wrapped {@link Resource} does not have an
     * identifier.
     */
    @Test
    public void testGetIdWhenResourceHasNoId() {
        // Arrange
        IAccessorCache cache = new SimpleAccessorCache();
        Resource resource = new DummyResource(); // no id is set
        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, resource);

        // Act
        Optional<String> idOptional = accessor.getId();

        // Assert
        assertNotNull("The Optional returned by getId() must never be null", idOptional);
        assertFalse("Expected getId() to be empty when the resource has no id", idOptional.isPresent());
    }

    /**
     * Verifies that {@link ResourceAccessorR4#getId()} returns the correct
     * identifier wrapped in an {@link Optional} when the underlying
     * {@link Resource} contains an id.
     */
    @Test
    public void testGetIdWhenResourceHasId() {
        // Arrange
        IAccessorCache cache = new SimpleAccessorCache();
        DummyResource resource = new DummyResource();
        String expectedId = "patient-123";
        resource.setId(expectedId); // use the standard setter from the FHIR model
        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, resource);

        // Act
        Optional<String> idOptional = accessor.getId();

        // Assert
        assertNotNull("The Optional returned by getId() must never be null", idOptional);
        assertTrue("Expected getId() to contain a value when the resource has an id", idOptional.isPresent());
        assertEquals("The id returned by getId() does not match the one set on the resource",
                expectedId, idOptional.get());
    }

    /**
     * Additional sanity check: the accessor should retain the exact instance
     * of the wrapped {@link Resource}. Since the field is private, we verify
     * this indirectly by confirming that changes to the original resource
     * are reflected when calling {@code getId()} later.
     */
    @Test
    public void testResourceReferenceIsPreserved() {
        // Arrange
        IAccessorCache cache = new SimpleAccessorCache();
        DummyResource resource = new DummyResource();
        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, resource);

        // Initially no id
        assertFalse(accessor.getId().isPresent());

        // Mutate the original resource after the accessor has been created
        String newId = "encounter-456";
        resource.setId(newId);

        // Act
        Optional<String> idOptional = accessor.getId();

        // Assert
        assertTrue("Accessor should reflect the mutated state of the original resource",
                idOptional.isPresent());
        assertEquals("Accessor did not return the updated id from the underlying resource",
                newId, idOptional.get());
    }
}
