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

import de.fhlintstone.config.edit.IMutableSourceFHIRPackage;
import java.io.File;
import java.io.StringReader;
import java.util.Map;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.ScalarNode;

@Tag("UnitTest")
class YamlSourceFHIRPackageTest {

    private static MappingNode compose(String yaml) {
        final var options = new LoaderOptions();
        options.setProcessComments(true);
        return (MappingNode) new Yaml(options).compose(new StringReader(yaml));
    }

    private static YamlConfiguration owner(Map<String, String> transientVariables) {
        final var root = compose(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                """);
        final var configEntry = root.getValue().get(0);
        return new YamlConfiguration(
                root,
                configEntry.getKeyNode(),
                (MappingNode) configEntry.getValueNode(),
                null,
                null,
                transientVariables);
    }

    private static MappingNode element(String yaml) {
        final var mapping = compose(yaml);
        return mapping;
    }

    @Test
    void test_ImplementsIMutableSourceFHIRPackage() {
        final var element = element("sourceFile: foo-bar.tgz\n");
        assertThat(new YamlSourceFHIRPackage(element, owner(Map.of()))).isInstanceOf(IMutableSourceFHIRPackage.class);
    }

    @Test
    void test_GetSourceFile_SubstitutesVariables() {
        final var element = element("sourceFile: ${base}/foo-bar.tgz\n");
        final var packageSource = new YamlSourceFHIRPackage(element, owner(Map.of("base", "/home/build")));
        assertThat(packageSource.getSourceFile()).contains(new File("/home/build/foo-bar.tgz"));
    }

    @Test
    void test_GetSourceFile_WhenAbsent_IsEmpty() {
        final var element = element("{}\n");
        final var packageSource = new YamlSourceFHIRPackage(element, owner(Map.of()));
        assertThat(packageSource.getSourceFile()).isEmpty();
    }

    @Test
    void test_SetSourceFile_WithReverseSubstitutionEnabled_ReplacesKnownValueWithPlaceholder() {
        final var element = element("sourceFile: old.tgz\n");
        final var configuration = owner(Map.of("base", "/home/build"));
        final var packageSource = new YamlSourceFHIRPackage(element, configuration);
        packageSource.setSourceFile(new File("/home/build/new.tgz"));
        assertThat(packageSource.getRawValue("sourceFile")).contains("${base}/new.tgz");
        assertThat(packageSource.getSourceFile()).contains(new File("/home/build/new.tgz"));
    }

    @Test
    void test_SetSourceFile_WithReverseSubstitutionDisabled_StoresValueVerbatim() {
        final var element = element("sourceFile: old.tgz\n");
        final var configuration = owner(Map.of("base", "/home/build"));
        configuration.setReverseSubstitutionEnabled(false);
        final var packageSource = new YamlSourceFHIRPackage(element, configuration);
        packageSource.setSourceFile(new File("/home/build/new.tgz"));
        assertThat(packageSource.getRawValue("sourceFile")).contains("/home/build/new.tgz");
    }

    @Test
    void test_GetRawValue_WithUnknownField_Throws() {
        final var element = element("sourceFile: foo-bar.tgz\n");
        final var packageSource = new YamlSourceFHIRPackage(element, owner(Map.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> packageSource.getRawValue("bogus"));
    }

    @Test
    void test_GetComment_FallsBackToFirstChildKeyNode() {
        final var root = compose(
                """
                configuration:
                  fhirVersion: R4
                  outputPath: src-gen
                  packageSources:
                    # a package source comment
                    - sourceFile: foo-bar.tgz
                """);
        final var configNode = (MappingNode) root.getValue().get(0).getValueNode();
        final var packageSourcesEntry = configNode.getValue().stream()
                .filter(tuple -> ((ScalarNode) tuple.getKeyNode()).getValue().equals("packageSources"))
                .findFirst()
                .orElseThrow();
        final var sequenceNode = (org.yaml.snakeyaml.nodes.SequenceNode) packageSourcesEntry.getValueNode();
        final var elementNode = (MappingNode) sequenceNode.getValue().get(0);
        final var packageSource = new YamlSourceFHIRPackage(elementNode, owner(Map.of()));
        assertThat(packageSource.getComment()).contains("a package source comment");
        assertThat(packageSource.getFieldComment("sourceFile")).contains("a package source comment");
    }

    @Test
    void test_GetFieldComment_WithUnknownField_Throws() {
        final var element = element("sourceFile: foo-bar.tgz\n");
        final var packageSource = new YamlSourceFHIRPackage(element, owner(Map.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> packageSource.getFieldComment("bogus"));
    }

    @Test
    void test_SetFieldComment_OnSetField_RoundTripsThroughGetFieldComment() {
        final var element = element("sourceFile: foo-bar.tgz\n");
        final var packageSource = new YamlSourceFHIRPackage(element, owner(Map.of()));
        packageSource.setFieldComment("sourceFile", "the package archive to load");
        assertThat(packageSource.getFieldComment("sourceFile")).contains("the package archive to load");
    }

    @Test
    void test_SetFieldComment_WithSourceFileNotYetSet_StillSucceeds() {
        // Unlike the other Rule classes, sourceFile is this element's only field, so its comment
        // shares the element's own node regardless of whether sourceFile itself has a value yet.
        final var element = element("{}\n");
        final var packageSource = new YamlSourceFHIRPackage(element, owner(Map.of()));
        packageSource.setFieldComment("sourceFile", "the package archive to load");
        assertThat(packageSource.getFieldComment("sourceFile")).contains("the package archive to load");
    }

    @Test
    void test_ClearFieldComment_RemovesExistingComment() {
        final var element = element("sourceFile: foo-bar.tgz\n");
        final var packageSource = new YamlSourceFHIRPackage(element, owner(Map.of()));
        packageSource.setFieldComment("sourceFile", "the package archive to load");
        packageSource.clearFieldComment("sourceFile");
        assertThat(packageSource.getFieldComment("sourceFile")).isEmpty();
    }

    @Test
    void test_ClearFieldComment_OnUnsetField_IsNoOp() {
        final var element = element("{}\n");
        final var packageSource = new YamlSourceFHIRPackage(element, owner(Map.of()));
        packageSource.clearFieldComment("sourceFile");
        assertThat(packageSource.getFieldComment("sourceFile")).isEmpty();
    }

    @Test
    void test_ClearFieldComment_WithUnknownField_Throws() {
        final var element = element("sourceFile: foo-bar.tgz\n");
        final var packageSource = new YamlSourceFHIRPackage(element, owner(Map.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> packageSource.clearFieldComment("bogus"));
    }

    @Test
    void test_SetAndClearComment_RoundTripsThroughGetComment() {
        final var element = element("sourceFile: foo-bar.tgz\n");
        final var packageSource = new YamlSourceFHIRPackage(element, owner(Map.of()));
        packageSource.setComment("a comment");
        assertThat(packageSource.getComment()).contains("a comment");
        packageSource.clearComment();
        assertThat(packageSource.getComment()).isEmpty();
    }

    @Test
    void test_EqualsContract() {
        final var redElement = element("sourceFile: foo.tgz\n");
        final var blackElement = element("sourceFile: bar.tgz\n");
        final var redOwner = owner(Map.of());
        final var blackOwner = owner(Map.of("x", "y"));
        EqualsVerifier.forClass(YamlSourceFHIRPackage.class)
                .withPrefabValues(MappingNode.class, redElement, blackElement)
                .withPrefabValues(YamlConfiguration.class, redOwner, blackOwner)
                .verify();
    }
}
