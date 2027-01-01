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
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConceptDefinitionComponentAccessorR4_getDisplay_Test {

    /**
     * Mocked dependency of the target class (accessor cache / factory).
     */
    private static IAccessorCache cache;

    /**
     * Mocked wrapped FHIR R4 element used by the target class.
     */
    private ConceptDefinitionComponent wrapped;

    /**
     * Instance under test.
     */
    private ConceptDefinitionComponentAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        cache = mock(IAccessorCache.class);
        wrapped = mock(ConceptDefinitionComponent.class);
        accessor = new ConceptDefinitionComponentAccessorR4(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        wrapped = null;
        cache = null;
    }

    /**
     * Supplies all data driven variants of the group
     * {@code testGetDisplayReturnsValueWhenDisplayIsSet}:
     * <ol>
     *   <li>happy path with a normal display text,</li>
     *   <li>boundary case with a blank-only display text,</li>
     *   <li>robustness case with unicode, emoji and XML markup sensitive characters,</li>
     *   <li>boundary/performance case with a very large display text.</li>
     * </ol>
     */
    static Stream<Arguments> displayValueProvider() {
        final String largeDisplay = String.join("", Collections.nCopies(100_000, "a"));
        return Stream.of(Arguments.of("Acute pharyngitis", "Acute pharyngitis", "Happy path: set display -> present Optional with identical value"), Arguments.of("  padded display  ", "  padded display  ", "Boundary: surrounding whitespace is preserved and never trimmed"), Arguments.of("Heart failure \u00e4\u00f6\u00fc \uD83D\uDE00 <>&\"", "Heart failure \u00e4\u00f6\u00fc \uD83D\uDE00 <>&\"", "Robustness: unicode, emoji and markup sensitive characters stay verbatim"), Arguments.of(largeDisplay, largeDisplay, "Boundary/performance: 100000 character display is passed through unchanged"));
    }

    @Test
    void test_GetDisplay_WithoutValue() {
        when(wrapped.hasDisplay()).thenReturn(false);
        final Optional<String> display = accessor.getDisplay();
        assertThat(display).isEmpty();
        verify(wrapped).hasDisplay();
        verifyNoMoreInteractions(wrapped);
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetDisplay_WithValue() {
        when(wrapped.hasDisplay()).thenReturn(true);
        when(wrapped.getDisplay()).thenReturn("Lorem ipsum");
        final Optional<String> display = accessor.getDisplay();
        assertThat(display).contains("Lorem ipsum");
        verify(wrapped).hasDisplay();
        verify(wrapped).getDisplay();
        verifyNoMoreInteractions(wrapped);
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetDisplay_EmptyString() {
        when(wrapped.hasDisplay()).thenReturn(true);
        when(wrapped.getDisplay()).thenReturn("");
        final Optional<String> display = accessor.getDisplay();
        assertThat(display).contains("");
        assertThat(display.get()).isEmpty();
    }

    /**
     * Data driven test for the group {@code testGetDisplayReturnsValueWhenDisplayIsSet}.
     *
     * <p>For every variant a fresh, real {@link ConceptDefinitionComponent} is created and
     * wrapped into a new accessor instance (the mocks created in {@code @BeforeEach} do not
     * model the value semantics of HAPI and are therefore replaced here).</p>
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("displayValueProvider")
    void test_GetDisplay_ReturnsValueWhenDisplayIsSet(final String displayValue, final String expectedDisplay, final String scenario) {
        // --- Arrange: build a genuine HAPI element carrying the display value ---------------
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent().setDisplay(displayValue);
        // Re-initialize the instance under test with the real (non-mocked) element.
        final ConceptDefinitionComponentAccessorR4 localAccessor = new ConceptDefinitionComponentAccessorR4(cache, concept);
        // Sanity check of the fixture itself: HAPI must consider the value as present.
        assertTrue(concept.hasDisplay(), "Fixture error: HAPI must report hasDisplay() == true for '" + scenario + "'");
        // --- Act ---------------------------------------------------------------------------
        final Optional<String> display = localAccessor.getDisplay();
        // --- Assert ------------------------------------------------------------------------
        assertNotNull(display, "getDisplay() must never return null, but an Optional");
        assertTrue(display.isPresent(), "Optional must be present when a display is set");
        assertEquals(expectedDisplay, display.get(), "The display value must be returned byte-for-byte (" + scenario + ")");
        // The accessor must not alter the wrapped element while reading the display.
        assertEquals(displayValue, concept.getDisplay());
        // The accessor cache is irrelevant for this focal method.
        verifyNoInteractions(cache);
    }

    /**
     * Additional guard for the boundary case: a blank display string must neither be
     * trimmed nor collapsed into an empty {@link Optional}.
     */
    @Test
    void test_GetDisplay_BlankValueIsNotTrimmedNorCollapsed() {
        when(wrapped.hasDisplay()).thenReturn(true);
        when(wrapped.getDisplay()).thenReturn("   ");
        final Optional<String> display = accessor.getDisplay();
        assertThat(display).isPresent();
        assertThat(display.get()).isEqualTo("   ");
        assertThat(display.get()).isNotEqualTo("");
        assertThat(display.get().trim()).isEqualTo("");
        verify(wrapped).hasDisplay();
        verify(wrapped).getDisplay();
        verifyNoMoreInteractions(wrapped);
        verifyNoInteractions(cache);
    }

    /**
     * Repeated invocations must deliver a stable result (the accessor is a stateless
     * view onto the wrapped element and must not consume/clear any value).
     */
    @Test
    void test_GetDisplay_IsIdempotent() {
        when(wrapped.hasDisplay()).thenReturn(true);
        when(wrapped.getDisplay()).thenReturn("Chronic obstructive airway disease");
        final Optional<String> first = accessor.getDisplay();
        final Optional<String> second = accessor.getDisplay();
        assertThat(first).contains("Chronic obstructive airway disease");
        assertThat(second).contains("Chronic obstructive airway disease");
        assertEquals(first, second);
        verify(wrapped, times(2)).hasDisplay();
        verify(wrapped, times(2)).getDisplay();
        verifyNoMoreInteractions(wrapped);
        verifyNoInteractions(cache);
    }
}
