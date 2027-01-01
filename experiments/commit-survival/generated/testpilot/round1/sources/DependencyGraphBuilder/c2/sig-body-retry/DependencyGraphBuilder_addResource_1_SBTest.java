// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.fhir.dependencies.DependencyGraphBuilder;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.packages.IPackageRegistry;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DependencyGraphBuilder_addResource_1_SBTest {

    @Test
    public void testAddResource() {
        // --- arrange -------------------------------------------------------
        IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class);
        IResourceUtilities resourceUtilities = Mockito.mock(IResourceUtilities.class);
        IFrameworkTypeLocator typeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        IDependencyResourceVisitor visitor = Mockito.mock(IDependencyResourceVisitor.class);

        DependencyGraphBuilder builder =
                new DependencyGraphBuilder(packageRegistry, resourceUtilities, typeLocator, visitor);

        // Two distinct resources (mocks compare by identity, so they are never equal)
        IBaseResource patient = Mockito.mock(IBaseResource.class);
        Mockito.when(patient.fhirType()).thenReturn("Patient");

        IBaseResource observation = Mockito.mock(IBaseResource.class);
        Mockito.when(observation.fhirType()).thenReturn("Observation");

        // --- act + assert: brand new resources are accepted ----------------
        try {
            builder.addResource(patient);
            builder.addResource(observation);
        } catch (DependencyException e) {
            fail("Adding resources that are not part of the graph yet must not throw, but was: "
                    + e.getMessage());
        }

        // --- act + assert: the very same resource may only be added once ---
        try {
            builder.addResource(patient);
            fail("Expected a DependencyException because the resource has already been added "
                    + "to the dependency graph.");
        } catch (DependencyException expected) {
            assertThat(expected.getMessage(), Matchers.containsString("already been added"));
        }
    }
}
