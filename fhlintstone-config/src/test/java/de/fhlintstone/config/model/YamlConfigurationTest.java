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
package de.fhlintstone.config.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.config.edit.IMutableConfiguration;
import java.io.File;
import java.io.StringReader;
import java.net.URI;
import java.util.Map;
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.event.Level;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;

@Tag("UnitTest")
class YamlConfigurationTest {

    private static MappingNode compose(String yaml) {
        final var options = new LoaderOptions();
        options.setProcessComments(true);
        return (MappingNode) new Yaml(options).compose(new StringReader(yaml));
    }

    private static YamlConfiguration load(String yaml, Map<String, String> transientVariables) {
        final var root = compose(yaml);
        final var configEntry = findEntry(root, "configuration");
        final var configNode = (MappingNode) configEntry.getValueNode();
        final var variablesEntry = findEntryOptional(root, "variables");
        final var variablesNode = variablesEntry == null ? null : (MappingNode) variablesEntry.getValueNode();
        final var loggingEntry = findEntryOptional(root, "logging");
        final var loggingNode = loggingEntry == null ? null : (MappingNode) loggingEntry.getValueNode();
        return new YamlConfiguration(
                root, configEntry.getKeyNode(), configNode, variablesNode, loggingNode, transientVariables);
    }

    private static YamlConfiguration load(String yaml) {
        return load(yaml, Map.of());
    }

    private static NodeTuple findEntry(MappingNode mapping, String key) {
        return findEntryOptional(mapping, key);
    }

    private static NodeTuple findEntryOptional(MappingNode mapping, String key) {
        return mapping.getValue().stream()
                .filter(tuple -> ((ScalarNode) tuple.getKeyNode()).getValue().equals(key))
                .findFirst()
                .orElse(null);
    }

    private static String serialize(YamlConfiguration configuration) {
        final var options = new DumperOptions();
        options.setProcessComments(true);
        final var writer = new java.io.StringWriter();
        new Yaml(options).serialize(configuration.getRootNode(), writer);
        return writer.toString();
    }

    private static final String MINIMAL =
            """
            configuration:
              fhirVersion: R4
              outputPath: src-gen
            """;

    @Test
    void test_ImplementsIMutableConfiguration() {
        assertThat(load(MINIMAL)).isInstanceOf(IMutableConfiguration.class);
    }

    @Test
    void test_GetFhirVersion_ReturnsParsedValue() {
        assertThat(load(MINIMAL).getFhirVersion()).isEqualTo(FhirVersionEnum.R4);
    }

    @Test
    void test_SetFhirVersion_ReplacesValue() {
        final var configuration = load(MINIMAL);
        configuration.setFhirVersion(FhirVersionEnum.R5);
        assertThat(configuration.getFhirVersion()).isEqualTo(FhirVersionEnum.R5);
    }

    @Test
    void test_GetOutputPath_SubstitutesVariables() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: ${base}/generated
                """,
                Map.of("base", "/home/build"));
        assertThat(configuration.getOutputPath()).isEqualTo("/home/build/generated");
    }

    @Test
    void test_SetOutputPath_WithReverseSubstitutionEnabled_ReplacesKnownValueWithPlaceholder() {
        final var configuration = load(MINIMAL, Map.of("base", "/home/build"));
        configuration.setOutputPath("/home/build/generated");
        assertThat(configuration.getRawValue("outputPath")).contains("${base}/generated");
        assertThat(configuration.getOutputPath()).isEqualTo("/home/build/generated");
    }

    @Test
    void test_SetOutputPath_WithReverseSubstitutionDisabled_StoresValueVerbatim() {
        final var configuration = load(MINIMAL, Map.of("base", "/home/build"));
        configuration.setReverseSubstitutionEnabled(false);
        configuration.setOutputPath("/home/build/generated");
        assertThat(configuration.getRawValue("outputPath")).contains("/home/build/generated");
    }

    @Test
    void test_GetDefaultNamespace_WhenAbsent_IsEmpty() {
        assertThat(load(MINIMAL).getDefaultNamespace()).isEmpty();
    }

    @Test
    void test_SetAndClearDefaultNamespace() {
        final var configuration = load(MINIMAL);
        configuration.setDefaultNamespace("foo.bar");
        assertThat(configuration.getDefaultNamespace()).contains("foo.bar");
        configuration.clearDefaultNamespace();
        assertThat(configuration.getDefaultNamespace()).isEmpty();
    }

    @Test
    void test_GetStructureDefinitions_WhenAbsent_IsEmpty() {
        assertThat(load(MINIMAL).getStructureDefinitions()).isEmpty();
    }

    @Test
    void test_GetStructureDefinitions_ReturnsConfiguredEntries() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheFirstClass
                    - canonicalURI: http://boo.far/sd
                      className: TheSecondClass
                """);
        assertThat(configuration.getStructureDefinitions())
                .extracting(rule -> rule.getClassName())
                .containsExactly("TheFirstClass", "TheSecondClass");
    }

    @Test
    void test_AddStructureDefinition_AppendsNewEntry() {
        final var configuration = load(MINIMAL);
        final var added = configuration.addStructureDefinition();
        added.setCanonicalURI(URI.create("http://foo.bar/sd"));
        added.setClassName("TheClass");
        assertThat(configuration.getStructureDefinitions())
                .extracting(rule -> rule.getClassName())
                .containsExactly("TheClass");
        assertThat(serialize(configuration)).contains("structureDefinitions:").contains("className: TheClass");
    }

    @Test
    void test_RemoveStructureDefinition_RemovesMatchingEntry() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheFirstClass
                    - canonicalURI: http://boo.far/sd
                      className: TheSecondClass
                """);
        final var toRemove = configuration.getStructureDefinitions().get(0);
        configuration.removeStructureDefinition(toRemove);
        assertThat(configuration.getStructureDefinitions())
                .extracting(rule -> rule.getClassName())
                .containsExactly("TheSecondClass");
    }

    @Test
    void test_ClearStructureDefinitions_RemovesAllEntries() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheClass
                """);
        configuration.clearStructureDefinitions();
        assertThat(configuration.getStructureDefinitions()).isEmpty();
    }

    @Test
    void test_ToMutable_WithStructureDefinitionFromThisGraph_ReturnsMutableHandle() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheClass
                """);
        final var readOnly = configuration.getStructureDefinitions().get(0);
        final var mutable = configuration.toMutable(readOnly);
        mutable.setClassName("ChangedClass");
        assertThat(configuration.getStructureDefinitions())
                .extracting(rule -> rule.getClassName())
                .containsExactly("ChangedClass");
    }

    @Test
    void test_ToMutable_WithForeignStructureDefinition_Throws() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  structureDefinitions:
                    - canonicalURI: http://foo.bar/sd
                      className: TheClass
                """);
        final var foreign =
                load("""
                        configuration:
                          fhirVersion: R4
                          outputPath: src-gen
                          structureDefinitions:
                            - canonicalURI: http://foo.bar/sd
                              className: TheClass
                        """)
                        .getStructureDefinitions()
                        .get(0);
        assertThatIllegalArgumentException().isThrownBy(() -> configuration.toMutable(foreign));
    }

    @Test
    void test_GetPackageSources_WhenAbsent_IsEmpty() {
        assertThat(load(MINIMAL).getPackageSources()).isEmpty();
    }

    @Test
    void test_GetPackageSources_ReturnsConfiguredEntries() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  packageSources:
                    - sourceFile: foo-bar.tgz
                    - sourceFile: baz.tgz
                """);
        assertThat(configuration.getPackageSources())
                .extracting(source -> source.getSourceFile().orElseThrow().getPath())
                .containsExactly("foo-bar.tgz", "baz.tgz");
    }

    @Test
    void test_AddPackageSource_AppendsNewEntry() {
        final var configuration = load(MINIMAL);
        final var added = configuration.addPackageSource();
        added.setSourceFile(new File("new.tgz"));
        assertThat(configuration.getPackageSources())
                .extracting(source -> source.getSourceFile().orElseThrow().getPath())
                .containsExactly("new.tgz");
        assertThat(serialize(configuration)).contains("packageSources:").contains("sourceFile: new.tgz");
    }

    @Test
    void test_RemovePackageSource_RemovesMatchingEntry() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  packageSources:
                    - sourceFile: foo-bar.tgz
                    - sourceFile: baz.tgz
                """);
        final var toRemove = configuration.getPackageSources().get(0);
        configuration.removePackageSource(toRemove);
        assertThat(configuration.getPackageSources())
                .extracting(source -> source.getSourceFile().orElseThrow().getPath())
                .containsExactly("baz.tgz");
    }

    @Test
    void test_ClearPackageSources_RemovesAllEntries() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  packageSources:
                    - sourceFile: foo-bar.tgz
                """);
        configuration.clearPackageSources();
        assertThat(configuration.getPackageSources()).isEmpty();
    }

    @Test
    void test_ToMutable_WithElementFromThisGraph_ReturnsMutableHandle() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  packageSources:
                    - sourceFile: foo-bar.tgz
                """);
        final var readOnly = configuration.getPackageSources().get(0);
        final var mutable = configuration.toMutable(readOnly);
        mutable.setSourceFile(new File("changed.tgz"));
        assertThat(configuration.getPackageSources())
                .extracting(source -> source.getSourceFile().orElseThrow().getPath())
                .containsExactly("changed.tgz");
    }

    @Test
    void test_ToMutable_WithForeignElement_Throws() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  packageSources:
                    - sourceFile: foo-bar.tgz
                """);
        final var foreign =
                load("""
                        configuration:
                          fhirVersion: R4
                          outputPath: src-gen
                          packageSources:
                            - sourceFile: foo-bar.tgz
                        """)
                        .getPackageSources()
                        .get(0);
        assertThatIllegalArgumentException().isThrownBy(() -> configuration.toMutable(foreign));
    }

    @Test
    void test_GetValueSets_WhenAbsent_IsEmpty() {
        assertThat(load(MINIMAL).getValueSets()).isEmpty();
    }

    @Test
    void test_GetValueSets_ReturnsConfiguredEntries() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  valueSets:
                    - canonicalURI: http://foo.bar/vs
                      enumName: TheFirstEnum
                    - canonicalURI: http://boo.far/vs
                      enumName: TheSecondEnum
                """);
        assertThat(configuration.getValueSets())
                .extracting(rule -> rule.getEnumName())
                .containsExactly("TheFirstEnum", "TheSecondEnum");
    }

    @Test
    void test_AddValueSet_AppendsNewEntry() {
        final var configuration = load(MINIMAL);
        final var added = configuration.addValueSet();
        added.setCanonicalURI(URI.create("http://foo.bar/vs"));
        added.setEnumName("TheEnum");
        assertThat(configuration.getValueSets())
                .extracting(rule -> rule.getEnumName())
                .containsExactly("TheEnum");
        assertThat(serialize(configuration)).contains("valueSets:").contains("enumName: TheEnum");
    }

    @Test
    void test_RemoveValueSet_RemovesMatchingEntry() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  valueSets:
                    - canonicalURI: http://foo.bar/vs
                      enumName: TheFirstEnum
                    - canonicalURI: http://boo.far/vs
                      enumName: TheSecondEnum
                """);
        final var toRemove = configuration.getValueSets().get(0);
        configuration.removeValueSet(toRemove);
        assertThat(configuration.getValueSets())
                .extracting(rule -> rule.getEnumName())
                .containsExactly("TheSecondEnum");
    }

    @Test
    void test_ClearValueSets_RemovesAllEntries() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  valueSets:
                    - canonicalURI: http://foo.bar/vs
                      enumName: TheEnum
                """);
        configuration.clearValueSets();
        assertThat(configuration.getValueSets()).isEmpty();
    }

    @Test
    void test_ToMutable_WithValueSetFromThisGraph_ReturnsMutableHandle() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  valueSets:
                    - canonicalURI: http://foo.bar/vs
                      enumName: TheEnum
                """);
        final var readOnly = configuration.getValueSets().get(0);
        final var mutable = configuration.toMutable(readOnly);
        mutable.setEnumName("ChangedEnum");
        assertThat(configuration.getValueSets())
                .extracting(rule -> rule.getEnumName())
                .containsExactly("ChangedEnum");
    }

    @Test
    void test_ToMutable_WithForeignValueSet_Throws() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  valueSets:
                    - canonicalURI: http://foo.bar/vs
                      enumName: TheEnum
                """);
        final var foreign =
                load("""
                        configuration:
                          fhirVersion: R4
                          outputPath: src-gen
                          valueSets:
                            - canonicalURI: http://foo.bar/vs
                              enumName: TheEnum
                        """)
                        .getValueSets()
                        .get(0);
        assertThatIllegalArgumentException().isThrownBy(() -> configuration.toMutable(foreign));
    }

    @Test
    void test_GetComment_ReadsBlockCommentOnConfigurationKey() {
        final var configuration = load(
                """
                # top-level comment
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                """);
        assertThat(configuration.getComment()).contains("top-level comment");
    }

    @Test
    void test_SetAndClearComment_RoundTripThroughSerialization() {
        final var configuration = load(MINIMAL);
        configuration.setComment("my comment");
        assertThat(serialize(configuration)).contains("# my comment");
        configuration.clearComment();
        assertThat(configuration.getComment()).isEmpty();
    }

    @Test
    void test_GetFieldComment_WithValidUnsetField_IsEmpty() {
        assertThat(load(MINIMAL).getFieldComment("defaultNamespace")).isEmpty();
    }

    @Test
    void test_GetFieldComment_WithUnknownField_Throws() {
        assertThatIllegalArgumentException().isThrownBy(() -> load(MINIMAL).getFieldComment("bogus"));
    }

    @Test
    void test_SetFieldComment_OnSetField_RoundTripsThroughGetFieldComment() {
        final var configuration = load(MINIMAL);
        configuration.setFieldComment("outputPath", "where generated code goes");
        assertThat(configuration.getFieldComment("outputPath")).contains("where generated code goes");
    }

    @Test
    void test_SetFieldComment_OnUnsetField_Throws() {
        final var configuration = load(MINIMAL);
        assertThatIllegalStateException().isThrownBy(() -> configuration.setFieldComment("defaultNamespace", "x"));
    }

    @Test
    void test_SetFieldComment_OnVariablesField_RoundTripsThroughGetFieldComment() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                variables:
                  sharedNamespace: bar.baz
                """);
        configuration.setFieldComment("variables", "shared substitution variables");
        assertThat(configuration.getFieldComment("variables")).contains("shared substitution variables");
    }

    @Test
    void test_ClearFieldComment_RemovesExistingComment() {
        final var configuration = load(MINIMAL);
        configuration.setFieldComment("outputPath", "where generated code goes");
        configuration.clearFieldComment("outputPath");
        assertThat(configuration.getFieldComment("outputPath")).isEmpty();
    }

    @Test
    void test_ClearFieldComment_OnUnsetField_IsNoOp() {
        final var configuration = load(MINIMAL);
        configuration.clearFieldComment("defaultNamespace");
        assertThat(configuration.getFieldComment("defaultNamespace")).isEmpty();
    }

    @Test
    void test_ClearFieldComment_WithUnknownField_Throws() {
        assertThatIllegalArgumentException().isThrownBy(() -> load(MINIMAL).clearFieldComment("bogus"));
    }

    @Test
    void test_GetRawValue_WithNonSubstitutableField_Throws() {
        assertThatIllegalArgumentException().isThrownBy(() -> load(MINIMAL).getRawValue("packageSources"));
    }

    @Test
    void test_GetLoggingConfig_WhenLoggingSectionAbsent_StillReturnsAConfig() {
        final var configuration = load(MINIMAL);
        assertThat(configuration.getLoggingConfig().getDefaultLevel()).isEqualTo(Level.INFO);
        assertThat(configuration.getLoggingConfig().getClassLevels()).isEmpty();
    }

    @Test
    void test_GetLoggingConfig_ReadsConfiguredSection() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                logging:
                  defaultLevel: debug
                  classLevels:
                    de.fhlintstone.core.Processor: trace
                """);
        assertThat(configuration.getLoggingConfig().getDefaultLevel()).isEqualTo(Level.DEBUG);
        assertThat(configuration.getLoggingConfig().getClassLevels())
                .containsEntry("de.fhlintstone.core.Processor", Level.TRACE);
    }

    @Test
    void test_GetLoggingConfig_SetDefaultLevel_CreatesLoggingSectionLazily() {
        final var configuration = load(MINIMAL);
        configuration.getLoggingConfig().setDefaultLevel(Level.WARN);
        assertThat(configuration.getLoggingConfig().getDefaultLevel()).isEqualTo(Level.WARN);
        assertThat(serialize(configuration)).contains("logging:").contains("defaultLevel: warn");
    }

    @Test
    void test_GetPersistedVariables_ResolvedAgainstTransientOnly() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                variables:
                  sharedNamespace: ${externalNamespace}
                """,
                Map.of("externalNamespace", "de.fhlintstone.systemtest"));
        assertThat(configuration.getPersistedVariables()).containsEntry("sharedNamespace", "de.fhlintstone.systemtest");
    }

    @Test
    void test_SetPersistedVariable_CreatesVariablesSectionWhenAbsent() {
        final var configuration = load(MINIMAL);
        configuration.setPersistedVariable("sharedNamespace", "bar.baz");
        assertThat(configuration.getPersistedVariables()).containsEntry("sharedNamespace", "bar.baz");
        assertThat(serialize(configuration)).contains("variables:").contains("sharedNamespace: bar.baz");
    }

    @Test
    void test_SetPersistedVariable_OverwritesExistingValue() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                variables:
                  sharedNamespace: old.value
                """);
        configuration.setPersistedVariable("sharedNamespace", "new.value");
        assertThat(configuration.getPersistedVariables()).containsEntry("sharedNamespace", "new.value");
        assertThat(serialize(configuration))
                .contains("sharedNamespace: new.value")
                .doesNotContain("old.value");
    }

    @Test
    void test_RemoveAndClearPersistedVariables() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                variables:
                  a: one
                  b: two
                """);
        configuration.removePersistedVariable("a");
        assertThat(configuration.getPersistedVariables()).doesNotContainKey("a").containsEntry("b", "two");
        configuration.clearPersistedVariables();
        assertThat(configuration.getPersistedVariables()).isEmpty();
    }

    @Test
    void test_RemovePersistedVariable_WhenNoVariablesSectionExists_IsNoOp() {
        final var configuration = load(MINIMAL);
        configuration.removePersistedVariable("a");
        assertThat(configuration.getPersistedVariables()).isEmpty();
    }

    @Test
    void test_ClearPersistedVariables_WhenNoVariablesSectionExists_IsNoOp() {
        final var configuration = load(MINIMAL);
        configuration.clearPersistedVariables();
        assertThat(configuration.getPersistedVariables()).isEmpty();
    }

    @Test
    void test_TransientVariables_AreNeverPersisted() {
        final var configuration = load(MINIMAL);
        configuration.setTransientVariable("sessionKey", "sessionValue");
        assertThat(configuration.getTransientVariables()).containsEntry("sessionKey", "sessionValue");
        assertThat(serialize(configuration)).doesNotContain("sessionKey");
        configuration.removeTransientVariable("sessionKey");
        assertThat(configuration.getTransientVariables()).isEmpty();
    }

    @Test
    void test_GetFhirVersion_WhenMissing_Throws() {
        final var configuration =
                load("""
                configuration:
                  outputPath: src-gen
                """);
        assertThatIllegalStateException().isThrownBy(configuration::getFhirVersion);
    }

    @Test
    void test_GetOutputPath_WhenMissing_Throws() {
        final var configuration =
                load("""
                configuration:
                  fhirVersion: R4
                """);
        assertThatIllegalStateException().isThrownBy(configuration::getOutputPath);
    }

    @Test
    void test_ClearTransientVariables_RemovesAllEntries() {
        final var configuration = load(MINIMAL);
        configuration.setTransientVariable("a", "one");
        configuration.setTransientVariable("b", "two");
        configuration.clearTransientVariables();
        assertThat(configuration.getTransientVariables()).isEmpty();
    }

    @Test
    void test_GetVariables_TransientOverridesPersistedOnCollision() {
        final var configuration = load(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                variables:
                  shared: fromFile
                """,
                Map.of("shared", "fromOutside"));
        assertThat(configuration.getVariables()).containsEntry("shared", "fromOutside");
    }

    @Test
    void test_ReverseSubstitutionEnabled_DefaultsToTrue() {
        assertThat(load(MINIMAL).isReverseSubstitutionEnabled()).isTrue();
    }

    @Test
    void test_EqualsContract() {
        final var redRoot = compose(MINIMAL);
        final var blackRoot = compose(
                """
                configuration:
                  fhirVersion: R5
                  outputPath: other
                """);
        EqualsVerifier.forClass(YamlConfiguration.class)
                .withPrefabValues(MappingNode.class, redRoot, blackRoot)
                .withIgnoredFields("configurationKeyNode", "configurationNode", "variablesNode", "loggingNode")
                .suppress(Warning.NONFINAL_FIELDS)
                .verify();
    }
}
