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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.config.api.IConfiguration;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.yaml.snakeyaml.error.YAMLException;

@Tag("UnitTest")
class ConfigurationRepositoryTest {

    @TempDir
    Path tempDir;

    private final ConfigurationRepository repository = new ConfigurationRepository();

    private Path writeFile(String content) throws IOException {
        final var file = this.tempDir.resolve("configuration.yaml");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void test_Load_WithMinimalConfiguration_Succeeds() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  packageSources:
                    - sourceFile: foo-bar.tgz
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThat(configuration.getFhirVersion()).isEqualTo(FhirVersionEnum.R4);
        assertThat(configuration.getOutputPath()).isEqualTo("src-gen");
    }

    @Test
    void test_Load_WithTransientVariables_ResolvesPlaceholders() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: ${base}/generated
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of("base", "/home/build"));
        assertThat(configuration.getOutputPath()).isEqualTo("/home/build/generated");
    }

    @Test
    void test_Load_WithPersistedAndTransientVariables_TransientWinsOnCollision() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                variables:
                  shared: fromFile
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of("shared", "fromOutside"));
        assertThat(configuration.getVariables()).containsEntry("shared", "fromOutside");
    }

    @Test
    void test_Load_WithEmptyFile_ThrowsValidationException() throws Exception {
        final var file = writeFile("");
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("empty");
    }

    @Test
    void test_Load_WithoutConfigurationSection_ThrowsValidationException() throws Exception {
        final var file =
                writeFile("""
                no_configuration:
                  bar: baz
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("configuration");
    }

    @Test
    void test_Load_WithNonMappingRoot_ThrowsValidationException() throws Exception {
        final var file = writeFile("This is not a YAML mapping at all.");
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()));
    }

    @Test
    void test_Load_WithMalformedYaml_PropagatesYamlException() throws Exception {
        final var file = writeFile("foo: [unterminated");
        assertThatExceptionOfType(YAMLException.class).isThrownBy(() -> this.repository.load(file.toFile(), Map.of()));
    }

    @Test
    void test_Load_WithMissingOutputPath_ThrowsValidationException() throws Exception {
        final var file =
                writeFile("""
                configuration:
                  fhirVersion: R4
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("outputPath");
    }

    @Test
    void test_Load_WithMissingFhirVersion_ThrowsValidationException() throws Exception {
        final var file =
                writeFile("""
                configuration:
                  outputPath: src-gen
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("fhirVersion");
    }

    @Test
    void test_Load_WithInvalidFhirVersionValue_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: sungular
                  outputPath: src-gen
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("sungular");
    }

    @Test
    void test_Load_WithUnsupportedFhirVersion_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: DSTU3
                  outputPath: src-gen
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("DSTU3");
    }

    @Test
    void test_Load_WithValueSetMissingCanonicalURIField_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  valueSets:
                    - enumName: TheEnum
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("canonicalURI");
    }

    @Test
    void test_Load_WithValueSetMissingEnumNameField_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  valueSets:
                    - canonicalURI: http://foo.bar/vs
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("enumName");
    }

    @Test
    void test_Load_WithValueSetInvalidUri_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  valueSets:
                    - canonicalURI: "not a valid uri with spaces and no scheme<>"
                      enumName: TheEnum
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()));
    }

    @Test
    void test_SaveThenLoad_RoundTripsEditedValueSetsList() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  valueSets:
                    # the first value set
                    - canonicalURI: http://foo.bar/vs
                      enumName: TheFirstEnum
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        final var added = configuration.addValueSet();
        added.setCanonicalURI(URI.create("http://boo.far/vs"));
        added.setEnumName("TheSecondEnum");
        this.repository.save(configuration, file.toFile());

        final var reloaded = this.repository.load(file.toFile(), Map.of());
        assertThat(reloaded.getValueSets())
                .extracting(rule -> rule.getEnumName())
                .containsExactly("TheFirstEnum", "TheSecondEnum");
        assertThat(reloaded.getValueSets().get(0).getComment()).contains("the first value set");
    }

    @Test
    void test_Load_WithStructureDefinitionMissingCanonicalURIField_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - className: TheClass
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("canonicalURI");
    }

    @Test
    void test_Load_WithStructureDefinitionMissingClassNameField_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("className");
    }

    @Test
    void test_Load_WithStructureDefinitionInvalidUri_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: "not a valid uri with spaces and no scheme<>"
                      className: TheClass
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()));
    }

    @Test
    void test_Load_WithStructureDefinitionInvalidInstantiation_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheClass
                      instantiation: sungular
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("instantiation");
    }

    @Test
    void test_Load_WithNestedClassMissingElementIdField_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheClass
                      nestedClasses:
                        - className: ExtendedName
                          superClass: org.hl7.fhir.r4.model.HumanName
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("elementId");
    }

    @Test
    void test_Load_WithNestedClassMissingSuperClassField_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheClass
                      nestedClasses:
                        - elementId: Patient.name
                          className: ExtendedName
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("superClass");
    }

    @Test
    void test_Load_WithNestedClassInvalidSuperClass_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheClass
                      nestedClasses:
                        - elementId: Patient.name
                          className: ExtendedName
                          superClass: "not a valid java type name!"
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("superClass");
    }

    @Test
    void test_Load_WithNestedClassInvalidInstantiation_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheClass
                      nestedClasses:
                        - elementId: Patient.name
                          className: ExtendedName
                          superClass: org.hl7.fhir.r4.model.HumanName
                          instantiation: sungular
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("instantiation");
    }

    @Test
    void test_SaveThenLoad_RoundTripsStructureDefinitionsWithQuotedNestedClassValues() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: PatientGeneral
                      nestedClasses:
                        - elementId: "Patient.link:duplicate"
                          className: ExtendedLink
                          superClass: "org.hl7.fhir.r4.model.Enumeration<org.hl7.fhir.r4.model.Enumerations.AdministrativeGender>"
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        final var structureDefinition = configuration.getStructureDefinitions().get(0);
        assertThat(structureDefinition.getNestedClasses().get(0).getElementId()).isEqualTo("Patient.link:duplicate");
        this.repository.save(configuration, file.toFile());

        final var reloaded = this.repository.load(file.toFile(), Map.of());
        final var reloadedNestedClass =
                reloaded.getStructureDefinitions().get(0).getNestedClasses().get(0);
        assertThat(reloadedNestedClass.getElementId()).isEqualTo("Patient.link:duplicate");
        assertThat(reloadedNestedClass.getSuperClass())
                .isEqualTo(
                        "org.hl7.fhir.r4.model.Enumeration<org.hl7.fhir.r4.model.Enumerations.AdministrativeGender>");
    }

    @Test
    void test_Load_WithYamlAnchor_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  defaultNamespace: &ns foo.bar
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("anchor");
    }

    @Test
    void test_Load_WithMergeKey_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - &base
                      className: Base
                    - <<: *base
                      structureDefinition: http://foo.bar/sd
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()));
    }

    @Test
    void test_SaveThenLoad_PreservesCommentsAndAppliesEdit() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  # where generated code goes
                  outputPath: src-gen
                  packageSources:
                    - sourceFile: foo-bar.tgz
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        configuration.setOutputPath("other-output");
        this.repository.save(configuration, file.toFile());

        final var reloaded = this.repository.load(file.toFile(), Map.of());
        assertThat(reloaded.getOutputPath()).isEqualTo("other-output");
        assertThat(reloaded.getFieldComment("outputPath")).contains("where generated code goes");
        assertThat(Files.readString(file, StandardCharsets.UTF_8)).contains("sourceFile: foo-bar.tgz");
    }

    @Test
    void test_SaveThenLoad_RoundTripsEditedPackageSourcesList() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  packageSources:
                    # the base FHIR package
                    - sourceFile: hl7.fhir.r4.core.tgz
                    - sourceFile: to-be-removed.tgz
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        configuration.removePackageSource(configuration.getPackageSources().get(1));
        configuration.addPackageSource().setSourceFile(new File("my-profile.tgz"));
        this.repository.save(configuration, file.toFile());

        final var reloaded = this.repository.load(file.toFile(), Map.of());
        assertThat(reloaded.getPackageSources())
                .extracting(source -> source.getSourceFile().orElseThrow().getPath())
                .containsExactly("hl7.fhir.r4.core.tgz", "my-profile.tgz");
        assertThat(reloaded.getPackageSources().get(0).getComment()).contains("the base FHIR package");
    }

    @Test
    void test_Save_WithConfigurationNotFromThisRepository_ThrowsIllegalArgumentException() {
        final var foreignConfiguration = Mockito.mock(IConfiguration.class);
        assertThatIllegalArgumentException()
                .isThrownBy(() -> this.repository.save(
                        foreignConfiguration, this.tempDir.resolve("out.yaml").toFile()));
    }
}
