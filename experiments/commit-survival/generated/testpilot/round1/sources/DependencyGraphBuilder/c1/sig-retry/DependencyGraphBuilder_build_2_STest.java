// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

// Only the collaborators that are actually needed are imported here.
import de.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.packages.IPackageRegistry;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.Mockito.mock;

/**
 * Tests {@link DependencyGraphBuilder#build()}.
 *
 * <p>The builder is fed with mocked collaborators (a package registry that supplies the
 * resources, the resource utilities, a framework type locator and a visitor that reports
 * the dependencies of a resource - i.e. the {@link de.fhlintstone.fhir.dependencies.IDependency}
 * entries including their {@code IDependency.Origin}). Since the registry does not report any
 * resource, the resulting graph must simply be an empty, but valid, graph.</p>
 */
public class DependencyGraphBuilder_build_2_STest {

    @Test
    public void testBuild() throws Exception {
        // given - a builder wired with mocked collaborators
        IPackageRegistry packageRegistry = mock(IPackageRegistry.class);
        IResourceUtilities resourceUtilities = mock(IResourceUtilities.class);
        IFrameworkTypeLocator frameworkTypeLocator = mock(IFrameworkTypeLocator.class);
        IDependencyResourceVisitor dependencyVisitor = mock(IDependencyResourceVisitor.class);

        DependencyGraphBuilder builder = new DependencyGraphBuilder(
                packageRegistry,
                resourceUtilities,
                frameworkTypeLocator,
                dependencyVisitor);

        // when - the dependency graph is built
        IDependencyGraph graph = builder.build();

        // then - a (here empty) graph is returned, never null
        assertNotNull("build() must always return a dependency graph", graph);
        assertThat(graph, is(notNullValue()));
    }
}
