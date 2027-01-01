// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.dependencies;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.dependencies.DependencyGraph;
import de.fhlintstone.fhir.dependencies.IDependency;
// Use IDependency.Origin.
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.fhir.dependencies.DependencyGraph
// public ImmutableSet<Origin> getDependentOrigins(IDependencyNode dependencyNode)
public class DependencyGraph_getDependentOrigins_7_STest {

    @Test
    public void testGetDependentOrigins() {
        // Two nodes of the graph: the "source" node is referenced by the "target" node.
        IDependencyNode source = Mockito.mock(IDependencyNode.class);
        IDependencyNode target = Mockito.mock(IDependencyNode.class);

        // Take the first available origin so that the test does not depend on a
        // concrete enum constant of IDependency.Origin.
        Origin origin = IDependency.Origin.values()[0];

        // The dependency is stubbed in a way that does not rely on the concrete
        // accessor names of IDependency: every method returning an IDependencyNode
        // (or a collection/array of them) points at the target node, and every
        // method returning an Origin reports the chosen origin.
        IDependency dependency = Mockito.mock(IDependency.class, new TargetingAnswer(origin, target));

        List<IDependencyNode> nodes = Arrays.asList(source, target);
        List<IDependency> dependencies = Collections.singletonList(dependency);

        DependencyGraph graph = new DependencyGraph(nodes, dependencies);

        // The target node is depended upon, therefore the origin of the dependency
        // pointing at it has to be reported.
        assertThat(graph.getDependentOrigins(target), Matchers.contains(origin));

        // The source node has no dependents in this graph, so no origin is returned.
        assertTrue("Expected no dependent origins for the source node.",
                graph.getDependentOrigins(source).isEmpty());

        // A node that is not part of any dependency yields an empty result as well.
        IDependencyNode unknown = Mockito.mock(IDependencyNode.class);
        assertNotNull(graph.getDependentOrigins(unknown));
        assertTrue("Expected an empty result for an unknown node.",
                graph.getDependentOrigins(unknown).isEmpty());
    }

    /**
     * Answer that stubs an {@link IDependency} without knowing the exact accessor
     * names declared by the interface.
     */
    private static final class TargetingAnswer implements Answer<Object> {

        private final Origin origin;
        private final IDependencyNode node;

        TargetingAnswer(Origin origin, IDependencyNode node) {
            this.origin = origin;
            this.node = node;
        }

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Method method = invocation.getMethod();
            String name = method.getName();
            Object[] args = invocation.getArguments();
            Class<?> returnType = method.getReturnType();

            if ("hashCode".equals(name) && returnType == int.class) {
                return Integer.valueOf(System.identityHashCode(invocation.getMock()));
            }
            if ("equals".equals(name) && returnType == boolean.class) {
                return Boolean.valueOf(args.length > 0 && invocation.getMock().equals(args[0]));
            }
            if ("toString".equals(name) && returnType == String.class) {
                return "dependency pointing at " + node;
            }
            if (Origin.class.isAssignableFrom(returnType)) {
                return origin;
            }
            if (IDependencyNode.class.isAssignableFrom(returnType)) {
                return node;
            }
            if (returnType.isArray() && IDependencyNode.class.isAssignableFrom(returnType.getComponentType())) {
                return new IDependencyNode[] { node };
            }
            if (returnType == String.class) {
                return name;
            }
            if (Collection.class.isAssignableFrom(returnType) || Iterable.class.isAssignableFrom(returnType)) {
                return Collections.singletonList(node);
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }
    }
}
