// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import com.google.common.collect.ImmutableList;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public ImmutableList<IDependencyNode> getOrderedNodeList() throws IllegalStateException
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependencyNode;

import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

public class DependencyGraph_getOrderedNodeList_4_STest {

    @Test
    public void testGetOrderedNodeList() {
        // a freshly created graph does not contain any node yet
        DependencyGraph graph = new DependencyGraph(
                Collections.<IDependencyNode>emptyList(),
                Collections.emptyList());

        ImmutableList<IDependencyNode> orderedNodeList = graph.getOrderedNodeList();

        // the ordered node list is always provided (never null) ...
        assertNotNull("getOrderedNodeList() must not return null", orderedNodeList);

        // ... and is empty as long as no node has been registered
        assertThat("an empty graph must not yield any ordered node",
                orderedNodeList, Matchers.<IDependencyNode>empty());

        // the query is side effect free, therefore repeated calls deliver the same result
        ImmutableList<IDependencyNode> orderedNodeListAgain = graph.getOrderedNodeList();
        assertThat("repeated calls must return the same ordered node list",
                orderedNodeListAgain, Matchers.equalTo(orderedNodeList));
    }
}
