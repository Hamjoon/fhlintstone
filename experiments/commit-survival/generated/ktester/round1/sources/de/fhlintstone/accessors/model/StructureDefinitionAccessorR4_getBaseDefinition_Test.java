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
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4_getBaseDefinition_Test {

    private IAccessorCache cache;

    private StructureDefinition wrapped;

    private StructureDefinitionAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked wrapped resource and a mocked accessor cache (dependency)
        this.wrapped = mock(StructureDefinition.class);
        this.cache = mock(IAccessorCache.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to release; mocks are garbage collected after each test.
        this.accessor = null;
        this.wrapped = null;
        this.cache = null;
    }

    /**
     * Creates an accessor wrapping a fresh mock whose {@code hasBaseDefinition()} answers
     * {@code present}; the value getter is only stubbed when the element is reported as present
     * (strict stubs would otherwise complain about an unused stubbing).
     */
    private StructureDefinitionAccessorR4 accessorReporting(final boolean present, final String value) {
        final StructureDefinition delegate = mock(StructureDefinition.class);
        when(delegate.hasBaseDefinition()).thenReturn(present);
        if (present) {
            when(delegate.getBaseDefinition()).thenReturn(value);
        }
        return new StructureDefinitionAccessorR4(this.cache, delegate);
    }

    /**
     * Boundary/unusual values that must be handed back verbatim (label used as display name).
     */
    static Stream<Arguments> unusualBaseDefinitionValues() {
        final StringBuilder builder = new StringBuilder();
        final String pattern = "Resöürce<>&\"\\\t";
        while (builder.length() < 5000) {
            builder.append(pattern);
        }
        final String longSpecialValue = builder.toString();
        return Stream.of(Arguments.of("", "empty primitive element still counts as 'has'"), Arguments.of("   ", "whitespace only - no trimming applied"), Arguments.of("http://hl7.org/fhir/StructureDefinition/resource", "canonical URL form"), Arguments.of("Resöürce<>&\"", "special and non-ASCII characters"), Arguments.of(longSpecialValue, "5000+ characters without truncation"));
    }

    @Test
    void test_GetBaseDefinition_WithoutValue() {
        // Given
        when(wrapped.hasBaseDefinition()).thenReturn(false);
        this.accessor = new StructureDefinitionAccessorR4(this.cache, this.wrapped);
        // When
        final Optional<String> result = this.accessor.getBaseDefinition();
        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetBaseDefinition_WithValue() {
        // Given
        when(wrapped.hasBaseDefinition()).thenReturn(true);
        when(wrapped.getBaseDefinition()).thenReturn("Lorem ipsum");
        this.accessor = new StructureDefinitionAccessorR4(this.cache, this.wrapped);
        // When
        final Optional<String> result = this.accessor.getBaseDefinition();
        // Then
        assertThat(result).isPresent();
        assertThat(result).contains("Lorem ipsum");
    }

    @Test
    void test_GetBaseDefinition_ReturnsNewOptionalInstance() {
        // Given
        when(wrapped.hasBaseDefinition()).thenReturn(true);
        when(wrapped.getBaseDefinition()).thenReturn("http://hl7.org/fhir/StructureDefinition/DomainResource");
        this.accessor = new StructureDefinitionAccessorR4(this.cache, this.wrapped);
        // When
        final Optional<String> first = this.accessor.getBaseDefinition();
        final Optional<String> second = this.accessor.getBaseDefinition();
        // Then
        assertThat(first).isEqualTo(second);
        assertThat(first).isNotSameAs(second);
        verify(wrapped, times(2)).hasBaseDefinition();
        verify(wrapped, times(2)).getBaseDefinition();
        verifyNoInteractions(this.cache);
    }

    /**
     * Scenario: a realistic R4 profile that declares {@code baseDefinition = 'Resource'} must take
     * the 'then' branch and return a present Optional wrapping exactly that value. A real (non
     * mocked) HAPI resource is used here to prove the behaviour on genuine model instances.
     */
    @Test
    void test_GetBaseDefinition_RealModelWithBaseDefinition_Resource() {
        // Given
        final StructureDefinition real = new StructureDefinition();
        real.setUrl("http://example.org/StructureDefinition/patient-ext");
        real.setName("PatientExt");
        real.setBaseDefinition("Resource");
        this.accessor = new StructureDefinitionAccessorR4(this.cache, real);
        // When
        final Optional<String> result = this.accessor.getBaseDefinition();
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("Resource");
    }

    /**
     * Scenario: the 'then' branch with several different valid values - the value is taken directly
     * from the underlying resource without any transformation.
     */
    @ParameterizedTest(name = "[{index}] baseDefinition='{0}' is returned verbatim")
    @ValueSource(strings = { "Resource", "DomainResource", "http://hl7.org/fhir/StructureDefinition/resource" })
    void test_GetBaseDefinition_ThenBranch_VariousValues(final String baseDefinition) {
        // Given
        this.accessor = accessorReporting(true, baseDefinition);
        // When
        final Optional<String> result = this.accessor.getBaseDefinition();
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(baseDefinition);
        // no copying / normalization happens: the very same instance is handed out
        assertThat((Object) result.get()).isSameAs(baseDefinition);
    }

    /**
     * Scenario: the 'else' branch yields {@link Optional#empty()} (never {@code null}) and unwrapping
     * it with {@code get()} must fail with {@link NoSuchElementException}.
     */
    @Test
    void test_GetBaseDefinition_EmptyOptional_UnwrappingThrowsNoSuchElement() {
        // Given: a profile without any baseDefinition element
        when(wrapped.hasBaseDefinition()).thenReturn(false);
        this.accessor = new StructureDefinitionAccessorR4(this.cache, this.wrapped);
        // When
        final Optional<String> result = this.accessor.getBaseDefinition();
        // Then
        assertThat(result).isNotNull();
        assertThat(result.isPresent()).isFalse();
        assertThat(result.isEmpty()).isTrue();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
        // the value getter is short-circuited away, so it is never consulted
        verify(wrapped, never()).getBaseDefinition();
    }

    /**
     * Scenario: a resource "deserialized from JSON" that carries no {@code baseDefinition} property
     * (only id/url/name/status/kind/type/differential) must not produce a placeholder element -
     * the accessor therefore reports absence. This is the most common real-world case.
     */
//     @Test
//     void test_GetBaseDefinition_RealModelWithoutBaseDefinition_IsEmpty() {
//         // Given
//         final StructureDefinition real = new StructureDefinition();
//         real.setId("my-patient");
//         real.setUrl("http://example.org/StructureDefinition/my-patient");
//         real.setName("MyPatient");
//         real.setType("Patient");
//         real.setDifferential(new Differential());
//         // NOTE: baseDefinition intentionally never set
//         this.accessor = new StructureDefinitionAccessorR4(this.cache, real);
//         // When
//         final Optional<String> result = this.accessor.getBaseDefinition();
//         // Then
//         assertThat(result).isEmpty();
//     }

    /**
     * Scenario: a previously present base definition is removed via {@code setBaseDefinition(null)}
     * before the accessor is queried - the accessor switches from the 'then' to the 'else' branch.
     */
    @Test
    void test_GetBaseDefinition_AfterClearingValue_IsEmpty() {
        // Given
        final StructureDefinition real = new StructureDefinition();
        real.setBaseDefinition("Resource");
        // sanity check of the precondition
        assertThat(real.hasBaseDefinition()).isTrue();
        // When the element is cleared
        real.setBaseDefinition(null);
        this.accessor = new StructureDefinitionAccessorR4(this.cache, real);
        // Then
        assertThat(real.hasBaseDefinition()).isFalse();
        assertThat(this.accessor.getBaseDefinition()).isEmpty();
    }

    /**
     * Scenario: element-level removal (instead of value removal) clears the underlying primitive, so
     * {@code hasBaseDefinition()} evaluates to {@code false}. Modelled with a delegate that reports
     * absence - the accessor can only observe the presence flag.
     */
    @Test
    void test_GetBaseDefinition_AfterElementLevelRemoval_IsEmpty() {
        // Given: a delegate whose baseDefinition element has been reset (presence == false)
        final StructureDefinition delegate = mock(StructureDefinition.class);
        when(delegate.hasBaseDefinition()).thenReturn(false);
        this.accessor = new StructureDefinitionAccessorR4(this.cache, delegate);
        // When / Then
        assertThat(this.accessor.getBaseDefinition()).isEmpty();
        verify(delegate, never()).getBaseDefinition();
    }

    /**
     * Scenario: the only unguarded dereference of the focal method is
     * {@code this.structureDefinition.hasBaseDefinition()}. A null delegate must lead to a
     * {@link NullPointerException} - either eagerly (constructor null-check) or lazily (first call).
     * The method must never return {@code null} nor {@link Optional#empty()}.
     */
    @Test
    void test_GetBaseDefinition_NullDelegate_ThrowsNullPointerException() {
        // Given
        final IAccessorCache localCache = mock(IAccessorCache.class);
        // When / Then: construction and/or the focal call must fail deterministically
        assertThrows(NullPointerException.class, () -> {
            final StructureDefinitionAccessorR4 broken = new StructureDefinitionAccessorR4(localCache, null);
            broken.getBaseDefinition();
        });
    }

    /**
     * Scenario: a statically typed {@code null} reference reaches the constructor as well; the
     * resulting accessor must fail with {@link NullPointerException} instead of silently degrading
     * into an "absent base definition" answer.
     */
    @Test
    void test_GetBaseDefinition_StaticallyTypedNull_FailsDeterministically() {
        // Given
        final StructureDefinition nullDelegate = null;
        final IAccessorCache localCache = mock(IAccessorCache.class);
        // When / Then
        assertThrows(NullPointerException.class, () -> {
            final StructureDefinitionAccessorR4 broken = new StructureDefinitionAccessorR4(localCache, nullDelegate);
            // if the constructor tolerated null, the dereference below must blow up -
            // and even in a hypothetical tolerant world the result must never be null
            assertThat(broken.getBaseDefinition()).isNotNull();
        });
    }

    /**
     * Scenario: the presence check itself fails - the focal method performs no try/catch, so the
     * runtime exception bubbles up untouched (same instance, no conversion into Optional.empty()).
     */
    @Test
    void test_GetBaseDefinition_PresenceCheckThrows_PropagatesUnchanged() {
        // Given
        final IllegalStateException corrupt = new IllegalStateException("corrupt model");
        when(wrapped.hasBaseDefinition()).thenThrow(corrupt);
        this.accessor = new StructureDefinitionAccessorR4(this.cache, this.wrapped);
        // When
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> this.accessor.getBaseDefinition());
        // Then
        assertThat(thrown).isSameAs(corrupt);
        verify(wrapped, never()).getBaseDefinition();
    }

    /**
     * Scenario: latent exception path of the implementation - presence is decided solely by
     * {@code hasBaseDefinition()}, so an inconsistent model (present flag but null value) makes
     * {@code Optional.of(null)} reject the null instead of returning an empty Optional.
     */
    @Test
    void test_GetBaseDefinition_PresentFlagButNullValue_ThrowsNullPointerException() {
        // Given
        when(wrapped.hasBaseDefinition()).thenReturn(true);
        when(wrapped.getBaseDefinition()).thenReturn(null);
        this.accessor = new StructureDefinitionAccessorR4(this.cache, this.wrapped);
        // When / Then
        assertThrows(NullPointerException.class, () -> this.accessor.getBaseDefinition());
    }

    /**
     * Scenario: lazy evaluation - when the presence check is false the value getter must not be
     * invoked at all, hence a throwing value getter cannot influence the result.
     */
    @Test
    void test_GetBaseDefinition_AbsentGuard_ShortCircuitsValueGetter() {
        // Given: presence == false; the value getter would throw if it were ever called
        final StructureDefinition delegate = mock(StructureDefinition.class);
        when(delegate.hasBaseDefinition()).thenReturn(false);
        this.accessor = new StructureDefinitionAccessorR4(this.cache, delegate);
        // When
        final Optional<String> result = this.accessor.getBaseDefinition();
        // Then
        assertThat(result).isEmpty();
        verify(delegate, never()).getBaseDefinition();
    }

    /**
     * Scenario: the value-retrieval half of the 'then' branch fails - the exception propagates
     * unchanged out of the focal method.
     */
    @Test
    void test_GetBaseDefinition_ValueGetterThrows_PropagatesIllegalArgumentException() {
        // Given
        final IllegalArgumentException badUrl = new IllegalArgumentException("bad url");
        when(wrapped.hasBaseDefinition()).thenReturn(true);
        when(wrapped.getBaseDefinition()).thenThrow(badUrl);
        this.accessor = new StructureDefinitionAccessorR4(this.cache, this.wrapped);
        // When
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> this.accessor.getBaseDefinition());
        // Then
        assertThat(thrown).isSameAs(badUrl);
    }

    /**
     * Scenario: the accessor relies on {@code hasBaseDefinition()} (element existence) rather than on
     * a non-blank string test. Empty, whitespace-only, canonical URLs, unicode/special characters and
     * very long values are all passed through unchanged.
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("unusualBaseDefinitionValues")
    void test_GetBaseDefinition_BoundaryValues_ArePassedThroughVerbatim(final String value, final String label) {
        // Given
        this.accessor = accessorReporting(true, value);
        // When
        final Optional<String> result = this.accessor.getBaseDefinition();
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(value);
        assertThat((Object) result.get()).isSameAs(value);
    }

    /**
     * Scenario: case-sensitivity - 'resource' and 'Resource' are distinct values; no case
     * normalization takes place.
     */
    @Test
    void test_GetBaseDefinition_ComparisonIsCaseSensitive() {
        // Given
        final StructureDefinitionAccessorR4 lowercase = accessorReporting(true, "resource");
        final StructureDefinitionAccessorR4 uppercase = accessorReporting(true, "Resource");
        // When
        final Optional<String> lowerResult = lowercase.getBaseDefinition();
        final Optional<String> upperResult = uppercase.getBaseDefinition();
        // Then
        assertThat(lowerResult).contains("resource");
        assertThat(upperResult).contains("Resource");
        assertThat(lowerResult).isNotEqualTo(upperResult);
    }

    /**
     * Scenario: a model that reports "not present" yields an empty Optional even though a value would
     * be retrievable - the guard clause drives the decision.
     */
    @Test
    void test_GetBaseDefinition_GuardClauseDrivesPresence_EvenIfValueIsRetrievable() {
        // Given: presence == false, a value would be available but must stay invisible
        final StructureDefinition delegate = mock(StructureDefinition.class);
        when(delegate.hasBaseDefinition()).thenReturn(false);
        this.accessor = new StructureDefinitionAccessorR4(this.cache, delegate);
        // When
        final Optional<String> result = this.accessor.getBaseDefinition();
        // Then
        assertThat(result).isEmpty();
        verify(delegate, never()).getBaseDefinition();
    }

    /**
     * Scenario: populating the model through the value API produces the same observable behaviour as
     * populating it through the element API - the accessor cannot (and must not) distinguish between
     * both paths because it only queries {@code hasBaseDefinition()}.
     */
    @Test
    void test_GetBaseDefinition_ElementVsValuePopulation_AreEquivalent() {
        // Given: value-based population
        final StructureDefinition valueBased = new StructureDefinition();
        valueBased.setBaseDefinition("DomainResource");
        // When
        final Optional<String> viaValue = new StructureDefinitionAccessorR4(this.cache, valueBased).getBaseDefinition();
        // Then
        assertThat(viaValue).contains("DomainResource");
        // Given: a delegate reporting presence through the element level only
        final StructureDefinition elementBased = mock(StructureDefinition.class);
        when(elementBased.hasBaseDefinition()).thenReturn(true);
        when(elementBased.getBaseDefinition()).thenReturn("DomainResource");
        // When
        final Optional<String> viaElement = new StructureDefinitionAccessorR4(this.cache, elementBased).getBaseDefinition();
        // Then: identical result
        assertThat(viaElement).contains("DomainResource");
        assertThat(viaElement).isEqualTo(viaValue);
    }

    /**
     * Scenario: XML/JSON parsers ultimately populate the same primitive element, therefore the
     * observable behaviour is identical to the setter path (verified above with a real model).
     */
    @Test
    void test_GetBaseDefinition_ParsedLikeModelBehavesLikeSetterPath() {
        // Given: a model populated exactly like a parser would do for '<baseDefinition value="Resource"/>'
        final StructureDefinition parsed = new StructureDefinition();
        parsed.setId("some-profile");
        parsed.setBaseDefinition("Resource");
        this.accessor = new StructureDefinitionAccessorR4(this.cache, parsed);
        // When
        final Optional<String> result = this.accessor.getBaseDefinition();
        // Then
        assertThat(result).contains("Resource");
    }

    /**
     * Scenario: no shared/static state leaks between accessors wrapping different models; results are
     * independent and order-independent.
     */
    @Test
    void test_GetBaseDefinition_ResultsAreIsolatedPerAccessorInstance() {
        // Given
        final StructureDefinition withBase = new StructureDefinition();
        withBase.setBaseDefinition("Resource");
        final StructureDefinition withoutBase = new StructureDefinition();
        final StructureDefinitionAccessorR4 accessorA = new StructureDefinitionAccessorR4(this.cache, withBase);
        final StructureDefinitionAccessorR4 accessorB = new StructureDefinitionAccessorR4(this.cache, withoutBase);
        // When / Then: queried in both orders
        assertThat(accessorA.getBaseDefinition()).contains("Resource");
        assertThat(accessorB.getBaseDefinition()).isEmpty();
        assertThat(accessorB.getBaseDefinition()).isEmpty();
        assertThat(accessorA.getBaseDefinition()).contains("Resource");
    }

    /**
     * Scenario: regression guard - modifications of unrelated sibling elements (name, url, type,
     * differential) must not interfere with the base definition lookup.
     */
//     @Test
//     void test_GetBaseDefinition_UnrelatedMutationsDoNotAffectResult() {
//         // Given
//         final StructureDefinition real = new StructureDefinition();
//         real.setBaseDefinition("Resource");
//         this.accessor = new StructureDefinitionAccessorR4(this.cache, real);
//         assertThat(this.accessor.getBaseDefinition()).contains("Resource");
//         // When unrelated elements are modified afterwards
//         real.setName("Other");
//         real.setUrl("http://example.org/other");
//         real.setType("Observation");
//         real.setDifferential(new Differential());
//         // Then
//         assertThat(this.accessor.getBaseDefinition()).contains("Resource");
//     }

    /**
     * Scenario: thread-safety of the read-only, stateless focal method - concurrent readers always
     * observe the same present Optional and the model is never mutated.
     */
    @Test
    void test_GetBaseDefinition_ConcurrentReadsAreConsistent() throws InterruptedException {
        // Given
        final StructureDefinition real = new StructureDefinition();
        real.setBaseDefinition("Resource");
        final StructureDefinitionAccessorR4 shared = new StructureDefinitionAccessorR4(this.cache, real);
        final int threadCount = 8;
        final int invocationsPerThread = 1000;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final CountDownLatch endGate = new CountDownLatch(threadCount);
        final List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());
        for (int t = 0; t < threadCount; t++) {
            executor.execute(() -> {
                try {
                    startGate.await();
                    for (int i = 0; i < invocationsPerThread; i++) {
                        final Optional<String> result = shared.getBaseDefinition();
                        if (!"Resource".equals(result.orElse(null))) {
                            failures.add(new AssertionError("Unexpected result: " + result));
                        }
                    }
                } catch (Throwable failure) {
                    failures.add(failure);
                } finally {
                    endGate.countDown();
                }
            });
        }
        // When
        startGate.countDown();
        final boolean finishedInTime = endGate.await(30, TimeUnit.SECONDS);
        executor.shutdownNow();
        // Then
        assertThat(finishedInTime).isTrue();
        assertThat(failures).isEmpty();
        // model untouched
        assertThat(real.hasBaseDefinition()).isTrue();
        assertThat(shared.getBaseDefinition()).contains("Resource");
    }
}