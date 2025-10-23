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
import org.hl7.fhir.r5.model.BackboneType;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.DataType;
import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.Timing;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class ElementDefinitionAccessorR5Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ElementDefinitionAccessorR5.class)
                .withRedefinedSuperclass()
                .withPrefabValues(Element.class, new StringType("red"), new StringType("blue"))
                .withPrefabValues(DataType.class, new StringType("red"), new StringType("blue"))
                .withPrefabValues(BackboneType.class, (BackboneType) new Timing().setId("red"), (BackboneType)
                        new Timing().setId("blue"))
                .withPrefabValues(ElementDefinition.class, new ElementDefinition("red"), new ElementDefinition("blue"))
                .withPrefabValues(Base.class, new StringType("red"), new StringType("blue"))
                .verify();
    }

    @Test
    void test_GetId_WithoutValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasId()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getId()).isEmpty();
    }

    @Test
    void test_GetId_WithValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasId()).thenReturn(true);
        when(wrapped.getId()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getId()).contains("Lorem ipsum");
    }

    @Test
    void test_GetPath_WithoutValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasPath()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getPath()).isEmpty();
    }

    @Test
    void test_GetPath_WithValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasPath()).thenReturn(true);
        when(wrapped.getPath()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getPath()).contains("Lorem ipsum");
    }

    @Test
    void test_GetMin_WithoutValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasMin()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getMin()).isEmpty();
    }

    @Test
    void test_GetMin_WithValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasMin()).thenReturn(true);
        when(wrapped.getMin()).thenReturn(42);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getMin()).contains(42);
    }

    @Test
    void test_GetMax_WithoutValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasMax()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getMax()).isEmpty();
    }

    @Test
    void test_GetMax_WithValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasMax()).thenReturn(true);
        when(wrapped.getMax()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getMax()).contains("Lorem ipsum");
    }

    @Test
    void test_GetDefinition_WithoutValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasDefinition()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getDefinition()).isEmpty();
    }

    @Test
    void test_GetDefinition_WithValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasDefinition()).thenReturn(true);
        when(wrapped.getDefinition()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getDefinition()).contains("Lorem ipsum");
    }

    @Test
    void test_GetShort_WithoutValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasShort()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getShort()).isEmpty();
    }

    @Test
    void test_GetShort_WithValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasShort()).thenReturn(true);
        when(wrapped.getShort()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getShort()).contains("Lorem ipsum");
    }

    @Test
    void test_GetFixed_WithoutValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasFixed()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getFixed()).isEmpty();
    }

    @Test
    void test_GetFixed_WithValue() {
        final var value = mock(DataType.class);
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasFixed()).thenReturn(true);
        when(wrapped.getFixed()).thenReturn(value);
        final var wrappedValue = mock(ITypeAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(wrappedValue);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getFixed()).contains(wrappedValue);
    }

    @Test
    void test_GetPattern_WithoutValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasPattern()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getPattern()).isEmpty();
    }

    @Test
    void test_GetPattern_WithValue() {
        final var value = mock(DataType.class);
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasPattern()).thenReturn(true);
        when(wrapped.getPattern()).thenReturn(value);
        final var wrappedValue = mock(ITypeAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(wrappedValue);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getPattern()).contains(wrappedValue);
    }

    @Test
    void test_GetBinding_WithoutValue() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasBinding()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getBinding()).isEmpty();
    }

    @Test
    void test_GetBinding_WithValue() {
        final var value = mock(ElementDefinitionBindingComponent.class);
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasBinding()).thenReturn(true);
        when(wrapped.getBinding()).thenReturn(value);
        final var wrappedValue = mock(IElementDefinitionBindingComponentAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(value, IElementDefinitionBindingComponentAccessor.class))
                .thenReturn(wrappedValue);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getBinding()).contains(wrappedValue);
    }

    @Test
    void test_GetType_NoList() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasType()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getType()).isEmpty();
    }

    @Test
    void test_GetType_EmptyList() {
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasType()).thenReturn(true);
        when(wrapped.getType()).thenReturn(List.of());
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getType()).isEmpty();
    }

    @Test
    void test_GetType_ListWithContent() {
        final var value1 = mock(TypeRefComponent.class);
        final var value2 = mock(TypeRefComponent.class);
        final var value3 = mock(TypeRefComponent.class);
        final var wrapped = mock(ElementDefinition.class);
        when(wrapped.hasType()).thenReturn(true);
        when(wrapped.getType()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(IElementTypeRefComponentAccessor.class);
        final var wrappedValue2 = mock(IElementTypeRefComponentAccessor.class);
        final var wrappedValue3 = mock(IElementTypeRefComponentAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(value1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedValue3);
        final var accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertThat(accessor.getType()).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
    }
}
