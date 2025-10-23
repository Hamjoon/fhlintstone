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
package de.fhlintstone.systemtest.profile;

import static org.assertj.core.api.Assertions.assertThat;

import de.fhlintstone.systemtest.AttributeIndependentElementTester;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("SystemTest")
class PatternIdentifierTest {

    @Test
    void testAttributeIndependent() {
        AttributeIndependentElementTester.<PatternIdentifier>builder()
                .withElementSupplier(PatternIdentifier::new)
                .withFhirType("PatternIdentifier")
                .build()
                .runTests();
    }

    @Test
    void testFixedValues() {
        final var identifier = PatternIdentifier.create();
        final var typeCoding = identifier.getType().getCodingFirstRep();
        assertThat(typeCoding.getSystem()).isEqualTo("http://terminology.hl7.org/CodeSystem/v2-0203");
        assertThat(typeCoding.getCode()).isEqualTo("MR");
    }
}
