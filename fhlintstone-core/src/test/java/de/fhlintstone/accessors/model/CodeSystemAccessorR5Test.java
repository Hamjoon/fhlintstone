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
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.CanonicalResource;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.DomainResource;
import org.hl7.fhir.r5.model.NamingSystem;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class CodeSystemAccessorR5Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(CodeSystemAccessorR5.class)
                .withRedefinedSuperclass()
                .withPrefabValues(
                        CanonicalResource.class,
                        (CanonicalResource) new NamingSystem().setId("red"),
                        (CanonicalResource) new NamingSystem().setId("blue"))
                .withPrefabValues(
                        DomainResource.class, (DomainResource) new NamingSystem().setId("red"), (DomainResource)
                                new NamingSystem().setId("blue"))
                .withPrefabValues(Resource.class, new NamingSystem().setId("red"), new NamingSystem().setId("blue"))
                .withPrefabValues(StringType.class, new StringType("red"), new StringType("blue"))
                .withPrefabValues(CodeSystem.class, (CodeSystem) new CodeSystem().setId("red"), (CodeSystem)
                        new CodeSystem().setId("blue"))
                .withPrefabValues(Base.class, new StringType("red"), new StringType("blue"))
                .verify();
    }

    @Test
    void test_GetName_WithoutName() {
        final var wrapped = mock(CodeSystem.class);
        when(wrapped.hasName()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new CodeSystemAccessorR5(cache, wrapped);
        assertThat(accessor.getName()).isEmpty();
    }

    @Test
    void test_GetName_WithName() {
        final var wrapped = mock(CodeSystem.class);
        when(wrapped.hasName()).thenReturn(true);
        when(wrapped.getName()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new CodeSystemAccessorR5(cache, wrapped);
        assertThat(accessor.getName()).contains("Lorem ipsum");
    }

    @Test
    void test_GetUrl_WithoutUrl() {
        final var wrapped = mock(CodeSystem.class);
        when(wrapped.hasUrl()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new CodeSystemAccessorR5(cache, wrapped);
        assertThat(accessor.getUrl()).isEmpty();
    }

    @Test
    void test_GetUrl_WithUrl() {
        final var wrapped = mock(CodeSystem.class);
        when(wrapped.hasUrl()).thenReturn(true);
        when(wrapped.getUrl()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new CodeSystemAccessorR5(cache, wrapped);
        assertThat(accessor.getUrl()).contains("Lorem ipsum");
    }

    @Test
    void test_GetDescription_WithoutDescription() {
        final var wrapped = mock(CodeSystem.class);
        when(wrapped.hasDescription()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new CodeSystemAccessorR5(cache, wrapped);
        assertThat(accessor.getDescription()).isEmpty();
    }

    @Test
    void test_GetDescription_WithDescription() {
        final var wrapped = mock(CodeSystem.class);
        when(wrapped.hasDescription()).thenReturn(true);
        when(wrapped.getDescription()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new CodeSystemAccessorR5(cache, wrapped);
        assertThat(accessor.getDescription()).contains("Lorem ipsum");
    }

    @Test
    void test_GetConcept_NoList() {
        final var wrapped = mock(CodeSystem.class);
        when(wrapped.hasConcept()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new CodeSystemAccessorR5(cache, wrapped);
        assertThat(accessor.getConcept()).isEmpty();
    }

    @Test
    void test_GetConcept_EmptyList() {
        final var wrapped = mock(CodeSystem.class);
        when(wrapped.hasConcept()).thenReturn(true);
        when(wrapped.getConcept()).thenReturn(List.of());
        final var cache = mock(IAccessorCache.class);
        final var accessor = new CodeSystemAccessorR5(cache, wrapped);
        assertThat(accessor.getConcept()).isEmpty();
    }

    @Test
    void test_GetConcept_ListWithContent() {
        final var concept1 = mock(ConceptDefinitionComponent.class);
        final var concept2 = mock(ConceptDefinitionComponent.class);
        final var concept3 = mock(ConceptDefinitionComponent.class);
        final var wrapped = mock(CodeSystem.class);
        when(wrapped.hasConcept()).thenReturn(true);
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        final var wrappedConcept1 = mock(IConceptDefinitionComponentAccessor.class);
        final var wrappedConcept2 = mock(IConceptDefinitionComponentAccessor.class);
        final var wrappedConcept3 = mock(IConceptDefinitionComponentAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(concept1, IConceptDefinitionComponentAccessor.class))
                .thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptDefinitionComponentAccessor.class))
                .thenReturn(wrappedConcept2);
        when(cache.getAccessor(concept3, IConceptDefinitionComponentAccessor.class))
                .thenReturn(wrappedConcept3);
        final var accessor = new CodeSystemAccessorR5(cache, wrapped);
        assertThat(accessor.getConcept()).containsExactly(wrappedConcept1, wrappedConcept2, wrappedConcept3);
    }

    @Test
    void test_GetVersion_WithoutVersion() {
        final var wrapped = mock(CodeSystem.class);
        when(wrapped.hasVersion()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new CodeSystemAccessorR5(cache, wrapped);
        assertThat(accessor.getVersion()).isEmpty();
    }

    @Test
    void test_GetVersion_WithVersion() {
        final var wrapped = mock(CodeSystem.class);
        when(wrapped.hasVersion()).thenReturn(true);
        when(wrapped.getVersion()).thenReturn("1.0.0");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new CodeSystemAccessorR5(cache, wrapped);
        assertThat(accessor.getVersion()).contains("1.0.0");
    }
}
