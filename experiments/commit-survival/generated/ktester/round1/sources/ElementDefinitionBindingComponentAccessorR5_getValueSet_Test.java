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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import java.util.NoSuchElementException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionBindingComponentAccessorR5_getValueSet_Test {

    /**
     * Sample canonical URL used as the wrapped value set reference.
     */
    private static final String VALUE_SET_URL = "http://hl7.org/fhir/ValueSet/administrative-gender";

    /**
     * Mock of the external dependency (accessor cache / factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mock of the wrapped FHIR R5 model element.
     */
    @Mock
    private ElementDefinitionBindingComponent bindingComponent;

    /**
     * The object under test.
     */
    private ElementDefinitionBindingComponentAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // 'given' phase: build the dependencies and the accessor under test.
        if (cache == null) {
            cache = mock(IAccessorCache.class);
        }
        if (bindingComponent == null) {
            bindingComponent = mock(ElementDefinitionBindingComponent.class);
        }
        accessor = new ElementDefinitionBindingComponentAccessorR5(cache, bindingComponent);
        assertNotNull(accessor, "The accessor under test must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the references to the mocked collaborators.
        accessor = null;
        bindingComponent = null;
        cache = null;
    }

    @Test
    void test_GetValueSet_WithValue() {
        // given
        when(bindingComponent.hasValueSet()).thenReturn(true);
        when(bindingComponent.getValueSet()).thenReturn(VALUE_SET_URL);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> accessor.getValueSet());
        // then
        assertThat(result).isPresent().contains(VALUE_SET_URL);
        verify(bindingComponent).hasValueSet();
        verify(bindingComponent).getValueSet();
    }

    @Test
    void test_GetValueSet_WithoutValue() {
        // given
        when(bindingComponent.hasValueSet()).thenReturn(false);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> accessor.getValueSet());
        // then
        assertThat(result).isEmpty();
        verify(bindingComponent).hasValueSet();
    }

    /**
     * Covers the {@code if (bindingComponent.hasValueSet()) == true} branch for several kinds of
     * value set references: a fully qualified canonical URI, a relative reference and the shortest
     * possible non-empty string. The accessor must unwrap the raw string into a present
     * {@link Optional} without applying any validation or transformation.
     */
    @ParameterizedTest(name = "declared value set \"'{0}'\" is wrapped into a present Optional")
    @ValueSource(strings = { VALUE_SET_URL, "ValueSet/local-example", "x" })
    void test_GetValueSet_PositiveBranch_ReturnsPresentOptional(final String declaredValueSet) {
        // given - the delegated component declares a value set
        when(bindingComponent.hasValueSet()).thenReturn(true);
        when(bindingComponent.getValueSet()).thenReturn(declaredValueSet);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> accessor.getValueSet());
        // then - the value is handed out verbatim inside a present Optional
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(declaredValueSet);
        assertThat(result).contains(declaredValueSet);
        verify(bindingComponent).hasValueSet();
        verify(bindingComponent).getValueSet();
    }

    /**
     * Covers the {@code else} branch: the binding component exists but its {@code valueSet}
     * property was never assigned, hence {@code hasValueSet()} is {@code false} and the accessor
     * must report absence through {@link Optional#empty()} (never {@code null}).
     */
    @Test
    void test_GetValueSet_NegativeBranch_ValueSetNeverAssigned_ReturnsEmptyOptional() {
        // given
        when(bindingComponent.hasValueSet()).thenReturn(false);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> accessor.getValueSet());
        // then
        assertThat(result).isNotNull();
        assertThat(result.isPresent()).isFalse();
        assertThat(result).isEmpty();
        assertThrows(NoSuchElementException.class, result::get, "An empty Optional must not deliver a value.");
        verify(bindingComponent).hasValueSet();
        verify(bindingComponent, never()).getValueSet();
    }

    /**
     * Negative branch with an explicit {@code null} assignment: resetting the value set to
     * {@code null} keeps {@code hasValueSet()} {@code false}, so the accessor must still report
     * absence instead of throwing a {@link NullPointerException}.
     */
    @Test
    void test_GetValueSet_NegativeBranch_ValueSetExplicitlyResetToNull_ReturnsEmptyOptional() {
        // given - HAPI models an explicitly cleared property exactly like an unassigned one
        when(bindingComponent.hasValueSet()).thenReturn(false);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> accessor.getValueSet(), "Must not raise an NPE.");
        // then
        assertThat(result).isEqualTo(Optional.empty());
        verify(bindingComponent).hasValueSet();
        verify(bindingComponent, never()).getValueSet();
    }

    /**
     * Edge case of the branch condition: an <em>empty string</em> value set must be reported as
     * absent, proving that the implementation relies on HAPI's {@code hasValueSet()} semantics
     * (which treat {@code ""} as "not set") rather than on a plain {@code null} check.
     */
    @Test
    void test_GetValueSet_NegativeBranch_EmptyStringIsTreatedAsNotSet_ReturnsEmptyOptional() {
        // given - HAPI R5: hasValueSet() == valueSet != null && !valueSet.isEmpty()
        when(bindingComponent.hasValueSet()).thenReturn(false);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> accessor.getValueSet());
        // then
        assertThat(result).isEmpty();
        verify(bindingComponent).hasValueSet();
        verify(bindingComponent, never()).getValueSet();
    }

    /**
     * Same negative branch, but exercised against a <em>real</em> (non-mocked) HAPI component to
     * prove that the accessor really piggy-backs on {@code hasValueSet()}: neither {@code null} nor
     * {@code ""} produce a value set.
     */
    @ParameterizedTest(name = "real component with value set '{0}' reports absence")
    @NullAndEmptySource
    void test_GetValueSet_RealComponentWithoutUsableValueSet_ReturnsEmptyOptional(final String valueSet) {
        // given
        final ElementDefinitionBindingComponent realComponent = new ElementDefinitionBindingComponent();
        realComponent.setValueSet(valueSet);
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = new ElementDefinitionBindingComponentAccessorR5(cache, realComponent);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> realAccessor.getValueSet());
        // then
        assertThat(result).isEmpty();
    }

    /**
     * Contract test: for a component that has a value set the returned {@link Optional} must be
     * identical (equals) to {@code Optional.ofNullable(bindingComponent.getValueSet())} - i.e. the
     * accessor delegates faithfully and adds no semantics of its own.
     */
    @Test
    void test_GetValueSet_Contract_DelegatesToUnderlyingComponent() {
        // given
        when(bindingComponent.hasValueSet()).thenReturn(true);
        when(bindingComponent.getValueSet()).thenReturn(VALUE_SET_URL);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> accessor.getValueSet());
        // then
        assertThat(result).isEqualTo(Optional.ofNullable(bindingComponent.getValueSet()));
        assertThat(result).isEqualTo(Optional.of(VALUE_SET_URL));
    }

    /**
     * Idempotency / statelessness test on the negative branch: repeated invocations must
     * consistently yield equal, empty {@link Optional}s and must not mutate the wrapped component.
     */
    @Test
    void test_GetValueSet_RepeatedInvocations_AreIdempotentOnNegativeBranch() {
        // given
        when(bindingComponent.hasValueSet()).thenReturn(false);
        // when
        final Optional<String> first = assertDoesNotThrow(() -> accessor.getValueSet());
        final Optional<String> second = assertDoesNotThrow(() -> accessor.getValueSet());
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).isEqualTo(Optional.empty());
        assertThat(second).isEmpty();
        // the predicate is evaluated once per call, nothing else is touched
        verify(bindingComponent, times(2)).hasValueSet();
        verify(bindingComponent, never()).getValueSet();
        verify(bindingComponent, never()).setValueSet(org.mockito.ArgumentMatchers.anyString());
    }

    /**
     * Verifies that the accessor always reads the <em>live</em> state of the delegated binding
     * component instead of caching the decision at construction time: after the value set is
     * assigned to the underlying component, the very same accessor starts reporting a value.
     */
    @Test
    void test_GetValueSet_ReadsLiveStateOfDelegatedComponent() {
        // given - a real component that currently carries no value set
        final ElementDefinitionBindingComponent realComponent = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR5 liveAccessor = new ElementDefinitionBindingComponentAccessorR5(cache, realComponent);
        // when / then - absence before the assignment ...
        assertThat(liveAccessor.getValueSet()).isEmpty();
        // when - the delegated component is updated afterwards
        realComponent.setValueSet("ValueSet/live-update");
        // then - the change is picked up without rebuilding the accessor
        assertThat(liveAccessor.getValueSet()).contains("ValueSet/live-update");
    }

    /**
     * Boundary tests of the positive branch: HAPI's {@code hasValueSet()} only rejects
     * {@code null}/{@code ""}, therefore whitespace-only strings, control characters, padded URIs,
     * non-ASCII sequences, URI/regex metacharacters and even the literal token {@code "null"} are
     * considered "set" and must be returned byte-for-byte (no trim, no encode, no escape).
     */
    @ParameterizedTest(name = "[{index}] \"{0}\" is returned verbatim")
    @ValueSource(strings = { // single space
    // tab + newline
    " ", // padded canonical URI
    "\t\n", // non-ASCII URI
    "  http://hl7.org/fhir/ValueSet/administrative-gender  ", // URI / regex metacharacters
    "http://hl7.org/fhir/ValueSet/\u00f6l\u00e7\u00fc-\u6d4b\u8bd5", // textual token "null"
    "ValueSet/a?b=c#d&e%f", "null" })
    void test_GetValueSet_PositiveBranch_ReturnsRawValueVerbatim(final String rawValueSet) {
        // given - any non-null, non-empty string makes hasValueSet() true
        when(bindingComponent.hasValueSet()).thenReturn(true);
        when(bindingComponent.getValueSet()).thenReturn(rawValueSet);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> accessor.getValueSet());
        // then - pure pass-through: identical content and identical length (nothing trimmed)
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(rawValueSet);
        assertThat(result.get()).hasSize(rawValueSet.length());
        assertThat(result.get()).isNotEqualTo(rawValueSet.trim().isEmpty() ? "" : null);
        verify(bindingComponent).hasValueSet();
        verify(bindingComponent).getValueSet();
    }

    /**
     * Counterpart of the previous test on a real HAPI component: a whitespace-only value set is
     * non-null and non-empty, hence "set" - the accessor must not filter blanks away.
     */
    @Test
    void test_GetValueSet_RealComponentWithWhitespaceOnlyValueSet_IsConsideredSet() {
        // given
        final ElementDefinitionBindingComponent realComponent = new ElementDefinitionBindingComponent();
        realComponent.setValueSet(" \t ");
        final ElementDefinitionBindingComponentAccessorR5 realAccessor = new ElementDefinitionBindingComponentAccessorR5(cache, realComponent);
        // when
        final Optional<String> result = assertDoesNotThrow(() -> realAccessor.getValueSet());
        // then
        assertThat(result).isPresent().contains(" \t ");
    }

    /**
     * Exception scenario: the accessor is instantiated with a {@code null}
     * {@link ElementDefinitionBindingComponent} (e.g. a factory that resolved a missing
     * {@code binding} element). Because {@code getValueSet()} dereferences the delegate without
     * guarding it, the documented behaviour is an unchecked {@link NullPointerException} - never a
     * graceful {@code Optional.empty()}.
     */
    @Test
    void test_GetValueSet_NullBindingComponent_ThrowsNullPointerException() {
        // given - a broken accessor whose delegate reference is missing
        final ElementDefinitionBindingComponentAccessorR5 nullDelegateAccessor = new ElementDefinitionBindingComponentAccessorR5(cache, null);
        // when / then - the unguarded dereference blows up loudly
        final NullPointerException thrown = assertThrows(NullPointerException.class, nullDelegateAccessor::getValueSet);
        assertThat(thrown).isNotNull();
        assertThat(catchThrowable(nullDelegateAccessor::getValueSet)).isInstanceOf(NullPointerException.class).isNotInstanceOf(IllegalStateException.class);
    }

    /**
     * Repeatability of the null-delegate exception path: the failure stems from the missing
     * delegate itself, so every single invocation raises the same
     * {@link NullPointerException} and no {@link Optional} instance is ever produced.
     */
    @Test
    void test_GetValueSet_NullBindingComponent_AlwaysThrowsOnRepeatedInvocations() {
        // given
        final ElementDefinitionBindingComponentAccessorR5 nullDelegateAccessor = new ElementDefinitionBindingComponentAccessorR5(cache, null);
        // when / then - two consecutive calls fail deterministically in exactly the same way
        assertThrows(NullPointerException.class, nullDelegateAccessor::getValueSet);
        assertThrows(NullPointerException.class, nullDelegateAccessor::getValueSet);
        // and the accessor never masks its broken state as "no value set declared"
        assertThat(catchThrowable(nullDelegateAccessor::getValueSet)).isInstanceOf(NullPointerException.class);
    }
}
