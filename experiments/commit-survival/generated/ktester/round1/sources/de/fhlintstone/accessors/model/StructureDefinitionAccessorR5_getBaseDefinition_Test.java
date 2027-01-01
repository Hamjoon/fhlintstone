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
import java.util.Optional;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR5_getBaseDefinition_Test {

    private static final String BASE_DEFINITION = "Lorem ipsum";

    @Mock
    private IAccessorCache cache;

    @Mock
    private StructureDefinition wrapped;

    private StructureDefinitionAccessorR5 accessor;

    private static final String DOMAIN_RESOURCE = "http://hl7.org/fhir/StructureDefinition/DomainResource";

    private static final String OBSERVATION = "http://hl7.org/fhir/StructureDefinition/Observation";

    private static final String RESOURCE = "http://hl7.org/fhir/StructureDefinition/Resource";

    private static final String ELEMENT = "http://hl7.org/fhir/StructureDefinition/Element";

    private static final String BACKBONE_ELEMENT = "http://hl7.org/fhir/StructureDefinition/BackboneElement";

    /**
     * Simple marker exception used to simulate a HAPI level runtime error that is thrown while
     * reading an element of the wrapped resource. A dedicated type keeps the test independent of
     * concrete HAPI exception hierarchies.
     */
    private static class SimulatedFhirRuntimeException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        SimulatedFhirRuntimeException(String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        accessor = new StructureDefinitionAccessorR5(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        wrapped = null;
        cache = null;
    }

    private static Stream<Arguments> verbatimBaseDefinitionValues() {
        return Stream.of(Arguments.of("single blank space is still present", " "), Arguments.of("newline only is still present", "\n"), Arguments.of("padded value is not trimmed", "  " + RESOURCE + "  "), Arguments.of("casing is preserved", "HTTP://HL7.ORG/FHIR/STRUCTUREDEFINITION/OBSERVATION"), Arguments.of("fragment, query and non ASCII characters are kept", "https://fhir.example.de/StructureDefinition/Patient#fragment?query=1&x=y&unicode=\u00e4\u00f6\u00fc"), Arguments.of("very long value passes through intact", "a".repeat(10000)));
    }

    @Test
    void test_GetBaseDefinition_WithoutValue() {
        // given
        when(wrapped.hasBaseDefinition()).thenReturn(false);
        // when
        final var result = accessor.getBaseDefinition();
        // then
        assertThat(result).isEqualTo(Optional.empty());
        assertTrue(result.isEmpty());
    }

    @Test
    void test_GetBaseDefinition_WithValue() {
        // given
        when(wrapped.hasBaseDefinition()).thenReturn(true);
        when(wrapped.getBaseDefinition()).thenReturn(BASE_DEFINITION);
        // when
        final var result = accessor.getBaseDefinition();
        // then
        assertThat(result).contains(BASE_DEFINITION);
        assertFalse(result.isEmpty());
        assertEquals(BASE_DEFINITION, result.get());
    }

    @Test
    void test_GetBaseDefinition_DelegatesToWrappedResource() {
        // given
        when(wrapped.hasBaseDefinition()).thenReturn(true);
        when(wrapped.getBaseDefinition()).thenReturn(BASE_DEFINITION);
        // when
        accessor.getBaseDefinition();
        // then
        verify(wrapped, times(1)).hasBaseDefinition();
        verify(wrapped, times(1)).getBaseDefinition();
        verifyNoInteractions(cache);
    }

    /**
     * Positive path on a real HAPI model: the configured canonical URL must be wrapped into a
     * present Optional. Two different URLs prove that the exact configured value (and not a
     * hard coded one) is propagated.
     */
    @ParameterizedTest
    @ValueSource(strings = { DOMAIN_RESOURCE, OBSERVATION })
    void test_GetBaseDefinition_PresentOnRealModel_ReturnsPresentOptional(String baseDefinition) {
        // given
        final var structureDefinition = new StructureDefinition().setBaseDefinition(baseDefinition);
        final var localAccessor = new StructureDefinitionAccessorR5(cache, structureDefinition);
        // when
        final var result = localAccessor.getBaseDefinition();
        // then
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(Optional.of(baseDefinition), result);
        assertEquals(baseDefinition, result.get());
    }

    /**
     * Positive path on a mocked delegate: the value delivered by the wrapped resource is handed
     * through unchanged.
     */
    @ParameterizedTest
    @ValueSource(strings = { BASE_DEFINITION, OBSERVATION })
    void test_GetBaseDefinition_MockedDelegate_PropagatesExactValue(String value) {
        // given
        when(wrapped.hasBaseDefinition()).thenReturn(true);
        when(wrapped.getBaseDefinition()).thenReturn(value);
        // when
        final var result = accessor.getBaseDefinition();
        // then
        assertThat(result).contains(value);
        assertEquals(value, result.get());
    }

    /**
     * Negative path: a freshly created StructureDefinition carries no baseDefinition element, so
     * hasBaseDefinition() is false and an empty Optional (never null) must be returned.
     */
    @Test
    void test_GetBaseDefinition_FreshStructureDefinition_ReturnsEmptyOptional() {
        // given
        final var structureDefinition = new StructureDefinition();
        final var localAccessor = new StructureDefinitionAccessorR5(cache, structureDefinition);
        // when
        final var result = localAccessor.getBaseDefinition();
        // then
        assertNotNull(result);
        assertFalse(result.isPresent());
        assertThat(result).isEqualTo(Optional.empty());
    }

    /**
     * Boundary case: HAPI treats an explicitly empty string as "not present", therefore the else
     * branch has to be taken.
     */
    @Test
    void test_GetBaseDefinition_EmptyStringBaseDefinition_TreatedAsAbsent() {
        // given
        final var structureDefinition = new StructureDefinition().setBaseDefinition("");
        final var localAccessor = new StructureDefinitionAccessorR5(cache, structureDefinition);
        // when
        final var result = localAccessor.getBaseDefinition();
        // then
        assertFalse(structureDefinition.hasBaseDefinition());
        assertThat(result).isEmpty();
    }

    /**
     * Idempotency/statelessness: repeated invocations always take the same branch and return the
     * same result, i.e. no snapshot or caching of the internal state happens.
     */
    @Test
    void test_GetBaseDefinition_RepeatedInvocations_AreIdempotent() {
        // given
        final var structureDefinition = new StructureDefinition().setBaseDefinition(RESOURCE);
        final var localAccessor = new StructureDefinitionAccessorR5(cache, structureDefinition);
        // when
        final var first = localAccessor.getBaseDefinition();
        final var second = localAccessor.getBaseDefinition();
        // then
        assertEquals(first, second);
        assertEquals(Optional.of(RESOURCE), first);
        assertEquals(Optional.of(RESOURCE), second);
    }

    /**
     * Value fidelity: the accessor performs no validation, trimming, case normalisation, URL
     * parsing or escaping - every value reported as present is returned verbatim.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("verbatimBaseDefinitionValues")
    void test_GetBaseDefinition_ReturnsValueVerbatimWithoutNormalisation(String scenario, String value) {
        // given
        when(wrapped.hasBaseDefinition()).thenReturn(true);
        when(wrapped.getBaseDefinition()).thenReturn(value);
        // when
        final var result = accessor.getBaseDefinition();
        // then
        assertThat(result).contains(value);
        assertEquals(value, result.get());
        assertEquals(value, result.orElse(null));
    }

    /**
     * HAPI clears the element when null is assigned, hence hasBaseDefinition() is false and an
     * empty Optional is returned (Optional.of(null) would itself throw).
     */
    @Test
    void test_GetBaseDefinition_NullValueOnRealModel_ReturnsEmptyOptional() {
        // given
        final var structureDefinition = new StructureDefinition().setBaseDefinition((String) null);
        final var localAccessor = new StructureDefinitionAccessorR5(cache, structureDefinition);
        // when
        final var result = localAccessor.getBaseDefinition();
        // then
        assertNotNull(result);
        assertFalse(result.isPresent());
    }

    /**
     * Robustness/boundary case for a missing delegate: the method fails fast with a
     * NullPointerException instead of silently returning Optional.empty(). It never returns null.
     */
    @Test
    void test_GetBaseDefinition_NullWrappedResource_ThrowsNullPointerException() {
        // given / when / then
        assertThrows(NullPointerException.class, () -> {
            final var brokenAccessor = new StructureDefinitionAccessorR5(cache, null);
            brokenAccessor.getBaseDefinition();
        });
    }

    /**
     * The accessor reads through to the live HAPI model: clearing the element after construction
     * flips the branch taken by the method.
     */
    @Test
    void test_GetBaseDefinition_ReadsThroughToLiveModel_AfterClearing() {
        // given
        final var structureDefinition = new StructureDefinition().setBaseDefinition(OBSERVATION);
        final var localAccessor = new StructureDefinitionAccessorR5(cache, structureDefinition);
        // when
        final var before = localAccessor.getBaseDefinition();
        // and  - mutate the very same underlying resource
        structureDefinition.setBaseDefinition((String) null);
        final var after = localAccessor.getBaseDefinition();
        // then
        assertEquals(Optional.of(OBSERVATION), before);
        assertThat(after).isEmpty();
    }

    /**
     * Overwrite scenario: the most recently assigned value wins.
     */
    @Test
    void test_GetBaseDefinition_LastAssignedValueWins() {
        // given
        final var structureDefinition = new StructureDefinition().setBaseDefinition(DOMAIN_RESOURCE).setBaseDefinition(ELEMENT);
        final var localAccessor = new StructureDefinitionAccessorR5(cache, structureDefinition);
        // when
        final var result = localAccessor.getBaseDefinition();
        // then
        assertEquals(Optional.of(ELEMENT), result);
    }

    /**
     * Isolation check: no shared/static state is used, each accessor resolves its own element.
     */
    @Test
    void test_GetBaseDefinition_InstancesAreIndependent() {
        // given
        final var withBaseDefinition = new StructureDefinition().setBaseDefinition(OBSERVATION);
        final var withoutBaseDefinition = new StructureDefinition();
        final var accessorA = new StructureDefinitionAccessorR5(cache, withBaseDefinition);
        final var accessorB = new StructureDefinitionAccessorR5(cache, withoutBaseDefinition);
        // when
        final var resultA = accessorA.getBaseDefinition();
        final var resultB = accessorB.getBaseDefinition();
        // then
        assertEquals(Optional.of(OBSERVATION), resultA);
        assertThat(resultB).isEmpty();
    }

    /**
     * Realistic values on a genuine HAPI model: casing, special characters and extremely long
     * values are passed through intact.
     */
    @Test
    void test_GetBaseDefinition_RealModel_PassesComplexAndLongValuesThroughUnchanged() {
        // given
        final var complexValue = "https://fhir.example.de/StructureDefinition/Patient#fragment?query=1&x=y&unicode=\u00e4\u00f6\u00fc";
        final var upperCasedValue = "HTTP://HL7.ORG/FHIR/STRUCTUREDEFINITION/OBSERVATION";
        final var longValue = "a".repeat(10000);
        final var complexAccessor = new StructureDefinitionAccessorR5(cache, new StructureDefinition().setBaseDefinition(complexValue));
        final var upperCasedAccessor = new StructureDefinitionAccessorR5(cache, new StructureDefinition().setBaseDefinition(upperCasedValue));
        final var longAccessor = new StructureDefinitionAccessorR5(cache, new StructureDefinition().setBaseDefinition(longValue));
        // when / then
        assertEquals(Optional.of(complexValue), complexAccessor.getBaseDefinition());
        assertEquals(Optional.of(upperCasedValue), upperCasedAccessor.getBaseDefinition());
        final var longResult = longAccessor.getBaseDefinition();
        assertTrue(longResult.isPresent());
        assertEquals(10000, longResult.get().length());
        assertEquals(longValue, longResult.get());
    }

    @Test
    void test_GetBaseDefinition_ParsedResourceWithBaseDefinition_ReturnsPresentOptional() {
        // given - equivalent to a JSON payload containing "baseDefinition": ".../DomainResource"
        final var parsedStructureDefinition = new StructureDefinition().setUrl("http://hl7.org/fhir/StructureDefinition/Test").setName("Test").setType("Test").setBaseDefinition(DOMAIN_RESOURCE);
        final var localAccessor = new StructureDefinitionAccessorR5(cache, parsedStructureDefinition);
        // when
        final var result = localAccessor.getBaseDefinition();
        // then
        assertEquals(Optional.of(DOMAIN_RESOURCE), result);
    }

    @Test
    void test_GetBaseDefinition_ParsedResourceWithoutBaseDefinition_ReturnsEmptyOptional() {
        // given - a profile without a declared baseDefinition (common for top level resources)
        final var parsedStructureDefinition = new StructureDefinition().setUrl("http://hl7.org/fhir/StructureDefinition/Patient").setName("Patient").setType("Patient");
        final var localAccessor = new StructureDefinitionAccessorR5(cache, parsedStructureDefinition);
        // when
        final var result = localAccessor.getBaseDefinition();
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetBaseDefinition_ParsedResourceWithExplicitEmptyBaseDefinition_ReturnsEmptyOptional() {
        // given - "baseDefinition": "" in the payload is treated as absent by HAPI
        final var parsedStructureDefinition = new StructureDefinition().setUrl("http://hl7.org/fhir/StructureDefinition/Test").setBaseDefinition("");
        final var localAccessor = new StructureDefinitionAccessorR5(cache, parsedStructureDefinition);
        // when
        final var result = localAccessor.getBaseDefinition();
        // then
        assertThat(result).isEmpty();
    }

    /**
     * Side effect freedom: reading the base definition must neither mutate nor reset any other
     * element of the wrapped resource, and a proper (non null) Optional must always be returned.
     */
    @Test
    void test_GetBaseDefinition_HasNoSideEffectsOnSiblingAccessors() {
        // given
        final var structureDefinition = new StructureDefinition().setUrl("http://hl7.org/fhir/StructureDefinition/Test").setType("Test").setName("Test").setDescription("desc").setBaseDefinition(BACKBONE_ELEMENT);
        final var localAccessor = new StructureDefinitionAccessorR5(cache, structureDefinition);
        final var urlBefore = localAccessor.getUrl();
        final var typeBefore = localAccessor.getType();
        final var nameBefore = localAccessor.getName();
        final var descriptionBefore = localAccessor.getDescription();
        // when
        final var result = localAccessor.getBaseDefinition();
        // then
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(Optional.of(BACKBONE_ELEMENT), result);
        assertEquals(urlBefore, localAccessor.getUrl());
        assertEquals(typeBefore, localAccessor.getType());
        assertEquals(nameBefore, localAccessor.getName());
        assertEquals(descriptionBefore, localAccessor.getDescription());
    }

    /**
     * Fail fast contract: Optional.of(...) (not ofNullable) is used, therefore a delegate that
     * violates the has/present contract makes the accessor throw a NullPointerException.
     */
    @Test
    void test_GetBaseDefinition_PresentFlagButNullValue_ThrowsNullPointerException() {
        // given
        when(wrapped.hasBaseDefinition()).thenReturn(true);
        when(wrapped.getBaseDefinition()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> accessor.getBaseDefinition());
    }

    /**
     * An exception raised while evaluating the guard expression is propagated unchanged - no
     * try/catch swallowing and no degradation to Optional.empty().
     */
    @Test
    void test_GetBaseDefinition_PresenceCheckThrows_PropagatesException() {
        // given
        when(wrapped.hasBaseDefinition()).thenThrow(new IllegalStateException("corrupted model"));
        // when
        final var thrown = assertThrows(IllegalStateException.class, () -> accessor.getBaseDefinition());
        // then
        assertEquals("corrupted model", thrown.getMessage());
        verify(wrapped, never()).getBaseDefinition();
    }

    /**
     * Second exception propagation scenario targeting the value read statement rather than the
     * guard: HAPI level errors during element access surface to the caller.
     */
    @Test
    void test_GetBaseDefinition_ValueReadThrows_PropagatesException() {
        // given
        final var simulated = new SimulatedFhirRuntimeException("broken primitive element");
        when(wrapped.hasBaseDefinition()).thenReturn(true);
        when(wrapped.getBaseDefinition()).thenThrow(simulated);
        // when
        final var thrown = assertThrows(SimulatedFhirRuntimeException.class, () -> accessor.getBaseDefinition());
        // then
        assertSame(simulated, thrown);
    }

    /**
     * Short circuit guarantee for the else branch: when the element is absent the value getter
     * must never be evaluated, so a latent failure in it stays unreachable.
     */
    @Test
    void test_GetBaseDefinition_AbsentElement_NeverEvaluatesValueGetter() {
        // given
        when(wrapped.hasBaseDefinition()).thenReturn(false);
        lenient().when(wrapped.getBaseDefinition()).thenThrow(new IllegalStateException("must not be called"));
        // when
        final var result = accessor.getBaseDefinition();
        // then
        assertThat(result).isEmpty();
        verify(wrapped, times(1)).hasBaseDefinition();
        verify(wrapped, never()).getBaseDefinition();
        verifyNoInteractions(cache);
    }
}
