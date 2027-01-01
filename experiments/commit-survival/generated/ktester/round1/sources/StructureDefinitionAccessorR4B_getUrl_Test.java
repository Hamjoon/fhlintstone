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
 * See the License StructureDefinitionAccessorR4B_getUrl_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.StructureDefinition;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4B_getUrl_Test {

    /**
     * Mock of the accessor cache (accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mock of the wrapped FHIR R4B resource.
     */
    @Mock
    private StructureDefinition wrapped;

    /**
     * The accessor under test.
     */
    private StructureDefinitionAccessorR4B accessor;

    /**
     * A realistic canonical resource URL used across several test scenarios.
     */
    private static final String CANONICAL_URL = "http://hl7.org/fhir/StructureDefinition/Patient";

    @BeforeEach
    void setupBeforeEach() {
        this.accessor = new StructureDefinitionAccessorR4B(this.cache, this.wrapped);
        assertNotNull(this.accessor, "The accessor must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
    }

    @Test
    void test_GetUrl_WithoutValue() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(false);
        // when
        final Optional<String> result = this.accessor.getUrl();
        // then
        assertThat(result).isEmpty();
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetUrl_WithValue() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(true);
        when(this.wrapped.getUrl()).thenReturn("http://hl7.org/fhir/StructureDefinition/Patient");
        // when
        final Optional<String> result = this.accessor.getUrl();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains("http://hl7.org/fhir/StructureDefinition/Patient");
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetUrl_ReturnsSameValueOnRepeatedInvocation() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(true);
        when(this.wrapped.getUrl()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> first = this.accessor.getUrl();
        final Optional<String> second = this.accessor.getUrl();
        // then
        assertThat(first).contains("Lorem ipsum");
        assertThat(second).isEqualTo(first);
    }

    @Test
    void test_GetUrl_EmptyStringIsStillPresent() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(true);
        when(this.wrapped.getUrl()).thenReturn("");
        // when
        final Optional<String> result = this.accessor.getUrl();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains("");
    }

    @Test
    void test_GetUrl_DoesNotTouchOtherProperties() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(true);
        when(this.wrapped.getUrl()).thenReturn(CANONICAL_URL);
        // when
        this.accessor.getUrl();
        // then: only the url related methods of the wrapped resource are used
        verify(this.wrapped, times(1)).hasUrl();
        verify(this.wrapped, times(1)).getUrl();
        verify(this.wrapped, never()).getName();
        verify(this.wrapped, never()).getType();
        verify(this.wrapped, never()).getDescription();
        verifyNoInteractions(this.cache);
    }

    /**
     * Positive branch: the wrapped model reports {@code hasUrl() == true}; the accessor must wrap
     * the raw value into a present Optional and must not touch the accessor cache.
     */
    @Test
    void test_GetUrl_WithValue_ReturnsPresentOptionalOfTheModelValue() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(true);
        when(this.wrapped.getUrl()).thenReturn(CANONICAL_URL);
        // when
        final Optional<String> result = this.accessor.getUrl();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains(CANONICAL_URL);
        verifyNoInteractions(this.cache);
    }

    /**
     * Verbatim delegation for a whole family of URL shapes: URN/OID schemes, whitespace-only
     * values, control characters, URI-reserved characters (%20, '?', '#'), upper-cased scheme/host,
     * the shortest possible value ("x") and canonical URLs with a "|version" suffix.
     * None of these may be trimmed, normalised, encoded or truncated by the accessor.
     */
    @ParameterizedTest(name = "getUrl() returns [{0}] verbatim")
    @ValueSource(strings = { "urn:oid:1.2.276.0.7.1", " ", "\thttp://example.org/fhir/StructureDefinition/Test\n", "http://example.org/fhir/StructureDefinition/Patient%20Record?profile=http://x.org#frag", "HTTP://HL7.ORG/FHIR/StructureDefinition/Patient", "x", "http://hl7.org/fhir/StructureDefinition/Patient|4.0.1" })
    void test_GetUrl_ReturnsValueVerbatimWithoutAnyNormalisation(final String url) {
        // given
        when(this.wrapped.hasUrl()).thenReturn(true);
        when(this.wrapped.getUrl()).thenReturn(url);
        // when
        final Optional<String> result = this.accessor.getUrl();
        // then: byte-for-byte identical, no trimming / lower-casing / escaping
        assertThat(result).isPresent();
        assertThat(result).contains(url);
        assertThat(result.get().length()).isEqualTo(url.length());
    }

    /**
     * Boundary case with a maximum-length realistic URL (&gt; 1000 characters):
     * the accessor simply delegates, therefore no truncation occurs.
     */
    @Test
    void test_GetUrl_VeryLongUrlIsNotTruncated() {
        // given: build a canonical URL longer than 1000 characters
        final StringBuilder builder = new StringBuilder("http://example.org/fhir/StructureDefinition/VeryLongProfile?");
        while (builder.length() < 1000) {
            builder.append("segment").append(builder.length()).append("=").append(builder.length()).append("&");
        }
        final String longUrl = builder.toString();
        assertThat(longUrl.length()).isGreaterThan(1000);
        when(this.wrapped.hasUrl()).thenReturn(true);
        when(this.wrapped.getUrl()).thenReturn(longUrl);
        // when
        final Optional<String> result = this.accessor.getUrl();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains(longUrl);
        assertThat(result.get()).hasSize(longUrl.length());
    }

    /**
     * Negative branch: the 'url' element was never set, so {@code hasUrl() == false} and the
     * accessor must return an empty Optional instead of throwing.
     */
    @Test
    void test_GetUrl_WithoutValue_ReturnsEmptyOptional() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(false);
        // when
        final Optional<String> result = this.accessor.getUrl();
        // then
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        verifyNoInteractions(this.cache);
    }

    /**
     * Empty-Optional contract: absence is signalled via {@link Optional#empty()} (never {@code null}),
     * so a consumer that blindly calls {@code get()} runs into a {@link NoSuchElementException}.
     */
    @Test
    void test_GetUrl_WithoutValue_OptionalContractIsEnforced() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(false);
        // when
        final Optional<String> result = this.accessor.getUrl();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result.orElse(null)).isNull();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Robustness check with a minimal (freshly created) {@link StructureDefinition}:
     * the null-safe delegation of {@code hasUrl()} yields an empty Optional without any NPE.
     */
    @Test
    void test_GetUrl_MinimalStructureDefinition_ReturnsEmptyOptionalWithoutException() {
        // given: a completely fresh model - no mandatory nor optional element is populated
        final StructureDefinition model = new StructureDefinition();
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(this.cache, model);
        // when
        final Optional<String> result = localAccessor.getUrl();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    /**
     * State-change scenario: the accessor delegates to the model on every call, therefore a URL
     * assigned AFTER construction time becomes visible immediately (no caching at construction).
     */
    @Test
    void test_GetUrl_ReflectsUrlAssignedAfterConstruction() {
        // given
        final StructureDefinition model = new StructureDefinition();
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(this.cache, model);
        assertThat(localAccessor.getUrl()).isEmpty();
        // when: the url is assigned on the very same model instance
        model.setUrl("http://example.org/fhir/StructureDefinition/Test");
        // then
        assertThat(localAccessor.getUrl()).isPresent();
        assertThat(localAccessor.getUrl()).contains("http://example.org/fhir/StructureDefinition/Test");
    }

    /**
     * Idempotency: repeated invocations return equal Optionals and leave the wrapped model untouched.
     */
    @Test
    void test_GetUrl_RepeatedInvocation_IsIdempotentAndSideEffectFree() {
        // given
        when(this.wrapped.hasUrl()).thenReturn(true);
        when(this.wrapped.getUrl()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> first = this.accessor.getUrl();
        final Optional<String> second = this.accessor.getUrl();
        // then
        assertThat(first).contains("Lorem ipsum");
        assertThat(second).isEqualTo(first);
        verify(this.wrapped, times(2)).hasUrl();
        verify(this.wrapped, times(2)).getUrl();
        verifyNoInteractions(this.cache);
    }

    /**
     * Idempotency on a real model instance, additionally verifying that the model itself is not
     * mutated by the accessor.
     */
    @Test
    void test_GetUrl_RepeatedInvocationOnRealModel_ReturnsStableValue() {
        // given
        final StructureDefinition model = new StructureDefinition();
        model.setUrl(CANONICAL_URL);
        final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(this.cache, model);
        final String urlBefore = model.getUrl();
        // when
        final Optional<String> first = localAccessor.getUrl();
        final Optional<String> second = localAccessor.getUrl();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains(CANONICAL_URL);
        assertThat(model.getUrl()).isEqualTo(urlBefore);
    }

    /**
     * Equality semantics ({@code @EqualsAndHashCode(callSuper = true)}) combined with getUrl():
     * structurally identical accessors compare equal and expose the same URL.
     */
    @Test
    void test_GetUrl_AccessorsWrappingIdenticalModelsAreEqual() {
        // given
        final StructureDefinition firstModel = new StructureDefinition();
        firstModel.setUrl(CANONICAL_URL);
        final StructureDefinition secondModel = new StructureDefinition();
        secondModel.setUrl(CANONICAL_URL);
        final StructureDefinitionAccessorR4B firstAccessor = new StructureDefinitionAccessorR4B(this.cache, firstModel);
        final StructureDefinitionAccessorR4B secondAccessor = new StructureDefinitionAccessorR4B(this.cache, secondModel);
        // when
        final Optional<String> firstUrl = firstAccessor.getUrl();
        final Optional<String> secondUrl = secondAccessor.getUrl();
        // then
        assertThat(firstModel).isEqualTo(secondModel);
        assertThat(firstAccessor).isEqualTo(secondAccessor);
        assertThat(firstAccessor.hashCode()).isEqualTo(secondAccessor.hashCode());
        assertThat(firstUrl).isEqualTo(secondUrl).contains(CANONICAL_URL);
    }

    /**
     * Uncovered exception scenario: the focal field {@code structureDefinition} is {@code null}, so
     * the very first statement dereferences null. The accessor must fail fast with a
     * {@link NullPointerException} - never silently report an absent URL and never throw
     * IllegalArgumentException/IllegalStateException.
     */
    @Test
    void test_GetUrl_WithNullStructureDefinition_FailsFastWithNullPointerException() {
        // given + when: null is forwarded to the constructor (eager) and/or dereferenced lazily
        final Throwable thrown = assertThrows(RuntimeException.class, () -> {
            final StructureDefinitionAccessorR4B localAccessor = new StructureDefinitionAccessorR4B(this.cache, null);
            localAccessor.getUrl();
        });
        // then
        assertThat(thrown).isInstanceOf(NullPointerException.class);
        assertThat(thrown).isNotInstanceOf(IllegalArgumentException.class);
        assertThat(thrown).isNotInstanceOf(IllegalStateException.class);
    }

    /**
     * If the constructor tolerates null (no eager dereference in the superclass chain), the NPE must
     * surface exactly at the focal method and the caller must never receive a {@code null} Optional
     * reference.
     */
    @Test
    void test_GetUrl_WithNullStructureDefinition_NeverReturnsNullOptionalReference() {
        // given
        final StructureDefinitionAccessorR4B localAccessor;
        try {
            localAccessor = new StructureDefinitionAccessorR4B(this.cache, null);
        } catch (final RuntimeException eagerFailure) {
            // the failure already happens inside the constructor chain: still a fail-fast NPE
            assertThat(eagerFailure).isInstanceOf(NullPointerException.class);
            return;
        }
        // when
        final Throwable thrown = assertThrows(RuntimeException.class, localAccessor::getUrl);
        // then: either a valid Optional or an exception - never a null reference
        assertThat(thrown).isInstanceOf(NullPointerException.class);
    }

    /**
     * Determinism/repeatability of the null-model exception path: every invocation throws the same
     * exception type and no partial result is memoised between the calls.
     */
    @Test
    void test_GetUrl_WithNullStructureDefinition_ExceptionIsReproducibleOnEveryCall() {
        // given
        final StructureDefinitionAccessorR4B localAccessor;
        try {
            localAccessor = new StructureDefinitionAccessorR4B(this.cache, null);
        } catch (final RuntimeException eagerFailure) {
            assertThat(eagerFailure).isInstanceOf(NullPointerException.class);
            return;
        }
        // when
        final NullPointerException first = assertThrows(NullPointerException.class, localAccessor::getUrl);
        final NullPointerException second = assertThrows(NullPointerException.class, localAccessor::getUrl);
        // then: same exception type, no state change, no cached Optional hiding the error
        assertThat(first.getClass()).isEqualTo(second.getClass());
        assertThat(first.getMessage()).isEqualTo(second.getMessage());
    }
}
