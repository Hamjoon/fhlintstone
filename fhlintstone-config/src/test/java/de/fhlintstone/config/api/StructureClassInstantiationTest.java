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
package de.fhlintstone.config.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("UnitTest")
class StructureClassInstantiationTest {

    @ParameterizedTest
    @CsvSource({
        "abstract, ABSTRACT",
        "ABSTRACT, ABSTRACT",
        "Abstract, ABSTRACT",
        "default, DEFAULT",
        "DEFAULT, DEFAULT",
        "builder, BUILDER",
        "BUILDER, BUILDER"
    })
    void test_fromString_withValidValue(String input, StructureClassInstantiation expected) {
        assertThat(StructureClassInstantiation.fromString(input)).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"bogus", "abstractt", " abstract"})
    void test_fromString_withInvalidValue(String input) {
        assertThatIllegalArgumentException().isThrownBy(() -> StructureClassInstantiation.fromString(input));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void test_fromString_withNullOrEmptyValue(String input) {
        assertThatIllegalArgumentException().isThrownBy(() -> StructureClassInstantiation.fromString(input));
    }

    @Test
    void test_values_hasExactlyThreeEntries() {
        assertThat(StructureClassInstantiation.values())
                .containsExactly(
                        StructureClassInstantiation.ABSTRACT,
                        StructureClassInstantiation.DEFAULT,
                        StructureClassInstantiation.BUILDER);
    }
}
