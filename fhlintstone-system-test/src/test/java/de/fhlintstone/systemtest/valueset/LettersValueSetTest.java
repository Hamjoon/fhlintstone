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
class LettersValueSetTest {

    @Test
    void test_EnumConstants() {
        final var constants = LettersValueSet.class.getEnumConstants();
        assertThat(constants)
                .containsExactlyInAnyOrder(
                        LettersValueSet.A,
                        LettersValueSet.B,
                        LettersValueSet.C,
                        LettersValueSet.D,
                        LettersValueSet.E,
                        LettersValueSet.F,
                        LettersValueSet.G,
                        LettersValueSet.H,
                        LettersValueSet.I,
                        LettersValueSet.J,
                        LettersValueSet.K,
                        LettersValueSet.L,
                        LettersValueSet.M,
                        LettersValueSet.N,
                        LettersValueSet.O,
                        LettersValueSet.P,
                        LettersValueSet.Q,
                        LettersValueSet.R,
                        LettersValueSet.S,
                        LettersValueSet.T,
                        LettersValueSet.U,
                        LettersValueSet.V,
                        LettersValueSet.W,
                        LettersValueSet.X,
                        LettersValueSet.Y,
                        LettersValueSet.Z);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "A, A",
                "B, B",
                "C, C",
                "D, D",
                "E, E",
                "F, F",
                "G, G",
                "H, H",
                "I, I",
                "J, J",
                "K, K",
                "L, L",
                "M, M",
                "N, N",
                "O, O",
                "P, P",
                "Q, Q",
                "R, R",
                "S, S",
                "T, T",
                "U, U",
                "V, V",
                "W, W",
                "X, X",
                "Y, Y",
                "Z, Z",
                ", (null)"
            },
            nullValues = "(null)")
    void test_fromCode_withValidValue(String code, LettersValueSet expectedConstant) {
        assertThat(LettersValueSet.fromCode(code)).isEqualTo(expectedConstant);
    }

    @Test
    void test_fromCode_withInvalidValue() {
        assertThatExceptionOfType(FHIRException.class).isThrownBy(() -> LettersValueSet.fromCode("iNvAlId"));
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "A, A", "B, B", "C, C", "D, D", "E, E", "F, F", "G, G", "H, H", "I, I", "J, J", "K, K", "L, L", "M, M",
                "N, N", "O, O", "P, P", "Q, Q", "R, R", "S, S", "T, T", "U, U", "V, V", "W, W", "X, X", "Y, Y", "Z, Z",
            })
    void test_ToCode(LettersValueSet constant, String expectedCode) {
        assertThat(constant.toCode()).isEqualTo(expectedCode);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "http://fhlintstone.de/test/pkg0024/cs/letters, A, A",
                "http://fhlintstone.de/test/pkg0024/cs/letters, B, B",
                "http://fhlintstone.de/test/pkg0024/cs/letters, C, C",
                "http://fhlintstone.de/test/pkg0024/cs/letters, D, D",
                "http://fhlintstone.de/test/pkg0024/cs/letters, E, E",
                "http://fhlintstone.de/test/pkg0024/cs/letters, F, F",
                "http://fhlintstone.de/test/pkg0024/cs/letters, G, G",
                "http://fhlintstone.de/test/pkg0024/cs/letters, H, H",
                "http://fhlintstone.de/test/pkg0024/cs/letters, I, I",
                "http://fhlintstone.de/test/pkg0024/cs/letters, J, J",
                "http://fhlintstone.de/test/pkg0024/cs/letters, K, K",
                "http://fhlintstone.de/test/pkg0024/cs/letters, L, L",
                "http://fhlintstone.de/test/pkg0024/cs/letters, M, M",
                "http://fhlintstone.de/test/pkg0024/cs/letters, N, N",
                "http://fhlintstone.de/test/pkg0024/cs/letters, O, O",
                "http://fhlintstone.de/test/pkg0024/cs/letters, P, P",
                "http://fhlintstone.de/test/pkg0024/cs/letters, Q, Q",
                "http://fhlintstone.de/test/pkg0024/cs/letters, R, R",
                "http://fhlintstone.de/test/pkg0024/cs/letters, S, S",
                "http://fhlintstone.de/test/pkg0024/cs/letters, T, T",
                "http://fhlintstone.de/test/pkg0024/cs/letters, U, U",
                "http://fhlintstone.de/test/pkg0024/cs/letters, V, V",
                "http://fhlintstone.de/test/pkg0024/cs/letters, W, W",
                "http://fhlintstone.de/test/pkg0024/cs/letters, X, X",
                "http://fhlintstone.de/test/pkg0024/cs/letters, Y, Y",
                "http://fhlintstone.de/test/pkg0024/cs/letters, Z, Z"
            })
    void test_fromCoding_withValidValue(String system, String code, LettersValueSet expectedConstant) {
        final var coding = new Coding(system, code, "any display value");
        assertThat(LettersValueSet.fromCoding(coding)).isEqualTo(expectedConstant);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "http://fhlintstone.de/test/pkg0024/cs/letters, Foo",
                "http://foo.bar/org, B",
                "http://foo.bar/org, Baz",
                "(null), D",
                "http://fhlintstone.de/test/pkg0024/cs/letters, (null)"
            },
            nullValues = "(null)")
    void test_fromCoding_withInvalidValue(String system, String code) {
        final var coding = new Coding(system, code, "any display value");
        assertThatExceptionOfType(FHIRException.class).isThrownBy(() -> LettersValueSet.fromCoding(coding));
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "A, http://fhlintstone.de/test/pkg0024/cs/letters, A, Alfa",
                "B, http://fhlintstone.de/test/pkg0024/cs/letters, B, Bravo",
                "C, http://fhlintstone.de/test/pkg0024/cs/letters, C, Charlie",
                "D, http://fhlintstone.de/test/pkg0024/cs/letters, D, Delta",
                "E, http://fhlintstone.de/test/pkg0024/cs/letters, E, Echo",
                "F, http://fhlintstone.de/test/pkg0024/cs/letters, F, Foxtrot",
                "G, http://fhlintstone.de/test/pkg0024/cs/letters, G, Golf",
                "H, http://fhlintstone.de/test/pkg0024/cs/letters, H, Hotel",
                "I, http://fhlintstone.de/test/pkg0024/cs/letters, I, India",
                "J, http://fhlintstone.de/test/pkg0024/cs/letters, J, Juliett",
                "K, http://fhlintstone.de/test/pkg0024/cs/letters, K, Kilo",
                "L, http://fhlintstone.de/test/pkg0024/cs/letters, L, Lima",
                "M, http://fhlintstone.de/test/pkg0024/cs/letters, M, Mike",
                "N, http://fhlintstone.de/test/pkg0024/cs/letters, N, November",
                "O, http://fhlintstone.de/test/pkg0024/cs/letters, O, Oscar",
                "P, http://fhlintstone.de/test/pkg0024/cs/letters, P, Papa",
                "Q, http://fhlintstone.de/test/pkg0024/cs/letters, Q, Quebec",
                "R, http://fhlintstone.de/test/pkg0024/cs/letters, R, Romeo",
                "S, http://fhlintstone.de/test/pkg0024/cs/letters, S, Sierra",
                "T, http://fhlintstone.de/test/pkg0024/cs/letters, T, Tango",
                "U, http://fhlintstone.de/test/pkg0024/cs/letters, U, Uniform",
                "V, http://fhlintstone.de/test/pkg0024/cs/letters, V, Victor",
                "W, http://fhlintstone.de/test/pkg0024/cs/letters, W, Whiskey",
                "X, http://fhlintstone.de/test/pkg0024/cs/letters, X, Xray",
                "Y, http://fhlintstone.de/test/pkg0024/cs/letters, Y, Yankee",
                "Z, http://fhlintstone.de/test/pkg0024/cs/letters, Z, Zulu",
            })
    void test_toCoding(LettersValueSet constant, String expectedSystem, String expectedCode, String expectedDisplay) {
        final var coding = constant.toCoding();
        assertThat(coding.getSystem()).isEqualTo(expectedSystem);
        assertThat(coding.getCode()).isEqualTo(expectedCode);
        assertThat(coding.getDisplay()).isEqualTo(expectedDisplay);
        // This reflects the *implicit* SUSHI package-default version.
        assertThat(coding.getVersion()).isEqualTo("0.1.0");
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "A, http://fhlintstone.de/test/pkg0024/cs/letters",
                "B, http://fhlintstone.de/test/pkg0024/cs/letters",
                "C, http://fhlintstone.de/test/pkg0024/cs/letters",
                "D, http://fhlintstone.de/test/pkg0024/cs/letters",
                "E, http://fhlintstone.de/test/pkg0024/cs/letters",
                "F, http://fhlintstone.de/test/pkg0024/cs/letters",
                "G, http://fhlintstone.de/test/pkg0024/cs/letters",
                "H, http://fhlintstone.de/test/pkg0024/cs/letters",
                "I, http://fhlintstone.de/test/pkg0024/cs/letters",
                "J, http://fhlintstone.de/test/pkg0024/cs/letters",
                "K, http://fhlintstone.de/test/pkg0024/cs/letters",
                "L, http://fhlintstone.de/test/pkg0024/cs/letters",
                "M, http://fhlintstone.de/test/pkg0024/cs/letters",
                "N, http://fhlintstone.de/test/pkg0024/cs/letters",
                "O, http://fhlintstone.de/test/pkg0024/cs/letters",
                "P, http://fhlintstone.de/test/pkg0024/cs/letters",
                "Q, http://fhlintstone.de/test/pkg0024/cs/letters",
                "R, http://fhlintstone.de/test/pkg0024/cs/letters",
                "S, http://fhlintstone.de/test/pkg0024/cs/letters",
                "T, http://fhlintstone.de/test/pkg0024/cs/letters",
                "U, http://fhlintstone.de/test/pkg0024/cs/letters",
                "V, http://fhlintstone.de/test/pkg0024/cs/letters",
                "W, http://fhlintstone.de/test/pkg0024/cs/letters",
                "X, http://fhlintstone.de/test/pkg0024/cs/letters",
                "Y, http://fhlintstone.de/test/pkg0024/cs/letters",
                "Z, http://fhlintstone.de/test/pkg0024/cs/letters",
            })
    void test_getSystem(LettersValueSet constant, String expectedSystem) {
        assertThat(constant.getSystem()).isEqualTo(expectedSystem);
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                "A, Alfa",
                "B, Bravo",
                "C, Charlie",
                "D, Delta",
                "E, Echo",
                "F, Foxtrot",
                "G, Golf",
                "H, Hotel",
                "I, India",
                "J, Juliett",
                "K, Kilo",
                "L, Lima",
                "M, Mike",
                "N, November",
                "O, Oscar",
                "P, Papa",
                "Q, Quebec",
                "R, Romeo",
                "S, Sierra",
                "T, Tango",
                "U, Uniform",
                "V, Victor",
                "W, Whiskey",
                "X, Xray",
                "Y, Yankee",
                "Z, Zulu",
            })
    void test_getDisplay(LettersValueSet constant, String expectedDisplay) {
        assertThat(constant.getDisplay()).isEqualTo(expectedDisplay);
    }
}
