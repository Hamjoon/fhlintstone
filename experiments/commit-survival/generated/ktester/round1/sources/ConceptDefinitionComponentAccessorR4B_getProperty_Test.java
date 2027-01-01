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
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.util.ArrayList;
import org.hl7.fhir.r4b.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
class ConceptDefinitionComponentAccessorR4B_getProperty_Test {

    /**
     * The wrapped (mocked) FHIR R4B model object.
     */
    private ConceptDefinitionComponent wrappedConcept;

    /**
     * The mocked accessor cache / factory used by the accessor.
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ConceptDefinitionComponentAccessorR4B accessor;

    /**
     * A typical FHIR canonical/url used within the tests.
     */
    private static final String PROPERTY_URL = "http://lorem.ipsum/dolor#sit";

    @BeforeEach
    void setupBeforeEach() {
        this.wrappedConcept = mock(ConceptDefinitionComponent.class);
        this.cache = mock(IAccessorCache.class);
        this.accessor = new ConceptDefinitionComponentAccessorR4B(this.cache, this.wrappedConcept);
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.cache = null;
        this.wrappedConcept = null;
    }

    @Test
    void test_GetProperty_NoList() {
        // given
        when(wrappedConcept.getProperty()).thenReturn(List.of());
        // when
        final var result = accessor.getProperty();
        // then
        assertAll(() -> assertNotNull(result, "the result must never be null"), () -> assertThat(result).isEmpty(), () -> verify(wrappedConcept, times(1)).getProperty());
    }

    @Test
    void test_GetProperty_EmptyList() {
        // given
        when(wrappedConcept.getProperty()).thenReturn(List.<ConceptPropertyComponent>of());
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();
        // then
        assertThat(result).isEmpty();
        assertThat(result).isInstanceOf(ImmutableList.class);
    }

    @Test
    void test_GetProperty_ListWithContent() {
        // given
        final var property1 = mock(ConceptPropertyComponent.class);
        final var property2 = mock(ConceptPropertyComponent.class);
        final var property3 = mock(ConceptPropertyComponent.class);
        when(wrappedConcept.getProperty()).thenReturn(List.of(property1, property2, property3));
        final var wrappedProperty1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty2 = mock(IConceptPropertyComponentAccessor.class);
        final var wrappedProperty3 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property1, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty1);
        when(cache.getAccessor(property2, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty2);
        when(cache.getAccessor(property3, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty3);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();
        // then
        assertAll(() -> assertThat(result).hasSize(3), () -> assertThat(result).containsExactly(wrappedProperty1, wrappedProperty2, wrappedProperty3), () -> verify(cache).getAccessor(property1, IConceptPropertyComponentAccessor.class), () -> verify(cache).getAccessor(property2, IConceptPropertyComponentAccessor.class), () -> verify(cache).getAccessor(property3, IConceptPropertyComponentAccessor.class));
    }

    @Test
    void test_GetProperty_ListWithSingleElement() {
        // given
        final var property = mock(ConceptPropertyComponent.class);
        when(wrappedConcept.getProperty()).thenReturn(List.of(property));
        final var wrappedProperty = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();
        // then
        assertThat(result).containsExactly(wrappedProperty);
    }

    @Test
    void test_GetProperty_IsIdempotent() {
        // given
        final var property = mock(ConceptPropertyComponent.class);
        when(wrappedConcept.getProperty()).thenReturn(List.of(property));
        final var wrappedProperty = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(property, IConceptPropertyComponentAccessor.class)).thenReturn(wrappedProperty);
        // when
        final var first = accessor.getProperty();
        final var second = accessor.getProperty();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).isNotSameAs(second);
        verify(wrappedConcept, times(2)).getProperty();
    }

    @Test
    void test_GetProperty_UsesRealModelObject() {
        // given
        final var concept = new ConceptDefinitionComponent("Lorem ipsum");
        concept.addProperty(new ConceptPropertyComponent().setValue(new org.hl7.fhir.r4b.model.StringType("lorem"))).addProperty(new ConceptPropertyComponent().setValue(new org.hl7.fhir.r4b.model.StringType("dolor")));
        final var localCache = mock(IAccessorCache.class);
        final var accessorUnderTest = new ConceptDefinitionComponentAccessorR4B(localCache, concept);
        when(localCache.getAccessor(any(ConceptPropertyComponent.class), eq(IConceptPropertyComponentAccessor.class))).thenAnswer(invocation -> mock(IConceptPropertyComponentAccessor.class));
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = accessorUnderTest.getProperty();
        // then
        assertThat(result).hasSize(concept.getProperty().size());
        assertThat(result).doesNotContainNull();
    }

    /**
     * Scenario: the wrapped {@link ConceptDefinitionComponent} carries no properties at all
     * (default HAPI behaviour). The stream body must never be executed and the cache must not be
     * queried, yet a non-null, empty {@link ImmutableList} has to be returned.
     */
    @Test
    void test_GetProperty_EmptyPropertyCollection_ReturnsEmptyImmutableListWithoutCacheInteraction() {
        // given - a real model object without any property child
        final var concept = new ConceptDefinitionComponent("Lorem ipsum");
        final var accessorUnderTest = new ConceptDefinitionComponentAccessorR4B(cache, concept);
        // sanity check of the fixture
        assertThat(concept.getProperty()).isEmpty();
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = accessorUnderTest.getProperty();
        // then
        assertAll(() -> assertNotNull(result, "the result must never be null"), () -> assertThat(result).hasSize(0), () -> assertThat(result).isEmpty(), () -> assertThat(result).isInstanceOf(ImmutableList.class), () -> verifyNoInteractions(cache));
    }

    /**
     * Scenario: the same empty-property situation is evaluated twice. The result has to stay
     * stable/idempotent and {@code getProperty()} must not mutate the wrapped model object.
     */
    @Test
    void test_GetProperty_EmptyPropertyCollection_IsIdempotentAndDoesNotMutateTheConcept() {
        // given
        final var concept = new ConceptDefinitionComponent("Lorem ipsum");
        final var accessorUnderTest = new ConceptDefinitionComponentAccessorR4B(cache, concept);
        // when
        final var first = accessorUnderTest.getProperty();
        final var second = accessorUnderTest.getProperty();
        // then
        assertAll(() -> assertThat(first).isEmpty(), () -> assertThat(second).isEmpty(), () -> assertThat(first).isEqualTo(second), () -> assertThat(first).isNotSameAs(second), () -> assertThat(concept.getProperty()).isEmpty(), () -> verifyNoInteractions(cache));
    }

    /**
     * Scenario: exactly one {@link ConceptPropertyComponent} is present. The stream maps exactly
     * one component and the resulting element is the accessor delivered by the cache.
     */
    @ParameterizedTest(name = "[{index}] url=\"{0}\", value=\"{1}\"")
    @CsvSource({ "http://lorem.ipsum/dolor#sit, ipsum", "http://amet.consectetur/adipiscing#elit, adipiscing", "urn:oid:1.2.3.4#code, consectetur" })
    void test_GetProperty_SingleElement_MapsExactlyOnePropertyAccessor(final String url, final String value) {
        // given - a real model object holding a single, fully configured property
        final var component = new ConceptPropertyComponent().setValue(new StringType(url + "#" + value));
        final var concept = new ConceptDefinitionComponent("Lorem ipsum").addProperty(component);
        final var accessorUnderTest = new ConceptDefinitionComponentAccessorR4B(cache, concept);
        final var wrappedProperty = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(same(component), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = accessorUnderTest.getProperty();
        // then
        assertAll(() -> assertThat(result).hasSize(1), () -> assertThat(result.get(0)).isNotNull(), () -> assertThat(result.get(0)).isInstanceOf(IConceptPropertyComponentAccessor.class), () -> assertThat(result).containsExactly(wrappedProperty));
    }

    /**
     * Scenario: for a single element property list the cache lookup happens exactly once, with the
     * very same component instance and {@link IConceptPropertyComponentAccessor} as arguments.
     */
    @Test
    void test_GetProperty_SingleElement_CacheLookupInvokedExactlyOnce() {
        // given
        final var component = mock(ConceptPropertyComponent.class);
        when(wrappedConcept.getProperty()).thenReturn(List.of(component));
        final var wrappedProperty = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(same(component), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty);
        // when
        final var result = accessor.getProperty();
        // then
        assertAll(() -> assertThat(result).containsExactly(wrappedProperty), () -> verify(cache, times(1)).getAccessor(same(component), eq(IConceptPropertyComponentAccessor.class)), () -> verifyNoMoreInteractions(cache));
    }

    /**
     * Scenario: three property components are added to the concept. The returned list must contain
     * one accessor per component and preserve the insertion order.
     */
    @Test
    void test_GetProperty_ThreeElements_PreservesInsertionOrder() {
        // given
        final var property1 = mock(ConceptPropertyComponent.class);
        final var property2 = mock(ConceptPropertyComponent.class);
        final var property3 = mock(ConceptPropertyComponent.class);
        when(wrappedConcept.getProperty()).thenReturn(List.of(property1, property2, property3));
        final var wrapped1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrapped2 = mock(IConceptPropertyComponentAccessor.class);
        final var wrapped3 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(same(property1), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrapped1);
        when(cache.getAccessor(same(property2), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrapped2);
        when(cache.getAccessor(same(property3), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrapped3);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();
        // then
        assertAll(() -> assertThat(result).hasSize(3), () -> assertThat(result).containsExactly(wrapped1, wrapped2, wrapped3), () -> assertThat(result).doesNotContainNull());
    }

    /**
     * Scenario: parametrised element counts (1..10). Every element triggers exactly one accessor
     * lookup, performed in the order the components appear in the property list.
     */
    @ParameterizedTest(name = "[{index}] {0} property component(s)")
    @ValueSource(ints = { 1, 2, 3, 5, 10 })
    void test_GetProperty_NElements_OneCacheLookupPerComponentInOriginalOrder(final int numberOfProperties) {
        // given
        final List<ConceptPropertyComponent> components = new ArrayList<>();
        for (int index = 0; index < numberOfProperties; index++) {
            components.add(new ConceptPropertyComponent().setValue(new StringType(PROPERTY_URL + "#" + index + "-ipsum-" + index)));
        }
        when(wrappedConcept.getProperty()).thenReturn(components);
        final List<IConceptPropertyComponentAccessor> expectedAccessors = new ArrayList<>();
        for (final ConceptPropertyComponent component : components) {
            final var wrappedProperty = mock(IConceptPropertyComponentAccessor.class);
            expectedAccessors.add(wrappedProperty);
            when(cache.getAccessor(same(component), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty);
        }
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();
        // then
        final InOrder inOrder = inOrder(cache);
        for (final ConceptPropertyComponent component : components) {
            inOrder.verify(cache).getAccessor(same(component), eq(IConceptPropertyComponentAccessor.class));
        }
        assertAll(() -> assertThat(result).hasSize(numberOfProperties), () -> assertThat(result).containsExactlyElementsOf(expectedAccessors), () -> verify(cache, times(numberOfProperties)).getAccessor(any(ConceptPropertyComponent.class), eq(IConceptPropertyComponentAccessor.class)), () -> verifyNoMoreInteractions(cache));
    }

    /**
     * Scenario: two property components carrying identical values. The mapping is purely positional,
     * hence no de-duplication/collapsing may happen: two distinct accessors are created.
     */
    @Test
    void test_GetProperty_IdenticalValuedComponents_AreNotCollapsed() {
        // given - two structurally identical (but distinct) property components
        final var property1 = new ConceptPropertyComponent().setValue(new StringType(PROPERTY_URL + "#dolor"));
        final var property2 = new ConceptPropertyComponent().setValue(new StringType(PROPERTY_URL + "#dolor"));
        final var concept = new ConceptDefinitionComponent("Lorem ipsum").addProperty(property1).addProperty(property2);
        final var accessorUnderTest = new ConceptDefinitionComponentAccessorR4B(cache, concept);
        final var wrapped1 = mock(IConceptPropertyComponentAccessor.class);
        final var wrapped2 = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(same(property1), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrapped1);
        when(cache.getAccessor(same(property2), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrapped2);
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = accessorUnderTest.getProperty();
        // then
        assertAll(() -> assertThat(result).hasSize(2), () -> assertThat(result).containsExactly(wrapped1, wrapped2), () -> assertThat(result.get(0)).isNotSameAs(result.get(1)), () -> assertThat(result).doesNotHaveDuplicates());
    }

    /**
     * Scenario: {@code ImmutableList.toImmutableList()} must enforce immutability, therefore every
     * modification attempt on the returned collection has to fail.
     */
    @Test
    void test_GetProperty_ReturnedListIsUnmodifiable() {
        // given
        final var property1 = mock(ConceptPropertyComponent.class);
        final var property2 = mock(ConceptPropertyComponent.class);
        when(wrappedConcept.getProperty()).thenReturn(List.of(property1, property2));
        when(cache.getAccessor(any(ConceptPropertyComponent.class), eq(IConceptPropertyComponentAccessor.class))).thenAnswer(invocation -> mock(IConceptPropertyComponentAccessor.class));
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();
        final var additionalAccessor = mock(IConceptPropertyComponentAccessor.class);
        // then
        assertAll(() -> assertThatThrownBy(() -> result.add(additionalAccessor)).isInstanceOf(UnsupportedOperationException.class), () -> assertThatThrownBy(() -> result.addAll(List.of(additionalAccessor))).isInstanceOf(UnsupportedOperationException.class), () -> assertThatThrownBy(() -> result.set(0, additionalAccessor)).isInstanceOf(UnsupportedOperationException.class), () -> assertThatThrownBy(() -> result.remove(0)).isInstanceOf(UnsupportedOperationException.class), () -> assertThatThrownBy(() -> result.clear()).isInstanceOf(UnsupportedOperationException.class));
    }

    /**
     * Scenario: the returned immutable list is a snapshot; later modifications of the wrapped
     * model object must not change an already returned list.
     */
    @Test
    void test_GetProperty_ResultIsIndependentFromLaterModelChanges() {
        // given
        final var property1 = new ConceptPropertyComponent().setValue(new StringType(PROPERTY_URL + "#dolor"));
        final var property2 = new ConceptPropertyComponent().setValue(new StringType(PROPERTY_URL + "#2-sit"));
        final var concept = new ConceptDefinitionComponent("Lorem ipsum").addProperty(property1).addProperty(property2);
        final var accessorUnderTest = new ConceptDefinitionComponentAccessorR4B(cache, concept);
        when(cache.getAccessor(any(ConceptPropertyComponent.class), eq(IConceptPropertyComponentAccessor.class))).thenAnswer(invocation -> mock(IConceptPropertyComponentAccessor.class));
        // when - snapshot taken before the model is mutated
        final var snapshot = accessorUnderTest.getProperty();
        concept.getProperty().remove(property1);
        // then
        assertAll(() -> assertThat(snapshot).hasSize(2), () -> assertThat(concept.getProperty()).hasSize(1), () -> assertThat(accessorUnderTest.getProperty()).hasSize(1));
    }

    /**
     * Scenario: two accessors wrapping structurally equal concepts must be equal (via
     * {@code @EqualsAndHashCode(callSuper = true)}) and their {@code getProperty()} results must be
     * element-wise equal, proving the deterministic mapping behaviour.
     *
     * <p>Note: the HAPI model classes do not necessarily implement value based {@code equals()},
     * therefore the accessor equality assertions are guarded by an assumption.
     */
    @Test
    void test_GetProperty_EqualConceptsProduceEquivalentPropertyLists() {
        // given
        final var conceptA = new ConceptDefinitionComponent("Lorem ipsum").addProperty(new ConceptPropertyComponent().setValue(new StringType(PROPERTY_URL + "#dolor")));
        final var conceptB = new ConceptDefinitionComponent("Lorem ipsum").addProperty(new ConceptPropertyComponent().setValue(new StringType(PROPERTY_URL + "#dolor")));
        assumeTrue(conceptA.equals(conceptB), "skipped: ConceptDefinitionComponent does not implement value based equals()");
        final var accessorA = new ConceptDefinitionComponentAccessorR4B(cache, conceptA);
        final var accessorB = new ConceptDefinitionComponentAccessorR4B(cache, conceptB);
        final var wrappedProperty = mock(IConceptPropertyComponentAccessor.class);
        when(cache.getAccessor(any(ConceptPropertyComponent.class), eq(IConceptPropertyComponentAccessor.class))).thenReturn(wrappedProperty);
        // when
        final var propertiesA = accessorA.getProperty();
        final var propertiesB = accessorB.getProperty();
        // then
        assertAll(() -> assertThat(accessorA).isEqualTo(accessorB), () -> assertThat(accessorA).hasSameHashCodeAs(accessorB), () -> assertThat(propertiesA).isEqualTo(propertiesB), () -> assertThat(propertiesA).containsExactly(wrappedProperty), () -> assertThat(propertiesB).containsExactly(wrappedProperty));
    }

    /**
     * Scenario: type contract verification - the declared return type
     * {@code ImmutableList<IConceptPropertyComponentAccessor>} is honoured and no
     * {@link ClassCastException} occurs during the cache based mapping.
     */
    @Test
    void test_GetProperty_HonoursDeclaredReturnTypeContract() {
        // given
        final var property1 = mock(ConceptPropertyComponent.class);
        final var property2 = mock(ConceptPropertyComponent.class);
        when(wrappedConcept.getProperty()).thenReturn(List.of(property1, property2));
        when(cache.getAccessor(any(ConceptPropertyComponent.class), eq(IConceptPropertyComponentAccessor.class))).thenAnswer(invocation -> mock(IConceptPropertyComponentAccessor.class));
        // when
        final ImmutableList<IConceptPropertyComponentAccessor> result = accessor.getProperty();
        // then
        assertAll(() -> assertThat(result).isInstanceOf(ImmutableList.class), () -> assertThat(result).hasSize(2), () -> assertThat(result).doesNotContainNull(), () -> assertThat(result).allSatisfy(element -> assertThat(element).isInstanceOf(IConceptPropertyComponentAccessor.class)), () -> assertThat(result.get(0)).isNotSameAs(result.get(1)));
    }

    /**
     * Scenario: the private {@code concept} reference is {@code null} (forced via reflection, since
     * the accessor is normally built through the cache/factory). Dereferencing it inside
     * {@code getProperty()} must raise a {@link NullPointerException} before any cache interaction.
     */
    @Test
    void test_GetProperty_NullWrappedConcept_ThrowsNullPointerException() throws Exception {
        // given - force the private "concept" field of the accessor to null
        final Field conceptField = ConceptDefinitionComponentAccessorR4B.class.getDeclaredField("concept");
        conceptField.setAccessible(true);
        conceptField.set(accessor, null);
        // when / then
        assertThrows(NullPointerException.class, () -> accessor.getProperty(), "a null wrapped concept must fail before any stream/cache interaction");
        verifyNoInteractions(cache);
    }

    /**
     * Scenario: distinction between the "empty list" branch and the "null list" branch - if the
     * property list reference itself is {@code null}, {@code getProperty()} must fail with a
     * {@link NullPointerException} instead of returning an empty {@link ImmutableList}.
     */
    @Test
    void test_GetProperty_NullPropertyListReference_ThrowsNullPointerException() {
        // given - the property list reference itself is null (not merely empty)
        doReturn(null).when(wrappedConcept).getProperty();
        // when / then
        assertThrows(NullPointerException.class, () -> accessor.getProperty(), "a null property list reference must not be silently treated as an empty list");
        verifyNoInteractions(cache);
    }
}
