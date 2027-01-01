// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.net.URI;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.google.common.collect.ImmutableList;
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link DependencyGraph#getDependencies(IDependencyNode)}.
 */
public class DependencyGraph_getDependencies_5_SBTest {

    /**
     * Verifies that {@code getDependencies} always answers with a non null, immutable
     * dependency list: for a node that carries no known dependencies the graph must
     * return an empty list instead of {@code null} (the failure branch of the cached
     * lookup falls back to an empty list as well).
     */
    @Test
    public void testGetDependencies() {
        // given a dependency node of the graph
        final IDependencyNode dependencyNode = Mockito.mock(IDependencyNode.class);
        Mockito.when(dependencyNode.getResourceURI())
                .thenReturn(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"));

        // the graph knows the node, but no dependency refers to (or from) it
        final DependencyGraph dependencyGraph = new DependencyGraph(
                ImmutableList.of(dependencyNode),
                ImmutableList.<IDependency>of());

        // when the dependencies of that node are requested
        final ImmutableList<IDependency> dependencies = dependencyGraph.getDependencies(dependencyNode);

        // then a result is returned ...
        assertThat(dependencies, Matchers.notNullValue());
        assertThat(dependencies, Matchers.instanceOf(ImmutableList.class));

        // ... which does not contain any dependency for this unconnected node ...
        assertTrue("An unconnected node must not report any dependency.", dependencies.isEmpty());

        // ... and the returned collection is immutable.
        try {
            dependencies.add(Mockito.mock(IDependency.class));
            fail("getDependencies must return an immutable list.");
        } catch (final UnsupportedOperationException expected) {
            // expected - ImmutableList rejects modification
        }
    }
}
