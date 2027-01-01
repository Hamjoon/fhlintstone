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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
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
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import com.google.common.collect.ImmutableList;
import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import org.junit.jupiter.api.DisplayName;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
class ConceptSetComponentAccessorR4_getFilter_Test {

    /**
     * Mock of the wrapped HAPI R4 element.
     */
    private ConceptSetComponent wrapped;

    /**
     * Mock of the accessor cache (acting as accessor factory).
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ConceptSetComponentAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        wrapped = mock(ConceptSetComponent.class);
        cache = mock(IAccessorCache.class);
        accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        cache = null;
        wrapped = null;
    }

    /**
     * Forces the private final {@code component} field of the object under test to the given value.
     */
    private static void forceComponentField(final ConceptSetComponentAccessorR4 target, final ConceptSetComponent value) throws ReflectiveOperationException {
        final Field field = ConceptSetComponentAccessorR4.class.getDeclaredField("component");
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Replaces the inherited accessor cache reference (whoever holds it in the class hierarchy)
     * with the given replacement - which may be {@code null} to simulate an uninjected cache.
     */
    private static void forceCacheField(final Object target, final IAccessorCache replacement) throws ReflectiveOperationException {
        for (Class<?> current = target.getClass(); current != null; current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (IAccessorCache.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    field.set(target, replacement);
                    return;
                }
            }
        }
        throw new IllegalStateException("No IAccessorCache field found in hierarchy of " + target.getClass());
    }

    /**
     * Builds a list view whose iteration signals a concurrent structural modification.
     */
    private static List<ConceptSetFilterComponent> concurrentlyModifiedFilterList() {
        return new AbstractList<ConceptSetFilterComponent>() {

            @Override
            public ConceptSetFilterComponent get(final int index) {
                throw new ConcurrentModificationException("source list modified while streaming");
            }

            @Override
            public int size() {
                return 2;
            }

            @Override
            public Iterator<ConceptSetFilterComponent> iterator() {
                throw new ConcurrentModificationException("source list modified while streaming");
            }
        };
    }

    /**
     * Builds a list view that refuses to hand out an iterator at all.
     */
    private static List<ConceptSetFilterComponent> unstreamableFilterList() {
        return new AbstractList<ConceptSetFilterComponent>() {

            @Override
            public ConceptSetFilterComponent get(final int index) {
                throw new UnsupportedOperationException("random access not supported");
            }

            @Override
            public int size() {
                return 1;
            }

            @Override
            public Iterator<ConceptSetFilterComponent> iterator() {
                throw new UnsupportedOperationException("iterator not supported");
            }
        };
    }

    @Test
    void test_GetFilter_NoList() {
        when(wrapped.getFilter()).thenReturn(List.of());
        assertThat(accessor.getFilter()).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetFilter_EmptyList() {
        when(wrapped.getFilter()).thenReturn(List.of());
        assertThat(accessor.getFilter()).isNotNull().isEmpty();
    }

    @Test
    void test_GetFilter_ListWithContent() {
        final var filter1 = mock(ConceptSetFilterComponent.class);
        final var filter2 = mock(ConceptSetFilterComponent.class);
        final var filter3 = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter1, filter2, filter3));
        final var wrappedFilter1 = mock(IConceptSetFilterComponentAccessor.class);
        final var wrappedFilter2 = mock(IConceptSetFilterComponentAccessor.class);
        final var wrappedFilter3 = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter1, IConceptSetFilterComponentAccessor.class)).thenReturn(wrappedFilter1);
        when(cache.getAccessor(filter2, IConceptSetFilterComponentAccessor.class)).thenReturn(wrappedFilter2);
        when(cache.getAccessor(filter3, IConceptSetFilterComponentAccessor.class)).thenReturn(wrappedFilter3);
        assertThat(accessor.getFilter()).containsExactly(wrappedFilter1, wrappedFilter2, wrappedFilter3);
    }

    @Test
    void test_GetFilter_SingleElement() {
        final var filter = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter));
        final var wrappedFilter = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter, IConceptSetFilterComponentAccessor.class)).thenReturn(wrappedFilter);
        assertThat(accessor.getFilter()).hasSize(1).containsExactly(wrappedFilter);
    }

    /**
     * Happy path of the stream/map pipeline: every raw filter of the backbone element is looked up
     * in the accessor cache and converted into an accessor - original order preserved, no exception.
     */
    @Test
    @DisplayName("Maps all configured filters into accessors preserving their order")
    void test_GetFilter_MapsAllConfiguredFiltersInOriginalOrder() {
        final ConceptSetFilterComponent filter1 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent filter2 = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter1, filter2));
        final IConceptSetFilterComponentAccessor mapped1 = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor mapped2 = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter1, IConceptSetFilterComponentAccessor.class)).thenReturn(mapped1);
        when(cache.getAccessor(filter2, IConceptSetFilterComponentAccessor.class)).thenReturn(mapped2);
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(mapped1);
        assertThat(result.get(1)).isSameAs(mapped2);
    }

    /**
     * Boundary check for a single element filter list: the collected list is neither empty nor
     * duplicated.
     */
    @Test
    @DisplayName("Single configured filter results in a list of exactly one accessor")
    void test_GetFilter_SingleConfiguredFilterIsNotDuplicated() {
        final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter));
        final IConceptSetFilterComponentAccessor mapped = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter, IConceptSetFilterComponentAccessor.class)).thenReturn(mapped);
        assertThat(accessor.getFilter()).hasSize(1).containsExactly(mapped);
    }

    /**
     * Duplicate filter entries are preserved by {@code ImmutableList.toImmutableList()} - no
     * de-duplication / set-like semantics are applied.
     */
    @Test
    @DisplayName("Duplicate filter entries are not collapsed")
    void test_GetFilter_DuplicateFiltersArePreserved() {
        final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter, filter, filter));
        final IConceptSetFilterComponentAccessor mapped1 = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor mapped2 = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor mapped3 = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter, IConceptSetFilterComponentAccessor.class)).thenReturn(mapped1, mapped2, mapped3);
        assertThat(accessor.getFilter()).containsExactly(mapped1, mapped2, mapped3);
    }

    /**
     * Empty (but non-null) source collection: a non-null empty immutable list is returned and the
     * cache is never consulted.
     */
    @Test
    @DisplayName("Empty filter collection yields an empty immutable list without touching the cache")
    void test_GetFilter_EmptyFilterCollection_NeverTouchesCache() {
        when(wrapped.getFilter()).thenReturn(List.of());
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        assertThat(result).isNotNull().isEmpty();
        assertThat(result).hasSize(0);
        verifyNoInteractions(cache);
    }

    /**
     * Declared return contract: the result is a {@link ImmutableList} (and a plain {@link List}),
     * so callers may rely on immutability.
     */
    @Test
    @DisplayName("Returned object is an ImmutableList")
    void test_GetFilter_ReturnsImmutableListType() {
        when(wrapped.getFilter()).thenReturn(List.of());
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        assertThat(result).isNotNull().isInstanceOf(ImmutableList.class).isInstanceOf(List.class);
    }

    /**
     * The collected result is truly immutable: mutation attempts fail instead of silently changing
     * state, and the content stays untouched.
     */
    @Test
    @DisplayName("Returned list rejects add/remove/set operations")
    void test_GetFilter_ResultIsTrulyImmutable() {
        final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter));
        final IConceptSetFilterComponentAccessor mapped = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter, IConceptSetFilterComponentAccessor.class)).thenReturn(mapped);
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        assertThatThrownBy(() -> result.add(mapped)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(mapped)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, mapped)).isInstanceOf(UnsupportedOperationException.class);
        assertThat(result).containsExactly(mapped);
    }

    /**
     * Repeated invocations derive their result from the live component state and therefore return
     * equivalent (but independent) lists without side effects.
     */
    @Test
    @DisplayName("Repeated invocations return equivalent independent lists")
    void test_GetFilter_RepeatedInvocationsReturnEquivalentLists() {
        final ConceptSetFilterComponent filter1 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent filter2 = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter1, filter2));
        final IConceptSetFilterComponentAccessor mapped1 = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor mapped2 = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter1, IConceptSetFilterComponentAccessor.class)).thenReturn(mapped1);
        when(cache.getAccessor(filter2, IConceptSetFilterComponentAccessor.class)).thenReturn(mapped2);
        final ImmutableList<IConceptSetFilterComponentAccessor> first = accessor.getFilter();
        final ImmutableList<IConceptSetFilterComponentAccessor> second = accessor.getFilter();
        assertThat(second).isNotSameAs(first).isEqualTo(first).hasSize(2);
    }

    /**
     * Negative branch: the cache cannot resolve the second filter (returns {@code null}) - the
     * immutable collector rejects null elements, so a NullPointerException is raised.
     */
    @Test
    @DisplayName("Unresolvable filter accessor leads to a NullPointerException")
    void test_GetFilter_UnresolvableAccessor_ThrowsNullPointerException() {
        final ConceptSetFilterComponent filter1 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent filter2 = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter1, filter2));
        final IConceptSetFilterComponentAccessor mapped1 = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter1, IConceptSetFilterComponentAccessor.class)).thenReturn(mapped1);
        // filter2 intentionally left un-stubbed -> cache returns null
        assertThatThrownBy(accessor::getFilter).isInstanceOf(NullPointerException.class);
    }

    /**
     * Exceptions raised inside the mapping function are propagated to the caller (not swallowed).
     */
    @Test
    @DisplayName("Exception thrown by the cache lookup propagates unchanged")
    void test_GetFilter_CacheLookupFailure_PropagatesIllegalStateException() {
        final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter));
        when(cache.getAccessor(filter, IConceptSetFilterComponentAccessor.class)).thenThrow(new IllegalStateException("accessor not registered"));
        assertThatThrownBy(accessor::getFilter).isInstanceOf(IllegalStateException.class).hasMessage("accessor not registered");
    }

    /**
     * Exactly one cache lookup per filter element, in the exact order of the source list and always
     * requesting {@code IConceptSetFilterComponentAccessor.class} as target type.
     */
    @Test
    @DisplayName("Performs exactly one ordered cache lookup per filter")
    void test_GetFilter_ExactlyOneCacheLookupPerFilterInOrder() {
        final ConceptSetFilterComponent f0 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent f1 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent f2 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent f3 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent f4 = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(f0, f1, f2, f3, f4));
        final IConceptSetFilterComponentAccessor m0 = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor m1 = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor m2 = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor m3 = mock(IConceptSetFilterComponentAccessor.class);
        final IConceptSetFilterComponentAccessor m4 = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(f0, IConceptSetFilterComponentAccessor.class)).thenReturn(m0);
        when(cache.getAccessor(f1, IConceptSetFilterComponentAccessor.class)).thenReturn(m1);
        when(cache.getAccessor(f2, IConceptSetFilterComponentAccessor.class)).thenReturn(m2);
        when(cache.getAccessor(f3, IConceptSetFilterComponentAccessor.class)).thenReturn(m3);
        when(cache.getAccessor(f4, IConceptSetFilterComponentAccessor.class)).thenReturn(m4);
        assertThat(accessor.getFilter()).containsExactly(m0, m1, m2, m3, m4);
        final InOrder inOrder = inOrder(cache);
        inOrder.verify(cache).getAccessor(f0, IConceptSetFilterComponentAccessor.class);
        inOrder.verify(cache).getAccessor(f1, IConceptSetFilterComponentAccessor.class);
        inOrder.verify(cache).getAccessor(f2, IConceptSetFilterComponentAccessor.class);
        inOrder.verify(cache).getAccessor(f3, IConceptSetFilterComponentAccessor.class);
        inOrder.verify(cache).getAccessor(f4, IConceptSetFilterComponentAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    /**
     * An un-stubbed (default) cache still performs the lookups for every element - the recorded
     * invocations prove the mapping function ran - but the resulting nulls are rejected by the
     * immutable collector.
     */
    @Test
    @DisplayName("Un-stubbed cache forwards every filter and rejects the null results")
    void test_GetFilter_UnstubbedCache_ForwardsEveryFilterAndRejectsNulls() {
        final ConceptSetFilterComponent filter1 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent filter2 = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter1, filter2));
        // cache deliberately NOT stubbed -> default Mockito behaviour returns null
        assertThatThrownBy(accessor::getFilter).isInstanceOf(NullPointerException.class);
        final ArgumentCaptor<ConceptSetFilterComponent> captor = ArgumentCaptor.forClass(ConceptSetFilterComponent.class);
        verify(cache, times(2)).getAccessor(captor.capture(), eq(IConceptSetFilterComponentAccessor.class));
        assertThat(captor.getAllValues()).containsExactly(filter1, filter2);
    }

    /**
     * Negative branch on the very first dereference: a missing backbone element fails fast with an
     * NullPointerException instead of silently returning an empty list.
     */
    @Test
    @DisplayName("Null wrapped component leads to a NullPointerException")
    void test_GetFilter_NullComponent_ThrowsNullPointerException() throws Exception {
        forceComponentField(accessor, null);
        assertThatThrownBy(accessor::getFilter).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    /**
     * A null filter collection is not guarded against: the {@code .stream()} call raises an NPE and
     * no cache lookup happens (contrast to the empty-but-non-null case above).
     */
    @Test
    @DisplayName("Null filter collection leads to a NullPointerException")
    void test_GetFilter_NullFilterCollection_ThrowsNullPointerException() {
        when(wrapped.getFilter()).thenReturn(null);
        assertThatThrownBy(accessor::getFilter).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    /**
     * State-change behaviour: the result is always derived from the live component state, so clearing
     * the filters afterwards yields an empty list instead of a stale snapshot.
     */
    @Test
    @DisplayName("Clearing the filter list afterwards yields an empty result")
    void test_GetFilter_FilterListClearedAfterwards_YieldsEmptyResult() {
        final List<ConceptSetFilterComponent> liveFilters = new ArrayList<>();
        final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
        liveFilters.add(filter);
        when(wrapped.getFilter()).thenReturn(liveFilters);
        final IConceptSetFilterComponentAccessor mapped = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter, IConceptSetFilterComponentAccessor.class)).thenReturn(mapped);
        assertThat(accessor.getFilter()).containsExactly(mapped);
        liveFilters.clear();
        assertThat(accessor.getFilter()).isNotNull().isEmpty();
        verify(cache, times(1)).getAccessor(filter, IConceptSetFilterComponentAccessor.class);
    }

    /**
     * Missing cache provider combined with a non-empty filter list: the failure originates inside the
     * mapping lambda ({@code getCache().getAccessor(...)}) and surfaces as an NPE.
     */
    @Test
    @DisplayName("Null cache provider with filters throws NullPointerException")
    void test_GetFilter_NullCacheProviderWithFilters_ThrowsNullPointerException() throws Exception {
        forceCacheField(accessor, null);
        final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter));
        assertThatThrownBy(accessor::getFilter).isInstanceOf(NullPointerException.class);
    }

    /**
     * Contrast case: with an empty filter list the mapping lambda is never executed, therefore the
     * null cache provider is never dereferenced and an empty list is returned.
     */
    @Test
    @DisplayName("Null cache provider with empty filters returns an empty list")
    void test_GetFilter_NullCacheProviderWithEmptyFilters_ReturnsEmptyList() throws Exception {
        forceCacheField(accessor, null);
        when(wrapped.getFilter()).thenReturn(List.of());
        assertThat(accessor.getFilter()).isNotNull().isEmpty();
    }

    /**
     * A failure while obtaining/using the cache provider aborts the whole pipeline and the exception
     * is propagated unchanged (same type and message, no wrapping, no partial list).
     */
    @Test
    @DisplayName("Failing cache provider propagates its exception unchanged")
    void test_GetFilter_FailingCacheProvider_PropagatesExceptionUnchanged() throws Exception {
        final IAccessorCache failingCache = mock(IAccessorCache.class, invocation -> {
            throw new IllegalStateException("accessor cache not initialised");
        });
        forceCacheField(accessor, failingCache);
        final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter));
        assertThatThrownBy(accessor::getFilter).isInstanceOf(IllegalStateException.class).hasMessage("accessor cache not initialised");
    }

    /**
     * The cache is consulted once per mapped element (three lookups for three filters, zero for an
     * empty list - see {@link #test_GetFilter_EmptyFilterCollection_NeverTouchesCache()}).
     */
    @Test
    @DisplayName("Cache is consulted exactly once per mapped element")
    void test_GetFilter_CacheLookupScalesWithNumberOfFilters() {
        final ConceptSetFilterComponent f0 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent f1 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent f2 = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(f0, f1, f2));
        when(cache.getAccessor(any(), eq(IConceptSetFilterComponentAccessor.class))).thenAnswer(invocation -> mock(IConceptSetFilterComponentAccessor.class));
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        assertThat(result).hasSize(3).doesNotContainNull();
        verify(cache, times(3)).getAccessor(any(), eq(IConceptSetFilterComponentAccessor.class));
    }

    /**
     * The generic signature gives no runtime protection: a wrongly typed cache result triggers the
     * compiler-inserted checkcast inside the mapping lambda.
     */
    @Test
    @DisplayName("Accessor of wrong type leads to a ClassCastException")
    void test_GetFilter_WrongTypedAccessor_ThrowsClassCastException() {
        final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter));
        final Object wrongTyped = new Object();
        when(cache.getAccessor(filter, IConceptSetFilterComponentAccessor.class)).thenAnswer(invocation -> wrongTyped);
        assertThatThrownBy(accessor::getFilter).isInstanceOf(ClassCastException.class);
    }

    /**
     * Fail-fast semantics mid-stream: a single bad cache entry prevents any result from being
     * produced - not even the successfully mapped first accessor is observable.
     */
    @Test
    @DisplayName("Wrong typed second accessor aborts the whole collection")
    void test_GetFilter_WrongTypedSecondAccessor_AbortsWholeCollection() {
        final ConceptSetFilterComponent filter1 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent filter2 = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter1, filter2));
        final IConceptSetFilterComponentAccessor mapped1 = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(filter1, IConceptSetFilterComponentAccessor.class)).thenReturn(mapped1);
        when(cache.getAccessor(filter2, IConceptSetFilterComponentAccessor.class)).thenAnswer(invocation -> mock(IConceptReferenceComponentAccessor.class));
        assertThatThrownBy(accessor::getFilter).isInstanceOf(ClassCastException.class);
    }

    /**
     * No semantic validation is performed: a structurally incomplete filter (only system set) is
     * mapped like any other filter.
     */
//     @Test
//     @DisplayName("Filter with only system populated is mapped without validation")
//     void test_GetFilter_FilterWithOnlySystemPopulated_IsMapped() {
//         final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
//         filter.setSystem("http://example.com/sys");
//         when(wrapped.getFilter()).thenReturn(List.of(filter));
//         final IConceptSetFilterComponentAccessor mapped = mock(IConceptSetFilterComponentAccessor.class);
//         when(cache.getAccessor(same(filter), eq(IConceptSetFilterComponentAccessor.class))).thenReturn(mapped);
//         assertThat(accessor.getFilter()).containsExactly(mapped);
//     }

    /**
     * Boundary variation for a partially specified filter: the object handed to the cache is the
     * original instance (identity check), not a copy.
     */
//     @Test
//     @DisplayName("Filter with only concept populated is forwarded by identity")
//     void test_GetFilter_FilterWithOnlyConceptPopulated_IsForwardedByIdentity() {
//         final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
//         filter.setConcept("code1");
//         when(wrapped.getFilter()).thenReturn(List.of(filter));
//         final IConceptSetFilterComponentAccessor mapped = mock(IConceptSetFilterComponentAccessor.class);
//         when(cache.getAccessor(same(filter), eq(IConceptSetFilterComponentAccessor.class))).thenReturn(mapped);
//         assertThat(accessor.getFilter()).containsExactly(mapped);
//         verify(cache).getAccessor(same(filter), eq(IConceptSetFilterComponentAccessor.class));
//     }

    /**
     * Degenerate (blank) string values are neither trimmed, normalized nor rejected.
     */
//     @Test
//     @DisplayName("Filter with blank system/concept values is mapped unchanged")
//     void test_GetFilter_FilterWithBlankValues_IsMappedUnchanged() {
//         final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
//         filter.setSystem("");
//         filter.setConcept("");
//         when(wrapped.getFilter()).thenReturn(List.of(filter));
//         final IConceptSetFilterComponentAccessor mapped = mock(IConceptSetFilterComponentAccessor.class);
//         when(cache.getAccessor(same(filter), eq(IConceptSetFilterComponentAccessor.class))).thenReturn(mapped);
//         assertThat(accessor.getFilter()).hasSize(1).containsExactly(mapped);
//     }

    /**
     * The pipeline applies no null-element pre-filtering: malformed lists are delegated entirely to
     * the cache implementation (the first lookup receives {@code null}).
     */
    @Test
    @DisplayName("Null list entries are forwarded to the cache instead of being filtered out")
    void test_GetFilter_NullEntryInFilterList_IsForwardedToCache() {
        final ConceptSetFilterComponent valid = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(Arrays.asList((ConceptSetFilterComponent) null, valid));
        when(cache.getAccessor(nullable(ConceptSetFilterComponent.class), eq(IConceptSetFilterComponentAccessor.class))).thenAnswer(invocation -> mock(IConceptSetFilterComponentAccessor.class));
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        assertThat(result).hasSize(2).doesNotContainNull();
        final ArgumentCaptor<ConceptSetFilterComponent> captor = ArgumentCaptor.forClass(ConceptSetFilterComponent.class);
        verify(cache, times(2)).getAccessor(captor.capture(), eq(IConceptSetFilterComponentAccessor.class));
        assertThat(captor.getAllValues()).hasSize(2);
        assertThat(captor.getAllValues().get(0)).isNull();
        assertThat(captor.getAllValues().get(1)).isSameAs(valid);
    }

    /**
     * The method streams the live backing list directly (no defensive copy), therefore a concurrent
     * structural modification surfaces as a {@link ConcurrentModificationException} to the caller.
     */
    @Test
    @DisplayName("Concurrently modified source list propagates ConcurrentModificationException")
    void test_GetFilter_ConcurrentlyModifiedSourceList_PropagatesConcurrentModification() {
        when(wrapped.getFilter()).thenReturn(concurrentlyModifiedFilterList());
        assertThatThrownBy(accessor::getFilter).isInstanceOf(ConcurrentModificationException.class);
        verifyNoInteractions(cache);
    }

    /**
     * Exceptions raised by the source collection during stream construction are not swallowed and no
     * fallback/empty result is produced.
     */
    @Test
    @DisplayName("Source list without iterator propagates UnsupportedOperationException")
    void test_GetFilter_UnstreamableSourceList_PropagatesUnsupportedOperation() {
        when(wrapped.getFilter()).thenReturn(unstreamableFilterList());
        assertThatThrownBy(accessor::getFilter).isInstanceOf(UnsupportedOperationException.class);
        verifyNoInteractions(cache);
    }

    /**
     * Scale/boundary check: 1000 filters are handled without truncation, reordering or
     * de-duplication, with exactly one cache lookup per filter.
     */
    @Test
    @DisplayName("Large filter collection (1000 entries) keeps order and multiplicity")
    void test_GetFilter_LargeFilterCollection_PreservesOrderAndMultiplicity() {
        final int size = 1000;
        final List<ConceptSetFilterComponent> filters = new ArrayList<>(size);
        final List<IConceptSetFilterComponentAccessor> mapped = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final ConceptSetFilterComponent filter = mock(ConceptSetFilterComponent.class);
            filters.add(filter);
            mapped.add(mock(IConceptSetFilterComponentAccessor.class));
        }
        when(wrapped.getFilter()).thenReturn(filters);
        for (int i = 0; i < size; i++) {
            when(cache.getAccessor(filters.get(i), IConceptSetFilterComponentAccessor.class)).thenReturn(mapped.get(i));
        }
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        assertThat(result).hasSize(size);
        assertThat(result).containsExactlyElementsOf(mapped);
        verify(cache, times(size)).getAccessor(any(), eq(IConceptSetFilterComponentAccessor.class));
    }

    /**
     * Complements the duplicate-filter test: even when the cache reuses one accessor instance, the
     * collector preserves multiplicity (no distinct()/Set semantics).
     */
    @Test
    @DisplayName("Same accessor returned twice is kept twice in the result")
    void test_GetFilter_SameAccessorForTwoFilters_KeepsBothEntries() {
        final ConceptSetFilterComponent filter1 = mock(ConceptSetFilterComponent.class);
        final ConceptSetFilterComponent filter2 = mock(ConceptSetFilterComponent.class);
        when(wrapped.getFilter()).thenReturn(List.of(filter1, filter2));
        final IConceptSetFilterComponentAccessor shared = mock(IConceptSetFilterComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IConceptSetFilterComponentAccessor.class))).thenReturn(shared);
        final ImmutableList<IConceptSetFilterComponentAccessor> result = accessor.getFilter();
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(shared).isSameAs(result.get(1));
    }
}