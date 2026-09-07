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

import de.fhlintstone.config.edit.IMutableValueSetRule;
import java.io.StringReader;
import java.net.URI;
import java.util.Map;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.nodes.MappingNode;

@Tag("UnitTest")
class YamlValueSetRuleTest {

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

    @Test
    void test_ImplementsIMutableValueSetRule() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: TheEnum
                """);
        assertThat(new YamlValueSetRule(element, owner(Map.of()))).isInstanceOf(IMutableValueSetRule.class);
    }

    @Test
    void test_GetCanonicalURI_ReturnsParsedAndSubstitutedURI() {
        final var element = compose(
                """
                canonicalURI: ${base}/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of("base", "http://foo.bar")));
        assertThat(rule.getCanonicalURI()).isEqualTo(URI.create("http://foo.bar/vs"));
    }

    @Test
    void test_SetValueSet_WithReverseSubstitutionEnabled_ReplacesKnownValueWithPlaceholder() {
        final var element = compose(
                """
                canonicalURI: http://old.bar/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of("base", "http://foo.bar")));
        rule.setCanonicalURI(URI.create("http://foo.bar/new"));
        assertThat(rule.getRawValue("canonicalURI")).contains("${base}/new");
    }

    @Test
    void test_GetTargetNamespace_WhenAbsent_IsEmpty() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        assertThat(rule.getTargetNamespace()).isEmpty();
    }

    @Test
    void test_SetAndClearTargetNamespace() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        rule.setTargetNamespace("foo.bar");
        assertThat(rule.getTargetNamespace()).contains("foo.bar");
        rule.clearTargetNamespace();
        assertThat(rule.getTargetNamespace()).isEmpty();
    }

    @Test
    void test_GetEnumName_ReturnsSubstitutedValue() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: ${name}
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of("name", "TheEnum")));
        assertThat(rule.getEnumName()).isEqualTo("TheEnum");
    }

    @Test
    void test_SetEnumName_ReplacesValue() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: OldName
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        rule.setEnumName("NewName");
        assertThat(rule.getEnumName()).isEqualTo("NewName");
    }

    @Test
    void test_GetRawValue_WithCanonicalURI_ReturnsRawValue() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        assertThat(rule.getRawValue("canonicalURI")).contains("http://foo.bar/vs");
    }

    @Test
    void test_GetRawValue_WithUnknownField_Throws() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> rule.getRawValue("valueSet"));
    }

    @Test
    void test_GetFieldComment_WithUnknownField_Throws() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> rule.getFieldComment("valueSet"));
    }

    @Test
    void test_SetFieldComment_OnUnsetField_Throws() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        assertThatIllegalStateException().isThrownBy(() -> rule.setFieldComment("targetNamespace", "x"));
    }

    @Test
    void test_SetAndGetFieldComment_OnSetField_RoundTrips() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        rule.setFieldComment("canonicalURI", "the ValueSet to generate");
        assertThat(rule.getFieldComment("canonicalURI")).contains("the ValueSet to generate");
    }

    @Test
    void test_ClearFieldComment_RemovesExistingComment() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        rule.setFieldComment("canonicalURI", "the ValueSet to generate");
        rule.clearFieldComment("canonicalURI");
        assertThat(rule.getFieldComment("canonicalURI")).isEmpty();
    }

    @Test
    void test_ClearFieldComment_OnUnsetField_IsNoOp() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        rule.clearFieldComment("targetNamespace");
        assertThat(rule.getFieldComment("targetNamespace")).isEmpty();
    }

    @Test
    void test_ClearFieldComment_WithUnknownField_Throws() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        assertThatIllegalArgumentException().isThrownBy(() -> rule.clearFieldComment("valueSet"));
    }

    @Test
    void test_GetComment_WhenNoCommentPresent_IsEmpty() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        assertThat(rule.getComment()).isEmpty();
    }

    @Test
    void test_GetComment_OnEmptyElement_IsEmpty() {
        final var element = compose("{}\n");
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        assertThat(rule.getComment()).isEmpty();
    }

    @Test
    void test_SetAndClearComment_RoundTripsThroughGetComment() {
        final var element = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        rule.setComment("a comment");
        assertThat(rule.getComment()).contains("a comment");
        rule.clearComment();
        assertThat(rule.getComment()).isEmpty();
    }

    @Test
    void test_GetCanonicalURI_WhenMissing_Throws() {
        final var element = compose("""
                enumName: TheEnum
                """);
        final var rule = new YamlValueSetRule(element, owner(Map.of()));
        assertThatIllegalStateException().isThrownBy(rule::getCanonicalURI);
    }

    @Test
    void test_EqualsContract() {
        final var redElement = compose(
                """
                canonicalURI: http://foo.bar/vs
                enumName: Foo
                """);
        final var blackElement = compose(
                """
                canonicalURI: http://boo.far/vs
                enumName: Boo
                """);
        final var redOwner = owner(Map.of());
        final var blackOwner = owner(Map.of("x", "y"));
        EqualsVerifier.forClass(YamlValueSetRule.class)
                .withPrefabValues(MappingNode.class, redElement, blackElement)
                .withPrefabValues(YamlConfiguration.class, redOwner, blackOwner)
                .verify();
    }
}
