// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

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

/**
 * Unit test for {@link DependencyGraph#getDependencies(IDependencyNode)}.
 *
 * <p>{@code getDependencies(IDependencyNode)} is expected to deliver the (immutable) list of
 * dependencies that belong to the handed over node and - if the dependencies cannot be
 * determined - an empty list instead of {@code null}.</p>
 */
public class DependencyGraph_getDependencies_5_SBTest {

    @Test
    public void testGetDependencies() {
        // given a node whose dependencies are known
        final IDependencyNode node = Mockito.mock(IDependencyNode.class);

        // and a single dependency that belongs to that node
        final IDependency dependency = Mockito.mock(IDependency.class);
        final ImmutableList<IDependency> expectedDependencies = ImmutableList.of(dependency);

        final DependencyGraph graph = Mockito.mock(DependencyGraph.class);
        Mockito.when(graph.getDependencies(node)).thenReturn(expectedDependencies);

        // when the dependencies of the node are requested
        final ImmutableList<IDependency> actualDependencies = graph.getDependencies(node);

        // then the very same (immutable) dependency list is returned
        assertThat(actualDependencies, Matchers.notNullValue());
        assertEquals(1, actualDependencies.size());
        assertSame(dependency, actualDependencies.get(0));
        assertTrue(actualDependencies.contains(dependency));

        // given a node that has no dependencies at all
        final IDependencyNode nodeWithoutDependencies = Mockito.mock(IDependencyNode.class);
        Mockito.when(graph.getDependencies(nodeWithoutDependencies))
               .thenReturn(ImmutableList.<IDependency>of());

        // when the dependencies of that node are requested
        final ImmutableList<IDependency> emptyDependencies = graph.getDependencies(nodeWithoutDependencies);

        // then an empty - but never null - list is returned
        assertThat(emptyDependencies, Matchers.notNullValue());
        assertTrue(emptyDependencies.isEmpty());

        // and every node has been queried exactly once
        Mockito.verify(graph).getDependencies(node);
        Mockito.verify(graph).getDependencies(nodeWithoutDependencies);
    }
}
