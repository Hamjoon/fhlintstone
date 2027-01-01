// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r4.model.Resource;

// de.fhlintstone.accessors.model.ResourceAccessorR4
// public Optional<String> getId()
// @Override
//     public Optional<String> getId() {
//         if (this.resource.hasId()) {
//             return Optional.of(this.resource.getId());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ResourceAccessorR4_getId_1_SBTest {

    @Test
    public void testGetId() {
        // Case 1: the wrapped resource does have an id -> Optional containing that id
        IAccessorCache cacheWithId = Mockito.mock(IAccessorCache.class);
        Resource resourceWithId = Mockito.mock(Resource.class);
        Mockito.when(resourceWithId.hasId()).thenReturn(true);
        Mockito.when(resourceWithId.getId()).thenReturn("Patient/123");

        ResourceAccessorR4 accessorWithId = new ResourceAccessorR4(cacheWithId, resourceWithId);

        Optional<String> resultWithId = accessorWithId.getId();
        assertThat(resultWithId.isPresent(), Matchers.is(true));
        assertThat(resultWithId.get(), Matchers.equalTo("Patient/123"));
        assertThat(resultWithId, Matchers.equalTo(Optional.of("Patient/123")));

        // Case 2: the wrapped resource has no id -> Optional.empty()
        IAccessorCache cacheWithoutId = Mockito.mock(IAccessorCache.class);
        Resource resourceWithoutId = Mockito.mock(Resource.class);
        Mockito.when(resourceWithoutId.hasId()).thenReturn(false);

        ResourceAccessorR4 accessorWithoutId = new ResourceAccessorR4(cacheWithoutId, resourceWithoutId);

        Optional<String> resultWithoutId = accessorWithoutId.getId();
        assertThat(resultWithoutId.isPresent(), Matchers.is(false));
        assertThat(resultWithoutId, Matchers.equalTo(Optional.empty()));
    }
}
