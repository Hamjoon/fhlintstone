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
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ElementTree_getNode_2_Test {

    /**
     * Dependency of the focal class: the (mocked) structure definition.
     */
    @Mock
    private IStructureDefinitionAccessor structureDefinition;

    /**
     * Optional second dependency of the focal class: the base structure definition.
     */
    @Mock
    private IStructureDefinitionAccessor baseStructureDefinition;

    /**
     * The object under test.
     */
    private ElementTree tree;

    /**
     * Simple holder pairing a mocked element definition accessor with its mocked tree node.
     */
    private static final class ElementNodePair {

        private final IElementDefinitionAccessor element;

        private final IElementTreeNode node;

        ElementNodePair(final IElementDefinitionAccessor element, final IElementTreeNode node) {
            this.element = element;
            this.node = node;
        }

        IElementDefinitionAccessor element() {
            return this.element;
        }

        IElementTreeNode node() {
            return this.node;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // "given": create the focal object with its mocked dependency
        this.tree = new ElementTree(this.structureDefinition);
    }

    @AfterEach
    void teardownAfterEach() {
        // "when": release the reference to the object under test
        this.tree = null;
    }

    private ElementNodePair mockNode(final String id) {
        final var element = mock(IElementDefinitionAccessor.class, "element " + id);
        when(element.getId()).thenReturn(Optional.of(id));
        final var node = mock(IElementTreeNode.class, "node " + id);
        when(node.getId()).thenReturn(id);
        when(node.getSnapshotElement()).thenReturn(element);
        when(node.getChildren()).thenReturn(ImmutableList.of());
        when(node.getSlices()).thenReturn(ImmutableList.of());
        return new ElementNodePair(element, node);
    }

    @Test
    void test_GetNode_String_ReturnsRootNode() {
        // given
        final var root = mockNode("root");
        this.tree.setRootNode(root.node());
        // when
        final Optional<IElementTreeNode> result = this.tree.getNode("root");
        // then
        assertThat(result).isPresent();
        assertThat(result).get().isSameAs(root.node());
    }

    @Test
    void test_GetNode_String_ReturnsChildNode() {
        // given
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node(), child2.node()));
        this.tree.setRootNode(root.node());
        // when
        final Optional<IElementTreeNode> result1 = this.tree.getNode("root.child1");
        final Optional<IElementTreeNode> result2 = this.tree.getNode("root.child2");
        // then
        assertThat(result1).isPresent();
        assertThat(result1).get().isSameAs(child1.node());
        assertThat(result2).isPresent();
        assertThat(result2).get().isSameAs(child2.node());
    }

    @Test
    void test_GetNode_String_ReturnsDeeplyNestedNode() {
        // given
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        final var child2 = mockNode("root.child2");
        final var child21 = mockNode("root.child2.child21");
        final var child22 = mockNode("root.child2.child22");
        final var child3 = mockNode("root.child3");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node(), child2.node(), child3.node()));
        when(child2.node().getChildren()).thenReturn(ImmutableList.of(child21.node(), child22.node()));
        this.tree.setRootNode(root.node());
        // when / then
        assertThat(this.tree.getNode("root")).get().isSameAs(root.node());
        assertThat(this.tree.getNode("root.child1")).get().isSameAs(child1.node());
        assertThat(this.tree.getNode("root.child2")).get().isSameAs(child2.node());
        assertThat(this.tree.getNode("root.child2.child21")).get().isSameAs(child21.node());
        assertThat(this.tree.getNode("root.child2.child22")).get().isSameAs(child22.node());
        assertThat(this.tree.getNode("root.child3")).get().isSameAs(child3.node());
    }

    @Test
    void test_GetNode_String_ReturnsSliceNode() {
        // given
        final var root = mockNode("root");
        final var slice1 = mockNode("root.slice1");
        final var slice2 = mockNode("root.slice2");
        when(root.node().getSlices()).thenReturn(ImmutableList.of(slice1.node(), slice2.node()));
        this.tree.setRootNode(root.node());
        // when / then
        assertThat(this.tree.getNode("root.slice1")).get().isSameAs(slice1.node());
        assertThat(this.tree.getNode("root.slice2")).get().isSameAs(slice2.node());
    }

    @Test
    void test_GetNode_String_ReturnsEmpty_ForUnknownId() {
        // given
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        this.tree.setRootNode(root.node());
        // when
        final Optional<IElementTreeNode> result = this.tree.getNode("something.else");
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetNode_String_ReturnsEmpty_ForNullishId() {
        // given
        final var root = mockNode("root");
        this.tree.setRootNode(root.node());
        // when
        final Optional<IElementTreeNode> result = this.tree.getNode("");
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetNode_String_IsConsistentOnRepeatedInvocation() {
        // given
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        this.tree.setRootNode(root.node());
        // when
        final Optional<IElementTreeNode> first = this.tree.getNode("root.child1");
        final Optional<IElementTreeNode> second = this.tree.getNode("root.child1");
        // then - the index is memoized, therefore the very same instance is returned
        assertThat(first).isEqualTo(second);
        assertThat(second).get().isSameAs(child1.node());
    }

    @Test
    void test_GetNode_String_WorksWithBaseStructureDefinition() {
        // given
        final ElementTree tree = new ElementTree(this.structureDefinition, this.baseStructureDefinition);
        final var root = mockNode("root");
        final var child1 = mockNode("root.child1");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child1.node()));
        tree.setRootNode(root.node());
        // when
        final Optional<IElementTreeNode> result = tree.getNode("root.child1");
        // then
        assertThat(result).isPresent();
        assertThat(result).get().isSameAs(child1.node());
        assertThat(tree.getNode("unknown")).isEmpty();
    }

    /**
     * Group 1 / case 1 - happy path: the memoized index contains the requested id, therefore the
     * {@code if} branch is taken and {@code Optional.of(index.get(id))} is returned.
     */
    @Test
    void test_GetNode_String_ReturnsRootNode_WhenIdIsPartOfTheIndex() {
        // given - a tree consisting of the single root node "Element"
        final var root = mockNode("Element");
        this.tree.setRootNode(root.node());
        // when
        final Optional<IElementTreeNode> result = this.tree.getNode("Element");
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isNotNull();
        assertThat(result.get().getId()).isEqualTo("Element");
        assertThat(result.get()).isSameAs(root.node());
    }

    /**
     * Group 1 / case 2 - lookup of a non-root sibling element ("name" next to "birthDate"):
     * proves that {@code visitAllNodes} registered <em>every</em> visited node in the index.
     */
    @Test
    void test_GetNode_String_ReturnsSiblingChildNode() {
        // given
        final var root = mockNode("Element");
        final var name = mockNode("name");
        final var birthDate = mockNode("birthDate");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(name.node(), birthDate.node()));
        this.tree.setRootNode(root.node());
        // when / then
        assertThat(this.tree.getNode("Element")).get().isSameAs(root.node());
        assertThat(this.tree.getNode("name")).get().isSameAs(name.node());
        assertThat(this.tree.getNode("birthDate")).get().isSameAs(birthDate.node());
    }

    /**
     * Group 1 / case 3 - lookup of a deeply nested / indexed FHIR path
     * ("name[0].given[0]") proves that the recursion over all tree levels feeds the index.
     */
    @Test
    void test_GetNode_String_ReturnsDeeplyNestedIndexedLeafNode() {
        // given
        final var root = mockNode("Element");
        final var name = mockNode("name");
        final var name0 = mockNode("name[0]");
        final var given = mockNode("name[0].given");
        final var given0 = mockNode("name[0].given[0]");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(name.node()));
        when(name.node().getChildren()).thenReturn(ImmutableList.of(name0.node()));
        when(name0.node().getChildren()).thenReturn(ImmutableList.of(given.node()));
        when(given.node().getChildren()).thenReturn(ImmutableList.of(given0.node()));
        this.tree.setRootNode(root.node());
        // when / then
        assertThat(this.tree.getNode("Element")).get().isSameAs(root.node());
        assertThat(this.tree.getNode("name")).get().isSameAs(name.node());
        assertThat(this.tree.getNode("name[0]")).get().isSameAs(name0.node());
        assertThat(this.tree.getNode("name[0].given")).get().isSameAs(given.node());
        assertThat(this.tree.getNode("name[0].given[0]")).get().isSameAs(given0.node());
    }

    /**
     * Group 1 / case 4 - exact-key matching: ids sharing a prefix must not be confused with each
     * other, i.e. the lookup uses {@code equals()} on the whole key, not a prefix match.
     */
    @Test
    void test_GetNode_String_UsesExactKeyMatchingInsteadOfPrefixMatching() {
        // given
        final var root = mockNode("a");
        final var ab = mockNode("a.b");
        final var ac = mockNode("a.c");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(ab.node(), ac.node()));
        this.tree.setRootNode(root.node());
        // when / then - "a.c" resolves to the node with id "a.c" and never to "a.b"
        assertThat(this.tree.getNode("a.c")).get().isSameAs(ac.node());
        assertThat(this.tree.getNode("a.c")).get().isNotSameAs(ab.node());
        assertThat(this.tree.getNode("a.b")).get().isSameAs(ab.node());
    }

    /**
     * Group 2 / cases 1-5 - unknown id, empty string, differing letter case, surrounding
     * whitespace and the literal string "null": all of these hit the {@code else} branch and
     * yield {@code Optional.empty()} without any normalization or exception.
     */
    @ParameterizedTest
    @ValueSource(strings = { "doesNotExist", "", "element", " Element ", "null" })
    void test_GetNode_String_ReturnsEmpty_WhenIdDoesNotMatchAnyNode(final String id) {
        // given - the tree only knows the ids "Element" and "name"
        final var root = mockNode("Element");
        final var name = mockNode("name");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(name.node()));
        this.tree.setRootNode(root.node());
        // when
        final Optional<IElementTreeNode> result = this.tree.getNode(id);
        // then - no exception, no trimming, no case insensitive fallback
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
    }

    /**
     * Group 2 / case 5 (explicit) - a {@code null} id is handled gracefully: no node carries a
     * {@code null} id, therefore {@code HashMap.containsKey(null)} is false and the "else" branch
     * returns {@code Optional.empty()} (neither NPE nor IAE).
     */
    @Test
    void test_GetNode_String_ReturnsEmpty_ForNullId() {
        // given
        final var root = mockNode("Element");
        this.tree.setRootNode(root.node());
        // when
        final Optional<IElementTreeNode> result = this.tree.getNode((String) null);
        // then
        assertThat(result).isEmpty();
    }

    /**
     * Group 2 / case 6 - boundary condition: a completely empty tree (no node registered) produces
     * an empty index, so even a valid looking id resolves to {@code Optional.empty()}.
     */
    @Test
    void test_GetNode_String_ReturnsEmpty_ForCompletelyEmptyTree() {
        // given - a freshly created tree without any (root) node
        final ElementTree emptyTree = new ElementTree(this.structureDefinition);
        // when
        final Optional<IElementTreeNode> result = emptyTree.getNode("Element");
        // then - visiting zero nodes yields an empty index
        assertThat(result).isEmpty();
    }

    /**
     * Group 3 / case 1 - {@code Suppliers.memoize} caches the index map, therefore repeated lookups
     * return the very same node instance.
     */
    @Test
    void test_GetNode_String_ReturnsIdenticalNodeInstance_OnRepeatedInvocation() {
        // given
        final var root = mockNode("Element");
        final var name = mockNode("name");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(name.node()));
        this.tree.setRootNode(root.node());
        // when - the first lookup builds the index, the second one reuses it
        final Optional<IElementTreeNode> first = this.tree.getNode("Element");
        final Optional<IElementTreeNode> second = this.tree.getNode("Element");
        // then
        assertThat(first).isPresent();
        assertThat(first).isEqualTo(second);
        assertThat(second.get()).isSameAs(first.get());
        assertThat(second.get()).isSameAs(root.node());
    }

    /**
     * Group 3 / case 2 - a failed lookup must neither invalidate nor corrupt the cached index: the
     * negative result is returned, but the index stays intact for later successful lookups.
     */
    @Test
    void test_GetNode_String_FailedLookupDoesNotCorruptTheMemoizedIndex() {
        // given
        final var root = mockNode("Element");
        this.tree.setRootNode(root.node());
        // when - first a miss, afterwards a hit
        final Optional<IElementTreeNode> miss = this.tree.getNode("missing");
        final Optional<IElementTreeNode> hit = this.tree.getNode("Element");
        // then
        assertThat(miss).isEmpty();
        assertThat(hit).isPresent();
        assertThat(hit.get()).isSameAs(root.node());
    }

    /**
     * Group 3 / case 3 - documented caching semantics: the index is computed once, therefore a
     * structural change performed <em>after</em> the first lookup is not reflected.
     */
    @Test
    void test_GetNode_String_DoesNotReflectStructuralChangesAfterIndexWasBuilt() {
        // given - the root node initially has no children
        final var root = mockNode("Element");
        this.tree.setRootNode(root.node());
        // when - the index is built by the first lookup ...
        assertThat(this.tree.getNode("Element")).isPresent();
        // ... and afterwards a new child node is attached to the tree
        final var lateChild = mockNode("name");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(lateChild.node()));
        // then - the stale (memoized) index does not know about the new node
        assertThat(this.tree.getNode("name")).isEmpty();
    }

    /**
     * Group 3 / case 4 - performance/behavioural check: the index supplier is evaluated at most
     * once, i.e. {@code visitAllNodes} is not re-executed for every {@code getNode} call.
     */
    @Test
    void test_GetNode_String_VisitsAllNodesOnlyOnceAcrossMultipleInvocations() {
        // given
        final var root = mockNode("Element");
        final var child = mockNode("name");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(child.node()));
        this.tree.setRootNode(root.node());
        // when - several lookups (hit and miss)
        this.tree.getNode("Element");
        this.tree.getNode("name");
        this.tree.getNode("unknown");
        this.tree.getNode("Element");
        // then - the traversal happened exactly once per node (index is memoized)
        verify(root.node(), times(1)).getChildren();
        verify(child.node(), times(1)).getChildren();
    }

    /**
     * Group 4 / case 1 - duplicate ids: two nodes report the same id, {@code Map.put} simply
     * overwrites the previous entry. Exactly one (deterministic) node is returned, no exception.
     */
    @Test
    void test_GetNode_String_DuplicateIdsResolveToASingleDeterministicNode() {
        // given - two distinct nodes that both report the id "name"
        final var root = mockNode("Element");
        final var firstDuplicate = mockNode("name");
        final var secondDuplicate = mockNode("name");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(firstDuplicate.node(), secondDuplicate.node()));
        this.tree.setRootNode(root.node());
        // when
        final Optional<IElementTreeNode> result = this.tree.getNode("name");
        // then - exactly one node is handed back (the last one written into the map)
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo("name");
        assertThat(result.get()).isIn(firstDuplicate.node(), secondDuplicate.node());
        // and - the resolution is stable across invocations
        assertThat(this.tree.getNode("name")).contains(result.get());
    }

    /**
     * Group 4 / case 2 - parent/child path ambiguity: a shorter path that matches an existing node
     * is matched exactly and never resolved to a longer descendant path.
     */
    @Test
    void test_GetNode_String_ParentNodeWinsOverItsDescendantPath() {
        // given
        final var root = mockNode("Element");
        final var name = mockNode("name");
        final var family = mockNode("name.family");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(name.node()));
        when(name.node().getChildren()).thenReturn(ImmutableList.of(family.node()));
        this.tree.setRootNode(root.node());
        // when / then
        assertThat(this.tree.getNode("name")).get().isSameAs(name.node());
        assertThat(this.tree.getNode("name.family")).get().isSameAs(family.node());
    }

    /**
     * Group 4 / case 3 - value based key comparison: an equal but distinct {@code String} instance
     * resolves to the same node because {@code HashMap} uses {@code equals()}/{@code hashCode()}.
     */
    @Test
    void test_GetNode_String_ResolvesEqualButDistinctStringInstance() {
        // given
        final var root = mockNode("Element");
        this.tree.setRootNode(root.node());
        final String equalButDifferentInstance = new String("Element");
        assertThat(equalButDifferentInstance).isNotSameAs("Element");
        // when
        final Optional<IElementTreeNode> result = this.tree.getNode(equalButDifferentInstance);
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(root.node());
    }

    /**
     * Group 5 / case 1 - the supplier body executes lazily inside {@code getNode}; therefore an
     * {@code IllegalArgumentException} raised while visiting all nodes escapes unchanged.
     */
    @Test
    void test_GetNode_String_PropagatesIllegalArgumentExceptionFromTraversal() {
        // given
        final var root = mockNode("Element");
        when(root.node().getChildren()).thenThrow(new IllegalArgumentException("Invalid structure definition"));
        this.tree.setRootNode(root.node());
        // when / then - no wrapping, no Optional
        //
        assertThatThrownBy(() -> this.tree.getNode("Element")).isInstanceOf(IllegalArgumentException.class).hasMessage("Invalid structure definition");
    }

    /**
     * Group 5 / case 2 - unchecked runtime exceptions from the traversal are not swallowed, i.e.
     * there is no try/catch around {@code indexByIdSupplier.get()}.
     */
    @Test
    void test_GetNode_String_PropagatesIllegalStateExceptionFromTraversal() {
        // given
        final var root = mockNode("Element");
        final var name = mockNode("name");
        when(root.node().getChildren()).thenReturn(ImmutableList.of(name.node()));
        when(name.node().getChildren()).thenThrow(new IllegalStateException("tree already closed"));
        this.tree.setRootNode(root.node());
        // when / then
        //
        assertThatThrownBy(() -> this.tree.getNode("name")).isInstanceOf(IllegalStateException.class).hasMessage("tree already closed");
    }

    /**
     * Group 5 / case 3 - Guava's {@code Suppliers.memoize} does NOT cache exceptions: a failed
     * index computation is retried on the following invocation (traversal counter == 2).
     */
    @Test
    void test_GetNode_String_RetriesFailedIndexComputationInsteadOfCachingTheFailure() {
        // given
        final var root = mockNode("Element");
        final AtomicInteger traversalCount = new AtomicInteger();
        final RuntimeException failure = new RuntimeException("index computation failed");
        when(root.node().getChildren()).thenAnswer(invocation -> {
            traversalCount.incrementAndGet();
            throw failure;
        });
        this.tree.setRootNode(root.node());
        // when - two invocations
        final Throwable first = catchThrowable(() -> this.tree.getNode("Element"));
        final Throwable second = catchThrowable(() -> this.tree.getNode("Element"));
        // then - the very same exception is propagated twice and the traversal ran twice
        assertThat(first).isSameAs(failure);
        assertThat(second).isSameAs(failure);
        assertThat(traversalCount).hasValue(2);
    }

    /**
     * Group 5 / case 4 - a misbehaving node contributes to the index building: the exception thrown
     * by {@code node.getId()} surfaces through {@code getNode}, although the requested id itself is
     * unrelated.
     */
    @Test
    void test_GetNode_String_PropagatesUnsupportedOperationExceptionFromNodeId() {
        // given
        final var root = mockNode("Element");
        when(root.node().getId()).thenThrow(new UnsupportedOperationException("id not available"));
        this.tree.setRootNode(root.node());
        // when / then
        //
        assertThatThrownBy(() -> this.tree.getNode("Element")).isInstanceOf(UnsupportedOperationException.class).hasMessage("id not available");
    }

    /**
     * Group 5 / case 5 - null tolerance of the index builder: the lambda assumes every visited node
     * is non-null, therefore a {@code null} visit results in a {@code NullPointerException} instead
     * of an empty {@code Optional}.
     */
//     @Test
//     void test_GetNode_String_ThrowsNullPointerWhenANullNodeIsVisited() {
//         // given - the traversal will visit exactly one "null" node
//         final var root = mockNode("Element");
//         final List<IElementTreeNode> childrenWithNull = Arrays.asList((IElementTreeNode) null);
//         when(root.node().getChildren()).thenReturn(childrenWithNull);
//         this.tree.setRootNode(root.node());
//         // when / then
//         //
//         assertThatThrownBy(() -> this.tree.getNode("Element")).isInstanceOf(NullPointerException.class);
//     }
}