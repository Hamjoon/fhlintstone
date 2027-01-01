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
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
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
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ElementTree_visitAllNodes_Test {

    /**
     * Shared, immutable fixture used by all tests of this class.
     */
    private static IStructureDefinitionAccessor sharedStructureDefinition;

    @Mock
    private IStructureDefinitionAccessor accessor;

    private IStructureDefinitionAccessor baseStructureDefinition;

    private ElementTree tree;

    /**
     * Local subtype of {@link IElementTreeNode} used to prove that the traversal preserves the
     * runtime type of the nodes it hands over to the visitor.
     */
    private interface CustomElementTreeNode extends IElementTreeNode {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // A single, reusable (release independent) structure definition accessor is enough for all tests.
        sharedStructureDefinition = mock(IStructureDefinitionAccessor.class, "shared structure definition");
    }

    @BeforeEach
    void setupBeforeEach() {
        this.baseStructureDefinition = mock(IStructureDefinitionAccessor.class, "base structure definition");
        // GIVEN a freshly created (empty) element tree backed by the mocked structure definition
        this.tree = new ElementTree(this.accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        this.tree = null;
        this.baseStructureDefinition = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources were opened - nothing to release.
        sharedStructureDefinition = null;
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
     * Builds a full binary tree node whose breadth-first index is {@code index}; the node's id is
     * therefore "n&lt;index&gt;" which allows asserting the canonical BFS numbering afterwards.
     *
     * @param index           the breadth-first index of this node
     * @param remainingLevels number of further expansion levels below this node
     * @return the mocked node
     */
    private IElementTreeNode buildDenseNode(final int index, final int remainingLevels) {
        final var node = mock(IElementTreeNode.class, "node n" + index);
        when(node.getId()).thenReturn("n" + index);
        if (remainingLevels == 0) {
            when(node.getChildren()).thenReturn(ImmutableList.of());
            when(node.getSlices()).thenReturn(ImmutableList.of());
            return node;
        }
        final var child = buildDenseNode(2 * index + 1, remainingLevels - 1);
        final var slice = buildDenseNode(2 * index + 2, remainingLevels - 1);
        when(node.getChildren()).thenReturn(ImmutableList.of(child));
        when(node.getSlices()).thenReturn(ImmutableList.of(slice));
        return node;
    }

    @Test
    void test_VisitAllNodes_ForRootNodeOnly() {
        // GIVEN a root node without any children and without any slices (a leaf)
        final var root = mockNode("root");
        this.tree.setRootNode(root.node());
        // WHEN
        final var visited = new ArrayList<IElementTreeNode>();
        this.tree.visitAllNodes(visited::add);
        // THEN the deque is empty after the first iteration, so the visitor runs exactly once
        assertThat(visited).containsExactly(root.node());
        verify(root.node(), times(1)).getChildren();
        verify(root.node(), times(1)).getSlices();
    }

    @Test
    void test_VisitAllNodes_ForChildren() {
        // GIVEN a root with two levels of children
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        final var child21 = mockNode("root.child2.child21");
        final var child22 = mockNode("root.child2.child22");
        final var child3 = mockNode("root.child3");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node(), child2.node(), child3.node()));
        when(child2.node().getChildren()).thenReturn(ImmutableList.of(child21.node(), child22.node()));
        this.tree.setRootNode(root.node());
        // WHEN
        final var visited = new ArrayList<IElementTreeNode>();
        this.tree.visitAllNodes(visited::add);
        // THEN - breadth first: root, level one, level two
        assertThat(visited).containsExactly(root.node(), child1.node(), child2.node(), child3.node(), child21.node(), child22.node());
    }

    @Test
    void test_VisitAllNodes_ForSlices() {
        // GIVEN a root whose only descendants are slices
        final var root = mockNode("root");
        final var slice1 = mockNode("root.slice1");
        final var slice11 = mockNode("root.slice1.slice11");
        final var slice2 = mockNode("root.slice2");
        when(root.node().getSlices()).thenReturn(ImmutableList.of(slice1.node(), slice2.node()));
        when(slice1.node().getSlices()).thenReturn(ImmutableList.of(slice11.node()));
        this.tree.setRootNode(root.node());
        // WHEN
        final var visited = new ArrayList<IElementTreeNode>();
        this.tree.visitAllNodes(visited::add);
        // THEN slices are drained from the deque as well
        assertThat(visited).containsExactly(root.node(), slice1.node(), slice2.node(), slice11.node());
    }

    @Test
    void test_VisitAllNodes_ForMixedChildrenAndSlices() {
        // GIVEN a root with one child and one slice
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var slice1 = mockNode("root.slice1");
        final var child11 = mockNode("root.child1.child11");
        final var slice11 = mockNode("root.slice1.slice11");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        when(root.node().getSlices()).thenReturn(ImmutableList.of(slice1.node()));
        when(child1.node().getSlices()).thenReturn(ImmutableList.of(slice11.node()));
        when(slice1.node().getChildren()).thenReturn(ImmutableList.of(child11.node()));
        this.tree.setRootNode(root.node());
        // WHEN
        final var visited = new ArrayList<IElementTreeNode>();
        this.tree.visitAllNodes(visited::add);
        // THEN - children are queued before slices of the very same node
        assertThat(visited).containsExactly(root.node(), child1.node(), slice1.node(), slice11.node(), child11.node());
    }

    @Test
    void test_VisitAllNodes_EveryNodeIsVisitedExactlyOnce() {
        // GIVEN a small branching tree
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        final var child21 = mockNode("root.child2.child21");
        final var slice1 = mockNode("root.slice1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node(), child2.node()));
        when(root.node().getSlices()).thenReturn(ImmutableList.of(slice1.node()));
        when(child2.node().getChildren()).thenReturn(ImmutableList.of(child21.node()));
        this.tree.setRootNode(root.node());
        // WHEN
        final var counter = new AtomicInteger();
        final var visited = new ArrayList<IElementTreeNode>();
        this.tree.visitAllNodes(node -> {
            visited.add(node);
            counter.incrementAndGet();
        });
        // THEN
        assertThat(counter.get()).isEqualTo(5);
        assertThat(visited).doesNotHaveDuplicates().containsExactlyInAnyOrder(root.node(), child1.node(), child2.node(), child21.node(), slice1.node());
    }

    @Test
    void test_VisitAllNodes_WithBaseStructureDefinition() {
        // GIVEN
        final var treeWithBase = new ElementTree(this.accessor, this.baseStructureDefinition);
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        treeWithBase.setRootNode(root.node());
        // WHEN
        final var visited = new ArrayList<IElementTreeNode>();
        treeWithBase.visitAllNodes(visited::add);
        // THEN
        assertThat(visited).containsExactly(root.node(), child1.node());
    }

    @Test
    void test_VisitAllNodes_DoesNotTouchTheStructureDefinition() {
        // GIVEN
        final var root = mockNode("root");
        this.tree.setRootNode(root.node());
        // WHEN
        assertThatCode(() -> this.tree.visitAllNodes(node -> {
            /* no-op visitor */
        })).doesNotThrowAnyException();
        // THEN
        verify(this.accessor, never()).getElementByPath(org.mockito.ArgumentMatchers.anyString());
        verify(this.accessor, never()).getSnapshotElement();
    }

    @Test
    void test_VisitAllNodes_ForMultiLevelTreeWithChildrenAndSlices() {
        // GIVEN root -> [c1, c2]; c1 -> children [c1_1] + slices [c1_s1]; c2 -> slices [c2_s1]
        final var root = mockNode("root");
        final var c1 = mockNode("c1");
        final var c2 = mockNode("c2");
        final var c11 = mockNode("c1.c1_1");
        final var c1s1 = mockNode("c1.c1_s1");
        final var c2s1 = mockNode("c2.c2_s1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(c1.node(), c2.node()));
        when(c1.node().getChildren()).thenReturn(ImmutableList.of(c11.node()));
        when(c1.node().getSlices()).thenReturn(ImmutableList.of(c1s1.node()));
        when(c2.node().getSlices()).thenReturn(ImmutableList.of(c2s1.node()));
        this.tree.setRootNode(root.node());
        // WHEN
        final var visited = new ArrayList<IElementTreeNode>();
        this.tree.visitAllNodes(visited::add);
        // THEN - six accepts, one per node, in strict breadth-first order
        assertThat(visited).containsExactly(root.node(), c1.node(), c2.node(), c11.node(), c1s1.node(), c2s1.node());
    }

    @Test
    void test_VisitAllNodes_ForWideTreeWithHundredChildren() {
        // GIVEN a root with 100 leaf children
        final var root = mockNode("root");
        final var children = new ArrayList<IElementTreeNode>();
        for (int i = 0; i < 100; i++) {
            final var child = mock(IElementTreeNode.class, "wide child " + i);
            when(child.getChildren()).thenReturn(ImmutableList.of());
            when(child.getSlices()).thenReturn(ImmutableList.of());
            children.add(child);
        }
        when(root.node().getChildren()).thenReturn(children);
        this.tree.setRootNode(root.node());
        // WHEN
        final var counter = new AtomicInteger();
        assertThatCode(() -> this.tree.visitAllNodes(node -> counter.incrementAndGet())).doesNotThrowAnyException();
        // THEN root + 100 children = 101 accepts
        assertThat(counter.get()).isEqualTo(101);
    }

    @Test
    @SuppressWarnings("unchecked")
    void test_VisitAllNodes_VerifiesTheVisitorIsCalledOncePerNodeInOrder() {
        // GIVEN
        final var root = mockNode("root");
        final var childA = mockNode("childA");
        final var childB = mockNode("childB");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(childA.node(), childB.node()));
        this.tree.setRootNode(root.node());
        final var visitor = mock(Consumer.class);
        // WHEN
        this.tree.visitAllNodes(visitor);
        // THEN - accept() is called exactly once per node, in breadth-first order, never with null
        final InOrder inOrder = inOrder(visitor);
        inOrder.verify(visitor).accept(root.node());
        inOrder.verify(visitor).accept(childA.node());
        inOrder.verify(visitor).accept(childB.node());
        verify(visitor, times(3)).accept(any());
        verify(visitor, never()).accept(null);
    }

    @Test
    void test_VisitAllNodes_PropagatesExceptionThrownByTheVisitor() {
        // GIVEN
        final var root = mockNode("root");
        final var childA = mockNode("childA");
        final var childB = mockNode("childB");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(childA.node(), childB.node()));
        this.tree.setRootNode(root.node());
        final var visited = new ArrayList<IElementTreeNode>();
        // WHEN / THEN - the exception is not swallowed and aborts the traversal immediately
        assertThatThrownBy(() -> this.tree.visitAllNodes(node -> {
            visited.add(node);
            if (node == childA.node()) {
                throw new IllegalStateException("boom");
            }
        })).isInstanceOf(IllegalStateException.class).hasMessage("boom");
        assertThat(visited).containsExactly(root.node(), childA.node());
        assertThat(visited).doesNotContain(childB.node());
    }

    @Test
    void test_VisitAllNodes_WithNoOpVisitorCompletesNormally() {
        // GIVEN
        final var root = mockNode("root");
        final var childA = mockNode("childA");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(childA.node()));
        this.tree.setRootNode(root.node());
        // WHEN / THEN - a visitor without side effects does not alter the traversal
        assertThatCode(() -> this.tree.visitAllNodes(node -> {
            /* no-op */
        })).doesNotThrowAnyException();
    }

    @Test
    void test_VisitAllNodes_ForMissingRootNodeThrowsNullPointerException() {
        // GIVEN a freshly created tree without any root node
        final var visited = new ArrayList<IElementTreeNode>();
        // WHEN / THEN - the null root is dequeued and dereferenced, the visitor is never called
        assertThatThrownBy(() -> this.tree.visitAllNodes(visited::add)).isInstanceOf(NullPointerException.class);
        assertThat(visited).isEmpty();
    }

    @Test
    void test_VisitAllNodes_ForNullVisitorThrowsNullPointerException() {
        // GIVEN
        final var root = mockNode("root");
        this.tree.setRootNode(root.node());
        // WHEN / THEN - the method does not validate its parameter, the NPE surfaces from accept()
        assertThatThrownBy(() -> this.tree.visitAllNodes(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_VisitAllNodes_ForNullChildrenCollectionThrowsNullPointerException() {
        // GIVEN a root whose getChildren() returns null instead of an empty collection
        final var root = mockNode("root");
        doReturn(null).when(root.node()).getChildren();
        this.tree.setRootNode(root.node());
        final var visited = new ArrayList<IElementTreeNode>();
        // WHEN / THEN - LinkedList.addAll(null) fails before the callback for that node
        assertThatThrownBy(() -> this.tree.visitAllNodes(visited::add)).isInstanceOf(NullPointerException.class);
        assertThat(visited).isEmpty();
    }

    @Test
    void test_VisitAllNodes_ForNullSlicesCollectionThrowsNullPointerException() {
        // GIVEN a root whose getSlices() returns null
        final var root = mockNode("root");
        doReturn(null).when(root.node()).getSlices();
        this.tree.setRootNode(root.node());
        final var visited = new ArrayList<IElementTreeNode>();
        // WHEN / THEN
        assertThatThrownBy(() -> this.tree.visitAllNodes(visited::add)).isInstanceOf(NullPointerException.class);
        assertThat(visited).isEmpty();
    }

    @Test
    void test_VisitAllNodes_ForSkewedTreeVisitsNodesLevelByLevel() {
        // GIVEN root -> [c1, c2]; c1 -> [c1_1]; c1_1 -> [c1_1_1]; c2 is a leaf
        final var root = mockNode("root");
        final var c1 = mockNode("c1");
        final var c2 = mockNode("c2");
        final var c11 = mockNode("c1_1");
        final var c111 = mockNode("c1_1_1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(c1.node(), c2.node()));
        when(c1.node().getChildren()).thenReturn(ImmutableList.of(c11.node()));
        when(c11.node().getChildren()).thenReturn(ImmutableList.of(c111.node()));
        this.tree.setRootNode(root.node());
        // WHEN
        final var visited = new ArrayList<IElementTreeNode>();
        this.tree.visitAllNodes(visited::add);
        // THEN - a depth-first strategy would have yielded [root, c1, c1_1, c1_1_1, c2]
        assertThat(visited).containsExactly(root.node(), c1.node(), c2.node(), c11.node(), c111.node());
    }

    @Test
    void test_VisitAllNodes_ForNodesReachedExclusivelyThroughSlices() {
        // GIVEN root -> slices [s1]; s1 -> children [s1_c1] + slices [s1_s1]
        final var root = mockNode("root");
        final var s1 = mockNode("s1");
        final var s1c1 = mockNode("s1_c1");
        final var s1s1 = mockNode("s1_s1");
        when(root.node().getSlices()).thenReturn(ImmutableList.of(s1.node()));
        when(s1.node().getChildren()).thenReturn(ImmutableList.of(s1c1.node()));
        when(s1.node().getSlices()).thenReturn(ImmutableList.of(s1s1.node()));
        this.tree.setRootNode(root.node());
        // WHEN
        final var visited = new ArrayList<IElementTreeNode>();
        this.tree.visitAllNodes(visited::add);
        // THEN - descendants reachable only via slices are traversed recursively
        assertThat(visited).containsExactly(root.node(), s1.node(), s1c1.node(), s1s1.node());
    }

    @Test
    void test_VisitAllNodes_ForDenseBinaryTreeVisitsEveryNodeExactlyOnce() {
        // GIVEN a full binary tree with 6 levels (every internal node has one child and one slice)
        // 2^(5+1) - 1 = 63 nodes
        final int expansionLevels = 5;
        final var root = buildDenseNode(0, expansionLevels);
        this.tree.setRootNode(root);
        // WHEN
        final var visited = new ArrayList<IElementTreeNode>();
        final var callIndex = new AtomicInteger(-1);
        this.tree.visitAllNodes(node -> {
            visited.add(node);
            callIndex.incrementAndGet();
        });
        // THEN - every node exactly once and in canonical breadth-first numbering (index i at call i)
        assertThat(visited).hasSize(63).doesNotHaveDuplicates();
        for (int i = 0; i < visited.size(); i++) {
            assertThat(visited.get(i).getId()).isEqualTo("n" + i);
        }
        assertThat(callIndex.get()).isEqualTo(62);
    }

    @Test
    void test_VisitAllNodes_ForSharedNodeReferenceVisitsItOncePerPath() {
        // GIVEN the very same node instance 'shared' is referenced by root and by 'other'
        final var root = mockNode("root");
        final var shared = mockNode("shared");
        final var other = mockNode("other");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(shared.node(), other.node()));
        when(other.node().getChildren()).thenReturn(ImmutableList.of(shared.node()));
        this.tree.setRootNode(root.node());
        // WHEN
        final var visited = new ArrayList<IElementTreeNode>();
        this.tree.visitAllNodes(visited::add);
        // THEN - traversal is occurrence based, there is no identity de-duplication
        assertThat(visited).containsExactly(root.node(), shared.node(), other.node(), shared.node());
        assertThat(visited.stream().filter(node -> node == shared.node()).count()).isEqualTo(2);
    }

    @Test
    void test_VisitAllNodes_ForSelfReferencingNodeIsOnlyAbortedByTheVisitor() {
        // GIVEN a cyclic tree: root -> children [a]; a -> slices [a] (a contains itself)
        final var root = mockNode("root");
        final var a = mockNode("a");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(a.node()));
        when(a.node().getSlices()).thenReturn(ImmutableList.of(a.node()));
        this.tree.setRootNode(root.node());
        // GIVEN a visitor that aborts after 10 acceptances (there is no cycle detection!)
        final var counter = new AtomicInteger();
        final Consumer<IElementTreeNode> visitor = node -> {
            if (counter.incrementAndGet() >= 10) {
                throw new IllegalStateException("abort");
            }
        };
        // WHEN / THEN - the traversal never ends on its own, only the exception stops it (timeout guard)
        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> assertThatThrownBy(() -> this.tree.visitAllNodes(visitor)).isInstanceOf(IllegalStateException.class).hasMessage("abort"));
        assertThat(counter.get()).isEqualTo(10);
    }

    @Test
    void test_VisitAllNodes_ForVeryDeepChainDoesNotOverflowTheStack() {
        // GIVEN a linear chain of 10_000 nodes: node_i -> child node_(i+1)
        final int depth = 10_000;
        final var nodes = new IElementTreeNode[depth];
        for (int i = 0; i < depth; i++) {
            nodes[i] = mock(IElementTreeNode.class, "chain node " + i);
        }
        for (int i = 0; i < depth - 1; i++) {
            when(nodes[i].getChildren()).thenReturn(ImmutableList.of(nodes[i + 1]));
        }
        this.tree.setRootNode(nodes[0]);
        // WHEN
        final var counter = new AtomicInteger();
        final var last = new AtomicReference<IElementTreeNode>();
        assertThatCode(() -> this.tree.visitAllNodes(node -> {
            last.set(node);
            counter.incrementAndGet();
        })).doesNotThrowAnyException();
        // THEN - no StackOverflowError, the whole chain is drained from the heap allocated deque
        assertThat(counter.get()).isEqualTo(depth);
        assertThat(last.get()).isSameAs(nodes[depth - 1]);
    }

    @Test
    void test_VisitAllNodes_ForChainWithSlicesAtEveryLevel() {
        // GIVEN root -> [c1 | r1]; c1 -> [c2 | r2]; c2 -> [c3 | r3]; c3 is a leaf
        final var root = mockNode("root");
        final var c1 = mockNode("c1");
        final var r1 = mockNode("r1");
        final var c2 = mockNode("c2");
        final var r2 = mockNode("r2");
        final var c3 = mockNode("c3");
        final var r3 = mockNode("r3");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(c1.node()));
        when(root.node().getSlices()).thenReturn(ImmutableList.of(r1.node()));
        when(c1.node().getChildren()).thenReturn(ImmutableList.of(c2.node()));
        when(c1.node().getSlices()).thenReturn(ImmutableList.of(r2.node()));
        when(c2.node().getChildren()).thenReturn(ImmutableList.of(c3.node()));
        when(c2.node().getSlices()).thenReturn(ImmutableList.of(r3.node()));
        this.tree.setRootNode(root.node());
        // WHEN
        final var visited = new ArrayList<IElementTreeNode>();
        this.tree.visitAllNodes(visited::add);
        // THEN - 7 accepts, every node exactly once, slices interleaved with the child chain
        assertThat(visited).hasSize(7).doesNotHaveDuplicates().containsExactly(root.node(), c1.node(), r1.node(), c2.node(), r2.node(), c3.node(), r3.node());
    }

    @Test
    void test_VisitAllNodes_ForNullEntryInsideChildrenCollectionThrowsNullPointerException() {
        // GIVEN a root whose children collection contains a single null element
        final var root = mockNode("root");
        doReturn(Arrays.asList((IElementTreeNode) null)).when(root.node()).getChildren();
        this.tree.setRootNode(root.node());
        final var visited = new ArrayList<IElementTreeNode>();
        // WHEN / THEN - the null entry only fails when it is dequeued; the root itself was already
        // accepted because accept() runs after the addAll(...) calls of the current node.
        assertThatThrownBy(() -> this.tree.visitAllNodes(visited::add)).isInstanceOf(NullPointerException.class);
        assertThat(visited).containsExactly(root.node());
    }

    @Test
    void test_VisitAllNodes_ForNullEntryInsideSlicesCollectionThrowsNullPointerException() {
        // GIVEN a root without children but with a null slice entry
        final var root = mockNode("root");
        doReturn(Arrays.asList((IElementTreeNode) null)).when(root.node()).getSlices();
        this.tree.setRootNode(root.node());
        final var visited = new ArrayList<IElementTreeNode>();
        // WHEN / THEN - symmetric handling of the slices branch
        assertThatThrownBy(() -> this.tree.visitAllNodes(visited::add)).isInstanceOf(NullPointerException.class);
        assertThat(visited).containsExactly(root.node());
    }

    @Test
    void test_VisitAllNodes_IgnoresChildrenAddedDuringTraversal() {
        // GIVEN a mutable children collection for the root
        final var root = mockNode("root");
        final var childA = mockNode("childA");
        final var lateChild = mockNode("lateChild");
        final var rootChildren = new ArrayList<IElementTreeNode>(List.of(childA.node()));
        when(root.node().getChildren()).thenReturn(rootChildren);
        this.tree.setRootNode(root.node());
        final var visited = new ArrayList<IElementTreeNode>();
        // WHEN the visitor mutates the tree while the root is being processed
        this.tree.visitAllNodes(node -> {
            visited.add(node);
            if (node == root.node()) {
                rootChildren.add(lateChild.node());
            }
        });
        // THEN - the children were copied into the deque before accept(), so 'lateChild' is ignored
        assertThat(visited).containsExactly(root.node(), childA.node());
        assertThat(visited).doesNotContain(lateChild.node());
    }

    @Test
    void test_VisitAllNodes_ForShrinkingChildrenCollection() {
        // GIVEN a node whose getChildren() returns [child] once and an empty list afterwards
        final var root = mockNode("root");
        final var child = mockNode("child");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child.node()), ImmutableList.<IElementTreeNode>of());
        this.tree.setRootNode(root.node());
        final var visited = new ArrayList<IElementTreeNode>();
        // WHEN
        assertThatCode(() -> this.tree.visitAllNodes(visited::add)).doesNotThrowAnyException();
        // THEN - addAll() copies immediately, so no CME and no repeated visits occur
        assertThat(visited).containsExactly(root.node(), child.node());
    }

    @Test
    void test_VisitAllNodes_DoesNotMutateTheChildrenAndSlicesCollections() {
        // GIVEN
        final var root = mockNode("root");
        final var childA = mockNode("childA");
        final var childB = mockNode("childB");
        final var rootChildren = ImmutableList.of(childA.node(), childB.node());
        when(root.node().getChildren()).thenReturn(rootChildren);
        this.tree.setRootNode(root.node());
        // WHEN
        this.tree.visitAllNodes(node -> {
            /* read-only visitor */
        });
        // THEN - visitAllNodes only reads the collections, it never consumes or clears them
        assertThat(root.node().getChildren()).isSameAs(rootChildren).hasSize(2);
        assertThat(root.node().getSlices()).isEmpty();
        assertThat(childA.node().getChildren()).isEmpty();
        assertThat(childA.node().getSlices()).isEmpty();
        assertThat(childB.node().getChildren()).isEmpty();
        assertThat(childB.node().getSlices()).isEmpty();
    }

    @Test
    void test_VisitAllNodes_IsRepeatableWithTheSameVisitor() {
        // GIVEN
        final var root = mockNode("root");
        final var childA = mockNode("childA");
        final var childB = mockNode("childB");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(childA.node(), childB.node()));
        this.tree.setRootNode(root.node());
        final var visited = new ArrayList<IElementTreeNode>();
        final Consumer<IElementTreeNode> visitor = visited::add;
        // WHEN the very same consumer is used for two consecutive traversals
        this.tree.visitAllNodes(visitor);
        this.tree.visitAllNodes(visitor);
        // THEN - the working deque is method local, no state leaks between the calls
        assertThat(visited).containsExactly(root.node(), childA.node(), childB.node(), root.node(), childA.node(), childB.node());
    }

    @Test
    void test_VisitAllNodes_AlwaysUsesTheCurrentRootNode() {
        // GIVEN a tree whose root is a leaf 'root1'
        final var root1 = mockNode("root1");
        this.tree.setRootNode(root1.node());
        final var firstRun = new ArrayList<IElementTreeNode>();
        // WHEN
        this.tree.visitAllNodes(firstRun::add);
        // THEN
        assertThat(firstRun).containsExactly(root1.node());
        // GIVEN the root is replaced by a completely new node
        final var root2 = mockNode("root2");
        final var childOfRoot2 = mockNode("root2.child");
        when(root2.node().getChildren()).thenReturn(ImmutableList.of(childOfRoot2.node()));
        this.tree.setRootNode(root2.node());
        final var secondRun = new ArrayList<IElementTreeNode>();
        // WHEN
        this.tree.visitAllNodes(secondRun::add);
        // THEN - no node of the old subtree is visited anymore
        assertThat(secondRun).containsExactly(root2.node(), childOfRoot2.node());
        assertThat(secondRun).doesNotContain(root1.node());
    }

    @Test
    void test_VisitAllNodes_PassesTheOriginalNodeInstancesToTheVisitor() {
        // GIVEN
        final var root = mockNode("root");
        final var childA = mockNode("childA");
        final var childB = mockNode("childB");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(childA.node(), childB.node()));
        this.tree.setRootNode(root.node());
        final var captured = new ArrayList<IElementTreeNode>();
        // WHEN
        this.tree.visitAllNodes(captured::add);
        // THEN - identity equality holds: no copies, wrappers or proxies are handed over
        assertThat(captured.get(0)).isSameAs(root.node());
        assertThat(captured.get(1)).isSameAs(childA.node());
        assertThat(captured.get(2)).isSameAs(childB.node());
        assertThat(captured).allSatisfy(node -> assertThat(node).isIn(root.node(), childA.node(), childB.node()));
    }

    @Test
    void test_VisitAllNodes_PreservesTheRuntimeTypeOfTheNodes() {
        // GIVEN a root implemented by a concrete subtype of IElementTreeNode
        final var custom = mock(CustomElementTreeNode.class, "custom node");
        when(custom.getChildren()).thenReturn(ImmutableList.of());
        when(custom.getSlices()).thenReturn(ImmutableList.of());
        this.tree.setRootNode(custom);
        final var visited = new ArrayList<IElementTreeNode>();
        // WHEN
        assertThatCode(() -> this.tree.visitAllNodes(visited::add)).doesNotThrowAnyException();
        // THEN - the concrete subtype reaches the visitor and can be cast without a CCE
        assertThat(visited).hasSize(1);
        assertThat(visited.get(0)).isInstanceOf(CustomElementTreeNode.class).isSameAs(custom);
        final var casted = (CustomElementTreeNode) visited.get(0);
        assertThat(casted.getId()).isEqualTo(custom.getId());
    }

    @Test
    void test_VisitAllNodes_PropagatesExceptionThrownByGetChildren() {
        // GIVEN a root whose getChildren() blows up
        final var root = mockNode("root");
        when(root.node().getChildren()).thenThrow(new UnsupportedOperationException("children not resolvable"));
        this.tree.setRootNode(root.node());
        final var visited = new ArrayList<IElementTreeNode>();
        // WHEN / THEN - the failure happens before the callback, so the root is never reported
        assertThatThrownBy(() -> this.tree.visitAllNodes(visited::add)).isInstanceOf(UnsupportedOperationException.class).hasMessage("children not resolvable");
        assertThat(visited).isEmpty();
        verify(root.node(), never()).getSlices();
    }

    @Test
    void test_VisitAllNodes_PropagatesExceptionThrownByGetSlices() {
        // GIVEN a root whose getSlices() blows up (children are read successfully)
        final var root = mockNode("root");
        when(root.node().getSlices()).thenThrow(new IllegalStateException("slice resolution failed"));
        this.tree.setRootNode(root.node());
        final var visited = new ArrayList<IElementTreeNode>();
        // WHEN / THEN - accept() runs only after BOTH addAll(...) calls, so no callback happens
        assertThatThrownBy(() -> this.tree.visitAllNodes(visited::add)).isInstanceOf(IllegalStateException.class).hasMessage("slice resolution failed");
        assertThat(visited).isEmpty();
        verify(root.node(), times(1)).getChildren();
    }

    @Test
    void test_VisitAllNodes_StopsAtTheNodeWhoseAccessorThrows() {
        // GIVEN root -> [childA] where childA.getChildren() throws
        final var root = mockNode("root");
        final var childA = mockNode("childA");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(childA.node()));
        when(childA.node().getChildren()).thenThrow(new IllegalArgumentException("malformed element definition"));
        this.tree.setRootNode(root.node());
        final var visited = new ArrayList<IElementTreeNode>();
        // WHEN / THEN - already visited nodes stay reported, the traversal stops at the failing node
        assertThatThrownBy(() -> this.tree.visitAllNodes(visited::add)).isInstanceOf(IllegalArgumentException.class).hasMessage("malformed element definition");
        assertThat(visited).containsExactly(root.node());
        verify(childA.node(), never()).getSlices();
    }

    @Test
    void test_VisitAllNodes_PropagatesTheOriginalExceptionInstance() {
        // GIVEN a pre-created throwable
        final var boom = new RuntimeException("boom");
        final var root = mockNode("root");
        when(root.node().getChildren()).thenThrow(boom);
        this.tree.setRootNode(root.node());
        // WHEN / THEN - there is no try/catch, so the very same instance reaches the caller
        assertThatThrownBy(() -> this.tree.visitAllNodes(node -> {
            /* no-op */
        })).isSameAs(boom);
    }

    @Test
    void test_VisitAllNodes_PropagatesErrorThrownByAccessor() {
        // GIVEN a root whose accessor throws an Error (not an Exception)
        final var root = mockNode("root");
        when(root.node().getChildren()).thenThrow(new AssertionError("element tree invariant violated"));
        this.tree.setRootNode(root.node());
        final var visited = new ArrayList<IElementTreeNode>();
        // WHEN / THEN - Throwables are forwarded verbatim, nothing is swallowed or compensated
        assertThatThrownBy(() -> this.tree.visitAllNodes(visited::add)).isInstanceOf(AssertionError.class).hasMessage("element tree invariant violated");
        assertThat(visited).isEmpty();
    }
}