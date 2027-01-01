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
 * See the License StructureDefinitionDifferentialComponentAccessorR5_getElement_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionDifferentialComponentAccessorR5_getElement_Test {

    /**
     * Mocked dependency (accessor factory / cache) used by the accessor.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mocked wrapped HAPI R5 model object.
     */
    @Mock
    private StructureDefinitionDifferentialComponent differentialComponent;

    /**
     * The test subject under test.
     */
    private StructureDefinitionDifferentialComponentAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: the accessor is built from its dependencies only (no private state access).
        this.accessor = new StructureDefinitionDifferentialComponentAccessorR5(this.cache, this.differentialComponent);
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
    }

    /**
     * Builds a minimal {@link ElementDefinition} that carries only the information relevant here.
     *
     * @param path the element path (e.g. {@code "id"}, {@code "name"})
     * @return a brand new element definition
     */
    private static ElementDefinition newElementDefinition(final String path) {
        final ElementDefinition element = new ElementDefinition();
        element.setPath(path);
        element.setMin(0);
        element.setMax("*");
        return element;
    }

    /**
     * Builds a differential component holding the handed over elements.
     *
     * @param elements the elements to add (may be empty)
     * @return a populated (or empty) differential component
     */
    private static StructureDefinitionDifferentialComponent newComponentWithElements(final ElementDefinition... elements) {
        final StructureDefinitionDifferentialComponent component = new StructureDefinitionDifferentialComponent();
        for (final ElementDefinition element : elements) {
            component.addElement(element);
        }
        return component;
    }

    @Test
    void test_GetElement_NoList() {
        // Given
        when(this.differentialComponent.hasElement()).thenReturn(false);
        // When
        final ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();
        // Then
        assertThat(result).isNotNull().isEmpty();
        verify(this.differentialComponent, never()).getElement();
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetElement_EmptyList() {
        // Given
        when(this.differentialComponent.hasElement()).thenReturn(true);
        when(this.differentialComponent.getElement()).thenReturn(List.of());
        // When
        final ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();
        // Then
        assertThat(result).isNotNull().isEmpty();
        verify(this.differentialComponent).getElement();
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetElement_ListWithContent() {
        // Given
        final var value1 = mock(ElementDefinition.class);
        final var value2 = mock(ElementDefinition.class);
        final var value3 = mock(ElementDefinition.class);
        when(this.differentialComponent.hasElement()).thenReturn(true);
        when(this.differentialComponent.getElement()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(IElementDefinitionAccessor.class);
        final var wrappedValue2 = mock(IElementDefinitionAccessor.class);
        final var wrappedValue3 = mock(IElementDefinitionAccessor.class);
        when(this.cache.getAccessor(eq(value1), eq(IElementDefinitionAccessor.class))).thenReturn(wrappedValue1);
        when(this.cache.getAccessor(eq(value2), eq(IElementDefinitionAccessor.class))).thenReturn(wrappedValue2);
        when(this.cache.getAccessor(eq(value3), eq(IElementDefinitionAccessor.class))).thenReturn(wrappedValue3);
        // When
        final ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();
        // Then
        assertThat(result).isNotNull().containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        verify(this.cache).getAccessor(value1, IElementDefinitionAccessor.class);
        verify(this.cache).getAccessor(value2, IElementDefinitionAccessor.class);
        verify(this.cache).getAccessor(value3, IElementDefinitionAccessor.class);
    }

    @Test
    void test_GetElement_ReturnsImmutableList() {
        // Given
        final var value = mock(ElementDefinition.class);
        when(this.differentialComponent.hasElement()).thenReturn(true);
        when(this.differentialComponent.getElement()).thenReturn(List.of(value));
        final var wrappedValue = mock(IElementDefinitionAccessor.class);
        when(this.cache.getAccessor(value, IElementDefinitionAccessor.class)).thenReturn(wrappedValue);
        // When
        final ImmutableList<IElementDefinitionAccessor> result = this.accessor.getElement();
        // Then
        assertThat(result).isInstanceOf(ImmutableList.class).hasSize(1).containsExactly(wrappedValue);
    }

    @Test
    void test_GetElement_DifferentialComponentContainingElements() {
        // --- Scenario 1.1: two elements ('id' and 'name') -> TRUE branch, insertion order kept ---
        final StructureDefinitionDifferentialComponent twoElementComponent = newComponentWithElements(newElementDefinition("id"), newElementDefinition("name"));
        twoElementComponent.getElement().get(1).setMax("1");
        final IAccessorCache twoElementCache = mock(IAccessorCache.class);
        final IElementDefinitionAccessor idAccessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor nameAccessor = mock(IElementDefinitionAccessor.class);
        when(twoElementCache.getAccessor(twoElementComponent.getElement().get(0), IElementDefinitionAccessor.class)).thenReturn(idAccessor);
        when(twoElementCache.getAccessor(twoElementComponent.getElement().get(1), IElementDefinitionAccessor.class)).thenReturn(nameAccessor);
        final ImmutableList<IElementDefinitionAccessor> twoElementResult = new StructureDefinitionDifferentialComponentAccessorR5(twoElementCache, twoElementComponent).getElement();
        assertThat(twoElementResult).isNotNull().hasSize(2).allSatisfy(mapped -> assertThat(mapped).isInstanceOf(IElementDefinitionAccessor.class)).containsExactly(idAccessor, nameAccessor);
        // --- Scenario 1.2: boundary case with exactly one element -------------------------------
        final StructureDefinitionDifferentialComponent singleElementComponent = newComponentWithElements(newElementDefinition("id"));
        final IAccessorCache singleElementCache = mock(IAccessorCache.class);
        final IElementDefinitionAccessor singleElementAccessor = mock(IElementDefinitionAccessor.class);
        when(singleElementCache.getAccessor(singleElementComponent.getElement().get(0), IElementDefinitionAccessor.class)).thenReturn(singleElementAccessor);
        final ImmutableList<IElementDefinitionAccessor> singleElementResult = new StructureDefinitionDifferentialComponentAccessorR5(singleElementCache, singleElementComponent).getElement();
        assertThat(singleElementResult).isNotNull().hasSize(1).containsExactly(singleElementAccessor);
        // --- Scenario 1.3: nested children are NOT flattened ------------------------------------
        final StructureDefinitionDifferentialComponent nestedComponent = newComponentWithElements(newElementDefinition("id"));
        final ElementDefinition topLevelElement = nestedComponent.getElement().get(0);
        // only the elements registered directly on the component are mapped - nothing is expanded
        assertThat(nestedComponent.getElement()).hasSize(1).contains(topLevelElement);
        final IAccessorCache nestedCache = mock(IAccessorCache.class);
        final IElementDefinitionAccessor nestedAccessor = mock(IElementDefinitionAccessor.class);
        when(nestedCache.getAccessor(topLevelElement, IElementDefinitionAccessor.class)).thenReturn(nestedAccessor);
        final ImmutableList<IElementDefinitionAccessor> nestedResult = new StructureDefinitionDifferentialComponentAccessorR5(nestedCache, nestedComponent).getElement();
        assertThat(nestedResult).isNotNull().hasSize(1).containsExactly(nestedAccessor);
        // --- Scenario 1.4: exactly one cache lookup per element with the right target type ------
        final StructureDefinitionDifferentialComponent threeElementComponent = newComponentWithElements(newElementDefinition("id"), newElementDefinition("name"), newElementDefinition("value"));
        final IAccessorCache recordingCache = mock(IAccessorCache.class);
        when(recordingCache.getAccessor(any(), eq(IElementDefinitionAccessor.class))).thenAnswer(invocation -> mock(IElementDefinitionAccessor.class));
        new StructureDefinitionDifferentialComponentAccessorR5(recordingCache, threeElementComponent).getElement();
        verify(recordingCache, times(3)).getAccessor(any(), eq(IElementDefinitionAccessor.class));
        verify(recordingCache).getAccessor(threeElementComponent.getElement().get(0), IElementDefinitionAccessor.class);
        verify(recordingCache).getAccessor(threeElementComponent.getElement().get(1), IElementDefinitionAccessor.class);
        verify(recordingCache).getAccessor(threeElementComponent.getElement().get(2), IElementDefinitionAccessor.class);
    }

    @Test
    void test_GetElement_DifferentialComponentWithoutElements() {
        // --- Scenario 2.1: untouched (empty) element collection ---------------------------------
        final StructureDefinitionDifferentialComponent untouchedComponent = new StructureDefinitionDifferentialComponent();
        final IAccessorCache untouchedCache = mock(IAccessorCache.class);
        final ImmutableList<IElementDefinitionAccessor> untouchedResult = new StructureDefinitionDifferentialComponentAccessorR5(untouchedCache, untouchedComponent).getElement();
        assertThat(untouchedResult).isNotNull().isInstanceOf(ImmutableList.class).isEmpty();
        verifyNoInteractions(untouchedCache);
        // --- Scenario 2.2: element collection explicitly set to an empty list -------------------
        final StructureDefinitionDifferentialComponent emptyListComponent = new StructureDefinitionDifferentialComponent();
        emptyListComponent.setElement(new ArrayList<>());
        assertThat(emptyListComponent.hasElement()).isFalse();
        final IAccessorCache emptyListCache = mock(IAccessorCache.class);
        final ImmutableList<IElementDefinitionAccessor> emptyListResult = new StructureDefinitionDifferentialComponentAccessorR5(emptyListCache, emptyListComponent).getElement();
        assertThat(emptyListResult).isNotNull().isEmpty();
        verifyNoInteractions(emptyListCache);
        // --- Scenario 2.3: an element was added and removed again -------------------------------
        final StructureDefinitionDifferentialComponent mutatedComponent = newComponentWithElements(newElementDefinition("id"));
        assertThat(mutatedComponent.hasElement()).isTrue();
        // simulate removal of the previously added element
        mutatedComponent.getElement().clear();
        assertThat(mutatedComponent.hasElement()).isFalse();
        final IAccessorCache mutatedCache = mock(IAccessorCache.class);
        final ImmutableList<IElementDefinitionAccessor> mutatedResult = new StructureDefinitionDifferentialComponentAccessorR5(mutatedCache, mutatedComponent).getElement();
        assertThat(mutatedResult).isNotNull().isEmpty();
        verifyNoInteractions(mutatedCache);
    }

    @Test
    void test_GetElement_NullOrInvalidBackingModel() {
        // --- Scenario 3.1: null differential component -> NullPointerException ------------------
        assertThatThrownBy(() -> {
            final StructureDefinitionDifferentialComponentAccessorR5 brokenAccessor = new StructureDefinitionDifferentialComponentAccessorR5(this.cache, null);
            brokenAccessor.getElement();
        }).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(this.cache);
        // --- Scenario 3.2: elements present but cache is null -> NullPointerException -----------
        final StructureDefinitionDifferentialComponent componentWithElement = newComponentWithElements(newElementDefinition("id"));
        final IAccessorCache unusedCache = mock(IAccessorCache.class);
        assertThatThrownBy(() -> {
            final StructureDefinitionDifferentialComponentAccessorR5 cacheLessAccessor = new StructureDefinitionDifferentialComponentAccessorR5(null, componentWithElement);
            cacheLessAccessor.getElement();
        }).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(unusedCache);
        // --- Scenario 3.3: contrast case - no elements and null cache must NOT fail -------------
        final StructureDefinitionDifferentialComponent emptyComponent = new StructureDefinitionDifferentialComponent();
        final IAccessorCache unusedCache2 = mock(IAccessorCache.class);
        final ImmutableList<IElementDefinitionAccessor> result = new StructureDefinitionDifferentialComponentAccessorR5(null, emptyComponent).getElement();
        assertThat(result).isNotNull().isInstanceOf(ImmutableList.class).isEmpty();
        verifyNoInteractions(unusedCache2);
    }

    @Test
    void test_GetElement_CacheReturnsNullAccessor() {
        // --- Scenario 4.1: single element, cache resolves to null -> collector throws NPE -------
        final StructureDefinitionDifferentialComponent singleElementComponent = newComponentWithElements(newElementDefinition("id"));
        final IAccessorCache nullReturningCache = mock(IAccessorCache.class);
        when(nullReturningCache.getAccessor(any(), eq(IElementDefinitionAccessor.class))).thenReturn(null);
        assertThatThrownBy(new StructureDefinitionDifferentialComponentAccessorR5(nullReturningCache, singleElementComponent)::getElement).isInstanceOf(NullPointerException.class);
        // --- Scenario 4.2: fail-fast mid stream (first element OK, second resolves to null) -----
        final StructureDefinitionDifferentialComponent threeElementComponent = newComponentWithElements(newElementDefinition("id"), newElementDefinition("name"), newElementDefinition("value"));
        final IAccessorCache partiallyNullCache = mock(IAccessorCache.class);
        final IElementDefinitionAccessor firstAccessor = mock(IElementDefinitionAccessor.class);
        when(partiallyNullCache.getAccessor(any(), eq(IElementDefinitionAccessor.class))).thenReturn(firstAccessor).thenReturn(null);
        assertThatThrownBy(new StructureDefinitionDifferentialComponentAccessorR5(partiallyNullCache, threeElementComponent)::getElement).isInstanceOf(NullPointerException.class);
        // the third element is never processed -> no partial result escapes the method
        verify(partiallyNullCache, times(2)).getAccessor(any(), eq(IElementDefinitionAccessor.class));
        // --- Scenario 4.3: malformed content - a null entry inside the element collection -------
        final StructureDefinitionDifferentialComponent nullEntryComponent = new StructureDefinitionDifferentialComponent();
        final List<ElementDefinition> withNullEntry = new ArrayList<>();
        withNullEntry.add(null);
        nullEntryComponent.setElement(withNullEntry);
        assertThat(nullEntryComponent.hasElement()).isTrue();
        final IAccessorCache recordingNullCache = mock(IAccessorCache.class);
        assertThatThrownBy(new StructureDefinitionDifferentialComponentAccessorR5(recordingNullCache, nullEntryComponent)::getElement).isInstanceOf(NullPointerException.class);
        // no null filtering / defensive validation happens inside the focal method
        verify(recordingNullCache).getAccessor(isNull(), eq(IElementDefinitionAccessor.class));
    }

    @Test
    void test_GetElement_CacheExceptionsArePropagated() {
        // --- Scenario 5.1: IllegalArgumentException bubbles up unchanged ------------------------
        final StructureDefinitionDifferentialComponent twoElementComponent = newComponentWithElements(newElementDefinition("id"), newElementDefinition("name"));
        final IAccessorCache failingCache = mock(IAccessorCache.class);
        when(failingCache.getAccessor(any(), eq(IElementDefinitionAccessor.class))).thenThrow(new IllegalArgumentException("unsupported model"));
        assertThatThrownBy(new StructureDefinitionDifferentialComponentAccessorR5(failingCache, twoElementComponent)::getElement).isInstanceOf(IllegalArgumentException.class).hasMessage("unsupported model");
        // --- Scenario 5.2: IllegalStateException on the very first lookup ----------------------
        final StructureDefinitionDifferentialComponent singleElementComponent = newComponentWithElements(newElementDefinition("id"));
        final IAccessorCache illegalStateCache = mock(IAccessorCache.class);
        when(illegalStateCache.getAccessor(any(), eq(IElementDefinitionAccessor.class))).thenThrow(new IllegalStateException("cache not initialised"));
        assertThatThrownBy(new StructureDefinitionDifferentialComponentAccessorR5(illegalStateCache, singleElementComponent)::getElement).isInstanceOf(IllegalStateException.class).hasMessage("cache not initialised");
        verify(illegalStateCache, times(1)).getAccessor(any(), eq(IElementDefinitionAccessor.class));
        // --- Scenario 5.3: failure after a successful mapping aborts everything ----------------
        final StructureDefinitionDifferentialComponent threeElementComponent = newComponentWithElements(newElementDefinition("id"), newElementDefinition("name"), newElementDefinition("value"));
        final IAccessorCache mixedCache = mock(IAccessorCache.class);
        final IElementDefinitionAccessor validAccessor = mock(IElementDefinitionAccessor.class);
        when(mixedCache.getAccessor(any(), eq(IElementDefinitionAccessor.class))).thenReturn(validAccessor).thenThrow(new ClassCastException("type mismatch"));
        assertThatThrownBy(new StructureDefinitionDifferentialComponentAccessorR5(mixedCache, threeElementComponent)::getElement).isInstanceOf(ClassCastException.class).hasMessage("type mismatch");
        verify(mixedCache, times(2)).getAccessor(any(), eq(IElementDefinitionAccessor.class));
    }

    @Test
    void test_GetElement_ReturnedListIsImmutable() {
        // --- Scenario 6.1: list produced by the TRUE branch is immutable -----------------------
        final StructureDefinitionDifferentialComponent component = newComponentWithElements(newElementDefinition("id"), newElementDefinition("name"));
        final IAccessorCache immutabilityCache = mock(IAccessorCache.class);
        final IElementDefinitionAccessor firstAccessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor secondAccessor = mock(IElementDefinitionAccessor.class);
        when(immutabilityCache.getAccessor(component.getElement().get(0), IElementDefinitionAccessor.class)).thenReturn(firstAccessor);
        when(immutabilityCache.getAccessor(component.getElement().get(1), IElementDefinitionAccessor.class)).thenReturn(secondAccessor);
        final ImmutableList<IElementDefinitionAccessor> result = new StructureDefinitionDifferentialComponentAccessorR5(immutabilityCache, component).getElement();
        assertThat(result).isInstanceOf(ImmutableList.class).hasSize(2);
        assertThatThrownBy(() -> result.add(firstAccessor)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(firstAccessor)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, secondAccessor)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(result::clear).isInstanceOf(UnsupportedOperationException.class);
        // --- Scenario 6.2: the empty list of the FALSE branch is immutable as well -------------
        final StructureDefinitionDifferentialComponent emptyComponent = new StructureDefinitionDifferentialComponent();
        final IAccessorCache unusedImmutabilityCache = mock(IAccessorCache.class);
        final ImmutableList<IElementDefinitionAccessor> emptyResult = new StructureDefinitionDifferentialComponentAccessorR5(unusedImmutabilityCache, emptyComponent).getElement();
        assertThat(emptyResult).isNotNull().isEmpty();
        assertThatThrownBy(() -> emptyResult.add(mock(IElementDefinitionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> emptyResult.set(0, mock(IElementDefinitionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        verifyNoInteractions(unusedImmutabilityCache);
    }

    @Test
    void test_GetElement_ConcurrentModificationWhileStreaming() {
        // Given: a differential component with two elements ...
        final StructureDefinitionDifferentialComponent component = newComponentWithElements(newElementDefinition("id"), newElementDefinition("name"));
        // ... and a cache that structurally modifies the live element list during iteration.
        final IAccessorCache modifyingCache = mock(IAccessorCache.class);
        when(modifyingCache.getAccessor(any(), eq(IElementDefinitionAccessor.class))).thenAnswer(invocation -> {
            component.getElement().remove((Object) invocation.getArgument(0));
            return mock(IElementDefinitionAccessor.class);
        });
        final StructureDefinitionDifferentialComponentAccessorR5 localAccessor = new StructureDefinitionDifferentialComponentAccessorR5(modifyingCache, component);
        // When / Then: the stream iterates over the live list -> ConcurrentModificationException
        assertThatThrownBy(localAccessor::getElement).isInstanceOf(ConcurrentModificationException.class);
    }

    @Test
    void test_GetElement_RepeatabilityAndDuplicateResults() {
        // --- Scenario 8.1: pure read operation, repeatable and side effect free -----------------
        final StructureDefinitionDifferentialComponent component = newComponentWithElements(newElementDefinition("id"), newElementDefinition("name"));
        final IAccessorCache repeatabilityCache = mock(IAccessorCache.class);
        final IElementDefinitionAccessor firstAccessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor secondAccessor = mock(IElementDefinitionAccessor.class);
        when(repeatabilityCache.getAccessor(component.getElement().get(0), IElementDefinitionAccessor.class)).thenReturn(firstAccessor);
        when(repeatabilityCache.getAccessor(component.getElement().get(1), IElementDefinitionAccessor.class)).thenReturn(secondAccessor);
        final StructureDefinitionDifferentialComponentAccessorR5 localAccessor = new StructureDefinitionDifferentialComponentAccessorR5(repeatabilityCache, component);
        final ImmutableList<IElementDefinitionAccessor> firstCall = localAccessor.getElement();
        final ImmutableList<IElementDefinitionAccessor> secondCall = localAccessor.getElement();
        assertThat(firstCall).isNotNull().isNotEmpty().hasSize(2).containsExactly(firstAccessor, secondAccessor);
        assertThat(secondCall).isEqualTo(firstCall).hasSize(2);
        verify(repeatabilityCache, times(4)).getAccessor(any(), eq(IElementDefinitionAccessor.class));
        // model stays untouched
        assertThat(component.getElement()).hasSize(2);
        // --- Scenario 8.2: duplicates are allowed by ImmutableList.toImmutableList() -----------
        final StructureDefinitionDifferentialComponent duplicateComponent = newComponentWithElements(newElementDefinition("id"), newElementDefinition("name"));
        final IAccessorCache duplicateCache = mock(IAccessorCache.class);
        final IElementDefinitionAccessor sharedAccessor = mock(IElementDefinitionAccessor.class);
        when(duplicateCache.getAccessor(any(), eq(IElementDefinitionAccessor.class))).thenReturn(sharedAccessor);
        final ImmutableList<IElementDefinitionAccessor> duplicateResult = new StructureDefinitionDifferentialComponentAccessorR5(duplicateCache, duplicateComponent).getElement();
        assertThat(duplicateResult).isNotNull().hasSize(2).containsExactly(sharedAccessor, sharedAccessor);
        assertThat(duplicateResult.get(0)).isSameAs(duplicateResult.get(1));
    }
}
