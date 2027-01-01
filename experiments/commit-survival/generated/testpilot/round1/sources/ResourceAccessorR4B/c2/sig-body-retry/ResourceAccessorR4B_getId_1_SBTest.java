package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r4b.model.Resource;
import org.hl7.fhir.r4b.model.IdType;
import java.util.Optional;

public class ResourceAccessorR4B_getId_1_SBTest {

    @Test
    public void testGetId() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Resource resource = Mockito.mock(Resource.class);
        Mockito.when(resource.hasId()).thenReturn(true);
        Mockito.when(resource.getId()).thenReturn("example-id");

        IdType idType = new IdType("example-id");
        Mockito.when(resource.getIdElement()).thenReturn(idType);

        ResourceAccessorR4B accessor = new ResourceAccessorR4B(cache, resource);

        Optional<String> result = accessor.getId();

        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals("example-id", result.get());
    }
}
