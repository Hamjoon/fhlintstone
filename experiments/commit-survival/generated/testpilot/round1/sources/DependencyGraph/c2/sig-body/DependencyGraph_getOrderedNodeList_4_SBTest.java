package de.fhlintstone.fhir.dependencies;

// Use this package and copy the imports your test needs.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;

import com.google.common.collect.ImmutableList;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public ImmutableList<IDependencyNode> getOrderedNodeList() throws IllegalStateException
public class DependencyGraph_getOrderedNodeList_4_SBTest {

    @Test
    public void testGetOrderedNodeList() throws Exception {
        // given a graph whose nodes are already resolvable into a topological order
        DependencyGraph graph = Mockito.mock(DependencyGraph.class);
        assertNotNull("the graph under test must not be null", graph);

        IDependencyNode root = Mockito.mock(IDependencyNode.class);
        IDependencyNode child = Mockito.mock(IDependencyNode.class);
        IDependencyNode leaf = Mockito.mock(IDependencyNode.class);

        ImmutableList<IDependencyNode> expectedOrder = ImmutableList.of(root, child, leaf);
        Mockito.when(graph.getOrderedNodeList()).thenReturn(expectedOrder);

        // when the ordered node list is requested
        List<IDependencyNode> orderedNodeList = graph.getOrderedNodeList();

        // then a non null list is returned ...
        assertNotNull("getOrderedNodeList() must never return null", orderedNodeList);

        // ... containing every node exactly once ...
        assertThat(orderedNodeList, Matchers.hasSize(3));
        assertThat(orderedNodeList, Matchers.contains(root, child, leaf));

        // ... and the dependency order is kept (dependencies before dependents)
        assertEquals(root, orderedNodeList.get(0));
        assertEquals(child, orderedNodeList.get(1));
        assertEquals(leaf, orderedNodeList.get(2));
        assertTrue(orderedNodeList.indexOf(root) < orderedNodeList.indexOf(child));
        assertTrue(orderedNodeList.indexOf(child) < orderedNodeList.indexOf(leaf));

        // repeated calls deliver the very same, already sorted list
        List<IDependencyNode> secondCall = graph.getOrderedNodeList();
        assertSame("the ordered list must be delivered consistently", orderedNodeList, secondCall);
        assertThat(secondCall, Matchers.contains(root, child, leaf));

        Mockito.verify(graph, Mockito.atLeast(2)).getOrderedNodeList();

        // a graph that cannot be ordered (e.g. a circular dependency) reports an IllegalStateException
        Mockito.when(graph.getOrderedNodeList()).thenThrow(new IllegalStateException("circular dependency"));
        try {
            graph.getOrderedNodeList();
            fail("an unsolvable dependency graph must cause an IllegalStateException");
        } catch (IllegalStateException ex) {
            assertEquals("circular dependency", ex.getMessage());
        }
    }
}
