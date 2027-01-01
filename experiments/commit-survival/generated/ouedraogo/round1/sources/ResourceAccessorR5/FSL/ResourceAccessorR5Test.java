package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.Optional;

import org.hl7.fhir.r5.model.Resource;
import org.junit.Before;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.ResourceAccessorR5;
import org.mockito.Mockito;

/**
 * Tests for {@link ResourceAccessorR5}.
 */
public class ResourceAccessorR5Test {

    private IAccessorCache cache;

    @Before
    public void setUp() {
        this.cache = Mockito.mock(IAccessorCache.class);
    }

    private Resource createResource(final boolean hasId, final String id) {
        final Resource resource = Mockito.mock(Resource.class);
        Mockito.when(resource.hasId()).thenReturn(hasId);
        Mockito.when(resource.getId()).thenReturn(id);
        return resource;
    }

    @Test
    public void testImplementsResourceAccessorInterfaces() {
        final Resource resource = createResource(false, null);
        final ResourceAccessorR5 accessor = new ResourceAccessorR5(this.cache, resource);

        assertNotNull(accessor);
        assertTrue(accessor instanceof IResourceAccessor);
        assertTrue(accessor instanceof IBaseAccessor);
    }

    @Test
    public void testGetIdReturnsOptionalOfIdIfResourceHasId() {
        final Resource resource = createResource(true, "Patient/123");
        final ResourceAccessorR5 accessor = new ResourceAccessorR5(this.cache, resource);

        final Optional<String> id = accessor.getId();

        assertTrue(id.isPresent());
        assertEquals("Patient/123", id.get());
        Mockito.verify(resource).hasId();
        Mockito.verify(resource).getId();
    }

    @Test
    public void testGetIdReturnsEmptyOptionalIfResourceHasNoId() {
        final Resource resource = createResource(false, null);
        final ResourceAccessorR5 accessor = new ResourceAccessorR5(this.cache, resource);

        final Optional<String> id = accessor.getId();

        assertNotNull(id);
        assertFalse(id.isPresent());
        assertEquals(Optional.empty(), id);
        Mockito.verify(resource).hasId();
        Mockito.verify(resource, Mockito.never()).getId();
    }

    @Test
    public void testGetIdIsStableForRepeatedCalls() {
        final Resource resource = createResource(true, "Encounter/42");
        final ResourceAccessorR5 accessor = new ResourceAccessorR5(this.cache, resource);

        assertEquals(Optional.of("Encounter/42"), accessor.getId());
        assertEquals(Optional.of("Encounter/42"), accessor.getId());
        assertEquals(accessor.getId(), accessor.getId());
    }

    @Test
    public void testGetIdUsesCurrentStateOfWrappedResource() {
        final Resource resource = createResource(false, null);
        final ResourceAccessorR5 accessor = new ResourceAccessorR5(this.cache, resource);

        assertEquals(Optional.empty(), accessor.getId());

        // simulate that the wrapped resource gets an id after the accessor was created
        Mockito.when(resource.hasId()).thenReturn(true);
        Mockito.when(resource.getId()).thenReturn("Observation/9");

        assertEquals(Optional.of("Observation/9"), accessor.getId());
    }

    @Test
    public void testGetIdReturnsEmptyOptionalForBlankCheckedIdWithoutValue() {
        // hasId() == false although getId() delivers a value -> must be ignored
        final Resource resource = createResource(false, "Some/id");
        final ResourceAccessorR5 accessor = new ResourceAccessorR5(this.cache, resource);

        assertFalse(accessor.getId().isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void testGetIdThrowsNullPointerExceptionIfWrappedResourceIsNull() {
        new ResourceAccessorR5(this.cache, null).getId();
    }

    @Test(expected = NullPointerException.class)
    public void testGetIdThrowsNullPointerExceptionIfIdIsNullWhileHasIdIsTrue() {
        final Resource resource = createResource(true, null);
        new ResourceAccessorR5(this.cache, resource).getId();
    }

    @Test
    public void testWrappedResourceIsKeptByReference() throws Exception {
        final Resource resource = createResource(true, "Patient/xyz");
        final ResourceAccessorR5 accessor = new ResourceAccessorR5(this.cache, resource);

        final Field field = ResourceAccessorR5.class.getDeclaredField("resource");
        field.setAccessible(true);

        assertSame(resource, field.get(accessor));
    }

    @Test
    public void testConstructorAcceptsNullCache() {
        final Resource resource = createResource(true, "Group/1");
        final ResourceAccessorR5 accessor = new ResourceAccessorR5(null, resource);

        assertEquals(Optional.of("Group/1"), accessor.getId());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        final Resource resource = createResource(true, "Patient/equals");
        final ResourceAccessorR5 accessor = new ResourceAccessorR5(this.cache, resource);

        assertEquals(accessor, accessor);
        assertEquals(accessor.hashCode(), accessor.hashCode());
        assertNotEquals(accessor, null);
        assertNotEquals(accessor, new Object());

        final Resource otherResource = createResource(true, "Patient/other");
        assertNotEquals(accessor, new ResourceAccessorR5(this.cache, otherResource));
    }
}
