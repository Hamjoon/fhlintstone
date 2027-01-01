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
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;

@ExtendWith(MockitoExtension.class)
class ConceptSetComponentAccessorR4_getValueSet_Test {

    /**
     * The mocked FHIR R4 backbone element that is wrapped by the accessor.
     */
    private ConceptSetComponent wrapped;

    /**
     * The mocked accessor cache / factory that hands out the wrapped accessors.
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ConceptSetComponentAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // given: a wrapped ConceptSetComponent and a mocked accessor cache
        this.wrapped = mock(ConceptSetComponent.class);
        this.cache = mock(IAccessorCache.class);
        this.accessor = new ConceptSetComponentAccessorR4(this.cache, this.wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release all references so that no mock leaks into another test.
        this.accessor = null;
        this.cache = null;
        this.wrapped = null;
    }

    /**
     * Builds a genuine HAPI {@link CanonicalType} carrying the given canonical URL.
     */
    private static CanonicalType canonical(final String url) {
        final CanonicalType type = new CanonicalType();
        type.setValue(url);
        return type;
    }

    /**
     * Stubs the cache for exactly one reference and returns the accessor it hands out.
     */
    private ICanonicalTypeAccessor stubAccessorFor(final CanonicalType reference) {
        final ICanonicalTypeAccessor accessorMock = mock(ICanonicalTypeAccessor.class);
        when(cache.getAccessor(same(reference), eq(ICanonicalTypeAccessor.class))).thenReturn(accessorMock);
        return accessorMock;
    }

    /**
     * Stubs the cache so that <em>any</em> reference resolves to the supplied accessor.
     */
    private void stubCacheForAnyReference(final ICanonicalTypeAccessor response) {
        when(cache.getAccessor(any(), ArgumentMatchers.<Class<ICanonicalTypeAccessor>>any())).thenReturn(response);
    }

    /**
     * Creates a real (non mocked) HAPI component pre-filled with the given canonical URLs.
     */
    private static ConceptSetComponent realComponentWith(final String... urls) {
        final ConceptSetComponent component = new ConceptSetComponent();
        for (final String url : urls) {
            component.getValueSet().add(canonical(url));
        }
        return component;
    }

    /**
     * Verifies that the reference reached the cache verbatim (identity + unchanged value).
     */
    private void assertReferenceForwardedVerbatim(final CanonicalType reference) {
        final ArgumentCaptor<CanonicalType> captor = ArgumentCaptor.forClass(CanonicalType.class);
        verify(cache, times(1)).getAccessor(captor.capture(), eq(ICanonicalTypeAccessor.class));
        assertThat(captor.getValue()).isSameAs(reference);
        if (reference.getValue() != null) {
            assertThat(captor.getValue().getValue()).isEqualTo(reference.getValue());
        } else {
            assertThat(captor.getValue().getValue()).isNull();
        }
    }

    @Test
    @DisplayName("getValueSet() returns an empty list if the wrapped component has no value sets")
    void test_GetValueSet_NoList() {
        // given
        // 'hasValueSet()' is part of the HAPI model but is not used by the focal method,
        // therefore the stubbing has to be lenient to satisfy strict stubs.
        lenient().when(wrapped.hasValueSet()).thenReturn(false);
        when(wrapped.getValueSet()).thenReturn(List.of());
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThat(result).isNotNull().isEmpty();
        verify(wrapped).getValueSet();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getValueSet() returns an empty list for an empty value set list")
    void test_GetValueSet_EmptyList() {
        // given
        when(wrapped.getValueSet()).thenReturn(List.of());
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThat(result).isEmpty();
        verify(wrapped).getValueSet();
        verify(cache, never()).getAccessor(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.<Class<ICanonicalTypeAccessor>>any());
    }

    @Test
    @DisplayName("getValueSet() wraps a single canonical type")
    void test_GetValueSet_SingleElement() {
        // given
        final CanonicalType valueSet = mock(CanonicalType.class);
        final ICanonicalTypeAccessor wrappedValueSet = mock(ICanonicalTypeAccessor.class);
        when(wrapped.getValueSet()).thenReturn(List.of(valueSet));
        when(cache.getAccessor(same(valueSet), org.mockito.ArgumentMatchers.eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValueSet);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThat(result).containsExactly(wrappedValueSet);
        verify(cache, times(1)).getAccessor(same(valueSet), org.mockito.ArgumentMatchers.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getValueSet() wraps all canonical types preserving their order")
    void test_GetValueSet_ListWithContent() {
        // given
        final CanonicalType valueSet1 = mock(CanonicalType.class);
        final CanonicalType valueSet2 = mock(CanonicalType.class);
        final CanonicalType valueSet3 = mock(CanonicalType.class);
        final ICanonicalTypeAccessor wrappedValueSet1 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor wrappedValueSet2 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor wrappedValueSet3 = mock(ICanonicalTypeAccessor.class);
        when(wrapped.getValueSet()).thenReturn(List.of(valueSet1, valueSet2, valueSet3));
        when(cache.getAccessor(same(valueSet1), org.mockito.ArgumentMatchers.eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValueSet1);
        when(cache.getAccessor(same(valueSet2), org.mockito.ArgumentMatchers.eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValueSet2);
        when(cache.getAccessor(same(valueSet3), org.mockito.ArgumentMatchers.eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValueSet3);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThat(result).containsExactly(wrappedValueSet1, wrappedValueSet2, wrappedValueSet3);
        assertThat(result).hasSize(3);
        verify(cache, times(1)).getAccessor(same(valueSet1), org.mockito.ArgumentMatchers.eq(ICanonicalTypeAccessor.class));
        verify(cache, times(1)).getAccessor(same(valueSet2), org.mockito.ArgumentMatchers.eq(ICanonicalTypeAccessor.class));
        verify(cache, times(1)).getAccessor(same(valueSet3), org.mockito.ArgumentMatchers.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getValueSet() returns an unmodifiable list")
    void test_GetValueSet_ResultIsUnmodifiable() {
        // given
        final CanonicalType valueSet = mock(CanonicalType.class);
        final ICanonicalTypeAccessor wrappedValueSet = mock(ICanonicalTypeAccessor.class);
        when(wrapped.getValueSet()).thenReturn(List.of(valueSet));
        when(cache.getAccessor(same(valueSet), org.mockito.ArgumentMatchers.eq(ICanonicalTypeAccessor.class))).thenReturn(wrappedValueSet);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThatThrownBy(() -> result.add(mock(ICanonicalTypeAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("getValueSet() keeps returning an empty list on repeated invocations (no stale snapshot)")
    void test_GetValueSet_EmptyResultIsIdempotent() {
        // given
        when(wrapped.getValueSet()).thenReturn(List.of());
        // when: the accessor is queried twice without any state change
        final ImmutableList<ICanonicalTypeAccessor> first = accessor.getValueSet();
        final ImmutableList<ICanonicalTypeAccessor> second = accessor.getValueSet();
        // then: both results are empty, equal and freshly produced
        assertThat(first).isEmpty();
        assertThat(second).isEmpty();
        assertThat(first).isEqualTo(second);
        verify(wrapped, times(2)).getValueSet();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getValueSet() delegates a single reference to the cache exactly once")
    void test_GetValueSet_SingleElement_DelegatesToCacheExactlyOnce() {
        // given: a realistic CTS canonical reference
        final CanonicalType reference = canonical("http://cts.nlm.nih.gov/fhir/ValueSet/2.16.840.1.113883.3.464.1003.105.12.1001_121");
        final ICanonicalTypeAccessor expected = mock(ICanonicalTypeAccessor.class);
        when(wrapped.getValueSet()).thenReturn(List.of(reference));
        when(cache.getAccessor(same(reference), eq(ICanonicalTypeAccessor.class))).thenReturn(expected);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then: the cache - and only the cache - produced the single element
        assertThat(result).hasSize(1).containsExactly(expected);
        verify(cache, times(1)).getAccessor(same(reference), eq(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getValueSet() does not de-duplicate repeated references")
    void test_GetValueSet_DuplicateReferencesAreNotDeDuplicated() {
        // given: the very same reference occurs twice
        final CanonicalType reference = canonical("http://example.org/fhir/ValueSet/duplicate");
        final ICanonicalTypeAccessor expected = mock(ICanonicalTypeAccessor.class);
        when(wrapped.getValueSet()).thenReturn(Arrays.asList(reference, reference));
        when(cache.getAccessor(same(reference), eq(ICanonicalTypeAccessor.class))).thenReturn(expected);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then: plain per-element mapping, no distinct()/set() semantics
        assertThat(result).hasSize(2).containsExactly(expected, expected);
        verify(cache, times(2)).getAccessor(same(reference), eq(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getValueSet() exposes a genuine Guava ImmutableList rejecting every mutation")
    @SuppressWarnings("rawtypes")
    void test_GetValueSet_ResultIsAnImmutableGuavaList() {
        // given
        final CanonicalType reference = canonical("vs/a");
        final ICanonicalTypeAccessor expected = stubAccessorFor(reference);
        when(wrapped.getValueSet()).thenReturn(List.of(reference));
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then: real ImmutableList instance and all mutating operations are rejected
        assertThat(result).isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> result.add(mock(ICanonicalTypeAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, mock(ICanonicalTypeAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(expected)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("getValueSet() recomputes the mapping on every invocation (no memoisation)")
    void test_GetValueSet_RecomputesMappingOnEveryInvocation() {
        // given: a real component so that it can be mutated between the invocations
        final ConceptSetComponent realComponent = realComponentWith("vs/a", "vs/b");
        final ConceptSetComponentAccessorR4 realAccessor = new ConceptSetComponentAccessorR4(cache, realComponent);
        stubCacheForAnyReference(mock(ICanonicalTypeAccessor.class));
        // when: two consecutive invocations without any change
        final ImmutableList<ICanonicalTypeAccessor> first = realAccessor.getValueSet();
        final ImmutableList<ICanonicalTypeAccessor> second = realAccessor.getValueSet();
        // then: equal content, but independently produced instances
        assertThat(first).hasSize(2);
        assertThat(first).isEqualTo(second);
        assertThat(first).isNotSameAs(second);
        // when: the wrapped component gains a third reference
        realComponent.getValueSet().add(canonical("vs/c"));
        // then: the next invocation reflects the current state of the component
        assertThat(realAccessor.getValueSet()).hasSize(3);
    }

    @Test
    @DisplayName("getValueSet() propagates a NullPointerException when the component yields a null list")
    void test_GetValueSet_NullValueSetListThrowsNullPointer() {
        // given: a defensive stub that mimics a broken/uninitialised HAPI element
        final List<CanonicalType> noValueSets = null;
        when(wrapped.getValueSet()).thenReturn(noValueSets);
        // when / then: stream() on null fails - the method has no null guard
        assertThatThrownBy(() -> accessor.getValueSet()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getValueSet() propagates cache failures unchanged and returns no partial list")
    void test_GetValueSet_CacheExceptionIsPropagated() {
        // given
        final CanonicalType reference = canonical("vs/unknown");
        when(wrapped.getValueSet()).thenReturn(List.of(reference));
        when(cache.getAccessor(same(reference), eq(ICanonicalTypeAccessor.class))).thenThrow(new IllegalArgumentException("cannot resolve canonical 'vs/unknown'"));
        // when / then: the exception escapes untouched, no list is handed back
        assertThatThrownBy(() -> accessor.getValueSet()).isInstanceOf(IllegalArgumentException.class).hasMessage("cannot resolve canonical 'vs/unknown'");
    }

    @Test
    @DisplayName("getValueSet() behaves deterministically for an uninitialised (null) component")
    void test_GetValueSet_UninitializedComponentThrowsDeterministically() throws Exception {
        // given: force the private 'component' field to null (uninitialised accessor path)
        final Field componentField = ConceptSetComponentAccessorR4.class.getDeclaredField("component");
        componentField.setAccessible(true);
        componentField.set(accessor, null);
        // when / then: a NullPointerException is thrown on every invocation,
        //             never an unexpected checked exception
        assertThatThrownBy(() -> accessor.getValueSet()).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> accessor.getValueSet()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getValueSet() maps five distinct references strictly one-to-one and in order")
    void test_GetValueSet_FiveDistinctReferences_MapOneToOneInOrder() {
        // given
        final List<CanonicalType> references = List.of(canonical("vs/1"), canonical("vs/2"), canonical("vs/3"), canonical("vs/4"), canonical("vs/5"));
        final List<ICanonicalTypeAccessor> expected = new ArrayList<>();
        for (final CanonicalType reference : references) {
            expected.add(stubAccessorFor(reference));
        }
        when(wrapped.getValueSet()).thenReturn(references);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then: no shifting, swapping or dropping of elements
        assertThat(result).hasSize(5);
        assertThat(result).containsExactlyElementsOf(expected);
        for (int i = 0; i < references.size(); i++) {
            verify(cache, times(1)).getAccessor(same(references.get(i)), eq(ICanonicalTypeAccessor.class));
        }
    }

    @Test
    @DisplayName("getValueSet() never collapses references that resolve to the same accessor instance")
    void test_GetValueSet_FiveDistinctReferences_AllMappedToSameInstance() {
        // given: the cache deliberately answers every lookup with the very same instance
        final List<CanonicalType> references = List.of(canonical("vs/1"), canonical("vs/2"), canonical("vs/3"), canonical("vs/4"), canonical("vs/5"));
        final ICanonicalTypeAccessor shared = mock(ICanonicalTypeAccessor.class);
        when(wrapped.getValueSet()).thenReturn(references);
        stubCacheForAnyReference(shared);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then: five entries, all identity-equal to the shared instance
        assertThat(result).hasSize(5);
        assertThat(result).containsOnly(shared);
        result.forEach(actual -> assertThat(actual).isSameAs(shared));
    }

    @Test
    @DisplayName("getValueSet() forwards a reference whose value is null without dereferencing it")
    void test_GetValueSet_ReferenceWithNullValueIsForwarded() {
        // given: a CanonicalType element carrying no value at all
        final CanonicalType reference = canonical(null);
        final ICanonicalTypeAccessor expected = stubAccessorFor(reference);
        when(wrapped.getValueSet()).thenReturn(List.of(reference));
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then: no validation, no dereferencing of the value
        assertThat(result).containsExactly(expected);
        assertReferenceForwardedVerbatim(reference);
    }

    @Test
    @DisplayName("getValueSet() forwards an empty-string reference unchanged (no blank filtering)")
    void test_GetValueSet_EmptyStringReference() {
        // given
        final CanonicalType reference = canonical("");
        final ICanonicalTypeAccessor expected = stubAccessorFor(reference);
        when(wrapped.getValueSet()).thenReturn(List.of(reference));
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThat(result).hasSize(1).containsExactly(expected);
        assertReferenceForwardedVerbatim(reference);
    }

    @Test
    @DisplayName("getValueSet() passes a whitespace-only reference through verbatim (no trimming)")
    void test_GetValueSet_WhitespaceOnlyReference() {
        // given
        final CanonicalType reference = canonical("   ");
        final ICanonicalTypeAccessor expected = stubAccessorFor(reference);
        when(wrapped.getValueSet()).thenReturn(List.of(reference));
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThat(result).hasSize(1).containsExactly(expected);
        assertReferenceForwardedVerbatim(reference);
    }

    @Test
    @DisplayName("getValueSet() hands an extremely long, specially encoded reference to the cache byte-for-byte")
    void test_GetValueSet_LongSpecialCharacterReference() {
        // given: > 2000 characters including '#', '?', '%', '&' and non-ASCII characters
        final StringBuilder builder = new StringBuilder("http://example.org/fhir/ValueSet/");
        for (int i = 0; i < 200; i++) {
            builder.append(i).append("#fragment?query%20&and-umlaut-\u00e4\u00f6\u00fc\u00df-");
        }
        final String longUrl = builder.toString();
        assertThat(longUrl.length()).isGreaterThan(2000);
        final CanonicalType reference = canonical(longUrl);
        final ICanonicalTypeAccessor expected = stubAccessorFor(reference);
        when(wrapped.getValueSet()).thenReturn(List.of(reference));
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then: no truncation, encoding or escaping happened inside the mapping
        assertThat(result).hasSize(1).containsExactly(expected);
        assertReferenceForwardedVerbatim(reference);
    }

    @Test
    @DisplayName("getValueSet() forwards a relative (scheme-less) canonical reference unchanged")
    void test_GetValueSet_RelativeReference() {
        // given: non-conformant but syntactically present reference
        final CanonicalType reference = canonical("vs/relative-only");
        final ICanonicalTypeAccessor expected = stubAccessorFor(reference);
        when(wrapped.getValueSet()).thenReturn(List.of(reference));
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then: getValueSet() is purely delegating and never validates canonical syntax
        assertThat(result).hasSize(1).containsExactly(expected);
        assertReferenceForwardedVerbatim(reference);
    }

    @Test
    @DisplayName("getValueSet() maps one thousand references completely, linearly and in order")
    void test_GetValueSet_ThousandReferences() {
        // given
        final List<CanonicalType> references = new ArrayList<>(1000);
        for (int i = 0; i < 1000; i++) {
            references.add(canonical("http://example.org/fhir/ValueSet/vs-" + i));
        }
        final ICanonicalTypeAccessor shared = mock(ICanonicalTypeAccessor.class);
        when(wrapped.getValueSet()).thenReturn(references);
        stubCacheForAnyReference(shared);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then: complete, ordered pipeline without any resource problems
        assertThat(result).hasSize(1000);
        assertThat(result).containsOnly(shared);
        final ArgumentCaptor<CanonicalType> captor = ArgumentCaptor.forClass(CanonicalType.class);
        verify(cache, times(1000)).getAccessor(captor.capture(), eq(ICanonicalTypeAccessor.class));
        assertThat(captor.getAllValues()).containsExactlyElementsOf(references);
    }

    @Test
    @DisplayName("getValueSet() does not consume, remove or reorder anything in the wrapped component")
    void test_GetValueSet_DoesNotModifyWrappedComponent() {
        // given
        final ConceptSetComponent realComponent = realComponentWith("vs/a", "vs/b");
        final ConceptSetComponentAccessorR4 realAccessor = new ConceptSetComponentAccessorR4(cache, realComponent);
        stubCacheForAnyReference(mock(ICanonicalTypeAccessor.class));
        final List<CanonicalType> snapshotBefore = new ArrayList<>(realComponent.getValueSet());
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = realAccessor.getValueSet();
        // then: the source collection is untouched
        assertThat(result).hasSize(2);
        assertThat(realComponent.getValueSet()).hasSameSizeAs(snapshotBefore);
        assertThat(realComponent.getValueSet()).containsExactlyElementsOf(snapshotBefore);
    }

    @Test
    @DisplayName("getValueSet() returns a detached snapshot, not a live view of the source list")
    void test_GetValueSet_ReturnedListIsDetachedSnapshot() {
        // given
        final ConceptSetComponent realComponent = realComponentWith("vs/a", "vs/b");
        final ConceptSetComponentAccessorR4 realAccessor = new ConceptSetComponentAccessorR4(cache, realComponent);
        stubCacheForAnyReference(mock(ICanonicalTypeAccessor.class));
        // when: a result is obtained ...
        final ImmutableList<ICanonicalTypeAccessor> snapshot = realAccessor.getValueSet();
        // ... and the component is mutated afterwards
        realComponent.getValueSet().add(canonical("vs/c"));
        // then: the previously returned list is unaffected, a new call sees the third reference
        assertThat(snapshot).hasSize(2);
        assertThat(realAccessor.getValueSet()).hasSize(3);
    }

    @Test
    @DisplayName("getValueSet() rejects null mapping results instead of keeping null placeholders")
    void test_GetValueSet_MixedNullAndNonNullResolutions() {
        // given: interleaved resolvable and unresolvable references
        final CanonicalType referenceA = canonical("vs/a");
        final CanonicalType referenceB = canonical("vs/b");
        final CanonicalType referenceC = canonical("vs/c");
        final CanonicalType referenceD = canonical("vs/d");
        final ICanonicalTypeAccessor accessorA = stubAccessorFor(referenceA);
        // the second reference cannot be resolved by the cache
        final ICanonicalTypeAccessor unresolved = null;
        when(cache.getAccessor(same(referenceB), eq(ICanonicalTypeAccessor.class))).thenReturn(unresolved);
        when(wrapped.getValueSet()).thenReturn(List.of(referenceA, referenceB, referenceC, referenceD));
        // when / then: the immutable-list collector forbids null elements, so the whole
        //              collection fails instead of producing [accessorA, null, accessorC, null]
        assertThatThrownBy(() -> accessor.getValueSet()).isInstanceOf(NullPointerException.class);
        // the collector aborts as soon as the first null is accumulated, therefore the
        // trailing references are never handed to the cache at all
        verify(cache, times(2)).getAccessor(any(), eq(ICanonicalTypeAccessor.class));
        assertThat(accessorA).isNotNull();
    }

    @Test
    @DisplayName("getValueSet() is stable and read-only thread safe under concurrent invocations")
    void test_GetValueSet_ConcurrentInvocationsAreStable() throws Exception {
        // given
        final CanonicalType referenceA = canonical("vs/a");
        final CanonicalType referenceB = canonical("vs/b");
        final ICanonicalTypeAccessor accessorA = stubAccessorFor(referenceA);
        final ICanonicalTypeAccessor accessorB = stubAccessorFor(referenceB);
        when(wrapped.getValueSet()).thenReturn(List.of(referenceA, referenceB));
        final ImmutableList<ICanonicalTypeAccessor> expected = ImmutableList.of(accessorA, accessorB);
        final int threadCount = 8;
        final int iterations = 50;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final List<Future<ImmutableList<ICanonicalTypeAccessor>>> futures = new ArrayList<>();
        try {
            for (int t = 0; t < threadCount; t++) {
                futures.add(pool.submit(() -> {
                    startSignal.await();
                    for (int i = 0; i < iterations; i++) {
                        // every single invocation must yield the same, correctly ordered mapping
                        assertThat(accessor.getValueSet()).isEqualTo(expected);
                    }
                    return accessor.getValueSet();
                }));
            }
            startSignal.countDown();
            // when / then: no ConcurrentModificationException, no IllegalStateException,
            //             and every observed result equals the expected mapping
            for (final Future<ImmutableList<ICanonicalTypeAccessor>> future : futures) {
                assertThat(future.get(30, TimeUnit.SECONDS)).isEqualTo(expected);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("getValueSet() maps a real HAPI ConceptSetComponent reference-by-reference in order")
    void test_GetValueSet_RealHapiComponent_MapsAddedReferencesInOrder() {
        // given: genuine HAPI model instances instead of stubs
        final ConceptSetComponent realComponent = realComponentWith("http://cts.nlm.nih.gov/fhir/ValueSet/2.16.840.1.113883.3.464.1003.105.12.1001_121", "http://example.org/fhir/ValueSet/vs-b", "http://example.org/fhir/ValueSet/vs-c");
        final ConceptSetComponentAccessorR4 realAccessor = new ConceptSetComponentAccessorR4(cache, realComponent);
        // the cache resolves per canonical URL, remembering the encounter order
        final Map<String, ICanonicalTypeAccessor> resolvedByUrl = new LinkedHashMap<>();
        when(cache.getAccessor(any(), ArgumentMatchers.<Class<ICanonicalTypeAccessor>>any())).thenAnswer(invocation -> {
            final CanonicalType reference = invocation.getArgument(0);
            return resolvedByUrl.computeIfAbsent(reference.getValue(), url -> mock(ICanonicalTypeAccessor.class));
        });
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = realAccessor.getValueSet();
        // then: three accessors, in the order the references were added
        assertThat(result).hasSize(3);
        assertThat(resolvedByUrl.keySet()).containsExactly("http://cts.nlm.nih.gov/fhir/ValueSet/2.16.840.1.113883.3.464.1003.105.12.1001_121", "http://example.org/fhir/ValueSet/vs-b", "http://example.org/fhir/ValueSet/vs-c");
        assertThat(result).containsExactlyElementsOf(resolvedByUrl.values());
    }

    @Test
    @DisplayName("Two accessors wrapping structurally equal components behave consistently")
    void test_GetValueSet_StructurallyEqualComponentsBehaveConsistently() {
        // given: two structurally equal (but distinct) HAPI components.
        // Note: the HAPI backbone element does not override equals()/hashCode(),
        //       therefore only the produced mappings are compared here.
        final ConceptSetComponent firstComponent = realComponentWith("vs/a", "vs/b");
        final ConceptSetComponent secondComponent = realComponentWith("vs/a", "vs/b");
        final ConceptSetComponentAccessorR4 firstAccessor = new ConceptSetComponentAccessorR4(cache, firstComponent);
        final ConceptSetComponentAccessorR4 secondAccessor = new ConceptSetComponentAccessorR4(cache, secondComponent);
        final Map<String, ICanonicalTypeAccessor> byUrl = new LinkedHashMap<>();
        when(cache.getAccessor(any(), ArgumentMatchers.<Class<ICanonicalTypeAccessor>>any())).thenAnswer(invocation -> {
            final CanonicalType reference = invocation.getArgument(0);
            return byUrl.computeIfAbsent(reference.getValue(), url -> mock(ICanonicalTypeAccessor.class));
        });
        // when
        final ImmutableList<ICanonicalTypeAccessor> firstResult = firstAccessor.getValueSet();
        final ImmutableList<ICanonicalTypeAccessor> secondResult = secondAccessor.getValueSet();
        // then: both value-set mappings are equal element-by-element and follow the
        //       insertion order of the respective component
        assertThat(firstResult).hasSize(2);
        assertThat(secondResult).hasSize(2);
        assertThat(firstResult).isEqualTo(secondResult);
        assertThat(firstResult).containsExactlyElementsOf(byUrl.values());
        assertThat(secondResult).containsExactlyElementsOf(byUrl.values());
    }

    @Test
    @DisplayName("getValueSet() throws NullPointerException when the single reference cannot be resolved")
    void test_GetValueSet_SingleNullResolutionIsRejectedByCollector() {
        // given: the cache cannot resolve the reference and therefore returns null
        final CanonicalType reference = canonical("http://cts.nlm.nih.gov/fhir/ValueSet/2.16.840.1.113883.3.464.1003.105.12.1001_121");
        when(wrapped.getValueSet()).thenReturn(List.of(reference));
        final ICanonicalTypeAccessor unresolved = null;
        when(cache.getAccessor(same(reference), eq(ICanonicalTypeAccessor.class))).thenReturn(unresolved);
        // when / then: ImmutableList.toImmutableList() rejects the null mapping result,
        //              so no list is returned to the caller at all
        assertThatThrownBy(() -> accessor.getValueSet()).isInstanceOf(NullPointerException.class);
        verify(cache, times(1)).getAccessor(same(reference), eq(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getValueSet() throws NullPointerException for a null resolution in the middle of the list")
    void test_GetValueSet_NullResolutionInMiddleIsRejectedByCollector() {
        // given: "vs/a" -> accessorA, "vs/b" -> null, "vs/c" -> never reached
        final CanonicalType referenceA = canonical("vs/a");
        final CanonicalType referenceB = canonical("vs/b");
        final CanonicalType referenceC = canonical("vs/c");
        final ICanonicalTypeAccessor accessorA = stubAccessorFor(referenceA);
        final ICanonicalTypeAccessor unresolved = null;
        when(cache.getAccessor(same(referenceB), eq(ICanonicalTypeAccessor.class))).thenReturn(unresolved);
        when(wrapped.getValueSet()).thenReturn(List.of(referenceA, referenceB, referenceC));
        // when / then: the terminal operation fails while materialising the collected elements,
        //              hence no partially built list ever escapes the method
        assertThatThrownBy(() -> accessor.getValueSet()).isInstanceOf(NullPointerException.class);
        // the mapping ran until the null element was collected ...
        verify(cache, times(1)).getAccessor(same(referenceA), eq(ICanonicalTypeAccessor.class));
        verify(cache, times(1)).getAccessor(same(referenceB), eq(ICanonicalTypeAccessor.class));
        // ... and aborted right there, so the trailing reference is never looked up
        verify(cache, never()).getAccessor(same(referenceC), eq(ICanonicalTypeAccessor.class));
        assertThat(accessorA).isNotNull();
    }
}
