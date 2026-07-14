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
package de.fhlintstone.generator.valueset;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class EnumConstantTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(EnumConstant.class).verify();
    }

    @Test
    void test_EqualsOnSystemAndCode() {
        final EnumConstant constant1 = new EnumConstant(
                "constant1", "code1", "http://the.code.sytem", Optional.of("my display 1"), Optional.empty());
        final EnumConstant constant2 = new EnumConstant(
                "constant2", "code1", "http://the.code.sytem", Optional.of("my display 2"), Optional.empty());

        assertThat(constant1.equalsOnSystemAndCode(constant2)).isTrue();
    }

    @Test
    void test_DoesNotEqualOnSystemAndCode() {
        final EnumConstant constant1 = new EnumConstant(
                "constant1", "code1", "http://the.code.sytem", Optional.of("my display 1"), Optional.empty());
        final EnumConstant constant2 = new EnumConstant(
                "constant2", "code2", "http://the.code.sytem", Optional.of("my display 2"), Optional.empty());

        assertThat(constant1.equalsOnSystemAndCode(constant2)).isFalse();
    }
}
