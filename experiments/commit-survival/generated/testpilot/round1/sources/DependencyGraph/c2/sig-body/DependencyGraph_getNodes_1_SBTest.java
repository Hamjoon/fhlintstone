package de.fhlintstone.fhir.dependencies;

import java.lang.reflect.Field;

import com.google.common.collect.ImmutableList;

import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class DependencyGraph_getNodes_1_SBTest {

    /**
     * Verifies that {@link DependencyGraph#getNodes()} hands out exactly the node list
     * that the graph holds internally (same elements, same order, same instance).
     */
    @Test
    public void testGetNodes() throws Exception {
        // Two distinct nodes that the graph is supposed to expose.
        IDependencyNode firstNode = Mockito.mock(IDependencyNode.class);
        IDependencyNode secondNode = Mockito.mock(IDependencyNode.class);

        ImmutableList<IDependencyNode> expectedNodes = ImmutableList.of(firstNode, secondNode);

        // Create the graph without running its construction logic and let the real
        // getNodes() implementation serve the node list stored in the graph.
        DependencyGraph graph = Mockito.mock(DependencyGraph.class, Mockito.CALLS_REAL_METHODS);
        Field nodesField = findNodesField(DependencyGraph.class);
        nodesField.setAccessible(true);
        nodesField.set(graph, expectedNodes);

        ImmutableList<IDependencyNode> actualNodes = graph.getNodes();

        // The graph must not report "no nodes" as long as it holds nodes.
        assertThat("getNodes() must return the nodes of the graph", actualNodes, Matchers.notNullValue());
        assertThat("getNodes() must return every node exactly once and in order",
                actualNodes, Matchers.contains(firstNode, secondNode));
        assertEquals("getNodes() must return all registered nodes", 2, actualNodes.size());

        // The accessor simply returns the graph's own (immutable) node list.
        assertSame("getNodes() must return the graph's own node list", expectedNodes, actualNodes);
        assertSame("getNodes() must be stable between calls", actualNodes, graph.getNodes());
    }

    /**
     * Locates the field that keeps the graph's nodes, also looking into super classes.
     */
    private static Field findNodesField(Class<?> type) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField("dependencyNodes");
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("No 'dependencyNodes' field found in " + type.getName());
    }
}
