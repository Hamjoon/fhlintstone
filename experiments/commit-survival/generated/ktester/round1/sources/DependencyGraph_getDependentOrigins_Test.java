package de.fhlintstone.fhir.dependencies;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.*;
import java.net.URI;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import java.lang.reflect.Field;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableSet;
import com.google.common.util.concurrent.UncheckedExecutionException;

@ExtendWith(MockitoExtension.class)
class DependencyGraph_getDependentOrigins_Test {

    /**
     * All origin values known to the model under test.
     */
    private static final Origin[] ALL_ORIGINS = Origin.values();

    private IDependencyNode node1;

    private IDependencyNode node2;

    private IDependencyNode node3;

    @BeforeEach
    void setupBeforeEach() {
        // Common fixtures for all test cases. Each node owns a distinct resource URI, which is
        // mandatory for the consistency check performed by the DependencyGraph constructor.
        node1 = mockNode("1");
        node2 = mockNode("2");
        node3 = mockNode("3");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the fixtures so that no stale mock references survive a test case.
        node1 = null;
        node2 = null;
        node3 = null;
    }

    private static IDependencyNode mockNode(String name) {
        final var uri = mock(URI.class, "resource " + name);
        final var node = mock(IDependencyNode.class, "node " + name);
        lenient().when(node.getResourceURI()).thenReturn(uri);
        return node;
    }

    private static IDependency mockDependency(IDependencyNode dependentNode, IDependencyNode dependencyNode, Origin origin) {
        final var dependency = mock(IDependency.class);
        lenient().when(dependency.getDependent()).thenReturn(dependentNode);
        lenient().when(dependency.getDependency()).thenReturn(dependencyNode);
        lenient().when(dependency.getOrigin()).thenReturn(origin);
        return dependency;
    }

    private static IDependencyNode nodeWithUri(final String resourceUri) {
        // a real URI instance is used instead of a mock: java.net.URI is a final class and the URI
        // value is part of the error message produced by the catch branch of the focal method.
        final var node = mock(IDependencyNode.class, "node " + resourceUri);
        lenient().when(node.getResourceURI()).thenReturn(URI.create(resourceUri));
        return node;
    }

    /**
     * Replaces the private {@code nodeDependentsOriginsCache} field of the graph under test.
     */
    private static void replaceOriginsCache(final DependencyGraph graph, final LoadingCache<IDependencyNode, ImmutableSet<Origin>> replacement) throws ReflectiveOperationException {
        final Field field = DependencyGraph.class.getDeclaredField("nodeDependentsOriginsCache");
        field.setAccessible(true);
        field.set(graph, replacement);
    }

    /**
     * Builds a cache whose loader always fails with the supplied throwable.
     */
    private static LoadingCache<IDependencyNode, ImmutableSet<Origin>> cacheFailingWith(final Throwable failure) {
        return CacheBuilder.newBuilder().build(new CacheLoader<>() {

            @Override
            public ImmutableSet<Origin> load(final IDependencyNode node) throws Exception {
                rethrow(failure);
                // unreachable
                return ImmutableSet.of();
            }
        });
    }

    /**
     * Builds a cache that fails for exactly one node and resolves all other nodes from the graph.
     */
    private static LoadingCache<IDependencyNode, ImmutableSet<Origin>> cacheFailingFor(final IDependencyNode failingNode, final Throwable failure, final DependencyGraph graph) {
        return CacheBuilder.newBuilder().build(new CacheLoader<>() {

            @Override
            public ImmutableSet<Origin> load(final IDependencyNode node) throws Exception {
                if (failingNode.equals(node)) {
                    rethrow(failure);
                }
                return resolveOriginsOfDependents(graph, node);
            }
        });
    }

    /**
     * Mirrors the production CacheLoader logic for a single node.
     */
    private static ImmutableSet<Origin> resolveOriginsOfDependents(final DependencyGraph graph, final IDependencyNode node) {
        return ImmutableSet.copyOf(graph.getDependents(node).stream().map(IDependency::getOrigin).collect(Collectors.toSet()));
    }

    /**
     * Throws the given throwable preserving its category (checked / unchecked / error).
     */
    private static void rethrow(final Throwable failure) throws Exception {
        if (failure instanceof RuntimeException) {
            throw (RuntimeException) failure;
        }
        if (failure instanceof Error) {
            throw (Error) failure;
        }
        throw (Exception) failure;
    }

    @Test
    @DisplayName("A node without any dependents yields an empty set of origins")
    void test_GetDependentOrigins_ReturnsEmptySet_ForNodeWithoutDependents() {
        final var graph = new DependencyGraph(List.of(node1, node2, node3), List.of());
        final var result = graph.getDependentOrigins(node1);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertTrue(result instanceof ImmutableSet<?>, "the result must be an ImmutableSet");
    }

    @Test
    @DisplayName("The origin of the single dependent of a node is returned")
    void test_GetDependentOrigins_ReturnsOrigin_OfSingleDependent() {
        final var origin = ALL_ORIGINS[0];
        final var dependency = mockDependency(node2, node1, origin);
        final var graph = new DependencyGraph(List.of(node1, node2), List.of(dependency));
        final var result = graph.getDependentOrigins(node1);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(origin));
        assertTrue(result instanceof ImmutableSet<?>, "the result must be an ImmutableSet");
    }

    @Test
    @DisplayName("Distinct origins of several dependents are collected")
    void test_GetDependentOrigins_ReturnsAllDistinctOrigins_OfSeveralDependents() {
        assumeTrue(ALL_ORIGINS.length >= 2, "at least two distinct origins are required");
        final var origin1 = ALL_ORIGINS[0];
        final var origin2 = ALL_ORIGINS[1];
        final var dep1 = mockDependency(node2, node1, origin1);
        final var dep2 = mockDependency(node3, node1, origin2);
        final var graph = new DependencyGraph(List.of(node1, node2, node3), List.of(dep1, dep2));
        final var result = graph.getDependentOrigins(node1);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(Set.of(origin1, origin2), result);
    }

    @Test
    @DisplayName("Equal origins of several dependents are collapsed into a single entry")
    void test_GetDependentOrigins_CollapsesEqualOrigins() {
        final var origin = ALL_ORIGINS[0];
        final var dep1 = mockDependency(node2, node1, origin);
        final var dep2 = mockDependency(node3, node1, origin);
        final var graph = new DependencyGraph(List.of(node1, node2, node3), List.of(dep1, dep2));
        final var result = graph.getDependentOrigins(node1);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(origin));
    }

    @Test
    @DisplayName("Only the origins of direct dependents are returned, not of indirect ones")
    void test_GetDependentOrigins_IgnoresIndirectDependents() {
        final var originDirect = ALL_ORIGINS[0];
        final var originIndirect = ALL_ORIGINS[ALL_ORIGINS.length - 1];
        // node2 depends on node1, node3 depends on node2 (chain node3 -> node2 -> node1)
        final var dep1 = mockDependency(node2, node1, originDirect);
        final var dep2 = mockDependency(node3, node2, originIndirect);
        final var graph = new DependencyGraph(List.of(node1, node2, node3), List.of(dep1, dep2));
        final var resultOfNode1 = graph.getDependentOrigins(node1);
        assertEquals(1, resultOfNode1.size());
        assertTrue(resultOfNode1.contains(originDirect));
        assertFalse(resultOfNode1.contains(originIndirect), "transitive dependents must be ignored");
        final var resultOfNode2 = graph.getDependentOrigins(node2);
        assertEquals(1, resultOfNode2.size());
        assertTrue(resultOfNode2.contains(originIndirect));
    }

    @Test
    @DisplayName("Repeated invocations deliver a stable, cached result")
    void test_GetDependentOrigins_IsStable_OnRepeatedInvocation() {
        final var origin = ALL_ORIGINS[0];
        final var dependency = mockDependency(node2, node1, origin);
        final var graph = new DependencyGraph(List.of(node1, node2), List.of(dependency));
        final var first = graph.getDependentOrigins(node1);
        final var second = graph.getDependentOrigins(node1);
        assertEquals(first, second);
        assertSame(first, second, "the second call must be served from the LoadingCache");
    }

    @Test
    @DisplayName("An unrelated node yields an empty set of origins")
    void test_GetDependentOrigins_ReturnsEmptySet_ForUnrelatedNode() {
        final var origin = ALL_ORIGINS[0];
        final var dependency = mockDependency(node2, node1, origin);
        final var graph = new DependencyGraph(List.of(node1, node2), List.of(dependency));
        final var unrelated = mockNode("unrelated");
        final var result = graph.getDependentOrigins(unrelated);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("The returned origin view is immutable and rejects mutation attempts")
    void test_GetDependentOrigins_ReturnsImmutableView_RejectsMutation() {
        final var origin = ALL_ORIGINS[0];
        final var dependency = mockDependency(node2, node1, origin);
        final var graph = new DependencyGraph(List.of(node1, node2), List.of(dependency));
        final var result = graph.getDependentOrigins(node1);
        assertTrue(result instanceof ImmutableSet<?>, "callers must receive an ImmutableSet");
        assertThrows(UnsupportedOperationException.class, () -> result.add(origin));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(origin));
        assertThrows(UnsupportedOperationException.class, result::clear);
        // the rejected mutations must not have altered the cached content
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("The origins of a node are computed only once - the second query hits the cache")
    void test_GetDependentOrigins_ComputesOriginsOnlyOnce_PerNode() {
        final var origin = ALL_ORIGINS[0];
        final var originCalls = new AtomicInteger();
        final var dependency = mock(IDependency.class);
        lenient().when(dependency.getDependent()).thenReturn(node2);
        lenient().when(dependency.getDependency()).thenReturn(node1);
        lenient().when(dependency.getOrigin()).thenAnswer(invocation -> {
            originCalls.incrementAndGet();
            return origin;
        });
        final var graph = new DependencyGraph(List.of(node1, node2), List.of(dependency));
        final int callsDuringConstruction = originCalls.get();
        final var first = graph.getDependentOrigins(node1);
        final int callsAfterFirstQuery = originCalls.get();
        assertTrue(callsAfterFirstQuery > callsDuringConstruction, "the very first query must trigger the cache loader");
        final var second = graph.getDependentOrigins(node1);
        assertEquals(callsAfterFirstQuery, originCalls.get(), "the second query must be short circuited by nodeDependentsOriginsCache");
        assertSame(first, second);
    }

    @Test
    @DisplayName("The cache is keyed per node - different nodes do not share cached origins")
    void test_GetDependentOrigins_CachesResultsPerNode() {
        assumeTrue(ALL_ORIGINS.length >= 2, "at least two distinct origins are required");
        final var originOfNode1 = ALL_ORIGINS[0];
        final var originOfNode2 = ALL_ORIGINS[1];
        // node2 and node3 both depend on node1, nothing depends on node2
        final var dep1 = mockDependency(node2, node1, originOfNode1);
        final var dep2 = mockDependency(node3, node1, originOfNode2);
        final var graph = new DependencyGraph(List.of(node1, node2, node3), List.of(dep1, dep2));
        final var firstQueryOfNode1 = graph.getDependentOrigins(node1);
        final var queryOfNode2 = graph.getDependentOrigins(node2);
        final var secondQueryOfNode1 = graph.getDependentOrigins(node1);
        assertEquals(Set.of(originOfNode1, originOfNode2), Set.copyOf(firstQueryOfNode1));
        assertTrue(queryOfNode2.isEmpty(), "nothing depends on node2");
        assertNotEquals(firstQueryOfNode1, queryOfNode2, "different nodes must not share a cache entry");
        assertSame(firstQueryOfNode1, secondQueryOfNode1, "node1 must be served from its cached entry");
    }

    @Test
    @DisplayName("A checked loader failure is translated into an empty origin set")
    void test_GetDependentOrigins_ReturnsEmptySet_WhenCacheLoaderFails() throws Exception {
        final var nodeA = nodeWithUri("http://example.org/StructureDefinition/A");
        final var graph = new DependencyGraph(List.of(nodeA), List.of());
        // replace the production cache by one whose loader always fails with a CHECKED exception
        replaceOriginsCache(graph, cacheFailingWith(new Exception("boom")));
        final var result = assertDoesNotThrow(() -> graph.getDependentOrigins(nodeA));
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertTrue(result instanceof ImmutableSet<?>, "the fallback must be an ImmutableSet");
    }

    @Test
    @DisplayName("The failing node's resource URI is reported while falling back to an empty set")
    void test_GetDependentOrigins_LogsResourceUriOfFailingNode_AndReturnsEmptySet() throws Exception {
        final URI failingUri = URI.create("http://example.org/ValueSet/V");
        final var nodeV = nodeWithUri(failingUri.toString());
        final var graph = new DependencyGraph(List.of(nodeV), List.of());
        replaceOriginsCache(graph, cacheFailingWith(new Exception("boom")));
        final var result = graph.getDependentOrigins(nodeV);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "the empty-set fallback must still be returned");
        // The ERROR message of the catch branch is composed from the node's resource URI, hence the
        // URI has to be read while the failure is handled. Asserting the literal log record would
        // require a binding specific API (e.g. a Logback ListAppender) which is not part of the
        // SLF4J surface used by the class under test, so the observable side effect is verified.
        verify(nodeV, atLeastOnce()).getResourceURI();
    }

    @Test
    @DisplayName("A failing lookup is isolated to the offending node - other nodes still resolve")
    void test_GetDependentOrigins_RecoversForOtherNodes_AfterFailedLookup() throws Exception {
        final var origin = ALL_ORIGINS[0];
        // node1 depends on node2 => node2 has node1 as a dependent
        final var dependency = mockDependency(node1, node2, origin);
        final var graph = new DependencyGraph(List.of(node1, node2), List.of(dependency));
        replaceOriginsCache(graph, cacheFailingFor(node1, new Exception("boom"), graph));
        // node1 fails ...
        assertTrue(graph.getDependentOrigins(node1).isEmpty());
        // ... and does not corrupt the graph: node2 is resolved normally afterwards
        final var resultOfNode2 = graph.getDependentOrigins(node2);
        assertEquals(1, resultOfNode2.size());
        assertTrue(resultOfNode2.contains(origin));
    }

    @Test
    @DisplayName("A null node is rejected with a NullPointerException and is not turned into an empty set")
    void test_GetDependentOrigins_ThrowsNullPointerException_ForNullNode() {
        final var origin = ALL_ORIGINS[0];
        final var dependency = mockDependency(node2, node1, origin);
        final var graph = new DependencyGraph(List.of(node1, node2), List.of(dependency));
        // Guava's LocalCache rejects null keys before the loader is even consulted, therefore the
        // ExecutionException catch branch is never entered.
        assertThrows(NullPointerException.class, () -> graph.getDependentOrigins(null));
    }

    @Test
    @DisplayName("A self referencing node reports its own origin exactly once")
    void test_GetDependentOrigins_HandlesSelfReferencingNode() {
        final var origin = ALL_ORIGINS[0];
        final var selfReference = mockDependency(node1, node1, origin);
        final var graph = new DependencyGraph(List.of(node1), List.of(selfReference));
        final var result = graph.getDependentOrigins(node1);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(origin));
    }

    @Test
    @DisplayName("Duplicated dependency edges are collapsed into a single origin entry")
    void test_GetDependentOrigins_CollapsesDuplicateDependencyEdges() {
        final var origin = ALL_ORIGINS[0];
        final var dep1 = mockDependency(node2, node1, origin);
        // same edge twice
        final var dep2 = mockDependency(node2, node1, origin);
        final var graph = new DependencyGraph(List.of(node1, node2), List.of(dep1, dep2));
        final var result = graph.getDependentOrigins(node1);
        assertEquals(1, result.size());
        assertTrue(result.contains(origin));
    }

    @Test
    @DisplayName("A cyclic graph terminates and reports the immediate dependents per node")
    void test_GetDependentOrigins_TerminatesOnCyclicGraph() {
        assumeTrue(ALL_ORIGINS.length >= 2, "at least two distinct origins are required");
        final var originOfFirstEdge = ALL_ORIGINS[0];
        final var originOfSecondEdge = ALL_ORIGINS[1];
        // node1 depends on node2 and node2 depends on node1 => a two node cycle
        final var dep1 = mockDependency(node1, node2, originOfFirstEdge);
        final var dep2 = mockDependency(node2, node1, originOfSecondEdge);
        final var graph = new DependencyGraph(List.of(node1, node2), List.of(dep1, dep2));
        final var resultOfNode1 = assertDoesNotThrow(() -> graph.getDependentOrigins(node1));
        final var resultOfNode2 = assertDoesNotThrow(() -> graph.getDependentOrigins(node2));
        assertEquals(Set.of(originOfFirstEdge), Set.copyOf(resultOfNode1));
        assertEquals(Set.of(originOfSecondEdge), Set.copyOf(resultOfNode2));
    }

    @Test
    @DisplayName("An empty graph yields an empty origin set for any queried node")
    void test_GetDependentOrigins_ReturnsEmptySet_ForEmptyGraph() {
        final var graph = new DependencyGraph(List.of(node1), List.of());
        final var arbitrary = mockNode("arbitrary");
        final var result = graph.getDependentOrigins(arbitrary);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("An unchecked loader failure surfaces as UncheckedExecutionException")
    void test_GetDependentOrigins_PropagatesUncheckedExecutionException_ForIllegalStateException() throws Exception {
        final var nodeA = nodeWithUri("http://example.org/StructureDefinition/A");
        final var graph = new DependencyGraph(List.of(nodeA), List.of());
        final var cause = new IllegalStateException("boom");
        replaceOriginsCache(graph, cacheFailingWith(cause));
        final var thrown = assertThrows(UncheckedExecutionException.class, () -> graph.getDependentOrigins(nodeA));
        assertSame(cause, thrown.getCause());
        // the catch(ExecutionException) branch is NOT entered, therefore no empty set is returned
    }

    @Test
    @DisplayName("A NullPointerException raised inside the loader is propagated, not swallowed")
    void test_GetDependentOrigins_PropagatesUncheckedExecutionException_ForNullPointerInLoader() throws Exception {
        final var graph = new DependencyGraph(List.of(node1), List.of());
        final var cause = new NullPointerException("null origin");
        replaceOriginsCache(graph, cacheFailingWith(cause));
        final var thrown = assertThrows(UncheckedExecutionException.class, () -> graph.getDependentOrigins(node1));
        assertSame(cause, thrown.getCause());
    }

    @Test
    @DisplayName("A dependent without an origin makes the loader fail with UncheckedExecutionException")
    void test_GetDependentOrigins_PropagatesUncheckedExecutionException_WhenDependentOriginIsNull() {
        final var brokenDependency = mock(IDependency.class);
        lenient().when(brokenDependency.getDependent()).thenReturn(node2);
        lenient().when(brokenDependency.getDependency()).thenReturn(node1);
        // ImmutableSet.copyOf rejects nulls
        lenient().when(brokenDependency.getOrigin()).thenReturn(null);
        final var graph = new DependencyGraph(List.of(node1, node2), List.of(brokenDependency));
        final var thrown = assertThrows(UncheckedExecutionException.class, () -> graph.getDependentOrigins(node1));
        assertTrue(thrown.getCause() instanceof NullPointerException, "ImmutableSet.copyOf must fail with a NullPointerException inside the loader");
    }

    @Test
    @DisplayName("The graph stays usable after an unchecked failure of a single node")
    void test_GetDependentOrigins_KeepsGraphUsable_AfterUncheckedFailure() throws Exception {
        final var origin = ALL_ORIGINS[0];
        // node1 depends on node2 => node2 has node1 as a dependent
        final var dependency = mockDependency(node1, node2, origin);
        final var graph = new DependencyGraph(List.of(node1, node2), List.of(dependency));
        replaceOriginsCache(graph, cacheFailingFor(node1, new NullPointerException("null origin"), graph));
        assertThrows(UncheckedExecutionException.class, () -> graph.getDependentOrigins(node1));
        // the failure must not corrupt the graph: an unrelated node still resolves correctly
        final var resultOfNode2 = graph.getDependentOrigins(node2);
        assertEquals(1, resultOfNode2.size());
        assertTrue(resultOfNode2.contains(origin));
    }

    @Test
    @DisplayName("An Error thrown by the loader is not intercepted by the ExecutionException handler")
    void test_GetDependentOrigins_DoesNotSwallowLoaderErrors() throws Exception {
        final var graph = new DependencyGraph(List.of(node1), List.of());
        final var error = new AssertionError("loader blew up");
        replaceOriginsCache(graph, cacheFailingWith(error));
        final var thrown = assertThrows(Throwable.class, () -> graph.getDependentOrigins(node1));
        assertFalse(ExecutionException.class.isInstance(thrown), "Guava wraps loader Errors into an ExecutionError, which is not an ExecutionException");
        assertTrue(thrown instanceof Error || thrown instanceof RuntimeException, "the failure must escape the method instead of being converted into an empty set");
        assertSame(error, thrown.getCause());
    }
}
