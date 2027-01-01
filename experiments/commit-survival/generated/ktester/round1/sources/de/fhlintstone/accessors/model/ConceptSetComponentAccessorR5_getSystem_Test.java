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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.mockito.Mockito.times;
import java.util.Arrays;
import org.hl7.fhir.r5.model.Extension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class ConceptSetComponentAccessorR5_getSystem_Test {

    /**
     * Sample system URI used by the tests.
     */
    private static final String SYSTEM_URI = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

    /**
     * Dependency of the target class (accessor cache / accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Wrapped model element.
     */
    @Mock
    private ConceptSetComponent wrapped;

    /**
     * Object under test.
     */
    private ConceptSetComponentAccessorR5 accessor;

    /**
     * Length used by the "very large system value" stress test.
     */
    private static final int LONG_SYSTEM_LENGTH = 10_000;

    @BeforeEach
    void setupBeforeEach() {
        // "given": build the target class with its mocked dependencies.
        assertNotNull(cache, "The accessor cache must be available.");
        assertNotNull(wrapped, "The wrapped concept set component must be available.");
        accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertNotNull(accessor, "The accessor under test must be created.");
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    /**
     * Builds an accessor around a <em>real</em> (non mocked) {@link ConceptSetComponent}, so that the
     * behaviour of the HAPI FHIR model ({@code hasSystem()} / {@code getSystem()}) is exercised as well.
     *
     * @param component the model element to wrap
     * @return a new accessor for the given component
     */
    private ConceptSetComponentAccessorR5 accessorFor(final ConceptSetComponent component) {
        final ConceptSetComponentAccessorR5 target = new ConceptSetComponentAccessorR5(cache, component);
        assertNotNull(target, "The accessor under test must be created.");
        return target;
    }

    @Test
    void test_GetSystem_WithoutValue() {
        // given
        when(wrapped.hasSystem()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getSystem();
        // then
        assertAll(() -> assertThat(result).isNotNull(), () -> assertThat(result).isEmpty(), () -> assertThat(result).isEqualTo(Optional.empty()), () -> assertThat(result.orElse(null)).isNull(), () -> verify(wrapped).hasSystem(), () -> verify(wrapped, never()).getSystem());
    }

    @Test
    void test_GetSystem_WithValue() {
        // given
        when(wrapped.hasSystem()).thenReturn(true);
        when(wrapped.getSystem()).thenReturn(SYSTEM_URI);
        // when
        final Optional<String> result = accessor.getSystem();
        // then
        assertAll(() -> assertThat(result).isPresent(), () -> assertThat(result).contains(SYSTEM_URI), () -> assertThat(result).hasValue(SYSTEM_URI), () -> verify(wrapped).hasSystem(), () -> verify(wrapped).getSystem());
    }

    @Test
    void test_GetSystem_WithRealModelElementWithoutValue() {
        // given
        final ConceptSetComponent realComponent = new ConceptSetComponent();
        final ConceptSetComponentAccessorR5 realAccessor = new ConceptSetComponentAccessorR5(cache, realComponent);
        // when
        final Optional<String> result = realAccessor.getSystem();
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetSystem_WithRealModelElementWithValue() {
        // given
        final ConceptSetComponent realComponent = new ConceptSetComponent();
        realComponent.setSystem(SYSTEM_URI);
        final ConceptSetComponentAccessorR5 realAccessor = new ConceptSetComponentAccessorR5(cache, realComponent);
        // when
        final Optional<String> result = realAccessor.getSystem();
        // then
        assertThat(result).contains(SYSTEM_URI);
    }

    /**
     * Scenario: a real {@link ConceptSetComponent} carries different kinds of "present" system URIs
     * (canonical URLs, value set URLs, {@code urn:oid} scheme, URIs with query/fragment, non ASCII
     * characters).
     * Expected: every value is returned unchanged inside a present {@link Optional} - the accessor
     * performs no validation, trimming, encoding or transformation.
     */
    @ParameterizedTest(name = "system \"{0}\" is passed through verbatim")
    @ValueSource(strings = { SYSTEM_URI, "http://terminology.hl7.org/CodeSystem/administrative-gender", "http://hl7.org/fhir/ValueSet/administrative-gender", "urn:oid:1.2.3.4.5", "http://example.com/system", "http://example.com/cs?version=1.0.0#section-2", "http://example.org/fhir/CodeSystem/pruefstand-\u00fcnicode-\u00c4\u00d6\u00dc" })
    void test_GetSystem_PresentSystemIsReturnedUnchanged(final String system) {
        // given
        final ConceptSetComponent component = new ConceptSetComponent().setSystem(system);
        final ConceptSetComponentAccessorR5 target = accessorFor(component);
        // when
        final Optional<String> result = target.getSystem();
        // then
        assertAll(() -> assertThat(component.hasSystem()).isTrue(), () -> assertThat(result).isPresent(), () -> assertThat(result).hasValue(system), () -> assertThat(result.get()).isEqualTo(system), () -> assertThat(result.get()).hasSize(system.length()));
    }

    /**
     * Scenario: additional child elements (id, extensions, ...) are populated next to the system.
     * Expected: only the system element drives the outcome - the present system is still returned.
     */
    @Test
    void test_GetSystem_PresentSystemIsNotAffectedByOtherPopulatedElements() {
        // given
        final ConceptSetComponent component = new ConceptSetComponent();
        component.setSystem(SYSTEM_URI);
        component.setId("include-1");
        component.addExtension(new Extension().setUrl("http://example.org/fhir/StructureDefinition/test"));
        final ConceptSetComponentAccessorR5 target = accessorFor(component);
        // when
        final Optional<String> result = target.getSystem();
        // then
        assertAll(() -> assertThat(result).isPresent(), () -> assertThat(result).hasValue(SYSTEM_URI));
    }

    /**
     * Stress/boundary case for the TRUE branch: an extremely large system value must be handed back
     * intact (no truncation, no copying problems).
     */
    @Test
    void test_GetSystem_VeryLargeSystemValueIsReturnedIntact() {
        // given - build a 10 000 character URI without relying on external libraries
        final char[] filler = new char[LONG_SYSTEM_LENGTH];
        Arrays.fill(filler, 'a');
        final String longSystem = new String(filler);
        final ConceptSetComponent component = new ConceptSetComponent().setSystem(longSystem);
        final ConceptSetComponentAccessorR5 target = accessorFor(component);
        // when
        final Optional<String> result = target.getSystem();
        // then
        assertAll(() -> assertThat(result).isPresent(), () -> assertThat(result.get()).hasSize(LONG_SYSTEM_LENGTH), () -> assertThat(result.get()).isEqualTo(longSystem));
    }

    /**
     * Boundary case: a whitespace-only system. Whether such a value counts as "present" is decided by
     * HAPI FHIR's {@code hasSystem()} only - the accessor must therefore mirror the model decision
     * exactly and must never trim, blank-check or normalise the value.
     */
    @Test
    void test_GetSystem_WhitespaceOnlySystemMirrorsTheModelDecision() {
        // given
        final String blankSystem = "   \t\n  ";
        final ConceptSetComponent component = new ConceptSetComponent().setSystem(blankSystem);
        final ConceptSetComponentAccessorR5 target = accessorFor(component);
        // when
        final Optional<String> result = target.getSystem();
        // then - the accessor is a pure mirror of hasSystem()/getSystem()
        assertAll(() -> assertThat(result.isPresent()).isEqualTo(component.hasSystem()), () -> {
            if (result.isPresent()) {
                // if the model considers the blank value present, it must come back byte for byte
                assertThat(result.get()).isEqualTo(blankSystem);
            }
        });
    }

    /**
     * Scenario: a freshly created {@link ConceptSetComponent} has no system element at all.
     * Expected: empty {@link Optional}.
     */
    @Test
    void test_GetSystem_RealModelElementWithoutValue() {
        // given
        final ConceptSetComponent realComponent = new ConceptSetComponent();
        final ConceptSetComponentAccessorR5 realAccessor = accessorFor(realComponent);
        // when
        final Optional<String> result = realAccessor.getSystem();
        // then
        assertAll(() -> assertThat(realComponent.hasSystem()).isFalse(), () -> assertThat(result).isNotNull(), () -> assertThat(result).isEmpty());
    }

    /**
     * Scenario: the system is explicitly set to an empty string, which HAPI FHIR treats as "absent".
     * Expected: empty {@link Optional}.
     */
    @Test
    void test_GetSystem_ExplicitlyEmptySystemYieldsEmptyOptional() {
        // given
        final ConceptSetComponent component = new ConceptSetComponent().setSystem("");
        final ConceptSetComponentAccessorR5 target = accessorFor(component);
        // when
        final Optional<String> result = target.getSystem();
        // then
        assertAll(() -> assertThat(result).isEmpty(), () -> assertThat(result).isEqualTo(Optional.empty()));
    }

    /**
     * Scenario: other child elements (id, extensions) are populated but no system.
     * Expected: populating siblings must not turn {@code hasSystem()} into {@code true}; the accessor
     * still returns an empty {@link Optional}.
     */
    @Test
    void test_GetSystem_OtherPopulatedElementsDoNotMakeSystemPresent() {
        // given
        final ConceptSetComponent component = new ConceptSetComponent();
        component.setId("include-2");
        component.addExtension(new Extension().setUrl("http://example.org/fhir/StructureDefinition/test"));
        final ConceptSetComponentAccessorR5 target = accessorFor(component);
        // when
        final Optional<String> result = target.getSystem();
        // then
        assertAll(() -> assertThat(component.hasSystem()).isFalse(), () -> assertThat(result).isEmpty());
    }

    /**
     * Contract check: the method always returns an {@link Optional} instance, independent of the branch.
     */
    @Test
    void test_GetSystem_NeverReturnsNull() {
        // given / when / then - the injected mock defaults to hasSystem() == false
        assertAll(() -> assertThat(accessor.getSystem()).isNotNull(), () -> assertThat(accessorFor(new ConceptSetComponent()).getSystem()).isNotNull());
    }

    /**
     * Scenario: two consecutive invocations on a component that has a system.
     * Expected: identical present results - the method is side effect free and idempotent.
     */
    @Test
    void test_GetSystem_RepeatedCallsAreIdempotent_WhenSystemIsPresent() {
        // given
        final ConceptSetComponent component = new ConceptSetComponent().setSystem(SYSTEM_URI);
        final ConceptSetComponentAccessorR5 target = accessorFor(component);
        // when
        final Optional<String> first = target.getSystem();
        final Optional<String> second = target.getSystem();
        // then
        assertAll(() -> assertThat(first).hasValue(SYSTEM_URI), () -> assertThat(second).hasValue(SYSTEM_URI), () -> assertThat(second).isEqualTo(first));
    }

    /**
     * Scenario: two consecutive invocations on a component without a system.
     * Expected: both calls return an empty {@link Optional}.
     */
    @Test
    void test_GetSystem_RepeatedCallsAreIdempotent_WhenSystemIsAbsent() {
        // given
        final ConceptSetComponent component = new ConceptSetComponent();
        final ConceptSetComponentAccessorR5 target = accessorFor(component);
        // when
        final Optional<String> first = target.getSystem();
        final Optional<String> second = target.getSystem();
        // then
        assertAll(() -> assertThat(first).isEmpty(), () -> assertThat(second).isEmpty(), () -> assertThat(second).isEqualTo(first));
    }

    /**
     * Scenario: reading the system through the accessor must not mutate the wrapped model element.
     * Expected: {@code hasSystem()} stays {@code true} and {@code getSystem()} keeps returning the URI.
     */
    @Test
    void test_GetSystem_DoesNotMutateTheWrappedComponent() {
        // given
        final ConceptSetComponent component = new ConceptSetComponent().setSystem(SYSTEM_URI);
        final ConceptSetComponentAccessorR5 target = accessorFor(component);
        // when
        target.getSystem();
        // then
        assertAll(() -> assertThat(component.hasSystem()).isTrue(), () -> assertThat(component.getSystem()).isEqualTo(SYSTEM_URI), () -> assertThat(target.getSystem()).hasValue(SYSTEM_URI));
    }

    /**
     * Scenario: verify the delegation contract against a locally created mock.
     * Expected: exactly one {@code hasSystem()} call and, because the system is present, exactly one
     * {@code getSystem()} call per invocation of the focal method.
     */
    @Test
    void test_GetSystem_ConsultsTheWrappedComponentExactlyOncePerInvocation() {
        // given
        final ConceptSetComponent localComponent = mock(ConceptSetComponent.class);
        when(localComponent.hasSystem()).thenReturn(true);
        when(localComponent.getSystem()).thenReturn(SYSTEM_URI);
        final ConceptSetComponentAccessorR5 target = new ConceptSetComponentAccessorR5(cache, localComponent);
        // when
        final Optional<String> result = target.getSystem();
        // then
        assertAll(() -> assertThat(result).hasValue(SYSTEM_URI), () -> verify(localComponent, times(1)).hasSystem(), () -> verify(localComponent, times(1)).getSystem());
    }
}
