// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import com.google.common.collect.ImmutableList;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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
        // Build two independent dependency instances (mocks keep the test free of
        // any concrete IDependency implementation details).
        IDependency first = Mockito.mock(IDependency.class);
        IDependency second = Mockito.mock(IDependency.class);

        // Every dependency carries an origin - make sure the enum is usable here.
        IDependency.Origin origin = IDependency.Origin.values()[0];
        assertNotNull(origin);

        ImmutableList<IDependency> dependencies =
                ImmutableList.copyOf(Arrays.asList(first, second));

        // The graph expects the nodes plus the dependencies.
        Collection<de.fhlintstone.fhir.dependencies.IDependencyNode> nodes =
                Collections.<de.fhlintstone.fhir.dependencies.IDependencyNode>emptyList();

        DependencyGraph graph = new DependencyGraph(nodes, dependencies);

        ImmutableList<IDependency> result = graph.getDependencies();

        // The graph hands back exactly the dependencies it was created with ...
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.contains(first, second));
        assertThat(result.get(0), Matchers.sameInstance(first));
        assertThat(result.get(1), Matchers.sameInstance(second));

        // ... in insertion order and as an unmodifiable view.
        try {
            result.add(Mockito.mock(IDependency.class));
            fail("getDependencies() must return an unmodifiable list");
        } catch (UnsupportedOperationException expected) {
            // expected - the returned list must not be changeable
        }

        // Repeated calls deliver the very same content.
        assertThat(graph.getDependencies(), Matchers.equalTo(result));
    }
}
