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
import static org.mockito.Mockito.when;

import de.fhlintstone.accessors.IAccessorCache;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("UnitTest")
class ElementDefinitionBindingComponentAccessorR5Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ElementDefinitionBindingComponentAccessorR5.class)
                .withRedefinedSuperclass()
                .withPrefabValues(Element.class, new StringType("red"), new StringType("blue"))
                .withPrefabValues(
                        ElementDefinitionBindingComponent.class,
                        new ElementDefinitionBindingComponent(
                                org.hl7.fhir.r5.model.Enumerations.BindingStrength.REQUIRED),
                        new ElementDefinitionBindingComponent(
                                org.hl7.fhir.r5.model.Enumerations.BindingStrength.PREFERRED))
                .withPrefabValues(Base.class, new StringType("red"), new StringType("blue"))
                .verify();
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "REQUIRED   , REQUIRED   ",
                "EXTENSIBLE , EXTENSIBLE ",
                "PREFERRED  , PREFERRED  ",
                "EXAMPLE    , EXAMPLE    ",
                "NULL       , (empty)    ",
                "(null)     , (empty)    "
            },
            nullValues = {"(null)", "(empty)"})
    void test_GetStrength(
            org.hl7.fhir.r5.model.Enumerations.BindingStrength modelStrength,
            de.fhlintstone.accessors.model.BindingStrength mappedStrength) {
        final var wrapped = mock(ElementDefinitionBindingComponent.class);
        if (modelStrength == null) {
            when(wrapped.hasStrength()).thenReturn(false);
        } else {
            when(wrapped.hasStrength()).thenReturn(true);
            when(wrapped.getStrength()).thenReturn(modelStrength);
        }
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionBindingComponentAccessorR5(cache, wrapped);
        if (mappedStrength == null) {
            assertThat(accessor.getStrength()).isEmpty();
        } else {
            assertThat(accessor.getStrength()).contains(mappedStrength);
        }
    }

    @Test
    void test_GetValueSet_WithoutValue() {
        final var wrapped = mock(ElementDefinitionBindingComponent.class);
        when(wrapped.hasValueSet()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionBindingComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getValueSet()).isEmpty();
    }

    @Test
    void test_GetValueSet_WithValue() {
        final var wrapped = mock(ElementDefinitionBindingComponent.class);
        when(wrapped.hasValueSet()).thenReturn(true);
        when(wrapped.getValueSet()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionBindingComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getValueSet()).contains("Lorem ipsum");
    }
}
