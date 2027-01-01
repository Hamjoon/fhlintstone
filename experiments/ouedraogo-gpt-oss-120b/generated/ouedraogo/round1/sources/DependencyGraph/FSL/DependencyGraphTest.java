package de.fhlintstone.fhir.dependencies;
import de.fhlintstone.packages.FhirResourceType;


import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DependencyGraphTest {

    /* --------------------------------------------------------------------- *
     * Helper concrete implementations of the library interfaces               *
     * --------------------------------------------------------------------- */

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
            return "TestNode[" + uri + "]";
        }
    }

    private static final class TestDependency implements IDependency {
        private final IDependencyNode dependent;
        private final IDependencyNode dependency;
        private final Origin origin;
        private final Optional<IDependencyNode> fallback;

        TestDependency(IDependencyNode dependent,
                       IDependencyNode dependency,
                       Origin origin) {
            this(dependent, dependency, origin, Optional.empty());
        }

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
            return "TestDependency[" + dependent + " -> " + dependency + "]";
        }
    }

    /* --------------------------------------------------------------------- *
     * Basic getters                                                          *
     * --------------------------------------------------------------------- */

    @Test
    public void getNodes_returnsAllProvidedNodes() {
        TestNode a = new TestNode("urn:test:a");
        TestNode b = new TestNode("urn:test:b");
        DependencyGraph graph = new DependencyGraph(ImmutableList.of(a, b), ImmutableList.of());

        ImmutableList<IDependencyNode> nodes = graph.getNodes();
        assertThat(nodes, containsInAnyOrder(a, b));
    }

    @Test
    public void getDependencies_returnsAllProvidedDependencies() {
        TestNode a = new TestNode("urn:test:a");
        TestNode b = new TestNode("urn:test:b");
        TestDependency dep = new TestDependency(a, b, Origin.BASE_DEFINITION);
        DependencyGraph graph = new DependencyGraph(ImmutableList.of(a, b), ImmutableList.of(dep));

        ImmutableList<IDependency> deps = graph.getDependencies();
        assertThat(deps, contains(dep));
    }

    /* --------------------------------------------------------------------- *
     * getNode – normal, missing and duplicate‑URI cases                      *
     * --------------------------------------------------------------------- */

    @Test
    public void getNode_returnsCorrectNodeWhenPresent() {
        TestNode a = new TestNode("urn:test:a");
        DependencyGraph graph = new DependencyGraph(ImmutableList.of(a), ImmutableList.of());

        Optional<IDependencyNode> result = graph.getNode(URI.create("urn:test:a"));
        assertTrue(result.isPresent());
        assertSame(a, result.get());
    }

    @Test
    public void getNode_returnsEmptyWhenAbsent() {
        TestNode a = new TestNode("urn:test:a");
        DependencyGraph graph = new DependencyGraph(ImmutableList.of(a), ImmutableList.of());

        Optional<IDependencyNode> result = graph.getNode(URI.create("urn:test:missing"));
        assertFalse(result.isPresent());
    }

    @Test(expected = IllegalStateException.class)
    public void getNode_throwsWhenMultipleNodesShareSameURI() {
        TestNode a1 = new TestNode("urn:test:dup");
        TestNode a2 = new TestNode("urn:test:dup");
        DependencyGraph graph = new DependencyGraph(ImmutableList.of(a1, a2), ImmutableList.of());

        // Should trigger the IllegalStateException inside getNode
        graph.getNode(URI.create("urn:test:dup"));
    }

    /* --------------------------------------------------------------------- *
     * Consistency checks performed by the constructor                         *
     * --------------------------------------------------------------------- */

    @Test(expected = IllegalStateException.class)
    public void constructor_throwsIfDependencyNodeMissingFromNodeList() {
        TestNode a = new TestNode("urn:test:a");
        TestNode b = new TestNode("urn:test:b"); // not added to node collection
        TestDependency dep = new TestDependency(a, b, Origin.BASE_DEFINITION);
        new DependencyGraph(ImmutableList.of(a), ImmutableList.of(dep));
    }

    @Test(expected = IllegalStateException.class)
    public void constructor_throwsIfDependentNodeMissingFromNodeList() {
        TestNode a = new TestNode("urn:test:a"); // not added
        TestNode b = new TestNode("urn:test:b");
        TestDependency dep = new TestDependency(a, b, Origin.BASE_DEFINITION);
        new DependencyGraph(ImmutableList.of(b), ImmutableList.of(dep));
    }

    @Test(expected = IllegalStateException.class)
    public void constructor_throwsIfFallbackNodeMissingFromNodeList() {
        TestNode a = new TestNode("urn:test:a");
        TestNode b = new TestNode("urn:test:b");
        TestNode fallback = new TestNode("urn:test:fallback"); // not added
        TestDependency dep = new TestDependency(a, b, Origin.BASE_DEFINITION, Optional.of(fallback));
        new DependencyGraph(ImmutableList.of(a, b), ImmutableList.of(dep));
    }

    /* --------------------------------------------------------------------- *
     * Topological ordering (getOrderedNodeList)                               *
     * --------------------------------------------------------------------- */

    @Test
    public void getOrderedNodeList_returnsTopologicallySortedList() throws Exception {
        // Build a linear chain: A -> B -> C (A is a dependency of B, B of C)
        TestNode nodeA = new TestNode("urn:test:A");
        TestNode nodeB = new TestNode("urn:test:B");
        TestNode nodeC = new TestNode("urn:test:C");

        TestDependency depAB = new TestDependency(nodeB, nodeA, Origin.BASE_DEFINITION);
        TestDependency depBC = new TestDependency(nodeC, nodeB, Origin.BASE_DEFINITION);

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(nodeA, nodeB, nodeC),
                ImmutableList.of(depAB, depBC));

        ImmutableList<IDependencyNode> ordered = graph.getOrderedNodeList();
        assertThat(ordered, contains(nodeA, nodeB, nodeC));

        // Memoisation – second call returns the same immutable instance
        assertSame(ordered, graph.getOrderedNodeList());
    }

    @Test(expected = IllegalStateException.class)
    public void getOrderedNodeList_detectsCyclicDependencies() throws Exception {
        // Cycle: A -> B and B -> A
        TestNode nodeA = new TestNode("urn:test:A");
        TestNode nodeB = new TestNode("urn:test:B");

        TestDependency depAB = new TestDependency(nodeA, nodeB, Origin.BASE_DEFINITION);
        TestDependency depBA = new TestDependency(nodeB, nodeA, Origin.BASE_DEFINITION);

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(nodeA, nodeB),
                ImmutableList.of(depAB, depBA));

        // Should throw IllegalStateException because the graph is cyclic
        graph.getOrderedNodeList();
    }

    /* --------------------------------------------------------------------- *
     * getDependencies(IDependencyNode) – dependents of a node                  *
     * --------------------------------------------------------------------- */

    @Test
    public void getDependencies_returnsOnlyDependenciesWhereNodeIsDependent() {
        TestNode a = new TestNode("urn:test:a");
        TestNode b = new TestNode("urn:test:b");
        TestNode c = new TestNode("urn:test:c");

        // a depends on b, a depends on c, b depends on c
        TestDependency depAB = new TestDependency(a, b, Origin.BASE_DEFINITION);
        TestDependency depAC = new TestDependency(a, c, Origin.BASE_DEFINITION);
        TestDependency depBC = new TestDependency(b, c, Origin.BASE_DEFINITION);

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(a, b, c),
                ImmutableList.of(depAB, depAC, depBC));

        ImmutableList<IDependency> aDeps = graph.getDependencies(a);
        assertThat(aDeps, containsInAnyOrder(depAB, depAC));

        ImmutableList<IDependency> bDeps = graph.getDependencies(b);
        assertThat(bDeps, contains(depBC));

        ImmutableList<IDependency> cDeps = graph.getDependencies(c);
        assertThat(cDeps, is(empty()));
    }

    /* --------------------------------------------------------------------- *
     * getDependents(IDependencyNode) – nodes that depend on the given node    *
     * --------------------------------------------------------------------- */

    @Test
    public void getDependents_returnsOnlyDependenciesWhereNodeIsDependency() {
        TestNode a = new TestNode("urn:test:a");
        TestNode b = new TestNode("urn:test:b");
        TestNode c = new TestNode("urn:test:c");

        TestDependency depAB = new TestDependency(a, b, Origin.BASE_DEFINITION);
        TestDependency depAC = new TestDependency(a, c, Origin.BASE_DEFINITION);
        TestDependency depBC = new TestDependency(b, c, Origin.BASE_DEFINITION);

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(a, b, c),
                ImmutableList.of(depAB, depAC, depBC));

        ImmutableList<IDependency> dependentsOfB = graph.getDependents(b);
        assertThat(dependentsOfB, contains(depAB));

        ImmutableList<IDependency> dependentsOfC = graph.getDependents(c);
        assertThat(dependentsOfC, containsInAnyOrder(depAC, depBC));

        ImmutableList<IDependency> dependentsOfA = graph.getDependents(a);
        assertThat(dependentsOfA, is(empty()));
    }

    /* --------------------------------------------------------------------- *
     * getDependentOrigins – distinct origins of dependents                     *
     * --------------------------------------------------------------------- */

    @Test
    public void getDependentOrigins_returnsDistinctOrigins() {
        TestNode a = new TestNode("urn:test:a");
        TestNode b = new TestNode("urn:test:b");
        TestNode c = new TestNode("urn:test:c");

        TestDependency depAB = new TestDependency(a, b, Origin.BASE_DEFINITION);
        TestDependency depAC = new TestDependency(a, c, Origin.BINDING_VALUE_SET);
        TestDependency depBC = new TestDependency(b, c, Origin.BASE_DEFINITION);

        DependencyGraph graph = new DependencyGraph(
                ImmutableList.of(a, b, c),
                ImmutableList.of(depAB, depAC, depBC));

        ImmutableSet<Origin> originsOfC = graph.getDependentOrigins(c);
        // c is depended on by a (BINDING_VALUE_SET) and b (BASE_DEFINITION)
        assertThat(originsOfC, containsInAnyOrder(Origin.BASE_DEFINITION, Origin.BINDING_VALUE_SET));

        // b is only depended on by a (BASE_DEFINITION)
        ImmutableSet<Origin> originsOfB = graph.getDependentOrigins(b);
        assertThat(originsOfB, contains(Origin.BASE_DEFINITION));

        // a has no dependents
        ImmutableSet<Origin> originsOfA = graph.getDependentOrigins(a);
        assertThat(originsOfA, is(empty()));
    }

    /* --------------------------------------------------------------------- *
     * Defensive behaviour of caches – ensure no exception bubbling          *
     * --------------------------------------------------------------------- */

    @Test
    public void getDependencies_handlesCacheExecutionExceptionGracefully() {
        // Create a graph with a null node reference that will cause the cache loader
        // to throw a NullPointerException when trying to access getResourceURI().
        // The graph itself should swallow the exception and return an empty list.
        TestNode a = new TestNode("urn:test:a");
        DependencyGraph graph = new DependencyGraph(ImmutableList.of(a), ImmutableList.of());

        // Use reflection to replace the internal cache with one that always throws.
        // (Allowed in tests – we stay within the same package.)
        try {
            var field = DependencyGraph.class.getDeclaredField("nodeDependenciesCache");
            field.setAccessible(true);
            var brokenCache = new com.google.common.cache.LoadingCache<IDependencyNode, ImmutableList<IDependency>>() {
                @Override public ImmutableList<IDependency> get(IDependencyNode key) throws ExecutionException {
                    throw new ExecutionException(new NullPointerException("simulated"));
                }
                @Override public ImmutableList<IDependency> getUnchecked(IDependencyNode key) { return null; }
                @Override public ImmutableList<IDependency> apply(IDependencyNode input) { return null; }
                @Override public void refresh(IDependencyNode key) {}
                @Override public com.google.common.cache.CacheStats stats() { return null; }
                @Override public com.google.common.cache.Weigher<IDependencyNode, ImmutableList<IDependency>> weigher() { return null; }
                @Override public com.google.common.cache.CacheBuilder<Object, Object> builder() { return null; }
                @Override public void cleanUp() {}
                @Override public ImmutableList<IDependency> getAll(Iterable<? extends IDependencyNode> keys) throws ExecutionException { return null; }
                @Override public ImmutableList<IDependency> getAllPresent(Iterable<? extends IDependencyNode> keys) { return null; }
                @Override public ImmutableList<IDependency> getIfPresent(IDependencyNode key) { return null; }
                @Override public ImmutableList<IDependency> getUnchecked(IDependencyNode key) { return null; }
                @Override public void put(IDependencyNode key, ImmutableList<IDependency> value) {}
                @Override public void putAll(java.util.Map<? extends IDependencyNode, ? extends ImmutableList<IDependency>> m) {}
                @Override public void invalidate(IDependencyNode key) {}
                @Override public void invalidateAll(Iterable<?> keys) {}
                @Override public void invalidateAll() {}
                @Override public long size() { return 0; }
                @Override public com.google.common.cache.CacheStats stats() { return null; }
                @Override public com.google.common.cache.Weigher<IDependencyNode, ImmutableList<IDependency>> weigher() { return null; }
            };
            field.set(graph, brokenCache);
        } catch (Exception e) {
            fail("Reflection setup failed: " + e);
        }

        // Should return empty list, not propagate exception
        ImmutableList<IDependency> deps = graph.getDependencies(a);
        assertThat(deps, is(empty()));
    }
}
