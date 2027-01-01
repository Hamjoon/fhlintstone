// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.util.ArrayList;

import com.google.common.collect.ImmutableList;

// The class under test and the types it works with.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public ImmutableList<IDependency> getDependents(IDependencyNode dependencyNode)
public class DependencyGraph_getDependents_6_SBTest {

    @Test
    public void testGetDependents() {
        // The node the dependents are requested for. The implementation only uses the
        // resource URI of the node (e.g. for logging), therefore the mock does not need
        // any stubbing - an unstubbed mock is a perfectly valid cache key here.
        final IDependencyNode dependencyNode = Mockito.mock(IDependencyNode.class);

        // A graph that does not contain a single dependency (an IDependency carries the
        // source/target nodes as well as its IDependency.Origin) can not contain any
        // dependent for an arbitrary node. The constructor expects the known nodes as
        // well as the dependencies, therefore both collections are empty here.
        final DependencyGraph dependencyGraph = new DependencyGraph(
                new ArrayList<IDependencyNode>(),
                new ArrayList<IDependency>());

        final ImmutableList<IDependency> dependents = dependencyGraph.getDependents(dependencyNode);

        // getDependents() must never return null - not even for a node the graph does not know.
        assertNotNull("getDependents() must never return null", dependents);

        // ... and it must not contain anything for a graph without dependencies.
        assertThat("a graph without dependencies has no dependents", dependents, Matchers.empty());
        assertEquals("a graph without dependencies has no dependents", 0, dependents.size());

        // The result is served from the node dependents cache, therefore a second call has
        // to deliver exactly the same result instead of failing or returning something else.
        assertThat("the dependents of a node are cached",
                dependencyGraph.getDependents(dependencyNode),
                Matchers.equalTo(dependents));
    }
}
