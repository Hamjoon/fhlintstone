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
package de.fhlintstone.utilities;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class StringUtilitiesTest {

    @Test
    void testToFirstUpper() {
        assertThat(StringUtilities.toFirstUpper("")).isEmpty();
        assertThat(StringUtilities.toFirstUpper("a")).isEqualTo("A");
        assertThat(StringUtilities.toFirstUpper("Z")).isEqualTo("Z");
        assertThat(StringUtilities.toFirstUpper("abc")).isEqualTo("Abc");
        assertThat(StringUtilities.toFirstUpper("ZyZzyx")).isEqualTo("ZyZzyx");
    }

    @Test
    void testToFirstLower() {
        assertThat(StringUtilities.toFirstLower("")).isEmpty();
        assertThat(StringUtilities.toFirstLower("a")).isEqualTo("a");
        assertThat(StringUtilities.toFirstLower("Z")).isEqualTo("z");
        assertThat(StringUtilities.toFirstLower("abc")).isEqualTo("abc");
        assertThat(StringUtilities.toFirstLower("ZyZzyx")).isEqualTo("zyZzyx");
    }

    @Test
    void testSeparatorToCamelCase() {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> StringUtilities.separatorToCamelCase("foobar", ""));
        assertThat(StringUtilities.separatorToCamelCase("", "-")).isEmpty();
        assertThat(StringUtilities.separatorToCamelCase("", "[]")).isEmpty();
        assertThat(StringUtilities.separatorToCamelCase("abc-def", "-")).isEqualTo("abcDef");
        assertThat(StringUtilities.separatorToCamelCase("abc-def-g-hi-jkl", "-"))
                .isEqualTo("abcDefGHiJkl");
        assertThat(StringUtilities.separatorToCamelCase("abC-dEf-Ghi", "-")).isEqualTo("abCDEfGhi");
        assertThat(StringUtilities.separatorToCamelCase("abc_def", "_")).isEqualTo("abcDef");
        assertThat(StringUtilities.separatorToCamelCase("abc<def<>ghi>jkl", "<>"))
                .isEqualTo("abc<defGhi>jkl");
    }
}
