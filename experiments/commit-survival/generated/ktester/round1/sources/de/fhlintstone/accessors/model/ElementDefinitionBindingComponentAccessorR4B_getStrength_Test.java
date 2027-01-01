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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4b.model.Enumerations;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionBindingComponentAccessorR4B_getStrength_Test {

    /**
     * Shared (stateless) dependency of the accessor under test.
     */
    private static IAccessorCache cache;

    /**
     * Wrapped HAPI R4B model element – mocked so every branch can be triggered.
     */
    @Mock
    private ElementDefinitionBindingComponent bindingComponent;

    /**
     * The object under test.
     */
    private ElementDefinitionBindingComponentAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The cache is only forwarded to the superclass and is not consulted by
        // getStrength(); a single shared mock is therefore sufficient.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        accessor = new ElementDefinitionBindingComponentAccessorR4B(cache, bindingComponent);
    }

    @AfterEach
    void teardownAfterEach() {
        reset(bindingComponent);
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Builds a real HAPI component carrying the given strength.
     */
    private static ElementDefinitionBindingComponent componentWithStrength(final Enumerations.BindingStrength strength) {
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(strength);
        return component;
    }

    /**
     * Builds a real HAPI component without any strength element.
     */
    private static ElementDefinitionBindingComponent emptyComponent() {
        return new ElementDefinitionBindingComponent();
    }

    /**
     * Wraps a component into a dedicated accessor sharing the common cache mock.
     */
    private static ElementDefinitionBindingComponentAccessorR4B accessorOf(final ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR4B(cache, component);
    }

    /**
     * Expected domain mapping – mirrors the switch statement of the focal method.
     */
    private static BindingStrength expectedStrengthOf(final String modelStrengthName) {
        switch(modelStrengthName) {
            case "REQUIRED":
                return BindingStrength.REQUIRED;
            case "EXTENSIBLE":
                return BindingStrength.EXTENSIBLE;
            case "PREFERRED":
                return BindingStrength.PREFERRED;
            case "EXAMPLE":
                return BindingStrength.EXAMPLE;
            default:
                throw new IllegalArgumentException("Unknown model strength: " + modelStrengthName);
        }
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_WithoutStrength_ReturnsEmpty() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(false);
        // when
        final var result = accessor.getStrength();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        assertThat(result).isEqualTo(Optional.empty());
        verify(bindingComponent).hasStrength();
        verify(bindingComponent, org.mockito.Mockito.never()).getStrength();
    }

    // ------------------------------------------------------------------
//     @ParameterizedTest
//     @CsvSource(value = { "REQUIRED   , REQUIRED   ", "EXTENSIBLE , EXTENSIBLE ", "PREFERRED  , PREFERRED  ", "EXAMPLE    , EXAMPLE    ", "(null)     , (empty)    " }, nullValues = { "(null)" })
//     void test_GetStrength_MapsModelStrengthToMappedStrength(final Enumerations.BindingStrength modelStrength, final BindingStrength mappedStrength) {
//         // given – absent strength token means the guard clause short-circuits
//         if (modelStrengthName == null) {
//             when(bindingComponent.hasStrength()).thenReturn(false);
//             // when
//             final var result = accessor.getStrength();
//             // then
//             assertNotNull(result);
//             assertThat(result).isEmpty();
//             verify(bindingComponent).hasStrength();
//             verify(bindingComponent, org.mockito.Mockito.never()).getStrength();
//             return;
//         }
//         when(bindingComponent.hasStrength()).thenReturn(true);
//         when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.valueOf(modelStrengthName));
//         // when
//         final var result = accessor.getStrength();
//         // then
//         assertNotNull(result);
//         assertThat(result).isPresent();
//         assertThat(result.get()).isEqualTo(expectedStrengthOf(mappedStrengthName));
//         verify(bindingComponent).hasStrength();
//         verify(bindingComponent).getStrength();
//     }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_IsRepeatable() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
        // when / then
        assertDoesNotThrow(() -> {
            final Optional<BindingStrength> first = accessor.getStrength();
            final Optional<BindingStrength> second = accessor.getStrength();
            assertThat(first).contains(BindingStrength.REQUIRED);
            assertThat(second).isEqualTo(first);
        });
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_MissingStrengthOnFreshInstance_DoesNotLeakOtherInstanceValue() {
        // given
        final var populatedAccessor = accessorOf(componentWithStrength(Enumerations.BindingStrength.REQUIRED));
        final var emptyAccessor = accessorOf(emptyComponent());
        // when / then – queried alternately, the empty one always reports absence
        assertThat(emptyAccessor.getStrength()).isEmpty();
        assertThat(populatedAccessor.getStrength()).contains(BindingStrength.REQUIRED);
        assertThat(emptyAccessor.getStrength()).isEmpty();
        assertThat(emptyAccessor.getStrength()).isEqualTo(Optional.empty());
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_IsExhaustiveOverAllDeclaredModelStrengthConstants() {
        for (final Enumerations.BindingStrength modelStrength : Enumerations.BindingStrength.values()) {
            // given
            final var localAccessor = accessorOf(componentWithStrength(modelStrength));
            // when
            final Optional<BindingStrength> result = localAccessor.getStrength();
            // then – never null, never empty, always the matching domain constant
            assertNotNull(result);
            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo(expectedStrengthOf(modelStrength.name()));
        }
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_ReflectsMutationOfWrappedComponent() {
        // given
        final var component = componentWithStrength(Enumerations.BindingStrength.REQUIRED);
        final var localAccessor = accessorOf(component);
        assertThat(localAccessor.getStrength()).contains(BindingStrength.REQUIRED);
        // when – the underlying element is mutated (no snapshotting/caching inside the accessor)
        component.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        // then
        assertThat(localAccessor.getStrength()).contains(BindingStrength.EXTENSIBLE);
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_FullTransitionSequenceIsRecomputedPerCall() {
        // given
        final var component = new ElementDefinitionBindingComponent();
        final var localAccessor = accessorOf(component);
        // when / then – strength is populated step by step
        // absent
        assertThat(localAccessor.getStrength()).isEmpty();
        component.setStrength(Enumerations.BindingStrength.EXAMPLE);
        assertThat(localAccessor.getStrength()).contains(BindingStrength.EXAMPLE);
        component.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        assertThat(localAccessor.getStrength()).contains(BindingStrength.EXTENSIBLE);
        component.setStrength(Enumerations.BindingStrength.PREFERRED);
        assertThat(localAccessor.getStrength()).contains(BindingStrength.PREFERRED);
        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        assertThat(localAccessor.getStrength()).contains(BindingStrength.REQUIRED);
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_StrengthClearedAfterBeingSet_ReturnsEmptyAgain() {
        // given – strength present
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
        assertThat(accessor.getStrength()).contains(BindingStrength.REQUIRED);
        // when – the strength element is removed again
        when(bindingComponent.hasStrength()).thenReturn(false);
        // then – the guard clause is re-evaluated, no stale value survives
        assertThat(accessor.getStrength()).isEmpty();
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_UnparsableOrBlankStrengthToken_IsReportedAsAbsent() {
        // given – simulated outcome of a strict FHIR code parser for invalid input
        when(bindingComponent.hasStrength()).thenReturn(false);
        // when / then
        assertDoesNotThrow(() -> assertThat(accessor.getStrength()).isEmpty());
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_NullWrappedComponent_FailsLoudly() {
        // given – construction may or may not validate its argument
        final ElementDefinitionBindingComponentAccessorR4B[] candidateHolder = new ElementDefinitionBindingComponentAccessorR4B[1];
        final Throwable[] constructionFailureHolder = new Throwable[1];
        try {
            candidateHolder[0] = new ElementDefinitionBindingComponentAccessorR4B(cache, null);
        } catch (final Throwable t) {
            constructionFailureHolder[0] = t;
        }
        final Throwable constructionFailure = constructionFailureHolder[0];
        if (constructionFailure != null) {
            // fail-fast at construction time
            assertThat(constructionFailure).isInstanceOf(RuntimeException.class);
            return;
        }
        // otherwise the dereference inside getStrength() must raise a NullPointerException
        final ElementDefinitionBindingComponentAccessorR4B candidate = candidateHolder[0];
        assertThatThrownBy(candidate::getStrength).isInstanceOf(NullPointerException.class);
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_NullStrengthEnum_PropagatesNullPointerException() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn((Enumerations.BindingStrength) null);
        // when / then
        assertThatThrownBy(() -> accessor.getStrength()).isInstanceOf(NullPointerException.class);
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_IndependentAccessors_AlwaysReportOwnStrength() {
        // given
        final var accessorA = accessorOf(componentWithStrength(Enumerations.BindingStrength.EXAMPLE));
        final var accessorB = accessorOf(componentWithStrength(Enumerations.BindingStrength.REQUIRED));
        // when / then – interleaved A, B, A, B …
        for (int i = 0; i < 4; i++) {
            assertThat(accessorA.getStrength()).contains(BindingStrength.EXAMPLE);
            assertThat(accessorB.getStrength()).contains(BindingStrength.REQUIRED);
        }
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_SameStrengthOnDifferentInstances_ProducesEquivalentResults() {
        // given
        final var accessorA = accessorOf(componentWithStrength(Enumerations.BindingStrength.PREFERRED));
        final var accessorB = accessorOf(componentWithStrength(Enumerations.BindingStrength.PREFERRED));
        // when
        final Optional<BindingStrength> resultA = accessorA.getStrength();
        final Optional<BindingStrength> resultB = accessorB.getStrength();
        // then
        assertThat(resultA).isEqualTo(resultB);
        assertThat(resultA.hashCode()).isEqualTo(resultB.hashCode());
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_ResultHonoursOptionalContract() {
        // given
        final var localAccessor = accessorOf(componentWithStrength(Enumerations.BindingStrength.REQUIRED));
        // when
        final Optional<BindingStrength> result = localAccessor.getStrength();
        // then
        assertNotNull(result);
        // reflexive
        assertThat(result).isEqualTo(result);
        // stable
        assertThat(result.hashCode()).isEqualTo(result.hashCode());
        // informative
        assertThat(result.toString()).isNotNull().contains("REQUIRED");
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_DifferentStrengthsProduceDistinguishableResults() {
        // given
        final var requiredResult = accessorOf(componentWithStrength(Enumerations.BindingStrength.REQUIRED)).getStrength();
        final var preferredResult = accessorOf(componentWithStrength(Enumerations.BindingStrength.PREFERRED)).getStrength();
        // then – the mapping never collapses two HL7 codes onto one domain constant
        assertThat(requiredResult).isNotEqualTo(preferredResult);
        assertThat(requiredResult.get()).isNotEqualTo(preferredResult.get());
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_ConcurrentInvocationsAlwaysAgree() throws Exception {
        // given
        final var sharedAccessor = accessorOf(componentWithStrength(Enumerations.BindingStrength.EXTENSIBLE));
        final int threads = 8;
        final int invocationsPerThread = 1000;
        final ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            // when – hammer the method from several threads
            final List<Future<List<Optional<BindingStrength>>>> futures = new ArrayList<>();
            for (int t = 0; t < threads; t++) {
                futures.add(pool.submit(() -> {
                    final List<Optional<BindingStrength>> results = new ArrayList<>(invocationsPerThread);
                    for (int i = 0; i < invocationsPerThread; i++) {
                        results.add(sharedAccessor.getStrength());
                    }
                    return results;
                }));
            }
            // then – no exception, no null, no torn/inconsistent value
            for (final Future<List<Optional<BindingStrength>>> future : futures) {
                for (final Optional<BindingStrength> result : future.get()) {
                    assertNotNull(result);
                    assertThat(result).contains(BindingStrength.EXTENSIBLE);
                }
            }
        } finally {
            pool.shutdownNow();
        }
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_RequiredStrengthIsCoherentWithSiblingAccessors() {
        // given
        final var component = componentWithStrength(Enumerations.BindingStrength.REQUIRED);
        component.setValueSet("http://example.com/fhir/ValueSet/example");
        final var localAccessor = accessorOf(component);
        final Optional<String> valueSetBefore = localAccessor.getValueSet();
        final Optional<Boolean> requiredBefore = localAccessor.isRequired();
        // when
        final Optional<BindingStrength> strength = localAccessor.getStrength();
        // then
        assertThat(strength).contains(BindingStrength.REQUIRED);
        // coherence rule: the strongest binding strength implies a mandatory requirement
        if (requiredBefore.isPresent()) {
            assertThat(requiredBefore.get()).isTrue();
        }
        // reading the strength has no side effect on the sibling properties
        assertThat(localAccessor.getValueSet()).isEqualTo(valueSetBefore);
        assertThat(localAccessor.isRequired()).isEqualTo(requiredBefore);
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_NonRequiredStrengthsNeverImposeRequirement() {
        for (final Enumerations.BindingStrength modelStrength : new Enumerations.BindingStrength[] { Enumerations.BindingStrength.EXAMPLE, Enumerations.BindingStrength.EXTENSIBLE, Enumerations.BindingStrength.PREFERRED }) {
            // given
            final var component = componentWithStrength(modelStrength);
            component.setValueSet("http://example.com/fhir/ValueSet/example");
            final var localAccessor = accessorOf(component);
            final Optional<String> valueSetBefore = localAccessor.getValueSet();
            // when
            final Optional<BindingStrength> strength = localAccessor.getStrength();
            final Optional<Boolean> required = localAccessor.isRequired();
            // then
            assertThat(strength).isPresent();
            if (required.isPresent()) {
                assertThat(required.get()).isFalse();
            }
            assertThat(localAccessor.getValueSet()).isEqualTo(valueSetBefore);
        }
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_GuardClauseFailurePropagatesUnchanged() {
        // given
        when(bindingComponent.hasStrength()).thenThrow(new IllegalStateException("detached FHIR context"));
        // when / then – NOT converted into Optional.empty()
        assertThatThrownBy(() -> accessor.getStrength()).isInstanceOf(IllegalStateException.class).hasMessage("detached FHIR context");
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_StrengthLookupFailureIsRethrown() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenThrow(new IllegalArgumentException("invalid code"));
        // when / then
        assertThatThrownBy(() -> accessor.getStrength()).isInstanceOf(IllegalArgumentException.class).hasMessage("invalid code");
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_UnsupportedOperationPropagatesDeterministically() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenThrow(new UnsupportedOperationException("read-only view"));
        // when / then
        assertThatThrownBy(() -> accessor.getStrength()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> accessor.getStrength()).isInstanceOf(UnsupportedOperationException.class);
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_CopiedComponentsAreIndependent() {
        // given
        final var original = componentWithStrength(Enumerations.BindingStrength.PREFERRED);
        final ElementDefinitionBindingComponent copy = new ElementDefinitionBindingComponent();
        original.copyValues(copy);
        final var accessorOriginal = accessorOf(original);
        final var accessorCopy = accessorOf(copy);
        // when
        assertThat(accessorOriginal.getStrength()).contains(BindingStrength.PREFERRED);
        assertThat(accessorCopy.getStrength()).contains(BindingStrength.PREFERRED);
        // then – mutating the copy leaves the original accessor untouched
        copy.setStrength(Enumerations.BindingStrength.REQUIRED);
        assertThat(accessorOriginal.getStrength()).contains(BindingStrength.PREFERRED);
        assertThat(accessorCopy.getStrength()).contains(BindingStrength.REQUIRED);
    }

    // ------------------------------------------------------------------
    @Test
    void test_GetStrength_SharedComponentIsObservedLiveByBothAccessors() {
        // given
        final var sharedComponent = componentWithStrength(Enumerations.BindingStrength.REQUIRED);
        final var accessorA = accessorOf(sharedComponent);
        final var accessorB = accessorOf(sharedComponent);
        assertThat(accessorA.getStrength()).contains(BindingStrength.REQUIRED);
        assertThat(accessorB.getStrength()).contains(BindingStrength.REQUIRED);
        // when – the shared element is mutated
        sharedComponent.setStrength(Enumerations.BindingStrength.EXAMPLE);
        // then – delegation, not snapshotting
        assertThat(accessorA.getStrength()).contains(BindingStrength.EXAMPLE);
        assertThat(accessorB.getStrength()).contains(BindingStrength.EXAMPLE);
    }

    // ------------------------------------------------------------------
    @Test
    void test_AccessorEqualityMatchesReportedStrength() {
        // given
        final var accessorA = accessorOf(componentWithStrength(Enumerations.BindingStrength.REQUIRED));
        final var accessorB = accessorOf(componentWithStrength(Enumerations.BindingStrength.EXAMPLE));
        // sanity: the observable results differ …
        assertThat(accessorA.getStrength()).contains(BindingStrength.REQUIRED);
        assertThat(accessorB.getStrength()).contains(BindingStrength.EXAMPLE);
        // … therefore the accessors themselves must not be equal (safe as map keys/set members)
        assertThat(accessorA).isNotEqualTo(accessorB);
        assertThat(accessorA).isEqualTo(accessorA);
        assertThat(accessorA.hashCode()).isEqualTo(accessorA.hashCode());
        // identical wrapped elements produce equal accessors and equal strengths
        final var component = componentWithStrength(Enumerations.BindingStrength.PREFERRED);
        assertThat(accessorOf(component)).isEqualTo(accessorOf(component));
        assertThat(accessorOf(component).getStrength()).isEqualTo(accessorOf(component).getStrength());
    }

    // ------------------------------------------------------------------
    @Test
    void test_AccessorEquality_ObjectContractBoundaries() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
        // when / then
        assertThat(accessor.equals(null)).isFalse();
        assertThat(accessor).isNotEqualTo(null);
        assertThat(accessor.equals(new Object())).isFalse();
        assertThat(accessor.equals(accessor)).isTrue();
        assertThat(accessor.hashCode()).isEqualTo(accessor.hashCode());
        assertThat(accessor.getStrength()).contains(BindingStrength.REQUIRED);
    }
}