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
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.UriType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class ElementTypeRefComponentAccessorR4Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ElementTypeRefComponentAccessorR4.class)
                .withRedefinedSuperclass()
                .withPrefabValues(Element.class, new StringType("red"), new StringType("blue"))
                .withPrefabValues(
                        TypeRefComponent.class,
                        new TypeRefComponent(new UriType("red")),
                        new TypeRefComponent(new UriType("blue")))
                .verify();
    }

    @Test
    void test_GetCode_WithoutValue() {
        final var wrapped = mock(TypeRefComponent.class);
        when(wrapped.hasCode()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementTypeRefComponentAccessorR4(cache, wrapped);
        assertThat(accessor.getCode()).isEmpty();
    }

    @Test
    void test_GetCode_WithValue() {
        final var wrapped = mock(TypeRefComponent.class);
        when(wrapped.hasCode()).thenReturn(true);
        when(wrapped.getCode()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementTypeRefComponentAccessorR4(cache, wrapped);
        assertThat(accessor.getCode()).contains("Lorem ipsum");
    }

    @Test
    void test_GetProfile_NoList() {
        final var wrapped = mock(TypeRefComponent.class);
        when(wrapped.hasProfile()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementTypeRefComponentAccessorR4(cache, wrapped);
        assertThat(accessor.getProfile()).isEmpty();
    }

    @Test
    void test_GetProfile_EmptyList() {
        final var wrapped = mock(TypeRefComponent.class);
        when(wrapped.hasProfile()).thenReturn(true);
        when(wrapped.getProfile()).thenReturn(List.of());
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementTypeRefComponentAccessorR4(cache, wrapped);
        assertThat(accessor.getProfile()).isEmpty();
    }

    @Test
    void test_GetProfile_ListWithContent() {
        final var value1 = mock(CanonicalType.class);
        final var value2 = mock(CanonicalType.class);
        final var value3 = mock(CanonicalType.class);
        final var wrapped = mock(TypeRefComponent.class);
        when(wrapped.hasProfile()).thenReturn(true);
        when(wrapped.getProfile()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(ICanonicalTypeAccessor.class);
        final var wrappedValue2 = mock(ICanonicalTypeAccessor.class);
        final var wrappedValue3 = mock(ICanonicalTypeAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(value1, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue3);
        final var accessor = new ElementTypeRefComponentAccessorR4(cache, wrapped);
        assertThat(accessor.getProfile()).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
    }

    @Test
    void test_GetTargetProfile_NoList() {
        final var wrapped = mock(TypeRefComponent.class);
        when(wrapped.hasTargetProfile()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementTypeRefComponentAccessorR4(cache, wrapped);
        assertThat(accessor.getTargetProfile()).isEmpty();
    }

    @Test
    void test_GetTargetProfile_EmptyList() {
        final var wrapped = mock(TypeRefComponent.class);
        when(wrapped.hasTargetProfile()).thenReturn(true);
        when(wrapped.getTargetProfile()).thenReturn(List.of());
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ElementTypeRefComponentAccessorR4(cache, wrapped);
        assertThat(accessor.getTargetProfile()).isEmpty();
    }

    @Test
    void test_GetTargetProfile_ListWithContent() {
        final var value1 = mock(CanonicalType.class);
        final var value2 = mock(CanonicalType.class);
        final var value3 = mock(CanonicalType.class);
        final var wrapped = mock(TypeRefComponent.class);
        when(wrapped.hasTargetProfile()).thenReturn(true);
        when(wrapped.getTargetProfile()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(ICanonicalTypeAccessor.class);
        final var wrappedValue2 = mock(ICanonicalTypeAccessor.class);
        final var wrappedValue3 = mock(ICanonicalTypeAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(value1, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, ICanonicalTypeAccessor.class)).thenReturn(wrappedValue3);
        final var accessor = new ElementTypeRefComponentAccessorR4(cache, wrapped);
        assertThat(accessor.getTargetProfile()).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
    }
}
