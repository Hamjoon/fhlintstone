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
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import de.fhlintstone.config.api.IConfiguration;
import de.fhlintstone.config.api.ILoggingConfig;
import de.fhlintstone.config.api.INestedClassRule;
import de.fhlintstone.config.api.ISourceFHIRPackage;
import de.fhlintstone.config.api.IStructureDefinitionRule;
import de.fhlintstone.config.api.IValueSetRule;
import de.fhlintstone.config.api.StructureClassInstantiation;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.slf4j.event.Level;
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
    void test_Load_WithNonMappingConfigurationSection_ThrowsValidationException() throws Exception {
        final var file = writeFile("""
                configuration: "not a mapping"
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("mapping");
    }

    @Test
    void test_Load_WithNullTransientVariables_TreatsAsEmptyMap() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                """);
        final var configuration = this.repository.load(file.toFile(), null);
        assertThat(configuration.getVariables()).isEmpty();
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
    void test_Load_WithNestedClassMissingClassNameField_ThrowsValidationException() throws Exception {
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
                          superClass: org.hl7.fhir.r4.model.HumanName
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("className");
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
    void test_Load_WithMergeKeyAndNoAnchor_ThrowsValidationException() throws Exception {
        // Unlike the test above, this document has no YAML anchor anywhere, so the anchor check
        // cannot short-circuit the traversal first - this is the only way to reach the merge-key
        // check's own throw branch rather than the anchor check's.
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - <<: {className: Base}
                      structureDefinition: http://foo.bar/sd
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("merge key");
    }

    @Test
    void test_Load_WithNonScalarKeyedEntry_IgnoresItAndLoadsSuccessfully() throws Exception {
        // YAML's explicit "? ... : ..." syntax allows a non-scalar (here: sequence) key; the internal
        // field lookup must skip such an entry rather than fail while looking for the scalar-keyed
        // fields it actually cares about. It is placed first so the field lookup's predicate is
        // actually evaluated against it, rather than short-circuiting via findFirst() on an earlier,
        // real match.
        final var file = writeFile(
                """
                configuration:
                  ? [a, b]
                  : ignored
                  fhirVersion: R4
                  outputPath: src-gen
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThat(configuration.getFhirVersion()).isEqualTo(FhirVersionEnum.R4);
        assertThat(configuration.getOutputPath()).isEqualTo("src-gen");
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

    @Test
    void test_Load_WithoutLoggingSection_DefaultsAreUsed() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThat(configuration.getLoggingConfig().getDefaultLevel()).isEqualTo(Level.INFO);
        assertThat(configuration.getLoggingConfig().getClassLevels()).isEmpty();
    }

    @Test
    void test_Load_WithLoggingSection_ParsesDefaultLevelAndClassLevels() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                logging:
                  defaultLevel: debug
                  classLevels:
                    de.fhlintstone.core.Processor: trace
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        assertThat(configuration.getLoggingConfig().getDefaultLevel()).isEqualTo(Level.DEBUG);
        assertThat(configuration.getLoggingConfig().getClassLevels())
                .containsEntry("de.fhlintstone.core.Processor", Level.TRACE);
    }

    @Test
    void test_Load_WithInvalidDefaultLevel_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                logging:
                  defaultLevel: sungular
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("defaultLevel");
    }

    @Test
    void test_Load_WithInvalidClassLevel_ThrowsValidationException() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                logging:
                  classLevels:
                    de.fhlintstone.core.Processor: sungular
                """);
        assertThatExceptionOfType(ConfigurationValidationException.class)
                .isThrownBy(() -> this.repository.load(file.toFile(), Map.of()))
                .withMessageContaining("class log level");
    }

    @Test
    void test_SaveThenLoad_RoundTripsLoggingSection() throws Exception {
        final var file = writeFile(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                """);
        final var configuration = this.repository.load(file.toFile(), Map.of());
        configuration.getLoggingConfig().setDefaultLevel(Level.WARN);
        configuration.getLoggingConfig().setClassLevel("de.fhlintstone.core.Processor", Level.TRACE);
        this.repository.save(configuration, file.toFile());

        final var reloaded = this.repository.load(file.toFile(), Map.of());
        assertThat(reloaded.getLoggingConfig().getDefaultLevel()).isEqualTo(Level.WARN);
        assertThat(reloaded.getLoggingConfig().getClassLevels())
                .containsEntry("de.fhlintstone.core.Processor", Level.TRACE);
    }

    @Test
    void test_ToMutable_CopiesAllSectionsFromAForeignConfiguration() {
        final var source = Mockito.mock(IConfiguration.class);
        Mockito.doReturn(FhirVersionEnum.R4).when(source).getFhirVersion();
        Mockito.doReturn("src-gen").when(source).getOutputPath();
        Mockito.doReturn(Optional.of("foo.bar")).when(source).getDefaultNamespace();

        final var packageSource = Mockito.mock(ISourceFHIRPackage.class);
        Mockito.doReturn(Optional.of(new File("hl7.fhir.r4.core.tgz")))
                .when(packageSource)
                .getSourceFile();
        Mockito.doReturn(ImmutableList.of(packageSource)).when(source).getPackageSources();

        final var valueSet = Mockito.mock(IValueSetRule.class);
        Mockito.doReturn(URI.create("http://foo.bar/vs")).when(valueSet).getCanonicalURI();
        Mockito.doReturn(Optional.<String>empty()).when(valueSet).getTargetNamespace();
        Mockito.doReturn("TheEnum").when(valueSet).getEnumName();
        Mockito.doReturn(ImmutableList.of(valueSet)).when(source).getValueSets();

        final var nestedClass = Mockito.mock(INestedClassRule.class);
        Mockito.doReturn("Patient.name").when(nestedClass).getElementId();
        Mockito.doReturn("ExtendedName").when(nestedClass).getClassName();
        Mockito.doReturn("org.hl7.fhir.r4.model.HumanName").when(nestedClass).getSuperClass();
        Mockito.doReturn(StructureClassInstantiation.DEFAULT).when(nestedClass).getInstantiation();

        final var structureDefinition = Mockito.mock(IStructureDefinitionRule.class);
        Mockito.doReturn(URI.create("http://foo.bar/sd"))
                .when(structureDefinition)
                .getCanonicalURI();
        Mockito.doReturn(Optional.<String>empty()).when(structureDefinition).getTargetNamespace();
        Mockito.doReturn("TheClass").when(structureDefinition).getClassName();
        Mockito.doReturn(StructureClassInstantiation.ABSTRACT)
                .when(structureDefinition)
                .getInstantiation();
        Mockito.doReturn(true).when(structureDefinition).useVersion();
        Mockito.doReturn(ImmutableList.of(nestedClass))
                .when(structureDefinition)
                .getNestedClasses();
        Mockito.doReturn(ImmutableList.of(structureDefinition)).when(source).getStructureDefinitions();

        Mockito.doReturn(ImmutableMap.of("base", "/home/build")).when(source).getVariables();

        final var loggingConfig = Mockito.mock(ILoggingConfig.class);
        Mockito.doReturn(Level.DEBUG).when(loggingConfig).getDefaultLevel();
        Mockito.doReturn(ImmutableMap.of("de.fhlintstone.core.Processor", Level.TRACE))
                .when(loggingConfig)
                .getClassLevels();
        Mockito.doReturn(loggingConfig).when(source).getLoggingConfig();

        final var copy = this.repository.toMutable(source);

        assertThat(copy.getFhirVersion()).isEqualTo(FhirVersionEnum.R4);
        assertThat(copy.getOutputPath()).isEqualTo("src-gen");
        assertThat(copy.getDefaultNamespace()).contains("foo.bar");
        assertThat(copy.getPackageSources())
                .extracting(p -> p.getSourceFile().orElseThrow())
                .containsExactly(new File("hl7.fhir.r4.core.tgz"));
        assertThat(copy.getValueSets()).extracting(rule -> rule.getEnumName()).containsExactly("TheEnum");
        assertThat(copy.getStructureDefinitions())
                .extracting(rule -> rule.getClassName())
                .containsExactly("TheClass");
        assertThat(copy.getStructureDefinitions().get(0).getNestedClasses())
                .extracting(rule -> rule.getElementId())
                .containsExactly("Patient.name");
        assertThat(copy.getVariables()).containsEntry("base", "/home/build");
        assertThat(copy.getLoggingConfig().getDefaultLevel()).isEqualTo(Level.DEBUG);
        assertThat(copy.getLoggingConfig().getClassLevels())
                .containsEntry("de.fhlintstone.core.Processor", Level.TRACE);
        assertThat(copy.isReverseSubstitutionEnabled()).isTrue();
    }

    @Test
    void test_SaveThenLoad_FullExampleConfiguration_RoundTripsEveryField() throws Exception {
        final var file = writeFile(
                """
                # Full example - covers every field combination
                configuration:
                  fhirVersion: R4
                  outputPath: ${project.build.directory}/generated-sources/fhir
                  defaultNamespace: foo.bar

                  packageSources:
                    - sourceFile: ${project.build.directory}/maven-shared-archive-resources/hl7.fhir.r4.core-4.0.1.tgz
                    # second package source
                    - sourceFile: ${project.build.directory}/maven-shared-archive-resources/demo-data.tgz

                  valueSets:
                    - canonicalURI: http://foo.bar/vs
                      enumName: TheFirstValueSet
                    - canonicalURI: http://boo.far/vs
                      targetNamespace: boo.far
                      enumName: TheSecondValueSet

                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheFirstClass
                      instantiation: abstract

                    - canonicalURI: http://boo.far/sd
                      targetNamespace: boo.far
                      className: TheSecondClass
                      instantiation: default

                    - canonicalURI: http://fhlintstone.de/test/pkg0020/test-patient
                      targetNamespace: bar.baz
                      className: TestPatientWithNestedClasses
                      instantiation: builder
                      useVersion: true
                      nestedClasses:
                        - elementId: Patient.name
                          superClass: org.hl7.fhir.r4.model.HumanName
                          className: ExtendedName
                          instantiation: builder
                        - elementId: Patient.contact
                          superClass: org.hl7.fhir.r4.model.BackboneElement
                          className: ExtendedContact

                logging:
                  defaultLevel: info
                  classLevels:
                    de.fhlintstone.fhir.dependencies.DependencyGraphBuilder: debug

                variables:
                  sharedNamespace: bar.baz
                """);
        final var transientVariables = Map.of("project.build.directory", "/home/build/target");
        final var configuration = this.repository.load(file.toFile(), transientVariables);

        assertThat(configuration.getFhirVersion()).isEqualTo(FhirVersionEnum.R4);
        assertThat(configuration.getOutputPath()).isEqualTo("/home/build/target/generated-sources/fhir");
        assertThat(configuration.getDefaultNamespace()).contains("foo.bar");

        assertThat(configuration.getPackageSources())
                .extracting(p -> p.getSourceFile().orElseThrow())
                .containsExactly(
                        new File("/home/build/target/maven-shared-archive-resources/hl7.fhir.r4.core-4.0.1.tgz"),
                        new File("/home/build/target/maven-shared-archive-resources/demo-data.tgz"));
        assertThat(configuration.getPackageSources().get(1).getComment()).contains("second package source");

        assertThat(configuration.getValueSets())
                .extracting(v -> v.getEnumName())
                .containsExactly("TheFirstValueSet", "TheSecondValueSet");
        assertThat(configuration.getValueSets().get(0).getEffectiveTargetNamespace(configuration))
                .contains("foo.bar");
        assertThat(configuration.getValueSets().get(1).getTargetNamespace()).contains("boo.far");

        final var structureDefinitions = configuration.getStructureDefinitions();
        assertThat(structureDefinitions)
                .extracting(s -> s.getClassName())
                .containsExactly("TheFirstClass", "TheSecondClass", "TestPatientWithNestedClasses");
        assertThat(structureDefinitions.get(0).getInstantiation()).isEqualTo(StructureClassInstantiation.ABSTRACT);
        assertThat(structureDefinitions.get(1).getInstantiation()).isEqualTo(StructureClassInstantiation.DEFAULT);
        assertThat(structureDefinitions.get(1).getTargetNamespace()).contains("boo.far");
        assertThat(structureDefinitions.get(2).getInstantiation()).isEqualTo(StructureClassInstantiation.BUILDER);
        assertThat(structureDefinitions.get(2).useVersion()).isTrue();

        final var nestedClasses = structureDefinitions.get(2).getNestedClasses();
        assertThat(nestedClasses).extracting(n -> n.getClassName()).containsExactly("ExtendedName", "ExtendedContact");
        assertThat(nestedClasses.get(0).getInstantiation()).isEqualTo(StructureClassInstantiation.BUILDER);
        assertThat(nestedClasses.get(1).getInstantiation()).isEqualTo(StructureClassInstantiation.DEFAULT);

        assertThat(configuration.getLoggingConfig().getDefaultLevel()).isEqualTo(Level.INFO);
        assertThat(configuration.getLoggingConfig().getClassLevels())
                .containsEntry("de.fhlintstone.fhir.dependencies.DependencyGraphBuilder", Level.DEBUG);

        assertThat(configuration.getPersistedVariables()).containsEntry("sharedNamespace", "bar.baz");

        this.repository.save(configuration, file.toFile());
        final var reloaded = this.repository.load(file.toFile(), transientVariables);

        assertThat(reloaded.getOutputPath()).isEqualTo(configuration.getOutputPath());
        assertThat(reloaded.getStructureDefinitions().get(2).getNestedClasses())
                .extracting(n -> n.getClassName())
                .containsExactly("ExtendedName", "ExtendedContact");
        assertThat(reloaded.getLoggingConfig().getClassLevels())
                .containsEntry("de.fhlintstone.fhir.dependencies.DependencyGraphBuilder", Level.DEBUG);
        assertThat(reloaded.getPackageSources().get(1).getComment()).contains("second package source");

        // Reverse substitution: a newly set value containing a known variable's resolved value must
        // be stored back as a ${key} placeholder, not the literal value, so the file keeps working as
        // a reusable template.
        reloaded.setOutputPath("/home/build/target/other-output");
        this.repository.save(reloaded, file.toFile());
        assertThat(Files.readString(file, StandardCharsets.UTF_8))
                .contains("outputPath: ${project.build.directory}/other-output");

        final var reloadedAfterEdit = this.repository.load(file.toFile(), transientVariables);
        assertThat(reloadedAfterEdit.getOutputPath()).isEqualTo("/home/build/target/other-output");
    }

    @Test
    void test_ToMutable_ResultCanBeSaved() throws Exception {
        final var source = Mockito.mock(IConfiguration.class);
        Mockito.doReturn(FhirVersionEnum.R4).when(source).getFhirVersion();
        Mockito.doReturn("src-gen").when(source).getOutputPath();
        Mockito.doReturn(Optional.<String>empty()).when(source).getDefaultNamespace();
        Mockito.doReturn(ImmutableList.of()).when(source).getPackageSources();
        Mockito.doReturn(ImmutableList.of()).when(source).getValueSets();
        Mockito.doReturn(ImmutableList.of()).when(source).getStructureDefinitions();
        Mockito.doReturn(ImmutableMap.of()).when(source).getVariables();
        Mockito.doReturn(ILoggingConfig.NONE).when(source).getLoggingConfig();

        final var copy = this.repository.toMutable(source);
        final var file = this.tempDir.resolve("copy.yaml").toFile();
        this.repository.save(copy, file);

        final var reloaded = this.repository.load(file, Map.of());
        assertThat(reloaded.getFhirVersion()).isEqualTo(FhirVersionEnum.R4);
        assertThat(reloaded.getOutputPath()).isEqualTo("src-gen");
    }
}
