// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.util.Arrays;
import java.util.List;

import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public ImmutableList<IDependency> getDependents(IDependencyNode dependencyNode)
public class DependencyGraph_getDependents_6_STest {

    @Test
    public void testGetDependents() {
        // given: three nodes - "imported" is depended on by two nodes,
        //        "importing" is depended on by one node and "unused" by none.
        IDependencyNode imported = Mockito.mock(IDependencyNode.class);
        IDependencyNode importing = Mockito.mock(IDependencyNode.class);
        IDependencyNode unused = Mockito.mock(IDependencyNode.class);

        IDependency importedByImporting = dependencyOn(imported);
        IDependency importedByUnused = dependencyOn(imported);
        IDependency importingByUnused = dependencyOn(importing);

        DependencyGraph graph = new DependencyGraph(
                Arrays.asList(importedByImporting, importedByUnused, importingByUnused));

        // when
        List<IDependency> dependentsOfImported = graph.getDependents(imported);
        List<IDependency> dependentsOfImporting = graph.getDependents(importing);
        List<IDependency> dependentsOfUnused = graph.getDependents(unused);

        // then: only the dependencies pointing at the queried node are returned
        assertNotNull("getDependents must never return null", dependentsOfImported);
        assertThat(dependentsOfImported, Matchers.containsInAnyOrder(importedByImporting, importedByUnused));
        assertEquals(2, dependentsOfImported.size());

        assertThat(dependentsOfImporting, Matchers.contains(importingByUnused));
        assertEquals(1, dependentsOfImporting.size());

        assertNotNull("a node without dependents must yield an empty list", dependentsOfUnused);
        assertTrue("expected no dependents for an unused node", dependentsOfUnused.isEmpty());

        // every returned dependency has to point back at the queried node
        for (IDependency dependent : dependentsOfImported) {
            assertSame("every returned dependency must point at the queried node",
                    imported, dependent.getDependencyNode());
        }
    }

    /**
     * Creates a mocked dependency which points at the given node.
     * The origin is irrelevant for the grouping done by {@code getDependents},
     * therefore the first declared origin is used.
     */
    private static IDependency dependencyOn(IDependencyNode dependedOnNode) {
        IDependency dependency = Mockito.mock(IDependency.class);
        Mockito.when(dependency.getDependencyNode()).thenReturn(dependedOnNode);
        Mockito.when(dependency.getOrigin()).thenReturn(IDependency.Origin.values()[0]);
        return dependency;
    }
}
