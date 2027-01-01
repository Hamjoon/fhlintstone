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
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.times;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class CodeSystemAccessorR4_getConcept_Test {

    /**
     * Shared (immutable) fixtures that can be created once for the whole class.
     */
    private static CodeSystem sharedCodeSystem;

    /**
     * Mocks / fixtures that are recreated for every single test.
     */
    @Mock
    private IAccessorCache cache;

    private CodeSystem wrapped;

    private CodeSystemAccessorR4 accessor;

    /**
     * The accessor type token that is handed over to the cache by the focal method.
     */
    private static final Class<IConceptDefinitionComponentAccessor> ACCESSOR_TYPE = IConceptDefinitionComponentAccessor.class;

    @BeforeAll
    static void setupBeforeAll() {
        // A "heavy weight" object that is identical for every test case.
        // NOTE: the fluent setters of the HAPI FHIR model classes return the base type
        // (e.g. Resource), therefore the calls must not be chained here.
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setId("shared");
        codeSystem.setUrl("http://example.com/CodeSystem/shared");
        sharedCodeSystem = codeSystem;
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: the wrapped FHIR resource and the accessor cache (accessor factory)
        wrapped = mock(CodeSystem.class);
        accessor = new CodeSystemAccessorR4(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that no state leaks between the test cases.
        verifyNoMoreInteractionsOnMocks();
        accessor = null;
        wrapped = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCodeSystem = null;
    }

    private void verifyNoMoreInteractionsOnMocks() {
        if (cache != null) {
            verifyNoInteractions(cache);
        }
    }

    /**
     * Creates a concept component carrying a code and a display.
     */
    private static ConceptDefinitionComponent concept(final String code) {
        return new ConceptDefinitionComponent().setCode(code).setDisplay("Display of " + code);
    }

    /**
     * Creates a {@link CodeSystem} holding {@code count} concepts with unique codes.
     */
    private static CodeSystem codeSystemWithConcepts(final int count, final String codePrefix) {
        final CodeSystem codeSystem = new CodeSystem();
        for (int i = 0; i < count; i++) {
            codeSystem.addConcept(concept(codePrefix + i));
        }
        return codeSystem;
    }

    /**
     * Deliberately forces the private {@code codeSystem} field to {@code null} so that the
     * "null delegate" scenario can be reproduced even if a constructor guard existed.
     * Reflection is used on purpose - this mirrors a de-serialized / builder bypassed instance.
     */
    private static void forceNullCodeSystem(final CodeSystemAccessorR4 target) throws ReflectiveOperationException {
        final Field field = CodeSystemAccessorR4.class.getDeclaredField("codeSystem");
        field.setAccessible(true);
        field.set(target, null);
    }

    /**
     * Both "no concept" flavours: never initialised list and explicitly emptied list.
     */
    static Stream<Arguments> emptyConceptCodeSystems() {
        return Stream.of(Arguments.of("concept list never initialised", (Supplier<CodeSystem>) CodeSystem::new), Arguments.of("concept list explicitly emptied", (Supplier<CodeSystem>) () -> {
            final CodeSystem codeSystem = new CodeSystem();
            codeSystem.setConcept(new ArrayList<>());
            return codeSystem;
        }));
    }

    @Test
    @DisplayName("getConcept() returns an empty list if the wrapped CodeSystem has no concepts")
    void test_GetConcept_NoList() {
        // GIVEN
        when(wrapped.getConcept()).thenReturn(List.of());
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getConcept();
        // THEN
        assertAll(() -> assertNotNull(result), () -> assertThat(result).isEmpty());
        verify(cache, never()).getAccessor(org.mockito.ArgumentMatchers.any(), eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    @DisplayName("getConcept() returns an empty list if the wrapped CodeSystem has an empty concept list")
    void test_GetConcept_EmptyList() {
        // GIVEN
        when(wrapped.hasConcept()).thenReturn(false);
        when(wrapped.getConcept()).thenReturn(List.of());
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getConcept();
        // THEN
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    @Test
    @DisplayName("getConcept() wraps every concept of the wrapped CodeSystem")
    void test_GetConcept_ListWithContent() {
        // GIVEN
        final ConceptDefinitionComponent concept1 = mock(ConceptDefinitionComponent.class);
        final ConceptDefinitionComponent concept2 = mock(ConceptDefinitionComponent.class);
        final ConceptDefinitionComponent concept3 = mock(ConceptDefinitionComponent.class);
        final IConceptDefinitionComponentAccessor wrappedConcept1 = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor wrappedConcept2 = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor wrappedConcept3 = mock(IConceptDefinitionComponentAccessor.class);
        when(wrapped.hasConcept()).thenReturn(true);
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        when(cache.getAccessor(concept1, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedConcept2);
        when(cache.getAccessor(concept3, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedConcept3);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getConcept();
        // THEN
        assertAll(() -> assertThat(result).hasSize(3), () -> assertThat(result).containsExactly(wrappedConcept1, wrappedConcept2, wrappedConcept3));
    }

    @Test
    @DisplayName("getConcept() propagates exceptions thrown by the accessor cache")
    void test_GetConcept_CacheThrows() {
        // GIVEN
        final ConceptDefinitionComponent component = concept("BOOM");
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(component);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        when(localCache.getAccessor(same(component), eq(ACCESSOR_TYPE))).thenThrow(new IllegalStateException("Lorem ipsum"));
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, codeSystem);
        // WHEN / THEN
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, localAccessor::getConcept);
        assertThat(thrown).hasMessage("Lorem ipsum");
    }

    @Test
    @DisplayName("getConcept() can be used with a shared (real) CodeSystem instance")
    void test_GetConcept_SharedCodeSystem() {
        // GIVEN
        assertNotNull(sharedCodeSystem);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, sharedCodeSystem);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = localAccessor.getConcept();
        // THEN
        assertAll(() -> assertThat(result).isNotNull().isEmpty(), () -> verifyNoInteractions(localCache));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emptyConceptCodeSystems")
    @DisplayName("getConcept() - empty concept collection handling: empty immutable list, cache never consulted")
    void test_GetConcept_EmptyConceptCollections(final String scenario, final Supplier<CodeSystem> codeSystemFactory) {
        // GIVEN: a local cache mock (the class level mock must stay untouched)
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final CodeSystem codeSystem = codeSystemFactory.get();
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, codeSystem);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = localAccessor.getConcept();
        // THEN: non-null, empty, immutable - and the cache is never asked for an accessor
        assertAll(() -> assertNotNull(result), () -> assertThat(result).isEmpty(), () -> assertThat(result).hasSize(0), () -> assertThat(result).isInstanceOf(ImmutableList.class), () -> verify(localCache, never()).getAccessor(any(), eq(ACCESSOR_TYPE)), () -> verifyNoInteractions(localCache));
    }

    @Test
    @DisplayName("getConcept() - a mocked CodeSystem reporting no concepts yields an empty list")
    void test_GetConcept_MockedCodeSystemWithoutConcepts() {
        // GIVEN
        final IAccessorCache localCache = mock(IAccessorCache.class);
        when(wrapped.getConcept()).thenReturn(List.of());
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, wrapped);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = localAccessor.getConcept();
        // THEN
        assertAll(() -> assertThat(result).isNotNull().isEmpty(), () -> verifyNoInteractions(localCache));
    }

    @Test
    @DisplayName("getConcept() - a single concept component is mapped through the cache")
    void test_GetConcept_SingleConcept_IsMappedThroughTheCache() {
        // GIVEN
        final ConceptDefinitionComponent component = new ConceptDefinitionComponent().setCode("A").setDisplay("Concept A");
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(component);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final IConceptDefinitionComponentAccessor expected = mock(IConceptDefinitionComponentAccessor.class);
        when(localCache.getAccessor(same(component), eq(ACCESSOR_TYPE))).thenReturn(expected);
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, codeSystem);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = localAccessor.getConcept();
        // THEN: exactly one element, identical to the accessor delivered by the cache
        assertAll(() -> assertThat(result).hasSize(1), () -> assertThat(result).containsExactly(expected), () -> assertThat(result.get(0)).isSameAs(expected));
        verify(localCache, times(1)).getAccessor(same(component), eq(ACCESSOR_TYPE));
        verifyNoMoreInteractions(localCache);
    }

    @Test
    @DisplayName("getConcept() - all concepts are mapped and their relative order is preserved")
    void test_GetConcept_MultipleConcepts_PreserveOrder() {
        // GIVEN: three concepts "A", "B", "C" in that exact order
        final ConceptDefinitionComponent a = concept("A");
        final ConceptDefinitionComponent b = concept("B");
        final ConceptDefinitionComponent c = concept("C");
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(a);
        codeSystem.addConcept(b);
        codeSystem.addConcept(c);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final IConceptDefinitionComponentAccessor accA = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor accB = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor accC = mock(IConceptDefinitionComponentAccessor.class);
        when(localCache.getAccessor(same(a), eq(ACCESSOR_TYPE))).thenReturn(accA);
        when(localCache.getAccessor(same(b), eq(ACCESSOR_TYPE))).thenReturn(accB);
        when(localCache.getAccessor(same(c), eq(ACCESSOR_TYPE))).thenReturn(accC);
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, codeSystem);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = localAccessor.getConcept();
        // THEN: size 3, original order, no null entries
        assertAll(() -> assertThat(result).hasSize(3), () -> assertThat(result).containsExactly(accA, accB, accC), () -> assertThat(result.get(0)).isSameAs(accA), () -> assertThat(result.get(1)).isSameAs(accB), () -> assertThat(result.get(2)).isSameAs(accC), () -> assertThat(result).doesNotContainNull());
    }

    @Test
    @DisplayName("getConcept() - structurally equal but distinct concept components are NOT collapsed")
    void test_GetConcept_DuplicateConceptComponents_AreNotFiltered() {
        // GIVEN: two concept components with identical field values but different instances
        final ConceptDefinitionComponent first = new ConceptDefinitionComponent().setCode("DUP").setDisplay("Duplicate");
        final ConceptDefinitionComponent second = new ConceptDefinitionComponent().setCode("DUP").setDisplay("Duplicate");
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(first);
        codeSystem.addConcept(second);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final IConceptDefinitionComponentAccessor accFirst = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor accSecond = mock(IConceptDefinitionComponentAccessor.class);
        when(localCache.getAccessor(same(first), eq(ACCESSOR_TYPE))).thenReturn(accFirst);
        when(localCache.getAccessor(same(second), eq(ACCESSOR_TYPE))).thenReturn(accSecond);
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, codeSystem);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = localAccessor.getConcept();
        // THEN: no de-duplication happens
        assertAll(() -> assertThat(result).hasSize(2), () -> assertThat(result).containsExactly(accFirst, accSecond), () -> assertThat(result.get(0)).isNotSameAs(result.get(1)));
    }

    @Test
    @DisplayName("getConcept() - concepts without optional attributes are mapped as well")
    void test_GetConcept_ConceptsMissingOptionalAttributes_AreStillMapped() {
        // GIVEN: components carrying only minimal data (display/definition/designation absent)
        final ConceptDefinitionComponent empty = new ConceptDefinitionComponent();
        final ConceptDefinitionComponent onlyCode = new ConceptDefinitionComponent().setCode("ONLY-CODE");
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(empty);
        codeSystem.addConcept(onlyCode);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final IConceptDefinitionComponentAccessor accEmpty = mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor accOnlyCode = mock(IConceptDefinitionComponentAccessor.class);
        when(localCache.getAccessor(any(), eq(ACCESSOR_TYPE))).thenReturn(accEmpty, accOnlyCode);
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, codeSystem);
        // WHEN / THEN: no exception, one accessor per source component
        final ImmutableList<IConceptDefinitionComponentAccessor> result = localAccessor.getConcept();
        assertAll(() -> assertThat(result).hasSize(2), () -> assertThat(result).containsExactly(accEmpty, accOnlyCode));
    }

    @Test
    @DisplayName("getConcept() - the returned collection is an unmodifiable Guava ImmutableList")
    void test_GetConcept_ReturnedListIsImmutable() {
        // GIVEN
        final CodeSystem codeSystem = codeSystemWithConcepts(2, "IMM-");
        final IAccessorCache localCache = mock(IAccessorCache.class);
        when(localCache.getAccessor(any(), eq(ACCESSOR_TYPE))).thenAnswer(invocation -> mock(IConceptDefinitionComponentAccessor.class));
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, codeSystem);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = localAccessor.getConcept();
        // THEN: ImmutableList contract - mutation attempts are rejected
        final IConceptDefinitionComponentAccessor dummy = mock(IConceptDefinitionComponentAccessor.class);
        assertAll(() -> assertThat(result).isInstanceOf(ImmutableList.class), () -> assertThatThrownBy(() -> result.add(dummy)).isInstanceOf(UnsupportedOperationException.class), () -> assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class), () -> assertThatThrownBy(() -> result.set(0, dummy)).isInstanceOf(UnsupportedOperationException.class));
    }

    @Test
    @DisplayName("getConcept() - even the empty result is an ImmutableList, never a mutable ArrayList")
    void test_GetConcept_EmptyResultIsStillAnImmutableList() {
        // GIVEN
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, new CodeSystem());
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = localAccessor.getConcept();
        // THEN
        assertAll(() -> assertThat(result).isInstanceOf(ImmutableList.class), () -> assertThat(result).isNotInstanceOf(ArrayList.class), () -> assertThatThrownBy(() -> result.add(mock(IConceptDefinitionComponentAccessor.class))).isInstanceOf(UnsupportedOperationException.class));
    }

    @Test
    @DisplayName("getConcept() - the cache is queried exactly once per component with the correct type token")
    void test_GetConcept_CacheIsQueriedOncePerComponent() {
        // GIVEN
        final ConceptDefinitionComponent a = concept("A");
        final ConceptDefinitionComponent b = concept("B");
        final ConceptDefinitionComponent c = concept("C");
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(a);
        codeSystem.addConcept(b);
        codeSystem.addConcept(c);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        when(localCache.getAccessor(any(), eq(ACCESSOR_TYPE))).thenAnswer(invocation -> mock(IConceptDefinitionComponentAccessor.class));
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, codeSystem);
        // WHEN
        localAccessor.getConcept();
        // THEN: one lookup per component, always with the very same instance and class token
        assertAll(() -> verify(localCache, times(1)).getAccessor(same(a), eq(ACCESSOR_TYPE)), () -> verify(localCache, times(1)).getAccessor(same(b), eq(ACCESSOR_TYPE)), () -> verify(localCache, times(1)).getAccessor(same(c), eq(ACCESSOR_TYPE)), () -> verify(localCache, times(3)).getAccessor(any(), eq(ACCESSOR_TYPE)), () -> verifyNoMoreInteractions(localCache));
    }

    @Test
    @DisplayName("getConcept() - repeated invocations are stable and reuse cached accessor instances")
    void test_GetConcept_RepeatedInvocationIsStableAndCachedAccessorsAreReused() {
        // GIVEN: a memoising cache stand-in (identity based) - mimics a real caching implementation
        final CodeSystem codeSystem = codeSystemWithConcepts(3, "CACHE-");
        final Map<ConceptDefinitionComponent, IConceptDefinitionComponentAccessor> memo = new IdentityHashMap<>();
        final IAccessorCache localCache = mock(IAccessorCache.class);
        when(localCache.getAccessor(any(), eq(ACCESSOR_TYPE))).thenAnswer(invocation -> {
            final ConceptDefinitionComponent key = invocation.getArgument(0);
            return memo.computeIfAbsent(key, ignored -> mock(IConceptDefinitionComponentAccessor.class));
        });
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, codeSystem);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> firstCall = localAccessor.getConcept();
        final ImmutableList<IConceptDefinitionComponentAccessor> secondCall = localAccessor.getConcept();
        // THEN: equal lists and identical (==) accessor instances across both calls
        assertAll(() -> assertThat(firstCall).hasSize(3), () -> assertThat(secondCall).isEqualTo(firstCall), () -> assertThat(secondCall.get(0)).isSameAs(firstCall.get(0)), () -> assertThat(secondCall.get(1)).isSameAs(firstCall.get(1)), () -> assertThat(secondCall.get(2)).isSameAs(firstCall.get(2)), () -> verify(localCache, times(6)).getAccessor(any(), eq(ACCESSOR_TYPE)));
    }

    @Test
    @DisplayName("getConcept() - a cache returning null aborts with a NullPointerException (Guava rejects nulls)")
    void test_GetConcept_CacheReturnsNull() {
        // GIVEN: the cache does not deliver an accessor for the component
        final ConceptDefinitionComponent component = concept("NULL-ACC");
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.addConcept(component);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        when(localCache.getAccessor(same(component), eq(ACCESSOR_TYPE))).thenReturn(null);
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, codeSystem);
        // WHEN / THEN
        // Documented actual behaviour: ImmutableList.toImmutableList() forbids null elements,
        // therefore the pipeline fails fast with an NPE instead of yielding a list with a null entry.
        assertThrows(NullPointerException.class, localAccessor::getConcept);
    }

    @Test
    @DisplayName("getConcept() - 1000 concepts: exactly one cache lookup per concept, order preserved")
    void test_GetConcept_ThousandConcepts_OneCacheLookupEach() {
        // GIVEN: 1000 concept components "C0000" .. "C0999"
        final List<ConceptDefinitionComponent> components = IntStream.rangeClosed(0, 999).mapToObj(i -> new ConceptDefinitionComponent().setCode(String.format("C%04d", i))).collect(Collectors.toList());
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setConcept(components);
        final List<String> expectedCodes = components.stream().map(ConceptDefinitionComponent::getCode).collect(Collectors.toList());
        final AtomicInteger lookupCounter = new AtomicInteger();
        final List<String> lookedUpCodes = new ArrayList<>();
        final IAccessorCache localCache = mock(IAccessorCache.class);
        when(localCache.getAccessor(any(), eq(ACCESSOR_TYPE))).thenAnswer(invocation -> {
            lookedUpCodes.add(((ConceptDefinitionComponent) invocation.getArgument(0)).getCode());
            lookupCounter.incrementAndGet();
            return mock(IConceptDefinitionComponentAccessor.class);
        });
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, codeSystem);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = localAccessor.getConcept();
        // THEN: nothing truncated, nothing batched, exactly 1000 lookups in source order
        assertAll(() -> assertThat(result).isNotNull(), () -> assertThat(result).hasSize(1000), () -> assertThat(result).doesNotContainNull(), () -> assertThat(lookupCounter.get()).isEqualTo(1000), () -> assertThat(lookedUpCodes).containsExactlyElementsOf(expectedCodes), () -> verify(localCache, times(1000)).getAccessor(any(), eq(ACCESSOR_TYPE)));
    }

    @Test
    @DisplayName("getConcept() - 500 concepts without cache deduplication yield 500 distinct accessors")
    void test_GetConcept_FiveHundredConcepts_AllAccessorsDistinct() {
        // GIVEN
        final CodeSystem codeSystem = codeSystemWithConcepts(500, "SCALE-");
        final IAccessorCache localCache = mock(IAccessorCache.class);
        when(localCache.getAccessor(any(), eq(ACCESSOR_TYPE))).thenAnswer(invocation -> mock(IConceptDefinitionComponentAccessor.class));
        final CodeSystemAccessorR4 localAccessor = new CodeSystemAccessorR4(localCache, codeSystem);
        // WHEN
        final ImmutableList<IConceptDefinitionComponentAccessor> result = localAccessor.getConcept();
        // THEN: one distinct accessor instance per component - no reuse / collapsing at scale
        assertAll(() -> assertThat(result).hasSize(500), () -> assertThat(new HashSet<>(result)).hasSize(500), () -> assertThat(result).doesNotHaveDuplicates(), () -> verify(localCache, times(500)).getAccessor(any(), eq(ACCESSOR_TYPE)));
    }

    @Test
    @DisplayName("getConcept() - a null CodeSystem delegate results in a NullPointerException")
    void test_GetConcept_NullCodeSystemConstructorArgument_ThrowsNpe() {
        // GIVEN: no constructor validation is performed, the delegate simply stays null
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final CodeSystemAccessorR4 nullDelegateAccessor = new CodeSystemAccessorR4(localCache, null);
        // WHEN / THEN: the unconditional 'this.codeSystem.getConcept()' dereference fails
        assertAll(() -> assertThrows(NullPointerException.class, nullDelegateAccessor::getConcept), () -> verifyNoInteractions(localCache));
    }

    @Test
    @DisplayName("getConcept() - a nullified delegate field throws the NPE from the focal method frame")
    void test_GetConcept_NullifiedCodeSystemField_ThrowsNpeFromFocalMethod() throws Exception {
        // GIVEN: an instance whose private delegate field has been forced to null (builder/deserialization bypass)
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final CodeSystemAccessorR4 instance = new CodeSystemAccessorR4(localCache, new CodeSystem());
        forceNullCodeSystem(instance);
        // WHEN
        final NullPointerException thrown = assertThrows(NullPointerException.class, instance::getConcept);
        // THEN: concrete exception type and origin - callers cannot rely on an empty-list fallback
        final StackTraceElement origin = thrown.getStackTrace()[0];
        assertAll(() -> assertThat(origin.getClassName()).isEqualTo(CodeSystemAccessorR4.class.getName()), () -> assertThat(origin.getMethodName()).isEqualTo("getConcept"), () -> verifyNoInteractions(localCache));
    }
}
