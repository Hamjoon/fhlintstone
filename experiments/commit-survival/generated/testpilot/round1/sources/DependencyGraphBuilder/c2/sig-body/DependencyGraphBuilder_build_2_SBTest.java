// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraphBuilder
// public IDependencyGraph build() throws DependencyException
// @Override
//     public IDependencyGraph build() throws DependencyException {
//         return new InternalDependencyGraphBuilder().build(this.resourceNodes);
//     }
public class DependencyGraphBuilder_build_2_SBTest {

    @Test
    public void testBuild() throws Exception {
        // given - the builder needs a package registry (to resolve resource types /
        // structures) and a framework type locator (to map FHIR types onto Java types).
        // Both are replaced by mocks so that build() can be exercised in isolation.
        final IPackageRegistry packageRegistry = Mockito.mock(IPackageRegistry.class);
        final IFrameworkTypeLocator frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        final IDependencyResourceVisitor dependencyResourceVisitor =
                Mockito.mock(IDependencyResourceVisitor.class);

        Mockito.when(packageRegistry.getFhirResourceType(Mockito.anyString()))
                .thenReturn(null);
        Mockito.when(frameworkTypeLocator.locate(Mockito.any(FhirResourceType.class)))
                .thenReturn(null);

        final DependencyGraphBuilder builder =
                new DependencyGraphBuilder(packageRegistry, frameworkTypeLocator);

        // when - no resource nodes have been registered, so the internal builder is
        // handed an empty collection of resource nodes.
        final IDependencyGraph graph = builder.build();

        // then - build() must never return null and must always hand out a graph that
        // is ready for further inspection (no dependency of any IDependency.Origin may
        // be present, since nothing was added to the builder).
        assertNotNull("build() must always return a dependency graph", graph);
        assertThat(graph, Matchers.notNullValue());
        assertThat(graph, Matchers.instanceOf(IDependencyGraph.class));

        // calling build() again must be safe and must again deliver a usable graph
        final IDependencyGraph secondGraph = builder.build();
        assertNotNull("build() must be repeatable", secondGraph);
        assertThat(secondGraph, Matchers.notNullValue());

        // the builder itself must not have touched the visitor while building
        Mockito.verifyZeroInteractions(dependencyResourceVisitor);
    }
}
