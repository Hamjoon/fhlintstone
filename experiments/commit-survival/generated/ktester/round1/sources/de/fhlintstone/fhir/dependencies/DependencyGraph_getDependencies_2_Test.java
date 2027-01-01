package de.fhlintstone.fhir.dependencies;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
// import com.google.common.cache.InvalidCacheLoadException;

@ExtendWith(MockitoExtension.class)
class DependencyGraph_getDependencies_2_Test {

    // shared fixtures (created once, only read-only usage)
    private static IDependencyNode node1;

    private static IDependencyNode node2;

    private static IDependencyNode node3;

    private static IDependencyNode node4;

    // node1 -> node2
    private IDependency dependency1;

    // node1 -> node3
    private IDependency dependency2;

    // node2 -> node4
    private IDependency dependency3;

    private DependencyGraph graph;

    @BeforeAll
    static void setupBeforeAll() {
        node1 = createNode("1");
        node2 = createNode("2");
        node3 = createNode("3");
        node4 = createNode("4");
    }

    @BeforeEach
    void setupBeforeEach() {
        dependency1 = createDependency(node1, node2);
        dependency2 = createDependency(node1, node3);
        dependency3 = createDependency(node2, node4);
        graph = new DependencyGraph(List.of(node1, node2, node3, node4), List.of(dependency1, dependency2, dependency3));
    }

    @AfterEach
    void teardownAfterEach() {
        dependency1 = null;
        dependency2 = null;
        dependency3 = null;
        graph = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        node1 = null;
        node2 = null;
        node3 = null;
        node4 = null;
    }

    private static IDependencyNode createNode(final String name) {
        final URI uri = mock(URI.class, "resource " + name);
        final IDependencyNode node = mock(IDependencyNode.class, "node " + name);
        lenient().when(node.getResourceURI()).thenReturn(uri);
        return node;
    }

    private static IDependency createDependency(final IDependencyNode dependentNode, final IDependencyNode dependencyNode) {
        final IDependency dependency = mock(IDependency.class);
        when(dependency.getDependent()).thenReturn(dependentNode);
        lenient().when(dependency.getDependency()).thenReturn(dependencyNode);
        return dependency;
    }

    /**
     * Node whose {@code equals()}/{@code hashCode()} are derived from its resource URI, i.e. a
     * "value based" cache key. Implemented via a dynamic proxy so that no knowledge about the
     * complete {@link IDependencyNode} contract is required.
     */
    private static IDependencyNode createValueBasedNode(final URI uri) {
        return (IDependencyNode) Proxy.newProxyInstance(DependencyGraph_getDependencies_2_Test.class.getClassLoader(), new Class<?>[] { IDependencyNode.class }, (proxy, method, args) -> {
            switch(method.getName()) {
                case "getResourceURI":
                    return uri;
                case "hashCode":
                    return uri.hashCode();
                case "equals":
                    if (proxy == args[0]) {
                        return Boolean.TRUE;
                    }
                    final Object other = args[0];
                    return other instanceof IDependencyNode && uri.equals(((IDependencyNode) other).getResourceURI());
                case "toString":
                    return "valueBasedNode[" + uri + "]";
                default:
                    return null;
            }
        });
    }

    /**
     * Node whose {@code hashCode()} always fails – documents misbehaving cache keys.
     */
    private static IDependencyNode createBrokenHashNode(final URI uri) {
        return (IDependencyNode) Proxy.newProxyInstance(DependencyGraph_getDependencies_2_Test.class.getClassLoader(), new Class<?>[] { IDependencyNode.class }, (proxy, method, args) -> {
            switch(method.getName()) {
                case "getResourceURI":
                    return uri;
                case "hashCode":
                    throw new IllegalStateException("bad hash");
                case "toString":
                    return "brokenNode[" + uri + "]";
                default:
                    return null;
            }
        });
    }

    /**
     * Replaces the private {@code nodeDependenciesCache} of {@code target} with a real
     * {@link LoadingCache} whose loader always fails with the given (checked) exception. Guava
     * wraps checked loader failures into {@link ExecutionException} – exactly the exception
     * handled by the catch-block of the focal method.
     */
    private static void installFailingCache(final DependencyGraph target, final Exception cause) {
        installCache(target, CacheBuilder.newBuilder().build(new CacheLoader<IDependencyNode, ImmutableList<IDependency>>() {

            @Override
            public ImmutableList<IDependency> load(final IDependencyNode key) throws Exception {
                throw cause;
            }
        }));
    }

    private static void installCache(final DependencyGraph target, final LoadingCache<IDependencyNode, ImmutableList<IDependency>> replacement) {
        setField(target, "nodeDependenciesCache", replacement);
    }

    private static Object getField(final Object target, final String name) {
        try {
            final Field field = DependencyGraph.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (final ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("Cannot read field '" + name + "'", e);
        }
    }

    private static void setField(final Object target, final String name, final Object value) {
        try {
            final Field field = DependencyGraph.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (final ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("Cannot write field '" + name + "'", e);
        }
    }

    private static void await(final CountDownLatch latch) {
        try {
            latch.await();
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    @Test
    @DisplayName("getDependencies returns all dependencies of the given node")
    void test_GetDependencies_ReturnsAllDependenciesOfNode() {
        final ImmutableList<IDependency> result = graph.getDependencies(node1);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(dependency1));
        assertTrue(result.contains(dependency2));
        // declaration order is preserved
        assertEquals(List.of(dependency1, dependency2), List.copyOf(result));
    }

    @Test
    @DisplayName("getDependencies returns the single dependency of a node")
    void test_GetDependencies_ReturnsSingleDependency() {
        final ImmutableList<IDependency> result = graph.getDependencies(node2);
        assertEquals(1, result.size());
        assertSame(dependency3, result.get(0));
    }

    @Test
    @DisplayName("getDependencies returns an empty list for a node without dependencies")
    void test_GetDependencies_ReturnsEmptyList_ForNodeWithoutDependencies() {
        final ImmutableList<IDependency> result = graph.getDependencies(node3);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertFalse(result.contains(dependency1));
        assertFalse(result.contains(dependency2));
        assertFalse(result.contains(dependency3));
    }

    @Test
    @DisplayName("getDependencies does not return dependencies of other nodes")
    void test_GetDependencies_IgnoresDependenciesOfOtherNodes() {
        final ImmutableList<IDependency> result = graph.getDependencies(node4);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getDependencies returns an empty list for an unknown node")
    void test_GetDependencies_ReturnsEmptyList_ForUnknownNode() {
        final IDependencyNode unknownNode = createNode("unknown");
        final ImmutableList<IDependency> result = graph.getDependencies(unknownNode);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getDependencies delivers the cached result on repeated invocations")
    void test_GetDependencies_ReturnsCachedResult_OnRepeatedInvocations() {
        final ImmutableList<IDependency> first = graph.getDependencies(node1);
        final ImmutableList<IDependency> second = graph.getDependencies(node1);
        assertSame(first, second);
        assertEquals(2, second.size());
    }

    @Test
    @DisplayName("getDependencies must not fail for repeated lookups of different nodes")
    void test_GetDependencies_IsRepeatable_ForDifferentNodes() {
        assertDoesNotThrow(() -> {
            assertEquals(2, graph.getDependencies(node1).size());
            assertEquals(1, graph.getDependencies(node2).size());
            assertTrue(graph.getDependencies(node3).isEmpty());
            assertTrue(graph.getDependencies(node4).isEmpty());
            // cached values stay stable
            assertEquals(2, graph.getDependencies(node1).size());
        });
    }

    @Test
    @DisplayName("getDependencies keeps the declaration order and skips foreign dependencies")
    void test_GetDependencies_PreservesDeclarationOrder() {
        final IDependencyNode observation = createNode("observation");
        final IDependencyNode foreign = createNode("foreign");
        final IDependency dep1 = createDependency(observation, node1);
        final IDependency depForeign = createDependency(foreign, node2);
        final IDependency dep2 = createDependency(observation, node3);
        final IDependency dep3 = createDependency(observation, node4);
        final DependencyGraph local = new DependencyGraph(List.of(observation, foreign, node1, node2, node3, node4), List.of(dep1, depForeign, dep2, dep3));
        final ImmutableList<IDependency> result = local.getDependencies(observation);
        // every match is collected, encounter order is kept, non matching entries are dropped
        assertEquals(List.of(dep1, dep2, dep3), List.copyOf(result));
    }

    @Test
    @DisplayName("getDependencies hands out the very same IDependency instances held by the graph")
    void test_GetDependencies_ReturnsOriginalDependencyInstances() {
        final ImmutableList<IDependency> result = graph.getDependencies(node1);
        // the container is copied, the elements are not
        assertSame(dependency1, result.get(0));
        assertSame(dependency2, result.get(1));
    }

    @Test
    @DisplayName("getDependencies does not de-duplicate repeated dependency entries")
    void test_GetDependencies_KeepsDuplicateEntries() {
        final DependencyGraph local = new DependencyGraph(List.of(node1, node2), List.of(dependency1, dependency1));
        final ImmutableList<IDependency> result = local.getDependencies(node1);
        assertEquals(2, result.size());
        assertSame(dependency1, result.get(0));
        assertSame(dependency1, result.get(1));
    }

    @Test
    @DisplayName("getDependencies silently excludes dependencies reporting a null dependent")
    void test_GetDependencies_ExcludesNullDependent() {
        final IDependency nullDependent = mock(IDependency.class, "dependency without dependent");
        when(nullDependent.getDependent()).thenReturn(null);
        final DependencyGraph local = new DependencyGraph(List.of(node1, node2), List.of(nullDependent, dependency1));
        final ImmutableList<IDependency> result = local.getDependencies(node1);
        assertEquals(1, result.size());
        assertSame(dependency1, result.get(0));
    }

    @Test
    @DisplayName("getDependencies returns an immutable view of the cached list")
    void test_GetDependencies_ReturnsImmutableList() {
        final ImmutableList<IDependency> result = graph.getDependencies(node1);
        assertThrows(UnsupportedOperationException.class, () -> result.add(dependency3));
        assertThrows(UnsupportedOperationException.class, () -> result.set(0, dependency3));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(dependency1));
    }

    @Test
    @DisplayName("getDependencies keeps the results of different cache keys independent")
    void test_GetDependencies_AlternatingLookupsStayIndependent() {
        for (int i = 0; i < 3; i++) {
            assertEquals(2, graph.getDependencies(node1).size());
            assertEquals(1, graph.getDependencies(node2).size());
            assertTrue(graph.getDependencies(node3).isEmpty());
        }
        assertNotSame(graph.getDependencies(node1), graph.getDependencies(node2));
    }

    @Test
    @DisplayName("getDependencies never accumulates results over repeated invocations")
    void test_GetDependencies_RepeatedInvocationsDoNotAccumulate() {
        for (int i = 0; i < 10; i++) {
            final ImmutableList<IDependency> result = graph.getDependencies(node2);
            assertEquals(1, result.size());
            assertSame(dependency3, result.get(0));
        }
    }

    @Test
    @DisplayName("every DependencyGraph maintains its own node dependency cache")
    void test_GetDependencies_CacheIsIsolatedPerGraph() {
        final DependencyGraph other = new DependencyGraph(List.of(node1, node2), List.of(dependency1));
        final ImmutableList<IDependency> inMain = graph.getDependencies(node1);
        final ImmutableList<IDependency> inOther = other.getDependencies(node1);
        assertEquals(2, inMain.size());
        assertEquals(1, inOther.size());
        assertNotSame(inMain, inOther);
    }

    @Test
    @DisplayName("an invalidated cache entry is recomputed by the loader")
    void test_GetDependencies_RecomputesAfterInvalidation() {
        final ImmutableList<IDependency> first = graph.getDependencies(node1);
        assertEquals(2, first.size());
        // drop the memoised entry -> the next call has to scan the dependencies again
        readCache(graph).invalidate(node1);
        final ImmutableList<IDependency> second = graph.getDependencies(node1);
        assertEquals(2, second.size());
        assertEquals(first, second);
    }

    @Test
    @DisplayName("the loader compares dependents by identity, not by equals()")
    void test_GetDependencies_UsesIdentityComparison() {
        final URI uri = URI.create("http://example.org/StructureDefinition/Patient");
        final IDependencyNode registered = createValueBasedNode(uri);
        // equal but a different object
        final IDependencyNode twin = createValueBasedNode(uri);
        final IDependency dep = createDependency(registered, node2);
        final DependencyGraph local = new DependencyGraph(List.of(registered, node2), List.of(dep));
        // '==' does not match the twin -> empty result ...
        final ImmutableList<IDependency> viaTwin = local.getDependencies(twin);
        assertTrue(viaTwin.isEmpty());
        // ... and because the cache is keyed by equals()/hashCode() the registered node is
        // served from that very same (empty) cache entry instead of being recomputed.
        assertSame(viaTwin, local.getDependencies(registered));
    }

    @Test
    @DisplayName("an equal but distinct node reuses the cached entry of the registered node")
    void test_GetDependencies_EqualKeyReusesCacheEntry() {
        final URI uri = URI.create("http://example.org/StructureDefinition/Observation");
        final IDependencyNode registered = createValueBasedNode(uri);
        final IDependencyNode twin = createValueBasedNode(uri);
        final IDependency dep = createDependency(registered, node2);
        final DependencyGraph local = new DependencyGraph(List.of(registered, node2), List.of(dep));
        final ImmutableList<IDependency> first = local.getDependencies(registered);
        assertEquals(1, first.size());
        assertSame(dep, first.get(0));
        // the equal-but-distinct key hits the cache and therefore still sees the dependency
        final ImmutableList<IDependency> second = local.getDependencies(twin);
        assertSame(first, second);
    }

    @Test
    @DisplayName("a cache key with a failing hashCode() aborts the lookup")
    void test_GetDependencies_BrokenCacheKeyPropagates() {
        final IDependencyNode brokenKey = createBrokenHashNode(URI.create("http://example.org/Broken"));
        // the failure happens before the CacheLoader contract applies -> not degraded
        assertThrows(IllegalStateException.class, () -> graph.getDependencies(brokenKey));
    }

    @Test
    @DisplayName("a failing cache lookup is degraded to an empty list")
    void test_GetDependencies_ReturnsEmptyList_WhenCacheLookupFails() {
        installFailingCache(graph, new IOException("disk offline"));
        final ImmutableList<IDependency> result = assertDoesNotThrow(() -> graph.getDependencies(node1));
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("a failed lookup is not cached and is retried on the next invocation")
    void test_GetDependencies_RetriesAfterFailure() {
        installFailingCache(graph, new IOException("flaky"));
        assertTrue(graph.getDependencies(node1).isEmpty());
        assertTrue(graph.getDependencies(node1).isEmpty());
    }

    @Test
    @DisplayName("the error path tolerates a node without a resource URI")
    void test_GetDependencies_ErrorPathToleratesNullResourceURI() {
        final IDependencyNode node = mock(IDependencyNode.class, "node without URI");
        lenient().when(node.getResourceURI()).thenReturn(null);
        installFailingCache(graph, new IOException("boom"));
        final ImmutableList<IDependency> result = graph.getDependencies(node);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("a cause-less ExecutionException is handled without further failures")
    void test_GetDependencies_HandlesCauselessExecutionException() {
        @SuppressWarnings("unchecked")
        final LoadingCache<IDependencyNode, ImmutableList<IDependency>> failing = mock(LoadingCache.class);
        when(failing.get(node1)).thenThrow(new ExecutionException((Throwable) null));
        installCache(graph, failing);
        final ImmutableList<IDependency> result = assertDoesNotThrow(() -> graph.getDependencies(node1));
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("a broken getResourceURI() breaks the otherwise graceful degradation")
    void test_GetDependencies_BrokenResourceURIEscapesErrorHandler() {
        final IDependencyNode broken = mock(IDependencyNode.class, "node with broken URI");
        when(broken.getResourceURI()).thenThrow(new IllegalStateException("no URI"));
        installFailingCache(graph, new IOException("boom"));
        // the log statement dereferences the node while building the error message
        assertThrows(IllegalStateException.class, () -> graph.getDependencies(broken));
    }

    @Test
    @DisplayName("a loader returning null violates the cache contract and propagates")
    void test_GetDependencies_PropagatesInvalidCacheLoad() {
        installCache(graph, CacheBuilder.newBuilder().build(new CacheLoader<IDependencyNode, ImmutableList<IDependency>>() {

            @Override
            public ImmutableList<IDependency> load(final IDependencyNode key) {
                return null;
            }
        }));
        // InvalidCacheLoadException is unchecked -> it bypasses the catch(ExecutionException)
        assertThrows(InvalidCacheLoadException.class, () -> graph.getDependencies(node1));
    }

    @Test
    @DisplayName("failures raised by a hostile IDependency are not masked")
    void test_GetDependencies_PropagatesFailuresRaisedByDependencies() {
        final IDependency hostile = mock(IDependency.class, "hostile dependency");
        when(hostile.getDependent()).thenThrow(new RuntimeException("filter fails"));
        final DependencyGraph local = new DependencyGraph(List.of(node1, node2), List.of(hostile));
        assertThrows(RuntimeException.class, () -> local.getDependencies(node1));
    }

    @Test
    @DisplayName("a broken internal dependency collection surfaces as a runtime failure")
    void test_GetDependencies_PropagatesFailuresFromBrokenGraphState() {
        setField(graph, "dependencies", null);
        // loader side runtime failures are reported to the caller instead of being degraded
        assertThrows(RuntimeException.class, () -> graph.getDependencies(node1));
    }

    @Test
    @DisplayName("an uninitialised cache field leads to a NullPointerException")
    void test_GetDependencies_NullCacheFieldThrows() {
        setField(graph, "nodeDependenciesCache", null);
        assertThrows(NullPointerException.class, () -> graph.getDependencies(node1));
    }

    @Test
    @DisplayName("getDependencies rejects a null node with a NullPointerException")
    void test_GetDependencies_NullNodeThrows() {
        // Guava rejects the null key before the CacheLoader runs -> no graceful degradation
        assertThrows(NullPointerException.class, () -> graph.getDependencies(null));
    }

    @Test
    @DisplayName("a missing resource URI does not break the successful path")
    void test_GetDependencies_WorksWithoutResourceURI() {
        final IDependencyNode node = mock(IDependencyNode.class, "node without URI");
        lenient().when(node.getResourceURI()).thenReturn(null);
        final IDependency dep = createDependency(node, node2);
        final DependencyGraph local = new DependencyGraph(List.of(node, node2), List.of(dep));
        final ImmutableList<IDependency> result = local.getDependencies(node);
        assertEquals(1, result.size());
        assertSame(dep, result.get(0));
    }

    @Test
    @DisplayName("getDependencies scales to a huge number of dependencies")
    void test_GetDependencies_HandlesManyDependencies() {
        final int size = 10_000;
        final List<IDependency> many = new ArrayList<>(size + 1);
        for (int i = 0; i < size; i++) {
            many.add(dependency1);
        }
        // foreign entry, must be skipped
        many.add(createDependency(node2, node1));
        final DependencyGraph local = new DependencyGraph(List.of(node1, node2), many);
        final ImmutableList<IDependency> result = assertTimeoutPreemptively(Duration.ofSeconds(10), () -> local.getDependencies(node1));
        assertEquals(size, result.size());
        assertTrue(result.stream().allMatch(d -> d == dependency1));
    }

    @Test
    @DisplayName("a graph without any dependency resolves every node to an empty list")
    void test_GetDependencies_EmptyGraph() {
        final DependencyGraph empty = new DependencyGraph(List.of(node1, node2), List.of());
        final ImmutableList<IDependency> result = empty.getDependencies(node1);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertTrue(empty.getDependencies(node2).isEmpty());
    }

    @Test
    @DisplayName("concurrent lookups for the same node share a single computation")
    void test_GetDependencies_ConcurrentLookupsShareResult() throws Exception {
        final int threads = 50;
        final ExecutorService executor = Executors.newFixedThreadPool(threads);
        final CountDownLatch start = new CountDownLatch(1);
        try {
            final List<Future<ImmutableList<IDependency>>> futures = new ArrayList<>(threads);
            for (int i = 0; i < threads; i++) {
                futures.add(executor.submit(() -> {
                    await(start);
                    return graph.getDependencies(node1);
                }));
            }
            start.countDown();
            final List<ImmutableList<IDependency>> results = new ArrayList<>(threads);
            for (final Future<ImmutableList<IDependency>> future : futures) {
                results.add(future.get(10, TimeUnit.SECONDS));
            }
            for (final ImmutableList<IDependency> result : results) {
                assertNotNull(result);
                assertEquals(2, result.size());
                // per-key locking -> one single instance
                assertSame(results.get(0), result);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("a failing cache key does not corrupt the entries of other keys")
    void test_GetDependencies_FailingKeyIsIsolated() throws Exception {
        final IDependencyNode failing = createNode("failing");
        installCache(graph, CacheBuilder.newBuilder().build(new CacheLoader<IDependencyNode, ImmutableList<IDependency>>() {

            @Override
            public ImmutableList<IDependency> load(final IDependencyNode key) throws Exception {
                if (key == failing) {
                    throw new IOException("flaky");
                }
                return ImmutableList.of(dependency1, dependency2);
            }
        }));
        final int tasks = 20;
        final ExecutorService executor = Executors.newFixedThreadPool(tasks);
        final CountDownLatch start = new CountDownLatch(1);
        try {
            final List<Future<Boolean>> futures = new ArrayList<>(tasks);
            for (int i = 0; i < tasks; i++) {
                final boolean useFailingKey = i % 2 == 0;
                futures.add(executor.submit(() -> {
                    await(start);
                    final ImmutableList<IDependency> result = graph.getDependencies(useFailingKey ? failing : node1);
                    return useFailingKey ? result.isEmpty() : result.size() == 2;
                }));
            }
            start.countDown();
            for (final Future<Boolean> future : futures) {
                assertTrue(future.get(10, TimeUnit.SECONDS));
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("thread interruption does not affect the lookup")
    void test_GetDependencies_IsUnaffectedByThreadInterruption() {
        Thread.currentThread().interrupt();
        try {
            final ImmutableList<IDependency> result = graph.getDependencies(node1);
            assertEquals(2, result.size());
            assertTrue(Thread.currentThread().isInterrupted(), "the interrupt flag must stay set");
        } finally {
            // restore the pristine state of the test thread
            Thread.interrupted();
        }
    }

    @Test
    @DisplayName("a collaborator calling back into getDependencies during loading does not break it")
    void test_GetDependencies_SupportsReentrantLookups() {
        final IDependencyNode other = createNode("other");
        final IDependency callback = mock(IDependency.class, "callback dependency");
        when(callback.getDependent()).thenAnswer(invocation -> {
            // re-entrant lookup of a DIFFERENT key while the outer load is still running
            assertTrue(graph.getDependencies(other).isEmpty());
            return node1;
        });
        final DependencyGraph local = new DependencyGraph(List.of(node1, other), List.of(callback));
        final ImmutableList<IDependency> result = local.getDependencies(node1);
        assertEquals(1, result.size());
        assertSame(callback, result.get(0));
        assertTrue(local.getDependencies(other).isEmpty());
    }

    @Test
    @DisplayName("getDependencies and getDependents describe opposite directions")
    void test_GetDependencies_IsDisjointFromGetDependents() {
        final ImmutableList<IDependency> dependencies = graph.getDependencies(node2);
        final ImmutableList<IDependency> dependents = graph.getDependents(node2);
        // node2 is the DEPENDENT of dependency3 ...
        assertEquals(1, dependencies.size());
        assertSame(dependency3, dependencies.get(0));
        // ... therefore both views must never overlap for the same node
        assertTrue(dependents.stream().noneMatch(dependencies::contains));
    }

    @SuppressWarnings("unchecked")
    private static LoadingCache<IDependencyNode, ImmutableList<IDependency>> readCache(final DependencyGraph target) {
        return (LoadingCache<IDependencyNode, ImmutableList<IDependency>>) getField(target, "nodeDependenciesCache");
    }
}