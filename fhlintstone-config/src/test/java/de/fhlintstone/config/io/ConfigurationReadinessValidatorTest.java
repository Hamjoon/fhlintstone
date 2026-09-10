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
package de.fhlintstone.config.io;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@Tag("UnitTest")
class ConfigurationReadinessValidatorTest {

    @TempDir
    Path tempDir;

    private final ConfigurationRepository repository = new ConfigurationRepository();

    private Path writeFile(String content) throws IOException {
        final var file = this.tempDir.resolve("configuration.yaml");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void test_Validate_WithAllPlaceholdersResolved_DoesNotThrow() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: ${base}/generated
                  defaultNamespace: foo.bar
                  packageSources:
                    - sourceFile: ${base}/hl7.fhir.r4.core.tgz
                  valueSets:
                    - canonicalURI: http://foo.bar/vs
                      enumName: TheEnum
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheClass
                      nestedClasses:
                        - elementId: Patient.name
                          className: ExtendedName
                          superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of("base", "/home/build"));
        assertThatCode(() -> ConfigurationReadinessValidator.validate(configuration))
                .doesNotThrowAnyException();
    }

    @Test
    void test_Validate_WithUnresolvedOutputPath_Throws() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: ${base}/generated
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> ConfigurationReadinessValidator.validate(configuration))
                .withMessageContaining("outputPath")
                .withMessageContaining("base");
    }

    @Test
    void test_Validate_WithUnresolvedPackageSource_Throws() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  packageSources:
                    - sourceFile: ${base}/hl7.fhir.r4.core.tgz
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> ConfigurationReadinessValidator.validate(configuration))
                .withMessageContaining("sourceFile")
                .withMessageContaining("packageSources[0]");
    }

    @Test
    void test_Validate_WithUnresolvedValueSetEnumName_Throws() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  valueSets:
                    - canonicalURI: http://foo.bar/vs
                      enumName: ${name}
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> ConfigurationReadinessValidator.validate(configuration))
                .withMessageContaining("enumName")
                .withMessageContaining("valueSets[0]");
    }

    @Test
    void test_Validate_WithUnresolvedStructureDefinitionClassName_Throws() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: ${name}
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> ConfigurationReadinessValidator.validate(configuration))
                .withMessageContaining("className")
                .withMessageContaining("structureDefinitions[0]");
    }

    @Test
    void test_Validate_WithUnresolvedNestedClassElementId_Throws() throws Exception {
        // superClass is not used here: its format is already eagerly validated at load() time
        // (YamlNestedClassRule.getSuperTypeName()), so an unresolved placeholder there fails during
        // load() itself, before ever reaching this pre-flight check.
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheClass
                      nestedClasses:
                        - elementId: ${prefix}.name
                          className: ExtendedName
                          superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> ConfigurationReadinessValidator.validate(configuration))
                .withMessageContaining("elementId")
                .withMessageContaining("nestedClasses[0]");
    }

    @Test
    void test_Validate_WithUnsetOptionalDefaultNamespace_DoesNotThrow() throws Exception {
        // no valueSets/structureDefinitions configured, so the missing defaultNamespace never needs
        // to be resolved by anything
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  packageSources:
                    - sourceFile: hl7.fhir.r4.core.tgz
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThatCode(() -> ConfigurationReadinessValidator.validate(configuration))
                .doesNotThrowAnyException();
    }

    @Test
    void test_Validate_WithEmptyPackageSources_Throws() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> ConfigurationReadinessValidator.validate(configuration))
                .withMessageContaining("packageSources");
    }

    @Test
    void test_Validate_WithValueSetMissingNamespace_Throws() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  packageSources:
                    - sourceFile: hl7.fhir.r4.core.tgz
                  valueSets:
                    - canonicalURI: http://foo.bar/vs
                      enumName: TheEnum
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> ConfigurationReadinessValidator.validate(configuration))
                .withMessageContaining("valueSets[0]")
                .withMessageContaining("targetNamespace")
                .withMessageContaining("defaultNamespace");
    }

    @Test
    void test_Validate_WithValueSetOwnTargetNamespace_DoesNotThrow() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  packageSources:
                    - sourceFile: hl7.fhir.r4.core.tgz
                  valueSets:
                    - canonicalURI: http://foo.bar/vs
                      targetNamespace: foo.bar
                      enumName: TheEnum
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThatCode(() -> ConfigurationReadinessValidator.validate(configuration))
                .doesNotThrowAnyException();
    }

    @Test
    void test_Validate_WithValueSetInvalidEnumName_Throws() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  defaultNamespace: foo.bar
                  packageSources:
                    - sourceFile: hl7.fhir.r4.core.tgz
                  valueSets:
                    - canonicalURI: http://foo.bar/vs
                      enumName: "not a valid name"
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> ConfigurationReadinessValidator.validate(configuration))
                .withMessageContaining("valueSets[0]")
                .withMessageContaining("enumName");
    }

    @Test
    void test_Validate_WithStructureDefinitionMissingNamespace_Throws() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  packageSources:
                    - sourceFile: hl7.fhir.r4.core.tgz
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheClass
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> ConfigurationReadinessValidator.validate(configuration))
                .withMessageContaining("structureDefinitions[0]")
                .withMessageContaining("targetNamespace")
                .withMessageContaining("defaultNamespace");
    }

    @Test
    void test_Validate_WithStructureDefinitionInvalidClassName_Throws() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  defaultNamespace: foo.bar
                  packageSources:
                    - sourceFile: hl7.fhir.r4.core.tgz
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: "not a valid name"
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> ConfigurationReadinessValidator.validate(configuration))
                .withMessageContaining("structureDefinitions[0]")
                .withMessageContaining("className");
    }

    @Test
    void test_Validate_WithNestedClassInvalidClassName_Throws() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  defaultNamespace: foo.bar
                  packageSources:
                    - sourceFile: hl7.fhir.r4.core.tgz
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheClass
                      nestedClasses:
                        - elementId: Patient.name
                          className: "not a valid name"
                          superClass: org.hl7.fhir.r4.model.HumanName
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> ConfigurationReadinessValidator.validate(configuration))
                .withMessageContaining("nestedClasses[0]")
                .withMessageContaining("className");
    }
}
