// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public ImmutableSet<Origin> getDependentOrigins(IDependencyNode dependencyNode)
public class DependencyGraph_getDependentOrigins_7_STest {

    @Test
    public void testGetDependentOrigins() {
        // given: a freshly created graph (no nodes, no dependencies) plus two distinct (mocked) nodes
        final Collection<IDependencyNode> nodes = Collections.emptyList();
        final Collection<IDependency> dependencies = Collections.emptyList();

        final DependencyGraph graph = new DependencyGraph(nodes, dependencies);

        final IDependencyNode dependencyNode = Mockito.mock(IDependencyNode.class);
        final IDependencyNode otherNode = Mockito.mock(IDependencyNode.class);

        // when: the dependent origins of the node are queried
        final Set<IDependency.Origin> origins = graph.getDependentOrigins(dependencyNode);

        // then: the contract must be honoured - never null, and empty while no
        //       dependency of the graph points back at the queried node
        assertNotNull("getDependentOrigins must never return null", origins);
        assertTrue("a node without dependents must yield an empty result", origins.isEmpty());

        // and: the query stays stable and side effect free for further calls
        assertThat("an unknown node has no dependent origins",
                graph.getDependentOrigins(otherNode), Matchers.empty());
        assertThat("repeated queries must return the same (empty) result",
                graph.getDependentOrigins(dependencyNode), Matchers.empty());

        // the node itself is only read, never modified by the query
        Mockito.verifyNoMoreInteractions(dependencyNode, otherNode);
    }
}
