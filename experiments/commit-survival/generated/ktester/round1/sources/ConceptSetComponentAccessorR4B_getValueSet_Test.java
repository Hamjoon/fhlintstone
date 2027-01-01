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
import java.util.List;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ConceptSetComponentAccessorR4B_getValueSet_Test {

    /**
     * Shared fixture data used by several test cases.
     */
    private static String urlFirst;

    private static String urlSecond;

    private static String urlThird;

    /**
     * Dependencies of the class under test.
     */
    private ConceptSetComponent wrapped;

    private IAccessorCache cache;

    /**
     * Instance under test.
     */
    private ConceptSetComponentAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialize the (immutable) shared fixture data once for all test cases.
        urlFirst = "http://example.com/CodeSystem/system#first";
        urlSecond = "http://example.com/CodeSystem/system#second";
        urlThird = "http://example.com/CodeSystem/system#third";
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh mocks for every test case so that no state leaks between tests.
        wrapped = mock(ConceptSetComponent.class);
        cache = mock(IAccessorCache.class);
        // The accessor is constructed with its two collaborators only (public API).
        accessor = new ConceptSetComponentAccessorR4B(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that nothing survives a test case.
        accessor = null;
        cache = null;
        wrapped = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to release: no global resources were opened.
        urlFirst = null;
        urlSecond = null;
        urlThird = null;
    }

    /**
     * Builds a mocked FHIR canonical reference carrying the given URL.
     *
     * @param url the canonical URL reported by {@link CanonicalType#getValue()}
     * @return a mocked {@link CanonicalType}
     */
    private CanonicalType canonicalReference(final String url) {
        final CanonicalType reference = mock(CanonicalType.class);
        when(reference.getValue()).thenReturn(url);
        return reference;
    }

    @Test
    void test_GetValueSet_NoList() {
        // given
        when(wrapped.hasValueSet()).thenReturn(false);
        when(wrapped.getValueSet()).thenReturn(List.of());
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThat(result).isEmpty();
        verify(cache, never()).getAccessor(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq(ICanonicalTypeAccessor.class));
    }

    @Test
    void test_GetValueSet_EmptyList() {
        // given
        when(wrapped.hasValueSet()).thenReturn(true);
        when(wrapped.getValueSet()).thenReturn(List.of());
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetValueSet_SingleElement() {
        // given
        final CanonicalType valueSet = mock(CanonicalType.class);
        final ICanonicalTypeAccessor wrappedValueSet = mock(ICanonicalTypeAccessor.class);
        when(wrapped.hasValueSet()).thenReturn(true);
        when(wrapped.getValueSet()).thenReturn(List.of(valueSet));
        when(cache.getAccessor(valueSet, ICanonicalTypeAccessor.class)).thenReturn(wrappedValueSet);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThat(result).containsExactly(wrappedValueSet);
    }

    @Test
    void test_GetValueSet_ListWithContent() {
        // given
        final CanonicalType valueSet1 = mock(CanonicalType.class);
        final CanonicalType valueSet2 = mock(CanonicalType.class);
        final CanonicalType valueSet3 = mock(CanonicalType.class);
        final ICanonicalTypeAccessor wrappedValueSet1 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor wrappedValueSet2 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor wrappedValueSet3 = mock(ICanonicalTypeAccessor.class);
        when(wrapped.hasValueSet()).thenReturn(true);
        when(wrapped.getValueSet()).thenReturn(List.of(valueSet1, valueSet2, valueSet3));
        when(cache.getAccessor(valueSet1, ICanonicalTypeAccessor.class)).thenReturn(wrappedValueSet1);
        when(cache.getAccessor(valueSet2, ICanonicalTypeAccessor.class)).thenReturn(wrappedValueSet2);
        when(cache.getAccessor(valueSet3, ICanonicalTypeAccessor.class)).thenReturn(wrappedValueSet3);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThat(result).containsExactly(wrappedValueSet1, wrappedValueSet2, wrappedValueSet3);
        assertThat(result).hasSize(3);
    }

    @Test
    void test_GetValueSet_PreservesOrderAndDuplicates() {
        // given
        final CanonicalType valueSet1 = mock(CanonicalType.class);
        final CanonicalType valueSet2 = mock(CanonicalType.class);
        final ICanonicalTypeAccessor wrappedValueSet1 = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor wrappedValueSet2 = mock(ICanonicalTypeAccessor.class);
        when(wrapped.hasValueSet()).thenReturn(true);
        when(wrapped.getValueSet()).thenReturn(List.of(valueSet1, valueSet2, valueSet1));
        when(cache.getAccessor(valueSet1, ICanonicalTypeAccessor.class)).thenReturn(wrappedValueSet1);
        when(cache.getAccessor(valueSet2, ICanonicalTypeAccessor.class)).thenReturn(wrappedValueSet2);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThat(result).containsExactly(wrappedValueSet1, wrappedValueSet2, wrappedValueSet1);
    }

    @Test
    void test_GetValueSet_ReturnsImmutableList() {
        // given
        when(wrapped.hasValueSet()).thenReturn(true);
        when(wrapped.getValueSet()).thenReturn(List.of());
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThat(result).isNotNull().isInstanceOf(ImmutableList.class);
    }

//     @Test
//     void test_GetValueSet_NoValueSetReferences_ReturnsEmptyImmutableList() {
//         // given: the wrapped component carries no canonical value-set references at all
//         when(wrapped.getValueSet()).thenReturn(List.of());
//         // when
//         final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
//         // then: an empty (but non-null) immutable list is returned ...
//         assertThat(result).isNotNull().isEmpty().hasSize(0);
//         // ... and the stream mapping short-circuits, so the cache is never consulted.
//         verify(cache, never()).getAccessor(any(), eq(ICanonicalTypeAccessor.class));
//         verifyNoInteractions(cache);
//     }

    @Test
    void test_GetValueSet_SingleCanonicalReference_IsResolvedViaCache() {
        // given: exactly one canonical reference pointing at a SHR CodeableConcept
        final CanonicalType valueSet = canonicalReference(urlFirst);
        final ICanonicalTypeAccessor mappedAccessor = mock(ICanonicalTypeAccessor.class);
        when(wrapped.getValueSet()).thenReturn(List.of(valueSet));
        when(cache.getAccessor(valueSet, ICanonicalTypeAccessor.class)).thenReturn(mappedAccessor);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then: the single reference is mapped through the cache into exactly one accessor
        assertThat(result).containsExactly(mappedAccessor);
        assertThat(result).isEqualTo(ImmutableList.of(mappedAccessor));
        assertThat(result).isInstanceOf(ImmutableList.class);
        verify(cache).getAccessor(valueSet, ICanonicalTypeAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    /**
     * Verifies that every canonical reference is mapped once and only once and that the
     * order of the source list is preserved by the {@code stream() + collect()} operation.
     *
     * @param numberOfReferences amount of canonical references contained in the component
     */
    @ParameterizedTest(name = "#{index}: {0} canonical references keep their original order")
    @ValueSource(ints = { 2, 3, 5 })
    void test_GetValueSet_MultipleCanonicalReferences_PreserveOrder(final int numberOfReferences) {
        // given: a source list of N canonical references, each resolvable by the cache
        final List<CanonicalType> sourceReferences = new ArrayList<>(numberOfReferences);
        final List<CanonicalType> createdReferences = new ArrayList<>(numberOfReferences);
        final List<ICanonicalTypeAccessor> expectedAccessors = new ArrayList<>(numberOfReferences);
        for (int index = 0; index < numberOfReferences; index++) {
            final CanonicalType reference = canonicalReference("http://example.com/CodeSystem/system#" + index);
            final ICanonicalTypeAccessor mappedAccessor = mock(ICanonicalTypeAccessor.class);
            createdReferences.add(reference);
            sourceReferences.add(reference);
            expectedAccessors.add(mappedAccessor);
            when(cache.getAccessor(reference, ICanonicalTypeAccessor.class)).thenReturn(mappedAccessor);
        }
        when(wrapped.getValueSet()).thenReturn(sourceReferences);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then: size and order match the source list one-to-one
        assertThat(result).hasSize(numberOfReferences);
        assertThat(result).containsExactlyElementsOf(expectedAccessors);
        for (final CanonicalType reference : createdReferences) {
            verify(cache, times(1)).getAccessor(reference, ICanonicalTypeAccessor.class);
        }
        verifyNoMoreInteractions(cache);
    }

    @Test
    void test_GetValueSet_KnownFixtures_AreMappedInDeclarationOrder() {
        // given: the three shared fixture URLs in declaration order (canonicalA/B/C analogue)
        final CanonicalType canonicalA = canonicalReference(urlFirst);
        final CanonicalType canonicalB = canonicalReference(urlSecond);
        final CanonicalType canonicalC = canonicalReference(urlThird);
        final ICanonicalTypeAccessor accessorA = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor accessorB = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor accessorC = mock(ICanonicalTypeAccessor.class);
        when(wrapped.getValueSet()).thenReturn(Arrays.asList(canonicalA, canonicalB, canonicalC));
        when(cache.getAccessor(canonicalA, ICanonicalTypeAccessor.class)).thenReturn(accessorA);
        when(cache.getAccessor(canonicalB, ICanonicalTypeAccessor.class)).thenReturn(accessorB);
        when(cache.getAccessor(canonicalC, ICanonicalTypeAccessor.class)).thenReturn(accessorC);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then
        assertThat(result).containsExactly(accessorA, accessorB, accessorC);
        assertThat(result).hasSize(3);
    }

    @Test
    void test_GetValueSet_RepeatedInvocation_IsConsistentAndStateless() {
        // given: two canonical references with cached accessors
        final CanonicalType referenceA = canonicalReference(urlFirst);
        final CanonicalType referenceB = canonicalReference(urlSecond);
        final ICanonicalTypeAccessor accessorA = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor accessorB = mock(ICanonicalTypeAccessor.class);
        when(wrapped.getValueSet()).thenReturn(Arrays.asList(referenceA, referenceB));
        when(cache.getAccessor(referenceA, ICanonicalTypeAccessor.class)).thenReturn(accessorA);
        when(cache.getAccessor(referenceB, ICanonicalTypeAccessor.class)).thenReturn(accessorB);
        // when: the method is invoked twice in a row
        final ImmutableList<ICanonicalTypeAccessor> firstCall = accessor.getValueSet();
        final ImmutableList<ICanonicalTypeAccessor> secondCall = accessor.getValueSet();
        // then: both results are equal (same accessors, same order) ...
        assertThat(firstCall).isEqualTo(secondCall).containsExactly(accessorA, accessorB);
        // ... and every invocation repeats the cache lookups, proving no internal caching.
        verify(cache, times(2)).getAccessor(referenceA, ICanonicalTypeAccessor.class);
        verify(cache, times(2)).getAccessor(referenceB, ICanonicalTypeAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    @Test
    void test_GetValueSet_ReturnedCollection_IsImmutable() {
        // given: a single canonical reference so that the collected list has content
        final CanonicalType reference = canonicalReference(urlFirst);
        final ICanonicalTypeAccessor mappedAccessor = mock(ICanonicalTypeAccessor.class);
        when(wrapped.getValueSet()).thenReturn(List.of(reference));
        when(cache.getAccessor(reference, ICanonicalTypeAccessor.class)).thenReturn(mappedAccessor);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then: the contract of the return type holds - callers cannot modify the list
        assertThat(result).isNotNull().isInstanceOf(ImmutableList.class);
        assertThatThrownBy(() -> result.add(mock(ICanonicalTypeAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        // the content is untouched by the failed modification attempts
        assertThat(result).containsExactly(mappedAccessor);
    }

    @Test
    void test_GetValueSet_DelegatesEveryReferenceToTheAccessorCache() {
        // given: two canonical references, both resolvable by the cache
        final CanonicalType referenceA = canonicalReference(urlFirst);
        final CanonicalType referenceB = canonicalReference(urlSecond);
        final ICanonicalTypeAccessor accessorA = mock(ICanonicalTypeAccessor.class);
        final ICanonicalTypeAccessor accessorB = mock(ICanonicalTypeAccessor.class);
        when(wrapped.getValueSet()).thenReturn(Arrays.asList(referenceA, referenceB));
        when(cache.getAccessor(referenceA, ICanonicalTypeAccessor.class)).thenReturn(accessorA);
        when(cache.getAccessor(referenceB, ICanonicalTypeAccessor.class)).thenReturn(accessorB);
        // when
        final ImmutableList<ICanonicalTypeAccessor> result = accessor.getValueSet();
        // then: resolution is fully delegated to getCache().getAccessor(.., ICanonicalTypeAccessor.class)
        assertThat(result).containsExactly(accessorA, accessorB);
        verify(cache, times(2)).getAccessor(any(), eq(ICanonicalTypeAccessor.class));
        verify(cache).getAccessor(referenceA, ICanonicalTypeAccessor.class);
        verify(cache).getAccessor(referenceB, ICanonicalTypeAccessor.class);
        // no other cache API (and no validation logic of its own) is used
        verifyNoMoreInteractions(cache);
    }

    @Test
    void test_GetValueSet_CacheCannotResolveReferences_DelegatesWithoutValidating() {
        // given: two unknown resources - the cache resolves neither of them (returns null)
        final CanonicalType referenceA = canonicalReference(urlFirst);
        final CanonicalType referenceB = canonicalReference(urlSecond);
        when(wrapped.getValueSet()).thenReturn(Arrays.asList(referenceA, referenceB));
        when(cache.getAccessor(referenceA, ICanonicalTypeAccessor.class)).thenReturn(null);
        when(cache.getAccessor(referenceB, ICanonicalTypeAccessor.class)).thenReturn(null);
        // when / then: getValueSet() performs no validation of its own; it blindly delegates.
        // Because the target collection is an ImmutableList (which forbids null elements),
        // the unresolved (null) lookups surface as a NullPointerException instead of a list
        // containing bogus entries.
        assertThatThrownBy(() -> accessor.getValueSet()).isInstanceOf(NullPointerException.class);
        // both delegations nevertheless took place - the method does not pre-check anything
        verify(cache).getAccessor(referenceA, ICanonicalTypeAccessor.class);
        verify(cache).getAccessor(referenceB, ICanonicalTypeAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    @Test
    void test_GetValueSet_UnderlyingValueSetListIsNull_FailsFastWithNpe() {
        // given: the optional 'value' element was never set, so the R4B model returns null
        when(wrapped.getValueSet()).thenReturn(null);
        // when / then: the implementation dereferences the returned collection directly
        // (this.component.getValueSet().stream()) and therefore fails fast with an NPE
        // instead of silently returning an empty immutable list.
        assertThatThrownBy(() -> accessor.getValueSet()).isInstanceOf(NullPointerException.class);
        // no accessor-cache lookup is performed at all
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetValueSet_ValueSetListContainsNullEntry_FailsFast() {
        // given: a source collection whose second entry is null
        final CanonicalType referenceA = canonicalReference(urlFirst);
        final ICanonicalTypeAccessor accessorA = mock(ICanonicalTypeAccessor.class);
        when(wrapped.getValueSet()).thenReturn(Arrays.asList(referenceA, null));
        when(cache.getAccessor(referenceA, ICanonicalTypeAccessor.class)).thenReturn(accessorA);
        // when / then: the stream mapping cannot tolerate a null filter, so the failure
        // surfaces as an exception rather than a list holding a bogus accessor.
        assertThatThrownBy(() -> accessor.getValueSet()).isInstanceOf(NullPointerException.class);
        // the first reference was resolved before the failure, the null filter was rejected too
        verify(cache).getAccessor(referenceA, ICanonicalTypeAccessor.class);
        verify(cache).getAccessor(isNull(), eq(ICanonicalTypeAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    @Test
    void test_GetValueSet_NullBackingComponent_FailsFastWithNpe() throws Exception {
        // given: the private backing model is forced to null (the private field is not
        // accessible through the public API, therefore reflection is used here)
        final Field componentField = ConceptSetComponentAccessorR4B.class.getDeclaredField("component");
        componentField.setAccessible(true);
        componentField.set(accessor, null);
        // when / then: dereferencing this.component.getValueSet() must fail fast with an NPE
        assertThatThrownBy(() -> accessor.getValueSet()).isInstanceOf(NullPointerException.class);
        // no accessor-cache lookup is performed and no list is returned
        verifyNoInteractions(cache);
    }
}