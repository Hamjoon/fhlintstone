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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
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
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class ConceptSetComponentAccessorR5_getValueSet_Test {

    /**
     * Shared (immutable) fixture data, created once for all tests.
     */
    private static ImmutableList<String> VALUE_SET_CANONICAL_URLS;

    // collaborators / system under test (re-created for every test)
    private ConceptSetComponent wrapped;

    private IAccessorCache cache;

    private ConceptSetComponentAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        VALUE_SET_CANONICAL_URLS = ImmutableList.of("http://example.com/fhir/ValueSet/lorem", "http://example.com/fhir/ValueSet/ipsum", "http://example.com/fhir/ValueSet/dolor");
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: the wrapped FHIR element and the accessor factory
        this.wrapped = mock(ConceptSetComponent.class);
        this.cache = mock(IAccessorCache.class);
        // given: the accessor under test
        this.accessor = new ConceptSetComponentAccessorR5(this.cache, this.wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // no external resources are held, only drop the references
        this.accessor = null;
        this.cache = null;
        this.wrapped = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        VALUE_SET_CANONICAL_URLS = null;
    }

    /**
     * Creates one {@link CanonicalType} per raw value while keeping the raw value byte-for-byte.
     */
    private static List<CanonicalType> canonicalsOf(final List<String> rawValues) {
        return rawValues.stream().map(CanonicalType::new).collect(Collectors.toList());
    }

    /**
     * Raw (possibly blank / malformed / unicode) canonical values used by the pass-through tests.
     */
    static Stream<Arguments> rawCanonicalValues() {
        return Stream.of(Arguments.of("empty canonical", List.of("")), Arguments.of("whitespace only canonicals", List.of("   ", "\t")), Arguments.of("valid and blank canonicals mixed", List.of("http://snomed.info/sct", "", "  ", "urn:oid:2.16.840.1.113883.6.96")), Arguments.of("malformed / unicode / fragment canonicals", List.of("not a canonical", "https://example.com/fhir/CodeSystem/äöü?x=1&y=2", "urn:oid:1.2.3#fragment with space")));
    }

    @Test
    @DisplayName("getValueSet() returns an empty list if the wrapped component has no value sets")
    void test_GetValueSet_NoList() {
        // given
        when(this.wrapped.getValueSet()).thenReturn(List.of());
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();
        // then: an empty immutable list instead of null, and no cache interaction at all
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("getValueSet() returns an empty list if the wrapped component contains an empty list")
    void test_GetValueSet_EmptyList() {
        // given
        when(this.wrapped.getValueSet()).thenReturn(List.of());
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();
        // then
        assertThat(result).isNotNull().isEmpty();
        verify(this.wrapped, times(1)).getValueSet();
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("getValueSet() wraps every canonical type in the correct order")
    void test_GetValueSet_ListWithContent() {
        // given
        final CanonicalType valueSet1 = new CanonicalType("http://www.whocc.no/atc");
        final CanonicalType valueSet2 = new CanonicalType("http://hl7.org/fhir/administrative-gender");
        final CanonicalType valueSet3 = new CanonicalType("urn:oid:2.16.840.1.113883.6.96");
        final ICanonicalTypeAccessor wrappedValueSet1 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor wrappedValueSet2 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor wrappedValueSet3 = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(List.of(valueSet1, valueSet2, valueSet3));
        when(this.cache.getAccessor(valueSet1, ICanonicalTypeAccessor.class)).thenReturn(wrappedValueSet1);
        when(this.cache.getAccessor(valueSet2, ICanonicalTypeAccessor.class)).thenReturn(wrappedValueSet2);
        when(this.cache.getAccessor(valueSet3, ICanonicalTypeAccessor.class)).thenReturn(wrappedValueSet3);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();
        // then: one-to-one mapping, insertion order preserved, correct count
        assertThat(result).hasSize(3).containsExactly(wrappedValueSet1, wrappedValueSet2, wrappedValueSet3);
        verify(this.cache, times(1)).getAccessor(valueSet1, ICanonicalTypeAccessor.class);
        verify(this.cache, times(1)).getAccessor(valueSet2, ICanonicalTypeAccessor.class);
        verify(this.cache, times(1)).getAccessor(valueSet3, ICanonicalTypeAccessor.class);
        verifyNoMoreInteractions(this.cache);
    }

    @Test
    @DisplayName("getValueSet() handles a single entry")
    void test_GetValueSet_ListWithSingleEntry() {
        // given
        final CanonicalType canonical = new CanonicalType("http://snomed.info/sct");
        final ICanonicalTypeAccessor cachedAccessor = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(List.of(canonical));
        when(this.cache.getAccessor(canonical, ICanonicalTypeAccessor.class)).thenReturn(cachedAccessor);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();
        // then: exactly one element, produced by the cache with the right accessor class
        assertThat(result).hasSize(1).containsExactly(cachedAccessor);
        assertThat(result.get(0)).isSameAs(cachedAccessor);
        verify(this.cache, times(1)).getAccessor(canonical, ICanonicalTypeAccessor.class);
    }

    @Test
    @DisplayName("getValueSet() returns an immutable list")
    void test_GetValueSet_ResultIsImmutable() {
        // given
        final CanonicalType canonical = new CanonicalType("http://example.com/cs");
        final ICanonicalTypeAccessor cachedAccessor = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor replacement = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(List.of(canonical));
        when(this.cache.getAccessor(canonical, ICanonicalTypeAccessor.class)).thenReturn(cachedAccessor);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();
        // then: the caller cannot modify the accessor's internal view
        assertThat(result).isInstanceOf(ImmutableList.class).isUnmodifiable();
        assertThatThrownBy(() -> result.add(replacement)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, replacement)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(result::clear).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("getValueSet() returns an empty list although a functional cache is available (collection cleared)")
    void test_GetValueSet_ClearedValueSetCollectionStaysEmpty() {
        // given: a real backbone element whose valueSet collection was explicitly cleared
        final ConceptSetComponent realComponent = new ConceptSetComponent();
        realComponent.setValueSet(new ArrayList<>());
        final ConceptSetComponentAccessorR5 realAccessor = new ConceptSetComponentAccessorR5(this.cache, realComponent);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = realAccessor.getValueSet();
        // then: no stale/deferred mapping happens, the cache is never touched
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("getValueSet() does not de-duplicate equal canonical references")
    void test_GetValueSet_DuplicateReferencesAreNotCollapsed() {
        // given: the very same canonical URL twice (equal values, two model instances)
        final CanonicalType first = new CanonicalType("http://example.com/fhir/ValueSet/dolor");
        final CanonicalType duplicate = new CanonicalType("http://example.com/fhir/ValueSet/dolor");
        final ICanonicalTypeAccessor firstAccessor = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor secondAccessor = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(List.of(first, duplicate));
        // the cache is queried twice, therefore two consecutive answers are provided
        when(this.cache.getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class))).thenReturn(firstAccessor, secondAccessor);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();
        // then: a Set-like collector must not be used - both positions keep their own accessor
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(firstAccessor);
        assertThat(result.get(1)).isSameAs(secondAccessor);
        verify(this.cache, times(2)).getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getValueSet() delegates exactly one lookup per element to the accessor cache")
    void test_GetValueSet_DelegatesEveryElementToTheCache() {
        // given
        final CanonicalType canonical = new CanonicalType("http://example.com/cs");
        final ICanonicalTypeAccessor cachedAccessor = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(List.of(canonical));
        when(this.cache.getAccessor(canonical, ICanonicalTypeAccessor.class)).thenReturn(cachedAccessor);
        // when
        this.accessor.getValueSet();
        // then: exactly one interaction, with the element and the fixed accessor class literal
        verify(this.cache, times(1)).getAccessor(canonical, ICanonicalTypeAccessor.class);
        verifyNoMoreInteractions(this.cache);
    }

    @Test
    @DisplayName("getValueSet() is repeatable: the same cached accessors are reused on every call")
    void test_GetValueSet_RepeatedCallsReuseTheCachedAccessors() {
        // given
        final CanonicalType canonical = new CanonicalType("http://example.com/cs");
        final ICanonicalTypeAccessor cachedAccessor = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(List.of(canonical));
        when(this.cache.getAccessor(canonical, ICanonicalTypeAccessor.class)).thenReturn(cachedAccessor);
        // when
        final ImmutableList<ICanonicalTypeAccessor> first = this.accessor.getValueSet();
        final ImmutableList<ICanonicalTypeAccessor> second = this.accessor.getValueSet();
        // then: no state mutation inside the method, no exception, stable content
        assertThat(second).containsExactlyElementsOf(first);
        assertThat(second.get(0)).isSameAs(first.get(0));
        verify(this.cache, times(2)).getAccessor(canonical, ICanonicalTypeAccessor.class);
    }

    @Test
    @DisplayName("getValueSet() fails with NullPointerException when the cache cannot provide an accessor")
    void test_GetValueSet_CacheReturningNullFails() {
        // given: no stubbing => the mock cache answers null for the requested canonical
        final CanonicalType canonical = new CanonicalType("http://example.com/cs");
        when(this.wrapped.getValueSet()).thenReturn(List.of(canonical));
        // when / then: ImmutableList.toImmutableList() rejects null elements immediately
        assertThatThrownBy(() -> this.accessor.getValueSet()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getValueSet() fails with NullPointerException when no accessor cache is attached")
    void test_GetValueSet_MissingCacheFails() {
        // given: the component holds one canonical reference (lenient: it may never be read)
        lenient().when(this.wrapped.getValueSet()).thenReturn(List.of(new CanonicalType("http://example.com/cs")));
        // when / then: an accessor without cache must fail loudly instead of returning a bogus result
        assertThatThrownBy(() -> {
            final ConceptSetComponentAccessorR5 cacheless = new ConceptSetComponentAccessorR5(null, this.wrapped);
            cacheless.getValueSet();
        }).isInstanceOf(NullPointerException.class);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("rawCanonicalValues")
    @DisplayName("getValueSet() forwards the raw canonical values to the cache without any normalisation")
    void test_GetValueSet_RawCanonicalValuesArePassedThrough(final String scenario, final List<String> rawValues) {
        // given: mirror the raw values 1:1 into CanonicalType instances
        final List<CanonicalType> canonicals = canonicalsOf(rawValues);
        final List<ICanonicalTypeAccessor> cachedAccessors = rawValues.stream().map(it -> mock(ICanonicalTypeAccessor.class)).collect(Collectors.toList());
        final AtomicInteger callIndex = new AtomicInteger();
        when(this.wrapped.getValueSet()).thenReturn(canonicals);
        when(this.cache.getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class))).thenAnswer(invocation -> cachedAccessors.get(callIndex.getAndIncrement()));
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();
        // then: every raw entry contributes exactly one element, in order, untrimmed/unencoded
        assertThat(result).hasSize(rawValues.size()).containsExactlyElementsOf(cachedAccessors);
        final ArgumentCaptor<CanonicalType> captor = ArgumentCaptor.forClass(CanonicalType.class);
        verify(this.cache, times(rawValues.size())).getAccessor(captor.capture(), eq(ICanonicalTypeAccessor.class));
        final List<String> forwarded = captor.getAllValues().stream().map(CanonicalType::getValue).collect(Collectors.toList());
        assertThat(forwarded).isEqualTo(rawValues);
    }

    @Test
    @DisplayName("getValueSet() forwards a null entry to the cache and fails when the cache answers with null")
    void test_GetValueSet_NullEntryIsForwardedAndFails() {
        // given: a valueSet collection containing a null entry - no pre-filtering happens
        final CanonicalType valid = new CanonicalType("http://example.com/cs");
        final ICanonicalTypeAccessor validAccessor = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(Arrays.asList(valid, null));
        when(this.cache.getAccessor(valid, ICanonicalTypeAccessor.class)).thenReturn(validAccessor);
        // when / then: the null key reaches the cache; its null answer breaks the collection
        assertThatThrownBy(() -> this.accessor.getValueSet()).isInstanceOf(NullPointerException.class);
        verify(this.cache).getAccessor(isNull(), eq(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getValueSet() only reads the 'valueSet' collection (no leakage into filter/concept)")
    void test_GetValueSet_DoesNotTouchSiblingCollections() {
        // given
        final CanonicalType only = new CanonicalType("http://only-one.example");
        final ICanonicalTypeAccessor cachedAccessor = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(List.of(only));
        when(this.cache.getAccessor(only, ICanonicalTypeAccessor.class)).thenReturn(cachedAccessor);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();
        // then: exactly one lookup, and the sibling collections are never visited
        assertThat(result).containsExactly(cachedAccessor);
        verify(this.wrapped, times(1)).getValueSet();
        verify(this.wrapped, never()).getFilter();
        verify(this.wrapped, never()).getConcept();
        verify(this.cache, times(1)).getAccessor(only, ICanonicalTypeAccessor.class);
        verifyNoMoreInteractions(this.cache);
    }

    @Test
    @DisplayName("getValueSet() returns the very instances provided by the cache (identity)")
    void test_GetValueSet_UsesTheCachedInstances() {
        // given
        final CanonicalType url1 = new CanonicalType("http://one.example");
        final CanonicalType url2 = new CanonicalType("http://two.example");
        final CanonicalType url3 = new CanonicalType("http://three.example");
        final ICanonicalTypeAccessor acc1 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor acc2 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor acc3 = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(List.of(url1, url2, url3));
        when(this.cache.getAccessor(url1, ICanonicalTypeAccessor.class)).thenReturn(acc1);
        when(this.cache.getAccessor(url2, ICanonicalTypeAccessor.class)).thenReturn(acc2);
        when(this.cache.getAccessor(url3, ICanonicalTypeAccessor.class)).thenReturn(acc3);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();
        // then: the elements are the cached accessors themselves, not derived objects
        assertThat(result.get(0)).isSameAs(acc1);
        assertThat(result.get(1)).isSameAs(acc2);
        assertThat(result.get(2)).isSameAs(acc3);
    }

    @Test
    @DisplayName("getValueSet() keeps duplicates even when the cache hands back the same instance")
    void test_GetValueSet_SingletonCacheResponseIsNotCollapsed() {
        // given
        final CanonicalType x1 = new CanonicalType("http://x1");
        final CanonicalType x2 = new CanonicalType("http://x2");
        final CanonicalType x3 = new CanonicalType("http://x3");
        final ICanonicalTypeAccessor singleton = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(List.of(x1, x2, x3));
        when(this.cache.getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class))).thenReturn(singleton);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();
        // then: three positions referencing the identical instance
        assertThat(result).hasSize(3).containsExactly(singleton, singleton, singleton);
        assertThat(result).isEqualTo(ImmutableList.of(singleton, singleton, singleton));
        verify(this.cache, times(3)).getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class));
    }

    @Test
    @DisplayName("getValueSet() recomputes the projection on every invocation (no memoisation)")
    void test_GetValueSet_RecomputedOnEveryInvocation() {
        // given
        final List<CanonicalType> canonicals = canonicalsOf(VALUE_SET_CANONICAL_URLS);
        final ICanonicalTypeAccessor acc0 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor acc1 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor acc2 = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(canonicals);
        when(this.cache.getAccessor(canonicals.get(0), ICanonicalTypeAccessor.class)).thenReturn(acc0);
        when(this.cache.getAccessor(canonicals.get(1), ICanonicalTypeAccessor.class)).thenReturn(acc1);
        when(this.cache.getAccessor(canonicals.get(2), ICanonicalTypeAccessor.class)).thenReturn(acc2);
        // when: the same accessor is queried twice
        final ImmutableList<ICanonicalTypeAccessor> first = this.accessor.getValueSet();
        final ImmutableList<ICanonicalTypeAccessor> second = this.accessor.getValueSet();
        // then: equal content, distinct instances, and 2 x N cache lookups
        assertThat(first).containsExactly(acc0, acc1, acc2);
        assertThat(second).isEqualTo(first).isNotSameAs(first);
        verify(this.cache, times(2)).getAccessor(canonicals.get(0), ICanonicalTypeAccessor.class);
        verify(this.cache, times(2)).getAccessor(canonicals.get(1), ICanonicalTypeAccessor.class);
        verify(this.cache, times(2)).getAccessor(canonicals.get(2), ICanonicalTypeAccessor.class);
    }

    @Test
    @DisplayName("getValueSet() reads the live collection: earlier results stay snapshots")
    void test_GetValueSet_ReadsTheLiveCollectionOnEveryCall() {
        // given: a real backbone element with two canonical references
        final CanonicalType a = new CanonicalType("http://a");
        final CanonicalType b = new CanonicalType("http://b");
        final CanonicalType c = new CanonicalType("http://c");
        final ConceptSetComponent realComponent = new ConceptSetComponent();
        realComponent.setValueSet(new ArrayList<>(List.of(a, b)));
        final ConceptSetComponentAccessorR5 realAccessor = new ConceptSetComponentAccessorR5(this.cache, realComponent);
        final ICanonicalTypeAccessor accA = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor accB = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor accC = mock(ICanonicalTypeAccessor.class);
        when(this.cache.getAccessor(a, ICanonicalTypeAccessor.class)).thenReturn(accA);
        when(this.cache.getAccessor(b, ICanonicalTypeAccessor.class)).thenReturn(accB);
        when(this.cache.getAccessor(c, ICanonicalTypeAccessor.class)).thenReturn(accC);
        // when: first projection, then a new canonical is added, then the projection again
        final ImmutableList<ICanonicalTypeAccessor> first = realAccessor.getValueSet();
        realComponent.getValueSet().add(c);
        final ImmutableList<ICanonicalTypeAccessor> second = realAccessor.getValueSet();
        // then: the first list is a snapshot, the second reflects the addition
        assertThat(first).hasSize(2).containsExactly(accA, accB);
        assertThat(second).hasSize(3).containsExactly(accA, accB, accC);
        verify(this.cache, times(1)).getAccessor(c, ICanonicalTypeAccessor.class);
    }

    @Test
    @DisplayName("getValueSet() rejected mutations cannot corrupt the wrapped component")
    void test_GetValueSet_RejectedMutationLeavesComponentUntouched() {
        // given
        final CanonicalType a = new CanonicalType("http://a");
        final CanonicalType b = new CanonicalType("http://b");
        final ConceptSetComponent realComponent = new ConceptSetComponent();
        realComponent.setValueSet(new ArrayList<>(List.of(a, b)));
        final ConceptSetComponentAccessorR5 realAccessor = new ConceptSetComponentAccessorR5(this.cache, realComponent);
        final ICanonicalTypeAccessor accA = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor accB = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor replacement = mock(ICanonicalTypeAccessor.class);
        when(this.cache.getAccessor(a, ICanonicalTypeAccessor.class)).thenReturn(accA);
        when(this.cache.getAccessor(b, ICanonicalTypeAccessor.class)).thenReturn(accB);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = realAccessor.getValueSet();
        // then: mutations are refused ...
        assertThat(result).containsExactly(accA, accB);
        assertThatThrownBy(() -> result.set(0, replacement)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(result::clear).isInstanceOf(UnsupportedOperationException.class);
        // ... and the underlying FHIR component stays untouched
        assertThat(realComponent.getValueSet()).hasSize(2).containsExactly(a, b);
    }

    @Test
    @DisplayName("getValueSet() propagates cache failures unchanged (no wrapping)")
    void test_GetValueSet_PropagatesCacheExceptions() {
        // given
        final CanonicalType bad = new CanonicalType("http://bad");
        when(this.wrapped.getValueSet()).thenReturn(List.of(bad));
        when(this.cache.getAccessor(bad, ICanonicalTypeAccessor.class)).thenThrow(new IllegalArgumentException("unknown canonical"));
        // when / then: the original exception type and message reach the caller
        assertThatThrownBy(() -> this.accessor.getValueSet()).isInstanceOf(IllegalArgumentException.class).hasMessage("unknown canonical");
    }

    @Test
    @DisplayName("getValueSet() fails atomically when one of several lookups blows up")
    void test_GetValueSet_MidStreamFailureIsAtomic() {
        // given
        final CanonicalType ok = new CanonicalType("http://ok1");
        final CanonicalType boom = new CanonicalType("http://boom");
        final ICanonicalTypeAccessor okAccessor = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(List.of(ok, boom));
        when(this.cache.getAccessor(ok, ICanonicalTypeAccessor.class)).thenReturn(okAccessor);
        when(this.cache.getAccessor(boom, ICanonicalTypeAccessor.class)).thenThrow(new IllegalStateException("cannot resolve"));
        // when / then: no partial list is produced, the operation fails as a whole
        assertThatThrownBy(() -> this.accessor.getValueSet()).isInstanceOf(IllegalStateException.class).hasMessage("cannot resolve");
        verify(this.cache, times(1)).getAccessor(ok, ICanonicalTypeAccessor.class);
        verify(this.cache, times(1)).getAccessor(boom, ICanonicalTypeAccessor.class);
    }

    @Test
    @DisplayName("getValueSet() fails with NullPointerException when the accessor wraps no component")
    void test_GetValueSet_MissingWrappedComponentFails() {
        // when / then: the failure surfaces before any cache lookup happens
        assertThatThrownBy(() -> {
            final ConceptSetComponentAccessorR5 orphan = new ConceptSetComponentAccessorR5(this.cache, null);
            orphan.getValueSet();
        }).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("getValueSet() maps 1000 canonical references without truncation or reordering")
    void test_GetValueSet_LargeCollection() {
        // given
        final int size = 1000;
        final List<String> expectedUrls = new ArrayList<>(size);
        final List<CanonicalType> canonicals = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final String url = "http://cs.example/" + i;
            expectedUrls.add(url);
            canonicals.add(new CanonicalType(url));
        }
        final ICanonicalTypeAccessor shared = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(canonicals);
        when(this.cache.getAccessor(any(CanonicalType.class), eq(ICanonicalTypeAccessor.class))).thenReturn(shared);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = this.accessor.getValueSet();
        // then: no truncation, exactly one lookup per element, original order kept
        assertThat(result).hasSize(size).containsOnly(shared);
        final ArgumentCaptor<CanonicalType> captor = ArgumentCaptor.forClass(CanonicalType.class);
        verify(this.cache, times(size)).getAccessor(captor.capture(), eq(ICanonicalTypeAccessor.class));
        final List<String> forwarded = captor.getAllValues().stream().map(CanonicalType::getValue).collect(Collectors.toList());
        assertThat(forwarded).isEqualTo(expectedUrls);
    }

    @Test
    @DisplayName("getValueSet() throws NullPointerException when the component reports a null collection")
    void test_GetValueSet_NullValueSetCollectionFails() {
        // given: the component exists but its valueSet collection resolves to null
        when(this.wrapped.getValueSet()).thenReturn((List<CanonicalType>) null);
        // when / then: the unguarded .stream() call fails and no cache interaction happens
        assertThatThrownBy(() -> this.accessor.getValueSet()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(this.cache);
    }

    @Test
    @DisplayName("getValueSet() fails loudly when the collection disappears after a successful call")
    void test_GetValueSet_ValueSetCollectionBecomesNullAfterwards() {
        // given: the first call sees a populated collection, the second one sees null
        final CanonicalType canonical = new CanonicalType("http://example.com/cs");
        final ICanonicalTypeAccessor cachedAccessor = mock(ICanonicalTypeAccessor.class);
        when(this.wrapped.getValueSet()).thenReturn(List.of(canonical)).thenReturn((List<CanonicalType>) null);
        when(this.cache.getAccessor(canonical, ICanonicalTypeAccessor.class)).thenReturn(cachedAccessor);
        // when: the first projection succeeds ...
        final ImmutableList<ICanonicalTypeAccessor> first = this.accessor.getValueSet();
        // then: ... and stays intact and readable ...
        assertThat(first).containsExactly(cachedAccessor);
        // when: ... but the next call reads the (now null) live collection ...
        // then: ... and fails loudly instead of returning a stale/empty projection
        assertThatThrownBy(() -> this.accessor.getValueSet()).isInstanceOf(NullPointerException.class);
    }
}
