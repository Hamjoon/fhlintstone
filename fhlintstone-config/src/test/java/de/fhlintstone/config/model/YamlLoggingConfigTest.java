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

import de.fhlintstone.config.edit.IMutableLoggingConfig;
import java.io.StringReader;
import java.util.Map;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.event.Level;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;

@Tag("UnitTest")
class YamlLoggingConfigTest {

    private static MappingNode compose(String yaml) {
        final var options = new LoaderOptions();
        options.setProcessComments(true);
        return (MappingNode) new Yaml(options).compose(new StringReader(yaml));
    }

    private static NodeTuple findEntryOptional(MappingNode mapping, String key) {
        return mapping.getValue().stream()
                .filter(tuple -> ((ScalarNode) tuple.getKeyNode()).getValue().equals(key))
                .findFirst()
                .orElse(null);
    }

    private static YamlConfiguration owner(String yaml, Map<String, String> transientVariables) {
        final var root = compose(yaml);
        final var configEntry = findEntryOptional(root, "configuration");
        final var configNode = (MappingNode) configEntry.getValueNode();
        final var loggingEntry = findEntryOptional(root, "logging");
        final var loggingNode = loggingEntry == null ? null : (MappingNode) loggingEntry.getValueNode();
        return new YamlConfiguration(root, configEntry.getKeyNode(), configNode, null, loggingNode, transientVariables);
    }

    private static YamlConfiguration owner(String yaml) {
        return owner(yaml, Map.of());
    }

    private static final String MINIMAL =
            """
            configuration:
              fhirVersion: R4
              outputPath: src-gen
            """;

    @Test
    void test_ImplementsIMutableLoggingConfig() {
        assertThat(owner(MINIMAL).getLoggingConfig()).isInstanceOf(IMutableLoggingConfig.class);
    }

    @Test
    void test_GetDefaultLevel_WhenLoggingSectionAbsent_FallsBackToInfo() {
        assertThat(owner(MINIMAL).getLoggingConfig().getDefaultLevel()).isEqualTo(Level.INFO);
    }

    @Test
    void test_GetDefaultLevel_ReadsConfiguredValue() {
        final var configuration = owner(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                logging:
                  defaultLevel: debug
                """);
        assertThat(configuration.getLoggingConfig().getDefaultLevel()).isEqualTo(Level.DEBUG);
    }

    @Test
    void test_GetDefaultLevel_SubstitutesVariables() {
        final var configuration = owner(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                logging:
                  defaultLevel: ${level}
                """,
                Map.of("level", "warn"));
        assertThat(configuration.getLoggingConfig().getDefaultLevel()).isEqualTo(Level.WARN);
    }

    @Test
    void test_SetDefaultLevel_CreatesLoggingSectionLazily() {
        final var configuration = owner(MINIMAL);
        configuration.getLoggingConfig().setDefaultLevel(Level.ERROR);
        assertThat(configuration.getLoggingConfig().getDefaultLevel()).isEqualTo(Level.ERROR);
        assertThat(configuration.loggingNode()).isPresent();
    }

    @Test
    void test_SetDefaultLevel_WithReverseSubstitutionEnabled_ReplacesKnownValueWithPlaceholder() {
        final var configuration = owner(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                logging:
                  defaultLevel: info
                """,
                Map.of("theLevel", "warn"));
        configuration.getLoggingConfig().setDefaultLevel(Level.WARN);
        assertThat(configuration.loggingNode().flatMap(node -> YamlNodeSupport.getScalarValue(node, "defaultLevel")))
                .contains("${theLevel}");
    }

    @Test
    void test_GetClassLevels_WhenLoggingSectionAbsent_IsEmpty() {
        assertThat(owner(MINIMAL).getLoggingConfig().getClassLevels()).isEmpty();
    }

    @Test
    void test_GetClassLevels_ReadsConfiguredEntries() {
        final var configuration = owner(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                logging:
                  classLevels:
                    de.fhlintstone.core.Processor: trace
                    de.fhlintstone.core.Generator: warn
                """);
        assertThat(configuration.getLoggingConfig().getClassLevels())
                .containsEntry("de.fhlintstone.core.Processor", Level.TRACE)
                .containsEntry("de.fhlintstone.core.Generator", Level.WARN);
    }

    @Test
    void test_SetClassLevel_CreatesClassLevelsSectionLazily() {
        final var configuration = owner(MINIMAL);
        configuration.getLoggingConfig().setClassLevel("de.fhlintstone.core.Processor", Level.DEBUG);
        assertThat(configuration.getLoggingConfig().getClassLevels())
                .containsEntry("de.fhlintstone.core.Processor", Level.DEBUG);
    }

    @Test
    void test_SetClassLevel_OverwritesExistingValue() {
        final var configuration = owner(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                logging:
                  classLevels:
                    de.fhlintstone.core.Processor: trace
                """);
        configuration.getLoggingConfig().setClassLevel("de.fhlintstone.core.Processor", Level.ERROR);
        assertThat(configuration.getLoggingConfig().getClassLevels())
                .containsEntry("de.fhlintstone.core.Processor", Level.ERROR);
    }

    @Test
    void test_ClearClassLevel_RemovesOnlyThatEntry() {
        final var configuration = owner(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                logging:
                  classLevels:
                    de.fhlintstone.core.Processor: trace
                    de.fhlintstone.core.Generator: warn
                """);
        configuration.getLoggingConfig().clearClassLevel("de.fhlintstone.core.Processor");
        assertThat(configuration.getLoggingConfig().getClassLevels())
                .doesNotContainKey("de.fhlintstone.core.Processor")
                .containsEntry("de.fhlintstone.core.Generator", Level.WARN);
    }

    @Test
    void test_ClearClassLevels_RemovesAllEntries() {
        final var configuration = owner(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                logging:
                  classLevels:
                    de.fhlintstone.core.Processor: trace
                """);
        configuration.getLoggingConfig().clearClassLevels();
        assertThat(configuration.getLoggingConfig().getClassLevels()).isEmpty();
    }

    @Test
    void test_GetFieldComment_WithUnknownField_Throws() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> owner(MINIMAL).getLoggingConfig().getFieldComment("bogus"));
    }

    @Test
    void test_SetFieldComment_OnUnsetField_Throws() {
        final var loggingConfig = owner(MINIMAL).getLoggingConfig();
        assertThatIllegalStateException().isThrownBy(() -> loggingConfig.setFieldComment("defaultLevel", "x"));
    }

    @Test
    void test_SetFieldComment_OnSetField_RoundTripsThroughGetFieldComment() {
        final var loggingConfig = owner(MINIMAL).getLoggingConfig();
        loggingConfig.setDefaultLevel(Level.INFO);
        loggingConfig.setFieldComment("defaultLevel", "the default level");
        assertThat(loggingConfig.getFieldComment("defaultLevel")).contains("the default level");
    }

    @Test
    void test_ClearFieldComment_RemovesExistingComment() {
        final var loggingConfig = owner(MINIMAL).getLoggingConfig();
        loggingConfig.setDefaultLevel(Level.INFO);
        loggingConfig.setFieldComment("defaultLevel", "the default level");
        loggingConfig.clearFieldComment("defaultLevel");
        assertThat(loggingConfig.getFieldComment("defaultLevel")).isEmpty();
    }

    @Test
    void test_ClearFieldComment_OnUnsetField_IsNoOp() {
        final var loggingConfig = owner(MINIMAL).getLoggingConfig();
        loggingConfig.setDefaultLevel(Level.INFO);
        loggingConfig.clearFieldComment("defaultLevel");
        assertThat(loggingConfig.getFieldComment("defaultLevel")).isEmpty();
    }

    @Test
    void test_ClearFieldComment_WithUnknownField_Throws() {
        final var loggingConfig = owner(MINIMAL).getLoggingConfig();
        assertThatIllegalArgumentException().isThrownBy(() -> loggingConfig.clearFieldComment("bogus"));
    }

    @Test
    void test_SetAndClearComment_RoundTripsThroughGetComment() {
        final var loggingConfig = owner(MINIMAL).getLoggingConfig();
        loggingConfig.setComment("a comment");
        assertThat(loggingConfig.getComment()).contains("a comment");
        loggingConfig.clearComment();
        assertThat(loggingConfig.getComment()).isEmpty();
    }

    @Test
    void test_EqualsContract() {
        final var redOwner = owner(MINIMAL);
        final var blackOwner = owner(MINIMAL, Map.of("x", "y"));
        EqualsVerifier.forClass(YamlLoggingConfig.class)
                .withPrefabValues(YamlConfiguration.class, redOwner, blackOwner)
                .verify();
    }
}
