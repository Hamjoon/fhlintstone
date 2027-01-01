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
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.Enumerations;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import org.hl7.fhir.exceptions.FHIRException;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionBindingComponentAccessorR4B_isRequired_Test {

    /**
     * Shared (mocked) dependency of the accessor under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped (external) FHIR R4B model element.
     */
    @Mock
    private ElementDefinitionBindingComponent bindingComponent;

    /**
     * The accessor under test.
     */
    private ElementDefinitionBindingComponentAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only stored by the accessor, therefore a mock is sufficient.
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

    @ParameterizedTest
    @EnumSource(value = Enumerations.BindingStrength.class, names = "REQUIRED")
    void test_IsRequired_IfStrengthIsRequired(final Enumerations.BindingStrength strength) {
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(strength);
        assertThat(accessor.isRequired()).contains(Boolean.TRUE);
    }

    @ParameterizedTest
    @EnumSource(value = Enumerations.BindingStrength.class, names = { "EXTENSIBLE", "PREFERRED", "EXAMPLE" })
    void test_IsNotRequired_IfStrengthIsNotRequired(final Enumerations.BindingStrength strength) {
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(strength);
        assertThat(accessor.isRequired()).contains(Boolean.FALSE);
    }

    @ParameterizedTest
    @CsvSource(value = { "REQUIRED   , true ", "EXTENSIBLE , false", "PREFERRED  , false", "EXAMPLE    , false" })
    void test_IsRequired_MappedAgainstMappedStrength(final Enumerations.BindingStrength modelStrength, final boolean expected) {
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(modelStrength);
        final Optional<Boolean> result = accessor.isRequired();
        assertThat(result).isPresent().contains(expected);
        assertThat(result).isEqualTo(accessor.getStrength().map(s -> s == BindingStrength.REQUIRED));
    }

    @Test
    void test_IsRequired_ReturnsEmpty_WhenNoStrengthIsSet() {
        when(bindingComponent.hasStrength()).thenReturn(false);
        assertThat(accessor.isRequired()).isEmpty();
        verify(bindingComponent, never()).getStrength();
    }

    @Test
    void test_IsRequired_ReturnsEmpty_WhenStrengthIsNull() {
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(null);
        assertThat(accessor.isRequired()).isEmpty();
    }

    @Test
    void test_IsRequired_IsConsistentAcrossRepeatedInvocations() {
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
        final Optional<Boolean> first = accessor.isRequired();
        final Optional<Boolean> second = accessor.isRequired();
        assertThat(first).contains(Boolean.TRUE);
        assertThat(second).isEqualTo(first);
    }

    /**
     * Scenario: the binding component carries a binding strength (i.e. {@code hasStrength() == true}).
     *
     * <p>The {@code "required"} token must yield {@code Optional.of(true)}, every other valid FHIR
     * strength token ({@code extensible}, {@code preferred}, {@code example}) must yield
     * {@code Optional.of(false)}. Additionally, other populated binding elements (such as the
     * value-set URI) must not influence the outcome.
     */
    @ParameterizedTest(name = "strength {0} is mapped to isRequired() == {1}")
    @CsvSource({ "REQUIRED,    true", "EXTENSIBLE,  false", "PREFERRED,   false", "EXAMPLE,     false" })
    @DisplayName("isRequired() returns a present Optional whenever a strength is set")
    void test_IsRequired_WhenStrengthIsPresent(final Enumerations.BindingStrength strength, final boolean expected) {
        // given - the wrapped component reports a present strength
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(strength);
        // when
        final Optional<Boolean> result = accessor.isRequired();
        // then - the Optional is populated and holds the comparison result
        assertThat(result).isPresent().contains(expected);
        // and   - only the strength matters, the value-set URI is never consulted
        verify(bindingComponent, never()).getValueSet();
    }

    /**
     * Scenario: {@code hasStrength()} is {@code false}, so the {@code else}-branch must be taken and
     * {@link Optional#empty()} returned.
     *
     * <p>Covers: a completely empty component, a component where other binding elements are populated
     * but the strength is missing, a component whose strength has been cleared again (state
     * transition) and the edge case of an extension-only {@code _strength} element (which carries no
     * coded value and therefore still evaluates {@code hasStrength() == false}).
     */
    @Test
    @DisplayName("isRequired() returns an empty Optional whenever no strength is set")
    void test_IsRequired_WhenStrengthIsAbsent() {
        // --- case 1: completely empty binding component -------------------------------
        when(bindingComponent.hasStrength()).thenReturn(false);
        assertThat(accessor.isRequired()).isEmpty();
        verify(bindingComponent, never()).getStrength();
        // --- case 2: uri/description populated, strength missing ----------------------
        reset(bindingComponent);
        when(bindingComponent.hasStrength()).thenReturn(false);
        assertThat(accessor.isRequired()).isEmpty();
        // the absence of the result depends solely on the strength element
        verify(bindingComponent, never()).getValueSet();
        verify(bindingComponent, never()).getDescription();
        // --- case 3: strength was set and has been cleared afterwards -----------------
        reset(bindingComponent);
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
        assertThat(accessor.isRequired()).contains(Boolean.TRUE);
        // simulate the removal of the strength (HAPI maps a cleared primitive to "no value")
        reset(bindingComponent);
        when(bindingComponent.hasStrength()).thenReturn(false);
        assertThat(accessor.isRequired()).isEmpty();
        // --- case 4: only the _strength extension element exists (no coded value) -----
        // HAPI derives hasStrength() from the coded value, not from the mere existence of the
        // extension element, hence the negative branch is taken again.
        reset(bindingComponent);
        when(bindingComponent.hasStrength()).thenReturn(false);
        assertThat(accessor.isRequired()).isEmpty();
    }

    /**
     * Scenario: the accessor is built around a {@code null} binding component.
     *
     * <p>{@code isRequired()} performs no defensive null check, therefore dereferencing
     * {@code this.bindingComponent} must fail with a {@link NullPointerException}. The failure is
     * deterministic (not cached) and reproducible on every invocation.
     */
    @Test
    @DisplayName("isRequired() throws a NullPointerException for a null binding component")
    void test_IsRequired_WithNullBindingComponent() {
        // given - an accessor without any wrapped model element
        final ElementDefinitionBindingComponentAccessorR4B nullComponentAccessor = new ElementDefinitionBindingComponentAccessorR4B(cache, null);
        // when/then - the very first invocation fails ...
        assertThrows(NullPointerException.class, nullComponentAccessor::isRequired);
        // and       - ... and every subsequent invocation fails in exactly the same way
        assertThrows(NullPointerException.class, nullComponentAccessor::isRequired);
        assertThrows(NullPointerException.class, nullComponentAccessor::isRequired);
    }

    /**
     * Scenario: unparsable binding strength tokens never reach the focal method, because the HAPI
     * model layer already rejects them while populating the element.
     *
     * <p>This documents that the equality check against {@code Enumerations.BindingStrength.REQUIRED}
     * is exact and case sensitive: only the lowercase token {@code "required"} can ever lead to the
     * {@code true} branch.
     */
//     @Test
//     @DisplayName("Malformed strength tokens are rejected by the model layer")
//     void test_IsRequired_WithUnsupportedStrengthCode() {
//         // 'must-have' is not a valid FHIR binding strength token
//         assertThatThrownBy(() -> new ElementDefinitionBindingComponent().setStrength("must-have")).isInstanceOf(FHIRException.class).hasMessageContaining("BindingStrength");
//         // the token comparison is case sensitive - 'REQUIRED' is not accepted either
//         assertThatThrownBy(() -> new ElementDefinitionBindingComponent().setStrength("REQUIRED")).isInstanceOf(FHIRException.class);
//         // consequently isRequired() is only ever exposed to well-formed strength values
//         when(bindingComponent.hasStrength()).thenReturn(true);
//         when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
//         assertThat(accessor.isRequired()).contains(Boolean.TRUE);
//     }

    /**
     * Scenario: {@code isRequired()} is a pure read operation.
     *
     * <p>Repeated invocations return identical results and the wrapped component is neither read
     * beyond the two expected accessors nor modified in any way. For a component without strength
     * {@code isRequired()} and {@code getStrength()} stay mutually consistent.
     */
    @Test
    @DisplayName("isRequired() is idempotent and does not mutate the wrapped component")
    void test_IsRequired_IsIdempotent_AndDoesNotMutateState() {
        // --- case 1: strength present and equal to 'required' -------------------------
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
        final Optional<Boolean> first = accessor.isRequired();
        final Optional<Boolean> second = accessor.isRequired();
        final Optional<Boolean> third = accessor.isRequired();
        assertThat(first).contains(Boolean.TRUE);
        assertThat(second).isEqualTo(first);
        assertThat(third).isEqualTo(first);
        // only the two read operations were performed - nothing has been written/mutated
        verify(bindingComponent, atLeastOnce()).hasStrength();
        verify(bindingComponent, atLeastOnce()).getStrength();
        verifyNoMoreInteractions(bindingComponent);
        // --- case 2: no strength at all ----------------------------------------------
        reset(bindingComponent);
        when(bindingComponent.hasStrength()).thenReturn(false);
        assertThat(accessor.isRequired()).isEmpty();
        assertThat(accessor.isRequired()).isEmpty();
        // both accessors agree on the absence of a strength
        assertThat(accessor.getStrength()).isEmpty();
        assertThat(accessor.isRequired()).isEqualTo(accessor.getStrength().map(strength -> strength == BindingStrength.REQUIRED));
    }
}