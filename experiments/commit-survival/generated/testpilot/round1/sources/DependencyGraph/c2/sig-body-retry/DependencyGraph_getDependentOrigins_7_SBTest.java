// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import com.google.common.collect.ImmutableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;
import java.util.Collection;

/**
 * Unit test for {@link DependencyGraph#getDependentOrigins(IDependencyNode)}.
 */
public class DependencyGraph_getDependentOrigins_7_SBTest {

    @Test
    public void testGetDependentOrigins() {
        // Given an empty graph and a (mocked) node that is not part of it ...
        final Collection<IDependencyNode> nodes = ImmutableSet.of();
        final Collection<IDependency> dependencies = ImmutableSet.of();
        final DependencyGraph graph = new DependencyGraph(nodes, dependencies);

        final IDependencyNode dependencyNode = Mockito.mock(IDependencyNode.class);
        Mockito.when(dependencyNode.getResourceURI())
               .thenReturn(URI.create("http://example.org/FHIR/StructureDefinition/example"));

        // ... the query must not fail and must deliver a usable result ...
        final ImmutableSet<IDependency.Origin> origins = graph.getDependentOrigins(dependencyNode);

        assertNotNull("getDependentOrigins() must never return null", origins);

        // ... no origin of the graph depends on the queried node, therefore the result is empty.
        assertThat("No dependent origin is registered for the queried node", origins, Matchers.empty());
        assertEquals("The number of dependent origins must be zero", 0, origins.size());

        // The result is served from the node -> origins cache, hence it stays stable.
        assertEquals("Repeated queries must return the same cached result",
                origins, graph.getDependentOrigins(dependencyNode));
    }
}
