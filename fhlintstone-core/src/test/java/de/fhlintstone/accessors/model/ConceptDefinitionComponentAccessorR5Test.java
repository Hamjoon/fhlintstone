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
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class ConceptDefinitionComponentAccessorR5Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ConceptDefinitionComponentAccessorR5.class)
                .withRedefinedSuperclass()
                .withPrefabValues(
                        BackboneElement.class,
                        (BackboneElement) new ConceptPropertyComponent().setId("red"),
                        (BackboneElement) new ConceptPropertyComponent().setId("blue"))
                .withPrefabValues(
                        ConceptDefinitionComponent.class,
                        new ConceptDefinitionComponent("red"),
                        new ConceptDefinitionComponent("blue"))
                .withPrefabValues(Base.class, new StringType("red"), new StringType("blue"))
                .verify();
    }

    @Test
    void test_GetDisplay_WithoutValue() {
        final var wrapped = mock(ConceptDefinitionComponent.class);
        when(wrapped.hasDisplay()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptDefinitionComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getDisplay()).isEmpty();
    }

    @Test
    void test_GetDisplay_WithValue() {
        final var wrapped = mock(ConceptDefinitionComponent.class);
        when(wrapped.hasDisplay()).thenReturn(true);
        when(wrapped.getDisplay()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptDefinitionComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getDisplay()).contains("Lorem ipsum");
    }

    @Test
    void test_GetCode_WithoutValue() {
        final var wrapped = mock(ConceptDefinitionComponent.class);
        when(wrapped.hasCode()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptDefinitionComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getCode()).isEmpty();
    }

    @Test
    void test_GetCode_WithValue() {
        final var wrapped = mock(ConceptDefinitionComponent.class);
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptDefinitionComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getCode()).contains("Lorem ipsum");
    }

    @Test
    void test_GetProperty_NoList() {
        final var wrapped = mock(ConceptDefinitionComponent.class);
        when(wrapped.hasProperty()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptDefinitionComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getProperty()).isEmpty();
    }

    @Test
    void test_GetProperty_EmptyList() {
        final var wrapped = mock(ConceptDefinitionComponent.class);
        when(wrapped.hasProperty()).thenReturn(true);
        when(wrapped.getProperty()).thenReturn(List.of());
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptDefinitionComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getProperty()).isEmpty();
    }

    @Test
    void test_GetProperty_ListWithContent() {
        final var property1 = mock(ConceptPropertyComponent.class);
        final var property2 = mock(ConceptPropertyComponent.class);
        final var property3 = mock(ConceptPropertyComponent.class);
        final var wrapped = mock(ConceptDefinitionComponent.class);
        when(wrapped.hasProperty()).thenReturn(true);
        when(wrapped.getProperty()).thenReturn(List.of(property1, property2, property3));
        final var wrappedProperty1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty2 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty3 = mock(IConceptPropertyComponentAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class))
                .thenReturn(wrappedProperty1);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class))
                .thenReturn(wrappedProperty2);
        when(cache.getAccessor(property3, IConceptPropertyComponentAccessor.class))
                .thenReturn(wrappedProperty3);
        final var accessor = new ConceptDefinitionComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getProperty()).containsExactly(wrappedProperty1, wrappedProperty2, wrappedProperty3);
    }

    @Test
    void test_GetChildConcept_NoList() {
        final var wrapped = mock(ConceptDefinitionComponent.class);
        when(wrapped.hasConcept()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptDefinitionComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getChildConcept()).isEmpty();
    }

    @Test
    void test_GetChildConcept_EmptyList() {
        final var wrapped = mock(ConceptDefinitionComponent.class);
        when(wrapped.hasConcept()).thenReturn(true);
        when(wrapped.getConcept()).thenReturn(List.of());
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptDefinitionComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getChildConcept()).isEmpty();
    }

    @Test
    void test_GetChildConcept_ListWithContent() {
        final var childConcept1 = mock(ConceptDefinitionComponent.class);
        final var childConcept2 = mock(ConceptDefinitionComponent.class);
        final var childConcept3 = mock(ConceptDefinitionComponent.class);
        final var wrapped = mock(ConceptDefinitionComponent.class);
        when(wrapped.hasConcept()).thenReturn(true);
        when(wrapped.getConcept()).thenReturn(List.of(childConcept1, childConcept2, childConcept3));
        final var wrappedChildConcept1 = mock(IConceptDefinitionComponentAccessor.class);
        final var wrappedChildConcept2 = mock(IConceptDefinitionComponentAccessor.class);
        final var wrappedChildConcept3 = mock(IConceptDefinitionComponentAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(childConcept1, IConceptDefinitionComponentAccessor.class))
                .thenReturn(wrappedChildConcept1);
        when(cache.getAccessor(childConcept2, IConceptDefinitionComponentAccessor.class))
                .thenReturn(wrappedChildConcept2);
        when(cache.getAccessor(childConcept3, IConceptDefinitionComponentAccessor.class))
                .thenReturn(wrappedChildConcept3);
        final var accessor = new ConceptDefinitionComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getChildConcept())
                .containsExactly(wrappedChildConcept1, wrappedChildConcept2, wrappedChildConcept3);
    }
}
