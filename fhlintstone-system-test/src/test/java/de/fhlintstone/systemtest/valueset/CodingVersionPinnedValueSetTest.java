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
 * Generated from {@code FhlintstoneTestLettersVSV1Pinned} (pkg0027), which pins
 * {@code compose.include.version} to {@code 1.0.0} on an include.
 *
 * <p>Verifies the precedence rule: an explicit {@code compose.include.version} pin
 * takes precedence over {@code CodeSystem.version} when populating
 * {@code Coding.version} in the generated {@code toCoding()} method.
 */
@Tag("SystemTest")
class CodingVersionPinnedValueSetTest {

    @ParameterizedTest
    @CsvSource(
            value = {
                "D, http://fhlintstone.de/test/pkg0027/cs/letters, D, Delta",
                "E, http://fhlintstone.de/test/pkg0027/cs/letters, E, Echo",
                "F, http://fhlintstone.de/test/pkg0027/cs/letters, F, Foxtrot"
            })
    void test_toCoding(
            CodingVersionPinnedValueSet constant, String expectedSystem, String expectedCode, String expectedDisplay) {
        final var coding = constant.toCoding();
        assertThat(coding.getSystem()).isEqualTo(expectedSystem);
        assertThat(coding.getCode()).isEqualTo(expectedCode);
        assertThat(coding.getDisplay()).isEqualTo(expectedDisplay);
        // compose.include.version is pinned to "1.0.0" on FhlintstoneTestLettersVSV1Pinned
        assertThat(coding.getVersion()).isEqualTo("1.0.0");
    }
}
