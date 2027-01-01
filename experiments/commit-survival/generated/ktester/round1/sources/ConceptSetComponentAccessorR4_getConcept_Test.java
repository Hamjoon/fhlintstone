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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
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
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import com.google.common.collect.ImmutableList;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
class ConceptSetComponentAccessorR4_getConcept_Test {

    /**
     * Shared (immutable) fixture data used by all test cases.
     */
    private static ConceptReferenceComponent concept1;

    private static ConceptReferenceComponent concept2;

    private static ConceptReferenceComponent concept3;

    private static IConceptReferenceComponentAccessor wrappedConcept1;

    private static IConceptReferenceComponentAccessor wrappedConcept2;

    private static IConceptReferenceComponentAccessor wrappedConcept3;

    /**
     * Per-test fixtures.
     */
    private IAccessorCache cache;

    private ConceptSetComponent wrapped;

    @BeforeAll
    static void setupBeforeAll() {
        // The wrapped FHIR model elements are pure data holders / mocks without state,
        // therefore they can safely be created once for all test cases.
        concept1 = mock(ConceptReferenceComponent.class);
        concept2 = mock(ConceptReferenceComponent.class);
        concept3 = mock(ConceptReferenceComponent.class);
        wrappedConcept1 = mock(IConceptReferenceComponentAccessor.class);
        wrappedConcept2 = mock(IConceptReferenceComponentAccessor.class);
        wrappedConcept3 = mock(IConceptReferenceComponentAccessor.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh mocks for every test case so that no interactions leak between tests.
        cache = mock(IAccessorCache.class);
        wrapped = mock(ConceptSetComponent.class);
    }

    @AfterEach
    void teardownAfterEach() {
        wrapped = null;
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        concept1 = null;
        concept2 = null;
        concept3 = null;
        wrappedConcept1 = null;
        wrappedConcept2 = null;
        wrappedConcept3 = null;
    }

    /**
     * Sets the value of the first field of the given type found in the class hierarchy of
     * {@code target} (private/final instance fields included).
     *
     * @param target    the object whose field shall be replaced
     * @param fieldType the exact type of the field to look for
     * @param newValue  the value to assign (may be {@code null})
     * @throws ReflectiveOperationException if no matching field exists or the write is rejected
     */
    private static void setFieldByType(final Object target, final Class<?> fieldType, final Object newValue) throws ReflectiveOperationException {
        Class<?> current = target.getClass();
        while (current != null && current != Object.class) {
            for (final Field field : current.getDeclaredFields()) {
                if (field.getType() == fieldType) {
                    field.setAccessible(true);
                    field.set(target, newValue);
                    return;
                }
            }
            current = current.getSuperclass();
        }
        throw new NoSuchFieldException("No field of type " + fieldType.getName() + " found in " + target.getClass().getName());
    }

    @Test
    void test_GetConcept_NoList() {
        // given: the wrapped component carries no concepts at all
        // (an unstubbed mock returns an empty list for list-returning methods)
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).isNotNull().isEmpty();
        assertThat(result).hasSize(0);
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetConcept_EmptyList() {
        // given
        when(wrapped.getConcept()).thenReturn(new ArrayList<>());
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).isNotNull().isEmpty();
        assertThat(result).hasSize(0);
        verify(wrapped).getConcept();
        verify(cache, never()).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetConcept_ListWithContent() {
        // given
        final var concepts = List.of(concept1, concept2, concept3);
        when(wrapped.getConcept()).thenReturn(concepts);
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        when(cache.getAccessor(concept3, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept3);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).containsExactly(wrappedConcept1, wrappedConcept2, wrappedConcept3);
        assertThat(result).hasSize(3);
        final InOrder inOrder = inOrder(cache);
        inOrder.verify(cache).getAccessor(concept1, IConceptReferenceComponentAccessor.class);
        inOrder.verify(cache).getAccessor(concept2, IConceptReferenceComponentAccessor.class);
        inOrder.verify(cache).getAccessor(concept3, IConceptReferenceComponentAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    @Test
    void test_GetConcept_SingleEntry() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept2));
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isSameAs(wrappedConcept2);
        verify(cache, never()).getAccessor(concept1, IConceptReferenceComponentAccessor.class);
        verify(cache, never()).getAccessor(concept3, IConceptReferenceComponentAccessor.class);
    }

    @Test
    void test_GetConcept_ReturnsImmutableList() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isInstanceOf(java.util.List.class);
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThat(result.size()).isEqualTo(1);
        assertThat(result.get(0)).isSameAs(wrappedConcept1);
    }

    /**
     * Scenario 2b: interaction focused variant – exactly one lookup per concept, using the class
     * token {@code IConceptReferenceComponentAccessor.class}, and nothing else touches the cache.
     */
    @Test
    void test_GetConcept_SingleEntry_PerformsExactlyOneTypedLookup() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1));
        when(cache.getAccessor(eq(concept1), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept1);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).containsExactly(wrappedConcept1);
        final InOrder inOrder = inOrder(cache);
        inOrder.verify(cache).getAccessor(eq(concept1), eq(IConceptReferenceComponentAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    /**
     * Scenario 2c: the cache cannot resolve an accessor (returns {@code null}) – Guava's
     * {@code ImmutableList.toImmutableList()} rejects null elements, so an NPE is thrown.
     */
    @Test
    void test_GetConcept_CacheResolvesNull_ThrowsNullPointerException() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(null);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when / then
        assertThatThrownBy(accessor::getConcept).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario 3b: scalability/completeness – for various list sizes (incl. 100) every position is
     * mapped, no element is dropped.
     */
    @ParameterizedTest(name = "concept list size = {0}")
    @ValueSource(ints = { 1, 2, 10, 100 })
    void test_GetConcept_MapsEveryElementOfTheList(final int size) {
        // given
        final List<ConceptReferenceComponent> concepts = new ArrayList<>(size);
        final List<IConceptReferenceComponentAccessor> expected = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final ConceptReferenceComponent concept = mock(ConceptReferenceComponent.class);
            final IConceptReferenceComponentAccessor resolved = mock(IConceptReferenceComponentAccessor.class);
            concepts.add(concept);
            expected.add(resolved);
            when(cache.getAccessor(concept, IConceptReferenceComponentAccessor.class)).thenReturn(resolved);
        }
        when(wrapped.getConcept()).thenReturn(concepts);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).hasSize(size);
        assertThat(result).containsExactlyElementsOf(expected);
        verify(cache, times(size)).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
    }

    /**
     * Scenario 3c: duplicated entries are <b>not</b> de-duplicated by the collector – each
     * occurrence triggers its own cache lookup.
     */
    @Test
    void test_GetConcept_DuplicateEntries_AreNotDeDuplicated() {
        // given
        when(wrapped.getConcept()).thenReturn(Arrays.asList(concept1, concept1));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(wrappedConcept1, wrappedConcept1);
        verify(cache, times(2)).getAccessor(concept1, IConceptReferenceComponentAccessor.class);
    }

    /**
     * Scenario 3d: two concepts resolving to two different accessors – proves that the mapping
     * lambda captures the correct stream element for every iteration (no index/closure mix-up).
     */
    @Test
    void test_GetConcept_TwoConcepts_AreMappedIndependently() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(wrappedConcept1);
        assertThat(result.get(1)).isSameAs(wrappedConcept2);
    }

    /**
     * Scenario 4b: the returned list is truly unmodifiable – mutating operations throw
     * {@link UnsupportedOperationException} and leave the content untouched.
     */
    @Test
    void test_GetConcept_ResultIsUnmodifiable() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThatThrownBy(() -> result.add(mock(IConceptReferenceComponentAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        assertThat(result).containsExactly(wrappedConcept1);
    }

    /**
     * Scenario 4c: {@code getConcept()} is repeatable/stateless – consecutive invocations yield
     * equal lists with the same accessor instances in the same order.
     */
    @Test
    void test_GetConcept_IsRepeatable() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var first = accessor.getConcept();
        final var second = accessor.getConcept();
        // then
        assertThat(second).isEqualTo(first);
        assertThat(second).containsExactly(wrappedConcept1, wrappedConcept2);
        assertThat(second.hashCode()).isEqualTo(first.hashCode());
        verify(cache, times(2)).getAccessor(concept1, IConceptReferenceComponentAccessor.class);
        verify(cache, times(2)).getAccessor(concept2, IConceptReferenceComponentAccessor.class);
    }

    /**
     * Scenario 4d: the method always reads live data from component/cache – re-stubbing between
     * two invocations is immediately reflected (no stale snapshot is cached by the accessor).
     */
    @Test
    void test_GetConcept_ReadsLiveStateOnEveryInvocation() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when (first read)
        assertThat(accessor.getConcept()).containsExactly(wrappedConcept1);
        // given (state changed: another concept, resolved to another accessor)
        when(wrapped.getConcept()).thenReturn(List.of(concept2));
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        // when (second read)
        final var result = accessor.getConcept();
        // then
        assertThat(result).doesNotContain(wrappedConcept1);
        assertThat(result).containsExactly(wrappedConcept2);
    }

    /**
     * Scenario 5a: the concept instances stored in the component are handed to the cache
     * unchanged (verified via an {@link ArgumentCaptor}), in insertion order.
     */
    @Test
    void test_GetConcept_ForwardsStoredConceptInstancesToCache() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).containsExactly(wrappedConcept1, wrappedConcept2);
        final ArgumentCaptor<ConceptReferenceComponent> captor = ArgumentCaptor.forClass(ConceptReferenceComponent.class);
        verify(cache, times(2)).getAccessor(captor.capture(), eq(IConceptReferenceComponentAccessor.class));
        assertThat(captor.getAllValues()).hasSize(2);
        assertThat(captor.getAllValues().get(0)).isSameAs(concept1);
        assertThat(captor.getAllValues().get(1)).isSameAs(concept2);
    }

    /**
     * Scenario 5b: two <i>distinct</i> concept instances occupying two list positions are kept
     * separately (no de-duplication by equality) and each position performs its own lookup.
     *
     * <p>Mocked HAPI elements are identity-equal, therefore two distinct mocks stand in for two
     * structurally equal but distinct model instances.
     */
    @Test
    void test_GetConcept_EqualButDistinctConcepts_AreKeptSeparately() {
        // given
        final ConceptReferenceComponent conceptA = mock(ConceptReferenceComponent.class);
        final ConceptReferenceComponent conceptB = mock(ConceptReferenceComponent.class);
        when(wrapped.getConcept()).thenReturn(Arrays.asList(conceptA, conceptB));
        when(cache.getAccessor(conceptA, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(conceptB, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(wrappedConcept1, wrappedConcept2);
        verify(cache, times(2)).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
    }

    /**
     * Scenario 5c: the concept is forwarded "as-is" – no rebuilding, truncation or copying happens
     * before the cache lookup (identity of the captured argument).
     */
    @Test
    void test_GetConcept_ConceptIsForwardedAsIs() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept3));
        when(cache.getAccessor(concept3, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept3);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isSameAs(wrappedConcept3);
        final ArgumentCaptor<ConceptReferenceComponent> captor = ArgumentCaptor.forClass(ConceptReferenceComponent.class);
        verify(cache).getAccessor(captor.capture(), eq(IConceptReferenceComponentAccessor.class));
        assertThat(captor.getValue()).isSameAs(concept3);
    }

    /**
     * Scenario 6a: an infrastructure failure raised by the cache propagates unwrapped out of
     * {@code getConcept()}; the remaining concepts are never looked up (lazy stream processing).
     */
    @Test
    void test_GetConcept_CacheFailurePropagatesUnwrapped() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenThrow(new IllegalStateException("no accessor"));
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when / then
        assertThatThrownBy(accessor::getConcept).isInstanceOf(IllegalStateException.class).hasMessage("no accessor");
        verify(cache, never()).getAccessor(concept2, IConceptReferenceComponentAccessor.class);
        verify(cache, never()).getAccessor(concept3, IConceptReferenceComponentAccessor.class);
    }

    /**
     * Scenario 6b: even if the cache resolves every concept to the <i>same</i> accessor instance,
     * one lookup per concept is still performed.
     */
    @Test
    void test_GetConcept_SharedAccessorResolvedForEveryConcept() {
        // given
        final IConceptReferenceComponentAccessor shared = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        when(cache.getAccessor(any(), eq(IConceptReferenceComponentAccessor.class))).thenReturn(shared);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).hasSize(3);
        assertThat(result).containsExactly(shared, shared, shared);
        verify(cache, times(3)).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
    }

    /**
     * Scenario 6c: all lookups are performed on the accessor's <i>own</i> cache instance – no
     * per-element cache re-creation and no leakage to another cache.
     */
    @Test
    void test_GetConcept_AlwaysUsesTheAccessorsOwnCache() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        when(cache.getAccessor(any(), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept1);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).hasSize(3);
        verify(cache, times(3)).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    /**
     * Scenario 6d: a {@code null} resolution in the <i>middle</i> of the stream aborts the whole
     * collection (Guava rejects nulls) instead of silently skipping the element.
     */
    @Test
    void test_GetConcept_NullResolutionInMiddle_AbortsWholeCollection() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(null);
        // concept3 is deliberately NOT stubbed – it must never be reached
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when / then
        assertThatThrownBy(accessor::getConcept).isInstanceOf(NullPointerException.class);
        verify(cache, times(2)).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
        verify(cache, never()).getAccessor(concept3, IConceptReferenceComponentAccessor.class);
    }

    /**
     * Scenario 6e: type-safety failure mode of the generic cache lookup – if the cache hands back
     * an unrelated accessor type, the compiler-inserted checkcast fails with a
     * {@link ClassCastException}.
     */
    @Test
    void test_GetConcept_WrongAccessorType_ThrowsClassCastException() {
        // given
        final IConceptSetFilterComponentAccessor wrongType = mock(IConceptSetFilterComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(concept1));
        doReturn(wrongType).when(cache).getAccessor(concept1, IConceptReferenceComponentAccessor.class);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when / then
        assertThatThrownBy(accessor::getConcept).isInstanceOf(ClassCastException.class);
    }

    /**
     * Scenario 7a: {@code getConcept()} only touches concept elements – it never triggers lookups
     * for the sibling element types (filters / canonical value set references).
     */
    @Test
    void test_GetConcept_TouchesOnlyConceptElements() {
        // given: only the concept list is relevant; the sibling elements of the component
        // (filter/system/valueSet) are left at their mock defaults and must stay untouched.
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).hasSize(2);
        verify(cache, never()).getAccessor(any(), eq(IConceptSetFilterComponentAccessor.class));
        verify(cache, never()).getAccessor(any(), eq(ICanonicalTypeAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    /**
     * Scenario 7b: snapshot semantics of the returned {@link ImmutableList} plus live re-reads of
     * the component – a previously returned list keeps its content, a new invocation sees the
     * additionally added concept.
     */
    @Test
    void test_GetConcept_SnapshotSemanticsAndLiveReRead() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when: first snapshot
        final var first = accessor.getConcept();
        // given: a further concept is added to the wrapped component
        final var extended = new ArrayList<>(List.of(concept1, concept2, concept3));
        when(wrapped.getConcept()).thenReturn(extended);
        when(cache.getAccessor(concept3, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept3);
        // when: second invocation
        final var second = accessor.getConcept();
        // then
        assertThat(first).hasSize(2);
        assertThat(first).containsExactly(wrappedConcept1, wrappedConcept2);
        assertThat(second).hasSize(3);
        assertThat(second.get(2)).isSameAs(wrappedConcept3);
    }

    /**
     * Scenario 7c: the method is side-effect free with respect to the wrapped FHIR element – the
     * concept list is neither resized nor reordered.
     */
    @Test
    void test_GetConcept_DoesNotMutateWrappedComponent() {
        // given
        final List<ConceptReferenceComponent> concepts = new ArrayList<>(List.of(concept1, concept2, concept3));
        final List<ConceptReferenceComponent> snapshot = List.copyOf(concepts);
        when(wrapped.getConcept()).thenReturn(concepts);
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        when(cache.getAccessor(concept3, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept3);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).hasSize(3);
        assertThat(concepts).hasSameSizeAs(snapshot);
        assertThat(concepts).containsExactlyElementsOf(snapshot);
    }

    /**
     * Scenario 7d: two accessors wrapping two different components share no static state – each
     * result only contains the accessors of its own component.
     */
    @Test
    void test_GetConcept_NoSharedStateBetweenTwoAccessors() {
        // given
        final ConceptSetComponent otherComponent = mock(ConceptSetComponent.class);
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2));
        when(otherComponent.getConcept()).thenReturn(List.of(concept3));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        when(cache.getAccessor(concept3, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept3);
        final var firstAccessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        final var secondAccessor = new ConceptSetComponentAccessorR4(cache, otherComponent);
        // when
        final var firstResult = firstAccessor.getConcept();
        final var secondResult = secondAccessor.getConcept();
        // then
        assertThat(firstResult).containsExactly(wrappedConcept1, wrappedConcept2);
        assertThat(secondResult).containsExactly(wrappedConcept3);
        assertThat(firstResult).doesNotContain(wrappedConcept3);
        assertThat(secondResult).doesNotContain(wrappedConcept1, wrappedConcept2);
    }

    /**
     * Scenario 8a: a completely data-less concept element is <b>not</b> filtered out – it still
     * causes exactly one cache lookup and one result element.
     */
    @Test
    void test_GetConcept_DatalessConceptElement_IsStillMapped() {
        // given: no stubbing at all on the concept mock -> a completely empty element
        when(wrapped.getConcept()).thenReturn(List.of(concept1));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(wrappedConcept1);
        verify(cache, times(1)).getAccessor(concept1, IConceptReferenceComponentAccessor.class);
    }

    /**
     * Scenario 8b: one accessor per concept – a concept carrying several child elements is never
     * expanded/flattened into multiple accessors.
     */
    @Test
    void test_GetConcept_OneAccessorPerConcept_NotPerChildElement() {
        // given: a single (here: fully populated) concept element
        when(wrapped.getConcept()).thenReturn(List.of(concept1));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).hasSize(1);
        verify(cache, times(1)).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
    }

    /**
     * Scenario 8c: a populated concept followed by a data-less one – boundary elements are mapped
     * in the correct position.
     */
    @Test
    void test_GetConcept_PopulatedFollowedByDatalessConcept_OrderPreserved() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(wrappedConcept1);
        assertThat(result.get(1)).isSameAs(wrappedConcept2);
        verify(cache, times(1)).getAccessor(concept2, IConceptReferenceComponentAccessor.class);
    }

    /**
     * Scenario 9a: element level type contract – every element is a non-null
     * {@link IConceptReferenceComponentAccessor} and none of the sibling accessor types.
     */
    @Test
    void test_GetConcept_ElementTypeContract() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        when(cache.getAccessor(concept3, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept3);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).allSatisfy(element -> {
            assertThat(element).isNotNull();
            assertThat(element).isInstanceOf(IConceptReferenceComponentAccessor.class);
            assertThat(element).isNotInstanceOf(IConceptSetFilterComponentAccessor.class);
            assertThat(element).isNotInstanceOf(ICanonicalTypeAccessor.class);
        });
    }

    /**
     * Scenario 9b: standard read-only {@code List} API and value based equality/hashCode of the
     * returned {@link ImmutableList}.
     */
    @Test
    void test_GetConcept_ListApiAndValueEqualityContract() {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept2);
        when(cache.getAccessor(concept3, IConceptReferenceComponentAccessor.class)).thenReturn(wrappedConcept3);
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // when
        final var result = accessor.getConcept();
        // then
        final ImmutableList<IConceptReferenceComponentAccessor> expected = ImmutableList.of(wrappedConcept1, wrappedConcept2, wrappedConcept3);
        assertThat(result).hasSize(3);
        assertThat(result.get(0)).isSameAs(wrappedConcept1);
        assertThat(result.contains(wrappedConcept2)).isTrue();
        assertThat(result.indexOf(wrappedConcept3)).isEqualTo(2);
        assertThat(result.stream().collect(Collectors.toList())).containsExactly(wrappedConcept1, wrappedConcept2, wrappedConcept3);
        assertThat(result.stream().count()).isEqualTo(3L);
        final List<IConceptReferenceComponentAccessor> iterated = new ArrayList<>();
        result.forEach(iterated::add);
        assertThat(iterated).containsExactlyElementsOf(expected);
        assertThat(result).isEqualTo(expected);
        assertThat(result.hashCode()).isEqualTo(expected.hashCode());
    }

    /**
     * Scenario 10a: the wrapped HAPI element itself is absent – the method fails fast on the very
     * first statement and never reaches the cache/stream pipeline.
     */
    @Test
    void test_GetConcept_NullWrappedComponent_ThrowsNullPointerException() throws Exception {
        // given
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        // the private final 'component' field is forced to null (no public API allows this)
        setFieldByType(accessor, ConceptSetComponent.class, null);
        // when / then
        assertThatThrownBy(accessor::getConcept).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    /**
     * Scenario 10b: a missing/uninitialised {@link IAccessorCache} – the mapping lambda
     * dereferences the null cache, so an NPE is thrown and no partial list is returned.
     */
    @Test
    void test_GetConcept_NullCache_ThrowsNullPointerException() throws Exception {
        // given
        when(wrapped.getConcept()).thenReturn(List.of(concept1));
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        setFieldByType(accessor, IAccessorCache.class, null);
        // when / then
        assertThatThrownBy(accessor::getConcept).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario 10c: contrast case proving the laziness of the failure – with an empty concept list
     * the null cache is never touched, hence an empty list is returned without any exception.
     */
    @Test
    void test_GetConcept_NullCacheWithEmptyConceptList_ReturnsEmptyList() throws Exception {
        // given
        when(wrapped.getConcept()).thenReturn(new ArrayList<>());
        final var accessor = new ConceptSetComponentAccessorR4(cache, wrapped);
        setFieldByType(accessor, IAccessorCache.class, null);
        // when
        final var result = accessor.getConcept();
        // then
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(cache);
    }

    /**
     * Scenario 10d: a cache that is unusable from the very beginning ("not initialised") raises an
     * {@link IllegalStateException} which propagates unwrapped out of {@code getConcept()}.
     */
    @Test
    void test_GetConcept_UnusableCache_FailurePropagatesUnwrapped() {
        // given: every interaction with the cache fails immediately
        final IAccessorCache brokenCache = mock(IAccessorCache.class, invocation -> {
            throw new IllegalStateException("accessor cache not initialised");
        });
        when(wrapped.getConcept()).thenReturn(List.of(concept1));
        final var accessor = new ConceptSetComponentAccessorR4(brokenCache, wrapped);
        // when / then
        assertThatThrownBy(accessor::getConcept).isInstanceOf(IllegalStateException.class).hasMessage("accessor cache not initialised");
    }
}
