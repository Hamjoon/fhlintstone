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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.List;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.hl7.fhir.exceptions.FHIRException;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.mockito.InOrder;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class CodeSystemAccessorR4B_getConcept_Test {

    /**
     * The wrapped (FHIR R4B) {@link CodeSystem} resource.
     */
    private CodeSystem wrappedCodeSystem;

    /**
     * The (mocked) accessor cache acting as accessor factory.
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private CodeSystemAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a wrapped CodeSystem resource and a mocked accessor cache
        this.wrappedCodeSystem = mock(CodeSystem.class);
        this.cache = mock(IAccessorCache.class);
        this.accessor = new CodeSystemAccessorR4B(this.cache, this.wrappedCodeSystem);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references and reset the collaborators so that no state
        // leaks into the next test case.
        reset(this.cache);
        reset(this.wrappedCodeSystem);
        this.accessor = null;
        this.cache = null;
        this.wrappedCodeSystem = null;
    }

    /**
     * Builds a real (non mocked) concept component carrying the given code.
     */
    private static ConceptDefinitionComponent concept(final String code) {
        return new ConceptDefinitionComponent().setCode(code);
    }

    /**
     * Stubs the mocked cache so that every concept component is resolved onto a dedicated
     * (mocked) accessor. The resolution is tracked in an {@link IdentityHashMap} so that tests can
     * correlate list positions with the very component instances that were handed to the cache -
     * even when several components carry equal values (HAPI models implement value based equals()).
     */
    private IdentityHashMap<ConceptDefinitionComponent, IConceptDefinitionComponentAccessor> stubCacheWithIdentityMapping(final IAccessorCache target) {
        final IdentityHashMap<ConceptDefinitionComponent, IConceptDefinitionComponentAccessor> mapping = new IdentityHashMap<>();
        when(target.getAccessor(any(), eq(IConceptDefinitionComponentAccessor.class))).thenAnswer(invocation -> {
            final ConceptDefinitionComponent component = invocation.getArgument(0, ConceptDefinitionComponent.class);
            return mapping.computeIfAbsent(component, key -> mock(IConceptDefinitionComponentAccessor.class));
        });
        return mapping;
    }

    /**
     * Builds a lightweight stand-in for a "working" accessor cache. The production cache
     * implementation lives outside of this unit under test, therefore a dynamic proxy is used which
     * resolves {@code getAccessor(element, type)} onto a fresh accessor instance of the requested
     * type - mirroring the contract of the real factory.
     */
    private static IAccessorCache workingCacheStandIn() {
        return (IAccessorCache) Proxy.newProxyInstance(IAccessorCache.class.getClassLoader(), new Class<?>[] { IAccessorCache.class }, (proxy, method, methodArgs) -> {
            switch(method.getName()) {
                case "getAccessor":
                    return mock((Class<?>) methodArgs[1]);
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == methodArgs[0];
                case "toString":
                    return "working-cache-stand-in";
                default:
                    return null;
            }
        });
    }

    /**
     * Forces the private {@code codeSystem} field of the object under test to a given value.
     */
    private static void forceBackingCodeSystem(final CodeSystemAccessorR4B target, final CodeSystem value) throws Exception {
        final Field field = CodeSystemAccessorR4B.class.getDeclaredField("codeSystem");
        field.setAccessible(true);
        field.set(target, value);
    }

//     private void runMutationScenario(final ConceptMutation mutation) {
//         // GIVEN: a real, mutable CodeSystem (initially one or two concepts) and a working cache
//         final var firstConcept = concept("c1");
//         final var secondConcept = concept("c2");
//         final var codeSystem = new CodeSystem();
//         codeSystem.setConcept(new ArrayList<>(mutation == ConceptMutation.REMOVE ? List.of(firstConcept, secondConcept) : List.of(firstConcept)));
//         final var localCache = mock(IAccessorCache.class);
//         final var localAccessor = new CodeSystemAccessorR4B(localCache, codeSystem);
//         final var mapping = stubCacheWithIdentityMapping(localCache);
//         // WHEN: the concepts are requested a first time ...
//         final ImmutableList<IConceptDefinitionComponentAccessor> beforeMutation = localAccessor.getConcept();
//         // ... and the backing resource is mutated afterwards
//         if (mutation == ConceptMutation.APPEND) {
//             codeSystem.getConcept().add(secondConcept);
//         } else if (mutation == ConceptMutation.REMOVE) {
//             codeSystem.getConcept().remove(firstConcept);
//         } else {
//             codeSystem.setConcept(new ArrayList<>());
//         }
//         final ImmutableList<IConceptDefinitionComponentAccessor> afterMutation = localAccessor.getConcept();
//         // THEN: the accessor never memoizes - it always mirrors the current state
//         if (mutation == ConceptMutation.APPEND) {
//             assertThat(beforeMutation).hasSize(1);
//             assertThat(afterMutation).hasSize(2);
//             assertThat(afterMutation.get(1)).isSameAs(mapping.get(secondConcept));
//         } else if (mutation == ConceptMutation.REMOVE) {
//             assertThat(beforeMutation).hasSize(2);
//             assertThat(afterMutation).hasSize(1);
//             assertThat(afterMutation.get(0)).isSameAs(mapping.get(secondConcept));
//         } else {
//             assertThat(beforeMutation).hasSize(1);
//             assertThat(afterMutation).isNotNull().isEmpty();
//         }
//     }

    @Test
    void test_GetConcept_OnRealCodeSystemWithoutConcepts() {
        // GIVEN: a plain (not mocked) CodeSystem without any concept
        final var codeSystem = new CodeSystem();
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = new CodeSystemAccessorR4B(localCache, codeSystem);
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = localAccessor.getConcept();
        // THEN: no concept accessor exists and the cache was never queried
        assertThat(concepts).isEmpty();
        verifyNoInteractions(localCache);
    }

    @Test
    void test_GetConcept_NoList() {
        // GIVEN: a wrapped CodeSystem reporting no concepts at all
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of());
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: the result is empty and no accessor is created
        assertThat(concepts).isEmpty();
        verify(this.cache, never()).getAccessor(org.mockito.ArgumentMatchers.any(), eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    void test_GetConcept_EmptyList() {
        // GIVEN: a wrapped CodeSystem providing an empty concept list
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of());
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: an (empty) immutable list is returned
        assertThat(concepts).isNotNull().isEmpty();
        verify(this.wrappedCodeSystem).getConcept();
    }

    @Test
    void test_GetConcept_SingleElement() {
        // GIVEN: a wrapped CodeSystem with exactly one concept component
        final var concept = mock(ConceptDefinitionComponent.class);
        final var wrappedConcept = mock(IConceptDefinitionComponentAccessor.class);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(concept));
        when(this.cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedConcept);
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: the single wrapped concept is returned
        assertThat(concepts).containsExactly(wrappedConcept);
        verify(this.cache).getAccessor(concept, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    void test_GetConcept_ListWithContent() {
        // GIVEN: a wrapped CodeSystem with several concept components
        final var concept1 = mock(ConceptDefinitionComponent.class);
        final var concept2 = mock(ConceptDefinitionComponent.class);
        final var concept3 = mock(ConceptDefinitionComponent.class);
        final var wrappedConcept1 = mock(IConceptDefinitionComponentAccessor.class);
        final var wrappedConcept2 = mock(IConceptDefinitionComponentAccessor.class);
        final var wrappedConcept3 = mock(IConceptDefinitionComponentAccessor.class);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        when(this.cache.getAccessor(concept1, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedConcept1);
        when(this.cache.getAccessor(concept2, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedConcept2);
        when(this.cache.getAccessor(concept3, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedConcept3);
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: all wrapped concepts are returned in their original order
        assertThat(concepts).containsExactly(wrappedConcept1, wrappedConcept2, wrappedConcept3);
        verify(this.cache).getAccessor(concept1, IConceptDefinitionComponentAccessor.class);
        verify(this.cache).getAccessor(concept2, IConceptDefinitionComponentAccessor.class);
        verify(this.cache).getAccessor(concept3, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    void test_GetConcept_IsIdempotent() {
        // GIVEN: a wrapped CodeSystem with one concept component
        final var concept = mock(ConceptDefinitionComponent.class);
        final var wrappedConcept = mock(IConceptDefinitionComponentAccessor.class);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(concept));
        when(this.cache.getAccessor(eq(concept), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(wrappedConcept);
        // WHEN: the concepts are requested twice
        final ImmutableList<IConceptDefinitionComponentAccessor> first = this.accessor.getConcept();
        final ImmutableList<IConceptDefinitionComponentAccessor> second = this.accessor.getConcept();
        // THEN: both invocations deliver the same content
        assertThat(first).isEqualTo(second).containsExactly(wrappedConcept);
    }

    @Test
    void test_GetConcept_RealCodeSystemWithExplicitlyEmptyConceptList() {
        // GIVEN: a real CodeSystem whose concept list was set explicitly to an empty list
        final var codeSystem = new CodeSystem();
        codeSystem.setConcept(new ArrayList<>());
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = new CodeSystemAccessorR4B(localCache, codeSystem);
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = localAccessor.getConcept();
        // THEN: a non-null, empty immutable list is produced and the cache stays untouched
        assertThat(concepts).isNotNull().hasSize(0);
        verifyNoInteractions(localCache);
    }

    @Test
    void test_GetConcept_SingleConceptIsMappedToItsAccessor() {
        // GIVEN: a real CodeSystem containing exactly one concept ("code1")
        final var component = concept("code1");
        final var wrappedConcept = mock(IConceptDefinitionComponentAccessor.class);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(component));
        when(this.cache.getAccessor(component, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedConcept);
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: exactly one accessor of the requested type is exposed for that very component
        assertThat(concepts).hasSize(1);
        assertThat(concepts.get(0)).isInstanceOf(IConceptDefinitionComponentAccessor.class).isSameAs(wrappedConcept);
        verify(this.cache).getAccessor(component, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    void test_GetConcept_PreservesInsertionOrderOfThreeConcepts() {
        // GIVEN: a real CodeSystem with three concepts inserted in a defined order
        final var first = concept("code1");
        final var second = concept("code2");
        final var third = concept("code3");
        final var mapping = stubCacheWithIdentityMapping(this.cache);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(first, second, third));
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: the mapping is one-to-one and follows the source order
        assertThat(concepts).hasSize(3);
        assertThat(concepts.get(0)).isSameAs(mapping.get(first));
        assertThat(concepts.get(1)).isSameAs(mapping.get(second));
        assertThat(concepts.get(2)).isSameAs(mapping.get(third));
        assertThat(mapping).hasSize(3);
    }

    @Test
    void test_GetConcept_PartiallyFilledConceptIsStillMapped() {
        // GIVEN: a concept where only the code is set (display/definition stay null)
        final var component = new ConceptDefinitionComponent().setCode("onlyCode");
        final var mapping = stubCacheWithIdentityMapping(this.cache);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(component));
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: the component is mapped without raising a NullPointerException
        assertThat(concepts).hasSize(1).isNotNull();
        assertThat(concepts.get(0)).isSameAs(mapping.get(component));
        assertThat(component.getCode()).isEqualTo("onlyCode");
    }

    @Test
    void test_GetConcept_CompletelyEmptyConceptIsStillMapped() {
        // GIVEN: a concept instance without any populated field (code == null)
        final var component = new ConceptDefinitionComponent();
        final var mapping = stubCacheWithIdentityMapping(this.cache);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(component));
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: mapping succeeds and yields exactly one non-null accessor
        assertThat(concepts).hasSize(1);
        assertThat(concepts.get(0)).isNotNull().isSameAs(mapping.get(component));
    }

    @Test
    void test_GetConcept_DuplicateCodeValuesAreNotDeDuplicated() {
        // GIVEN: two distinct concept components sharing the same code value
        final var first = concept("dup");
        final var second = concept("dup");
        final var mapping = stubCacheWithIdentityMapping(this.cache);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(first, second));
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: the mapping is purely positional - both entries survive
        assertThat(concepts).hasSize(2);
        assertThat(concepts.get(0)).isSameAs(mapping.get(first));
        assertThat(concepts.get(1)).isSameAs(mapping.get(second));
        assertThat(mapping).hasSize(2);
    }

    @Test
    void test_GetConcept_ReturnsGuavaImmutableList() {
        // GIVEN: a wrapped CodeSystem with one concept
        final var component = mock(ConceptDefinitionComponent.class);
        final var wrappedConcept = mock(IConceptDefinitionComponentAccessor.class);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(component));
        when(this.cache.getAccessor(component, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedConcept);
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: the result really is a Guava ImmutableList (created via toImmutableList())
        assertThat(concepts).isNotNull().isInstanceOf(ImmutableList.class).containsExactly(wrappedConcept);
    }

    @Test
    void test_GetConcept_ReturnedListCannotBeModified() {
        // GIVEN: a wrapped CodeSystem with one concept
        final var component = mock(ConceptDefinitionComponent.class);
        final var wrappedConcept = mock(IConceptDefinitionComponentAccessor.class);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(component));
        when(this.cache.getAccessor(component, IConceptDefinitionComponentAccessor.class)).thenReturn(wrappedConcept);
        // WHEN: the caller tries to mutate the returned collection
        final List<IConceptDefinitionComponentAccessor> returned = this.accessor.getConcept();
        // THEN: modification is rejected because the list is immutable
        assertThatThrownBy(() -> returned.add(mock(IConceptDefinitionComponentAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
        assertThat(returned).hasSize(1);
    }

    @Test
    void test_GetConcept_ConsultsCacheOncePerComponentInListOrder() {
        // GIVEN: a wrapped CodeSystem with two concept components
        final var first = mock(ConceptDefinitionComponent.class);
        final var second = mock(ConceptDefinitionComponent.class);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(first, second));
        when(this.cache.getAccessor(first, IConceptDefinitionComponentAccessor.class)).thenReturn(mock(IConceptDefinitionComponentAccessor.class));
        when(this.cache.getAccessor(second, IConceptDefinitionComponentAccessor.class)).thenReturn(mock(IConceptDefinitionComponentAccessor.class));
        // WHEN: the concepts are requested
        this.accessor.getConcept();
        // THEN: the cache is consulted exactly once per component, in list order
        final InOrder inOrder = inOrder(this.cache);
        inOrder.verify(this.cache).getAccessor(first, IConceptDefinitionComponentAccessor.class);
        inOrder.verify(this.cache).getAccessor(second, IConceptDefinitionComponentAccessor.class);
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    void test_GetConcept_RepeatedCallsHandOutTheIdenticalCachedAccessors() {
        // GIVEN: a wrapped CodeSystem with one concept component
        final var component = mock(ConceptDefinitionComponent.class);
        final var cachedAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(component));
        when(this.cache.getAccessor(component, IConceptDefinitionComponentAccessor.class)).thenReturn(cachedAccessor);
        // WHEN: the concepts are requested twice
        final ImmutableList<IConceptDefinitionComponentAccessor> first = this.accessor.getConcept();
        final ImmutableList<IConceptDefinitionComponentAccessor> second = this.accessor.getConcept();
        // THEN: both lists are equal and contain the very same cached accessor instances
        assertThat(first).isEqualTo(second);
        assertThat(first.get(0)).isSameAs(second.get(0)).isSameAs(cachedAccessor);
        verify(this.cache, times(2)).getAccessor(component, IConceptDefinitionComponentAccessor.class);
    }

    @Test
    void test_GetConcept_ReturnedElementsAreConceptAccessorsReflectingTheComponent() {
        // GIVEN: a real CodeSystem with one concept carrying code and display
        final var component = new ConceptDefinitionComponent().setCode("c1").setDisplay("Display 1");
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = new CodeSystemAccessorR4B(localCache, component.getOwner() == null ? new CodeSystem() : new CodeSystem());
        // Re-build the fixture properly: the accessor must wrap the CodeSystem, not the component.
        final var codeSystem = new CodeSystem().setConcept(List.of(component));
        final var finalAccessor = new CodeSystemAccessorR4B(localCache, codeSystem);
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = finalAccessor.getConcept();
        // THEN: exactly one concept accessor is returned and it was resolved for that component
        assertThat(concepts).hasSize(1);
        assertThat(concepts.get(0)).isInstanceOf(IConceptDefinitionComponentAccessor.class).isNotNull();
        verify(localCache).getAccessor(component, IConceptDefinitionComponentAccessor.class);
        assertThat(component.getCode()).isEqualTo("c1");
        assertThat(component.getDisplay()).isEqualTo("Display 1");
        // the unused intermediate accessor is irrelevant for the assertion above
        assertThat(localAccessor).isNotNull();
    }

    @TestFactory
    Stream<DynamicTest> test_GetConcept_CacheResolvingNullFailsFast() {
        // The cache is deliberately left un-stubbed: Mockito then returns null for every lookup.
        // ImmutableList.toImmutableList() rejects null elements, therefore the pipeline must fail
        // fast with a NullPointerException instead of emitting a list containing a null hole.
        return Stream.of(1, 2).map(conceptCount -> DynamicTest.dynamicTest("conceptCount=" + conceptCount, () -> {
            // GIVEN: a concept list of the configured size
            final var components = new ArrayList<ConceptDefinitionComponent>();
            for (int index = 1; index <= conceptCount; index++) {
                components.add(concept("c" + index));
            }
            when(this.wrappedCodeSystem.getConcept()).thenReturn(components);
            // WHEN / THEN: the invocation blows up with an NPE
            assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(NullPointerException.class);
            // the stream pipeline short-circuits as soon as the collector rejects an element
            verify(this.cache, atLeastOnce()).getAccessor(any(), eq(IConceptDefinitionComponentAccessor.class));
        }));
    }

    @Test
    void test_GetConcept_PropagatesIllegalArgumentExceptionFromCache() {
        // GIVEN: the cache refuses to resolve the single concept component
        final var component = concept("c1");
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(component));
        when(this.cache.getAccessor(component, IConceptDefinitionComponentAccessor.class)).thenThrow(new IllegalArgumentException("unsupported component"));
        // WHEN / THEN: the exception reaches the caller verbatim (no wrapping, no swallowing)
        assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(IllegalArgumentException.class).hasMessage("unsupported component");
    }

    @Test
    void test_GetConcept_FailureMidStreamAbortsRemainingLookups() {
        // GIVEN: three concepts where only the third lookup fails
        final var first = concept("c1");
        final var second = concept("c2");
        final var third = concept("c3");
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(first, second, third));
        when(this.cache.getAccessor(first, IConceptDefinitionComponentAccessor.class)).thenReturn(mock(IConceptDefinitionComponentAccessor.class));
        when(this.cache.getAccessor(second, IConceptDefinitionComponentAccessor.class)).thenReturn(mock(IConceptDefinitionComponentAccessor.class));
        when(this.cache.getAccessor(third, IConceptDefinitionComponentAccessor.class)).thenThrow(new IllegalStateException("broken"));
        // WHEN / THEN: the IllegalStateException propagates and no result list escapes
        assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(IllegalStateException.class).hasMessage("broken");
        // exactly three lookups were attempted before the failure occurred
        verify(this.cache, times(3)).getAccessor(any(), eq(IConceptDefinitionComponentAccessor.class));
        verifyNoMoreInteractions(this.cache);
    }

    @TestFactory
    Stream<DynamicTest> test_GetConcept_RereadsTheBackingCodeSystemOnEveryInvocation() {
        return Arrays.stream(ConceptMutation.values()).map(mutation -> DynamicTest.dynamicTest("mutation=" + mutation, () -> runMutationScenario(mutation)));
    }

    @Test
    void test_GetConcept_PreviouslyReturnedSnapshotIsDetachedFromLaterMutations() {
        // GIVEN: a real CodeSystem with one concept and a working cache
        final var firstConcept = concept("c1");
        final var codeSystem = new CodeSystem().setConcept(new ArrayList<>(List.of(firstConcept)));
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = new CodeSystemAccessorR4B(localCache, codeSystem);
        stubCacheWithIdentityMapping(localCache);
        // WHEN: the concepts are requested and the source resource is extended afterwards
        final ImmutableList<IConceptDefinitionComponentAccessor> snapshot = localAccessor.getConcept();
        codeSystem.getConcept().add(concept("c2"));
        codeSystem.getConcept().add(concept("c3"));
        // THEN: the snapshot keeps its size while a fresh call sees all three concepts
        assertThat(snapshot).hasSize(1);
        assertThat(localAccessor.getConcept()).hasSize(3);
    }

    @Test
    void test_GetConcept_MapsOnlyTopLevelConceptsAndKeepsTheHierarchy() {
        // GIVEN: a parent concept owning two child concepts
        final var child1 = concept("child1");
        final var child2 = concept("child2");
        final var parent = new ConceptDefinitionComponent().setCode("parent").setConcept(List.of(child1, child2));
        final var codeSystem = new CodeSystem().setConcept(List.of(parent));
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = new CodeSystemAccessorR4B(localCache, codeSystem);
        final var mapping = stubCacheWithIdentityMapping(localCache);
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = localAccessor.getConcept();
        // THEN: only the parent is mapped (no flattening) and children stay reachable via the model
        assertThat(concepts).hasSize(1);
        assertThat(concepts.get(0)).isSameAs(mapping.get(parent));
        assertThat(parent.getConcept()).extracting(ConceptDefinitionComponent::getCode).containsExactly("child1", "child2");
        verify(localCache).getAccessor(parent, IConceptDefinitionComponentAccessor.class);
        verifyNoMoreInteractions(localCache);
    }

    @Test
    void test_GetConcept_DeeplyNestedHierarchyIsNotTraversedRecursively() {
        // GIVEN: a three level hierarchy root -> mid -> leaf
        final var leaf = concept("leaf");
        final var mid = new ConceptDefinitionComponent().setCode("mid").setConcept(List.of(leaf));
        final var root = new ConceptDefinitionComponent().setCode("root").setConcept(List.of(mid));
        final var codeSystem = new CodeSystem().setConcept(List.of(root));
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = new CodeSystemAccessorR4B(localCache, codeSystem);
        final var mapping = stubCacheWithIdentityMapping(localCache);
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = localAccessor.getConcept();
        // THEN: only the root is mapped once - no recursion, no duplicated mappings
        assertThat(concepts).hasSize(1);
        assertThat(concepts.get(0)).isSameAs(mapping.get(root));
        verify(localCache, times(1)).getAccessor(any(), eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    void test_GetConcept_EmptyStringCodeIsPreserved() {
        // GIVEN: a concept whose code is the empty string (present, but blank)
        final var component = concept("");
        final var mapping = stubCacheWithIdentityMapping(this.cache);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(component));
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: the component is mapped and its blank code survives untouched
        assertThat(concepts).hasSize(1);
        assertThat(concepts.get(0)).isSameAs(mapping.get(component));
        assertThat(component.getCode()).isEqualTo("");
    }

    @Test
    void test_GetConcept_UnicodeAndControlCharactersAreNotSanitised() {
        // GIVEN: a concept carrying a code with unicode characters, spaces and control characters
        final var code = "urn:oid:1.2.3#special chars \u00fc\u00f6\u00e4\n\t";
        final var component = concept(code);
        final var mapping = stubCacheWithIdentityMapping(this.cache);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(component));
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: no trimming, encoding or sanitisation happened anywhere in the pipeline
        assertThat(concepts).hasSize(1);
        assertThat(concepts.get(0)).isSameAs(mapping.get(component));
        assertThat(component.getCode()).isEqualTo(code);
    }

    @Test
    void test_GetConcept_LargeCollectionScalesAndKeepsOrder() {
        // GIVEN: a wrapped CodeSystem holding 1000 distinct concepts (code0 .. code999)
        final var components = new ArrayList<ConceptDefinitionComponent>();
        final var expectedCodes = new ArrayList<String>();
        for (int index = 0; index < 1000; index++) {
            components.add(concept("code" + index));
            expectedCodes.add("code" + index);
        }
        final var sharedAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(components);
        when(this.cache.getAccessor(any(), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(sharedAccessor);
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: every concept is represented and the order is preserved
        assertThat(concepts).hasSize(1000);
        final ArgumentCaptor<ConceptDefinitionComponent> captor = ArgumentCaptor.forClass(ConceptDefinitionComponent.class);
        verify(this.cache, times(1000)).getAccessor(captor.capture(), eq(IConceptDefinitionComponentAccessor.class));
        assertThat(captor.getAllValues()).extracting(ConceptDefinitionComponent::getCode).containsExactlyElementsOf(expectedCodes);
    }

    @Test
    void test_GetConcept_SameComponentInstanceTwiceKeepsBothEntries() {
        // GIVEN: the very same component instance added twice to the concept list
        final var duplicate = concept("dup");
        final var cachedAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(Arrays.asList(duplicate, duplicate));
        when(this.cache.getAccessor(same(duplicate), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(cachedAccessor);
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = this.accessor.getConcept();
        // THEN: both positions are kept and hold the identical cached accessor reference
        assertThat(concepts).hasSize(2);
        assertThat(concepts.get(0)).isSameAs(concepts.get(1)).isSameAs(cachedAccessor);
        verify(this.cache, times(2)).getAccessor(same(duplicate), eq(IConceptDefinitionComponentAccessor.class));
    }

    @Test
    void test_GetConcept_IsStableUnderConcurrentInvocation() throws InterruptedException {
        // GIVEN: a shared accessor/cache pair behind two concepts
        final var first = concept("c1");
        final var second = concept("c2");
        final var firstAccessor = mock(IConceptDefinitionComponentAccessor.class);
        final var secondAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(this.wrappedCodeSystem.getConcept()).thenReturn(List.of(first, second));
        when(this.cache.getAccessor(first, IConceptDefinitionComponentAccessor.class)).thenReturn(firstAccessor);
        when(this.cache.getAccessor(second, IConceptDefinitionComponentAccessor.class)).thenReturn(secondAccessor);
        final int threadCount = 4;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final CountDownLatch finished = new CountDownLatch(threadCount);
        final List<ImmutableList<IConceptDefinitionComponentAccessor>> results = Collections.synchronizedList(new ArrayList<>());
        final List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());
        try {
            // WHEN: four threads invoke getConcept() simultaneously
            for (int index = 0; index < threadCount; index++) {
                executor.execute(() -> {
                    try {
                        startSignal.await();
                        results.add(this.accessor.getConcept());
                    } catch (Throwable throwable) {
                        failures.add(throwable);
                    } finally {
                        finished.countDown();
                    }
                });
            }
            startSignal.countDown();
            assertThat(finished.await(10, TimeUnit.SECONDS)).isTrue();
        } finally {
            executor.shutdownNow();
        }
        // THEN: no thread failed and every result is deterministic and equally ordered
        assertThat(failures).isEmpty();
        assertThat(results).hasSize(threadCount);
        assertThat(results).allSatisfy(concepts -> assertThat(concepts).containsExactly(firstAccessor, secondAccessor));
    }

    @Test
    void test_GetConcept_ResolvesAccessorsThroughAWorkingCache() {
        // GIVEN: a real CodeSystem with two differently populated concepts and a working cache
        final var first = new ConceptDefinitionComponent().setCode("c1").setDisplay("Display 1");
        final var second = new ConceptDefinitionComponent().setCode("c2").setDefinition("Def 2");
        final var codeSystem = new CodeSystem().setConcept(List.of(first, second));
        final var localAccessor = new CodeSystemAccessorR4B(workingCacheStandIn(), codeSystem);
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = localAccessor.getConcept();
        // THEN: both concepts are resolved onto concept accessors without any error
        assertThat(concepts).hasSize(2);
        assertThat(concepts.get(0)).isNotNull().isInstanceOf(IConceptDefinitionComponentAccessor.class);
        assertThat(concepts.get(1)).isNotNull().isInstanceOf(IConceptDefinitionComponentAccessor.class);
        assertThat(concepts.get(0)).isNotSameAs(concepts.get(1));
    }

    @Test
    void test_GetConcept_ResourceWithoutAnyConceptElementYieldsEmptyList() {
        // GIVEN: a CodeSystem that only carries a url (the concept field is never populated,
        //        exactly like a resource parsed from a minimal FHIR JSON payload)
        final var codeSystem = new CodeSystem().setUrl("http://example.org/fhir/CodeSystem/minimal");
        final var localCache = mock(IAccessorCache.class);
        final var localAccessor = new CodeSystemAccessorR4B(localCache, codeSystem);
        // WHEN: the concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> concepts = localAccessor.getConcept();
        // THEN: a non-null empty list is returned and no NPE occurs
        assertThat(concepts).isNotNull().isEmpty();
        verifyNoInteractions(localCache);
    }

    @Test
    void test_GetConcept_ThrowsWhenBackingCodeSystemIsMissing() throws Exception {
        // GIVEN: an accessor whose private backing resource was forced to null (mis-construction)
        forceBackingCodeSystem(this.accessor, null);
        // WHEN / THEN: the failure surfaces immediately as a NullPointerException - the method
        // neither returns null nor pretends that "no concepts" exist
        assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetConcept_ThrowsWhenBackingModelReportsNullConceptList() {
        // GIVEN: a backing model whose concept getter returns null (hand-built/stubbed resource)
        when(this.wrappedCodeSystem.getConcept()).thenReturn(null);
        // WHEN / THEN: dereferencing the source list fails fast with an NPE ...
        assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(NullPointerException.class);
        // ... and the broken resource is NOT masked as "no concepts"
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetConcept_PropagatesExceptionRaisedByTheFhirModelGetter() {
        // GIVEN: the FHIR model getter raises before any mapping can happen
        doAnswer(invocation -> {
            throw new FHIRException("invalid concept structure");
        }).when(this.wrappedCodeSystem).getConcept();
        // WHEN / THEN: the FHIRException propagates unchanged ...
        assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(FHIRException.class).hasMessage("invalid concept structure");
        // ... and the cache is never touched because the stream is never created
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetConcept_NullEntryInsideConceptListNeverEndsUpInTheResult() {
        // GIVEN: a malformed concept list holding a null entry between two valid components
        final var first = concept("c1");
        final var third = concept("c3");
        when(this.wrappedCodeSystem.getConcept()).thenReturn(Arrays.asList(first, null, third));
        // the cache is intentionally left un-stubbed: whatever it returns, a null component can
        // never become a legitimate element of the resulting immutable list
        // WHEN / THEN: the pipeline rejects the null element instead of producing a null hole
        assertThatThrownBy(() -> this.accessor.getConcept()).isInstanceOf(NullPointerException.class);
    }
}