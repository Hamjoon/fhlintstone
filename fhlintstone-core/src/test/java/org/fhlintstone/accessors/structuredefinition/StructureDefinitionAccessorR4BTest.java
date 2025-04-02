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
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.jupiter.api.Test;

class StructureDefinitionAccessorR4BTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(StructureDefinitionAccessorR4B.class)
                .withIgnoredFields(
                        "logger",
                        "differentialSupplier",
                        "snapshotSupplier",
                        "extensionsSupplier",
                        "modifierExtensionsSupplier")
                .withPrefabValues(
                        StructureDefinition.class,
                        mock(StructureDefinition.class, "StructureDefinition 1"),
                        mock(StructureDefinition.class, "StructureDefinition 2"))
                .verify();
    }
}
