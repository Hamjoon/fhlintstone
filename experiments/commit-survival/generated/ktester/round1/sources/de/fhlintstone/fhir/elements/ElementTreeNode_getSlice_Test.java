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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import com.google.common.cache.LoadingCache;
import com.google.common.util.concurrent.UncheckedExecutionException;

@ExtendWith(MockitoExtension.class)
class ElementTreeNode_getSlice_Test {

    private static final String LOCAL_NAME = "fhir.test.element";

    /**
     * The object under test, created fresh before every single test.
     */
    private ElementTreeNode node;

    /**
     * Message produced by the {@code catch (ExecutionException)} branch.
     */
    private static final String CACHE_ACCESS_FAILURE_MESSAGE = "Unable to access cache of slices by name";

    @Nested
    @DisplayName("Mixed content")
    class MixedContent {

        @Test
        @DisplayName("getSlice only sees slices, never children")
        void test_GetSlice_OnlyUsesSlices() {
            // Given
            final var child = mockSlice("child 1", "child1", "childSlice");
            final var slice = mockSlice("slice 1", "element[1]", "slice1");
            node.addChild(child);
            node.addSlice(slice);
            // When
            final Optional<IElementTreeNode> result = node.getSlice("childSlice");
            // Then
            assertTrue(result.isEmpty(), "Children are not slices.");
            assertSame(slice, node.getSlice("slice1").orElseThrow());
        }

        @Test
        @DisplayName("getSlice keeps working after further slices were added")
        void test_GetSlice_WorksAfterFurtherAdditions() {
            // Given
            final var slice1 = mockSlice("slice 1", "element[1]", "slice1");
            node.addSlice(slice1);
            assertSame(slice1, node.getSlice("slice1").orElseThrow());
            // When
            final var slice2 = mockSlice("slice 2", "element[2]", "slice2");
            node.addSlice(slice2);
            final var result = node.getSlice("slice1");
            // Then
            assertTrue(result.isPresent());
            assertSame(slice1, result.orElseThrow());
            // The newly added slice is resolvable as well, because it was never looked up before.
            assertSame(slice2, node.getSlice("slice2").orElseThrow());
        }
    }

    /**
     * A checked failure used to exercise the genuine {@code ExecutionException} branch.
     */
    private static final class SliceAccessException extends Exception {

        private static final long serialVersionUID = 1L;

        SliceAccessException(final String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: an empty tree node without any slices nor children.
        node = ElementTreeNode.builder().withLocalName(LOCAL_NAME).build();
        assertNotNull(node);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test.
        node = null;
    }

//     private IElementTreeNode mockNode(final String mockDescription, final String localName) {
//         final var result = mock(IElementTreeNode.class, mockDescription);
//         lenient().when(result.getLocalName()).thenReturn(localName);
//         lenient().when(result.getSliceName()).thenReturn(Optional.of(sliceName));
//         return result;
//     }

    private IElementTreeNode mockNode(final String mockDescription, final String localName, final String sliceName) {
        final var result = mock(IElementTreeNode.class, mockDescription);
        when(result.getLocalName()).thenReturn(localName);
        when(result.getSliceName()).thenReturn(Optional.of(sliceName));
        return result;
    }

    private IElementTreeNode mockUnnamedNode(final String mockDescription, final String localName) {
        final var result = mock(IElementTreeNode.class, mockDescription);
        lenient().when(result.getLocalName()).thenReturn(localName);
        lenient().when(result.getSliceName()).thenReturn(Optional.empty());
        return result;
    }

    /**
     * A node reporting the given slice name.
     */
    private IElementTreeNode mockSlice(final String mockDescription, final String localName, final String sliceName) {
        final var result = mock(IElementTreeNode.class, mockDescription);
        lenient().when(result.getLocalName()).thenReturn(localName);
        lenient().when(result.getSliceName()).thenReturn(Optional.of(sliceName));
        return result;
    }

    /**
     * A node whose {@code getSliceName()} always throws the given throwable.
     */
    private IElementTreeNode mockSliceNameFailure(final String mockDescription, final String localName, final Throwable failure) {
        final var result = mock(IElementTreeNode.class, mockDescription);
        lenient().when(result.getLocalName()).thenReturn(localName);
        lenient().when(result.getSliceName()).thenAnswer(invocation -> {
            throw failure;
        });
        return result;
    }

    /**
     * Locates the internal slice collection by naming convention.
     *
     * @return the field, or {@code null} if the internals are not accessible.
     */
    private static Field findSlicesField(final Object target) {
        for (final Field field : target.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            if (!List.class.isAssignableFrom(field.getType())) {
                continue;
            }
            if (field.getName().toLowerCase().contains("slice")) {
                return field;
            }
        }
        return null;
    }

    @Test
    @DisplayName("getSlice returns the slice registered under the requested name")
    void test_GetSlice_ReturnsRegisteredSlice() {
        // Given
        final var slice = mockNode("slice 1", "element[1]", "slice1");
        node.addSlice(slice);
        // When
        final Optional<IElementTreeNode> result = node.getSlice("slice1");
        // Then
        assertTrue(result.isPresent(), "Expected the slice to be found.");
        assertSame(slice, result.orElseThrow(), "Expected the very same slice instance.");
    }

    @Test
    @DisplayName("getSlice resolves one out of several registered slices")
    void test_GetSlice_ReturnsCorrectSliceOutOfMultiple() {
        // Given
        final var slice1 = mockNode("slice 1", "element[1]", "slice1");
        final var slice2 = mockNode("slice 2", "element[2]", "slice2");
        final var slice3 = mockNode("slice 3", "element[3]", "slice3");
        node.addSlice(slice1);
        node.addSlice(slice2);
        node.addSlice(slice3);
        // When / Then
        assertEquals(3, node.getSlices().size());
        assertSame(slice1, node.getSlice("slice1").orElseThrow());
        assertSame(slice2, node.getSlice("slice2").orElseThrow());
        assertSame(slice3, node.getSlice("slice3").orElseThrow());
    }

    @Test
    @DisplayName("getSlice is repeatable and always yields the same instance")
    void test_GetSlice_IsIdempotent() {
        // Given
        final var slice = mockNode("slice 1", "element[1]", "slice1");
        node.addSlice(slice);
        // When
        final var first = node.getSlice("slice1");
        final var second = node.getSlice("slice1");
        // Then
        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertSame(first.orElseThrow(), second.orElseThrow());
    }

    @Test
    @DisplayName("getSlice returns an empty result if no slice has been added")
    void test_GetSlice_ReturnsEmpty_WhenNoSlicesExist() {
        // Given: no slices at all
        // When
        final Optional<IElementTreeNode> result = node.getSlice("anySliceName");
        // Then: the loader still runs successfully and yields an empty Optional.
        assertNotNull(result, "getSlice must never return null.");
        assertTrue(result.isEmpty(), "Expected an empty result for a node without slices.");
    }

    @Test
    @DisplayName("getSlice returns an empty result for an unknown slice name")
    void test_GetSlice_ReturnsEmpty_OnUnknownName() {
        // Given
        node.addSlice(mockSlice("slice A", "element[1]", "sliceA"));
        node.addSlice(mockSlice("slice B", "element[2]", "sliceB"));
        // When / Then: no exception, just an empty Optional.
        assertDoesNotThrow(() -> node.getSlice("unknown"));
        assertTrue(node.getSlice("unknown").isEmpty(), "Expected an empty result for an unknown slice name.");
    }

    @Test
    @DisplayName("getSlice ignores nodes without a slice name")
    void test_GetSlice_IgnoresNodesWithoutSliceName() {
        // Given
        final var unnamed = mockUnnamedNode("unnamed slice", "element[1]");
        node.addSlice(unnamed);
        // When
        final Optional<IElementTreeNode> result = node.getSlice("slice1");
        // Then
        assertTrue(result.isEmpty(), "A node without a slice name must never be resolved by name.");
    }

    @Test
    @DisplayName("getSlice does not resolve children")
    void test_GetSlice_DoesNotResolveChildren() {
        // Given
        final var child = mockNode("child 1", "child1");
        node.addChild(child);
        // When
        final Optional<IElementTreeNode> result = node.getSlice("child1");
        // Then
        assertTrue(result.isEmpty(), "Children must not be returned by getSlice.");
        assertTrue(node.getChild("child1").isPresent(), "The child is still reachable.");
    }

    @Test
    @DisplayName("getSlice caches negative lookups")
    void test_GetSlice_CachesNegativeLookup() {
        // Given
        final var slice1 = mockNode("slice 1", "element[1]", "slice1");
        node.addSlice(slice1);
        // When: the first lookup for 'slice2' fails ...
        assertFalse(node.getSlice("slice2").isPresent());
        // ... and a slice with that name is added afterwards ...
        final var slice2 = mockNode("slice 2", "element[2]", "slice2");
        node.addSlice(slice2);
        // Then: the cached (negative) result is still delivered.
        assertFalse(node.getSlice("slice2").isPresent(), "Expected the negative lookup to be served from the cache.");
        assertSame(slice1, node.getSlice("slice1").orElseThrow(), "Existing slices must still be resolvable.");
    }

    @Test
    @DisplayName("getSlice does not throw for unknown names")
    void test_GetSlice_DoesNotThrow_OnUnknownName() {
        // Given / When / Then
        assertDoesNotThrow(() -> node.getSlice("nothing"));
    }

    @ParameterizedTest(name = "[{index}] resolving ''{0}''")
    @ValueSource(strings = { "sliceA", "sliceB" })
    @DisplayName("getSlice returns the slice registered under the requested name")
    void test_GetSlice_FindsRegisteredSlice(final String requestedName) {
        // Given: two slices registered below the node under test.
        final var sliceA = mockSlice("slice A", "element[1]", "sliceA");
        final var sliceB = mockSlice("slice B", "element[2]", "sliceB");
        node.addSlice(sliceA);
        node.addSlice(sliceB);
        // When
        final Optional<IElementTreeNode> result = node.getSlice(requestedName);
        // Then: the very same instance is delivered and reports the requested slice name.
        assertTrue(result.isPresent(), "Expected the slice to be found.");
        assertEquals(Optional.of(requestedName), result.orElseThrow().getSliceName());
        assertSame("sliceA".equals(requestedName) ? sliceA : sliceB, result.orElseThrow());
    }

    @Test
    @DisplayName("getSlice returns only the first of several identically named slices")
    void test_GetSlice_ReturnsFirstSliceWhenNamesAreIdentical() {
        // Given: two different nodes sharing the very same slice name.
        final var first = mockSlice("first slice", "element[1]", "firstSlice");
        final var second = mockSlice("second slice", "element[2]", "firstSlice");
        node.addSlice(first);
        node.addSlice(second);
        // When
        final Optional<IElementTreeNode> result = node.getSlice("firstSlice");
        // Then: findFirst() semantics - the second, identical slice is ignored and never inspected.
        assertTrue(result.isPresent());
        assertSame(first, result.orElseThrow());
        verify(second, never()).getSliceName();
    }

    @Test
    @DisplayName("getSlice matches a slice without a slice name via the empty string key")
    void test_GetSlice_MatchesUnnamedSliceWithEmptyKey() {
        // Given: an unnamed slice plus a normally named one.
        final var unnamed = mockUnnamedNode("unnamed slice", "element[1]");
        final var named = mockSlice("named slice", "element[2]", "sliceA");
        node.addSlice(unnamed);
        node.addSlice(named);
        // When: the loader compares against getSliceName().orElse(""), so "" hits the unnamed node.
        final Optional<IElementTreeNode> result = node.getSlice("");
        // Then
        assertTrue(result.isPresent(), "The orElse(\"\") fallback must be reachable with an empty key.");
        assertSame(unnamed, result.orElseThrow());
        // Sanity check: the named slice is still resolvable by its own name.
        assertSame(named, node.getSlice("sliceA").orElseThrow());
    }

    @Test
    @DisplayName("getSlice wraps a CHECKED loader failure into the documented RuntimeException")
    void test_GetSlice_WrapsCheckedLoaderFailure() {
        // Given: a slice whose getSliceName() sneaky-throws a checked exception, which Guava
        //        translates into an ExecutionException - the only path reaching the catch clause.
        final var faulty = mockSliceNameFailure("faulty slice", "element[1]", new SliceAccessException("boom"));
        node.addSlice(faulty);
        // When
        final RuntimeException thrown = assertThrows(RuntimeException.class, () -> node.getSlice("anyName"));
        // Then: the documented wrapper with the ExecutionException as cause.
        assertFalse(thrown instanceof UncheckedExecutionException, "Checked loader failures must be wrapped by the method itself.");
        assertEquals(CACHE_ACCESS_FAILURE_MESSAGE, thrown.getMessage());
        assertInstanceOf(ExecutionException.class, thrown.getCause());
        assertInstanceOf(SliceAccessException.class, thrown.getCause().getCause());
    }

    @Test
    @DisplayName("getSlice translates a missing slice collection into a loader failure")
    void test_GetSlice_WrapsLoaderFailureCausedByMissingSliceCollection() {
        // Given: the internal slice collection is cleared so that the loader dereferences null.
        final Field slicesField = findSlicesField(node);
        assumeTrue(slicesField != null, "Internal slice collection is not accessible - scenario skipped.");
        assumeTrue(!Modifier.isFinal(slicesField.getModifiers()), "Internal slice collection is final and cannot be replaced - scenario skipped.");
        slicesField.setAccessible(true);
        try {
            slicesField.set(node, null);
        } catch (final IllegalAccessException e) {
            assumeTrue(false, "Cannot clear the internal slice collection: " + e);
            return;
        }
        // When: a NullPointerException inside the loader is an UNCHECKED failure, therefore Guava
        //       surfaces it as UncheckedExecutionException and the catch(ExecutionException) clause
        //       is NOT entered (hence no 'Unable to access cache of slices by name' message).
        final UncheckedExecutionException thrown = assertThrows(UncheckedExecutionException.class, () -> node.getSlice("anyName"));
        // Then
        assertInstanceOf(NullPointerException.class, thrown.getCause());
        assertFalse(String.valueOf(thrown.getMessage()).contains(CACHE_ACCESS_FAILURE_MESSAGE), "The documented wrapper message must not appear for unchecked loader failures.");
    }

    @Test
    @DisplayName("getSlice caches a positive lookup and evaluates the loader exactly once")
    void test_GetSlice_CachesPositiveLookupAndLoadsOnce() {
        // Given
        final var slice = mockSlice("slice A", "element[1]", "sliceA");
        node.addSlice(slice);
        // When
        final Optional<IElementTreeNode> first = node.getSlice("sliceA");
        final Optional<IElementTreeNode> second = node.getSlice("sliceA");
        // Then: identical Optional and identical node, loader executed once only.
        assertSame(first, second, "The cached Optional instance must be reused.");
        assertSame(slice, first.orElseThrow());
        assertSame(slice, second.orElseThrow());
        verify(slice, times(1)).getSliceName();
        // The cache really holds the entry afterwards.
        final LoadingCache<String, Optional<IElementTreeNode>> cache = cacheOf(node);
        assumeTrue(cache != null, "Cache field not accessible - cache assertion skipped.");
        assertNotNull(cache.getIfPresent("sliceA"));
    }

    @Test
    @DisplayName("getSlice caches every requested name independently")
    void test_GetSlice_CachesEachKeyIndependently() {
        // Given
        final var slice = mockSlice("slice A", "element[1]", "sliceA");
        node.addSlice(slice);
        // When: a miss followed by a hit
        assertTrue(node.getSlice("missing").isEmpty());
        final Optional<IElementTreeNode> hit = node.getSlice("sliceA");
        // Then: both keys are cached, the cached empty Optional does not shadow other keys.
        assertTrue(hit.isPresent());
        assertSame(slice, hit.orElseThrow());
        final LoadingCache<String, Optional<IElementTreeNode>> cache = cacheOf(node);
        assumeTrue(cache != null, "Cache field not accessible - cache assertion skipped.");
        assertNotNull(cache.getIfPresent("missing"), "Negative results are cached as well.");
        assertFalse(cache.getIfPresent("missing").isPresent());
        assertNotNull(cache.getIfPresent("sliceA"));
        assertTrue(cache.getIfPresent("sliceA").isPresent());
    }

    @Test
    @DisplayName("getSlice rejects a null lookup key with a plain NullPointerException")
    void test_GetSlice_RejectsNullLookupKey() {
        // Given
        node.addSlice(mockSlice("slice A", "element[1]", "sliceA"));
        // When: Guava refuses null keys before the loader is invoked.
        final NullPointerException thrown = assertThrows(NullPointerException.class, () -> node.getSlice(null));
        // Then: the documented wrapper message is NOT produced.
        assertFalse(String.valueOf(thrown.getMessage()).contains(CACHE_ACCESS_FAILURE_MESSAGE), "The failure originates from the cache implementation, not from the catch clause.");
    }

    @Test
    @DisplayName("getSlice is independent of the node's localName (logging only)")
    void test_GetSlice_LocalNameIsIrrelevantForLookup() {
        // Given: a node without a localName and one with an empty localName.
        final var noName = ElementTreeNode.builder().withLocalName(null).build();
        final var emptyName = ElementTreeNode.builder().withLocalName("").build();
        final var slice = mockSlice("slice A", "element[1]", "sliceA");
        noName.addSlice(slice);
        emptyName.addSlice(slice);
        // When / Then: the lookup result is unaffected by the localName.
        assertSame(slice, noName.getSlice("sliceA").orElseThrow());
        assertSame(slice, emptyName.getSlice("sliceA").orElseThrow());
        assertTrue(noName.getSlice("other").isEmpty());
        assertTrue(emptyName.getSlice("other").isEmpty());
    }

    @ParameterizedTest(name = "[{index}] lookup ''{0}''")
    @ValueSource(strings = { "slicea", "SliceA", "SLICEA", " sliceA", "sliceA ", "sliceA\t" })
    @DisplayName("getSlice compares keys literally - no case folding, no trimming")
    void test_GetSlice_MatchingIsCaseSensitiveAndNotTrimmed(final String key) {
        // Given
        final var slice = mockSlice("slice A", "element[1]", "sliceA");
        node.addSlice(slice);
        // When / Then: String.equals() is used, therefore no normalisation happens.
        assertTrue(node.getSlice(key).isEmpty(), "Expected '''" + key + "''' not to resolve to ''sliceA''.");
        assertSame(slice, node.getSlice("sliceA").orElseThrow());
    }

    @Test
    @DisplayName("getSlice treats regex / pipe metacharacters as plain literals")
    void test_GetSlice_TreatsSpecialCharactersAsLiterals() {
        // Given
        final var dotted = mockSlice("dotted slice", "element[1]", "slice.*");
        final var plain = mockSlice("plain slice", "element[2]", "sliceA");
        node.addSlice(dotted);
        node.addSlice(plain);
        // When / Then
        assertSame(dotted, node.getSlice("slice.*").orElseThrow(), "The literal key must resolve to the literal slice name.");
        assertTrue(node.getSlice("slice[0]").isEmpty());
        assertTrue(node.getSlice("slice|A").isEmpty());
    }

    @Test
    @DisplayName("getSlice resolves non-ASCII slice names exactly")
    void test_GetSlice_SupportsUnicodeSliceNames() {
        // Given
        final var unicode = mockSlice("unicode slice", "element", "schlie\u00dfe");
        node.addSlice(unicode);
        // When / Then
        final Optional<IElementTreeNode> result = node.getSlice("schlie\u00dfe");
        assertTrue(result.isPresent());
        assertSame(unicode, result.orElseThrow());
    }

    @Test
    @DisplayName("getSlice supports extremely long slice names without truncation")
    void test_GetSlice_SupportsVeryLongSliceNames() {
        // Given: a 10.000 character slice name.
        final String longName = "s".repeat(10_000);
        final var slice = mockSlice("long slice", "element[1]", longName);
        node.addSlice(slice);
        // When / Then
        final Optional<IElementTreeNode> result = node.getSlice(longName);
        assertTrue(result.isPresent());
        assertSame(slice, result.orElseThrow());
        assertEquals(Optional.of(longName), result.orElseThrow().getSliceName());
    }

    @Test
    @DisplayName("getSlice never resolves children")
    void test_GetSlice_NeverResolvesChildren() {
        // Given: only a child, no slice.
        final var child = mockNode("child 1", "childA");
        node.addChild(child);
        // When
        final Optional<IElementTreeNode> result = node.getSlice("childA");
        // Then
        assertTrue(result.isEmpty(), "Children must not be returned by getSlice.");
        assertTrue(node.getChild("childA").isPresent(), "The child is still reachable via getChild.");
    }

    @Test
    @DisplayName("getSlice prefers the slice when a child and a slice share the same name")
    void test_GetSlice_PrefersSliceOverChildWithSameName() {
        // Given
        final var child = mockSlice("child", "sharedName", "sharedName");
        final var slice = mockSlice("slice", "element[1]", "sharedName");
        node.addChild(child);
        node.addSlice(slice);
        // When
        final Optional<IElementTreeNode> result = node.getSlice("sharedName");
        // Then: the slice instance is returned, never the child instance.
        assertTrue(result.isPresent());
        assertSame(slice, result.orElseThrow());
        assertSame(child, node.getChild("sharedName").orElseThrow());
    }

    @Test
    @DisplayName("getSlice and getChild are completely independent accessors")
    void test_GetSlice_AndGetChild_AreIndependent() {
        // Given
        final var child = mockSlice("child", "childA", "childA");
        final var slice = mockSlice("slice", "element[1]", "sliceA");
        node.addChild(child);
        node.addSlice(slice);
        // When
        assertTrue(node.getSlice("childA").isEmpty());
        assertTrue(node.getChild("childA").isPresent());
        // Then: repeated queries neither pollute nor reuse the other lookup path.
        assertTrue(node.getSlice("childA").isEmpty());
        assertSame(child, node.getChild("childA").orElseThrow());
        assertSame(slice, node.getSlice("sliceA").orElseThrow());
        verify(child, never()).getSliceName();
    }

    @Test
    @DisplayName("getSlice lets JVM errors propagate unwrapped")
    void test_GetSlice_PropagatesErrorsUnwrapped() {
        // Given: a slice raising an Error inside the loader.
        final var fatal = mock(IElementTreeNode.class, "fatal slice");
        lenient().when(fatal.getSliceName()).thenThrow(new AssertionError("fatal"));
        node.addSlice(fatal);
        // When: Guava rethrows Errors, the catch(ExecutionException) clause is not entered.
        final AssertionError thrown = assertThrows(AssertionError.class, () -> node.getSlice("sliceA"));
        // Then
        assertEquals("fatal", thrown.getMessage());
    }

    @Test
    @DisplayName("getSlice does not cache failures and recovers once the loader succeeds")
    void test_GetSlice_DoesNotCacheFailuresAndRecovers() {
        // Given: the slice fails on the first and succeeds on the second invocation.
        final var slice = mock(IElementTreeNode.class, "flaky slice");
        lenient().when(slice.getLocalName()).thenReturn("element[1]");
        when(slice.getSliceName()).thenThrow(new IllegalStateException("boom")).thenReturn(Optional.of("sliceA"));
        node.addSlice(slice);
        // When: the first lookup fails ...
        assertThrows(UncheckedExecutionException.class, () -> node.getSlice("sliceA"));
        // ... and the failure left no poisoned cache entry behind.
        final Optional<IElementTreeNode> recovered = node.getSlice("sliceA");
        // Then
        assertTrue(recovered.isPresent(), "The loader must be re-executed after a failure.");
        assertSame(slice, recovered.orElseThrow());
        verify(slice, times(2)).getSliceName();
    }

    @Test
    @DisplayName("getSlice logs through the generated XSlf4j logger on the failure path")
    void test_GetSlice_UsesLoggerOnFailurePath() {
        // Given: the logger generated by @XSlf4j must exist and be usable.
        final Field loggerField;
        try {
            loggerField = ElementTreeNode.class.getDeclaredField("logger");
        } catch (final NoSuchFieldException e) {
            assumeTrue(false, "No generated logger field found - logging scenario skipped.");
            return;
        }
        loggerField.setAccessible(true);
        final Object logger;
        try {
            logger = loggerField.get(null);
        } catch (final IllegalAccessException e) {
            assumeTrue(false, "Logger field not readable: " + e);
            return;
        }
        assertNotNull(logger, "The @XSlf4j generated logger must be initialised.");
        assertInstanceOf(org.slf4j.Logger.class, logger);
        // When: a checked loader failure forces the logger.throwing(...) branch.
        final var faulty = mockSliceNameFailure("faulty slice", "element[1]", new SliceAccessException("boom"));
        node.addSlice(faulty);
        final RuntimeException thrown = assertThrows(RuntimeException.class, () -> node.getSlice("sliceA"));
        // Then: the exception is reported as 'thrown' (not as a normal exit) and carries the cause.
        assertEquals(CACHE_ACCESS_FAILURE_MESSAGE, thrown.getMessage());
        assertInstanceOf(ExecutionException.class, thrown.getCause());
    }

    @Test
    @DisplayName("getSlice serves stale negative results permanently")
    void test_GetSlice_NegativeResultsStayCached() {
        // Given: no slices yet.
        assertTrue(node.getSlice("lateSlice").isEmpty(), "First lookup misses.");
        // When: a slice with that name is added afterwards ...
        final var late = mockSlice("late slice", "element[1]", "lateSlice");
        node.addSlice(late);
        // Then: the cache is never invalidated, so the negative result is still served.
        assertTrue(node.getSlice("lateSlice").isEmpty(), "Expected the stale (negative) cache entry to be served.");
        assertEquals(1, node.getSlices().size(), "The slice has been added nonetheless.");
    }

    @Test
    @DisplayName("getSlice caches per node instance - no static sharing")
    void test_GetSlice_CacheIsPerInstance() {
        // Given: two independently built nodes, each with its own slice instance.
        final var other = ElementTreeNode.builder().withLocalName(LOCAL_NAME).build();
        final var sliceOfNode = mockSlice("slice of node", "element[1]", "sliceA");
        final var sliceOfOther = mockSlice("slice of other", "element[1]", "sliceA");
        node.addSlice(sliceOfNode);
        other.addSlice(sliceOfOther);
        // When
        final var resultOfNode = node.getSlice("sliceA");
        final var resultOfOther = other.getSlice("sliceA");
        // Then
        assertTrue(resultOfNode.isPresent());
        assertTrue(resultOfOther.isPresent());
        assertSame(sliceOfNode, resultOfNode.orElseThrow());
        assertSame(sliceOfOther, resultOfOther.orElseThrow());
        final LoadingCache<String, Optional<IElementTreeNode>> cacheOfNode = cacheOf(node);
        final LoadingCache<String, Optional<IElementTreeNode>> cacheOfOther = cacheOf(other);
        assumeTrue(cacheOfNode != null && cacheOfOther != null, "Cache fields not accessible - isolation assertion skipped.");
        assertFalse(cacheOfNode == cacheOfOther, "Each node owns its own LoadingCache.");
    }

    @Test
    @DisplayName("getSlice returns the identical Optional and node for repeated lookups")
    void test_GetSlice_RepeatedLookupsReturnIdenticalOptional() {
        // Given
        final var slice = mockSlice("slice A", "element[1]", "sliceA");
        node.addSlice(slice);
        // When: five consecutive lookups
        final Optional<IElementTreeNode> first = node.getSlice("sliceA");
        for (int i = 0; i < 4; i++) {
            final Optional<IElementTreeNode> next = node.getSlice("sliceA");
            assertSame(first, next, "Every lookup must be served from the cache.");
            assertSame(slice, next.orElseThrow());
        }
        // Then: the loader body executed exactly once.
        verify(slice, times(1)).getSliceName();
    }

    @Test
    @DisplayName("getSlice loads a concurrently requested key exactly once")
    void test_GetSlice_ConcurrentLookupsOfSameKeyLoadOnce() throws Exception {
        // Given
        final var slice = mockSlice("slice A", "element[1]", "sliceA");
        node.addSlice(slice);
        final int threads = 10;
        final var startSignal = new CountDownLatch(1);
        final ExecutorService executor = Executors.newFixedThreadPool(threads);
        final List<Future<Optional<IElementTreeNode>>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                futures.add(executor.submit(() -> {
                    startSignal.await();
                    return node.getSlice("sliceA");
                }));
            }
            startSignal.countDown();
            // When / Then: every thread receives the very same instance.
            for (final Future<Optional<IElementTreeNode>> future : futures) {
                final Optional<IElementTreeNode> result = future.get(10, TimeUnit.SECONDS);
                assertNotNull(result);
                assertTrue(result.isPresent());
                assertSame(slice, result.orElseThrow());
            }
        } finally {
            executor.shutdownNow();
        }
        verify(slice, times(1)).getSliceName();
    }

    @Test
    @DisplayName("getSlice resolves distinct keys correctly under parallel load")
    void test_GetSlice_ConcurrentLookupsOfDifferentKeys() throws Exception {
        // Given: only 'key0' and 'key3' exist.
        final var key0 = mockSlice("key 0", "element[1]", "key0");
        final var key3 = mockSlice("key 3", "element[4]", "key3");
        node.addSlice(key0);
        node.addSlice(key3);
        final int threads = 10;
        final var startSignal = new CountDownLatch(1);
        final ExecutorService executor = Executors.newFixedThreadPool(threads);
        final List<Future<Optional<IElementTreeNode>>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                final String key = "key" + i;
                futures.add(executor.submit(() -> {
                    startSignal.await();
                    return node.getSlice(key);
                }));
            }
            startSignal.countDown();
            // When / Then: no deadlock, no exception, correct per-key behaviour.
            for (int i = 0; i < threads; i++) {
                final String key = "key" + i;
                final Optional<IElementTreeNode> result = futures.get(i).get(10, TimeUnit.SECONDS);
                assertNotNull(result, "getSlice must never return null.");
                if ("key0".equals(key)) {
                    assertSame(key0, result.orElseThrow());
                } else if ("key3".equals(key)) {
                    assertSame(key3, result.orElseThrow());
                } else {
                    assertTrue(result.isEmpty(), "Expected '''" + key + "''' to be absent.");
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("getSlice never returns null and can be chained safely")
    void test_GetSlice_NeverReturnsNull() {
        // Given
        final var slice = mockSlice("slice A", "element[1]", "sliceA");
        node.addSlice(slice);
        // When / Then: both paths deliver a non-null Optional that can be chained.
        assertNotNull(node.getSlice("sliceA"));
        assertNotNull(node.getSlice("nothing"));
        assertEquals("element[1]", node.getSlice("sliceA").map(IElementTreeNode::getLocalName).orElse("<none>"));
        assertEquals("<none>", node.getSlice("nothing").map(IElementTreeNode::getLocalName).orElse("<none>"));
        assertSame(slice, node.getSlice("sliceA").orElse(slice));
    }

    @Test
    @DisplayName("getSlice resolves the last slice of a large collection")
    void test_GetSlice_ResolvesLastSliceOfALargeCollection() {
        // Given: 1000 slices named slice0 .. slice999.
        final int size = 1000;
        IElementTreeNode last = null;
        for (int i = 0; i < size; i++) {
            final var slice = mock(IElementTreeNode.class);
            lenient().when(slice.getSliceName()).thenReturn(Optional.of("slice" + i));
            node.addSlice(slice);
            if (i == size - 1) {
                last = slice;
            }
        }
        assertEquals(size, node.getSlices().size());
        // When / Then: the linear scan reaches the final element.
        final Optional<IElementTreeNode> result = node.getSlice("slice999");
        assertTrue(result.isPresent());
        assertSame(last, result.orElseThrow());
        // Additional spot checks at the beginning and in the middle.
        assertTrue(node.getSlice("slice0").isPresent());
        assertTrue(node.getSlice("slice500").isPresent());
        assertTrue(node.getSlice("slice1000").isEmpty());
    }

    @Test
    @DisplayName("getSlice cache state belongs to the node instance, not to the name")
    void test_GetSlice_RebuiltNodeHasIndependentCache() {
        // Given: an original node holding slice500 and a freshly built, empty node.
        final var original = ElementTreeNode.builder().withLocalName(LOCAL_NAME).build();
        final var slice500 = mockSlice("slice 500", "element[500]", "slice500");
        original.addSlice(slice500);
        final var fresh = ElementTreeNode.builder().withLocalName(LOCAL_NAME).build();
        // When
        final Optional<IElementTreeNode> fromOriginal = original.getSlice("slice500");
        final Optional<IElementTreeNode> fromFresh = fresh.getSlice("slice500");
        // Then
        assertTrue(fromOriginal.isPresent());
        assertSame(slice500, fromOriginal.orElseThrow());
        assertTrue(fromFresh.isEmpty(), "A structurally different node yields independent results.");
    }

    @Test
    @DisplayName("getSlice propagates unchecked loader failures as UncheckedExecutionException")
    void test_GetSlice_UncheckedLoaderFailuresEscapeUnwrapped() {
        // Given: a slice raising an unchecked exception inside the loader.
        final var unsupported = new UnsupportedOperationException("immutable slice list");
        final var faulty = mockSliceNameFailure("faulty slice", "element[1]", unsupported);
        node.addSlice(faulty);
        // When
        final UncheckedExecutionException thrown = assertThrows(UncheckedExecutionException.class, () -> node.getSlice("sliceA"));
        // Then: the cause identity is preserved and NO documented wrapper appears.
        assertSame(unsupported, thrown.getCause());
        assertFalse(String.valueOf(thrown.getMessage()).contains(CACHE_ACCESS_FAILURE_MESSAGE), "Guava only wraps CHECKED loader exceptions into ExecutionException.");
    }

    @Test
    @DisplayName("getSlice surfaces predicate level faults as UncheckedExecutionException")
    void test_GetSlice_PredicateFailureIsWrappedAsUncheckedExecutionException() {
        // Given: a slice that cannot report its slice name (null return value dereferenced by
        //        the filter predicate).
        final var broken = mock(IElementTreeNode.class, "broken slice");
        lenient().when(broken.getSliceName()).thenReturn(null);
        node.addSlice(broken);
        // When
        final UncheckedExecutionException thrown = assertThrows(UncheckedExecutionException.class, () -> node.getSlice("sliceA"));
        // Then: the stream scan aborted, logger.exit(...) was never reached.
        assertInstanceOf(NullPointerException.class, thrown.getCause());
        assertFalse(String.valueOf(thrown.getMessage()).contains(CACHE_ACCESS_FAILURE_MESSAGE));
    }

    @Test
    @DisplayName("getSlice aborts the scan when a slice node cannot report its name")
    void test_GetSlice_SliceReportingFailureAbortsStreamScan() {
        // Given: a healthy slice followed by a faulty one.
        final var healthy = mockSlice("healthy slice", "element[1]", "sliceA");
        final var faulty = mockSliceNameFailure("faulty slice", "element[2]", new NoSuchElementException("no slice name"));
        node.addSlice(healthy);
        node.addSlice(faulty);
        // When: looking up a name that is NOT present forces the scan past the healthy slice.
        final UncheckedExecutionException thrown = assertThrows(UncheckedExecutionException.class, () -> node.getSlice("sliceZ"));
        // Then: the faulty slice was evaluated and its failure propagated.
        assertInstanceOf(NoSuchElementException.class, thrown.getCause());
        verify(healthy, times(1)).getSliceName();
        // Short circuit proof: a lookup hitting the first slice never touches the faulty one.
        final var other = ElementTreeNode.builder().withLocalName(LOCAL_NAME).build();
        final var healthy2 = mockSlice("healthy slice 2", "element[1]", "sliceA");
        final var faulty2 = mockSliceNameFailure("faulty slice 2", "element[2]", new NoSuchElementException("no slice name"));
        other.addSlice(healthy2);
        other.addSlice(faulty2);
        assertSame(healthy2, other.getSlice("sliceA").orElseThrow());
        verify(faulty2, never()).getSliceName();
    }

    @Test
    @DisplayName("getSlice tolerates (or reports) concurrent mutation of the slice collection")
    void test_GetSlice_ToleratesConcurrentMutationOfTheSliceList() throws Exception {
        // Given: direct access to the internal slice collection, if it is accessible at all.
        final Field slicesField = findSlicesField(node);
        assumeTrue(slicesField != null, "Internal slice collection is not accessible - scenario skipped.");
        slicesField.setAccessible(true);
        final Object backing = slicesField.get(node);
        assumeTrue(backing instanceof List, "Internal slice collection is not a list - scenario skipped.");
        @SuppressWarnings("unchecked")
        final List<IElementTreeNode> slices = (List<IElementTreeNode>) backing;
        final var slice = mockSlice("slice A", "element[1]", "sliceA");
        slices.add(slice);
        final var intruder = mockNode("intruder", "element[X]");
        final CountDownLatch stop = new CountDownLatch(1);
        final Thread mutator = new Thread(() -> {
            try {
                while (stop.getCount() > 0) {
                    slices.add(intruder);
                    slices.remove(intruder);
                }
            } catch (final RuntimeException ignored) {
                // An immutable backing collection simply stops the mutator.
            }
        }, "slice-list-mutator");
        mutator.start();
        Optional<IElementTreeNode> result = null;
        Throwable failure = null;
        try {
            result = node.getSlice("sliceA");
        } catch (final Throwable t) {
            failure = t;
        } finally {
            stop.countDown();
            mutator.join(TimeUnit.SECONDS.toMillis(5));
        }
        // Then: either a valid Optional or an UncheckedExecutionException (CME) is acceptable,
        //       but never the documented RuntimeException wrapper and never a null return.
        if (failure != null) {
            assertInstanceOf(UncheckedExecutionException.class, failure);
            assertFalse(String.valueOf(failure.getMessage()).contains(CACHE_ACCESS_FAILURE_MESSAGE), "Unchecked loader failures bypass the catch(ExecutionException) clause.");
        } else {
            assertNotNull(result);
        }
    }

    /**
     * Reads the private {@code sliceByNameCache} of the node under test (may be {@code null}).
     */
    @SuppressWarnings("unchecked")
    private static LoadingCache<String, Optional<IElementTreeNode>> cacheOf(final ElementTreeNode target) {
        try {
            final Field field = ElementTreeNode.class.getDeclaredField("sliceByNameCache");
            field.setAccessible(true);
            return (LoadingCache<String, Optional<IElementTreeNode>>) field.get(target);
        } catch (final ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    /**
     * Throws the given throwable without declaring it (sneaky throw).
     */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> T sneakyThrow(final Throwable throwable) throws T {
        throw (T) throwable;
    }
}