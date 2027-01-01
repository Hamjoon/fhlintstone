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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR5_getShort_Test {

    /**
     * Shared (immutable) fixture data available for every single test.
     */
    private static String expectedShort;

    /**
     * Dependencies recreated for every single test.
     */
    private IAccessorCache cache;

    private ElementDefinition wrappedElementDefinition;

    private ElementDefinitionAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Values that do not depend on any mutable state are prepared once for all tests.
        expectedShort = "Lorem ipsum dolor sit amet";
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: the wrapped element definition and the accessor cache dependency
        this.wrappedElementDefinition = mock(ElementDefinition.class);
        this.cache = mock(IAccessorCache.class);
        this.accessor = new ElementDefinitionAccessorR5(this.cache, this.wrappedElementDefinition);
        assertNotNull(this.accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.wrappedElementDefinition = null;
        this.cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        expectedShort = null;
    }

    /**
     * Test data for the 'short is present' group.
     */
    static Stream<Arguments> provideElementDefinitionsWithShort() {
        return Stream.of(// Simple, typical short value
        Arguments.of("simple short value", new ElementDefinition().setShort("Patient name"), "Patient name"), // Whitespace only content must not be trimmed nor rejected
        Arguments.of("whitespace only short value is returned unchanged", new ElementDefinition().setShort("   "), "   "), // Long text including unicode and XML special characters
        Arguments.of("long value with unicode and special characters", new ElementDefinition().setPath("Patient.name").setShort("A very long short description with special characters: \u00e4\u00f6\u00fc <>&\""), "A very long short description with special characters: \u00e4\u00f6\u00fc <>&\""));
    }

    /**
     * Test data for the 'short is absent' group.
     */
    static Stream<Arguments> provideElementDefinitionsWithoutShort() {
        return Stream.of(// Freshly created element definition: nothing set at all
        Arguments.of("freshly created element definition", new ElementDefinition()), // Other properties are populated, only 'short' is missing
        Arguments.of("other properties populated but short missing", new ElementDefinition().setPath("Patient.name").setMax("1").setMin(0)), // State transition: short was set and afterwards reset to null
        Arguments.of("short reset back to null", new ElementDefinition().setShort("temp").setShort((String) null)));
    }

    /**
     * Builds an accessor around a real (non-mocked) {@link ElementDefinition} while reusing the
     * mocked {@link IAccessorCache} dependency created in {@code setUp()}.
     *
     * @param elementDefinition the FHIR instance to wrap
     * @return a newly created accessor, never {@code null}
     */
    private ElementDefinitionAccessorR5 createAccessor(final ElementDefinition elementDefinition) {
        final ElementDefinitionAccessorR5 result = new ElementDefinitionAccessorR5(this.cache, elementDefinition);
        assertNotNull(result);
        return result;
    }

    @Test
    void test_GetShort_WithoutValue() {
        // Given
        when(wrappedElementDefinition.hasShort()).thenReturn(false);
        // When
        final Optional<String> result = accessor.getShort();
        // Then
        assertThat(result).isEmpty();
        verify(wrappedElementDefinition).hasShort();
        verify(wrappedElementDefinition, never()).getShort();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetShort_WithValue() {
        // Given
        when(wrappedElementDefinition.hasShort()).thenReturn(true);
        when(wrappedElementDefinition.getShort()).thenReturn(expectedShort);
        // When
        final Optional<String> result = accessor.getShort();
        // Then
        assertThat(result).isPresent();
        assertThat(result).contains(expectedShort);
        verify(wrappedElementDefinition).hasShort();
        verify(wrappedElementDefinition).getShort();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetShort_WithEmptyValue() {
        // Given
        when(wrappedElementDefinition.hasShort()).thenReturn(true);
        when(wrappedElementDefinition.getShort()).thenReturn("");
        // When
        final Optional<String> result = accessor.getShort();
        // Then
        assertThat(result).isPresent();
        assertThat(result).contains("");
    }

    @Test
    void test_GetShort_IsIdempotent() {
        // Given
        when(wrappedElementDefinition.hasShort()).thenReturn(true);
        when(wrappedElementDefinition.getShort()).thenReturn(expectedShort);
        // When
        final Optional<String> first = accessor.getShort();
        final Optional<String> second = accessor.getShort();
        // Then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains(expectedShort);
    }

    /**
     * Covers the 'if' branch with real {@link ElementDefinition} instances: whenever the underlying
     * FHIR object reports a short value, {@code getShort()} must wrap it verbatim into a present
     * Optional (no trimming, no validation, no transformation).
     *
     * @param displayName      human readable name of the scenario (shown in the report)
     * @param elementDefinition the FHIR instance handed to the accessor
     * @param expectedShort     the exact value expected inside the Optional
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideElementDefinitionsWithShort")
    void test_GetShort_ShortElementIsPresent(final String displayName, final ElementDefinition elementDefinition, final String expectedShort) {
        // Given: an accessor wrapping a real (unmocked) ElementDefinition
        final ElementDefinitionAccessorR5 realAccessor = createAccessor(elementDefinition);
        // Sanity check of the fixture: the FHIR object really carries a short value
        assertThat(elementDefinition.hasShort()).as("fixture must provide a short value").isTrue();
        // When
        final Optional<String> result = realAccessor.getShort();
        // Then: the value is passed through verbatim
        assertThat(result).as("scenario '%s' must return a present Optional", displayName).isPresent();
        assertThat(result.get()).isEqualTo(expectedShort);
        // The accessor cache is never touched by getShort()
        verifyNoInteractions(this.cache, this.wrappedElementDefinition);
    }

    /**
     * Covers the 'else' branch: if the wrapped {@link ElementDefinition} carries no short value -
     * regardless of any other populated property - an empty Optional must be returned (no exception).
     *
     * @param displayName       human readable name of the scenario (shown in the report)
     * @param elementDefinition the FHIR instance handed to the accessor (without a short value)
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideElementDefinitionsWithoutShort")
    void test_GetShort_ShortElementIsAbsent(final String displayName, final ElementDefinition elementDefinition) {
        // Given
        final ElementDefinitionAccessorR5 realAccessor = createAccessor(elementDefinition);
        // Sanity check of the fixture: no short value is present
        assertThat(elementDefinition.hasShort()).as("fixture must not provide a short value").isFalse();
        // When
        final Optional<String> result = realAccessor.getShort();
        // Then
        assertThat(result).as("scenario '%s' must return an empty Optional", displayName).isEmpty();
        assertThat(result.orElse(null)).isNull();
        // The accessor cache is never touched by getShort()
        verifyNoInteractions(this.cache, this.wrappedElementDefinition);
    }

    /**
     * Documents the delegation behaviour of the accessor:
     * <ol>
     *   <li>two consecutive calls without any change return equal (present) Optionals,</li>
     *   <li>after mutating the wrapped {@link ElementDefinition} the next call reflects the new
     *       state, proving that no caching/copying of the short value takes place,</li>
     *   <li>an accessor without a short value stays empty on every invocation.</li>
     * </ol>
     */
    @Test
    void test_GetShort_ConsistencyAndLiveDelegation() {
        // Given: an accessor around a real ElementDefinition carrying a short value
        final ElementDefinition elementDefinition = new ElementDefinition().setShort("Original");
        final ElementDefinitionAccessorR5 liveAccessor = createAccessor(elementDefinition);
        // When: invoked twice without any modification in between
        final Optional<String> firstCall = liveAccessor.getShort();
        final Optional<String> secondCall = liveAccessor.getShort();
        // Then: deterministic, side effect free result
        assertThat(firstCall).isPresent().contains("Original");
        assertThat(secondCall).isEqualTo(firstCall);
        // When: the wrapped FHIR object is mutated after the first call
        elementDefinition.setShort("Changed");
        final Optional<String> thirdCall = liveAccessor.getShort();
        // Then: the accessor reads live state - there is no internal caching
        assertThat(thirdCall).isPresent().contains("Changed");
        // And: an accessor whose element has no short value always returns an empty Optional
        final ElementDefinitionAccessorR5 emptyAccessor = createAccessor(new ElementDefinition());
        assertThat(emptyAccessor.getShort()).isEmpty();
        assertThat(emptyAccessor.getShort()).isEmpty();
        // The cache dependency is irrelevant for getShort()
        verifyNoInteractions(this.cache, this.wrappedElementDefinition);
    }
}
