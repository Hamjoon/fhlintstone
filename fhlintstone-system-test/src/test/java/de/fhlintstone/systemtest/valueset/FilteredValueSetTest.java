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
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.r4.model.Coding;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("SystemTest")
class FilteredValueSetTest {

    @Test
    void test_EnumConstants() {
        final var constants = FilteredValueSet.class.getEnumConstants();
        assertThat(constants).containsExactlyInAnyOrder(FilteredValueSet.GRANDCHILD);
    }

    @ParameterizedTest
    @CsvSource(
            value = {"Grandchild, GRANDCHILD", ", (null)"},
            nullValues = "(null)")
    void test_fromCode_withValidValue(String code, FilteredValueSet expectedConstant) {
        assertThat(FilteredValueSet.fromCode(code)).isEqualTo(expectedConstant);
    }

    @Test
    void test_fromCode_withInvalidValue() {
        assertThatExceptionOfType(FHIRException.class).isThrownBy(() -> FilteredValueSet.fromCode("iNvAlId"));
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "GRANDCHILD, Grandchild",
            })
    void test_ToCode(FilteredValueSet constant, String expectedCode) {
        assertThat(constant.toCode()).isEqualTo(expectedCode);
    }

    @ParameterizedTest
    @CsvSource(value = {"http://fhlintstone.de/test/pkg0024/cs/hierarchy, Grandchild, GRANDCHILD"})
    void test_fromCoding_withValidValue(String system, String code, FilteredValueSet expectedConstant) {
        final var coding = new Coding(system, code, "any display value");
        assertThat(FilteredValueSet.fromCoding(coding)).isEqualTo(expectedConstant);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "http://fhlintstone.de/test/pkg0024/cs/hierarchy, Foo",
                "http://foo.bar/org, GRANDCHILD",
                "http://foo.bar/org, Baz",
                "(null), GRANDCHILD",
                "http://fhlintstone.de/test/pkg0024/cs/hierarchy, (null)"
            },
            nullValues = "(null)")
    void test_fromCoding_withInvalidValue(String system, String code) {
        final var coding = new Coding(system, code, "any display value");
        assertThatExceptionOfType(FHIRException.class).isThrownBy(() -> FilteredValueSet.fromCoding(coding));
    }

    @ParameterizedTest
    @CsvSource(
            value = {"GRANDCHILD, http://fhlintstone.de/test/pkg0024/cs/hierarchy, Grandchild, Grandchild of Child 2"})
    void test_toCoding(FilteredValueSet constant, String expectedSystem, String expectedCode, String expectedDisplay) {
        final var coding = constant.toCoding();
        assertThat(coding.getSystem()).isEqualTo(expectedSystem);
        assertThat(coding.getCode()).isEqualTo(expectedCode);
        assertThat(coding.getDisplay()).isEqualTo(expectedDisplay);
    }

    @ParameterizedTest
    @CsvSource(value = {"GRANDCHILD, http://fhlintstone.de/test/pkg0024/cs/hierarchy"})
    void test_getSystem(FilteredValueSet constant, String expectedSystem) {
        assertThat(constant.getSystem()).isEqualTo(expectedSystem);
    }

    @ParameterizedTest
    @CsvSource(value = {"GRANDCHILD, Grandchild of Child 2"})
    void test_getDisplay(FilteredValueSet constant, String expectedDisplay) {
        assertThat(constant.getDisplay()).isEqualTo(expectedDisplay);
    }
}
