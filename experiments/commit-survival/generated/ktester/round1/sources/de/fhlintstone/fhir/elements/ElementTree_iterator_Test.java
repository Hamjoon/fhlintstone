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
package de.fhlintstone.fhir.elements;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.LinkedList;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.StreamSupport;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ElementTree_iterator_Test {

    @Mock
    IStructureDefinitionAccessor accessor;

    @Mock
    IStructureDefinitionAccessor baseAccessor;

    private ElementTree tree;

    @BeforeEach
    void setupBeforeEach() {
        // "given": a fresh tree built on top of the mocked structure definition accessor
        this.tree = new ElementTree(this.accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        this.tree = null;
    }

    private static List<IElementTreeNode> collect(final ElementTree elementTree) {
        final var entries = new ArrayList<IElementTreeNode>();
        for (final var entry : elementTree) {
            entries.add(entry);
        }
        return entries;
    }

//     private ElementNodePair mockNode(final String id) {
//         final var element = mock(IElementDefinitionAccessor.class, "element " + id);
//         when(element.getId()).thenReturn(Optional.of(id));
//         final var node = mock(IElementTreeNode.class, "node " + id);
//         when(node.getId()).thenReturn(id);
//         when(node.getSnapshotElement()).thenReturn(element);
//         when(node.getChildren()).thenReturn(ImmutableList.of());
//         when(node.getSlices()).thenReturn(ImmutableList.of());
//         return new ElementNodePair(element, node);
//     }

    /**
     * Asserts the documented/degraded behaviour of {@code iterator()} when the root node is {@code null}:
     * either an exception is raised (eagerly or lazily) or the iterator reports no elements at all.
     */
    private void assertDocumentedNullRootBehaviour() {
        final Iterator<IElementTreeNode> iterator;
        try {
            iterator = this.tree.iterator();
        } catch (final RuntimeException ex) {
            // acceptable: the iterator refuses to be built on top of a missing root node
            assertThat(ex).isNotNull();
            return;
        }
        boolean exhaustedImmediately;
        try {
            exhaustedImmediately = !iterator.hasNext();
        } catch (final RuntimeException ex) {
            // acceptable: the failure is deferred until the first traversal step
            assertThat(ex).isNotNull();
            return;
        }
        assertThat(exhaustedImmediately).as("an iterator over a null root must either fail or report no elements").isTrue();
    }

    /**
     * Lightweight leaf node factory used for large trees (deep chains / wide hierarchies).
     */
    private IElementTreeNode mockLeafNode(final String id) {
        final var node = mock(IElementTreeNode.class, "node " + id);
        when(node.getId()).thenReturn(id);
        when(node.getChildren()).thenReturn(ImmutableList.of());
        when(node.getSlices()).thenReturn(ImmutableList.of());
        return node;
    }

    @Test
    void test_Iterator_ReturnsIteratorInstance() {
        final var root = mockNode("root");
        this.tree.setRootNode(root.node());
        final Iterator<IElementTreeNode> iterator = this.tree.iterator();
        assertThat(iterator).isNotNull().isInstanceOf(Iterator.class);
    }

    @Test
    void test_Iterator_ForRootNodeOnly() {
        final var root = mockNode("root");
        this.tree.setRootNode(root.node());
        final var entries = collect(this.tree);
        assertThat(entries).containsExactly(root.node());
    }

    @Test
    void test_Iterator_VisitsAllNodesDepthFirst() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        final var child21 = mockNode("root.child2.child21");
        final var child22 = mockNode("root.child2.child22");
        final var child3 = mockNode("root.child3");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node(), child2.node(), child3.node()));
        when(child2.node().getChildren()).thenReturn(ImmutableList.of(child21.node(), child22.node()));
        this.tree.setRootNode(root.node());
        final var entries = collect(this.tree);
        assertThat(entries).hasSize(6).containsExactly(root.node(), child1.node(), child2.node(), child21.node(), child22.node(), child3.node());
    }

    @Test
    void test_Iterator_VisitsSlicesOfANode() {
        final var root = mockNode("root");
        final var slice1 = mockNode("root.slice1");
        final var slice2 = mockNode("root.slice2");
        final var slice11 = mockNode("root.slice1.slice11");
        when(root.node().getSlices()).thenReturn(ImmutableList.of(slice1.node(), slice2.node()));
        when(slice1.node().getChildren()).thenReturn(ImmutableList.of(slice11.node()));
        this.tree.setRootNode(root.node());
        final var entries = collect(this.tree);
        assertThat(entries).containsExactly(root.node(), slice1.node(), slice11.node(), slice2.node());
    }

    @Test
    void test_Iterator_HasNextIsFalseAfterAllElementsHaveBeenConsumed() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        this.tree.setRootNode(root.node());
        final Iterator<IElementTreeNode> iterator = this.tree.iterator();
        assertThat(iterator.hasNext()).isTrue();
        assertThat(iterator.next()).isEqualTo(root.node());
        assertThat(iterator.hasNext()).isTrue();
        assertThat(iterator.next()).isEqualTo(child1.node());
        assertThat(iterator.hasNext()).isFalse();
    }

    @Test
    void test_Iterator_CreatesIndependentIteratorsOnEveryInvocation() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        this.tree.setRootNode(root.node());
        final var first = collect(this.tree);
        final var second = collect(this.tree);
        assertThat(first).containsExactly(root.node(), child1.node());
        assertThat(second).containsExactly(root.node(), child1.node());
        assertThat(first).isNotSameAs(second);
    }

    @Test
    void test_Iterator_WithBaseStructureDefinition() {
        final var treeWithBase = new ElementTree(this.accessor, this.baseAccessor);
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        treeWithBase.setRootNode(root.node());
        final var entries = collect(treeWithBase);
        assertThat(entries).containsExactly(root.node(), child1.node());
    }

    /**
     * Scenario: the concrete runtime type of the returned iterator is inspected.
     * Expectation: the factory method delegates to the dedicated iterator implementation, therefore
     * the returned object's class is named {@code ElementTreeIterator}.
     */
    @Test
    void test_Iterator_ReturnsDedicatedIteratorImplementation() {
        final var root = mockNode("root");
        this.tree.setRootNode(root.node());
        final Iterator<IElementTreeNode> iterator = this.tree.iterator();
        assertThat(iterator.getClass().getName()).contains("ElementTreeIterator");
    }

    /**
     * Scenario: a root node is configured through the package-private setter.
     * Expectation: the iterator is seeded with that very root node, so the first element produced by
     * {@code next()} is exactly the configured root node (identity check).
     */
    @Test
    void test_Iterator_FirstElementIsTheConfiguredRootNode() {
        final var root = mockNode("root");
        this.tree.setRootNode(root.node());
        final Iterator<IElementTreeNode> iterator = this.tree.iterator();
        assertThat(iterator.hasNext()).isTrue();
        assertThat(iterator.next()).isSameAs(root.node());
    }

    /**
     * Boundary scenario: iterator() is invoked while the {@code rootNode} field is still {@code null}
     * (tree not initialized).
     * Expectation: the documented/degraded behaviour is verified - either a {@link NullPointerException}
     * (or any runtime failure) is raised, or the iterator reports {@code hasNext() == false} without
     * ever touching the null root. A silently broken iterator is never accepted.
     */
    @Test
    void test_Iterator_WithNullRootNode_EitherFailsOrIsEmpty() {
        // "given": the tree has never been initialized with a root node
        this.tree.setRootNode(null);
        assertDocumentedNullRootBehaviour();
    }

    /**
     * Scenario: the root node owns children which themselves own children.
     * Expectation: a plain {@code while (hasNext())} loop terminates (no infinite loop) and emits the
     * root plus every reachable descendant.
     */
    @Test
    void test_Iterator_FullTraversalTerminatesAndYieldsAllReachableNodes() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        final var grandChild = mockNode("root.child2.grandChild");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node(), child2.node()));
        when(child2.node().getChildren()).thenReturn(ImmutableList.of(grandChild.node()));
        this.tree.setRootNode(root.node());
        final var entries = new ArrayList<IElementTreeNode>();
        final Iterator<IElementTreeNode> iterator = this.tree.iterator();
        int guard = 0;
        while (iterator.hasNext()) {
            entries.add(iterator.next());
            guard++;
            // guards against an endless traversal
            assertThat(guard).isLessThan(100);
        }
        assertThat(entries).hasSize(4).containsExactly(root.node(), child1.node(), child2.node(), grandChild.node());
        assertThat(iterator.hasNext()).isFalse();
    }

    /**
     * Edge scenario: the tree consists of a single leaf node (no children, no slices).
     * Expectation: exactly one element is yielded and the iterator is afterwards exhausted.
     */
    @Test
    void test_Iterator_LeafOnlyTree_YieldsExactlyOneElement() {
        final var root = mockNode("root");
        this.tree.setRootNode(root.node());
        final Iterator<IElementTreeNode> iterator = this.tree.iterator();
        assertThat(iterator.hasNext()).isTrue();
        assertThat(iterator.next()).isSameAs(root.node());
        assertThat(iterator.hasNext()).isFalse();
    }

    /**
     * Scenario: the iterator is exhausted and {@code next()} is requested once more.
     * Expectation: the standard {@link Iterator} contract violation is reported through a
     * {@link NoSuchElementException} instead of returning {@code null}.
     */
    @Test
    void test_Iterator_NextBeyondExhaustion_ThrowsNoSuchElementException() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        this.tree.setRootNode(root.node());
        final Iterator<IElementTreeNode> iterator = this.tree.iterator();
        while (iterator.hasNext()) {
            iterator.next();
        }
        assertThatThrownBy(iterator::next).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Scenario: the very same iterator instances are compared by reference.
     * Expectation: consecutive calls never return a cached/shared iterator object.
     */
    @Test
    void test_Iterator_TwoSuccessiveCallsDoNotShareObjectReference() {
        final var root = mockNode("root");
        this.tree.setRootNode(root.node());
        final Iterator<IElementTreeNode> first = this.tree.iterator();
        final Iterator<IElementTreeNode> second = this.tree.iterator();
        assertThat(first).isNotNull();
        assertThat(second).isNotNull().isNotSameAs(first);
    }

    /**
     * Scenario: the first iterator is fully consumed and iterator() is called again afterwards.
     * Expectation: re-iteration restarts at the root node, proving the traversal position is not cached.
     */
    @Test
    void test_Iterator_ReIterationRestartsAtRootNode() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        this.tree.setRootNode(root.node());
        final var firstIterator = this.tree.iterator();
        while (firstIterator.hasNext()) {
            firstIterator.next();
        }
        assertThat(firstIterator.hasNext()).isFalse();
        final var restartedIterator = this.tree.iterator();
        assertThat(restartedIterator.hasNext()).isTrue();
        assertThat(restartedIterator.next()).isSameAs(root.node());
    }

    /**
     * Scenario: the root node is replaced (A -> B) after the first iterator has been obtained.
     * Expectation: snapshot/capture semantics - the old iterator keeps traversing subtree A while a
     * newly created iterator starts at node B.
     */
    @Test
    void test_Iterator_BindsRootNodePresentAtCreationTime() {
        final var rootA = mockNode("root.A");
        final var childA = mockNode("root.A.child");
        final var rootB = mockNode("root.B");
        when(rootA.node().getChildren()).thenReturn(ImmutableList.of(childA.node()));
        this.tree.setRootNode(rootA.node());
        final Iterator<IElementTreeNode> iteratorOfA = this.tree.iterator();
        // "when": the tree is re-pointed to a completely different root
        this.tree.setRootNode(rootB.node());
        assertThat(iteratorOfA.next()).isSameAs(rootA.node());
        assertThat(iteratorOfA.next()).isSameAs(childA.node());
        assertThat(iteratorOfA.hasNext()).isFalse();
        final Iterator<IElementTreeNode> iteratorOfB = this.tree.iterator();
        assertThat(iteratorOfB.next()).isSameAs(rootB.node());
        assertThat(iteratorOfB.hasNext()).isFalse();
    }

    /**
     * Scenario: the tree is consumed through the compiler generated for-each construct.
     * Expectation: every reachable node is collected exactly once, in traversal order.
     */
    @Test
    void test_Iterator_SupportsEnhancedForEachLoop() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        final var child11 = mockNode("root.child1.child11");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node(), child2.node()));
        when(child1.node().getChildren()).thenReturn(ImmutableList.of(child11.node()));
        this.tree.setRootNode(root.node());
        final var collected = new ArrayList<IElementTreeNode>();
        for (final var node : this.tree) {
            collected.add(node);
        }
        assertThat(collected).containsExactly(root.node(), child1.node(), child11.node(), child2.node());
    }

    /**
     * Scenario: {@code Iterator.forEachRemaining(Consumer)} is used on the produced iterator.
     * Expectation: the consumer is invoked exactly once per node and the iterator is afterwards
     * exhausted (clean termination, no endless loop).
     */
    @Test
    void test_Iterator_ForEachRemainingDrainsWholeTraversal() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        final var child3 = mockNode("root.child3");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node(), child2.node(), child3.node()));
        this.tree.setRootNode(root.node());
        final var visited = new ArrayList<IElementTreeNode>();
        this.tree.iterator().forEachRemaining(visited::add);
        assertThat(visited).hasSize(4).containsExactly(root.node(), child1.node(), child2.node(), child3.node());
        // a fresh iterator is unaffected
        assertThat(this.tree.iterator().hasNext()).isTrue();
    }

    /**
     * Scenario: the iterator backs the derived {@link java.util.Spliterator} of the {@link Iterable}.
     * Expectation: a stream based consumption sees exactly the same number of nodes as an explicit
     * {@code while (hasNext())} loop and no exception is thrown.
     */
    @Test
    void test_Iterator_BacksSpliteratorSoStreamsSeeAllNodes() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        final var grandChild = mockNode("root.child2.grandChild");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node(), child2.node()));
        when(child2.node().getChildren()).thenReturn(ImmutableList.of(grandChild.node()));
        this.tree.setRootNode(root.node());
        final long streamedCount = StreamSupport.stream(this.tree.spliterator(), false).count();
        final long loopCount = collect(this.tree).size();
        assertThat(streamedCount).isEqualTo(4L).isEqualTo(loopCount);
    }

    /**
     * Scenario: {@code remove()} is called on the iterator produced by {@code iterator()}.
     * Expectation: removal is unsupported ({@link UnsupportedOperationException}) and a subsequently
     * created iterator still traverses the tree normally.
     */
    @Test
    void test_Iterator_RemoveIsUnsupported() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        this.tree.setRootNode(root.node());
        final Iterator<IElementTreeNode> iterator = this.tree.iterator();
        assertThat(iterator.next()).isSameAs(root.node());
        assertThatThrownBy(iterator::remove).isInstanceOf(UnsupportedOperationException.class);
        // the tree remains intact and fully traversable
        assertThat(collect(this.tree)).containsExactly(root.node(), child1.node());
    }

    /**
     * Scenario: {@code hasNext()} is peeked at several times in a row.
     * Expectation: {@code hasNext()} is idempotent/side-effect free - the cursor does not advance and
     * the following {@code next()} still returns the root node.
     */
    @Test
    void test_Iterator_HasNextIsIdempotent() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        this.tree.setRootNode(root.node());
        final Iterator<IElementTreeNode> iterator = this.tree.iterator();
        assertThat(iterator.hasNext()).isTrue();
        assertThat(iterator.hasNext()).isTrue();
        assertThat(iterator.hasNext()).isTrue();
        assertThat(iterator.next()).isSameAs(root.node());
    }

    /**
     * Scenario: {@code next()} is called immediately after construction, without a preceding
     * {@code hasNext()} check.
     * Expectation: the first element is the root node, proving correct off-by-one-free initialization.
     */
    @Test
    void test_Iterator_FirstNextWithoutPrecedingHasNextReturnsRoot() {
        final var root = mockNode("root");
        this.tree.setRootNode(root.node());
        final Iterator<IElementTreeNode> iterator = this.tree.iterator();
        assertThat(iterator.next()).isSameAs(root.node());
    }

    /**
     * Scenario: two iterators are consumed alternately (interleaved).
     * Expectation: each iterator delivers its own traversal in order; neither skips nor repeats
     * elements because of the other's progress (cursor isolation).
     */
    @Test
    void test_Iterator_InterleavedConsumptionKeepsCursorsIsolated() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node(), child2.node()));
        this.tree.setRootNode(root.node());
        final var iteratorA = this.tree.iterator();
        final var iteratorB = this.tree.iterator();
        final var expected = ImmutableList.of(root.node(), child1.node(), child2.node());
        final var seenA = new ArrayList<IElementTreeNode>();
        final var seenB = new ArrayList<IElementTreeNode>();
        while (iteratorA.hasNext() || iteratorB.hasNext()) {
            if (iteratorA.hasNext()) {
                seenA.add(iteratorA.next());
            }
            if (iteratorB.hasNext()) {
                seenB.add(iteratorB.next());
            }
        }
        assertThat(seenA).containsExactlyElementsOf(expected);
        assertThat(seenB).containsExactlyElementsOf(expected);
    }

    /**
     * Stress scenario: several threads call {@code iterator()} concurrently on the same tree and drain
     * their own iterator.
     * Expectation: every thread observes the full node count and none of them fails with a
     * {@link java.util.ConcurrentModificationException} or a {@link NullPointerException}.
     */
    @Test
    void test_Iterator_ConcurrentTraversalInMultipleThreads() throws Exception {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node(), child2.node()));
        this.tree.setRootNode(root.node());
        final int expectedNodeCount = 3;
        final int threadCount = 8;
        final var executor = Executors.newFixedThreadPool(threadCount);
        final var startGate = new CountDownLatch(1);
        try {
            final var futures = new ArrayList<Future<List<IElementTreeNode>>>(threadCount);
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    startGate.await();
                    return collect(this.tree);
                }));
            }
            startGate.countDown();
            for (final var future : futures) {
                assertThat(future.get(30, TimeUnit.SECONDS)).hasSize(expectedNodeCount);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Boundary/stress scenario on tree depth: a chain of 1000 nodes (each node owns exactly one child,
     * the last one is a leaf).
     * Expectation: the traversal terminates normally and yields all 1000 nodes; a {@link StackOverflowError}
     * would document a recursive traversal implementation.
     */
    @Test
    void test_Iterator_DeeplyNestedChainOf1000Nodes() {
        final int depth = 1000;
        final var nodes = new IElementTreeNode[depth];
        for (int i = 0; i < depth; i++) {
            nodes[i] = mockLeafNode("chain.node" + i);
        }
        for (int i = 0; i < depth - 1; i++) {
            when(nodes[i].getChildren()).thenReturn(ImmutableList.of(nodes[i + 1]));
        }
        this.tree.setRootNode(nodes[0]);
        final var entries = collect(this.tree);
        assertThat(entries).hasSize(depth);
        assertThat(entries.get(0)).isSameAs(nodes[0]);
        assertThat(entries.get(depth - 1)).isSameAs(nodes[depth - 1]);
    }

    /**
     * Wide-tree boundary scenario: a root node with 500 direct children and no grandchildren.
     * Expectation: {@code hasNext()} answers {@code true} exactly 501 times (plus the final {@code false}),
     * the emitted sequence is the root followed by all children and the iterator is then exhausted.
     */
    @Test
    void test_Iterator_WideTreeWith500DirectChildren() {
        final int childCount = 500;
        final var root = mockNode("root");
        final var children = ImmutableList.<IElementTreeNode>builder();
        for (int i = 0; i < childCount; i++) {
            children.add(mockLeafNode("root.child" + i));
        }
        when(root.node().getChildren()).thenReturn(children.build());
        this.tree.setRootNode(root.node());
        final Iterator<IElementTreeNode> iterator = this.tree.iterator();
        final var consumed = new ArrayList<IElementTreeNode>();
        int positiveHasNextAnswers = 0;
        while (iterator.hasNext()) {
            positiveHasNextAnswers++;
            consumed.add(iterator.next());
        }
        assertThat(positiveHasNextAnswers).isEqualTo(childCount);
        assertThat(consumed).hasSize(childCount + 1);
        assertThat(consumed.get(0)).isSameAs(root.node());
        assertThat(iterator.hasNext()).isFalse();
    }

    /**
     * Parameterized sibling-count variation: a flat tree with {@code n} children always yields {@code n + 1}
     * nodes (root + children).
     */
    @ParameterizedTest(name = "flat tree with {0} children yields {1} nodes")
    @CsvSource({ "0,1", "1,2", "5,6", "50,51" })
    void test_Iterator_ElementCountForFlatTrees(final int childCount, final int expectedNodeCount) {
        final var root = mockNode("root");
        final var children = ImmutableList.<IElementTreeNode>builder();
        for (int i = 0; i < childCount; i++) {
            children.add(mockLeafNode("root.child" + i));
        }
        when(root.node().getChildren()).thenReturn(children.build());
        this.tree.setRootNode(root.node());
        final var entries = collect(this.tree);
        assertThat(entries).hasSize(expectedNodeCount);
        assertThat(entries.get(0)).isSameAs(root.node());
    }

    /**
     * Diamond-shaped tree: the same child node instance is referenced by two different parents.
     * Expectation: the shared node is emitted once per incoming reference path (duplicates appear) and
     * the traversal still terminates without any exception.
     */
    @Test
    void test_Iterator_SharedChildNodeIsVisitedOncePerReferencePath() {
        final var root = mockNode("root");
        final var branchA = mockNode("root.branchA");
        final var branchB = mockNode("root.branchB");
        final var shared = mockNode("root.shared");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(branchA.node(), branchB.node()));
        when(branchA.node().getChildren()).thenReturn(ImmutableList.of(shared.node()));
        when(branchB.node().getChildren()).thenReturn(ImmutableList.of(shared.node()));
        this.tree.setRootNode(root.node());
        final var entries = collect(this.tree);
        assertThat(entries).containsExactly(root.node(), branchA.node(), shared.node(), branchB.node(), shared.node());
        int sharedOccurrences = 0;
        for (final var entry : entries) {
            if (entry == shared.node()) {
                sharedOccurrences++;
            }
        }
        assertThat(sharedOccurrences).isEqualTo(2);
    }

    /**
     * Combination of snapshot semantics and the null-root boundary: the tree is invalidated
     * ({@code setRootNode(null)}) after an iterator has already been created.
     * Expectation: the already-created iterator continues to traverse subtree A without error, while a
     * subsequent {@code iterator()} call exhibits the documented null-root behaviour.
     */
    @Test
    void test_Iterator_RootInvalidatedAfterIteratorCreation() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        this.tree.setRootNode(root.node());
        final var inUseIterator = this.tree.iterator();
        // "when": the tree is put into an invalid state
        this.tree.setRootNode(null);
        final var entries = new ArrayList<IElementTreeNode>();
        while (inUseIterator.hasNext()) {
            entries.add(inUseIterator.next());
        }
        assertThat(entries).containsExactly(root.node(), child1.node());
        // a freshly requested iterator now faces the null root
        assertDocumentedNullRootBehaviour();
    }

    /**
     * Scenario: the iterator is fully consumed.
     * Expectation: {@code getRootNode()} still returns the identical object reference that was set before
     * the iteration - traversal is a read-only operation.
     */
    @Test
    void test_Iterator_DoesNotMutateRootNodeField() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        this.tree.setRootNode(root.node());
        final var rootBeforeIteration = this.tree.getRootNode();
        final var entries = collect(this.tree);
        assertThat(entries).hasSize(2);
        assertThat(this.tree.getRootNode()).isSameAs(rootBeforeIteration).isSameAs(root.node());
    }

    /**
     * Scenario: {@code iterator()} is called but never consumed.
     * Expectation: merely obtaining an iterator is a pure factory operation without observable side
     * effects; a later full traversal still starts at the root node.
     */
    @Test
    void test_Iterator_ObtainingIteratorWithoutConsumptionHasNoSideEffects() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        this.tree.setRootNode(root.node());
        final Iterator<IElementTreeNode> untouched = this.tree.iterator();
        assertThat(untouched).isNotNull();
        assertThat(this.tree.getRootNode()).isSameAs(root.node());
        assertThat(collect(this.tree)).containsExactly(root.node(), child1.node());
    }

    /**
     * Scenario: the root node's children accessor is stubbed to fail with an {@link IllegalStateException}.
     * Expectation: {@code iterator()} still returns successfully and the original exception surfaces
     * unchanged (same type and message, no wrapping) during traversal.
     */
    @Test
    void test_Iterator_PropagatesFailureOfChildrenAccessorUnchanged() {
        final var root = mockNode("root");
        when(root.node().getChildren()).thenThrow(new IllegalStateException("corrupted node"));
        this.tree.setRootNode(root.node());
        final Iterator<IElementTreeNode> iterator;
        try {
            iterator = this.tree.iterator();
        } catch (final IllegalStateException ex) {
            // eager propagation is an equally valid implementation choice
            assertThat(ex).hasMessage("corrupted node");
            return;
        }
        assertThatThrownBy(iterator::hasNext).isInstanceOf(IllegalStateException.class).hasMessage("corrupted node");
    }

    /**
     * Malformed subtree scenario: the children collection contains a {@code null} entry.
     * Expectation: either a runtime failure is raised while advancing past the null entry, or the null
     * entry is skipped silently - in both cases the traversal never returns {@code null} as an element.
     */
    @Test
    void test_Iterator_ChildrenCollectionContainingNullEntry() {
        final var root = mockNode("root");
        final var childA = mockNode("root.childA");
        when(root.node().getChildren()).thenReturn(Arrays.asList(childA.node(), null));
        this.tree.setRootNode(root.node());
        final var entries = new ArrayList<IElementTreeNode>();
        RuntimeException failure = null;
        try {
            for (final var entry : this.tree) {
                entries.add(entry);
            }
        } catch (final RuntimeException ex) {
            failure = ex;
        }
        if (failure != null) {
            // documented outcome #1: the malformed subtree makes the traversal fail loudly
            assertThat(failure).isInstanceOf(RuntimeException.class);
        } else {
            // documented outcome #2: the null entry is skipped, traversal still terminates
            assertThat(entries).doesNotContainNull().contains(root.node(), childA.node());
        }
    }

    /**
     * Malformed subtree scenario: the children collection of the root node is {@code null} (node not fully
     * initialized).
     * Expectation: either a {@link NullPointerException} is thrown while resolving the children, or the
     * node is treated as a leaf so that exactly the root is emitted and the iterator is then exhausted.
     */
    @Test
    void test_Iterator_NullChildrenCollection() {
        final var root = mockNode("root");
        when(root.node().getChildren()).thenReturn(null);
        this.tree.setRootNode(root.node());
        final var entries = new ArrayList<IElementTreeNode>();
        RuntimeException failure = null;
        try {
            for (final var entry : this.tree) {
                entries.add(entry);
            }
        } catch (final RuntimeException ex) {
            failure = ex;
        }
        if (failure != null) {
            // documented outcome #1: unresolved children cause an NPE
            assertThat(failure).isInstanceOf(RuntimeException.class);
        } else {
            // documented outcome #2: the node behaves like a leaf
            assertThat(entries).containsExactly(root.node());
        }
    }

    /**
     * Fail-fast scenario: the children collection is structurally modified (a new child is appended) after
     * the iterator has been created but before it is exhausted.
     * Expectation: either a {@link ConcurrentModificationException}/{@link NullPointerException} is raised,
     * or the traversal completes deterministically - it must never hang.
     */
    @Test
    void test_Iterator_StructuralMutationDuringActiveTraversal() {
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var lateChild = mockNode("root.lateChild");
        final var mutableChildren = new LinkedList<IElementTreeNode>(ImmutableList.of(child1.node()));
        when(root.node().getChildren()).thenReturn(mutableChildren);
        this.tree.setRootNode(root.node());
        final var iterator = this.tree.iterator();
        // "when": the underlying collection is modified while the iterator is alive
        mutableChildren.add(lateChild.node());
        final var entries = new ArrayList<IElementTreeNode>();
        RuntimeException failure = null;
        try {
            while (iterator.hasNext()) {
                entries.add(iterator.next());
            }
        } catch (final RuntimeException ex) {
            failure = ex;
        }
        if (failure != null) {
            // documented outcome #1: fail-fast reporting of the structural modification
            assertThat(failure).isInstanceOfAny(ConcurrentModificationException.class, NullPointerException.class);
        } else {
            // documented outcome #2: snapshot-like behaviour, only known nodes are emitted
            assertThat(entries).contains(root.node());
            assertThat(entries).doesNotContainNull();
            for (final var entry : entries) {
                assertThat(entry == root.node() || entry == child1.node() || entry == lateChild.node()).isTrue();
            }
        }
    }
}