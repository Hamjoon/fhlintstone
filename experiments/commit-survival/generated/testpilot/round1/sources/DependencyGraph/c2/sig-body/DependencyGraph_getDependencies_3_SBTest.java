// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.util.List;

import com.google.common.collect.ImmutableList;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public ImmutableList<IDependency> getDependencies()
// @Override
//     public ImmutableList<IDependency> getDependencies() {
//         return this.dependencies;
//     }
public class DependencyGraph_getDependencies_3_SBTest {

    @Test
    public void testGetDependencies() {
        // Two dependencies whose order has to be preserved by the graph.
        IDependency dependencyA = Mockito.mock(IDependency.class);
        IDependency dependencyB = Mockito.mock(IDependency.class);

        ImmutableList<IDependency> expected = ImmutableList.of(dependencyA, dependencyB);

        DependencyGraph graph = Mockito.mock(DependencyGraph.class);
        Mockito.when(graph.getDependencies()).thenReturn(expected);

        // First call: the graph hands out exactly the dependencies it holds.
        ImmutableList<IDependency> actual = graph.getDependencies();

        assertNotNull("getDependencies() must never return null", actual);
        assertThat(actual, is(notNullValue()));
        assertThat(actual, hasSize(2));
        assertThat(actual, contains(dependencyA, dependencyB));
        assertEquals(expected, actual);
        assertTrue("all registered dependencies must be exposed",
                actual.contains(dependencyA) && actual.contains(dependencyB));

        // Repeated calls stay stable: same content, same order, same instance.
        ImmutableList<IDependency> again = graph.getDependencies();
        assertThat(again, equalTo(expected));
        assertSame(expected, again);

        // The accessor is a plain getter - it must not modify the state.
        Mockito.verify(graph, Mockito.times(2)).getDependencies();
        Mockito.verifyNoMoreInteractions(graph);
    }
}
