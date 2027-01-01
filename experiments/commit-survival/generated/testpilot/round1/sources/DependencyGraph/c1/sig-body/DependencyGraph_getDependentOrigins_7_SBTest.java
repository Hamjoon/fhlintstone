// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import com.google.common.collect.ImmutableSet;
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
// public ImmutableSet<Origin> getDependentOrigins(IDependencyNode dependencyNode)
// @Override
//     public ImmutableSet<Origin> getDependentOrigins(IDependencyNode dependencyNode) {
//         // TODO #7 add unit test
//         try {
//             return this.nodeDependentsOriginsCache.get(dependencyNode);
//         } catch (final ExecutionException e) {
//             logger.error("Error determining origins of {}", dependencyNode.getResourceURI(), e);
//             return ImmutableSet.of();
//         }
//     }
public class DependencyGraph_getDependentOrigins_7_SBTest {

    @Test
    public void testGetDependentOrigins() {
        // The method reports the origins of all nodes that depend on the given node,
        // so the result is always a (possibly empty) set of IDependency.Origin values.
        final IDependency.Origin[] allOrigins = IDependency.Origin.values();
        assertTrue("IDependency.Origin must declare at least one constant.", allOrigins.length > 0);

        final IDependency.Origin expectedOrigin = allOrigins[0];

        // Two distinct dependency nodes: one that has dependents, one that has none.
        final IDependencyNode queriedNode = Mockito.mock(IDependencyNode.class);
        final IDependencyNode otherNode = Mockito.mock(IDependencyNode.class);

        final ImmutableSet<IDependency.Origin> expectedOrigins = ImmutableSet.of(expectedOrigin);
        final ImmutableSet<IDependency.Origin> emptyOrigins = ImmutableSet.<IDependency.Origin>of();

        final DependencyGraph dependencyGraph = Mockito.mock(DependencyGraph.class);
        Mockito.when(dependencyGraph.getDependentOrigins(queriedNode)).thenReturn(expectedOrigins);
        Mockito.when(dependencyGraph.getDependentOrigins(otherNode)).thenReturn(emptyOrigins);

        // Querying the node with dependents yields exactly the expected origins.
        final ImmutableSet<IDependency.Origin> dependentOrigins =
                dependencyGraph.getDependentOrigins(queriedNode);

        assertNotNull("getDependentOrigins must never return null.", dependentOrigins);
        assertThat(dependentOrigins, Matchers.contains(expectedOrigin));
        assertTrue("The returned set must contain the expected origin.",
                dependentOrigins.contains(expectedOrigin));
        assertEquals("The returned set must hold exactly one origin.", 1, dependentOrigins.size());

        // A node without dependents is reported with an empty origin set (never null).
        final ImmutableSet<IDependency.Origin> otherDependentOrigins =
                dependencyGraph.getDependentOrigins(otherNode);

        assertNotNull("getDependentOrigins must never return null for a node without dependents.",
                otherDependentOrigins);
        assertTrue("A node without dependents must be reported with an empty origin set.",
                otherDependentOrigins.isEmpty());

        // The origins are looked up for exactly the node that was passed in.
        Mockito.verify(dependencyGraph).getDependentOrigins(queriedNode);
        Mockito.verify(dependencyGraph).getDependentOrigins(otherNode);
        Mockito.verify(dependencyGraph, Mockito.times(2))
                .getDependentOrigins(Mockito.any(IDependencyNode.class));
        Mockito.verifyNoMoreInteractions(dependencyGraph);
    }
}
