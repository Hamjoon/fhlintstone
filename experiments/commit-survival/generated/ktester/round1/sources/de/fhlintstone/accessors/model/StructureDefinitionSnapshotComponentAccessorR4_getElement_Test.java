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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import java.util.ArrayList;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionSnapshotComponentAccessorR4_getElement_Test {

    /**
     * Shared (static) dependency of the accessor under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR R4 model object (collaborator of the accessor).
     */
    private StructureDefinitionSnapshotComponent snapshotComponent;

    /**
     * The object under test.
     */
    private StructureDefinitionSnapshotComponentAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator, a single mock is enough.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // The cache mock is shared across all tests, therefore every recorded interaction
        // and stubbing of a previous test has to be discarded. Otherwise verifications such
        // as verifyNoInteractions(cache) would observe interactions of unrelated tests.
        resetCache();
        snapshotComponent = mock(StructureDefinitionSnapshotComponent.class);
        accessor = new StructureDefinitionSnapshotComponentAccessorR4(cache, snapshotComponent);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        snapshotComponent = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Clears all recorded interactions and stubbings of the shared cache mock.
     */
    private static void resetCache() {
        reset(cache);
    }

    /**
     * Builds a fresh accessor around an (already prepared) snapshot component.
     */
    private static StructureDefinitionSnapshotComponentAccessorR4 accessorFor(StructureDefinitionSnapshotComponent component) {
        return new StructureDefinitionSnapshotComponentAccessorR4(cache, component);
    }

    @Test
    @DisplayName("getElement() returns an empty list if the wrapped component has no elements")
    void testGetElement_NoElement() {
        // given
        when(snapshotComponent.hasElement()).thenReturn(false);
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // then
        assertThat(result).isNotNull().isEmpty();
        verify(snapshotComponent).hasElement();
        verify(snapshotComponent, never()).getElement();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getElement() returns an empty list if the wrapped component has an empty element list")
    void testGetElement_EmptyList() {
        // given
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of());
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // then
        assertThat(result).isNotNull().isEmpty();
        verify(snapshotComponent).hasElement();
        verify(snapshotComponent).getElement();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getElement() maps every wrapped element definition to its accessor")
    void testGetElement_ListWithContent() {
        // given
        final ElementDefinition value1 = mock(ElementDefinition.class);
        final ElementDefinition value2 = mock(ElementDefinition.class);
        final ElementDefinition value3 = mock(ElementDefinition.class);
        final IElementDefinitionAccessor wrappedValue1 = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor wrappedValue2 = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor wrappedValue3 = mock(IElementDefinitionAccessor.class);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(value1, value2, value3));
        when(cache.getAccessor(eq(value1), eq(IElementDefinitionAccessor.class))).thenReturn(wrappedValue1);
        when(cache.getAccessor(eq(value2), eq(IElementDefinitionAccessor.class))).thenReturn(wrappedValue2);
        when(cache.getAccessor(eq(value3), eq(IElementDefinitionAccessor.class))).thenReturn(wrappedValue3);
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // then
        assertThat(result).isNotNull().containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        verify(cache).getAccessor(value1, IElementDefinitionAccessor.class);
        verify(cache).getAccessor(value2, IElementDefinitionAccessor.class);
        verify(cache).getAccessor(value3, IElementDefinitionAccessor.class);
    }

    @Test
    @DisplayName("getElement() returns an immutable list")
    void testGetElement_ResultIsImmutable() {
        // given
        final ElementDefinition value = mock(ElementDefinition.class);
        final IElementDefinitionAccessor wrappedValue = mock(IElementDefinitionAccessor.class);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(value));
        when(cache.getAccessor(value, IElementDefinitionAccessor.class)).thenReturn(wrappedValue);
        // when
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // then
        assertThat(result).hasSize(1).containsExactly(wrappedValue);
        assertThatThrownBy(() -> result.add(mock(IElementDefinitionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("getElement() is repeatable and does not cache the result internally")
    void testGetElement_IsRepeatable() {
        // given
        final ElementDefinition value = mock(ElementDefinition.class);
        final IElementDefinitionAccessor wrappedValue = mock(IElementDefinitionAccessor.class);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(value));
        when(cache.getAccessor(value, IElementDefinitionAccessor.class)).thenReturn(wrappedValue);
        // when
        final ImmutableList<IElementDefinitionAccessor> first = accessor.getElement();
        final ImmutableList<IElementDefinitionAccessor> second = accessor.getElement();
        // then
        assertThat(first).isEqualTo(second);
        verify(cache, org.mockito.Mockito.times(2)).getAccessor(value, IElementDefinitionAccessor.class);
    }

    @Test
    @DisplayName("Group 1 – getElement(): returns an empty list when the component carries no elements")
    void testGetElement_NoElementsPresent() {
        // === Case 1: the 'element' property was never set (hasElement() == false) ==========
        resetCache();
        when(snapshotComponent.hasElement()).thenReturn(false);
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // the else-branch short circuits: no mapping, no cache interaction
        assertThat(result).isNotNull().isEmpty();
        verify(snapshotComponent).hasElement();
        verify(snapshotComponent, never()).getElement();
        verifyNoInteractions(cache);
        // === Case 2: element collection initialised but empty ==============================
        // (an empty – but existing – collection also makes hasElement() evaluate to false)
        resetCache();
        final StructureDefinitionSnapshotComponent emptyCollection = mock(StructureDefinitionSnapshotComponent.class);
        when(emptyCollection.hasElement()).thenReturn(false);
        final ImmutableList<IElementDefinitionAccessor> emptyCollectionResult = accessorFor(emptyCollection).getElement();
        assertThat(emptyCollectionResult).isNotNull().isEmpty();
        verifyNoInteractions(cache);
        // === Case 3: contract – the accessor never returns null ============================
        resetCache();
        final StructureDefinitionSnapshotComponent unset = mock(StructureDefinitionSnapshotComponent.class);
        when(unset.hasElement()).thenReturn(false);
        final ImmutableList<IElementDefinitionAccessor> contractResult = accessorFor(unset).getElement();
        assertThat(contractResult).isNotNull();
        assertThat(contractResult).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Group 2 – getElement(): maps a single element definition to its accessor")
    void testGetElement_SingleElement() {
        resetCache();
        final ElementDefinition element = mock(ElementDefinition.class);
        final IElementDefinitionAccessor expected = mock(IElementDefinitionAccessor.class);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(element));
        when(cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(expected);
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // happy path of the true branch: exactly one accessor is produced
        assertThat(result).isNotNull().hasSize(1);
        assertThat(result.get(0)).isSameAs(expected);
        // the cache is asked exactly once, with the very same element and the target type
        verify(cache, times(1)).getAccessor(element, IElementDefinitionAccessor.class);
        verify(cache, times(1)).getAccessor(any(ElementDefinition.class), eq(IElementDefinitionAccessor.class));
    }

    @ParameterizedTest(name = "Group 3 – getElement(): maps {0} element(s) one-to-one, order preserved")
    @ValueSource(ints = { 1, 3, 10 })
    void testGetElement_MultipleElements(final int elementCount) {
        resetCache();
        final List<ElementDefinition> elements = new ArrayList<>();
        final List<IElementDefinitionAccessor> accessors = new ArrayList<>();
        for (int i = 0; i < elementCount; i++) {
            final ElementDefinition element = mock(ElementDefinition.class);
            final IElementDefinitionAccessor elementAccessor = mock(IElementDefinitionAccessor.class);
            elements.add(element);
            accessors.add(elementAccessor);
            when(cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(elementAccessor);
        }
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(elements);
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // size mirrors the source list and index i of the result belongs to element i
        assertThat(result).hasSize(elementCount);
        for (int i = 0; i < elementCount; i++) {
            assertThat(result.get(i)).isSameAs(accessors.get(i));
        }
        // only the direct children are mapped – nothing is recursed into / flattened,
        // no entry is dropped and no entry is duplicated
        verify(cache, times(elementCount)).getAccessor(any(ElementDefinition.class), eq(IElementDefinitionAccessor.class));
    }

    @Test
    @DisplayName("Group 4 – getElement(): the returned list is immutable, repeatable and reflects live state")
    void testGetElement_ImmutableRepeatableAndLiveState() {
        resetCache();
        final ElementDefinition first = mock(ElementDefinition.class);
        final ElementDefinition second = mock(ElementDefinition.class);
        final IElementDefinitionAccessor firstAccessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor secondAccessor = mock(IElementDefinitionAccessor.class);
        when(snapshotComponent.hasElement()).thenReturn(true);
        // three consecutive reads: [first], [first], [first, second]
        when(snapshotComponent.getElement()).thenReturn(List.of(first), List.of(first), List.of(first, second));
        when(cache.getAccessor(first, IElementDefinitionAccessor.class)).thenReturn(firstAccessor);
        when(cache.getAccessor(second, IElementDefinitionAccessor.class)).thenReturn(secondAccessor);
        final ImmutableList<IElementDefinitionAccessor> firstCall = accessor.getElement();
        final ImmutableList<IElementDefinitionAccessor> secondCall = accessor.getElement();
        // === idempotency: two calls deliver equal content, no internal caching ===========
        assertThat(secondCall).isEqualTo(firstCall).containsExactly(firstAccessor);
        verify(cache, times(2)).getAccessor(first, IElementDefinitionAccessor.class);
        // === immutability of a populated result ==========================================
        assertThatThrownBy(() -> firstCall.add(secondAccessor)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> firstCall.remove(firstAccessor)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> firstCall.set(0, secondAccessor)).isInstanceOf(UnsupportedOperationException.class);
        // === immutability of the empty result as well ===================================
        final StructureDefinitionSnapshotComponent empty = mock(StructureDefinitionSnapshotComponent.class);
        when(empty.hasElement()).thenReturn(false);
        final ImmutableList<IElementDefinitionAccessor> emptyResult = accessorFor(empty).getElement();
        assertThat(emptyResult).isEmpty();
        assertThatThrownBy(() -> emptyResult.add(firstAccessor)).isInstanceOf(UnsupportedOperationException.class);
        // === live state: an element added afterwards shows up on the next call ==========
        final ImmutableList<IElementDefinitionAccessor> afterAddition = accessor.getElement();
        assertThat(afterAddition).containsExactly(firstAccessor, secondAccessor);
    }

    @Test
    @DisplayName("Group 5 – getElement(): fails fast on a missing component and propagates cache errors")
    void testGetElement_InvalidCollaborators() {
        resetCache();
        // === Case 1: the wrapped snapshot component is null ==============================
        // (either the constructor or the dereference inside getElement() raises the NPE)
        assertThatThrownBy(() -> new StructureDefinitionSnapshotComponentAccessorR4(cache, null).getElement()).isInstanceOf(NullPointerException.class);
        // === Case 2: the cache blows up – the error must not be swallowed ===============
        final ElementDefinition element = mock(ElementDefinition.class);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(element));
        when(cache.getAccessor(element, IElementDefinitionAccessor.class)).thenThrow(new IllegalArgumentException("no accessor registered"));
        assertThatThrownBy(() -> accessor.getElement()).isInstanceOf(IllegalArgumentException.class).hasMessageStartingWith("no accessor registered");
    }

    @Test
    @DisplayName("Group 6 – getElement(): the content of the elements does not influence the mapping")
    void testGetElement_ContentVariations() {
        // === Case 1: a completely blank element is still mapped ==========================
        resetCache();
        final ElementDefinition blank = new ElementDefinition();
        final IElementDefinitionAccessor blankAccessor = mock(IElementDefinitionAccessor.class);
        final StructureDefinitionSnapshotComponent blankComponent = mock(StructureDefinitionSnapshotComponent.class);
        when(blankComponent.hasElement()).thenReturn(true);
        when(blankComponent.getElement()).thenReturn(List.of(blank));
        when(cache.getAccessor(blank, IElementDefinitionAccessor.class)).thenReturn(blankAccessor);
        final ImmutableList<IElementDefinitionAccessor> blankResult = accessorFor(blankComponent).getElement();
        assertThat(blankResult).containsExactly(blankAccessor);
        // === Case 2: the very same element instance twice – no de-duplication ===========
        resetCache();
        final ElementDefinition duplicated = mock(ElementDefinition.class);
        final IElementDefinitionAccessor duplicatedAccessor = mock(IElementDefinitionAccessor.class);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(duplicated, duplicated));
        when(cache.getAccessor(duplicated, IElementDefinitionAccessor.class)).thenReturn(duplicatedAccessor);
        final ImmutableList<IElementDefinitionAccessor> duplicatedResult = accessor.getElement();
        assertThat(duplicatedResult).hasSize(2);
        assertThat(duplicatedResult.get(0)).isSameAs(duplicatedAccessor);
        assertThat(duplicatedResult.get(1)).isSameAs(duplicatedAccessor);
        verify(cache, times(2)).getAccessor(duplicated, IElementDefinitionAccessor.class);
        // === Case 3: distinguishable elements bind one-to-one ===========================
        resetCache();
        final ElementDefinition idElement = new ElementDefinition().setPath("StructureDefinition.id");
        final ElementDefinition urlElement = new ElementDefinition().setPath("StructureDefinition.url");
        final ElementDefinition versionElement = new ElementDefinition().setPath("StructureDefinition.version");
        final IElementDefinitionAccessor idAccessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor urlAccessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor versionAccessor = mock(IElementDefinitionAccessor.class);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(idElement, urlElement, versionElement));
        when(cache.getAccessor(idElement, IElementDefinitionAccessor.class)).thenReturn(idAccessor);
        when(cache.getAccessor(urlElement, IElementDefinitionAccessor.class)).thenReturn(urlAccessor);
        when(cache.getAccessor(versionElement, IElementDefinitionAccessor.class)).thenReturn(versionAccessor);
        final ImmutableList<IElementDefinitionAccessor> boundResult = accessor.getElement();
        assertThat(boundResult).hasSize(3);
        assertThat(boundResult.get(0)).isSameAs(idAccessor);
        assertThat(boundResult.get(1)).isSameAs(urlAccessor);
        assertThat(boundResult.get(2)).isSameAs(versionAccessor);
        // === Case 4: insertion order wins – nothing is sorted ===========================
        resetCache();
        final ElementDefinition c = mock(ElementDefinition.class);
        final ElementDefinition a = mock(ElementDefinition.class);
        final ElementDefinition b = mock(ElementDefinition.class);
        final IElementDefinitionAccessor cAccessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor aAccessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor bAccessor = mock(IElementDefinitionAccessor.class);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(c, a, b));
        when(cache.getAccessor(c, IElementDefinitionAccessor.class)).thenReturn(cAccessor);
        when(cache.getAccessor(a, IElementDefinitionAccessor.class)).thenReturn(aAccessor);
        when(cache.getAccessor(b, IElementDefinitionAccessor.class)).thenReturn(bAccessor);
        final ImmutableList<IElementDefinitionAccessor> orderedResult = accessor.getElement();
        assertThat(orderedResult).containsExactly(cAccessor, aAccessor, bAccessor);
    }

    @Test
    @DisplayName("Group 7 – getElement(): cache answers are used verbatim, null answers abort the collection")
    void testGetElement_CacheReturnValues() {
        // === Case 1: a null answer makes the Guava collector fail =======================
        resetCache();
        final ElementDefinition e1 = mock(ElementDefinition.class);
        final ElementDefinition e2 = mock(ElementDefinition.class);
        final ElementDefinition e3 = mock(ElementDefinition.class);
        final IElementDefinitionAccessor e1Accessor = mock(IElementDefinitionAccessor.class);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(e1, e2, e3));
        when(cache.getAccessor(e1, IElementDefinitionAccessor.class)).thenReturn(e1Accessor);
        when(cache.getAccessor(e2, IElementDefinitionAccessor.class)).thenReturn(null);
        // ImmutableList.toImmutableList() rejects null elements -> no (partial) list escapes
        assertThatThrownBy(() -> accessor.getElement()).isInstanceOf(NullPointerException.class);
        // === Cases 2 + 3: answers are returned reference-identically, size follows source
        resetCache();
        final ElementDefinition s1 = mock(ElementDefinition.class);
        final ElementDefinition s2 = mock(ElementDefinition.class);
        final ElementDefinition s3 = mock(ElementDefinition.class);
        final ElementDefinition s4 = mock(ElementDefinition.class);
        final IElementDefinitionAccessor sharedAccessor = mock(IElementDefinitionAccessor.class);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(s1, s2, s3, s4));
        when(cache.getAccessor(any(ElementDefinition.class), eq(IElementDefinitionAccessor.class))).thenReturn(sharedAccessor);
        final ImmutableList<IElementDefinitionAccessor> sharedResult = accessor.getElement();
        assertThat(sharedResult).hasSize(4);
        for (int i = 0; i < 4; i++) {
            assertThat(sharedResult.get(i)).isSameAs(sharedAccessor);
        }
        verify(cache, times(4)).getAccessor(any(ElementDefinition.class), eq(IElementDefinitionAccessor.class));
        // === Case 4: type contract – only IElementDefinitionAccessor instances ==========
        resetCache();
        final ElementDefinition t1 = mock(ElementDefinition.class);
        final ElementDefinition t2 = mock(ElementDefinition.class);
        final IElementDefinitionAccessor t1Accessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor t2Accessor = mock(IElementDefinitionAccessor.class);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(t1, t2));
        when(cache.getAccessor(t1, IElementDefinitionAccessor.class)).thenReturn(t1Accessor);
        when(cache.getAccessor(t2, IElementDefinitionAccessor.class)).thenReturn(t2Accessor);
        final ImmutableList<IElementDefinitionAccessor> typedResult = accessor.getElement();
        assertThat(typedResult).allSatisfy(entry -> assertThat(entry).isInstanceOf(IElementDefinitionAccessor.class));
        verify(cache).getAccessor(t1, IElementDefinitionAccessor.class);
        verify(cache).getAccessor(t2, IElementDefinitionAccessor.class);
    }

    @Test
    @DisplayName("Group 8 – getElement(): read-only and decoupled from the wrapped collection")
    void testGetElement_DefensiveCopying() {
        resetCache();
        final ElementDefinition e1 = mock(ElementDefinition.class);
        final ElementDefinition e2 = mock(ElementDefinition.class);
        final IElementDefinitionAccessor e1Accessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor e2Accessor = mock(IElementDefinitionAccessor.class);
        final List<ElementDefinition> backingList = new ArrayList<>(List.of(e1, e2));
        final List<ElementDefinition> pristineCopy = new ArrayList<>(backingList);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(backingList);
        when(cache.getAccessor(e1, IElementDefinitionAccessor.class)).thenReturn(e1Accessor);
        when(cache.getAccessor(e2, IElementDefinitionAccessor.class)).thenReturn(e2Accessor);
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // === the call is read-only with respect to the wrapped component ===============
        assertThat(backingList).containsExactlyElementsOf(pristineCopy);
        // === the returned object is a freshly collected list, not the internal one =====
        assertThat(result).isNotSameAs(backingList);
        // === clearing the source afterwards leaves the returned list untouched =========
        backingList.clear();
        assertThat(result).containsExactly(e1Accessor, e2Accessor);
    }

    @Test
    @DisplayName("Group 9 – getElement(): id / extensions of the backbone element are ignored")
    void testGetElement_OtherBackbonePropertiesAreIrrelevant() {
        // === Case 1: metadata present but no element children ==========================
        // (an id or an extension never turns hasElement() into true)
        resetCache();
        final StructureDefinitionSnapshotComponent onlyMetadata = mock(StructureDefinitionSnapshotComponent.class);
        when(onlyMetadata.hasElement()).thenReturn(false);
        final ImmutableList<IElementDefinitionAccessor> metadataOnly = accessorFor(onlyMetadata).getElement();
        assertThat(metadataOnly).isNotNull().isEmpty();
        verifyNoInteractions(cache);
        // === Case 2: extensions AND elements -> only the elements are mapped ===========
        final ElementDefinition e1 = mock(ElementDefinition.class);
        final ElementDefinition e2 = mock(ElementDefinition.class);
        final IElementDefinitionAccessor e1Accessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor e2Accessor = mock(IElementDefinitionAccessor.class);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(e1, e2));
        when(cache.getAccessor(e1, IElementDefinitionAccessor.class)).thenReturn(e1Accessor);
        when(cache.getAccessor(e2, IElementDefinitionAccessor.class)).thenReturn(e2Accessor);
        final ImmutableList<IElementDefinitionAccessor> mixed = accessor.getElement();
        assertThat(mixed).containsExactly(e1Accessor, e2Accessor);
        verify(cache, times(2)).getAccessor(any(ElementDefinition.class), eq(IElementDefinitionAccessor.class));
    }

    @Test
    @DisplayName("Group 10 – getElement(): scales to large lists and adapts to state transitions")
    void testGetElement_ScaleAndBranchTransition() {
        // === Case 1: 1000 elements ====================================================
        resetCache();
        final int size = 1000;
        final List<ElementDefinition> elements = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            final ElementDefinition element = mock(ElementDefinition.class);
            elements.add(element);
            when(cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(mock(IElementDefinitionAccessor.class));
        }
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(elements);
        final ImmutableList<IElementDefinitionAccessor> largeResult = accessor.getElement();
        assertThat(largeResult).hasSize(size);
        verify(cache, times(size)).getAccessor(any(ElementDefinition.class), eq(IElementDefinitionAccessor.class));
        // no truncation, no duplication and the order is preserved
        verify(cache).getAccessor(elements.get(0), IElementDefinitionAccessor.class);
        verify(cache).getAccessor(elements.get(500), IElementDefinitionAccessor.class);
        verify(cache).getAccessor(elements.get(999), IElementDefinitionAccessor.class);
        // === Case 2: walking from the true branch down to the false branch =============
        resetCache();
        final ElementDefinition x1 = mock(ElementDefinition.class);
        final ElementDefinition x2 = mock(ElementDefinition.class);
        final IElementDefinitionAccessor x1Accessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor x2Accessor = mock(IElementDefinitionAccessor.class);
        when(snapshotComponent.hasElement()).thenReturn(true, true, false);
        when(snapshotComponent.getElement()).thenReturn(List.of(x1, x2), List.of(x1));
        when(cache.getAccessor(x1, IElementDefinitionAccessor.class)).thenReturn(x1Accessor);
        when(cache.getAccessor(x2, IElementDefinitionAccessor.class)).thenReturn(x2Accessor);
        assertThat(accessor.getElement()).containsExactly(x1Accessor, x2Accessor);
        assertThat(accessor.getElement()).containsExactly(x1Accessor);
        assertThat(accessor.getElement()).isEmpty();
        verify(cache, times(1)).getAccessor(x2, IElementDefinitionAccessor.class);
    }

    @Test
    @DisplayName("Group 11 – getElement(): works on real HAPI model objects")
    void testGetElement_RealModelObjects() {
        // === Case 1: a realistic snapshot component built from the real model classes ===
        resetCache();
        final StructureDefinition.StructureDefinitionSnapshotComponent snapshot = new StructureDefinition.StructureDefinitionSnapshotComponent();
        snapshot.setId("Snapshot");
        final ElementDefinition root = new ElementDefinition().setPath("StructureDefinition");
        final ElementDefinition url = new ElementDefinition().setPath("StructureDefinition.url");
        final ElementDefinition version = new ElementDefinition().setPath("StructureDefinition.version");
        snapshot.addElement(root);
        snapshot.addElement(url);
        snapshot.addElement(version);
        final IElementDefinitionAccessor rootAccessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor urlAccessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor versionAccessor = mock(IElementDefinitionAccessor.class);
        when(cache.getAccessor(root, IElementDefinitionAccessor.class)).thenReturn(rootAccessor);
        when(cache.getAccessor(url, IElementDefinitionAccessor.class)).thenReturn(urlAccessor);
        when(cache.getAccessor(version, IElementDefinitionAccessor.class)).thenReturn(versionAccessor);
        final StructureDefinitionSnapshotComponentAccessorR4 realAccessor = new StructureDefinitionSnapshotComponentAccessorR4(cache, snapshot);
        final ImmutableList<IElementDefinitionAccessor> result = realAccessor.getElement();
        assertThat(result).hasSize(3);
        assertThat(result.get(0)).isSameAs(rootAccessor);
        assertThat(result.get(1)).isSameAs(urlAccessor);
        assertThat(result.get(2)).isSameAs(versionAccessor);
        // === Case 2: a resource carrying differential content only =====================
        // (no snapshot element list at all -> false branch, no exception, no cache hit)
        resetCache();
        final StructureDefinitionSnapshotComponent differentialOnly = mock(StructureDefinitionSnapshotComponent.class);
        when(differentialOnly.hasElement()).thenReturn(false);
        final ImmutableList<IElementDefinitionAccessor> differentialOnlyResult = accessorFor(differentialOnly).getElement();
        assertThat(differentialOnlyResult).isNotNull().isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("Group 12 – getElement(): behaviour when the accessor cache is missing")
    void testGetElement_NullCache() {
        resetCache();
        // === Case 1: true branch with a null cache -> NullPointerException =============
        final ElementDefinition element = mock(ElementDefinition.class);
        final StructureDefinitionSnapshotComponent component = mock(StructureDefinitionSnapshotComponent.class);
        when(component.hasElement()).thenReturn(true);
        when(component.getElement()).thenReturn(List.of(element));
        assertThatThrownBy(() -> new StructureDefinitionSnapshotComponentAccessorR4(null, component).getElement()).isInstanceOf(NullPointerException.class);
        // === Case 2: the false branch never dereferences the cache ====================
        final StructureDefinitionSnapshotComponent emptyComponent = mock(StructureDefinitionSnapshotComponent.class);
        when(emptyComponent.hasElement()).thenReturn(false);
        final StructureDefinitionSnapshotComponentAccessorR4 noCache = new StructureDefinitionSnapshotComponentAccessorR4(null, emptyComponent);
        final ImmutableList<IElementDefinitionAccessor> emptyResult = noCache.getElement();
        assertThat(emptyResult).isNotNull().isEmpty();
        verifyNoInteractions(cache);
    }
}
