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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionBindingComponentAccessorR4B_getValueSet_Test {

    /**
     * Mocked dependency (accessor cache / accessor factory).
     */
    private static IAccessorCache cache;

    /**
     * Mocked wrapped model object.
     */
    private ElementDefinitionBindingComponent bindingComponent;

    /**
     * The object under test.
     */
    private ElementDefinitionBindingComponentAccessorR4B accessor;

    @Mock
    private IAccessorCache unusedCacheMock;

    @BeforeAll
    static void setupBeforeAll() {
        // Static resources (if any) are created once before all tests.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a mocked wrapped component and a mocked cache
        bindingComponent = mock(ElementDefinitionBindingComponent.class);
        accessor = new ElementDefinitionBindingComponentAccessorR4B(cache, bindingComponent);
        assertNotNull(accessor, "The accessor must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        bindingComponent = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Creates a fresh accessor wrapping the given real model component. The accessor is re-created
     * inside the test function so that the {@code @BeforeEach} mock stays untouched.
     *
     * @param component the real HAPI binding component to wrap
     * @return a new accessor instance, never {@code null}
     */
    private ElementDefinitionBindingComponentAccessorR4B accessorFor(final ElementDefinitionBindingComponent component) {
        final ElementDefinitionBindingComponentAccessorR4B localAccessor = new ElementDefinitionBindingComponentAccessorR4B(cache, component);
        assertNotNull(localAccessor, "The accessor must have been created.");
        return localAccessor;
    }

    @Test
    void test_GetValueSet_WithoutValue() {
        // GIVEN
        when(bindingComponent.hasValueSet()).thenReturn(false);
        // WHEN
        final Optional<String> result = accessor.getValueSet();
        // THEN
        assertNotNull(result, "The result must never be null.");
        assertTrue(result.isEmpty(), "The result must be empty.");
        assertFalse(result.isPresent(), "No value set must not be reported as present.");
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetValueSet_WithValue() {
        // GIVEN
        when(bindingComponent.hasValueSet()).thenReturn(true);
        when(bindingComponent.getValueSet()).thenReturn("Lorem ipsum");
        // WHEN
        final Optional<String> result = accessor.getValueSet();
        // THEN
        assertNotNull(result, "The result must never be null.");
        assertTrue(result.isPresent(), "The result must be present.");
        assertEquals("Lorem ipsum", result.get());
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetValueSet_WithEmptyValue() {
        // GIVEN
        when(bindingComponent.hasValueSet()).thenReturn(true);
        when(bindingComponent.getValueSet()).thenReturn("");
        // WHEN
        final Optional<String> result = accessor.getValueSet();
        // THEN
        assertNotNull(result, "The result must never be null.");
        assertTrue(result.isPresent(), "An (empty) string is still a value.");
        assertEquals("", result.get());
        verifyNoInteractions(cache);
    }

    /**
     * Happy path with a genuine HAPI R4B object: a value set URL is configured, therefore
     * {@code hasValueSet()} is {@code true} and the {@code if} branch must be executed.
     */
    @Test
    @DisplayName("getValueSet(): real model with configured value set URL -> Optional.of(url)")
    void test_GetValueSet_RealModel_ValueSetIsPresent() {
        // GIVEN
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");
        final ElementDefinitionBindingComponentAccessorR4B realAccessor = accessorFor(component);
        // sanity check of the fixture itself
        assertTrue(component.hasValueSet(), "The fixture must contain a value set.");
        // WHEN
        final Optional<String> result = realAccessor.getValueSet();
        // THEN
        assertAll(() -> assertNotNull(result, "The result must never be null."), () -> assertTrue(result.isPresent(), "The value set must be present."), () -> assertEquals("http://hl7.org/fhir/ValueSet/administrative-gender", result.get()), () -> assertEquals(Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"), result));
        verifyNoInteractions(cache);
    }

    /**
     * Only the {@code valueSet} field drives the decision: additional populated sub-elements
     * (extensions, id, short description) must be ignored by {@code getValueSet()}.
     */
    @Test
    @DisplayName("getValueSet(): other populated fields do not influence the result")
    void test_GetValueSet_RealModel_OtherPopulatedFieldsAreIgnored() {
        // GIVEN
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setId("binding-1");
        component.setValueSet("http://example.org/fhir/ValueSet/custom-codes");
        final ElementDefinitionBindingComponentAccessorR4B realAccessor = accessorFor(component);
        // WHEN
        final Optional<String> result = realAccessor.getValueSet();
        // THEN
        assertAll(() -> assertNotNull(result, "The result must never be null."), () -> assertTrue(result.isPresent(), "The value set must be present."), () -> assertEquals("http://example.org/fhir/ValueSet/custom-codes", result.get()));
        verifyNoInteractions(cache);
    }

    /**
     * Boundary case: an explicitly assigned empty string value set is considered "absent" by the
     * underlying HAPI model ({@code hasValueSet() == false}), therefore the {@code else} branch
     * (empty {@link Optional}) is exercised.
     */
    @Test
    @DisplayName("getValueSet(): empty value set string -> treated as absent -> Optional.empty()")
    void test_GetValueSet_RealModel_EmptyStringIsAbsent() {
        // GIVEN
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet("");
        final ElementDefinitionBindingComponentAccessorR4B realAccessor = accessorFor(component);
        // documentation of the HAPI behaviour used by the focal method
        assertFalse(component.hasValueSet(), "HAPI marks an empty primitive as absent.");
        // WHEN
        final Optional<String> result = realAccessor.getValueSet();
        // THEN
        assertAll(() -> assertNotNull(result, "The result must never be null."), () -> assertTrue(result.isEmpty(), "An empty value set is treated as 'not present'."), () -> assertFalse(result.isPresent(), "No value set must not be reported as present."));
        verifyNoInteractions(cache);
    }

    /**
     * A freshly created component without any value set must yield an empty {@link Optional}
     * (defensive check for the {@code else} branch).
     */
    @Test
    @DisplayName("getValueSet(): brand new component without value set -> Optional.empty()")
    void test_GetValueSet_RealModel_NothingConfigured() {
        // GIVEN
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4B realAccessor = accessorFor(component);
        // WHEN
        final Optional<String> result = realAccessor.getValueSet();
        // THEN
        assertNotNull(result, "The result must never be null.");
        assertTrue(result.isEmpty(), "Nothing was configured, so the result must be empty.");
        verifyNoInteractions(cache);
    }

    /**
     * The accessor holds a reference to the wrapped component: removing/resetting the value set
     * after construction must be reflected by the next call (no caching inside the accessor).
     */
    @Test
    @DisplayName("getValueSet(): value set removed afterwards -> Optional.empty()")
    void test_GetValueSet_RealModel_ValueSetRemovedAfterwards() {
        // GIVEN
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");
        final ElementDefinitionBindingComponentAccessorR4B realAccessor = accessorFor(component);
        assertEquals(Optional.of("http://hl7.org/fhir/ValueSet/administrative-gender"), realAccessor.getValueSet());
        // WHEN the value set is reset
        component.setValueSet(null);
        final Optional<String> result = realAccessor.getValueSet();
        // THEN
        assertNotNull(result, "The result must never be null.");
        assertTrue(result.isEmpty(), "After resetting the value set the result must be empty.");
        verifyNoInteractions(cache);
    }

    /**
     * Parameterized coverage of {@code getValueSet()} with different value set strings.
     * Every non-empty string must be returned inside a present {@link Optional}; the empty string
     * is treated as absent by HAPI and therefore yields an empty {@link Optional}.
     */
    @ParameterizedTest(name = "#{index}: valueSet=\"{0}\" -> present={1}")
    @CsvSource({ "http://hl7.org/fhir/ValueSet/administrative-gender,true", "http://example.org/fhir/ValueSet/custom-codes,true", "http://hl7.org/fhir/ValueSet/v3-ActCode,true", "urn:oid:2.16.840.1.113883.2.9.3.3.10,true", "http://localhost:8080/fhir/ValueSet/local?tag=a,b,true", "'',false" })
    @DisplayName("getValueSet(): parameterized value set strings")
    void test_GetValueSet_Parameterized(final String valueSet, final boolean expectedPresent) {
        // GIVEN
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet(valueSet);
        final ElementDefinitionBindingComponentAccessorR4B realAccessor = accessorFor(component);
        // WHEN
        final Optional<String> result = realAccessor.getValueSet();
        // THEN
        assertAll(() -> assertNotNull(result, "The result must never be null."), () -> assertEquals(expectedPresent, result.isPresent(), "Presence must match the expectation for value set '" + valueSet + "'."), () -> {
            if (expectedPresent) {
                assertEquals(valueSet, result.get());
            }
        });
        verifyNoInteractions(cache);
    }

    /**
     * Repeated invocations must deliver a stable, side-effect free result and must never touch
     * the injected accessor cache.
     */
    @Test
    @DisplayName("getValueSet(): repeated calls are stable and cache-free")
    void test_GetValueSet_RepeatedCallsAreStable() {
        // GIVEN
        ElementDefinitionBindingComponent component = new ElementDefinitionBindingComponent();
        component.setValueSet("http://hl7.org/fhir/ValueSet/administrative-gender");
        final ElementDefinitionBindingComponentAccessorR4B realAccessor = accessorFor(component);
        // WHEN
        final Optional<String> first = realAccessor.getValueSet();
        final Optional<String> second = realAccessor.getValueSet();
        // THEN
        assertAll(() -> assertEquals(first, second, "Repeated calls must return equal results."), () -> assertTrue(first.isPresent(), "The value set must be present."), () -> assertEquals("http://hl7.org/fhir/ValueSet/administrative-gender", first.get()), () -> assertEquals("http://hl7.org/fhir/ValueSet/administrative-gender", component.getValueSet(), "The wrapped component must not be modified."));
        verifyNoInteractions(cache);
    }
}
