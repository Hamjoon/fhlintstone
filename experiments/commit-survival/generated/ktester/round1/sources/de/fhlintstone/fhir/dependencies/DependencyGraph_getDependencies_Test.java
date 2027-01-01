/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License DependencyGraph_getDependencies_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.fhir.dependencies;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.net.URI;
import java.util.ArrayList;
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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.lenient;
import java.util.AbstractList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.function.ThrowingSupplier;

@ExtendWith(MockitoExtension.class)
class DependencyGraph_getDependencies_Test {

    /**
     * fixtures (nodes)
     */
    private IDependencyNode node1;

    private IDependencyNode node2;

    private IDependencyNode node3;

    /**
     * fixtures (dependencies)
     */
    private IDependency dep1;

    private IDependency dep2;

    private IDependency dep3;

    /**
     * input collections handed over to the constructor
     */
    private List<IDependencyNode> nodes;

    private List<IDependency> dependencies;

    /**
     * the object under test
     */
    private DependencyGraph graph;

    /**
     * number of dependencies used by the "large input" boundary test
     */
    private static final int LARGE_DEPENDENCY_COUNT = 10_000;

    /**
     * number of reader threads used by the concurrency test
     */
    private static final int CONCURRENT_READER_COUNT = 8;

    /**
     * number of reads performed by every reader thread of the concurrency test
     */
    private static final int CONCURRENT_READS_PER_THREAD = 10_000;

    @Nested
    @DisplayName("getDependencies() - basic return value of the injected dependency collection")
    class BasicReturnValueTests {

        @Test
        @DisplayName("exposes the injected collection with size and order preserved")
        void test_ReturnsInjectedDependenciesInInjectionOrder() {
            // given: the dependencies must reference nodes that are part of the node list,
            //        otherwise DependencyGraph#checkConsistency() rejects the construction
            final IDependencyNode injectionNodeA = mockNodeWithRealUri("injectionA");
            final IDependencyNode injectionNodeB = mockNodeWithRealUri("injectionB");
            final IDependency dependencyA = lenientDependency(injectionNodeA, injectionNodeB);
            final IDependency dependencyB = lenientDependency(injectionNodeB, injectionNodeA);
            final List<IDependency> injected = List.of(dependencyA, dependencyB);
            final DependencyGraph graphUnderTest = new DependencyGraph(List.of(injectionNodeA, injectionNodeB), injected);
            // when
            final ImmutableList<IDependency> result = graphUnderTest.getDependencies();
            // then
            assertNotNull(result);
            assertEquals(2, result.size());
            assertSame(dependencyA, result.get(0));
            assertSame(dependencyB, result.get(1));
            assertEquals(injected, result);
        }

        @Test
        @DisplayName("returns a non-null, empty list if the graph holds no dependencies")
        void test_ReturnsNonNullEmptyListForEmptyGraph() {
            // given
            final DependencyGraph emptyGraph = new DependencyGraph(List.of(), List.of());
            // when
            final ImmutableList<IDependency> result = emptyGraph.getDependencies();
            // then
            assertNotNull(result);
            assertTrue(result.isEmpty());
            assertEquals(0, result.size());
        }

        @Test
        @DisplayName("returns the raw dependencies without filtering or transforming their content")
        void test_ContentOfTheDependenciesIsNotTransformed() {
            // given: three dependencies with different structural roles
            final IDependencyNode originNode = mockNodeWithRealUri("origin");
            final IDependencyNode profileNode = mockNodeWithRealUri("profile");
            final IDependencyNode resourceTypeNode = mockNodeWithRealUri("resourceType");
            final IDependency dependencyWithOriginStructure = lenientDependency(originNode, profileNode);
            final IDependency dependencyWithOriginProfile = lenientDependency(profileNode, resourceTypeNode);
            final IDependency dependencyWithOriginResourceType = lenientDependency(resourceTypeNode, originNode);
            final DependencyGraph graphUnderTest = new DependencyGraph(List.of(originNode, profileNode, resourceTypeNode), List.of(dependencyWithOriginStructure, dependencyWithOriginProfile, dependencyWithOriginResourceType));
            // when
            final ImmutableList<IDependency> result = graphUnderTest.getDependencies();
            // then: no element is dropped, added or replaced ...
            assertEquals(3, result.size());
            assertSame(dependencyWithOriginStructure, result.get(0));
            assertSame(dependencyWithOriginProfile, result.get(1));
            assertSame(dependencyWithOriginResourceType, result.get(2));
            // ... and the semantic content of every dependency is untouched
            assertSame(originNode, result.get(0).getDependent());
            assertSame(profileNode, result.get(0).getDependency());
            assertSame(profileNode, result.get(1).getDependent());
            assertSame(resourceTypeNode, result.get(1).getDependency());
            assertSame(resourceTypeNode, result.get(2).getDependent());
            assertSame(originNode, result.get(2).getDependency());
        }

        @Test
        @DisplayName("a null dependency collection is rejected, therefore getDependencies() can never return null")
        void test_NullDependencyCollectionIsRejected() {
            // when / then: Guava's copy semantics (checkNotNull / ImmutableList.copyOf) reject null
            assertThrows(NullPointerException.class, () -> new DependencyGraph(nodes, null));
        }
    }

    @Nested
    @DisplayName("getDependencies() - immutability of the returned list")
    class ImmutableReturnedListTests {

        @ParameterizedTest(name = "mutation ''{0}'' is rejected")
        @ValueSource(strings = { "add", "set", "remove", "removeIf", "clear", "sort" })
        void test_AllMutationAttemptsAreRejected(String mutation) {
            // given
            final IDependency extraDependency = mock(IDependency.class, "extraDependency");
            final DependencyGraph graphUnderTest = new DependencyGraph(nodes, List.of(dep1, dep2));
            final ImmutableList<IDependency> returned = graphUnderTest.getDependencies();
            // when / then: every mutating operation blows up ...
            assertThrows(UnsupportedOperationException.class, () -> applyMutation(returned, mutation, extraDependency));
            // ... and the internal state of the graph is untouched afterwards
            assertEquals(2, returned.size());
            assertSame(dep1, returned.get(0));
            assertSame(dep2, returned.get(1));
        }

        private void applyMutation(ImmutableList<IDependency> list, String mutation, IDependency extra) {
            switch(mutation) {
                case "add":
                    list.add(extra);
                    break;
                case "set":
                    list.set(0, extra);
                    break;
                case "remove":
                    list.remove(extra);
                    break;
                case "removeIf":
                    list.removeIf(element -> true);
                    break;
                case "clear":
                    list.clear();
                    break;
                case "sort":
                    list.sort((first, second) -> 0);
                    break;
                default:
                    throw new IllegalArgumentException("unknown mutation '" + mutation + "'");
            }
        }
    }

    @Nested
    @DisplayName("getDependencies() - interaction with equals/hashCode of DependencyGraph")
    class EqualityContractTests {

        @Test
        @DisplayName("graphs holding equal dependency lists are equal and share the hash code")
        void test_EqualDependencyListsProduceEqualGraphs() {
            // given
            final List<IDependency> shared = List.of(dep1, dep2);
            final DependencyGraph graph1 = new DependencyGraph(nodes, shared);
            final DependencyGraph graph2 = new DependencyGraph(nodes, shared);
            // when
            final boolean listsEqual = graph1.getDependencies().equals(graph2.getDependencies());
            // then
            assertTrue(listsEqual);
            assertEquals(graph1, graph2);
            assertEquals(graph1.hashCode(), graph2.hashCode());
        }

        @Test
        @DisplayName("graphs holding different dependency lists are not equal")
        void test_DifferentDependencyListsProduceUnequalGraphs() {
            // given
            final DependencyGraph graph1 = new DependencyGraph(nodes, List.of(dep1));
            final DependencyGraph graph2 = new DependencyGraph(nodes, List.of(dep2));
            // when / then
            assertFalse(graph1.getDependencies().equals(graph2.getDependencies()));
            assertNotEquals(graph1, graph2);
        }
    }

    @Nested
    @DisplayName("getDependencies() - identity and repeatability of the returned instance")
    class IdentityAndRepeatabilityTests {

        @Test
        @DisplayName("successive invocations return the very same object reference")
        void test_SameInstanceIsReturnedOnEveryCall() {
            // when
            final ImmutableList<IDependency> first = graph.getDependencies();
            final ImmutableList<IDependency> second = graph.getDependencies();
            // then: no defensive copy is created per call
            assertSame(first, second);
        }

        @Test
        @DisplayName("1000 consecutive invocations always deliver the same deterministic result")
        void test_ThousandInvocationsAreIdempotent() {
            // given
            final ImmutableList<IDependency> first = graph.getDependencies();
            final int expectedHash = first.hashCode();
            // when / then
            for (int invocation = 0; invocation < 1000; invocation++) {
                final ImmutableList<IDependency> current = graph.getDependencies();
                assertNotNull(current);
                assertSame(first, current);
                assertEquals(3, current.size());
                assertEquals(expectedHash, current.hashCode());
                assertEquals(List.of(dep1, dep2, dep3), current);
            }
        }

        @Test
        @DisplayName("unrelated read operations do not mutate the exposed dependency collection")
        void test_UnrelatedReadOperationsDoNotChangeTheDependencyList() {
            // given
            final ImmutableList<IDependency> before = graph.getDependencies();
            final int hashBefore = before.hashCode();
            // when: other read operations of the IDependencyGraph contract are invoked
            invokeQuietly(() -> graph.getNodes());
            invokeQuietly(() -> graph.getNode(node1.getResourceURI()));
            invokeQuietly(() -> graph.getDependents(node1));
            // then: the dependency collection is unchanged
            assertEquals(hashBefore, graph.getDependencies().hashCode());
            assertSame(before, graph.getDependencies());
            assertEquals(3, graph.getDependencies().size());
        }
    }

    @Nested
    @DisplayName("getDependencies() - boundary sizes and content edge cases")
    class BoundarySizeTests {

        @Test
        @DisplayName("a single element graph is returned verbatim")
        void test_SingleElementGraph() {
            // given
            final DependencyGraph singleGraph = new DependencyGraph(List.of(node1, node2), List.of(dep1));
            // when
            final ImmutableList<IDependency> result = singleGraph.getDependencies();
            // then
            assertNotNull(result);
            assertEquals(1, result.size());
            assertSame(dep1, result.get(0));
        }

        @Test
        @DisplayName("a realistically large dependency set is returned completely and in order")
        void test_LargeDependencySetIsReturnedCompletely() {
            // given: LARGE_DEPENDENCY_COUNT distinct dependencies, all attached to node1 -> node2
            final List<IDependency> large = new ArrayList<>(LARGE_DEPENDENCY_COUNT);
            for (int index = 0; index < LARGE_DEPENDENCY_COUNT; index++) {
                large.add(lenientDependency(node1, node2));
            }
            final DependencyGraph largeGraph = new DependencyGraph(List.of(node1, node2), large);
            // when
            final ImmutableList<IDependency> result = largeGraph.getDependencies();
            // then: no truncation, no reordering
            assertEquals(LARGE_DEPENDENCY_COUNT, result.size());
            for (int index = 0; index < LARGE_DEPENDENCY_COUNT; index++) {
                assertSame(large.get(index), result.get(index));
            }
        }

        @Test
        @DisplayName("duplicate dependencies are neither removed nor de-duplicated")
        void test_DuplicatesArePreserved() {
            // given
            final List<IDependency> withDuplicates = List.of(dep1, dep1, dep2);
            final DependencyGraph duplicateGraph = new DependencyGraph(nodes, withDuplicates);
            // when
            final ImmutableList<IDependency> result = duplicateGraph.getDependencies();
            // then
            assertEquals(3, result.size());
            assertSame(dep1, result.get(0));
            assertSame(dep1, result.get(1));
            assertSame(dep2, result.get(2));
        }

        @Test
        @DisplayName("null elements cannot leak into the returned collection")
        void test_NullElementsCannotOccur() {
            // given / when / then: an ImmutableList refuses null elements while building
            // NOTE: the null is bound to a variable of static type IDependency so that the
            //       overloaded Builder#add(E) / Builder#add(E...) can be disambiguated.
            final IDependency nullDependency = null;
            assertThrows(NullPointerException.class, () -> ImmutableList.<IDependency>builder().add(dep1).add(nullDependency).build());
            // consequently a valid graph never exposes a null dependency
            for (final IDependency dependency : graph.getDependencies()) {
                assertNotNull(dependency);
            }
        }
    }

    @Nested
    @DisplayName("getDependencies() - isolation from the caller's source collection (snapshot semantics)")
    class SnapshotSemanticsTests {

        @Test
        @DisplayName("later modifications of the supplied mutable list do not affect the graph")
        void test_SourceListMutationAfterConstructionHasNoEffect() {
            // given
            final List<IDependency> source = new ArrayList<>(List.of(dep1));
            final DependencyGraph graphUnderTest = new DependencyGraph(nodes, source);
            // when
            source.add(dep2);
            source.add(dep3);
            // then
            final ImmutableList<IDependency> result = graphUnderTest.getDependencies();
            assertEquals(1, result.size());
            assertSame(dep1, result.get(0));
        }

        @Test
        @DisplayName("any List implementation is normalized into a Guava ImmutableList")
        void test_AnyListImplementationIsNormalized() {
            // given
            final List<IDependency> unmodifiableSource = Collections.unmodifiableList(new ArrayList<>(List.of(dep1, dep2)));
            final DependencyGraph graphUnderTest = new DependencyGraph(nodes, unmodifiableSource);
            // when
            final ImmutableList<IDependency> result = graphUnderTest.getDependencies();
            // then
            assertNotNull(result);
            assertInstanceOf(ImmutableList.class, result);
            assertEquals(2, result.size());
            assertEquals(unmodifiableSource, result);
        }

        @Test
        @DisplayName("a subList view is snapshotted and not backed by the external list anymore")
        void test_SubListViewIsSnapshotted() {
            // given
            final List<IDependency> backing = new ArrayList<>(List.of(dep1, dep2, dep3, dep1));
            final List<IDependency> view = backing.subList(0, 2);
            final DependencyGraph graphUnderTest = new DependencyGraph(nodes, view);
            // when the backing list is changed behind the view ...
            backing.set(0, dep3);
            backing.set(1, dep3);
            // then the graph still exposes the originally captured elements
            final ImmutableList<IDependency> result = graphUnderTest.getDependencies();
            assertEquals(2, result.size());
            assertSame(dep1, result.get(0));
            assertSame(dep2, result.get(1));
        }
    }

    @Nested
    @DisplayName("getDependencies() - type contract and usability of the returned value")
    class TypeContractTests {

        @Test
        @DisplayName("the returned value is a non-null Guava ImmutableList usable without casting")
        void test_ReturnTypeContract() {
            // when
            final ImmutableList<IDependency> result = graph.getDependencies();
            // then
            assertNotNull(result);
            assertInstanceOf(ImmutableList.class, result);
            assertInstanceOf(List.class, result);
            // assignment into a declared ImmutableList variable compiles without a cast
            final ImmutableList<IDependency> assigned = graph.getDependencies();
            assertEquals(result, assigned);
        }

        @Test
        @DisplayName("the returned collection behaves correctly under streaming, iteration and iterator misuse")
        void test_TypicalConsumptionPatterns() {
            // given
            final ImmutableList<IDependency> result = graph.getDependencies();
            // when: streamed into a plain list
            final List<IDependency> collected = result.stream().collect(Collectors.toList());
            // when: visited with forEach
            final List<IDependency> visited = new ArrayList<>();
            result.forEach(visited::add);
            // when: the iterator is misused
            final Iterator<IDependency> iterator = result.iterator();
            assertTrue(iterator.hasNext());
            assertThrows(UnsupportedOperationException.class, iterator::remove);
            // then
            assertEquals(List.of(dep1, dep2, dep3), collected);
            assertEquals(collected, visited);
            assertEquals(3, result.size());
            assertSame(dep1, result.get(0));
        }
    }

    @Nested
    @DisplayName("getDependencies() - behaviour in special graph states")
    class SpecialGraphStateTests {

        @Test
        @DisplayName("a cyclic graph still exposes all dependencies without throwing")
        void test_CyclicGraphIsHandledGracefully() {
            // given: nodeA <-> nodeB (cycle)
            final IDependencyNode nodeA = mockNodeWithRealUri("A");
            final IDependencyNode nodeB = mockNodeWithRealUri("B");
            final IDependency dependencyA = lenientDependency(nodeA, nodeB);
            final IDependency dependencyB = lenientDependency(nodeB, nodeA);
            final DependencyGraph cyclicGraph = new DependencyGraph(List.of(nodeA, nodeB), List.of(dependencyA, dependencyB));
            // when
            // NOTE: the method reference is typed explicitly as a ThrowingSupplier, otherwise
            //       assertDoesNotThrow(ThrowingSupplier) and assertDoesNotThrow(Executable)
            //       would both be applicable and the call would stay ambiguous.
            final ThrowingSupplier<ImmutableList<IDependency>> accessor = cyclicGraph::getDependencies;
            final ImmutableList<IDependency> result = assertDoesNotThrow(accessor);
            // then: the plain accessor is unconditional ...
            assertEquals(2, result.size());
            assertSame(dependencyA, result.get(0));
            assertSame(dependencyB, result.get(1));
            // ... whereas topological operations may legitimately fail on the same graph
            invokeQuietly(cyclicGraph::getOrderedNodeList);
        }

        @Test
        @DisplayName("concurrent readers always observe the same, complete dependency list")
        void test_ConcurrentReadsAreSafe() throws Exception {
            // given
            final int expectedSize = graph.getDependencies().size();
            final ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_READER_COUNT);
            final CountDownLatch startSignal = new CountDownLatch(1);
            final AtomicReference<Throwable> failure = new AtomicReference<>();
            final List<Future<Boolean>> futures = new ArrayList<>();
            try {
                for (int thread = 0; thread < CONCURRENT_READER_COUNT; thread++) {
                    futures.add(executor.submit(() -> {
                        try {
                            startSignal.await();
                            for (int read = 0; read < CONCURRENT_READS_PER_THREAD; read++) {
                                final ImmutableList<IDependency> current = graph.getDependencies();
                                if (current == null || current.size() != expectedSize || current.get(0) != dep1 || current.get(1) != dep2 || current.get(2) != dep3) {
                                    return Boolean.FALSE;
                                }
                            }
                            return Boolean.TRUE;
                        } catch (final Throwable throwable) {
                            failure.compareAndSet(null, throwable);
                            return Boolean.FALSE;
                        }
                    }));
                }
                // when: all threads read simultaneously
                startSignal.countDown();
                // then
                for (final Future<Boolean> future : futures) {
                    assertTrue(future.get(60, TimeUnit.SECONDS), "every reader thread must observe a consistent, complete list");
                }
                assertNull(failure.get(), "no reader thread may run into an exception");
            } finally {
                executor.shutdownNow();
            }
        }

        @Test
        @DisplayName("the returned dependencies are consistent with the rest of the IDependencyGraph contract")
        void test_DependenciesAreConsistentWithTheRemainingGraphApi() {
            // given: re-initialized with real URIs so that the node index can be built reliably
            final IDependencyNode patient = mockNodeWithRealUri("Patient");
            final IDependencyNode observation = mockNodeWithRealUri("Observation");
            final IDependencyNode encounter = mockNodeWithRealUri("Encounter");
            final IDependency resourceTypeDependency = lenientDependency(patient, observation);
            final IDependency profileDependency = lenientDependency(observation, encounter);
            final IDependency structureDependency = lenientDependency(patient, encounter);
            final DependencyGraph integrationGraph = new DependencyGraph(List.of(patient, observation, encounter), List.of(resourceTypeDependency, profileDependency, structureDependency));
            // when
            final ImmutableList<IDependency> result = integrationGraph.getDependencies();
            final ImmutableList<IDependencyNode> graphNodes = integrationGraph.getNodes();
            // then: the dependency list is connected to the graph, not an isolated collection
            assertNotNull(graphNodes);
            assertFalse(graphNodes.isEmpty());
            final Set<URI> knownResourceUris = graphNodes.stream().map(IDependencyNode::getResourceURI).collect(Collectors.toSet());
            for (final IDependency dependency : result) {
                assertNotNull(dependency.getDependent());
                assertNotNull(dependency.getDependency());
                assertTrue(knownResourceUris.contains(dependency.getDependent().getResourceURI()), "the dependent node of every dependency must be reachable through the graph");
                assertTrue(knownResourceUris.contains(dependency.getDependency().getResourceURI()), "the dependency node of every dependency must be reachable through the graph");
            }
            assertTrue(result.size() >= graphNodes.size(), "the number of dependencies must be at least the number of distinct nodes");
        }
    }

    @Nested
    @DisplayName("getDependencies() - construction-time failures that make the accessor unreachable")
    class ConstructionFailureTests {

        @Test
        @DisplayName("a defective source collection is rejected during construction")
        void test_BrokenSourceCollectionIsRejected() {
            // given: a collection whose normalization (iteration/array conversion) always fails
            final List<IDependency> broken = new BrokenDependencyList(List.of(dep1, dep2));
            // when / then: the exception propagates, so no graph (and no corrupt list) is created
            assertThrows(RuntimeException.class, () -> new DependencyGraph(nodes, broken));
        }

        @Test
        @DisplayName("a source collection modified concurrently during construction fails fast")
        void test_ConcurrentlyModifiedSourceCollectionFailsFast() {
            // given: a collection that reports a concurrent structural modification (fail-fast iterator)
            final List<IDependency> racing = new ConcurrentlyModifiedDependencyList(List.of(dep1, dep2));
            // when / then: construction aborts instead of publishing a partially built graph
            assertThrows(ConcurrentModificationException.class, () -> new DependencyGraph(nodes, racing));
        }

        @Test
        @DisplayName("a collection violating the size()/iterator() contract cannot be turned into a graph")
        void test_InconsistentCollectionContractIsRejected() {
            // given: size() reports 5 elements although only 2 can be read
            final List<IDependency> inconsistent = new InconsistentSizeDependencyList(List.of(dep1, dep2));
            // when / then: IndexOutOfBoundsException or NoSuchElementException escapes the copy routine
            assertThrows(RuntimeException.class, () -> new DependencyGraph(nodes, inconsistent));
        }
    }

    /**
     * A list whose normalization (iteration as well as array conversion) always fails.
     */
    private static final class BrokenDependencyList extends AbstractList<IDependency> {

        private final List<IDependency> backing;

        private BrokenDependencyList(List<IDependency> backing) {
            this.backing = backing;
        }

        @Override
        public IDependency get(int index) {
            return backing.get(index);
        }

        @Override
        public int size() {
            return backing.size();
        }

        @Override
        public Iterator<IDependency> iterator() {
            throw new UnsupportedOperationException("broken collection");
        }

        @Override
        public Object[] toArray() {
            throw new UnsupportedOperationException("broken collection");
        }
    }

    /**
     * Simulates a list that is structurally modified while it is being consumed:
     * every consumption attempt is answered with a fail-fast {@link ConcurrentModificationException}.
     */
    private static final class ConcurrentlyModifiedDependencyList extends AbstractList<IDependency> {

        private final List<IDependency> backing;

        private ConcurrentlyModifiedDependencyList(List<IDependency> backing) {
            this.backing = backing;
        }

        @Override
        public IDependency get(int index) {
            return backing.get(index);
        }

        @Override
        public int size() {
            return backing.size();
        }

        @Override
        public Iterator<IDependency> iterator() {
            throw new ConcurrentModificationException("concurrent structural modification detected");
        }

        @Override
        public Object[] toArray() {
            throw new ConcurrentModificationException("concurrent structural modification detected");
        }
    }

    /**
     * A list that violates the {@link List} contract: {@code size()} reports more elements than
     * can actually be read, and the iterator claims that further elements exist although none do.
     */
    private static final class InconsistentSizeDependencyList extends AbstractList<IDependency> {

        private final List<IDependency> backing;

        private InconsistentSizeDependencyList(List<IDependency> backing) {
            this.backing = backing;
        }

        @Override
        public IDependency get(int index) {
            if (index >= backing.size()) {
                throw new IndexOutOfBoundsException("index " + index + " is out of range");
            }
            return backing.get(index);
        }

        @Override
        public int size() {
            // reports three elements more than are readable
            return backing.size() + 3;
        }

        @Override
        public Iterator<IDependency> iterator() {
            return new Iterator<IDependency>() {

                private int cursor;

                @Override
                public boolean hasNext() {
                    // lies: always claims that another element follows
                    return true;
                }

                @Override
                public IDependency next() {
                    if (cursor >= backing.size()) {
                        throw new NoSuchElementException("no further element available");
                    }
                    return backing.get(cursor++);
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a small, consistent dependency graph (node1 -> node2 -> node3)
        node1 = mockNodeWithResource("1");
        node2 = mockNodeWithResource("2");
        node3 = mockNodeWithResource("3");
        dep1 = mockDependency(node1, node2);
        dep2 = mockDependency(node2, node3);
        dep3 = mockDependency(node1, node3);
        nodes = new ArrayList<>(List.of(node1, node2, node3));
        dependencies = new ArrayList<>(List.of(dep1, dep2, dep3));
        graph = new DependencyGraph(nodes, dependencies);
    }

    @AfterEach
    void teardownAfterEach() {
        // release all references so that no state leaks into other tests
        graph = null;
        nodes = null;
        dependencies = null;
        dep1 = null;
        dep2 = null;
        dep3 = null;
        node1 = null;
        node2 = null;
        node3 = null;
    }

    private IDependencyNode mockNodeWithResource(String name) {
        final URI uri = mock(URI.class, "resource " + name);
        final IDependencyNode node = mock(IDependencyNode.class, "node " + name);
        lenient().when(node.getResourceURI()).thenReturn(uri);
        return node;
    }

    private IDependency mockDependency(IDependencyNode dependentNode, IDependencyNode dependencyNode) {
        final IDependency dep = mock(IDependency.class);
        lenient().when(dep.getDependent()).thenReturn(dependentNode);
        lenient().when(dep.getDependency()).thenReturn(dependencyNode);
        return dep;
    }

    /**
     * Creates a node mock backed by a real {@link URI} instance.
     * The stubbing is lenient because not every test forces the graph to resolve the URI.
     */
    private IDependencyNode mockNodeWithRealUri(String name) {
        final IDependencyNode node = mock(IDependencyNode.class, "node " + name);
        lenient().when(node.getResourceURI()).thenReturn(URI.create("http://hl7.org/fhir/StructureDefinition/" + name));
        return node;
    }

    /**
     * Creates a dependency mock wiring the two given nodes; stubbing is lenient on purpose.
     */
    private IDependency lenientDependency(IDependencyNode dependentNode, IDependencyNode dependencyNode) {
        final IDependency dep = mock(IDependency.class);
        lenient().when(dep.getDependent()).thenReturn(dependentNode);
        lenient().when(dep.getDependency()).thenReturn(dependencyNode);
        return dep;
    }

    /**
     * Executes a read operation of the graph and silently ignores failures, so that side effects
     * (or the lack of them) on the dependency collection can still be verified.
     */
    private static void invokeQuietly(Runnable operation) {
        try {
            operation.run();
        } catch (final RuntimeException ignored) {
            // intentionally ignored - the operation is only executed to probe for side effects
        }
    }

    @Test
    @DisplayName("getDependencies() returns exactly the dependencies handed to the constructor")
    void test_GetDependencies_ReturnsAllConfiguredDependencies() {
        // when
        final ImmutableList<IDependency> result = graph.getDependencies();
        // then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains(dep1));
        assertTrue(result.contains(dep2));
        assertTrue(result.contains(dep3));
    }

    @Test
    @DisplayName("getDependencies() returns the very same dependency instances")
    void test_GetDependencies_ReturnsSameDependencyInstances() {
        // when
        final ImmutableList<IDependency> result = graph.getDependencies();
        // then
        assertSame(dep1, result.get(0));
        assertSame(dep2, result.get(1));
        assertSame(dep3, result.get(2));
    }

    @Test
    @DisplayName("getDependencies() keeps the order of the given dependencies")
    void test_GetDependencies_PreservesInsertionOrder() {
        // given
        final var reordered = new ArrayList<IDependency>(List.of(dep3, dep1, dep2));
        final var graphUnderTest = new DependencyGraph(nodes, reordered);
        // when
        final ImmutableList<IDependency> result = graphUnderTest.getDependencies();
        // then
        assertEquals(3, result.size());
        assertEquals(List.of(dep3, dep1, dep2), result);
    }

    @Test
    @DisplayName("getDependencies() is stable: repeated calls return the same immutable list")
    void test_GetDependencies_IsStableAcrossInvocations() {
        // when
        final ImmutableList<IDependency> first = graph.getDependencies();
        final ImmutableList<IDependency> second = graph.getDependencies();
        // then
        assertNotNull(first);
        assertSame(first, second);
        assertEquals(first, second);
    }

    @Test
    @DisplayName("getDependencies() returns an immutable list")
    void test_GetDependencies_ReturnsImmutableList() {
        // given
        final ImmutableList<IDependency> result = graph.getDependencies();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> result.add(dep1));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(dep1));
        assertThrows(UnsupportedOperationException.class, () -> result.set(0, dep1));
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("getDependencies() is a defensive copy of the given collection")
    void test_GetDependencies_IsDefensiveCopyOfGivenCollection() {
        // given
        final var nodeNodes = new ArrayList<IDependencyNode>(List.of(node1, node2, node3));
        final var nodeDeps = new ArrayList<IDependency>(List.of(dep1));
        final var graphUnderTest = new DependencyGraph(nodeNodes, nodeDeps);
        // when the original collection is modified afterwards ...
        nodeDeps.add(dep2);
        nodeDeps.add(dep3);
        // then the graph must not change
        final ImmutableList<IDependency> result = graphUnderTest.getDependencies();
        assertEquals(1, result.size());
        assertSame(dep1, result.get(0));
    }

    @Test
    @DisplayName("getDependencies() returns an empty list DependencyGraph_getDependencies_Testan empty graph")
    void test_GetDependencies_ReturnsEmptyList_ForEmptyGraph() {
        // given
        final var emptyGraph = new DependencyGraph(List.of(), List.of());
        // when
        final ImmutableList<IDependency> result = emptyGraph.getDependencies();
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("getDependencies() returns a single dependency DependencyGraph_getDependencies_Testa graph with one dependency")
    void test_GetDependencies_ReturnsSingleDependency() {
        // given
        final var singleGraph = new DependencyGraph(List.of(node1, node2), List.of(dep1));
        // when
        final ImmutableList<IDependency> result = singleGraph.getDependencies();
        // then
        assertEquals(1, result.size());
        assertSame(dep1, result.get(0));
    }
}
