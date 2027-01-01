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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.mockito.Mockito.times;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionBindingComponentAccessorR4_getStrength_Test {

    /**
     * Shared (stateless) dependency of the accessor under test.
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR R4 model object.
     */
    private ElementDefinitionBindingComponent bindingComponent;

    /**
     * The accessor instance under test.
     */
    private ElementDefinitionBindingComponentAccessorR4 accessor;

    @Mock
    private IAccessorCache mockCache;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is stateless for this unit test, a single
        // shared instance is sufficient for all test cases.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // given
        bindingComponent = mock(ElementDefinitionBindingComponent.class);
        accessor = new ElementDefinitionBindingComponentAccessorR4(cache, bindingComponent);
        assertNotNull(accessor);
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
     * Provides every FHIR R4 binding strength together with its expected accessor counterpart.
     *
     * @return stream of argument pairs (FHIR value, expected internal value)
     */
    static Stream<Arguments> strengthMappingProvider() {
        return Stream.of(Arguments.of(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED, BindingStrength.REQUIRED), Arguments.of(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE, BindingStrength.EXTENSIBLE), Arguments.of(org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED, BindingStrength.PREFERRED), Arguments.of(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE, BindingStrength.EXAMPLE));
    }

    @Test
    void testGetStrength_WhenRequired_ThenRequiredIsReturned() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED);
        // when
        final Optional<BindingStrength> result = accessor.getStrength();
        // then
        assertTrue(result.isPresent(), "A strength value must be present.");
        assertEquals(BindingStrength.REQUIRED, result.get());
    }

    @Test
    void testGetStrength_WhenExtensible_ThenExtensibleIsReturned() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXTENSIBLE);
        // when
        final Optional<BindingStrength> result = accessor.getStrength();
        // then
        assertTrue(result.isPresent(), "A strength value must be present.");
        assertEquals(BindingStrength.EXTENSIBLE, result.get());
    }

    @Test
    void testGetStrength_WhenPreferred_ThenPreferredIsReturned() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED);
        // when
        final Optional<BindingStrength> result = accessor.getStrength();
        // then
        assertTrue(result.isPresent(), "A strength value must be present.");
        assertEquals(BindingStrength.PREFERRED, result.get());
    }

    @Test
    void testGetStrength_WhenExample_ThenExampleIsReturned() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE);
        // when
        final Optional<BindingStrength> result = accessor.getStrength();
        // then
        assertTrue(result.isPresent(), "A strength value must be present.");
        assertEquals(BindingStrength.EXAMPLE, result.get());
    }

    @Test
    void testGetStrength_WhenNoStrengthIsSet_ThenEmptyOptionalIsReturned() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(false);
        // when
        final Optional<BindingStrength> result = accessor.getStrength();
        // then
        assertFalse(result.isPresent(), "No strength value must be mapped.");
        verify(bindingComponent, never()).getStrength();
    }

    /**
     * Scenario: exhaustive check of the whole mapping table implemented by the focal method.
     * Expected: each FHIR strength is translated into exactly the corresponding internal value.
     */
    @ParameterizedTest(name = "[{index}] FHIR strength ''{0}'' -> ''{1}''")
    @MethodSource("strengthMappingProvider")
    void testGetStrength_ForEverySupportedStrength_ThenCorrespondingValueIsReturned(final org.hl7.fhir.r4.model.Enumerations.BindingStrength fhirStrength, final BindingStrength expectedStrength) {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(fhirStrength);
        // when
        final Optional<BindingStrength> result = accessor.getStrength();
        // then
        assertTrue(result.isPresent(), () -> "A strength value must be present for FHIR value '" + fhirStrength + "'.");
        assertEquals(expectedStrength, result.get());
        verify(bindingComponent).hasStrength();
        verify(bindingComponent).getStrength();
    }

    /**
     * Scenario: the accessor is queried twice while the underlying model changes between the calls.
     * Expected: the accessor always reads the current state of the wrapped component (no caching),
     * therefore the first call yields {@code required} and the second one {@code example}.
     */
    @Test
    void testGetStrength_WhenCalledTwice_ThenCurrentModelValueIsAlwaysUsed() {
        // given
        when(bindingComponent.hasStrength()).thenReturn(true);
        when(bindingComponent.getStrength()).thenReturn(org.hl7.fhir.r4.model.Enumerations.BindingStrength.REQUIRED).thenReturn(org.hl7.fhir.r4.model.Enumerations.BindingStrength.EXAMPLE);
        // when
        final Optional<BindingStrength> firstResult = accessor.getStrength();
        final Optional<BindingStrength> secondResult = accessor.getStrength();
        // then
        assertEquals(BindingStrength.REQUIRED, firstResult.orElse(null), "First invocation must reflect the initial model value.");
        assertEquals(BindingStrength.EXAMPLE, secondResult.orElse(null), "Second invocation must reflect the updated model value.");
        verify(bindingComponent, times(2)).hasStrength();
        verify(bindingComponent, times(2)).getStrength();
    }

    /**
     * Scenario: instead of a mock, a genuine HAPI FHIR R4 model object is wrapped.
     * Expected: the mapping also works end-to-end for a real {@code ElementDefinitionBindingComponent}.
     */
    @Test
    void testGetStrength_WhenRealModelObjectIsWrapped_ThenMappedValueIsReturned() {
        // given
        final ElementDefinitionBindingComponent realComponent = new ElementDefinitionBindingComponent();
        realComponent.setStrength(org.hl7.fhir.r4.model.Enumerations.BindingStrength.PREFERRED);
        final ElementDefinitionBindingComponentAccessorR4 realAccessor = new ElementDefinitionBindingComponentAccessorR4(cache, realComponent);
        assertNotNull(realAccessor);
        // when
        final Optional<BindingStrength> result = realAccessor.getStrength();
        // then
        assertTrue(result.isPresent(), "A strength value must be present.");
        assertEquals(BindingStrength.PREFERRED, result.get());
    }

    /**
     * Scenario: a genuine HAPI FHIR R4 model object without any strength element.
     * Expected: an empty {@link Optional} is returned.
     */
    @Test
    void testGetStrength_WhenRealModelObjectHasNoStrength_ThenEmptyOptionalIsReturned() {
        // given
        final ElementDefinitionBindingComponent realComponent = new ElementDefinitionBindingComponent();
        final ElementDefinitionBindingComponentAccessorR4 realAccessor = new ElementDefinitionBindingComponentAccessorR4(cache, realComponent);
        assertNotNull(realAccessor);
        // when
        final Optional<BindingStrength> result = realAccessor.getStrength();
        // then
        assertFalse(result.isPresent(), "No strength value must be mapped.");
    }
}
