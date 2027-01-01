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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.InvalidCacheLoadException;
import com.google.common.cache.LoadingCache;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Assumptions;
import org.mockito.stubbing.Answer;

@ExtendWith(MockitoExtension.class)
class ElementTreeNode_getChildren_Test {

    /**
     * Shared, immutable expectation for an empty result. Initialized once for all tests.
     */
    private static ImmutableList<IElementTreeNode> emptyChildren;

    /**
     * The subject under test - recreated for every single test.
     */
    private ElementTreeNode node;

    /**
     * Collaborators / dependencies of the subject under test.
     */
    private IElementTreeNode child1;

    private IElementTreeNode child2;

    private IElementTreeNode child3;

    private IElementTreeNode slice1;

    private static final String DOCUMENTED_FAILURE_MESSAGE = "Unable to create immutable list of children";

    private static final long TIMEOUT_SECONDS = 20L;

    private static final class ObservableCollection implements Collection<IElementTreeNode> {

        private final ArrayList<IElementTreeNode> delegate;

        private final CountDownLatch iterationStarted;

        private final CountDownLatch releaseGate;

        private final Runnable onFirstElement;

        private final long delayMillis;

        private ObservableCollection(final ArrayList<IElementTreeNode> delegate, final CountDownLatch iterationStarted, final CountDownLatch releaseGate, final Runnable onFirstElement, final long delayMillis) {
            this.delegate = delegate;
            this.iterationStarted = iterationStarted;
            this.releaseGate = releaseGate;
            this.onFirstElement = onFirstElement;
            this.delayMillis = delayMillis;
        }

        static ObservableCollection delayed(final ArrayList<IElementTreeNode> delegate, final CountDownLatch iterationStarted, final long delayMillis) {
            return new ObservableCollection(delegate, iterationStarted, null, null, delayMillis);
        }

        static ObservableCollection gated(final ArrayList<IElementTreeNode> delegate, final CountDownLatch iterationStarted, final CountDownLatch releaseGate) {
            return new ObservableCollection(delegate, iterationStarted, releaseGate, null, 0L);
        }

        static ObservableCollection withSideEffect(final ArrayList<IElementTreeNode> delegate, final Runnable onFirstElement) {
            return new ObservableCollection(delegate, null, null, onFirstElement, 0L);
        }

        @Override
        public Iterator<IElementTreeNode> iterator() {
            return new Iterator<IElementTreeNode>() {

                private final Iterator<IElementTreeNode> wrapped = delegate.iterator();

                private boolean firstElementPending = true;

                @Override
                public boolean hasNext() {
                    return wrapped.hasNext();
                }

                @Override
                public IElementTreeNode next() {
                    if (firstElementPending) {
                        firstElementPending = false;
                        if (iterationStarted != null) {
                            iterationStarted.countDown();
                        }
                        if (onFirstElement != null) {
                            onFirstElement.run();
                        }
                        if (releaseGate != null) {
                            awaitQuietly(releaseGate);
                        }
                        if (delayMillis > 0L) {
                            sleepQuietly(delayMillis);
                        }
                    }
                    return wrapped.next();
                }
            };
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(final Object o) {
            return delegate.contains(o);
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(final T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean add(final IElementTreeNode element) {
            return delegate.add(element);
        }

        @Override
        public boolean remove(final Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(final Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(final Collection<? extends IElementTreeNode> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean removeAll(final Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(final Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }
    }

    private static final class FailingCollection implements Collection<IElementTreeNode> {

        private final Throwable failure;

        FailingCollection(final Throwable failure) {
            this.failure = failure;
        }

        @Override
        public Iterator<IElementTreeNode> iterator() {
            throw sneakyThrow(failure);
        }

        @Override
        public int size() {
            return 2;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(final Object o) {
            return false;
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(final T[] a) {
            return a;
        }

        @Override
        public boolean add(final IElementTreeNode element) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(final Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(final Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(final Collection<? extends IElementTreeNode> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(final Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(final Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Heavyweight, immutable and stateless resources are created only once.
        emptyChildren = ImmutableList.of();
    }

    @BeforeEach
    void setupBeforeEach() {
        // 'given'
        node = ElementTreeNode.builder().build();
        child1 = mockNode("node 1", "child1");
        child2 = mockNode("node 2", "child2");
        child3 = mockNode("node 3", "child3");
        slice1 = mockSlice("slice 1", "child1", "slice1");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release all per-test references so nothing leaks between tests.
        node = null;
        child1 = null;
        child2 = null;
        child3 = null;
        slice1 = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        emptyChildren = null;
    }

    private IElementTreeNode mockNode(String mockDescription, String localName) {
        final var result = mock(IElementTreeNode.class, mockDescription);
        lenient().when(result.getLocalName()).thenReturn(localName);
        lenient().when(result.getSliceName()).thenReturn(Optional.empty());
        return result;
    }

    private IElementTreeNode mockSlice(String mockDescription, String localName, String sliceName) {
        final var result = mock(IElementTreeNode.class, mockDescription);
        lenient().when(result.getLocalName()).thenReturn(localName);
        lenient().when(result.getSliceName()).thenReturn(Optional.of(sliceName));
        return result;
    }

    private static IElementTreeNode placeholderNode(final int index) {
        return (IElementTreeNode) Proxy.newProxyInstance(IElementTreeNode.class.getClassLoader(), new Class<?>[] { IElementTreeNode.class }, (proxy, method, args) -> {
            switch(method.getName()) {
                case "toString":
                    return "placeholder#" + index;
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                default:
                    return null;
            }
        });
    }

    private static Field findField(final Class<?> type, final String name) {
        try {
            final Field field = type.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (final NoSuchFieldException e) {
            throw new IllegalStateException("Expected field '" + name + "' on " + type.getName(), e);
        }
    }

    private static void setInternalState(final Object target, final String fieldName, final Object value) {
        try {
            findField(target.getClass(), fieldName).set(target, value);
        } catch (final IllegalAccessException e) {
            throw new IllegalStateException("Cannot write field '" + fieldName + "'", e);
        }
    }

    private static Object getInternalState(final Object target, final String fieldName) {
        try {
            return findField(target.getClass(), fieldName).get(target);
        } catch (final IllegalAccessException e) {
            throw new IllegalStateException("Cannot read field '" + fieldName + "'", e);
        }
    }

    private static Class<?> nodeListKeyType() {
        return Arrays.stream(ElementTreeNode.class.getDeclaredClasses()).filter(type -> "NodeListKey".equals(type.getSimpleName())).findFirst().orElseThrow(() -> new IllegalStateException("NodeListKey not found"));
    }

    private static Object nodeListKey(final String name) {
        for (final Object constant : nodeListKeyType().getEnumConstants()) {
            if (name.equals(((Enum<?>) constant).name())) {
                return constant;
            }
        }
        throw new IllegalArgumentException("Unknown NodeListKey: " + name);
    }

    private static ElementTreeNode allocateWithoutInitialisers() {
        try {
            final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            final Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            final Object unsafe = theUnsafe.get(null);
            final Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (ElementTreeNode) allocateInstance.invoke(unsafe, ElementTreeNode.class);
        } catch (final ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }

    private static Answer<Object> throwing(final Throwable throwable) {
        return invocation -> {
            throw throwable;
        };
    }

    private static Answer<Object> returning(final Object value) {
        return invocation -> value;
    }

    private static ExecutorService newDaemonPool(final int threads) {
        final AtomicInteger counter = new AtomicInteger();
        return Executors.newFixedThreadPool(threads, runnable -> {
            final Thread thread = new Thread(runnable, "getChildren-worker-" + counter.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        });
    }

    private static void awaitQuietly(final CountDownLatch latch) {
        try {
            latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void sleepQuietly(final long millis) {
        try {
            Thread.sleep(millis);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    void test_GetChildren_ReturnsEmptyList_OnFreshNode() {
        // given
        final var nodeUnderTest = this.node;
        // when
        final ImmutableList<IElementTreeNode> children = nodeUnderTest.getChildren();
        // then
        assertNotNull(children, "getChildren() must never return null");
        assertEquals(emptyChildren, children);
        assertTrue(children.isEmpty(), "A fresh node must not have any children");
    }

    @Test
    void test_GetChildren_ReturnsAddedChildren_InInsertionOrder() {
        // given
        final var nodeUnderTest = this.node;
        nodeUnderTest.addChild(this.child1);
        nodeUnderTest.addChild(this.child2);
        nodeUnderTest.addChild(this.child3);
        // when
        final ImmutableList<IElementTreeNode> children = nodeUnderTest.getChildren();
        // then
        assertNotNull(children);
        assertEquals(3, children.size());
        assertSame(this.child1, children.get(0));
        assertSame(this.child2, children.get(1));
        assertSame(this.child3, children.get(2));
        assertEquals(Arrays.asList(this.child1, this.child2, this.child3), List.copyOf(children));
    }

    @Test
    void test_GetChildren_ReturnsImmutableList() {
        // given
        final var nodeUnderTest = this.node;
        nodeUnderTest.addChild(this.child1);
        final ImmutableList<IElementTreeNode> children = nodeUnderTest.getChildren();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> children.add(this.child2));
        assertThrows(UnsupportedOperationException.class, () -> children.set(0, this.child3));
        assertThrows(UnsupportedOperationException.class, children::clear);
    }

    @Test
    void test_GetChildren_IsConsistent_OnRepeatedInvocation() {
        // given
        final var nodeUnderTest = this.node;
        nodeUnderTest.addChild(this.child1);
        nodeUnderTest.addChild(this.child2);
        // when
        final ImmutableList<IElementTreeNode> first = nodeUnderTest.getChildren();
        final ImmutableList<IElementTreeNode> second = nodeUnderTest.getChildren();
        // then - the node caches its node lists, hence the very same instance is returned
        assertNotNull(first);
        assertNotNull(second);
        assertSame(first, second);
        assertEquals(2, second.size());
        assertSame(this.child1, second.get(0));
        assertSame(this.child2, second.get(1));
    }

    @Test
    void test_GetChildren_IgnoresSlices() {
        // given
        final var nodeUnderTest = this.node;
        nodeUnderTest.addSlice(this.slice1);
        // when
        final ImmutableList<IElementTreeNode> children = nodeUnderTest.getChildren();
        final ImmutableList<IElementTreeNode> slices = nodeUnderTest.getSlices();
        // then
        assertNotNull(children);
        assertTrue(children.isEmpty(), "Slices must not be reported as children");
        assertFalse(slices.isEmpty(), "Sanity check: the slice has been registered");
        assertSame(this.slice1, slices.get(0));
    }

    @Test
    void test_GetChildren_IsIndependentOfOtherInstances() {
        // given
        final var otherNode = ElementTreeNode.builder().build();
        this.node.addChild(this.child1);
        otherNode.addChild(this.child2);
        // when
        final ImmutableList<IElementTreeNode> children = this.node.getChildren();
        final ImmutableList<IElementTreeNode> otherChildren = otherNode.getChildren();
        // then
        assertEquals(1, children.size());
        assertSame(this.child1, children.get(0));
        assertEquals(1, otherChildren.size());
        assertSame(this.child2, otherChildren.get(0));
    }

    @Test
    void test_GetChildren_UninitialisedBackingField_IsPinned() {
        final var uninitialised = ElementTreeNode.builder().build();
        setInternalState(uninitialised, "childNodes", null);
        final Throwable failure = assertThrows(Throwable.class, uninitialised::getChildren);
        assertTrue(failure.getCause() instanceof NullPointerException, "the NPE of ImmutableList.copyOf(null) must be preserved as cause, but was: " + failure);
        assertFalse(DOCUMENTED_FAILURE_MESSAGE.equals(failure.getMessage()), "the loader failure must not be translated into the documented RuntimeException");
    }

    @Test
    void test_GetChildren_SingleAndMultipleChildren() {
        final var single = ElementTreeNode.builder().build();
        single.addChild(this.child1);
        final ImmutableList<IElementTreeNode> singleChildren = single.getChildren();
        assertEquals(1, singleChildren.size());
        assertSame(this.child1, singleChildren.get(0), "elements are shared, not copied");
        final var ordered = ElementTreeNode.builder().build();
        ordered.addChild(this.child1);
        ordered.addChild(this.child2);
        ordered.addChild(this.child3);
        final ImmutableList<IElementTreeNode> orderedChildren = ordered.getChildren();
        assertEquals(3, orderedChildren.size());
        assertEquals(Arrays.asList(this.child1, this.child2, this.child3), List.copyOf(orderedChildren));
        final var corrupted = ElementTreeNode.builder().build();
        final List<IElementTreeNode> withNull = new ArrayList<>();
        withNull.add(this.child1);
        withNull.add(null);
        withNull.add(this.child3);
        setInternalState(corrupted, "childNodes", withNull);
        final Throwable failure = assertThrows(Throwable.class, corrupted::getChildren);
        assertTrue(failure.getCause() instanceof NullPointerException, "ImmutableList.copyOf rejects null elements, but got: " + failure);
    }

    @Test
    void test_GetChildren_ReturnedListIsImmutableAndDefensive() {
        final var nodeUnderTest = this.node;
        final ArrayList<IElementTreeNode> backing = new ArrayList<>();
        backing.add(this.child1);
        setInternalState(nodeUnderTest, "childNodes", backing);
        final ImmutableList<IElementTreeNode> children = nodeUnderTest.getChildren();
        assertTrue(children instanceof ImmutableList, "getChildren() must expose a Guava ImmutableList");
        assertThrows(UnsupportedOperationException.class, () -> children.add(this.child2));
        assertThrows(UnsupportedOperationException.class, () -> children.add(0, this.child2));
        assertThrows(UnsupportedOperationException.class, () -> children.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> children.set(0, this.child3));
        assertThrows(UnsupportedOperationException.class, children::clear);
        backing.add(this.child2);
        assertEquals(1, children.size(), "the snapshot is a defensive copy");
        assertEquals(2, backing.size(), "sanity check: the source collection did grow");
    }

    @Test
    void test_GetChildren_MemoisesTheChildrenList() {
        final var nodeUnderTest = this.node;
        final List<Object> loadedKeys = new ArrayList<>();
        installRecordingCache(nodeUnderTest, loadedKeys);
        nodeUnderTest.addChild(this.child1);
        nodeUnderTest.addChild(this.child2);
        final ImmutableList<IElementTreeNode> first = nodeUnderTest.getChildren();
        final ImmutableList<IElementTreeNode> second = nodeUnderTest.getChildren();
        assertEquals(first, second);
        assertSame(first, second);
        assertEquals(1, loadedKeys.size(), "the loader must be executed exactly once");
        nodeUnderTest.addChild(this.child3);
        final ImmutableList<IElementTreeNode> stale = nodeUnderTest.getChildren();
        assertEquals(2, stale.size(), "the cached snapshot is stale by design");
        assertFalse(stale.contains(this.child3));
        assertEquals(1, loadedKeys.size());
        assertEquals("CHILDREN", ((Enum<?>) loadedKeys.get(0)).name(), "getChildren() must always request NodeListKey.CHILDREN");
    }

    @Test
    void test_GetChildren_IsIndependentOfSlices() {
        final var mixed = ElementTreeNode.builder().build();
        mixed.addChild(this.child1);
        mixed.addSlice(this.slice1);
        final ImmutableList<IElementTreeNode> mixedChildren = mixed.getChildren();
        assertEquals(ImmutableList.of(this.child1), mixedChildren);
        assertEquals(ImmutableList.of(this.slice1), mixed.getSlices());
        final var sliceOnly = ElementTreeNode.builder().build();
        sliceOnly.addSlice(this.slice1);
        assertTrue(sliceOnly.getChildren().isEmpty(), "slices must never leak into the children list");
        assertFalse(sliceOnly.getSlices().isEmpty());
        final var noSlices = ElementTreeNode.builder().build();
        noSlices.addChild(this.child1);
        setInternalState(noSlices, "sliceNodes", null);
        assertEquals(ImmutableList.of(this.child1), noSlices.getChildren(), "the CHILDREN and SLICES cache slots are loaded independently");
    }

    @Test
    void test_GetChildren_ExceptionHandlingPaths() throws Exception {
        final var translating = ElementTreeNode.builder().build();
        final ExecutionException executionException = new ExecutionException(new IllegalStateException("loader failure"));
        installStubCache(translating, throwing(executionException));
        final RuntimeException translated = assertThrows(RuntimeException.class, translating::getChildren);
        assertEquals(DOCUMENTED_FAILURE_MESSAGE, translated.getMessage());
        assertSame(executionException, translated.getCause());
        final var passing = ElementTreeNode.builder().build();
        final com.google.common.util.concurrent.UncheckedExecutionException unchecked = new com.google.common.util.concurrent.UncheckedExecutionException(new IllegalStateException("unchecked failure"));
        installStubCache(passing, throwing(unchecked));
        final Throwable propagated = assertThrows(Throwable.class, passing::getChildren);
        assertSame(unchecked, propagated, "UncheckedExecutionException must not be wrapped");
        final var healthy = ElementTreeNode.builder().build();
        healthy.addChild(this.child1);
        final ImmutableList<IElementTreeNode> children = healthy.getChildren();
        assertEquals(ImmutableList.of(this.child1), children);
    }

    @Test
    void test_GetChildren_CacheEntryIdentityAndSingleLoad() {
        final var nodeUnderTest = this.node;
        nodeUnderTest.addChild(this.child1);
        final ImmutableList<IElementTreeNode> first = nodeUnderTest.getChildren();
        final ImmutableList<IElementTreeNode> second = nodeUnderTest.getChildren();
        assertSame(first, second);
        assertEquals(System.identityHashCode(first), System.identityHashCode(second));
        final LoadingCache<Object, Object> cache = cacheOf(nodeUnderTest);
        assertEquals(1, cache.asMap().size(), "exactly one cache entry must exist");
        assertTrue(cache.asMap().containsKey(nodeListKey("CHILDREN")));
        assertFalse(cache.asMap().containsKey(nodeListKey("SLICES")));
        nodeUnderTest.addSlice(this.slice1);
        final ImmutableList<IElementTreeNode> slices = nodeUnderTest.getSlices();
        assertEquals(2, cache.asMap().size());
        assertSame(first, nodeUnderTest.getChildren(), "the CHILDREN instance is reused");
        assertFalse(slices.isEmpty());
    }

    @Test
    void test_GetChildren_SharesElementReferences() {
        final var parent = ElementTreeNode.builder().build();
        final var childNode = ElementTreeNode.builder().build();
        parent.addChild(childNode);
        final ImmutableList<IElementTreeNode> snapshot = parent.getChildren();
        final var grandChild = ElementTreeNode.builder().build();
        childNode.addChild(grandChild);
        assertEquals(1, snapshot.size());
        assertSame(childNode, snapshot.get(0));
        assertEquals(1, ((IElementTreeNode) snapshot.get(0)).getChildren().size(), "state changes of a child are visible through the snapshot");
        final var shrinking = ElementTreeNode.builder().build();
        final ArrayList<IElementTreeNode> backing = new ArrayList<>();
        backing.add(this.child1);
        backing.add(this.child2);
        setInternalState(shrinking, "childNodes", backing);
        final ImmutableList<IElementTreeNode> list1 = shrinking.getChildren();
        backing.remove(this.child2);
        final ImmutableList<IElementTreeNode> list2 = shrinking.getChildren();
        assertEquals(2, list1.size());
        assertEquals(2, list2.size());
        assertSame(list1, list2, "there is no invalidation hook");
    }

    @Test
    void test_GetChildren_DuplicatesAndSelfReferences() {
        final var duplicated = ElementTreeNode.builder().build();
        duplicated.addChild(this.child1);
        duplicated.addChild(this.child1);
        final ImmutableList<IElementTreeNode> duplicatedChildren = duplicated.getChildren();
        assertEquals(2, duplicatedChildren.size());
        assertSame(this.child1, duplicatedChildren.get(0));
        assertSame(this.child1, duplicatedChildren.get(1));
        final var selfReferencing = ElementTreeNode.builder().build();
        selfReferencing.addChild(selfReferencing);
        final ImmutableList<IElementTreeNode> selfChildren = selfReferencing.getChildren();
        assertEquals(1, selfChildren.size());
        assertSame(selfReferencing, selfChildren.get(0));
        assertSame(selfChildren, selfReferencing.getChildren());
        final var a = ElementTreeNode.builder().build();
        final var b = ElementTreeNode.builder().build();
        a.addChild(b);
        b.addChild(a);
        assertEquals(ImmutableList.of(b), a.getChildren());
        assertEquals(ImmutableList.of(a), b.getChildren());
    }

    @Test
    void test_GetChildren_LargeCollections() {
        final int size = 10_000;
        final var big = ElementTreeNode.builder().build();
        final List<IElementTreeNode> sources = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final IElementTreeNode placeholder = placeholderNode(i);
            sources.add(placeholder);
            big.addChild(placeholder);
        }
        final List<Object> loadedKeys = new ArrayList<>();
        installRecordingCache(big, loadedKeys);
        final ImmutableList<IElementTreeNode> children = big.getChildren();
        assertEquals(size, children.size());
        for (int i = 0; i < size; i += 997) {
            assertSame(sources.get(i), children.get(i));
        }
        assertSame(sources.get(size - 1), children.get(size - 1));
        ImmutableList<IElementTreeNode> reference = children;
        for (int i = 0; i < 1000; i++) {
            assertSame(reference, big.getChildren());
        }
        assertEquals(1, loadedKeys.size(), "the loader must run exactly once for 1001 invocations");
        final var immutableBacked = ElementTreeNode.builder().build();
        setInternalState(immutableBacked, "childNodes", ImmutableList.of(this.child1, this.child2));
        final ImmutableList<IElementTreeNode> immutableBackedChildren = immutableBacked.getChildren();
        assertEquals(ImmutableList.of(this.child1, this.child2), immutableBackedChildren);
        assertEquals(2, immutableBackedChildren.size());
    }

    @Test
    void test_GetChildren_ConcurrentInvocations() throws Exception {
        final int threads = 32;
        final var contended = ElementTreeNode.builder().build();
        contended.addChild(this.child1);
        contended.addChild(this.child2);
        contended.addChild(this.child3);
        final List<Object> loadedKeys = java.util.Collections.synchronizedList(new ArrayList<>());
        installRecordingCache(contended, loadedKeys);
        final CyclicBarrier barrier = new CyclicBarrier(threads);
        final ExecutorService pool = newDaemonPool(threads);
        try {
            final List<Future<ImmutableList<IElementTreeNode>>> futures = new ArrayList<>(threads);
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    barrier.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    return contended.getChildren();
                }));
            }
            ImmutableList<IElementTreeNode> expected = null;
            for (Future<ImmutableList<IElementTreeNode>> future : futures) {
                final ImmutableList<IElementTreeNode> result = future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                assertEquals(3, result.size());
                if (expected == null) {
                    expected = result;
                }
                assertEquals(expected, result);
            }
            assertEquals(1, loadedKeys.size(), "Guava locks per key - only one load may occur");
        } finally {
            pool.shutdownNow();
        }
        final var stressed = ElementTreeNode.builder().build();
        final CopyOnWriteArrayList<IElementTreeNode> backing = new CopyOnWriteArrayList<>();
        backing.add(this.child1);
        setInternalState(stressed, "childNodes", backing);
        final AtomicInteger reads = new AtomicInteger();
        final ExecutorService stressPool = newDaemonPool(9);
        try {
            final List<Future<?>> running = new ArrayList<>();
            for (int r = 0; r < 8; r++) {
                running.add(stressPool.submit(() -> {
                    for (int i = 0; i < 200; i++) {
                        final ImmutableList<IElementTreeNode> snapshot = stressed.getChildren();
                        reads.incrementAndGet();
                        assertFalse(snapshot.contains(null), "a torn/partially populated list was observed");
                        assertEquals(snapshot.size(), new java.util.HashSet<>(snapshot).size(), "duplicated elements observed");
                    }
                }));
            }
            running.add(stressPool.submit(() -> {
                for (int i = 0; i < 200; i++) {
                    stressed.addChild(placeholderNode(i));
                }
            }));
            for (Future<?> future : running) {
                future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            }
            assertTrue(reads.get() >= 8 * 200, "all reads must have been performed");
        } finally {
            stressPool.shutdownNow();
        }
        final var gated = ElementTreeNode.builder().build();
        final ArrayList<IElementTreeNode> gatedBacking = new ArrayList<>();
        gatedBacking.add(this.child1);
        final CountDownLatch iterationStarted = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        setInternalState(gated, "childNodes", ObservableCollection.gated(gatedBacking, iterationStarted, release));
        final ExecutorService blockingPool = newDaemonPool(2);
        try {
            final Future<ImmutableList<IElementTreeNode>> first = blockingPool.submit(gated::getChildren);
            assertTrue(iterationStarted.await(TIMEOUT_SECONDS, TimeUnit.SECONDS), "the load must have started");
            final Future<ImmutableList<IElementTreeNode>> second = blockingPool.submit(gated::getChildren);
            release.countDown();
            final ImmutableList<IElementTreeNode> result1 = first.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            final ImmutableList<IElementTreeNode> result2 = second.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            assertSame(result1, result2, "both callers must observe the very same snapshot");
            assertEquals(1, result2.size());
        } finally {
            blockingPool.shutdownNow();
        }
    }

    @Test
    void test_GetChildren_DoesNotPerturbValueSemantics() throws Exception {
        final var nodeUnderTest = this.node;
        final ArrayList<IElementTreeNode> backing = new ArrayList<>();
        backing.add(this.child1);
        setInternalState(nodeUnderTest, "childNodes", backing);
        final int hashBefore = nodeUnderTest.hashCode();
        nodeUnderTest.getChildren();
        final int hashAfter = nodeUnderTest.hashCode();
        assertEquals(hashBefore, hashAfter);
        final var equivalent = ElementTreeNode.builder().build();
        final ArrayList<IElementTreeNode> equivalentBacking = new ArrayList<>();
        equivalentBacking.add(this.child1);
        setInternalState(equivalent, "childNodes", equivalentBacking);
        assertEquals(nodeUnderTest, equivalent);
        assertEquals(hashBefore, equivalent.hashCode());
        final var divergent = ElementTreeNode.builder().build();
        setInternalState(divergent, "childNodes", backing);
        setInternalState(divergent, "nodeListCache", mock(LoadingCache.class));
        setInternalState(nodeUnderTest, "nodeListCache", mock(LoadingCache.class));
        assertEquals(nodeUnderTest, divergent, "nodeListCache is @EqualsAndHashCode.Exclude");
        assertEquals(nodeUnderTest.hashCode(), divergent.hashCode());
    }

    @Test
    void test_GetChildren_ReadOnlyApiSurface() throws Exception {
        final var nodeUnderTest = this.node;
        nodeUnderTest.addChild(this.child1);
        nodeUnderTest.addChild(this.child2);
        nodeUnderTest.addChild(this.child3);
        final ImmutableList<IElementTreeNode> children = nodeUnderTest.getChildren();
        assertTrue(children.contains(this.child2));
        assertEquals(1, children.indexOf(this.child2));
        assertEquals(0, children.lastIndexOf(this.child1));
        final List<IElementTreeNode> iterated = new ArrayList<>();
        for (IElementTreeNode child : children) {
            iterated.add(child);
        }
        assertEquals(Arrays.asList(this.child1, this.child2, this.child3), iterated);
        assertEquals(3L, children.stream().count());
        assertEquals(Arrays.asList(this.child2, this.child3), List.copyOf(children.subList(1, 3)));
        assertEquals(ImmutableList.of(this.child1, this.child2, this.child3), children);
        assertEquals(ImmutableList.of(this.child1, this.child2, this.child3).hashCode(), children.hashCode());
        assertTrue(children.equals(Arrays.asList(this.child1, this.child2, this.child3)));
        assertTrue(children instanceof Serializable, "Guava's ImmutableList is serialisable");
        final ImmutableList<String> probe = ImmutableList.of("child1", "child2");
        assertEquals(probe, serialisationRoundTrip(probe));
    }

    @Test
    void test_GetChildren_AdditionalCacheFailureModes() throws Exception {
        final var nullDelivering = ElementTreeNode.builder().build();
        installStubCache(nullDelivering, returning(null));
        assertNull(nullDelivering.getChildren(), "getChildren() has no defensive check on the cache result");
        final var invalidLoad = ElementTreeNode.builder().build();
        final InvalidCacheLoadException invalidCacheLoadException = new InvalidCacheLoadException(new IllegalStateException("loader returned null"));
        installStubCache(invalidLoad, throwing(invalidCacheLoadException));
        assertSame(invalidCacheLoadException, assertThrows(Throwable.class, invalidLoad::getChildren));
        final var interrupted = ElementTreeNode.builder().build();
        final InterruptedException interruption = new InterruptedException("interrupted");
        final ExecutionException executionException = new ExecutionException(interruption);
        installStubCache(interrupted, throwing(executionException));
        final RuntimeException translated = assertThrows(RuntimeException.class, interrupted::getChildren);
        assertEquals(DOCUMENTED_FAILURE_MESSAGE, translated.getMessage());
        assertSame(executionException, translated.getCause());
        assertSame(interruption, translated.getCause().getCause());
        final var fatal = ElementTreeNode.builder().build();
        final StackOverflowError stackOverflowError = new StackOverflowError();
        installStubCache(fatal, throwing(stackOverflowError));
        assertSame(stackOverflowError, assertThrows(Throwable.class, fatal::getChildren));
    }

    @Test
    void test_GetChildren_IsIndependentOfPrecedingAccessorCalls() {
        final var nodeUnderTest = this.node;
        nodeUnderTest.addChild(this.child1);
        nodeUnderTest.hasChildren();
        final Optional<IElementTreeNode> missing = nodeUnderTest.getChild("does-not-exist");
        assertNotNull(missing);
        nodeUnderTest.getSlices();
        try {
            nodeUnderTest.getId();
        } catch (final RuntimeException ignored) {
        }
        final ImmutableList<IElementTreeNode> children = nodeUnderTest.getChildren();
        assertEquals(ImmutableList.of(this.child1), children);
        assertEquals(1, cacheOf(nodeUnderTest).asMap().size(), "getChildren() is still the first and only CHILDREN load");
        final var immediate = ElementTreeNode.builder().build();
        final ArrayList<IElementTreeNode> backing = new ArrayList<>();
        backing.add(this.child1);
        backing.add(this.child2);
        setInternalState(immediate, "childNodes", backing);
        assertEquals(ImmutableList.of(this.child1, this.child2), immediate.getChildren());
        final var diverging = ElementTreeNode.builder().build();
        final ImmutableList<IElementTreeNode> snapshot = diverging.getChildren();
        final IElementTreeNode lateChild = mockNode("late child", "childD");
        diverging.addChild(lateChild);
        assertTrue(diverging.hasChildren(), "the live view reports the new child");
        assertEquals(0, snapshot.size(), "the cached snapshot stays stale");
        assertFalse(snapshot.contains(lateChild));
    }

    @Test
    void test_GetChildren_LoggingInstrumentationIsNeutral() {
        final var nodeUnderTest = this.node;
        nodeUnderTest.addChild(this.child1);
        nodeUnderTest.addChild(this.child2);
        final ImmutableList<IElementTreeNode> first = nodeUnderTest.getChildren();
        final ImmutableList<IElementTreeNode> second = nodeUnderTest.getChildren();
        assertEquals(2, first.size());
        assertEquals(ImmutableList.of(this.child1, this.child2), first);
        assertSame(first, second, "logging must not short-circuit the cached return value");
    }

    @Test
    void test_GetChildren_LoaderFailuresUseTheRealCache() {
        final var nullBacked = ElementTreeNode.builder().build();
        setInternalState(nullBacked, "childNodes", null);
        final Throwable nullBackedFailure = assertThrows(Throwable.class, nullBacked::getChildren);
        assertTrue(nullBackedFailure.getCause() instanceof NullPointerException, "expected an NPE as cause, but got: " + nullBackedFailure);
        assertFalse(DOCUMENTED_FAILURE_MESSAGE.equals(nullBackedFailure.getMessage()));
        final var broken = ElementTreeNode.builder().build();
        final IllegalStateException illegalState = new IllegalStateException("broken backing collection");
        setInternalState(broken, "childNodes", new FailingCollection(illegalState));
        final Throwable brokenFailure = assertThrows(Throwable.class, broken::getChildren);
        assertSame(illegalState, brokenFailure.getCause());
        assertFalse(DOCUMENTED_FAILURE_MESSAGE.equals(brokenFailure.getMessage()));
        final var io = ElementTreeNode.builder().build();
        final IOException inputStreamException = new IOException("broken stream");
        setInternalState(io, "childNodes", new FailingCollection(inputStreamException));
        final Throwable ioFailure = assertThrows(Throwable.class, io::getChildren);
        assertSame(inputStreamException, ioFailure.getCause());
        assertFalse(DOCUMENTED_FAILURE_MESSAGE.equals(ioFailure.getMessage()));
        final var fatal = ElementTreeNode.builder().build();
        final StackOverflowError stackOverflowError = new StackOverflowError();
        setInternalState(fatal, "childNodes", new FailingCollection(stackOverflowError));
        final Throwable fatalFailure = assertThrows(Throwable.class, fatal::getChildren);
        assertTrue(fatalFailure == stackOverflowError || fatalFailure.getCause() == stackOverflowError, "the original Error must stay reachable, but got: " + fatalFailure);
        assertFalse(fatalFailure instanceof RuntimeException, "the documented RuntimeException wrapper must not be produced");
        assertFalse(cacheOf(fatal).asMap().containsKey(nodeListKey("CHILDREN")), "a failed load must not be memoised");
        final ArrayList<IElementTreeNode> repaired = new ArrayList<>();
        repaired.add(this.child1);
        setInternalState(fatal, "childNodes", repaired);
        final ImmutableList<IElementTreeNode> recovered = fatal.getChildren();
        assertEquals(ImmutableList.of(this.child1), recovered);
        assertEquals(1, cacheOf(fatal).asMap().size());
    }

    @Test
    void test_GetChildren_ConcurrentModificationDuringCopy() throws Exception {
        final var racing = ElementTreeNode.builder().build();
        final ArrayList<IElementTreeNode> backing = new ArrayList<>();
        backing.add(this.child1);
        backing.add(this.child2);
        final CountDownLatch iterationStarted = new CountDownLatch(1);
        setInternalState(racing, "childNodes", ObservableCollection.delayed(backing, iterationStarted, 150L));
        final ExecutorService pool = newDaemonPool(1);
        try {
            final Future<ImmutableList<IElementTreeNode>> copying = pool.submit(racing::getChildren);
            assertTrue(iterationStarted.await(TIMEOUT_SECONDS, TimeUnit.SECONDS), "copying must have started");
            backing.add(this.child3);
            final ExecutionException failure = assertThrows(ExecutionException.class, () -> copying.get(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            assertTrue(failure.getCause() instanceof com.google.common.util.concurrent.UncheckedExecutionException, "Guava wraps loader failures, but got: " + failure.getCause());
            assertTrue(failure.getCause().getCause() instanceof ConcurrentModificationException, "the CME must be preserved as cause, but got: " + failure.getCause());
        } finally {
            pool.shutdownNow();
        }
        final var scaled = ElementTreeNode.builder().build();
        final ArrayList<IElementTreeNode> large = new ArrayList<>(10_000);
        for (int i = 0; i < 10_000; i++) {
            large.add(placeholderNode(i));
        }
        final Runnable writer = () -> large.add(placeholderNode(9_999));
        setInternalState(scaled, "childNodes", ObservableCollection.withSideEffect(large, writer));
        final Throwable scaleFailure = assertThrows(Throwable.class, scaled::getChildren);
        assertTrue(scaleFailure.getCause() instanceof ConcurrentModificationException, "a torn list must never be handed out, but got: " + scaleFailure);
        final ArrayList<IElementTreeNode> stable = new ArrayList<>(large);
        setInternalState(scaled, "childNodes", stable);
        final ImmutableList<IElementTreeNode> retry = scaled.getChildren();
        assertTrue(retry.size() >= 10_000, "the retry must deliver a complete snapshot");
        assertEquals(retry.size(), new java.util.HashSet<>(retry).size(), "no duplicated elements");
    }

    @Test
    void test_GetChildren_NullInternalState() {
        final var noCache = this.node;
        setInternalState(noCache, "nodeListCache", null);
        final NullPointerException npe = assertThrows(NullPointerException.class, noCache::getChildren);
        assertFalse(DOCUMENTED_FAILURE_MESSAGE.equals(npe.getMessage()));
        final ElementTreeNode bare = allocateWithoutInitialisers();
        Assumptions.assumeTrue(bare != null, "Unsafe.allocateInstance is not available in this JVM");
        assertThrows(NullPointerException.class, bare::getChildren);
        final var cached = ElementTreeNode.builder().build();
        cached.addChild(this.child1);
        final ImmutableList<IElementTreeNode> snapshot = cached.getChildren();
        setInternalState(cached, "childNodes", null);
        assertSame(snapshot, cached.getChildren(), "the backing collection is dereferenced only during the first load");
    }

    @Test
    void test_GetChildren_ThreadInterruptionSemantics() throws Exception {
        final var nodeUnderTest = this.node;
        nodeUnderTest.addChild(this.child1);
        nodeUnderTest.addChild(this.child2);
        try {
            Thread.currentThread().interrupt();
            final ImmutableList<IElementTreeNode> children = nodeUnderTest.getChildren();
            assertEquals(ImmutableList.of(this.child1, this.child2), children);
            assertTrue(Thread.currentThread().isInterrupted(), "the interrupt status must be preserved");
        } finally {
            Thread.interrupted();
        }
        final var gated = ElementTreeNode.builder().build();
        final ArrayList<IElementTreeNode> backing = new ArrayList<>();
        backing.add(this.child1);
        final CountDownLatch iterationStarted = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        setInternalState(gated, "childNodes", ObservableCollection.gated(backing, iterationStarted, release));
        final AtomicReference<Thread> waitingThread = new AtomicReference<>();
        final ExecutorService pool = newDaemonPool(2);
        try {
            final Future<ImmutableList<IElementTreeNode>> loading = pool.submit(gated::getChildren);
            assertTrue(iterationStarted.await(TIMEOUT_SECONDS, TimeUnit.SECONDS), "the load must have started");
            final Future<ImmutableList<IElementTreeNode>> waiting = pool.submit(() -> {
                waitingThread.set(Thread.currentThread());
                return gated.getChildren();
            });
            Assumptions.assumeTrue(waitingThread.get() != null, "the waiting thread has not started yet");
            Thread.sleep(200L);
            waitingThread.get().interrupt();
            release.countDown();
            final ImmutableList<IElementTreeNode> fromLoader = loading.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            final ImmutableList<IElementTreeNode> fromWaiter = waiting.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            assertSame(fromLoader, fromWaiter, "the waiter must receive the identical snapshot");
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void test_GetChildren_CacheInvalidationAndConfiguration() {
        final var nodeUnderTest = this.node;
        final ArrayList<IElementTreeNode> backing = new ArrayList<>();
        backing.add(this.child1);
        setInternalState(nodeUnderTest, "childNodes", backing);
        final ImmutableList<IElementTreeNode> first = nodeUnderTest.getChildren();
        nodeUnderTest.addChild(this.child2);
        cacheOf(nodeUnderTest).invalidate(nodeListKey("CHILDREN"));
        final ImmutableList<IElementTreeNode> refreshed = nodeUnderTest.getChildren();
        assertNotSame(first, refreshed, "a fresh load produces a new instance");
        assertEquals(ImmutableList.of(this.child1, this.child2), refreshed);
        cacheOf(nodeUnderTest).invalidateAll();
        final ImmutableList<IElementTreeNode> reloaded = nodeUnderTest.getChildren();
        assertEquals(refreshed, reloaded);
        assertNotSame(refreshed, reloaded);
        final IllegalStateException statisticsFailure = assertThrows(IllegalStateException.class, () -> cacheOf(nodeUnderTest).stats());
        assertTrue(statisticsFailure.getMessage().toLowerCase().contains("statistic"), "unexpected message: " + statisticsFailure.getMessage());
        final var observable = ElementTreeNode.builder().build();
        final ArrayList<IElementTreeNode> observableBacking = new ArrayList<>();
        observableBacking.add(this.child1);
        setInternalState(observable, "childNodes", observableBacking);
        final LoadingCache<Object, Object> statsCache = installStatsCache(observable);
        final ImmutableList<IElementTreeNode> firstObserved = observable.getChildren();
        assertEquals(1L, statsCache.stats().loadCount());
        assertEquals(1L, statsCache.stats().requestCount());
        final ImmutableList<IElementTreeNode> secondObserved = observable.getChildren();
        assertSame(firstObserved, secondObserved);
        assertEquals(1L, statsCache.stats().hitCount());
        assertEquals(2L, statsCache.stats().requestCount());
    }

//     @Test
//     void test_GetChildren_ReentrantAccessDuringLoad() throws Exception {
//         final var reentrant = ElementTreeNode.builder().build();
//         final ArrayList<IElementTreeNode> backing = new ArrayList<>();
//         backing.add(this.child1);
//         final AtomicBoolean probed = new AtomicBoolean();
//         final AtomicReference<ImmutableList<IElementTreeNode>> outcome = new AtomicReference<>();
//         final AtomicReference<Throwable> failure = new AtomicReference<>();
//         setInternalState(reentrant, "childNodes", ObservableCollection.withSideEffect(backing, () -> {
//             if (probed.compareAndSet(false, true)) {
//                 try {
//                     cacheOf(reentrant).getIfPresent(nodeListKey("CHILDREN"));
//                     outcome.set(reentrant.getChildren());
//                 } catch (final Throwable throwable) {
//                     failure.set(throwable);
//                 }
//             }
//         }));
//         final Thread worker = new Thread(() -> {
//             try {
//                 outcome.set(reentrant.getChildren());
//             } catch (final Throwable throwable) {
//                 failure.set(throwable);
//             }
//         }, "getChildren-reentrancy");
//         worker.setDaemon(true);
//         worker.start();
//         worker.join(TimeUnit.SECONDS.toMillis(TIMEOUT_SECONDS));
//         if (!worker.isAlive()) {
//             assertNull(failure.get(), "no exception is expected, but got: " + failure.get());
//             assertNotNull(outcome.get());
//             assertEquals(ImmutableList.of(this.child1), outcome.get());
//         }
//         ???;
//         final var nodeA = ElementTreeNode.builder().build();
//         final var nodeB = ElementTreeNode.builder().build();
//         final ArrayList<IElementTreeNode> backingA = new ArrayList<>();
//         backingA.add(this.child1);
//         nodeA.addChild(this.child2);
//         setInternalState(nodeA, "childNodes", ObservableCollection.withSideEffect(backingA, nodeB::getChildren));
//         assertEquals(ImmutableList.of(this.child1), nodeA.getChildren());
//         assertEquals(ImmutableList.of(this.child2), nodeB.getChildren());
//     }

    @Test
    void test_GetChildren_AnomaliesDoNotRaiseExceptions() {
        final var polluted = ElementTreeNode.builder().build();
        final List<Object> raw = new ArrayList<>();
        raw.add("notANode");
        raw.add(Integer.valueOf(42));
        setInternalState(polluted, "childNodes", raw);
        final ImmutableList<IElementTreeNode> children = polluted.getChildren();
        assertEquals(2, children.size(), "ImmutableList.copyOf performs no type check");
        assertThrows(ClassCastException.class, () -> {
            final IElementTreeNode ignored = children.get(0);
            assertNotNull(ignored);
        }, "the failure is deferred to the first consumer that casts an element");
        final var parent = ElementTreeNode.builder().build();
        final var brokenChild = ElementTreeNode.builder().build();
        setInternalState(brokenChild, "childNodes", null);
        parent.addChild(brokenChild);
        final ImmutableList<IElementTreeNode> parentChildren = parent.getChildren();
        assertEquals(1, parentChildren.size());
        assertSame(brokenChild, parentChildren.get(0));
        assertThrows(Throwable.class, brokenChild::getChildren, "sanity check: the child itself is broken");
    }

    @SuppressWarnings("unchecked")
    private static LoadingCache<Object, Object> cacheOf(final ElementTreeNode target) {
        return (LoadingCache<Object, Object>) getInternalState(target, "nodeListCache");
    }

    @SuppressWarnings("unchecked")
    private static LoadingCache<Object, Object> installStubCache(final ElementTreeNode target, final Answer<Object> answer) throws Exception {
        final LoadingCache<Object, Object> stub = mock(LoadingCache.class);
        when(stub.get(nodeListKey("CHILDREN"))).answer(answer);
        setInternalState(target, "nodeListCache", stub);
        return stub;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static LoadingCache<Object, Object> installRecordingCache(final ElementTreeNode target, final List<Object> recordedKeys) {
        final CacheLoader loader = new CacheLoader() {

            @Override
            public Object load(final Object key) {
                recordedKeys.add(key);
                final Collection<?> source = "SLICES".equals(((Enum<?>) key).name()) ? collectionAt(target, "sliceNodes") : collectionAt(target, "childNodes");
                return source == null ? ImmutableList.of() : ImmutableList.copyOf(source);
            }
        };
        final LoadingCache<Object, Object> cache = (LoadingCache<Object, Object>) CacheBuilder.newBuilder().build(loader);
        setInternalState(target, "nodeListCache", cache);
        return cache;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static LoadingCache<Object, Object> installStatsCache(final ElementTreeNode target) {
        final CacheLoader loader = new CacheLoader() {

            @Override
            public Object load(final Object key) {
                final Collection<?> source = collectionAt(target, "childNodes");
                return source == null ? ImmutableList.of() : ImmutableList.copyOf(source);
            }
        };
        final LoadingCache<Object, Object> cache = (LoadingCache<Object, Object>) CacheBuilder.newBuilder().recordStats().build(loader);
        setInternalState(target, "nodeListCache", cache);
        return cache;
    }

    @SuppressWarnings("unchecked")
    private static Collection<?> collectionAt(final Object target, final String fieldName) {
        return (Collection<?>) getInternalState(target, fieldName);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Serializable> T serialisationRoundTrip(final T value) throws IOException, ClassNotFoundException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(value);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (T) in.readObject();
        }
    }

    @SuppressWarnings("unchecked")
    private static RuntimeException sneakyThrow(final Throwable throwable) {
        return sneakyThrow0(throwable);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> RuntimeException sneakyThrow0(final Throwable throwable) throws T {
        throw (T) throwable;
    }
}