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
class HierarchicalValueSetTest {

    @Test
    void test_EnumConstants() {
        final var constants = HierarchicalValueSet.class.getEnumConstants();
        assertThat(constants)
                .containsExactlyInAnyOrder(
                        HierarchicalValueSet.PARENT,
                        HierarchicalValueSet.CHILD1,
                        HierarchicalValueSet.CHILD2,
                        HierarchicalValueSet.GRANDCHILD);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "Parent    , PARENT",
                "Child1    , CHILD1",
                "Child2    , CHILD2",
                "Grandchild, GRANDCHILD",
                ", (null)"
            },
            nullValues = "(null)")
    void test_fromCode_withValidValue(String code, HierarchicalValueSet expectedConstant) {
        assertThat(HierarchicalValueSet.fromCode(code)).isEqualTo(expectedConstant);
    }

    @Test
    void test_fromCode_withInvalidValue() {
        assertThatExceptionOfType(FHIRException.class).isThrownBy(() -> HierarchicalValueSet.fromCode("iNvAlId"));
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "PARENT    , Parent   ",
                "CHILD1    , Child1   ",
                "CHILD2    , Child2   ",
                "GRANDCHILD, Grandchild",
            })
    void test_ToCode(HierarchicalValueSet constant, String expectedCode) {
        assertThat(constant.toCode()).isEqualTo(expectedCode);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "http://fhlintstone.de/test/pkg0024/cs/hierarchy, Parent    , PARENT",
                "http://fhlintstone.de/test/pkg0024/cs/hierarchy, Child1    , CHILD1",
                "http://fhlintstone.de/test/pkg0024/cs/hierarchy, Child2    , CHILD2",
                "http://fhlintstone.de/test/pkg0024/cs/hierarchy, Grandchild, GRANDCHILD"
            })
    void test_fromCoding_withValidValue(String system, String code, HierarchicalValueSet expectedConstant) {
        final var coding = new Coding(system, code, "any display value");
        assertThat(HierarchicalValueSet.fromCoding(coding)).isEqualTo(expectedConstant);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "http://fhlintstone.de/test/pkg0024/cs/hierarchy, Foo",
                "http://foo.bar/org, PARENT",
                "http://foo.bar/org, Baz",
                "(null), CHILD1",
                "http://fhlintstone.de/test/pkg0024/cs/hierarchy, (null)"
            },
            nullValues = "(null)")
    void test_fromCoding_withInvalidValue(String system, String code) {
        final var coding = new Coding(system, code, "any display value");
        assertThatExceptionOfType(FHIRException.class).isThrownBy(() -> HierarchicalValueSet.fromCoding(coding));
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "PARENT    , http://fhlintstone.de/test/pkg0024/cs/hierarchy,  Parent    , The Parent",
                "CHILD1    , http://fhlintstone.de/test/pkg0024/cs/hierarchy,  Child1    , Child 1",
                "CHILD2    , http://fhlintstone.de/test/pkg0024/cs/hierarchy,  Child2    , Child 2",
                "GRANDCHILD, http://fhlintstone.de/test/pkg0024/cs/hierarchy, Grandchild, Grandchild of Child 2"
            })
    void test_toCoding(
            HierarchicalValueSet constant, String expectedSystem, String expectedCode, String expectedDisplay) {
        final var coding = constant.toCoding();
        assertThat(coding.getSystem()).isEqualTo(expectedSystem);
        assertThat(coding.getCode()).isEqualTo(expectedCode);
        assertThat(coding.getDisplay()).isEqualTo(expectedDisplay);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "PARENT    , http://fhlintstone.de/test/pkg0024/cs/hierarchy",
                "CHILD1    , http://fhlintstone.de/test/pkg0024/cs/hierarchy",
                "CHILD2    , http://fhlintstone.de/test/pkg0024/cs/hierarchy",
                "GRANDCHILD, http://fhlintstone.de/test/pkg0024/cs/hierarchy"
            })
    void test_getSystem(HierarchicalValueSet constant, String expectedSystem) {
        assertThat(constant.getSystem()).isEqualTo(expectedSystem);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "PARENT    , The Parent",
                "CHILD1    , Child 1",
                "CHILD2    , Child 2",
                "GRANDCHILD, Grandchild of Child 2"
            })
    void test_getDisplay(HierarchicalValueSet constant, String expectedDisplay) {
        assertThat(constant.getDisplay()).isEqualTo(expectedDisplay);
    }
}
