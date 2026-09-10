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

import com.google.common.collect.ImmutableSet;
import de.fhlintstone.config.io.VariableSubstitutor;
import java.util.Map;
import java.util.Optional;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;

/**
 * Shared helpers for the {@code config.model} classes wrapping a single YAML mapping node - a
 * sequence element (a {@code valueSets:}/{@code structureDefinitions:}/{@code nestedClasses:}/{@code
 * packageSources:} entry) or a root-level section ({@code configuration:}/{@code logging:}):
 * required-field access, variable substitution, and field-name-validated comment lookup. Generic
 * node mechanics with no such domain knowledge (reading/writing scalars, sequences, comments) live in
 * {@link YamlNodeSupport} instead.
 */
final class YamlRuleSupport {

    private YamlRuleSupport() {}

    /**
     * Returns the raw scalar value stored under {@code fieldName} in {@code elementNode}.
     *
     * @throws IllegalStateException if {@code fieldName} is not present - a required field missing at
     *     this point indicates either a validation gap in {@code ConfigurationRepository.load(...)}
     *     or a field read via the edit API before ever being set
     */
    static String requiredRaw(MappingNode elementNode, String fieldName) {
        return YamlNodeSupport.getScalarValue(elementNode, fieldName)
                .orElseThrow(() -> new IllegalStateException(
                        "'%s' is required and should have been validated when this configuration was loaded, or set via the edit API before being read."
                                .formatted(fieldName)));
    }

    /**
     * Forward-substitutes {@code raw} against {@code variables} (see {@link
     * VariableSubstitutor#substitute(String, Map)}).
     */
    static String resolve(String raw, Map<String, String> variables) {
        return VariableSubstitutor.substitute(raw, variables);
    }

    /**
     * Reverse-substitutes {@code resolvedValue} against {@code variables} if {@code
     * reverseSubstitutionEnabled}, otherwise returns it unchanged.
     */
    static String reverseSubstituteIfEnabled(
            String resolvedValue, Map<String, String> variables, boolean reverseSubstitutionEnabled) {
        return reverseSubstitutionEnabled
                ? VariableSubstitutor.reverseSubstitute(resolvedValue, variables)
                : resolvedValue;
    }

    /**
     * A comment written immediately before {@code elementNode} in a YAML sequence attaches to that
     * mapping's first child node, not to the mapping node itself.
     */
    static Node firstChildKeyNode(MappingNode elementNode) {
        return elementNode.getValue().isEmpty()
                ? elementNode
                : elementNode.getValue().get(0).getKeyNode();
    }

    /**
     * @throws IllegalArgumentException if {@code fieldName} is not one of {@code fieldNames}
     */
    static void validateFieldName(ImmutableSet<String> fieldNames, String interfaceSimpleName, String fieldName) {
        if (!fieldNames.contains(fieldName)) {
            throw new IllegalArgumentException("'%s' is not a field of %s".formatted(fieldName, interfaceSimpleName));
        }
    }

    /**
     * The key node of the entry named {@code fieldName} directly below {@code parent}, if present.
     */
    static Optional<Node> findFieldKeyNode(MappingNode parent, String fieldName) {
        return YamlNodeSupport.findEntry(parent, fieldName).map(NodeTuple::getKeyNode);
    }

    /**
     * As {@link #findFieldKeyNode(MappingNode, String)}, for a parent section that may not exist yet
     * (e.g. a lazily created {@code logging:} document section).
     */
    static Optional<Node> findFieldKeyNode(Optional<MappingNode> parent, String fieldName) {
        return parent.flatMap(node -> findFieldKeyNode(node, fieldName));
    }

    /**
     * @throws IllegalStateException if {@code fieldName} is not currently set on {@code parent}
     */
    static Node requireFieldKeyNode(MappingNode parent, String fieldName) {
        return findFieldKeyNode(parent, fieldName)
                .orElseThrow(() -> new IllegalStateException(
                        "Field '%s' is not currently set; cannot attach a comment to it.".formatted(fieldName)));
    }

    /**
     * As {@link #requireFieldKeyNode(MappingNode, String)}, for a parent section that may not exist
     * yet.
     */
    static Node requireFieldKeyNode(Optional<MappingNode> parent, String fieldName) {
        return findFieldKeyNode(parent, fieldName)
                .orElseThrow(() -> new IllegalStateException(
                        "Field '%s' is not currently set; cannot attach a comment to it.".formatted(fieldName)));
    }
}
