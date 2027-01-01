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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConceptDefinitionComponentAccessorR5_getDisplay_Test {

    /**
     * Shared (stateless) dependency of the class under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR element (external resource).
     */
    private ConceptDefinitionComponent concept;

    /**
     * The object under test.
     */
    private ConceptDefinitionComponentAccessorR5 accessor;

    /**
     * Display value containing unicode, markup and quote characters (must be passed through verbatim).
     */
    private static final String SPECIAL_DISPLAY = "D\u00e9fault \u2014 special <chars> & \"quotes\"";

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is stateless for this test, therefore it is created once for all tests.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked wrapped concept definition component ...
        concept = mock(ConceptDefinitionComponent.class);
        // ... and the accessor under test wrapping it.
        accessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        concept = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Re-binds the object under test to a real (i.e. non mocked) HAPI R5 resource. This is required
     * whenever the {@link #setupBeforeEach()} mock does not fit the scenario under consideration.
     *
     * @param realConcept the genuine FHIR resource to wrap
     */
    private void wrapRealConcept(final ConceptDefinitionComponent realConcept) {
        concept = realConcept;
        accessor = new ConceptDefinitionComponentAccessorR5(cache, concept);
    }

    static Stream<Arguments> conceptsCarryingADisplayValue() {
        return // simple, typical value
        Stream.// simple, typical value
        of(// boundary: HAPI only checks for null/empty, a blank is still "present"
        Arguments.of(new ConceptDefinitionComponent().setDisplay("Simple Pneumonia"), "Simple Pneumonia"), // unicode / markup / quotes must not be escaped, truncated or modified
        Arguments.of(new ConceptDefinitionComponent().setDisplay(" "), " "), // a fully populated concept (children + properties) still yields the display value
        Arguments.of(new ConceptDefinitionComponent().setDisplay(SPECIAL_DISPLAY), SPECIAL_DISPLAY), Arguments.of(fullyPopulatedConcept(), "A"));
    }

    /**
     * Builds a concept that carries code, definition, child concepts and a property.
     */
//     private static ConceptDefinitionComponent fullyPopulatedConcept() {
//         final ConceptDefinitionComponent result = new ConceptDefinitionComponent();
//         result.setCode("a");
//         result.setDisplay("A");
//         result.setDefinition("A concept carrying child concepts and properties");
//         // a child concept
//         final ConceptDefinitionComponent child = new ConceptDefinitionComponent();
//         child.setCode("child");
//         child.setDisplay("Child Concept");
//         result.addChild(child);
//         // the property value/type is irrelevant for getDisplay(), it only proves that the accessor
//         // reads the display element and nothing else
//         final CodeSystem.ConceptPropertyComponent property = new CodeSystem.ConceptPropertyComponent();
//         result.addProperty(property);
//         return result;
//     }

    static Stream<Arguments> conceptsWithoutADisplayValue() {
        return // freshly created concept, display element == null
        Stream.// freshly created concept, display element == null
        of(// boundary: HAPI's hasDisplay() is false for an explicitly set empty string
        Arguments.of("fresh concept", new ConceptDefinitionComponent()), // other elements are populated, but the display is not
        Arguments.of("explicitly empty display", new ConceptDefinitionComponent().setDisplay("")), Arguments.of("concept carrying other elements only", new ConceptDefinitionComponent().setCode("code-only")));
    }

    static Stream<Arguments> displayElementsWithoutAValue() {
        // id only primitive element
        final StringType idOnly = new StringType();
        idOnly.setId("display-id");
        // primitive element carrying only an extension
        final StringType extended = new StringType();
        extended.addExtension(new Extension().setUrl("http://example.org/structure/display-ext").setValue(new BooleanType(true)));
        return Stream.of(Arguments.of("id only element", new ConceptDefinitionComponent().setDisplayElement(idOnly)), Arguments.of("empty StringType element", new ConceptDefinitionComponent().setDisplayElement(new StringType(""))), Arguments.of("element with extension only", new ConceptDefinitionComponent().setDisplayElement(extended)));
    }

    @Test
    void test_GetDisplay_WithoutValue() {
        // Given
        when(concept.hasDisplay()).thenReturn(false);
        // When
        final Optional<String> result = accessor.getDisplay();
        // Then
        assertNotNull(result, "The returned value must never be null.");
        assertTrue(result.isEmpty(), "Expected an empty Optional, but was: " + result);
        assertEquals(Optional.empty(), result);
        verify(concept, never()).getDisplay();
    }

    @Test
    void test_GetDisplay_WithValue() {
        // Given
        when(concept.hasDisplay()).thenReturn(true);
        when(concept.getDisplay()).thenReturn("Lorem ipsum");
        // When
        final Optional<String> result = accessor.getDisplay();
        // Then
        assertNotNull(result, "The returned value must never be null.");
        assertTrue(result.isPresent(), "Expected a present Optional.");
        assertEquals("Lorem ipsum", result.get());
        verify(concept).getDisplay();
    }

    @Test
    void test_GetDisplay_WithEmptyStringValue() {
        // Given: the element reports a display, although it is an empty string
        when(concept.hasDisplay()).thenReturn(true);
        when(concept.getDisplay()).thenReturn("");
        // When
        final Optional<String> result = accessor.getDisplay();
        // Then
        assertTrue(result.isPresent(), "An empty display value must still be wrapped.");
        assertEquals("", result.get());
    }

    /**
     * Scenario: the underlying R5 concept carries a display value, therefore the <em>true</em>
     * branch of the {@code if} statement is taken and the value is wrapped in a present
     * {@link Optional}.
     *
     * <p>Covers: plain value, whitespace-only value (no trimming/normalisation), special/unicode
     * characters and a fully populated concept (children + properties).</p>
     */
    @ParameterizedTest(name = "[{index}] display = ''{1}''")
    @MethodSource("conceptsCarryingADisplayValue")
    void test_GetDisplay_WhenDisplayIsPresent(final ConceptDefinitionComponent realConcept, final String expectedDisplay) {
        // Given
        wrapRealConcept(realConcept);
        // When
        final Optional<String> result = accessor.getDisplay();
        // Then
        assertNotNull(result, "The returned value must never be null.");
        assertTrue(realConcept.hasDisplay(), "Fixture precondition: the concept must report a display.");
        assertTrue(result.isPresent(), "Expected a present Optional, but was: " + result);
        assertEquals(expectedDisplay, result.get(), "The display value must be returned verbatim.");
    }

    /**
     * Scenario: the underlying R5 concept carries no display value, therefore the <em>else</em>
     * branch is taken and an empty {@link Optional} (never {@code null}) is returned.
     *
     * <p>Covers: never set, explicitly set but empty, and a concept carrying other elements only.</p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("conceptsWithoutADisplayValue")
    void test_GetDisplay_WhenDisplayIsAbsent(final String scenario, final ConceptDefinitionComponent realConcept) {
        // Given
        wrapRealConcept(realConcept);
        // When
        final Optional<String> result = accessor.getDisplay();
        // Then
        assertNotNull(result, "The returned value must never be null - not even for an absent display.");
        assertFalse(realConcept.hasDisplay(), "Fixture precondition: the concept must not report a display.");
        assertTrue(result.isEmpty(), "Scenario '" + scenario + "': expected an empty Optional, but was: " + result);
        assertEquals(Optional.empty(), result);
    }

    @Test
    void test_GetDisplay_DoesNotInterfereWithOtherElements() {
        // Given: a concept carrying a code but no display (equivalent to setDisplay(null), which
        // HAPI R5 rejects - the element is therefore simply never created)
        wrapRealConcept(new ConceptDefinitionComponent().setCode("code-only"));
        // When
        final Optional<String> display = accessor.getDisplay();
        final Optional<String> code = accessor.getCode();
        // Then: getDisplay() takes the else branch ...
        assertTrue(display.isEmpty(), "Expected an empty Optional for the display, but was: " + display);
        // ... while the sibling accessors are unaffected.
        assertEquals(Optional.of("code-only"), code);
    }

    @Test
    void test_GetDisplay_IsRepeatableAndDelegatesLive() {
        // Given
        final ConceptDefinitionComponent realConcept = new ConceptDefinitionComponent().setDisplay("First");
        wrapRealConcept(realConcept);
        // When/Then: repeated invocations are idempotent, nothing is cached or consumed
        assertEquals(Optional.of("First"), accessor.getDisplay(), "First invocation.");
        assertEquals(Optional.of("First"), accessor.getDisplay(), "Second invocation must return the same result.");
        // When the wrapped resource changes, the accessor reflects it (live delegation, no snapshot)
        realConcept.setDisplay("Second");
        assertEquals(Optional.of("Second"), accessor.getDisplay(), "The accessor must delegate live to the concept.");
        // ... including the branch switch from true to false at runtime
        realConcept.setDisplayElement(null);
        assertTrue(accessor.getDisplay().isEmpty(), "After clearing the element the accessor must return empty.");
    }

    @Test
    void test_GetDisplay_DoesNotModifyTheWrappedConcept() {
        // Given
        final ConceptDefinitionComponent realConcept = new ConceptDefinitionComponent().setDisplay("Stable");
        wrapRealConcept(realConcept);
        // When
        final Optional<String> result = accessor.getDisplay();
        // Then: read-only contract - the FHIR resource is left untouched
        assertEquals(Optional.of("Stable"), result);
        assertTrue(realConcept.hasDisplay(), "hasDisplay() must still be true after getDisplay().");
        assertEquals("Stable", realConcept.getDisplay(), "The stored display value must not be modified.");
    }

    @Test
    void test_GetDisplay_WithNullWrappedConcept() {
        // Expectation: a null FHIR resource must not be silently mapped to Optional.empty().
        // The failure surfaces either at construction time (if the super class validates its
        // argument) or when getDisplay() dereferences the wrapped concept - both are NPEs.
        assertThrows(NullPointerException.class, () -> {
            final ConceptDefinitionComponentAccessorR5 nullWrappingAccessor = new ConceptDefinitionComponentAccessorR5(cache, null);
            nullWrappingAccessor.getDisplay();
        }, "A null wrapped concept must raise a NullPointerException instead of returning an empty Optional.");
    }

    @Test
    void test_GetDisplay_WhenDisplayElementIsExplicitlyCleared() {
        // Given: a concept whose display element is explicitly removed through the primitive API
        final ConceptDefinitionComponent realConcept = new ConceptDefinitionComponent().setDisplay("temporarily set");
        realConcept.setDisplayElement(null);
        wrapRealConcept(realConcept);
        // When
        final Optional<String> result = accessor.getDisplay();
        // Then: clearing the element is equivalent to never having set a display
        assertTrue(result.isEmpty(), "A cleared display element must yield an empty Optional.");
        assertFalse(realConcept.hasDisplayElement(), "The display element must be absent.");
        assertFalse(realConcept.hasDisplay(), "The concept must not report a display value.");
    }

    /**
     * Scenario: the display <em>element</em> exists ({@code hasDisplayElement() == true}) but carries
     * no value ({@code hasDisplay() == false}). The accessor must base its decision solely on the
     * string value and therefore return an empty {@link Optional}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("displayElementsWithoutAValue")
    void test_GetDisplay_WhenDisplayElementExistsButCarriesNoValue(final String scenario, final ConceptDefinitionComponent realConcept) {
        // Given
        wrapRealConcept(realConcept);
        // Sanity check of the fixture: element exists, but no value
        assertTrue(realConcept.hasDisplayElement(), "Scenario '" + scenario + "': the display element must exist.");
        assertFalse(realConcept.hasDisplay(), "Scenario '" + scenario + "': the display element must carry no value.");
        // When
        final Optional<String> result = accessor.getDisplay();
        // Then
        assertTrue(result.isEmpty(), "Scenario '" + scenario + "': expected an empty Optional, but was: " + result);
        assertEquals(Optional.empty(), result);
    }

    @Test
    void test_GetDisplay_WhenDisplayElementIsSetViaPrimitiveApi() {
        // Given: positive control - the very same value set through setDisplayElement(...)
        wrapRealConcept(new ConceptDefinitionComponent().setDisplayElement(new StringType("Wrapped Value")));
        // When
        final Optional<String> result = accessor.getDisplay();
        // Then: both construction routes lead to the identical true-branch result
        assertTrue(result.isPresent(), "Expected a present Optional.");
        assertEquals("Wrapped Value", result.get());
    }
}