// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.Resource;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ResourceAccessorR5
// public Optional<String> getId()
// @Override
//     public Optional<String> getId() {
//         if (this.resource.hasId()) {
//             return Optional.of(this.resource.getId());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ResourceAccessorR5_getId_1_SBTest {

    @Test
    public void testGetId() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- resource carrying an id -> Optional containing that id ---
        Resource resourceWithId = new Resource();
        resourceWithId.setId("abc123");

        ResourceAccessorR5 accessorWithId = new ResourceAccessorR5(cache, resourceWithId);

        Optional<String> resultWithId = accessorWithId.getId();
        assertNotNull("getId() must never return null", resultWithId);
        assertTrue("getId() must be present for a resource having an id", resultWithId.isPresent());
        assertThat(resultWithId, Matchers.equalTo(Optional.of("abc123")));
        assertThat(resultWithId.get(), Matchers.is("abc123"));

        // --- resource without an id -> Optional.empty() ---
        Resource resourceWithoutId = new Resource();
        assertFalse("precondition: the resource must not have an id", resourceWithoutId.hasId());

        ResourceAccessorR5 accessorWithoutId = new ResourceAccessorR5(cache, resourceWithoutId);

        Optional<String> resultWithoutId = accessorWithoutId.getId();
        assertNotNull("getId() must never return null", resultWithoutId);
        assertFalse("getId() must be empty for a resource without an id", resultWithoutId.isPresent());
        assertThat(resultWithoutId, Matchers.equalTo(Optional.<String>empty()));
    }
}
