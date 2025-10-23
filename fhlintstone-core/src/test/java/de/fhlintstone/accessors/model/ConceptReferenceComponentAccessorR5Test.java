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
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class ConceptReferenceComponentAccessorR5Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ConceptReferenceComponentAccessorR5.class)
                .withRedefinedSuperclass()
                .withPrefabValues(
                        BackboneElement.class,
                        (ConceptDefinitionComponent) new ConceptDefinitionComponent().setId("red"),
                        (ConceptDefinitionComponent) new ConceptDefinitionComponent().setId("blue"))
                .withPrefabValues(
                        ConceptReferenceComponent.class,
                        new ConceptReferenceComponent("red"),
                        new ConceptReferenceComponent("blue"))
                .withPrefabValues(Base.class, new StringType("red"), new StringType("blue"))
                .verify();
    }

    @Test
    void test_GetDisplay_WithoutValue() {
        final var wrapped = mock(ConceptReferenceComponent.class);
        when(wrapped.hasDisplay()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptReferenceComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getDisplay()).isEmpty();
    }

    @Test
    void test_GetDisplay_WithValue() {
        final var wrapped = mock(ConceptReferenceComponent.class);
        when(wrapped.hasDisplay()).thenReturn(true);
        when(wrapped.getDisplay()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptReferenceComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getDisplay()).contains("Lorem ipsum");
    }

    @Test
    void test_GetCode_WithoutValue() {
        final var wrapped = mock(ConceptReferenceComponent.class);
        when(wrapped.hasCode()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptReferenceComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getCode()).isEmpty();
    }

    @Test
    void test_GetCode_WithValue() {
        final var wrapped = mock(ConceptReferenceComponent.class);
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptReferenceComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getCode()).contains("Lorem ipsum");
    }
}
