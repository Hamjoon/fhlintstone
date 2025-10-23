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
import org.hl7.fhir.r5.model.DomainResource;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.MetadataResource;
import org.hl7.fhir.r5.model.NamingSystem;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class StructureDefinitionAccessorR5Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(StructureDefinitionAccessorR5.class)
                .withRedefinedSuperclass()
                .withPrefabValues(
                        MetadataResource.class, (MetadataResource) new NamingSystem().setId("red"), (MetadataResource)
                                new NamingSystem().setId("blue"))
                .withPrefabValues(
                        CanonicalResource.class,
                        (CanonicalResource) new NamingSystem().setId("red"),
                        (CanonicalResource) new NamingSystem().setId("blue"))
                .withPrefabValues(
                        DomainResource.class, (DomainResource) new NamingSystem().setId("red"), (DomainResource)
                                new NamingSystem().setId("blue"))
                .withPrefabValues(Resource.class, new NamingSystem().setId("red"), new NamingSystem().setId("blue"))
                .withPrefabValues(
                        StructureDefinition.class,
                        (StructureDefinition) new StructureDefinition().setId("red"),
                        (StructureDefinition) new StructureDefinition().setId("blue"))
                .withPrefabValues(Base.class, new StringType("red"), new StringType("blue"))
                .verify();
    }

    @Test
    void test_GetName_WithoutValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasName()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getName()).isEmpty();
    }

    @Test
    void test_GetName_WithValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasName()).thenReturn(true);
        when(wrapped.getName()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getName()).contains("Lorem ipsum");
    }

    @Test
    void test_GetUrl_WithoutValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasUrl()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getUrl()).isEmpty();
    }

    @Test
    void test_GetUrl_WithValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasUrl()).thenReturn(true);
        when(wrapped.getUrl()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getUrl()).contains("Lorem ipsum");
    }

    @Test
    void test_GetVersionedUrl_WithoutValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasUrl()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getVersionedUrl()).isEmpty();
    }

    @Test
    void test_GetVersionedUrl_WithValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasUrl()).thenReturn(true);
        when(wrapped.getVersionedUrl()).thenReturn("Lorem ipsum|1.0.0");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getVersionedUrl()).contains("Lorem ipsum|1.0.0");
    }

    @Test
    void test_GetDescription_WithoutValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasDescription()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getDescription()).isEmpty();
    }

    @Test
    void test_GetDescription_WithValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasDescription()).thenReturn(true);
        when(wrapped.getDescription()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getDescription()).contains("Lorem ipsum");
    }

    @Test
    void test_GetType_WithoutValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasType()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getType()).isEmpty();
    }

    @Test
    void test_GetType_WithValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasType()).thenReturn(true);
        when(wrapped.getType()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getType()).contains("Lorem ipsum");
    }

    @Test
    void test_GetBaseDefinition_WithoutValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasBaseDefinition()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getBaseDefinition()).isEmpty();
    }

    @Test
    void test_GetBaseDefinition_WithValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasBaseDefinition()).thenReturn(true);
        when(wrapped.getBaseDefinition()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getBaseDefinition()).contains("Lorem ipsum");
    }

    @Test
    void test_GetSnapshot_WithoutValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasSnapshot()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getSnapshot()).isEmpty();
    }

    @Test
    void test_GetSnapshot_WithValue() {
        final var value = mock(StructureDefinitionSnapshotComponent.class);
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasSnapshot()).thenReturn(true);
        when(wrapped.getSnapshot()).thenReturn(value);
        final var wrappedValue = mock(IStructureDefinitionSnapshotComponentAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(value, IStructureDefinitionSnapshotComponentAccessor.class))
                .thenReturn(wrappedValue);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getSnapshot()).contains(wrappedValue);
    }

    @Test
    void test_GetDifferential_WithoutValue() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasDifferential()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getDifferential()).isEmpty();
    }

    @Test
    void test_GetDifferential_WithValue() {
        final var value = mock(StructureDefinitionDifferentialComponent.class);
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(value);
        final var wrappedValue = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(value, IStructureDefinitionDifferentialComponentAccessor.class))
                .thenReturn(wrappedValue);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getDifferential()).contains(wrappedValue);
    }

    @Test
    void test_GetExtensions_NoList() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasExtension()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getExtensions()).isEmpty();
    }

    @Test
    void test_GetExtensions_EmptyList() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasExtension()).thenReturn(true);
        when(wrapped.getExtension()).thenReturn(List.of());
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getExtensions()).isEmpty();
    }

    @Test
    void test_GetExtensions_ListWithContent() {
        final var value1 = mock(Extension.class);
        final var value2 = mock(Extension.class);
        final var value3 = mock(Extension.class);
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasExtension()).thenReturn(true);
        when(wrapped.getExtension()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(IExtensionAccessor.class);
        final var wrappedValue2 = mock(IExtensionAccessor.class);
        final var wrappedValue3 = mock(IExtensionAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(value1, IExtensionAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IExtensionAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, IExtensionAccessor.class)).thenReturn(wrappedValue3);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getExtensions()).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
    }

    @Test
    void test_GetModifierExtensions_NoList() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasModifierExtension()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getModifierExtensions()).isEmpty();
    }

    @Test
    void test_GetModifierExtensions_EmptyList() {
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasModifierExtension()).thenReturn(true);
        when(wrapped.getModifierExtension()).thenReturn(List.of());
        final var cache = mock(IAccessorCache.class);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getModifierExtensions()).isEmpty();
    }

    @Test
    void test_GetModifierExtensions_ListWithContent() {
        final var value1 = mock(Extension.class);
        final var value2 = mock(Extension.class);
        final var value3 = mock(Extension.class);
        final var wrapped = mock(StructureDefinition.class);
        when(wrapped.hasModifierExtension()).thenReturn(true);
        when(wrapped.getModifierExtension()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(IExtensionAccessor.class);
        final var wrappedValue2 = mock(IExtensionAccessor.class);
        final var wrappedValue3 = mock(IExtensionAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(value1, IExtensionAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IExtensionAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, IExtensionAccessor.class)).thenReturn(wrappedValue3);
        final var accessor = new StructureDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getModifierExtensions()).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
    }
}
