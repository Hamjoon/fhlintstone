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
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import de.fhlintstone.config.api.IStructureDefinitionRule;
import de.fhlintstone.config.api.StructureClassInstantiation;
import java.net.URI;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class StructureDefinitionClassConfigurationTest {

    private static StructureDefinitionClassConfiguration.StructureDefinitionClassConfigurationBuilder aConfig() {
        return StructureDefinitionClassConfiguration.builder()
                .withStructureDefinition(URI.create("http://example.org/StructureDefinition/Example"))
                .withClassName("ExampleClass")
                .withInstantiation(StructureClassInstantiation.DEFAULT);
    }

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(StructureDefinitionClassConfiguration.class).verify();
    }

    @Test
    void test_ImplementsIStructureDefinitionRule() {
        assertThat(aConfig().build()).isInstanceOf(IStructureDefinitionRule.class);
    }

    @Test
    void test_GetCanonicalURI_ReturnsStructureDefinitionField() {
        final var uri = URI.create("http://example.org/StructureDefinition/Example");
        final var config = StructureDefinitionClassConfiguration.builder()
                .withStructureDefinition(uri)
                .withClassName("ExampleClass")
                .withInstantiation(StructureClassInstantiation.DEFAULT)
                .build();
        assertThat(config.getCanonicalURI()).isEqualTo(uri);
    }

    @Test
    @SuppressWarnings("deprecation")
    void test_GetStructureDefinition_DelegatesToGetCanonicalURI() {
        final var config = aConfig().build();
        assertThat(config.getStructureDefinition()).isEqualTo(config.getCanonicalURI());
    }

    @Test
    void test_GetNestedClasses_ReturnsInterfaceTypedCopy() {
        final var nestedClass = NestedClassConfiguration.builder()
                .withElementId("Example.field")
                .withClassName("ExampleField")
                .withSuperClass("org.hl7.fhir.r4.model.StringType")
                .withInstantiation(StructureClassInstantiation.DEFAULT)
                .build();
        final var config = aConfig().withNestedClass(nestedClass).build();
        assertThat(config.getNestedClasses()).containsExactly(nestedClass);
    }

    @Test
    void test_GetComment_IsEmpty() {
        assertThat(aConfig().build().getComment()).isEmpty();
    }

    @Test
    void test_GetFieldComment_WithValidField_IsEmpty() {
        final var config = aConfig().build();
        assertThat(config.getFieldComment("canonicalURI")).isEmpty();
        assertThat(config.getFieldComment("targetNamespace")).isEmpty();
        assertThat(config.getFieldComment("className")).isEmpty();
        assertThat(config.getFieldComment("instantiation")).isEmpty();
        assertThat(config.getFieldComment("useVersion")).isEmpty();
        assertThat(config.getFieldComment("nestedClasses")).isEmpty();
    }

    @Test
    void test_GetFieldComment_WithUnknownField_Throws() {
        final var config = aConfig().build();
        assertThatIllegalArgumentException().isThrownBy(() -> config.getFieldComment("bogus"));
    }
}
