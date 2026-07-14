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
package de.fhlintstone.systemtest.valueset;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Generated from {@code FhlintstoneTestLettersVSV1} (pkg0027), which has no
 * {@code compose.include.version} pin and references
 * {@code FhlintstoneTestLettersCSV2} (CodeSystem.version {@code 2.0.0}).
 *
 * <p>When no version is pinned on the ValueSet's include, {@code Coding.version} on the generated {@code toCoding()} method
 * must be populated from the referenced CodeSystem's business version.
 */
@Tag("SystemTest")
class CodingVersionValueSetTest {
    @ParameterizedTest
    @CsvSource(
            value = {
                "D, http://fhlintstone.de/test/pkg0027/cs/letters, D, Delta",
                "E, http://fhlintstone.de/test/pkg0027/cs/letters, E, Echo",
                "F, http://fhlintstone.de/test/pkg0027/cs/letters, F, Foxtrot"
            })
    void test_toCoding(
            CodingVersionValueSet constant, String expectedSystem, String expectedCode, String expectedDisplay) {
        final var coding = constant.toCoding();
        assertThat(coding.getSystem()).isEqualTo(expectedSystem);
        assertThat(coding.getCode()).isEqualTo(expectedCode);
        assertThat(coding.getDisplay()).isEqualTo(expectedDisplay);
        // No compose.include.version pin on FhlintstoneTestLettersVSV1: Coding.version
        // must be taken from the referenced CodeSystem's ^version ("2.0.0").
        assertThat(coding.getVersion()).isEqualTo("2.0.0");
    }
}
