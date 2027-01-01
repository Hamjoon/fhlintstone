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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionDifferentialComponentAccessorR4B_getElement_Test {

    /**
     * Mock of the accessor cache (accessor factory) used by the target class.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mock of the wrapped HAPI FHIR R4B model object.
     */
    @Mock
    private StructureDefinitionDifferentialComponent wrapped;

    /**
     * The test subject.
     */
    private StructureDefinitionDifferentialComponentAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        assertNotNull(cache);
        assertNotNull(wrapped);
        // GIVEN: the accessor under test with its (mocked) dependencies
        accessor = new StructureDefinitionDifferentialComponentAccessorR4B(cache, wrapped);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    /**
     * Creates a plain {@link ElementDefinition} identified by the given path/id.
     *
     * @param path the path/id used to distinguish the elements from each other
     * @return a new, otherwise empty element definition
     */
    private static ElementDefinition newElementDefinition(final String path) {
        final ElementDefinition element = new ElementDefinition();
        element.setId(path);
        element.setPath(path);
        return element;
    }

    /**
     * Creates a real {@link ElementDefinition} carrying nested/rich content (cardinality, short name and a
     * type reference) to prove that {@code getElement()} never recurses into such structures.
     *
     * @param path the path/id of the element
     * @return a new element definition with nested content
     */
    private static ElementDefinition newRichElementDefinition(final String path) {
        final ElementDefinition element = newElementDefinition(path);
        element.setShort("A test element");
        element.setMin(0);
        element.setMax("1");
        final ElementDefinition.TypeRefComponent type = new ElementDefinition.TypeRefComponent();
        type.setCode("string");
        element.getType().add(type);
        return element;
    }

    /**
     * Builds an accessor without a differential component. Depending on the implementation, the failure
     * may already happen in the constructor - in that case {@code null} is returned.
     *
     * @param cache the accessor cache to be used
     * @return the accessor or {@code null} if the constructor already failed fast
     */
    private static StructureDefinitionDifferentialComponentAccessorR4B createAccessorWithoutDifferentialComponent(final IAccessorCache cache) {
        try {
            return new StructureDefinitionDifferentialComponentAccessorR4B(cache, null);
        } catch (final NullPointerException e) {
            return null;
        }
    }

    @Test
    void test_GetElement_NoList() {
        // GIVEN
        when(wrapped.hasElement()).thenReturn(false);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // THEN
        assertThat(result).isEmpty();
        verify(wrapped, never()).getElement();
    }

    @Test
    void test_GetElement_EmptyList() {
        // GIVEN
        when(wrapped.hasElement()).thenReturn(true);
        when(wrapped.getElement()).thenReturn(List.of());
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // THEN
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void test_GetElement_ListWithContent() {
        // GIVEN
        final ElementDefinition value1 = mock(ElementDefinition.class);
        final ElementDefinition value2 = mock(ElementDefinition.class);
        final ElementDefinition value3 = mock(ElementDefinition.class);
        final IElementDefinitionAccessor wrappedValue1 = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor wrappedValue2 = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor wrappedValue3 = mock(IElementDefinitionAccessor.class);
        when(wrapped.hasElement()).thenReturn(true);
        when(wrapped.getElement()).thenReturn(List.of(value1, value2, value3));
        when(cache.getAccessor(value1, IElementDefinitionAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IElementDefinitionAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, IElementDefinitionAccessor.class)).thenReturn(wrappedValue3);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // THEN
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        assertSame(wrappedValue1, result.get(0));
        assertSame(wrappedValue2, result.get(1));
        assertSame(wrappedValue3, result.get(2));
    }

    /**
     * Happy path, boundary (single element), order/fidelity, type contract and "no recursion" checks:
     * whenever {@code hasElement()} is {@code true}, {@code getElement()} must map every
     * {@link ElementDefinition} 1:1 onto the accessor delivered by the cache.
     */
    @Test
    void test_GetElement_ReturnsAccessorsWhenElementsArePresent() {
        // CASE 1 + 3 + 4: several elements -> size, order, no nulls, correct accessor type
        // GIVEN
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final StructureDefinitionDifferentialComponent localComponent = mock(StructureDefinitionDifferentialComponent.class);
        final StructureDefinitionDifferentialComponentAccessorR4B localAccessor = new StructureDefinitionDifferentialComponentAccessorR4B(localCache, localComponent);
        final ElementDefinition element1 = newElementDefinition("FhirPatient.id");
        final ElementDefinition element2 = newElementDefinition("FhirPatient.name");
        final ElementDefinition element3 = newElementDefinition("FhirPatient.gender");
        final IElementDefinitionAccessor accessor1 = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor accessor2 = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor accessor3 = mock(IElementDefinitionAccessor.class);
        when(localComponent.hasElement()).thenReturn(true);
        when(localComponent.getElement()).thenReturn(List.of(element1, element2, element3));
        when(localCache.getAccessor(element1, IElementDefinitionAccessor.class)).thenReturn(accessor1);
        when(localCache.getAccessor(element2, IElementDefinitionAccessor.class)).thenReturn(accessor2);
        when(localCache.getAccessor(element3, IElementDefinitionAccessor.class)).thenReturn(accessor3);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = localAccessor.getElement();
        // THEN: exactly one accessor per source element ...
        assertThat(result).hasSize(3);
        // ... insertion order preserved, nothing dropped or duplicated ...
        assertThat(result).containsExactly(accessor1, accessor2, accessor3);
        // ... and no null entries
        assertThat(result).doesNotContainNull();
        // ... every entry is the accessor registered in the cache (type contract)
        assertSame(accessor1, result.get(0));
        assertSame(accessor2, result.get(1));
        assertSame(accessor3, result.get(2));
        assertThat(result).allMatch(entry -> entry instanceof IElementDefinitionAccessor);
        // CASE 2: boundary case with exactly one element
        // GIVEN
        final IAccessorCache singleCache = mock(IAccessorCache.class);
        final StructureDefinitionDifferentialComponent singleComponent = mock(StructureDefinitionDifferentialComponent.class);
        final ElementDefinition onlyElement = newElementDefinition("FhirPatient.active");
        final IElementDefinitionAccessor onlyAccessor = mock(IElementDefinitionAccessor.class);
        when(singleComponent.hasElement()).thenReturn(true);
        when(singleComponent.getElement()).thenReturn(List.of(onlyElement));
        when(singleCache.getAccessor(onlyElement, IElementDefinitionAccessor.class)).thenReturn(onlyAccessor);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> singleResult = new StructureDefinitionDifferentialComponentAccessorR4B(singleCache, singleComponent).getElement();
        // THEN
        assertThat(singleResult).hasSize(1);
        assertThat(singleResult).containsExactly(onlyAccessor);
        // CASE 5: an element carrying rich/nested content is still mapped 1:1 (no recursion)
        // GIVEN
        final IAccessorCache richCache = mock(IAccessorCache.class);
        final StructureDefinitionDifferentialComponent richComponent = mock(StructureDefinitionDifferentialComponent.class);
        final ElementDefinition richElement = newRichElementDefinition("FhirPatient.name");
        final IElementDefinitionAccessor richAccessor = mock(IElementDefinitionAccessor.class);
        when(richComponent.hasElement()).thenReturn(true);
        when(richComponent.getElement()).thenReturn(List.of(richElement));
        when(richCache.getAccessor(richElement, IElementDefinitionAccessor.class)).thenReturn(richAccessor);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> richResult = new StructureDefinitionDifferentialComponentAccessorR4B(richCache, richComponent).getElement();
        // THEN
        assertThat(richResult).containsExactly(richAccessor);
        // the cache is queried exactly once -> getElement() does not descend into child structures
        verify(richCache).getAccessor(richElement, IElementDefinitionAccessor.class);
        verifyNoMoreInteractions(richCache);
    }

    /**
     * Whenever the differential component carries no elements ({@code hasElement() == false}),
     * {@code getElement()} must return a non-null empty list without touching the cache.
     */
    @Test
    void test_GetElement_ReturnsEmptyListWhenNoElementsExist() {
        // CASE 1: the 'element' property was never set -> hasElement() == false
        // GIVEN
        when(wrapped.hasElement()).thenReturn(false);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // THEN
        assertNotNull(result);
        assertThat(result).isEmpty();
        verify(wrapped, never()).getElement();
        verifyNoInteractions(cache);
        // CASE 2: the component explicitly holds an empty element list -> treated like "absent"
        // GIVEN
        when(wrapped.hasElement()).thenReturn(true);
        when(wrapped.getElement()).thenReturn(List.of());
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> emptyListResult = accessor.getElement();
        // THEN
        assertNotNull(emptyListResult);
        assertThat(emptyListResult).isEmpty();
        verifyNoInteractions(cache);
        // CASE 3: null-safety with a real component that carries no elements at all
        // GIVEN
        final StructureDefinitionDifferentialComponent realComponent = new StructureDefinitionDifferentialComponent();
        final IAccessorCache unusedCache = mock(IAccessorCache.class);
        assertThat(realComponent.hasElement()).isFalse();
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> realResult = new StructureDefinitionDifferentialComponentAccessorR4B(unusedCache, realComponent).getElement();
        // THEN: never null, never throws, callers may iterate safely
        assertNotNull(realResult);
        assertThat(realResult).isEmpty();
        verifyNoInteractions(unusedCache);
    }

    /**
     * The result is built with {@code ImmutableList.toImmutableList()} resp. {@code ImmutableList.of()},
     * therefore every mutation attempt has to fail fast with an {@link UnsupportedOperationException}.
     */
    @Test
    void test_GetElement_ReturnsAnImmutableList() {
        // GIVEN: a differential component holding exactly one element
        final ElementDefinition element = newElementDefinition("FhirPatient.name");
        final IElementDefinitionAccessor elementAccessor = mock(IElementDefinitionAccessor.class);
        when(wrapped.hasElement()).thenReturn(true);
        when(wrapped.getElement()).thenReturn(List.of(element));
        when(cache.getAccessor(element, IElementDefinitionAccessor.class)).thenReturn(elementAccessor);
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // CASE 1: adding to the non-empty result is rejected
        assertThrows(UnsupportedOperationException.class, () -> result.add(elementAccessor));
        // CASE 2: removing / replacing / clearing is rejected as well
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> result.set(0, elementAccessor));
        assertThrows(UnsupportedOperationException.class, result::clear);
        // ... and the content stayed untouched
        assertThat(result).containsExactly(elementAccessor);
        // CASE 3: the empty result of the else-branch is unmodifiable, too
        when(wrapped.hasElement()).thenReturn(false);
        final ImmutableList<IElementDefinitionAccessor> emptyResult = accessor.getElement();
        assertThrows(UnsupportedOperationException.class, () -> emptyResult.add(elementAccessor));
        assertThrows(UnsupportedOperationException.class, emptyResult::clear);
        assertThat(emptyResult).isEmpty();
    }

    /**
     * Verifies the delegation to {@link IAccessorCache}: one lookup per source element with the accessor
     * type {@code IElementDefinitionAccessor.class}, stable/repeatable results between invocations.
     */
    @Test
    void test_GetElement_InteractsWithAccessorCache() {
        // GIVEN
        final ElementDefinition element1 = newElementDefinition("FhirPatient.id");
        final ElementDefinition element2 = newElementDefinition("FhirPatient.name");
        final IElementDefinitionAccessor accessor1 = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor accessor2 = mock(IElementDefinitionAccessor.class);
        when(wrapped.hasElement()).thenReturn(true);
        when(wrapped.getElement()).thenReturn(List.of(element1, element2));
        when(cache.getAccessor(element1, IElementDefinitionAccessor.class)).thenReturn(accessor1);
        when(cache.getAccessor(element2, IElementDefinitionAccessor.class)).thenReturn(accessor2);
        // WHEN: getElement() is invoked twice
        final ImmutableList<IElementDefinitionAccessor> first = accessor.getElement();
        final ImmutableList<IElementDefinitionAccessor> second = accessor.getElement();
        // THEN CASE 1: exactly one lookup per element, always with the same accessor type
        verify(cache, times(2)).getAccessor(element1, IElementDefinitionAccessor.class);
        verify(cache, times(2)).getAccessor(element2, IElementDefinitionAccessor.class);
        verifyNoMoreInteractions(cache);
        // THEN CASE 2: repeated invocations deliver equivalent results
        assertThat(second).hasSize(2);
        assertThat(second).isEqualTo(first);
        assertThat(second).containsExactly(accessor1, accessor2);
        // THEN CASE 3: the very same accessor instances are reused (cache reuse keeps identity stable)
        assertSame(first.get(0), second.get(0));
        assertSame(first.get(1), second.get(1));
    }

    /**
     * Robustness checks: a nearly empty {@link ElementDefinition} is still mapped (no filtering), while a
     * failing cache lookup lets the exception bubble up unchanged (no partial list is returned).
     */
    @Test
    void test_GetElement_HandlesDegenerateElementContent() {
        // CASE 1: a minimally populated element is mapped as well (no validation/filtering applied)
        // GIVEN
        final ElementDefinition bareElement = new ElementDefinition();
        final ElementDefinition normalElement = newElementDefinition("FhirPatient.name");
        final IElementDefinitionAccessor bareAccessor = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor normalAccessor = mock(IElementDefinitionAccessor.class);
        when(wrapped.hasElement()).thenReturn(true);
        when(wrapped.getElement()).thenReturn(List.of(bareElement, normalElement));
        when(cache.getAccessor(bareElement, IElementDefinitionAccessor.class)).thenReturn(bareAccessor);
        when(cache.getAccessor(normalElement, IElementDefinitionAccessor.class)).thenReturn(normalAccessor);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // THEN: same size as the source list, order preserved, nothing skipped
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(bareAccessor, normalAccessor);
        // CASE 2: a null entry reaches the cache -> the raised failure propagates unchanged
        // GIVEN
        final IAccessorCache failingCache = mock(IAccessorCache.class);
        final StructureDefinitionDifferentialComponent failingComponent = mock(StructureDefinitionDifferentialComponent.class);
        final ElementDefinition validElement = newElementDefinition("FhirPatient.name");
        when(failingComponent.hasElement()).thenReturn(true);
        when(failingComponent.getElement()).thenReturn(Arrays.asList(validElement, null));
        when(failingCache.getAccessor(isNull(), eq(IElementDefinitionAccessor.class))).thenThrow(new NullPointerException("Cannot create an accessor for a null model."));
        final StructureDefinitionDifferentialComponentAccessorR4B failingAccessor = new StructureDefinitionDifferentialComponentAccessorR4B(failingCache, failingComponent);
        // WHEN / THEN: no partial list, the exception bubbles up
        assertThrows(NullPointerException.class, failingAccessor::getElement);
    }

    /**
     * The focal method performs no null guard on the wrapped component, therefore a missing
     * {@link StructureDefinitionDifferentialComponent} has to fail fast with a
     * {@link NullPointerException} - reproducibly and without degrading into an empty list.
     */
    @Test
    void test_GetElement_ThrowsWhenDifferentialComponentIsNull() {
        // GIVEN: a valid cache, but no differential component
        final IAccessorCache localCache = mock(IAccessorCache.class);
        // CASE 1: invoking getElement() must fail fast
        final StructureDefinitionDifferentialComponentAccessorR4B accessorWithoutComponent = createAccessorWithoutDifferentialComponent(localCache);
        if (accessorWithoutComponent == null) {
            // The constructor itself already refuses a null component (fail-fast) - contract fulfilled.
            verifyNoInteractions(localCache);
            return;
        }
        assertThrows(NullPointerException.class, accessorWithoutComponent::getElement);
        verifyNoInteractions(localCache);
        // CASE 2: the failure is deterministic and reproducible (nothing is memoised)
        assertThrows(NullPointerException.class, accessorWithoutComponent::getElement);
        assertThrows(NullPointerException.class, accessorWithoutComponent::getElement);
    }
}
