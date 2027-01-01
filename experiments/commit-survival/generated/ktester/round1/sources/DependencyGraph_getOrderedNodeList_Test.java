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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class DependencyGraph_getOrderedNodeList_Test {

    /**
     * the object under test
     */
    private DependencyGraph graph;

    /**
     * the result produced by the focal method
     */
    private ImmutableList<IDependencyNode> orderedNodeList;

    // reusable test doubles (created fresh for every test)
    private IDependencyNode node1;

    private IDependencyNode node2;

    private IDependencyNode node3;

    @BeforeEach
    void setupBeforeEach() {
        graph = null;
        orderedNodeList = null;
        node1 = mockNodeWithResource("1");
        node2 = mockNodeWithResource("2");
        node3 = mockNodeWithResource("3");
    }

    @AfterEach
    void teardownAfterEach() {
        graph = null;
        orderedNodeList = null;
        node1 = null;
        node2 = null;
        node3 = null;
    }

    private IDependencyNode mockNodeWithResource(String name) {
        final var uri = mock(URI.class, "resource " + name);
        final var node = mock(IDependencyNode.class, "node " + name);
        lenient().when(node.getResourceURI()).thenReturn(uri);
        return node;
    }

    private IDependency mockDependency(IDependencyNode dependentNode, IDependencyNode dependencyNode) {
        final var dep = mock(IDependency.class);
        lenient().when(dep.getDependent()).thenReturn(dependentNode);
        lenient().when(dep.getDependency()).thenReturn(dependencyNode);
        return dep;
    }

    @Test
    void test_GetOrderedNodeList_ForEmptyGraph_ReturnsEmptyList() {
        // boundary case: no nodes and no dependencies -> the while loop is never entered
        graph = new DependencyGraph(List.of(), List.of());
        orderedNodeList = graph.getOrderedNodeList();
        assertNotNull(orderedNodeList);
        assertTrue(orderedNodeList.isEmpty());
    }

    @Test
    void test_GetOrderedNodeList_ForSingleNodeWithoutDependencies_ReturnsThatNode() {
        // minimal non-empty graph: the isolated node is emitted during the first iteration
        graph = new DependencyGraph(List.of(node1), List.of());
        orderedNodeList = graph.getOrderedNodeList();
        assertEquals(1, orderedNodeList.size());
        assertSame(node1, orderedNodeList.get(0));
    }

    @Test
    void test_GetOrderedNodeList_ForIndependentNodes_ContainsAllNodesExactlyOnce() {
        // all nodes are free of dependents -> emitted during the first iteration
        graph = new DependencyGraph(List.of(node1, node2, node3), List.of());
        orderedNodeList = graph.getOrderedNodeList();
        assertEquals(3, orderedNodeList.size());
        assertTrue(orderedNodeList.contains(node1));
        assertTrue(orderedNodeList.contains(node2));
        assertTrue(orderedNodeList.contains(node3));
    }

    @Test
    void test_GetOrderedNodeList_PutsDependencyBeforeDependent() {
        // node2 depends on node1
        final var dep = mockDependency(node2, node1);
        graph = new DependencyGraph(List.of(node1, node2), List.of(dep));
        orderedNodeList = graph.getOrderedNodeList();
        assertEquals(2, orderedNodeList.size());
        assertTrue(orderedNodeList.indexOf(node1) < orderedNodeList.indexOf(node2));
    }

    @Test
    void test_GetOrderedNodeList_ForTransitiveDependencies_RespectsCompleteOrder() {
        // node2 depends on node1, node3 depends on node2
        final var dep21 = mockDependency(node2, node1);
        final var dep32 = mockDependency(node3, node2);
        graph = new DependencyGraph(List.of(node1, node2, node3), List.of(dep21, dep32));
        orderedNodeList = graph.getOrderedNodeList();
        assertEquals(3, orderedNodeList.size());
        assertTrue(orderedNodeList.indexOf(node1) < orderedNodeList.indexOf(node2));
        assertTrue(orderedNodeList.indexOf(node2) < orderedNodeList.indexOf(node3));
    }

    @Test
    void test_GetOrderedNodeList_ForMultipleDependentsOfSameDependency_RespectsOrder() {
        // node1 and node2 both depend on node3
        final var dep13 = mockDependency(node1, node3);
        final var dep23 = mockDependency(node2, node3);
        graph = new DependencyGraph(List.of(node1, node2, node3), List.of(dep13, dep23));
        orderedNodeList = graph.getOrderedNodeList();
        assertEquals(3, orderedNodeList.size());
        assertTrue(orderedNodeList.indexOf(node3) < orderedNodeList.indexOf(node1));
        assertTrue(orderedNodeList.indexOf(node3) < orderedNodeList.indexOf(node2));
    }

    @Test
    void test_GetOrderedNodeList_ResultIsMemoized() {
        graph = new DependencyGraph(List.of(node1, node2), List.of(mockDependency(node2, node1)));
        final var firstCall = graph.getOrderedNodeList();
        final var secondCall = graph.getOrderedNodeList();
        assertNotNull(firstCall);
        assertSame(firstCall, secondCall);
    }

    @Test
    void test_GetOrderedNodeList_MustThrowException_ForCyclicGraph() {
        final var dep1 = mockDependency(node1, node2);
        final var dep2 = mockDependency(node2, node3);
        final var dep3 = mockDependency(node3, node1);
        graph = new DependencyGraph(List.of(node1, node2, node3), List.of(dep1, dep2, dep3));
        assertThrows(IllegalStateException.class, () -> graph.getOrderedNodeList());
    }

    @Test
    void test_GetOrderedNodeList_ForEmptyGraph_ReturnsImmutableEmptyList() {
        // the empty result must still honour the immutable-list API contract
        graph = new DependencyGraph(List.of(), List.of());
        orderedNodeList = graph.getOrderedNodeList();
        assertTrue(orderedNodeList instanceof ImmutableList, "result must be a Guava ImmutableList");
        assertThrows(UnsupportedOperationException.class, () -> orderedNodeList.add(node1));
    }

    @Test
    void test_GetOrderedNodeList_ForSelfReferencingNode_ThrowsIllegalStateException() {
        // a node depending on itself is a trivial cycle -> resolution must fail
        graph = new DependencyGraph(List.of(node1), List.of(mockDependency(node1, node1)));
        final var exception = assertThrows(IllegalStateException.class, () -> graph.getOrderedNodeList());
        assertTrue(exception.getMessage().contains("Unable to resolve any more dependencies"), "unexpected message: " + exception.getMessage());
    }

    @Test
    void test_GetOrderedNodeList_ForNodesSharingTheSameResource_KeepsEveryEntry() {
        // Equality-based boundary check: the traversal works on list contents (no de-duplication
        // of the node list), therefore two structurally similar nodes are both retained.
        // (Mockito mocks always use identity equality, so structurally equal *instances* cannot be
        // simulated - the relevant property here is the absence of any set based de-duplication.)
        final var nodeA = mockNodeWithResource("duplicate");
        final var nodeB = mockNodeWithResource("duplicate");
        graph = new DependencyGraph(List.of(nodeA, nodeB), List.of());
        orderedNodeList = graph.getOrderedNodeList();
        assertEquals(2, orderedNodeList.size());
        assertSame(nodeA, orderedNodeList.get(0));
        assertSame(nodeB, orderedNodeList.get(1));
    }

    @Test
    void test_GetOrderedNodeList_ForThreeNodeChain_EmitsDependenciesFirst() {
        // classic chain A -> B -> C (A depends on B, B depends on C) => [C, B, A]
        final var nodeA = mockNodeWithResource("A");
        final var nodeB = mockNodeWithResource("B");
        final var nodeC = mockNodeWithResource("C");
        graph = new DependencyGraph(List.of(nodeA, nodeB, nodeC), List.of(mockDependency(nodeA, nodeB), mockDependency(nodeB, nodeC)));
        orderedNodeList = graph.getOrderedNodeList();
        assertEquals(3, orderedNodeList.size());
        assertSame(nodeC, orderedNodeList.get(0));
        assertSame(nodeB, orderedNodeList.get(1));
        assertSame(nodeA, orderedNodeList.get(2));
    }

    @Test
    void test_GetOrderedNodeList_ForDeepChain_ResolvesIterativelyWithoutError() {
        // stress/boundary case: a chain of 200 nodes proves that the resolution is loop based
        // (iterative) and therefore neither recurses nor stalls
        final int size = 200;
        final var nodes = new ArrayList<IDependencyNode>(size);
        for (int i = 0; i < size; i++) {
            nodes.add(mockNodeWithResource("n" + i));
        }
        final var dependencies = new ArrayList<IDependency>(size - 1);
        for (int i = 0; i < size - 1; i++) {
            dependencies.add(mockDependency(nodes.get(i + 1), nodes.get(i)));
        }
        graph = new DependencyGraph(nodes, dependencies);
        orderedNodeList = graph.getOrderedNodeList();
        assertEquals(size, orderedNodeList.size());
        for (int i = 0; i < size; i++) {
            assertSame(nodes.get(i), orderedNodeList.get(i));
        }
    }

    @Test
    void test_GetOrderedNodeList_ForFullCycleOfFourNodes_ThrowsIllegalStateException() {
        // every node is somebody's dependent in the very first iteration -> immediate failure
        final var nodeA = mockNodeWithResource("A");
        final var nodeB = mockNodeWithResource("B");
        final var nodeC = mockNodeWithResource("C");
        final var nodeD = mockNodeWithResource("D");
        graph = new DependencyGraph(List.of(nodeA, nodeB, nodeC, nodeD), List.of(mockDependency(nodeA, nodeB), mockDependency(nodeB, nodeC), mockDependency(nodeC, nodeD), mockDependency(nodeD, nodeA)));
        final var exception = assertThrows(IllegalStateException.class, () -> graph.getOrderedNodeList());
        assertTrue(exception.getMessage().contains("Unable to resolve any more dependencies"), "unexpected message: " + exception.getMessage());
    }

    @Test
    void test_GetOrderedNodeList_ForDiamondShape_EmitsSharedRootOnlyOnce() {
        //        root
        //       /    \
        //    mid1    mid2      (mid1/mid2 depend on root, leaf depends on mid1 and mid2)
        //       \    /
        //        leaf
        final var root = mockNodeWithResource("root");
        final var mid1 = mockNodeWithResource("mid1");
        final var mid2 = mockNodeWithResource("mid2");
        final var leaf = mockNodeWithResource("leaf");
        graph = new DependencyGraph(List.of(root, mid1, mid2, leaf), List.of(mockDependency(mid1, root), mockDependency(mid2, root), mockDependency(leaf, mid1), mockDependency(leaf, mid2)));
        orderedNodeList = graph.getOrderedNodeList();
        assertEquals(4, orderedNodeList.size());
        assertSame(root, orderedNodeList.get(0));
        assertSame(mid1, orderedNodeList.get(1));
        assertSame(mid2, orderedNodeList.get(2));
        assertSame(leaf, orderedNodeList.get(3));
        assertEquals(1L, orderedNodeList.stream().filter(n -> n == root).count(), "root must occur exactly once");
    }

    @Test
    void test_GetOrderedNodeList_ForFanIn_SharedNodeIsEmittedFirst() {
        // three different dependents share the very same dependency node
        final var leaf = mockNodeWithResource("leaf");
        final var parent1 = mockNodeWithResource("parent1");
        final var parent2 = mockNodeWithResource("parent2");
        final var rootNode = mockNodeWithResource("root");
        graph = new DependencyGraph(List.of(leaf, parent1, parent2, rootNode), List.of(mockDependency(parent1, leaf), mockDependency(parent2, leaf), mockDependency(rootNode, leaf)));
        orderedNodeList = graph.getOrderedNodeList();
        assertEquals(4, orderedNodeList.size());
        assertSame(leaf, orderedNodeList.get(0));
        assertSame(parent1, orderedNodeList.get(1));
        assertSame(parent2, orderedNodeList.get(2));
        assertSame(rootNode, orderedNodeList.get(3));
    }

    @Test
    void test_GetOrderedNodeList_ForExactDuplicateDependency_StillResolves() {
        // identical dependency records are removed together by removeIf -> no stall
        final var duplicateA = mockDependency(node1, node2);
        final var duplicateB = mockDependency(node1, node2);
        graph = new DependencyGraph(List.of(node1, node2), List.of(duplicateA, duplicateB));
        orderedNodeList = graph.getOrderedNodeList();
        assertEquals(2, orderedNodeList.size());
        assertSame(node2, orderedNodeList.get(0));
        assertSame(node1, orderedNodeList.get(1));
    }

    @Test
    void test_GetOrderedNodeList_ForSubCycleInsideLargerGraph_ThrowsIllegalStateException() {
        // chain A -> B -> C plus a back edge between B and C forms a local cycle
        graph = new DependencyGraph(List.of(node1, node2, node3), List.of(mockDependency(node1, node2), mockDependency(node2, node3), mockDependency(node3, node2)));
        final var exception = assertThrows(IllegalStateException.class, () -> graph.getOrderedNodeList());
        assertTrue(exception.getMessage().contains("Unable to resolve any more dependencies"), "unexpected message: " + exception.getMessage());
    }

    @Test
    void test_GetOrderedNodeList_ForDanglingDependencyTarget_ThrowsIllegalStateException() {
        // node1 depends on a node which is not part of the node set -> unresolvable
        final var foreignNode = mockNodeWithResource("foreign");
        graph = new DependencyGraph(List.of(node1), List.of(mockDependency(node1, foreignNode)));
        final var exception = assertThrows(IllegalStateException.class, () -> graph.getOrderedNodeList());
        assertTrue(exception.getMessage().contains("Unable to resolve any more dependencies"), "unexpected message: " + exception.getMessage());
    }

    @Test
    void test_GetOrderedNodeList_ForForeignDependent_DoesNotBlockResolution() {
        // a dependency whose *dependent* is unknown must not prevent ordering of known nodes
        final var foreignNode = mockNodeWithResource("foreign");
        graph = new DependencyGraph(List.of(node1, node2), List.of(mockDependency(foreignNode, node2)));
        orderedNodeList = graph.getOrderedNodeList();
        assertEquals(2, orderedNodeList.size());
        assertTrue(orderedNodeList.contains(node1));
        assertTrue(orderedNodeList.contains(node2));
    }

    @Test
    void test_GetOrderedNodeList_ResultIsAnImmutableList() {
        graph = new DependencyGraph(List.of(node1, node2, node3), List.of(mockDependency(node1, node2)));
        orderedNodeList = graph.getOrderedNodeList();
        assertTrue(orderedNodeList instanceof ImmutableList, "result must be a Guava ImmutableList");
        assertThrows(UnsupportedOperationException.class, () -> orderedNodeList.add(node1));
        assertThrows(UnsupportedOperationException.class, () -> orderedNodeList.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> orderedNodeList.set(0, node1));
    }

    @Test
    void test_GetOrderedNodeList_IsAPermutationOfTheNodeSet() {
        // invariant: every node returned by getNodes() appears exactly once, no nulls
        graph = new DependencyGraph(List.of(node1, node2, node3), List.of(mockDependency(node1, node2)));
        orderedNodeList = graph.getOrderedNodeList();
        assertEquals(3, orderedNodeList.size());
        assertTrue(orderedNodeList.contains(node1));
        assertTrue(orderedNodeList.contains(node2));
        assertTrue(orderedNodeList.contains(node3));
        assertEquals(3L, orderedNodeList.stream().distinct().count(), "no duplicates allowed");
        assertFalse(orderedNodeList.contains(null), "no null entries allowed");
    }

    @ParameterizedTest(name = "[{index}] scenario: {0}")
    @ValueSource(strings = { "EMPTY", "SINGLE", "INDEPENDENT", "CHAIN", "DIAMOND", "FAN_IN", "DUPLICATES" })
    void test_GetOrderedNodeList_AlwaysProducesAValidTopologicalOrder(String scenario) {
        // ordering semantics: for every dependency the dependency precedes its dependent
        final List<IDependencyNode> nodes = new ArrayList<>();
        final List<IDependency> dependencies = new ArrayList<>();
        switch(scenario) {
            case "EMPTY" ->
                {
                    // no nodes, no dependencies
                }
            case "SINGLE" ->
                nodes.add(node1);
            case "INDEPENDENT" ->
                {
                    nodes.add(node1);
                    nodes.add(node2);
                    nodes.add(node3);
                }
            case "CHAIN" ->
                {
                    nodes.add(node1);
                    nodes.add(node2);
                    nodes.add(node3);
                    dependencies.add(mockDependency(node1, node2));
                    dependencies.add(mockDependency(node2, node3));
                }
            case "DIAMOND" ->
                {
                    final var root = mockNodeWithResource("root");
                    final var mid1 = mockNodeWithResource("mid1");
                    final var mid2 = mockNodeWithResource("mid2");
                    final var leaf = mockNodeWithResource("leaf");
                    nodes.addAll(List.of(root, mid1, mid2, leaf));
                    dependencies.add(mockDependency(mid1, root));
                    dependencies.add(mockDependency(mid2, root));
                    dependencies.add(mockDependency(leaf, mid1));
                    dependencies.add(mockDependency(leaf, mid2));
                }
            case "FAN_IN" ->
                {
                    final var leaf = mockNodeWithResource("leaf");
                    final var parent1 = mockNodeWithResource("parent1");
                    final var parent2 = mockNodeWithResource("parent2");
                    nodes.addAll(List.of(leaf, parent1, parent2));
                    dependencies.add(mockDependency(parent1, leaf));
                    dependencies.add(mockDependency(parent2, leaf));
                }
            case "DUPLICATES" ->
                {
                    nodes.add(node1);
                    nodes.add(node2);
                    dependencies.add(mockDependency(node1, node2));
                    dependencies.add(mockDependency(node1, node2));
                }
            default ->
                throw new IllegalArgumentException("unknown scenario: " + scenario);
        }
        graph = new DependencyGraph(nodes, dependencies);
        orderedNodeList = graph.getOrderedNodeList();
        assertNotNull(orderedNodeList);
        assertTrue(orderedNodeList instanceof ImmutableList);
        assertEquals(nodes.size(), orderedNodeList.size(), "every node must appear exactly once");
        for (final var node : nodes) {
            assertTrue(orderedNodeList.contains(node), "missing node: " + node);
        }
        for (final var dependency : dependencies) {
            final int dependencyIndex = orderedNodeList.indexOf(dependency.getDependency());
            final int dependentIndex = orderedNodeList.indexOf(dependency.getDependent());
            if (dependencyIndex >= 0 && dependentIndex >= 0) {
                assertTrue(dependencyIndex < dependentIndex, "dependency must precede its dependent (scenario " + scenario + ")");
            }
        }
    }

    @Test
    void test_GetOrderedNodeList_ForCyclicGraph_RepeatedCallsThrowAgain() {
        // Guava's Suppliers.memoize does not cache Throwables -> the failure stays reproducible
        graph = new DependencyGraph(List.of(node1, node2), List.of(mockDependency(node1, node2), mockDependency(node2, node1)));
        assertThrows(IllegalStateException.class, () -> graph.getOrderedNodeList());
        assertThrows(IllegalStateException.class, () -> graph.getOrderedNodeList());
    }

    @Test
    void test_GetOrderedNodeList_UnderConcurrentAccess_AllThreadsShareOneInstance() throws InterruptedException {
        // thread safety of the memoized supplier: exactly one computation, safely published
        final var nodeA = mockNodeWithResource("A");
        final var nodeB = mockNodeWithResource("B");
        final var nodeC = mockNodeWithResource("C");
        final var nodeD = mockNodeWithResource("D");
        final var graphUnderTest = new DependencyGraph(List.of(nodeA, nodeB, nodeC, nodeD), List.of(mockDependency(nodeA, nodeB), mockDependency(nodeB, nodeC), mockDependency(nodeC, nodeD)));
        final int threadCount = 8;
        final var executor = Executors.newFixedThreadPool(threadCount);
        final var startLatch = new CountDownLatch(1);
        final var finishedLatch = new CountDownLatch(threadCount);
        final var results = new CopyOnWriteArrayList<ImmutableList<IDependencyNode>>();
        final var failures = new CopyOnWriteArrayList<Throwable>();
        try {
            for (int i = 0; i < threadCount; i++) {
                executor.execute(() -> {
                    try {
                        startLatch.await();
                        results.add(graphUnderTest.getOrderedNodeList());
                    } catch (final Throwable throwable) {
                        failures.add(throwable);
                    } finally {
                        finishedLatch.countDown();
                    }
                });
            }
            startLatch.countDown();
            assertTrue(finishedLatch.await(30, TimeUnit.SECONDS), "all threads must terminate");
        } finally {
            executor.shutdownNow();
        }
        assertTrue(failures.isEmpty(), "no thread may fail, but got: " + failures);
        assertEquals(threadCount, results.size());
        final var firstResult = results.get(0);
        for (final var result : results) {
            assertSame(firstResult, result, "all threads must receive the very same instance");
        }
        assertEquals(4, firstResult.size());
        assertSame(nodeD, firstResult.get(0));
        assertSame(nodeC, firstResult.get(1));
        assertSame(nodeB, firstResult.get(2));
        assertSame(nodeA, firstResult.get(3));
    }

    @Test
    void test_GetOrderedNodeList_ForNullNodeCollection_FailsFastWithNullPointerException() {
        assertThrows(NullPointerException.class, () -> {
            final var brokenGraph = new DependencyGraph((List<IDependencyNode>) null, List.<IDependency>of());
            brokenGraph.getOrderedNodeList();
        });
    }

    @Test
    void test_GetOrderedNodeList_ForNullDependencyCollection_FailsFastWithNullPointerException() {
        assertThrows(NullPointerException.class, () -> {
            final var brokenGraph = new DependencyGraph(List.of(node1), (List<IDependency>) null);
            brokenGraph.getOrderedNodeList();
        });
    }

    @Test
    void test_GetOrderedNodeList_ForBothNullCollections_FailsFastWithExactlyOneException() {
        // deterministic fail-fast behaviour: exactly one NullPointerException escapes
        final var exception = assertThrows(NullPointerException.class, () -> {
            final var brokenGraph = new DependencyGraph((List<IDependencyNode>) null, (List<IDependency>) null);
            brokenGraph.getOrderedNodeList();
        });
        assertNotNull(exception);
    }
}
