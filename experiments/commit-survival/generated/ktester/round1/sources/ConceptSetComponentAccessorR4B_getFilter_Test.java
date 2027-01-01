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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ConceptSetComponentAccessorR4B_getFilter_Test {

    /**
     * Shared, immutable fixtures available for every test of this class.
     */
    private static Class<IConceptSetFilterComponentAccessor> FILTER_ACCESSOR_TYPE;

    /**
     * Freshly created (per test) doubles, so no state leaks between tests.
     */
    private IAccessorCache cache;

    private ConceptSetComponent wrapped;

    private ConceptSetComponentAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        FILTER_ACCESSOR_TYPE = IConceptSetFilterComponentAccessor.class;
    }

    @BeforeEach
    void setupBeforeEach() {
        // dependency: accessor cache (also acts as accessor factory)
        cache = mock(IAccessorCache.class);
        // the wrapped FHIR object
        wrapped = mock(ConceptSetComponent.class);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        wrapped = null;
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        FILTER_ACCESSOR_TYPE = null;
    }

    /**
     * Creates {@code count} distinct mock filter elements.
     */
    private static ConceptSetFilterComponent[] mockFilterComponents(final int count) {
        final ConceptSetFilterComponent[] filters = new ConceptSetFilterComponent[count];
        for (int i = 0; i < count; i++) {
            filters[i] = mock(ConceptSetFilterComponent.class);
        }
        return filters;
    }

    /**
     * Creates {@code count} distinct accessor doubles (one per filter element).
     */
    private static IConceptSetFilterComponentAccessor[] mockFilterAccessors(final int count) {
        final IConceptSetFilterComponentAccessor[] accessors = new IConceptSetFilterComponentAccessor[count];
        for (int i = 0; i < count; i++) {
            accessors[i] = mock(IConceptSetFilterComponentAccessor.class);
        }
        return accessors;
    }

    @Test
    void test_GetFilter_NoList() {
        // given: the wrapped component carries no filter elements at all
        when(wrapped.getFilter()).thenReturn(List.of());
        // when
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        // then
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).hasSize(0);
        verify(wrapped).getFilter();
    }

    @Test
    void test_GetFilter_EmptyList() {
        // given: the wrapped component reports an explicitly empty filter list
        when(wrapped.getFilter()).thenReturn(List.of());
        // when
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then
        assertThat(result).isEmpty();
        assertThat(result).isNotNull();
    }

    @Test
    void test_GetFilter_ListWithContent() {
        // given
        final var filter1 = mock(ConceptSetFilterComponent.class);
        final var filter2 = mock(ConceptSetFilterComponent.class);
        final var filter3 = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter1, filter2, filter3));
        final var wrappedFilter1 = mock(IConceptSetFilterComponentAccessor.class);
        final var wrappedFilter2 = mock(IConceptSetFilterComponentAccessor.class);
        final var wrappedFilter3 = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter1, FILTER_ACCESSOR_TYPE)).thenReturn(wrappedFilter1);
        when(cache.getAccessor(filter2, FILTER_ACCESSOR_TYPE)).thenReturn(wrappedFilter2);
        when(cache.getAccessor(filter3, FILTER_ACCESSOR_TYPE)).thenReturn(wrappedFilter3);
        // when
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        // then
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        assertThat(result).containsExactly(wrappedFilter1, wrappedFilter2, wrappedFilter3);
        assertThat(result).hasSize(3);
    }

    @Test
    void test_GetFilter_ReturnsImmutableList() {
        // given
        final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter));
        final IConceptSetFilterComponentAccessor wrappedFilter = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter, FILTER_ACCESSOR_TYPE)).thenReturn(wrappedFilter);
        // when
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        // then
        assertThat(accessor.getFilter()).isInstanceOf(ImmutableList.class);
    }

    @Test
    void test_GetFilter_SingleElementIsMappedViaCache() {
        // given
        final var filter = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter));
        final var wrappedFilter = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter, FILTER_ACCESSOR_TYPE)).thenReturn(wrappedFilter);
        // when
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then
        assertThat(result).containsExactly(wrappedFilter);
        verify(cache).getAccessor(filter, FILTER_ACCESSOR_TYPE);
    }

    /**
     * Case 2: an explicitly empty filter list must short-circuit the mapping,
     * therefore the accessor cache is never queried at all.
     */
    @Test
    void test_GetFilter_EmptyList_NeverQueriesTheCache() {
        // given
        when(wrapped.getFilter()).thenReturn(List.of());
        // when
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        // no filter element -> no cache lookup whatsoever
        verifyNoInteractions(cache);
    }

    /**
     * Cases 1-3 (single / multiple filters): every filter element is mapped exactly once
     * and the original ordering is preserved (index 0 -> filter 0, index 1 -> filter 1, ...).
     * The parameterisation covers 0, 1, 2, 3 and a moderately large collection (100).
     */
    @ParameterizedTest(name = "#{index}: {0} filter element(s) are mapped one-to-one and in order")
    @ValueSource(ints = { 0, 1, 2, 3, 100 })
    void test_GetFilter_MapsEveryFilterElementInOrder(final int filterCount) {
        // given
        final ConceptSetFilterComponent[] filters = mockFilterComponents(filterCount);
        final IConceptSetFilterComponentAccessor[] expectedAccessors = mockFilterAccessors(filterCount);
        when(wrapped.getFilter()).thenReturn(Arrays.asList(filters));
        for (int i = 0; i < filterCount; i++) {
            when(cache.getAccessor(filters[i], FILTER_ACCESSOR_TYPE)).thenReturn(expectedAccessors[i]);
        }
        // when
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        // then
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        assertThat(result).hasSize(filterCount);
        // positionally aligned with the source list, no truncation, no reordering
        assertThat(result).containsExactly(expectedAccessors);
        assertThat(result).doesNotHaveDuplicates();
        assertThat(result).allSatisfy(element -> assertThat(element).isNotNull());
    }

    /**
     * Case 4 (delegation contract): the cache/factory is asked once per filter element for an
     * {@link IConceptSetFilterComponentAccessor} and the collected results form the return value.
     */
    @Test
    void test_GetFilter_DelegatesEveryLookupToTheAccessorCache() {
        // given
        final ConceptSetFilterComponent filter1 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent filter2 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent filter3 = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter1, filter2, filter3));
        final IConceptSetFilterComponentAccessor wrappedFilter1 = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor wrappedFilter2 = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor wrappedFilter3 = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter1, FILTER_ACCESSOR_TYPE)).thenReturn(wrappedFilter1);
        when(cache.getAccessor(filter2, FILTER_ACCESSOR_TYPE)).thenReturn(wrappedFilter2);
        when(cache.getAccessor(filter3, FILTER_ACCESSOR_TYPE)).thenReturn(wrappedFilter3);
        // when
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then
        assertThat(result).containsExactly(wrappedFilter1, wrappedFilter2, wrappedFilter3);
        verify(cache).getAccessor(filter1, FILTER_ACCESSOR_TYPE);
        verify(cache).getAccessor(filter2, FILTER_ACCESSOR_TYPE);
        verify(cache).getAccessor(filter3, FILTER_ACCESSOR_TYPE);
        verifyNoMoreInteractions(cache);
    }

    /**
     * Case 5 (identity/uniqueness): two different filter elements must not collapse into a
     * single accessor - downstream navigation stays bound to the correct source element.
     */
    @Test
    void test_GetFilter_DistinctFiltersYieldDistinctAccessors() {
        // given
        final ConceptSetFilterComponent filter1 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent filter2 = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter1, filter2));
        final IConceptSetFilterComponentAccessor wrappedFilter1 = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor wrappedFilter2 = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter1, FILTER_ACCESSOR_TYPE)).thenReturn(wrappedFilter1);
        when(cache.getAccessor(filter2, FILTER_ACCESSOR_TYPE)).thenReturn(wrappedFilter2);
        // when
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isNotSameAs(result.get(1));
        assertThat(result).doesNotHaveDuplicates();
        assertThat(result).containsExactly(wrappedFilter1, wrappedFilter2);
    }

    /**
     * Callers must not be able to structurally modify the returned list:
     * every mutation attempt fails with {@link UnsupportedOperationException}.
     */
    @Test
    void test_GetFilter_ReturnedListRejectsStructuralModification() {
        // given
        final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter));
        final IConceptSetFilterComponentAccessor wrappedFilter = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter, FILTER_ACCESSOR_TYPE)).thenReturn(wrappedFilter);
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        final IConceptSetFilterComponentAccessor replacement = mock(IConceptSetFilterComponentAccessor.class);
        // when / then
        assertThatThrownBy(() -> result.add(replacement)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.add(0, replacement)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, replacement)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(result::clear).isInstanceOf(UnsupportedOperationException.class);
        // the list is untouched by the failed modification attempts
        assertThat(result).containsExactly(wrappedFilter);
    }

    /**
     * Idempotency: repeated invocations deliver equal results and never alter the
     * underlying {@link ConceptSetComponent}'s filter collection.
     */
    @Test
    void test_GetFilter_RepeatedInvocationsAreIdempotent() {
        // given
        final ConceptSetFilterComponent filter1 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent filter2 = mock(ConceptSetFilterComponent.class);
        final List<ConceptSetFilterComponent> source = List.of(filter1, filter2);
        when(wrapped.getFilter()).thenReturn(source);
        final IConceptSetFilterComponentAccessor wrappedFilter1 = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor wrappedFilter2 = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter1, FILTER_ACCESSOR_TYPE)).thenReturn(wrappedFilter1);
        when(cache.getAccessor(filter2, FILTER_ACCESSOR_TYPE)).thenReturn(wrappedFilter2);
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        // when
        final ImmutableList<IConceptSetFilterComponentAccessor> first = accessor.getFilter();
        final ImmutableList<IConceptSetFilterComponentAccessor> second = accessor.getFilter();
        // then
        assertThat(second).isEqualTo(first);
        assertThat(second).hasSameSizeAs(first);
        assertThat(second).containsExactly(wrappedFilter1, wrappedFilter2);
        // the source collection is untouched
        assertThat(source).hasSize(2);
        verify(wrapped, times(2)).getFilter();
        verify(cache, times(2)).getAccessor(filter1, FILTER_ACCESSOR_TYPE);
        verify(cache, times(2)).getAccessor(filter2, FILTER_ACCESSOR_TYPE);
    }

    /**
     * Cache miss (the factory resolves a filter to {@code null}): collecting nulls into an
     * {@link ImmutableList} raises {@link NullPointerException} instead of silently
     * returning a list containing null.
     */
    @Test
    void test_GetFilter_AccessorResolvingToNullThrowsNullPointer() {
        // given: the cache is deliberately NOT stubbed -> getAccessor(...) returns null
        final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter));
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        // when / then
        assertThatThrownBy(accessor::getFilter).isInstanceOf(NullPointerException.class);
    }

    /**
     * A (stubbed) component reporting {@code null} for its filter collection makes the
     * {@code stream()} operation fail fast with {@link NullPointerException}.
     */
    @Test
    void test_GetFilter_NullFilterCollectionThrowsNullPointer() {
        // given
        doReturn(null).when(wrapped).getFilter();
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        // when / then
        assertThatThrownBy(accessor::getFilter).isInstanceOf(NullPointerException.class);
    }

    /**
     * Defensive check: an accessor without a valid backing {@link ConceptSetComponent}
     * must surface a {@link NullPointerException} rather than bogus data.
     */
    @Test
    void test_GetFilter_NullBackingComponentFailsFast() {
        // given + when + then: the NPE surfaces either while wiring the accessor or while
        // dereferencing the (missing) component inside getFilter()
        assertThatThrownBy(() -> {
            final ConceptSetComponentAccessorR4B broken = new ConceptSetComponentAccessorR4B(cache, null);
            broken.getFilter();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Stress boundary: 1000 filter elements are mapped linearly by the collector based
     * pipeline - no fixed-size buffer, no recursion, no memory/stack blow up.
     */
    @Test
    void test_GetFilter_VeryLargeFilterCollectionScalesLinearly() {
        // given: real (light-weight) FHIR objects instead of 1000 mocks
        final int size = 1000;
        final List<ConceptSetFilterComponent> filters = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            filters.add(new ConceptSetFilterComponent());
        }
        when(wrapped.getFilter()).thenReturn(filters);
        // one shared double is sufficient - only size/type/ordering are of interest here
        final IConceptSetFilterComponentAccessor shared = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(any(), eq(FILTER_ACCESSOR_TYPE))).thenReturn(shared);
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
        // when
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        // then
        assertThat(result).hasSize(size);
        assertThat(result).containsOnly(shared);
        assertThat(result).allSatisfy(element -> assertThat(element).isInstanceOf(FILTER_ACCESSOR_TYPE));
        verify(cache, times(size)).getAccessor(any(), eq(FILTER_ACCESSOR_TYPE));
    }

    /**
     * A valid component holding exactly one filter element, but a null cache reference:
     * the mapping lambda dereferences it -> {@link NullPointerException} (fail fast).
     */
    @Test
    void test_GetFilter_NullCache_WithFilters_ThrowsNullPointer() {
        // given
        final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter));
        // when / then: a null cache either breaks the wiring or the mapping lambda -
        // in both cases a NullPointerException must be surfaced
        assertThatThrownBy(() -> {
            final ConceptSetComponentAccessorR4B nullCacheAccessor = new ConceptSetComponentAccessorR4B(null, wrapped);
            nullCacheAccessor.getFilter();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Contrast case: same null cache, but zero filter elements. The stream is empty, hence
     * the cache is never dereferenced and an empty, non-null list is returned.
     */
    @Test
    void test_GetFilter_NullCache_WithoutFilters_ReturnsEmptyList() {
        // given
        when(wrapped.getFilter()).thenReturn(List.of());
        // when
        final ConceptSetComponentAccessorR4B nullCacheAccessor = new ConceptSetComponentAccessorR4B(null, wrapped);
        final ImmutableList<IConceptSetFilterComponentAccessor> result = nullCacheAccessor.getFilter();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).hasSize(0);
        verifyNoInteractions(cache);
    }
}
