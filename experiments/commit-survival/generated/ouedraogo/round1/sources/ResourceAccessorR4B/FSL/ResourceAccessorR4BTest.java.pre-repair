
package de.fhlintstone.accessors.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import java.util.Optional;

import org.hl7.fhir.r4b.model.Observation;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.Resource;
import org.junit.Test;

import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;

/**
 * Tests for {@link ResourceAccessorR4B}.
 *
 * <p>{@code ResourceAccessorR4B#getId()} only evaluates the wrapped FHIR resource, therefore a
 * {@code null} cache is used for construction (no mocking/subclassing of library interfaces is
 * required).</p>
 */
public class ResourceAccessorR4BTest {

    /**
     * Convenience factory so the tests read nicely.
     *
     * @param resource the resource to wrap
     * @return a new accessor without cache
     */
    private static ResourceAccessorR4B accessorOf(final Resource resource) {
        return new ResourceAccessorR4B(null, resource);
    }

    // ------------------------------------------------------------------
    // construction / type hierarchy
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesAccessorForPlainResource() {
        Resource resource = new Resource();
        ResourceAccessorR4B accessor = accessorOf(resource);

        assertNotNull("The accessor must be created", accessor);
        assertTrue("Must implement IResourceAccessor", accessor instanceof IResourceAccessor);
        assertTrue("Must implement IBaseAccessor", accessor instanceof IBaseAccessor);
        assertTrue("Must be a BaseAccessorR4B", accessor instanceof BaseAccessorR4B);
        assertTrue("Must be an Accessor", accessor instanceof Accessor);
    }

    @Test
    public void testConstructorCreatesDistinctAccessorsForSameResource() {
        Resource resource = new Resource();
        resource.setId("same-id");

        ResourceAccessorR4B first = accessorOf(resource);
        ResourceAccessorR4B second = accessorOf(resource);

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame("Each construction yields a new wrapper instance", first, second);
        assertEquals("Both wrappers see the same id", first.getId(), second.getId());
    }

    // ------------------------------------------------------------------
    // getId() - id present
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReturnsIdWhenResourceHasId() {
        Resource resource = new Resource();
        resource.setId("my-resource-id");

        Optional<String> id = accessorOf(resource).getId();

        assertTrue("Id must be present", id.isPresent());
        assertEquals("my-resource-id", id.get());
    }

    @Test
    public void testGetIdReturnsIdOfSubTypeResource() {
        Patient patient = new Patient();
        patient.setId("patient-4711");

        Optional<String> id = accessorOf(patient).getId();

        assertTrue("Id of a Patient must be present", id.isPresent());
        assertEquals("patient-4711", id.get());
    }

    @Test
    public void testGetIdReturnsIdOfAnotherSubTypeResource() {
        Observation observation = new Observation();
        observation.setId("obs-1");

        Optional<String> id = accessorOf(observation).getId();

        assertTrue("Id of an Observation must be present", id.isPresent());
        assertEquals("obs-1", id.get());
    }

    @Test
    public void testGetIdHandlesIdWithSpecialCharacters() {
        Resource resource = new Resource();
        String expected = "a-1_2.b~3";
        resource.setId(expected);

        Optional<String> id = accessorOf(resource).getId();

        assertTrue(id.isPresent());
        assertEquals(expected, id.get());
    }

    @Test
    public void testGetIdIsStableForRepeatedCalls() {
        Resource resource = new Resource();
        resource.setId("stable");
        ResourceAccessorR4B accessor = accessorOf(resource);

        Optional<String> first = accessor.getId();
        Optional<String> second = accessor.getId();

        assertEquals("Repeated calls must return the same value", first, second);
        assertEquals(Optional.of("stable"), first);
    }

    // ------------------------------------------------------------------
    // getId() - no id
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReturnsEmptyOptionalWhenResourceHasNoId() {
        Resource resource = new Resource();

        Optional<String> id = accessorOf(resource).getId();

        assertNotNull("An Optional must always be returned", id);
        assertFalse("A resource without id must yield an empty Optional", id.isPresent());
        assertEquals(Optional.empty(), id);
    }

    @Test
    public void testGetIdReturnsEmptyOptionalForSubTypeResourceWithoutId() {
        Patient patient = new Patient();

        Optional<String> id = accessorOf(patient).getId();

        assertNotNull(id);
        assertFalse(id.isPresent());
    }

    // ------------------------------------------------------------------
    // getId() - reflects the wrapped resource
    // ------------------------------------------------------------------

    @Test
    public void testGetIdReflectsIdAssignedAfterConstruction() {
        Resource resource = new Resource();
        ResourceAccessorR4B accessor = accessorOf(resource);

        assertFalse("Without an id the Optional must be empty", accessor.getId().isPresent());

        resource.setId("later-id");

        Optional<String> id = accessor.getId();
        assertTrue(id.isPresent());
        assertEquals("later-id", id.get());
    }

    @Test
    public void testGetIdReflectsChangedId() {
        Resource resource = new Resource();
        resource.setId("first");
        ResourceAccessorR4B accessor = accessorOf(resource);
        assertEquals(Optional.of("first"), accessor.getId());

        resource.setId("second");

        assertEquals("The accessor delegates to the wrapped resource", Optional.of("second"),
                accessor.getId());
    }

    @Test
    public void testGetIdDoesNotMixUpDifferentResources() {
        Resource withId = new Resource();
        withId.setId("known");
        Resource withoutId = new Resource();

        assertEquals(Optional.of("known"), accessorOf(withId).getId());
        assertFalse(accessorOf(withoutId).getId().isPresent());
    }
}

