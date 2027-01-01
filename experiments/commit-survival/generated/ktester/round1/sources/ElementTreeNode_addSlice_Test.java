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
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import com.google.common.cache.LoadingCache;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.LoggerFactory;
import com.google.common.util.concurrent.UncheckedExecutionException;

@ExtendWith(MockitoExtension.class)
class ElementTreeNode_addSlice_Test {

    private static final String LOCAL_NAME_1 = "element1";

    private static final String LOCAL_NAME_2 = "element2";

    private static final String LOCAL_NAME_3 = "element3";

    private static final String SLICE_NAME_1 = "slice1";

    private static final String SLICE_NAME_2 = "slice2";

    private static final String SLICE_NAME_3 = "slice3";

    /**
     * Object under test - freshly created for every single test case.
     */
    private IElementTreeNode target;

    /**
     * Precondition fixture: the tree must start out without any slice.
     */
    private boolean initialStateVerified;

    /**
     * Exact message produced by {@code Optional#orElseThrow} inside addSlice().
     */
    private static final String MISSING_SLICE_NAME_MESSAGE = "Nodes added as slice must have a slice name set";

    /**
     * Logback class names - resolved reflectively so the tests also run without logback.
     */
    private static final String LOGBACK_LOGGER_CLASS = "ch.qos.logback.classic.Logger";

    private static final String LOGBACK_LEVEL_CLASS = "ch.qos.logback.classic.Level";

    /**
     * Project specific unchecked exception used to prove that no translation happens.
     */
    private static final class FhirElementProcessingException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        FhirElementProcessingException(final String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: an empty element tree node (no children, no slices)
        target = ElementTreeNode.builder().build();
        initialStateVerified = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // release the object under test and all mocks created within this test
        target = null;
        initialStateVerified = false;
    }

    private void verifyInitialStateIsWithoutSlices() {
        if (!initialStateVerified) {
            assertTrue(target.getSlices().isEmpty());
            assertFalse(target.hasSlices());
            initialStateVerified = true;
        }
    }

    private IElementTreeNode mockSliceNode(final String mockDescription, final String localName, final String sliceName) {
        final var result = mock(IElementTreeNode.class, mockDescription);
        lenient().when(result.getLocalName()).thenReturn(localName);
        lenient().when(result.getSliceName()).thenReturn(Optional.of(sliceName));
        return result;
    }

    private IElementTreeNode mockChildNode(final String mockDescription, final String localName) {
        final var result = mock(IElementTreeNode.class, mockDescription);
        lenient().when(result.getLocalName()).thenReturn(localName);
        lenient().when(result.getSliceName()).thenReturn(Optional.empty());
        return result;
    }

    static Stream<Arguments> sliceNameMatchingScenarios() {
        // exact equality only - no case folding, no trimming of surrounding whitespace,
        // unicode / emoji names are handled as opaque cache keys
        return Stream.of(Arguments.of("Slice", "Slice", true), Arguments.of("Slice", "slice", false), Arguments.of("Slice", "SLICE", false), Arguments.of("  padded name  ", "  padded name  ", true), Arguments.of("  padded name  ", "padded name", false), Arguments.of("umlaut-\u00FC-chars-\uD83C\uDFAF", "umlaut-\u00FC-chars-\uD83C\uDFAF", true), Arguments.of("umlaut-\u00FC-chars-\uD83C\uDFAF", "umlaut-u-chars-\uD83C\uDFAF", false));
    }

    /**
     * Builds a JDK dynamic proxy for {@link IElementTreeNode}. Proxies are used wherever Mockito
     * cannot express the required behaviour (throwing from {@code toString()} or raising an
     * undeclared checked exception).
     */
    private IElementTreeNode proxyNode(final String sliceName, final boolean explodeOnToString) {
        return (IElementTreeNode) Proxy.newProxyInstance(IElementTreeNode.class.getClassLoader(), new Class<?>[] { IElementTreeNode.class }, (proxy, method, args) -> {
            switch(method.getName()) {
                case "toString":
                    if (explodeOnToString) {
                        throw new IllegalStateException("slice-node-toString-boom");
                    }
                    return "proxy slice node";
                case "getSliceName":
                    return Optional.ofNullable(sliceName);
                case "getLocalName":
                    return LOCAL_NAME_1;
                case "getId":
                    return "proxy-id";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == (args != null && args.length > 0 ? args[0] : null);
                default:
                    return defaultValue(method.getReturnType());
            }
        });
    }

    /**
     * Proxy whose {@code getSliceName()} raises an undeclared {@link IOException}.
     */
    private IElementTreeNode proxyThrowingIOException() {
        return (IElementTreeNode) Proxy.newProxyInstance(IElementTreeNode.class.getClassLoader(), new Class<?>[] { IElementTreeNode.class }, (proxy, method, args) -> {
            if ("getSliceName".equals(method.getName())) {
                // InvocationHandler#invoke declares 'throws Throwable', therefore the
                // checked exception leaves the proxy without any wrapping.
                throw new IOException("undeclared-io-failure");
            }
            if ("toString".equals(method.getName())) {
                return "io-throwing slice node";
            }
            return defaultValue(method.getReturnType());
        });
    }

    private static Object defaultValue(final Class<?> returnType) {
        if (!returnType.isPrimitive()) {
            return null;
        }
        if (returnType == boolean.class) {
            return false;
        }
        if (returnType == char.class) {
            return (char) 0;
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
            return 0f;
        }
        return 0d;
    }

    /**
     * Forces a fresh load of the internal node list cache (reflection - private field).
     */
    private void invalidateNodeListCacheViaReflection() {
        try {
            final Field field = ElementTreeNode.class.getDeclaredField("nodeListCache");
            field.setAccessible(true);
            final LoadingCache<?, ?> nodeListCache = (LoadingCache<?, ?>) field.get(target);
            nodeListCache.invalidateAll();
        } catch (final ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("unable to access the internal node list cache", e);
        }
    }

    private boolean activateTraceLogging() {
        return setLogLevel("TRACE") && isTraceLoggingActive();
    }

    private void deactivateTraceLogging() {
        setLogLevel("INFO");
    }

    private boolean isTraceLoggingActive() {
        try {
            final org.slf4j.Logger slf4jLogger = LoggerFactory.getLogger(ElementTreeNode.class);
            final Class<?> loggerClass = Class.forName(LOGBACK_LOGGER_CLASS);
            if (!loggerClass.isInstance(slf4jLogger)) {
                return false;
            }
            return Boolean.TRUE.equals(loggerClass.getMethod("isTraceEnabled").invoke(slf4jLogger));
        } catch (final ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    private boolean setLogLevel(final String levelName) {
        try {
            final org.slf4j.Logger slf4jLogger = LoggerFactory.getLogger(ElementTreeNode.class);
            final Class<?> loggerClass = Class.forName(LOGBACK_LOGGER_CLASS);
            if (!loggerClass.isInstance(slf4jLogger)) {
                return false;
            }
            final Class<?> levelClass = Class.forName(LOGBACK_LEVEL_CLASS);
            final Object level = levelClass.getField(levelName).get(null);
            loggerClass.getMethod("setLevel", levelClass).invoke(slf4jLogger, level);
            return true;
        } catch (final ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    /**
     * Creates a node and tries to assign the given identifier through the builder.
     * The builder API differs between versions, therefore the identifier assignment is
     * resolved reflectively and silently skipped when unsupported.
     */
    private static ElementTreeNode createNodeWithId(final String id) {
        final var builder = ElementTreeNode.builder();
        for (final String candidate : new String[] { "withId", "id", "setId" }) {
            for (final java.lang.reflect.Method method : builder.getClass().getMethods()) {
                if (method.getName().equalsIgnoreCase(candidate) && method.getParameterCount() == 1 && method.getParameterTypes()[0] == String.class) {
                    try {
                        method.invoke(builder, id);
                    } catch (final ReflectiveOperationException | RuntimeException ignored) {
                        // the builder simply does not support an identifier - stay on the default path
                    }
                }
            }
        }
        return builder.build();
    }

//     @Test
//     @DisplayName("addSlice() adds a single slice and makes it resolvable by its slice name")
//     void test_AddSlice_SingleSlice_IsStoredAndResolvable() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var sliceNode = mockSliceNode("slice node 1", LOCAL_NAME_1, SLICE_NAME_1);
//         // when
//         target.addSlice(sliceNode);
//         // then
//         assertTrue(target.hasSlices());
//         final ImmutableList<IElementTreeNode> slices = target.getSlices();
//         assertEquals(1, slices.size());
//         assertSame(sliceNode, slices.get(0));
//         assertSame(sliceNode, target.getSlice(SLICE_NAME_1).orElseThrow());
//         verify(sliceNode).getSliceName();
//     }

//     @Test
//     @DisplayName("addSlice() keeps the insertion order of several slices")
//     void test_AddSlice_MultipleSlices_PreserveInsertionOrder() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var slice1 = mockSliceNode("slice node 1", LOCAL_NAME_1, SLICE_NAME_1);
//         final var slice2 = mockSliceNode("slice node 2", LOCAL_NAME_2, SLICE_NAME_2);
//         final var slice3 = mockSliceNode("slice node 3", LOCAL_NAME_3, SLICE_NAME_3);
//         // when
//         target.addSlice(slice1);
//         target.addSlice(slice2);
//         target.addSlice(slice3);
//         // then
//         final ImmutableList<IElementTreeNode> slices = target.getSlices();
//         assertEquals(3, slices.size());
//         assertSame(slice1, slices.get(0));
//         assertSame(slice2, slices.get(1));
//         assertSame(slice3, slices.get(2));
//         assertSame(slice1, target.getSlice(SLICE_NAME_1).orElseThrow());
//         assertSame(slice2, target.getSlice(SLICE_NAME_2).orElseThrow());
//         assertSame(slice3, target.getSlice(SLICE_NAME_3).orElseThrow());
//     }

//     @Test
//     @DisplayName("addSlice() invalidates the cached slice lists and the cached slice lookup")
//     void test_AddSlice_InvalidatesInternalCaches() {
//         // given: warm up both caches with an empty result
//         verifyInitialStateIsWithoutSlices();
//         assertFalse(target.getSlice(SLICE_NAME_1).isPresent());
//         final var sliceNode = mockSliceNode("slice node 1", LOCAL_NAME_1, SLICE_NAME_1);
//         // when
//         target.addSlice(sliceNode);
//         // then: the stale cache entries must have been dropped
//         assertEquals(1, target.getSlices().size());
//         assertTrue(target.getSlice(SLICE_NAME_1).isPresent());
//         assertSame(sliceNode, target.getSlice(SLICE_NAME_1).orElseThrow());
//         assertFalse(target.getSlice(SLICE_NAME_2).isPresent());
//     }

//     @Test
//     @DisplayName("addSlice() does not touch the children of the node")
//     void test_AddSlice_DoesNotAffectChildren() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var child1 = mockChildNode("child node 1", LOCAL_NAME_1);
//         final var child2 = mockChildNode("child node 2", LOCAL_NAME_2);
//         target.addChild(child1);
//         target.addChild(child2);
//         final var sliceNode = mockSliceNode("slice node", LOCAL_NAME_3, SLICE_NAME_3);
//         // when
//         target.addSlice(sliceNode);
//         // then: the CHILDREN cache/list is untouched
//         final ImmutableList<IElementTreeNode> children = target.getChildren();
//         assertEquals(2, children.size());
//         assertSame(child1, children.get(0));
//         assertSame(child2, children.get(1));
//         assertSame(child1, target.getChild(LOCAL_NAME_1).orElseThrow());
//         assertTrue(target.hasChildren());
//         assertEquals(1, target.getSlices().size());
//         assertSame(sliceNode, target.getSlices().get(0));
//         assertTrue(target.hasSlices());
//     }

//     @Test
//     @DisplayName("addSlice() accepts distinct nodes sharing the same slice name")
//     void test_AddSlice_SameSliceName_NodesAreKeptSeparately() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var sliceA = mockSliceNode("slice node A", LOCAL_NAME_1, SLICE_NAME_1);
//         final var sliceB = mockSliceNode("slice node B", LOCAL_NAME_2, SLICE_NAME_1);
//         // when
//         target.addSlice(sliceA);
//         target.addSlice(sliceB);
//         // then
//         final ImmutableList<IElementTreeNode> slices = target.getSlices();
//         assertEquals(2, slices.size());
//         assertNotSame(slices.get(0), slices.get(1));
//         assertSame(sliceA, slices.get(0));
//         assertSame(sliceB, slices.get(1));
//         // the lookup always resolves to the first matching slice
//         assertSame(sliceA, target.getSlice(SLICE_NAME_1).orElseThrow());
//     }

//     @Test
//     @DisplayName("addSlice() throws IllegalArgumentException if the node carries no slice name")
//     void test_AddSlice_MissingSliceName_ThrowsIllegalArgumentException() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var nodeWithoutSliceName = mock(IElementTreeNode.class, "node without slice name");
//         when(nodeWithoutSliceName.getSliceName()).thenReturn(Optional.empty());
//         // when / then
//         final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> target.addSlice(nodeWithoutSliceName));
//         assertEquals(MISSING_SLICE_NAME_MESSAGE, exception.getMessage());
//         assertTrue(exception.getMessage().contains("slice name"), "the exception should point out the missing slice name");
//         // the rejected node must not pollute the slice list
//         verify(nodeWithoutSliceName).getSliceName();
//         assertTrue(target.getSlices().isEmpty());
//         assertFalse(target.hasSlices());
//         assertFalse(target.getSlice(SLICE_NAME_1).isPresent());
//     }

//     @Test
//     @DisplayName("addSlice() leaves previously added slices untouched when rejecting a node")
//     void test_AddSlice_RejectedNode_DoesNotRemoveExistingSlices() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var existingSlice = mockSliceNode("existing slice", LOCAL_NAME_1, SLICE_NAME_1);
//         target.addSlice(existingSlice);
//         final var nodeWithoutSliceName = mock(IElementTreeNode.class, "node without slice name");
//         when(nodeWithoutSliceName.getSliceName()).thenReturn(Optional.empty());
//         // when
//         assertThrows(IllegalArgumentException.class, () -> target.addSlice(nodeWithoutSliceName));
//         // then
//         final ImmutableList<IElementTreeNode> slices = target.getSlices();
//         assertEquals(1, slices.size());
//         assertSame(existingSlice, slices.get(0));
//         assertSame(existingSlice, target.getSlice(SLICE_NAME_1).orElseThrow());
//     }

//     @ParameterizedTest(name = "single slice with name [{0}]")
//     @ValueSource(strings = { "sliceA", "sliceB" })
//     @DisplayName("addSlice() stores a single named slice on a freshly built node (parameterised)")
//     void test_AddSlice_SingleSliceWithVariousNames_IsStoredAsOnlyElement(final String sliceName) {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var sliceNode = mockSliceNode("slice node " + sliceName, LOCAL_NAME_1, sliceName);
//         // when
//         target.addSlice(sliceNode);
//         // then
//         final ImmutableList<IElementTreeNode> slices = target.getSlices();
//         assertEquals(1, slices.size());
//         assertSame(sliceNode, slices.get(0));
//         assertTrue(target.hasSlices());
//         assertSame(sliceNode, target.getSlice(sliceName).orElseThrow());
//     }

//     @ParameterizedTest(name = "present but unusual slice name [{0}]")
//     @ValueSource(strings = { "", "0", "-", "null" })
//     @DisplayName("addSlice() accepts a present (even empty) slice name - only an absent Optional fails")
//     void test_AddSlice_PresentButUnusualSliceName_IsAccepted(final String sliceName) {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var sliceNode = mockSliceNode("slice node '" + sliceName + "'", LOCAL_NAME_1, sliceName);
//         // when
//         // must not throw
//         target.addSlice(sliceNode);
//         // then
//         assertEquals(1, target.getSlices().size());
//         assertSame(sliceNode, target.getSlices().get(0));
//         assertTrue(target.hasSlices());
//     }

//     @Test
//     @DisplayName("addSlice() rejects a nameless node repeatedly without changing the state")
//     void test_AddSlice_RepeatedMissingSliceName_AlwaysThrowsAndStateStaysEmpty() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var nodeWithoutSliceName = mock(IElementTreeNode.class, "node without slice name");
//         when(nodeWithoutSliceName.getSliceName()).thenReturn(Optional.empty());
//         // when / then: both invocations fail identically (idempotent w.r.t. state)
//         assertThrows(IllegalArgumentException.class, () -> target.addSlice(nodeWithoutSliceName));
//         assertThrows(IllegalArgumentException.class, () -> target.addSlice(nodeWithoutSliceName));
//         assertTrue(target.getSlices().isEmpty());
//         assertFalse(target.hasSlices());
//         assertFalse(target.getSlice(SLICE_NAME_1).isPresent());
//         verify(nodeWithoutSliceName, times(2)).getSliceName();
//     }

//     @Test
//     @DisplayName("addSlice() fails fast with NullPointerException when handed a null node")
//     void test_AddSlice_NullNode_ThrowsNullPointerException() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         // when / then: dereferencing the null node while reading its slice name
//         assertThrows(NullPointerException.class, () -> target.addSlice(null));
//         // no slice must have been added and no cache entry invalidated
//         assertTrue(target.getSlices().isEmpty());
//         assertFalse(target.hasSlices());
//         assertFalse(target.getSlice(SLICE_NAME_1).isPresent());
//     }

//     @Test
//     @DisplayName("addSlice() makes hasSlices() derive its answer from the freshly reloaded list")
//     void test_AddSlice_HasSlices_ReflectsFreshSliceListAfterAddition() {
//         // given: hasSlices() caches the (empty) slice list
//         verifyInitialStateIsWithoutSlices();
//         assertFalse(target.hasSlices());
//         final var sliceNode = mockSliceNode("slice node 1", LOCAL_NAME_1, SLICE_NAME_1);
//         // when
//         target.addSlice(sliceNode);
//         // then
//         assertTrue(target.hasSlices());
//         assertEquals(1, target.getSlices().size());
//     }

//     @Test
//     @DisplayName("addSlice() repeated add/invalidate cycles always yield up-to-date snapshots")
//     void test_AddSlice_RepeatedAddInvalidateCycles_ReturnUpToDateSnapshots() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         assertEquals(0, target.getSlices().size());
//         final var first = mockSliceNode("first slice", LOCAL_NAME_1, SLICE_NAME_1);
//         final var second = mockSliceNode("second slice", LOCAL_NAME_2, SLICE_NAME_2);
//         // when / then: every cycle re-reads the current state
//         target.addSlice(first);
//         final ImmutableList<IElementTreeNode> afterFirst = target.getSlices();
//         assertEquals(1, afterFirst.size());
//         assertSame(first, afterFirst.get(0));
//         target.addSlice(second);
//         final ImmutableList<IElementTreeNode> afterSecond = target.getSlices();
//         assertEquals(2, afterSecond.size());
//         assertSame(first, afterSecond.get(0));
//         assertSame(second, afterSecond.get(1));
//     }

//     @Test
//     @DisplayName("addSlice() invalidates the cached negative lookup of its own slice name")
//     void test_AddSlice_InvalidatesCachedMiss_ForItsOwnSliceName() {
//         // given: a cached miss for "slice1"
//         verifyInitialStateIsWithoutSlices();
//         assertFalse(target.getSlice(SLICE_NAME_1).isPresent());
//         final var sliceNode = mockSliceNode("slice node 1", LOCAL_NAME_1, SLICE_NAME_1);
//         // when
//         target.addSlice(sliceNode);
//         // then
//         assertSame(sliceNode, target.getSlice(SLICE_NAME_1).orElseThrow());
//     }

//     @Test
//     @DisplayName("addSlice() only invalidates the cache entry of the newly added slice name")
//     void test_AddSlice_DoesNotBreakLookupsOfOtherSliceNames() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var sliceA = mockSliceNode("slice node A", LOCAL_NAME_1, SLICE_NAME_1);
//         final var sliceB = mockSliceNode("slice node B", LOCAL_NAME_2, SLICE_NAME_2);
//         target.addSlice(sliceA);
//         assertSame(sliceA, target.getSlice(SLICE_NAME_1).orElseThrow());
//         // when: adding B only invalidates the "slice2" key
//         target.addSlice(sliceB);
//         // then
//         assertSame(sliceA, target.getSlice(SLICE_NAME_1).orElseThrow());
//         assertSame(sliceB, target.getSlice(SLICE_NAME_2).orElseThrow());
//     }

//     @Test
//     @DisplayName("addSlice() performs a plain append - the same instance may be added twice")
//     void test_AddSlice_SameInstanceTwice_NoDeDuplication() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var sliceNode = mockSliceNode("shared slice instance", LOCAL_NAME_1, SLICE_NAME_1);
//         // when
//         target.addSlice(sliceNode);
//         target.addSlice(sliceNode);
//         // then
//         final ImmutableList<IElementTreeNode> slices = target.getSlices();
//         assertEquals(2, slices.size());
//         assertSame(sliceNode, slices.get(0));
//         assertSame(sliceNode, slices.get(1));
//         assertSame(sliceNode, target.getSlice(SLICE_NAME_1).orElseThrow());
//     }

//     @Test
//     @DisplayName("addSlice() preserves insertion order independently of the naming pattern")
//     void test_AddSlice_FiveSlicesAddedInReverseOrder_OrderPreserved() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final List<IElementTreeNode> created = new ArrayList<>();
//         for (final String name : new String[] { "s5", "s4", "s3", "s2", "s1" }) {
//             final var node = mockSliceNode("reverse slice " + name, LOCAL_NAME_1, name);
//             created.add(node);
//             target.addSlice(node);
//         }
//         // when / then
//         final ImmutableList<IElementTreeNode> slices = target.getSlices();
//         assertEquals(5, slices.size());
//         for (int i = 0; i < created.size(); i++) {
//             assertSame(created.get(i), slices.get(i));
//         }
//         for (int i = 0; i < created.size(); i++) {
//             final String name = "s" + (5 - i);
//             assertSame(created.get(i), target.getSlice(name).orElseThrow());
//         }
//     }

//     @ParameterizedTest(name = "stored=[{0}] looked up as [{1}] -> present={2}")
//     @MethodSource("sliceNameMatchingScenarios")
//     @DisplayName("addSlice() exposes exact, untrimmed, unicode aware slice name matching")
//     void test_AddSlice_SliceNameMatchingSemantics(final String storedName, final String lookupName, final boolean expectedPresent) {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var sliceNode = mockSliceNode("slice node [" + storedName + "]", LOCAL_NAME_1, storedName);
//         // when
//         target.addSlice(sliceNode);
//         // then
//         assertEquals(1, target.getSlices().size());
//         assertEquals(expectedPresent, target.getSlice(lookupName).isPresent());
//         if (expectedPresent) {
//             assertSame(sliceNode, target.getSlice(lookupName).orElseThrow());
//         }
//     }

//     @Test
//     @DisplayName("addSlice() leaves identity metadata (the id) intact")
//     void test_AddSlice_KeepsNodeIdIntact() {
//         // given
//         target = createNodeWithId("element-1");
//         verifyInitialStateIsWithoutSlices();
//         final Object idBeforeAddition = target.getId();
//         final var sliceNode = mockSliceNode("slice node", LOCAL_NAME_1, SLICE_NAME_1);
//         // when
//         target.addSlice(sliceNode);
//         // then
//         assertEquals(idBeforeAddition, target.getId());
//         assertEquals(1, target.getSlices().size());
//     }

//     @Test
//     @DisplayName("addSlice() accepts a nested slice container without flattening it")
//     void test_AddSlice_NestedSliceContainer_IsNotFlattened() {
//         // given: a node that is itself a slice container
//         final ElementTreeNode nested = ElementTreeNode.builder().build();
//         final var nestedSlice = mockSliceNode("nested slice", LOCAL_NAME_2, "nested-slice");
//         nested.addSlice(nestedSlice);
//         // when: the nested container is registered as a slice of the parent
//         target.addSlice(nested);
//         // then: nothing is merged/copied into the parent
//         assertEquals(1, target.getSlices().size());
//         assertSame(nested, target.getSlices().get(0));
//         assertEquals(1, nested.getSlices().size());
//         assertSame(nestedSlice, nested.getSlices().get(0));
//         // the nested node resolves its own slice name transparently
//         assertSame(nestedSlice, nested.getSlice("nested-slice").orElseThrow());
//     }

//     @Test
//     @DisplayName("addSlice() hands out defensive copies - previously captured lists stay frozen")
//     void test_AddSlice_PreviouslyCapturedSliceList_StaysUnchangedSnapshot() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final ImmutableList<IElementTreeNode> before = target.getSlices();
//         assertEquals(0, before.size());
//         final var sliceNode = mockSliceNode("slice node", LOCAL_NAME_1, SLICE_NAME_1);
//         // when
//         target.addSlice(sliceNode);
//         // then: the old reference is an immutable snapshot, a new read sees the update
//         assertEquals(0, before.size());
//         assertEquals(1, target.getSlices().size());
//         assertSame(sliceNode, target.getSlices().get(0));
//     }

//     @Test
//     @DisplayName("addSlice() exposes a truly immutable slice collection")
//     void test_AddSlice_ExposedSliceList_IsImmutable() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var sliceNode = mockSliceNode("slice node", LOCAL_NAME_1, SLICE_NAME_1);
//         target.addSlice(sliceNode);
//         final ImmutableList<IElementTreeNode> slices = target.getSlices();
//         assertEquals(1, slices.size());
//         // when / then: mutating operations are rejected
//         assertThrows(UnsupportedOperationException.class, () -> slices.add(sliceNode));
//         assertThrows(UnsupportedOperationException.class, () -> slices.set(0, sliceNode));
//         // the internal state is unchanged
//         assertEquals(1, target.getSlices().size());
//         assertSame(sliceNode, target.getSlices().get(0));
//     }

    @Test
    @DisplayName("addSlice() mutates the structural equality contract (sliceNodes participates)")
    void test_AddSlice_AffectsEqualsAndHashCode() {
        // given: two structurally identical nodes
        final ElementTreeNode first = ElementTreeNode.builder().build();
        final ElementTreeNode second = ElementTreeNode.builder().build();
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        final var sliceNode = mockSliceNode("slice node", LOCAL_NAME_1, SLICE_NAME_1);
        // when: only the first instance receives a slice
        first.addSlice(sliceNode);
        // then
        assertNotEquals(first, second);
        assertNotEquals(first.hashCode(), second.hashCode());
    }

    @Test
    @DisplayName("addSlice() keeps structural equality when both nodes receive the same slice")
    void test_AddSlice_SymmetricAdditions_KeepEquality() {
        // given
        final ElementTreeNode first = ElementTreeNode.builder().build();
        final ElementTreeNode second = ElementTreeNode.builder().build();
        final var sliceNode = mockSliceNode("shared slice instance", LOCAL_NAME_1, SLICE_NAME_1);
        // when
        first.addSlice(sliceNode);
        second.addSlice(sliceNode);
        // then
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

//     @Test
//     @DisplayName("addSlice() scales to 1000 slices keeping order and name resolution correct")
//     void test_AddSlice_ThousandSlices_AllStoredAndResolvable() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final int sliceCount = 1000;
//         final List<IElementTreeNode> created = new ArrayList<>(sliceCount);
//         for (int i = 0; i < sliceCount; i++) {
//             final var node = mockSliceNode("stress slice " + i, LOCAL_NAME_1, "slice-" + i);
//             created.add(node);
//             // when
//             target.addSlice(node);
//         }
//         // then
//         final ImmutableList<IElementTreeNode> slices = target.getSlices();
//         assertEquals(sliceCount, slices.size());
//         for (int i = 0; i < sliceCount; i++) {
//             assertSame(created.get(i), slices.get(i));
//         }
//         for (final String sampled : new String[] { "slice-0", "slice-500", "slice-999" }) {
//             final int index = Integer.parseInt(sampled.substring("slice-".length()));
//             assertSame(created.get(index), target.getSlice(sampled).orElseThrow());
//         }
//     }

//     @Test
//     @DisplayName("addSlice() propagates an IllegalStateException from getSliceName() unwrapped")
//     void test_AddSlice_IllegalStateExceptionFromSliceName_PropagatesUnwrapped() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var node = mock(IElementTreeNode.class, "node with failing slice name provider");
//         final IllegalStateException failure = new IllegalStateException("slice-name-resolution-failed");
//         when(node.getSliceName()).thenThrow(failure);
//         // when / then: no try/catch inside addSlice -> the failure bubbles up unchanged
//         final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> target.addSlice(node));
//         assertSame(failure, thrown);
//         assertEquals("slice-name-resolution-failed", thrown.getMessage());
//         // no half-initialized state behind
//         assertTrue(target.getSlices().isEmpty());
//         assertFalse(target.hasSlices());
//         assertFalse(target.getSlice(SLICE_NAME_1).isPresent());
//     }

//     @Test
//     @DisplayName("addSlice() rethrows domain specific unchecked exceptions as-is")
//     void test_AddSlice_CustomRuntimeExceptionFromSliceName_PropagatesUnwrapped() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var node = mock(IElementTreeNode.class, "node raising a domain exception");
//         final FhirElementProcessingException failure = new FhirElementProcessingException("domain failure while resolving the slice name");
//         when(node.getSliceName()).thenThrow(failure);
//         // when / then
//         final FhirElementProcessingException thrown = assertThrows(FhirElementProcessingException.class, () -> target.addSlice(node));
//         assertSame(failure, thrown);
//         assertTrue(target.getSlices().isEmpty());
//         assertFalse(target.hasSlices());
//     }

//     @Test
//     @DisplayName("addSlice() lets an AssertionError raised by the collaborator escape")
//     void test_AddSlice_AssertionErrorFromSliceName_Propagates() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var node = mock(IElementTreeNode.class, "node violating an invariant");
//         final AssertionError failure = new AssertionError("invariant violated");
//         when(node.getSliceName()).thenThrow(failure);
//         // when / then: Errors are neither caught nor masked
//         final AssertionError thrown = assertThrows(AssertionError.class, () -> target.addSlice(node));
//         assertSame(failure, thrown);
//         assertTrue(target.getSlices().isEmpty());
//         assertFalse(target.hasSlices());
//     }

//     @Test
//     @DisplayName("addSlice() lets an undeclared checked IOException escape unwrapped")
//     void test_AddSlice_UndeclaredCheckedIOException_PropagatesUnwrapped() {
//         // given: a JDK proxy can raise checked exceptions although the interface declares none
//         final IElementTreeNode ioThrowingNode = proxyThrowingIOException();
//         // when / then: no UndeclaredThrowableException, no wrapping
//         final IOException thrown = assertThrows(IOException.class, () -> target.addSlice(ioThrowingNode));
//         assertEquals("undeclared-io-failure", thrown.getMessage());
//         assertTrue(target.getSlices().isEmpty());
//         assertFalse(target.hasSlices());
//     }

//     @Test
//     @DisplayName("addSlice() raises NPE (not IAE) when the provider returns null instead of an Optional")
//     void test_AddSlice_NullOptionalReturned_ThrowsNullPointerException() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var node = mock(IElementTreeNode.class, "node returning a null Optional");
//         when(node.getSliceName()).thenReturn(null);
//         // when / then
//         final NullPointerException thrown = assertThrows(NullPointerException.class, () -> target.addSlice(node));
//         assertNotEquals(MISSING_SLICE_NAME_MESSAGE, thrown.getMessage(), "a null Optional is a contract violation, not the documented missing-name case");
//         assertTrue(target.getSlices().isEmpty());
//         assertFalse(target.hasSlices());
//     }

//     @Test
//     @DisplayName("addSlice() fails during name resolution - strictly before any mutation")
//     void test_AddSlice_NullOptionalReturned_FailsBeforeAnyMutation() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var node = mock(IElementTreeNode.class, "node returning a null Optional");
//         when(node.getSliceName()).thenReturn(null);
//         // when
//         assertThrows(NullPointerException.class, () -> target.addSlice(node));
//         // then: exactly one name resolution took place, nothing else was touched
//         verify(node, times(1)).getSliceName();
//         verifyNoMoreInteractions(node);
//         assertTrue(target.getSlices().isEmpty());
//         assertFalse(target.hasSlices());
//     }

//     @Test
//     @DisplayName("addSlice() followed by a broken slice poisons the slice-by-name lookup")
//     void test_AddSlice_BrokenSliceNameAfterRegistration_PoisonsSliceByNameCache() {
//         // given: healthy during addSlice, broken afterwards
//         final var node = mock(IElementTreeNode.class, "flaky slice node");
//         final IllegalStateException failure = new IllegalStateException("slice-name-resolution-failed");
//         when(node.getSliceName()).thenReturn(Optional.of(SLICE_NAME_1)).thenThrow(failure);
//         // when: registration succeeds ...
//         target.addSlice(node);
//         assertEquals(1, target.getSlices().size());
//         // ... but the by-name loader streams over all stored slices and calls getSliceName() again
//         final RuntimeException thrown = assertThrows(RuntimeException.class, () -> target.getSlice(SLICE_NAME_1));
//         final Throwable root = thrown instanceof UncheckedExecutionException ? thrown.getCause() : thrown;
//         assertSame(failure, root);
//     }

//     @Test
//     @DisplayName("addSlice() - one broken slice breaks name resolution for ALL names")
//     void test_AddSlice_OneBrokenSlice_BreaksAllNameLookups() {
//         // given
//         final var healthy = mockSliceNode("healthy slice", LOCAL_NAME_1, SLICE_NAME_1);
//         final var broken = mock(IElementTreeNode.class, "broken slice");
//         final IllegalStateException failure = new IllegalStateException("broken slice name provider");
//         when(broken.getSliceName()).thenReturn(Optional.of(SLICE_NAME_2)).thenThrow(failure);
//         target.addSlice(healthy);
//         target.addSlice(broken);
//         // when: looking up the healthy name still evaluates the broken node
//         final RuntimeException thrown = assertThrows(RuntimeException.class, () -> target.getSlice(SLICE_NAME_1));
//         final Throwable root = thrown instanceof UncheckedExecutionException ? thrown.getCause() : thrown;
//         assertSame(failure, root);
//         // then: the plain slice list accessor stays functional
//         final ImmutableList<IElementTreeNode> slices = target.getSlices();
//         assertEquals(2, slices.size());
//         assertSame(healthy, slices.get(0));
//         assertSame(broken, slices.get(1));
//     }

//     @Test
//     @DisplayName("addSlice() - a rejected addition leaves no poisoned cache entry behind")
//     void test_AddSlice_RejectedAddition_LeavesNoPoisonedCacheEntries() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var node = mock(IElementTreeNode.class, "always failing slice name provider");
//         final IllegalStateException failure = new IllegalStateException("always-fails");
//         when(node.getSliceName()).thenThrow(failure);
//         // when: the addition is aborted before any mutation
//         assertSame(failure, assertThrows(IllegalStateException.class, () -> target.addSlice(node)));
//         // then: subsequent lookups behave normally (no wrapper exception)
//         assertFalse(target.getSlice(SLICE_NAME_1).isPresent());
//         assertFalse(target.hasSlices());
//         assertTrue(target.getSlices().isEmpty());
//     }

//     @Test
//     @DisplayName("addSlice() - the SLICES cache entry can be reloaded successfully afterwards")
//     void test_AddSlice_SliceListCacheCanBeRepopulated() {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final var sliceNode = mockSliceNode("slice node", LOCAL_NAME_1, SLICE_NAME_1);
//         target.addSlice(sliceNode);
//         // warm-up read repopulates the (already invalidated) SLICES entry
//         assertEquals(1, target.getSlices().size());
//         // when: force a completely fresh load through the CacheLoader
//         invalidateNodeListCacheViaReflection();
//         // then: the SLICES branch completes normally (never reaching the default branch)
//         final ImmutableList<IElementTreeNode> reloaded = target.getSlices();
//         assertEquals(1, reloaded.size());
//         assertSame(sliceNode, reloaded.get(0));
//         assertEquals(reloaded, target.getSlices());
//     }

//     @Test
//     @DisplayName("addSlice() with trace entry logging active characterises the toString() failure path")
//     void test_AddSlice_ToStringFailure_WhenTraceEntryLoggingIsActive() {
//         // given: TRACE level must really be active for the target class logger
//         assumeTrue(activateTraceLogging(), "no SLF4J binding supporting runtime TRACE activation available");
//         try {
//             final IElementTreeNode explodingNode = proxyNode(SLICE_NAME_1, true);
//             // when / then: either the logging layer renders the argument and the failure
//             // aborts the operation before any business logic, or the binding swallows the
//             // formatting error and the normal path is executed. Both outcomes are documented.
//             try {
//                 target.addSlice(explodingNode);
//                 assertEquals(1, target.getSlices().size(), "normal path must store the slice");
//                 assertSame(explodingNode, target.getSlices().get(0));
//             } catch (final IllegalStateException loggingFailure) {
//                 assertEquals("slice-node-toString-boom", loggingFailure.getMessage());
//                 assertTrue(target.getSlices().isEmpty(), "aborted operations must not mutate state");
//                 assertFalse(target.hasSlices());
//             }
//         } finally {
//             deactivateTraceLogging();
//         }
//     }

//     @Test
//     @DisplayName("addSlice() with trace logging inactive never renders the logged argument")
//     void test_AddSlice_ToStringFailure_WithTraceLoggingInactive() {
//         // given: default logging configuration (TRACE inactive)
//         assumeTrue(!isTraceLoggingActive(), "TRACE logging is actively enabled - see the sibling test");
//         final IElementTreeNode explodingNode = proxyNode(SLICE_NAME_1, true);
//         // when: toString() is never evaluated -> no exception
//         target.addSlice(explodingNode);
//         // then
//         assertEquals(1, target.getSlices().size());
//         assertSame(explodingNode, target.getSlices().get(0));
//     }

//     @Test
//     @DisplayName("addSlice() concurrently invoked characterises the unsynchronised slice list")
//     void test_AddSlice_ConcurrentAdditions_CharacteriseUnsynchronisedList() throws Exception {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final int threadCount = 8;
//         // 104 additions in total
//         final int additionsPerThread = 13;
//         final int expectedAdditions = threadCount * additionsPerThread;
//         final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         final AtomicInteger successfulAdditions = new AtomicInteger();
//         final List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());
//         try {
//             final List<Future<?>> futures = new ArrayList<>();
//             for (int t = 0; t < threadCount; t++) {
//                 final int threadIdx = t;
//                 futures.add(executor.submit(() -> {
//                     for (int i = 0; i < additionsPerThread; i++) {
//                         final var node = mockSliceNode("concurrent slice " + threadIdx + "/" + i, LOCAL_NAME_1, "c-" + threadIdx + "-" + i);
//                         try {
//                             target.addSlice(node);
//                             successfulAdditions.incrementAndGet();
//                         } catch (final Throwable failure) {
//                             failures.add(failure);
//                         }
//                     }
//                     return null;
//                 }));
//             }
//             for (final Future<?> future : futures) {
//                 future.get(30, TimeUnit.SECONDS);
//             }
//         } finally {
//             executor.shutdownNow();
//         }
//         // then: characterisation - sliceNodes is a plain ArrayList mutated without
//         // synchronisation, therefore lost updates or runtime exceptions are possible.
//         assertEquals(expectedAdditions, successfulAdditions.get() + failures.size());
//         final ImmutableList<IElementTreeNode> slices = target.getSlices();
//         assertTrue(slices.size() <= successfulAdditions.get(), "more slices than successful additions were observed");
//         if (!failures.isEmpty() || slices.size() != successfulAdditions.get()) {
//             // known thread-safety defect - reported instead of silently accepted
//             System.err.printf("[thread-safety] %d addition(s) failed, %d of %d slices retained%n", failures.size(), slices.size(), successfulAdditions.get());
//         }
//     }

//     @Test
//     @DisplayName("addSlice() concurrent with readers characterises the non-atomic add/invalidate window")
//     void test_AddSlice_ReadersDuringWriter_CharacteriseRaceWindow() throws Exception {
//         // given
//         verifyInitialStateIsWithoutSlices();
//         final int writeCount = 50;
//         final CountDownLatch startSignal = new CountDownLatch(1);
//         final AtomicBoolean stopReader = new AtomicBoolean(false);
//         final List<Throwable> readerFailures = Collections.synchronizedList(new ArrayList<>());
//         final ExecutorService executor = Executors.newFixedThreadPool(2);
//         try {
//             final Future<?> writer = executor.submit(() -> {
//                 startSignal.await();
//                 for (int i = 0; i < writeCount; i++) {
//                     target.addSlice(mockSliceNode("written slice " + i, LOCAL_NAME_1, "w-" + i));
//                 }
//                 return null;
//             });
//             final Future<?> reader = executor.submit(() -> {
//                 startSignal.await();
//                 while (!stopReader.get()) {
//                     try {
//                         target.getSlices();
//                         target.getSlice("w-0");
//                     } catch (final Throwable failure) {
//                         readerFailures.add(failure);
//                     }
//                 }
//                 return null;
//             });
//             // when
//             startSignal.countDown();
//             writer.get(30, TimeUnit.SECONDS);
//             stopReader.set(true);
//             reader.get(30, TimeUnit.SECONDS);
//         } finally {
//             executor.shutdownNow();
//         }
//         // then: documented limitation - readers either see a consistent snapshot or fail
//         // with a concurrency related exception; anything else would be unexpected.
//         assertTrue(target.getSlices().size() <= writeCount);
//         for (final Throwable failure : readerFailures) {
//             assertTrue(failure instanceof ConcurrentModificationException || failure instanceof UncheckedExecutionException || failure instanceof IllegalStateException || failure instanceof NullPointerException || failure instanceof ArrayIndexOutOfBoundsException, "unexpected failure observed by the reader: " + failure);
//         }
//     }
}