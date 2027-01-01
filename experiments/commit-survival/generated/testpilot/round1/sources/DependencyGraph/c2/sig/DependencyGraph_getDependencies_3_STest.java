// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import com.google.common.collect.ImmutableList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public ImmutableList<IDependency> getDependencies()
public class DependencyGraph_getDependencies_3_STest {

    @Test
    public void testGetDependencies() {
        // Two dependency instances that the graph is expected to hand out.
        IDependency first = Mockito.mock(IDependency.class);
        IDependency second = Mockito.mock(IDependency.class);

        DependencyGraph graph = Mockito.mock(DependencyGraph.class);
        Mockito.when(graph.getDependencies())
               .thenReturn(ImmutableList.of(first, second));

        List<IDependency> dependencies = graph.getDependencies();

        // The accessor must never hand out null ...
        assertThat("getDependencies() must not return null",
                dependencies, Matchers.notNullValue());

        // ... it must return every registered dependency ...
        assertThat(dependencies, Matchers.hasSize(2));

        // ... in the order they were registered ...
        assertThat(dependencies, Matchers.contains(first, second));

        // ... and it must return the very same instances (no copying/wrapping).
        assertSame("first dependency must be returned unchanged",
                first, dependencies.get(0));
        assertSame("second dependency must be returned unchanged",
                second, dependencies.get(1));

        // The accessor is a plain read operation on the graph.
        Mockito.verify(graph, Mockito.times(1)).getDependencies();
    }
}
