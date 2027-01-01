package de.fhlintstone.fhir.dependencies;

import com.google.common.collect.ImmutableList;

// Use this package and copy the imports your test needs.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public DependencyGraph(Collection<IDependencyNode>, Collection<IDependency>)
// public ImmutableList<IDependency> getDependencies()
public class DependencyGraph_getDependencies_3_STest {

    @Test
    public void testGetDependencies() {
        // Three independent dependencies - mocks compare by identity, which is
        // exactly what we want when checking the content of the returned list.
        IDependency first = Mockito.mock(IDependency.class);
        IDependency second = Mockito.mock(IDependency.class);
        IDependency third = Mockito.mock(IDependency.class);

        // The constructor expects the nodes first and the dependencies second.
        // The node collection is left empty here because this test only cares
        // about the registered dependencies.
        DependencyGraph graph = new DependencyGraph(ImmutableList.of(),
                ImmutableList.of(first, second, third));

        ImmutableList<IDependency> dependencies = graph.getDependencies();

        // the contract guarantees a non-null, immutable result
        assertNotNull("getDependencies() must never return null", dependencies);
        assertThat("dependencies must be handed out as an immutable list",
                dependencies, Matchers.instanceOf(ImmutableList.class));

        // every registered dependency is exposed exactly once
        assertThat(dependencies, Matchers.hasSize(3));
        assertThat(dependencies, Matchers.containsInAnyOrder(first, second, third));
        assertTrue(dependencies.contains(first));
        assertTrue(dependencies.contains(second));
        assertTrue(dependencies.contains(third));

        // repeated calls deliver the very same, unmodified view
        assertThat(graph.getDependencies(), Matchers.containsInAnyOrder(first, second, third));

        // a graph without any dependency yields an empty (but still non-null) list
        DependencyGraph emptyGraph = new DependencyGraph(ImmutableList.of(),
                ImmutableList.<IDependency>of());
        ImmutableList<IDependency> emptyDependencies = emptyGraph.getDependencies();
        assertNotNull(emptyDependencies);
        assertTrue(emptyDependencies.isEmpty());
        assertThat(emptyDependencies, Matchers.hasSize(0));
    }
}
