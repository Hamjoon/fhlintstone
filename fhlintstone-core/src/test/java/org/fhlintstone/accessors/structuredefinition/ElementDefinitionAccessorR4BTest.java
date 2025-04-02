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
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.jupiter.api.Test;

class ElementDefinitionAccessorR4BTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ElementDefinitionAccessorR4B.class)
                .withIgnoredFields("bindingSupplier", "typeSupplier")
                .withPrefabValues(
                        ElementDefinition.class,
                        mock(ElementDefinition.class, "ElementDefinition 1"),
                        mock(ElementDefinition.class, "ElementDefinition 2"))
                .verify();
    }
}
