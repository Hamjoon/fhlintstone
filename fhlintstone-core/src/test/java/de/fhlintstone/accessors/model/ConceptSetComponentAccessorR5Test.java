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
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class ConceptSetComponentAccessorR5Test {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ConceptSetComponentAccessorR5.class)
                .withRedefinedSuperclass()
                .withPrefabValues(
                        BackboneElement.class,
                        (BackboneElement) new ConceptSetComponent().setId("red"),
                        (BackboneElement) new ConceptSetComponent().setId("blue"))
                .withPrefabValues(
                        ConceptSetComponent.class,
                        (ConceptSetComponent) new ConceptSetComponent().setId("red"),
                        (ConceptSetComponent) new ConceptSetComponent().setId("blue"))
                .withPrefabValues(Base.class, new StringType("red"), new StringType("blue"))
                .verify();
    }

    @Test
    void test_GetConcept_NoList() {
        final var wrapped = mock(ConceptSetComponent.class);
        when(wrapped.hasConcept()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getConcept()).isEmpty();
    }

    @Test
    void test_GetConcept_EmptyList() {
        final var wrapped = mock(ConceptSetComponent.class);
        when(wrapped.hasConcept()).thenReturn(true);
        when(wrapped.getConcept()).thenReturn(List.of());
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getConcept()).isEmpty();
    }

    @Test
    void test_GetConcept_ListWithContent() {
        final var concept1 = mock(ConceptReferenceComponent.class);
        final var concept2 = mock(ConceptReferenceComponent.class);
        final var concept3 = mock(ConceptReferenceComponent.class);
        final var wrapped = mock(ConceptSetComponent.class);
        when(wrapped.hasConcept()).thenReturn(true);
        when(wrapped.getConcept()).thenReturn(List.of(concept1, concept2, concept3));
        final var wrappedConcept1 = mock(IConceptReferenceComponentAccessor.class);
        final var wrappedConcept2 = mock(IConceptReferenceComponentAccessor.class);
        final var wrappedConcept3 = mock(IConceptReferenceComponentAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(concept1, IConceptReferenceComponentAccessor.class))
                .thenReturn(wrappedConcept1);
        when(cache.getAccessor(concept2, IConceptReferenceComponentAccessor.class))
                .thenReturn(wrappedConcept2);
        when(cache.getAccessor(concept3, IConceptReferenceComponentAccessor.class))
                .thenReturn(wrappedConcept3);
        final var accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getConcept()).containsExactly(wrappedConcept1, wrappedConcept2, wrappedConcept3);
    }

    @Test
    void test_GetFilter_NoList() {
        final var wrapped = mock(ConceptSetComponent.class);
        when(wrapped.hasFilter()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getFilter()).isEmpty();
    }

    @Test
    void test_GetFilter_EmptyList() {
        final var wrapped = mock(ConceptSetComponent.class);
        when(wrapped.hasFilter()).thenReturn(true);
        when(wrapped.getFilter()).thenReturn(List.of());
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getFilter()).isEmpty();
    }

    @Test
    void test_GetFilter_ListWithContent() {
        final var filter1 = mock(ConceptSetFilterComponent.class);
        final var filter2 = mock(ConceptSetFilterComponent.class);
        final var filter3 = mock(ConceptSetFilterComponent.class);
        final var wrapped = mock(ConceptSetComponent.class);
        when(wrapped.hasFilter()).thenReturn(true);
        when(wrapped.getFilter()).thenReturn(List.of(filter1, filter2, filter3));
        final var wrappedFilter1 = mock(IConceptSetFilterComponentAccessor.class);
        final var wrappedFilter2 = mock(IConceptSetFilterComponentAccessor.class);
        final var wrappedFilter3 = mock(IConceptSetFilterComponentAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(filter1, IConceptSetFilterComponentAccessor.class))
                .thenReturn(wrappedFilter1);
        when(cache.getAccessor(filter2, IConceptSetFilterComponentAccessor.class))
                .thenReturn(wrappedFilter2);
        when(cache.getAccessor(filter3, IConceptSetFilterComponentAccessor.class))
                .thenReturn(wrappedFilter3);
        final var accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getFilter()).containsExactly(wrappedFilter1, wrappedFilter2, wrappedFilter3);
    }

    @Test
    void test_GetValueSet_NoList() {
        final var wrapped = mock(ConceptSetComponent.class);
        when(wrapped.hasValueSet()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getValueSet()).isEmpty();
    }

    @Test
    void test_GetValueSet_EmptyList() {
        final var wrapped = mock(ConceptSetComponent.class);
        when(wrapped.hasValueSet()).thenReturn(true);
        when(wrapped.getValueSet()).thenReturn(List.of());
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getValueSet()).isEmpty();
    }

    @Test
    void test_GetValueSet_ListWithContent() {
        final var valueSet1 = mock(CanonicalType.class);
        final var valueSet2 = mock(CanonicalType.class);
        final var valueSet3 = mock(CanonicalType.class);
        final var wrapped = mock(ConceptSetComponent.class);
        when(wrapped.hasValueSet()).thenReturn(true);
        when(wrapped.getValueSet()).thenReturn(List.of(valueSet1, valueSet2, valueSet3));
        final var wrappedValueSet1 = mock(ICanonicalTypeAccessor.class);
        final var wrappedValueSet2 = mock(ICanonicalTypeAccessor.class);
        final var wrappedValueSet3 = mock(ICanonicalTypeAccessor.class);
        final var cache = mock(IAccessorCache.class);
        when(cache.getAccessor(valueSet1, ICanonicalTypeAccessor.class)).thenReturn(wrappedValueSet1);
        when(cache.getAccessor(valueSet2, ICanonicalTypeAccessor.class)).thenReturn(wrappedValueSet2);
        when(cache.getAccessor(valueSet3, ICanonicalTypeAccessor.class)).thenReturn(wrappedValueSet3);
        final var accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getValueSet()).containsExactly(wrappedValueSet1, wrappedValueSet2, wrappedValueSet3);
    }

    @Test
    void test_GetSystem_WithoutValue() {
        final var wrapped = mock(ConceptSetComponent.class);
        when(wrapped.hasSystem()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getSystem()).isEmpty();
    }

    @Test
    void test_GetSystem_WithValue() {
        final var wrapped = mock(ConceptSetComponent.class);
        when(wrapped.hasSystem()).thenReturn(true);
        when(wrapped.getSystem()).thenReturn("Lorem ipsum");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getSystem()).contains("Lorem ipsum");
    }

    @Test
    void test_GetVersion_WithoutValue() {
        final var wrapped = mock(ConceptSetComponent.class);
        when(wrapped.hasVersion()).thenReturn(false);
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getVersion()).isEmpty();
    }

    @Test
    void test_GetVersion_WithValue() {
        final var wrapped = mock(ConceptSetComponent.class);
        when(wrapped.hasVersion()).thenReturn(true);
        when(wrapped.getVersion()).thenReturn("1.0.0");
        final var cache = mock(IAccessorCache.class);
        final var accessor = new ConceptSetComponentAccessorR5(cache, wrapped);
        assertThat(accessor.getVersion()).contains("1.0.0");
    }
}
