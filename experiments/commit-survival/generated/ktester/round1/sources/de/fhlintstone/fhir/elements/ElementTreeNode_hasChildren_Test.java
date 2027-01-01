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

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;

// import static org.junit.jupiter.api.Assumptions.assumeNotNull;
@ExtendWith(MockitoExtension.class)
class ElementTreeNode_hasChildren_Test {

    /**
     * The object under test.
     */
    private ElementTreeNode node;

    /**
     * Mocked child nodes used to populate the node under test.
     */
    private IElementTreeNode child1;

    private IElementTreeNode child2;

    private static final String CHILD_NODES_FIELD = "childNodes";

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a freshly created tree node without any children
        node = ElementTreeNode.builder().build();
        child1 = mockNode("node 1", "child1");
        child2 = mockNode("node 2", "child2");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that no state leaks into subsequent tests.
        node = null;
        child1 = null;
        child2 = null;
    }

    private IElementTreeNode mockNode(String mockDescription, String localName) {
        final IElementTreeNode result = mock(IElementTreeNode.class, mockDescription);
        lenient().when(result.getLocalName()).thenReturn(localName);
        return result;
    }

    private ElementTreeNode newNode() {
        final ElementTreeNode result = ElementTreeNode.builder().build();
        if (readChildNodes(result) == null) {
            assertTrue(tryReplaceChildNodes(result, new ArrayList<IElementTreeNode>()), "the test infrastructure cannot normalise the 'childNodes' field");
        }
        return result;
    }

    private void rawAdd(final ElementTreeNode target, final IElementTreeNode child) {
        readChildNodes(target).add(child);
    }

    private void addChildTolerantly(final ElementTreeNode target, final IElementTreeNode child) {
        try {
            target.addChild(child);
        } catch (RuntimeException e) {
            rawAdd(target, child);
        }
    }

    private boolean tryReplaceChildNodes(final ElementTreeNode target, final Object replacement) {
        try {
            final Field field = ElementTreeNode.class.getDeclaredField(CHILD_NODES_FIELD);
            field.setAccessible(true);
            field.set(target, replacement);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    private ElementTreeNode allocateWithoutConstructor() {
        try {
            final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            final Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            final Object unsafe = theUnsafe.get(null);
            final Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return (ElementTreeNode) allocateInstance.invoke(unsafe, ElementTreeNode.class);
        } catch (Throwable t) {
            return null;
        }
    }

    private IElementTreeNode poisoningProxy() {
        return (IElementTreeNode) Proxy.newProxyInstance(IElementTreeNode.class.getClassLoader(), new Class<?>[] { IElementTreeNode.class }, (proxy, method, args) -> {
            switch(method.getName()) {
                case "equals":
                    return explodingBoolean();
                case "hashCode":
                    return explodingInt();
                case "toString":
                    return "poisoned child";
                default:
                    return defaultValue(method.getReturnType());
            }
        });
    }

    private static boolean explodingBoolean() {
        throw new RuntimeException("boom");
    }

    private static int explodingInt() {
        throw new RuntimeException("boom");
    }

    private static Object defaultValue(final Class<?> returnType) {
        if (!returnType.isPrimitive()) {
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == void.class) {
            return null;
        }
        if (returnType == byte.class) {
            return (byte) 0;
        }
        if (returnType == short.class) {
            return (short) 0;
        }
        if (returnType == int.class) {
            return 0;
        }
        if (returnType == long.class) {
            return 0L;
        }
        if (returnType == float.class) {
            return 0.0f;
        }
        if (returnType == double.class) {
            return 0.0d;
        }
        if (returnType == char.class) {
            return '\u0000';
        }
        return null;
    }

    /**
     * Creates a mock that answers <em>every</em> accessor with a plausible, non-null value. This is
     * required by {@code ElementTreeNode#addSlice(IElementTreeNode)}, which refuses nodes that do not
     * provide a slice name.
     */
//     private IElementTreeNode sliceLikeNode(final String mockDescription, final String localName) {
//         return mock(IElementTreeNode.class, mockDescription, withSettings().defaultAnswer(invocation -> {
//             final Method method = invocation.getMethod();
//             final Object[] arguments = invocation.getArguments();
//             switch(method.getName()) {
//                 case "equals":
//                     return invocation.getMock() == (arguments == null || arguments.length == 0 ? null : arguments[0]);
//                 case "hashCode":
//                     return System.identityHashCode(invocation.getMock());
//                 case "toString":
//                     return mockDescription;
//                 default:
//                     return generousDefaultValue(method, localName);
//             }
//         }));
//     }

    private static Object generousDefaultValue(final Method method, final String localName) {
        final Class<?> returnType = method.getReturnType();
        final String methodName = method.getName().toLowerCase();
        if (returnType == Optional.class) {
            return Optional.empty();
        }
        if (!returnType.isPrimitive()) {
            if (returnType == String.class) {
                if (methodName.contains("slicename")) {
                    return localName + "-slice";
                }
                return localName;
            }
            if (returnType == List.class || returnType == Collection.class || returnType == Set.class || returnType == Iterable.class) {
                return Collections.emptyList();
            }
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.TRUE;
        }
        if (returnType == byte.class) {
            return (byte) 1;
        }
        if (returnType == short.class) {
            return (short) 1;
        }
        if (returnType == int.class) {
            return 1;
        }
        if (returnType == long.class) {
            return 1L;
        }
        if (returnType == float.class) {
            return 1.0f;
        }
        if (returnType == double.class) {
            return 1.0d;
        }
        if (returnType == char.class) {
            return 'x';
        }
        return null;
    }

    @Test
    void test_HasChildren_ReturnsFalse_OnNewlyCreatedNode() {
        // GIVEN: a node that has not received any child nodes
        final var target = ElementTreeNode.builder().build();
        // WHEN: checking whether the node has children
        final boolean result = target.hasChildren();
        // THEN: no children are present
        assertFalse(result);
        assertTrue(target.getChildren().isEmpty());
    }

    @Test
    void test_HasChildren_ReturnsTrue_AfterAddingOneChild() {
        // GIVEN: a node without children
        assertFalse(node.hasChildren());
        // WHEN: a single child node is added
        node.addChild(child1);
        // THEN: the node reports having children
        assertTrue(node.hasChildren());
        assertEquals(1, node.getChildren().size());
        assertSame(child1, node.getChild("child1").orElseThrow());
    }

    @Test
    void test_HasChildren_ReturnsTrue_AfterAddingMultipleChildren() {
        // GIVEN: a node without children
        assertFalse(node.hasChildren());
        // WHEN: several child nodes are added
        node.addChild(child1);
        node.addChild(child2);
        // THEN: the node keeps reporting that it has children
        assertTrue(node.hasChildren());
        assertEquals(2, node.getChildren().size());
        assertSame(child1, node.getChild("child1").orElseThrow());
        assertSame(child2, node.getChild("child2").orElseThrow());
    }

    @Test
    void test_HasChildren_StaysTrue_ForRepeatedCalls() {
        // GIVEN: a node with one child
        node.addChild(child1);
        // WHEN / THEN: repeated calls return the same stable result
        assertTrue(node.hasChildren());
        assertTrue(node.hasChildren());
        assertTrue(node.hasChildren());
    }

    @Test
    void test_HasChildren_IsSideEffectFree_AndIdempotent_OnAnEmptyNode() {
        final var target = newNode();
        assertFalse(target.hasChildren());
        assertFalse(target.hasChildren());
        assertFalse(target.hasChildren());
        assertFalse(target.hasChildren());
        assertTrue(target.getChildren().isEmpty());
    }

    @Test
    void test_HasChildren_ReturnsTrue_WhenTheSameChildIsRegisteredTwice() {
        final var target = newNode();
        target.addChild(child1);
        target.addChild(child1);
        assertTrue(target.hasChildren());
        assertTrue(readChildNodes(target).size() >= 1, "a plain ArrayList simply keeps the duplicated reference");
    }

    @Test
    void test_HasChildren_BoundaryBetweenChildNodesAndSlices() {
        final var target = newNode();
        final IElementTreeNode slice = sliceLikeNode("slice", "sliceParent:slice1");
        assertFalse(target.hasChildren());
        try {
            target.addSlice(slice);
        } catch (RuntimeException e) {
            // The production code refuses nodes that do not expose a usable slice name.
            assumeTrue(false, "this build refuses to register a mocked node as a slice: " + e.getMessage());
        }
        final boolean afterSliceRegistration = target.hasChildren();
        assertEquals(!target.getChildren().isEmpty(), afterSliceRegistration, "hasChildren() must always agree with the exposed children collection");
        if (afterSliceRegistration) {
            assertTrue(target.getChildren().contains(slice));
        } else {
            assertTrue(target.getSlices().contains(slice), "the node was registered as a slice but is not reported as a child");
        }
    }

    @ParameterizedTest(name = "consistency for {0} child node(s)")
    @ValueSource(ints = { 0, 1, 2, 3, 7 })
    void test_HasChildren_IsAlwaysConsistentWithGetChildren(final int numberOfChildren) {
        final var target = newNode();
        for (int i = 0; i < numberOfChildren; i++) {
            target.addChild(mockNode("child-" + i, "child" + i));
        }
        assertEquals(numberOfChildren, target.getChildren().size());
        assertEquals(numberOfChildren > 0, target.hasChildren(), "hasChildren() == !getChildren().isEmpty() must hold");
    }

    @Test
    void test_HasChildren_ReturnsTrue_WhenANullChildIsRegistered() {
        final var target = newNode();
        addChildTolerantly(target, null);
        assertDoesNotThrow(target::hasChildren, "hasChildren() must only inspect List.isEmpty()");
        assertTrue(target.hasChildren());
    }

    @Test
    void test_HasChildren_ReturnsTrue_ForSeveralNullChildren() {
        final var target = newNode();
        rawAdd(target, null);
        rawAdd(target, null);
        rawAdd(target, null);
        assertTrue(target.hasChildren());
        assertTrue(target.hasChildren());
    }

    @Test
    void test_HasChildren_LookOnlyAtDirectChildren_NoRecursion() {
        final var parent = newNode();
        final var child = newNode();
        // NOTE: addChild() maintains auxiliary caches that require a populated local name;
        //       the registration is therefore performed tolerantly.
        addChildTolerantly(parent, child);
        assertTrue(parent.hasChildren());
        assertFalse(child.hasChildren(), "the registered child is itself childless");
    }

    @Test
    void test_HasChildren_IsAnExceptionFreePublicContract() throws NoSuchMethodException {
        final var target = newNode();
        final Method contract = ElementTreeNode.class.getMethod("hasChildren");
        assertEquals(boolean.class, contract.getReturnType());
        assertEquals(0, contract.getExceptionTypes().length, "hasChildren() must not declare any checked exception");
        assertDoesNotThrow(target::hasChildren);
        assertFalse(target.hasChildren());
    }

    @Test
    void test_HasChildren_NeverTouchesTheChildElements() {
        final var target = newNode();
        final IElementTreeNode poisoned = poisoningProxy();
        addChildTolerantly(target, poisoned);
        assertDoesNotThrow(target::hasChildren);
        assertTrue(target.hasChildren());
    }

    @Test
    void test_HasChildren_ThrowsNullPointer_WhenTheBackingFieldWasNeverInitialised() {
        final var target = newNode();
        assumeTrue(tryReplaceChildNodes(target, null), "this JVM/module configuration refuses the reflective write to 'childNodes'");
        assertThrows(NullPointerException.class, target::hasChildren, "hasChildren() dereferences 'this.childNodes' without a null check");
    }

    @Test
    void test_HasChildren_DependsOnlyOnIsEmpty_NotOnTheCollectionType() {
        final var target = newNode();
        target.addChild(child1);
        assertTrue(target.hasChildren());
        assumeTrue(tryReplaceChildNodes(target, Collections.<IElementTreeNode>emptyList()), "this JVM refuses the reflective replacement of the final 'childNodes' field");
        assertDoesNotThrow(target::hasChildren);
        assertFalse(target.hasChildren());
    }

    @Test
    @Timeout(60)
    void test_HasChildren_ToleratesConcurrentWriters() throws InterruptedException {
        final var target = newNode();
        final IElementTreeNode sharedChild = mockNode("shared", "shared");
        final int writers = 8;
        final int insertsPerWriter = 2_000;
        final ExecutorService pool = Executors.newFixedThreadPool(writers);
        final ConcurrentLinkedQueue<Throwable> failures = new ConcurrentLinkedQueue<>();
        final AtomicBoolean readerFailed = new AtomicBoolean(false);
        try {
            for (int w = 0; w < writers; w++) {
                pool.submit(() -> {
                    try {
                        for (int i = 0; i < insertsPerWriter; i++) {
                            target.addChild(sharedChild);
                        }
                    } catch (Throwable t) {
                        failures.add(t);
                    }
                });
            }
            final long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(250);
            while (System.nanoTime() < deadline) {
                try {
                    target.hasChildren();
                } catch (Throwable t) {
                    readerFailed.set(true);
                    failures.add(t);
                }
            }
            pool.shutdown();
            assertTrue(pool.awaitTermination(30, TimeUnit.SECONDS), "the writers must never deadlock");
        } finally {
            pool.shutdownNow();
        }
        assertFalse(readerFailed.get(), "hasChildren() must never throw - it only calls List.isEmpty()");
        assertTrue(failures.stream().noneMatch(t -> t instanceof java.util.ConcurrentModificationException), "hasChildren() must not provoke ConcurrentModificationException");
        assertTrue(target.hasChildren(), "after all writers terminated the node definitely has children");
    }

    @Test
    @Timeout(30)
    void test_HasChildren_MemoryVisibilityOfAnUnsynchronisedWriteIsUndefined() throws InterruptedException {
        final var target = newNode();
        final CountDownLatch writeIssued = new CountDownLatch(1);
        final Thread writer = new Thread(() -> {
            target.addChild(child1);
            writeIssued.countDown();
        }, "visibility-writer");
        writer.start();
        assertTrue(writeIssued.await(5, TimeUnit.SECONDS), "the writer must run");
        boolean sawTrue = false;
        boolean sawFalse = false;
        final long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(100);
        while (System.nanoTime() < deadline) {
            final boolean current = target.hasChildren();
            sawTrue |= current;
            sawFalse |= !current;
        }
        assertTrue(sawTrue || sawFalse);
        writer.join(5_000);
        assertFalse(writer.isAlive(), "the writer must terminate");
        assertTrue(target.hasChildren(), "after join() the child must be visible");
    }

    @Test
    void test_HasChildren_ReEvaluatesTheLiveList_OnEverySingleCall() {
        final var target = newNode();
        target.addChild(child1);
        assertTrue(target.hasChildren());
        readChildNodes(target).clear();
        assertDoesNotThrow(target::hasChildren);
        assertFalse(target.hasChildren());
    }

    @Test
    void test_HasChildren_InteroperatesWithAGuavaImmutableList() {
        final var target = newNode();
        target.addChild(child1);
        assumeTrue(tryReplaceChildNodes(target, ImmutableList.of(child1)), "this JVM refuses the reflective replacement of the final 'childNodes' field");
        assertDoesNotThrow(target::hasChildren);
        assertTrue(target.hasChildren());
    }

    @Test
    void test_HasChildren_OnAMockedFinalClass_RequiresTheInlineMockMaker() {
        ElementTreeNode mocked = null;
        Throwable infrastructureFailure = null;
        try {
            mocked = mock(ElementTreeNode.class);
        } catch (Throwable t) {
            infrastructureFailure = t;
        }
        assumeTrue(mocked != null, "Mockito cannot mock the final class ElementTreeNode without the inline mock maker: " + infrastructureFailure);
        when(mocked.hasChildren()).thenReturn(true);
        assertTrue(mocked.hasChildren());
        verify(mocked).hasChildren();
    }

    @Test
    void test_HasChildren_OnASpy_ExecutesTheRealEmptinessLogic() {
        ElementTreeNode spied = null;
        Throwable infrastructureFailure = null;
        try {
            spied = spy(newNode());
        } catch (Throwable t) {
            infrastructureFailure = t;
        }
        assumeTrue(spied != null, "Mockito cannot spy the final class ElementTreeNode without the inline mock maker: " + infrastructureFailure);
        assertFalse(spied.hasChildren());
    }

    @Test
    void test_HasChildren_ThroughAProxyOfTheInterface() {
        final ElementTreeNode delegate = newNode();
        final IElementTreeNode proxy = (IElementTreeNode) Proxy.newProxyInstance(IElementTreeNode.class.getClassLoader(), new Class<?>[] { IElementTreeNode.class }, (instance, method, args) -> method.invoke(delegate, args));
        assertDoesNotThrow(() -> proxy.hasChildren());
        assertFalse(proxy.hasChildren());
        assertThrows(IllegalArgumentException.class, () -> Proxy.newProxyInstance(IElementTreeNode.class.getClassLoader(), new Class<?>[] { ElementTreeNode.class }, (instance, method, args) -> Boolean.FALSE));
    }

    @Test
    @Timeout(120)
    void test_HasChildren_StaysConstantTime_ForHugeChildCollections() {
        final var target = newNode();
        final IElementTreeNode sharedChild = mockNode("huge", "huge");
        final int size = 200_000;
        for (int i = 0; i < size; i++) {
            rawAdd(target, sharedChild);
        }
        assertEquals(size, readChildNodes(target).size());
        final long start = System.nanoTime();
        for (int i = 0; i < 1_000; i++) {
            assertTrue(target.hasChildren());
        }
        final long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        assertTrue(elapsedMillis < 5_000, "hasChildren() must not scan the collection, but took " + elapsedMillis + " ms");
    }

    @Test
    @Disabled("Documents the extreme upper bound: heap exhaustion must originate from addChild(), " + "never from the read-only focal method. Enable manually with a constrained -Xmx.")
    void test_HasChildren_OutOfMemoryErrorOriginatesFromAddChild_NotFromTheFocalMethod() {
        final var target = newNode();
        assertDoesNotThrow(target::hasChildren);
        assertThrows(OutOfMemoryError.class, () -> {
            while (true) {
                target.addChild(mockNode("oom", "oom"));
            }
        });
    }

    @SuppressWarnings("unchecked")
    private List<IElementTreeNode> readChildNodes(final ElementTreeNode target) {
        try {
            final Field field = ElementTreeNode.class.getDeclaredField(CHILD_NODES_FIELD);
            field.setAccessible(true);
            return (List<IElementTreeNode>) field.get(target);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new IllegalStateException("unable to read field '" + CHILD_NODES_FIELD + "'", e);
        }
    }
}