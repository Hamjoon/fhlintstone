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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.hl7.fhir.r4b.model.ValueSet;
import org.mockito.ArgumentCaptor;
import com.google.common.collect.ImmutableList;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ValueSetComposeComponentAccessorR4B_getExclude_Test {

    /**
     * The (static) dependency: the accessor cache / factory.
     */
    private static IAccessorCache sharedCache;

    /**
     * The wrapped (mocked) FHIR R4B model element.
     */
    private ValueSetComposeComponent composeComponent;

    /**
     * The (mocked) accessors returned by the cache for each exclude component.
     */
    private IConceptSetComponentAccessor wrappedValue1;

    private IConceptSetComponentAccessor wrappedValue2;

    private IConceptSetComponentAccessor wrappedValue3;

    /**
     * The object under test.
     */
    private ValueSetComposeComponentAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Cache is stateless for these tests -> one shared instance is enough.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh mocks for every test to keep them independent.
        composeComponent = mock(ValueSetComposeComponent.class);
        wrappedValue1 = mock(IConceptSetComponentAccessor.class);
        wrappedValue2 = mock(IConceptSetComponentAccessor.class);
        wrappedValue3 = mock(IConceptSetComponentAccessor.class);
        accessor = new ValueSetComposeComponentAccessorR4B(sharedCache, composeComponent);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        composeComponent = null;
        wrappedValue1 = null;
        wrappedValue2 = null;
        wrappedValue3 = null;
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    /**
     * Builds an accessor bound to {@code cache} and to the mocked compose component of the current test.
     *
     * <p>A dedicated cache mock is used whenever a test verifies cache interactions, because the
     * statically shared cache mock accumulates invocations over the whole test class.</p>
     */
    private ValueSetComposeComponentAccessorR4B accessorBoundTo(final IAccessorCache cache) {
        return new ValueSetComposeComponentAccessorR4B(cache, composeComponent);
    }

    /**
     * Creates an unconfigured (i.e. "sparse") FHIR backbone element mock.
     */
    private ConceptSetComponent sparseComponent() {
        return mock(ConceptSetComponent.class);
    }

    @Test
    void test_GetExclude_NoList() {
        // given
        when(composeComponent.getExclude()).thenReturn(List.of());
        // when
        final var result = accessor.getExclude();
        // then
        assertThat(result).isEmpty();
        verify(composeComponent, never()).getInclude();
    }

    @Test
    void test_GetExclude_EmptyList() {
        // given
        when(composeComponent.getExclude()).thenReturn(List.<ConceptSetComponent>of());
        // when
        final var result = accessor.getExclude();
        // then
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    void test_GetExclude_ListWithContent() {
        // given
        final var value1 = mock(ConceptSetComponent.class);
        final var value2 = mock(ConceptSetComponent.class);
        final var value3 = mock(ConceptSetComponent.class);
        when(composeComponent.getExclude()).thenReturn(List.of(value1, value2, value3));
        when(sharedCache.getAccessor(value1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(sharedCache.getAccessor(value2, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue2);
        when(sharedCache.getAccessor(value3, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue3);
        // when
        final var result = accessor.getExclude();
        // then
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        verify(sharedCache).getAccessor(value1, IConceptSetComponentAccessor.class);
        verify(sharedCache).getAccessor(value2, IConceptSetComponentAccessor.class);
        verify(sharedCache).getAccessor(value3, IConceptSetComponentAccessor.class);
    }

    @Test
    void test_GetExclude_SingleElement() {
        // given
        final var value1 = mock(ConceptSetComponent.class);
        when(composeComponent.getExclude()).thenReturn(List.of(value1));
        when(sharedCache.getAccessor(value1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        // when
        final var result = accessor.getExclude();
        // then
        assertThat(result).hasSize(1).containsExactly(wrappedValue1);
    }

    /**
     * Case: a real (non mocked) HAPI R4B compose component whose {@code exclude} collection was never
     * touched. The derivation must short-circuit to an empty immutable list and must never ask the
     * cache for an accessor.
     */
    @Test
    void test_GetExclude_RealModelWithUntouchedExcludeCollection_ReturnsEmptyListWithoutCacheLookup() {
        // given
        final var untouchedComponent = new ValueSet.ValueSetComposeComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = new ValueSetComposeComponentAccessorR4B(localCache, untouchedComponent);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = localAccessor.getExclude();
        // then
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(localCache);
    }

    /**
     * Case: the mapping must not copy or re-wrap the element - the very backbone instance stored in the
     * FHIR model has to reach the cache (identity of the wrapped element).
     */
    @Test
    void test_GetExclude_SingleElement_DelegatesTheVerySameComponentInstanceToTheCache() {
        // given
        final var exclude = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        when(localCache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        // when
        final var result = localAccessor.getExclude();
        // then
        final var targetCaptor = ArgumentCaptor.forClass(ConceptSetComponent.class);
        verify(localCache).getAccessor(targetCaptor.capture(), eq(IConceptSetComponentAccessor.class));
        assertThat(targetCaptor.getValue()).isSameAs(exclude);
        assertThat(result).hasSize(1).containsExactly(wrappedValue1);
    }

    /**
     * Case: insertion order is preserved and identical elements are neither reordered nor de-duplicated.
     */
    @Test
    void test_GetExclude_PreservesInsertionOrderAndKeepsDuplicates() {
        // given
        final var exclude1 = sparseComponent();
        final var exclude2 = sparseComponent();
        final var exclude3 = sparseComponent();
        // exclude1 twice on purpose
        final var source = List.of(exclude1, exclude2, exclude3, exclude1);
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(source);
        when(localCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(wrappedValue1, wrappedValue2, wrappedValue3, wrappedValue1);
        // when
        final var result = localAccessor.getExclude();
        // then
        assertThat(result).hasSize(4).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3, wrappedValue1);
    }

    /**
     * Case: every mapped element is a valid, non-null accessor - the stream mapping never yields nulls
     * (as long as the cache cooperates).
     */
    @Test
    void test_GetExclude_AllMappedElementsAreNonNullAccessors() {
        // given - sparse/partially filled components are perfectly valid inputs
        final var source = List.of(sparseComponent(), sparseComponent(), sparseComponent());
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(source);
        when(localCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(wrappedValue1, wrappedValue2, wrappedValue3);
        // when
        final var result = localAccessor.getExclude();
        // then
        assertThat(result).hasSize(3).doesNotContainNull();
        assertThat(result).allSatisfy(element -> {
            assertThat(element).isNotNull().isInstanceOf(IConceptSetComponentAccessor.class);
        });
    }

    /**
     * Case: the result is built with {@code ImmutableList.toImmutableList()} -> no growth possible.
     */
    @Test
    void test_GetExclude_ReturnedList_CannotBeExtended() {
        // given
        final var exclude = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        when(localCache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        // when
        final var result = localAccessor.getExclude();
        // then
        assertThatThrownBy(() -> result.add(wrappedValue2)).isInstanceOf(UnsupportedOperationException.class);
    }

    /**
     * Case: removal is rejected as well - ImmutableList semantics, not a mutable ArrayList.
     */
    @Test
    void test_GetExclude_ReturnedList_CannotBeReducedByRemoval() {
        // given
        final var exclude = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        when(localCache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        // when
        final var result = localAccessor.getExclude();
        // then
        assertThatThrownBy(() -> result.remove(wrappedValue1)).isInstanceOf(UnsupportedOperationException.class);
        assertThat(result).hasSize(1);
    }

    /**
     * Case: the concrete return type contract - a Guava {@link ImmutableList}.
     */
    @Test
    void test_GetExclude_ReturnsGuavaImmutableList_SetOperationFails() {
        // given
        final var exclude = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        when(localCache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        // when
        final var result = localAccessor.getExclude();
        // then
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> result.set(0, wrappedValue2)).isInstanceOf(UnsupportedOperationException.class);
    }

    /**
     * Case: the cache is consulted exactly once per exclude element, with the right target objects.
     */
    @Test
    void test_GetExclude_CacheIsConsultedExactlyOncePerElement() {
        // given
        final var source = List.of(sparseComponent(), sparseComponent(), sparseComponent());
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(source);
        when(localCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(wrappedValue1, wrappedValue2, wrappedValue3);
        // when
        final var result = localAccessor.getExclude();
        // then
        assertThat(result).hasSize(3);
        final var targetCaptor = ArgumentCaptor.forClass(ConceptSetComponent.class);
        verify(localCache, times(3)).getAccessor(targetCaptor.capture(), eq(IConceptSetComponentAccessor.class));
        assertThat(targetCaptor.getAllValues()).containsExactlyElementsOf(source);
        verifyNoMoreInteractions(localCache);
    }

    /**
     * Case: the lookup uses the class token {@code IConceptSetComponentAccessor.class}.
     */
    @Test
    void test_GetExclude_CacheLookupUsesTheConceptSetComponentAccessorClassToken() {
        // given
        final var exclude = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        when(localCache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        // when
        localAccessor.getExclude();
        // then
        final ArgumentCaptor<Class<IConceptSetComponentAccessor>> classCaptor = ArgumentCaptor.forClass(Class.class);
        verify(localCache).getAccessor(eq(exclude), classCaptor.capture());
        assertThat(classCaptor.getValue()).isSameAs(IConceptSetComponentAccessor.class);
    }

    /**
     * Case: repeated invocations are stable/idempotent and resolve the same accessors.
     */
    @Test
    void test_GetExclude_RepeatedInvocation_IsStableAndIdempotent() {
        // given
        final var exclude1 = sparseComponent();
        final var exclude2 = sparseComponent();
        final var source = List.of(exclude1, exclude2);
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(source);
        when(localCache.getAccessor(exclude1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(localCache.getAccessor(exclude2, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue2);
        // when
        final var first = localAccessor.getExclude();
        final var second = localAccessor.getExclude();
        // then
        assertThat(first).hasSize(2).containsExactly(wrappedValue1, wrappedValue2);
        assertThat(second).isEqualTo(first);
        verify(localCache, times(2)).getAccessor(exclude1, IConceptSetComponentAccessor.class);
    }

    /**
     * Case: the derived view is scoped strictly to the {@code exclude} collection.
     */
    @Test
    void test_GetExclude_IsScopedStrictlyToTheExcludeCollection() {
        // given
        final var exclude = sparseComponent();
        final var include1 = sparseComponent();
        final var include2 = sparseComponent();
        final var wrappedInclude1 = mock(IConceptSetComponentAccessor.class);
        final var wrappedInclude2 = mock(IConceptSetComponentAccessor.class);
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        when(composeComponent.getInclude()).thenReturn(List.of(include1, include2));
        when(localCache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(localCache.getAccessor(include1, IConceptSetComponentAccessor.class)).thenReturn(wrappedInclude1);
        when(localCache.getAccessor(include2, IConceptSetComponentAccessor.class)).thenReturn(wrappedInclude2);
        // when
        final var excludeView = localAccessor.getExclude();
        final var includeView = localAccessor.getInclude();
        // then
        assertThat(excludeView).containsExactly(wrappedValue1);
        assertThat(includeView).containsExactly(wrappedInclude1, wrappedInclude2);
        assertThat(excludeView).doesNotContainAnyElementsOf(includeView);
    }

    /**
     * Case: later changes of the include collection cannot influence an already derived exclude view.
     */
    @Test
    void test_GetExclude_ViewIsUnaffectedByLaterChangesOfTheIncludeCollection() {
        // given
        final var exclude = sparseComponent();
        final var include1 = sparseComponent();
        final var include2 = sparseComponent();
        final var mutableInclude = new ArrayList<>(List.of(include1));
        final var wrappedInclude1 = mock(IConceptSetComponentAccessor.class);
        final var wrappedInclude2 = mock(IConceptSetComponentAccessor.class);
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        when(composeComponent.getInclude()).thenReturn(mutableInclude);
        when(localCache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(localCache.getAccessor(include1, IConceptSetComponentAccessor.class)).thenReturn(wrappedInclude1);
        when(localCache.getAccessor(include2, IConceptSetComponentAccessor.class)).thenReturn(wrappedInclude2);
        // when - derive the exclude view, then grow the (unrelated) include collection
        final var excludeSnapshot = List.copyOf(localAccessor.getExclude());
        localAccessor.getInclude();
        mutableInclude.add(include2);
        final var excludeAfterwards = localAccessor.getExclude();
        // then
        assertThat(excludeAfterwards).containsExactlyElementsOf(excludeSnapshot).hasSize(1);
        assertThat(localAccessor.getInclude()).hasSize(2);
    }

    /**
     * Boundary case: an accessor without a backing compose component must fail loudly (either the
     * constructor or the derivation rejects it) - never silently return null or an empty list.
     */
    @Test
    void test_GetExclude_NullBackingComposeComponent_FailsLoudly() {
        // given
        final var localCache = mock(IAccessorCache.class);
        // when
        final var error = catchThrowable(() -> new ValueSetComposeComponentAccessorR4B(localCache, null).getExclude());
        // then
        assertThat(error).isNotNull().isInstanceOf(NullPointerException.class);
        verifyNoInteractions(localCache);
    }

    /**
     * Case: even the empty result is read-only (shared sentinel list cannot be mutated).
     */
    @Test
    void test_GetExclude_EmptyResult_CannotBeExtended() {
        // given
        when(composeComponent.getExclude()).thenReturn(List.<ConceptSetComponent>of());
        // when
        final var result = accessor.getExclude();
        // then
        assertThat(result).isEmpty();
        assertThatThrownBy(() -> result.add(wrappedValue1)).isInstanceOf(UnsupportedOperationException.class);
    }

    /**
     * Case: clear()/set() are rejected on the empty result as well.
     */
    @Test
    void test_GetExclude_EmptyResult_ClearAndSetAreRejected() {
        // given
        when(composeComponent.getExclude()).thenReturn(List.<ConceptSetComponent>of());
        // when
        final var result = accessor.getExclude();
        // then
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(result::clear).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, wrappedValue1)).isInstanceOf(UnsupportedOperationException.class);
    }

    /**
     * Case: Guava's {@code toImmutableList()} rejects null elements -> fail fast with an NPE.
     */
    @Test
    void test_GetExclude_CacheResolvesNull_ForSingleElement_ThrowsNullPointerException() {
        // given
        final var exclude = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        // misbehaving cache: it resolves nothing for the requested element
        when(localCache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenReturn(null);
        // when / then
        assertThatThrownBy(localAccessor::getExclude).isInstanceOf(NullPointerException.class);
    }

    /**
     * Case: a null mapping in the middle aborts the whole derivation atomically (no truncated list).
     */
    @Test
    void test_GetExclude_CacheResolvesNullInMidStream_OperationAbortsAtomically() {
        // given
        final var exclude1 = sparseComponent();
        final var exclude2 = sparseComponent();
        final var exclude3 = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude1, exclude2, exclude3));
        when(localCache.getAccessor(exclude1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(localCache.getAccessor(exclude2, IConceptSetComponentAccessor.class)).thenReturn(null);
        // when
        final var error = catchThrowable(localAccessor::getExclude);
        // then - the stream stops at the offending element, the third one is never mapped
        assertThat(error).isInstanceOf(NullPointerException.class);
        verify(localCache, times(2)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
        verify(localCache, never()).getAccessor(exclude3, IConceptSetComponentAccessor.class);
    }

    /**
     * Case: cache failures are propagated verbatim - neither swallowed nor wrapped.
     */
    @Test
    void test_GetExclude_CacheFailure_PropagatesUnchanged() {
        // given
        final var exclude = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        when(localCache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenThrow(new IllegalStateException("no accessor"));
        // when
        final var error = catchThrowable(localAccessor::getExclude);
        // then
        assertThat(error).isInstanceOf(IllegalStateException.class).hasMessage("no accessor");
    }

    /**
     * Case: lazy stream evaluation stops at the failing element and propagates the failure.
     */
    @Test
    void test_GetExclude_CacheFailureInMidStream_StreamAbortsEarly() {
        // given
        final var exclude1 = sparseComponent();
        final var exclude2 = sparseComponent();
        final var exclude3 = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude1, exclude2, exclude3));
        when(localCache.getAccessor(exclude1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(localCache.getAccessor(exclude2, IConceptSetComponentAccessor.class)).thenThrow(new IllegalArgumentException("broken cache wiring"));
        // when
        final var error = catchThrowable(localAccessor::getExclude);
        // then
        assertThat(error).isInstanceOf(IllegalArgumentException.class).hasMessage("broken cache wiring");
        verify(localCache, never()).getAccessor(exclude3, IConceptSetComponentAccessor.class);
    }

    /**
     * Case: the returned list is an eager snapshot - later additions are not retroactively visible.
     */
    @Test
    void test_GetExclude_ReturnedViewIsASnapshot_LaterAdditionIsNotVisible() {
        // given
        final var exclude1 = sparseComponent();
        final var exclude2 = sparseComponent();
        final var source = new ArrayList<>(List.of(exclude1));
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(source);
        when(localCache.getAccessor(exclude1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(localCache.getAccessor(exclude2, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue2);
        // when
        final var before = localAccessor.getExclude();
        // later mutation of the FHIR resource
        source.add(exclude2);
        final var after = localAccessor.getExclude();
        // then
        assertThat(before).hasSize(1).containsExactly(wrappedValue1);
        assertThat(after).hasSize(2).containsExactly(wrappedValue1, wrappedValue2);
    }

    /**
     * Case: removal from the source shrinks neither an already materialized view nor a fresh one.
     */
    @Test
    void test_GetExclude_ReturnedViewIsASnapshot_LaterRemovalIsNotVisible() {
        // given
        final var exclude1 = sparseComponent();
        final var exclude2 = sparseComponent();
        final var source = new ArrayList<>(List.of(exclude1, exclude2));
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(source);
        when(localCache.getAccessor(exclude1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(localCache.getAccessor(exclude2, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue2);
        // when
        final var before = localAccessor.getExclude();
        source.remove(exclude1);
        final var after = localAccessor.getExclude();
        // then
        assertThat(before).hasSize(2).containsExactly(wrappedValue1, wrappedValue2);
        assertThat(after).hasSize(1).containsExactly(wrappedValue2);
    }

    /**
     * Case: transition non-empty -> empty across two invocations (no stale cached result).
     */
    @Test
    void test_GetExclude_ReturnedViewIsASnapshot_ClearingTheSourceYieldsEmptyOnNextCall() {
        // given
        final var exclude1 = sparseComponent();
        final var exclude2 = sparseComponent();
        final var source = new ArrayList<>(List.of(exclude1, exclude2));
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(source);
        when(localCache.getAccessor(exclude1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(localCache.getAccessor(exclude2, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue2);
        // when
        final var before = localAccessor.getExclude();
        source.clear();
        final var after = localAccessor.getExclude();
        // then
        assertThat(before).hasSize(2);
        assertThat(after).isNotNull().isEmpty();
    }

    /**
     * Case: the derivation is a pure read - the source collection stays untouched.
     */
    @Test
    void test_GetExclude_DoesNotMutateTheUnderlyingFhirResource() {
        // given
        final var source = new ArrayList<>(List.of(sparseComponent(), sparseComponent(), sparseComponent()));
        final var identitiesBefore = source.stream().map(System::identityHashCode).collect(Collectors.toList());
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(source);
        when(localCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(wrappedValue1);
        // when
        final var result = localAccessor.getExclude();
        // then
        assertThat(result).hasSize(3);
        assertThat(source).hasSize(3);
        assertThat(source.stream().map(System::identityHashCode).collect(Collectors.toList())).isEqualTo(identitiesBefore);
    }

    /**
     * Case: repeated invocation is side-effect free with respect to the model.
     */
    @Test
    void test_GetExclude_RepeatedInvocation_LeavesTheModelUntouched() {
        // given
        final var source = new ArrayList<>(List.of(sparseComponent(), sparseComponent()));
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(source);
        when(localCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(wrappedValue1);
        // when
        final var first = localAccessor.getExclude();
        final var second = localAccessor.getExclude();
        // then
        assertThat(source).hasSize(2);
        assertThat(first).hasSize(2).isEqualTo(second);
    }

    /**
     * Case: 100 elements - no truncation, no de-duplication, no reordering.
     */
    @Test
    void test_GetExclude_HundredElements_SizeAndOrderArePreserved() {
        // given
        final List<ConceptSetComponent> source = IntStream.range(0, 100).mapToObj(i -> sparseComponent()).collect(Collectors.toList());
        final var sharedAccessor = mock(IConceptSetComponentAccessor.class);
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(source);
        when(localCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(sharedAccessor);
        // when
        final var result = localAccessor.getExclude();
        // then
        assertThat(result).hasSize(100).doesNotContainNull();
        final var targetCaptor = ArgumentCaptor.forClass(ConceptSetComponent.class);
        verify(localCache, times(100)).getAccessor(targetCaptor.capture(), eq(IConceptSetComponentAccessor.class));
        assertThat(targetCaptor.getAllValues()).containsExactlyElementsOf(source);
    }

    /**
     * Case: 1000 elements, half of them duplicates - volume plus duplicate content stays correct.
     */
    @Test
    void test_GetExclude_ThousandElementsWithDuplicates_AreAllRetained() {
        // given
        final List<ConceptSetComponent> distinct = IntStream.range(0, 500).mapToObj(i -> sparseComponent()).collect(Collectors.toList());
        final List<ConceptSetComponent> source = new ArrayList<>(distinct.size() * 2);
        for (int i = 0; i < distinct.size() * 2; i++) {
            // duplicates retained on purpose
            source.add(distinct.get(i % distinct.size()));
        }
        final var sharedAccessor = mock(IConceptSetComponentAccessor.class);
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(source);
        when(localCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(sharedAccessor);
        // when
        final var result = localAccessor.getExclude();
        // then
        assertThat(result).hasSize(1000).doesNotContainNull();
        final var targetCaptor = ArgumentCaptor.forClass(ConceptSetComponent.class);
        verify(localCache, times(1000)).getAccessor(targetCaptor.capture(), eq(IConceptSetComponentAccessor.class));
        assertThat(targetCaptor.getAllValues()).containsExactlyElementsOf(source);
    }

    /**
     * Case: a richly populated exclude element. The mapping is strictly one level deep - the element is
     * mapped once and its internal structure is never walked or flattened.
     */
    @Test
    void test_GetExclude_RichlyPopulatedElementIsMappedAsASingleUnit() {
        // given
        final var richExclude = sparseComponent();
        lenient().when(richExclude.getSystem()).thenReturn("http://snomed.info/sct");
        lenient().when(richExclude.getVersion()).thenReturn("http://snomed.info/sct/900000000000207008/version/20220315");
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(richExclude));
        when(localCache.getAccessor(richExclude, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        // when
        final var result = localAccessor.getExclude();
        // then
        assertThat(result).containsExactly(wrappedValue1);
        verify(localCache).getAccessor(richExclude, IConceptSetComponentAccessor.class);
        verifyNoMoreInteractions(localCache);
    }

    /**
     * Case: a concept-only (sparse) element is still mapped without dereferencing missing fields.
     */
    @Test
    void test_GetExclude_ConceptOnlySparseElement_StillProducesAnAccessor() {
        // given - no optional field is populated at all
        final var conceptOnly = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(conceptOnly));
        when(localCache.getAccessor(conceptOnly, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        // when
        final var result = localAccessor.getExclude();
        // then
        assertThat(result).hasSize(1).containsExactly(wrappedValue1);
    }

    /**
     * Case: filter based exclusions map identically to concept based ones (agnostic mapping).
     */
    @Test
    void test_GetExclude_FilterBasedElement_MapsIdentically() {
        // given
        final var filterBased = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(filterBased));
        when(localCache.getAccessor(filterBased, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        // when
        final var result = localAccessor.getExclude();
        // then
        assertThat(result).containsExactly(wrappedValue1);
        verify(localCache).getAccessor(filterBased, IConceptSetComponentAccessor.class);
    }

    /**
     * Case: the accessor is effectively immutable -> deterministic results under parallel load.
     */
    @Test
    void test_GetExclude_ConcurrentInvocations_AreDeterministic() throws Exception {
        // given - "immutable after construction" component holding 5 exclude elements
        final List<ConceptSetComponent> source = IntStream.range(0, 5).mapToObj(i -> sparseComponent()).collect(Collectors.toList());
        final List<IConceptSetComponentAccessor> expected = new ArrayList<>(source.size());
        final var localCache = mock(IAccessorCache.class);
        for (final var component : source) {
            final var wrapped = mock(IConceptSetComponentAccessor.class);
            expected.add(wrapped);
            when(localCache.getAccessor(component, IConceptSetComponentAccessor.class)).thenReturn(wrapped);
        }
        when(composeComponent.getExclude()).thenReturn(source);
        final var localAccessor = accessorBoundTo(localCache);
        // when - 8 threads x 100 invocations
        final var threadCount = 8;
        final var iterations = 100;
        final var executor = Executors.newFixedThreadPool(threadCount);
        final var ready = new CountDownLatch(1);
        final List<Future<List<ImmutableList<IConceptSetComponentAccessor>>>> futures = new ArrayList<>();
        try {
            for (int t = 0; t < threadCount; t++) {
                futures.add(executor.submit(() -> {
                    ready.await();
                    final var observed = new ArrayList<ImmutableList<IConceptSetComponentAccessor>>(iterations);
                    for (int i = 0; i < iterations; i++) {
                        observed.add(localAccessor.getExclude());
                    }
                    return observed;
                }));
            }
            ready.countDown();
            // then
            for (final var future : futures) {
                for (final var observed : future.get(60, TimeUnit.SECONDS)) {
                    assertThat(observed).isNotNull().hasSize(5).containsExactlyElementsOf(expected);
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Basic reflexivity / null-safety of the equality contract. Structural equality across distinct
     * instances is delegated to the superclass (Lombok {@code @EqualsAndHashCode(callSuper = true)}) and
     * is therefore intentionally covered by the superclass' own tests.
     */
    @Test
    void test_EqualsContract_Reflexivity_NullSafety_AndForeignTypes() {
        // given
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        // then
        assertThat(localAccessor).isEqualTo(localAccessor);
        assertThat(localAccessor).isNotEqualTo(null);
        assertThat(localAccessor).isNotEqualTo(new Object());
        assertThat(localAccessor.hashCode()).isEqualTo(localAccessor.hashCode());
    }

    /**
     * Case: deriving the exclude view must not mutate any state participating in equals/hashCode.
     */
    @Test
    void test_HashCode_IsNotAffectedByDerivingTheExcludeView() {
        // given
        final var exclude = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        when(localCache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        final var hashCodeBefore = localAccessor.hashCode();
        // when
        localAccessor.getExclude();
        // then
        assertThat(localAccessor.hashCode()).isEqualTo(hashCodeBefore);
    }

    /**
     * Case: a malformed resource leaves a null entry behind -> fail fast, never a list with nulls.
     */
    @Test
    void test_GetExclude_NullElementInSource_ThrowsNullPointerException() {
        // given
        final List<ConceptSetComponent> source = Arrays.asList((ConceptSetComponent) null);
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(source);
        when(localCache.getAccessor(isNull(), eq(IConceptSetComponentAccessor.class))).thenReturn(null);
        // when / then
        assertThatThrownBy(localAccessor::getExclude).isInstanceOf(NullPointerException.class);
    }

    /**
     * Case: a null entry in the middle aborts the whole derivation (nothing is dropped silently).
     */
    @Test
    void test_GetExclude_NullElementInMiddle_AbortsAtomically() {
        // given
        final var exclude1 = sparseComponent();
        final var exclude3 = sparseComponent();
        final List<ConceptSetComponent> source = Arrays.asList(exclude1, null, exclude3);
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(source);
        when(localCache.getAccessor(exclude1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(localCache.getAccessor(isNull(), eq(IConceptSetComponentAccessor.class))).thenReturn(null);
        // when
        final var error = catchThrowable(localAccessor::getExclude);
        // then - the third element is never reached, no truncated list of two accessors escapes
        assertThat(error).isInstanceOf(NullPointerException.class);
        verify(localCache, times(2)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
        verify(localCache, never()).getAccessor(exclude3, IConceptSetComponentAccessor.class);
    }

    /**
     * Case: a mis-wired cache hands back an object that is not an {@link IConceptSetComponentAccessor}.
     * Due to type erasure the failure surfaces at the consumer, not inside getExclude().
     */
    @Test
    void test_GetExclude_IncompatibleElementType_SurfaceAtTheConsumer() {
        // given
        final var exclude = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        // deliberately wrong type - doReturn() bypasses the compile time type check
        doReturn(new Object()).when(localCache).getAccessor(exclude, IConceptSetComponentAccessor.class);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = localAccessor.getExclude();
        // then
        assertThat(result).hasSize(1);
        assertThatThrownBy(() -> {
            final IConceptSetComponentAccessor first = result.get(0);
            assertThat(first).isNotNull();
        }).isInstanceOf(ClassCastException.class);
    }

    /**
     * Case: the failure is attributable to the single mis-typed element, the rest stays valid.
     */
    @Test
    void test_GetExclude_IncompatibleSecondElement_FirstRemainsValid() {
        // given
        final var exclude1 = sparseComponent();
        final var exclude2 = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude1, exclude2));
        doReturn(wrappedValue1).doReturn(new Object()).when(localCache).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = localAccessor.getExclude();
        // then
        assertThat(result).hasSize(2);
        final IConceptSetComponentAccessor first = result.get(0);
        assertThat(first).isSameAs(wrappedValue1);
        assertThatThrownBy(() -> {
            final IConceptSetComponentAccessor second = result.get(1);
            assertThat(second).isNotNull();
        }).isInstanceOf(ClassCastException.class);
    }

    /**
     * Case: an accessor that was never wired to a cache fails loudly on the first mapped element.
     */
    @Test
    void test_GetExclude_UnwiredCache_WithElements_ThrowsNullPointerException() {
        // given
        final var exclude = sparseComponent();
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        // when / then - either the constructor or the cache dereference rejects the missing cache
        assertThatThrownBy(() -> new ValueSetComposeComponentAccessorR4B(null, composeComponent).getExclude()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Case: the cache dereference happens lazily per element - an empty source still yields [].
     */
    @Test
    void test_GetExclude_UnwiredCache_WithEmptySource_ReturnsEmptyList() {
        // given
        when(composeComponent.getExclude()).thenReturn(List.<ConceptSetComponent>of());
        // when
        final var unwired = new ValueSetComposeComponentAccessorR4B(null, composeComponent);
        final var result = unwired.getExclude();
        // then
        assertThat(result).isNotNull().isEmpty();
    }

    /**
     * Case: model layer failures propagate unchanged and no cache lookup happens beforehand.
     */
    @Test
    void test_GetExclude_ModelGetterThrows_PropagatesAndCacheIsNeverConsulted() {
        // given
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenThrow(new IllegalStateException("model locked"));
        // when
        final var error = catchThrowable(localAccessor::getExclude);
        // then
        assertThat(error).isInstanceOf(IllegalStateException.class).hasMessage("model locked");
        verifyNoInteractions(localCache);
    }

    /**
     * Case: a defective model returning null causes a fail-fast NPE (never a null return value).
     */
    @Test
    void test_GetExclude_ModelGetterReturnsNull_ThrowsNullPointerException() {
        // given
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(null);
        // when / then
        assertThatThrownBy(localAccessor::getExclude).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(localCache);
    }

    /**
     * Case: unsafe concurrent mutation surfaces as a CME instead of an inconsistent accessor list.
     */
    @Test
    void test_GetExclude_SourceIterationFails_PropagatesConcurrentModificationException() {
        // given - a live HAPI list mutated while streaming would fail inside the iterator/stream
        @SuppressWarnings("unchecked")
        final List<ConceptSetComponent> hostileSource = mock(List.class);
        when(hostileSource.stream()).thenThrow(new ConcurrentModificationException("list modified while streaming"));
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(hostileSource);
        // when
        final var error = catchThrowable(localAccessor::getExclude);
        // then
        assertThat(error).isInstanceOf(ConcurrentModificationException.class);
        verifyNoInteractions(localCache);
    }

    /**
     * Case: a failed derivation leaves no residue - the next call recomputes from the current state.
     */
    @Test
    void test_GetExclude_AfterFailedDerivation_RecomputesFromCurrentState() {
        // given
        final var exclude1 = sparseComponent();
        final var exclude2 = sparseComponent();
        final var exclude3 = sparseComponent();
        final var stableSource = List.of(exclude1, exclude2, exclude3);
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenThrow(new ConcurrentModificationException("modified during iteration")).thenReturn(stableSource);
        when(localCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(wrappedValue1);
        // when
        final var firstAttempt = catchThrowable(localAccessor::getExclude);
        final var secondAttempt = localAccessor.getExclude();
        // then
        assertThat(firstAttempt).isInstanceOf(ConcurrentModificationException.class);
        assertThat(secondAttempt).hasSize(3).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
    }

    /**
     * Case: fatal Throwables are propagated verbatim (never mistaken for an empty exclusion set).
     */
    @Test
    void test_GetExclude_AssertionErrorFromCache_PropagatesUnchanged() {
        // given
        final var exclude = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        when(localCache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenThrow(new AssertionError("accessor registry corrupted"));
        // when
        final var error = catchThrowable(localAccessor::getExclude);
        // then
        assertThat(error).isInstanceOf(AssertionError.class).hasMessage("accessor registry corrupted");
    }

    /**
     * Case: documents the absence of re-entrancy protection - a cache that calls back into the accessor
     * produces runaway recursion.
     */
    @Test
    void test_GetExclude_ReentrantCache_ResultsInStackOverflowError() {
        // given
        final var exclude = sparseComponent();
        final var reentrantCache = mock(IAccessorCache.class);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        final var holder = new ValueSetComposeComponentAccessorR4B[1];
        holder[0] = new ValueSetComposeComponentAccessorR4B(reentrantCache, composeComponent);
        when(reentrantCache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenAnswer(invocation -> holder[0].getExclude());
        // when / then
        assertThatThrownBy(() -> holder[0].getExclude()).isInstanceOf(StackOverflowError.class);
    }

    /**
     * Case: a cache that cannot handle exclude components keeps its error message intact.
     */
    @Test
    void test_GetExclude_CacheRejectsExcludeType_IllegalArgumentExceptionPropagates() {
        // given
        final var exclude1 = sparseComponent();
        final var exclude2 = sparseComponent();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(localCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude1, exclude2));
        when(localCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenThrow(new IllegalArgumentException("Unsupported type: ExcludeComponent"));
        // when
        final var error = catchThrowable(localAccessor::getExclude);
        // then
        assertThat(error).isInstanceOf(IllegalArgumentException.class).hasMessage("Unsupported type: ExcludeComponent");
    }

    /**
     * Case: lifecycle misuse (released cache) surfaces the lifecycle error, not a degraded result.
     */
    @Test
    void test_GetExclude_ClosedCache_IllegalStateExceptionPropagates() {
        // given
        final var exclude = sparseComponent();
        final var closedCache = mock(IAccessorCache.class);
        final var localAccessor = accessorBoundTo(closedCache);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        when(closedCache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenThrow(new IllegalStateException("cache closed"));
        // when
        final var error = catchThrowable(localAccessor::getExclude);
        // then
        assertThat(error).isInstanceOf(IllegalStateException.class).hasMessage("cache closed");
    }
}
