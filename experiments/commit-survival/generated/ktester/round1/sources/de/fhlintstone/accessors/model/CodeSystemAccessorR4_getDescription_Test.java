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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import java.util.Collections;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class CodeSystemAccessorR4_getDescription_Test {

    /**
     * Shared (stateless) dependency of the target class.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped resource, re-created for every test case.
     */
    @Mock
    private CodeSystem wrapped;

    /**
     * The object under test.
     */
    private CodeSystemAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator/factory reference,
        // it carries no state that is relevant for getDescription().
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked CodeSystem wrapped by a fresh accessor instance
        accessor = new CodeSystemAccessorR4(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Builds a dedicated accessor around a <b>real</b> (non-mocked) FHIR resource.
     *
     * <p>Using real resources keeps the value assertions independent from the concrete element
     * accessor signatures of the HAPI model classes; the shared mock ({@link #wrapped}) is only
     * used where the interactions of the accessor itself are of interest.
     */
    private CodeSystemAccessorR4 accessorOver(final CodeSystem resource) {
        return new CodeSystemAccessorR4(cache, resource);
    }

    @Test
    void test_GetDescription_WithoutDescription() {
        // Given
        when(wrapped.hasDescription()).thenReturn(false);
        // When
        final Optional<String> description = accessor.getDescription();
        // Then
        assertThat(description).isEmpty();
        verify(wrapped, never()).getDescription();
    }

    @Test
    void test_GetDescription_WithDescription() {
        // Given: a realistic CodeSystem resource carrying url, name and description
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://example.com/cs");
        codeSystem.setName("TestCS");
        codeSystem.setDescription("A sample code system used for testing.");
        final CodeSystemAccessorR4 target = accessorOver(codeSystem);
        // When
        final Optional<String> description = target.getDescription();
        // Then
        assertThat(description).isPresent();
        assertThat(description.get()).isEqualTo("A sample code system used for testing.");
    }

    @Test
    void test_GetDescription_WithEmptyDescriptionValue() {
        // Given: HAPI treats "" as "no value", therefore hasDescription() is false
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("");
        final CodeSystemAccessorR4 target = accessorOver(codeSystem);
        // When
        final Optional<String> description = target.getDescription();
        // Then
        assertThat(description).isNotNull();
        assertThat(description).isEmpty();
    }

    @Test
    void test_GetDescription_ReturnsNewOptionalEachInvocation() {
        // Given
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("Lorem ipsum");
        final CodeSystemAccessorR4 target = accessorOver(codeSystem);
        // When
        final Optional<String> first = target.getDescription();
        final Optional<String> second = target.getDescription();
        // Then
        assertThat(first).contains(second.get());
        assertThat(first).isNotSameAs(second);
    }

    @ParameterizedTest(name = "[{index}] description = \"''{0}''\" is returned verbatim")
    @DisplayName("Content fidelity: markup, unicode, line breaks and whitespace pass through untouched")
    @ValueSource(strings = { "Multi\nline description with unicode: äöü 中文 and symbols <>&", // blank space is NOT trimmed away
    " ", // no tag stripping / entity decoding
    "<b>Bold</b><br/>FHIR <i>markdown</i> &amp; HTML entities &#65;", // no String.trim() applied
    "   leading and trailing spaces   ", // control characters only -> still non-empty
    "\t\n\r", // lower size boundary: single character
    "x" })
    void test_GetDescription_PresentValuesAreReturnedVerbatim(final String rawDescription) {
        // Given
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription(rawDescription);
        final CodeSystemAccessorR4 target = accessorOver(codeSystem);
        // When
        final Optional<String> description = target.getDescription();
        // Then: the accessor performs no normalisation whatsoever
        assertThat(description).isPresent();
        assertThat(description.get()).isEqualTo(rawDescription);
    }

    @Test
    @DisplayName("Freshly built resource without description -> Optional.empty(), no NPE")
    void test_GetDescription_NeverSetDescriptionYieldsEmptyOptional() {
        // Given
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://example.com/cs");
        codeSystem.setName("TestCS");
        // NOTE: setDescription(...) is deliberately never called
        final CodeSystemAccessorR4 target = accessorOver(codeSystem);
        // When / Then: evaluating hasDescription() must be null-safe
        final Optional<String> description = target.getDescription();
        assertThat(description).isNotNull();
        assertThat(description).isEmpty();
    }

    @Test
    @DisplayName("Boundary: description ELEMENT exists but carries no value -> Optional.empty()")
    void test_GetDescription_DescriptionElementWithoutValueIsTreatedAsAbsent() {
        // Given: the element exists, its inner value is null
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription((String) null);
        final CodeSystemAccessorR4 target = accessorOver(codeSystem);
        // When
        final Optional<String> description = target.getDescription();
        // Then: absence is driven by the value semantics, not by mere element presence
        assertThat(description).isEmpty();
    }

    @Test
    @DisplayName("Clearing a previously set description resets the result (no snapshot at construction)")
    void test_GetDescription_ClearedDescriptionIsNotCached() {
        // Given
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("Old description");
        final CodeSystemAccessorR4 target = accessorOver(codeSystem);
        assertThat(target.getDescription()).contains("Old description");
        // When: the description is removed again
        codeSystem.setDescription((String) null);
        // Then
        assertThat(target.getDescription()).isEmpty();
    }

    @Test
    @DisplayName("Upper size boundary: a ~100k character description is returned completely")
    void test_GetDescription_VeryLargeDescriptionIsReturnedCompletely() {
        // Given
        final String hugeDescription = String.join("", Collections.nCopies(100_000, "A"));
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription(hugeDescription);
        final CodeSystemAccessorR4 target = accessorOver(codeSystem);
        // When
        final Optional<String> description = target.getDescription();
        // Then: no truncation / substring handling
        assertThat(description).isPresent();
        assertThat(description.get()).hasSize(100_000).isEqualTo(hugeDescription);
    }

    @Test
    @DisplayName("A description added AFTER construction becomes visible immediately")
    void test_GetDescription_DescriptionAddedAfterConstructionIsVisible() {
        // Given
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystemAccessorR4 target = accessorOver(codeSystem);
        assertThat(target.getDescription()).isEmpty();
        // When
        codeSystem.setDescription("Added later");
        // Then
        assertThat(target.getDescription()).contains("Added later");
    }

    @Test
    @DisplayName("Last write wins: repeated invocations always reflect the current value")
    void test_GetDescription_RepeatedMutationReturnsLatestValue() {
        // Given
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("First");
        final CodeSystemAccessorR4 target = accessorOver(codeSystem);
        assertThat(target.getDescription()).contains("First");
        // When
        codeSystem.setDescription("Second");
        // Then: no memoisation of the first result
        assertThat(target.getDescription()).contains("Second");
    }

    @Test
    @DisplayName("Idempotency & purity: repeatable result, wrapped resource stays untouched")
    void test_GetDescription_IsIdempotentAndSideEffectFree() {
        // Given
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("Stable");
        final CodeSystemAccessorR4 target = accessorOver(codeSystem);
        // When
        final Optional<String> first = target.getDescription();
        final Optional<String> second = target.getDescription();
        final Optional<String> third = target.getDescription();
        // Then
        assertThat(first).contains("Stable");
        assertThat(second).isEqualTo(first);
        assertThat(third).isEqualTo(first);
        // ... and the underlying resource was not modified by the accessor
        assertThat(codeSystem.getDescription()).isNotNull();
        assertThat(target.getDescription()).contains("Stable");
    }

    @Test
    @DisplayName("Two accessors around one shared resource deliver identical results")
    void test_GetDescription_SharedResourceYieldsConsistentResults() {
        // Given
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("Shared");
        final CodeSystemAccessorR4 firstAccessor = accessorOver(codeSystem);
        final CodeSystemAccessorR4 secondAccessor = accessorOver(codeSystem);
        // When
        final Optional<String> firstResult = firstAccessor.getDescription();
        final Optional<String> secondResult = secondAccessor.getDescription();
        // Then: no per-instance divergence or caching artefacts
        assertThat(firstResult).isEqualTo(secondResult);
        assertThat(firstResult).contains("Shared");
    }

    @Test
    @DisplayName("Contract: getDescription() never returns null, callers may chain safely")
    void test_GetDescription_NeverReturnsNull() {
        // Given
        final CodeSystem withDescription = new CodeSystem();
        withDescription.setDescription("present");
        final CodeSystem withoutDescription = new CodeSystem();
        // When / Then: both branches yield a non-null Optional
        assertThat(accessorOver(withDescription).getDescription()).isNotNull();
        assertThat(accessorOver(withoutDescription).getDescription()).isNotNull();
        // Chaining works without any null check
        assertThat(accessorOver(withDescription).getDescription().orElse("fallback")).isEqualTo("present");
        assertThat(accessorOver(withoutDescription).getDescription().map(String::length)).isEmpty();
    }

    @Test
    @DisplayName("A missing description does not influence getName()/getUrl()")
    void test_GetDescription_MissingDescriptionDoesNotAffectOtherMetadataGetters() {
        // Given
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl("http://example.com/cs");
        codeSystem.setName("TestCS");
        final CodeSystemAccessorR4 target = accessorOver(codeSystem);
        // When / Then: each getter evaluates its own element independently
        assertThat(target.getDescription()).isEmpty();
        assertThat(target.getName()).contains("TestCS");
        assertThat(target.getUrl()).contains("http://example.com/cs");
    }

    @Test
    @DisplayName("Null wrapped resource surfaces as NullPointerException, never as Optional.empty()")
    void test_GetDescription_NullWrappedResourceThrowsNullPointerException() {
        // Whether the NPE is raised eagerly by the (super class) constructor or lazily while
        // dereferencing the private final 'codeSystem' field is irrelevant - a silent
        // Optional.empty() would be a misleading result.
        assertThatThrownBy(() -> {
            final CodeSystemAccessorR4 nullResourceAccessor = new CodeSystemAccessorR4(cache, null);
            nullResourceAccessor.getDescription();
        }).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("hasDescription()==true but a null value -> NPE from Optional.of(...)")
    void test_GetDescription_InconsistentResourceThrowsNullPointerException() {
        // Given: an inconsistent resource - the element claims to be present but yields null
        when(wrapped.hasDescription()).thenReturn(true);
        lenient().doReturn(null).when(wrapped).getDescription();
        // When / Then: the 'then' branch relies on Optional.of() (not ofNullable())
        assertThatThrownBy(() -> accessor.getDescription()).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Same inconsistency produced polymorphically (no mocking framework involved)")
    void test_GetDescription_PolymorphicallyInconsistentResourceThrowsNullPointerException() {
        // Given: a subclass that pretends a description exists while the inherited getter
        // still returns null because no description element was ever set.
        final CodeSystem lyingResource = new CodeSystem() {

            @Override
            public boolean hasDescription() {
                return true;
            }
        };
        final CodeSystemAccessorR4 target = accessorOver(lyingResource);
        // When / Then: no defensive null check is performed before wrapping
        assertThatThrownBy(target::getDescription).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Short circuit: hasDescription()==false means the value is never evaluated")
    void test_GetDescription_HasDescriptionFalseNeverTouchesDescriptionValue() {
        // Given
        when(wrapped.hasDescription()).thenReturn(false);
        // Even a null-returning value must not blow up, because it is never read.
        lenient().doReturn(null).when(wrapped).getDescription();
        // When
        final Optional<String> description = accessor.getDescription();
        // Then
        assertThat(description).isEmpty();
        verify(wrapped, never()).getDescription();
    }

    @Test
    @DisplayName("Pure delegation: exactly one hasDescription() and one getDescription() call")
    void test_GetDescription_DelegatesExactlyOnceToWrappedResource() {
        // Given: a spy allows observing the interactions with the wrapped resource
        final CodeSystem resource = new CodeSystem();
        resource.setDescription("Delegated");
        final CodeSystem spiedResource = spy(resource);
        final CodeSystemAccessorR4 target = accessorOver(spiedResource);
        // When
        final Optional<String> description = target.getDescription();
        // Then
        assertThat(description).contains("Delegated");
        verify(spiedResource, times(1)).hasDescription();
        verify(spiedResource, times(1)).getDescription();
    }
}
