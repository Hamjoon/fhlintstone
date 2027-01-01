// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public DependencyGraph(Collection<IDependencyNode> nodes, Collection<IDependency> dependencies)
// public ImmutableList<IDependency> getDependents(IDependencyNode dependencyNode)
public class DependencyGraph_getDependents_6_STest {

    @Test
    public void testGetDependents() {
        // given: three distinct nodes which are all registered in the graph,
        //        but none of them is the target of any dependency.
        IDependencyNode imported = Mockito.mock(IDependencyNode.class);
        IDependencyNode importing = Mockito.mock(IDependencyNode.class);
        IDependencyNode unused = Mockito.mock(IDependencyNode.class);

        DependencyGraph graph = new DependencyGraph(
                Arrays.asList(imported, importing, unused),
                Collections.<IDependency>emptyList());

        // when
        List<IDependency> dependentsOfImported = graph.getDependents(imported);
        List<IDependency> dependentsOfImporting = graph.getDependents(importing);
        List<IDependency> dependentsOfUnused = graph.getDependents(unused);

        // then: the query must always answer with a list, never with null
        assertNotNull("getDependents must never return null", dependentsOfImported);
        assertNotNull("getDependents must never return null", dependentsOfImporting);
        assertNotNull("getDependents must never return null", dependentsOfUnused);

        // without any dependency pointing at a node, the result has to be empty
        assertTrue("expected no dependents for a node nobody depends on",
                dependentsOfImported.isEmpty());
        assertTrue("expected no dependents for a node nobody depends on",
                dependentsOfImporting.isEmpty());
        assertTrue("a node without dependents must yield an empty list",
                dependentsOfUnused.isEmpty());

        // the query must be repeatable and must not change the state of the graph
        assertEquals("repeated queries must return the same result",
                dependentsOfImported, graph.getDependents(imported));
        assertEquals("repeated queries must return the same result",
                dependentsOfUnused, graph.getDependents(unused));

        // querying one node must not influence the answer for another node
        assertEquals(0, graph.getDependents(importing).size());
        assertEquals(0, graph.getDependents(imported).size());
    }
}
