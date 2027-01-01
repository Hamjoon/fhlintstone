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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4_getType_Test {

    /**
     * Mock of the accessor cache (accessor factory) - external dependency.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * Mock of the wrapped HAPI FHIR R4 model object.
     */
    @Mock
    private ElementDefinition elementDefinition;

    /**
     * The test subject.
     */
    private ElementDefinitionAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: the accessor under test is created with the mocked dependencies.
        this.accessor = new ElementDefinitionAccessorR4(this.cache, this.elementDefinition);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that nothing leaks between the test cases.
        this.accessor = null;
    }

    @Test
    void test_GetType_EmptyList() {
        // GIVEN
        when(this.elementDefinition.getType()).thenReturn(List.of());
        // WHEN
        final var result = this.accessor.getType();
        // THEN
        assertThat(result).isEmpty();
        verifyNoInteractions(this.cache);
    }

    @Test
    void test_GetType_SingleEntry() {
        // GIVEN
        final var value = mock(TypeRefComponent.class);
        when(this.elementDefinition.getType()).thenReturn(List.of(value));
        final var wrappedValue = mock(IElementTypeRefComponentAccessor.class);
        when(this.cache.getAccessor(value, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedValue);
        // WHEN
        final var result = this.accessor.getType();
        // THEN
        assertThat(result).containsExactly(wrappedValue);
    }

    @Test
    void test_GetType_ListWithContent() {
        // GIVEN
        final var value1 = mock(TypeRefComponent.class);
        final var value2 = mock(TypeRefComponent.class);
        final var value3 = mock(TypeRefComponent.class);
        when(this.elementDefinition.getType()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(IElementTypeRefComponentAccessor.class);
        final var wrappedValue2 = mock(IElementTypeRefComponentAccessor.class);
        final var wrappedValue3 = mock(IElementTypeRefComponentAccessor.class);
        when(this.cache.getAccessor(value1, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedValue1);
        when(this.cache.getAccessor(value2, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedValue2);
        when(this.cache.getAccessor(value3, IElementTypeRefComponentAccessor.class)).thenReturn(wrappedValue3);
        // WHEN
        final var result = this.accessor.getType();
        // THEN
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
    }

    /**
     * Scenario: an {@link ElementDefinition} without any type components must yield an empty,
     * non-null immutable list instead of {@code null} and the accessor cache must never be queried.
     * <p>
     * Here a <em>real</em> (non-mocked) {@link ElementDefinition} instance is used, because the
     * default behaviour of the HAPI FHIR model ({@code getType()} returning an empty list) shall
     * be verified end-to-end for this focal method.
     */
    @Test
    @DisplayName("getType() returns an empty immutable list if the ElementDefinition carries no types")
    void test_GetType_ReturnsEmptyListWhenElementHasNoTypes() {
        // GIVEN: a genuine R4 ElementDefinition ('Patient.name') whose type list is empty.
        final var realElementDefinition = new ElementDefinition();
        realElementDefinition.setPath("Patient.name");
        // Sanity check of the precondition: no type components are present.
        assertThat(realElementDefinition.getType()).isNotNull().isEmpty();
        // GIVEN: the test subject is rebuilt with the real model object and the mocked cache.
        final var subject = new ElementDefinitionAccessorR4(this.cache, realElementDefinition);
        // WHEN
        final var result = subject.getType();
        // THEN: a non-null, empty (immutable) list is returned ...
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).hasSize(0);
        // ... and therefore the accessor cache is not used at all.
        verifyNoInteractions(this.cache);
    }
}
