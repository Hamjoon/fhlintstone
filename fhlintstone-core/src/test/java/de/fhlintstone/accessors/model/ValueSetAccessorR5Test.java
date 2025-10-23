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
import org.hl7.fhir.r5.model.CanonicalResource;
import org.hl7.fhir.r5.model.DomainResource;
import org.hl7.fhir.r5.model.MetadataResource;
import org.hl7.fhir.r5.model.NamingSystem;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class ValueSetAccessorR5Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ValueSetAccessorR5.class)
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
                        ValueSet.class, (ValueSet) new ValueSet().setId("red"), (ValueSet) new ValueSet().setId("blue"))
                .withPrefabValues(Base.class, new StringType("red"), new StringType("blue"))
                .verify();
    }

    @Test
    void test_GetName_WithoutValue() {
        final var wrapped = mock(ValueSet.class);
        when(wrapped.hasName()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ValueSetAccessorR5(cache, wrapped);
        assertThat(accessor.getName()).isEmpty();
    }

    @Test
    void test_GetName_WithValue() {
        final var wrapped = mock(ValueSet.class);
        when(wrapped.hasName()).thenReturn(true);
        when(wrapped.getName()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ValueSetAccessorR5(cache, wrapped);
        assertThat(accessor.getName()).contains("Lorem ipsum");
    }

    @Test
    void test_GetUrl_WithoutValue() {
        final var wrapped = mock(ValueSet.class);
        when(wrapped.hasUrl()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ValueSetAccessorR5(cache, wrapped);
        assertThat(accessor.getUrl()).isEmpty();
    }

    @Test
    void test_GetUrl_WithValue() {
        final var wrapped = mock(ValueSet.class);
        when(wrapped.hasUrl()).thenReturn(true);
        when(wrapped.getUrl()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ValueSetAccessorR5(cache, wrapped);
        assertThat(accessor.getUrl()).contains("Lorem ipsum");
    }

    @Test
    void test_GetDescription_WithoutValue() {
        final var wrapped = mock(ValueSet.class);
        when(wrapped.hasDescription()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ValueSetAccessorR5(cache, wrapped);
        assertThat(accessor.getDescription()).isEmpty();
    }

    @Test
    void test_GetDescription_WithValue() {
        final var wrapped = mock(ValueSet.class);
        when(wrapped.hasDescription()).thenReturn(true);
        when(wrapped.getDescription()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ValueSetAccessorR5(cache, wrapped);
        assertThat(accessor.getDescription()).contains("Lorem ipsum");
    }

    @Test
    void test_GetCompose_WithoutValue() {
        final var wrapped = mock(ValueSet.class);
        when(wrapped.hasCompose()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ValueSetAccessorR5(cache, wrapped);
        assertThat(accessor.getCompose()).isEmpty();
    }

    @Test
    void test_GetCompose_WithValue() {
        final var value = mock(ValueSetComposeComponent.class);
        final var wrapped = mock(ValueSet.class);
        when(wrapped.hasCompose()).thenReturn(true);
        when(wrapped.getCompose()).thenReturn(value);
        final var wrappedValue = mock(IValueSetComposeComponentAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(value, IValueSetComposeComponentAccessor.class)).thenReturn(wrappedValue);
        final var accessor = new ValueSetAccessorR5(cache, wrapped);
        assertThat(accessor.getCompose()).contains(wrappedValue);
    }
}
