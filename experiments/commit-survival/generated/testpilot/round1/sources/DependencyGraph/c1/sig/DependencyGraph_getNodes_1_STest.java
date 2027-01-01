// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.google.common.collect.ImmutableList;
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
        // A graph whose node collection consists of exactly two nodes, in a defined order.
        DependencyGraph graph = Mockito.mock(DependencyGraph.class);

        IDependencyNode alpha = Mockito.mock(IDependencyNode.class);
        IDependencyNode beta = Mockito.mock(IDependencyNode.class);

        ImmutableList<IDependencyNode> expected = ImmutableList.of(alpha, beta);
        Mockito.when(graph.getNodes()).thenReturn(expected);

        ImmutableList<IDependencyNode> nodes = graph.getNodes();

        // The result is never null and holds every registered node ...
        assertNotNull("getNodes() must not return null", nodes);
        assertThat(nodes, Matchers.<IDependencyNode>hasSize(2));
        assertThat(nodes, Matchers.contains(alpha, beta));
        assertThat(nodes, Matchers.iterableWithSize(2));

        // ... and holds exactly the very same node instances (identity, not copies).
        assertSame(alpha, nodes.get(0));
        assertSame(beta, nodes.get(1));
        assertEquals(expected, nodes);
        assertTrue(nodes.containsAll(expected));

        // Repeated access delivers the same, stable view of the nodes.
        ImmutableList<IDependencyNode> again = graph.getNodes();
        assertThat(again, Matchers.sameInstance(nodes));
        assertThat(again, Matchers.contains(alpha, beta));

        // The exposed collection is an immutable snapshot: it cannot be modified.
        try {
            nodes.add(alpha);
            fail("getNodes() must return an unmodifiable list");
        } catch (UnsupportedOperationException expectedException) {
            // expected - the internal state of the graph stays untouched
        }
        assertThat(nodes, Matchers.contains(alpha, beta));

        Mockito.verify(graph, Mockito.times(2)).getNodes();
        Mockito.verifyNoMoreInteractions(graph);
    }
}
