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
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4B_getExtensions_Test {

    /**
     * The wrapped (mocked) FHIR R4B resource.
     */
    private static StructureDefinition wrapped;

    /**
     * The mocked accessor cache which also acts as accessor factory.
     */
    private static IAccessorCache cache;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR4B accessor;

    /**
     * Mocked extensions taken from the wrapped resource.
     */
    private List<Extension> extensions;

    /**
     * Mocked extension accessors returned by the cache.
     */
    private List<IExtensionAccessor> expectedAccessors;

    /**
     * Hand rolled source collection whose traversal contract is broken: every attempt to obtain an iterator (and
     * therefore also to create a stream) fails immediately.
     */
    private static final class BrokenExtensionList extends AbstractList<Extension> {

        @Override
        public Extension get(final int index) {
            throw new UnsupportedOperationException("elements of this list are not addressable");
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public Iterator<Extension> iterator() {
            throw new NoSuchElementException("source collection cannot be traversed");
        }
    }

    /**
     * Emulates a source collection which is modified by another thread while it is being traversed: already obtaining
     * the iterator fails with a {@link ConcurrentModificationException}.
     */
    private static final class ConcurrentlyModifiedExtensionList extends AbstractList<Extension> {

        @Override
        public Extension get(final int index) {
            throw new ConcurrentModificationException("source collection was modified during traversal");
        }

        @Override
        public int size() {
            return 2;
        }

        @Override
        public Iterator<Extension> iterator() {
            throw new ConcurrentModificationException("source collection was modified during traversal");
        }
    }

    /**
     * Minimal polymorphic {@link Extension} implementation used to prove that the mapping lambda only relies on the
     * {@link IExtensionAccessor} type token and does not care about the concrete component class.
     */
    private static final class CustomExtension extends Extension {

        private static final long serialVersionUID = 1L;
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Shared fixtures for all test cases of this class.
        wrapped = mock(StructureDefinition.class);
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh state for every test case (no shared mutable state between tests).
        extensions = List.of();
        expectedAccessors = List.of();
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        extensions = null;
        expectedAccessors = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        wrapped = null;
        cache = null;
    }

    /**
     * Creates a fresh mocked {@link Extension} component.
     */
    private static Extension newComponent() {
        return mock(Extension.class);
    }

    /**
     * Creates a fresh mocked {@link IExtensionAccessor}.
     */
    private static IExtensionAccessor newAccessor() {
        return mock(IExtensionAccessor.class);
    }

    /**
     * Creates a real (non mocked) extension component with the given url.
     */
    private static Extension realExtension(final String url) {
        final var extension = new Extension();
        extension.setUrl(url);
        return extension;
    }

    /**
     * Reflectively replaces the private {@code structureDefinition} field of the object under test. Needed to reach
     * the null-dereference path which cannot be triggered through the public API.
     */
    private static void injectStructureDefinition(final StructureDefinitionAccessorR4B target, final StructureDefinition value) throws Exception {
        final Field field = StructureDefinitionAccessorR4B.class.getDeclaredField("structureDefinition");
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Proves immutability of the given list by its behaviour: every mutator operation must fail fast with an
     * {@link UnsupportedOperationException}. (Guava's {@code ImmutableList} does not expose an {@code isImmutable()}
     * query, hence the behavioural check.)
     */
    private static <E> void assertThatImmutable(final List<E> list) {
        assertThatThrownBy(() -> list.add(null)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> list.clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void test_GetExtensions_EmptyList() {
        // given
        when(wrapped.getExtension()).thenReturn(List.of());
        // when
        final var result = accessor.getExtensions();
        // then
        assertNotNull(result);
        assertInstanceOf(ImmutableList.class, result);
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetExtensions_SingleElement() {
        // given
        final var value1 = mock(Extension.class);
        final var wrappedValue1 = mock(IExtensionAccessor.class);
        when(wrapped.getExtension()).thenReturn(List.of(value1));
        when(cache.getAccessor(value1, IExtensionAccessor.class)).thenReturn(wrappedValue1);
        // when
        final var result = accessor.getExtensions();
        // then
        assertThat(result).containsExactly(wrappedValue1);
        verify(cache).getAccessor(value1, IExtensionAccessor.class);
    }

    @Test
    void test_GetExtensions_ListWithContent() {
        // given
        final var value1 = mock(Extension.class);
        final var value2 = mock(Extension.class);
        final var value3 = mock(Extension.class);
        final var wrappedValue1 = mock(IExtensionAccessor.class);
        final var wrappedValue2 = mock(IExtensionAccessor.class);
        final var wrappedValue3 = mock(IExtensionAccessor.class);
        when(wrapped.getExtension()).thenReturn(List.of(value1, value2, value3));
        when(cache.getAccessor(value1, IExtensionAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IExtensionAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, IExtensionAccessor.class)).thenReturn(wrappedValue3);
        // when
        final var result = accessor.getExtensions();
        // then
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        verify(cache).getAccessor(value1, IExtensionAccessor.class);
        verify(cache).getAccessor(value2, IExtensionAccessor.class);
        verify(cache).getAccessor(value3, IExtensionAccessor.class);
    }

    @Test
    void test_GetExtensions_PreservesOrderAndDuplicates() {
        // given
        final var value1 = mock(Extension.class);
        final var value2 = mock(Extension.class);
        final var wrappedValue1 = mock(IExtensionAccessor.class);
        final var wrappedValue2 = mock(IExtensionAccessor.class);
        when(wrapped.getExtension()).thenReturn(List.of(value1, value2, value1));
        when(cache.getAccessor(value1, IExtensionAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IExtensionAccessor.class)).thenReturn(wrappedValue2);
        // when
        final var result = accessor.getExtensions();
        // then
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue1);
    }

//     @Test
//     void test_GetExtensions_IsIndependentOfWrappedResource() {
//         // given
//         final var value1 = mock(Extension.class);
//         final var wrappedValue1 = mock(IExtensionAccessor.class);
//         when(wrapped.getExtension()).thenReturn(List.of(value1));
//         when(cache.getAccessor(value1, IExtensionAccessor.class)).thenReturn(wrappedValue1);
//         // when
//         final var result = accessor.getExtensions();
//         // then: the result must be immutable (an ImmutableList) and never touch other resources
//         assertThat(result).isNotSameAs(extensions);
//         verify(wrapped).getExtension();
//         verify(wrapped, never()).getExtensionMutable();
//         verifyNoMoreInteractions(wrapped);
//     }

    @Test
    void test_GetExtensions_EmptyExtensionList_ReturnsEmptyImmutableList() {
        // given: a resource without any declared extension
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of());
        // when
        final var result = underTest.getExtensions();
        // then: the stream produces no elements -> empty immutable list, cache never consulted
        assertNotNull(result);
        assertInstanceOf(ImmutableList.class, result);
        assertThat(result).isEmpty();
        assertThatImmutable(result);
        verifyNoInteractions(accessorCache);
    }

    @Test
    void test_GetExtensions_RealResourceWithUninitializedExtensionProperty_ReturnsEmptyList() {
        // given: a real StructureDefinition whose 'extension' property was never set (HAPI exposes an empty list)
        final var resource = new StructureDefinition();
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        // when
        final var result = underTest.getExtensions();
        // then: no NullPointerException, still an empty immutable list
        assertNotNull(result);
        assertThat(result).isEmpty();
        verifyNoInteractions(accessorCache);
    }

    @Test
    void test_GetExtensions_SingleElement_IsResolvedThroughTheCache() {
        // given
        final var component = newComponent();
        final var expected = newAccessor();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component));
        when(accessorCache.getAccessor(component, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final var result = underTest.getExtensions();
        // then
        assertThat(result).containsExactly(expected);
        assertSame(expected, result.get(0));
        verify(accessorCache).getAccessor(component, IExtensionAccessor.class);
        verifyNoMoreInteractions(accessorCache);
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 3, 5, 10 })
    void test_GetExtensions_MultipleElements_PreservesEncounterOrder(final int numberOfExtensions) {
        // given
        final var components = new ArrayList<Extension>();
        final var accessors = new ArrayList<IExtensionAccessor>();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        for (int i = 0; i < numberOfExtensions; i++) {
            final var component = newComponent();
            final var componentAccessor = newAccessor();
            components.add(component);
            accessors.add(componentAccessor);
            when(accessorCache.getAccessor(component, IExtensionAccessor.class)).thenReturn(componentAccessor);
        }
        when(resource.getExtension()).thenReturn(components);
        // when
        final var result = underTest.getExtensions();
        // then: size == number of components, exact encounter order, exactly one cache lookup per component
        assertThat(result).hasSize(numberOfExtensions);
        assertThat(result).containsExactlyElementsOf(accessors);
        verify(accessorCache, times(numberOfExtensions)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        verifyNoMoreInteractions(accessorCache);
    }

    @Test
    void test_GetExtensions_DuplicateComponents_AreRetainedWithoutDeduplication() {
        // given: the very same component instance appears twice in the source list
        final var component1 = newComponent();
        final var component2 = newComponent();
        final var accessor1 = newAccessor();
        final var accessor2 = newAccessor();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(Arrays.asList(component1, component2, component1));
        when(accessorCache.getAccessor(component1, IExtensionAccessor.class)).thenReturn(accessor1);
        when(accessorCache.getAccessor(component2, IExtensionAccessor.class)).thenReturn(accessor2);
        // when
        final var result = underTest.getExtensions();
        // then: no de-duplication, order and repetitions preserved
        assertThat(result).hasSize(3);
        assertThat(result).containsExactly(accessor1, accessor2, accessor1);
        verify(accessorCache, times(2)).getAccessor(component1, IExtensionAccessor.class);
        verify(accessorCache).getAccessor(component2, IExtensionAccessor.class);
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 3 })
    void test_GetExtensions_ReturnedCollectionIsTrulyImmutable(final int numberOfExtensions) {
        // given
        final var components = new ArrayList<Extension>();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        for (int i = 0; i < numberOfExtensions; i++) {
            final var component = newComponent();
            components.add(component);
            when(accessorCache.getAccessor(component, IExtensionAccessor.class)).thenReturn(newAccessor());
        }
        when(resource.getExtension()).thenReturn(components);
        final var probe = newAccessor();
        // when
        final var result = underTest.getExtensions();
        // then: ImmutableList.toImmutableList() contract holds for empty as well as populated results
        assertInstanceOf(ImmutableList.class, result);
        assertThatImmutable(result);
        assertThatThrownBy(() -> result.add(probe)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, probe)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.removeIf(extension -> true)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void test_GetExtensions_ElementsAreExtensionAccessorsProducedByTheCache() {
        // given
        final var component = newComponent();
        final var expected = newAccessor();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component));
        when(accessorCache.getAccessor(component, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final var result = underTest.getExtensions();
        // then: declared element type contract of IStructureDefinitionAccessor#getExtensions()
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(element -> assertInstanceOf(IExtensionAccessor.class, element));
        assertThat(result).containsExactly(expected);
    }

    @Test
    void test_GetExtensions_RuntimeExceptionFromCache_PropagatesUnchanged() {
        // given
        final var component = newComponent();
        final var failure = new IllegalStateException("cannot resolve accessor");
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component));
        when(accessorCache.getAccessor(component, IExtensionAccessor.class)).thenThrow(failure);
        // when / then: the terminal collect operation does not swallow the exception
        assertThatThrownBy(underTest::getExtensions).isSameAs(failure).hasMessage("cannot resolve accessor");
    }

    @Test
    void test_GetExtensions_NullMappingResult_ThrowsNullPointerException() {
        // given: the cache returns null for a component (default mock behaviour)
        final var component = newComponent();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component));
        // when / then: the Immutable collector rejects null elements
        assertThatThrownBy(underTest::getExtensions).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetExtensions_RepeatedInvocations_ReturnEquivalentLists() {
        // given
        final var component = newComponent();
        final var expected = newAccessor();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component));
        when(accessorCache.getAccessor(component, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final var first = underTest.getExtensions();
        final var second = underTest.getExtensions();
        // then: side effect free and idempotent (supports @EqualsAndHashCode based comparisons)
        assertThat(first).isEqualTo(second);
        assertThat(first).hasSameHashCodeAs(second);
    }

    @Test
    void test_GetExtensions_DoesNotFilterModifierExtensions() {
        // given: regular extensions plus one '-modifier' extension
        final var regular = realExtension("http://example.org/ext");
        final var other = realExtension("http://example.org/other");
        final var modifier = realExtension("http://example.org/ext-modifier");
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(regular, other, modifier));
        when(accessorCache.getAccessor(regular, IExtensionAccessor.class)).thenReturn(newAccessor());
        when(accessorCache.getAccessor(other, IExtensionAccessor.class)).thenReturn(newAccessor());
        when(accessorCache.getAccessor(modifier, IExtensionAccessor.class)).thenReturn(newAccessor());
        // when
        final var result = underTest.getExtensions();
        // then: plain pass-through, filtering is the job of getModifierExtensions()
        assertThat(result).hasSize(3);
        verify(accessorCache, times(3)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        verifyNoMoreInteractions(accessorCache);
    }

    @Test
    void test_GetExtensions_DoesNotFlattenNestedChildExtensions() {
        // given: a top level extension carrying two child extensions
        final var parent = realExtension("http://example.org/parent");
        parent.addExtension(realExtension("http://example.org/child1"));
        parent.addExtension(realExtension("http://example.org/child2"));
        final var second = realExtension("http://example.org/second");
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(parent, second));
        when(accessorCache.getAccessor(parent, IExtensionAccessor.class)).thenReturn(newAccessor());
        when(accessorCache.getAccessor(second, IExtensionAccessor.class)).thenReturn(newAccessor());
        // when
        final var result = underTest.getExtensions();
        // then: single level map only - exactly one cache lookup per TOP-LEVEL component
        assertThat(result).hasSize(2);
        verify(accessorCache, times(2)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        verifyNoMoreInteractions(accessorCache);
    }

    @Test
    void test_GetExtensions_DoesNotValidateComponentContents() {
        // given: components without url and without any value part
        final var withoutUrl = new Extension();
        final var blankUrl = realExtension("");
        final var populated = realExtension("http://example.org/populated");
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(Arrays.asList(withoutUrl, blankUrl, populated));
        when(accessorCache.getAccessor(withoutUrl, IExtensionAccessor.class)).thenReturn(newAccessor());
        when(accessorCache.getAccessor(blankUrl, IExtensionAccessor.class)).thenReturn(newAccessor());
        when(accessorCache.getAccessor(populated, IExtensionAccessor.class)).thenReturn(newAccessor());
        // when
        final var result = underTest.getExtensions();
        // then: no sanity checks, no skipping, no short circuiting
        assertThat(result).hasSize(3);
        verify(accessorCache, times(3)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        verifyNoMoreInteractions(accessorCache);
    }

    @Test
    void test_GetExtensions_ResultIsDetachedSnapshotFromTheSourceList() {
        // given: a real resource with a mutable internal extension list
        final var resource = new StructureDefinition();
        final var first = realExtension("http://example.org/a");
        final var second = realExtension("http://example.org/b");
        resource.setExtension(new ArrayList<>(List.of(first, second)));
        final var accessorCache = mock(IAccessorCache.class);
        final var firstAccessor = newAccessor();
        final var secondAccessor = newAccessor();
        when(accessorCache.getAccessor(first, IExtensionAccessor.class)).thenReturn(firstAccessor);
        when(accessorCache.getAccessor(second, IExtensionAccessor.class)).thenReturn(secondAccessor);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        // when: take a snapshot and then mutate the source afterwards
        final var result = underTest.getExtensions();
        resource.getExtension().clear();
        // then: the snapshot is unaffected
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(firstAccessor, secondAccessor);
    }

    @Test
    void test_GetExtensions_AfterResettingExtensionsToNull_ReturnsEmptyList() {
        // given
        final var resource = new StructureDefinition();
        final var first = realExtension("http://example.org/a");
        resource.setExtension(new ArrayList<>(List.of(first)));
        final var accessorCache = mock(IAccessorCache.class);
        final var firstAccessor = newAccessor();
        when(accessorCache.getAccessor(first, IExtensionAccessor.class)).thenReturn(firstAccessor);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        final var before = underTest.getExtensions();
        // when: the source property is reset to null
        resource.setExtension(null);
        final var after = underTest.getExtensions();
        // then: HAPI hands out an empty list, no exception, previous snapshot untouched
        assertThat(before).containsExactly(firstAccessor);
        assertThat(after).isEmpty();
    }

    @Test
    void test_GetExtensions_ResultIsNotBackedByTheSourceCollection() {
        // given
        final var component1 = newComponent();
        final var component2 = newComponent();
        final var backing = new ArrayList<>(List.of(component1, component2));
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(backing);
        when(accessorCache.getAccessor(component1, IExtensionAccessor.class)).thenReturn(newAccessor());
        when(accessorCache.getAccessor(component2, IExtensionAccessor.class)).thenReturn(newAccessor());
        // when
        final var result = underTest.getExtensions();
        backing.add(newComponent());
        backing.remove(0);
        // then: no aliasing / live view over the source collection
        assertThat(result).hasSize(2);
    }

    @Test
    void test_GetExtensions_LargeCollection_ResolvesEverySingleComponent() {
        // given
        final int size = 1000;
        final var components = new ArrayList<Extension>();
        for (int i = 0; i < size; i++) {
            components.add(newComponent());
        }
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        final var sharedAccessor = newAccessor();
        when(resource.getExtension()).thenReturn(components);
        when(accessorCache.getAccessor(any(Extension.class), eq(IExtensionAccessor.class))).thenReturn(sharedAccessor);
        // when
        final var result = underTest.getExtensions();
        // then: nothing truncated, every element resolved through the cache in source order
        assertThat(result).hasSize(size);
        final var captor = ArgumentCaptor.forClass(Extension.class);
        verify(accessorCache, times(size)).getAccessor(captor.capture(), eq(IExtensionAccessor.class));
        assertThat(captor.getAllValues()).containsExactlyElementsOf(components);
    }

    @Test
    void test_GetExtensions_PolymorphicComponent_KeepsTheAccessorTypeToken() {
        // given: a polymorphic Extension implementation
        final var component = new CustomExtension();
        component.setUrl("http://example.org/custom");
        final var expected = newAccessor();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component));
        when(accessorCache.getAccessor(component, IExtensionAccessor.class)).thenReturn(expected);
        // when
        final var result = underTest.getExtensions();
        // then: only the interface type token matters, no ClassCastException
        assertThat(result).containsExactly(expected);
        verify(accessorCache).getAccessor(component, IExtensionAccessor.class);
    }

    @Test
    void test_GetExtensions_NonConformingCacheResult_ThrowsClassCastException() {
        // given: the cache hands out an object which is not an IExtensionAccessor
        final var component = newComponent();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component));
        doReturn(new Object()).when(accessorCache).getAccessor(component, IExtensionAccessor.class);
        // when / then: the implicit checkcast inside the lambda surfaces as a ClassCastException
        assertThatThrownBy(underTest::getExtensions).isInstanceOf(ClassCastException.class);
    }

    @Test
    void test_GetExtensions_FailureOnSecondComponent_AbortsImmediately() {
        // given
        final var component1 = newComponent();
        final var component2 = newComponent();
        final var expected = newAccessor();
        final var failure = new IllegalStateException("second component cannot be resolved");
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component1, component2));
        when(accessorCache.getAccessor(component1, IExtensionAccessor.class)).thenReturn(expected);
        when(accessorCache.getAccessor(component2, IExtensionAccessor.class)).thenThrow(failure);
        // when / then: fail fast, no partially built list escapes
        assertThatThrownBy(underTest::getExtensions).isSameAs(failure);
        verify(accessorCache).getAccessor(component1, IExtensionAccessor.class);
        verify(accessorCache).getAccessor(component2, IExtensionAccessor.class);
        verifyNoMoreInteractions(accessorCache);
    }

    @Test
    void test_GetExtensions_AlwaysRequestsTheExtensionAccessorTypeToken() {
        // given
        final var component1 = newComponent();
        final var component2 = newComponent();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component1, component2));
        when(accessorCache.getAccessor(any(Extension.class), eq(IExtensionAccessor.class))).thenReturn(newAccessor());
        // when
        underTest.getExtensions();
        // then: (componentInstance, IExtensionAccessor.class) for every element
        final var components = ArgumentCaptor.forClass(Extension.class);
        final var types = ArgumentCaptor.forClass(Class.class);
        verify(accessorCache, times(2)).getAccessor(components.capture(), types.capture());
        assertThat(components.getAllValues()).containsExactly(component1, component2);
        assertThat(types.getAllValues()).containsOnly(IExtensionAccessor.class);
    }

    @Test
    void test_GetExtensions_StructurallyIdenticalResources_ProduceEqualLists() {
        // given: two structurally identical but distinct resources
        final var resourceA = new StructureDefinition();
        final var extensionA = realExtension("http://example.org/same");
        resourceA.setExtension(new ArrayList<>(List.of(extensionA)));
        final var resourceB = new StructureDefinition();
        final var extensionB = realExtension("http://example.org/same");
        resourceB.setExtension(new ArrayList<>(List.of(extensionB)));
        final var cacheA = mock(IAccessorCache.class);
        final var cacheB = mock(IAccessorCache.class);
        final var sharedAccessor = newAccessor();
        when(cacheA.getAccessor(extensionA, IExtensionAccessor.class)).thenReturn(sharedAccessor);
        when(cacheB.getAccessor(extensionB, IExtensionAccessor.class)).thenReturn(sharedAccessor);
        final var underTestA = new StructureDefinitionAccessorR4B(cacheA, resourceA);
        final var underTestB = new StructureDefinitionAccessorR4B(cacheB, resourceB);
        // when
        final var listA = underTestA.getExtensions();
        final var listB = underTestB.getExtensions();
        // then
        assertThat(listA).isEqualTo(listB);
        assertThat(listA).hasSameHashCodeAs(listB);
    }

    @Test
    void test_GetExtensions_PreservesCacheInstanceIdentity() {
        // given
        final var component1 = newComponent();
        final var component2 = newComponent();
        final var accessor1 = newAccessor();
        final var accessor2 = newAccessor();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component1, component2));
        when(accessorCache.getAccessor(component1, IExtensionAccessor.class)).thenReturn(accessor1);
        when(accessorCache.getAccessor(component2, IExtensionAccessor.class)).thenReturn(accessor2);
        // when
        final var result = underTest.getExtensions();
        // then: no interning, copying or re-wrapping
        assertSame(accessor1, result.get(0));
        assertSame(accessor2, result.get(1));
    }

    @Test
    void test_GetExtensions_DoesNotMemoizeTheDerivedList() {
        // given
        final var component = newComponent();
        final var expected = newAccessor();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component));
        when(accessorCache.getAccessor(component, IExtensionAccessor.class)).thenReturn(expected);
        // when: two independent invocations
        final var first = underTest.getExtensions();
        final var second = underTest.getExtensions();
        // then: a fresh round of cache lookups per invocation
        assertThat(first).containsExactly(expected);
        assertThat(second).containsExactly(expected);
        verify(accessorCache, times(2)).getAccessor(component, IExtensionAccessor.class);
        verify(resource, times(2)).getExtension();
    }

    @Test
    void test_GetExtensions_ConcurrentInvocations_ReturnConsistentImmutableLists() throws Exception {
        // given
        final var component1 = newComponent();
        final var component2 = newComponent();
        final var accessor1 = newAccessor();
        final var accessor2 = newAccessor();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component1, component2));
        when(accessorCache.getAccessor(component1, IExtensionAccessor.class)).thenReturn(accessor1);
        when(accessorCache.getAccessor(component2, IExtensionAccessor.class)).thenReturn(accessor2);
        final int threadCount = 8;
        final var startSignal = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(threadCount)) {
            final var futures = new ArrayList<Future<ImmutableList<IExtensionAccessor>>>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    startSignal.await();
                    return underTest.getExtensions();
                }));
            }
            startSignal.countDown();
            // when / then: every thread observes a complete, consistent list
            for (final Future<ImmutableList<IExtensionAccessor>> future : futures) {
                final var result = future.get(30, TimeUnit.SECONDS);
                assertThat(result).hasSize(2);
                assertThat(result).containsExactly(accessor1, accessor2);
                assertThatImmutable(result);
            }
        }
    }

    @Test
    void test_GetExtensions_SupportsReadOnlyCollectionApi_AndRejectsMutators() {
        // given
        final var component1 = newComponent();
        final var component2 = newComponent();
        final var component3 = newComponent();
        final var accessor1 = newAccessor();
        final var accessor2 = newAccessor();
        final var accessor3 = newAccessor();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component1, component2, component3));
        when(accessorCache.getAccessor(component1, IExtensionAccessor.class)).thenReturn(accessor1);
        when(accessorCache.getAccessor(component2, IExtensionAccessor.class)).thenReturn(accessor2);
        when(accessorCache.getAccessor(component3, IExtensionAccessor.class)).thenReturn(accessor3);
        // when
        final var result = underTest.getExtensions();
        // then: read side works, mutators fail fast
        assertThat(result).hasSize(3).isNotEmpty();
        assertThat(result.contains(accessor2)).isTrue();
        assertThat(result.indexOf(accessor3)).isEqualTo(2);
        assertThat(result.stream().toList()).containsExactly(accessor1, accessor2, accessor3);
        assertThat(result.listIterator().next()).isSameAs(accessor1);
        assertThatThrownBy(() -> result.set(0, accessor1)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.removeIf(extension -> true)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void test_GetExtensions_NullWrappedResource_ThrowsNullPointerException() throws Exception {
        // given: the wrapped resource reference is detached (earliest dereference point of the method)
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, mock(StructureDefinition.class));
        injectStructureDefinition(underTest, null);
        // when / then
        assertThatThrownBy(underTest::getExtensions).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(accessorCache);
    }

    @Test
    void test_GetExtensions_NullExtensionList_ThrowsNullPointerException() {
        // given: the source collection is explicitly null (no guard against null collections)
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(null);
        // when / then: '.stream()' on null fails before the mapping lambda is ever executed
        assertThatThrownBy(underTest::getExtensions).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(accessorCache);
    }

    @Test
    void test_GetExtensions_NullCache_ThrowsNullPointerExceptionInsideTheMappingLambda() {
        // given: an accessor without an injected cache
        final var component = newComponent();
        final var resource = mock(StructureDefinition.class);
        when(resource.getExtension()).thenReturn(List.of(component));
        // when / then: dereferencing the null cache inside the lambda aborts the terminal operation
        assertThatThrownBy(() -> new StructureDefinitionAccessorR4B(null, resource).getExtensions()).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetExtensions_ErrorFromCache_PropagatesUnchanged() {
        // given
        final var component = newComponent();
        final var error = new AssertionError("cache exploded");
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component));
        when(accessorCache.getAccessor(component, IExtensionAccessor.class)).thenThrow(error);
        // when / then: Throwable subclasses are neither wrapped nor swallowed
        assertThatThrownBy(underTest::getExtensions).isSameAs(error);
    }

    @Test
    void test_GetExtensions_TypedExceptionWithCause_PreservesMessageAndCause() {
        // given
        final var component = newComponent();
        final var cause = new IllegalArgumentException("malformed url");
        final var failure = new IllegalStateException("cannot resolve accessor", cause);
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component));
        when(accessorCache.getAccessor(component, IExtensionAccessor.class)).thenThrow(failure);
        // when / then: full fidelity of type, message and cause chain
        assertThatThrownBy(underTest::getExtensions).isSameAs(failure).hasMessage("cannot resolve accessor").hasCause(cause);
    }

    @Test
    void test_GetExtensions_FailureOnLastComponent_DiscardsTheResolvedPrefix() {
        // given: all but the last component resolve successfully
        final var component1 = newComponent();
        final var component2 = newComponent();
        final var component3 = newComponent();
        final var failure = new IllegalStateException("last component cannot be resolved");
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component1, component2, component3));
        when(accessorCache.getAccessor(component1, IExtensionAccessor.class)).thenReturn(newAccessor());
        when(accessorCache.getAccessor(component2, IExtensionAccessor.class)).thenReturn(newAccessor());
        when(accessorCache.getAccessor(component3, IExtensionAccessor.class)).thenThrow(failure);
        // when / then: no prefix of the result can leak to the caller
        assertThatThrownBy(underTest::getExtensions).isSameAs(failure);
        verify(accessorCache, times(3)).getAccessor(any(Extension.class), eq(IExtensionAccessor.class));
        verifyNoMoreInteractions(accessorCache);
    }

    @Test
    void test_GetExtensions_NullComponent_IsRejectedByTheImmutableCollector() {
        // given: a source list containing a null element (no null filtering is performed)
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(Arrays.asList((Extension) null));
        // when / then: the Immutable collector rejects the null mapping result
        assertThatThrownBy(underTest::getExtensions).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetExtensions_NullComponent_IsDelegatedToTheCacheWhenTolerated() {
        // given: the stub cache tolerates a null component
        final var expected = newAccessor();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(Arrays.asList((Extension) null));
        when(accessorCache.getAccessor(isNull(), eq(IExtensionAccessor.class))).thenReturn(expected);
        // when
        final var result = underTest.getExtensions();
        // then: the method neither validates nor skips null components
        assertThat(result).hasSize(1);
        assertSame(expected, result.get(0));
        verify(accessorCache).getAccessor(isNull(), eq(IExtensionAccessor.class));
    }

    @Test
    void test_GetExtensions_SourceCollectionWithBrokenIterator_PropagatesNoSuchElementException() {
        // given: a source collection which cannot be traversed at all
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(new BrokenExtensionList());
        // when / then: the traversal contract of the source collection is inherited unchanged
        assertThatThrownBy(underTest::getExtensions).isInstanceOf(NoSuchElementException.class);
        verifyNoInteractions(accessorCache);
    }

    @Test
    void test_GetExtensions_SourceListModifiedDuringTraversal_SurfacesConcurrentModification() {
        // given: a source collection which is modified while being traversed (no defensive snapshot is taken)
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(new ConcurrentlyModifiedExtensionList());
        // when / then: the CME escapes from the terminal operation, no list is produced
        assertThatThrownBy(underTest::getExtensions).isInstanceOf(ConcurrentModificationException.class);
        verifyNoInteractions(accessorCache);
    }

    @Test
    void test_GetExtensions_UnmodifiableSourceList_IsFullySupported() {
        // given: a read-only source collection
        final var component1 = newComponent();
        final var component2 = newComponent();
        final var accessor1 = newAccessor();
        final var accessor2 = newAccessor();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(ImmutableList.of(component1, component2));
        when(accessorCache.getAccessor(component1, IExtensionAccessor.class)).thenReturn(accessor1);
        when(accessorCache.getAccessor(component2, IExtensionAccessor.class)).thenReturn(accessor2);
        // when
        final var result = underTest.getExtensions();
        // then: the source is only read, never mutated
        assertThat(result).containsExactly(accessor1, accessor2);
    }

    @Test
    void test_GetExtensions_RecoveryAfterAFailingCacheInvocation() {
        // given: a temporarily broken cache
        final var component = newComponent();
        final var expected = newAccessor();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component));
        when(accessorCache.getAccessor(component, IExtensionAccessor.class)).thenThrow(new IllegalStateException("temporary failure"));
        // when: first (failing) invocation
        assertThatThrownBy(underTest::getExtensions).isInstanceOf(IllegalStateException.class);
        // and: the cache heals, second invocation
        when(accessorCache.getAccessor(component, IExtensionAccessor.class)).thenReturn(expected);
        final var result = underTest.getExtensions();
        // then: no residual effects from the failed attempt
        assertThat(result).containsExactly(expected);
    }

    @Test
    void test_GetExtensions_RepeatedNullMappingFailuresAreDeterministicAndLeaveTheAccessorUsable() {
        // given: a cache which yields null (default mock behaviour)
        final var component = newComponent();
        final var expected = newAccessor();
        final var resource = mock(StructureDefinition.class);
        final var accessorCache = mock(IAccessorCache.class);
        final var underTest = new StructureDefinitionAccessorR4B(accessorCache, resource);
        when(resource.getExtension()).thenReturn(List.of(component));
        // when: the very same failure happens twice in a row
        assertThatThrownBy(underTest::getExtensions).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(underTest::getExtensions).isInstanceOf(NullPointerException.class);
        // and: after configuring a healthy cache the accessor still works
        when(accessorCache.getAccessor(component, IExtensionAccessor.class)).thenReturn(expected);
        final var result = underTest.getExtensions();
        // then
        assertThat(result).containsExactly(expected);
    }
}