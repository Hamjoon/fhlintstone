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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableMap;
import de.fhlintstone.config.api.IConfiguration;
import de.fhlintstone.config.api.StructureClassInstantiation;
import java.net.URI;
import java.util.Optional;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("UnitTest")
class ProcessConfigurationTest {

    private static ProcessConfiguration.ProcessConfigurationBuilder aConfig() {
        return ProcessConfiguration.builder()
                .withFhirVersion(FhirVersionEnum.R4)
                .withOutputPath("/tmp/output");
    }

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(ProcessConfiguration.class).verify();
    }

    @Test
    void test_ImplementsIConfiguration() {
        assertThat(aConfig().build()).isInstanceOf(IConfiguration.class);
    }

    @Test
    void test_GetPackageSources_ReturnsInterfaceTypedCopy() {
        final var packageSource = PackageSourceConfiguration.builder()
                .withSourceFile(Optional.empty())
                .build();
        final var config = aConfig().withPackageSource(packageSource).build();
        assertThat(config.getPackageSources()).containsExactly(packageSource);
    }

    @Test
    void test_GetValueSets_ReturnsInterfaceTypedCopy() {
        final var valueSetEnum = ValueSetEnumConfiguration.builder()
                .withValueSet(URI.create("http://example.org/valueset"))
                .withEnumName("ExampleValueSet")
                .build();
        final var config = aConfig().withValueSetEnum(valueSetEnum).build();
        assertThat(config.getValueSets()).containsExactly(valueSetEnum);
    }

    @Test
    void test_GetStructureDefinitions_ReturnsInterfaceTypedCopy() {
        final var structureDefinitionClass = StructureDefinitionClassConfiguration.builder()
                .withStructureDefinition(URI.create("http://example.org/StructureDefinition/Example"))
                .withClassName("ExampleClass")
                .withInstantiation(StructureClassInstantiation.DEFAULT)
                .build();
        final var config =
                aConfig().withStructureDefinitionClass(structureDefinitionClass).build();
        assertThat(config.getStructureDefinitions()).containsExactly(structureDefinitionClass);
    }

    @Test
    void test_GetVariables_IsEmpty() {
        assertThat(aConfig().build().getVariables()).isEqualTo(ImmutableMap.of());
    }

    @Test
    void test_GetComment_IsEmpty() {
        assertThat(aConfig().build().getComment()).isEmpty();
    }

    @Test
    void test_GetFieldComment_WithValidField_IsEmpty() {
        final var config = aConfig().build();
        assertThat(config.getFieldComment("fhirVersion")).isEmpty();
        assertThat(config.getFieldComment("outputPath")).isEmpty();
        assertThat(config.getFieldComment("defaultNamespace")).isEmpty();
        assertThat(config.getFieldComment("packageSources")).isEmpty();
        assertThat(config.getFieldComment("valueSets")).isEmpty();
        assertThat(config.getFieldComment("structureDefinitions")).isEmpty();
        assertThat(config.getFieldComment("variables")).isEmpty();
    }

    @Test
    void test_GetFieldComment_WithUnknownField_Throws() {
        final var config = aConfig().build();
        assertThatIllegalArgumentException().isThrownBy(() -> config.getFieldComment("bogus"));
    }

    @Test
    void test_GetStructureDefinition_WithExistingEntry() {
        final var uri = mock(URI.class);
        final var structureDefinitionClass = mock(StructureDefinitionClassConfiguration.class);
        when(structureDefinitionClass.getCanonicalURI()).thenReturn(uri);
        final var config = ProcessConfiguration.builder()
                .withStructureDefinitionClass(structureDefinitionClass)
                .build();
        assertThat(config.getStructureDefinition(uri)).contains(structureDefinitionClass);
    }

    @Test
    void test_GetStructureDefinition_WithNoEntry() {
        final var uri = mock(URI.class);
        final var config = ProcessConfiguration.builder().build();
        assertThat(config.getStructureDefinition(uri)).isEmpty();
    }
}
