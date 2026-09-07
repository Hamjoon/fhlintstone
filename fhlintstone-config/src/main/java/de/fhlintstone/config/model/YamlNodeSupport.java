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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.yaml.snakeyaml.DumperOptions.FlowStyle;
import org.yaml.snakeyaml.DumperOptions.ScalarStyle;
import org.yaml.snakeyaml.comments.CommentLine;
import org.yaml.snakeyaml.comments.CommentType;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.SequenceNode;
import org.yaml.snakeyaml.nodes.Tag;

/**
 * Internal helpers for reading and editing SnakeYAML mapping nodes while preserving comments,
 * following the node-replacement (not mutation) pattern required by {@link ScalarNode}, which has no
 * public setter for its value.
 */
final class YamlNodeSupport {

    private YamlNodeSupport() {}

    /**
     * Finds the entry for {@code key} in {@code mapping}, if present.
     */
    static Optional<NodeTuple> findEntry(MappingNode mapping, String key) {
        return mapping.getValue().stream()
                .filter(tuple -> isKey(tuple.getKeyNode(), key))
                .findFirst();
    }

    /**
     * Returns the raw (not variable-substituted) scalar value stored under {@code key} in {@code
     * mapping}, if present and scalar-valued.
     */
    static Optional<String> getScalarValue(MappingNode mapping, String key) {
        return findEntry(mapping, key)
                .map(NodeTuple::getValueNode)
                .filter(ScalarNode.class::isInstance)
                .map(node -> ((ScalarNode) node).getValue());
    }

    /**
     * Sets the raw scalar value for {@code key} in {@code mapping}, replacing an existing entry's
     * value node (while preserving its comments and anchor) or appending a new entry if {@code key}
     * is not yet present.
     */
    static void setScalarValue(MappingNode mapping, String key, String rawValue) {
        final var tuples = new ArrayList<>(mapping.getValue());
        for (int i = 0; i < tuples.size(); i++) {
            final var tuple = tuples.get(i);
            if (isKey(tuple.getKeyNode(), key)) {
                tuples.set(i, new NodeTuple(tuple.getKeyNode(), replaceScalarValue(tuple.getValueNode(), rawValue)));
                mapping.setValue(tuples);
                return;
            }
        }
        tuples.add(new NodeTuple(newPlainScalar(key), newPlainScalar(rawValue)));
        mapping.setValue(tuples);
    }

    /**
     * Removes the entry for {@code key} from {@code mapping}, if present.
     */
    static void removeEntry(MappingNode mapping, String key) {
        final var tuples = new ArrayList<>(mapping.getValue());
        tuples.removeIf(tuple -> isKey(tuple.getKeyNode(), key));
        mapping.setValue(tuples);
    }

    /**
     * The elements of the sequence named {@code key} directly below {@code parent} (e.g. {@code
     * "packageSources"}, {@code "valueSets"}, {@code "structureDefinitions"}, {@code "nestedClasses"}),
     * or an empty list if the section is absent.
     */
    static List<MappingNode> sequenceElements(MappingNode parent, String key) {
        return sequenceNode(parent, key)
                .map(sequenceNode -> sequenceNode.getValue().stream()
                        .map(MappingNode.class::cast)
                        .toList())
                .orElseGet(List::of);
    }

    /**
     * The sequence node named {@code key} directly below {@code parent}, if present and
     * sequence-valued.
     */
    static Optional<SequenceNode> sequenceNode(MappingNode parent, String key) {
        return findEntry(parent, key)
                .map(NodeTuple::getValueNode)
                .filter(SequenceNode.class::isInstance)
                .map(SequenceNode.class::cast);
    }

    /**
     * Returns the sequence node named {@code key} directly below {@code parent}, creating an empty
     * one (and appending it to {@code parent}) if not yet present.
     */
    static SequenceNode ensureSequenceNode(MappingNode parent, String key) {
        return sequenceNode(parent, key).orElseGet(() -> {
            final var newSequenceNode = new SequenceNode(Tag.SEQ, new ArrayList<>(), FlowStyle.BLOCK);
            final var tuples = new ArrayList<>(parent.getValue());
            tuples.add(new NodeTuple(new ScalarNode(Tag.STR, key, null, null, ScalarStyle.PLAIN), newSequenceNode));
            parent.setValue(tuples);
            return newSequenceNode;
        });
    }

    /**
     * The mapping node named {@code key} directly below {@code parent}, if present and
     * mapping-valued (e.g. {@code "classLevels"} within a {@code logging:} section).
     */
    static Optional<MappingNode> mappingNode(MappingNode parent, String key) {
        return findEntry(parent, key)
                .map(NodeTuple::getValueNode)
                .filter(MappingNode.class::isInstance)
                .map(MappingNode.class::cast);
    }

    /**
     * Returns the mapping node named {@code key} directly below {@code parent}, creating an empty
     * one (and appending it to {@code parent}) if not yet present.
     */
    static MappingNode ensureMappingNode(MappingNode parent, String key) {
        return mappingNode(parent, key).orElseGet(() -> {
            final var newMappingNode = new MappingNode(Tag.MAP, new ArrayList<>(), FlowStyle.BLOCK);
            final var tuples = new ArrayList<>(parent.getValue());
            tuples.add(new NodeTuple(new ScalarNode(Tag.STR, key, null, null, ScalarStyle.PLAIN), newMappingNode));
            parent.setValue(tuples);
            return newMappingNode;
        });
    }

    /**
     * Reads every scalar-to-scalar entry of {@code mapping} into a raw (not variable-substituted)
     * {@code String} map, in document order. Non-scalar entries are ignored.
     */
    static Map<String, String> scalarEntries(MappingNode mapping) {
        final var result = new LinkedHashMap<String, String>();
        for (final var tuple : mapping.getValue()) {
            if (tuple.getKeyNode() instanceof ScalarNode keyNode
                    && tuple.getValueNode() instanceof ScalarNode valueNode) {
                result.put(keyNode.getValue(), valueNode.getValue());
            }
        }
        return result;
    }

    /**
     * Returns the block comment attached to {@code node}, if any, with the leading {@code "# "}
     * stripped and multiple lines joined with {@code "\n"}.
     */
    static Optional<String> getComment(Node node) {
        final var lines = node.getBlockComments();
        if (lines == null || lines.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(
                lines.stream().map(CommentLine::getValue).map(String::strip).collect(Collectors.joining("\n")));
    }

    /**
     * Sets the block comment attached to {@code node}, one {@link CommentLine} per line of {@code
     * comment}.
     */
    static void setComment(Node node, String comment) {
        node.setBlockComments(comment.lines()
                .map(line -> new CommentLine(null, null, " " + line, CommentType.BLOCK))
                .collect(Collectors.toList()));
    }

    /**
     * Removes the block comment attached to {@code node}, if any.
     */
    static void clearComment(Node node) {
        node.setBlockComments(List.of());
    }

    private static Node replaceScalarValue(Node oldValue, String rawValue) {
        final var style = oldValue instanceof ScalarNode scalarNode ? scalarNode.getScalarStyle() : ScalarStyle.PLAIN;
        final var newValue = new ScalarNode(Tag.STR, rawValue, null, null, style);
        newValue.setBlockComments(oldValue.getBlockComments());
        newValue.setInLineComments(oldValue.getInLineComments());
        newValue.setEndComments(oldValue.getEndComments());
        newValue.setAnchor(oldValue.getAnchor());
        return newValue;
    }

    private static ScalarNode newPlainScalar(String value) {
        return new ScalarNode(Tag.STR, value, null, null, ScalarStyle.PLAIN);
    }

    private static boolean isKey(Node keyNode, String key) {
        return keyNode instanceof ScalarNode scalarNode && scalarNode.getValue().equals(key);
    }
}
