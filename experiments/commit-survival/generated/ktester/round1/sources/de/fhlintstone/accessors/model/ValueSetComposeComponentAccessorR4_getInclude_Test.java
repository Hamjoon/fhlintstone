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
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import java.util.ArrayList;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class ValueSetComposeComponentAccessorR4_getInclude_Test {

    /**
     * Shared, immutable fixture data - initialized once for all tests.
     */
    private static List<ConceptSetComponent> sharedIncludes;

    /**
     * Dependencies of the class under test.
     */
    @Mock
    private IAccessorCache cache;

    @Mock
    private ValueSetComposeComponent composeComponent;

    /**
     * The object under test.
     */
    private ValueSetComposeComponentAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Nothing expensive / stateful has to be prepared before all tests.
        // Only a small immutable fixture is reused by several test cases.
        sharedIncludes = List.of();
    }

    @BeforeEach
    void setupBeforeEach() {
        // "given": the wrapped FHIR model element and the accessor cache are mocked,
        // the accessor under test wraps both of them.
        accessor = new ValueSetComposeComponentAccessorR4(cache, composeComponent);
    }

    @AfterEach
    void teardownAfterEach() {
        // Drop references so that no state leaks into the next test case.
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedIncludes = null;
    }

    /**
     * Creates a fresh, minimally configured {@link ConceptSetComponent} carrying the given system.
     *
     * @param system the value-system URI to set on the new include element
     * @return a new (unattached) include element
     */
    private static ConceptSetComponent newInclude(final String system) {
        final ConceptSetComponent include = new ValueSet.ConceptSetComponent();
        include.setSystem(system);
        return include;
    }

    @Test
    void test_GetInclude_NoElements() {
        // given
        when(composeComponent.getInclude()).thenReturn(List.of());
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetInclude_SingleElement() {
        // given
        final ConceptSetComponent include1 = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor wrappedInclude1 = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(List.of(include1));
        when(cache.getAccessor(include1, IConceptSetComponentAccessor.class)).thenReturn(wrappedInclude1);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).containsExactly(wrappedInclude1);
        verify(cache).getAccessor(include1, IConceptSetComponentAccessor.class);
        verify(cache, never()).getAccessor(include1, IValueSetComposeComponentAccessor.class);
    }

    @Test
    void test_GetInclude_MultipleElements() {
        // given
        final ConceptSetComponent include1 = mock(ConceptSetComponent.class);
        final ConceptSetComponent include2 = mock(ConceptSetComponent.class);
        final ConceptSetComponent include3 = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor wrappedInclude1 = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor wrappedInclude2 = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor wrappedInclude3 = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(List.of(include1, include2, include3));
        when(cache.getAccessor(include1, IConceptSetComponentAccessor.class)).thenReturn(wrappedInclude1);
        when(cache.getAccessor(include2, IConceptSetComponentAccessor.class)).thenReturn(wrappedInclude2);
        when(cache.getAccessor(include3, IConceptSetComponentAccessor.class)).thenReturn(wrappedInclude3);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).containsExactly(wrappedInclude1, wrappedInclude2, wrappedInclude3).isInstanceOf(ImmutableList.class);
        verify(cache).getAccessor(include1, IConceptSetComponentAccessor.class);
        verify(cache).getAccessor(include2, IConceptSetComponentAccessor.class);
        verify(cache).getAccessor(include3, IConceptSetComponentAccessor.class);
    }

    @Test
    void test_GetInclude_ReturnsImmutableResult() {
        // given
        final ConceptSetComponent include1 = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor wrappedInclude1 = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(List.of(include1));
        when(cache.getAccessor(include1, IConceptSetComponentAccessor.class)).thenReturn(wrappedInclude1);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).hasSize(1);
        org.junit.jupiter.api.Assertions.assertThrows(UnsupportedOperationException.class, () -> result.add(wrappedInclude1));
    }

    @Test
    void test_GetInclude_RepeatedCallsAreConsistent() {
        // given
        final ConceptSetComponent include1 = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor wrappedInclude1 = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(List.of(include1));
        when(cache.getAccessor(include1, IConceptSetComponentAccessor.class)).thenReturn(wrappedInclude1);
        // when
        final ImmutableList<IConceptSetComponentAccessor> first = accessor.getInclude();
        final ImmutableList<IConceptSetComponentAccessor> second = accessor.getInclude();
        // then
        assertThat(first).isEqualTo(second).containsExactly(wrappedInclude1);
    }

    @Test
    void test_GetInclude_DoesNotTouchExclude() {
        // given
        when(composeComponent.getInclude()).thenReturn(sharedIncludes);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).isEmpty();
        verify(composeComponent, never()).getExclude();
        verify(composeComponent, never()).hasExclude();
    }

    @Test
    @DisplayName("getInclude(): maps every include element of the compose component one-to-one")
    void test_GetInclude_MapsIncludeElementsOneToOne() {
        // === Case 1: the include collection is empty =========================================
        // The stream source is empty -> an empty (but non-null) immutable list is returned and
        // the accessor cache is never consulted.
        when(composeComponent.getInclude()).thenReturn(sharedIncludes);
        final ImmutableList<IConceptSetComponentAccessor> emptyResult = accessor.getInclude();
        assertThat(emptyResult).isNotNull().isEmpty();
        verifyNoInteractions(cache);
        // getInclude() must not touch the sibling collection at all.
        verify(composeComponent, never()).getExclude();
        // === Case 2: exactly one include element =============================================
        // The single element is forwarded to the cache and the cached accessor is returned as-is.
        final ConceptSetComponent include1 = newInclude("http://snomed.info/sct");
        final IConceptSetComponentAccessor wrappedInclude1 = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(List.of(include1));
        when(cache.getAccessor(include1, IConceptSetComponentAccessor.class)).thenReturn(wrappedInclude1);
        final ImmutableList<IConceptSetComponentAccessor> singleResult = accessor.getInclude();
        assertThat(singleResult).containsExactly(wrappedInclude1).allSatisfy(element -> assertThat(element).isInstanceOf(IConceptSetComponentAccessor.class));
        verify(cache).getAccessor(include1, IConceptSetComponentAccessor.class);
        verify(cache, never()).getAccessor(include1, IValueSetComposeComponentAccessor.class);
        // === Case 3: several distinct include elements =======================================
        // Every element is mapped through the cache, encounter order is preserved.
        final ConceptSetComponent includeA = newInclude("http://loinc.org");
        final ConceptSetComponent includeB = newInclude("http://snomed.info/sct");
        final ConceptSetComponent includeC = newInclude("http://unitsofmeasure.org");
        final IConceptSetComponentAccessor wrappedA = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor wrappedB = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor wrappedC = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(List.of(includeA, includeB, includeC));
        when(cache.getAccessor(includeA, IConceptSetComponentAccessor.class)).thenReturn(wrappedA);
        when(cache.getAccessor(includeB, IConceptSetComponentAccessor.class)).thenReturn(wrappedB);
        when(cache.getAccessor(includeC, IConceptSetComponentAccessor.class)).thenReturn(wrappedC);
        final ImmutableList<IConceptSetComponentAccessor> multiResult = accessor.getInclude();
        assertThat(multiResult).containsExactly(wrappedA, wrappedB, wrappedC).isInstanceOf(ImmutableList.class);
        verify(cache).getAccessor(includeA, IConceptSetComponentAccessor.class);
        verify(cache).getAccessor(includeB, IConceptSetComponentAccessor.class);
        verify(cache).getAccessor(includeC, IConceptSetComponentAccessor.class);
        // === Case 4: duplicated include elements =============================================
        // The mapping is a plain per-element map: no distinct()/filtering semantics are applied,
        // therefore the result size equals the source size.
        final ConceptSetComponent duplicatedInclude = newInclude("http://example.org/duplicated");
        final IConceptSetComponentAccessor wrappedDuplicated = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(List.of(duplicatedInclude, duplicatedInclude));
        when(cache.getAccessor(duplicatedInclude, IConceptSetComponentAccessor.class)).thenReturn(wrappedDuplicated);
        final ImmutableList<IConceptSetComponentAccessor> duplicateResult = accessor.getInclude();
        assertThat(duplicateResult).hasSize(2).containsExactly(wrappedDuplicated, wrappedDuplicated);
        verify(cache, times(2)).getAccessor(duplicatedInclude, IConceptSetComponentAccessor.class);
    }

    @Test
    @DisplayName("getInclude(): returns a stable, immutable snapshot of the current include list")
    void test_GetInclude_ReturnsStableImmutableSnapshot() {
        // "given": a *mutable* backing list simulates the live state of the wrapped compose
        // component, so that modifications made after construction become visible.
        final ConceptSetComponent include1 = newInclude("http://snomed.info/sct");
        final List<ConceptSetComponent> liveIncludes = new ArrayList<>();
        liveIncludes.add(include1);
        final IConceptSetComponentAccessor wrappedInclude1 = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(liveIncludes);
        when(cache.getAccessor(include1, IConceptSetComponentAccessor.class)).thenReturn(wrappedInclude1);
        // === Case 1: repeated invocations return equal, immutable snapshots ==================
        final ImmutableList<IConceptSetComponentAccessor> first = accessor.getInclude();
        final ImmutableList<IConceptSetComponentAccessor> second = accessor.getInclude();
        assertThat(first).isInstanceOf(ImmutableList.class);
        assertThat(second).isInstanceOf(ImmutableList.class);
        assertThat(first).isEqualTo(second).containsExactly(wrappedInclude1);
        // the read operation is side effect free -> the cache is queried once per invocation
        verify(cache, times(2)).getAccessor(include1, IConceptSetComponentAccessor.class);
        // === Case 2: the returned list cannot be modified by callers =========================
        assertThrows(UnsupportedOperationException.class, () -> first.add(wrappedInclude1));
        assertThrows(UnsupportedOperationException.class, () -> first.remove(wrappedInclude1));
        assertThat(first).hasSize(1);
        // === Case 3: the accessor reads live state instead of a stale snapshot ===============
        final ConceptSetComponent include2 = newInclude("http://loinc.org");
        final IConceptSetComponentAccessor wrappedInclude2 = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(include2, IConceptSetComponentAccessor.class)).thenReturn(wrappedInclude2);
        // <- "addInclude()" on the wrapped compose component
        liveIncludes.add(include2);
        final ImmutableList<IConceptSetComponentAccessor> third = accessor.getInclude();
        assertThat(third).hasSize(2).containsExactly(wrappedInclude1, wrappedInclude2);
    }

    @Test
    @DisplayName("getInclude(): propagates cache failures and rejects null mappings")
    void test_GetInclude_PropagatesFailuresAndRejectsNullMappings() {
        // === Case 1: the cache resolves an include to null ===================================
        // ImmutableList.toImmutableList() refuses null elements -> NullPointerException.
        final ConceptSetComponent nullMappedInclude = newInclude("http://snomed.info/sct");
        when(composeComponent.getInclude()).thenReturn(List.of(nullMappedInclude));
        when(cache.getAccessor(nullMappedInclude, IConceptSetComponentAccessor.class)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> accessor.getInclude());
        // === Case 2: the cache itself fails (e.g. no cache attached) =========================
        // The exception must leave getInclude() unchanged (not wrapped, not swallowed).
        final ConceptSetComponent failingInclude = newInclude("http://loinc.org");
        final IllegalStateException cacheFailure = new IllegalStateException("the accessor is not attached to an IAccessorCache");
        when(composeComponent.getInclude()).thenReturn(List.of(failingInclude));
        when(cache.getAccessor(failingInclude, IConceptSetComponentAccessor.class)).thenThrow(cacheFailure);
        assertThat(assertThrows(IllegalStateException.class, () -> accessor.getInclude())).isSameAs(cacheFailure);
        // === Case 3: failure while resolving the *second* include ============================
        // Fail-fast behaviour of the terminal collect operation: no partial list is returned.
        final ConceptSetComponent includeA = newInclude("http://example.org/a");
        final ConceptSetComponent includeB = newInclude("http://example.org/b");
        final IConceptSetComponentAccessor wrappedA = mock(IConceptSetComponentAccessor.class);
        final RuntimeException resolutionFailure = new RuntimeException("cannot resolve include #2");
        when(composeComponent.getInclude()).thenReturn(List.of(includeA, includeB));
        when(cache.getAccessor(includeA, IConceptSetComponentAccessor.class)).thenReturn(wrappedA);
        when(cache.getAccessor(includeB, IConceptSetComponentAccessor.class)).thenThrow(resolutionFailure);
        assertThat(assertThrows(RuntimeException.class, () -> accessor.getInclude())).isSameAs(resolutionFailure);
        // === Case 4: type mismatch of the requested accessor type ===========================
        // The cache hands back an object that is not an IConceptSetComponentAccessor; the
        // (erased) typed lookup surfaces the mismatch as a ClassCastException.
        final ConceptSetComponent mismatchingInclude = newInclude("http://example.org/c");
        doAnswer(invocation -> "this is definitely not a concept set component accessor").when(cache).getAccessor(mismatchingInclude, IConceptSetComponentAccessor.class);
        assertThrows(ClassCastException.class, () -> accessor.getInclude());
    }

    @Test
    @DisplayName("getInclude(): handles boundary conditions (null, emptied, unconfigured, 1000 elements)")
    void test_GetInclude_BoundaryAndScaleConditions() {
        // === Case 1: scale - 1000 include elements ===========================================
        // Nothing is truncated or de-duplicated and the encounter order is fully preserved.
        final int largeSize = 1000;
        final List<ConceptSetComponent> largeIncludes = new ArrayList<>(largeSize);
        for (int i = 0; i < largeSize; i++) {
            largeIncludes.add(newInclude("http://example.org/system-" + i));
        }
        final IConceptSetComponentAccessor sharedAccessor = mock(IConceptSetComponentAccessor.class);
        final List<ConceptSetComponent> resolvedIncludes = new ArrayList<>(largeSize);
        when(composeComponent.getInclude()).thenReturn(largeIncludes);
        when(cache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenAnswer(invocation -> {
            resolvedIncludes.add(invocation.getArgument(0));
            return sharedAccessor;
        });
        final ImmutableList<IConceptSetComponentAccessor> largeResult = accessor.getInclude();
        assertThat(largeResult).hasSize(largeSize).containsOnly(sharedAccessor);
        assertThat(resolvedIncludes).hasSize(largeSize);
        for (int i = 0; i < largeSize; i++) {
            assertThat(resolvedIncludes.get(i)).isSameAs(largeIncludes.get(i));
        }
        // === Case 2: the include collection is explicitly null ===============================
        // HAPI permits a null list here; the un-guarded `getInclude().stream()` therefore fails
        // with a NullPointerException which is propagated unwrapped.
        when(composeComponent.getInclude()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> accessor.getInclude());
        // === Case 3: shrink-to-empty - all includes were removed =============================
        final List<ConceptSetComponent> shrinkingIncludes = new ArrayList<>();
        shrinkingIncludes.add(newInclude("http://snomed.info/sct"));
        final IConceptSetComponentAccessor wrappedShrinking = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(shrinkingIncludes);
        when(cache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(wrappedShrinking);
        assertThat(accessor.getInclude()).containsExactly(wrappedShrinking);
        // <- "removeInclude()" on the wrapped compose component
        shrinkingIncludes.clear();
        assertThat(accessor.getInclude()).isNotNull().isEmpty();
        // === Case 4: a completely unconfigured include element ===============================
        // getInclude() performs pure structural mapping and never validates the content.
        final ConceptSetComponent unconfiguredInclude = new ValueSet.ConceptSetComponent();
        final IConceptSetComponentAccessor wrappedUnconfigured = mock(IConceptSetComponentAccessor.class);
        when(composeComponent.getInclude()).thenReturn(List.of(unconfiguredInclude));
        when(cache.getAccessor(unconfiguredInclude, IConceptSetComponentAccessor.class)).thenReturn(wrappedUnconfigured);
        assertThat(accessor.getInclude()).containsExactly(wrappedUnconfigured);
    }

    @Test
    @DisplayName("getInclude(): fails fast when the wrapped component or the cache is unusable")
    void test_GetInclude_FailsFastOnUnusableCollaborators() {
        // === Case 1: no wrapped ValueSetComposeComponent =====================================
        // The unguarded dereference `this.composeComponent.getInclude()` throws an NPE and the
        // cache is never consulted.
        final ValueSetComposeComponentAccessorR4 withoutComposeComponent = new ValueSetComposeComponentAccessorR4(cache, null);
        assertThrows(NullPointerException.class, withoutComposeComponent::getInclude);
        verifyNoInteractions(cache);
        // === Case 2: no cache attached, but getCache() itself succeeds =======================
        // Dereferencing the null cache reference yields an NPE (NOT an IllegalStateException).
        final ConceptSetComponent include1 = newInclude("http://snomed.info/sct");
        when(composeComponent.getInclude()).thenReturn(List.of(include1));
        final ValueSetComposeComponentAccessorR4 withoutCache = new ValueSetComposeComponentAccessorR4(null, composeComponent);
        assertThrows(NullPointerException.class, withoutCache::getInclude);
        // === Case 3: obtaining the include list itself fails =================================
        // The very same exception instance (identity preserved) leaves getInclude() unchanged.
        final ValueSetComposeComponent brokenComposeComponent = mock(ValueSetComposeComponent.class);
        final IllegalStateException detachedFailure = new IllegalStateException("compose component is detached from its ValueSet");
        when(brokenComposeComponent.getInclude()).thenThrow(detachedFailure);
        final ValueSetComposeComponentAccessorR4 brokenAccessor = new ValueSetComposeComponentAccessorR4(cache, brokenComposeComponent);
        assertThat(assertThrows(IllegalStateException.class, brokenAccessor::getInclude)).isSameAs(detachedFailure);
        verifyNoInteractions(cache);
    }
}
