// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ResourceAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ResourceAccessorR4
// public Optional<String> getId()
public class ResourceAccessorR4_getId_1_STest {

    @Test
    public void testGetId() {
        // The accessor is built on top of an accessor cache; a plain mock is
        // sufficient here because no cached resource/id is provided.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache);

        Optional<String> id = accessor.getId();

        // getId() signals "no value available" through an empty Optional,
        // therefore it must never return null itself.
        assertNotNull("getId() must always return an Optional, never null", id);

        // Without a backing resource the accessor cannot resolve an identifier.
        assertThat("an accessor without a resource must not report an id",
                id.isPresent(), Matchers.is(false));
    }
}
