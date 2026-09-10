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

import com.google.common.collect.ImmutableSet;
import java.io.StringReader;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.ScalarNode;

@Tag("UnitTest")
class YamlRuleSupportTest {

    private static MappingNode compose(String yaml) {
        final var options = new LoaderOptions();
        options.setProcessComments(true);
        return (MappingNode) new Yaml(options).compose(new StringReader(yaml));
    }

    @Test
    void test_RequiredRaw_WithPresentField_ReturnsValue() {
        final var element = compose("foo: bar\n");
        assertThat(YamlRuleSupport.requiredRaw(element, "foo")).isEqualTo("bar");
    }

    @Test
    void test_RequiredRaw_WithMissingField_Throws() {
        final var element = compose("foo: bar\n");
        assertThatIllegalStateException().isThrownBy(() -> YamlRuleSupport.requiredRaw(element, "missing"));
    }

    @Test
    void test_Resolve_SubstitutesKnownPlaceholder() {
        assertThat(YamlRuleSupport.resolve("${base}/vs", Map.of("base", "http://foo.bar")))
                .isEqualTo("http://foo.bar/vs");
    }

    @Test
    void test_Resolve_LeavesUnknownPlaceholderUntouched() {
        assertThat(YamlRuleSupport.resolve("${unknown}/vs", Map.of())).isEqualTo("${unknown}/vs");
    }

    @Test
    void test_ReverseSubstituteIfEnabled_WhenEnabled_ReplacesKnownValueWithPlaceholder() {
        assertThat(YamlRuleSupport.reverseSubstituteIfEnabled(
                        "http://foo.bar/new", Map.of("base", "http://foo.bar"), true))
                .isEqualTo("${base}/new");
    }

    @Test
    void test_ReverseSubstituteIfEnabled_WhenDisabled_ReturnsValueVerbatim() {
        assertThat(YamlRuleSupport.reverseSubstituteIfEnabled(
                        "http://foo.bar/new", Map.of("base", "http://foo.bar"), false))
                .isEqualTo("http://foo.bar/new");
    }

    @Test
    void test_FirstChildKeyNode_OnEmptyElement_ReturnsElementItself() {
        final var element = compose("{}\n");
        assertThat(YamlRuleSupport.firstChildKeyNode(element)).isSameAs(element);
    }

    @Test
    void test_FirstChildKeyNode_OnNonEmptyElement_ReturnsFirstChildKey() {
        final var element = compose("foo: bar\nbaz: qux\n");
        final var firstChildKeyNode = YamlRuleSupport.firstChildKeyNode(element);
        assertThat(firstChildKeyNode).isInstanceOf(ScalarNode.class);
        assertThat(((ScalarNode) firstChildKeyNode).getValue()).isEqualTo("foo");
    }

    @Test
    void test_ValidateFieldName_WithKnownField_DoesNotThrow() {
        YamlRuleSupport.validateFieldName(ImmutableSet.of("foo"), "ISomeRule", "foo");
    }

    @Test
    void test_ValidateFieldName_WithUnknownField_ThrowsWithInterfaceNameInMessage() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> YamlRuleSupport.validateFieldName(ImmutableSet.of("foo"), "ISomeRule", "bogus"))
                .withMessageContaining("'bogus'")
                .withMessageContaining("ISomeRule");
    }

    @Test
    void test_FindFieldKeyNode_WithMappingNodeParent_WhenFieldPresent_ReturnsKeyNode() {
        final var parent = compose("foo: bar\n");
        assertThat(YamlRuleSupport.findFieldKeyNode(parent, "foo")).isPresent();
    }

    @Test
    void test_FindFieldKeyNode_WithMappingNodeParent_WhenFieldAbsent_IsEmpty() {
        final var parent = compose("foo: bar\n");
        assertThat(YamlRuleSupport.findFieldKeyNode(parent, "missing")).isEmpty();
    }

    @Test
    void test_FindFieldKeyNode_WithOptionalParentAbsent_IsEmpty() {
        assertThat(YamlRuleSupport.findFieldKeyNode(Optional.<MappingNode>empty(), "foo"))
                .isEmpty();
    }

    @Test
    void test_FindFieldKeyNode_WithOptionalParentPresent_DelegatesToMappingNodeOverload() {
        final var parent = compose("foo: bar\n");
        assertThat(YamlRuleSupport.findFieldKeyNode(Optional.of(parent), "foo")).isPresent();
        assertThat(YamlRuleSupport.findFieldKeyNode(Optional.of(parent), "missing"))
                .isEmpty();
    }

    @Test
    void test_RequireFieldKeyNode_WithMappingNodeParent_WhenFieldPresent_ReturnsKeyNode() {
        final var parent = compose("foo: bar\n");
        assertThat(YamlRuleSupport.requireFieldKeyNode(parent, "foo")).isNotNull();
    }

    @Test
    void test_RequireFieldKeyNode_WithMappingNodeParent_WhenFieldAbsent_Throws() {
        final var parent = compose("foo: bar\n");
        assertThatIllegalStateException().isThrownBy(() -> YamlRuleSupport.requireFieldKeyNode(parent, "missing"));
    }

    @Test
    void test_RequireFieldKeyNode_WithOptionalParentAbsent_Throws() {
        assertThatIllegalStateException()
                .isThrownBy(() -> YamlRuleSupport.requireFieldKeyNode(Optional.<MappingNode>empty(), "foo"));
    }

    @Test
    void test_RequireFieldKeyNode_WithOptionalParentPresent_DelegatesToMappingNodeOverload() {
        final var parent = compose("foo: bar\n");
        assertThat(YamlRuleSupport.requireFieldKeyNode(Optional.of(parent), "foo"))
                .isNotNull();
    }
}
