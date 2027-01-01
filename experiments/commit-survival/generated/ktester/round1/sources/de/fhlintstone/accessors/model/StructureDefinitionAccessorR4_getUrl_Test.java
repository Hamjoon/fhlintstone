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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.Extension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4_getUrl_Test {

    /**
     * Dependency of the target class (accessor cache / accessor factory).
     */
    private static IAccessorCache sharedCache;

    /**
     * The wrapped FHIR R4 resource (collaborator of the target class).
     */
    private StructureDefinition wrapped;

    /**
     * Mocked accessor cache used per test case.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Nothing heavy needs to be prepared once for all test cases; only a
        // placeholder cache instance which is never passed to the accessor.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked StructureDefinition which is wrapped by the accessor
        wrapped = mock(StructureDefinition.class);
        accessor = new StructureDefinitionAccessorR4(cache, wrapped);
        assertNotNull(accessor, "The accessor under test must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        wrapped = null;
        accessor = null;
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    static Stream<String> presentUrls() {
        return Stream.of("http://hl7.org/fhir/StructureDefinition/Patient", "http://example.com/fhir/StructureDefinition/some-complex-profile?version=1.0.0#abc", "urn:oid:1.2.276.0.76.35.2198", "http://hl7.org/fhir/StructureDefinition/Observation");
    }

    static Stream<Arguments> resourcesWithoutUrl() {
        return Stream.of(Arguments.of("freshly created resource", new StructureDefinition()), Arguments.of("explicitly cleared url", new StructureDefinition().setUrl(null)), Arguments.of("empty string url", new StructureDefinition().setUrl("")), Arguments.of("only name and description populated", new StructureDefinition().setName("Some Name").setDescription("Some Description")));
    }

    static Stream<String> specialUrls() {
        return Stream.of("http://hl7.org/fhir/StructureDefinition/P\u00e4tient-\u00dcnicode#\u00e9", "HTTP://HL7.ORG/FHIR/StructureDefinition/CASE-Sensitive", "http://example.com/sd my profile \"quoted\" & more?a=1&b=2");
    }

    @Test
    @DisplayName("getUrl() returns an empty Optional if the wrapped resource has no url")
    void test_GetUrl_WithoutValue() {
        // Given
        when(wrapped.hasUrl()).thenReturn(false);
        // When
        final Optional<String> result = accessor.getUrl();
        // Then
        assertThat(result).isEmpty();
        verifyNoInteractions(sharedCache);
    }

    @Test
    @DisplayName("getUrl() returns the url of the wrapped resource if present")
    void test_GetUrl_WithValue() {
        // Given
        final var expected = "http://hl7.org/fhir/StructureDefinition/Patient";
        when(wrapped.hasUrl()).thenReturn(true);
        when(wrapped.getUrl()).thenReturn(expected);
        // When
        final Optional<String> result = accessor.getUrl();
        // Then
        assertThat(result).isPresent();
        assertThat(result).contains(expected);
    }

    @Test
    @DisplayName("getUrl() returns an empty Optional if the wrapped resource has no url (plain instance)")
    void test_GetUrl_WithoutValue_RealInstance() {
        // Given
        final var structureDefinition = new StructureDefinition();
        final var localAccessor = new StructureDefinitionAccessorR4(mock(IAccessorCache.class), structureDefinition);
        // When
        final Optional<String> result = localAccessor.getUrl();
        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getUrl() returns the url of a plain wrapped instance if present")
    void test_GetUrl_WithValue_RealInstance() {
        // Given
        final var expected = "http://hl7.org/fhir/StructureDefinition/Observation";
        final var structureDefinition = new StructureDefinition();
        structureDefinition.setUrl(expected);
        final var localAccessor = new StructureDefinitionAccessorR4(mock(IAccessorCache.class), structureDefinition);
        // When
        final Optional<String> result = localAccessor.getUrl();
        // Then
        assertThat(result).contains(expected);
    }

    /**
     * Covers the {@code if (this.structureDefinition.hasUrl())} true branch with several
     * representative canonical urls. Every value must be wrapped into a present Optional and
     * repeated invocations must be stable (no state mutation).
     */
    @ParameterizedTest(name = "[{index}] url = {0}")
    @DisplayName("getUrl() wraps the url of the wrapped resource into a present Optional")
    @MethodSource("presentUrls")
    void test_GetUrl_PresentBranch_VariousUrls(final String expectedUrl) {
        // Given
        final var structureDefinition = new StructureDefinition().setUrl(expectedUrl);
        final var localAccessor = new StructureDefinitionAccessorR4(cache, structureDefinition);
        // When
        final Optional<String> result = localAccessor.getUrl();
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(expectedUrl);
        // Idempotency: a second invocation returns an equal Optional (no mutation/memoisation artefacts)
        assertThat(localAccessor.getUrl()).isEqualTo(result);
    }

    @Test
    @DisplayName("getUrl() is unaffected by additionally populated elements (name/description)")
    void test_GetUrl_PresentBranch_WithAdditionalElements() {
        // Given
        final var expected = "http://hl7.org/fhir/StructureDefinition/Observation";
        final var structureDefinition = new StructureDefinition().setUrl(expected).setName("Observation Profile").setDescription("An example profile");
        final var localAccessor = new StructureDefinitionAccessorR4(cache, structureDefinition);
        // When / Then: repeated invocations are stable and independent from the other elements
        assertThat(localAccessor.getUrl()).contains(expected);
        assertThat(localAccessor.getUrl()).isEqualTo(localAccessor.getUrl());
    }

    /**
     * Covers the {@code else} branch: whenever the wrapped resource reports "no url"
     * ({@code hasUrl() == false}) an empty Optional must be returned instead of throwing.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @DisplayName("getUrl() returns an empty Optional if the wrapped resource has no url")
    @MethodSource("resourcesWithoutUrl")
    void test_GetUrl_AbsentBranch_VariousResources(final String description, final StructureDefinition structureDefinition) {
        // Given
        final var localAccessor = new StructureDefinitionAccessorR4(cache, structureDefinition);
        // Precondition of the scenario: the resource really has no url element
        assertThat(structureDefinition.hasUrl()).isFalse();
        // When
        final Optional<String> result = localAccessor.getUrl();
        // Then
        assertThat(result.isPresent()).isFalse();
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getUrl() passes a whitespace-only url through verbatim (no trimming)")
    void test_GetUrl_WhitespaceOnlyUrl_IsNotTrimmed() {
        // Given: a resource whose url element is reported as present and holds a single blank
        when(wrapped.hasUrl()).thenReturn(true);
        when(wrapped.getUrl()).thenReturn(" ");
        // When
        final Optional<String> result = accessor.getUrl();
        // Then: the raw value is wrapped, nothing is trimmed nor validated
        assertThat(result).contains(" ");
    }

    @Test
    @DisplayName("getUrl() preserves control characters of the url unchanged")
    void test_GetUrl_ControlCharactersArePreserved() {
        // Given
        when(wrapped.hasUrl()).thenReturn(true);
        when(wrapped.getUrl()).thenReturn("\t\n");
        // When
        final Optional<String> result = accessor.getUrl();
        // Then
        assertThat(result).contains("\t\n");
    }

    @Test
    @DisplayName("getUrl() reflects the last assigned url value (live read, not a snapshot)")
    void test_GetUrl_LastAssignedValueWins() {
        // Given
        final var structureDefinition = new StructureDefinition().setUrl("http://old.example.com/fhir/StructureDefinition/A").setUrl("http://new.example.com/fhir/StructureDefinition/B");
        final var localAccessor = new StructureDefinitionAccessorR4(cache, structureDefinition);
        // When
        final Optional<String> result = localAccessor.getUrl();
        // Then
        assertThat(result).contains("http://new.example.com/fhir/StructureDefinition/B");
    }

    @Test
    @DisplayName("getUrl() returns an empty Optional after a previously set url has been removed")
    void test_GetUrl_EmptyAfterUrlRemoved() {
        // Given: value populated and then explicitly removed again -> hasUrl() flips back to false
        final var structureDefinition = new StructureDefinition().setUrl("http://temp.example.com/fhir/StructureDefinition/T").setUrl(null);
        final var localAccessor = new StructureDefinitionAccessorR4(cache, structureDefinition);
        // When
        final Optional<String> result = localAccessor.getUrl();
        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getUrl() returns very long canonical urls without truncation")
    void test_GetUrl_VeryLongUrl() {
        // Given
        final var longUrl = String.join("", Collections.nCopies(10000, "a"));
        final var localAccessor = new StructureDefinitionAccessorR4(cache, new StructureDefinition().setUrl(longUrl));
        // When
        final Optional<String> result = localAccessor.getUrl();
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).hasSize(10000).isEqualTo(longUrl);
    }

    @ParameterizedTest(name = "[{index}] url = {0}")
    @DisplayName("getUrl() returns unicode, upper-case and special-character urls unchanged")
    @MethodSource("specialUrls")
    void test_GetUrl_SpecialCharacterUrls(final String expectedUrl) {
        // Given
        final var localAccessor = new StructureDefinitionAccessorR4(cache, new StructureDefinition().setUrl(expectedUrl));
        // When
        final Optional<String> result = localAccessor.getUrl();
        // Then: pure pass-through - no transcoding, no case normalisation, no escaping
        assertThat(result).contains(expectedUrl);
    }

    @Test
    @DisplayName("getUrl() delegates to the live wrapped resource instead of caching the absence of a url")
    void test_GetUrl_DelegatesToLiveResource() {
        // Given: accessor created while the resource has no url yet
        final var structureDefinition = new StructureDefinition();
        final var localAccessor = new StructureDefinitionAccessorR4(cache, structureDefinition);
        // When/Then: first call reports "absent"...
        assertThat(localAccessor.getUrl()).isEmpty();
        // ...after mutation the url becomes visible (no negative caching)
        structureDefinition.setUrl("http://late.example.com/fhir/StructureDefinition/Late");
        assertThat(localAccessor.getUrl()).contains("http://late.example.com/fhir/StructureDefinition/Late");
        // ...and a later mutation is picked up as well (no positive memoisation either)
        structureDefinition.setUrl("http://v2.example.com/fhir/StructureDefinition/Y");
        assertThat(localAccessor.getUrl()).contains("http://v2.example.com/fhir/StructureDefinition/Y");
    }

    @Test
    @DisplayName("getUrl() has no shared/static state leaking between accessor instances")
    void test_GetUrl_NoSharedStateBetweenAccessors() {
        // Given: two accessors backed by two distinct resources
        final var first = new StructureDefinitionAccessorR4(cache, new StructureDefinition().setUrl("http://a.example.com/StructureDefinition/A"));
        final var second = new StructureDefinitionAccessorR4(cache, new StructureDefinition().setUrl("http://b.example.com/StructureDefinition/B"));
        // When / Then: each accessor reports its own url
        assertThat(first.getUrl()).contains("http://a.example.com/StructureDefinition/A");
        assertThat(second.getUrl()).contains("http://b.example.com/StructureDefinition/B");
        assertThat(second.getUrl()).isNotEqualTo(first.getUrl());
    }

    @Test
    @DisplayName("getUrl() honours the Optional contract on the present branch")
    void test_GetUrl_OptionalContract_Present() {
        // Given
        final var expected = "http://hl7.org/fhir/StructureDefinition/Observation";
        final var localAccessor = new StructureDefinitionAccessorR4(cache, new StructureDefinition().setUrl(expected));
        // When
        final Optional<String> result = localAccessor.getUrl();
        // Then: standard Optional API surface behaves correctly
        assertNotNull(result, "getUrl() must never return null");
        assertThat(result.orElse("fallback")).isEqualTo(expected);
        assertThat(result.filter(url -> url.startsWith("http"))).isPresent();
        final var observed = new AtomicReference<String>();
        result.ifPresent(observed::set);
        assertThat(observed.get()).isEqualTo(expected);
        // Value equality / hashing across separate invocations (usable as map key or set member)
        assertThat(localAccessor.getUrl()).isEqualTo(result);
        assertThat(localAccessor.getUrl().hashCode()).isEqualTo(result.hashCode());
    }

    @Test
    @DisplayName("getUrl() honours the Optional contract on the absent branch")
    void test_GetUrl_OptionalContract_Absent() {
        // Given
        final var localAccessor = new StructureDefinitionAccessorR4(cache, new StructureDefinition());
        // When
        final Optional<String> result = localAccessor.getUrl();
        // Then
        assertNotNull(result, "getUrl() must never return null");
        assertThat(result.orElse("fallback")).isEqualTo("fallback");
        assertThat(result.filter(url -> url.startsWith("http"))).isEmpty();
        final AtomicInteger invocations = new AtomicInteger();
        result.ifPresent(url -> invocations.incrementAndGet());
        assertThat(invocations.get()).isZero();
    }

    @Test
    @DisplayName("getUrl() is driven solely by the url element, even with richly populated metadata")
    void test_GetUrl_UnaffectedByOtherMetadata() {
        // Given: version/name/title/publisher and an extension carrying its own url, but no canonical url
        final var structureDefinition = new StructureDefinition().setVersion("4.0.1").setName("No Url Profile").setTitle("No Url Profile").setPublisher("Fhlintstone");
        final Extension extension = new Extension();
        extension.setUrl("http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm");
        structureDefinition.addExtension(extension);
        final var localAccessor = new StructureDefinitionAccessorR4(cache, structureDefinition);
        // When / Then: other metadata never implies a canonical url
        assertThat(localAccessor.getUrl()).isEmpty();
        // Given: the very same metadata plus a canonical url
        structureDefinition.setUrl("http://hl7.org/fhir/StructureDefinition/DiagnosticReport");
        final var enrichedAccessor = new StructureDefinitionAccessorR4(cache, structureDefinition);
        // When / Then: structural flags and nested components do not alter the resolution
        assertThat(enrichedAccessor.getUrl()).contains("http://hl7.org/fhir/StructureDefinition/DiagnosticReport");
    }

    @Test
    @DisplayName("getUrl() fails fast when the accessor is constructed without a backing resource")
    void test_GetUrl_NullWrappedResource_FailsFast() {
        // When/Then: a missing backing resource must surface as an explicit failure and must
        // never be masked as "url absent" (i.e. Optional.empty()).
        assertThatThrownBy(() -> {
            final StructureDefinitionAccessorR4 brokenAccessor = new StructureDefinitionAccessorR4(cache, null);
            brokenAccessor.getUrl();
        }).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("getUrl() is aligned with the identity semantics of the accessor")
    void test_GetUrl_UrlDrivenIdentity() {
        // Given: two accessors backed by equivalent resources carrying the same url
        final var url = "http://hl7.org/fhir/StructureDefinition/Patient";
        final var first = new StructureDefinitionAccessorR4(cache, new StructureDefinition().setUrl(url));
        final var second = new StructureDefinitionAccessorR4(cache, new StructureDefinition().setUrl(url));
        // Then: identical reported url for equivalent resources
        assertThat(first.getUrl()).isEqualTo(second.getUrl()).contains(url);
        // Contract check: equal accessors must report the same url (identity stays url-consistent)
        assertThat(first).isEqualTo(first);
        if (first.equals(second)) {
            assertThat(second.getUrl()).isEqualTo(first.getUrl());
            assertThat(second.getUrl().hashCode()).isEqualTo(first.getUrl().hashCode());
        }
        // Given: accessors backed by resources with different urls
        final var other = new StructureDefinitionAccessorR4(cache, new StructureDefinition().setUrl("http://hl7.org/fhir/StructureDefinition/Encounter"));
        // Then: the exposed url differs accordingly
        assertThat(other.getUrl()).contains("http://hl7.org/fhir/StructureDefinition/Encounter");
        assertThat(other.getUrl()).isNotEqualTo(first.getUrl());
    }
}
