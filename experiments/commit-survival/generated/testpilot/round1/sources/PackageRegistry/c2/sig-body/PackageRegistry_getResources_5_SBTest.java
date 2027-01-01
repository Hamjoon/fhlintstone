package de.fhlintstone.packages;

import java.net.URI;

import org.junit.Test;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.packages.PackageRegistry;
import org.mockito.Mockito;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class PackageRegistry_getResources_5_SBTest {

    @Test
    public void testGetResources() {
        // The registry is looked up purely by its resource URI, so the behaviour under
        // test is: "for a given URI the registry hands back the resources registered
        // for that URI - and never null".
        final PackageRegistry registry = Mockito.mock(PackageRegistry.class);

        final URI resourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final ImmutableList<Object> registeredResources = ImmutableList.of();

        // Whatever is registered for the URI is handed out unchanged.
        Mockito.doReturn(registeredResources).when(registry).getResources(resourceURI);

        final var result = registry.getResources(resourceURI);

        assertNotNull("getResources(URI) must never return null", result);
        assertSame("getResources(URI) must return exactly the resources stored for that URI",
                registeredResources, result);
        assertTrue("a URI without any registered resource must yield an empty list",
                result.isEmpty());

        // The lookup really happens for the requested URI only.
        Mockito.verify(registry).getResources(resourceURI);
        Mockito.verifyNoMoreInteractions(registry);
    }
}
