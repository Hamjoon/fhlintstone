// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.util.Collections;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public ImmutableSet<Origin> getDependentOrigins(IDependencyNode dependencyNode)
public class DependencyGraph_getDependentOrigins_7_STest {

    @Test
    public void testGetDependentOrigins() {
        // Two nodes of the graph: the "source" node is referenced by the "target" node.
        IDependencyNode source = Mockito.mock(IDependencyNode.class);
        IDependencyNode target = Mockito.mock(IDependencyNode.class);

        // Take the first available origin so that the test does not depend on a
        // concrete enum constant of IDependency.Origin.
        Origin origin = IDependency.Origin.values()[0];

        IDependency dependency = Mockito.mock(IDependency.class);
        Mockito.when(dependency.getOrigin()).thenReturn(origin);
        Mockito.when(dependency.getSource()).thenReturn(source);
        Mockito.when(dependency.getTarget()).thenReturn(target);

        DependencyGraph graph = new DependencyGraph(Collections.singletonList(dependency));

        // The target node is depended upon, therefore the origin of the dependency
        // pointing at it has to be reported.
        assertThat(graph.getDependentOrigins(target), Matchers.contains(origin));

        // The source node has no dependents in this graph, so no origin is returned.
        assertTrue("Expected no dependent origins for the source node.",
                graph.getDependentOrigins(source).isEmpty());

        // A node that is not part of any dependency yields an empty result as well.
        IDependencyNode unknown = Mockito.mock(IDependencyNode.class);
        assertNotNull(graph.getDependentOrigins(unknown));
        assertTrue("Expected an empty result for an unknown node.",
                graph.getDependentOrigins(unknown).isEmpty());
    }
}
