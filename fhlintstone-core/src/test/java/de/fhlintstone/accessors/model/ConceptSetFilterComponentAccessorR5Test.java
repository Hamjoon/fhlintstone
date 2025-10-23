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
import org.hl7.fhir.r5.model.BackboneElement;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("UnitTest")
class ConceptSetFilterComponentAccessorR5Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ConceptSetFilterComponentAccessorR5.class)
                .withRedefinedSuperclass()
                .withPrefabValues(
                        BackboneElement.class,
                        (ConceptDefinitionComponent) new ConceptDefinitionComponent().setId("red"),
                        (ConceptDefinitionComponent) new ConceptDefinitionComponent().setId("blue"))
                .withPrefabValues(
                        ConceptSetFilterComponent.class,
                        (ConceptSetFilterComponent) new ConceptSetFilterComponent().setId("red"),
                        (ConceptSetFilterComponent) new ConceptSetFilterComponent().setId("blue"))
                .withPrefabValues(Base.class, new StringType("red"), new StringType("blue"))
                .verify();
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "EQUAL          , EQUAL          ",
                "ISA            , ISA            ",
                "DESCENDENTOF   , DESCENDENTOF   ",
                "ISNOTA         , ISNOTA         ",
                "REGEX          , REGEX          ",
                "IN             , IN             ",
                "NOTIN          , NOTIN          ",
                "GENERALIZES    , GENERALIZES    ",
                "CHILDOF        , CHILDOF        ",
                "DESCENDENTLEAF , DESCENDENTLEAF ",
                "EXISTS         , EXISTS         ",
                "NULL           , (empty)        ",
                "(null)         , (empty)        "
            },
            nullValues = {"(null)", "(empty)"})
    void test_GetOp(
            org.hl7.fhir.r5.model.Enumerations.FilterOperator modelOperator,
            de.fhlintstone.accessors.model.FilterOperator mappedOperator) {
        final var wrapped = mock(ConceptSetFilterComponent.class);
        if (modelOperator == null) {
            when(wrapped.hasOp()).thenReturn(false);
        } else {
            when(wrapped.hasOp()).thenReturn(true);
            when(wrapped.getOp()).thenReturn(modelOperator);
        }
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetFilterComponentAccessorR5(cache, wrapped);
        if (mappedOperator == null) {
            assertThat(accessor.getOp()).isEmpty();
        } else {
            assertThat(accessor.getOp()).contains(mappedOperator);
        }
    }

    @Test
    void test_GetProperty_WithoutValue() {
        final var wrapped = mock(ConceptSetFilterComponent.class);
        when(wrapped.hasProperty()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetFilterComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getProperty()).isEmpty();
    }

    @Test
    void test_GetProperty_WithValue() {
        final var wrapped = mock(ConceptSetFilterComponent.class);
        when(wrapped.hasProperty()).thenReturn(true);
        when(wrapped.getProperty()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetFilterComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getProperty()).contains("Lorem ipsum");
    }

    @Test
    void test_GetValue_WithoutValue() {
        final var wrapped = mock(ConceptSetFilterComponent.class);
        when(wrapped.hasValue()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetFilterComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getValue()).isEmpty();
    }

    @Test
    void test_GetValue_WithValue() {
        final var wrapped = mock(ConceptSetFilterComponent.class);
        when(wrapped.hasValue()).thenReturn(true);
        when(wrapped.getValue()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetFilterComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getValue()).contains("Lorem ipsum");
    }
}
