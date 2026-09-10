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

import java.io.StringReader;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.DumperOptions.ScalarStyle;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;

@Tag("UnitTest")
class YamlNodeSupportTest {

    private static MappingNode compose(String yaml) {
        final var options = new LoaderOptions();
        options.setProcessComments(true);
        return (MappingNode) new Yaml(options).compose(new StringReader(yaml));
    }

    @Test
    void test_FindEntry_WithExistingKey_ReturnsTuple() {
        final var mapping = compose("""
                foo: bar
                """);
        assertThat(YamlNodeSupport.findEntry(mapping, "foo"))
                .isPresent()
                .get()
                .extracting(tuple -> ((ScalarNode) tuple.getValueNode()).getValue())
                .isEqualTo("bar");
    }

    @Test
    void test_FindEntry_WithMissingKey_ReturnsEmpty() {
        final var mapping = compose("""
                foo: bar
                """);
        assertThat(YamlNodeSupport.findEntry(mapping, "bogus")).isEmpty();
    }

    @Test
    void test_FindEntry_IgnoresNonScalarKeyedEntry() {
        // YAML's explicit "? ... : ..." syntax allows a non-scalar (here: sequence) key, which this
        // application never writes itself but must not choke on when reading a hand-edited document.
        final var mapping = compose(
                """
                ? [a, b]
                : bar
                foo: baz
                """);
        assertThat(YamlNodeSupport.findEntry(mapping, "foo")).isPresent();
    }

    @Test
    void test_GetScalarValue_WithExistingScalarKey_ReturnsValue() {
        final var mapping = compose("""
                foo: bar
                """);
        assertThat(YamlNodeSupport.getScalarValue(mapping, "foo")).contains("bar");
    }

    @Test
    void test_GetScalarValue_WithMissingKey_ReturnsEmpty() {
        final var mapping = compose("""
                foo: bar
                """);
        assertThat(YamlNodeSupport.getScalarValue(mapping, "bogus")).isEmpty();
    }

    @Test
    void test_GetScalarValue_WithNonScalarValue_ReturnsEmpty() {
        final var mapping =
                compose("""
                foo:
                  - one
                  - two
                """);
        assertThat(YamlNodeSupport.getScalarValue(mapping, "foo")).isEmpty();
    }

    @Test
    void test_SetScalarValue_WithExistingKey_ReplacesValueAndPreservesComments() {
        final var mapping =
                compose("""
                # a comment
                foo: bar # inline
                """);
        YamlNodeSupport.setScalarValue(mapping, "foo", "baz");
        assertThat(YamlNodeSupport.getScalarValue(mapping, "foo")).contains("baz");
        final var valueNode =
                YamlNodeSupport.findEntry(mapping, "foo").orElseThrow().getValueNode();
        assertThat(valueNode.getInLineComments()).isNotEmpty();
        final var keyNode =
                YamlNodeSupport.findEntry(mapping, "foo").orElseThrow().getKeyNode();
        assertThat(YamlNodeSupport.getComment(keyNode)).contains("a comment");
    }

    @Test
    void test_SetScalarValue_OverwritingNonScalarValue_UsesPlainStyle() {
        final var mapping =
                compose("""
                foo:
                  - one
                  - two
                """);
        YamlNodeSupport.setScalarValue(mapping, "foo", "bar");
        assertThat(YamlNodeSupport.getScalarValue(mapping, "foo")).contains("bar");
        final var valueNode = (ScalarNode)
                YamlNodeSupport.findEntry(mapping, "foo").orElseThrow().getValueNode();
        assertThat(valueNode.getScalarStyle()).isEqualTo(ScalarStyle.PLAIN);
    }

    @Test
    void test_SetScalarValue_WithMissingKey_AppendsNewEntry() {
        final var mapping = compose("""
                foo: bar
                """);
        YamlNodeSupport.setScalarValue(mapping, "newKey", "newValue");
        assertThat(YamlNodeSupport.getScalarValue(mapping, "foo")).contains("bar");
        assertThat(YamlNodeSupport.getScalarValue(mapping, "newKey")).contains("newValue");
    }

    @Test
    void test_RemoveEntry_WithExistingKey_RemovesIt() {
        final var mapping = compose("""
                foo: bar
                baz: qux
                """);
        YamlNodeSupport.removeEntry(mapping, "foo");
        assertThat(YamlNodeSupport.findEntry(mapping, "foo")).isEmpty();
        assertThat(YamlNodeSupport.getScalarValue(mapping, "baz")).contains("qux");
    }

    @Test
    void test_RemoveEntry_WithMissingKey_IsNoOp() {
        final var mapping = compose("""
                foo: bar
                """);
        YamlNodeSupport.removeEntry(mapping, "bogus");
        assertThat(YamlNodeSupport.getScalarValue(mapping, "foo")).contains("bar");
    }

    @Test
    void test_GetComment_WithNoComment_ReturnsEmpty() {
        final var mapping = compose("""
                foo: bar
                """);
        assertThat(YamlNodeSupport.getComment(
                        YamlNodeSupport.findEntry(mapping, "foo").orElseThrow().getKeyNode()))
                .isEmpty();
    }

    @Test
    void test_GetComment_OnFreshlyCreatedNode_ReturnsEmpty() {
        // A node built programmatically (not loaded from a document) never had setBlockComments(...)
        // called, so getBlockComments() is null rather than an empty list - a distinct code path from
        // a parsed, comment-free node (which SnakeYAML gives an empty, non-null list).
        final var node = new ScalarNode(org.yaml.snakeyaml.nodes.Tag.STR, "value", null, null, ScalarStyle.PLAIN);
        assertThat(YamlNodeSupport.getComment(node)).isEmpty();
    }

    @Test
    void test_GetComment_WithMultipleCommentLines_JoinsWithNewline() {
        final var mapping = compose(
                """
                # line one
                # line two
                foo: bar
                """);
        final var keyNode =
                YamlNodeSupport.findEntry(mapping, "foo").orElseThrow().getKeyNode();
        assertThat(YamlNodeSupport.getComment(keyNode)).contains("line one\nline two");
    }

    @Test
    void test_SetComment_WithMultilineText_RoundTripsThroughGetComment() {
        final var mapping = compose("""
                foo: bar
                """);
        final var keyNode =
                YamlNodeSupport.findEntry(mapping, "foo").orElseThrow().getKeyNode();
        YamlNodeSupport.setComment(keyNode, "line one\nline two");
        assertThat(keyNode.getBlockComments()).hasSize(2);
        assertThat(YamlNodeSupport.getComment(keyNode)).contains("line one\nline two");
    }

    @Test
    void test_ClearComment_RemovesExistingComment() {
        final var mapping = compose("""
                # a comment
                foo: bar
                """);
        final var keyNode =
                YamlNodeSupport.findEntry(mapping, "foo").orElseThrow().getKeyNode();
        YamlNodeSupport.clearComment(keyNode);
        assertThat(YamlNodeSupport.getComment(keyNode)).isEmpty();
    }

    @Test
    void test_SetScalarValue_ThenRemoveEntry_LeavesOtherEntriesInOrder() {
        final var mapping =
                compose("""
                a: 1
                b: 2
                c: 3
                """);
        YamlNodeSupport.setScalarValue(mapping, "b", "22");
        YamlNodeSupport.removeEntry(mapping, "a");
        assertThat(mapping.getValue())
                .extracting(NodeTuple::getKeyNode)
                .extracting(node -> ((ScalarNode) node).getValue())
                .containsExactly("b", "c");
        assertThat(YamlNodeSupport.getScalarValue(mapping, "b")).contains("22");
    }

    @Test
    void test_MappingNode_WithExistingMappingValue_ReturnsIt() {
        final var mapping = compose("""
                foo:
                  bar: baz
                """);
        assertThat(YamlNodeSupport.mappingNode(mapping, "foo"))
                .isPresent()
                .get()
                .extracting(node -> YamlNodeSupport.getScalarValue(node, "bar"))
                .isEqualTo(Optional.of("baz"));
    }

    @Test
    void test_MappingNode_WithMissingKey_ReturnsEmpty() {
        final var mapping = compose("""
                foo: bar
                """);
        assertThat(YamlNodeSupport.mappingNode(mapping, "bogus")).isEmpty();
    }

    @Test
    void test_MappingNode_WithNonMappingValue_ReturnsEmpty() {
        final var mapping = compose("""
                foo: bar
                """);
        assertThat(YamlNodeSupport.mappingNode(mapping, "foo")).isEmpty();
    }

    @Test
    void test_EnsureMappingNode_WithExistingMappingValue_ReturnsItUnchanged() {
        final var mapping = compose("""
                foo:
                  bar: baz
                """);
        final var existing = YamlNodeSupport.mappingNode(mapping, "foo").orElseThrow();
        assertThat(YamlNodeSupport.ensureMappingNode(mapping, "foo")).isSameAs(existing);
    }

    @Test
    void test_EnsureMappingNode_WithMissingKey_CreatesEmptyMappingAndAppendsIt() {
        final var mapping = compose("""
                foo: bar
                """);
        final var created = YamlNodeSupport.ensureMappingNode(mapping, "newSection");
        assertThat(created.getValue()).isEmpty();
        assertThat(YamlNodeSupport.mappingNode(mapping, "newSection")).contains(created);
        assertThat(YamlNodeSupport.getScalarValue(mapping, "foo")).contains("bar");
    }

    @Test
    void test_EnsureMappingNode_CalledTwice_ReturnsSameInstance() {
        final var mapping = compose("""
                foo: bar
                """);
        final var first = YamlNodeSupport.ensureMappingNode(mapping, "newSection");
        final var second = YamlNodeSupport.ensureMappingNode(mapping, "newSection");
        assertThat(second).isSameAs(first);
    }

    @Test
    void test_ScalarEntries_ReadsAllScalarToScalarEntriesInOrder() {
        final var mapping =
                compose("""
                a: one
                b: two
                c: three
                """);
        assertThat(YamlNodeSupport.scalarEntries(mapping))
                .containsExactly(Map.entry("a", "one"), Map.entry("b", "two"), Map.entry("c", "three"));
    }

    @Test
    void test_ScalarEntries_WithEmptyMapping_ReturnsEmptyMap() {
        final var mapping = compose("{}\n");
        assertThat(YamlNodeSupport.scalarEntries(mapping)).isEmpty();
    }

    @Test
    void test_ScalarEntries_IgnoresNonScalarValuedEntries() {
        final var mapping = compose(
                """
                a: one
                b:
                  - nested
                  - list
                c: three
                """);
        assertThat(YamlNodeSupport.scalarEntries(mapping))
                .containsExactly(Map.entry("a", "one"), Map.entry("c", "three"))
                .doesNotContainKey("b");
    }

    @Test
    void test_ScalarEntries_IgnoresNonScalarKeyedEntry() {
        final var mapping = compose(
                """
                ? [a, b]
                : bar
                foo: baz
                """);
        assertThat(YamlNodeSupport.scalarEntries(mapping)).containsExactly(Map.entry("foo", "baz"));
    }
}
