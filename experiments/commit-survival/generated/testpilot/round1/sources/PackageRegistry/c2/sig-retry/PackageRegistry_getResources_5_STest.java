// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.net.URI;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.packages.PackageRegistry
// public ImmutableList<IBaseResource> getResources(URI resourceURI)
public class PackageRegistry_getResources_5_STest {

    /** A canonical FHIR canonical URL that is looked up in the registry. */
    private static final String PATIENT_STRUCTURE_DEFINITION_URL =
            "http://hl7.org/fhir/StructureDefinition/Patient";

    private IResourceUtilities resourceUtilities;
    private IContextProvider contextProvider;

    private PackageRegistry registry;

    @Before
    public void setUp() {
        // The registry is exercised in isolation: its collaborators are replaced by
        // mocks so that only the lookup behaviour of getResources(URI) is tested.
        resourceUtilities = Mockito.mock(IResourceUtilities.class);
        contextProvider = Mockito.mock(IContextProvider.class);

        // The constructor expects the context provider first and the resource
        // utilities second - the previous order caused a compile time type mismatch.
        registry = new PackageRegistry(contextProvider, resourceUtilities);
    }

    @Test
    public void testGetResources() {
        final URI resourceUri = URI.create(PATIENT_STRUCTURE_DEFINITION_URL);

        // When the resources for a URI are requested ...
        final List<?> resources = registry.getResources(resourceUri);

        // ... then a (possibly empty, but never null) list of resources is returned ...
        assertThat("getResources() must never return null", resources, notNullValue());

        // ... and the lookup is stable/deterministic for the same URI.
        final List<?> resourcesOnSecondLookup = registry.getResources(resourceUri);
        assertEquals("Looking up the same URI twice must return the same resources",
                resources, resourcesOnSecondLookup);

        // An unrelated URI is resolved independently and does not break the registry.
        final URI unknownUri = URI.create("http://example.org/FHIR/UnknownResource/does-not-exist");
        assertThat("getResources() must handle unknown URIs gracefully",
                registry.getResources(unknownUri), notNullValue());
    }
}
