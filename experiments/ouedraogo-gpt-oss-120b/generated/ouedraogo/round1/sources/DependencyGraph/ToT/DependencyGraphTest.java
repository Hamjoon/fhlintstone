package de.fhlintstone.fhir.dependencies;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import de.fhlintstone.packages.FhirResourceType;
import org.junit.Test;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.junit.Assert.assertThrows;

/**
 * JUnit‑4 test suite for {@link DependencyGraph}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Construction validation (missing nodes, duplicate URIs)</li>
 *   <li>{@link DependencyGraph#getNode(URI)}</li>
 *   <li>Topological ordering via {@link DependencyGraph#getOrderedNodeList()}</li>
 *   <li>Dependency lookup helpers ({@code getDependencies}, {@code getDependents},
 *       {@code getDependentOrigins})</li>
 *   <li>Behaviour when the graph contains a cycle</li>
 * </ul>
 *
 * <p>Only concrete implementations that are defined inside this test file are used.
 * No mocking frameworks are employed because the production code works with plain
 * interfaces.
 */
public class DependencyGraphTest {

    /** Simple immutable {@link IDependencyNode} implementation for testing. */
    private static final class TestNode implements IDependencyNode {
        private final URI uri;

        TestNode(String uri) {
            this.uri = URI.create(uri);
        }

        @Override
        public URI getResourceURI() {
            return uri;
        }

        @Override
        public Optional<IBaseResource> getResource() {
            return Optional.empty();
        }

        @Override
        public Optional<FhirResourceType> getResourceType() {
            return Optional.empty();
        }

        @Override
        public Optional<TypeName> getFrameworkType() {
            return Optional.empty();
        }

        @Override
        public String toString() {
            return "TestNode{" + uri + '}';
        }
    }

    /** Simple immutable {@link IDependency} implementation for testing. */
    private static final class TestDependency implements IDependency {
        private final IDependencyNode dependent;
        private final IDependencyNode dependency;
        private final Origin origin;
        private final Optional<IDependencyNode> fallback;

        TestDependency(IDependencyNode dependent,
                       IDependencyNode dependency,
                       Origin origin,
                       Optional<IDependencyNode> fallback) {
            this.dependent = dependent;
            this.dependency = dependency;
            this.origin = origin;
            this.fallback = fallback;
        }

        @Override
        public IDependencyNode getDependent() {
            return dependent;
        }

        @Override
        public IDependencyNode getDependency() {
            return dependency;
        }

        @Override
        public Origin getOrigin() {
            return origin;
        }

        @Override
        public Optional<IDependencyNode> getFallback() {
            return fallback;
        }

        @Override
        public String toString() {
            return "TestDependency{" + dependent + " -> " + dependency + ", origin=" + origin + '}';
        }
    }

    /** Helper to create a graph from var‑args of nodes and dependencies. */
    private static DependencyGraph graph(Collection<IDependencyNode> nodes,
                                         Collection<IDependency> deps) {
        return new DependencyGraph(nodes, deps);
    }

    /** --------------------------------------------------------------------- */
    /** 1. Construction validation                                               */
    /** --------------------------------------------------------------------- */

    @Test
    public void constructorRejectsDependencyWithMissingNode() {
        TestNode a = new TestNode("urn:a");
        TestNode b = new TestNode("urn:b");
        // dependency refers to a node (c) that is not part of the node collection
        TestNode c = new TestNode("urn:c");
        TestDependency dep = new TestDependency(a, c, Origin.BASE_DEFINITION, Optional.empty());

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> graph(java.util.List.of(a, b), java.util.List.of(dep)));
        assertTrue(ex.getMessage().contains("contains dependency node that is not in the node list"));
    }

    @Test
    public void constructorRejectsDependencyWithMissingDependent() {
        TestNode a = new TestNode("urn:a");
        TestNode b = new TestNode("urn:b");
        // dependent (c) missing
        TestNode c = new TestNode("urn:c");
        TestDependency dep = new TestDependency(c, a, Origin.BASE_DEFINITION, Optional.empty());

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> graph(java.util.List.of(a, b), java.util.List.of(dep)));
        assertTrue(ex.getMessage().contains("contains dependent node that is not in the node list"));
    }

    @Test
    public void constructorRejectsDependencyWithMissingFallback() {
        TestNode a = new TestNode("urn:a");
        TestNode b = new TestNode("urn:b");
        TestNode fallback = new TestNode("urn:fb");
        TestDependency dep = new TestDependency(a, b, Origin.BASE_DEFINITION, Optional.of(fallback));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> graph(java.util.List.of(a, b), java.util.List.of(dep)));
        assertTrue(ex.getMessage().contains("contains fallback node that is not in the node list"));
    }

    /** --------------------------------------------------------------------- */
    /** 2. getNode(URI) – normal, absent and duplicate cases                     */
    /** --------------------------------------------------------------------- */

    @Test
    public void getNodeReturnsCorrectNodeWhenPresent() {
        TestNode node = new TestNode("urn:node");
        DependencyGraph dg = graph(java.util.List.of(node), java.util.List.of());

        Optional<IDependencyNode> result = dg.getNode(URI.create("urn:node"));
        assertTrue(result.isPresent());
        assertEquals(node, result.get());
    }

    @Test
    public void getNodeReturnsEmptyWhenAbsent() {
        TestNode node = new TestNode("urn:node");
        DependencyGraph dg = graph(java.util.List.of(node), java.util.List.of());

        Optional<IDependencyNode> result = dg.getNode(URI.create("urn:missing"));
        assertFalse(result.isPresent());
    }

    @Test
    public void getNodeDetectsDuplicateNodesForSameURI() {
        TestNode node1 = new TestNode("urn:same");
        TestNode node2 = new TestNode("urn:same"); // same URI, different instance
        DependencyGraph dg = graph(java.util.List.of(node1, node2), java.util.List.of());

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> dg.getNode(URI.create("urn:same")));
        assertTrue(ex.getMessage().contains("Multiple dependencyNodes found"));
    }

    /** --------------------------------------------------------------------- */
    /** 3. Topological ordering – simple DAG and cycle detection                */
    /** --------------------------------------------------------------------- */

    @Test
    public void orderedNodeListRespectsDependencies() throws Exception {
        // A -> B -> C (A depends on B, B depends on C)
        TestNode a = new TestNode("urn:A");
        TestNode b = new TestNode("urn:B");
        TestNode c = new TestNode("urn:C");

        TestDependency depAB = new TestDependency(a, b, Origin.BASE_DEFINITION, Optional.empty());
        TestDependency depBC = new TestDependency(b, c, Origin.BASE_DEFINITION, Optional.empty());

        DependencyGraph dg = graph(java.util.List.of(a, b, c),
                java.util.List.of(depAB, depBC));

        ImmutableList<IDependencyNode> ordered = dg.getOrderedNodeList();

        // Expected order: C, B, A (dependencies first)
        assertEquals(3, ordered.size());
        assertEquals(c, ordered.get(0));
        assertEquals(b, ordered.get(1));
        assertEquals(a, ordered.get(2));
    }

    @Test
    public void orderedNodeListDetectsCycle() {
        // X -> Y, Y -> X creates a cycle
        TestNode x = new TestNode("urn:X");
        TestNode y = new TestNode("urn:Y");

        TestDependency depXY = new TestDependency(x, y, Origin.BASE_DEFINITION, Optional.empty());
        TestDependency depYX = new TestDependency(y, x, Origin.BASE_DEFINITION, Optional.empty());

        DependencyGraph dg = graph(java.util.List.of(x, y),
                java.util.List.of(depXY, depYX));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                dg::getOrderedNodeList);
        assertTrue(ex.getMessage().contains("Unable to resolve any more dependencies"));
    }

    /** --------------------------------------------------------------------- */
    /** 4. Dependency lookup helpers                                            */
    /** --------------------------------------------------------------------- */

    @Test
    public void getDependenciesReturnsOnlyOutgoingEdges() {
        TestNode a = new TestNode("urn:A");
        TestNode b = new TestNode("urn:B");
        TestNode c = new TestNode("urn:C");

        TestDependency depAB = new TestDependency(a, b, Origin.BASE_DEFINITION, Optional.empty());
        TestDependency depAC = new TestDependency(a, c, Origin.BINDING_VALUE_SET, Optional.empty());

        DependencyGraph dg = graph(java.util.List.of(a, b, c),
                java.util.List.of(depAB, depAC));

        ImmutableList<IDependency> out = dg.getDependencies(a);
        assertEquals(2, out.size());
        assertTrue(out.contains(depAB));
        assertTrue(out.contains(depAC));

        // node with no outgoing edges
        assertTrue(dg.getDependencies(b).isEmpty());
    }

    @Test
    public void getDependentsReturnsOnlyIncomingEdges() {
        TestNode a = new TestNode("urn:A");
        TestNode b = new TestNode("urn:B");
        TestNode c = new TestNode("urn:C");

        TestDependency depAB = new TestDependency(a, b, Origin.BASE_DEFINITION, Optional.empty());
        TestDependency depCB = new TestDependency(c, b, Origin.TYPE_CODE, Optional.empty());

        DependencyGraph dg = graph(java.util.List.of(a, b, c),
                java.util.List.of(depAB, depCB));

        ImmutableList<IDependency> incoming = dg.getDependents(b);
        assertEquals(2, incoming.size());
        assertTrue(incoming.contains(depAB));
        assertTrue(incoming.contains(depCB));

        // node with no incoming edges
        assertTrue(dg.getDependents(a).isEmpty());
    }

    @Test
    public void getDependentOriginsAggregatesOriginsWithoutDuplicates() {
        TestNode a = new TestNode("urn:A");
        TestNode b = new TestNode("urn:B");
        TestNode c = new TestNode("urn:C");

        TestDependency depAB1 = new TestDependency(a, b, Origin.BASE_DEFINITION, Optional.empty());
        TestDependency depAB2 = new TestDependency(a, b, Origin.BASE_DEFINITION, Optional.empty()); // same origin
        TestDependency depCB = new TestDependency(c, b, Origin.TYPE_CODE, Optional.empty());

        DependencyGraph dg = graph(java.util.List.of(a, b, c),
                java.util.List.of(depAB1, depAB2, depCB));

        ImmutableSet<Origin> origins = dg.getDependentOrigins(b);
        assertEquals(2, origins.size());
        assertTrue(origins.contains(Origin.BASE_DEFINITION));
        assertTrue(origins.contains(Origin.TYPE_CODE));
    }

    /** --------------------------------------------------------------------- */
    /** 5. Cache resilience – execution exception path (simulated via null)   */
    /** --------------------------------------------------------------------- */

    @Test
    public void getDependenciesHandlesCacheExecutionExceptionGracefully() {
        // To provoke an ExecutionException we pass a null node that will cause the
        // cache loader to throw a NullPointerException.
        DependencyGraph dg = graph(java.util.List.of(), java.util.List.of());

        // The internal cache will attempt to evaluate the stream with a null argument,
        // resulting in NPE wrapped in ExecutionException.
        ImmutableList<IDependency> result = dg.getDependencies(null);
        assertTrue(result.isEmpty());
    }

    @Test
    public void getDependentsHandlesCacheExecutionExceptionGracefully() {
        DependencyGraph dg = graph(java.util.List.of(), java.util.List.of());

        ImmutableList<IDependency> result = dg.getDependents(null);
        assertTrue(result.isEmpty());
    }

    @Test
    public void getDependentOriginsHandlesCacheExecutionExceptionGracefully() {
        DependencyGraph dg = graph(java.util.List.of(), java.util.List.of());

        ImmutableSet<Origin> result = dg.getDependentOrigins(null);
        assertTrue(result.isEmpty());
    }
}
