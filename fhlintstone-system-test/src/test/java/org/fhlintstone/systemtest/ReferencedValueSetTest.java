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
package org.fhlintstone.systemtest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Coding;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReferencedValueSetTest {

    @Test
    void test_EnumConstants() {
        final var constants = ReferencedValueSet.class.getEnumConstants();
        assertThat(constants).containsExactlyInAnyOrder(ReferencedValueSet.C, ReferencedValueSet.D);
    }

    @ParameterizedTest
    @CsvSource(
            value = {"C, C", "D, D", ", (null)"},
            nullValues = "(null)")
    void test_fromCode_withValidValue(String code, ReferencedValueSet expectedConstant) {
        assertThat(ReferencedValueSet.fromCode(code)).isEqualTo(expectedConstant);
    }

    @Test
    void test_fromCode_withInvalidValue() {
        assertThatExceptionOfType(FHIRException.class).isThrownBy(() -> ReferencedValueSet.fromCode("iNvAlId"));
    }

    @ParameterizedTest
    @CsvSource(value = {"C, C", "D, D"})
    void test_ToCode(ReferencedValueSet constant, String expectedCode) {
        assertThat(constant.toCode()).isEqualTo(expectedCode);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "http://fhlintstone.org/test/pkg0024/cs/letters, C, C",
                "http://fhlintstone.org/test/pkg0024/cs/letters, D, D"
            })
    void test_fromCoding_withValidValue(String system, String code, ReferencedValueSet expectedConstant) {
        final var coding = new Coding(system, code, "any display value");
        assertThat(ReferencedValueSet.fromCoding(coding)).isEqualTo(expectedConstant);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "http://fhlintstone.org/test/pkg0024/cs/letters, Foo",
                "http://foo.bar/org, C",
                "http://foo.bar/org, Baz",
                "(null), D",
                "http://fhlintstone.org/test/pkg0024/cs/letters, (null)"
            },
            nullValues = "(null)")
    void test_fromCoding_withInvalidValue(String system, String code) {
        final var coding = new Coding(system, code, "any display value");
        assertThatExceptionOfType(FHIRException.class).isThrownBy(() -> ReferencedValueSet.fromCoding(coding));
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "C, http://fhlintstone.org/test/pkg0024/cs/letters, C, Charlie",
                "D, http://fhlintstone.org/test/pkg0024/cs/letters, D, Delta"
            })
    void test_toCoding(
            ReferencedValueSet constant, String expectedSystem, String expectedCode, String expectedDisplay) {
        final var coding = constant.toCoding();
        assertThat(coding.getSystem()).isEqualTo(expectedSystem);
        assertThat(coding.getCode()).isEqualTo(expectedCode);
        // FIXME #106 display value is currently missing
        // assertThat(coding.getDisplay()).isEqualTo(expectedDisplay);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "C, http://fhlintstone.org/test/pkg0024/cs/letters",
                "D, http://fhlintstone.org/test/pkg0024/cs/letters"
            })
    void test_getSystem(ReferencedValueSet constant, String expectedSystem) {
        assertThat(constant.getSystem()).isEqualTo(expectedSystem);
    }

    @ParameterizedTest
    @CsvSource(value = {"C, Charlie", "D, Delta"})
    @Disabled("see issue #106")
    // FIXME #106 display value is currently missing
    void test_getDisplay(ReferencedValueSet constant, String expectedDisplay) {
        assertThat(constant.getDisplay()).isEqualTo(expectedDisplay);
    }
}
