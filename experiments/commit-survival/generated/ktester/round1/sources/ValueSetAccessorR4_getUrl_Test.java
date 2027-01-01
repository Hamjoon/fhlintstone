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
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ValueSetAccessorR4_getUrl_Test {

    /**
     * The mocked external resource wrapped by the accessor.
     */
    private ValueSet wrapped;

    /**
     * The mocked dependency (accessor cache / factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ValueSetAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // given: a wrapped ValueSet and a mocked accessor cache
        this.wrapped = mock(ValueSet.class);
        this.accessor = new ValueSetAccessorR4(this.cache, this.wrapped);
        assertNotNull(this.accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.wrapped = null;
    }

    /**
     * Builds a dedicated accessor around a <em>real</em> {@link ValueSet} instance. Used whenever the
     * behaviour of {@link ValueSet#hasUrl()} shall be exercised with genuine HAPI semantics instead of
     * stubbed ones.
     *
     * @param valueSet the resource to wrap (never {@code null})
     * @return a freshly created accessor
     */
    private ValueSetAccessorR4 accessorWrapping(final ValueSet valueSet) {
        final ValueSetAccessorR4 target = new ValueSetAccessorR4(this.cache, valueSet);
        assertNotNull(target);
        return target;
    }

    /**
     * Emulates a {@code null} delegate reference. The private {@code valueSet} field cannot be reached
     * directly, hence reflection is used to force it to {@code null} (the field is non-final-static,
     * therefore writable after {@code setAccessible(true)}).
     *
     * @param target the accessor whose delegate shall be nulled
     * @throws Exception if the field cannot be accessed
     */
    private static void nullifyWrappedValueSet(final ValueSetAccessorR4 target) throws Exception {
        final Field field = ValueSetAccessorR4.class.getDeclaredField("valueSet");
        field.setAccessible(true);
        field.set(target, null);
    }

    /**
     * Test data provider for {@link #test_GetUrl_WhenUrlElementCarriesNoValue_ReturnsEmptyOptional(String, ValueSet)}.
     */
//     static Stream<Arguments> provideValueSetWithUrlElementWithoutValue() {
//         // element object exists, but only holds an extension (no value)
//         final StringType onlyExtension = new StringType();
//         onlyExtension.addExtension(new Extension("http://example.org/fhir/StructureDefinition/example-extension"));
//         return Stream.of(Arguments.of("url element allocated but value == null", new ValueSet().setUrlElement(new StringType())), Arguments.of("url element holding only an extension", new ValueSet().setUrlElement(onlyExtension)));
//     }

    @Test
    void test_GetUrl_WithoutValue() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(false);
        // when
        final Optional<String> actual = this.accessor.getUrl();
        // then
        assertThat(actual).isEmpty();
    }

    @Test
    void test_GetUrl_WithValue() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(true);
        when(this.wrapped.getUrl()).thenReturn("http://example.com/ValueSet/test");
        // when
        final Optional<String> actual = this.accessor.getUrl();
        // then
        assertThat(actual).isPresent().contains("http://example.com/ValueSet/test");
    }

    /**
     * Happy path: the underlying {@link ValueSet} owns a non-empty {@code url} element, therefore the
     * {@code if (this.valueSet.hasUrl())} branch is taken and the URL is wrapped into a present
     * {@link Optional}.
     */
    @Test
    void test_GetUrl_WhenUrlIsPopulated_ReturnsPresentOptional() {
        // given
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl("http://example.org/fhir/ValueSet/test-vs");
        final ValueSetAccessorR4 target = accessorWrapping(valueSet);
        // when
        final Optional<String> actual = target.getUrl();
        // then
        assertThat(actual).isPresent();
        assertThat(actual.get()).isEqualTo("http://example.org/fhir/ValueSet/test-vs");
    }

    /**
     * A complex canonical URI (fragment, query parameters, OID based identifier) is passed through
     * byte-for-byte identical - no trimming, encoding or rewriting occurs.
     */
    @Test
    void test_GetUrl_WhenUrlIsAComplexCanonicalUri_ReturnsIdenticalValue() {
        // given
        final String complexUrl = "http://tx.fhir.org/r4/ValueSet/urn:oid:2.16.724.0.7.10#fragment?sys=abc&ver=1.0";
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl(complexUrl);
        final ValueSetAccessorR4 target = accessorWrapping(valueSet);
        // when
        final Optional<String> actual = target.getUrl();
        // then
        assertThat(actual).isPresent().contains(complexUrl);
    }

    /**
     * The accessor always reflects the <em>current</em> state of the wrapped resource: after the URL was
     * overwritten, the latest value is returned (no stale/cached value).
     */
    @Test
    void test_GetUrl_WhenUrlWasOverwritten_ReturnsLatestValue() {
        // given
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl("http://example.org/a");
        valueSet.setUrl("http://example.org/b");
        final ValueSetAccessorR4 target = accessorWrapping(valueSet);
        // when
        final Optional<String> actual = target.getUrl();
        // then
        assertThat(actual).isPresent().contains("http://example.org/b");
    }

    /**
     * Covers the 'else' branch: a brand new {@link ValueSet} where only other elements are populated and
     * {@code url} is never assigned. An empty {@link Optional} must be returned (no {@code null}).
     */
    @Test
    void test_GetUrl_WhenUrlIsNeverAssigned_ReturnsEmptyOptional() {
        // given
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("Empty VS");
        final ValueSetAccessorR4 target = accessorWrapping(valueSet);
        // when
        final Optional<String> actual = target.getUrl();
        // then
        assertThat(actual).isNotNull().isEmpty();
        assertThat(actual.isPresent()).isFalse();
    }

    /**
     * After a previous assignment the URL is removed again via {@code setUrl(null)}: the previously
     * stored value must not be returned anymore.
     */
    @Test
    void test_GetUrl_WhenUrlIsResetToNull_ReturnsEmptyOptional() {
        // given
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl("http://example.org/temp");
        valueSet.setUrl(null);
        final ValueSetAccessorR4 target = accessorWrapping(valueSet);
        // when
        final Optional<String> actual = target.getUrl();
        // then
        assertThat(actual).isEmpty();
    }

    /**
     * Boundary case: HAPI R4's {@code hasUrl()} treats an empty string as absent, therefore the
     * 'else'-branch is executed although the {@code url} field is technically assigned.
     */
    @Test
    void test_GetUrl_WhenUrlIsEmptyString_ReturnsEmptyOptional() {
        // given
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl("");
        final ValueSetAccessorR4 target = accessorWrapping(valueSet);
        // when
        final Optional<String> actual = target.getUrl();
        // then
        assertThat(actual).isEmpty();
    }

    /**
     * Contrast case to the empty-string scenario: a whitespace-only URL is <em>not</em> considered absent
     * by {@code hasUrl()}, hence the 'if'-branch is taken and the raw (untrimmed) value is returned.
     */
    @Test
    void test_GetUrl_WhenUrlIsASingleBlankCharacter_ReturnsUntrimmedValue() {
        // given
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl(" ");
        final ValueSetAccessorR4 target = accessorWrapping(valueSet);
        // when
        final Optional<String> actual = target.getUrl();
        // then
        assertThat(actual).isPresent().contains(" ");
    }

    /**
     * Idempotency / side-effect freedom: repeated invocations deliver equal results and the wrapped
     * resource is neither mutated nor replaced by the accessor.
     */
    @Test
    void test_GetUrl_MultipleInvocations_AreIdempotentAndSideEffectFree() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(true);
        when(this.wrapped.getUrl()).thenReturn("http://example.org/fhir/ValueSet/idempotent");
        // when
        final Optional<String> first = this.accessor.getUrl();
        final Optional<String> second = this.accessor.getUrl();
        // then
        assertThat(first).isEqualTo(second).contains("http://example.org/fhir/ValueSet/idempotent");
        verify(this.wrapped, times(2)).hasUrl();
        verify(this.wrapped, never()).setUrl(anyString());
        verify(this.wrapped, never()).setName(anyString());
    }

    /**
     * {@code getUrl()} depends solely on the {@code url} element: the presence of an {@code id} or a
     * {@code meta} element must not trigger any fallback.
     */
    @Test
    void test_GetUrl_WhenOnlyIdAndMetaArePresent_ReturnsEmptyOptional() {
        // given
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("vs-1");
        valueSet.setMeta(new Meta());
        final ValueSetAccessorR4 target = accessorWrapping(valueSet);
        // when
        final Optional<String> actual = target.getUrl();
        // then
        assertThat(actual).isEmpty();
    }

    /**
     * Distinguishes 'element present but valueless' from 'element assigned': {@code hasUrl()} considers a
     * primitive element with a {@code null}/blank value as absent even though the element object itself is
     * non-null, so the 'else'-branch is executed.
     *
     * @param description readable name of the scenario (only for reporting)
     * @param valueSet    a {@link ValueSet} whose {@code url} element carries no value
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideValueSetWithUrlElementWithoutValue")
    void test_GetUrl_WhenUrlElementCarriesNoValue_ReturnsEmptyOptional(final String description, final ValueSet valueSet) {
        // given
        final ValueSetAccessorR4 target = accessorWrapping(valueSet);
        // when
        final Optional<String> actual = target.getUrl();
        // then
        assertThat(actual).as(description).isEmpty();
    }

    /**
     * Robustness/boundary cases: the accessor performs no trimming, no case folding, no version stripping,
     * no re-encoding and accepts relative/non-ASCII URIs - every supplied value is returned verbatim.
     *
     * @param rawUrl the raw value assigned to the {@code url} element
     */
    @ParameterizedTest(name = "\"{0}\" is returned verbatim")
    @ValueSource(strings = { "  http://example.org/fhir/ValueSet/ws  ", "HTTP://EXAMPLE.ORG/FHIR/VALUESET/XYZ", "http://example.org/fhir/ValueSet/xyz|0.1.0", "ValueSet/local-only-vs", "http://example.org/fhir/ValueSet/gr%C3%B6%C3%9Fe#gr\u00f6\u00dfe" })
    void test_GetUrl_RawUrlValues_ArePassedThroughUnmodified(final String rawUrl) {
        // given
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl(rawUrl);
        final ValueSetAccessorR4 target = accessorWrapping(valueSet);
        // when
        final Optional<String> actual = target.getUrl();
        // then
        assertThat(actual).isPresent().contains(rawUrl);
        assertThat(actual.get()).isEqualTo(rawUrl);
    }

    /**
     * Stress/boundary case for large payloads: an extremely long canonical URL (8192 characters) is passed
     * through completely - no truncation, no exception.
     */
    @Test
    void test_GetUrl_VeryLongUrl_IsNotTruncated() {
        // given
        final int expectedLength = 8192;
        final StringBuilder builder = new StringBuilder("http://example.org/fhir/ValueSet/");
        while (builder.length() < expectedLength) {
            builder.append('x');
        }
        final String longUrl = builder.toString();
        assertThat(longUrl).hasSize(expectedLength);
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl(longUrl);
        final ValueSetAccessorR4 target = accessorWrapping(valueSet);
        // when
        final Optional<String> actual = target.getUrl();
        // then
        assertThat(actual).isPresent();
        assertThat(actual.get()).hasSize(expectedLength).isEqualTo(longUrl);
    }

    /**
     * Primary exception scenario: {@code getUrl()} dereferences the private {@code valueSet} field
     * unconditionally, therefore a {@code null} resource surfaces as a {@link NullPointerException}
     * instead of an empty {@link Optional} (there is no defensive null check).
     */
    @Test
    void test_GetUrl_WhenWrappedValueSetIsNull_ThrowsNullPointerException() throws Exception {
        // given: a properly constructed accessor whose delegate reference is forced to null
        final ValueSetAccessorR4 target = accessorWrapping(new ValueSet().setUrl("http://example.org/fhir/ValueSet/test-vs"));
        nullifyWrappedValueSet(target);
        // when / then
        assertThatThrownBy(() -> target.getUrl()).isInstanceOf(NullPointerException.class);
    }

    /**
     * The accessor keeps no independent copy/cache of the URL: once the delegate reference becomes
     * {@code null}, {@code getUrl()} fails fast with a {@link NullPointerException} instead of returning a
     * stale present {@link Optional}.
     */
    @Test
    void test_GetUrl_AfterDelegateBecomesNull_NoCachedStateRemains() throws Exception {
        // given: a valid, working state
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl("http://example.org/fhir/ValueSet/cached");
        final ValueSetAccessorR4 target = accessorWrapping(valueSet);
        assertThat(target.getUrl()).contains("http://example.org/fhir/ValueSet/cached");
        // when: the delegate reference is removed afterwards
        nullifyWrappedValueSet(target);
        // then
        assertThatThrownBy(() -> target.getUrl()).isInstanceOf(NullPointerException.class);
    }
}