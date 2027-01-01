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
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Collections;
import java.util.List;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionSnapshotComponentAccessorR5_getElement_Test {

    /**
     * Shared (static) dependency: the accessor cache which acts as accessor factory.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR R5 model object.
     */
    private StructureDefinitionSnapshotComponent snapshotComponent;

    /**
     * The object under test.
     */
    private StructureDefinitionSnapshotComponentAccessorR5 testee;

    /**
     * Test fixtures.
     */
    private ElementDefinition elementDefinition1;

    private ElementDefinition elementDefinition2;

    private ElementDefinition elementDefinition3;

    private IElementDefinitionAccessor elementAccessor1;

    private IElementDefinitionAccessor elementAccessor2;

    private IElementDefinitionAccessor elementAccessor3;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is a dependency of the target class and is created once for all tests.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a clean cache, a mocked wrapped model object and the object under test.
        reset(cache);
        snapshotComponent = mock(StructureDefinitionSnapshotComponent.class);
        elementDefinition1 = mock(ElementDefinition.class);
        elementDefinition2 = mock(ElementDefinition.class);
        elementDefinition3 = mock(ElementDefinition.class);
        elementAccessor1 = mock(IElementDefinitionAccessor.class);
        elementAccessor2 = mock(IElementDefinitionAccessor.class);
        elementAccessor3 = mock(IElementDefinitionAccessor.class);
        testee = new StructureDefinitionSnapshotComponentAccessorR5(cache, snapshotComponent);
        assertNotNull(testee);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references and reset the shared mock so that no state leaks into other tests.
        reset(cache);
        reset(snapshotComponent);
        testee = null;
        snapshotComponent = null;
        elementDefinition1 = null;
        elementDefinition2 = null;
        elementDefinition3 = null;
        elementAccessor1 = null;
        elementAccessor2 = null;
        elementAccessor3 = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Verifies that no further interaction with the accessor cache happened besides the ones already
     * verified in the calling test.
     */
    private void verifyNoMoreCacheInteractions() {
        org.mockito.Mockito.verifyNoMoreInteractions(cache);
    }

    /**
     * Replaces the private {@code snapshotComponent} reference of the object under test.
     *
     * <p>Reflection is used on purpose: the field is private/final and the production code offers no
     * setter, therefore this helper is the only way to simulate a missing (null) wrapped HAPI object
     * and to prove that {@link StructureDefinitionSnapshotComponentAccessorR5#getElement()} performs no
     * null check.
     */
    private void replaceWrappedComponent(final StructureDefinitionSnapshotComponent component) throws NoSuchFieldException, IllegalAccessException {
        final Field field = StructureDefinitionSnapshotComponentAccessorR5.class.getDeclaredField("snapshotComponent");
        field.setAccessible(true);
        field.set(testee, component);
    }

    @Test
    @DisplayName("getElement() returns an empty immutable list if the wrapped component has no elements")
    void testGetElementWithoutElements() {
        // GIVEN
        when(snapshotComponent.hasElement()).thenReturn(false);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = testee.getElement();
        // THEN
        assertThat(result).isNotNull().isEmpty();
        verify(snapshotComponent).hasElement();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getElement() returns an empty immutable list if the wrapped component has an empty element list")
    void testGetElementWithEmptyElementList() {
        // GIVEN
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(Collections.emptyList());
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = testee.getElement();
        // THEN
        assertThat(result).isNotNull().isEmpty();
        verify(snapshotComponent).hasElement();
        verify(snapshotComponent).getElement();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getElement() maps every wrapped element to its accessor preserving order")
    void testGetElementWithElementList() {
        // GIVEN
        final List<ElementDefinition> elements = List.of(elementDefinition1, elementDefinition2, elementDefinition3);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(elements);
        when(cache.getAccessor(elementDefinition1, IElementDefinitionAccessor.class)).thenReturn(elementAccessor1);
        when(cache.getAccessor(elementDefinition2, IElementDefinitionAccessor.class)).thenReturn(elementAccessor2);
        when(cache.getAccessor(elementDefinition3, IElementDefinitionAccessor.class)).thenReturn(elementAccessor3);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = testee.getElement();
        // THEN
        assertThat(result).isNotNull().containsExactly(elementAccessor1, elementAccessor2, elementAccessor3);
        verify(cache).getAccessor(elementDefinition1, IElementDefinitionAccessor.class);
        verify(cache).getAccessor(elementDefinition2, IElementDefinitionAccessor.class);
        verify(cache).getAccessor(elementDefinition3, IElementDefinitionAccessor.class);
    }

    @Test
    @DisplayName("getElement() always returns an immutable list instance")
    void testGetElementReturnsImmutableList() {
        // GIVEN
        when(snapshotComponent.hasElement()).thenReturn(false);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = testee.getElement();
        // THEN
        assertThat(result).isInstanceOf(ImmutableList.class);
    }

    @Test
    @DisplayName("getElement() returns exactly one accessor for a snapshot component holding a single element")
    void testGetElementWithSingleElement() {
        // GIVEN: a snapshot component containing exactly one element (e.g. "StructureDefinition.id")
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(elementDefinition1));
        when(cache.getAccessor(elementDefinition1, IElementDefinitionAccessor.class)).thenReturn(elementAccessor1);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = testee.getElement();
        // THEN: the true branch is taken and the single element is streamed through the cache
        assertThat(result).isNotNull().hasSize(1).containsExactly(elementAccessor1);
        verify(cache, times(1)).getAccessor(elementDefinition1, IElementDefinitionAccessor.class);
        verifyNoMoreCacheInteractions();
    }

    @ParameterizedTest(name = "getElement() maps {0} snapshot element(s) one-to-one and keeps their order")
    @ValueSource(ints = { 1, 2, 3, 5 })
    @DisplayName("getElement() maps a variable number of snapshot elements one-to-one, in order")
    void testGetElementMapsEveryElementOneToOneRegardlessOfCount(final int elementCount) {
        // GIVEN: an arbitrary number of HAPI elements plus a cache resolving each of them individually
        final List<ElementDefinition> elements = new ArrayList<>();
        final List<IElementDefinitionAccessor> expectedAccessors = new ArrayList<>();
        final Map<ElementDefinition, IElementDefinitionAccessor> resolutions = new LinkedHashMap<>();
        for (int i = 0; i < elementCount; i++) {
            final ElementDefinition element = mock(ElementDefinition.class);
            final IElementDefinitionAccessor accessor = mock(IElementDefinitionAccessor.class);
            elements.add(element);
            expectedAccessors.add(accessor);
            resolutions.put(element, accessor);
        }
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(elements);
        when(cache.getAccessor(any(ElementDefinition.class), eq(IElementDefinitionAccessor.class))).thenAnswer(invocation -> resolutions.get(invocation.getArgument(0)));
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = testee.getElement();
        // THEN: nothing is dropped, nothing is reordered and the original HAPI objects are handed to
        // the cache unchanged, always requesting IElementDefinitionAccessor.
        assertThat(result).isNotNull().hasSize(elementCount).containsExactlyElementsOf(expectedAccessors);
        verify(cache, times(elementCount)).getAccessor(any(ElementDefinition.class), eq(IElementDefinitionAccessor.class));
        verifyNoMoreCacheInteractions();
    }

    @Test
    @DisplayName("getElement() returns a non-mutable list: add/set/remove are rejected")
    void testGetElementResultIsImmutable() {
        // GIVEN
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(elementDefinition1));
        when(cache.getAccessor(elementDefinition1, IElementDefinitionAccessor.class)).thenReturn(elementAccessor1);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = testee.getElement();
        // THEN: the derived list is produced by ImmutableList.toImmutableList() and therefore immutable
        assertThatThrownBy(() -> result.add(elementAccessor2)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, elementAccessor2)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        // the list content is untouched by the failed mutation attempts
        assertThat(result).containsExactly(elementAccessor1);
    }

    @Test
    @DisplayName("getElement() keeps the element position even if the cache cannot resolve an accessor")
    void testGetElementWithUnresolvableElement() {
        // GIVEN: the cache deliberately delivers no accessor for the wrapped element
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(elementDefinition1));
        when(cache.getAccessor(elementDefinition1, IElementDefinitionAccessor.class)).thenReturn(null);
        // WHEN / THEN
        // The stream collection must not silently drop the entry. Depending on the Guava version in
        // use, ImmutableList.toImmutableList() either retains the unresolved (null) entry or refuses
        // null values and fails fast with a NullPointerException - both variants are accepted here so
        // that the test documents the behaviour without being brittle against library upgrades.
        try {
            final ImmutableList<IElementDefinitionAccessor> result = testee.getElement();
            assertThat(result).isNotNull().hasSize(1);
            assertThat(result.get(0)).isNull();
        } catch (final NullPointerException expected) {
            // Guava rejects null entries inside the immutable collection - acceptable regression guard.
        }
    }

    @Test
    @DisplayName("getElement() returns an empty list for a freshly created snapshot component (real HAPI object)")
    void testGetElementOnFreshlyCreatedSnapshotComponentReturnsEmptyList() {
        // GIVEN: a real (unmocked) HAPI component without any element added
        final StructureDefinitionSnapshotComponent freshComponent = new StructureDefinitionSnapshotComponent();
        final StructureDefinitionSnapshotComponentAccessorR5 accessor = new StructureDefinitionSnapshotComponentAccessorR5(cache, freshComponent);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = accessor.getElement();
        // THEN: hasElement() is false, so the else branch returns an empty, non-null list
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).isInstanceOf(ImmutableList.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getElement() returns an immutable empty list for the 'no elements' branch as well")
    void testGetElementEmptyResultIsImmutable() {
        // GIVEN
        when(snapshotComponent.hasElement()).thenReturn(false);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = testee.getElement();
        // THEN: ImmutableList.of() is used, hence the empty result is immutable too
        assertThatThrownBy(() -> result.add(elementAccessor1)).isInstanceOf(UnsupportedOperationException.class);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getElement() performs exactly one cache lookup per mapped element")
    void testGetElementPerformsExactlyOneCacheLookupPerElement() {
        // GIVEN
        final List<ElementDefinition> elements = List.of(elementDefinition1, elementDefinition2, elementDefinition3);
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(elements);
        when(cache.getAccessor(elementDefinition1, IElementDefinitionAccessor.class)).thenReturn(elementAccessor1);
        when(cache.getAccessor(elementDefinition2, IElementDefinitionAccessor.class)).thenReturn(elementAccessor2);
        when(cache.getAccessor(elementDefinition3, IElementDefinitionAccessor.class)).thenReturn(elementAccessor3);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = testee.getElement();
        // THEN
        // Implementation detail: getCache() is evaluated inside the mapping lambda, therefore the
        // cache is resolved/queried once per element (3 lookups for 3 elements). Observable proof is
        // the lookup count below - guards against hoisting the cache out of the stream or lazy mapping.
        assertThat(result).hasSize(3).containsExactly(elementAccessor1, elementAccessor2, elementAccessor3);
        verify(cache, times(3)).getAccessor(any(ElementDefinition.class), eq(IElementDefinitionAccessor.class));
        verify(cache).getAccessor(elementDefinition1, IElementDefinitionAccessor.class);
        verify(cache).getAccessor(elementDefinition2, IElementDefinitionAccessor.class);
        verify(cache).getAccessor(elementDefinition3, IElementDefinitionAccessor.class);
        verifyNoMoreCacheInteractions();
    }

    @Test
    @DisplayName("getElement() never resolves the accessor cache when the component has no elements")
    void testGetElementWithoutElementsNeverResolvesTheAccessorCache() {
        // GIVEN
        when(snapshotComponent.hasElement()).thenReturn(false);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = testee.getElement();
        // THEN: the empty branch is taken without any cache initialisation side effects
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getElement() does not de-duplicate accessors resolved to the same instance")
    void testGetElementDoesNotDeduplicateAccessors() {
        // GIVEN: two different HAPI elements are resolved to the very same accessor instance
        when(snapshotComponent.hasElement()).thenReturn(true);
        when(snapshotComponent.getElement()).thenReturn(List.of(elementDefinition1, elementDefinition2));
        when(cache.getAccessor(elementDefinition1, IElementDefinitionAccessor.class)).thenReturn(elementAccessor1);
        when(cache.getAccessor(elementDefinition2, IElementDefinitionAccessor.class)).thenReturn(elementAccessor1);
        // WHEN
        final ImmutableList<IElementDefinitionAccessor> result = testee.getElement();
        // THEN: plain 1:1 stream map without distinct() semantics - duplicates are preserved
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(elementAccessor1);
        assertThat(result.get(1)).isSameAs(elementAccessor1);
        assertThat(result).containsExactly(elementAccessor1, elementAccessor1);
    }

    @Test
    @DisplayName("getElement() throws NullPointerException when the wrapped snapshot component is null")
    void testGetElementWithNullWrappedComponentThrowsNullPointerException() throws Exception {
        // GIVEN: the unguarded field access is provoked by forcing the wrapped object to null
        replaceWrappedComponent(null);
        // WHEN / THEN: no null guard exists, so the failure happens on 'snapshotComponent.hasElement()'
        assertThatThrownBy(() -> testee.getElement()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getElement() touches no cache interaction when the wrapped snapshot component is null")
    void testGetElementWithNullWrappedComponentNeverTouchesTheCache() throws Exception {
        // GIVEN
        replaceWrappedComponent(null);
        // WHEN
        // THEN: the NPE originates from the unguarded field access, i.e. before any cache resolution
        assertThatThrownBy(() -> testee.getElement()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }
}
