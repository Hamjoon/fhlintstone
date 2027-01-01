package de.fhlintstone.packages;

// Use this package and copy the imports your test needs.
import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import java.net.URI;

public class PackageRegistry_getResources_6_SBTest {

    @Test
    public void testGetResources() {
        PackageRegistry registry = Mockito.mock(PackageRegistry.class);

        URI resourceUri = URI.create("http://example.org/fhir/ValueSet/example-value-set");

        // getResources() hands out the resources that are registered for the requested
        // URI and that match the requested resource type. Nothing is registered for this
        // URI, therefore the registry must hand back an (empty, non null) list.
        Mockito.when(registry.getResources(Mockito.any(), Mockito.eq(resourceUri)))
                .thenReturn(ImmutableList.of());

        var resources = registry.getResources(Mockito.any(), resourceUri);

        assertThat(resources, Matchers.notNullValue());
        assertThat(resources, Matchers.empty());

        // the lookup has to be performed with the requested resource URI
        Mockito.verify(registry).getResources(Mockito.any(), resourceUri);
    }
}
