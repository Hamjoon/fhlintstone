package de.fhlintstone.fhir.dependencies;

import java.lang.reflect.Field;

import com.google.common.collect.ImmutableList;

// Use this package and copy the imports your test needs.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DependencyGraph_getNodes_1_SBTest {

    @Test
    public void testGetNodes() throws Exception {
        // Create a graph instance without running its constructor and make sure the
        // real implementation of getNodes() is executed (not a stubbed one).
        DependencyGraph graph = Mockito.mock(DependencyGraph.class);
        Mockito.doCallRealMethod().when(graph).getNodes();

        IDependencyNode firstNode = Mockito.mock(IDependencyNode.class);
        IDependencyNode secondNode = Mockito.mock(IDependencyNode.class);
        ImmutableList<IDependencyNode> expectedNodes = ImmutableList.of(firstNode, secondNode);

        // Inject the nodes the graph should expose.
        Field nodesField = DependencyGraph.class.getDeclaredField("dependencyNodes");
        nodesField.setAccessible(true);
        nodesField.set(graph, expectedNodes);

        ImmutableList<IDependencyNode> actualNodes = graph.getNodes();

        // getNodes() must deliver the nodes of the graph ...
        assertThat("getNodes() must not return null", actualNodes, Matchers.notNullValue());
        assertThat("getNodes() must return the nodes of the graph",
                actualNodes, Matchers.sameInstance(expectedNodes));
        // ... completely and in their original order ...
        assertThat("getNodes() must return every node in its original order",
                actualNodes, Matchers.contains(firstNode, secondNode));
        assertThat("getNodes() must return exactly two nodes",
                actualNodes, Matchers.hasSize(2));
        // ... and repeated calls must return the very same collection.
        assertThat("repeated calls must return the same collection",
                graph.getNodes(), Matchers.sameInstance(actualNodes));

        // The returned collection must not be modifiable.
        try {
            actualNodes.add(firstNode);
            fail("getNodes() must return an immutable list of nodes");
        } catch (UnsupportedOperationException expectedException) {
            // expected - the returned list is immutable
        }
    }
}
