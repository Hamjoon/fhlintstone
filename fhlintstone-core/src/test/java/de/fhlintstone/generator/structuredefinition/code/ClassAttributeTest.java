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
package de.fhlintstone.generator.structuredefinition.code;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IMappedType;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("UnitTest")
class ClassAttributeTest {

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ClassAttribute.class)
                .withPrefabValues(TypeName.class, TypeName.BOOLEAN, TypeName.BYTE)
                .withPrefabValues(ClassName.class, ClassName.get("foo", "Bar"), ClassName.get("boo", "Far"))
                .verify();
    }

    @ParameterizedTest
    @CsvSource({"0, false", "1, false", "2, true", "-1, true" // see Child.MAX_UNLIMITED
    })
    void test_IsRepeating(int maxValue, boolean expected) {
        final var attribute = ClassAttribute.builder().withMax(maxValue).build();
        assertThat(attribute.isRepeating()).isEqualTo(expected);
    }

    @Test
    void test_IsMultiType_ForSingleType() {
        final var attribute = ClassAttribute.builder()
                .withMappedType(mock(IMappedType.class, "type 1"))
                .build();
        assertThat(attribute.isMultiType()).isFalse();
    }

    @Test
    void test_IsMultiType_ForMultipleType() {
        final var attribute = ClassAttribute.builder()
                .withMappedType(mock(IMappedType.class, "type 1"))
                .withMappedType(mock(IMappedType.class, "type 2"))
                .build();
        assertThat(attribute.isMultiType()).isTrue();
    }
}
