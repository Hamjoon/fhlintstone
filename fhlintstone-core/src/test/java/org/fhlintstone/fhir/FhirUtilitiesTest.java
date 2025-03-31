package org.fhlintstone.fhir;

/*-
 * #%L
 * Fhlintstone FHIR implementation generator
 * %%
 * Copyright (C) 2025 Fhlintstone authors and contributors
 * %%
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
 * #L%
 */

import com.google.common.collect.ImmutableList;
import org.fhlintstone.accessors.codesystem.IConceptDefinitionComponentAccessor;
import org.fhlintstone.accessors.codesystem.IConceptPropertyComponentAccessor;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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

        final var grandchildConcept = mockConceptDefinitionComponent(
                "grandchild", ImmutableList.of(), ImmutableList.of()
        );
        final var childConcept = mockConceptDefinitionComponent(
                "child", ImmutableList.of(grandchildConcept), ImmutableList.of()
        );
        final var parentConcept = mockConceptDefinitionComponent(
                parentCode, ImmutableList.of(childConcept), ImmutableList.of()
        );
        final var unrelatedConcept = mockConceptDefinitionComponent(
                "unrelated", ImmutableList.of(), ImmutableList.of()
        );

        final var concepts = List.of(parentConcept, unrelatedConcept);

        final var result = FhirUtilities.flattenConceptHierarchy(concepts);


        assertThat(result).hasSize(4)
                .hasSameElementsAs(List.of(parentConcept, unrelatedConcept, childConcept, grandchildConcept));
    }

    private IConceptDefinitionComponentAccessor mockConceptDefinitionComponent(
            String code, ImmutableList<IConceptDefinitionComponentAccessor> children,
            ImmutableList<IConceptPropertyComponentAccessor> properties
    ) {
        final var conceptDefinitionComponent = mock(IConceptDefinitionComponentAccessor.class);
        when(conceptDefinitionComponent.getCode()).thenReturn(Optional.of(code));
        when(conceptDefinitionComponent.getChildConcept()).thenReturn(children);
        when(conceptDefinitionComponent.getProperty()).thenReturn(properties);
        return conceptDefinitionComponent;
    }

    private IConceptPropertyComponentAccessor mockConceptPropertyComponent(String code) {
        final var conceptPropertyComponent = mock(IConceptPropertyComponentAccessor.class);
        when(conceptPropertyComponent.getCode()).thenReturn(Optional.of(code));
        return conceptPropertyComponent;
    }
}
