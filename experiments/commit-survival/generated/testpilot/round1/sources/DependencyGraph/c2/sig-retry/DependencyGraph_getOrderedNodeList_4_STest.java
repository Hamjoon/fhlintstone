// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

// Same package - the types below resolve without an explicit import,
// they are kept here for documentation purposes only.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public DependencyGraph(Collection<IDependencyNode>, Collection<IDependency>)
// public ImmutableList<IDependencyNode> getOrderedNodeList() throws IllegalStateException
public class DependencyGraph_getOrderedNodeList_4_STest {

    @Test
    public void testGetOrderedNodeList() {
        // A freshly created graph does not contain any node yet, therefore the
        // topologically ordered node list has to be empty (and must not be null).
        Collection<IDependencyNode> nodes = Collections.emptyList();
        Collection<IDependency> dependencies = Collections.emptyList();

        DependencyGraph graph = new DependencyGraph(nodes, dependencies);

        List<IDependencyNode> orderedNodeList = graph.getOrderedNodeList();

        assertNotNull("getOrderedNodeList() must never return null", orderedNodeList);
        assertTrue("A graph without nodes must not deliver any node",
                orderedNodeList.isEmpty());
        assertThat(orderedNodeList, Matchers.<IDependencyNode>empty());

        // The contract promises an immutable view: modifying it has to fail and
        // the content of the list must stay untouched.
        try {
            orderedNodeList.add(null);
            fail("The returned node list is expected to be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected for an ImmutableList
        }

        // Repeated calls have to deliver a stable, consistent result.
        assertEquals(orderedNodeList, graph.getOrderedNodeList());
        assertThat(graph.getOrderedNodeList(), Matchers.<IDependencyNode>hasSize(0));
    }
}
