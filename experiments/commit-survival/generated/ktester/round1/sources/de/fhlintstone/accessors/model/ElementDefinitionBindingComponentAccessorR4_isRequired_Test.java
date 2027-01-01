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

import java.util.Optional;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionBindingComponentAccessorR4_isRequired_Test {

    /**
     * The class under test (used for reflection based verifications).
     */
    private static Class<ElementDefinitionBindingComponentAccessorR4> targetClass;

    /**
     * Dependency of the target class: the accessor cache (also accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped FHIR R4 model object handed over to the target class.
     */
    @Mock
    private ElementDefinitionBindingComponent bindingComponent;

    /**
     * The instance which performs the invocation of the focal method.
     */
    private ElementDefinitionBindingComponentAccessorR4 accessor;

    /**
     * Marker interface used by the helper above to keep the fluent style.
     */
    private interface FluentStub<T> {

        void willNotThrowOnAnyInvocation();
    }

    @BeforeAll
    static void setupBeforeAll() {
        targetClass = ElementDefinitionBindingComponentAccessorR4.class;
        assertNotNull(targetClass, "Target class must be resolvable.");
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a mocked dependency and a mocked wrapped element definition binding component
//         given(cache).willNotThrowOnAnyInvocation();
        accessor = new ElementDefinitionBindingComponentAccessorR4(cache, bindingComponent);
        assertNotNull(accessor, "The accessor under test must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // WHEN: every test finished -> release the references and verify no unexpected usage
        Mockito.validateMockitoUsage();
        accessor = null;
        Mockito.reset(cache, bindingComponent);
    }

    @AfterAll
    static void teardownAfterAll() {
        targetClass = null;
    }

    /**
     * Small helper so that the GIVEN phase stays readable.
     */
//     private static <T> T given(final T mock) {
//         assertNotNull(mock, "The mock handed over to the fluent builder must not be null.");
//         return new FluentStub<T>() {
// 
//             @Override
//             public void willNotThrowOnAnyInvocation() {
//                 // Mockito mocks answer unstubbed invocations with their default value
//                 // (null / false / 0) instead of throwing, so nothing has to be prepared here.
//             }
//         };
//     }

    /**
     * Creates a fresh, completely unpopulated FHIR R4 binding component.
     */
    private static ElementDefinitionBindingComponent newBindingComponent() {
        return new ElementDefinitionBindingComponent();
    }

    /**
     * Wraps the given (real) FHIR model object into a new accessor under test.
     */
    private ElementDefinitionBindingComponentAccessorR4 accessorWrapping(final ElementDefinitionBindingComponent component) {
        final ElementDefinitionBindingComponentAccessorR4 localAccessor = new ElementDefinitionBindingComponentAccessorR4(cache, component);
        assertNotNull(localAccessor, "The accessor under test must have been created.");
        return localAccessor;
    }

    // ---------------------------------------------------------------------
    @Test
    void test_IsRequired_WithStrengthRequired() {
        // GIVEN
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
        // WHEN
        final Optional<Boolean> result = accessor.isRequired();
        // THEN
        assertTrue(result.isPresent(), "A present strength must lead to a present result.");
        assertEquals(Boolean.TRUE, result.get(), "A strength of REQUIRED must be reported as true.");
        assertEquals(Optional.of(Boolean.TRUE), result, "The complete result must be exactly Optional.of(Boolean.TRUE).");
    }

    // ---------------------------------------------------------------------
    @ParameterizedTest(name = "strength = {0} leads to isRequired() = {1}")
    @CsvSource(value = { "EXTENSIBLE , false", "PREFERRED  , false", "EXAMPLE    , false" })
    void test_IsRequired_WithStrengthNotRequired(final Enumerations.BindingStrength modelStrength, final boolean expected) {
        // GIVEN
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(modelStrength);
        // WHEN
        final Optional<Boolean> result = accessor.isRequired();
        // THEN
        assertTrue(result.isPresent(), "A present strength must lead to a present result.");
        assertEquals(Boolean.valueOf(expected), result.get(), "Only a strength of REQUIRED must be reported as true.");
    }

    // ---------------------------------------------------------------------
    @Test
    void test_IsRequired_WithoutStrength() {
        // GIVEN
        when(bindingComponent.hasStrength()).thenReturn(false);
        // WHEN
        final Optional<Boolean> result = accessor.isRequired();
        // THEN
        assertNotNull(result, "The result must never be null, but an empty Optional.");
        assertTrue(result.isEmpty(), "Without a strength the result must be empty.");
    }

    // ---------------------------------------------------------------------
    @Test
    void test_IsRequired_IsIdempotent() {
        // GIVEN
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
        // WHEN
        final Optional<Boolean> first = accessor.isRequired();
        final Optional<Boolean> second = accessor.isRequired();
        // THEN
        assertEquals(first, second, "Repeated invocations must return the same result.");
        assertEquals(Boolean.TRUE, first.orElse(null));
        verify(bindingComponent, times(2)).hasStrength();
        verify(bindingComponent, times(2)).getStrength();
    }

    // ---------------------------------------------------------------------
    @Test
    void test_IsRequired_WithStrengthExplicitlyCleared_ReturnsEmptyOptional() {
        // GIVEN: a real model object whose strength was set once and then removed again
        final ElementDefinitionBindingComponent component = newBindingComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        component.setStrength(null);
        final ElementDefinitionBindingComponentAccessorR4 localAccessor = accessorWrapping(component);
        // WHEN
        final Optional<Boolean> result = localAccessor.isRequired();
        // THEN
        assertFalse(component.hasStrength(), "Clearing the strength must remove it from the model.");
        assertNotNull(result, "The result must never be null, but an empty Optional.");
        assertTrue(result.isEmpty(), "A cleared strength must yield an empty Optional instead of a NullPointerException.");
    }

    // ---------------------------------------------------------------------
    @Test
    void test_IsRequired_WithoutAnyStrengthInformation_ReturnsEmptyOptional() {
        // GIVEN
        final ElementDefinitionBindingComponent component = newBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4 localAccessor = accessorWrapping(component);
        // WHEN
        final Optional<Boolean> result = localAccessor.isRequired();
        // THEN
        assertNotNull(result, "The result must never be null, but an empty Optional.");
        assertFalse(result.isPresent(), "Without a strength the Optional must not be present.");
        assertTrue(result.isEmpty(), "Without a strength the result must be empty.");
    }

    // ---------------------------------------------------------------------
    @Test
    void test_IsRequired_WithOnlyValueSetPopulated_ReturnsEmptyOptional() {
        // GIVEN: a component which carries metadata, but no strength at all
        final ElementDefinitionBindingComponent component = newBindingComponent();
        component.setId("binding-metadata");
        component.setDescription("Some descriptive text about the binding.");
        final ElementDefinitionBindingComponentAccessorR4 localAccessor = accessorWrapping(component);
        // WHEN
        final Optional<Boolean> result = localAccessor.isRequired();
        // THEN
        // sanity check: the scenario is only meaningful if the metadata really is populated
        assertEquals("binding-metadata", component.getId(), "Precondition: the id must be part of the wrapped component.");
        assertEquals("Some descriptive text about the binding.", component.getDescription(), "Precondition: the description must be part of the wrapped component.");
        assertNotNull(result, "The result must never be null, but an empty Optional.");
        assertTrue(result.isEmpty(), "A missing strength must lead to an empty Optional, no matter which other " + "properties are populated.");
    }

    // ---------------------------------------------------------------------
    @Test
    void test_IsRequired_SwitchesBetweenEmptyAndPresentWhenStrengthChanges() {
        // GIVEN: a completely empty component wrapped by a dedicated accessor
        final ElementDefinitionBindingComponent component = newBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4 localAccessor = accessorWrapping(component);
        // WHEN: no strength is available yet
        final Optional<Boolean> withoutStrength = localAccessor.isRequired();
        // WHEN: the strength is added afterwards
        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        final Optional<Boolean> withRequiredStrength = localAccessor.isRequired();
        // WHEN: the strength is removed again
        component.setStrength(null);
        final Optional<Boolean> afterClearing = localAccessor.isRequired();
        // THEN
        assertTrue(withoutStrength.isEmpty(), "A component without strength must be reported as empty Optional.");
        assertEquals(Optional.of(Boolean.TRUE), withRequiredStrength, "After setting REQUIRED the true-branch must be used.");
        assertTrue(afterClearing.isEmpty(), "After clearing the strength the else-branch must be used again.");
    }

    // ---------------------------------------------------------------------
    @Test
    void test_IsRequired_ReEvaluatesStrengthOnEveryInvocation() {
        // GIVEN
        final ElementDefinitionBindingComponent component = newBindingComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        final ElementDefinitionBindingComponentAccessorR4 localAccessor = accessorWrapping(component);
        // WHEN: first invocation with REQUIRED ...
        final Optional<Boolean> first = localAccessor.isRequired();
        // GIVEN: ... then the strength is mutated to a non-required value
        component.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        // WHEN: second invocation
        final Optional<Boolean> second = localAccessor.isRequired();
        // THEN
        assertEquals(Optional.of(Boolean.TRUE), first, "While the strength is REQUIRED the result must be present and true.");
        assertEquals(Optional.of(Boolean.FALSE), second, "After mutating to EXTENSIBLE the result must still be present but false.");
    }

    // ---------------------------------------------------------------------
    @ParameterizedTest(name = "real component with strength {0} leads to isRequired() = {1}")
    @CsvSource(value = { "REQUIRED   , true ", "EXTENSIBLE , false", "PREFERRED  , false", "EXAMPLE    , false" })
    void test_IsRequired_ForEveryStrengthUsingRealModelObject(final Enumerations.BindingStrength strength, final boolean expected) {
        // GIVEN
        final ElementDefinitionBindingComponent component = newBindingComponent();
        component.setStrength(strength);
        final ElementDefinitionBindingComponentAccessorR4 localAccessor = accessorWrapping(component);
        // WHEN
        final Optional<Boolean> result = localAccessor.isRequired();
        // THEN
        assertTrue(component.hasStrength(), "Precondition: the strength must be part of the model.");
        assertEquals(Optional.of(Boolean.valueOf(expected)), result, "Only REQUIRED may be mapped to true, all other values to false.");
    }

    // ---------------------------------------------------------------------
    @Test
    void test_IsRequired_WithNullBindingComponent_FailsLoudly() {
        // GIVEN + WHEN: build an accessor with a null model object and invoke the focal method
        final Throwable failure = assertThrows(Throwable.class, () -> {
            final ElementDefinitionBindingComponentAccessorR4 localAccessor = new ElementDefinitionBindingComponentAccessorR4(cache, null);
            localAccessor.isRequired();
        }, "A null wrapped component must never be answered with a silent Optional.empty().");
        // THEN
        assertTrue(failure instanceof NullPointerException || failure instanceof IllegalArgumentException, "Expected a NullPointerException (dereferencing the stored component) or an " + "IllegalArgumentException raised while constructing the accessor, " + "but got: " + failure);
    }

    // ---------------------------------------------------------------------
    @Test
    void test_IsRequired_WithNullBindingComponent_FailureIsStableAcrossRepeatedInvocations() {
        // GIVEN: an accessor with a null model object (if the constructor tolerates it)
        final ElementDefinitionBindingComponentAccessorR4 localAccessor;
        try {
            localAccessor = new ElementDefinitionBindingComponentAccessorR4(cache, null);
        } catch (final RuntimeException constructionFailure) {
            // The constructor already validates the model object -> the loud failure happens
            // before the focal method is ever reached; that is an accepted failure mode.
            assertTrue(constructionFailure instanceof NullPointerException || constructionFailure instanceof IllegalArgumentException, "Construction with a null component must fail loudly, but got: " + constructionFailure);
            return;
        }
        // WHEN: the focal method is invoked twice
        final Throwable firstFailure = assertThrows(RuntimeException.class, localAccessor::isRequired, "The first invocation must fail loudly.");
        final Throwable secondFailure = assertThrows(RuntimeException.class, localAccessor::isRequired, "The second invocation must fail loudly as well.");
        // THEN: identical, deterministic failure - no swallowed exception, no Optional.empty()
        assertTrue(firstFailure instanceof NullPointerException, "The first invocation must fail with a NullPointerException, but got: " + firstFailure);
        assertTrue(secondFailure instanceof NullPointerException, "The second invocation must fail with a NullPointerException, but got: " + secondFailure);
        assertEquals(firstFailure.getClass(), secondFailure.getClass(), "The failure type must be identical for repeated invocations.");
        assertEquals(firstFailure.getMessage(), secondFailure.getMessage(), "The failure message must be identical for repeated invocations.");
    }

    // ---------------------------------------------------------------------
    @Test
    void test_IsRequired_WithOnlyOtherPropertiesPopulated_ReturnsEmptyOptional() {
        // GIVEN: a component which carries additional information, but no strength at all
        final ElementDefinitionBindingComponent component = newBindingComponent();
        component.setDescription("Some descriptive text about the binding.");
        component.setId("http://example.org/ElementDefinition/x");
        final ElementDefinitionBindingComponentAccessorR4 localAccessor = accessorWrapping(component);
        // WHEN
        final Optional<Boolean> result = localAccessor.isRequired();
        // THEN
        // sanity check: the scenario is only meaningful if the other properties really are populated
        assertEquals("Some descriptive text about the binding.", component.getDescription(), "Precondition: the description must be part of the wrapped component.");
        assertEquals("http://example.org/ElementDefinition/x", component.getId(), "Precondition: the id must be part of the wrapped component.");
        assertNotNull(result, "The result must never be null, but an empty Optional.");
        assertTrue(result.isEmpty(), "A missing strength must lead to an empty Optional, no matter which other " + "properties are populated.");
    }
}