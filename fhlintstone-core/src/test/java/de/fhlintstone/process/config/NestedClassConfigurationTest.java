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
package de.fhlintstone.process.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.Patient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class NestedClassConfigurationTest {

    @BeforeEach
    void setUp() throws Exception {}

    @AfterEach
    void tearDown() throws Exception {}

    @Test
    void test_getSuperTypeName_withSimpleClassName() {
        // GIVEN a config instance with a simple superclass name
        final var config = NestedClassConfiguration.builder()
                .withSuperClass("org.hl7.fhir.r4.model.Patient")
                .build();

        // WHEN the superclass type name is determined
        final var typeName = config.getSuperTypeName();

        // THEN the type name must be a ClassName
        assertThat(typeName).containsInstanceOf(ClassName.class);

        // THEN the type name must resolve to the correct class name
        assertThat(typeName).contains(ClassName.get(Patient.class));
    }

    @Test
    void test_getSuperTypeName_withParameterizedClassName() {
        // GIVEN a config instance with a parameterized superclass name
        final var config = NestedClassConfiguration.builder()
                .withSuperClass(
                        "org.hl7.fhir.r4.model.Enumeration<org.hl7.fhir.r4.model.Enumerations.AdministrativeGender>")
                .build();

        // WHEN the superclass type name is determined
        final var typeName = config.getSuperTypeName();

        // THEN the type name must be a ParameterizedTypeName
        assertThat(typeName).containsInstanceOf(ParameterizedTypeName.class);

        // THEN the type name must resolve to the correct class name
        assertThat(typeName)
                .contains(ParameterizedTypeName.get(Enumeration.class, Enumerations.AdministrativeGender.class));
    }

    @Test
    void test_getSuperTypeName_withEmptyClassName() {
        // GIVEN a config instance with an empty superclass name
        final var config = NestedClassConfiguration.builder().withSuperClass("").build();

        // WHEN the superclass type name is determined
        final var typeName = config.getSuperTypeName();

        // THEN an exception must be thrown
        assertThat(typeName).isEmpty();
    }
}
