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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.hl7.fhir.r5.model.Enumerations;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionBindingComponentAccessorR5_isRequired_Test {

    /**
     * Shared (mocked) dependency of the accessor under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR R5 model element (external resource).
     */
    @Mock
    private ElementDefinitionBindingComponent bindingComponent;

    /**
     * The accessor instance under test.
     */
    private ElementDefinitionBindingComponentAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only passed through to the super class, so a
        // simple mock is sufficient - no external resources are required.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        accessor = new ElementDefinitionBindingComponentAccessorR5(cache, bindingComponent);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    private static void assertThatContainsTrue(final Optional<Boolean> result) {
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertTrue(result.get().booleanValue());
    }

    private static void assertThatContainsFalse(final Optional<Boolean> result) {
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertFalse(result.get().booleanValue());
    }

    /**
     * Creates an accessor instance that wraps a real (unmocked) FHIR R5 binding component.
     *
     * @param component the wrapped model element
     * @return a new accessor under test
     */
    private static ElementDefinitionBindingComponentAccessorR5 accessorFor(final ElementDefinitionBindingComponent component) {
        return new ElementDefinitionBindingComponentAccessorR5(cache, component);
    }

    /**
     * Creates an accessor instance that wraps {@code null} - used for the exception scenarios.
     *
     * @return a broken accessor under test
     */
    private ElementDefinitionBindingComponentAccessorR5 newAccessorWithNullComponent() {
        return new ElementDefinitionBindingComponentAccessorR5(cache, null);
    }

    @ParameterizedTest
    @EnumSource(value = org.hl7.fhir.r5.model.Enumerations.BindingStrength.class)
    void test_IsRequired_WithStrength(org.hl7.fhir.r5.model.Enumerations.BindingStrength modelStrength) {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(modelStrength);
        // when
        final Optional<Boolean> result = accessor.isRequired();
        // then
        assertNotNull(result, "isRequired() must never return null.");
        assertTrue(result.isPresent(), "A present strength must yield a value.");
        assertEquals(modelStrength == org.hl7.fhir.r5.model.Enumerations.BindingStrength.REQUIRED, result.get().booleanValue());
        verify(bindingComponent).hasStrength();
    }

    @Test
    void test_IsRequired_ReturnsTrueForRequired() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(org.hl7.fhir.r5.model.Enumerations.BindingStrength.REQUIRED);
        // when
        final Optional<Boolean> result = accessor.isRequired();
        // then
        assertThatContainsTrue(result);
    }

    @Test
    void test_IsRequired_ReturnsFalseForExtensible() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(org.hl7.fhir.r5.model.Enumerations.BindingStrength.EXTENSIBLE);
        // when
        final Optional<Boolean> result = accessor.isRequired();
        // then
        assertThatContainsFalse(result);
    }

    @Test
    void test_IsRequired_ReturnsFalseForPreferred() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(org.hl7.fhir.r5.model.Enumerations.BindingStrength.PREFERRED);
        // when
        final Optional<Boolean> result = accessor.isRequired();
        // then
        assertThatContainsFalse(result);
    }

    @Test
    void test_IsRequired_ReturnsFalseForExample() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(org.hl7.fhir.r5.model.Enumerations.BindingStrength.EXAMPLE);
        // when
        final Optional<Boolean> result = accessor.isRequired();
        // then
        assertThatContainsFalse(result);
    }

    @Test
    void test_IsRequired_WithoutStrength() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(false);
        // when
        final Optional<Boolean> result = accessor.isRequired();
        // then
        assertNotNull(result, "isRequired() must never return null.");
        assertFalse(result.isPresent(), "Without a strength the result must be empty.");
        verify(bindingComponent).hasStrength();
        verify(bindingComponent, never()).getStrength();
    }

    /**
     * Same scenario as above, but driven by a <em>real</em> (unmocked) FHIR R5 model element to
     * prove that the accessor works with the actual HAPI type and not only with a stub.
     */
    @ParameterizedTest
    @EnumSource(value = Enumerations.BindingStrength.class)
    void test_IsRequired_RealComponent_WithStrength(final Enumerations.BindingStrength strength) {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(strength);
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = accessorFor(component);
        // when
        final Optional<Boolean> result = realAccessor.isRequired();
        // then
        assertNotNull(result, "isRequired() must never return null.");
        assertTrue(result.isPresent(), "A present strength must yield a value.");
        assertEquals(strength == Enumerations.BindingStrength.REQUIRED, result.get().booleanValue());
    }

    /**
     * Every strength value that is <em>not</em> the compared one must be reported as
     * {@code Optional.of(Boolean.FALSE)} - the comparison is exhaustive.
     */
    @ParameterizedTest
    @EnumSource(value = Enumerations.BindingStrength.class, names = { "REQUIRED" }, mode = EnumSource.Mode.EXCLUDE)
    void test_IsRequired_RealComponent_WithNonRequiredStrength(final Enumerations.BindingStrength strength) {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(strength);
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = accessorFor(component);
        // when
        final Optional<Boolean> result = realAccessor.isRequired();
        // then
        assertThatContainsFalse(result);
    }

    /**
     * Real component that only carries a value set URI but no strength at all.
     */
    @Test
    void test_IsRequired_RealComponent_OnlyValueSetNoStrength() {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = accessorFor(component);
        // when
        final Optional<Boolean> result = realAccessor.isRequired();
        // then - ELSE branch: nothing can be determined
        assertNotNull(result, "isRequired() must never return null.");
        assertFalse(result.isPresent(), "Without a strength the result must be empty.");
    }

    /**
     * Completely uninitialized component - must not raise any exception.
     */
    @Test
    void test_IsRequired_RealComponent_CompletelyUninitialized() {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = accessorFor(component);
        // when
        final Optional<Boolean> result = realAccessor.isRequired();
        // then
        assertNotNull(result, "isRequired() must never return null.");
        assertFalse(result.isPresent(), "An empty component must yield an empty Optional.");
    }

    /**
     * The accessor reads the live state of the wrapped component.
     */
    @Test
    void test_IsRequired_StrengthAddedAfterFirstCall() {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = accessorFor(component);
        // when - no strength yet
        final Optional<Boolean> before = realAccessor.isRequired();
        // and - strength is attached afterwards
        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        final Optional<Boolean> after = realAccessor.isRequired();
        // then
        assertFalse(before.isPresent(), "Without a strength the result must be empty.");
        assertThatContainsTrue(after);
    }

    /**
     * Changing the strength switches the boolean payload, the Optional stays present.
     */
    @Test
    void test_IsRequired_StrengthChangedFromRequiredToExtensible() {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = accessorFor(component);
        assertThatContainsTrue(realAccessor.isRequired());
        // when
        component.setStrength(Enumerations.BindingStrength.EXTENSIBLE);
        final Optional<Boolean> result = realAccessor.isRequired();
        // then
        assertThatContainsFalse(result);
    }

    /**
     * Idempotency: repeated calls on an unchanged component return equal, non-null values.
     */
    @Test
    void test_IsRequired_RepeatedInvocationIsIdempotent() {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = accessorFor(component);
        // when
        final Optional<Boolean> first = realAccessor.isRequired();
        final Optional<Boolean> second = realAccessor.isRequired();
        // then
        assertNotNull(first, "isRequired() must never return null.");
        assertNotNull(second, "isRequired() must never return null.");
        assertEquals(first, second, "Repeated calls must return the same result.");
        assertThatContainsTrue(first);
    }

    /**
     * Cross-check: {@code isRequired()} must be present exactly when {@code getStrength()} reports
     * a value, and must be {@code true} only for the compared strength.
     */
    @ParameterizedTest
    @EnumSource(value = Enumerations.BindingStrength.class)
    void test_IsRequired_ConsistentWithGetStrength(final Enumerations.BindingStrength strength) {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(strength);
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = accessorFor(component);
        // when
        final Optional<Boolean> required = realAccessor.isRequired();
        final Optional<?> strengthValue = realAccessor.getStrength();
        // then
        assertNotNull(required, "isRequired() must never return null.");
        assertEquals(strengthValue.isPresent(), required.isPresent(), "Presence of the strength and presence of the boolean result must match.");
        assertEquals(strength == Enumerations.BindingStrength.REQUIRED, required.get().booleanValue());
    }

    /**
     * Absence of a strength leads to an empty Optional in both accessor methods.
     */
    @Test
    void test_IsRequired_ConsistentWithGetStrength_WithoutStrength() {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = accessorFor(component);
        // when
        final Optional<Boolean> required = realAccessor.isRequired();
        final Optional<?> strengthValue = realAccessor.getStrength();
        // then
        assertFalse(strengthValue.isPresent(), "getStrength() must be empty without a strength.");
        assertFalse(required.isPresent(), "isRequired() must be empty without a strength.");
    }

    /**
     * The strength element exists structurally ({@code hasStrength() == true}) but resolves to
     * {@code null} (e.g. an {@code Enumeration} without a code, or only a system URI). The
     * comparison fails, therefore {@code Optional.of(false)} - <em>not</em> an empty Optional -
     * must be returned.
     */
    @Test
    void test_IsRequired_StrengthElementPresentWithoutValue() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn((Enumerations.BindingStrength) null);
        // when
        final Optional<Boolean> result = accessor.isRequired();
        // then
        assertThatContainsFalse(result);
        verify(bindingComponent).hasStrength();
    }

    /**
     * Same as above, simulated for an {@code Enumeration} that only carries a system URI.
     */
    @Test
    void test_IsRequired_StrengthElementWithSystemOnly() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn((Enumerations.BindingStrength) null);
        // when
        final Optional<Boolean> result = accessor.isRequired();
        // then - a null strength value is compared safely, no NPE, no empty Optional
        assertThatContainsFalse(result);
    }

    /**
     * Boundary between the ELSE branch and the parse-exception branch: an empty strength code
     * makes the element empty, so the result is an empty Optional and no exception is raised.
     */
    @Test
    void test_IsRequired_StrengthElementWithEmptyCode() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(false);
        // when
        final Optional<Boolean> result = accessor.isRequired();
        // then
        assertNotNull(result, "isRequired() must never return null.");
        assertFalse(result.isPresent(), "An empty strength code must be treated as 'no strength'.");
        verify(bindingComponent, never()).getStrength();
    }

    /**
     * Negative control for the parse-failure path: a pre-resolved enum value short-circuits the
     * code parsing, so no exception can occur and {@code TRUE} is reported.
     */
    @Test
    void test_IsRequired_PreResolvedStrengthShortCircuitsCodeParsing() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(Enumerations.BindingStrength.REQUIRED);
        // when
        final Optional<Boolean> result = accessor.isRequired();
        // then
        assertThatContainsTrue(result);
    }

    /**
     * If the wrapped component fails while resolving the strength value (in production HAPI's
     * {@code BindingStrengthEnumFactory} raises an error for unknown codes such as
     * {@code "invalid-strength"}, {@code "REQUIRED"} or {@code "mandatory"}, and a missing enum
     * factory breaks the value resolution as well), the failure must bubble up unchanged - it must
     * neither be swallowed into {@code Optional.empty()} nor converted into {@code Optional.of(false)}.
     */
    @Test
    void test_IsRequired_StrengthResolutionFailureIsPropagated() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenThrow(new RuntimeException("Unknown binding-strength code 'invalid-strength'"));
        // when
        final RuntimeException thrown = assertThrows(RuntimeException.class, () -> accessor.isRequired());
        // then
        assertNotNull(thrown, "The underlying failure must be propagated.");
        assertNotNull(thrown.getMessage(), "The original failure message must be preserved.");
        verify(bindingComponent).hasStrength();
    }

    /**
     * The method performs no null guard on the wrapped component, therefore a null component must
     * surface as an uncaught {@link NullPointerException} at the {@code hasStrength()} call.
     */
    @Test
    void test_IsRequired_NullBindingComponent_ThrowsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> newAccessorWithNullComponent().isRequired());
    }

    /**
     * The failure is deterministic and repeatable - no empty Optional is silently returned.
     */
    @Test
    void test_IsRequired_NullBindingComponent_FailureIsRepeatable() {
        // when / then - two independent invocations fail in exactly the same way
        assertThrows(NullPointerException.class, () -> newAccessorWithNullComponent().isRequired());
        assertThrows(NullPointerException.class, () -> newAccessorWithNullComponent().isRequired());
    }

    /**
     * Exception type contract: no matter whether a sibling accessor is invoked first,
     * {@code isRequired()} throws the very same {@link NullPointerException} (and not an
     * {@code IllegalArgumentException}, {@code ClassCastException} or
     * {@code NoSuchElementException}).
     */
    @Test
    void test_IsRequired_NullBindingComponent_SameFailureAsSiblingAccessors() {
        // when / then
        assertThrows(NullPointerException.class, () -> {
            final ElementDefinitionBindingComponentAccessorR5 nullAccessor = newAccessorWithNullComponent();
            try {
                nullAccessor.getValueSet();
            } catch (final RuntimeException ignored) {
                // a sibling accessor may fail earlier - not part of this contract
            }
            try {
                nullAccessor.getStrength();
            } catch (final RuntimeException ignored) {
                // ditto
            }
            nullAccessor.isRequired();
        });
    }

    /**
     * Explicitly detaching the strength element switches the method back to the ELSE branch.
     */
    @Test
    void test_IsRequired_StrengthElementDetachedAgain() {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = accessorFor(component);
        assertThatContainsTrue(realAccessor.isRequired());
        // when
        component.setStrengthElement(null);
        final Optional<Boolean> result = realAccessor.isRequired();
        // then
        assertNotNull(result, "isRequired() must never return null.");
        assertFalse(result.isPresent(), "A detached strength element must yield an empty Optional.");
    }

    /**
     * "Strength reset to null" (empty Optional) must not be conflated with "strength present but
     * value-less" ({@code Optional.of(false)}).
     */
    @Test
    void test_IsRequired_StrengthResetToNull() {
        // given
        final ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setStrength(Enumerations.BindingStrength.REQUIRED);
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = accessorFor(component);
        // when
        component.setStrength(null);
        final Optional<Boolean> result = realAccessor.isRequired();
        // then
        assertNotNull(result, "isRequired() must never return null.");
        assertFalse(result.isPresent(), "Resetting the strength must yield an empty Optional.");
    }
}
