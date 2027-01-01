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
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assumptions;

@ExtendWith(MockitoExtension.class)
class ElementTreeNode_getSlices_Test {

    /**
     * The object under test – freshly created for every single test case.
     */
    private ElementTreeNode node;

    /**
     * Exact message produced by the {@code catch (ExecutionException)} branch of getSlices().
     */
    private static final String WRAPPER_MESSAGE = "Unable to create immutable list of slices";

    /**
     * Backing collection that rejects every read – simulates a hostile/broken slice source.
     */
    private static final class HostileSliceList extends ArrayList<IElementTreeNode> {

        private static final long serialVersionUID = 1L;

        HostileSliceList(final IElementTreeNode element) {
            super.add(element);
        }

        @Override
        public IElementTreeNode get(final int index) {
            throw new UnsupportedOperationException("read-only");
        }

        @Override
        public Iterator<IElementTreeNode> iterator() {
            throw new UnsupportedOperationException("read-only");
        }
    }

    /**
     * Loader that needs a fixed amount of time before delivering a fixed snapshot.
     */
    private static final class SlowLoader extends CacheLoader<Object, Object> {

        private final Object value;

        private final long delayMillis;

        SlowLoader(final Object value, final long delayMillis) {
            this.value = value;
            this.delayMillis = delayMillis;
        }

        @Override
        public Object load(final Object key) {
            if (isSlicesKey(key)) {
                spinMillis(delayMillis);
            }
            return value;
        }
    }

    /**
     * Instance fixture: a brand new, empty tree node for each test case.
     */
    @BeforeEach
    void setupBeforeEach() {
        node = ElementTreeNode.builder().build();
    }

    /**
     * Release the reference so a leaked node can never influence another test.
     */
    @AfterEach
    void teardownAfterEach() {
        node = null;
    }

    private IElementTreeNode mockSliceNode(String mockDescription, String localName, String sliceName) {
        final IElementTreeNode result = mock(IElementTreeNode.class, mockDescription);
        lenient().when(result.getLocalName()).thenReturn(localName);
        lenient().when(result.getSliceName()).thenReturn(Optional.of(sliceName));
        return result;
    }

    private IElementTreeNode mockPlainChildNode(String mockDescription, String localName) {
        final IElementTreeNode result = mock(IElementTreeNode.class, mockDescription);
        lenient().when(result.getLocalName()).thenReturn(localName);
        lenient().when(result.getSliceName()).thenReturn(Optional.empty());
        return result;
    }

    /**
     * Skips a test when the JVM refuses reflective access to the class internals.
     */
    private static void requireReflectiveAccess() {
        boolean usable;
        try {
            ElementTreeNode.class.getDeclaredField("nodeListCache").setAccessible(true);
            usable = true;
        } catch (RuntimeException | ReflectiveOperationException e) {
            usable = false;
        }
        Assumptions.assumeTrue(usable, "reflective access to ElementTreeNode internals is required");
    }

    /**
     * Writes a value into a (final) private instance field of the object under test.
     */
    private static void setField(final Object target, final String fieldName, final Object value) throws Exception {
        final Field field = ElementTreeNode.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Identifies the private {@code NodeListKey.SLICES} constant by its name.
     */
    private static boolean isSlicesKey(final Object key) {
        return key != null && "SLICES".equals(String.valueOf(key));
    }

    /**
     * Walks the whole cause chain (including the throwable itself).
     */
    private static boolean causeChainContains(final Throwable throwable, final Class<?> expectedType) {
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            if (expectedType.isInstance(current)) {
                return true;
            }
            if (current.getCause() == current) {
                // defensive against cyclic cause chains
                break;
            }
        }
        return false;
    }

    /**
     * True when the failure originates from a loader that produced {@code null}.
     */
//     private static boolean isInvalidCacheLoadFailure(final Throwable throwable) {
//         for (Throwable current = throwable; current != null; current = current.getCause()) {
//             if (current instanceof InvalidCacheLoadException) {
//                 return true;
//             }
//             if (current.getMessage() != null && current.getMessage().contains("returned null for key SLICES")) {
//                 return true;
//             }
//         }
//         return false;
//     }

    /**
     * Busy-wait that cannot be cut short by an interrupt flag (unlike {@code Thread.sleep}).
     */
    private static void spinMillis(final long millis) {
        final long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(millis);
        while (System.nanoTime() < deadline) {
            // intentionally empty – keeps the load artificially slow
        }
    }

    @Test
    @DisplayName("getSlices() returns an empty (but non-null) list when no slices were added")
    void test_GetSlices_ReturnsEmptyList_WhenNoSlicesWereAdded() {
        final ImmutableList<IElementTreeNode> slices = node.getSlices();
        assertNotNull(slices, "getSlices() must never return null");
        assertTrue(slices.isEmpty(), "a fresh node must not contain any slice");
        assertFalse(node.hasSlices(), "a fresh node must report hasSlices() == false");
    }

    @Test
    @DisplayName("getSlices() returns the single added slice")
    void test_GetSlices_ReturnsSingleSlice_AfterAddingOneSlice() {
        final IElementTreeNode slice1 = mockSliceNode("slice node 1", "element1", "slice1");
        node.addSlice(slice1);
        final List<IElementTreeNode> slices = node.getSlices();
        assertEquals(1, slices.size());
        assertSame(slice1, slices.get(0));
        assertTrue(node.hasSlices());
        assertSame(slice1, node.getSlice("slice1").orElseThrow());
    }

    @Test
    @DisplayName("getSlices() returns all slices in insertion order")
    void test_GetSlices_ReturnsAllSlicesInInsertionOrder() {
        final IElementTreeNode slice1 = mockSliceNode("slice node 1", "element1", "slice1");
        final IElementTreeNode slice2 = mockSliceNode("slice node 2", "element2", "slice2");
        final IElementTreeNode slice3 = mockSliceNode("slice node 3", "element3", "slice3");
        assertTrue(node.getSlices().isEmpty());
        node.addSlice(slice1);
        assertEquals(1, node.getSlices().size());
        assertSame(slice1, node.getSlices().get(0));
        node.addSlice(slice2);
        node.addSlice(slice3);
        final List<IElementTreeNode> slices = node.getSlices();
        assertEquals(3, slices.size());
        assertSame(slice1, slices.get(0));
        assertSame(slice2, slices.get(1));
        assertSame(slice3, slices.get(2));
        assertTrue(node.hasSlices());
    }

    @Test
    @DisplayName("getSlices() ignores children – children are not slices")
    void test_GetSlices_IgnoresChildren() {
        final IElementTreeNode child1 = mockPlainChildNode("child node 1", "child1");
        final IElementTreeNode child2 = mockPlainChildNode("child node 2", "child2");
        node.addChild(child1);
        node.addChild(child2);
        assertTrue(node.getSlices().isEmpty(), "children must not be reported as slices");
        assertFalse(node.hasSlices());
        assertEquals(2, node.getChildren().size(), "the children must still be available through getChildren()");
    }

    @Test
    @DisplayName("getSlices() returns an immutable list")
    void test_GetSlices_ReturnsImmutableList() {
        node.addSlice(mockSliceNode("slice node 1", "element1", "slice1"));
        final ImmutableList<IElementTreeNode> slices = node.getSlices();
        assertTrue(slices instanceof ImmutableList, "getSlices() must expose a guava ImmutableList");
        assertThrows(UnsupportedOperationException.class, () -> slices.add(mock(IElementTreeNode.class)));
        assertThrows(UnsupportedOperationException.class, () -> slices.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> slices.set(0, mock(IElementTreeNode.class)));
        assertThrows(UnsupportedOperationException.class, slices::clear);
    }

    @Test
    @DisplayName("getSlices() keeps returning a stable, consistent result across invocations")
    void test_GetSlices_ReturnsConsistentResult_OnRepeatedInvocation() {
        final IElementTreeNode slice1 = mockSliceNode("slice node 1", "element1", "slice1");
        final IElementTreeNode slice2 = mockSliceNode("slice node 2", "element2", "slice2");
        node.addSlice(slice1);
        node.addSlice(slice2);
        final List<IElementTreeNode> first = node.getSlices();
        final List<IElementTreeNode> second = node.getSlices();
        assertEquals(first, second);
        assertEquals(2, second.size());
        assertSame(slice1, second.get(0));
        assertSame(slice2, second.get(1));
    }

    @Test
    @DisplayName("getSlices() works for a node built with a snapshot element")
    void test_GetSlices_Works_ForNodeBuiltWithSnapshotElement() {
        final IElementDefinitionAccessor snapshotElement = mock(IElementDefinitionAccessor.class);
        final ElementTreeNode nodeWithSnapshot = ElementTreeNode.builder().withSnapshotElement(snapshotElement).build();
        final IElementTreeNode slice1 = mockSliceNode("slice node 1", "element1", "slice1");
        nodeWithSnapshot.addSlice(slice1);
        final List<IElementTreeNode> slices = nodeWithSnapshot.getSlices();
        assertEquals(1, slices.size());
        assertSame(slice1, slices.get(0));
    }

    @Test
    @DisplayName("the empty result of getSlices() is immutable as well")
    void test_GetSlices_EmptyResultIsImmutable() {
        final ImmutableList<IElementTreeNode> slices = node.getSlices();
        assertTrue(slices.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> slices.add(mock(IElementTreeNode.class)));
        assertThrows(UnsupportedOperationException.class, slices::clear);
    }

    @Test
    @DisplayName("getSlices() serves the cached instance – repeated calls return the very same list object")
    void test_GetSlices_ReturnsSameCachedInstance_OnRepeatedInvocation() {
        node.addSlice(mockSliceNode("slice node 1", "element1", "slice1"));
        final ImmutableList<IElementTreeNode> first = node.getSlices();
        final ImmutableList<IElementTreeNode> second = node.getSlices();
        final ImmutableList<IElementTreeNode> third = node.getSlices();
        assertSame(first, second, "the LoadingCache must hand out the cached instance");
        assertSame(second, third, "the loader must not be executed more than once");
        assertEquals(1, third.size());
    }

    @Test
    @DisplayName("getSlices() snapshots on first access – later slice registrations are not reflected")
    void test_GetSlices_CachedSnapshot_IgnoresLaterRegistrations() {
        final IElementTreeNode sliceA = mockSliceNode("slice node A", "element1", "sliceA");
        node.addSlice(sliceA);
        final ImmutableList<IElementTreeNode> cached = node.getSlices();
        node.addSlice(mockSliceNode("slice node B", "element2", "sliceB"));
        assertEquals(1, cached.size(), "the already handed out list must stay untouched");
        assertSame(cached, node.getSlices(), "the cache still serves the very first snapshot");
    }

    @Test
    @DisplayName("getSlices() and getChildren() use independent cache entries")
    void test_GetSlices_SlicesAndChildrenCacheEntries_AreIndependent() {
        final IElementTreeNode sliceA = mockSliceNode("slice A", "element1", "sliceA");
        final IElementTreeNode sliceB = mockSliceNode("slice B", "element2", "sliceB");
        final IElementTreeNode childA = mockPlainChildNode("child A", "childA");
        final IElementTreeNode childB = mockPlainChildNode("child B", "childB");
        node.addSlice(sliceA);
        node.addSlice(sliceB);
        node.addChild(childA);
        node.addChild(childB);
        final ImmutableList<IElementTreeNode> slices = node.getSlices();
        final ImmutableList<IElementTreeNode> children = node.getChildren();
        assertEquals(ImmutableList.of(sliceA, sliceB), slices);
        assertEquals(ImmutableList.of(childA, childB), children);
        assertNotSame(slices, children, "CHILDREN and SLICES are separate cache entries");
        // loading the slices must not pollute the children entry …
        assertEquals(children, node.getChildren());
        // … and vice versa
        assertSame(slices, node.getSlices());
    }

    @Test
    @DisplayName("getSlices() is consistent with hasSlices() and getSlice()")
    void test_GetSlices_ConsistentWithHasSlicesAndGetSlice() {
        // no slices registered → boolean accessor and list accessor must agree
        assertFalse(node.hasSlices());
        assertTrue(node.getSlices().isEmpty());
        final IElementTreeNode sliceA = mockSliceNode("slice A", "element1", "a");
        final IElementTreeNode sliceB = mockSliceNode("slice B", "element2", "b");
        node.addSlice(sliceA);
        node.addSlice(sliceB);
        assertTrue(node.hasSlices());
        final List<IElementTreeNode> slices = node.getSlices();
        assertEquals(2, slices.size());
        assertSame(sliceA, node.getSlice("a").orElseThrow());
        assertSame(sliceB, node.getSlice("b").orElseThrow());
        assertTrue(node.getSlice("does-not-exist").isEmpty());
    }

    @Test
    @DisplayName("getSlices() preserves duplicate registrations of the very same slice node")
    void test_GetSlices_PreservesDuplicateSliceRegistrations() {
        final IElementTreeNode slice = mockSliceNode("duplicated slice", "element1", "slice1");
        node.addSlice(slice);
        node.addSlice(slice);
        final ImmutableList<IElementTreeNode> slices = node.getSlices();
        assertEquals(2, slices.size(), "ImmutableList.copyOf() keeps duplicates");
        assertSame(slice, slices.get(0));
        assertSame(slice, slices.get(1));
        assertSame(slices.get(0), slices.get(1), "reference identity is preserved");
    }

    @Test
    @DisplayName("a node registered as child and as slice appears in both accessor results")
    void test_GetSlices_SharedNodeAppearsAsChildAndSlice() {
        final IElementTreeNode shared = mockSliceNode("shared node", "element1", "slice1");
        node.addChild(shared);
        node.addSlice(shared);
        final ImmutableList<IElementTreeNode> slices = node.getSlices();
        final ImmutableList<IElementTreeNode> children = node.getChildren();
        assertEquals(1, slices.size());
        assertEquals(1, children.size());
        assertSame(shared, slices.get(0));
        assertSame(shared, children.get(0));
        assertNotSame(slices, children, "both cache entries produce independent list instances");
        assertEquals(slices, children, "… although their content is equal");
    }

    @Test
    @DisplayName("getSlices() does not sort – insertion order is kept verbatim")
    void test_GetSlices_DoesNotSort_KeepsReverseAlphabeticalInsertionOrder() {
        final IElementTreeNode sliceNamedB = mockSliceNode("slice B", "element1", "b");
        final IElementTreeNode sliceNamedA = mockSliceNode("slice A", "element2", "a");
        final IElementTreeNode sliceNamedC = mockSliceNode("slice C", "element3", "c");
        node.addSlice(sliceNamedB);
        node.addSlice(sliceNamedA);
        node.addSlice(sliceNamedC);
        final ImmutableList<IElementTreeNode> slices = node.getSlices();
        assertEquals(ImmutableList.of(sliceNamedB, sliceNamedA, sliceNamedC), slices);
    }

    @Test
    @DisplayName("getSlices() performs a shallow structural copy only – slice nodes are never touched")
    void test_GetSlices_PerformsShallowCopyWithoutTouchingSliceNodes() {
        final IElementTreeNode mockA = mock(IElementTreeNode.class, "slice mock A");
        final IElementTreeNode mockB = mock(IElementTreeNode.class, "slice mock B");
        node.addSlice(mockA);
        node.addSlice(mockB);
        // registration itself may legitimately query the node – only the copy phase is inspected
        clearInvocations(mockA, mockB);
        final ImmutableList<IElementTreeNode> slices = node.getSlices();
        assertEquals(2, slices.size());
        assertSame(mockA, slices.get(0));
        assertSame(mockB, slices.get(1));
        verifyNoInteractions(mockA, mockB, "ImmutableList.copyOf() must not invoke equals(), hashCode(), toString() or any accessor");
    }

    @Test
    @DisplayName("the handed-out list is a defensive snapshot, not a live view of the backing collection")
    void test_GetSlices_HandedOutListIsADefensiveSnapshot() {
        final IElementTreeNode nodeA = mockSliceNode("slice A", "element1", "sliceA");
        node.addSlice(nodeA);
        final ImmutableList<IElementTreeNode> snapshot = node.getSlices();
        node.addSlice(mockSliceNode("slice B", "element2", "sliceB"));
        assertEquals(1, snapshot.size(), "growth of the backing collection must not retro-mutate the snapshot");
        assertSame(nodeA, snapshot.get(0));
    }

    @Test
    @DisplayName("getSlices() is safe under concurrent first access – all threads see the same list")
    void test_GetSlices_ConcurrentFirstAccess_YieldsIdenticalLists() throws Exception {
        final IElementTreeNode sliceA = mockSliceNode("slice A", "element1", "sliceA");
        final IElementTreeNode sliceB = mockSliceNode("slice B", "element2", "sliceB");
        final IElementTreeNode sliceC = mockSliceNode("slice C", "element3", "sliceC");
        node.addSlice(sliceA);
        node.addSlice(sliceB);
        node.addSlice(sliceC);
        final int threads = 10;
        final ExecutorService pool = Executors.newFixedThreadPool(threads);
        final CountDownLatch startGate = new CountDownLatch(1);
        final CountDownLatch doneGate = new CountDownLatch(threads);
        final List<ImmutableList<IElementTreeNode>> results = Collections.synchronizedList(new ArrayList<>());
        final List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());
        try {
            for (int i = 0; i < threads; i++) {
                pool.execute(() -> {
                    try {
                        startGate.await();
                        results.add(node.getSlices());
                    } catch (Throwable t) {
                        failures.add(t);
                    } finally {
                        doneGate.countDown();
                    }
                });
            }
            startGate.countDown();
            assertTrue(doneGate.await(15, TimeUnit.SECONDS), "all reader threads must terminate");
        } finally {
            pool.shutdownNow();
        }
        assertTrue(failures.isEmpty(), "no thread may observe an exception: " + failures);
        assertEquals(threads, results.size());
        final ImmutableList<IElementTreeNode> expected = node.getSlices();
        for (final ImmutableList<IElementTreeNode> result : results) {
            assertNotNull(result);
            assertEquals(3, result.size(), "no thread may observe a partially built list");
            assertSame(expected, result, "every thread must receive the identical cached instance");
        }
    }

    @Test
    @DisplayName("concurrent misses trigger exactly one loader execution (single-flight loading)")
    void test_GetSlices_SingleFlightLoading_LoaderRunsExactlyOnce() throws Exception {
        requireReflectiveAccess();
        final IElementTreeNode sliceA = mockSliceNode("slice A", "element1", "sliceA");
        final AtomicInteger loadCount = new AtomicInteger();
        installLoader(node, new CacheLoader<Object, Object>() {

            @Override
            public Object load(final Object key) throws Exception {
                if (!isSlicesKey(key)) {
                    return ImmutableList.of();
                }
                loadCount.incrementAndGet();
                // widen the window for concurrent misses
                spinMillis(200);
                return ImmutableList.of(sliceA);
            }
        });
        final int threads = 5;
        final ExecutorService pool = Executors.newFixedThreadPool(threads);
        final CountDownLatch startGate = new CountDownLatch(1);
        final CountDownLatch doneGate = new CountDownLatch(threads);
        final List<Object> results = Collections.synchronizedList(new ArrayList<>());
        try {
            for (int i = 0; i < threads; i++) {
                pool.execute(() -> {
                    try {
                        startGate.await();
                        results.add(node.getSlices());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        doneGate.countDown();
                    }
                });
            }
            startGate.countDown();
            assertTrue(doneGate.await(20, TimeUnit.SECONDS), "all reader threads must terminate");
        } finally {
            pool.shutdownNow();
        }
        assertEquals(1, loadCount.get(), "Guava collapses concurrent misses for the same key into a single load");
        assertEquals(threads, results.size());
        final Object first = results.get(0);
        for (final Object result : results) {
            assertSame(first, result);
        }
        assertEquals(1, ((List<?>) first).size());
    }

    @Test
    @DisplayName("getSlices() copies 1000 slices completely and without reordering")
    void test_GetSlices_HandlesLargeVolumeOfSlices() {
        final int count = 1000;
        final List<IElementTreeNode> expected = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            final IElementTreeNode slice = mock(IElementTreeNode.class, "slice" + i);
            node.addSlice(slice);
            expected.add(slice);
        }
        final ImmutableList<IElementTreeNode> slices = node.getSlices();
        assertEquals(count, slices.size(), "no truncation may occur");
        assertSame(expected.get(0), slices.get(0));
        assertSame(expected.get(count - 1), slices.get(count - 1));
        assertEquals(expected, slices, "insertion order must be preserved completely");
    }

    @Test
    @DisplayName("heavily interleaved child/slice registration routes every node correctly")
    void test_GetSlices_InterleavedRegistration_RoutesNodesCorrectly() {
        final IElementTreeNode child1 = mockPlainChildNode("child 1", "child1");
        final IElementTreeNode child2 = mockPlainChildNode("child 2", "child2");
        final IElementTreeNode child3 = mockPlainChildNode("child 3", "child3");
        final IElementTreeNode slice1 = mockSliceNode("slice 1", "element1", "slice1");
        final IElementTreeNode slice2 = mockSliceNode("slice 2", "element2", "slice2");
        final IElementTreeNode slice3 = mockSliceNode("slice 3", "element3", "slice3");
        node.addChild(child1);
        node.addSlice(slice1);
        node.addChild(child2);
        node.addSlice(slice2);
        node.addChild(child3);
        node.addSlice(slice3);
        assertEquals(ImmutableList.of(slice1, slice2, slice3), node.getSlices());
        assertEquals(ImmutableList.of(child1, child2, child3), node.getChildren());
    }

    @Test
    @DisplayName("100 consecutive getSlices() calls are all served from the cache")
    void test_GetSlices_HundredInvocations_AllServeTheSameInstance() {
        final IElementTreeNode sliceA = mockSliceNode("slice A", "element1", "sliceA");
        node.addSlice(sliceA);
        ImmutableList<IElementTreeNode> reference = null;
        for (int i = 0; i < 100; i++) {
            final ImmutableList<IElementTreeNode> current = node.getSlices();
            if (reference == null) {
                reference = current;
            }
            assertSame(reference, current, "invocation #" + i + " must be served from the cache");
            assertEquals(1, current.size());
        }
        // NOTE: the production cache is created without CacheBuilder#recordStats(), therefore
        // Guava always reports zero hits/misses – instance identity is the only observable
        // proof that the loader ran exactly once (1 miss + 99 hits).
    }

    @Test
    @DisplayName("a transient cache failure does not poison the node – a retry repopulates the cache")
    void test_GetSlices_RetryAfterTransientFailure_Succeeds() throws Exception {
        final IElementTreeNode sliceA = mockSliceNode("slice A", "element1", "sliceA");
        node.addSlice(sliceA);
        final LoadingCache<Object, Object> cache = mockCache();
        when(cache.get(any())).thenThrow(new ExecutionException(new IOException("transient failure"))).thenReturn(ImmutableList.of(sliceA));
        setField(node, "nodeListCache", cache);
        final RuntimeException first = assertThrows(RuntimeException.class, () -> node.getSlices());
        assertEquals(WRAPPER_MESSAGE, first.getMessage());
        final List<IElementTreeNode> retry = node.getSlices();
        assertEquals(1, retry.size());
        assertSame(sliceA, retry.get(0));
        verify(cache, times(2)).get(any());
    }

    @Test
    @DisplayName("the returned list honours the java.util.List read/search contract")
    void test_GetSlices_ListContract() {
        final IElementTreeNode sliceA = mockSliceNode("slice A", "element1", "sliceA");
        final IElementTreeNode sliceB = mockSliceNode("slice B", "element2", "sliceB");
        node.addSlice(sliceA);
        node.addSlice(sliceB);
        final ImmutableList<IElementTreeNode> slices = node.getSlices();
        final List<IElementTreeNode> equivalent = new ArrayList<>(Arrays.asList(sliceA, sliceB));
        assertEquals(equivalent, slices);
        assertEquals(equivalent.hashCode(), slices.hashCode(), "List.hashCode() contract");
        assertTrue(slices.contains(sliceA));
        assertFalse(slices.contains(null), "contains(null) must be null-safe and return false");
        assertEquals(0, slices.indexOf(sliceA));
        assertEquals(0, slices.lastIndexOf(sliceA));
        assertEquals(1, slices.indexOf(sliceB));
    }

    @Test
    @DisplayName("iteration, streams and derived views keep order and remain immutable")
    void test_GetSlices_TraversalSemantics() {
        final IElementTreeNode sliceA = mockSliceNode("slice A", "element1", "sliceA");
        final IElementTreeNode sliceB = mockSliceNode("slice B", "element2", "sliceB");
        final IElementTreeNode sliceC = mockSliceNode("slice C", "element3", "sliceC");
        node.addSlice(sliceA);
        node.addSlice(sliceB);
        node.addSlice(sliceC);
        final ImmutableList<IElementTreeNode> slices = node.getSlices();
        final List<IElementTreeNode> expected = Arrays.asList(sliceA, sliceB, sliceC);
        final List<IElementTreeNode> viaIterator = new ArrayList<>();
        for (final Iterator<IElementTreeNode> it = slices.iterator(); it.hasNext(); ) {
            viaIterator.add(it.next());
        }
        assertEquals(expected, viaIterator);
        assertEquals(expected, slices.stream().collect(Collectors.toList()));
        final List<IElementTreeNode> subList = slices.subList(0, 1);
        assertThrows(UnsupportedOperationException.class, () -> subList.set(0, sliceC));
        assertThrows(UnsupportedOperationException.class, () -> subList.add(sliceC));
        assertThrows(UnsupportedOperationException.class, subList::clear);
    }

    @Test
    @DisplayName("getSlices() leaves the identity/equality contract of the node untouched")
    void test_GetSlices_DoesNotChangeNodeIdentity() {
        node.addSlice(mockSliceNode("slice A", "element1", "sliceA"));
        final int hashBefore = node.hashCode();
        final boolean reflexiveBefore = node.equals(node);
        node.getSlices();
        node.getSlices();
        assertEquals(hashBefore, node.hashCode(), "the lazily populated nodeListCache is excluded from @EqualsAndHashCode");
        assertEquals(reflexiveBefore, node.equals(node));
        assertEquals(node.getSlices(), node.getSlices());
    }

    @Test
    @DisplayName("getSlices() wraps an ExecutionException of the cache into the documented RuntimeException")
    void test_GetSlices_WrapsExecutionException_IntoRuntimeException() throws Exception {
        requireReflectiveAccess();
        final LoadingCache<Object, Object> cache = mockCache();
        when(cache.get(any())).thenThrow(new ExecutionException(new IllegalStateException("broken cache")));
        setField(node, "nodeListCache", cache);
        final RuntimeException thrown = assertThrows(RuntimeException.class, () -> node.getSlices());
        assertEquals(WRAPPER_MESSAGE, thrown.getMessage());
        assertTrue(thrown.getCause() instanceof ExecutionException, "the ExecutionException must be kept as cause");
        assertTrue(thrown.getCause().getCause() instanceof IllegalStateException);
    }

    @Test
    @DisplayName("getSlices() lets unchecked cache failures propagate unchanged")
    void test_GetSlices_UncheckedCacheFailures_PropagateUnchanged() throws Exception {
        requireReflectiveAccess();
        final IllegalArgumentException boom = new IllegalArgumentException("unsupported node list key");
        final LoadingCache<Object, Object> cache = mockCache();
        when(cache.get(any())).thenThrow(boom);
        setField(node, "nodeListCache", cache);
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> node.getSlices());
        assertSame(boom, thrown, "unchecked failures must not be wrapped");
        assertFalse(WRAPPER_MESSAGE.equals(thrown.getMessage()));
    }

    @Test
    @DisplayName("a cause-less ExecutionException is still translated safely")
    void test_GetSlices_CauselessExecutionException_IsTranslatedSafely() throws Exception {
        requireReflectiveAccess();
        final ExecutionException causeless = new ExecutionException((Throwable) null);
        final LoadingCache<Object, Object> cache = mockCache();
        when(cache.get(any())).thenThrow(causeless);
        setField(node, "nodeListCache", cache);
        final RuntimeException thrown = assertThrows(RuntimeException.class, () -> node.getSlices());
        assertEquals(WRAPPER_MESSAGE, thrown.getMessage());
        assertFalse(thrown.getMessage().contains("null"), "the message must not embed 'null'");
        assertSame(causeless, thrown.getCause());
        assertNull(thrown.getCause().getCause());
    }

    @Test
    @DisplayName("repeated failures create fresh wrappers and are never cached (negative caching absent)")
    void test_GetSlices_RepeatedFailures_CreateFreshWrappers() throws Exception {
        requireReflectiveAccess();
        final LoadingCache<Object, Object> cache = mockCache();
        when(cache.get(any())).thenAnswer(invocation -> {
            throw new ExecutionException(new IllegalStateException("bad state"));
        });
        setField(node, "nodeListCache", cache);
        final RuntimeException first = assertThrows(RuntimeException.class, () -> node.getSlices());
        final RuntimeException second = assertThrows(RuntimeException.class, () -> node.getSlices());
        final RuntimeException third = assertThrows(RuntimeException.class, () -> node.getSlices());
        assertEquals(WRAPPER_MESSAGE, first.getMessage());
        assertEquals(first.getMessage(), second.getMessage());
        assertEquals(second.getMessage(), third.getMessage());
        assertNotSame(first, second, "failures must not be memoised/shared");
        assertNotSame(second, third);
        assertEquals(RuntimeException.class, first.getClass(), "the wrapper must be a plain java.lang.RuntimeException");
        verify(cache, times(3)).get(any());
    }

    @Test
    @DisplayName("a null slice collection makes the SLICES load fail – getSlices() never returns a list")
    void test_GetSlices_NullSliceCollection_FailsTheLoad() throws Exception {
        requireReflectiveAccess();
        setField(node, "sliceNodes", null);
        final RuntimeException thrown = assertThrows(RuntimeException.class, () -> node.getSlices());
        assertTrue(causeChainContains(thrown, NullPointerException.class), "the NullPointerException of ImmutableList.copyOf(null) must stay reachable");
    }

    @Test
    @DisplayName("a hostile backing collection surfaces its own exception family")
    void test_GetSlices_HostileSliceCollection_FailsTheLoad() throws Exception {
        requireReflectiveAccess();
        setField(node, "sliceNodes", new HostileSliceList(mockSliceNode("hostile", "element1", "hostile")));
        final RuntimeException thrown = assertThrows(RuntimeException.class, () -> node.getSlices());
        assertTrue(causeChainContains(thrown, UnsupportedOperationException.class), "the failure raised while copying must stay diagnosable");
    }

    @Test
    @DisplayName("racing slice registration during the first load never hands out a partially built list")
    void test_GetSlices_RacingRegistrationDuringFirstLoad() throws Exception {
        for (int i = 0; i < 50; i++) {
            node.addSlice(mockSliceNode("slice " + i, "element" + i, "slice" + i));
        }
        final IElementTreeNode lateSlice = mockSliceNode("late slice", "elementLate", "late");
        final AtomicInteger rounds = new AtomicInteger();
        final Thread writer = new Thread(() -> {
            while (rounds.getAndIncrement() < 500) {
                try {
                    node.addSlice(lateSlice);
                    node.addSlice(lateSlice);
                } catch (RuntimeException ignored) {
                    // registration may be rejected while the copy runs – that is acceptable
                }
                Thread.yield();
            }
        }, "slice-writer");
        writer.start();
        try {
            final ImmutableList<IElementTreeNode> result = node.getSlices();
            // either a complete immutable snapshot …
            assertNotNull(result);
            assertFalse(result.contains(null), "no partially copied (null filled) list may be handed out");
        } catch (final RuntimeException raceFailure) {
            // … or the copy aborted – both outcomes are acceptable for this race
            assertNotNull(raceFailure.getCause());
        } finally {
            writer.join(5000);
        }
    }

    @Test
    @DisplayName("a loader returning null leads to InvalidCacheLoadException, and a retry recovers")
    void test_GetSlices_LoaderReturningNull_ThrowsInvalidCacheLoadException() throws Exception {
        requireReflectiveAccess();
        final IElementTreeNode sliceA = mockSliceNode("slice A", "element1", "sliceA");
        final AtomicInteger invocations = new AtomicInteger();
        installLoader(node, new CacheLoader<Object, Object>() {

            @Override
            public Object load(final Object key) {
                if (!isSlicesKey(key)) {
                    return ImmutableList.of();
                }
                if (invocations.incrementAndGet() == 1) {
                    // illegal: caches forbid null values
                    return null;
                }
                return ImmutableList.of(sliceA);
            }
        });
        final RuntimeException first = assertThrows(RuntimeException.class, () -> node.getSlices());
        assertTrue(isInvalidCacheLoadFailure(first), "expected an InvalidCacheLoadException but got: " + first);
        assertFalse(WRAPPER_MESSAGE.equals(first.getMessage()), "the business wrapper must not swallow the invalid-load failure");
        final List<IElementTreeNode> retry = node.getSlices();
        assertEquals(1, retry.size(), "an invalid load must not poison the cache entry");
        assertSame(sliceA, retry.get(0));
        assertEquals(2, invocations.get());
    }

    @Test
    @DisplayName("a checked loader failure is wrapped end-to-end into the documented RuntimeException")
    void test_GetSlices_CheckedLoaderFailure_IsWrappedEndToEnd() throws Exception {
        requireReflectiveAccess();
        final IOException ioProblem = new IOException("slice source unreadable");
        installLoader(node, new CacheLoader<Object, Object>() {

            @Override
            public Object load(final Object key) throws Exception {
                throw ioProblem;
            }
        });
        final RuntimeException thrown = assertThrows(RuntimeException.class, () -> node.getSlices());
        assertEquals(WRAPPER_MESSAGE, thrown.getMessage());
        assertTrue(thrown.getCause() instanceof ExecutionException, "the ExecutionException must be part of the cause chain");
        assertSame(ioProblem, thrown.getCause().getCause(), "the original IOException must be preserved verbatim");
    }

    @Test
    @DisplayName("fatal Errors raised by the loader are not converted into the business wrapper")
    void test_GetSlices_FatalErrorsFromLoader_AreNotConverted() throws Exception {
        requireReflectiveAccess();
        // --- variant 1: StackOverflowError -------------------------------------
        final StackOverflowError fatal = new StackOverflowError();
        installLoader(node, new CacheLoader<Object, Object>() {

            @Override
            public Object load(final Object key) {
                throw fatal;
            }
        });
        final Throwable stackOverflow = assertThrows(Throwable.class, () -> node.getSlices());
        assertFalse(WRAPPER_MESSAGE.equals(stackOverflow.getMessage()), "a fatal error must not be masked by the business wrapper");
        assertTrue(causeChainContains(stackOverflow, StackOverflowError.class), "the StackOverflowError must stay diagnosable");
        // --- variant 2: AssertionError -----------------------------------------
        final ElementTreeNode secondNode = ElementTreeNode.builder().build();
        final AssertionError invariant = new AssertionError("invariant violated");
        installLoader(secondNode, new CacheLoader<Object, Object>() {

            @Override
            public Object load(final Object key) {
                throw invariant;
            }
        });
        final Throwable assertionError = assertThrows(Throwable.class, secondNode::getSlices);
        assertFalse(WRAPPER_MESSAGE.equals(assertionError.getMessage()));
        assertTrue(causeChainContains(assertionError, AssertionError.class));
    }

    @Test
    @DisplayName("a broken CHILDREN load neither breaks nor pollutes the SLICES lookup")
    void test_GetSlices_BrokenChildrenLoad_DoesNotAffectSlices() throws Exception {
        requireReflectiveAccess();
        final IElementTreeNode childA = mockPlainChildNode("child A", "childA");
        final IElementTreeNode sliceA = mockSliceNode("slice A", "element1", "sliceA");
        node.addChild(childA);
        node.addSlice(sliceA);
        // corrupt the CHILDREN source only
        setField(node, "childNodes", new ArrayList<>(Arrays.asList(childA, null)));
        final Throwable childrenFailure = assertThrows(Throwable.class, () -> node.getChildren());
        assertTrue(causeChainContains(childrenFailure, NullPointerException.class));
        // the SLICES entry is untouched …
        final ImmutableList<IElementTreeNode> slices = node.getSlices();
        assertEquals(1, slices.size());
        assertSame(sliceA, slices.get(0));
        // … and the broken CHILDREN entry stays broken (no accidental repair/pollution)
        final Throwable secondFailure = assertThrows(Throwable.class, () -> node.getChildren());
        assertTrue(causeChainContains(secondFailure, NullPointerException.class));
    }

    @Test
    @DisplayName("an interrupt flag set by the caller cannot abort the SLICES lookup")
    void test_GetSlices_CallerInterruptFlag_DoesNotAbortTheLookup() throws Exception {
        requireReflectiveAccess();
        final IElementTreeNode sliceA = mockSliceNode("slice A", "element1", "sliceA");
        installLoader(node, new SlowLoader(ImmutableList.of(sliceA), 150));
        try {
            Thread.currentThread().interrupt();
            final List<IElementTreeNode> slices = node.getSlices();
            assertEquals(1, slices.size(), "the lookup must complete despite the interrupt flag");
            assertSame(sliceA, slices.get(0));
            assertTrue(Thread.currentThread().isInterrupted(), "LoadingCache.get() is not interruptible – the status must survive");
        } finally {
            // clear the flag so no other test is affected
            Thread.interrupted();
        }
    }

    @Test
    @DisplayName("a second reader waits for the in-flight SLICES load instead of seeing a partial entry")
    void test_GetSlices_SecondReaderWaitsForInFlightLoad() throws Exception {
        requireReflectiveAccess();
        final IElementTreeNode sliceA = mockSliceNode("slice A", "element1", "sliceA");
        final CountDownLatch loaderStarted = new CountDownLatch(1);
        final CountDownLatch releaseLoader = new CountDownLatch(1);
        installLoader(node, new CacheLoader<Object, Object>() {

            @Override
            public Object load(final Object key) throws Exception {
                if (!isSlicesKey(key)) {
                    return ImmutableList.of();
                }
                loaderStarted.countDown();
                releaseLoader.await(5, TimeUnit.SECONDS);
                return ImmutableList.of(sliceA);
            }
        });
        final AtomicReference<Object> firstResult = new AtomicReference<>();
        final AtomicReference<Object> secondResult = new AtomicReference<>();
        final Thread first = new Thread(() -> firstResult.set(node.getSlices()), "slices-reader-1");
        final Thread second = new Thread(() -> secondResult.set(node.getSlices()), "slices-reader-2");
        try {
            first.start();
            assertTrue(loaderStarted.await(5, TimeUnit.SECONDS), "the loader must have been entered");
            second.start();
            // give the second reader time to arrive at the cache
            Thread.sleep(150);
            releaseLoader.countDown();
            first.join(5000);
            second.join(5000);
        } finally {
            releaseLoader.countDown();
        }
        assertFalse(first.isAlive(), "reader 1 must have completed");
        assertFalse(second.isAlive(), "reader 2 must have completed");
        assertNotNull(firstResult.get());
        assertNotNull(secondResult.get(), "reader 2 must not fail nor observe a premature empty list");
        assertSame(firstResult.get(), secondResult.get(), "both readers must receive the identical list instance");
        assertEquals(1, ((List<?>) firstResult.get()).size());
    }

    /**
     * Creates a Mockito double of the private {@code nodeListCache} collaborator.
     */
    @SuppressWarnings("unchecked")
    private static LoadingCache<Object, Object> mockCache() {
        return (LoadingCache<Object, Object>) mock(LoadingCache.class);
    }

    /**
     * Replaces the internal cache by a real Guava cache driven by a custom loader.
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static void installLoader(final ElementTreeNode target, final CacheLoader loader) throws Exception {
        final LoadingCache cache = CacheBuilder.newBuilder().build(loader);
        setField(target, "nodeListCache", cache);
    }
}