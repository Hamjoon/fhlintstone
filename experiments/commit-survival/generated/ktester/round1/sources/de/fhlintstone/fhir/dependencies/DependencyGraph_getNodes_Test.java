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
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.fhir.dependencies;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;
import java.util.AbstractList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.ListIterator;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class DependencyGraph_getNodes_Test {

    /**
     * Shared (static) fixtures, created once for the whole test class.
     */
    private static IDependencyNode node1;

    private static IDependencyNode node2;

    private static IDependencyNode node3;

    /**
     * Per test fixture.
     */
    private DependencyGraph graph;

    /**
     * A list whose iteration always fails - used to prove fail-fast construction.
     */
    private static final class BrokenNodeList extends AbstractList<IDependencyNode> {

        private final RuntimeException failure;

        BrokenNodeList(final RuntimeException failure) {
            this.failure = failure;
        }

        @Override
        public IDependencyNode get(final int index) {
            throw failure;
        }

        @Override
        public int size() {
            return 2;
        }

        @Override
        public Iterator<IDependencyNode> iterator() {
            throw failure;
        }

        @Override
        public void add(final int index, final IDependencyNode element) {
            throw failure;
        }

        @Override
        public IDependencyNode set(final int index, final IDependencyNode element) {
            throw failure;
        }

        @Override
        public IDependencyNode remove(final int index) {
            throw failure;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        node1 = mockNode("1");
        node2 = mockNode("2");
        node3 = mockNode("3");
    }

    @AfterEach
    void teardownAfterEach() {
        graph = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        node1 = null;
        node2 = null;
        node3 = null;
    }

    private static IDependencyNode mockNode(String name) {
        final var uri = mock(URI.class, "resource " + name);
        final var node = mock(IDependencyNode.class, "node " + name);
        // deliberately no stubbing of getResourceURI(): getNodes() must not rely on it
        assertNotNull(uri);
        return node;
    }

    private static IDependency mockDependency(IDependencyNode dependentNode, IDependencyNode dependencyNode) {
        final IDependency dep = mock(IDependency.class);
        // stubbed leniently: getNodes() must not depend on these collaborators
        lenient().when(dep.getDependent()).thenReturn(dependentNode);
        lenient().when(dep.getDependency()).thenReturn(dependencyNode);
        return dep;
    }

    /**
     * Builds a graph; the arguments are copied so that both {@code List} and {@code Collection} signatures work.
     */
    private static DependencyGraph newGraph(final Collection<IDependencyNode> nodes, final Collection<IDependency> dependencies) {
        return new DependencyGraph(new ArrayList<>(nodes), new ArrayList<>(dependencies));
    }

    /**
     * Applies the given mutation to the (immutable) node list.
     */
//     private static void apply(final MutationChannel channel, final List<IDependencyNode> nodes) {
//         switch(channel) {
//             case ADD:
//                 nodes.add(node3);
//                 break;
//             case SET:
//                 nodes.set(0, node3);
//                 break;
//             case REMOVE_BY_INDEX:
//                 nodes.remove(0);
//                 break;
//             case CLEAR:
//                 nodes.clear();
//                 break;
//             case SORT:
//                 nodes.sort((left, right) -> 0);
//                 break;
//             case REPLACE_ALL:
//                 nodes.replaceAll(node -> node3);
//                 break;
//             case REMOVE_IF:
//                 nodes.removeIf(node -> true);
//                 break;
//             case ITERATOR_REMOVE:
//                 {
//                     final Iterator<IDependencyNode> it = nodes.iterator();
//                     it.next();
//                     it.remove();
//                     break;
//                 }
//             case LIST_ITERATOR_SET:
//                 {
//                     final ListIterator<IDependencyNode> it = nodes.listIterator();
//                     it.next();
//                     it.set(node3);
//                     break;
//                 }
//             case LIST_ITERATOR_ADD:
//                 {
//                     final ListIterator<IDependencyNode> it = nodes.listIterator();
//                     it.next();
//                     it.add(node3);
//                     break;
//                 }
//             case SUB_LIST_SET:
//                 nodes.subList(0, 1).set(0, node3);
//                 break;
//             case SUB_LIST_CLEAR:
//                 nodes.subList(0, 1).clear();
//                 break;
//             case COLLECTIONS_SORT:
//                 Collections.sort(nodes, (left, right) -> 0);
//                 break;
//             case COLLECTIONS_REVERSE:
//                 Collections.reverse(nodes);
//                 break;
//             case COLLECTIONS_SHUFFLE:
//                 Collections.shuffle(nodes);
//                 break;
//             case COLLECTIONS_FILL:
//                 Collections.fill(nodes, node3);
//                 break;
//             default:
//                 throw new IllegalArgumentException("unknown mutation channel: " + channel);
//         }
//     }

    /**
     * Creates {@code count} distinct node mocks named Res0 .. Res(count-1).
     */
    private static List<IDependencyNode> newNodes(final int count) {
        final List<IDependencyNode> nodes = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            nodes.add(mock(IDependencyNode.class, "Res" + i));
        }
        return nodes;
    }

    private static IDependencyNode nodeWithUri(final String uri) {
        final IDependencyNode node = mock(IDependencyNode.class, uri);
        lenient().when(node.getResourceURI()).thenReturn(URI.create(uri));
        return node;
    }

    @Test
    @DisplayName("getNodes() returns all nodes given to the constructor")
    void test_GetNodes_ReturnsAllGivenNodes() {
        // given
        final var nodes = List.of(node1, node2, node3);
        graph = new DependencyGraph(nodes, List.of());
        // when
        final ImmutableList<IDependencyNode> result = graph.getNodes();
        // then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains(node1));
        assertTrue(result.contains(node2));
        assertTrue(result.contains(node3));
        assertEquals(nodes, result);
    }

    @Test
    @DisplayName("getNodes() preserves the order of the given nodes")
    void test_GetNodes_PreservesGivenOrder() {
        // given
        graph = new DependencyGraph(List.of(node3, node1, node2), List.of());
        // when
        final ImmutableList<IDependencyNode> result = graph.getNodes();
        // then
        assertEquals(3, result.size());
        assertSame(node3, result.get(0));
        assertSame(node1, result.get(1));
        assertSame(node2, result.get(2));
    }

    @Test
    @DisplayName("getNodes() returns an empty list for an empty graph")
    void test_GetNodes_ReturnsEmptyList_ForEmptyGraph() {
        // given
        graph = new DependencyGraph(List.of(), List.of());
        // when
        final ImmutableList<IDependencyNode> result = graph.getNodes();
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("getNodes() ignores dependencies (only nodes are reported)")
    void test_GetNodes_IgnoresDependencies() {
        // given
        final var dep = mockDependency(node1, node2);
        graph = new DependencyGraph(List.of(node1, node2), List.of(dep));
        // when
        final ImmutableList<IDependencyNode> result = graph.getNodes();
        // then
        assertEquals(2, result.size());
        assertFalse(result.contains(dep));
        assertEquals(List.of(node1, node2), result);
    }

    @Test
    @DisplayName("getNodes() always returns the very same (immutable) list instance")
    void test_GetNodes_ReturnsSameInstance_OnRepeatedInvocation() {
        // given
        graph = newGraph(List.of(node1, node2), List.of());
        // when
        final ImmutableList<IDependencyNode> first = graph.getNodes();
        final ImmutableList<IDependencyNode> second = graph.getNodes();
        // then
        assertSame(first, second);
        assertEquals(first, second);
    }

    @Test
    @DisplayName("getNodes() returns a defensive copy that cannot be modified")
    void test_GetNodes_ReturnsUnmodifiableCopy() {
        // given
        final Collection<IDependencyNode> mutableNodes = new ArrayList<>(List.of(node1, node2));
        graph = new DependencyGraph(mutableNodes, List.of());
        final ImmutableList<IDependencyNode> result = graph.getNodes();
        // when the source collection is changed afterwards ...
        mutableNodes.add(node3);
        mutableNodes.remove(node1);
        // then the graph is unaffected ...
        assertEquals(List.of(node1, node2), result);
        // and the returned list itself is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> result.add(node3));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(node1));
        assertThrows(UnsupportedOperationException.class, result::clear);
    }

    @ParameterizedTest(name = "graph built from {0} node(s)")
    @ValueSource(ints = { 1, 2, 3, 5 })
    @DisplayName("getNodes() reports exactly the supplied number of nodes (boundary: single node)")
    void test_GetNodes_SizeMatchesSuppliedNodes(final int nodeCount) {
        // given - a graph with exactly one node must not lose/duplicate anything
        final List<IDependencyNode> nodes = newNodes(nodeCount);
        graph = newGraph(nodes, List.of());
        // when
        final ImmutableList<IDependencyNode> result = graph.getNodes();
        // then
        assertNotNull(result);
        assertEquals(nodeCount, result.size());
        assertEquals(nodes, result);
        for (int i = 0; i < nodeCount; i++) {
            assertSame(nodes.get(i), result.get(i));
        }
    }

    @Test
    @DisplayName("getNodes() result of an empty graph is safe to consume by streams")
    void test_GetNodes_EmptyGraph_IsSafeForStreamConsumption() {
        // given
        graph = newGraph(List.of(), List.of());
        final ImmutableList<IDependencyNode> nodes = graph.getNodes();
        // when/then - streaming an empty snapshot must never blow up
        assertDoesNotThrow(() -> assertEquals(0L, nodes.stream().collect(Collectors.counting())));
        assertDoesNotThrow(() -> assertEquals(0L, nodes.parallelStream().count()));
        assertTrue(nodes.stream().collect(Collectors.toList()).isEmpty());
    }

//     @ParameterizedTest(name = "{0} must be rejected on the returned list")
//     @EnumSource(MutationChannel.class)
//     @DisplayName("getNodes() rejects every known mutation channel of the returned ImmutableList")
//     void test_GetNodes_RejectsEveryMutationChannel(final MutationChannel channel) {
//         // given
//         graph = newGraph(List.of(node1, node2), List.of());
//         final ImmutableList<IDependencyNode> nodes = graph.getNodes();
//         // when / then - every mutating attempt fails ...
//         assertThrows(UnsupportedOperationException.class, () -> apply(channel, nodes));
//         // ... and the internal state stays pristine
//         assertEquals(List.of(node1, node2), graph.getNodes());
//         assertSame(nodes, graph.getNodes());
//         assertEquals(2, graph.getNodes().size());
//     }

    @Test
    @DisplayName("the node list participates in equals()/hashCode() of DependencyGraph")
    void test_GetNodes_ParticipatesInEqualityAndHashCode() {
        // given - two graphs built from the very same ordered node list
        final List<IDependencyNode> nodes = List.of(node1, node2);
        graph = newGraph(nodes, List.of());
        final DependencyGraph twin = newGraph(nodes, List.of());
        final DependencyGraph different = newGraph(List.of(node1, node2, node3), List.of());
        // then
        assertEquals(graph.getNodes(), twin.getNodes());
        assertEquals(graph, twin);
        assertEquals(graph.hashCode(), twin.hashCode());
        assertNotEquals(graph, different);
        assertNotEquals(graph.getNodes(), different.getNodes());
    }

    @Test
    @DisplayName("getNodes() exposes the original node instances (reference equality)")
    void test_GetNodes_ExposesTheOriginalNodeInstances() {
        // given
        final IDependencyNode patient = nodeWithUri("http://hl7.org/fhir/StructureDefinition/Patient");
        final IDependencyNode observation = nodeWithUri("http://hl7.org/fhir/StructureDefinition/Observation");
        graph = newGraph(List.of(patient, observation), List.of());
        // when
        final ImmutableList<IDependencyNode> result = graph.getNodes();
        // then - no copies/clones are created
        assertSame(patient, result.get(0));
        assertSame(observation, result.get(1));
    }

    @Test
    @DisplayName("getNodes() applies no hidden sorting (order mirrors the constructor argument)")
    void test_GetNodes_AppliesNoSorting() {
        // given - deliberately not alphabetical / not URI-sorted
        final IDependencyNode observation = nodeWithUri("http://hl7.org/fhir/StructureDefinition/Observation");
        final IDependencyNode patient = nodeWithUri("http://hl7.org/fhir/StructureDefinition/Patient");
        final IDependencyNode encounter = nodeWithUri("http://hl7.org/fhir/StructureDefinition/Encounter");
        graph = newGraph(List.of(observation, patient, encounter), List.of());
        // when
        final ImmutableList<IDependencyNode> result = graph.getNodes();
        // then
        assertEquals(3, result.size());
        assertSame(observation, result.get(0));
        assertSame(patient, result.get(1));
        assertSame(encounter, result.get(2));
    }

    @Test
    @DisplayName("getNodes() performs no de-duplication of nodes sharing a resource URI")
    void test_GetNodes_KeepsDuplicateResourceUris() {
        // given - two distinct node instances pointing at the same URI
        final IDependencyNode dup1 = nodeWithUri("http://hl7.org/fhir/StructureDefinition/Patient");
        final IDependencyNode dup2 = nodeWithUri("http://hl7.org/fhir/StructureDefinition/Patient");
        final IDependencyNode other = nodeWithUri("http://hl7.org/fhir/StructureDefinition/Observation");
        graph = newGraph(List.of(dup1, dup2, other), List.of());
        // when
        final ImmutableList<IDependencyNode> result = graph.getNodes();
        // then
        assertEquals(3, result.size());
        assertSame(dup1, result.get(0));
        assertSame(dup2, result.get(1));
        assertNotEquals(dup1, dup2);
        assertEquals(dup1.getResourceURI(), dup2.getResourceURI());
    }

    @Test
    @DisplayName("getNodes() honours the declared ImmutableList contract (never a plain ArrayList)")
    void test_GetNodes_RuntimeTypeIsAGuavaImmutableList() {
        // given
        graph = newGraph(List.of(node1, node2), List.of());
        // when
        final ImmutableList<IDependencyNode> result = graph.getNodes();
        // then
        assertTrue(result instanceof ImmutableList);
        assertFalse(result instanceof ArrayList);
    }

    @Test
    @DisplayName("later mutations of the originating collection do not affect getNodes()")
    void test_GetNodes_DefensiveSnapshot_IsolatesTheSourceCollection() {
        // given
        final List<IDependencyNode> source = new ArrayList<>(List.of(node1, node2));
        graph = new DependencyGraph(source, List.of());
        // when the caller mutates his own list afterwards ...
        source.add(node3);
        source.remove(0);
        // then the graph still reports the original snapshot
        assertEquals(List.of(node1, node2), graph.getNodes());
        assertEquals(2, graph.getNodes().size());
    }

    @Test
    @DisplayName("construction rejects a node collection containing null (getter can never expose nulls)")
    void test_Construction_RejectsNullNodeElement() {
        // given - Arrays.asList tolerates nulls, the immutable snapshot must not
        final List<IDependencyNode> withNull = Arrays.asList(node1, null);
        // when/then
        assertThrows(NullPointerException.class, () -> new DependencyGraph(withNull, List.of()));
    }

    @Test
    @DisplayName("construction rejects a null node collection (getter is never reachable)")
    void test_Construction_RejectsNullNodeCollection() {
        // given
        final List<IDependencyNode> nullNodes = null;
        // when/then
        assertThrows(NullPointerException.class, () -> new DependencyGraph(nullNodes, List.of()));
    }

    @Test
    @DisplayName("a hostile source collection fails fast during construction")
    void test_Construction_FailsFastOnHostileSourceCollection() {
        // given/when/then - the snapshot is built eagerly, so a failing iteration
        // propagates before any DependencyGraph (and therefore getNodes()) exists
        assertThrows(ConcurrentModificationException.class, () -> new DependencyGraph(new BrokenNodeList(new ConcurrentModificationException("snapshot")), List.of()));
        assertThrows(UnsupportedOperationException.class, () -> new DependencyGraph(new BrokenNodeList(new UnsupportedOperationException("unreadable")), List.of()));
    }

    @Test
    @DisplayName("getNodes() works even if the graph cannot be topologically ordered")
    void test_GetNodes_IsIndependentOfTopologicalOrdering() {
        // given - an intentionally incomplete/unresolvable graph
        final IDependencyNode unresolved = mockNode("unresolved");
        graph = newGraph(List.of(node1, unresolved), List.of(mockDependency(node1, unresolved)));
        // getOrderedNodeList() is allowed to fail ...
        try {
            graph.getOrderedNodeList();
        } catch (final IllegalStateException expected) {
            // documented behaviour for an unresolvable graph
        }
        // ... but the plain getter must stay unaffected
        assertDoesNotThrow(graph::getNodes);
        assertEquals(2, graph.getNodes().size());
        assertEquals(List.of(node1, unresolved), graph.getNodes());
    }

    @Test
    @DisplayName("getNodes() is consistent with getNode(URI) for every reported node")
    void test_GetNodes_IsConsistentWithGetNodeLookup() {
        // given
        final IDependencyNode patient = nodeWithUri("http://hl7.org/fhir/StructureDefinition/Patient");
        final IDependencyNode observation = nodeWithUri("http://hl7.org/fhir/StructureDefinition/Observation");
        graph = newGraph(List.of(patient, observation), List.of());
        // when
        final ImmutableList<IDependencyNode> nodes = graph.getNodes();
        // then - every node is resolvable through its URI ...
        assertEquals(2, nodes.size());
        for (final IDependencyNode node : nodes) {
            final Optional<IDependencyNode> found = graph.getNode(node.getResourceURI());
            assertTrue(found.isPresent());
            assertSame(node, found.orElseThrow());
        }
        // ... and the sizes agree
        assertEquals(nodes.size(), nodes.stream().map(IDependencyNode::getResourceURI).distinct().count());
    }

    @Test
    @DisplayName("isolated nodes are reported and no exception leaks from neighbouring accessors")
    void test_GetNodes_ReportsIsolatedNodes() {
        // given - a graph without any dependency at all
        graph = newGraph(List.of(node1, node2), List.of());
        // when
        final ImmutableList<IDependencyNode> nodes = graph.getNodes();
        // then
        assertEquals(2, nodes.size());
        assertDoesNotThrow(() -> {
            for (final IDependencyNode node : nodes) {
                assertNotNull(graph.getDependencies(node));
                assertNotNull(graph.getDependents(node));
            }
        });
    }

    @Test
    @DisplayName("getNodes() handles a large graph without truncation and reads a cached instance")
    void test_GetNodes_LargeGraph_IsNotTruncated() {
        // given - 5000 nodes
        final int size = 5000;
        final List<IDependencyNode> nodes = newNodes(size);
        graph = newGraph(nodes, List.of());
        // when
        final ImmutableList<IDependencyNode> result = graph.getNodes();
        // then
        assertEquals(size, result.size());
        assertSame(nodes.get(0), result.get(0));
        assertSame(nodes.get(size - 1), result.get(size - 1));
        // repeated reads return the cached instance (an O(1) field read, no re-copying)
        for (int i = 0; i < 100; i++) {
            assertSame(result, graph.getNodes());
        }
    }

    @Test
    @DisplayName("getNodes() is thread safe: concurrent readers always see the same instance")
    void test_GetNodes_ConcurrentReads_AlwaysReturnTheSameInstance() throws InterruptedException, ExecutionException {
        // given
        graph = newGraph(List.of(node1, node2, node3), List.of());
        final ImmutableList<IDependencyNode> expected = graph.getNodes();
        final int threadCount = 8;
        final int iterationsPerThread = 1000;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        try {
            final List<Callable<Boolean>> tasks = new ArrayList<>();
            for (int t = 0; t < threadCount; t++) {
                tasks.add(() -> {
                    for (int i = 0; i < iterationsPerThread; i++) {
                        final ImmutableList<IDependencyNode> observed = graph.getNodes();
                        if (observed != expected || observed.size() != 3) {
                            return Boolean.FALSE;
                        }
                    }
                    return Boolean.TRUE;
                });
            }
            // when
            for (final Future<Boolean> future : pool.invokeAll(tasks)) {
                // then
                assertTrue(future.get(), "every concurrent reader must observe the very same instance");
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("down-casting the result to concrete JDK types fails loudly")
    void test_GetNodes_DownCastToConcreteJdkTypesThrowsClassCastException() {
        // given
        graph = newGraph(List.of(node1, node2), List.of());
        final ImmutableList<IDependencyNode> nodes = graph.getNodes();
        // when/then - the runtime type is a Guava ImmutableList, not java.util.ArrayList ...
        assertThrows(ClassCastException.class, () -> {
            final ArrayList<IDependencyNode> list = (ArrayList<IDependencyNode>) nodes;
            assertNotNull(list);
        });
        // ... and it is a List, not a Set
        assertThrows(ClassCastException.class, () -> {
            final Set<IDependencyNode> set = (Set<IDependencyNode>) nodes;
            assertNotNull(set);
        });
    }

    @Test
    @DisplayName("invoking getNodes() on a null graph reference raises NullPointerException")
    void test_GetNodes_NullGraphReference_ThrowsNullPointerException() {
        // given
        final DependencyGraph absent = null;
        // when/then - the getter performs no null guarding of its own
        assertThrows(NullPointerException.class, () -> absent.getNodes());
    }

    @Test
    @DisplayName("the result cooperates safely with standard JDK collection APIs")
    void test_GetNodes_CooperatesWithJdkCollectionApis() {
        // given
        graph = newGraph(List.of(node1, node2), List.of());
        final ImmutableList<IDependencyNode> nodes = graph.getNodes();
        // wrapping in an unmodifiable view works and does not throw
        final List<IDependencyNode> wrapped = Collections.unmodifiableList(nodes);
        assertDoesNotThrow(wrapped::size);
        assertEquals(2, wrapped.size());
        // equals() is total over foreign objects
        assertFalse(nodes.equals(Collections.emptyList()));
        assertFalse(nodes.equals(null));
        assertFalse(nodes.equals("not a list"));
        // for an empty graph the comparison against an empty list is true
        graph = newGraph(List.of(), List.of());
        assertTrue(graph.getNodes().equals(Collections.emptyList()));
    }

    @Test
    @DisplayName("nodes with a null resource URI are still reported without throwing")
    void test_GetNodes_NodesWithNullResourceUriAreReported() {
        // given
        final IDependencyNode a = mockNode("nullUriA");
        final IDependencyNode b = mockNode("nullUriB");
        lenient().when(a.getResourceURI()).thenReturn(null);
        lenient().when(b.getResourceURI()).thenReturn(null);
        graph = newGraph(List.of(a, b), List.of());
        // when
        final ImmutableList<IDependencyNode> result = graph.getNodes();
        // then - the plain getter reports exactly what was stored ...
        assertEquals(2, result.size());
        assertSame(a, result.get(0));
        assertSame(b, result.get(1));
        // ... while URI resolution problems stay confined to getNode(URI)
        assertThrows(NullPointerException.class, () -> graph.getNode(null));
    }

    @Test
    @DisplayName("a set backed source yields a deterministic, exception free snapshot")
    void test_GetNodes_SetBackedSource_PreservesIterationOrder() {
        // given
        final Set<IDependencyNode> source = new LinkedHashSet<>(List.of(node1, node2, node3));
        // when (the snapshot is taken eagerly, preserving the source iteration order)
        graph = newGraph(source, List.of());
        // then
        assertEquals(new ArrayList<>(source), graph.getNodes());
        assertSame(graph.getNodes(), graph.getNodes());
        assertDoesNotThrow(graph::getNodes);
    }

    @Test
    @DisplayName("the returned list is safe for sequential and parallel traversal")
    void test_GetNodes_IsSafeForSequentialAndParallelTraversal() {
        // given
        graph = newGraph(List.of(node1, node2), List.of());
        final ImmutableList<IDependencyNode> nodes = graph.getNodes();
        // when/then - neither traversal nor the instance itself changes
        assertDoesNotThrow(() -> nodes.forEach(node -> assertNotNull(node)));
        assertEquals(2L, nodes.parallelStream().count());
        assertEquals(2, nodes.stream().collect(Collectors.toList()).size());
        assertSame(nodes, graph.getNodes());
    }
}