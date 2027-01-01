// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public ImmutableList<IDependency> getDependencies(IDependencyNode dependencyNode)
public class DependencyGraph_getDependencies_5_STest {

    @Test
    public void testGetDependencies() {
        // Arrange: a freshly created graph (built from empty node/dependency collections)
        // and a stand-in node that is not part of any dependency relation, so the graph
        // cannot resolve any incoming/outgoing edge for it.
        final DependencyGraph graph = new DependencyGraph(ImmutableList.<IDependencyNode>of(),
                ImmutableList.<IDependency>of());
        final IDependencyNode dependencyNode = Mockito.mock(IDependencyNode.class);
        Mockito.when(dependencyNode.toString()).thenReturn("unknown-node");

        // Act
        final ImmutableList<IDependency> dependencies = graph.getDependencies(dependencyNode);

        // Assert: the contract guarantees a (possibly empty) immutable list instead of null,
        // and repeated queries for the same node must deliver the very same result.
        assertThat("getDependencies must never return null", dependencies, Matchers.notNullValue());
        assertThat("the returned collection has to be immutable",
                dependencies, Matchers.instanceOf(ImmutableList.class));

        final ImmutableList<IDependency> again = graph.getDependencies(dependencyNode);
        assertThat("repeated lookups must be stable", again, Matchers.equalTo(dependencies));

        // An isolated node contributes no dependencies at all.
        assertThat(dependencies, Matchers.empty());
    }
}
