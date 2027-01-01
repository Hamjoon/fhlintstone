package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r4.model.Resource;
import java.util.Optional;

public class ResourceAccessorR4B_getId_1_SBTest {

    @Test
    public void testGetId() {
        Resource resource = Mockito.mock(Resource.class);
        Mockito.when(resource.hasId()).thenReturn(true);
        Mockito.when(resource.getId()).thenReturn("example-id");

        ResourceAccessorR4B accessor = new ResourceAccessorR4B(resource);

        Optional<String> result = accessor.getId();

        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals("example-id", result.get());
    }
}
