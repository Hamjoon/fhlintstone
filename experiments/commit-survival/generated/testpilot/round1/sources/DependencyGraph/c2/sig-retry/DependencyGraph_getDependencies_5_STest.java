// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
// Same package - no import required, but kept explicit for clarity:
import de.fhlintstone.fhir.dependencies.IDependencyNode;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public DependencyGraph(Collection<IDependencyNode>, Collection<IDependency>)
// public ImmutableList<IDependency> getDependencies(IDependencyNode dependencyNode)
public class DependencyGraph_getDependencies_5_STest {

    @Test
    public void testGetDependencies() {
        // given: a freshly created graph (built from an empty set of nodes and an
        // empty set of dependencies) and a single (mocked) node that carries no
        // registered dependencies of its own.
        DependencyGraph dependencyGraph = new DependencyGraph(
                ImmutableList.<IDependencyNode>of(),
                ImmutableList.<IDependency>of());
        IDependencyNode dependencyNode = Mockito.mock(IDependencyNode.class);

        // when: the dependencies of the node are requested from the graph.
        ImmutableList<IDependency> dependencies = dependencyGraph.getDependencies(dependencyNode);

        // then: the contract guarantees a non-null, immutable list ...
        assertNotNull("getDependencies() must never return null", dependencies);
        assertThat("the result must be delivered as an ImmutableList",
                dependencies, Matchers.instanceOf(ImmutableList.class));

        // ... which is empty for a node without dependencies ...
        assertTrue("a node without dependencies must yield an empty result",
                dependencies.isEmpty());
        assertEquals("a node without dependencies must yield an empty result",
                0, dependencies.size());

        // ... and repeated queries stay stable (no side effects, no re-computation drift).
        ImmutableList<IDependency> dependenciesAgain = dependencyGraph.getDependencies(dependencyNode);
        assertNotNull("repeated calls must never return null", dependenciesAgain);
        assertEquals("repeated calls must return an equivalent result",
                dependencies, dependenciesAgain);
    }
}
