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
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.mockito.Mockito.atLeastOnce;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ConceptSetComponentAccessorR5_getConcept_Test {

    /**
     * The wrapped (mocked) FHIR R5 element.
     */
    private ConceptSetComponent wrappedComponent;

    /**
     * The mocked accessor cache / factory used to resolve nested accessors.
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ConceptSetComponentAccessorR5 testee;

    /**
     * Mocked nested concept components.
     */
    private ConceptReferenceComponent concept1;

    private ConceptReferenceComponent concept2;

    private ConceptReferenceComponent concept3;

    /**
     * Mocked accessors returned by the cache for the nested concepts.
     */
    private IConceptReferenceComponentAccessor wrappedConcept1;

    private IConceptReferenceComponentAccessor wrappedConcept2;

    private IConceptReferenceComponentAccessor wrappedConcept3;

    @BeforeEach
    void setupBeforeEach() {
        this.wrappedComponent = mock(ConceptSetComponent.class);
        this.cache = mock(IAccessorCache.class);
        this.concept1 = mock(ConceptReferenceComponent.class);
        this.concept2 = mock(ConceptReferenceComponent.class);
        this.concept3 = mock(ConceptReferenceComponent.class);
        this.wrappedConcept1 = mock(IConceptReferenceComponentAccessor.class);
        this.wrappedConcept2 = mock(IConceptReferenceComponentAccessor.class);
        this.wrappedConcept3 = mock(IConceptReferenceComponentAccessor.class);
        // Given: a freshly instantiated accessor wrapping the mocked component.
        this.testee = new ConceptSetComponentAccessorR5(this.cache, this.wrappedComponent);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the references so that no mock survives a test case.
        this.testee = null;
        this.cache = null;
        this.wrappedComponent = null;
        this.concept1 = null;
        this.concept2 = null;
        this.concept3 = null;
        this.wrappedConcept1 = null;
        this.wrappedConcept2 = null;
        this.wrappedConcept3 = null;
    }

    /**
     * Creates a "real" (non mocked) FHIR concept carrying the given display text, e.g.
     * {@code display = 'Aspirin'} / {@code code = C999928}. Real objects are required whenever
     * structural (value) equality of the FHIR model matters.
     */
    private static ConceptReferenceComponent newConcept(final String display) {
        final ConceptReferenceComponent concept = new ConceptReferenceComponent();
        concept.setDisplay(display);
        return concept;
    }

    /**
     * Replaces the privately stored {@link ConceptSetComponent} of the given accessor.
     *
     * <p>This is only used to build the defensive "null component" scenario; the focal method
     * itself is still exercised exclusively through its public API.</p>
     */
    private static void overrideWrappedComponent(final ConceptSetComponentAccessorR5 accessor, final ConceptSetComponent component) throws ReflectiveOperationException {
        final Field field = ConceptSetComponentAccessorR5.class.getDeclaredField("component");
        field.setAccessible(true);
        field.set(accessor, component);
    }

    /**
     * All possible orderings of three source concepts (indices into the concept array).
     */
    static Stream<Arguments> sourceOrderPermutations() {
        return Stream.of(Arguments.of(List.of(0, 1, 2)), Arguments.of(List.of(0, 2, 1)), Arguments.of(List.of(1, 0, 2)), Arguments.of(List.of(1, 2, 0)), Arguments.of(List.of(2, 0, 1)), Arguments.of(List.of(2, 1, 0)));
    }

    /**
     * Duplicate / repeated concept reference scenarios.
     */
    static Stream<Arguments> duplicateConceptScenarios() {
        return Stream.of(Arguments.of("the very same instance added twice", Boolean.TRUE), Arguments.of("two distinct but structurally equal concepts", Boolean.FALSE));
    }

    @Test
    void test_GetConcept_NoList() {
        // Given
        when(wrappedComponent.hasConcept()).thenReturn(false);
        when(wrappedComponent.getConcept()).thenReturn(List.of());
        // When
        final ImmutableList<IConceptReferenceComponentAccessor> result = testee.getConcept();
        // Then
        assertThat(result).isNotNull().isEmpty();
        verify(cache, never()).getAccessor(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.<Class<IConceptReferenceComponentAccessor>>any());
    }

    @Test
    void test_GetConcept_EmptyList() {
        // Given
        when(wrappedComponent.hasConcept()).thenReturn(true);
        when(wrappedComponent.getConcept()).thenReturn(List.of());
        // When
        final ImmutableList<IConceptReferenceComponentAccessor> result = testee.getConcept();
        // Then
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetConcept_ListWithContent() {
        // Given
        when(wrappedComponent.hasConcept()).thenReturn(true);
        when(wrappedComponent.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        when(cache.getAccessor(same(concept1), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept1);
        when(cache.getAccessor(same(concept2), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept2);
        when(cache.getAccessor(same(concept3), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept3);
        // When
        final ImmutableList<IConceptReferenceComponentAccessor> result = testee.getConcept();
        // Then
        assertThat(result).isNotNull().hasSize(3).containsExactly(wrappedConcept1, wrappedConcept2, wrappedConcept3);
        verify(cache, times(1)).getAccessor(same(concept1), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class));
        verify(cache, times(1)).getAccessor(same(concept2), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class));
        verify(cache, times(1)).getAccessor(same(concept3), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    void test_GetConcept_SingleElement() {
        // Given
        when(wrappedComponent.hasConcept()).thenReturn(true);
        when(wrappedComponent.getConcept()).thenReturn(List.of(concept1));
        when(cache.getAccessor(same(concept1), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept1);
        // When
        final ImmutableList<IConceptReferenceComponentAccessor> result = testee.getConcept();
        // Then
        assertThat(result).containsExactly(wrappedConcept1);
        verify(cache, times(1)).getAccessor(same(concept1), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class));
        verify(cache, never()).getAccessor(same(concept2), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    void test_GetConcept_PreservesOrderAndIsImmutable() {
        // Given
        when(wrappedComponent.hasConcept()).thenReturn(true);
        when(wrappedComponent.getConcept()).thenReturn(List.of(concept3, concept1, concept2));
        when(cache.getAccessor(same(concept1), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept1);
        when(cache.getAccessor(same(concept2), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept2);
        when(cache.getAccessor(same(concept3), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept3);
        // When
        final ImmutableList<IConceptReferenceComponentAccessor> result = testee.getConcept();
        // Then
        assertThat(result).containsExactly(wrappedConcept3, wrappedConcept1, wrappedConcept2);
        assertThat(result).isInstanceOf(ImmutableList.class);
    }

    @Test
    void test_GetConcept_IsRepeatable() {
        // Given
        when(wrappedComponent.hasConcept()).thenReturn(true);
        when(wrappedComponent.getConcept()).thenReturn(List.of(concept1));
        when(cache.getAccessor(same(concept1), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept1);
        // When
        final ImmutableList<IConceptReferenceComponentAccessor> first = testee.getConcept();
        final ImmutableList<IConceptReferenceComponentAccessor> second = testee.getConcept();
        // Then
        assertThat(first).isEqualTo(second);
        verify(cache, times(2)).getAccessor(same(concept1), org.mockito.ArgumentMatchers.eq(IConceptReferenceComponentAccessor.class));
    }

    /**
     * A {@link ConceptSetComponent} whose {@code concept} list was never populated must yield an
     * empty (never {@code null}) immutable list, and repeated invocations must stay stateless.
     */
    @Test
    void test_GetConcept_EmptyConceptCollection() {
        // --- Case 1: no concepts at all ------------------------------------------------
        // Given
        when(wrappedComponent.hasConcept()).thenReturn(false);
        when(wrappedComponent.getConcept()).thenReturn(List.of());
        // When
        final ImmutableList<IConceptReferenceComponentAccessor> result = testee.getConcept();
        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).hasSize(0);
        // The stream short-circuits -> the accessor cache is never consulted.
        verifyNoInteractions(cache);
        // --- Case 2: idempotency / statelessness ----------------------------------------
        // When: the very same call is repeated
        final ImmutableList<IConceptReferenceComponentAccessor> first = testee.getConcept();
        final ImmutableList<IConceptReferenceComponentAccessor> second = testee.getConcept();
        // Then: consistently empty and equal, and the wrapped component is only read
        assertThat(first).isEmpty();
        assertThat(second).isEmpty();
        assertThat(first).isEqualTo(second);
        verify(wrappedComponent, times(3)).getConcept();
        verifyNoMoreInteractions(wrappedComponent);
        verifyNoInteractions(cache);
    }

    /**
     * A component holding exactly one {@link ConceptReferenceComponent} (e.g. display='Aspirin',
     * code=C999928) is mapped to exactly one {@link IConceptReferenceComponentAccessor}.
     */
    @Test
    void test_GetConcept_SingleConceptMapping() {
        // Given
        when(wrappedComponent.hasConcept()).thenReturn(true);
        when(wrappedComponent.getConcept()).thenReturn(List.of(concept1));
        when(cache.getAccessor(same(concept1), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept1);
        // When
        final ImmutableList<IConceptReferenceComponentAccessor> result = testee.getConcept();
        // Then: size 1 and the cached accessor is handed out (identity preserved)
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isSameAs(wrappedConcept1);
        // Interaction: exactly one lookup requesting the correct accessor interface type
        verify(cache, times(1)).getAccessor(same(concept1), eq(IConceptReferenceComponentAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    /**
     * Three concepts are mapped one-to-one, in source order, and every produced element is a
     * properly typed, non-null accessor.
     */
    @Test
    void test_GetConcept_MultipleConceptsMappingAndOrdering() {
        // Given
        when(wrappedComponent.hasConcept()).thenReturn(true);
        when(wrappedComponent.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        when(cache.getAccessor(same(concept1), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept1);
        when(cache.getAccessor(same(concept2), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept2);
        when(cache.getAccessor(same(concept3), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept3);
        // When
        final ImmutableList<IConceptReferenceComponentAccessor> result = testee.getConcept();
        // Then: size + relative ordering mirror the source list
        assertThat(result).hasSize(3);
        assertThat(result).containsExactly(wrappedConcept1, wrappedConcept2, wrappedConcept3);
        // Type safety: no null placeholders, every element is a valid accessor implementation
        assertThat(result).doesNotContainNull();
        for (final IConceptReferenceComponentAccessor element : result) {
            assertThat(element).isInstanceOf(IConceptReferenceComponentAccessor.class);
        }
        // Exactly one cache query per concept - nothing skipped, duplicated or reordered
        verify(cache, times(1)).getAccessor(same(concept1), eq(IConceptReferenceComponentAccessor.class));
        verify(cache, times(1)).getAccessor(same(concept2), eq(IConceptReferenceComponentAccessor.class));
        verify(cache, times(1)).getAccessor(same(concept3), eq(IConceptReferenceComponentAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    /**
     * Ordering robustness: for every permutation of the source concepts the resulting accessor
     * list keeps the exact relative order of the source.
     */
    @ParameterizedTest(name = "[{index}] source order = {0}")
    @MethodSource("sourceOrderPermutations")
    void test_GetConcept_MultipleConcepts_PreservesSourceOrder(final List<Integer> sourceOrder) {
        // Given
        final ConceptReferenceComponent[] concepts = { concept1, concept2, concept3 };
        final IConceptReferenceComponentAccessor[] accessors = { wrappedConcept1, wrappedConcept2, wrappedConcept3 };
        final List<ConceptReferenceComponent> source = sourceOrder.stream().map(index -> concepts[index]).collect(Collectors.toList());
        when(wrappedComponent.getConcept()).thenReturn(source);
        for (int i = 0; i < concepts.length; i++) {
            when(cache.getAccessor(same(concepts[i]), eq(IConceptReferenceComponentAccessor.class))).thenReturn(accessors[i]);
        }
        // When
        final ImmutableList<IConceptReferenceComponentAccessor> result = testee.getConcept();
        // Then
        assertThat(result).hasSize(3);
        for (int i = 0; i < sourceOrder.size(); i++) {
            assertThat(result.get(i)).isSameAs(accessors[sourceOrder.get(i)]);
        }
        verify(cache, times(3)).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    /**
     * The collected result is an {@link ImmutableList}: callers cannot mutate it, and the
     * accessor re-evaluates the source component on every invocation (no stale caching).
     */
    @Test
    void test_GetConcept_ImmutabilityContract() {
        // Given
        when(wrappedComponent.getConcept()).thenReturn(List.of(concept1, concept2));
        when(cache.getAccessor(same(concept1), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept1);
        when(cache.getAccessor(same(concept2), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept2);
        // When
        final ImmutableList<IConceptReferenceComponentAccessor> result = testee.getConcept();
        // Then: every mutating operation is rejected
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> result.add(wrappedConcept3)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(wrappedConcept1)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, wrappedConcept3)).isInstanceOf(UnsupportedOperationException.class);
        // The content stayed untouched by the failed mutation attempts
        assertThat(result).containsExactly(wrappedConcept1, wrappedConcept2);
        // --- second case: the source component changes between two invocations ----------
        // Given: the first call sees one concept, subsequent calls see three
        when(wrappedComponent.getConcept()).thenReturn(List.of(concept1), List.of(concept1, concept2, concept3));
        when(cache.getAccessor(same(concept3), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept3);
        // When
        final ImmutableList<IConceptReferenceComponentAccessor> snapshotBeforeChange = testee.getConcept();
        final ImmutableList<IConceptReferenceComponentAccessor> snapshotAfterChange = testee.getConcept();
        // Then: no stale caching - each call reflects the current component content and is immutable
        assertThat(snapshotBeforeChange).containsExactly(wrappedConcept1);
        assertThat(snapshotAfterChange).containsExactly(wrappedConcept1, wrappedConcept2, wrappedConcept3);
        assertThatThrownBy(() -> snapshotAfterChange.add(wrappedConcept3)).isInstanceOf(UnsupportedOperationException.class);
    }

    /**
     * The method performs no null guarding and no error handling: missing components, a null
     * concept collection and cache failures all surface to the caller.
     */
    @Test
    void test_GetConcept_DefensiveScenarios() throws Exception {
        // --- Case 1: the wrapped component is null --------------------------------------
        // Given
        final ConceptSetComponentAccessorR5 accessorWithoutComponent = new ConceptSetComponentAccessorR5(cache, wrappedComponent);
        overrideWrappedComponent(accessorWithoutComponent, null);
        // When / Then: fail fast with NullPointerException
        assertThatThrownBy(accessorWithoutComponent::getConcept).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
        // --- Case 2: the wrapped component reports a null concept collection ------------
        // Given (simulates a mocked/uninitialized HAPI model)
        when(wrappedComponent.getConcept()).thenReturn(null);
        // When / Then: the stream() call on null fails with NullPointerException
        assertThatThrownBy(() -> testee.getConcept()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
        // --- Case 3: the accessor cache raises an exception -----------------------------
        // Given
        when(wrappedComponent.getConcept()).thenReturn(Arrays.asList(concept1, concept2));
        when(cache.getAccessor(same(concept1), eq(IConceptReferenceComponentAccessor.class))).thenThrow(new IllegalArgumentException("no accessor registered for the given resource"));
        // When / Then: the error is propagated - nothing is silently filtered away
        assertThatThrownBy(() -> testee.getConcept()).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("no accessor registered");
        verify(cache, times(1)).getAccessor(same(concept1), eq(IConceptReferenceComponentAccessor.class));
        verify(cache, never()).getAccessor(same(concept2), eq(IConceptReferenceComponentAccessor.class));
    }

    /**
     * The mapping pipeline preserves multiplicity: neither identical instances nor
     * structurally equal (but distinct) instances are collapsed.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("duplicateConceptScenarios")
    void test_GetConcept_DuplicateConceptReferences(final String scenario, final boolean sameInstanceTwice) {
        // Given: dedicated collaborators so that every scenario starts from a clean slate
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final ConceptSetComponent localComponent = mock(ConceptSetComponent.class);
        final ConceptSetComponentAccessorR5 localTestee = new ConceptSetComponentAccessorR5(localCache, localComponent);
        final IConceptReferenceComponentAccessor accessorA = mock(IConceptReferenceComponentAccessor.class);
        final IConceptReferenceComponentAccessor accessorB = mock(IConceptReferenceComponentAccessor.class);
        final ConceptReferenceComponent conceptFirst;
        final ConceptReferenceComponent conceptSecond;
        if (sameInstanceTwice) {
            // Scenario A: the very same object appears twice in the source list
            conceptFirst = mock(ConceptReferenceComponent.class);
            conceptSecond = conceptFirst;
            when(localCache.getAccessor(same(conceptFirst), eq(IConceptReferenceComponentAccessor.class))).thenReturn(accessorA);
        } else {
            // Scenario B: two distinct objects carrying identical content (display='Aspirin')
            conceptFirst = newConcept("Aspirin");
            conceptSecond = newConcept("Aspirin");
            when(localCache.getAccessor(same(conceptFirst), eq(IConceptReferenceComponentAccessor.class))).thenReturn(accessorA);
            when(localCache.getAccessor(same(conceptSecond), eq(IConceptReferenceComponentAccessor.class))).thenReturn(accessorB);
        }
        when(localComponent.getConcept()).thenReturn(Arrays.asList(conceptFirst, conceptSecond));
        // When
        final ImmutableList<IConceptReferenceComponentAccessor> result = localTestee.getConcept();
        // Then: cardinality always mirrors the source list - no de-duplication
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        verify(localCache, times(2)).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
        verifyNoMoreInteractions(localCache);
        if (sameInstanceTwice) {
            // The memoizing cache hands back the same accessor for the repeated instance
            assertThat(result.get(0)).isSameAs(result.get(1));
            assertThat(result.get(0)).isSameAs(accessorA);
        } else {
            // Precondition: distinct objects that are structurally equal ...
            assertThat(conceptFirst).isNotSameAs(conceptSecond);
            assertThat(conceptFirst).isEqualTo(conceptSecond);
            // ... yet both mapped accessors are present
            assertThat(result).containsExactly(accessorA, accessorB);
        }
    }

    /**
     * {@code ImmutableList.toImmutableList()} rejects null elements: an unresolvable concept
     * invalidates the whole result instead of yielding a shorter/partially filled list.
     */
    @Test
    void test_GetConcept_CacheResolvesConceptToNull() {
        // --- Case 1: the only concept cannot be resolved --------------------------------
        // Given
        when(wrappedComponent.getConcept()).thenReturn(List.of(concept1));
        when(cache.getAccessor(same(concept1), eq(IConceptReferenceComponentAccessor.class))).thenReturn(null);
        // When / Then: fail fast with NullPointerException
        assertThatThrownBy(() -> testee.getConcept()).isInstanceOf(NullPointerException.class);
        verify(cache, times(1)).getAccessor(same(concept1), eq(IConceptReferenceComponentAccessor.class));
        // --- Case 2: a concept in the middle cannot be resolved -------------------------
        // Given: dedicated collaborators for a clean verification scope
        final IAccessorCache middleCache = mock(IAccessorCache.class);
        final ConceptSetComponent middleComponent = mock(ConceptSetComponent.class);
        final ConceptSetComponentAccessorR5 middleTestee = new ConceptSetComponentAccessorR5(middleCache, middleComponent);
        when(middleComponent.getConcept()).thenReturn(Arrays.asList(concept1, concept2, concept3));
        when(middleCache.getAccessor(same(concept1), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept1);
        when(middleCache.getAccessor(same(concept2), eq(IConceptReferenceComponentAccessor.class))).thenReturn(null);
        when(middleCache.getAccessor(same(concept3), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept3);
        // When / Then: the whole result is discarded - no partially populated list escapes
        assertThatThrownBy(middleTestee::getConcept).isInstanceOf(NullPointerException.class);
        verify(middleCache, atLeastOnce()).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
        // --- Case 3: the last concept cannot be resolved --------------------------------
        // Given
        final IAccessorCache tailCache = mock(IAccessorCache.class);
        final ConceptSetComponent tailComponent = mock(ConceptSetComponent.class);
        final ConceptSetComponentAccessorR5 tailTestee = new ConceptSetComponentAccessorR5(tailCache, tailComponent);
        when(tailComponent.getConcept()).thenReturn(Arrays.asList(concept1, concept2, concept3));
        when(tailCache.getAccessor(same(concept1), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept1);
        when(tailCache.getAccessor(same(concept2), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept2);
        when(tailCache.getAccessor(same(concept3), eq(IConceptReferenceComponentAccessor.class))).thenReturn(null);
        // When / Then: all three concepts were mapped before the terminal collect failed
        assertThatThrownBy(tailTestee::getConcept).isInstanceOf(NullPointerException.class);
        verify(tailCache, times(3)).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
        verifyNoMoreInteractions(tailCache);
    }
}
