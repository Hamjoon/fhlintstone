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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR5_getExtensions_Test {

    /**
     * Shared, immutable fixture data which does not need to be recreated per test.
     */
    private static List<String> expectedUrls;

    @Mock
    private StructureDefinition wrappedStructureDefinition;

    @Mock
    private IAccessorCache cache;

    private StructureDefinitionAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Static, stateless fixture data used by several test cases.
        expectedUrls = List.of("http://example.com/structure/definition#red", "http://example.com/structure/definition#green", "http://example.com/structure/definition#blue");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a wrapped StructureDefinition and an accessor cache (factory).
        wrappedStructureDefinition = mock(StructureDefinition.class);
        cache = mock(IAccessorCache.class);
        accessor = new StructureDefinitionAccessorR5(cache, wrappedStructureDefinition);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that no mock leaks into another test case.
        accessor = null;
        cache = null;
        wrappedStructureDefinition = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        expectedUrls = null;
    }

    @Test
    @DisplayName("getExtensions() returns an empty list if the wrapped resource has no extensions")
    void test_GetExtensions_NoList() {
        // Given
        when(wrappedStructureDefinition.getExtension()).thenReturn(List.of());
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // Then
        assertThat(result).isEmpty();
        verify(wrappedStructureDefinition).getExtension();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getExtensions() returns an empty list if the wrapped resource provides an empty list")
    void test_GetExtensions_EmptyList() {
        // Given
        when(wrappedStructureDefinition.getExtension()).thenReturn(List.of());
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // Then
        assertThat(result).isNotNull();
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThat(result).hasSize(0);
    }

    @Test
    @DisplayName("getExtensions() maps every extension of the wrapped resource via the accessor cache")
    void test_GetExtensions_ListWithContent() {
        // Given
        final var value1 = mock(Extension.class);
        final var value2 = mock(Extension.class);
        final var value3 = mock(Extension.class);
        when(wrappedStructureDefinition.getExtension()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(IExtensionAccessor.class);
        final var wrappedValue2 = mock(IExtensionAccessor.class);
        final var wrappedValue3 = mock(IExtensionAccessor.class);
        when(cache.getAccessor(eq(value1), eq(IExtensionAccessor.class))).thenReturn(wrappedValue1);
        when(cache.getAccessor(eq(value2), eq(IExtensionAccessor.class))).thenReturn(wrappedValue2);
        when(cache.getAccessor(eq(value3), eq(IExtensionAccessor.class))).thenReturn(wrappedValue3);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // Then
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        assertThat(result).containsExactlyInAnyOrder(wrappedValue1, wrappedValue2, wrappedValue3);
        verify(cache).getAccessor(value1, IExtensionAccessor.class);
        verify(cache).getAccessor(value2, IExtensionAccessor.class);
        verify(cache).getAccessor(value3, IExtensionAccessor.class);
    }

    @Test
    @DisplayName("getExtensions() preserves the original order of the wrapped extensions")
    void test_GetExtensions_PreservesOrder() {
        // Given
        final var value1 = mock(Extension.class);
        final var value2 = mock(Extension.class);
        when(wrappedStructureDefinition.getExtension()).thenReturn(List.of(value1, value2));
        final var wrappedValue1 = mock(IExtensionAccessor.class);
        final var wrappedValue2 = mock(IExtensionAccessor.class);
        when(cache.getAccessor(value1, IExtensionAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IExtensionAccessor.class)).thenReturn(wrappedValue2);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // Then
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2);
        assertThat(result.get(0)).isSameAs(wrappedValue1);
        assertThat(result.get(1)).isSameAs(wrappedValue2);
    }

    @Test
    @DisplayName("getExtensions() returns a consistent result for repeated invocations")
    void test_GetExtensions_IsRepeatable() {
        // Given
        final var value1 = mock(Extension.class);
        when(wrappedStructureDefinition.getExtension()).thenReturn(List.of(value1));
        final var wrappedValue1 = mock(IExtensionAccessor.class);
        when(cache.getAccessor(value1, IExtensionAccessor.class)).thenReturn(wrappedValue1);
        // When
        final ImmutableList<IExtensionAccessor> first = accessor.getExtensions();
        final ImmutableList<IExtensionAccessor> second = accessor.getExtensions();
        // Then
        assertThat(first).isEqualTo(second);
        assertThat(first).containsExactly(wrappedValue1);
    }

    @Test
    @DisplayName("getExtensions() is independent from other accessor instances")
    void test_GetExtensions_InstancesAreIndependent() {
        // Given
        final var otherWrapped = mock(StructureDefinition.class);
        final var otherCache = mock(IAccessorCache.class);
        final var otherAccessor = new StructureDefinitionAccessorR5(otherCache, otherWrapped);
        final var value1 = mock(Extension.class);
        when(wrappedStructureDefinition.getExtension()).thenReturn(List.of(value1));
        when(otherWrapped.getExtension()).thenReturn(List.of());
        final var wrappedValue1 = mock(IExtensionAccessor.class);
        when(cache.getAccessor(value1, IExtensionAccessor.class)).thenReturn(wrappedValue1);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        final ImmutableList<IExtensionAccessor> otherResult = otherAccessor.getExtensions();
        // Then
        assertThat(result).containsExactly(wrappedValue1);
        assertThat(otherResult).isEmpty();
        assertThat(result).isNotEqualTo(otherResult);
    }

    @Test
    @DisplayName("getExtensions() returns an empty, non-null immutable list if no extensions exist")
    void test_GetExtensions_EmptyExtensionCollection() {
        // --- Case 1: the 'extension' element list of the resource is empty --------------
        when(wrappedStructureDefinition.getExtension()).thenReturn(List.of());
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // Then: streaming over an empty collection yields an empty immutable list ...
        assertThat(result).isNotNull();
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThat(result).isEmpty();
        assertThat(result).hasSize(0);
        // ... and the cache is never consulted.
        verify(wrappedStructureDefinition).getExtension();
        verifyNoInteractions(cache);
        // --- Case 2: a brand new, completely unset StructureDefinition (real object) ----
        // All elements are unset, therefore getExtension() delivers an empty list and the
        // accessor must not fail with a NullPointerException nor return null.
        final StructureDefinition unsetResource = new StructureDefinition();
        final StructureDefinitionAccessorR5 unsetAccessor = new StructureDefinitionAccessorR5(cache, unsetResource);
        // When
        final ImmutableList<IExtensionAccessor> unsetResult = unsetAccessor.getExtensions();
        // Then
        assertThat(unsetResult).isNotNull();
        assertThat(unsetResult).isEmpty();
        // Still no accessor creation happened for an empty component list.
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getExtensions() maps a single extension component to exactly one accessor")
    void test_GetExtensions_SingleExtensionMapping() {
        // --- Case 1: the wrapped resource carries exactly one (populated) extension -----
        final Extension single = new Extension().setUrl("http://example.com/ext/1");
        single.setValue(new StringType("urn:example:single-value"));
        when(wrappedStructureDefinition.getExtension()).thenReturn(List.of(single));
        final IExtensionAccessor expectedAccessor = mock(IExtensionAccessor.class);
        when(cache.getAccessor(single, IExtensionAccessor.class)).thenReturn(expectedAccessor);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // Then: list of size 1 whose sole element is the accessor delivered by the cache
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(IExtensionAccessor.class);
        assertThat(result.get(0)).isSameAs(expectedAccessor);
        verify(cache).getAccessor(single, IExtensionAccessor.class);
        verifyNoMoreInteractions(cache);
        // --- Case 2: boundary case – a minimally populated component (only url set) -----
        // All remaining properties stay null; the mapping must not fail on such a sparse
        // component and must still deliver exactly one accessor.
        final Extension sparse = new Extension().setUrl("http://example.com/ext/sparse");
        final StructureDefinition sparseResource = mock(StructureDefinition.class);
        when(sparseResource.getExtension()).thenReturn(List.of(sparse));
        final IAccessorCache sparseCache = mock(IAccessorCache.class);
        final IExtensionAccessor sparseAccessor = mock(IExtensionAccessor.class);
        when(sparseCache.getAccessor(sparse, IExtensionAccessor.class)).thenReturn(sparseAccessor);
        // When
        final ImmutableList<IExtensionAccessor> sparseResult = new StructureDefinitionAccessorR5(sparseCache, sparseResource).getExtensions();
        // Then
        assertThat(sparseResult).isNotNull().hasSize(1);
        assertThat(sparseResult.get(0)).isSameAs(sparseAccessor);
        verify(sparseCache).getAccessor(sparse, IExtensionAccessor.class);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @DisplayName("getExtensions() maps several extensions completely and in their original order")
    @CsvSource({ "three distinct extensions preserve their insertion order, 3, false", "two equal valued extensions are both retained, 2, true", "one hundred extensions are all mapped, 100, false" })
    void test_GetExtensions_MultipleExtensions(final String scenario, final int expectedSize, final boolean duplicatedComponents) {
        // Given: build the requested amount of extension components
        final List<Extension> source = new ArrayList<>();
        for (int i = 0; i < expectedSize; i++) {
            if (duplicatedComponents) {
                // Equal in value but distinct instances – mirrors two identical elements.
                source.add(new Extension().setUrl(expectedUrls.get(0)));
            } else {
                final String url = i < expectedUrls.size() ? expectedUrls.get(i) : "http://example.com/ext/" + i;
                source.add(new Extension().setUrl(url));
            }
        }
        when(wrappedStructureDefinition.getExtension()).thenReturn(source);
        // The cache hands out a stable mock per (equal) component, so that the expected
        // outcome can be derived from the source list afterwards.
        final Map<Extension, IExtensionAccessor> mapped = new HashMap<>();
        when(cache.getAccessor(any(Extension.class), eq(IExtensionAccessor.class))).thenAnswer(invocation -> {
            final Extension component = invocation.getArgument(0);
            return mapped.computeIfAbsent(component, key -> mock(IExtensionAccessor.class));
        });
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // Then: no component is dropped and the original order is preserved
        assertThat(result).hasSize(expectedSize);
        assertThat(result).hasSameSizeAs(source);
        final List<IExtensionAccessor> expected = new ArrayList<>();
        for (final Extension component : source) {
            expected.add(mapped.get(component));
        }
        assertThat(result).containsExactlyElementsOf(expected);
        verify(cache, times(expectedSize)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("getExtensions() delegates every component to the cache and propagates cache errors")
    void test_GetExtensions_CacheDelegationBehaviour() {
        // --- Case 1 + 2: delegation of every component and identity of the returned -----
        // --- accessors (the very same objects supplied by the cache) --------------------
        final Extension e1 = new Extension().setUrl("http://example.com/ext/e1");
        final Extension e2 = new Extension().setUrl("http://example.com/ext/e2");
        when(wrappedStructureDefinition.getExtension()).thenReturn(List.of(e1, e2));
        final IExtensionAccessor cached1 = mock(IExtensionAccessor.class);
        final IExtensionAccessor cached2 = mock(IExtensionAccessor.class);
        when(cache.getAccessor(e1, IExtensionAccessor.class)).thenReturn(cached1);
        when(cache.getAccessor(e2, IExtensionAccessor.class)).thenReturn(cached2);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // Then: exactly two cache calls, each with the target type IExtensionAccessor.class
        verify(cache, times(1)).getAccessor(e1, IExtensionAccessor.class);
        verify(cache, times(1)).getAccessor(e2, IExtensionAccessor.class);
        verify(cache, times(2)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        verifyNoMoreInteractions(cache);
        // ... and the list contains precisely the cached objects (no copying/wrapping)
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(cached1);
        assertThat(result.get(1)).isSameAs(cached2);
        assertThat(result).containsExactly(cached1, cached2);
        // --- Case 3: error path – an exception raised by the cache bubbles up -----------
        final Extension failingComponent = new Extension().setUrl("http://example.com/ext/failing");
        final StructureDefinition failingResource = mock(StructureDefinition.class);
        when(failingResource.getExtension()).thenReturn(List.of(failingComponent));
        final IAccessorCache failingCache = mock(IAccessorCache.class);
        when(failingCache.getAccessor(failingComponent, IExtensionAccessor.class)).thenThrow(new IllegalArgumentException("no accessor available"));
        final StructureDefinitionAccessorR5 failingAccessor = new StructureDefinitionAccessorR5(failingCache, failingResource);
        // When / Then: the runtime exception is propagated unchanged (no wrapping)
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, failingAccessor::getExtensions);
        assertThat(thrown).hasMessage("no accessor available");
        verify(failingCache, times(1)).getAccessor(failingComponent, IExtensionAccessor.class);
    }

    @Test
    @DisplayName("getExtensions() returns an immutable Guava list with a stable contract")
    void test_GetExtensions_ReturnTypeAndImmutabilityContract() {
        // Given
        final Extension single = new Extension().setUrl("http://example.com/ext/single");
        when(wrappedStructureDefinition.getExtension()).thenReturn(List.of(single));
        final IExtensionAccessor cached = mock(IExtensionAccessor.class);
        when(cache.getAccessor(single, IExtensionAccessor.class)).thenReturn(cached);
        // --- Case 1: the concrete return type is Guava's ImmutableList ------------------
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        assertThat(result).isNotNull();
        assertThat(result).isInstanceOf(ImmutableList.class);
        // assignable to the type declared by the interface signature
        final ImmutableList<IExtensionAccessor> asDeclaredType = result;
        assertThat(asDeclaredType).containsExactly(cached);
        // --- Case 2: every mutation attempt is rejected ---------------------------------
        assertThatThrownBy(() -> result.add(mock(IExtensionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, mock(IExtensionAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        // ... while the content stays intact and readable
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(cached);
        // --- Case 3: repeated invocations deliver consistent, non-null results ----------
        final ImmutableList<IExtensionAccessor> second = accessor.getExtensions();
        assertThat(second).isNotNull();
        assertThat(second).isEqualTo(result);
        assertThat(second).containsExactly(cached);
        // the underlying resource is neither mutated nor consumed
        verify(wrappedStructureDefinition, times(2)).getExtension();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @DisplayName("getExtensions() maps only top level components of complex extensions")
    @ValueSource(strings = { "nested child extensions", "modifier style complex extension", "sparse component with id only" })
    void test_GetExtensions_NestedAndComplexStructures(final String scenario) {
        // Given: build the described (complex) extension component
        final Extension component = new Extension();
        switch(scenario) {
            case "nested child extensions":
                component.setUrl("http://example.com/ext/parent");
                component.addExtension(new Extension().setUrl("http://example.com/ext/child-a"));
                component.addExtension(new Extension().setUrl("http://example.com/ext/child-b"));
                break;
            case "modifier style complex extension":
                // NOTE: the "modifierExtension" flag belongs to the owning element and is not
                // a property of the extension component itself, hence it cannot influence the
                // mapping performed by getExtensions(). Nested children are attached anyway.
                component.setUrl("http://example.com/ext/modifier-parent");
                component.addExtension(new Extension().setUrl("http://example.com/ext/modifier-child"));
                break;
            default:
                // "sparse component with id only"
                component.setId("extension-with-id-only");
                break;
        }
        when(wrappedStructureDefinition.getExtension()).thenReturn(List.of(component));
        final IExtensionAccessor cached = mock(IExtensionAccessor.class);
        when(cache.getAccessor(component, IExtensionAccessor.class)).thenReturn(cached);
        // When
        final ImmutableList<IExtensionAccessor> result = accessor.getExtensions();
        // Then: only the direct/top level component is mapped – children are never flattened
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isSameAs(cached);
        verify(cache, times(1)).getAccessor(component, IExtensionAccessor.class);
        verify(cache, times(1)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
    }

    @Test
    @DisplayName("getExtensions() re-reads the source and returns defensive snapshots")
    void test_GetExtensions_RepeatabilityAndIsolationFromSourceMutations() {
        // --- Case 1: a component added AFTER the first invocation -----------------------
        final List<Extension> mutableSource = new ArrayList<>();
        final Extension e1 = new Extension().setUrl(expectedUrls.get(0));
        final Extension e2 = new Extension().setUrl(expectedUrls.get(1));
        mutableSource.add(e1);
        when(wrappedStructureDefinition.getExtension()).thenReturn(mutableSource);
        final IExtensionAccessor cached1 = mock(IExtensionAccessor.class);
        final IExtensionAccessor cached2 = mock(IExtensionAccessor.class);
        when(cache.getAccessor(e1, IExtensionAccessor.class)).thenReturn(cached1);
        when(cache.getAccessor(e2, IExtensionAccessor.class)).thenReturn(cached2);
        // Given: initial snapshot with exactly one component
        final ImmutableList<IExtensionAccessor> snapshot = accessor.getExtensions();
        assertThat(snapshot).hasSize(1);
        assertThat(snapshot).containsExactly(cached1);
        verify(cache, times(1)).getAccessor(e1, IExtensionAccessor.class);
        verify(cache, never()).getAccessor(e2, IExtensionAccessor.class);
        // When: the source grows afterwards and getExtensions() is called again
        mutableSource.add(e2);
        final ImmutableList<IExtensionAccessor> refreshed = accessor.getExtensions();
        // Then: the old snapshot is untouched, the new call reflects the current source
        assertThat(snapshot).hasSize(1);
        assertThat(snapshot).containsExactly(cached1);
        assertThat(refreshed).hasSize(2);
        assertThat(refreshed).containsExactly(cached1, cached2);
        verify(cache, times(2)).getAccessor(e1, IExtensionAccessor.class);
        // --- Case 2: a component removed AFTER the invocation ---------------------------
        final Extension r1 = new Extension().setUrl(expectedUrls.get(0));
        final Extension r2 = new Extension().setUrl(expectedUrls.get(1));
        final List<Extension> mutableSource2 = new ArrayList<>(List.of(r1, r2));
        final StructureDefinition removableResource = mock(StructureDefinition.class);
        when(removableResource.getExtension()).thenReturn(mutableSource2);
        final IAccessorCache removableCache = mock(IAccessorCache.class);
        final IExtensionAccessor cachedR1 = mock(IExtensionAccessor.class);
        final IExtensionAccessor cachedR2 = mock(IExtensionAccessor.class);
        when(removableCache.getAccessor(r1, IExtensionAccessor.class)).thenReturn(cachedR1);
        when(removableCache.getAccessor(r2, IExtensionAccessor.class)).thenReturn(cachedR2);
        final StructureDefinitionAccessorR5 removableAccessor = new StructureDefinitionAccessorR5(removableCache, removableResource);
        // Given: a snapshot holding both components
        final ImmutableList<IExtensionAccessor> snapshot2 = removableAccessor.getExtensions();
        assertThat(snapshot2).hasSize(2);
        assertThat(snapshot2).containsExactly(cachedR1, cachedR2);
        // When: the first component disappears from the source
        mutableSource2.remove(r1);
        final ImmutableList<IExtensionAccessor> afterRemoval = removableAccessor.getExtensions();
        // Then: the previous snapshot keeps its defensive content, the new call is smaller
        assertThat(snapshot2).hasSize(2);
        assertThat(snapshot2).containsExactly(cachedR1, cachedR2);
        assertThat(afterRemoval).hasSize(1);
        assertThat(afterRemoval).containsExactly(cachedR2);
    }
}
