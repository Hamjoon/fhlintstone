package de.fhlintstone.fhir.dependencies;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class DependencyGraph_getDependents_Test {

    private static final String BASE_URI = "https://example.org/fhir/";

    private IDependencyNode nodeA;

    private IDependencyNode nodeB;

    private IDependencyNode nodeC;

    private IDependencyNode unknownNode;

    private IDependency dependencyBA;

    private IDependency dependencyCA;

    private IDependency dependencyCB;

    private DependencyGraph graph;

    /**
     * delay injected into a deliberately slow cache loader (concurrency tests)
     */
    private static final long SLOW_LOAD_MILLIS = 100L;

    /**
     * upper bound for waiting on the concurrent lookups
     */
    private static final long FUTURE_TIMEOUT_SECONDS = 20L;

    /**
     * number of dependents used by the scale test
     */
    private static final int LARGE_DEPENDENT_COUNT = 10_000;

    /**
     * Lets a single worker thread decide whether the cache loader shall fail.
     * Guava executes the {@code CacheLoader} inside the calling thread, therefore a thread
     * local is sufficient to mix successful and failing lookups on the very same graph.
     */
    private static final ThreadLocal<Boolean> LOADER_FAILS = new ThreadLocal<>();

    @Nested
    @DisplayName("getDependents - successful resolution of dependents")
    class SuccessfulResolution {

        @ParameterizedTest(name = "[{index}] node ''{0}'' exposes {1} direct dependents")
        @CsvSource({ "Patient, 2", "Observation, 1", "Orphan, 0" })
        @DisplayName("filters every dependency whose getDependency() is the requested node")
        void returnsFilteredDependentsInRegistrationOrder(final String nodeName, final int expectedSize) {
            final IDependencyNode patient = node("Patient");
            final IDependencyNode observation = node("Observation");
            final IDependencyNode orphan = node("Orphan");
            final IDependencyNode dependent = node("Dependent");
            final IDependency depA = dependencyOf(dependent, patient);
            final IDependency depB = dependencyOf(dependent, patient);
            final IDependency depC = dependencyOf(dependent, observation);
            final DependencyGraph localGraph = newGraph(List.of(patient, observation, orphan, dependent), List.of(depA, depB, depC));
            final IDependencyNode queriedNode = switch(nodeName) {
                case "Patient" ->
                    patient;
                case "Observation" ->
                    observation;
                default ->
                    orphan;
            };
            final ImmutableList<IDependency> result = localGraph.getDependents(queriedNode);
            assertNotNull(result);
            assertEquals(expectedSize, result.size());
            switch(nodeName) {
                // order == registration order
                case "Patient" ->
                    assertEquals(List.of(depA, depB), result);
                case "Observation" ->
                    assertEquals(List.of(depC), result);
                default ->
                    assertTrue(result.isEmpty());
            }
        }

        @Test
        @DisplayName("a graph without any dependency still answers every lookup with an empty list")
        void emptyDependencyListYieldsEmptyResult() {
            final IDependencyNode patient = node("Patient");
            final DependencyGraph localGraph = newGraph(List.of(patient), List.of());
            final ImmutableList<IDependency> result = localGraph.getDependents(patient);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("getDependents - caching behaviour")
    class CachingBehaviour {

        @Test
        @DisplayName("the computed list is cached and reused for repeated lookups of the same node")
        void cachesTheComputedDependents() {
            final IDependencyNode patient = node("Patient");
            final IDependency depA = dependencyOf(node("Dependent"), patient);
            final IDependency depB = dependencyOf(node("Dependent"), patient);
            final DependencyGraph localGraph = newGraph(List.of(patient), List.of(depA, depB));
            // ignore whatever the graph construction triggered
            clearInvocations(depA, depB);
            final ImmutableList<IDependency> first = localGraph.getDependents(patient);
            final ImmutableList<IDependency> second = localGraph.getDependents(patient);
            assertNotNull(first);
            assertEquals(2, first.size());
            // served from the LoadingCache
            assertSame(first, second);
            // the loader (i.e. the stream over all dependencies) ran exactly once
            verify(depA, times(1)).getDependency();
            verify(depB, times(1)).getDependency();
        }

        @Test
        @DisplayName("every node owns an independent cache entry")
        void cacheIsKeyedPerNode() {
            final IDependencyNode patient = node("Patient");
            final IDependencyNode observation = node("Observation");
            final IDependency depA = dependencyOf(node("Dependent"), patient);
            final IDependency depB = dependencyOf(node("Dependent"), observation);
            final DependencyGraph localGraph = newGraph(List.of(patient, observation), List.of(depA, depB));
            final ImmutableList<IDependency> firstPatient = localGraph.getDependents(patient);
            final ImmutableList<IDependency> firstObservation = localGraph.getDependents(observation);
            final ImmutableList<IDependency> secondPatient = localGraph.getDependents(patient);
            assertEquals(List.of(depA), firstPatient);
            assertEquals(List.of(depB), firstObservation);
            assertSame(firstPatient, secondPatient);
            assertNotSame(firstPatient, firstObservation);
        }
    }

    @Nested
    @DisplayName("getDependents - immutability of the returned collection")
    class ImmutableResult {

        @Test
        @DisplayName("the returned list cannot be modified and the graph state stays intact")
        void returnedListCannotBeModified() {
            final IDependencyNode patient = node("Patient");
            final IDependency depA = dependencyOf(node("Dependent"), patient);
            final DependencyGraph localGraph = newGraph(List.of(patient), List.of(depA));
            final ImmutableList<IDependency> result = localGraph.getDependents(patient);
            assertThrows(UnsupportedOperationException.class, () -> result.add(depA));
            assertThrows(UnsupportedOperationException.class, () -> result.remove(depA));
            assertThrows(UnsupportedOperationException.class, () -> result.set(0, depA));
            assertThrows(UnsupportedOperationException.class, () -> result.clear());
            // the cached state of the graph is untouched
            assertEquals(1, localGraph.getDependents(patient).size());
        }
    }

    @Nested
    @DisplayName("getDependents - error handling when loading fails")
    class LoadingFailures {

        @Test
        @DisplayName("a checked failure inside the cache loader degrades to an empty list")
        void checkedLoaderFailureReturnsEmptyList() {
            final IDependencyNode patient = node("Patient");
            final IDependency broken = dependencyOf(node("Dependent"), patient);
            final DependencyGraph localGraph = newGraph(List.of(patient), List.of(broken));
            makeDependencyFail(broken, new IOException("io failure"));
            final ImmutableList<IDependency> result = localGraph.getDependents(patient);
            // no exception escapes, the caller receives a safe fallback
            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(broken, times(1)).getDependency();
        }

        @Test
        @DisplayName("a failed load is not cached, therefore the failure repeats")
        void failedLoadIsNotCached() {
            final IDependencyNode patient = node("Patient");
            final IDependency broken = dependencyOf(node("Dependent"), patient);
            final DependencyGraph localGraph = newGraph(List.of(patient), List.of(broken));
            makeDependencyFail(broken, new IOException("io failure"));
            final ImmutableList<IDependency> first = localGraph.getDependents(patient);
            final ImmutableList<IDependency> second = localGraph.getDependents(patient);
            assertTrue(first.isEmpty());
            assertTrue(second.isEmpty());
            // nothing was cached on failure => the loader is attempted again
            verify(broken, times(2)).getDependency();
        }
    }

    @Nested
    @DisplayName("getDependents - invalid arguments")
    class InvalidArguments {

        @Test
        @DisplayName("a null node fails fast with a NullPointerException")
        void nullNodeThrowsNullPointerException() {
            clearInvocations(dependencyBA, dependencyCA, dependencyCB);
            final NullPointerException thrown = assertThrows(NullPointerException.class, () -> graph.getDependents(null));
            assertNotNull(thrown);
            // Guava rejects the null cache key before the loader is invoked
            verify(dependencyBA, never()).getDependency();
            verify(dependencyCA, never()).getDependency();
            verify(dependencyCB, never()).getDependency();
        }
    }

    @Nested
    @DisplayName("getDependents - node identity and equality semantics")
    class NodeIdentitySemantics {

        @Test
        @DisplayName("an equals()-equal node instance reuses the already cached entry")
        void equalNodeInstanceHitsTheSameCacheEntry() {
            final URI uri = URI.create(BASE_URI + "Patient");
            final IDependencyNode canonical = proxyNode(uri, NodeBehaviour.VALUE);
            final IDependencyNode copy = proxyNode(uri, NodeBehaviour.VALUE);
            assertNotSame(canonical, copy);
            assertEquals(canonical, copy);
            assertEquals(canonical.hashCode(), copy.hashCode());
            final IDependency depA = dependencyOf(node("Dependent"), canonical);
            final DependencyGraph localGraph = newGraph(List.of(canonical), List.of(depA));
            clearInvocations(depA);
            final ImmutableList<IDependency> first = localGraph.getDependents(canonical);
            final ImmutableList<IDependency> second = localGraph.getDependents(copy);
            assertEquals(1, first.size());
            // equals()-based cache key => identical cached instance
            assertSame(first, second);
            // loader ran at most once
            verify(depA, times(1)).getDependency();
        }

        @Test
        @DisplayName("the loader filters with == while the cache keys with equals() - documented divergence")
        void filteringUsesReferenceEquality() {
            final URI uri = URI.create(BASE_URI + "Patient");
            // deliberately inconsistent node: equals() is value based, hashCode() is identity based,
            // therefore both instances are "equal" nodes but occupy two distinct cache entries
            final IDependencyNode canonical = proxyNode(uri, NodeBehaviour.INCONSISTENT);
            final IDependencyNode copy = proxyNode(uri, NodeBehaviour.INCONSISTENT);
            assertEquals(canonical, copy);
            assertNotEquals(canonical.hashCode(), copy.hashCode());
            final IDependency depA = dependencyOf(node("Dependent"), copy);
            final DependencyGraph localGraph = newGraph(List.of(canonical, copy), List.of(depA));
            // the loader compares with == : only the instance used while building the graph matches
            final ImmutableList<IDependency> forCanonical = localGraph.getDependents(canonical);
            final ImmutableList<IDependency> forCopy = localGraph.getDependents(copy);
            assertTrue(forCanonical.isEmpty());
            assertEquals(1, forCopy.size());
            assertSame(depA, forCopy.get(0));
            assertNotEquals(forCanonical, forCopy);
        }

        @Test
        @DisplayName("nodes with different resource URIs resolve independently")
        void differentUrisResolveIndependently() {
            final IDependencyNode patient = node("Patient");
            final IDependencyNode observation = node("Observation");
            final IDependency depA = dependencyOf(node("Dependent"), patient);
            final IDependency depB = dependencyOf(node("Dependent"), observation);
            final DependencyGraph localGraph = newGraph(List.of(patient, observation), List.of(depA, depB));
            assertEquals(List.of(depA), localGraph.getDependents(patient));
            assertEquals(List.of(depB), localGraph.getDependents(observation));
        }

        @Test
        @DisplayName("a degenerate node without a resource URI is handled gracefully")
        void nodeWithoutResourceUri() {
            final IDependencyNode degenerate = node("Degenerate");
            lenient().when(degenerate.getResourceURI()).thenReturn(null);
            final DependencyGraph localGraph = newGraph(List.of(degenerate), List.of());
            final ImmutableList<IDependency> result = localGraph.getDependents(degenerate);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("getDependents - exceptions that escape the catch(ExecutionException) block")
    class EscapingExceptions {

        @Test
        @DisplayName("an unchecked failure of the loader is not swallowed by the catch block")
        void uncheckedLoaderFailurePropagatesToTheCaller() {
            final IDependencyNode patient = node("Patient");
            final IDependency broken = dependencyOf(node("Dependent"), patient);
            final DependencyGraph localGraph = newGraph(List.of(patient), List.of(broken));
            makeDependencyFail(broken, new DependencyResolutionException("resolution failed"));
            final Throwable thrown = assertThrows(Throwable.class, () -> localGraph.getDependents(patient));
            assertTrue(carriesCauseOrSelf(thrown, DependencyResolutionException.class), "expected the unchecked failure (possibly wrapped) to escape, but got: " + thrown);
            assertFalse(carriesCauseOrSelf(thrown, IOException.class), "an unchecked failure must not be reported as a checked ExecutionException");
        }

        @Test
        @DisplayName("an Error raised inside the loader is reported as an execution error")
        void errorRaisedInsideTheLoaderPropagates() {
            final IDependencyNode patient = node("Patient");
            final IDependency broken = dependencyOf(node("Dependent"), patient);
            final DependencyGraph localGraph = newGraph(List.of(patient), List.of(broken));
            makeDependencyFail(broken, new AssertionError("loader blew up"));
            final Throwable thrown = assertThrows(Throwable.class, () -> localGraph.getDependents(patient));
            assertTrue(carriesCauseOrSelf(thrown, AssertionError.class), "expected the Error (or a wrapper carrying it) to escape, but got: " + thrown);
            assertFalse(carriesCauseOrSelf(thrown, IOException.class), "no graceful fallback list is produced for Errors");
        }

        @Test
        @DisplayName("only checked loader failures are wrapped into an ExecutionException and recovered from")
        void checkedLoaderFailureIsTheOnlyRecoveredCase() {
            final IDependencyNode patient = node("Patient");
            final IDependency broken = dependencyOf(node("Dependent"), patient);
            final DependencyGraph localGraph = newGraph(List.of(patient), List.of(broken));
            makeDependencyFail(broken, new IOException("io failure"));
            final ImmutableList<IDependency> result = localGraph.getDependents(patient);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("getDependents - failures during cache-key evaluation and inside the error handler")
    class CacheKeyAndErrorHandlerFailures {

        @Test
        @DisplayName("a failure while hashing the cache key propagates before the loader runs")
        void hashCodeFailurePropagates() {
            final IDependencyNode brokenHashNode = proxyNode(URI.create(BASE_URI + "Patient"), NodeBehaviour.BROKEN_HASH_CODE);
            final IDependency depA = dependencyOf(node("Dependent"), node("Patient"));
            final DependencyGraph localGraph = newGraph(List.of(node("Patient")), List.of(depA));
            clearInvocations(depA);
            final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> localGraph.getDependents(brokenHashNode));
            assertEquals("bad hash", thrown.getMessage());
            // the loader was never invoked
            verify(depA, never()).getDependency();
        }

        @Test
        @DisplayName("a failure while comparing cache keys propagates to the caller")
        void equalsFailurePropagates() {
            final URI uri = URI.create(BASE_URI + "Patient");
            final IDependencyNode storedKey = proxyNode(uri, NodeBehaviour.BROKEN_EQUALS);
            // same hash => key comparison
            final IDependencyNode twin = proxyNode(uri, NodeBehaviour.VALUE);
            final IDependency depA = dependencyOf(node("Dependent"), storedKey);
            final DependencyGraph localGraph = newGraph(List.of(storedKey), List.of(depA));
            // first lookup stores the misbehaving node as cache key
            assertEquals(1, localGraph.getDependents(storedKey).size());
            // the second lookup collides on the hash and therefore compares the keys via equals()
            final UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> localGraph.getDependents(twin));
            assertEquals("no equals", thrown.getMessage());
        }

        @Test
        @DisplayName("a misbehaving getResourceURI() turns the graceful fallback into a propagated exception")
        void failingResourceUriInsideTheCatchBlockPropagates() {
            final IDependencyNode brokenUriNode = node("BrokenUri");
            final IDependency broken = dependencyOf(node("Dependent"), brokenUriNode);
            final DependencyGraph localGraph = newGraph(List.of(brokenUriNode), List.of(broken));
            // only now the node starts misbehaving - the graph construction stays unaffected
            lenient().when(brokenUriNode.getResourceURI()).thenThrow(new IllegalStateException("no uri"));
            makeDependencyFail(broken, new IOException("io failure"));
            final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> localGraph.getDependents(brokenUriNode));
            assertEquals("no uri", thrown.getMessage());
        }

        @Test
        @DisplayName("logging a node without a resource URI must not break the empty-list fallback")
        void failingLoaderWithNodeWithoutResourceUriStillReturnsEmptyList() {
            final IDependencyNode nullUriNode = node("NullUri");
            lenient().when(nullUriNode.getResourceURI()).thenReturn(null);
            final IDependency broken = dependencyOf(node("Dependent"), nullUriNode);
            final DependencyGraph localGraph = newGraph(List.of(nullUriNode), List.of(broken));
            makeDependencyFail(broken, new IOException("io failure"));
            final ImmutableList<IDependency> result = localGraph.getDependents(nullUriNode);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("getDependents - duplicate and self-referential dependency entries")
    class DuplicateAndSelfReferentialEntries {

        @Test
        @DisplayName("the very same dependency registered twice is returned twice")
        void duplicateRegistrationsArePreserved() {
            final IDependencyNode patient = node("Patient");
            final IDependency depA = dependencyOf(node("Dependent"), patient);
            final DependencyGraph localGraph = newGraph(List.of(patient), List.of(depA, depA));
            final ImmutableList<IDependency> result = localGraph.getDependents(patient);
            assertEquals(2, result.size());
            assertSame(depA, result.get(0));
            assertSame(depA, result.get(1));
        }

        @Test
        @DisplayName("semantically equal but distinct dependencies are not merged")
        void semanticallyEqualButDistinctDependenciesAreNotMerged() {
            final IDependencyNode patient = node("Patient");
            final IDependencyNode dependent = node("Dependent");
            final IDependency depA = dependencyOf(dependent, patient);
            // distinct instance, same content
            final IDependency depC = dependencyOf(dependent, patient);
            assertNotSame(depA, depC);
            final DependencyGraph localGraph = newGraph(List.of(patient), List.of(depA, depC));
            final ImmutableList<IDependency> result = localGraph.getDependents(patient);
            assertEquals(2, result.size());
            assertSame(depA, result.get(0));
            assertSame(depC, result.get(1));
        }

        @Test
        @DisplayName("a self-referencing dependency is returned exactly once without recursion")
        void selfReferencingDependencyIsReturnedExactlyOnce() {
            final IDependencyNode selfReferencing = node("Self");
            final IDependency depSelf = dependencyOf(selfReferencing, selfReferencing);
            final DependencyGraph localGraph = newGraph(List.of(selfReferencing), List.of(depSelf));
            final ImmutableList<IDependency> result = localGraph.getDependents(selfReferencing);
            assertEquals(1, result.size());
            assertSame(depSelf, result.get(0));
        }
    }

    @Nested
    @DisplayName("getDependents - concurrent access to the shared LoadingCache")
    class ConcurrentAccess {

        @Test
        @DisplayName("ten threads querying the same node trigger exactly one load")
        void concurrentLookupsOfTheSameKeyTriggerASingleLoad() throws Exception {
            final IDependencyNode patient = node("Patient");
            final AtomicInteger evaluations = new AtomicInteger();
            final IDependency depA = slowDependency(patient, evaluations);
            final IDependency depB = slowDependency(patient, evaluations);
            final DependencyGraph localGraph = newGraph(List.of(patient), List.of(depA, depB));
            // ignore anything triggered while building the graph
            evaluations.set(0);
            final int threadCount = 10;
            final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
            final CountDownLatch startGate = new CountDownLatch(1);
            final List<Future<ImmutableList<IDependency>>> futures = new ArrayList<>();
            try {
                for (int index = 0; index < threadCount; index++) {
                    futures.add(pool.submit(() -> {
                        startGate.await();
                        return localGraph.getDependents(patient);
                    }));
                }
                startGate.countDown();
                ImmutableList<IDependency> reference = null;
                for (final Future<ImmutableList<IDependency>> future : futures) {
                    final ImmutableList<IDependency> result = future.get(FUTURE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    assertNotNull(result);
                    assertEquals(2, result.size());
                    if (reference == null) {
                        reference = result;
                    } else {
                        // served from the cache - same instance
                        assertSame(reference, result);
                    }
                }
            } finally {
                pool.shutdownNow();
            }
            // two dependencies were inspected => the loader ran exactly once
            assertEquals(2, evaluations.get());
        }

        @Test
        @DisplayName("healthy and failing nodes can be queried concurrently without interference")
        void concurrentMixOfHealthyAndFailingNodes() throws Exception {
            final IDependencyNode healthyOne = node("HealthyOne");
            final IDependencyNode healthyTwo = node("HealthyTwo");
            final IDependencyNode failing = node("Failing");
            final IDependency depHealthyOne = dependencyOf(node("Dependent"), healthyOne);
            final IDependency depHealthyTwo = dependencyOf(node("Dependent"), healthyTwo);
            final IDependency poisonous = dependencyOf(node("Dependent"), failing);
            final DependencyGraph localGraph = newGraph(List.of(healthyOne, healthyTwo, failing), List.of(depHealthyOne, depHealthyTwo, poisonous));
            // the loader scans ALL dependencies, therefore a thread local decides per worker thread
            // whether the scan of the poisonous dependency fails or not
            lenient().when(poisonous.getDependency()).thenAnswer(invocation -> {
                if (Boolean.TRUE.equals(LOADER_FAILS.get())) {
                    throw new IOException("dependents cannot be determined");
                }
                return failing;
            });
            final int threadCount = 8;
            final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
            final CountDownLatch startGate = new CountDownLatch(1);
            final List<Future<ImmutableList<IDependency>>> futures = new ArrayList<>();
            try {
                for (int index = 0; index < threadCount; index++) {
                    final int workerIndex = index;
                    futures.add(pool.submit(() -> {
                        startGate.await();
                        LOADER_FAILS.set(workerIndex % 2 != 0);
                        try {
                            return localGraph.getDependents(workerIndex % 2 == 0 ? healthyOne : failing);
                        } finally {
                            LOADER_FAILS.remove();
                        }
                    }));
                }
                startGate.countDown();
                for (int index = 0; index < futures.size(); index++) {
                    final ImmutableList<IDependency> result = futures.get(index).get(FUTURE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    assertNotNull(result);
                    if (index % 2 == 0) {
                        assertEquals(List.of(depHealthyOne), result);
                    } else {
                        // graceful degradation, no exception escaped
                        assertTrue(result.isEmpty());
                    }
                }
            } finally {
                pool.shutdownNow();
            }
            verify(depHealthyTwo, atLeastOnce()).getDependency();
        }

        @Test
        @DisplayName("a slow load of one node does not serialise lookups of unrelated nodes")
        void unrelatedKeysDoNotBlockEachOther() throws Exception {
            final IDependencyNode patient = node("Patient");
            final IDependencyNode observation = node("Observation");
            final AtomicInteger evaluations = new AtomicInteger();
            final IDependency depA = slowDependency(patient, evaluations);
            final IDependency depB = dependencyOf(node("Dependent"), observation);
            final DependencyGraph localGraph = newGraph(List.of(patient, observation), List.of(depA, depB));
            evaluations.set(0);
            final ExecutorService pool = Executors.newFixedThreadPool(2);
            final CountDownLatch startGate = new CountDownLatch(1);
            try {
                final Future<ImmutableList<IDependency>> slowLookup = pool.submit(() -> {
                    startGate.await();
                    return localGraph.getDependents(patient);
                });
                final Future<ImmutableList<IDependency>> fastLookup = pool.submit(() -> {
                    startGate.await();
                    return localGraph.getDependents(observation);
                });
                startGate.countDown();
                assertEquals(List.of(depA), slowLookup.get(FUTURE_TIMEOUT_SECONDS, TimeUnit.SECONDS));
                assertEquals(List.of(depB), fastLookup.get(FUTURE_TIMEOUT_SECONDS, TimeUnit.SECONDS));
            } finally {
                pool.shutdownNow();
            }
        }
    }

    @Nested
    @DisplayName("getDependents - scale and ordering of large dependent sets")
    class ScaleAndOrdering {

        @Test
        @DisplayName("materialises 10,000 dependents eagerly and in registration order")
        void materialisesLargeDependentSets() {
            final IDependencyNode patient = proxyNode("Patient");
            final IDependencyNode other = proxyNode("Other");
            final IDependencyNode sharedDependent = proxyNode("Shared dependent");
            final List<IDependency> dependencies = new ArrayList<>(LARGE_DEPENDENT_COUNT + 1);
            for (int index = 0; index < LARGE_DEPENDENT_COUNT; index++) {
                dependencies.add(proxyDependency(sharedDependent, patient));
            }
            dependencies.add(proxyDependency(sharedDependent, other));
            final DependencyGraph localGraph = newGraph(List.of(patient, other), dependencies);
            final ImmutableList<IDependency> patientDependents = localGraph.getDependents(patient);
            assertEquals(LARGE_DEPENDENT_COUNT, patientDependents.size());
            for (int index = 0; index < LARGE_DEPENDENT_COUNT; index++) {
                assertSame(dependencies.get(index), patientDependents.get(index));
            }
            final ImmutableList<IDependency> otherDependents = localGraph.getDependents(other);
            assertEquals(1, otherDependents.size());
            assertSame(dependencies.get(LARGE_DEPENDENT_COUNT), otherDependents.get(0));
        }
    }

    @Nested
    @DisplayName("getDependents - caching of empty results")
    class EmptyResultCaching {

        @Test
        @DisplayName("an empty dependent list is a valid cached value and is not recomputed")
        void emptyDependentListIsCached() {
            final IDependencyNode dependent = node("Dependent");
            final IDependencyNode observation = node("Observation");
            final IDependencyNode patient = node("Patient");
            final IDependency depA = dependencyOf(dependent, observation);
            final DependencyGraph localGraph = newGraph(List.of(dependent, observation, patient), List.of(depA));
            clearInvocations(depA);
            final ImmutableList<IDependency> first = localGraph.getDependents(patient);
            final ImmutableList<IDependency> second = localGraph.getDependents(patient);
            final ImmutableList<IDependency> third = localGraph.getDependents(patient);
            assertTrue(first.isEmpty());
            assertNotNull(second);
            assertNotNull(third);
            assertSame(first, second);
            assertSame(first, third);
            // the counting loader was evaluated exactly once
            verify(depA, times(1)).getDependency();
        }
    }

    /**
     * Test-local unchecked exception used to simulate a failing dependency resolution.
     */
    static final class DependencyResolutionException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        DependencyResolutionException(final String message) {
            super(message);
        }
    }

    /**
     * {@link InvocationHandler} implementing the {@link NodeBehaviour} strategies.
     */
    private static final class NodeInvocationHandler implements InvocationHandler {

        private final URI resourceUri;

//         private final NodeBehaviour behaviour;

//         private NodeInvocationHandler(final URI resourceUri, final NodeBehaviour behaviour) {
            this.resourceUri = resourceUri;
            this.behaviour = behaviour;
        }

        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] args) throws Throwable {
            return switch(method.getName()) {
                case "getResourceURI" ->
                    resourceUri;
                case "hashCode" ->
                    hashCodeOf(proxy);
                case "equals" ->
                    equalsTo(proxy, args);
                case "toString" ->
                    "testNode[" + resourceUri + "]";
                default ->
                    defaultValue(method.getReturnType());
            };
        }

        private int hashCodeOf(final Object proxy) {
            if (behaviour == NodeBehaviour.BROKEN_HASH_CODE) {
                throw new IllegalStateException("bad hash");
            }
            if (behaviour == NodeBehaviour.VALUE || behaviour == NodeBehaviour.BROKEN_EQUALS) {
                return Objects.hashCode(resourceUri);
            }
            return System.identityHashCode(proxy);
        }

        private boolean equalsTo(final Object proxy, final Object[] args) {
            if (behaviour == NodeBehaviour.BROKEN_EQUALS) {
                throw new UnsupportedOperationException("no equals");
            }
            final Object other = (args == null || args.length == 0) ? null : args[0];
            if (behaviour == NodeBehaviour.VALUE || behaviour == NodeBehaviour.INCONSISTENT) {
                return other instanceof IDependencyNode && resourceUri.equals(((IDependencyNode) other).getResourceURI());
            }
            return proxy == other;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        nodeA = mockNode("A");
        nodeB = mockNode("B");
        nodeC = mockNode("C");
        unknownNode = mockNode("unrelated");
        dependencyBA = mockDependency(nodeB, nodeA);
        dependencyCA = mockDependency(nodeC, nodeA);
        dependencyCB = mockDependency(nodeC, nodeB);
        graph = new DependencyGraph(List.of(nodeA, nodeB, nodeC), List.of(dependencyBA, dependencyCA, dependencyCB));
    }

    @AfterEach
    void teardownAfterEach() {
        graph = null;
        dependencyBA = null;
        dependencyCA = null;
        dependencyCB = null;
        nodeA = null;
        nodeB = null;
        nodeC = null;
        unknownNode = null;
        LOADER_FAILS.remove();
    }

    private IDependencyNode mockNode(final String name) {
        final var node = mock(IDependencyNode.class, "node " + name);
        lenient().when(node.getResourceURI()).thenReturn(URI.create(BASE_URI + name));
        return node;
    }

    private IDependency mockDependency(final IDependencyNode dependentNode, final IDependencyNode dependencyNode) {
        final var dep = mock(IDependency.class, "dependency " + dependentNode + " -> " + dependencyNode);
        lenient().when(dep.getDependent()).thenReturn(dependentNode);
        lenient().when(dep.getDependency()).thenReturn(dependencyNode);
        return dep;
    }

    /**
     * Single creation point of the object under test.
     */
    private DependencyGraph newGraph(final List<IDependencyNode> nodes, final List<IDependency> dependencies) {
        return new DependencyGraph(nodes, dependencies);
    }

    /**
     * Convenience alias for a mocked node with a resource URI below {@link #BASE_URI}.
     */
    private IDependencyNode node(final String name) {
        return mockNode(name);
    }

    /**
     * Convenience alias for a mocked dependency {@code dependentNode -> dependencyNode}.
     */
    private IDependency dependencyOf(final IDependencyNode dependentNode, final IDependencyNode dependencyNode) {
        return mockDependency(dependentNode, dependencyNode);
    }

    /**
     * Makes the cache loader fail with the given throwable. The failure is installed after the
     * graph has been constructed so that a potentially eager graph construction is unaffected.
     */
    private void makeDependencyFail(final IDependency dependency, final Throwable failure) {
        lenient().when(dependency.getDependency()).thenAnswer(invocation -> {
            throw failure;
        });
        clearInvocations(dependency);
    }

    /**
     * A dependency that slows the cache loader down and counts every evaluation.
     */
    private IDependency slowDependency(final IDependencyNode dependencyNode, final AtomicInteger evaluations) {
        final IDependency dependency = mock(IDependency.class, "slow dependency");
        lenient().when(dependency.getDependency()).thenAnswer(invocation -> {
            evaluations.incrementAndGet();
            Thread.sleep(SLOW_LOAD_MILLIS);
            return dependencyNode;
        });
        return dependency;
    }

    /**
     * Checks whether {@code thrown} is the expected throwable itself or carries it as (nested) cause.
     * This keeps the assertions robust w.r.t. the way Guava reports loader failures.
     */
    private static boolean carriesCauseOrSelf(final Throwable thrown, final Class<? extends Throwable> expected) {
        Throwable current = thrown;
        while (current != null) {
            if (expected.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    /**
     * Creates a lightweight {@link IDependency} via a dynamic proxy - used for the scale test
     * where thousands of dependency instances are required.
     */
    private static IDependency proxyDependency(final IDependencyNode dependentNode, final IDependencyNode dependencyNode) {
        final InvocationHandler handler = (proxy, method, args) -> switch(method.getName()) {
            case "getDependency" ->
                dependencyNode;
            case "getDependent" ->
                dependentNode;
            case "toString" ->
                "proxyDependency[" + dependencyNode + "]";
            case "hashCode" ->
                System.identityHashCode(proxy);
            case "equals" ->
                proxy == (args == null || args.length == 0 ? null : args[0]);
            default ->
                defaultValue(method.getReturnType());
        };
        return (IDependency) Proxy.newProxyInstance(DependencyGraph_getDependents_Test.class.getClassLoader(), new Class<?>[] { IDependency.class }, handler);
    }

    /**
     * Creates a {@link IDependencyNode} whose {@code equals()}, {@code hashCode()} and
     * {@code getResourceURI()} behaviour can be tailored individually.
     */
//     private static IDependencyNode proxyNode(final URI resourceUri, final NodeBehaviour behaviour) {
//         return proxyNode(URI.create(BASE_URI + name), NodeBehaviour.IDENTITY);
//     }

    private static IDependencyNode proxyNode(final String name) {
        return proxyNode(URI.create(BASE_URI + name), NodeBehaviour.IDENTITY);
    }

    /**
     * Default value of a primitive return type (objects are represented by {@code null}).
     */
    private static Object defaultValue(final Class<?> returnType) {
        if (returnType == int.class) {
            return 0;
        }
        if (returnType == long.class) {
            return 0L;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == double.class) {
            return 0d;
        }
        if (returnType == float.class) {
            return 0f;
        }
        if (returnType == short.class) {
            return (short) 0;
        }
        if (returnType == byte.class) {
            return (byte) 0;
        }
        if (returnType == char.class) {
            return (char) 0;
        }
        return null;
    }

    @Test
    void test_GetDependents_ReturnsAllDirectDependents() {
        final ImmutableList<IDependency> result = graph.getDependents(nodeA);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(dependencyBA));
        assertTrue(result.contains(dependencyCA));
        assertFalse(result.contains(dependencyCB));
    }

    @Test
    void test_GetDependents_ReturnsSingleDependent() {
        final ImmutableList<IDependency> result = graph.getDependents(nodeB);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertSame(dependencyCB, result.get(0));
    }

    @Test
    void test_GetDependents_ReturnsEmptyList_ForNodeWithoutDependents() {
        final ImmutableList<IDependency> result = graph.getDependents(nodeC);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void test_GetDependents_ReturnsEmptyList_ForNodeOutsideOfTheGraph() {
        final ImmutableList<IDependency> result = graph.getDependents(unknownNode);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void test_GetDependents_ReturnsEmptyList_ForEmptyGraph() {
        // boundary case: the graph does not contain any dependency at all
        final DependencyGraph emptyGraph = newGraph(List.of(), List.of());
        final ImmutableList<IDependency> result = emptyGraph.getDependents(nodeA);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void test_GetDependents_ReturnsImmutableList() {
        final ImmutableList<IDependency> result = graph.getDependents(nodeA);
        assertThrows(UnsupportedOperationException.class, () -> result.add(dependencyCB));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(dependencyBA));
    }

    @Test
    void test_GetDependents_ResultIsCached() {
        final ImmutableList<IDependency> first = graph.getDependents(nodeA);
        final ImmutableList<IDependency> second = graph.getDependents(nodeA);
        assertNotNull(first);
        assertSame(first, second);
    }

    @Test
    void test_GetDependents_QueriesEveryKnownDependency() {
        graph.getDependents(nodeA);
        verify(dependencyBA, atLeastOnce()).getDependency();
        verify(dependencyCA, atLeastOnce()).getDependency();
        verify(dependencyCB, atLeastOnce()).getDependency();
    }

    @Test
    void test_GetDependents_IsIndependentForDifferentNodes() {
        final ImmutableList<IDependency> dependentsOfA = graph.getDependents(nodeA);
        final ImmutableList<IDependency> dependentsOfB = graph.getDependents(nodeB);
        final ImmutableList<IDependency> dependentsOfC = graph.getDependents(nodeC);
        assertEquals(2, dependentsOfA.size());
        assertEquals(1, dependentsOfB.size());
        assertTrue(dependentsOfC.isEmpty());
        assertFalse(dependentsOfA.contains(dependencyCB));
        assertFalse(dependentsOfB.contains(dependencyBA));
    }

    @Test
    void test_GetDependents_IsConsistentWithGetDependencies() {
        final ImmutableList<IDependency> allDependencies = graph.getDependencies();
        assertEquals(3, allDependencies.size());
        for (final IDependencyNode node : List.of(nodeA, nodeB, nodeC)) {
            final ImmutableList<IDependency> dependents = graph.getDependents(node);
            for (final IDependency dependency : dependents) {
                assertTrue(allDependencies.contains(dependency));
                assertSame(node, dependency.getDependency());
            }
        }
    }
}