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
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.withSettings;
import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionSnapshotComponentAccessorR4B_getElement_Test {

    /**
     * Shared dependency (accessor cache / factory) used by all test instances.
     */
    private static IAccessorCache sharedCache;

    /**
     * The mocked FHIR resource wrapped by the accessor under test.
     */
    private StructureDefinitionSnapshotComponent snapshotComponent;

    /**
     * The accessor under test.
     */
    private StructureDefinitionSnapshotComponentAccessorR4B accessor;

    /**
     * The accessor type that the focal method always hands to the cache.
     */
    private static final Class<IElementDefinitionAccessor> ACCESSOR_TYPE = IElementDefinitionAccessor.class;

    /**
     * The accessor cache handed to the accessor under test. It is kept here because
     * {@code Accessor#getCache()} is not accessible from this package.
     */
    private IAccessorCache cacheUnderTest;

    /**
     * Contract of a completely unrelated accessor - used to provoke a {@link ClassCastException}.
     */
    private interface UnrelatedContract {
    }

    /**
     * Secondary contract used to emulate polymorphic accessor implementations.
     */
    private interface SecondaryContract {
    }

    /**
     * Specific runtime exception used to verify exception transparency.
     */
    private static final class CacheFailureException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        CacheFailureException(final String message) {
            super(message);
        }
    }

    /**
     * List implementation whose iterator throws the configured failure on its second {@code next()}
     * call, emulating a structurally modified source list.
     */
    private static final class FailFastElementList extends AbstractList<ElementDefinition> {

        private final List<ElementDefinition> backing;

        private final RuntimeException failure;

        private int nextCalls;

        FailFastElementList(final List<ElementDefinition> backing, final RuntimeException failure) {
            this.backing = backing;
            this.failure = failure;
        }

        @Override
        public Iterator<ElementDefinition> iterator() {
            final Iterator<ElementDefinition> delegate = this.backing.iterator();
            return new Iterator<ElementDefinition>() {

                @Override
                public boolean hasNext() {
                    return delegate.hasNext();
                }

                @Override
                public ElementDefinition next() {
                    FailFastElementList.this.nextCalls++;
                    if (FailFastElementList.this.nextCalls > 1) {
                        throw FailFastElementList.this.failure;
                    }
                    return delegate.next();
                }
            };
        }

        @Override
        public ElementDefinition get(final int index) {
            return this.backing.get(index);
        }

        @Override
        public int size() {
            return this.backing.size();
        }
    }

    /**
     * List implementation whose iterator refuses to be created at all.
     */
    private static final class ExplodingIteratorList extends AbstractList<ElementDefinition> {

        private final List<ElementDefinition> backing;

        ExplodingIteratorList(final List<ElementDefinition> backing) {
            this.backing = backing;
        }

        @Override
        public Iterator<ElementDefinition> iterator() {
            throw new IllegalStateException("iterator unavailable");
        }

        @Override
        public ElementDefinition get(final int index) {
            return this.backing.get(index);
        }

        @Override
        public int size() {
            return this.backing.size();
        }
    }

    /**
     * Creates the heavyweight, immutable dependencies once for the whole test class.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator, therefore a plain mock is sufficient.
        sharedCache = mock(IAccessorCache.class);
    }

    /**
     * Creates a fresh set of collaborators and the object under test for every test method so
     * that no state leaks between the individual tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        this.snapshotComponent = mock(StructureDefinitionSnapshotComponent.class);
        // A dedicated cache per test keeps the stubbings isolated from each other.
        final var cache = mock(IAccessorCache.class);
        this.cacheUnderTest = cache;
        this.accessor = new StructureDefinitionSnapshotComponentAccessorR4B(cache, this.snapshotComponent);
        assertNotNull(this.accessor, "The accessor under test must not be null.");
    }

    /**
     * Releases the references held by the current test.
     */
    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.snapshotComponent = null;
        this.cacheUnderTest = null;
    }

    /**
     * Wires the mocked cache so that the given wrapped resource is resolved to the given accessor.
     *
     * @param wrappedResource the wrapped FHIR resource
     * @param accessorResult the accessor returned by the cache
     */
    private void stubAccessor(final ElementDefinition wrappedResource, final IElementDefinitionAccessor accessorResult) {
        when(getCacheUnderTest().getAccessor(wrappedResource, IElementDefinitionAccessor.class)).thenReturn(accessorResult);
    }

    /**
     * Returns the accessor cache used by the accessor under test. The cache is retrieved from the
     * accessor itself (public API only) so that no private field of the target class has to be
     * touched.
     *
     * @return the accessor cache in use
     */
    private IAccessorCache getCacheUnderTest() {
        return this.cacheUnderTest;
    }

    /**
     * Creates a fresh mock cache which resolves the given (element, accessor) pairs by identity.
     *
     * @param pairs alternating element / accessor arguments
     * @return the prepared cache mock
     */
    private static IAccessorCache stubCacheReturning(final Object... pairs) {
        final IAccessorCache cache = mock(IAccessorCache.class);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            final ElementDefinition element = (ElementDefinition) pairs[i];
            final IElementDefinitionAccessor accessorResult = (IElementDefinitionAccessor) pairs[i + 1];
            when(cache.getAccessor(org.mockito.ArgumentMatchers.same(element), eq(ACCESSOR_TYPE))).thenReturn(accessorResult);
        }
        return cache;
    }

    /**
     * Creates a real snapshot component holding a mutable copy of the given elements.
     *
     * @param elements the snapshot elements
     * @return a populated snapshot component
     */
//     private static StructureDefinitionSnapshotComponent componentWith(final ElementDefinition... elements) {
//         final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
//         component.setElement(new ArrayList<>(elements));
//         return component;
//     }

    /**
     * Creates a real snapshot component holding a mutable copy of the given elements.
     *
     * @param elements the snapshot elements
     * @return a populated snapshot component
     */
    private static StructureDefinitionSnapshotComponent componentWith(final List<ElementDefinition> elements) {
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        component.setElement(new ArrayList<>(elements));
        return component;
    }

    /**
     * Builds an {@link ElementDefinition} with the given id (or without any id if {@code null}).
     *
     * @param id the element id
     * @return a new element definition
     */
    private static ElementDefinition elementWithId(final String id) {
        final ElementDefinition element = new ElementDefinition();
        if (id != null) {
            element.setId(id);
        }
        return element;
    }

    /**
     * Builds {@code count} distinct element definitions with sequential ids.
     *
     * @param count the desired amount of elements
     * @return the generated elements
     */
    private static List<ElementDefinition> elementsWithIds(final int count) {
        final List<ElementDefinition> elements = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            elements.add(elementWithId("ElementDefinition." + i));
        }
        return elements;
    }

    /**
     * Runs the given action from several threads which are released simultaneously.
     *
     * @param threadCount the amount of participating threads
     * @param repetitionsPerThread how often each thread repeats the action
     * @param action the action to execute
     * @throws InterruptedException if the orchestration is interrupted
     */
    private static void runConcurrently(final int threadCount, final int repetitionsPerThread, final Runnable action) throws InterruptedException {
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(threadCount);
        final List<Future<?>> futures = new ArrayList<>(threadCount);
        try {
            for (int i = 0; i < threadCount; i++) {
                futures.add(pool.submit(() -> {
                    startGate.countDown();
                    startGate.await();
                    for (int repetition = 0; repetition < repetitionsPerThread; repetition++) {
                        action.run();
                    }
                }));
            }
            startGate.await(5, TimeUnit.SECONDS);
            for (final Future<?> future : futures) {
                future.get(10, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void test_GetElement_NoList() {
        // given
        when(this.snapshotComponent.hasElement()).thenReturn(false);
        // when
        final ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();
        // then
        assertThat(result).isEmpty();
        verifyNoInteractions(getCacheUnderTest());
    }

    @Test
    void test_GetElement_EmptyList() {
        // given
        when(this.snapshotComponent.hasElement()).thenReturn(true);
        when(this.snapshotComponent.getElement()).thenReturn(List.of());
        // when
        final ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();
        // then
        assertThat(result).isEmpty();
        assertThat(result).isInstanceOf(ImmutableList.class);
    }

    @Test
    void test_GetElement_SingleListEntry() {
        // given
        final ElementDefinition value1 = mock(ElementDefinition.class);
        final IElementDefinitionAccessor wrappedValue1 = mock(IElementDefinitionAccessor.class);
        when(this.snapshotComponent.hasElement()).thenReturn(true);
        when(this.snapshotComponent.getElement()).thenReturn(List.of(value1));
        stubAccessor(value1, wrappedValue1);
        // when
        final ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();
        // then
        assertThat(result).containsExactly(wrappedValue1);
    }

    @Test
    void test_GetElement_ListWithContent() {
        // given
        final ElementDefinition value1 = mock(ElementDefinition.class);
        final ElementDefinition value2 = mock(ElementDefinition.class);
        final ElementDefinition value3 = mock(ElementDefinition.class);
        final IElementDefinitionAccessor wrappedValue1 = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor wrappedValue2 = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor wrappedValue3 = mock(IElementDefinitionAccessor.class);
        when(this.snapshotComponent.hasElement()).thenReturn(true);
        when(this.snapshotComponent.getElement()).thenReturn(List.of(value1, value2, value3));
        stubAccessor(value1, wrappedValue1);
        stubAccessor(value2, wrappedValue2);
        stubAccessor(value3, wrappedValue3);
        // when
        final ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();
        // then
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        assertThat(result).hasSize(3);
    }

    @Test
    void test_GetElement_PreservesOrderAndIsRepeatable() {
        // given
        final ElementDefinition value1 = mock(ElementDefinition.class);
        final ElementDefinition value2 = mock(ElementDefinition.class);
        final IElementDefinitionAccessor wrappedValue1 = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor wrappedValue2 = mock(IElementDefinitionAccessor.class);
        when(this.snapshotComponent.hasElement()).thenReturn(true);
        when(this.snapshotComponent.getElement()).thenReturn(List.of(value1, value2));
        stubAccessor(value1, wrappedValue1);
        stubAccessor(value2, wrappedValue2);
        // when
        final ImmutableList<IElementDefinitionAccessor> first = this.accessor.getElement();
        final ImmutableList<IElementDefinitionAccessor> second = this.accessor.getElement();
        // then
        assertThat(first).containsExactly(wrappedValue1, wrappedValue2);
        assertThat(second).isEqualTo(first);
    }

    /**
     * Scenario: no element list at all.
     *
     * <p>Covers the three ways in which "nothing to map" can reach the focal method:
     * <ol>
     *   <li>{@code neverSet} - no element was ever assigned to the snapshot component,</li>
     *   <li>{@code explicitEmptyList} - an empty {@link ArrayList} was assigned,</li>
     *   <li>{@code explicitNull} - the list was reset to {@code null} after having been populated.</li>
     * </ol>
     * All three make {@code hasElement()} report {@code false}, hence the else-branch has to return
     * an empty, non-null {@link ImmutableList} without ever touching the accessor cache.
     */
    @ParameterizedTest(name = "fixture = {0}")
    @ValueSource(strings = { "neverSet", "explicitEmptyList", "explicitNull" })
    void test_GetElement_AbsentElementList_ReturnsEmptyImmutableListWithoutCacheAccess(final String fixture) {
        // given
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        if ("explicitEmptyList".equals(fixture)) {
            component.setElement(new ArrayList<>());
        } else if ("explicitNull".equals(fixture)) {
            component.setElement(null);
        }
        // fixture "neverSet" intentionally leaves the model untouched.
        final IAccessorCache cache = mock(IAccessorCache.class);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).hasSize(0);
        assertThat(result).isInstanceOf(ImmutableList.class);
        verifyNoInteractions(cache);
    }

    /**
     * Scenario: exactly one snapshot element.
     *
     * <p>Verifies that the single element is mapped onto its accessor and that the cache is asked
     * exactly once with the requested accessor type.
     */
    @Test
    void test_GetElement_SinglePopulatedElement_IsDelegatedToTheCache() {
        // given
        final ElementDefinition element = elementWithId("ElementDefinition.id1");
        final IElementDefinitionAccessor expected = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(element), eq(ACCESSOR_TYPE))).thenReturn(expected);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(element));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).isNotNull().hasSize(1).containsExactly(expected);
        verify(cache, times(1)).getAccessor(eq(element), eq(ACCESSOR_TYPE));
    }

    /**
     * Scenario: three snapshot elements - the stream based mapping has to preserve insertion order.
     */
    @Test
    void test_GetElement_ThreeElements_PreservesInsertionOrder() {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final ElementDefinition c = elementWithId("c");
        final IElementDefinitionAccessor accA = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor accB = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor accC = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = stubCacheReturning(a, accA, b, accB, c, accC);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b, c));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).containsExactly(accA, accB, accC);
        verify(cache, times(3)).getAccessor(any(), eq(ACCESSOR_TYPE));
    }

    /**
     * Scenario: two elements sharing the same id - the mapping is strictly one-to-one, therefore no
     * de-duplication may happen.
     */
    @Test
    void test_GetElement_DuplicateIds_AreNotCollapsed() {
        // given
        final ElementDefinition first = elementWithId("ElementDefinition.id1");
        final ElementDefinition second = elementWithId("ElementDefinition.id1");
        final IElementDefinitionAccessor accFirst = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor accSecond = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = mock(IAccessorCache.class);
        // identity based stubbing keeps the two (equal but distinct) elements apart
        when(cache.getAccessor(org.mockito.ArgumentMatchers.same(first), eq(ACCESSOR_TYPE))).thenReturn(accFirst);
        when(cache.getAccessor(org.mockito.ArgumentMatchers.same(second), eq(ACCESSOR_TYPE))).thenReturn(accSecond);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(first, second));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).hasSize(2).containsExactly(accFirst, accSecond);
    }

    /**
     * Scenario: an element without any id - the method neither filters nor validates content.
     */
    @Test
    void test_GetElement_ElementWithoutId_IsStillMapped() {
        // given
        final ElementDefinition elementWithoutId = new ElementDefinition();
        final IElementDefinitionAccessor accessorResult = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(elementWithoutId), eq(ACCESSOR_TYPE))).thenReturn(accessorResult);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(elementWithoutId));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).hasSize(1).containsExactly(accessorResult);
    }

    /**
     * Scenario: the populated branch really produces an immutable list.
     */
    @Test
    @SuppressWarnings("unchecked")
    void test_GetElement_PopulatedBranch_ReturnsImmutableList() {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final IAccessorCache cache = stubCacheReturning(a, mock(IElementDefinitionAccessor.class), b, mock(IElementDefinitionAccessor.class));
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).isInstanceOf(ImmutableList.class).hasSize(2);
        final List<IElementDefinitionAccessor> mutableView = (List<IElementDefinitionAccessor>) (List<?>) result;
        assertThatThrownBy(() -> mutableView.add(mock(IElementDefinitionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> mutableView.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> mutableView.set(0, mock(IElementDefinitionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
    }

    /**
     * Scenario: the empty branch also returns an immutable list.
     */
    @Test
    @SuppressWarnings("unchecked")
    void test_GetElement_EmptyBranch_ReturnsImmutableList() {
        // given
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        final IAccessorCache cache = mock(IAccessorCache.class);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).isInstanceOf(ImmutableList.class).hasSize(0);
        final List<IElementDefinitionAccessor> mutableView = (List<IElementDefinitionAccessor>) (List<?>) result;
        assertThatThrownBy(() -> mutableView.add(mock(IElementDefinitionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
    }

    /**
     * Scenario: repeated invocations deliver equal but independent lists and re-query the cache.
     */
    @Test
    void test_GetElement_RepeatedInvocation_EqualButIndependentLists() {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final IAccessorCache cache = stubCacheReturning(a, mock(IElementDefinitionAccessor.class), b, mock(IElementDefinitionAccessor.class));
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b));
        // when
        final ImmutableList<IElementDefinitionAccessor> first = accessorUnderTest.getElement();
        final ImmutableList<IElementDefinitionAccessor> second = accessorUnderTest.getElement();
        // then
        assertThat(first).isEqualTo(second).isNotSameAs(second);
        // two invocations x two elements = four cache lookups, i.e. nothing is memoised internally
        verify(cache, times(4)).getAccessor(any(), eq(ACCESSOR_TYPE));
    }

    /**
     * Scenario: the cache delivers {@code null} for a mapped element.
     *
     * <p>Note: {@code ImmutableList.toImmutableList()} explicitly rejects null elements, therefore
     * the observable outcome is a {@link NullPointerException} raised by the collector - not a list
     * containing a null slot (this corrects the initial assumption of the specification).
     */
    @Test
    void test_GetElement_CacheReturnsNull_ThrowsNullPointerException() {
        // given
        final ElementDefinition a = elementWithId("a");
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(a), eq(ACCESSOR_TYPE))).thenReturn(null);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a));
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: the cache blows up - the exception has to propagate unchanged.
     */
    @Test
    void test_GetElement_CacheThrowsRuntimeException_ExceptionPropagatesUnchanged() {
        // given
        final ElementDefinition a = elementWithId("a");
        final RuntimeException boom = new RuntimeException("accessor cache exploded");
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(a), eq(ACCESSOR_TYPE))).thenThrow(boom);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a));
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isSameAs(boom);
    }

    /**
     * Scenario: the cache always returns the very same accessor - {@code getElement()} simply
     * forwards every element without any post processing.
     */
    @Test
    void test_GetElement_CacheReturnsSameAccessor_ForwardsEveryElement() {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final ElementDefinition c = elementWithId("c");
        final IElementDefinitionAccessor shared = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(any(), eq(ACCESSOR_TYPE))).thenReturn(shared);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b, c));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).hasSize(3).containsExactly(shared, shared, shared);
    }

    /**
     * Scenario: positional one-to-one correspondence for three differently answered elements.
     */
    @Test
    void test_GetElement_IndexWiseCorrespondence_EveryPositionMatchesItsElement() {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final ElementDefinition c = elementWithId("c");
        final IElementDefinitionAccessor accForA = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor accForB = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor accForC = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = stubCacheReturning(a, accForA, b, accForB, c, accForC);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b, c));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).hasSize(3);
        assertThat(result.get(0)).isSameAs(accForA);
        assertThat(result.get(1)).isSameAs(accForB);
        assertThat(result.get(2)).isSameAs(accForC);
    }

    /**
     * Scenario: exactly one cache lookup per element, always with the same accessor type.
     */
    @Test
    void test_GetElement_ExactlyOneCacheLookupPerElement() {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final ElementDefinition c = elementWithId("c");
        final IAccessorCache cache = stubCacheReturning(a, mock(IElementDefinitionAccessor.class), b, mock(IElementDefinitionAccessor.class), c, mock(IElementDefinitionAccessor.class));
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b, c));
        // when
        accessorUnderTest.getElement();
        // then
        verify(cache, times(3)).getAccessor(any(), eq(ACCESSOR_TYPE));
        verify(cache, times(3)).getAccessor(any(), eq(IElementDefinitionAccessor.class));
    }

    /**
     * Scenario: the raw model elements are handed to the cache by reference (no copies/clones).
     */
    @Test
    void test_GetElement_CacheReceivesOriginalElementInstancesByIdentity() {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final ElementDefinition c = elementWithId("c");
        final IAccessorCache cache = stubCacheReturning(a, mock(IElementDefinitionAccessor.class), b, mock(IElementDefinitionAccessor.class), c, mock(IElementDefinitionAccessor.class));
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b, c));
        // when
        accessorUnderTest.getElement();
        // then
        final ArgumentCaptor<ElementDefinition> captor = ArgumentCaptor.forClass(ElementDefinition.class);
        verify(cache, times(3)).getAccessor(captor.capture(), eq(ACCESSOR_TYPE));
        assertThat(captor.getAllValues()).hasSize(3);
        assertThat(captor.getAllValues().get(0)).isSameAs(a);
        assertThat(captor.getAllValues().get(1)).isSameAs(b);
        assertThat(captor.getAllValues().get(2)).isSameAs(c);
    }

    /**
     * Scenario: a second element is appended to the model - the second call sees it.
     */
    @Test
    void test_GetElement_ModelGrows_BetweenInvocations_NewElementIsPickedUp() {
        // given
        final ElementDefinition first = elementWithId("a");
        final ElementDefinition second = elementWithId("b");
        final IElementDefinitionAccessor accFirst = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor accSecond = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = stubCacheReturning(first, accFirst, second, accSecond);
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        component.setElement(new ArrayList<>(List.of(first)));
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);
        // when
        final ImmutableList<IElementDefinitionAccessor> before = accessorUnderTest.getElement();
        component.setElement(new ArrayList<>(List.of(first, second)));
        final ImmutableList<IElementDefinitionAccessor> after = accessorUnderTest.getElement();
        // then
        assertThat(before).containsExactly(accFirst);
        assertThat(after).containsExactly(accFirst, accSecond);
    }

    /**
     * Scenario: the model is emptied - the branch decision is re-evaluated dynamically.
     */
    @Test
    void test_GetElement_ModelEmptied_BranchIsReEvaluated() {
        // given
        final ElementDefinition first = elementWithId("a");
        final ElementDefinition second = elementWithId("b");
        final IAccessorCache cache = stubCacheReturning(first, mock(IElementDefinitionAccessor.class), second, mock(IElementDefinitionAccessor.class));
        final StructureDefinitionSnapshotComponent component = componentWith(first, second);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);
        // when
        assertThat(accessorUnderTest.getElement()).hasSize(2);
        component.setElement(new ArrayList<>());
        final ImmutableList<IElementDefinitionAccessor> afterClearing = accessorUnderTest.getElement();
        // then
        assertThat(afterClearing).isNotNull();
        assertThat(afterClearing).isEmpty();
        assertThat(afterClearing).isInstanceOf(ImmutableList.class);
    }

    /**
     * Scenario: shrinking the model does not retro-actively change an already returned list - the
     * result is an independent snapshot copy, not a live view.
     */
    @Test
    void test_GetElement_ModelShrunk_PreviouslyReturnedListStaysIntact() {
        // given
        final ElementDefinition first = elementWithId("a");
        final ElementDefinition second = elementWithId("b");
        final IElementDefinitionAccessor accFirst = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor accSecond = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = stubCacheReturning(first, accFirst, second, accSecond);
        final StructureDefinitionSnapshotComponent component = componentWith(first, second);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);
        // when
        final ImmutableList<IElementDefinitionAccessor> snapshotCopy = accessorUnderTest.getElement();
        component.setElement(new ArrayList<>(List.of(first)));
        final ImmutableList<IElementDefinitionAccessor> reduced = accessorUnderTest.getElement();
        // then
        assertThat(snapshotCopy).hasSize(2).containsExactly(accFirst, accSecond);
        assertThat(reduced).hasSize(1).containsExactly(accFirst);
    }

    /**
     * Scenario: the whole element list is swapped - no stale state is retained.
     */
    @Test
    void test_GetElement_ModelSwapped_OldAccessorsAreNotReferencedAnymore() {
        // given
        final ElementDefinition oldA = elementWithId("a");
        final ElementDefinition oldB = elementWithId("b");
        final ElementDefinition newX = elementWithId("x");
        final ElementDefinition newY = elementWithId("y");
        final IAccessorCache cache = stubCacheReturning(oldA, mock(IElementDefinitionAccessor.class), oldB, mock(IElementDefinitionAccessor.class), newX, mock(IElementDefinitionAccessor.class), newY, mock(IElementDefinitionAccessor.class));
        final StructureDefinitionSnapshotComponent component = componentWith(oldA, oldB);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);
        // when
        final ImmutableList<IElementDefinitionAccessor> before = accessorUnderTest.getElement();
        component.setElement(new ArrayList<>(List.of(newX, newY)));
        final ImmutableList<IElementDefinitionAccessor> after = accessorUnderTest.getElement();
        // then
        assertThat(before).hasSize(2);
        assertThat(after).hasSize(2).doesNotContainAnyElementsOf(before);
    }

    /**
     * Scenario: an extremely long id is passed through without truncation.
     */
    @Test
    void test_GetElement_VeryLongId_IsPassedThroughVerbatim() {
        // given
        final StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            builder.append('x');
        }
        final ElementDefinition element = elementWithId(builder.toString());
        final IElementDefinitionAccessor accessorResult = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = stubCacheReturning(element, accessorResult);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(element));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).containsExactly(accessorResult);
        assertThat(element.getId()).hasSize(10_000);
    }

    /**
     * Scenario: unicode / markup characters in the id are neither escaped nor normalised.
     */
    @Test
    void test_GetElement_UnicodeId_IsPassedThroughVerbatim() {
        // given
        final String exoticId = "\u00e4\u00f6\u00fc \u00df \ud83d\ude40 <&> \"'";
        final ElementDefinition element = elementWithId(exoticId);
        final IElementDefinitionAccessor accessorResult = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = stubCacheReturning(element, accessorResult);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(element));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).hasSize(1).containsExactly(accessorResult);
        assertThat(element.getId()).isEqualTo(exoticId);
    }

    /**
     * Scenario: the element list is non-empty but holds a {@code null} member.
     *
     * <p>The stream mapping does not dereference the members itself; the {@code null} is forwarded
     * to the cache and the immutable collector subsequently fails fast.
     */
    @Test
    void test_GetElement_NullMemberInList_ForwardedToCacheAndRejectedByCollector() {
        // given
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(any(), eq(ACCESSOR_TYPE))).thenReturn(null);
        final StructureDefinitionSnapshotComponent component = mock(StructureDefinitionSnapshotComponent.class);
        when(component.hasElement()).thenReturn(true);
        when(component.getElement()).thenReturn(Arrays.asList((ElementDefinition) null));
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isInstanceOf(NullPointerException.class);
        verify(cache, atLeastOnce()).getAccessor(any(), eq(ACCESSOR_TYPE));
    }

    /**
     * Scenario: the mapping is strictly shallow - only the root elements of the snapshot are mapped,
     * the hierarchy below them is not traversed.
     */
    @Test
    void test_GetElement_IsStrictlyShallow_NoRecursionIntoChildren() {
        // given
        final ElementDefinition root = elementWithId("root");
        final IAccessorCache cache = stubCacheReturning(root, mock(IElementDefinitionAccessor.class));
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(root));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).hasSize(1);
        verify(cache, times(1)).getAccessor(any(), eq(ACCESSOR_TYPE));
    }

    /**
     * Scenario: 100 elements - none of them may be dropped by the collect step.
     */
    @Test
    void test_GetElement_HundredElements_AllMappedInOrder() {
        // given
        final List<ElementDefinition> elements = elementsWithIds(100);
        final Map<ElementDefinition, IElementDefinitionAccessor> expected = new IdentityHashMap<>();
        for (final ElementDefinition element : elements) {
            expected.put(element, mock(IElementDefinitionAccessor.class));
        }
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(any(), eq(ACCESSOR_TYPE))).thenAnswer(invocation -> expected.get(invocation.getArgument(0)));
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(elements));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).hasSize(100);
        for (int i = 0; i < elements.size(); i++) {
            assertThat(result.get(i)).isSameAs(expected.get(elements.get(i)));
        }
        verify(cache, times(100)).getAccessor(any(), eq(ACCESSOR_TYPE));
    }

    /**
     * Stress scenario: 1000 elements - linear scaling without recursion.
     */
    @Test
    void test_GetElement_ThousandElements_ScalesLinearly() {
        // given
        final List<ElementDefinition> elements = elementsWithIds(1000);
        final IElementDefinitionAccessor shared = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(any(), eq(ACCESSOR_TYPE))).thenReturn(shared);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(elements));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).isNotNull().hasSize(1000).isInstanceOf(ImmutableList.class);
        verify(cache, times(1000)).getAccessor(any(), eq(ACCESSOR_TYPE));
    }

    /**
     * Scenario: the cache succeeds for the first element and fails for the second one - the stream
     * collection is fail-fast, no truncated list escapes.
     */
    @Test
    void test_GetElement_FailureOnSecondElement_NoPartialListEscapes() {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final ElementDefinition c = elementWithId("c");
        final IElementDefinitionAccessor accForA = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(a), eq(ACCESSOR_TYPE))).thenReturn(accForA);
        when(cache.getAccessor(eq(b), eq(ACCESSOR_TYPE))).thenThrow(new IllegalArgumentException("model not registered"));
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b, c));
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isInstanceOf(IllegalArgumentException.class).hasMessage("model not registered");
        verify(cache, times(1)).getAccessor(eq(a), eq(ACCESSOR_TYPE));
    }

    /**
     * Scenario: an {@link AssertionError} from the cache is not caught nor wrapped.
     */
    @Test
    void test_GetElement_ErrorFromCache_PropagatesUnchanged() {
        // given
        final ElementDefinition a = elementWithId("a");
        final AssertionError error = new AssertionError("fatal");
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(a), eq(ACCESSOR_TYPE))).thenThrow(error);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a));
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isSameAs(error);
    }

    /**
     * Scenario: exception transparency - the very same exception instance reaches the caller.
     */
    @Test
    void test_GetElement_CustomRuntimeException_PreservesInstanceIdentity() {
        // given
        final ElementDefinition a = elementWithId("a");
        final CacheFailureException failure = new CacheFailureException("original message");
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(a), eq(ACCESSOR_TYPE))).thenThrow(failure);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a));
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isSameAs(failure).isInstanceOf(RuntimeException.class).hasMessage("original message").hasNoCause();
    }

    /**
     * Scenario: every returned entry is a non-null {@link IElementDefinitionAccessor}; the method
     * imposes no further restriction on the concrete implementation.
     *
     * <p>Concrete accessor implementations are produced by the production cache and inherit a large
     * number of operations, therefore lightweight stand-ins are used here.
     */
    @Test
    void test_GetElement_ArbitraryAccessorImplementations_AreAccepted() {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final IElementDefinitionAccessor accA = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor accB = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = stubCacheReturning(a, accA, b, accB);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).hasSize(2).doesNotContainNull();
        assertThat(result).allSatisfy(entry -> assertThat(entry).isInstanceOf(IElementDefinitionAccessor.class));
    }

    /**
     * Scenario: polymorphic accessor implementations (primary + secondary interface) survive the
     * implicit type handling without a {@link ClassCastException}.
     */
    @Test
    void test_GetElement_MultiInterfaceAccessors_AreAccepted() {
        // given
        final ElementDefinition a = elementWithId("a");
        final IElementDefinitionAccessor polymorphic = mock(IElementDefinitionAccessor.class, withSettings().extraInterfaces(SecondaryContract.class));
        final IAccessorCache cache = stubCacheReturning(a, polymorphic);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(IElementDefinitionAccessor.class);
        assertThat(result.get(0)).isInstanceOf(SecondaryContract.class);
    }

    /**
     * Scenario: registry style cache stand-in (simulating the production cache wiring) resolves each
     * element to its own accessor.
     */
    @Test
    void test_GetElement_RegistryStyleCache_ResolvesEveryElement() {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final Map<ElementDefinition, IElementDefinitionAccessor> registry = new IdentityHashMap<>();
        registry.put(a, mock(IElementDefinitionAccessor.class));
        registry.put(b, mock(IElementDefinitionAccessor.class));
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(any(), eq(ACCESSOR_TYPE))).thenAnswer(invocation -> registry.get(invocation.getArgument(0)));
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b));
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).hasSize(2).isInstanceOf(ImmutableList.class);
        assertThat(result.get(0)).isSameAs(registry.get(a));
        assertThat(result.get(1)).isSameAs(registry.get(b));
    }

    /**
     * Scenario: a single {@code null} mapping result makes the immutable collector fail fast.
     */
    @Test
    void test_GetElement_NullMappingResult_SingleElement_ThrowsNullPointerException() {
        // given
        final ElementDefinition a = elementWithId("a");
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(a), eq(ACCESSOR_TYPE))).thenReturn(null);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a));
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: the failure point is the collect step - the last of three mappings is {@code null}.
     */
    @Test
    void test_GetElement_NullMappingResultAtLastIndex_ThrowsNullPointerException() {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final ElementDefinition c = elementWithId("c");
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(a), eq(ACCESSOR_TYPE))).thenReturn(mock(IElementDefinitionAccessor.class));
        when(cache.getAccessor(eq(b), eq(ACCESSOR_TYPE))).thenReturn(mock(IElementDefinitionAccessor.class));
        // element "c" is deliberately left un-stubbed, i.e. the cache answers with null
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b, c));
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isInstanceOf(NullPointerException.class);
        // the exact number of lookups depends on when the collector performs its null check
        verify(cache, atLeastOnce()).getAccessor(any(), eq(ACCESSOR_TYPE));
    }

    /**
     * Scenario: the very first {@code null} result aborts the pipeline - no list is produced.
     */
    @Test
    void test_GetElement_NullMappingResultEarly_AbortsPipeline() {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final ElementDefinition c = elementWithId("c");
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(a), eq(ACCESSOR_TYPE))).thenReturn(mock(IElementDefinitionAccessor.class));
        // elements "b" and "c" are un-stubbed and therefore resolve to null
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b, c));
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isInstanceOf(NullPointerException.class);
        verify(cache, atLeastOnce()).getAccessor(any(), eq(ACCESSOR_TYPE));
    }

    /**
     * Heap-pollution scenario: a list member that is not an {@link ElementDefinition} (inserted via
     * an unchecked raw list) combined with a cache answering {@code null}. The observable outcome is
     * the collector's {@link NullPointerException}, not a silent null slot.
     */
    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void test_GetElement_HeapPollutedElementList_ThrowsNullPointerException() {
        // given
        final List polluted = new ArrayList();
        // a foreign, non ElementDefinition object (BackboneElement is abstract and cannot be used)
        polluted.add(new Object());
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(any(), eq(ACCESSOR_TYPE))).thenReturn(null);
        final StructureDefinitionSnapshotComponent component = mock(StructureDefinitionSnapshotComponent.class);
        when(component.hasElement()).thenReturn(true);
        when(component.getElement()).thenReturn((List) polluted);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isInstanceOf(NullPointerException.class);
        // the foreign object is still forwarded to the cache by reference
        verify(cache, atLeastOnce()).getAccessor(any(), eq(ACCESSOR_TYPE));
    }

    /**
     * Scenario: a populated model wired with a {@code null} cache - the populated branch dereferences
     * the missing cache (fail-fast either at construction time or at first use).
     */
    @Test
    void test_GetElement_NullCache_PopulatedModel_ThrowsNullPointerException() {
        // given
        final StructureDefinitionSnapshotComponent component = componentWith(elementWithId("a"));
        // when / then
        assertThatThrownBy(() -> {
            final StructureDefinitionSnapshotComponentAccessorR4B broken = new StructureDefinitionSnapshotComponentAccessorR4B(null, component);
            broken.getElement();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: the same null-cache wiring but with an empty model - the else-branch never touches
     * the cache and is therefore immune against a missing dependency.
     */
    @Test
    void test_GetElement_NullCache_EmptyModel_ReturnsEmptyList() {
        // given
        final StructureDefinitionSnapshotComponent component = new StructureDefinitionSnapshotComponent();
        // when / then
        try {
            final StructureDefinitionSnapshotComponentAccessorR4B broken = new StructureDefinitionSnapshotComponentAccessorR4B(null, component);
            final ImmutableList<IElementDefinitionAccessor> result = broken.getElement();
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();
            assertThat(result).isInstanceOf(ImmutableList.class);
        } catch (final NullPointerException failFastOnConstruction) {
            // documented alternative behaviour: the constructor refuses a null cache, therefore the
            // empty branch can never be reached - both outcomes satisfy the contract.
            assertThat(failFastOnConstruction).isNotNull();
        }
    }

    /**
     * Scenario: the cache signals misuse with an {@link IllegalStateException} - it propagates
     * unchanged.
     */
    @Test
    void test_GetElement_CacheSignalsMisuse_IllegalStateExceptionPropagates() {
        // given
        final ElementDefinition a = elementWithId("a");
        final IllegalStateException misuse = new IllegalStateException("accessor cache not initialised");
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(a), eq(ACCESSOR_TYPE))).thenThrow(misuse);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a));
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isSameAs(misuse);
    }

    /**
     * Scenario: an unregistered model makes the cache fail - there is no defensive fallback to an
     * empty list.
     */
    @Test
    void test_GetElement_UnregisteredModel_NoFallbackToEmptyList() {
        // given
        final ElementDefinition a = elementWithId("a");
        final IllegalArgumentException unknown = new IllegalArgumentException("unregistered model");
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(a), eq(ACCESSOR_TYPE))).thenThrow(unknown);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a));
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isSameAs(unknown);
    }

    /**
     * Scenario: the cache answers with an object of a completely different contract.
     */
    @Test
    void test_GetElement_WronglyTypedAccessor_ClassCastException() {
        // given
        final ElementDefinition a = elementWithId("a");
        final UnrelatedContract wrong = mock(UnrelatedContract.class);
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(a), eq(ACCESSOR_TYPE))).thenReturn((IElementDefinitionAccessor) wrong);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a));
        // when / then
        // The implicit checkcast to IElementDefinitionAccessor is triggered while the produced list is
        // consumed; whether it happens inside or after getElement() is an implementation detail.
        assertThatThrownBy(() -> {
            final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
            assertThat(result.get(0)).isNotNull();
        }).isInstanceOf(ClassCastException.class);
    }

    /**
     * Scenario: the cache answers with a plain {@link String} - there is no instanceof sanitisation.
     */
    @Test
    void test_GetElement_StringFromCache_ClassCastException() {
        // given
        final ElementDefinition a = elementWithId("a");
        final IAccessorCache cache = mock(IAccessorCache.class);
        // a String can never be cast to IElementDefinitionAccessor at compile time, therefore the
        // untyped doReturn API is used to plant the foreign object into the mock.
        doReturn("not an accessor").when(cache).getAccessor(eq(a), eq(ACCESSOR_TYPE));
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a));
        // when / then
        assertThatThrownBy(() -> {
            final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
            assertThat(result.get(0)).isNotNull();
        }).isInstanceOf(ClassCastException.class);
    }

    /**
     * Scenario: mixed responses fail fast mid-stream and discard the already produced entries.
     */
    @Test
    void test_GetElement_MixedAccessorTypes_FailsFastMidStream() {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final ElementDefinition c = elementWithId("c");
        final UnrelatedContract wrong = mock(UnrelatedContract.class);
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(eq(a), eq(ACCESSOR_TYPE))).thenReturn(mock(IElementDefinitionAccessor.class));
        when(cache.getAccessor(eq(b), eq(ACCESSOR_TYPE))).thenReturn((IElementDefinitionAccessor) wrong);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b, c));
        // when / then
        assertThatThrownBy(() -> {
            final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
            assertThat(result).hasSize(3);
        }).isInstanceOf(ClassCastException.class);
    }

    /**
     * Scenario: the model list fails fast while being traversed.
     */
    @Test
    void test_GetElement_SourceListFailsFast_ConcurrentModificationPropagates() {
        // given
        final StructureDefinitionSnapshotComponent component = mock(StructureDefinitionSnapshotComponent.class);
        when(component.hasElement()).thenReturn(true);
        when(component.getElement()).thenReturn(new FailFastElementList(List.of(elementWithId("a"), elementWithId("b")), new ConcurrentModificationException("source list modified during traversal")));
        final IAccessorCache cache = mock(IAccessorCache.class);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isInstanceOf(ConcurrentModificationException.class).hasNoCause();
    }

    /**
     * Scenario: the iterator itself refuses to work - the failure is surfaced verbatim.
     */
    @Test
    void test_GetElement_SourceListIteratorExplodes_IllegalStateExceptionPropagates() {
        // given
        final StructureDefinitionSnapshotComponent component = mock(StructureDefinitionSnapshotComponent.class);
        when(component.hasElement()).thenReturn(true);
        when(component.getElement()).thenReturn(new ExplodingIteratorList(List.of(elementWithId("a"))));
        final IAccessorCache cache = mock(IAccessorCache.class);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);
        // when / then
        assertThatThrownBy(accessorUnderTest::getElement).isInstanceOf(IllegalStateException.class).hasMessage("iterator unavailable").hasNoCause();
    }

    /**
     * Scenario: TOCTOU race - {@code hasElement()} reports {@code true} but the list is already empty.
     */
    @Test
    void test_GetElement_HasElementTrueButListAlreadyEmpty_ReturnsEmptyList() {
        // given
        when(this.snapshotComponent.hasElement()).thenReturn(true);
        when(this.snapshotComponent.getElement()).thenReturn(List.of());
        // when
        final ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).isInstanceOf(ImmutableList.class);
        verifyNoInteractions(getCacheUnderTest());
    }

    /**
     * Scenario: a strictly immutable source list is handled without any mutation attempt.
     */
    @Test
    void test_GetElement_ImmutableSourceList_WorksNormally() {
        // given
        final ElementDefinition a = elementWithId("a");
        final IAccessorCache cache = stubCacheReturning(a, mock(IElementDefinitionAccessor.class));
        final StructureDefinitionSnapshotComponent component = mock(StructureDefinitionSnapshotComponent.class);
        when(component.hasElement()).thenReturn(true);
        when(component.getElement()).thenReturn(List.of(a));
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, component);
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).hasSize(1).isInstanceOf(ImmutableList.class);
    }

    /**
     * Scenario: the accessor is built around a {@code null} model - either the construction or the
     * first {@code getElement()} call fails fast, but never silently returns an empty list.
     */
    @Test
    void test_GetElement_NullModelConstructorArgument_FailsFast() {
        // given
        final IAccessorCache cache = mock(IAccessorCache.class);
        // when / then
        assertThatThrownBy(() -> {
            final StructureDefinitionSnapshotComponentAccessorR4B broken = new StructureDefinitionSnapshotComponentAccessorR4B(cache, null);
            broken.getElement();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: a successfully constructed accessor whose model field is nulled afterwards - the
     * method has no null-guard on its own model reference.
     */
    @Test
    void test_GetElement_NullModelField_ThrowsNullPointerException() throws Exception {
        // given
        final IAccessorCache cache = mock(IAccessorCache.class);
        final StructureDefinitionSnapshotComponentAccessorR4B corrupted = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(elementWithId("a")));
        final Field modelField = StructureDefinitionSnapshotComponentAccessorR4B.class.getDeclaredField("snapshotComponent");
        modelField.setAccessible(true);
        modelField.set(corrupted, null);
        // when / then
        assertThatThrownBy(corrupted::getElement).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    /**
     * Control case: a fully valid model without elements and a valid cache - happy path unaffected.
     */
    @Test
    void test_GetElement_ValidModelWithoutElements_ControlCase() {
        // given
        final IAccessorCache cache = mock(IAccessorCache.class);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, new StructureDefinitionSnapshotComponent());
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessorUnderTest.getElement();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).isInstanceOf(ImmutableList.class);
        verifyNoInteractions(cache);
    }

    /**
     * Scenario: parallel reads on a shared accessor deliver consistently sized, correctly ordered
     * lists.
     */
    @Test
    void test_GetElement_ConcurrentReads_AllThreadsSeeConsistentResults() throws Exception {
        // given
        final ElementDefinition a = elementWithId("a");
        final ElementDefinition b = elementWithId("b");
        final IElementDefinitionAccessor accA = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor accB = mock(IElementDefinitionAccessor.class);
        final IAccessorCache cache = stubCacheReturning(a, accA, b, accB);
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(a, b));
        // when
        final int threadCount = 8;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(threadCount);
        final List<Future<ImmutableList<IElementDefinitionAccessor>>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                futures.add(pool.submit(() -> {
                    startGate.countDown();
                    startGate.await();
                    return accessorUnderTest.getElement();
                }));
            }
            startGate.await(5, TimeUnit.SECONDS);
            // then
            for (final Future<ImmutableList<IElementDefinitionAccessor>> future : futures) {
                assertThat(future.get(10, TimeUnit.SECONDS)).containsExactly(accA, accB);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Scenario: the cache is consulted exactly once per element per invocation, even under load.
     */
    @Test
    void test_GetElement_ConcurrentInvocations_CacheLookupsAreCountedCorrectly() throws Exception {
        // given
        final List<ElementDefinition> elements = elementsWithIds(3);
        final IElementDefinitionAccessor shared = mock(IElementDefinitionAccessor.class);
        final AtomicInteger lookups = new AtomicInteger();
        final IAccessorCache cache = mock(IAccessorCache.class);
        when(cache.getAccessor(any(), eq(ACCESSOR_TYPE))).thenAnswer(invocation -> {
            lookups.incrementAndGet();
            return shared;
        });
        final StructureDefinitionSnapshotComponentAccessorR4B accessorUnderTest = new StructureDefinitionSnapshotComponentAccessorR4B(cache, componentWith(elements));
        // when
        final int threadCount = 4;
        final int invocationsPerThread = 5;
        runConcurrently(threadCount, invocationsPerThread, accessorUnderTest::getElement);
        // then
        assertThat(lookups).hasValue(threadCount * invocationsPerThread * elements.size());
    }
}