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

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.config.api.ISourceFHIRPackage;
import de.fhlintstone.config.api.IStructureDefinitionRule;
import de.fhlintstone.config.api.IValueSetRule;
import de.fhlintstone.config.edit.IMutableConfiguration;
import de.fhlintstone.config.edit.IMutableLoggingConfig;
import de.fhlintstone.config.edit.IMutableSourceFHIRPackage;
import de.fhlintstone.config.edit.IMutableStructureDefinitionRule;
import de.fhlintstone.config.edit.IMutableValueSetRule;
import de.fhlintstone.config.io.VariableSubstitutor;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import lombok.EqualsAndHashCode;
import org.yaml.snakeyaml.DumperOptions.FlowStyle;
import org.yaml.snakeyaml.DumperOptions.ScalarStyle;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.Tag;

/**
 * SnakeYAML-backed implementation of {@link IMutableConfiguration}, wrapping the root document node
 * plus its {@code configuration:} and (if present) {@code variables:} children.
 */
// doNotUseGetters: getTransientVariables()/getPersistedVariables() wrap the raw fields in
// ImmutableMap.copyOf(...)/substitution, which EqualsVerifier's null-safety check can't handle when
// called through equals()/hashCode().
@EqualsAndHashCode(onlyExplicitlyIncluded = true, doNotUseGetters = true)
public final class YamlConfiguration implements IMutableConfiguration {

    private static final ImmutableSet<String> FIELD_NAMES = ImmutableSet.of(
            "fhirVersion",
            "outputPath",
            "defaultNamespace",
            "packageSources",
            "valueSets",
            "structureDefinitions",
            "variables");

    private static final ImmutableSet<String> SUBSTITUTABLE_FIELD_NAMES =
            ImmutableSet.of("fhirVersion", "outputPath", "defaultNamespace");

    @EqualsAndHashCode.Include
    private final MappingNode rootNode;

    private final Node configurationKeyNode;
    private final MappingNode configurationNode;
    private MappingNode variablesNode;
    private MappingNode loggingNode;

    @EqualsAndHashCode.Include
    private final Map<String, String> transientVariables;

    @EqualsAndHashCode.Include
    private boolean reverseSubstitutionEnabled = true;

    /**
     * Wraps an already validated root document node.
     *
     * @param rootNode the root mapping node of the whole document
     * @param configurationKeyNode the key node of the {@code configuration:} entry in {@code
     *     rootNode}
     * @param configurationNode the value node of the {@code configuration:} entry
     * @param variablesNode the value node of the {@code variables:} entry, or {@code null} if the
     *     document has no such section
     * @param loggingNode the value node of the {@code logging:} entry, or {@code null} if the
     *     document has no such section
     * @param transientVariables externally supplied variables, never persisted
     */
    public YamlConfiguration(
            MappingNode rootNode,
            Node configurationKeyNode,
            MappingNode configurationNode,
            MappingNode variablesNode,
            MappingNode loggingNode,
            Map<String, String> transientVariables) {
        this.rootNode = rootNode;
        this.configurationKeyNode = configurationKeyNode;
        this.configurationNode = configurationNode;
        this.variablesNode = variablesNode;
        this.loggingNode = loggingNode;
        this.transientVariables = new LinkedHashMap<>(transientVariables);
    }

    /**
     * The root document node, used by {@code ConfigurationRepository.save(...)} to re-serialize this
     * configuration with all comments and untouched sections intact.
     *
     * @return the root mapping node
     */
    public MappingNode getRootNode() {
        return this.rootNode;
    }

    @Override
    public FhirVersionEnum getFhirVersion() {
        return FhirVersionEnum.valueOf(resolve(requiredRaw("fhirVersion")));
    }

    @Override
    public void setFhirVersion(FhirVersionEnum value) {
        YamlNodeSupport.setScalarValue(this.configurationNode, "fhirVersion", reverseSubstituteIfEnabled(value.name()));
    }

    @Override
    public String getOutputPath() {
        return resolve(requiredRaw("outputPath"));
    }

    @Override
    public void setOutputPath(String value) {
        YamlNodeSupport.setScalarValue(this.configurationNode, "outputPath", reverseSubstituteIfEnabled(value));
    }

    @Override
    public Optional<String> getDefaultNamespace() {
        return YamlNodeSupport.getScalarValue(this.configurationNode, "defaultNamespace")
                .map(this::resolve);
    }

    @Override
    public void setDefaultNamespace(String value) {
        YamlNodeSupport.setScalarValue(this.configurationNode, "defaultNamespace", reverseSubstituteIfEnabled(value));
    }

    @Override
    public void clearDefaultNamespace() {
        YamlNodeSupport.removeEntry(this.configurationNode, "defaultNamespace");
    }

    @Override
    public ImmutableList<ISourceFHIRPackage> getPackageSources() {
        return ImmutableList.copyOf(getMutablePackageSources());
    }

    @Override
    public ImmutableList<IMutableSourceFHIRPackage> getMutablePackageSources() {
        return YamlNodeSupport.sequenceElements(this.configurationNode, "packageSources").stream()
                .map(elementNode -> new YamlSourceFHIRPackage(elementNode, this))
                .collect(ImmutableList.toImmutableList());
    }

    @Override
    public IMutableSourceFHIRPackage addPackageSource() {
        final var elementNode = new MappingNode(Tag.MAP, new ArrayList<>(), FlowStyle.BLOCK);
        // SequenceNode has no setValue(...) (unlike MappingNode) - its getValue() list is mutable
        // and must be edited in place instead of being replaced.
        YamlNodeSupport.ensureSequenceNode(this.configurationNode, "packageSources")
                .getValue()
                .add(elementNode);
        return new YamlSourceFHIRPackage(elementNode, this);
    }

    @Override
    public void removePackageSource(ISourceFHIRPackage value) {
        YamlNodeSupport.sequenceNode(this.configurationNode, "packageSources").ifPresent(node -> node.getValue()
                .removeIf(element -> new YamlSourceFHIRPackage((MappingNode) element, this).equals(value)));
    }

    @Override
    public void clearPackageSources() {
        YamlNodeSupport.sequenceNode(this.configurationNode, "packageSources")
                .ifPresent(node -> node.getValue().clear());
    }

    @Override
    public IMutableSourceFHIRPackage toMutable(ISourceFHIRPackage value) {
        return getMutablePackageSources().stream()
                .filter(candidate -> candidate.equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "The given package source is not part of this configuration's object graph."));
    }

    @Override
    public ImmutableList<IValueSetRule> getValueSets() {
        return ImmutableList.copyOf(getMutableValueSets());
    }

    @Override
    public ImmutableList<IMutableValueSetRule> getMutableValueSets() {
        return YamlNodeSupport.sequenceElements(this.configurationNode, "valueSets").stream()
                .map(elementNode -> new YamlValueSetRule(elementNode, this))
                .collect(ImmutableList.toImmutableList());
    }

    @Override
    public IMutableValueSetRule addValueSet() {
        final var elementNode = new MappingNode(Tag.MAP, new ArrayList<>(), FlowStyle.BLOCK);
        YamlNodeSupport.ensureSequenceNode(this.configurationNode, "valueSets")
                .getValue()
                .add(elementNode);
        return new YamlValueSetRule(elementNode, this);
    }

    @Override
    public void removeValueSet(IValueSetRule value) {
        YamlNodeSupport.sequenceNode(this.configurationNode, "valueSets").ifPresent(node -> node.getValue()
                .removeIf(element -> new YamlValueSetRule((MappingNode) element, this).equals(value)));
    }

    @Override
    public void clearValueSets() {
        YamlNodeSupport.sequenceNode(this.configurationNode, "valueSets")
                .ifPresent(node -> node.getValue().clear());
    }

    @Override
    public IMutableValueSetRule toMutable(IValueSetRule value) {
        return getMutableValueSets().stream()
                .filter(candidate -> candidate.equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "The given ValueSet rule is not part of this configuration's object graph."));
    }

    @Override
    public ImmutableList<IStructureDefinitionRule> getStructureDefinitions() {
        return ImmutableList.copyOf(getMutableStructureDefinitions());
    }

    @Override
    public ImmutableList<IMutableStructureDefinitionRule> getMutableStructureDefinitions() {
        return YamlNodeSupport.sequenceElements(this.configurationNode, "structureDefinitions").stream()
                .map(elementNode -> new YamlStructureDefinitionRule(elementNode, this))
                .collect(ImmutableList.toImmutableList());
    }

    @Override
    public IMutableStructureDefinitionRule addStructureDefinition() {
        final var elementNode = new MappingNode(Tag.MAP, new ArrayList<>(), FlowStyle.BLOCK);
        YamlNodeSupport.ensureSequenceNode(this.configurationNode, "structureDefinitions")
                .getValue()
                .add(elementNode);
        return new YamlStructureDefinitionRule(elementNode, this);
    }

    @Override
    public void removeStructureDefinition(IStructureDefinitionRule value) {
        YamlNodeSupport.sequenceNode(this.configurationNode, "structureDefinitions")
                .ifPresent(node -> node.getValue()
                        .removeIf(
                                element -> new YamlStructureDefinitionRule((MappingNode) element, this).equals(value)));
    }

    @Override
    public void clearStructureDefinitions() {
        YamlNodeSupport.sequenceNode(this.configurationNode, "structureDefinitions")
                .ifPresent(node -> node.getValue().clear());
    }

    @Override
    public IMutableStructureDefinitionRule toMutable(IStructureDefinitionRule value) {
        return getMutableStructureDefinitions().stream()
                .filter(candidate -> candidate.equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "The given StructureDefinition rule is not part of this configuration's object graph."));
    }

    @Override
    public IMutableLoggingConfig getLoggingConfig() {
        return new YamlLoggingConfig(this);
    }

    @Override
    public ImmutableMap<String, String> getVariables() {
        final var effective = new LinkedHashMap<>(getPersistedVariables());
        effective.putAll(this.transientVariables);
        return ImmutableMap.copyOf(effective);
    }

    @Override
    public ImmutableMap<String, String> getPersistedVariables() {
        final var resolved = new LinkedHashMap<String, String>();
        readPersistedVariablesRaw()
                .forEach((key, value) ->
                        resolved.put(key, VariableSubstitutor.substitute(value, this.transientVariables)));
        return ImmutableMap.copyOf(resolved);
    }

    @Override
    public void setPersistedVariable(String key, String value) {
        YamlNodeSupport.setScalarValue(ensureVariablesNode(), key, reverseSubstituteAgainstTransientIfEnabled(value));
    }

    @Override
    public void removePersistedVariable(String key) {
        if (this.variablesNode != null) {
            YamlNodeSupport.removeEntry(this.variablesNode, key);
        }
    }

    @Override
    public void clearPersistedVariables() {
        if (this.variablesNode != null) {
            this.variablesNode.setValue(new ArrayList<>());
        }
    }

    @Override
    public ImmutableMap<String, String> getTransientVariables() {
        return ImmutableMap.copyOf(this.transientVariables);
    }

    @Override
    public void setTransientVariable(String key, String value) {
        this.transientVariables.put(key, value);
    }

    @Override
    public void removeTransientVariable(String key) {
        this.transientVariables.remove(key);
    }

    @Override
    public void clearTransientVariables() {
        this.transientVariables.clear();
    }

    @Override
    public void setReverseSubstitutionEnabled(boolean value) {
        this.reverseSubstitutionEnabled = value;
    }

    @Override
    public boolean isReverseSubstitutionEnabled() {
        return this.reverseSubstitutionEnabled;
    }

    @Override
    public Optional<String> getComment() {
        return YamlNodeSupport.getComment(this.configurationKeyNode);
    }

    @Override
    public void setComment(String comment) {
        YamlNodeSupport.setComment(this.configurationKeyNode, comment);
    }

    @Override
    public void clearComment() {
        YamlNodeSupport.clearComment(this.configurationKeyNode);
    }

    @Override
    public Optional<String> getFieldComment(String fieldName) {
        validateFieldName(fieldName);
        return findFieldKeyNode(fieldName).flatMap(YamlNodeSupport::getComment);
    }

    @Override
    public void setFieldComment(String fieldName, String comment) {
        validateFieldName(fieldName);
        YamlNodeSupport.setComment(requireFieldKeyNode(fieldName), comment);
    }

    @Override
    public void clearFieldComment(String fieldName) {
        validateFieldName(fieldName);
        findFieldKeyNode(fieldName).ifPresent(YamlNodeSupport::clearComment);
    }

    @Override
    public Optional<String> getRawValue(String fieldName) {
        if (!SUBSTITUTABLE_FIELD_NAMES.contains(fieldName)) {
            throw new IllegalArgumentException(
                    "'%s' is not a substitutable scalar field of IConfiguration".formatted(fieldName));
        }
        return YamlNodeSupport.getScalarValue(this.configurationNode, fieldName);
    }

    private String requiredRaw(String field) {
        return YamlNodeSupport.getScalarValue(this.configurationNode, field)
                .orElseThrow(() -> new IllegalStateException(
                        "'%s' is required and should have been validated when this configuration was loaded."
                                .formatted(field)));
    }

    private String resolve(String raw) {
        return VariableSubstitutor.substitute(raw, getVariables());
    }

    private String reverseSubstituteIfEnabled(String resolvedValue) {
        return this.reverseSubstitutionEnabled
                ? VariableSubstitutor.reverseSubstitute(resolvedValue, getVariables())
                : resolvedValue;
    }

    private String reverseSubstituteAgainstTransientIfEnabled(String resolvedValue) {
        return this.reverseSubstitutionEnabled
                ? VariableSubstitutor.reverseSubstitute(resolvedValue, this.transientVariables)
                : resolvedValue;
    }

    private Map<String, String> readPersistedVariablesRaw() {
        return this.variablesNode == null ? Map.of() : YamlNodeSupport.scalarEntries(this.variablesNode);
    }

    private MappingNode ensureVariablesNode() {
        if (this.variablesNode == null) {
            this.variablesNode = new MappingNode(Tag.MAP, new ArrayList<>(), FlowStyle.BLOCK);
            final var tuples = new ArrayList<>(this.rootNode.getValue());
            tuples.add(new NodeTuple(
                    new ScalarNode(Tag.STR, "variables", null, null, ScalarStyle.PLAIN), this.variablesNode));
            this.rootNode.setValue(tuples);
        }
        return this.variablesNode;
    }

    /**
     * The value node of the {@code logging:} entry, if the document has one.
     */
    Optional<MappingNode> loggingNode() {
        return Optional.ofNullable(this.loggingNode);
    }

    /**
     * Returns the value node of the {@code logging:} entry, creating an empty section (and
     * appending it to the root document) if not yet present.
     */
    MappingNode ensureLoggingNode() {
        if (this.loggingNode == null) {
            this.loggingNode = YamlNodeSupport.ensureMappingNode(this.rootNode, "logging");
        }
        return this.loggingNode;
    }

    /**
     * The key node of the {@code logging:} entry, if the document has one.
     */
    Optional<Node> loggingKeyNode() {
        return YamlNodeSupport.findEntry(this.rootNode, "logging").map(NodeTuple::getKeyNode);
    }

    /**
     * Returns the key node of the {@code logging:} entry, creating an empty section if not yet
     * present.
     */
    Node ensureLoggingKeyNode() {
        ensureLoggingNode();
        return loggingKeyNode().orElseThrow();
    }

    private void validateFieldName(String fieldName) {
        if (!FIELD_NAMES.contains(fieldName)) {
            throw new IllegalArgumentException("'%s' is not a field of IConfiguration".formatted(fieldName));
        }
    }

    private MappingNode fieldParent(String fieldName) {
        return "variables".equals(fieldName) ? this.rootNode : this.configurationNode;
    }

    private Optional<Node> findFieldKeyNode(String fieldName) {
        return YamlNodeSupport.findEntry(fieldParent(fieldName), fieldName).map(NodeTuple::getKeyNode);
    }

    private Node requireFieldKeyNode(String fieldName) {
        return findFieldKeyNode(fieldName)
                .orElseThrow(() -> new IllegalStateException(
                        "Field '%s' is not currently set; cannot attach a comment to it.".formatted(fieldName)));
    }
}
