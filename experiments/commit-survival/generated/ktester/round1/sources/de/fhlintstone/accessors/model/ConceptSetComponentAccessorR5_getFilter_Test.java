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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConceptSetComponentAccessorR5_getFilter_Test {

    /**
     * Shared (static) fixtures available for all tests of this class.
     */
    private static Class<IConceptSetFilterComponentAccessor> filterAccessorClass;

    /**
     * Mocked wrapped HAPI object.
     */
    @Mock
    private ConceptSetComponent wrapped;

    /**
     * Mocked accessor cache / factory.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mocked filter components returned by the wrapped object.
     */
    private ConceptSetFilterComponent filter1;

    private ConceptSetFilterComponent filter2;

    private ConceptSetFilterComponent filter3;

    /**
     * Mocked accessors returned by the cache.
     */
    private IConceptSetFilterComponentAccessor wrappedFilter1;

    private IConceptSetFilterComponentAccessor wrappedFilter2;

    private IConceptSetFilterComponentAccessor wrappedFilter3;

    /**
     * Object under test.
     */
    private ConceptSetComponentAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor type used for the mapping inside getFilter()
        filterAccessorClass = IConceptSetFilterComponentAccessor.class;
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: wrapped HAPI component and its filter children
        filter1 = mock(ConceptSetFilterComponent.class);
        filter2 = mock(ConceptSetFilterComponent.class);
        filter3 = mock(ConceptSetFilterComponent.class);
        // given: the accessors handed out by the cache
        wrappedFilter1 = mock(IConceptSetFilterComponentAccessor.class);
        wrappedFilter2 = mock(IConceptSetFilterComponentAccessor.class);
        wrappedFilter3 = mock(IConceptSetFilterComponentAccessor.class);
        // given: the object under test
        accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release all references so that no mock leaks into another test
        accessor = null;
        cache = null;
        wrapped = null;
        filter1 = null;
        filter2 = null;
        filter3 = null;
        wrappedFilter1 = null;
        wrappedFilter2 = null;
        wrappedFilter3 = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to release besides the shared class reference
        filterAccessorClass = null;
    }

    /**
     * Stubs the cache so that the given raw filter element resolves to the given accessor.
     */
    private void givenCacheResolves(final ConceptSetFilterComponent filter, final IConceptSetFilterComponentAccessor mapped) {
        when(cache.getAccessor(eq(filter), eq(filterAccessorClass))).thenReturn(mapped);
    }

    /**
     * Forces the private {@code component} reference of the object under test to {@literal null}
     * (the field is private and the focal method is public, reflection is used on purpose).
     */
    private static void unsetWrappedComponent(final ConceptSetComponentAccessorR5 target) throws ReflectiveOperationException {
        Field field = ConceptSetComponentAccessorR5.class.getDeclaredField("component");
        field.setAccessible(true);
        field.set(target, null);
    }

    /**
     * Builds an accessor whose {@code getCache()} resolves to {@literal null}. The public
     * constructor is preferred; should the implementation reject a {@literal null} cache the
     * internal reference is cleared reflectively instead.
     */
    private ConceptSetComponentAccessorR5 createAccessorWithoutCache(final ConceptSetComponent component) {
        try {
            return new ConceptSetComponentAccessorR5(null, component);
        } catch (RuntimeException | Error constructorRejectsNullCache) {
            ConceptSetComponentAccessorR5 instance = new ConceptSetComponentAccessorR5(cache, component);
            clearCacheReferences(instance);
            return instance;
        }
    }

    /**
     * Clears every instance field of type {@link IAccessorCache} found in the class hierarchy.
     */
    private static void clearCacheReferences(final Object target) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && IAccessorCache.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        field.set(target, null);
                    } catch (ReflectiveOperationException e) {
                        throw new IllegalStateException("Could not detach the accessor cache", e);
                    }
                }
            }
        }
    }

    static Stream<Arguments> unsupportedMutations() {
        final IConceptSetFilterComponentAccessor element = mock(IConceptSetFilterComponentAccessor.class);
        return Stream.of(Arguments.of("add", (Consumer<ImmutableList<IConceptSetFilterComponentAccessor>>) list -> list.add(element)), Arguments.of("set", (Consumer<ImmutableList<IConceptSetFilterComponentAccessor>>) list -> list.set(0, element)), Arguments.of("remove", (Consumer<ImmutableList<IConceptSetFilterComponentAccessor>>) list -> list.remove(element)));
    }

    /**
     * Small convenience guard making the "exactly once" verifications explicit.
     */
    private void verifyNoMoreInteractionsAllowed() {
        verifyNoMoreInteractionsAllowedInternal();
    }

    private void verifyNoMoreInteractionsAllowedInternal() {
        // no further cache interaction is expected beyond the verified lookups
        verify(cache, times(1)).getAccessor(any(), eq(filterAccessorClass));
    }

    @Test
    @DisplayName("getFilter() returns an empty list if the wrapped component has no filter")
    void test_GetFilter_NoList() {
        // given
        when(wrapped.getFilter()).thenReturn(List.of());
        // when
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then
        assertThat(result).isEmpty();
        verify(cache, never()).getAccessor(any(), eq(filterAccessorClass));
    }

    @Test
    @DisplayName("getFilter() returns an empty list for an empty filter list")
    void test_GetFilter_EmptyList() {
        // given
        when(wrapped.getFilter()).thenReturn(List.of());
        // when
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then: the stream short circuits, no cache lookup happens at all
        assertThat(result).isNotNull().isEmpty();
        verify(cache, never()).getAccessor(any(), eq(filterAccessorClass));
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getFilter() wraps a single filter component")
    void test_GetFilter_SingleElement() {
        // given
        when(wrapped.getFilter()).thenReturn(List.of(filter1));
        givenCacheResolves(filter1, wrappedFilter1);
        // when
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then: every raw FHIR element is translated through the accessor cache
        assertThat(result).hasSize(1).containsExactly(wrappedFilter1);
        verify(cache, times(1)).getAccessor(eq(filter1), eq(filterAccessorClass));
        verifyNoMoreInteractionsAllowed();
    }

    @Test
    @DisplayName("getFilter() wraps all filter components preserving their order")
    void test_GetFilter_ListWithContent() {
        // given
        when(wrapped.getFilter()).thenReturn(List.of(filter1, filter2, filter3));
        when(cache.getAccessor(filter1, filterAccessorClass)).thenReturn(wrappedFilter1);
        when(cache.getAccessor(filter2, filterAccessorClass)).thenReturn(wrappedFilter2);
        when(cache.getAccessor(filter3, filterAccessorClass)).thenReturn(wrappedFilter3);
        // when
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then
        assertThat(result).containsExactly(wrappedFilter1, wrappedFilter2, wrappedFilter3);
        verify(cache).getAccessor(filter1, filterAccessorClass);
        verify(cache).getAccessor(filter2, filterAccessorClass);
        verify(cache).getAccessor(filter3, filterAccessorClass);
    }

    @Test
    @DisplayName("getFilter() returns an unmodifiable (immutable) list")
    void test_GetFilter_ResultIsImmutable() {
        // given
        when(wrapped.getFilter()).thenReturn(List.of(filter1));
        when(cache.getAccessor(filter1, filterAccessorClass)).thenReturn(wrappedFilter1);
        // when
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> result.add(wrappedFilter2)).isInstanceOf(UnsupportedOperationException.class);
    }

    @ParameterizedTest(name = "ImmutableList#{0}(...) is rejected")
    @MethodSource("unsupportedMutations")
    @DisplayName("getFilter() collects into a strictly immutable Guava list")
    void test_GetFilter_MutationOperationsAreRejected(final String operation, final Consumer<ImmutableList<IConceptSetFilterComponentAccessor>> mutation) {
        // given
        when(wrapped.getFilter()).thenReturn(Arrays.asList(filter1, filter2));
        givenCacheResolves(filter1, wrappedFilter1);
        givenCacheResolves(filter2, wrappedFilter2);
        // when
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then: ImmutableList.toImmutableList() contract – no mutation is possible
        assertThat(result).hasSize(2);
        assertThatThrownBy(() -> mutation.accept(result)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("getFilter() is side effect free: repeated calls yield distinct but equal snapshots")
    void test_GetFilter_Repeatability() {
        // given
        final List<ConceptSetFilterComponent> source = new ArrayList<>(Arrays.asList(filter1, filter2));
        when(wrapped.getFilter()).thenReturn(source);
        givenCacheResolves(filter1, wrappedFilter1);
        givenCacheResolves(filter2, wrappedFilter2);
        // when: two consecutive invocations
        final ImmutableList<IConceptSetFilterComponentAccessor> first = accessor.getFilter();
        final ImmutableList<IConceptSetFilterComponentAccessor> second = accessor.getFilter();
        // then: fresh immutable snapshots, equal in content, no shared instance
        assertThat(first).isNotNull().isNotSameAs(second).isEqualTo(second);
        // the underlying component list is neither mutated nor consumed
        assertThat(source).hasSize(2).containsExactly(filter1, filter2);
        // every invocation re-derives the mapping
        verify(cache, times(2)).getAccessor(eq(filter1), eq(filterAccessorClass));
        verify(cache, times(2)).getAccessor(eq(filter2), eq(filterAccessorClass));
    }

    @Test
    @DisplayName("getFilter() throws a NullPointerException when the cache resolves a null accessor")
    void test_GetFilter_NullAccessorFromCache_ThrowsNullPointer() {
        // given: the cache cannot resolve an accessor for the filter element
        when(wrapped.getFilter()).thenReturn(List.of(filter1));
        when(cache.getAccessor(eq(filter1), eq(filterAccessorClass))).thenReturn(null);
        // when / then: nulls are not permitted by ImmutableList.toImmutableList()
        assertThatThrownBy(() -> accessor.getFilter()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getFilter() propagates a cache lookup failure unchanged")
    void test_GetFilter_CacheLookupFailure_PropagatesUnchanged() {
        // given
        final IllegalStateException cacheMiss = new IllegalStateException("cache miss");
        when(wrapped.getFilter()).thenReturn(List.of(filter1));
        when(cache.getAccessor(eq(filter1), eq(filterAccessorClass))).thenThrow(cacheMiss);
        // when / then: no wrapping, no swallowing, no list returned
        assertThatThrownBy(() -> accessor.getFilter()).isInstanceOf(IllegalStateException.class).isSameAs(cacheMiss).hasMessage("cache miss");
    }

    @Test
    @DisplayName("getFilter() short circuits lazily: remaining elements are not resolved after a failure")
    void test_GetFilter_CacheLookupFailure_StopsLazily() {
        // given
        final RuntimeException boom = new RuntimeException("boom");
        when(wrapped.getFilter()).thenReturn(Arrays.asList(filter1, filter2, filter3));
        when(cache.getAccessor(eq(filter1), eq(filterAccessorClass))).thenThrow(boom);
        // the following mappings are never reached – declared lenient on purpose
        lenient().when(cache.getAccessor(eq(filter2), eq(filterAccessorClass))).thenReturn(wrappedFilter2);
        lenient().when(cache.getAccessor(eq(filter3), eq(filterAccessorClass))).thenReturn(wrappedFilter3);
        // when / then
        assertThatThrownBy(() -> accessor.getFilter()).isInstanceOf(RuntimeException.class).isSameAs(boom).hasMessage("boom");
        // Stream.map + collect is lazy: the third element is never processed
        verify(cache, never()).getAccessor(eq(filter3), eq(filterAccessorClass));
    }

    @Test
    @DisplayName("getFilter() propagates fatal JVM errors thrown by the cache unchanged")
    void test_GetFilter_CacheThrowsError_PropagatesUnchanged() {
        // given
        final AssertionError fatal = new AssertionError("fatal cache invariant violated");
        when(wrapped.getFilter()).thenReturn(Arrays.asList(filter1, filter2));
        when(cache.getAccessor(eq(filter1), eq(filterAccessorClass))).thenThrow(fatal);
        // when / then: the Error is neither swallowed nor converted into a collector exception
        assertThatThrownBy(() -> accessor.getFilter()).isInstanceOf(AssertionError.class).isSameAs(fatal).hasMessage("fatal cache invariant violated");
        // lazy evaluation skips the remaining elements
        verify(cache, never()).getAccessor(eq(filter2), eq(filterAccessorClass));
    }

    @Test
    @DisplayName("getFilter() throws a NullPointerException when the wrapped component is absent")
    void test_GetFilter_NullComponent_ThrowsNullPointer() throws Exception {
        // given: the private 'component' reference is forced to null (fail fast scenario)
        unsetWrappedComponent(accessor);
        // when / then: the very first dereference fails
        assertThatThrownBy(() -> accessor.getFilter()).isInstanceOf(NullPointerException.class);
        // no stream/cache work is started at all
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getFilter() throws a NullPointerException when the component yields a null collection")
    void test_GetFilter_NullFilterCollection_ThrowsNullPointer() {
        // given: HAPI getters may yield null and the method does not guard against it
        doReturn(null).when(wrapped).getFilter();
        // when / then: the '.stream()' call fails, no empty list is produced
        assertThatThrownBy(() -> accessor.getFilter()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getFilter() throws a NullPointerException when no cache is attached but filters exist")
    void test_GetFilter_UnavailableCache_WithFilters_ThrowsNullPointer() {
        // given: an accessor without an attached cache and exactly one filter element
        final ConceptSetComponentAccessorR5 cachelessAccessor = createAccessorWithoutCache(wrapped);
        when(wrapped.getFilter()).thenReturn(List.of(filter1));
        // when / then: the per element cache lookup dereferences a null cache reference
        assertThatThrownBy(cachelessAccessor::getFilter).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getFilter() returns an empty list when no cache is attached but no filters exist")
    void test_GetFilter_UnavailableCache_WithoutFilters_ReturnsEmptyList() {
        // given: contrast case proving the lazy per element cache lookup
        final ConceptSetComponentAccessorR5 cachelessAccessor = createAccessorWithoutCache(wrapped);
        when(wrapped.getFilter()).thenReturn(Collections.emptyList());
        // when
        final ImmutableList<IConceptSetFilterComponentAccessor> result = cachelessAccessor.getFilter();
        // then: a null cache is harmless without elements
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getFilter() throws a ClassCastException when the cache hands out a wrongly typed accessor")
    void test_GetFilter_IncompatibleAccessor_ThrowsClassCastException() {
        // given
        when(wrapped.getFilter()).thenReturn(List.of(filter1));
        // doReturn bypasses the generic type check of IAccessorCache#getAccessor
        doReturn("not an accessor").when(cache).getAccessor(eq(filter1), eq(filterAccessorClass));
        // when / then: the compiler inserted checkcast surfaces the hazard as a ClassCastException
        assertThatThrownBy(() -> accessor.getFilter()).isInstanceOf(ClassCastException.class);
    }

    @Test
    @DisplayName("getFilter() throws a NullPointerException when a null filter element cannot be resolved")
    void test_GetFilter_SingleNullElement_ThrowsNullPointer() {
        // given: malformed source data containing exactly one null element
        when(wrapped.getFilter()).thenReturn(Arrays.asList((ConceptSetFilterComponent) null));
        // when / then: the null is forwarded to the cache and rejected by the immutable collector
        assertThatThrownBy(() -> accessor.getFilter()).isInstanceOf(NullPointerException.class);
        // the null element is passed through verbatim, exactly once
        verify(cache, times(1)).getAccessor(isNull(), eq(filterAccessorClass));
    }

    @Test
    @DisplayName("getFilter() performs no null filtering of source elements")
    void test_GetFilter_NullElementAmongOthers_IsPassedThrough() {
        // given
        when(wrapped.getFilter()).thenReturn(Arrays.asList((ConceptSetFilterComponent) null, filter2));
        when(cache.getAccessor(isNull(), eq(filterAccessorClass))).thenReturn(wrappedFilter1);
        givenCacheResolves(filter2, wrappedFilter2);
        // when
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then: resolution responsibility lies entirely with the cache, order is preserved
        assertThat(result).hasSize(2).containsExactly(wrappedFilter1, wrappedFilter2);
    }

    @Test
    @DisplayName("getFilter() preserves multiplicity: repeated filters are resolved repeatedly")
    void test_GetFilter_DuplicateElements() {
        // given: filter1 occurs twice (same instance)
        when(wrapped.getFilter()).thenReturn(Arrays.asList(filter1, filter1, filter2));
        givenCacheResolves(filter1, wrappedFilter1);
        givenCacheResolves(filter2, wrappedFilter2);
        // when
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then: no de-duplication and no memoisation
        assertThat(result).hasSize(3).containsExactly(wrappedFilter1, wrappedFilter1, wrappedFilter2);
        verify(cache, times(2)).getAccessor(eq(filter1), eq(filterAccessorClass));
        verify(cache, times(1)).getAccessor(eq(filter2), eq(filterAccessorClass));
    }

    @Test
    @DisplayName("getFilter() tolerates aliased accessors mapped to different filters")
    void test_GetFilter_AliasedAccessors() {
        // given: both filters resolve to the very same accessor instance
        when(wrapped.getFilter()).thenReturn(Arrays.asList(filter1, filter2));
        when(cache.getAccessor(eq(filter1), eq(filterAccessorClass))).thenReturn(wrappedFilter1);
        when(cache.getAccessor(eq(filter2), eq(filterAccessorClass))).thenReturn(wrappedFilter1);
        // when
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then: unlike ImmutableMap collectors, duplicate values are accepted
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(result.get(1));
    }

    @Test
    @DisplayName("getFilter() scales to very large filter collections preserving every element")
    void test_GetFilter_LargeCollection() {
        // given: 10000 distinct filter components, each mapped to its own accessor
        final int size = 10_000;
        final List<ConceptSetFilterComponent> filters = new ArrayList<>(size);
        final List<IConceptSetFilterComponentAccessor> accessors = new ArrayList<>(size);
        final Map<ConceptSetFilterComponent, IConceptSetFilterComponentAccessor> mapping = new IdentityHashMap<>(size);
        for (int i = 0; i < size; i++) {
            final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
            final IConceptSetFilterComponentAccessor filterAccessor = mock(IConceptSetFilterComponentAccessor.class);
            filters.add(filter);
            accessors.add(filterAccessor);
            mapping.put(filter, filterAccessor);
        }
        when(wrapped.getFilter()).thenReturn(filters);
        when(cache.getAccessor(any(), eq(filterAccessorClass))).thenAnswer(invocation -> mapping.get(invocation.getArgument(0)));
        // when
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then: no truncation, no exception, order preserved, one lookup per element
        assertThat(result).isNotNull().hasSize(size).containsExactlyElementsOf(accessors);
        verify(cache, times(size)).getAccessor(any(), eq(filterAccessorClass));
    }

    @Test
    @DisplayName("getFilter() returns a snapshot decoupled from later changes of the wrapped component")
    void test_GetFilter_SnapshotIsolationFromLaterMutation() {
        // given: a mutable backing list inside the wrapped component containing one filter
        final List<ConceptSetFilterComponent> backing = new ArrayList<>();
        backing.add(filter1);
        when(wrapped.getFilter()).thenReturn(backing);
        givenCacheResolves(filter1, wrappedFilter1);
        givenCacheResolves(filter2, wrappedFilter2);
        // when: the first snapshot is taken
        final ImmutableList<IConceptSetFilterComponentAccessor> first = accessor.getFilter();
        // and given: the FHIR model grows afterwards
        backing.add(filter2);
        // then: the first snapshot is unaffected ...
        assertThat(first).hasSize(1).containsExactly(wrappedFilter1);
        // ... the accessor never mutates the backing list ...
        assertThat(backing).hasSize(2).containsExactly(filter1, filter2);
        // ... and a fresh invocation reflects the current model state
        final ImmutableList<IConceptSetFilterComponentAccessor> second = accessor.getFilter();
        assertThat(second).containsExactly(wrappedFilter1, wrappedFilter2);
        assertThat(second).isNotSameAs(first);
    }

    @Test
    @DisplayName("getFilter() is thread safe: concurrent invocations return equal snapshots")
    void test_GetFilter_ConcurrentInvocations() throws Exception {
        // given: five shared filter elements and a thread safe cache stub
        final int filterCount = 5;
        final List<ConceptSetFilterComponent> filters = new ArrayList<>(filterCount);
        final Map<ConceptSetFilterComponent, IConceptSetFilterComponentAccessor> mapping = new ConcurrentHashMap<>();
        for (int i = 0; i < filterCount; i++) {
            final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
            filters.add(filter);
            mapping.put(filter, mock(IConceptSetFilterComponentAccessor.class));
        }
        when(wrapped.getFilter()).thenReturn(Collections.unmodifiableList(filters));
        when(cache.getAccessor(any(), eq(filterAccessorClass))).thenAnswer(invocation -> mapping.get(invocation.getArgument(0)));
        final ImmutableList.Builder<IConceptSetFilterComponentAccessor> expectedBuilder = ImmutableList.builder();
        filters.forEach(filter -> expectedBuilder.add(mapping.get(filter)));
        final ImmutableList<IConceptSetFilterComponentAccessor> expected = expectedBuilder.build();
        // when: 8 threads invoke getFilter() concurrently behind a barrier
        final int threadCount = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CyclicBarrier barrier = new CyclicBarrier(threadCount);
        try {
            final List<Callable<ImmutableList<IConceptSetFilterComponentAccessor>>> tasks = new ArrayList<>(threadCount);
            for (int t = 0; t < threadCount; t++) {
                tasks.add(() -> {
                    barrier.await(10, TimeUnit.SECONDS);
                    return accessor.getFilter();
                });
            }
            for (Future<ImmutableList<IConceptSetFilterComponentAccessor>> future : executor.invokeAll(tasks, 30, TimeUnit.SECONDS)) {
                // then: every invocation observes the same, complete and ordered snapshot
                final ImmutableList<IConceptSetFilterComponentAccessor> result = future.get();
                assertThat(result).isNotNull().isEqualTo(expected).hasSize(filterCount);
            }
        } finally {
            executor.shutdownNow();
        }
    }
}
