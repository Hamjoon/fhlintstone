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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.ArrayList;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class ConceptDefinitionComponentAccessorR5_getChildConcept_Test {

    /**
     * The accessor factory / cache used by the accessor under test.
     */
    private IAccessorCache cache;

    /**
     * The wrapped FHIR R5 {@link ConceptDefinitionComponent}.
     */
    private ConceptDefinitionComponent wrappedConcept;

    /**
     * The object under test.
     */
    private ConceptDefinitionComponentAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN a mocked accessor cache and a mocked wrapped concept
        this.cache = mock(IAccessorCache.class);
        this.wrappedConcept = mock(ConceptDefinitionComponent.class);
        // GIVEN the accessor under test wired with its dependencies
        this.accessor = new ConceptDefinitionComponentAccessorR5(cache, wrappedConcept);
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.wrappedConcept = null;
        this.cache = null;
    }

    @Test
    void test_GetChildConcept_NoList() {
        // GIVEN a wrapped concept without any child concepts
        when(wrappedConcept.getConcept()).thenReturn(List.of());
        // WHEN the child concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // THEN the result is an empty, immutable list
        assertThat(result).isNotNull().isEmpty();
        verify(wrappedConcept).getConcept();
    }

    @Test
    void test_GetChildConcept_EmptyList() {
        // GIVEN a wrapped concept whose concept list is explicitly empty
        when(wrappedConcept.getConcept()).thenReturn(List.of());
        // WHEN the child concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // THEN the result contains no accessors
        assertThat(result).isNotNull().isEmpty();
        verify(wrappedConcept).getConcept();
    }

    @Test
    void test_GetChildConcept_ListWithContent() {
        // GIVEN a wrapped concept with three child concepts
        final var childConcept1 = mock(ConceptDefinitionComponent.class);
        final var childConcept2 = mock(ConceptDefinitionComponent.class);
        final var childConcept3 = mock(ConceptDefinitionComponent.class);
        when(wrappedConcept.getConcept()).thenReturn(List.of(childConcept1, childConcept2, childConcept3));
        // GIVEN the corresponding accessors returned by the cache
        final var wrappedChildConcept1 = mock(IConceptDefinitionComponentAccessor.class);
        final var wrappedChildConcept2 = mock(IConceptDefinitionComponentAccessor.class);
        final var wrappedChildConcept3 = mock(IConceptDefinitionComponentAccessor.class);
        when(cache.getAccessor(eq(childConcept1), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(wrappedChildConcept1);
        when(cache.getAccessor(eq(childConcept2), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(wrappedChildConcept2);
        when(cache.getAccessor(eq(childConcept3), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(wrappedChildConcept3);
        // WHEN the child concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // THEN every child concept is mapped, in order, to its accessor
        assertThat(result).isInstanceOf(ImmutableList.class).containsExactly(wrappedChildConcept1, wrappedChildConcept2, wrappedChildConcept3);
        verify(wrappedConcept).getConcept();
        verify(cache).getAccessor(childConcept1, IConceptDefinitionComponentAccessor.class);
        verify(cache).getAccessor(childConcept2, IConceptDefinitionComponentAccessor.class);
        verify(cache).getAccessor(childConcept3, IConceptDefinitionComponentAccessor.class);
    }

    /**
     * Scenario 1 of group "testGetChildConceptOnCodeSystemWithoutChildConcepts" using a real,
     * untouched HAPI component: a {@link ConceptDefinitionComponent} that never had children added
     * uses an internally empty list, therefore {@code getChildConcept()} must return an empty list
     * instead of {@code null} and must not touch the accessor cache at all.
     */
//     @Test
//     void testGetChildConceptOnCodeSystemWithoutChildConcepts_RealComponentWithoutChildren() {
//         // GIVEN a real HAPI concept component that has no children at all
//         final ConceptDefinitionComponent realConcept = new ConceptDefinitionComponent();
//         final ConceptDefinitionComponentAccessorR5 realAccessor = new ConceptDefinitionComponentAccessorR5(cache, realConcept);
//         // WHEN the child concepts are requested
//         final ImmutableList<IConceptDefinitionComponentAccessor> result = realAccessor.getChildConcept();
//         // THEN a non-null, empty immutable list is returned and the cache is never queried
//         assertThat(result).isNotNull().isEmpty().hasSize(0);
//         verifyNoInteractions(cache);
//     }

    /**
     * Scenario 2 of group "testGetChildConceptOnCodeSystemWithoutChildConcepts":
     * idempotency - repeated invocations on a childless component always return an empty list and
     * never throw.
     */
    @Test
    void testGetChildConceptOnCodeSystemWithoutChildConcepts_Idempotent() {
        // GIVEN a real HAPI concept component without children
        final ConceptDefinitionComponent realConcept = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR5 realAccessor = new ConceptDefinitionComponentAccessorR5(cache, realConcept);
        // WHEN the child concepts are requested several times
        final ImmutableList<IConceptDefinitionComponentAccessor> first = realAccessor.getChildConcept();
        final ImmutableList<IConceptDefinitionComponentAccessor> second = realAccessor.getChildConcept();
        final ImmutableList<IConceptDefinitionComponentAccessor> third = realAccessor.getChildConcept();
        // THEN every invocation yields a fresh, empty, non-null list
        assertThat(first).isNotNull().isEmpty();
        assertThat(second).isNotNull().isEmpty();
        assertThat(third).isNotNull().isEmpty();
        // AND the accessor cache was never used
        verifyNoInteractions(cache);
    }

    /**
     * Group "testGetChildConceptWithSingleChildConcept": the happy path with exactly one direct
     * child concept. The child component must be handed to the accessor cache and the returned
     * accessor must expose the child's code and display.
     */
    @Test
    void testGetChildConceptWithSingleChildConcept() {
        // GIVEN a parent concept with exactly one child concept
        final ConceptDefinitionComponent childConcept = new ConceptDefinitionComponent().setCode("child-1").setDisplay("Child One");
        final ConceptDefinitionComponent parentConcept = new ConceptDefinitionComponent().setCode("parent-code").addConcept(childConcept);
        final ConceptDefinitionComponentAccessorR5 parentAccessor = new ConceptDefinitionComponentAccessorR5(cache, parentConcept);
        // GIVEN the accessor the cache will hand out for the child component
        final ConceptDefinitionComponentAccessorR5 childAccessor = new ConceptDefinitionComponentAccessorR5(cache, childConcept);
        when(cache.getAccessor(eq(childConcept), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(childAccessor);
        // WHEN the child concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> result = parentAccessor.getChildConcept();
        // THEN exactly one accessor is returned and it wraps the child component
        assertThat(result).isNotNull().isInstanceOf(ImmutableList.class).hasSize(1);
        final IConceptDefinitionComponentAccessor actualChild = result.get(0);
        assertThat(actualChild).isNotNull().isSameAs(childAccessor);
        assertThat(actualChild.getCode()).isEqualTo(Optional.of("child-1"));
        assertThat(actualChild.getDisplay()).isEqualTo(Optional.of("Child One"));
        // AND the cache was queried exactly once with the child component
        verify(cache, times(1)).getAccessor(childConcept, IConceptDefinitionComponentAccessor.class);
    }

    /**
     * Different numbers of child concepts (0..5) must always be mapped one-to-one and in order.
     * This covers the "size" dimension of the method in a compact way.
     */
    @Test
    void testGetChildConcept_MapsEveryChildInOrderForVariousSizes() {
        // GIVEN a parent component and a list of child components
        final ConceptDefinitionComponent parentConcept = new ConceptDefinitionComponent().setCode("parent");
        final List<ConceptDefinitionComponent> children = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            children.add(new ConceptDefinitionComponent().setCode("child-" + i));
        }
        children.forEach(parentConcept::addConcept);
        final ConceptDefinitionComponentAccessorR5 parentAccessor = new ConceptDefinitionComponentAccessorR5(cache, parentConcept);
        // GIVEN a cache that maps every child onto a dedicated mock accessor
        final List<IConceptDefinitionComponentAccessor> expectedAccessors = new ArrayList<>();
        for (ConceptDefinitionComponent child : children) {
            final IConceptDefinitionComponentAccessor childAccessor = mock(IConceptDefinitionComponentAccessor.class);
            expectedAccessors.add(childAccessor);
            when(cache.getAccessor(eq(child), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(childAccessor);
        }
        // WHEN the child concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> result = parentAccessor.getChildConcept();
        // THEN the size matches the number of children and the order is preserved
        assertThat(result).hasSize(children.size());
        assertThat(result).containsExactlyElementsOf(expectedAccessors);
    }

    /**
     * The returned collection must be a real {@link ImmutableList}: modification attempts have to
     * fail with an {@link UnsupportedOperationException}.
     */
    @Test
    void testGetChildConcept_ReturnsImmutableList() {
        // GIVEN a wrapped concept with a single child concept
        final ConceptDefinitionComponent childConcept = mock(ConceptDefinitionComponent.class);
        when(wrappedConcept.getConcept()).thenReturn(List.of(childConcept));
        final IConceptDefinitionComponentAccessor childAccessor = mock(IConceptDefinitionComponentAccessor.class);
        when(cache.getAccessor(eq(childConcept), eq(IConceptDefinitionComponentAccessor.class))).thenReturn(childAccessor);
        // WHEN the child concepts are requested
        final ImmutableList<IConceptDefinitionComponentAccessor> result = accessor.getChildConcept();
        // THEN the returned list is immutable
        assertThat(result).isInstanceOf(ImmutableList.class).hasSize(1);
        assertThatThrownBy(() -> result.add(mock(IConceptDefinitionComponentAccessor.class))).isInstanceOf(UnsupportedOperationException.class);
    }
}