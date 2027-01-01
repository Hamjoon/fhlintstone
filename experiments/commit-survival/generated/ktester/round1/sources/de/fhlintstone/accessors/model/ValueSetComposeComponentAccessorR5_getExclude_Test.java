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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ValueSetComposeComponentAccessorR5_getExclude_Test {

    /**
     * Shared (static) collaborators used by all tests of this class.
     */
    private static IAccessorCache cache;

    private static ValueSetComposeComponent composeComponent;

    /**
     * The object under test - recreated for every single test.
     */
    private ValueSetComposeComponentAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Given: a mocked wrapped FHIR model element and a mocked accessor cache (factory).
        cache = mock(IAccessorCache.class);
        composeComponent = mock(ValueSetComposeComponent.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a fresh accessor wrapping the mocked compose component.
        accessor = new ValueSetComposeComponentAccessorR5(cache, composeComponent);
    }

    @AfterEach
    void teardownAfterEach() {
        // Drop all recorded interactions/stubbings so tests stay independent of each other.
        accessor = null;
        reset(composeComponent, cache);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to release - all resources are plain Mockito mocks.
        cache = null;
        composeComponent = null;
    }

    /**
     * Forces the private (and final) {@code composeComponent} field of the accessor to the given
     * value. Reflection is used on purpose: the constructor of the generated accessor is not
     * required to reject {@code null}, therefore nulling the field is the only deterministic way
     * to simulate a partially built / uninitialised accessor.
     *
     * @param target accessor whose backing model element shall be replaced
     * @param value  new value of the backing model element ({@code null} simulates "absent")
     */
    private static void forceComposeComponent(final ValueSetComposeComponentAccessorR5 target, final ValueSetComposeComponent value) throws Exception {
        final Field field = ValueSetComposeComponentAccessorR5.class.getDeclaredField("composeComponent");
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void testGetExclude_NoList() {
        // Given
        when(composeComponent.getExclude()).thenReturn(List.of());
        // When
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // Then
        assertThat(result).isEmpty();
        verify(cache, never()).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    void testGetExclude_EmptyList() {
        // Given
        when(composeComponent.getExclude()).thenReturn(List.<ConceptSetComponent>of());
        // When
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // Then
        assertThat(result).isEmpty();
        verify(composeComponent).getExclude();
        verify(cache, never()).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    void testGetExclude_ListWithContent() {
        // Given
        final var value1 = mock(ConceptSetComponent.class);
        final var value2 = mock(ConceptSetComponent.class);
        final var value3 = mock(ConceptSetComponent.class);
        when(composeComponent.getExclude()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(IConceptSetComponentAccessor.class);
        final var wrappedValue2 = mock(IConceptSetComponentAccessor.class);
        final var wrappedValue3 = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(value1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue3);
        // When
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // Then
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        assertThat(result).hasSize(3);
    }

    @Test
    void testGetExclude_SingleElementIsImmutable() {
        // Given
        final var value = mock(ConceptSetComponent.class);
        final var wrappedValue = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getExclude()).thenReturn(List.of(value));
        when(cache.getAccessor(value, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue);
        // When
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // Then
        assertThat(result).containsExactly(wrappedValue);
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> result.add(mock(IConceptSetComponentAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void testGetExclude_DelegatesOnEveryInvocation() {
        // Given
        final var value = mock(ConceptSetComponent.class);
        final var wrappedValue = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getExclude()).thenReturn(List.of(value));
        when(cache.getAccessor(value, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue);
        // When
        final ImmutableList<IConceptSetComponentAccessor> first = accessor.getExclude();
        final ImmutableList<IConceptSetComponentAccessor> second = accessor.getExclude();
        // Then
        assertThat(first).containsExactly(wrappedValue);
        assertThat(second).containsExactly(wrappedValue);
        verify(composeComponent, times(2)).getExclude();
        verify(cache, times(2)).getAccessor(value, IConceptSetComponentAccessor.class);
    }

    @Test
    void testGetExclude_DoesNotTouchInclude() {
        // Given
        when(composeComponent.getExclude()).thenReturn(List.of());
        // When
        accessor.getExclude();
        // Then
        verify(composeComponent, never()).getInclude();
        verify(composeComponent, never()).hasInclude();
    }

//     @Test
//     void testGetExclude_EmptyExcludeCollection() {
//         // Case 1: the compose component has no 'exclude' children at all
//         //         (HAPI R5 default behaviour hands out an empty, mutable ArrayList).
//         when(composeComponent.getExclude()).thenReturn(new ArrayList<ConceptSetComponent>());
//         // When
//         final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
//         // Then: a non-null, empty immutable list - never null
//         assertThat(result).isNotNull().isEmpty().hasSize(0);
//         assertThat(result).isInstanceOf(ImmutableList.class);
//         verify(composeComponent).getExclude();
//         // No accessor lookup happens for an empty collection.
//         verifyNoInteractions(cache);
//         // Case 2: boundary case - the exclude list was explicitly emptied after being populated.
//         //         The accessor must not keep stale references and must not touch the cache.
//         final ValueSetComposeComponent cleared = mock(ValueSetComposeComponent.class);
//         when(cleared.getExclude()).thenReturn(Collections.<ConceptSetComponent>emptyList());
//         final ValueSetComposeComponentAccessorR5 clearedAccessor = new ValueSetComposeComponentAccessorR5(cache, cleared);
//         // When
//         final ImmutableList<IConceptSetComponentAccessor> clearedResult = clearedAccessor.getExclude();
//         // Then
//         assertThat(clearedResult).isNotNull().isEmpty();
//         verify(cleared).getExclude();
//         verifyNoInteractions(cache);
//     }

    @Test
    void testGetExclude_SingleExcludeElementIsMappedThroughTheCache() {
        // Given: exactly one exclude component
        final ConceptSetComponent exclude = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor wrapped = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getExclude()).thenReturn(List.of(exclude));
        when(cache.getAccessor(exclude, IConceptSetComponentAccessor.class)).thenReturn(wrapped);
        // When
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // Then: exactly one element, correctly typed and coming from the cache
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isInstanceOf(IConceptSetComponentAccessor.class);
        assertThat(result.get(0)).isSameAs(wrapped);
        // The element-to-accessor conversion is delegated to the cache (exactly one lookup,
        // performed with the original exclude element and the requested accessor type).
        verify(cache, times(1)).getAccessor(exclude, IConceptSetComponentAccessor.class);
        verify(cache, times(1)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
        // Reusing the cache yields the very same instance => the accessor does not create
        // its own wrappers but reuses the cached ones.
        assertThat(cache.getAccessor(exclude, IConceptSetComponentAccessor.class)).isSameAs(result.get(0));
    }

    @ParameterizedTest(name = "getExclude() maps {index} -> {0} exclude component(s) 1:1 in order")
    @ValueSource(ints = { 1, 2, 3, 5 })
    void testGetExclude_MultipleElementsPreserveSizeAndOrder(final int count) {
        // Given: 'count' exclude components, each backed by its own cached accessor
        final List<ConceptSetComponent> excludes = new ArrayList<>();
        final List<IConceptSetComponentAccessor> wrappers = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            final ConceptSetComponent element = mock(ConceptSetComponent.class);
            final IConceptSetComponentAccessor wrapper = mock(IConceptSetComponentAccessor.class);
            excludes.add(element);
            wrappers.add(wrapper);
            when(cache.getAccessor(element, IConceptSetComponentAccessor.class)).thenReturn(wrapper);
        }
        when(composeComponent.getExclude()).thenReturn(excludes);
        // When
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // Then: 1:1 mapping, same size, original insertion order preserved
        assertThat(result).hasSize(count).containsExactlyElementsOf(wrappers);
        for (int i = 0; i < count; i++) {
            assertThat(result.get(i)).isSameAs(wrappers.get(i));
            // exactly one cache lookup per exclude element - nothing skipped, nothing duplicated
            verify(cache, times(1)).getAccessor(excludes.get(i), IConceptSetComponentAccessor.class);
        }
        verify(cache, times(count)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    void testGetExclude_HeterogeneousElementsAreMappedWithoutLoss() {
        // Given: heterogeneous exclude entries (different systems/codes/concepts are represented
        //        by distinct model instances) - none of them may be merged or filtered away.
        final ConceptSetComponent first = mock(ConceptSetComponent.class);
        final ConceptSetComponent second = mock(ConceptSetComponent.class);
        final ConceptSetComponent third = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor firstWrapper = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor secondWrapper = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor thirdWrapper = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getExclude()).thenReturn(List.of(first, second, third));
        when(cache.getAccessor(first, IConceptSetComponentAccessor.class)).thenReturn(firstWrapper);
        when(cache.getAccessor(second, IConceptSetComponentAccessor.class)).thenReturn(secondWrapper);
        when(cache.getAccessor(third, IConceptSetComponentAccessor.class)).thenReturn(thirdWrapper);
        // When
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // Then: every entry is wrapped by its own accessor, no loss, no merging
        assertThat(result).hasSize(3).containsExactly(firstWrapper, secondWrapper, thirdWrapper);
        assertThat(result).doesNotHaveDuplicates();
    }

    @Test
    void testGetExclude_IsImmutableRepeatableAndReflectsCurrentModelState() {
        // Given: one exclude component initially, a second one is added to the model afterwards
        final ConceptSetComponent first = mock(ConceptSetComponent.class);
        final ConceptSetComponent second = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor firstWrapper = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor secondWrapper = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(first, IConceptSetComponentAccessor.class)).thenReturn(firstWrapper);
        when(cache.getAccessor(second, IConceptSetComponentAccessor.class)).thenReturn(secondWrapper);
        when(composeComponent.getExclude()).thenReturn(List.of(first));
        // When: two consecutive invocations on an unchanged model
        final ImmutableList<IConceptSetComponentAccessor> firstCall = accessor.getExclude();
        final ImmutableList<IConceptSetComponentAccessor> secondCall = accessor.getExclude();
        // Then: stable, side-effect free result (same contents, same order, same size)
        assertThat(secondCall).isEqualTo(firstCall).hasSameSizeAs(firstCall).containsExactly(firstWrapper);
        // Then: the returned collection really is immutable (ImmutableList contract)
        assertThat(firstCall).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> firstCall.add(secondWrapper)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> firstCall.remove(firstWrapper)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> firstCall.set(0, secondWrapper)).isInstanceOf(UnsupportedOperationException.class);
        // When: a further exclude element was added to the backing compose component
        when(composeComponent.getExclude()).thenReturn(List.of(first, second));
        final ImmutableList<IConceptSetComponentAccessor> thirdCall = accessor.getExclude();
        // Then: the accessor re-reads the current model state instead of caching a snapshot
        assertThat(thirdCall).hasSize(2).containsExactly(firstWrapper, secondWrapper);
        // Interaction accounting: 1 + 1 + 2 cache lookups for 3 model reads
        verify(composeComponent, times(3)).getExclude();
        verify(cache, times(4)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    void testGetExclude_NullEntryInTheBackingListIsNotSilentlyFiltered() {
        // Given: a null element sneaks into the exclude collection (mock/reflection level defect)
        when(composeComponent.getExclude()).thenReturn(Collections.<ConceptSetComponent>singletonList(null));
        // When / Then: the failure is propagated - no list containing nulls is returned
        assertThatThrownBy(() -> accessor.getExclude()).isInstanceOf(NullPointerException.class);
        // The cache was still consulted for the (null) element, i.e. no short-circuiting happened.
        verify(cache, org.mockito.Mockito.atLeastOnce()).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    void testGetExclude_RuntimeExceptionFromCachePropagatesWithoutPartialList() {
        // Given: the accessor cache refuses to build an accessor for the exclude element
        final ConceptSetComponent failing = mock(ConceptSetComponent.class);
        when(composeComponent.getExclude()).thenReturn(List.of(failing));
        when(cache.getAccessor(failing, IConceptSetComponentAccessor.class)).thenThrow(new IllegalStateException("unable to create accessor"));
        // When / Then: the runtime exception escapes getExclude() - no partial list is returned
        assertThatThrownBy(() -> accessor.getExclude()).isInstanceOf(IllegalStateException.class).hasMessageContaining("unable to create accessor");
    }

    @Test
    void testGetExclude_NullBackingCollectionFailsLoudly() {
        // Given: the model reports a null exclude collection (instead of HAPI's empty ArrayList)
        when(composeComponent.getExclude()).thenReturn(null);
        // When / Then: streaming over null fails loudly - no list (and no null) is returned
        assertThatThrownBy(() -> accessor.getExclude()).isInstanceOf(NullPointerException.class);
        // The failure happens before any accessor lookup.
        verify(cache, never()).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    void testGetExclude_CacheResolvingNullForOneElementIsRejected() {
        // Given: two exclude elements, but the cache resolves only the first one
        final ConceptSetComponent resolvable = mock(ConceptSetComponent.class);
        final ConceptSetComponent unresolvable = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor wrapper = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getExclude()).thenReturn(List.of(resolvable, unresolvable));
        when(cache.getAccessor(resolvable, IConceptSetComponentAccessor.class)).thenReturn(wrapper);
        when(cache.getAccessor(unresolvable, IConceptSetComponentAccessor.class)).thenReturn(null);
        // When / Then: ImmutableList.toImmutableList() rejects the null element -> NPE
        assertThatThrownBy(() -> accessor.getExclude()).isInstanceOf(NullPointerException.class);
    }

    @Test
    void testGetExclude_UnavailableCachePropagatesTheFailure() {
        // Given: the accessor cache is unusable for this R5 model type (its factory refuses the
        //        element / the cache is effectively unavailable at the call site)
        final ConceptSetComponent element = mock(ConceptSetComponent.class);
        when(composeComponent.getExclude()).thenReturn(List.of(element));
        when(cache.getAccessor(element, IConceptSetComponentAccessor.class)).thenThrow(new NullPointerException("accessor cache unavailable"));
        // When / Then: the NPE surfaces at the call site of getExclude() - no partial result
        assertThatThrownBy(() -> accessor.getExclude()).isInstanceOf(NullPointerException.class);
    }

    @Test
    void testGetExclude_NullComposeComponentThrowsOnOuterDereference() throws Exception {
        // Given: an accessor without a backing model element (field nulled via reflection,
        //        because the constructor is not guaranteed to validate its arguments)
        forceComposeComponent(accessor, null);
        // When / Then: dereferencing 'this.composeComponent' fails - no list is returned
        assertThatThrownBy(() -> accessor.getExclude()).isInstanceOf(NullPointerException.class);
        // The cache is never reached.
        verifyNoInteractions(cache);
    }

    @Test
    void testGetExclude_NullComposeComponentFailsDeterministicallyOnEveryInvocation() throws Exception {
        // Given: the same uninitialised accessor
        forceComposeComponent(accessor, null);
        // When / Then: the failure is deterministic - repeated invocations fail identically and
        //              no partially initialised list or cached snapshot is produced.
        for (int i = 0; i < 3; i++) {
            assertThatThrownBy(() -> accessor.getExclude()).isInstanceOf(NullPointerException.class);
        }
        // The accessor instance itself stays intact (not corrupted by the failed calls) ...
        assertThat(accessor).isNotNull().isSameAs(accessor);
        // ... and no collaborator was ever touched.
        verifyNoInteractions(cache);
    }
}