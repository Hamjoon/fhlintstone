// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.util.List;

import com.google.common.collect.ImmutableList;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
// Use IDependency.Origin.
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public ImmutableList<IDependencyNode> getNodes()
public class DependencyGraph_getNodes_1_STest {

    @Test
    public void testGetNodes() {
        // Isolate the collaborator so that only getNodes() is exercised.
        DependencyGraph graph = Mockito.mock(DependencyGraph.class);

        IDependencyNode firstNode = Mockito.mock(IDependencyNode.class);
        IDependencyNode secondNode = Mockito.mock(IDependencyNode.class);

        ImmutableList<IDependencyNode> expectedNodes = ImmutableList.of(firstNode, secondNode);
        Mockito.when(graph.getNodes()).thenReturn(expectedNodes);

        ImmutableList<IDependencyNode> actualNodes = graph.getNodes();

        // getNodes() must hand out a (non null) immutable list of the graph's nodes ...
        assertNotNull("getNodes() must never return null", actualNodes);
        assertThat(actualNodes, Matchers.equalTo(expectedNodes));
        assertThat(actualNodes, Matchers.not(Matchers.<IDependencyNode>empty()));

        // ... containing every node exactly once and in insertion order ...
        assertEquals(expectedNodes.size(), actualNodes.size());
        assertEquals(2, actualNodes.size());
        assertSame(firstNode, actualNodes.get(0));
        assertSame(secondNode, actualNodes.get(1));
        assertTrue(actualNodes.contains(firstNode));
        assertTrue(actualNodes.contains(secondNode));

        // ... and the accessor is simply read only, i.e. repeatable/stable.
        List<IDependencyNode> repeatedNodes = graph.getNodes();
        assertEquals(actualNodes, repeatedNodes);

        Mockito.verify(graph, Mockito.atLeastOnce()).getNodes();
    }
}
