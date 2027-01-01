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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class ValueSetComposeComponentAccessorR4B_getInclude_Test {

    /**
     * Shared state for all test cases of this class.
     */
    private static IAccessorCache sharedCache;

    /**
     * Mock of the wrapped FHIR R4B model element.
     */
    @Mock
    private ValueSetComposeComponent composeComponent;

    /**
     * Mock of the accessor cache (accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ValueSetComposeComponentAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // A cache instance shared by all tests (only used for reference purposes here).
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // "given": build the target object with its dependencies.
        accessor = new ValueSetComposeComponentAccessorR4B(cache, composeComponent);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    @Test
    void test_GetInclude_NoList() {
        // given
        when(composeComponent.getInclude()).thenReturn(List.of());
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetInclude_EmptyList() {
        // given
        when(composeComponent.getInclude()).thenReturn(List.of());
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetInclude_ListWithContent() {
        // given
        final var value1 = mock(ConceptSetComponent.class);
        final var value2 = mock(ConceptSetComponent.class);
        final var value3 = mock(ConceptSetComponent.class);
        when(composeComponent.getInclude()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(IConceptSetComponentAccessor.class);
        final var wrappedValue2 = mock(IConceptSetComponentAccessor.class);
        final var wrappedValue3 = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(value1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue3);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
        verify(cache).getAccessor(value1, IConceptSetComponentAccessor.class);
        verify(cache).getAccessor(value2, IConceptSetComponentAccessor.class);
        verify(cache).getAccessor(value3, IConceptSetComponentAccessor.class);
    }

    @Test
    void test_GetInclude_ListWithSingleElement() {
        // given
        final var value1 = mock(ConceptSetComponent.class);
        when(composeComponent.getInclude()).thenReturn(List.of(value1));
        final var wrappedValue1 = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(value1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then
        assertThat(result).hasSize(1).containsExactly(wrappedValue1);
    }

    @Test
    void test_GetInclude_IsIdempotent() {
        // given
        final var value1 = mock(ConceptSetComponent.class);
        when(composeComponent.getInclude()).thenReturn(List.of(value1));
        final var wrappedValue1 = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(value1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        // when
        final ImmutableList<IConceptSetComponentAccessor> first = accessor.getInclude();
        final ImmutableList<IConceptSetComponentAccessor> second = accessor.getInclude();
        // then
        assertThat(first).isEqualTo(second).containsExactly(wrappedValue1);
    }

    @Test
    @DisplayName("getInclude - empty include collection")
    void test_GetInclude_EmptyIncludeCollection() {
        // given: a compose component without any 'include' children (mocked model)
        when(composeComponent.getInclude()).thenReturn(List.of());
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then: non-null empty immutable list, the stream branch is never executed and the
        //       accessor cache is never consulted.
        assertThat(result).isNotNull().isEmpty();
        verifyNoInteractions(cache);
        // given: a real FHIR model whose include list was explicitly cleared after adding one element
        final ValueSetComposeComponent clearedComponent = new ValueSet.ValueSetComposeComponent();
        clearedComponent.addInclude(new ConceptSetComponent().setSystem("http://loinc.org"));
        clearedComponent.getInclude().clear();
        final ValueSetComposeComponentAccessorR4B clearedAccessor = new ValueSetComposeComponentAccessorR4B(cache, clearedComponent);
        // when
        final ImmutableList<IConceptSetComponentAccessor> clearedResult = clearedAccessor.getInclude();
        // then: zero iterations still produce a valid empty immutable collection
        assertThat(clearedResult).isNotNull().isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getInclude - single include component mapping")
    void test_GetInclude_SingleIncludeComponentMapping() {
        // given: exactly one include component
        final ConceptSetComponent include = new ConceptSetComponent().setSystem("http://snomed.info/sct");
        when(composeComponent.getInclude()).thenReturn(List.of(include));
        final IConceptSetComponentAccessor cachedAccessor = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(include, IConceptSetComponentAccessor.class)).thenReturn(cachedAccessor);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then: size 1, the element is the very accessor produced by the cache ...
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isSameAs(cachedAccessor);
        // ... and the cache is asked for the very same (unmodified) source element instance
        verify(cache).getAccessor(same(include), eq(IConceptSetComponentAccessor.class));
        verifyNoMoreInteractions(cache);
        // getInclude() is a pure mapping: it never touches the returned accessor itself
        verifyNoInteractions(cachedAccessor);
    }

    @Test
    @DisplayName("getInclude - multiple include components keep order and completeness")
    void test_GetInclude_MultipleIncludeComponents() {
        // --- scenario 1: three distinct include components keep their insertion order ---
        final ConceptSetComponent c1 = new ConceptSetComponent().setSystem("http://snomed.info/sct");
        final ConceptSetComponent c2 = new ConceptSetComponent().setSystem("http://loinc.org");
        final ConceptSetComponent c3 = new ConceptSetComponent().setSystem("urn:oid:2.16.840.1.113883.6.1");
        when(composeComponent.getInclude()).thenReturn(List.of(c1, c2, c3));
        final IConceptSetComponentAccessor a1 = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor a2 = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor a3 = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(c1, IConceptSetComponentAccessor.class)).thenReturn(a1);
        when(cache.getAccessor(c2, IConceptSetComponentAccessor.class)).thenReturn(a2);
        when(cache.getAccessor(c3, IConceptSetComponentAccessor.class)).thenReturn(a3);
        // when
        final ImmutableList<IConceptSetComponentAccessor> ordered = accessor.getInclude();
        // then
        assertThat(ordered).hasSize(3).containsExactly(a1, a2, a3);
        assertThat(ordered).allSatisfy(element -> assertThat(element).isNotNull());
        verify(cache, times(3)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
        // --- scenario 2: equal but distinct instances are NOT de-duplicated ---
        final IAccessorCache recordingCache = mock(IAccessorCache.class);
        final ValueSetComposeComponent duplicatesComponent = mock(ValueSetComposeComponent.class);
        final ConceptSetComponent dup1 = new ConceptSetComponent().setSystem("http://loinc.org");
        final ConceptSetComponent dup2 = new ConceptSetComponent().setSystem("http://loinc.org");
        when(duplicatesComponent.getInclude()).thenReturn(List.of(dup1, dup2));
        final IConceptSetComponentAccessor da1 = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor da2 = mock(IConceptSetComponentAccessor.class);
        when(recordingCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(da1, da2);
        final ImmutableList<IConceptSetComponentAccessor> duplicated = new ValueSetComposeComponentAccessorR4B(recordingCache, duplicatesComponent).getInclude();
        assertThat(duplicated).hasSize(2);
        // exactly one cache lookup per source element
        verify(recordingCache, times(2)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
        // --- scenario 3: a large list is mapped completely (no truncation) ---
        final IAccessorCache largeCache = mock(IAccessorCache.class);
        final ValueSetComposeComponent largeComponent = mock(ValueSetComposeComponent.class);
        final List<ConceptSetComponent> manyElements = IntStream.rangeClosed(1, 50).mapToObj(i -> new ConceptSetComponent().setSystem("http://example.org/system-" + i)).collect(Collectors.toList());
        when(largeComponent.getInclude()).thenReturn(manyElements);
        final List<IConceptSetComponentAccessor> manyAccessors = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            manyAccessors.add(mock(IConceptSetComponentAccessor.class));
        }
        final AtomicInteger cursor = new AtomicInteger();
        when(largeCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenAnswer(invocation -> manyAccessors.get(cursor.getAndIncrement()));
        final ImmutableList<IConceptSetComponentAccessor> largeResult = new ValueSetComposeComponentAccessorR4B(largeCache, largeComponent).getInclude();
        assertThat(largeResult).hasSize(50).containsExactlyElementsOf(manyAccessors);
        assertThat(largeResult).doesNotContainNull();
        verify(largeCache, times(50)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
    }

    @Test
    @DisplayName("getInclude - ImmutableList contract and idempotency")
    void test_GetInclude_ReturnTypeContractAndImmutability() {
        // given
        final ConceptSetComponent include = new ConceptSetComponent().setSystem("http://loinc.org");
        when(composeComponent.getInclude()).thenReturn(List.of(include));
        final IConceptSetComponentAccessor wrapped = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(include, IConceptSetComponentAccessor.class)).thenReturn(wrapped);
        // when
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getInclude();
        // then: the returned collection really is a Guava ImmutableList ...
        assertThat(result).isInstanceOf(ImmutableList.class);
        // ... and rejects every mutation attempt
        assertThatThrownBy(() -> result.add(mock(IConceptSetComponentAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.set(0, wrapped)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        // the failed mutation attempts did not change the content
        assertThat(result).containsExactly(wrapped);
        // repeated invocations are side-effect free and yield equal (but freshly collected) lists
        final ImmutableList<IConceptSetComponentAccessor> second = accessor.getInclude();
        assertThat(second).isNotNull().isEqualTo(result).containsExactly(wrapped);
    }

    @Test
    @DisplayName("getInclude - defensive and error handling")
    void test_GetInclude_DefensiveAndErrorHandling() {
        // --- scenario 1: the model exposes a null include collection -----------------------------
        // The implementation calls .stream() directly without a null guard, so an NPE is thrown
        // (documented current behaviour) and the cache is never touched.
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final ValueSetComposeComponent nullIncludesComponent = mock(ValueSetComposeComponent.class);
        when(nullIncludesComponent.getInclude()).thenReturn(null);
        final ValueSetComposeComponentAccessorR4B nullIncludesAccessor = new ValueSetComposeComponentAccessorR4B(localCache, nullIncludesComponent);
        assertThatThrownBy(nullIncludesAccessor::getInclude).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(localCache);
        // --- scenario 2: the cache cannot provide an accessor ------------------------------------
        // ImmutableList.toImmutableList() rejects nulls, therefore an NPE is raised while collecting.
        final IAccessorCache nullReturningCache = mock(IAccessorCache.class);
        final ValueSetComposeComponent nullResultComponent = mock(ValueSetComposeComponent.class);
        final ConceptSetComponent nullResultInclude = new ConceptSetComponent().setSystem("http://loinc.org");
        when(nullResultComponent.getInclude()).thenReturn(List.of(nullResultInclude));
        doReturn(null).when(nullReturningCache).getAccessor(nullResultInclude, IConceptSetComponentAccessor.class);
        final ValueSetComposeComponentAccessorR4B nullResultAccessor = new ValueSetComposeComponentAccessorR4B(nullReturningCache, nullResultComponent);
        assertThatThrownBy(nullResultAccessor::getInclude).isInstanceOf(NullPointerException.class);
        // --- scenario 3: the accessor has no backing compose component --------------------------
        // Whether the NPE is raised by the constructor or by the first dereference inside
        // getInclude(), no list is ever handed back to the caller.
        assertThat(catchThrowable(() -> new ValueSetComposeComponentAccessorR4B(cache, null).getInclude())).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("getInclude - cache interaction and error propagation")
    void test_GetInclude_CacheInteractionAndErrorPropagation() {
        // --- scenario 1: an exception raised by the cache aborts the stream and propagates ------
        // (A failure while *resolving* the cache cannot be simulated through the public constructor,
        //  which takes the cache instance directly; any such failure is propagated verbatim as well.)
        final IAccessorCache failingCache = mock(IAccessorCache.class);
        final ValueSetComposeComponent failingComponent = mock(ValueSetComposeComponent.class);
        final ConceptSetComponent f1 = new ConceptSetComponent().setSystem("http://loinc.org");
        final ConceptSetComponent f2 = new ConceptSetComponent().setSystem("http://snomed.info/sct");
        final ConceptSetComponent f3 = new ConceptSetComponent().setSystem("http://example.org/third");
        when(failingComponent.getInclude()).thenReturn(List.of(f1, f2, f3));
        when(failingCache.getAccessor(f1, IConceptSetComponentAccessor.class)).thenReturn(mock(IConceptSetComponentAccessor.class));
        when(failingCache.getAccessor(f2, IConceptSetComponentAccessor.class)).thenThrow(new IllegalStateException("cache miss"));
        final ValueSetComposeComponentAccessorR4B failingAccessor = new ValueSetComposeComponentAccessorR4B(failingCache, failingComponent);
        // the exception is propagated unchanged and no partial list escapes the method
        assertThatThrownBy(failingAccessor::getInclude).isInstanceOf(IllegalStateException.class).hasMessage("cache miss");
        // the stream aborted on the failing element -> the third element is never looked up
        verify(failingCache, never()).getAccessor(f3, IConceptSetComponentAccessor.class);
        // --- scenario 2: the cache hands back an incompatible object ----------------------------
        final IAccessorCache wrongTypeCache = mock(IAccessorCache.class);
        final ValueSetComposeComponent wrongTypeComponent = mock(ValueSetComposeComponent.class);
        final ConceptSetComponent wrongTypeInclude = new ConceptSetComponent().setSystem("http://loinc.org");
        when(wrongTypeComponent.getInclude()).thenReturn(List.of(wrongTypeInclude));
        // deliberately bypass the generic type safety of the cache API
        doReturn(new ValueSet()).when(wrongTypeCache).getAccessor(wrongTypeInclude, IConceptSetComponentAccessor.class);
        final ValueSetComposeComponentAccessorR4B wrongTypeAccessor = new ValueSetComposeComponentAccessorR4B(wrongTypeCache, wrongTypeComponent);
        // the implicit checkcast to IConceptSetComponentAccessor fails
        assertThatThrownBy(wrongTypeAccessor::getInclude).isInstanceOf(ClassCastException.class);
        // --- scenario 3: exactly one (lazy) lookup per include element -------------------------
        final IAccessorCache sharedAccessorCache = mock(IAccessorCache.class);
        final ValueSetComposeComponent sharedComponent = mock(ValueSetComposeComponent.class);
        final ConceptSetComponent s1 = new ConceptSetComponent().setSystem("http://loinc.org");
        final ConceptSetComponent s2 = new ConceptSetComponent().setSystem("http://snomed.info/sct");
        final ConceptSetComponent s3 = new ConceptSetComponent().setSystem("http://example.org");
        when(sharedComponent.getInclude()).thenReturn(List.of(s1, s2, s3));
        final IConceptSetComponentAccessor singleton = mock(IConceptSetComponentAccessor.class);
        when(sharedAccessorCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(singleton);
        final ImmutableList<IConceptSetComponentAccessor> sharedResult = new ValueSetComposeComponentAccessorR4B(sharedAccessorCache, sharedComponent).getInclude();
        assertThat(sharedResult).hasSize(3).containsExactly(singleton, singleton, singleton);
        // no de-duplication / identity collapsing is performed
        assertThat(sharedResult.get(0)).isSameAs(sharedResult.get(1));
        verify(sharedAccessorCache, times(3)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
        verify(sharedAccessorCache).getAccessor(s1, IConceptSetComponentAccessor.class);
        verify(sharedAccessorCache).getAccessor(s2, IConceptSetComponentAccessor.class);
        verify(sharedAccessorCache).getAccessor(s3, IConceptSetComponentAccessor.class);
        // --- scenario 4: the result is fully determined by the cache output --------------------
        final IAccessorCache delegatingCache = mock(IAccessorCache.class);
        final ValueSetComposeComponent delegatingComponent = mock(ValueSetComposeComponent.class);
        final ConceptSetComponent source = new ConceptSetComponent().setSystem("http://loinc.org");
        when(delegatingComponent.getInclude()).thenReturn(List.of(source));
        final IConceptSetComponentAccessor cacheProduced = mock(IConceptSetComponentAccessor.class);
        when(delegatingCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(cacheProduced);
        final ImmutableList<IConceptSetComponentAccessor> delegated = new ValueSetComposeComponentAccessorR4B(delegatingCache, delegatingComponent).getInclude();
        assertThat(delegated).containsExactly(cacheProduced);
        // the original element is only used as lookup key - getInclude() never re-wraps the model
        verify(delegatingCache).getAccessor(same(source), eq(IConceptSetComponentAccessor.class));
        verifyNoMoreInteractions(delegatingCache);
    }

    @Test
    @DisplayName("getInclude - returned list is a materialized snapshot")
    void test_GetInclude_SnapshotSemantics() {
        // given: a real FHIR compose component holding one include
        final ValueSetComposeComponent liveComponent = new ValueSet.ValueSetComposeComponent();
        final ConceptSetComponent first = new ConceptSetComponent().setSystem("http://loinc.org");
        liveComponent.addInclude(first);
        final IAccessorCache snapshotCache = mock(IAccessorCache.class);
        final IConceptSetComponentAccessor firstAccessor = mock(IConceptSetComponentAccessor.class);
        when(snapshotCache.getAccessor(first, IConceptSetComponentAccessor.class)).thenReturn(firstAccessor);
        final ValueSetComposeComponentAccessorR4B snapshotAccessor = new ValueSetComposeComponentAccessorR4B(snapshotCache, liveComponent);
        // when: the snapshot is taken ...
        final ImmutableList<IConceptSetComponentAccessor> list1 = snapshotAccessor.getInclude();
        // ... and the live model is mutated afterwards
        final ConceptSetComponent second = new ConceptSetComponent().setSystem("http://snomed.info/sct");
        liveComponent.addInclude(second);
        final IConceptSetComponentAccessor secondAccessor = mock(IConceptSetComponentAccessor.class);
        when(snapshotCache.getAccessor(second, IConceptSetComponentAccessor.class)).thenReturn(secondAccessor);
        // then: the already returned list is a snapshot and unaffected ...
        assertThat(list1).hasSize(1).containsExactly(firstAccessor);
        // ... while a subsequent invocation reflects the current model state
        assertThat(snapshotAccessor.getInclude()).hasSize(2).containsExactly(firstAccessor, secondAccessor);
        // clearing the source collection does not retroactively change the old snapshot ...
        liveComponent.getInclude().clear();
        assertThat(list1).hasSize(1).containsExactly(firstAccessor);
        // ... but is reflected by later invocations
        assertThat(snapshotAccessor.getInclude()).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getInclude - isolated from exclude children")
    void test_GetInclude_IsolatedFromExclude() {
        // --- scenario 1: only exclude children -> empty result, cache never queried -------------
        final ConceptSetComponent e1 = new ConceptSetComponent().setSystem("http://example.org/exclude-1");
        final ConceptSetComponent e2 = new ConceptSetComponent().setSystem("http://example.org/exclude-2");
        final ValueSetComposeComponent onlyExcludes = new ValueSet.ValueSetComposeComponent();
        onlyExcludes.addExclude(e1);
        onlyExcludes.addExclude(e2);
        final IAccessorCache excludeCache = mock(IAccessorCache.class);
        final ImmutableList<IConceptSetComponentAccessor> excludeOnlyResult = new ValueSetComposeComponentAccessorR4B(excludeCache, onlyExcludes).getInclude();
        assertThat(excludeOnlyResult).isNotNull().isEmpty();
        verifyNoInteractions(excludeCache);
        // --- scenario 2: includes and excludes present -> only the includes are mapped ----------
        final ConceptSetComponent c1 = new ConceptSetComponent().setSystem("http://loinc.org");
        final ConceptSetComponent c2 = new ConceptSetComponent().setSystem("http://snomed.info/sct");
        final ValueSetComposeComponent mixed = new ValueSet.ValueSetComposeComponent();
        mixed.addInclude(c1);
        mixed.addExclude(e1);
        mixed.addInclude(c2);
        mixed.addExclude(e2);
        final IAccessorCache mixedCache = mock(IAccessorCache.class);
        final IConceptSetComponentAccessor ca1 = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor ca2 = mock(IConceptSetComponentAccessor.class);
        when(mixedCache.getAccessor(c1, IConceptSetComponentAccessor.class)).thenReturn(ca1);
        when(mixedCache.getAccessor(c2, IConceptSetComponentAccessor.class)).thenReturn(ca2);
        final ImmutableList<IConceptSetComponentAccessor> mixedResult = new ValueSetComposeComponentAccessorR4B(mixedCache, mixed).getInclude();
        assertThat(mixedResult).hasSize(2).containsExactly(ca1, ca2);
        verify(mixedCache, times(2)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
        // the exclude children are never requested from the cache
        verify(mixedCache, never()).getAccessor(e1, IConceptSetComponentAccessor.class);
        verify(mixedCache, never()).getAccessor(e2, IConceptSetComponentAccessor.class);
        verifyNoMoreInteractions(mixedCache);
    }

    @Test
    @DisplayName("getInclude - unusual element content and value fidelity")
    void test_GetInclude_UnusualElementContent() {
        // --- scenario 1: a structurally empty include component is still mapped one-to-one ------
        final ValueSetComposeComponent emptyComponent = new ValueSet.ValueSetComposeComponent();
        emptyComponent.addInclude(new ConceptSetComponent());
        final IAccessorCache emptyCache = mock(IAccessorCache.class);
        final IConceptSetComponentAccessor emptyAccessor = mock(IConceptSetComponentAccessor.class);
        when(emptyCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(emptyAccessor);
        final ImmutableList<IConceptSetComponentAccessor> emptyResult = new ValueSetComposeComponentAccessorR4B(emptyCache, emptyComponent).getInclude();
        assertThat(emptyResult).hasSize(1).containsExactly(emptyAccessor);
        // --- scenario 2: extreme system URI is passed through byte-for-byte --------------------
        final String exoticSystem = "http://example.org/valueset?q=äöü&x=日本語 spaces%20and+plus";
        final ConceptSetComponent exotic = new ConceptSetComponent().setSystem(exoticSystem);
        final ValueSetComposeComponent exoticComponent = new ValueSet.ValueSetComposeComponent();
        exoticComponent.addInclude(exotic);
        final IAccessorCache exoticCache = mock(IAccessorCache.class);
        final IConceptSetComponentAccessor exoticAccessor = mock(IConceptSetComponentAccessor.class);
        when(exoticCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(exoticAccessor);
        final ImmutableList<IConceptSetComponentAccessor> exoticResult = new ValueSetComposeComponentAccessorR4B(exoticCache, exoticComponent).getInclude();
        assertThat(exoticResult).hasSize(1).containsExactly(exoticAccessor);
        assertThat(exotic.getSystem()).isEqualTo(exoticSystem);
        // the very same model instance is used as lookup key -> no trimming/encoding/truncation
        verify(exoticCache).getAccessor(same(exotic), eq(IConceptSetComponentAccessor.class));
        verifyNoMoreInteractions(exoticCache);
        // --- scenario 3: a repeatedly mutated backing list is read at call time ----------------
        final ValueSetComposeComponent mutatedComponent = new ValueSet.ValueSetComposeComponent();
        mutatedComponent.addInclude(new ConceptSetComponent().setSystem("http://loinc.org"));
        final IAccessorCache mutatedCache = mock(IAccessorCache.class);
        when(mutatedCache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(mock(IConceptSetComponentAccessor.class));
        final ValueSetComposeComponentAccessorR4B mutatedAccessor = new ValueSetComposeComponentAccessorR4B(mutatedCache, mutatedComponent);
        // first call reflects the single element ...
        assertThat(mutatedAccessor.getInclude()).hasSize(1);
        // ... and the next call reflects the re-populated list in its current order
        for (int i = 0; i < 199; i++) {
            mutatedComponent.addInclude(new ConceptSetComponent().setSystem("http://example.org/" + i));
        }
        assertThat(mutatedAccessor.getInclude()).hasSize(200);
    }

    @Test
    @DisplayName("getInclude - concurrency and repeated invocation independence")
    void test_GetInclude_ConcurrencyAndRepeatedInvocationIndependence() throws Exception {
        // given: five include components shared by several threads
        final List<ConceptSetComponent> sharedElements = IntStream.rangeClosed(1, 5).mapToObj(i -> new ConceptSetComponent().setSystem("http://example.org/system-" + i)).collect(Collectors.toList());
        when(composeComponent.getInclude()).thenReturn(sharedElements);
        final IConceptSetComponentAccessor sharedAccessor = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(sharedAccessor);
        final int threadCount = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            // when: 8 threads invoke getInclude() concurrently on the very same accessor
            final Callable<ImmutableList<IConceptSetComponentAccessor>> task = accessor::getInclude;
            final List<Future<ImmutableList<IConceptSetComponentAccessor>>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(task));
            }
            // then: every thread receives an equal, complete list without any concurrency exception
            for (final Future<ImmutableList<IConceptSetComponentAccessor>> future : futures) {
                final ImmutableList<IConceptSetComponentAccessor> concurrentResult = future.get(10, TimeUnit.SECONDS);
                assertThat(concurrentResult).isNotNull().hasSize(5).containsOnly(sharedAccessor);
            }
        } finally {
            executor.shutdownNow();
        }
        // consecutive invocations return equal but distinct list instances (no cross-call aliasing)
        final ImmutableList<IConceptSetComponentAccessor> listA = accessor.getInclude();
        final ImmutableList<IConceptSetComponentAccessor> listB = accessor.getInclude();
        assertThat(listA).isNotNull().isNotSameAs(listB).isEqualTo(listB).hasSize(5);
    }

    @Test
    @DisplayName("getInclude - unavailable accessor cache")
    void test_GetInclude_UnavailableAccessorCache() {
        // given: a populated include collection but no cache available at all
        final ValueSetComposeComponent component = mock(ValueSetComposeComponent.class);
        final ConceptSetComponent include = new ConceptSetComponent().setSystem("http://loinc.org");
        when(component.getInclude()).thenReturn(List.of(include));
        // when/then: dereferencing the (null) cache inside the mapping lambda fails with an NPE;
        // no (partial) list is returned to the caller. A failing cache *resolution* (e.g. a detached
        // backbone element without owning resource) behaves the same way: the raised exception is
        // propagated verbatim and short-circuits the whole method.
        assertThat(catchThrowable(() -> new ValueSetComposeComponentAccessorR4B((IAccessorCache) null, component).getInclude())).isInstanceOf(NullPointerException.class);
    }
}
