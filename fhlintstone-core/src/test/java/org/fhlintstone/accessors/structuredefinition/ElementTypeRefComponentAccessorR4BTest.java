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
package org.fhlintstone.accessors.structuredefinition;

import static org.mockito.Mockito.mock;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.junit.jupiter.api.Test;

class ElementTypeRefComponentAccessorR4BTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ElementTypeRefComponentAccessorR4B.class)
                .withPrefabValues(
                        ElementDefinitionBindingComponent.class,
                        mock(ElementDefinitionBindingComponent.class, "component 1"),
                        mock(ElementDefinitionBindingComponent.class, "component 2"))
                .withPrefabValues(
                        TypeRefComponent.class,
                        mock(TypeRefComponent.class, "type 1"),
                        mock(TypeRefComponent.class, "type 2"))
                .verify();
    }
}
