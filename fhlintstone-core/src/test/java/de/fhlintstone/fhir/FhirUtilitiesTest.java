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
package de.fhlintstone.fhir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("UnitTest")
class FhirUtilitiesTest {
    @Test
    void test_flattenConceptHierarchy_Empty() {
        final List<IConceptDefinitionComponentAccessor> concepts = List.of();

        final var result = FhirUtilities.flattenConceptHierarchy(concepts);

        assertThat(result).isEmpty();
    }

    @Test
    void test_flattenConceptHierarchy_HierarchicalConcepts() {
        final var parentCode = "parent";

        final var grandchildConcept =
                mockConceptDefinitionComponent("grandchild", ImmutableList.of(), ImmutableList.of());
        final var childConcept =
                mockConceptDefinitionComponent("child", ImmutableList.of(grandchildConcept), ImmutableList.of());
        final var parentConcept =
                mockConceptDefinitionComponent(parentCode, ImmutableList.of(childConcept), ImmutableList.of());
        final var unrelatedConcept =
                mockConceptDefinitionComponent("unrelated", ImmutableList.of(), ImmutableList.of());

        final var concepts = List.of(parentConcept, unrelatedConcept);

        final var result = FhirUtilities.flattenConceptHierarchy(concepts);

        assertThat(result)
                .hasSize(4)
                .hasSameElementsAs(List.of(parentConcept, unrelatedConcept, childConcept, grandchildConcept));
    }

    @ParameterizedTest
    @CsvSource({
        "parent.child:grandchild,parent.child",
        "parent.child.grandchild,parent.child",
        "parent:child.grandchild,parent:child"
    })
    void test_getParentId(String input, String expected) {
        final var result = FhirUtilities.getParentId(input);
        assertThat(result).isPresent().contains(expected);
    }

    @Test
    void test_getParentId_NoParent() {
        final var result = FhirUtilities.getParentId("parent");
        assertThat(result).isEmpty();
    }

    private IConceptDefinitionComponentAccessor mockConceptDefinitionComponent(
            String code,
            ImmutableList<IConceptDefinitionComponentAccessor> children,
            ImmutableList<IConceptPropertyComponentAccessor> properties) {
        final var conceptDefinitionComponent = mock(IConceptDefinitionComponentAccessor.class);
        when(conceptDefinitionComponent.getCode()).thenReturn(Optional.of(code));
        when(conceptDefinitionComponent.getChildConcept()).thenReturn(children);
        when(conceptDefinitionComponent.getProperty()).thenReturn(properties);
        return conceptDefinitionComponent;
    }
}
