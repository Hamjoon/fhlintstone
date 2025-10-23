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
import java.util.List;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.hl7.fhir.r5.model.BackboneElement;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class StructureDefinitionDifferentialComponentAccessorR5Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(StructureDefinitionDifferentialComponentAccessorR5.class)
                .withRedefinedSuperclass()
                .withPrefabValues(
                        StructureDefinitionDifferentialComponent.class,
                        (StructureDefinitionDifferentialComponent)
                                new StructureDefinitionDifferentialComponent().setId("red"),
                        (StructureDefinitionDifferentialComponent)
                                new StructureDefinitionDifferentialComponent().setId("blue"))
                .withPrefabValues(
                        BackboneElement.class,
                        (BackboneElement) new ConceptPropertyComponent().setId("red"),
                        (BackboneElement) new ConceptPropertyComponent().setId("blue"))
                .withPrefabValues(
                        StructureDefinition.class,
                        (StructureDefinition) new StructureDefinition().setId("red"),
                        (StructureDefinition) new StructureDefinition().setId("blue"))
                .withPrefabValues(Base.class, new StringType("red"), new StringType("blue"))
                .verify();
    }

    @Test
    void test_GetElement_NoList() {
        final var wrapped = mock(StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasElement()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionDifferentialComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getElement()).isEmpty();
    }

    @Test
    void test_GetElement_EmptyList() {
        final var wrapped = mock(StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasElement()).thenReturn(true);
        when(wrapped.getElement()).thenReturn(List.of());
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionDifferentialComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getElement()).isEmpty();
    }

    @Test
    void test_GetElement_ListWithContent() {
        final var value1 = mock(ElementDefinition.class);
        final var value2 = mock(ElementDefinition.class);
        final var value3 = mock(ElementDefinition.class);
        final var wrapped = mock(StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasElement()).thenReturn(true);
        when(wrapped.getElement()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(IElementDefinitionAccessor.class);
        final var wrappedValue2 = mock(IElementDefinitionAccessor.class);
        final var wrappedValue3 = mock(IElementDefinitionAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(value1, IElementDefinitionAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IElementDefinitionAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, IElementDefinitionAccessor.class)).thenReturn(wrappedValue3);
        final var accessor = new StructureDefinitionDifferentialComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getElement()).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
    }
}
