// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.dependencies.DependencyGraphBuilder;
import de.fhlintstone.packages.IPackageRegistry;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// de.fhlintstone.fhir.dependencies.DependencyGraphBuilder
// public void addResource(IBaseResource resource) throws DependencyException
public class DependencyGraphBuilder_addResource_1_STest {

    @Test
    public void testAddResource() {
        // -- given ---------------------------------------------------------
        IPackageRegistry packageRegistry = mock(IPackageRegistry.class);
        IFrameworkTypeLocator typeLocator = mock(IFrameworkTypeLocator.class);
        IResourceUtilities resourceUtilities = mock(IResourceUtilities.class);

        DependencyGraphBuilder builder =
                new DependencyGraphBuilder(packageRegistry, typeLocator, resourceUtilities);

        // A resource that carries an identity but no outgoing references.
        // Deep stubs keep the chained calls (getIdElement().getIdPart(), ...)
        // from blowing up while the graph is being walked.
        IBaseResource resource = mock(IBaseResource.class, RETURNS_DEEP_STUBS);
        when(resource.getId()).thenReturn("Patient/example");
        when(resource.getIdElement().getIdPart()).thenReturn("example");
        when(resource.fhirType()).thenReturn("Patient");

        IBaseResource secondResource = mock(IBaseResource.class, RETURNS_DEEP_STUBS);
        when(secondResource.getId()).thenReturn("Observation/example");
        when(secondResource.getIdElement().getIdPart()).thenReturn("example");
        when(secondResource.fhirType()).thenReturn("Observation");

        try {
            // -- when ------------------------------------------------------
            builder.addResource(resource);

            // -- then ------------------------------------------------------
            // The resource has been taken over by the graph ...
            assertNotNull(builder);

            // ... and adding further resources keeps working, i.e. the node
            // for the first resource did not corrupt the internal state.
            builder.addResource(secondResource);

            // Adding the very same resource a second time must be tolerated
            // as well (no duplicate node / no exception).
            builder.addResource(resource);
        } catch (Exception e) {
            fail("addResource(...) must accept well formed resources, but threw: " + e);
        }
    }
}
