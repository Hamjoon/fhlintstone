package de.fhlintstone.fhir.dependencies;
import de.fhlintstone.packages.FhirResourceType;


import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import java.net.URI;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DependencyGraphTest {

    /* --------------------------------------------------------------
     * Helper concrete implementations of the library interfaces
     * -------------------------------------------------------------- */

    private static final class SimpleNode implements IDependencyNode {
        private final URI uri;

        SimpleNode(String uri) {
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
            return "SimpleNode[" + uri + "]";
        }
    }

    private static final class SimpleDependency implements IDependency {
        private final IDependencyNode dependent;
        private final IDependencyNode dependency;
        private final Origin origin;
        private final Optional<IDependencyNode> fallback;

        SimpleDependency(IDependencyNode dependent,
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
            return "SimpleDep[" + dependent + " -> " + dependency + "]";
        }
    }

    /* --------------------------------------------------------------
     * 1. List of public methods (signatures) extracted from DependencyGraph
     * -------------------------------------------------------------- */
    // ImmutableList<IDependencyNode> getNodes()
    // Optional<IDependencyNode> getNode(URI resourceURI)
    // ImmutableList<IDependency> getDependencies()
    // ImmutableList<IDependency> getDependencies(IDependencyNode dependencyNode)
    // ImmutableList<IDependency> getDependents(IDependencyNode dependencyNode)
    // ImmutableSet<IDependency.Origin> getDependentOrigins(IDependencyNode dependencyNode)
    // ImmutableList<IDependencyNode> getOrderedNodeList() throws IllegalStateException

    /* --------------------------------------------------------------
     * 2. Basic functionality tests
     * -------------------------------------------------------------- */

    @Test
    public void testGetNodesReturnsAllSuppliedNodesInOrder() {
        SimpleNode n1 = new SimpleNode("urn:node1");
        SimpleNode n2 = new SimpleNode("urn:node2");
        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(n1, n2),
                Collections.emptyList());

        ImmutableList<IDependencyNode> nodes = graph.getNodes();
        assertThat(nodes, contains(n1, n2));
    }

    @Test
    public void testGetNodeFound() {
        SimpleNode n1 = new SimpleNode("urn:node1");
        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(n1),
                Collections.emptyList());

        Optional<IDependencyNode> result = graph.getNode(URI.create("urn:node1"));
        assertTrue(result.isPresent());
        assertEquals(n1, result.get());
    }

    @Test
    public void testGetNodeNotFoundReturnsEmpty() {
        SimpleNode n1 = new SimpleNode("urn:node1");
        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(n1),
                Collections.emptyList());

        Optional<IDependencyNode> result = graph.getNode(URI.create("urn:unknown"));
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetDependenciesReturnsAllSupplied() {
        SimpleNode n1 = new SimpleNode("urn:node1");
        SimpleNode n2 = new SimpleNode("urn:node2");
        SimpleDependency dep = new SimpleDependency(n1, n2, Origin.BASE_DEFINITION, Optional.empty());

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(n1, n2),
                ImmutableList.of(dep));

        ImmutableList<IDependency> deps = graph.getDependencies();
        assertThat(deps, contains(dep));
    }

    @Test
    public void testGetDependenciesForNode() {
        SimpleNode nA = new SimpleNode("urn:A");
        SimpleNode nB = new SimpleNode("urn:B");
        SimpleNode nC = new SimpleNode("urn:C");

        SimpleDependency d1 = new SimpleDependency(nA, nB, Origin.BASE_DEFINITION, Optional.empty());
        SimpleDependency d2 = new SimpleDependency(nA, nC, Origin.BINDING_VALUE_SET, Optional.empty());

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(nA, nB, nC),
                ImmutableList.of(d1, d2));

        ImmutableList<IDependency> aDeps = graph.getDependencies(nA);
        assertThat(aDeps, containsInAnyOrder(d1, d2));

        // node with no outgoing dependencies
        assertThat(graph.getDependencies(nB), is(empty()));
    }

    @Test
    public void testGetDependentsForNode() {
        SimpleNode nA = new SimpleNode("urn:A");
        SimpleNode nB = new SimpleNode("urn:B");
        SimpleNode nC = new SimpleNode("urn:C");

        SimpleDependency d1 = new SimpleDependency(nA, nB, Origin.BASE_DEFINITION, Optional.empty());
        SimpleDependency d2 = new SimpleDependency(nC, nB, Origin.TYPE_CODE, Optional.empty());

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(nA, nB, nC),
                ImmutableList.of(d1, d2));

        ImmutableList<IDependency> bDependents = graph.getDependents(nB);
        assertThat(bDependents, containsInAnyOrder(d1, d2));

        // node with no incoming dependents
        assertThat(graph.getDependents(nA), is(empty()));
    }

    @Test
    public void testGetDependentOriginsAggregatesOrigins() {
        SimpleNode nA = new SimpleNode("urn:A");
        SimpleNode nB = new SimpleNode("urn:B");
        SimpleNode nC = new SimpleNode("urn:C");

        SimpleDependency d1 = new SimpleDependency(nA, nB, Origin.BASE_DEFINITION, Optional.empty());
        SimpleDependency d2 = new SimpleDependency(nC, nB, Origin.TYPE_CODE, Optional.empty());

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(nA, nB, nC),
                ImmutableList.of(d1, d2));

        ImmutableSet<Origin> origins = graph.getDependentOrigins(nB);
        assertThat(origins, containsInAnyOrder(Origin.BASE_DEFINITION, Origin.TYPE_CODE));
    }

    @Test
    public void testOrderedNodeListRespectsDependencies() throws Exception {
        // Graph:
        // C -> B -> A   (A has no dependencies)
        SimpleNode nodeA = new SimpleNode("urn:A");
        SimpleNode nodeB = new SimpleNode("urn:B");
        SimpleNode nodeC = new SimpleNode("urn:C");

        SimpleDependency depBA = new SimpleDependency(nodeB, nodeA, Origin.BASE_DEFINITION, Optional.empty());
        SimpleDependency depCB = new SimpleDependency(nodeC, nodeB, Origin.BASE_DEFINITION, Optional.empty());

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(nodeA, nodeB, nodeC),
                ImmutableList.of(depBA, depCB));

        ImmutableList<IDependencyNode> ordered = graph.getOrderedNodeList();
        // Expected order: A, B, C
        assertEquals(ImmutableList.of(nodeA, nodeB, nodeC), ordered);
    }

    /* --------------------------------------------------------------
     * 3. Edge‑case and exception handling tests
     * -------------------------------------------------------------- */

    @Test(expected = IllegalStateException.class)
    public void testConstructorFailsWhenDependencyNodeMissing() {
        SimpleNode present = new SimpleNode("urn:present");
        SimpleNode missing = new SimpleNode("urn:missing");

        SimpleDependency badDep = new SimpleDependency(present, missing, Origin.BASE_DEFINITION, Optional.empty());

        // missing node is not part of the node collection → should throw
        new DependencyGraph(
                ImmutableList.of(present),
                ImmutableList.of(badDep));
    }

    @Test(expected = IllegalStateException.class)
    public void testConstructorFailsWhenFallbackNodeMissing() {
        SimpleNode present = new SimpleNode("urn:present");
        SimpleNode fallbackMissing = new SimpleNode("urn:fallbackMissing");

        SimpleDependency dep = new SimpleDependency(present, present, Origin.BASE_DEFINITION,
                Optional.of(fallbackMissing));

        new DependencyGraph(
                ImmutableList.of(present),
                ImmutableList.of(dep));
    }

    @Test(expected = IllegalStateException.class)
    public void testGetNodeThrowsWhenMultipleNodesShareSameURI() {
        SimpleNode n1 = new SimpleNode("urn:duplicate");
        SimpleNode n2 = new SimpleNode("urn:duplicate"); // same URI

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(n1, n2),
                Collections.emptyList());

        // The index contains two entries → IllegalStateException
        graph.getNode(URI.create("urn:duplicate"));
    }

    @Test(expected = IllegalStateException.class)
    public void testOrderedNodeListDetectsCycle() throws Exception {
        // Cycle: A -> B -> A
        SimpleNode nodeA = new SimpleNode("urn:A");
        SimpleNode nodeB = new SimpleNode("urn:B");

        SimpleDependency depAB = new SimpleDependency(nodeA, nodeB, Origin.BASE_DEFINITION, Optional.empty());
        SimpleDependency depBA = new SimpleDependency(nodeB, nodeA, Origin.BASE_DEFINITION, Optional.empty());

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(nodeA, nodeB),
                ImmutableList.of(depAB, depBA));

        graph.getOrderedNodeList(); // should throw IllegalStateException
    }

    @Test
    public void testEmptyGraphBehavesCorrectly() throws Exception {
        DependencyGraph empty = new DependencyGraph(
                Collections.emptyList(),
                Collections.emptyList());

        assertThat(empty.getNodes(), is(empty()));
        assertThat(empty.getDependencies(), is(empty()));
        assertThat(empty.getOrderedNodeList(), is(empty()));
        assertFalse(empty.getNode(URI.create("urn:any")).isPresent());
    }

    @Test
    public void testFallbackNodeIsIncludedInDependencyLists() {
        SimpleNode main = new SimpleNode("urn:main");
        SimpleNode fallback = new SimpleNode("urn:fallback");

        SimpleDependency dep = new SimpleDependency(main, fallback, Origin.BASE_DEFINITION,
                Optional.of(fallback));

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(main, fallback),
                ImmutableList.of(dep));

        // getDependencies(main) should contain the dependency (fallback does not affect the list)
        ImmutableList<IDependency> deps = graph.getDependencies(main);
        assertThat(deps, contains(dep));

        // getDependents(fallback) should contain the same dependency because fallback is also a dependency node
        ImmutableList<IDependency> dependents = graph.getDependents(fallback);
        assertThat(dependents, contains(dep));
    }

    /* --------------------------------------------------------------
     * Utility method (mirrors private padString) – not directly tested,
     * but we ensure that logUnresolvedDependencies does not break the
     * public API when invoked indirectly via a cycle detection.
     * -------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testLogUnresolvedDependenciesIsInvokedDuringCycleDetection() throws Exception {
        // Re‑use the cyclic graph from earlier; the exception path will hit
        // logUnresolvedDependencies which uses padString internally.
        SimpleNode a = new SimpleNode("urn:A");
        SimpleNode b = new SimpleNode("urn:B");
        SimpleDependency d1 = new SimpleDependency(a, b, Origin.BASE_DEFINITION, Optional.empty());
        SimpleDependency d2 = new SimpleDependency(b, a, Origin.BASE_DEFINITION, Optional.empty());

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(a, b),
                ImmutableList.of(d1, d2));

        graph.getOrderedNodeList(); // triggers the logging path and throws
    }
}
