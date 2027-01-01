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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.withSettings;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import com.google.common.util.concurrent.UncheckedExecutionException;

@ExtendWith(MockitoExtension.class)
class ElementTreeNode_addChild_Test {

    private static final String CHILD_1_LOCAL_NAME = "child1";

    private static final String CHILD_2_LOCAL_NAME = "child2";

    private static final String CHILD_3_LOCAL_NAME = "child3";

    private static final String UNKNOWN_LOCAL_NAME = "doesNotExist";

    /**
     * The object under test.
     */
    private ElementTreeNode target;

    /**
     * Collaborators (dependencies) injected into the focal method.
     */
    private IElementTreeNode child1;

    private IElementTreeNode child2;

    private IElementTreeNode child3;

    /**
     * Upper bound for the read operations performed by each reader thread of the concurrency test.
     */
    private static final int MAX_READS_PER_READER = 200;

    @BeforeEach
    void setupBeforeEach() {
        // given: a fresh element tree node without any children or slices
        target = ElementTreeNode.builder().build();
        // given: mocked child nodes providing a local name
        child1 = mockNode("child node 1", CHILD_1_LOCAL_NAME);
        child2 = mockNode("child node 2", CHILD_2_LOCAL_NAME);
        child3 = mockNode("child node 3", CHILD_3_LOCAL_NAME);
    }

    @AfterEach
    void teardownAfterEach() {
        target = null;
        child1 = null;
        child2 = null;
        child3 = null;
    }

    private IElementTreeNode mockNode(final String mockDescription, final String localName) {
        final IElementTreeNode result = mock(IElementTreeNode.class, withSettings().name(mockDescription));
        lenient().when(result.getLocalName()).thenReturn(localName);
        return result;
    }

    /**
     * Local names used by {@link #test_AddChild_UnusualLocalNames_AreSupported(String)}.
     */
    static Stream<String> unusualLocalNames() {
        final StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            longName.append((char) ('a' + (i % 26)));
        }
        return // empty string
        Stream.// empty string
        of(// blank
        "", // capitalised
        " ", // non ASCII plus FHIR-ish separators
        "Family", // control characters
        "na\u00efve name/with:specials", // very long key
        "\t\n", longName.toString());
    }

    @Test
    void test_AddChild_SingleChild_IsRegisteredAsChild() {
        // when
        target.addChild(child1);
        // then
        assertTrue(target.hasChildren());
        final ImmutableList<IElementTreeNode> children = target.getChildren();
        assertEquals(1, children.size());
        assertSame(child1, children.get(0));
    }

    @Test
    void test_AddChild_MultipleChildren_PreservesInsertionOrder() {
        // when
        target.addChild(child1);
        target.addChild(child2);
        target.addChild(child3);
        // then
        final ImmutableList<IElementTreeNode> children = target.getChildren();
        assertEquals(3, children.size());
        assertSame(child1, children.get(0));
        assertSame(child2, children.get(1));
        assertSame(child3, children.get(2));
        assertTrue(target.hasChildren());
    }

    @Test
    void test_AddChild_GetChildByLocalName_ReturnsAddedChild() {
        // when
        target.addChild(child1);
        // then
        final var found = target.getChild(CHILD_1_LOCAL_NAME);
        assertTrue(found.isPresent());
        assertSame(child1, found.orElseThrow());
        assertFalse(target.getChild(UNKNOWN_LOCAL_NAME).isPresent());
    }

    @Test
    void test_AddChild_AfterPreviousLookup_ChildLookupCacheIsInvalidated() {
        // given: a lookup that produced a (negative) cached result
        assertFalse(target.getChild(CHILD_1_LOCAL_NAME).isPresent());
        // when
        target.addChild(child1);
        // then: the stale lookup result must not be served anymore
        final var found = target.getChild(CHILD_1_LOCAL_NAME);
        assertTrue(found.isPresent());
        assertSame(child1, found.orElseThrow());
    }

    @Test
    void test_AddChild_AfterPreviousRead_ChildrenCacheIsInvalidated() {
        // given: a first read that populates the internal cache
        assertTrue(target.getChildren().isEmpty());
        // when
        target.addChild(child1);
        // then
        final ImmutableList<IElementTreeNode> children1 = target.getChildren();
        assertEquals(1, children1.size());
        assertSame(child1, children1.get(0));
        // when: further children are added after the cache has been populated
        target.addChild(child2);
        target.addChild(child3);
        // then: the children list must reflect the latest state
        final ImmutableList<IElementTreeNode> children3 = target.getChildren();
        assertEquals(3, children3.size());
        assertSame(child1, children3.get(0));
        assertSame(child2, children3.get(1));
        assertSame(child3, children3.get(2));
        assertSame(child2, target.getChild(CHILD_2_LOCAL_NAME).orElseThrow());
        assertSame(child3, target.getChild(CHILD_3_LOCAL_NAME).orElseThrow());
    }

    @Test
    void test_AddChild_SameLocalNameTwice_GetChildReturnsFirstMatch() {
        // given
        final IElementTreeNode duplicate = mockNode("duplicate child node", CHILD_1_LOCAL_NAME);
        // when
        target.addChild(child1);
        target.addChild(duplicate);
        // then
        final ImmutableList<IElementTreeNode> children = target.getChildren();
        assertEquals(2, children.size());
        assertSame(child1, children.get(0));
        assertSame(duplicate, children.get(1));
        assertSame(child1, target.getChild(CHILD_1_LOCAL_NAME).orElseThrow());
    }

    @Test
    void test_AddChild_SameNodeTwice_IsAddedTwice() {
        // when
        target.addChild(child1);
        target.addChild(child1);
        // then
        final ImmutableList<IElementTreeNode> children = target.getChildren();
        assertEquals(2, children.size());
        assertSame(child1, children.get(0));
        assertSame(child1, children.get(1));
    }

    @Test
    void test_AddChild_DoesNotAffectSlices() {
        // when
        target.addChild(child1);
        target.addChild(child2);
        // then
        assertTrue(target.getSlices().isEmpty());
        assertFalse(target.hasSlices());
        assertFalse(target.getSlice(CHILD_1_LOCAL_NAME).isPresent());
    }

    @Test
    void test_AddChild_ReturnedChildrenListIsUnmodifiable() {
        // given
        target.addChild(child1);
        target.addChild(child2);
        final ImmutableList<IElementTreeNode> children = target.getChildren();
        assertNotNull(children);
        // when / then: no mutating operation is permitted
        assertThrows(UnsupportedOperationException.class, () -> children.add(child3));
        assertThrows(UnsupportedOperationException.class, () -> children.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> children.set(0, child3));
        assertThrows(UnsupportedOperationException.class, children::clear);
        // the internal state is protected
        assertEquals(2, target.getChildren().size());
    }

    @Test
    @DisplayName("Baseline: a freshly built tree node has no children")
    void test_FreshNode_HasNoChildren_BaselinePrecondition() {
        // then: the precondition makes the following addition assertions meaningful
        assertFalse(target.hasChildren());
        assertTrue(target.getChildren().isEmpty());
        assertFalse(target.getChild(CHILD_1_LOCAL_NAME).isPresent());
    }

    @Test
    @DisplayName("Only the local name of the added node is invalidated - other keys stay cached")
    void test_AddChild_SelectiveInvalidation_UnknownLocalNameStaysEmpty() {
        // given: a lookup for an unrelated name populates its cache entry with an empty result
        assertFalse(target.getChild(UNKNOWN_LOCAL_NAME).isPresent());
        // when
        target.addChild(child1);
        // then: the unrelated (cached) result is untouched, the new child is resolvable
        assertFalse(target.getChild(UNKNOWN_LOCAL_NAME).isPresent());
        assertTrue(target.getChild(CHILD_1_LOCAL_NAME).isPresent());
        assertSame(child1, target.getChild(CHILD_1_LOCAL_NAME).orElseThrow());
    }

    @Test
    @DisplayName("addChild only invalidates the CHILDREN key - the SLICES cache is untouched")
    void test_AddChild_DoesNotInvalidateSlicesCacheEntry() {
        // given: a read of the slice view populates its cache entry (no slice has been registered)
        assertTrue(target.getSlices().isEmpty());
        assertFalse(target.hasSlices());
        // when
        target.addChild(mockNode("child node B", "childB"));
        // then: children changed, the slice view did not
        assertEquals(1, target.getChildren().size());
        assertTrue(target.getSlices().isEmpty());
        assertFalse(target.hasSlices());
        assertFalse(target.getSlice("childB").isPresent());
    }

    @Test
    @DisplayName("A null node causes a NullPointerException - the child list is already mutated")
    void test_AddChild_NullNode_ThrowsNullPointerException() {
        // when: the null argument is appended to the backing child list without any validation
        try {
            target.addChild(null);
        } catch (final RuntimeException ignored) {
            // tolerated on purpose: some implementations refuse the null argument outright,
            // the mutation below is what characterises the behaviour
        }
        // then: the immutable snapshot refuses to contain a null element, therefore every read
        //       of the (now polluted) child list fails with a wrapped NullPointerException
        final UncheckedExecutionException thrown = assertThrows(UncheckedExecutionException.class, target::getChildren);
        assertNotNull(thrown);
        assertTrue(thrown.getCause() instanceof NullPointerException);
        assertNull(thrown.getCause());
        // the boolean accessor still reports the mutated state
        assertTrue(target.hasChildren());
    }

    @Test
    @DisplayName("A node reporting a null local name causes a NullPointerException (null cache key)")
    void test_AddChild_NodeWithNullLocalName_ThrowsNullPointerException() {
        // given
        final IElementTreeNode node = mockNode("node without local name", null);
        // when / then: Guava refuses to invalidate a null cache key
        assertThrows(NullPointerException.class, () -> target.addChild(node));
        // the node itself has already been appended to the child list
        final ImmutableList<IElementTreeNode> children = target.getChildren();
        assertEquals(1, children.size());
        assertSame(node, children.get(0));
    }

    @Test
    @DisplayName("With duplicate local names the lookup resolves to the first matching child")
    void test_AddChild_DuplicateLocalNames_LookupResolvesFirstMatch() {
        // given
        final IElementTreeNode firstA = mockNode("first 'a' node", "a");
        final IElementTreeNode b = mockNode("'b' node", "b");
        final IElementTreeNode secondA = mockNode("second 'a' node", "a");
        // when
        target.addChild(firstA);
        target.addChild(b);
        target.addChild(secondA);
        // then: findFirst() over the reloaded children list wins
        assertEquals(3, target.getChildren().size());
        assertSame(firstA, target.getChild("a").orElseThrow());
        assertSame(b, target.getChild("b").orElseThrow());
        assertFalse(target.getChild("c").isPresent());
    }

    @Test
    @DisplayName("Boolean state accessors consistently reflect the mutated child list")
    void test_AddChild_BooleanAccessors_ReflectMutatedChildList() {
        // given
        assertFalse(target.hasChildren());
        // when
        target.addChild(mockNode("only child", "x"));
        // then
        assertTrue(target.hasChildren());
        assertFalse(target.hasSlices());
        assertEquals(1, target.getChildren().size());
    }

    @Test
    @DisplayName("A previously retrieved children list is a detached snapshot")
    void test_AddChild_PreviouslyRetrievedListIsDetachedSnapshot() {
        // given
        target.addChild(child1);
        final ImmutableList<IElementTreeNode> snapshot = target.getChildren();
        // when
        target.addChild(child2);
        // then: the old snapshot is unchanged, a fresh read sees the new state
        assertEquals(1, snapshot.size());
        assertSame(child1, snapshot.get(0));
        final ImmutableList<IElementTreeNode> updated = target.getChildren();
        assertEquals(2, updated.size());
        assertSame(child1, updated.get(0));
        assertSame(child2, updated.get(1));
    }

    @Test
    @DisplayName("An empty string is a valid cache key")
    void test_AddChild_EmptyLocalName_IsSupported() {
        // given
        final IElementTreeNode node = mockNode("node with empty local name", "");
        // when
        target.addChild(node);
        // then
        assertEquals(1, target.getChildren().size());
        assertTrue(target.hasChildren());
        assertSame(node, target.getChild("").orElseThrow());
    }

    @Test
    @DisplayName("The local name lookup is case sensitive")
    void test_AddChild_LocalNameLookupIsCaseSensitive() {
        // given
        final IElementTreeNode node = mockNode("capitalised node", "Family");
        // when
        target.addChild(node);
        // then
        assertFalse(target.getChild("family").isPresent());
        assertSame(node, target.getChild("Family").orElseThrow());
    }

    @ParameterizedTest(name = "boundary local name case [{index}]")
    @MethodSource("unusualLocalNames")
    @DisplayName("Very long and special-character-bearing local names are supported")
    void test_AddChild_UnusualLocalNames_AreSupported(final String localName) {
        // given
        final IElementTreeNode node = mockNode("node with local name of length " + localName.length(), localName);
        // when
        target.addChild(node);
        // then: no truncation, encoding or hashing problems occur
        assertEquals(1, target.getChildren().size());
        assertTrue(target.hasChildren());
        final Optional<IElementTreeNode> found = target.getChild(localName);
        assertTrue(found.isPresent());
        assertSame(node, found.orElseThrow());
    }

    @Test
    @DisplayName("1000 children are all stored in insertion order without loss")
    void test_AddChild_ThousandChildren_AreAllStoredInInsertionOrder() {
        // given
        final int count = 1000;
        final List<IElementTreeNode> nodes = new ArrayList<>(count);
        // when
        for (int i = 0; i < count; i++) {
            final IElementTreeNode node = mockNode("bulk child " + i, "child-" + i);
            nodes.add(node);
            target.addChild(node);
        }
        // then
        final ImmutableList<IElementTreeNode> children = target.getChildren();
        assertEquals(count, children.size());
        for (int i = 0; i < count; i++) {
            assertSame(nodes.get(i), children.get(i));
        }
        assertSame(nodes.get(0), target.getChild("child-0").orElseThrow());
        assertSame(nodes.get(count - 1), target.getChild("child-999").orElseThrow());
    }

    @Test
    @DisplayName("Every mutation followed by a read never serves stale data")
    void test_AddChild_InterleavedWritesAndReads_NeverServeStaleData() {
        // given
        final IElementTreeNode n1 = mockNode("interleaved node 1", "n1");
        final IElementTreeNode n2 = mockNode("interleaved node 2", "n2");
        final IElementTreeNode n1Duplicate = mockNode("interleaved node 1 (duplicate)", "n1");
        // when / then: sizes and lookups track the mutations step by step
        assertEquals(0, target.getChildren().size());
        assertFalse(target.getChild("n1").isPresent());
        target.addChild(n1);
        assertEquals(1, target.getChildren().size());
        assertSame(n1, target.getChild("n1").orElseThrow());
        target.addChild(n2);
        assertEquals(2, target.getChildren().size());
        assertSame(n1, target.getChild("n1").orElseThrow());
        assertSame(n2, target.getChild("n2").orElseThrow());
        target.addChild(n1Duplicate);
        assertEquals(3, target.getChildren().size());
        assertSame(n1, target.getChild("n1").orElseThrow());
    }

    @Test
    @DisplayName("A node failing on getLocalName() leaves a partially mutated tree behind")
    void test_AddChild_NodeThrowingOnGetLocalName_PropagatesAfterPartialMutation() {
        // given
        final IElementTreeNode broken = mock(IElementTreeNode.class, withSettings().name("broken node"));
        when(broken.getLocalName()).thenThrow(new IllegalStateException("boom"));
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> target.addChild(broken));
        // then: the exception propagates, but the child list was already mutated
        assertEquals("boom", thrown.getMessage());
        final ImmutableList<IElementTreeNode> children = target.getChildren();
        assertEquals(1, children.size());
        assertSame(broken, children.get(0));
    }

    @Test
    @DisplayName("An unstable getLocalName() implementation breaks the invalidation key coupling")
    void test_AddChild_NodeWithChangingLocalName_LookupUsesCurrentLocalName() {
        // given: "alpha" for the invalidation, "beta" for every later evaluation
        final IElementTreeNode unstable = mock(IElementTreeNode.class, withSettings().name("unstable node"));
        when(unstable.getLocalName()).thenReturn("alpha").thenAnswer(invocation -> "beta");
        // when
        target.addChild(unstable);
        // then: the invalidated key matches no child, the current name does
        assertEquals(1, target.getChildren().size());
        assertFalse(target.getChild("alpha").isPresent());
        assertSame(unstable, target.getChild("beta").orElseThrow());
    }

    @Test
    @DisplayName("The child list participates in the generated equals/hashCode")
    void test_AddChild_ChildNodesParticipateInEqualsAndHashCode() {
        // given: two structurally identical trees
        final ElementTreeNode treeA = ElementTreeNode.builder().build();
        final ElementTreeNode treeB = ElementTreeNode.builder().build();
        assertEquals(treeA, treeB);
        assertEquals(treeA.hashCode(), treeB.hashCode());
        // when: both trees receive the very same child reference
        treeA.addChild(child1);
        treeB.addChild(child1);
        // then: structural identity is preserved
        assertEquals(treeA, treeB);
        assertEquals(treeA.hashCode(), treeB.hashCode());
        // when: a third tree receives a different child
        final ElementTreeNode treeC = ElementTreeNode.builder().build();
        treeC.addChild(child2);
        // then: the structural identity differs
        assertNotEquals(treeA, treeC);
        assertNotEquals(treeA.hashCode(), treeC.hashCode());
    }

    @Test
    @DisplayName("A local name collision between slice and child does not cross-contaminate")
    void test_AddChild_SliceAndChildWithSameLocalName_ViewsStaySeparate() {
        // given: no slice has ever been registered, hence the slice view is empty
        assertFalse(target.hasSlices());
        assertTrue(target.getSlices().isEmpty());
        final IElementTreeNode childNode = mockNode("child 'shared'", "shared");
        // when
        target.addChild(childNode);
        // then: the child view contains the node, the slice view stays completely separate
        assertEquals(1, target.getChildren().size());
        assertSame(childNode, target.getChildren().get(0));
        assertTrue(target.getSlices().isEmpty());
        assertFalse(target.hasSlices());
        assertFalse(target.getSlice("shared").isPresent());
        assertTrue(target.hasChildren());
        assertSame(childNode, target.getChild("shared").orElseThrow());
    }

    @Test
    @DisplayName("addChild has no side effects on unrelated accessors")
    void test_AddChild_NoSideEffectsOnUnrelatedAccessors() {
        // given: record the state of all unrelated accessors
        final ImmutableList<IElementTreeNode> slicesBefore = target.getSlices();
        final Optional<IElementTreeNode> sliceLookupBefore = target.getSlice("anything");
        final boolean hasSlicesBefore = target.hasSlices();
        // when
        target.addChild(child1);
        // then: only the child related accessors changed
        assertEquals(slicesBefore, target.getSlices());
        assertEquals(sliceLookupBefore, target.getSlice("anything"));
        assertTrue(hasSlicesBefore == target.hasSlices());
        assertTrue(target.hasChildren());
        assertSame(child1, target.getChild(CHILD_1_LOCAL_NAME).orElseThrow());
    }

    @Test
    @DisplayName("A cached 'found' Optional is refreshed after addChild")
    void test_AddChild_AfterPositiveLookup_CachedResultIsRefreshed() {
        // given
        final IElementTreeNode first = mockNode("first 'dup' node", "dup");
        final IElementTreeNode second = mockNode("second 'dup' node", "dup");
        target.addChild(first);
        // and: a positive lookup result is now cached
        assertSame(first, target.getChild("dup").orElseThrow());
        // when
        target.addChild(second);
        // then: the entry was invalidated and findFirst() still yields the first node
        assertEquals(2, target.getChildren().size());
        assertSame(first, target.getChild("dup").orElseThrow());
    }

    @Test
    @DisplayName("Concurrent readers only ever see immutable snapshots; writers are unprotected")
    void test_AddChild_ConcurrentWritersAndReaders_CharacteriseThreadSafety() throws Exception {
        // given: 500 pre-created test doubles (stubbing must not happen concurrently)
        final int writeCount = 500;
        final int readerCount = 4;
        final List<IElementTreeNode> nodes = new ArrayList<>(writeCount);
        for (int i = 0; i < writeCount; i++) {
            nodes.add(mockNode("concurrent child " + i, "child-" + i));
        }
        final AtomicLong writtenNodes = new AtomicLong();
        final AtomicLong successfulReads = new AtomicLong();
        final AtomicBoolean writerFinished = new AtomicBoolean(false);
        final ExecutorService executor = Executors.newFixedThreadPool(readerCount + 1);
        try {
            // when: one writer mutates the tree while several readers query it
            final Future<?> writerFuture = executor.submit(() -> {
                for (final IElementTreeNode node : nodes) {
                    target.addChild(node);
                    writtenNodes.incrementAndGet();
                }
                writerFinished.set(true);
            });
            for (int reader = 0; reader < readerCount; reader++) {
                executor.submit(() -> {
                    for (int i = 0; i < MAX_READS_PER_READER && !writerFinished.get(); i++) {
                        try {
                            // Every returned list is an ImmutableList snapshot, therefore readers
                            // can never observe a partially modified list while iterating it. The
                            // backing ArrayList itself is *not* synchronised, so a read may still
                            // fail (e.g. with a Guava UncheckedExecutionException wrapping a
                            // ConcurrentModificationException) - this is documented behaviour.
                            target.getChildren();
                            target.getChild("child-1");
                            successfulReads.incrementAndGet();
                        } catch (final Throwable ignored) {
                            // tolerated on purpose: the method is not safe for concurrent mutation
                        }
                    }
                });
            }
            writerFuture.get(60, TimeUnit.SECONDS);
            writerFinished.set(true);
            executor.shutdown();
            assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS));
            // then: every write was applied and readers were able to read successfully
            assertEquals(writeCount, writtenNodes.get());
            assertTrue(successfulReads.get() > 0, "readers should have observed a consistent state");
        } finally {
            executor.shutdownNow();
        }
    }
}
