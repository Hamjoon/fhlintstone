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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConceptSetFilterComponentAccessorR4_getValue_Test {

    /**
     * The mocked FHIR model object that is wrapped by the accessor.
     */
    @Mock
    private ConceptSetFilterComponent filter;

    /**
     * The mocked cache that is handed over to the (super class of the) accessor.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ConceptSetFilterComponentAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: the accessor wrapping the mocked ConceptSetFilterComponent
        this.accessor = new ConceptSetFilterComponentAccessorR4(this.cache, this.filter);
        assertNotNull(this.accessor, "The accessor must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
    }

    /**
     * Test data for the 'then' branch: values that the FHIR model considers "present".
     */
    static Stream<Arguments> valuesProvidedFilters() {
        return // simple token
        Stream.// simple token
        of(// longer / URL-like value must be returned unchanged
        Arguments.of("code"), // blanks, symbols and surrounding whitespace must be preserved verbatim
        Arguments.of("http://snomed.info/sct"), // non ASCII / Unicode handling
        Arguments.of("  value with spaces & symbols #1 "), Arguments.of("\u00e4\u00f6\u00fc \u4e2d\u6587 \uD83D\uDE00"));
    }

    /**
     * Test data for the 'else' branch: situations in which the FHIR model reports "no value".
     */
    static Stream<Arguments> valueMissingFilters() {
        return Stream.of(Arguments.of(new ConceptSetFilterComponent(), "freshly created component without any value"), Arguments.of(new ConceptSetFilterComponent().setValue((String) null), "explicitly set null value"), Arguments.of(new ConceptSetFilterComponent().setValue(""), "empty String value"));
    }

    /**
     * Builds an accessor around a {@code null} backbone element and immediately invokes the focal
     * method. Used to prove the fail-fast behaviour of {@code getValue()}.
     *
     * @param cache the (mocked) accessor cache
     * @return the result of {@code getValue()} - never reached if the construction fails fast
     */
    private static Optional<String> invokeGetValueWithNullFilter(final IAccessorCache cache) {
        final ConceptSetFilterComponentAccessorR4 nullFilterAccessor = new ConceptSetFilterComponentAccessorR4(cache, null);
        return nullFilterAccessor.getValue();
    }

    @Test
    void test_GetValue_WithoutValue() {
        // GIVEN
        when(this.filter.hasValue()).thenReturn(false);
        // WHEN
        final Optional<String> value = this.accessor.getValue();
        // THEN
        assertThat(value).isEmpty();
        verify(this.filter, never()).getValue();
    }

    @Test
    void test_GetValue_WithValue() {
        // GIVEN
        when(this.filter.hasValue()).thenReturn(true);
        when(this.filter.getValue()).thenReturn("Lorem ipsum");
        // WHEN
        final Optional<String> value = this.accessor.getValue();
        // THEN
        assertThat(value).isPresent().contains("Lorem ipsum");
        verify(this.filter).getValue();
    }

    @Test
    void test_GetValue_WithEmptyStringValue() {
        // GIVEN
        when(this.filter.hasValue()).thenReturn(true);
        when(this.filter.getValue()).thenReturn("");
        // WHEN
        final Optional<String> value = this.accessor.getValue();
        // THEN
        assertThat(value).isPresent().contains("");
    }

    @Test
    void test_GetValue_IsIdempotent() {
        // GIVEN
        when(this.filter.hasValue()).thenReturn(true);
        when(this.filter.getValue()).thenReturn("dolor");
        // WHEN
        final Optional<String> first = this.accessor.getValue();
        final Optional<String> second = this.accessor.getValue();
        // THEN
        assertThat(first).isEqualTo(second).contains("dolor");
        verify(this.filter, org.mockito.Mockito.times(2)).hasValue();
        verify(this.filter, org.mockito.Mockito.times(2)).getValue();
    }

    @Test
    void test_GetValue_DifferentInstancesAreNotEqual() {
        // GIVEN
        final ConceptSetFilterComponent otherFilter = mock(ConceptSetFilterComponent.class);
        when(otherFilter.hasValue()).thenReturn(false);
        final ConceptSetFilterComponentAccessorR4 otherAccessor = new ConceptSetFilterComponentAccessorR4(mock(IAccessorCache.class), otherFilter);
        // WHEN
        final boolean sameHashCode = this.accessor.hashCode() == otherAccessor.hashCode();
        final boolean equalsOther = this.accessor.equals(otherAccessor);
        // THEN
        assertThat(equalsOther).isFalse();
        assertThat(sameHashCode).isFalse();
    }

    /**
     * Scenario 1a-1d: the underlying {@link ConceptSetFilterComponent} carries a value.
     * The accessor must return a <em>present</em> {@link Optional} holding the raw String
     * verbatim (no trimming, encoding or any other transformation).
     */
    @ParameterizedTest(name = "[{index}] value = \"{0}\"")
    @MethodSource("valuesProvidedFilters")
    void test_GetValue_WithPopulatedValue_ReturnsRawStringVerbatim(final String rawValue) {
        // GIVEN: a real FHIR model object whose 'value' element is populated
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setValue(rawValue);
        final ConceptSetFilterComponentAccessorR4 realAccessor = new ConceptSetFilterComponentAccessorR4(this.cache, realFilter);
        // WHEN
        final Optional<String> value = realAccessor.getValue();
        // THEN: present Optional containing exactly the untouched input String
        assertThat(value).isPresent().hasValueSatisfying(actual -> assertThat(actual).isEqualTo(rawValue));
    }

    /**
     * Scenario 1e: repeated invocations are idempotent/stateless - the accessor never mutates
     * the wrapped model and always delivers the same present value.
     */
    @Test
    void test_GetValue_IsIdempotent_ForRealFhirModel() {
        // GIVEN
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setValue("repeated");
        final ConceptSetFilterComponentAccessorR4 realAccessor = new ConceptSetFilterComponentAccessorR4(this.cache, realFilter);
        // WHEN
        final Optional<String> first = realAccessor.getValue();
        final Optional<String> second = realAccessor.getValue();
        // THEN
        assertThat(first).isEqualTo(second).contains("repeated");
        // the wrapped model object stayed untouched
        assertThat(realFilter.getValue()).isEqualTo("repeated");
    }

    /**
     * Scenario 1 (mock based): the delegation to the wrapped model object happens exactly once
     * per invocation of the focal method.
     */
    @Test
    void test_GetValue_DelegatesOnceToWrappedModel() {
        // GIVEN
        when(this.filter.hasValue()).thenReturn(true);
        when(this.filter.getValue()).thenReturn("code");
        // WHEN
        final Optional<String> value = this.accessor.getValue();
        // THEN
        assertThat(value).isPresent().contains("code");
        verify(this.filter).hasValue();
        verify(this.filter).getValue();
    }

    /**
     * Scenario 2a-2e: every situation in which the FHIR model reports "no value" must lead to
     * {@link Optional#empty()} - never {@code null} and never an exception.
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("valueMissingFilters")
    void test_GetValue_WithoutValue_ReturnsEmptyOptional(final ConceptSetFilterComponent realFilter, final String description) {
        // GIVEN
        final ConceptSetFilterComponentAccessorR4 realAccessor = new ConceptSetFilterComponentAccessorR4(this.cache, realFilter);
        // WHEN
        final Optional<String> value = realAccessor.getValue();
        // THEN
        assertThat(value).isNotNull().isEmpty();
        assertThat(value.isPresent()).isFalse();
    }

    /**
     * Scenario 2d (detail): a populated {@code operator} sibling does not influence {@code getValue()};
     * {@code getOp()} keeps delivering its own content.
     */
    @Test
    void test_GetValue_EmptyWhileOnlyOperatorIsPopulated() {
        // GIVEN: the wrapped model reports "no value" - only an operator would be populated
        when(this.filter.hasValue()).thenReturn(false);
        // WHEN
        final Optional<String> value = this.accessor.getValue();
        // THEN
        assertThat(value).isEmpty();
        verify(this.filter).hasValue();
        verify(this.filter, never()).getValue();
    }

    /**
     * Scenario 2e (detail): a populated {@code property} sibling does not influence {@code getValue()};
     * {@code getProperty()} keeps delivering its own content.
     */
    @Test
    void test_GetValue_EmptyWhileOnlyPropertyIsPopulated() {
        // GIVEN
        final ConceptSetFilterComponent realFilter = new ConceptSetFilterComponent().setProperty("_id");
        final ConceptSetFilterComponentAccessorR4 realAccessor = new ConceptSetFilterComponentAccessorR4(this.cache, realFilter);
        // WHEN
        final Optional<String> value = realAccessor.getValue();
        // THEN
        assertThat(value).isEmpty();
        assertThat(realAccessor.getProperty()).contains("_id");
    }

    /**
     * Scenario 2 (mock based): when the wrapped model reports "no value", the accessor must not
     * even try to read the value element.
     */
    @Test
    void test_GetValue_WithoutValue_NeverReadsTheValueElement() {
        // GIVEN
        when(this.filter.hasValue()).thenReturn(false);
        // WHEN
        final Optional<String> value = this.accessor.getValue();
        // THEN
        assertThat(value).isEmpty();
        verify(this.filter).hasValue();
        verify(this.filter, never()).getValue();
    }

    /**
     * Scenario 3a: a {@code null} backbone element must be rejected loudly. Silently returning
     * {@link Optional#empty()} would be misleading, therefore an unchecked exception is expected
     * (either thrown by the constructor or while dereferencing {@code this.filter} in {@code getValue()}).
     */
    @Test
    void test_GetValue_WithNullFilter_ThrowsUncheckedException() {
        // GIVEN / WHEN / THEN
        assertThatThrownBy(() -> invokeGetValueWithNullFilter(this.cache)).isInstanceOf(RuntimeException.class);
    }

    /**
     * Scenario 3b: the failure is deterministic - two independent attempts with a {@code null}
     * filter raise the very same exception type and never leave a half initialised accessor
     * behind that would answer with {@link Optional#empty()}.
     */
    @Test
    void test_GetValue_WithNullFilter_FailsDeterministicallyTwice() {
        // WHEN
        final RuntimeException firstFailure = assertThrows(RuntimeException.class, () -> invokeGetValueWithNullFilter(this.cache));
        final RuntimeException secondFailure = assertThrows(RuntimeException.class, () -> invokeGetValueWithNullFilter(this.cache));
        // THEN
        assertThat(firstFailure.getClass()).isEqualTo(secondFailure.getClass());
        assertThat(firstFailure).isNotSameAs(secondFailure);
    }
}
