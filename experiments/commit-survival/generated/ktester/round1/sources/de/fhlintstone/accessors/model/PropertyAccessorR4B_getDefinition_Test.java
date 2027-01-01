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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.Property;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR4B_getDefinition_Test {

    /**
     * Shared (static) dependency of the class under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR object (dependency / external resource).
     */
    @Mock
    private Property property;

    /**
     * The object under test.
     */
    private PropertyAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only passed through to the superclass,
        // therefore a simple mock is sufficient here.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a wrapped property and the accessor delegating to it
        accessor = new PropertyAccessorR4B(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        property = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    @Test
    void test_GetDefinition_ReturnsDefinitionOfWrappedProperty() {
        // Given
        when(property.getDefinition()).thenReturn("Lorem ipsum");
        // When
        final var definition = accessor.getDefinition();
        // Then
        assertThat(definition).contains("Lorem ipsum");
        verify(property).getDefinition();
    }

    @Test
    void test_GetDefinition_ReturnsNullIfWrappedPropertyHasNoDefinition() {
        // Given
        when(property.getDefinition()).thenReturn(null);
        // When
        final var definition = accessor.getDefinition();
        // Then
        assertNull(definition);
        verify(property).getDefinition();
    }

    /**
     * Scenario: a typical FHIR element definition (as produced by the FHIR core definitions)
     * is returned unchanged by the accessor.
     */
    @Test
    void test_GetDefinition_ReturnsTypicalFhirDefinitionUnchanged() {
        // Given
        final var fhirDefinition = "Base StructureDefinition for Patient Resource";
        when(property.getDefinition()).thenReturn(fhirDefinition);
        // When
        final var definition = accessor.getDefinition();
        // Then: the value must be identical (no trimming, escaping or wrapping)
        assertThat(definition).isEqualTo(fhirDefinition);
        verify(property).getDefinition();
    }

    /**
     * Scenario: the accessor must return the very same {@link String} instance provided by the
     * wrapped property - i.e. no copy, conversion or caching takes place.
     */
    @Test
    void test_GetDefinition_ReturnsSameStringInstanceAsProvidedByWrappedProperty() {
        // Given
        final var definition = new String("Definition of the element 'Patient.name'");
        when(property.getDefinition()).thenReturn(definition);
        // When
        final var actual = accessor.getDefinition();
        // Then
        assertThat(actual).isSameAs(definition);
        verify(property).getDefinition();
    }

    /**
     * Scenario matrix: different definition values (including {@code null}, empty string,
     * blanks, unicode, XML/HTML fragments and very long texts) have to be forwarded verbatim.
     */
//     @ParameterizedTest(name = "[{index}] definition = \"{0}\"")
//     @NullAndEmptySource
//     @ValueSource(strings = { " ", "\t\n", "A definition with special characters: &<>\"'", "Umlauts & symbols: äöüÄÖÜß – § € ✔", "Line1\nLine2\r\nLine3", "<div xmlns=\"http://www.w3.org/1999/xhtml\"><b>Definition</b></div>", // a rather long definition text
//     "0123456789".repeat(64) })
//     void test_GetDefinition_ForwardsAnyDefinitionValueVerbatim(final String definition) {
//         // Given
//         when(property.getDefinition()).thenReturn(definition);
//         // When
//         final var actual = accessor.getDefinition();
//         // Then
//         assertThat(actual).isEqualTo(definition);
//         verify(property).getDefinition();
//     }

    /**
     * Scenario: {@code getDefinition()} is a live view on the wrapped property - every invocation
     * triggers a new call on the delegate, so changes of the delegate are reflected immediately.
     */
    @Test
    void test_GetDefinition_ReflectsCurrentStateOfWrappedPropertyOnEveryInvocation() {
        // Given: consecutive answers simulate a property whose definition changes over time
        when(property.getDefinition()).thenReturn("first definition").thenReturn("second definition");
        // When / Then
        assertThat(accessor.getDefinition()).isEqualTo("first definition");
        assertThat(accessor.getDefinition()).isEqualTo("second definition");
        verify(property, times(2)).getDefinition();
    }

    /**
     * Scenario: repeated invocations are idempotent and always delegate exactly once per call
     * (no internal result caching inside the accessor).
     */
    @Test
    void test_GetDefinition_DelegatesOncePerInvocationWithoutCaching() {
        // Given
        when(property.getDefinition()).thenReturn("Stable definition");
        // When
        final var first = accessor.getDefinition();
        final var second = accessor.getDefinition();
        final var third = accessor.getDefinition();
        // Then
        assertThat(first).isEqualTo("Stable definition");
        assertThat(second).isEqualTo(first);
        assertThat(third).isEqualTo(first);
        verify(property, times(3)).getDefinition();
    }

    /**
     * Scenario: the accessor cache is only handed over to the superclass and must not be used
     * while resolving the definition.
     */
    @Test
    void test_GetDefinition_DoesNotInteractWithAccessorCache() {
        // Given
        when(property.getDefinition()).thenReturn("Cached? No - plain delegation.");
        // When
        final var definition = accessor.getDefinition();
        // Then
        assertThat(definition).isNotBlank();
        verify(property).getDefinition();
        verifyNoInteractions(cache);
    }

    /**
     * Scenario: the accessor built in {@code setupBeforeEach} keeps its reference to the wrapped
     * property; re-building the accessor with another property yields the corresponding definition.
     * (Re-initialisation inside the test method, because the shared fixture does not fit here.)
     */
    @Test
    void test_GetDefinition_UsesThePropertyPassedToTheConstructor() {
        // Given: a second, independently mocked property
        final var otherProperty = mock(Property.class);
        when(otherProperty.getDefinition()).thenReturn("Definition of another property");
        final var otherAccessor = new PropertyAccessorR4B(cache, otherProperty);
        // When
        final var otherDefinition = otherAccessor.getDefinition();
        // unstubbed -> null
        final var fixtureDefinition = accessor.getDefinition();
        // Then
        assertThat(otherDefinition).isEqualTo("Definition of another property");
        assertNull(fixtureDefinition);
        verify(otherProperty).getDefinition();
        verify(property).getDefinition();
    }
}