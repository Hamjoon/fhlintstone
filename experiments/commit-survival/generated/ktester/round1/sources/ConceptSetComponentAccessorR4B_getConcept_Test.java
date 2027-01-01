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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ConceptSetComponentAccessorR4B_getConcept_Test {

    /**
     * Mock of the wrapped HAPI object.
     */
    private static ConceptSetComponent wrapped;

    /**
     * Mock of the accessor cache (accessor factory).
     */
    private static IAccessorCache cache;

    /**
     * The object under test.
     */
    private ConceptSetComponentAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        wrapped = mock(ConceptSetComponent.class);
        cache = mock(IAccessorCache.class);
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        cache = null;
        wrapped = null;
    }

    /**
     * Creates {@code count} distinct (mocked) FHIR concept references.
     */
    private static List<ConceptReferenceComponent> newConcepts(final int count) {
        final List<ConceptReferenceComponent> concepts = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            concepts.add(mock(ConceptReferenceComponent.class));
        }
        return concepts;
    }

    /**
     * Stubs the accessor cache so that every given concept resolves to its own accessor mock and
     * returns those accessors in the same order.
     */
    private static List<IConceptReferenceComponentAccessor> stubAccessorsFor(final List<ConceptReferenceComponent> concepts) {
        final List<IConceptReferenceComponentAccessor> accessors = new ArrayList<>(concepts.size());
        for (final ConceptReferenceComponent concept : concepts) {
            final IConceptReferenceComponentAccessor accessorMock = mock(IConceptReferenceComponentAccessor.class);
            accessors.add(accessorMock);
            when(cache.getAccessor(same(concept), eq(IConceptReferenceComponentAccessor.class))).thenReturn(accessorMock);
        }
        return accessors;
    }

    @Test
    @DisplayName("getConcept() returns an empty list if there is no concept")
    void test_GetConcept_NoList() {
        when(wrapped.getConcept()).thenReturn(List.of());
        final ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getConcept() returns an empty list if the wrapped element reports no concept")
    void test_GetConcept_HasNoConcept() {
        when(wrapped.hasConcept()).thenReturn(false);
        when(wrapped.getConcept()).thenReturn(List.of());
        assertThat(accessor.getConcept()).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getConcept() wraps every concept reference found")
    void test_GetConcept_ListWithContent() {
        final ConceptReferenceComponent concept1 = mock(ConceptReferenceComponent.class);
        final ConceptReferenceComponent concept2 = mock(ConceptReferenceComponent.class);
        final ConceptReferenceComponent concept3 = mock(ConceptReferenceComponent.class);
        final IConceptReferenceComponentAccessor wrappedConcept1 = mock(IConceptReferenceComponentAccessor.class);
        final IConceptReferenceComponentAccessor wrappedConcept2 = mock(IConceptReferenceComponentAccessor.class);
        final IConceptReferenceComponentAccessor wrappedConcept3 = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.hasConcept()).thenReturn(true);
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        when(cache.getAccessor(same(concept1), same(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept1);
        when(cache.getAccessor(same(concept2), same(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept2);
        when(cache.getAccessor(same(concept3), same(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept3);
        final ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        assertThat(result).containsExactly(wrappedConcept1, wrappedConcept2, wrappedConcept3);
        assertThat(result).hasSize(3);
        verify(cache).getAccessor(same(concept1), same(IConceptReferenceComponentAccessor.class));
        verify(cache).getAccessor(same(concept2), same(IConceptReferenceComponentAccessor.class));
        verify(cache).getAccessor(same(concept3), same(IConceptReferenceComponentAccessor.class));
    }

    @Test
    @DisplayName("getConcept() preserves the order of the wrapped concepts")
    void test_GetConcept_PreservesOrder() {
        final ConceptReferenceComponent first = mock(ConceptReferenceComponent.class);
        final ConceptReferenceComponent second = mock(ConceptReferenceComponent.class);
        final IConceptReferenceComponentAccessor wrappedFirst = mock(IConceptReferenceComponentAccessor.class);
        final IConceptReferenceComponentAccessor wrappedSecond = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(first, second));
        when(cache.getAccessor(same(first), same(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedFirst);
        when(cache.getAccessor(same(second), same(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedSecond);
        assertThat(accessor.getConcept()).containsExactly(wrappedFirst, wrappedSecond);
    }

    @Test
    @DisplayName("getConcept() handles a single concept correctly")
    void test_GetConcept_SingleElement() {
        final ConceptReferenceComponent concept = mock(ConceptReferenceComponent.class);
        final IConceptReferenceComponentAccessor wrappedConcept = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(concept));
        when(cache.getAccessor(same(concept), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept);
        final ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(IConceptReferenceComponentAccessor.class).isSameAs(wrappedConcept);
    }

    @Test
    @DisplayName("getConcept() returns an immutable list")
    void test_GetConcept_ResultIsImmutable() {
        final ConceptReferenceComponent concept = mock(ConceptReferenceComponent.class);
        final IConceptReferenceComponentAccessor wrappedConcept = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(concept));
        when(cache.getAccessor(same(concept), same(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept);
        final ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        assertDoesNotThrow(() -> result.contains(wrappedConcept));
        assertThatThrownBy(() -> result.add(mock(IConceptReferenceComponentAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("getConcept() throws NullPointerException when the cache hands out a null accessor")
    void test_GetConcept_CacheReturnsNull_PropagatesNullPointerException() {
        // Arrange: one concept that cannot be resolved (an unstubbed mock returns null by default).
        final ConceptReferenceComponent concept = mock(ConceptReferenceComponent.class);
        when(wrapped.getConcept()).thenReturn(List.of(concept));
        // Act & Assert: ImmutableList.toImmutableList() rejects null elements.
        assertThatThrownBy(() -> accessor.getConcept()).isInstanceOf(NullPointerException.class);
        verify(cache).getAccessor(same(concept), eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    @DisplayName("getConcept() throws NullPointerException when the wrapped FHIR component is absent")
    void test_GetConcept_MissingComponent_ThrowsNullPointerException() throws Exception {
        // Arrange: detach the backing element (the private field is only reachable via reflection).
        final Field componentField = ConceptSetComponentAccessorR4B.class.getDeclaredField("component");
        componentField.setAccessible(true);
        componentField.set(accessor, null);
        // Act & Assert: the method needs the component to read the concept list.
        assertThatThrownBy(() -> accessor.getConcept()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getConcept() lets cache failures propagate unchanged (no partial list is returned)")
    void test_GetConcept_CacheThrowsRuntimeException_PropagatesUnchanged() {
        // Arrange: the first concept resolves fine, the second lookup blows up.
        final ConceptReferenceComponent first = mock(ConceptReferenceComponent.class);
        final ConceptReferenceComponent failing = mock(ConceptReferenceComponent.class);
        when(wrapped.getConcept()).thenReturn(Arrays.asList(first, failing));
        when(cache.getAccessor(same(first), eq(IConceptReferenceComponentAccessor.class))).thenReturn(mock(IConceptReferenceComponentAccessor.class));
        when(cache.getAccessor(same(failing), eq(IConceptReferenceComponentAccessor.class))).thenThrow(new IllegalArgumentException("No accessor registered for this type"));
        // Act & Assert: the stream pipeline must not swallow the exception.
        assertThatThrownBy(() -> accessor.getConcept()).isInstanceOf(IllegalArgumentException.class).hasMessage("No accessor registered for this type");
    }

    @Test
    @DisplayName("getConcept() keeps returning an empty list on repeated invocations")
    void test_GetConcept_EmptyListOnRepeatedInvocation() {
        when(wrapped.getConcept()).thenReturn(List.of());
        final ImmutableList<IConceptReferenceComponentAccessor> first = accessor.getConcept();
        final ImmutableList<IConceptReferenceComponentAccessor> second = accessor.getConcept();
        // Repeated calls stay consistent; the accessor never shares/mutates state.
        assertThat(first).isEmpty();
        assertThat(second).isEmpty();
        assertThat(second).isEqualTo(first);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getConcept() asks the cache exactly once, with the very same concept instance")
    void test_GetConcept_SingleElement_CacheQueriedOnceWithOriginalInstance() {
        final ConceptReferenceComponent concept = mock(ConceptReferenceComponent.class);
        final IConceptReferenceComponentAccessor wrappedConcept = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(concept));
        when(cache.getAccessor(same(concept), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept);
        accessor.getConcept();
        // The original FHIR object (not a copy) and the correct accessor interface are forwarded.
        verify(cache, times(1)).getAccessor(same(concept), eq(IConceptReferenceComponentAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    @ParameterizedTest(name = "with {0} concept(s)")
    @ValueSource(ints = { 1, 2, 3, 5 })
    @DisplayName("getConcept() maps every concept and queries the cache exactly once per concept")
    void test_GetConcept_MultipleConcepts_SizeOrderAndLookupCount(final int conceptCount) {
        // Arrange
        final List<ConceptReferenceComponent> concepts = newConcepts(conceptCount);
        final List<IConceptReferenceComponentAccessor> expectedAccessors = stubAccessorsFor(concepts);
        when(wrapped.getConcept()).thenReturn(concepts);
        // Act
        final ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        // Assert: same size, same encounter order, exactly N lookups
        assertThat(result).hasSize(conceptCount);
        assertThat(result).containsExactlyElementsOf(expectedAccessors);
        verify(cache, times(conceptCount)).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    @DisplayName("getConcept() preserves duplicate concept entries (no de-duplication)")
    void test_GetConcept_DuplicateConcepts_AreNotCollapsed() {
        final ConceptReferenceComponent duplicate = mock(ConceptReferenceComponent.class);
        final IConceptReferenceComponentAccessor wrappedDuplicate = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(Arrays.asList(duplicate, duplicate, duplicate));
        when(cache.getAccessor(same(duplicate), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedDuplicate);
        final ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        assertThat(result).hasSize(3);
        assertThat(result).containsExactly(wrappedDuplicate, wrappedDuplicate, wrappedDuplicate);
        verify(cache, times(3)).getAccessor(same(duplicate), eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    @DisplayName("getConcept() is not influenced by optional child elements of the concepts")
    void test_GetConcept_ConceptsOnlyWithMandatoryData() {
        // Arrange: a bare concept (all optional fields null / empty extension list) and a populated one.
        final ConceptReferenceComponent bare = new ConceptReferenceComponent();
        final ConceptReferenceComponent populated = new ConceptReferenceComponent().setDisplay("Some display");
        final IConceptReferenceComponentAccessor bareAccessor = mock(IConceptReferenceComponentAccessor.class);
        final IConceptReferenceComponentAccessor populatedAccessor = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(Arrays.asList(bare, populated));
        when(cache.getAccessor(same(bare), eq(IConceptReferenceComponentAccessor.class))).thenReturn(bareAccessor);
        when(cache.getAccessor(same(populated), eq(IConceptReferenceComponentAccessor.class))).thenReturn(populatedAccessor);
        // Act
        final ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        // Assert: null-valued sub-elements neither break nor change the mapping.
        assertThat(result).hasSize(2).containsExactly(bareAccessor, populatedAccessor);
    }

    @Test
    @DisplayName("getConcept() does not silently filter null entries out of the concept list")
    void test_GetConcept_NullElementInsideConceptList() {
        final ConceptReferenceComponent concept = mock(ConceptReferenceComponent.class);
        final IConceptReferenceComponentAccessor wrappedConcept = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(Arrays.asList(concept, null));
        when(cache.getAccessor(same(concept), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept);
        // Act & Assert: the unresolved null entry reaches the collector, which rejects it.
        assertThatThrownBy(() -> accessor.getConcept()).isInstanceOf(NullPointerException.class);
        // Both entries were handed to the cache: nothing was filtered away beforehand.
        verify(cache, times(2)).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    @DisplayName("getConcept() returns equivalent but independent lists on repeated invocation")
    void test_GetConcept_RepeatedInvocation_ReturnsEquivalentLists() {
        final List<ConceptReferenceComponent> concepts = newConcepts(3);
        final List<IConceptReferenceComponentAccessor> expectedAccessors = stubAccessorsFor(concepts);
        when(wrapped.getConcept()).thenReturn(concepts);
        final ImmutableList<IConceptReferenceComponentAccessor> first = accessor.getConcept();
        final ImmutableList<IConceptReferenceComponentAccessor> second = accessor.getConcept();
        assertThat(second).containsExactlyElementsOf(expectedAccessors);
        assertThat(second).isEqualTo(first).isNotSameAs(first);
    }

    @Test
    @DisplayName("getConcept() re-resolves every accessor on each invocation (no memoisation)")
    void test_GetConcept_RepeatedInvocation_QueriesCacheAgain() {
        final List<ConceptReferenceComponent> concepts = newConcepts(3);
        stubAccessorsFor(concepts);
        when(wrapped.getConcept()).thenReturn(concepts);
        accessor.getConcept();
        accessor.getConcept();
        verify(cache, times(2 * concepts.size())).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    @DisplayName("getConcept() returns a snapshot that is not backed by the live FHIR list")
    void test_GetConcept_ResultIsASnapshot() {
        final ConceptReferenceComponent concept = mock(ConceptReferenceComponent.class);
        final ConceptReferenceComponent laterConcept = mock(ConceptReferenceComponent.class);
        final IConceptReferenceComponentAccessor wrappedConcept = mock(IConceptReferenceComponentAccessor.class);
        final IConceptReferenceComponentAccessor laterAccessor = mock(IConceptReferenceComponentAccessor.class);
        final List<ConceptReferenceComponent> liveConcepts = new ArrayList<>();
        liveConcepts.add(concept);
        when(wrapped.getConcept()).thenReturn(liveConcepts);
        when(cache.getAccessor(same(concept), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept);
        when(cache.getAccessor(same(laterConcept), eq(IConceptReferenceComponentAccessor.class))).thenReturn(laterAccessor);
        final ImmutableList<IConceptReferenceComponentAccessor> snapshot = accessor.getConcept();
        // Modify the underlying model *after* the query ...
        liveConcepts.add(laterConcept);
        // ... the already returned list must stay untouched.
        assertThat(snapshot).hasSize(1).containsExactly(wrappedConcept);
    }

    @Test
    @DisplayName("getConcept() leaves the wrapped component untouched")
    void test_GetConcept_DoesNotModifyWrappedComponent() {
        final List<ConceptReferenceComponent> concepts = new ArrayList<>(newConcepts(3));
        final List<ConceptReferenceComponent> originalState = new ArrayList<>(concepts);
        stubAccessorsFor(concepts);
        when(wrapped.getConcept()).thenReturn(concepts);
        accessor.getConcept();
        assertThat(concepts).hasSize(originalState.size()).containsExactlyElementsOf(originalState);
        verify(wrapped, never()).setConcept(any());
    }

    @Test
    @DisplayName("getConcept() handles a large concept list (1000 entries) and preserves the order")
    void test_GetConcept_LargeConceptList() {
        final int size = 1000;
        final List<ConceptReferenceComponent> concepts = newConcepts(size);
        final Map<ConceptReferenceComponent, IConceptReferenceComponentAccessor> resolved = new IdentityHashMap<>();
        when(wrapped.getConcept()).thenReturn(concepts);
        when(cache.getAccessor(any(), eq(IConceptReferenceComponentAccessor.class))).thenAnswer(invocation -> {
            final ConceptReferenceComponent concept = invocation.getArgument(0);
            return resolved.computeIfAbsent(concept, key -> mock(IConceptReferenceComponentAccessor.class));
        });
        assertDoesNotThrow(() -> {
            accessor.getConcept();
        });
        final ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        assertThat(result).hasSize(size);
        for (int i = 0; i < size; i++) {
            assertThat(result.get(i)).isSameAs(resolved.get(concepts.get(i)));
        }
        verify(cache, times(2 * size)).getAccessor(any(), eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    @DisplayName("getConcept() returns the very accessor instances provided by the cache")
    void test_GetConcept_ReturnsCachedAccessorInstances() {
        final ConceptReferenceComponent concept = mock(ConceptReferenceComponent.class);
        final IConceptReferenceComponentAccessor cachedAccessor = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(concept));
        when(cache.getAccessor(same(concept), eq(IConceptReferenceComponentAccessor.class))).thenReturn(cachedAccessor);
        final ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isSameAs(cachedAccessor);
    }

    @Test
    @DisplayName("getConcept() keeps the one-to-one mapping between concepts and their accessors")
    void test_GetConcept_PositionalMappingIsNotMixedUp() {
        final List<ConceptReferenceComponent> concepts = newConcepts(4);
        final List<IConceptReferenceComponentAccessor> accessors = stubAccessorsFor(concepts);
        when(wrapped.getConcept()).thenReturn(concepts);
        final ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        assertThat(result).hasSize(concepts.size());
        for (int i = 0; i < concepts.size(); i++) {
            assertThat(result.get(i)).isSameAs(accessors.get(i));
            verify(cache).getAccessor(same(concepts.get(i)), eq(IConceptReferenceComponentAccessor.class));
        }
    }

    @Test
    @DisplayName("getConcept() throws NullPointerException when the component reports a null concept list")
    void test_GetConcept_NullConceptListInComponent() {
        // The component exists but its child list is null -> the failure happens inside List.stream().
        when(wrapped.getConcept()).thenReturn(null);
        assertThatThrownBy(() -> accessor.getConcept()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getConcept() supports read-only (immutable) source lists without attempting mutation")
    void test_GetConcept_ImmutableSourceList() {
        final ConceptReferenceComponent concept = mock(ConceptReferenceComponent.class);
        final IConceptReferenceComponentAccessor wrappedConcept = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(ImmutableList.of(concept));
        when(cache.getAccessor(same(concept), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept);
        assertDoesNotThrow(() -> {
            accessor.getConcept();
        });
        assertThat(accessor.getConcept()).containsExactly(wrappedConcept);
        verify(cache, times(2)).getAccessor(same(concept), eq(IConceptReferenceComponentAccessor.class));
    }

    @Test
    @DisplayName("getConcept() returns a list that cannot be extended")
    void test_GetConcept_ResultCannotBeExtended() {
        final ConceptReferenceComponent concept = mock(ConceptReferenceComponent.class);
        final IConceptReferenceComponentAccessor wrappedConcept = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(concept));
        when(cache.getAccessor(same(concept), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept);
        final ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        assertThatThrownBy(() -> result.add(mock(IConceptReferenceComponentAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("getConcept() returns a list whose elements cannot be replaced")
    void test_GetConcept_ResultElementsCannotBeReplaced() {
        final ConceptReferenceComponent concept = mock(ConceptReferenceComponent.class);
        final IConceptReferenceComponentAccessor wrappedConcept = mock(IConceptReferenceComponentAccessor.class);
        final IConceptReferenceComponentAccessor other = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(concept));
        when(cache.getAccessor(same(concept), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept);
        final ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        assertThatThrownBy(() -> result.set(0, other)).isInstanceOf(UnsupportedOperationException.class);
        assertThat(result).containsExactly(wrappedConcept);
    }

    @Test
    @DisplayName("getConcept() returns a concrete Guava ImmutableList that cannot be cleared or filtered")
    void test_GetConcept_ResultIsAGuavaImmutableList() {
        final ConceptReferenceComponent concept = mock(ConceptReferenceComponent.class);
        final IConceptReferenceComponentAccessor wrappedConcept = mock(IConceptReferenceComponentAccessor.class);
        when(wrapped.getConcept()).thenReturn(List.of(concept));
        when(cache.getAccessor(same(concept), eq(IConceptReferenceComponentAccessor.class))).thenReturn(wrappedConcept);
        final ImmutableList<IConceptReferenceComponentAccessor> result = accessor.getConcept();
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(result::clear).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.removeIf(entry -> true)).isInstanceOf(UnsupportedOperationException.class);
        assertThat(result).hasSize(1);
    }
}
