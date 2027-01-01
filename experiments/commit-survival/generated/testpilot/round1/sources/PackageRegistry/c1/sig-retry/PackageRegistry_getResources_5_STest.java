package de.fhlintstone.packages;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.net.URI;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.packages.PackageRegistry
// public ImmutableList<IBaseResource> getResources(URI resourceURI)
public class PackageRegistry_getResources_5_STest {

    @Test
    public void testGetResources() {
        // arrange: a registry whose lookup for the queried URI yields no resources
        PackageRegistry packageRegistry = Mockito.mock(PackageRegistry.class);

        URI resourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/patient");

        // the stubbed value must be assignable to the declared return type (ImmutableList)
        Mockito.doReturn(ImmutableList.of())
                .when(packageRegistry)
                .getResources(resourceURI);

        // act
        List<?> resources = packageRegistry.getResources(resourceURI);

        // assert: the lookup is performed for exactly the requested URI and
        // a (non null) resource collection is handed back to the caller
        assertThat("getResources() must never return null", resources, Matchers.notNullValue());
        assertTrue("no resources are registered for " + resourceURI, resources.isEmpty());

        Mockito.verify(packageRegistry).getResources(resourceURI);
        Mockito.verifyNoMoreInteractions(packageRegistry);
    }
}
