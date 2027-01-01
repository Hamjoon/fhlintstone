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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.util.concurrent.UncheckedExecutionException;

@ExtendWith(MockitoExtension.class)
class ElementTreeNode_getChild_Test {

    /**
     * System under test - recreated for every single test case.
     */
    private static ElementTreeNode sut;

    /**
     * The message the focal method uses when the underlying cache access fails.
     */
    private static final String CACHE_ACCESS_ERROR_MESSAGE = "Unable to access cache of children by localName";

    @BeforeEach
    void setupBeforeEach() {
        // a fresh tree node guarantees a clean (empty) child cache for each test
        sut = ElementTreeNode.builder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        sut = null;
    }

//     private IElementTreeNode mockNode(final String mockDescription, final String localName) {
//         final var result = mock(IElementTreeNode.class, mockDescription);
//         lenient().when(result.getLocalName()).thenReturn(localName);
//         lenient().when(result.getSliceName()).thenReturn(Optional.of(sliceName));
//         return result;
//     }

    private IElementTreeNode mockNode(final String mockDescription, final String localName, final String sliceName) {
        final var result = mock(IElementTreeNode.class, mockDescription);
        lenient().when(result.getLocalName()).thenReturn(localName);
        lenient().when(result.getSliceName()).thenReturn(Optional.of(sliceName));
        return result;
    }

    /**
     * Replaces the internal {@code LoadingCache} of the node under test. This is the only way to
     * deterministically exercise the {@code ExecutionException} branch and the loader failure
     * branches of {@link ElementTreeNode#getChild(String)}, because the production loader derives
     * its input exclusively from {@code getChildren()}.
     */
    private void replaceChildCache(final CacheLoader<String, Optional<IElementTreeNode>> loader) {
        try {
            final var field = ElementTreeNode.class.getDeclaredField("childByLocalNameCache");
            field.setAccessible(true);
            field.set(sut, CacheBuilder.newBuilder().build(loader));
        } catch (final ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("Unable to replace the internal child cache of " + ElementTreeNode.class.getName(), e);
        }
    }

    @Test
    void test_GetChild_ReturnsEmptyOptional_OnNodeWithoutChildren() {
        final var result = sut.getChild("child1");
        assertTrue(result.isPresent() == false);
        assertEquals(Optional.empty(), result);
    }

    @Test
    void test_GetChild_ReturnsMatchingChild_ByLocalName() {
        final var child1 = mockNode("node 1", "child1");
        sut.addChild(child1);
        final var result = sut.getChild("child1");
        assertTrue(result.isPresent());
        assertSame(child1, result.orElseThrow());
    }

    @Test
    void test_GetChild_ReturnsEmptyOptional_OnNonExistingLocalName() {
        final var child1 = mockNode("node 1", "child1");
        sut.addChild(child1);
        assertFalse(sut.getChild("child2").isPresent());
        assertFalse(sut.getChild("").isPresent());
        assertFalse(sut.getChild("CHILD1").isPresent());
    }

    @Test
    void test_GetChild_ReturnsCorrectChild_OutOfMultipleChildren() {
        final var child1 = mockNode("node 1", "child1");
        final var child2 = mockNode("node 2", "child2");
        final var child3 = mockNode("node 3", "child3");
        sut.addChild(child1);
        sut.addChild(child2);
        sut.addChild(child3);
        assertSame(child1, sut.getChild("child1").orElseThrow());
        assertSame(child2, sut.getChild("child2").orElseThrow());
        assertSame(child3, sut.getChild("child3").orElseThrow());
        assertEquals(3, sut.getChildren().size());
    }

    @Test
    void test_GetChild_DoesNotReturnSliceNodes() {
        final var slice1 = mockNode("slice 1", "child1", "slice1");
        sut.addSlice(slice1);
        assertFalse(sut.getChild("slice1").isPresent());
        assertTrue(sut.getSlices().contains(slice1));
    }

    @Test
    void test_GetChild_IsConsistentWithGetChildren() {
        final var child1 = mockNode("node 1", "child1");
        final var child2 = mockNode("node 2", "child2");
        sut.addChild(child1);
        sut.addChild(child2);
        sut.getChildren().stream().forEach(child -> assertSame(child, sut.getChild(child.getLocalName()).orElseThrow()));
    }

    @Test
    void test_GetChild_RepeatedCallsReturnSameResult() {
        final var child1 = mockNode("node 1", "child1");
        sut.addChild(child1);
        final var first = sut.getChild("child1");
        final var second = sut.getChild("child1");
        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertSame(first.orElseThrow(), second.orElseThrow());
    }

    /**
     * Happy path: the node owns children and one of them carries the requested localName. Verifies
     * the branch of the {@code CacheLoader} where {@code findFirst()} yields a match and {@code
     * getChild} returns it wrapped into a present {@code Optional}.
     */
    @ParameterizedTest(name = "#{index}: localName = \"{0}\"")
    @ValueSource(strings = { "patient", "id" })
    void test_GetChild_ReturnsMatchingChild_ForVariousLocalNames(final String localName) {
        // arrange: an unrelated child first, the expected child afterwards
        final var unrelated = mockNode("unrelated child", "unrelated");
        final var expected = mockNode("expected child", localName);
        sut.addChild(unrelated);
        sut.addChild(expected);
        // act
        final var result = sut.getChild(localName);
        // assert
        assertTrue(result.isPresent(), "Expected a present Optional for localName '" + localName + "'");
        assertSame(expected, result.orElseThrow());
    }

    /**
     * Several children share the same localName - {@code findFirst()} semantics must be honored,
     * i.e. only the FIRST inserted matching child is returned.
     */
    @Test
    void test_GetChild_ReturnsOnlyFirstMatch_WhenLocalNameIsDuplicated() {
        final var firstDuplicate = mockNode("first duplicate", "duplicate");
        final var secondDuplicate = mockNode("second duplicate", "duplicate");
        sut.addChild(firstDuplicate);
        sut.addChild(secondDuplicate);
        final var result = sut.getChild("duplicate");
        assertTrue(result.isPresent());
        assertSame(firstDuplicate, result.orElseThrow());
    }

    /**
     * The node has children but none matches the requested localName. Covers the loader branch
     * where {@code findFirst()} produces an empty {@code Optional}. Lookup is case sensitive and
     * the empty string is a legal (but unmatched) key.
     */
    @ParameterizedTest(name = "#{index}: localName = \"{0}\"")
    @ValueSource(strings = { "nonExistingLocalName", "PATIENT", "" })
    void test_GetChild_ReturnsEmptyOptional_WhenNoChildMatches(final String localName) {
        // arrange
        sut.addChild(mockNode("patient child", "patient"));
        // act
        final var result = sut.getChild(localName);
        // assert
        assertFalse(result.isPresent(), "localName '" + localName + "' must not resolve to any child");
        assertEquals(Optional.empty(), result);
    }

    /**
     * A freshly built node owns no children at all - the loader has to cope with an empty stream
     * and simply report "no child" instead of failing.
     */
    @Test
    void test_GetChild_ReturnsEmptyOptional_OnNodeWithoutAnyChildren() {
        final var children = sut.getChildren();
        assertTrue(children == null || children.isEmpty(), "A freshly built node must not expose children");
        assertFalse(sut.getChild("anyLocalName").isPresent());
        assertEquals(Optional.empty(), sut.getChild("anyLocalName"));
    }

    /**
     * A {@code null} localName reaches the underlying {@code LoadingCache}, which forbids null
     * keys. The documented failure behaviour (an unchecked {@link NullPointerException}) is
     * verified - the value must NOT be silently reported as "not found".
     */
    @Test
    void test_GetChild_ThrowsNullPointerException_OnNullLocalName() {
        sut.addChild(mockNode("patient child", "patient"));
        final var exception = assertThrows(NullPointerException.class, () -> sut.getChild(null));
        // the null key rejection happens before any loading, hence it is not the wrapped cache error
        assertNotEquals(CACHE_ACCESS_ERROR_MESSAGE, exception.getMessage());
    }

    /**
     * Boundary value: the empty string is a valid cache key but matches nothing, therefore an
     * empty {@code Optional} is returned without any exception.
     */
    @Test
    void test_GetChild_ReturnsEmptyOptional_OnEmptyLocalName() {
        sut.addChild(mockNode("patient child", "patient"));
        assertFalse(sut.getChild("").isPresent());
    }

    /**
     * The first call triggers the {@code CacheLoader} (children are scanned once); subsequent calls
     * with the same key are served from the cache without re-scanning the children (cache-hit path).
     */
    @Test
    void test_GetChild_LoadsChildrenOnlyOnce_ForRepeatedLookupsOfSameKey() {
        final var cached = mockNode("cached child", "cached");
        sut.addChild(cached);
        final var first = sut.getChild("cached");
        assertTrue(first.isPresent());
        // forget all interactions caused by the initial load ...
        clearInvocations(cached);
        // ... the second lookup must be answered from the cache alone
        final var second = sut.getChild("cached");
        assertTrue(second.isPresent());
        assertSame(first.orElseThrow(), second.orElseThrow());
        verifyNoInteractions(cached);
    }

    /**
     * Per-key caching: two different keys are loaded and cached independently and do not interfere
     * with each other.
     */
    @Test
    void test_GetChild_CachesEachKeyIndependently() {
        final var firstChild = mockNode("first child", "firstKey");
        final var secondChild = mockNode("second child", "secondKey");
        sut.addChild(firstChild);
        sut.addChild(secondChild);
        assertSame(firstChild, sut.getChild("firstKey").orElseThrow());
        assertSame(secondChild, sut.getChild("secondKey").orElseThrow());
        // repeated lookups stay stable
        assertSame(firstChild, sut.getChild("firstKey").orElseThrow());
        assertSame(secondChild, sut.getChild("secondKey").orElseThrow());
        clearInvocations(firstChild, secondChild);
        sut.getChild("firstKey");
        sut.getChild("secondKey");
        verifyNoInteractions(firstChild, secondChild);
    }

    /**
     * A negative result is cached as well: {@code Optional.empty()} is a legitimate cache value, so
     * repeated misses must not re-scan the children.
     */
    @Test
    void test_GetChild_CachesNegativeResults() {
        final var present = mockNode("present child", "present");
        sut.addChild(present);
        assertFalse(sut.getChild("missing").isPresent());
        clearInvocations(present);
        assertFalse(sut.getChild("missing").isPresent());
        verifyNoInteractions(present);
    }

    /**
     * Simulates a failing child provisioning so that the {@code catch (ExecutionException)} block of
     * the focal method is exercised: the checked loading failure is wrapped into a descriptive
     * {@link RuntimeException} carrying the original cause chain.
     */
    @Test
    void test_GetChild_WrapsCheckedLoadingFailureIntoRuntimeException() {
        final var rootCause = new Exception("simulated failure while determining the children");
        replaceChildCache(new CacheLoader<String, Optional<IElementTreeNode>>() {

            @Override
            public Optional<IElementTreeNode> load(final String key) throws Exception {
                throw rootCause;
            }
        });
        final var exception = assertThrows(RuntimeException.class, () -> sut.getChild("boom"));
        assertEquals(CACHE_ACCESS_ERROR_MESSAGE, exception.getMessage());
        final var cause = assertInstanceOf(ExecutionException.class, exception.getCause());
        assertSame(rootCause, cause.getCause());
    }

    /**
     * Boundary conditions around the key: no trimming, no case folding, no prefix/substring
     * matching - the comparison is a raw {@code String.equals}.
     */
    @ParameterizedTest(name = "#{index}: key = \"{0}\"")
    @ValueSource(strings = { " patient", "patient ", "patien", "Patient", "patients", "patient.name" })
    void test_GetChild_PerformsNoNormalizationNorPartialMatching(final String key) {
        sut.addChild(mockNode("patient child", "patient"));
        assertFalse(sut.getChild(key).isPresent(), "Key '" + key + "' must not match the child 'patient'");
    }

    /**
     * Matching relies on {@code equals()}/{@code hashCode()} of the key, not on reference identity:
     * logically equal but distinct {@code String} instances resolve to the same child.
     */
    @Test
    void test_GetChild_MatchesByKeyValueEquality_NotReferenceIdentity() {
        final var patient = mockNode("patient child", "patient");
        sut.addChild(patient);
        final var fromCharArray = new String(new char[] { 'p', 'a', 't', 'i', 'e', 'n', 't' });
        final var fromStringBuilder = new StringBuilder("patient").toString();
        assertNotSame("patient", fromCharArray);
        assertSame(patient, sut.getChild(fromCharArray).orElseThrow());
        assertSame(patient, sut.getChild(fromStringBuilder).orElseThrow());
        assertSame(sut.getChild("patient").orElseThrow(), sut.getChild(fromStringBuilder).orElseThrow());
    }

    /**
     * The filter predicate dereferences the child's localName. A child returning {@code null} makes
     * the loader fail with an unchecked {@link NullPointerException}; Guava surfaces it as an
     * {@link UncheckedExecutionException} - the {@code ExecutionException} catch block is NOT
     * entered, therefore no {@code RuntimeException("Unable to access cache of children by localName")}
     * is produced.
     */
    @Test
    void test_GetChild_PropagatesUncheckedException_OfChildWithNullLocalName() {
        final var broken = mockNode("broken child (null localName)", null);
        final var value = mockNode("value child", "value");
        // must precede the matching child to be evaluated first
        sut.addChild(broken);
        sut.addChild(value);
        final var exception = assertThrows(UncheckedExecutionException.class, () -> sut.getChild("value"));
        assertInstanceOf(NullPointerException.class, exception.getCause());
        assertNotEquals(CACHE_ACCESS_ERROR_MESSAGE, exception.getMessage());
    }

    /**
     * An exception raised while evaluating the stream over the children is surfaced unchanged (only
     * wrapped by Guava's {@link UncheckedExecutionException}); it is never converted into an empty
     * {@code Optional} nor into the method's own {@link RuntimeException}.
     */
    @Test
    void test_GetChild_PropagatesUncheckedException_ThrownByChildLocalNameAccessor() {
        final var broken = mock(IElementTreeNode.class, "broken child");
        lenient().when(broken.getLocalName()).thenThrow(new IllegalStateException("broken child node"));
        sut.addChild(broken);
        sut.addChild(mockNode("name child", "name"));
        final var exception = assertThrows(UncheckedExecutionException.class, () -> sut.getChild("name"));
        final var cause = assertInstanceOf(IllegalStateException.class, exception.getCause());
        assertEquals("broken child node", cause.getMessage());
    }

    /**
     * Failed loads are not negatively cached: a second lookup with the same key re-executes the
     * loader and produces a NEW exception instance, so the failure stays observable to the caller.
     */
    @Test
    void test_GetChild_DoesNotCacheFailedLoads() {
        final var attempts = new AtomicInteger();
        replaceChildCache(new CacheLoader<String, Optional<IElementTreeNode>>() {

            @Override
            public Optional<IElementTreeNode> load(final String key) {
                attempts.incrementAndGet();
                throw new UnsupportedOperationException("children are lazily unavailable");
            }
        });
        final var first = assertThrows(UncheckedExecutionException.class, () -> sut.getChild("lazy"));
        final var second = assertThrows(UncheckedExecutionException.class, () -> sut.getChild("lazy"));
        assertEquals(2, attempts.get(), "The loader must be re-executed because failed loads are not cached");
        assertNotSame(first, second);
        assertInstanceOf(UnsupportedOperationException.class, first.getCause());
        assertInstanceOf(UnsupportedOperationException.class, second.getCause());
    }
}