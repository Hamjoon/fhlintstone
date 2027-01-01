// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ResourceAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Resource;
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

        // The constructor takes the resource the accessor should wrap as well.
        // A freshly created resource does not carry any identifier yet, so the
        // accessor still has nothing to report.
        Resource resource = new Patient();

        ResourceAccessorR4 accessor = new ResourceAccessorR4(cache, resource);

        Optional<String> id = accessor.getId();

        // getId() signals "no value available" through an empty Optional,
        // therefore it must never return null itself.
        assertNotNull("getId() must always return an Optional, never null", id);

        // A resource without an identifier must not yield an id.
        assertThat("an accessor for a resource without an id must not report an id",
                id.isPresent(), Matchers.is(false));
    }
}
