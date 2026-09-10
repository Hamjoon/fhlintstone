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

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.config.api.INestedClassRule;
import de.fhlintstone.config.api.StructureClassInstantiation;
import de.fhlintstone.config.edit.IMutableNestedClassRule;
import de.fhlintstone.config.edit.IMutableStructureDefinitionRule;
import java.net.URI;
import java.util.Optional;
import lombok.EqualsAndHashCode;
import org.yaml.snakeyaml.DumperOptions.FlowStyle;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Tag;

/**
 * SnakeYAML-backed implementation of {@link IMutableStructureDefinitionRule}, wrapping a single
 * element of the {@code structureDefinitions:} sequence.
 */
@EqualsAndHashCode
final class YamlStructureDefinitionRule implements IMutableStructureDefinitionRule {

    private static final ImmutableSet<String> FIELD_NAMES = ImmutableSet.of(
            "canonicalURI", "targetNamespace", "className", "instantiation", "useVersion", "nestedClasses");

    private final MappingNode elementNode;
    private final YamlConfiguration owner;

    YamlStructureDefinitionRule(MappingNode elementNode, YamlConfiguration owner) {
        this.elementNode = elementNode;
        this.owner = owner;
    }

    @Override
    public URI getCanonicalURI() {
        return URI.create(resolve(YamlRuleSupport.requiredRaw(this.elementNode, "canonicalURI")));
    }

    @Override
    public void setCanonicalURI(URI value) {
        YamlNodeSupport.setScalarValue(this.elementNode, "canonicalURI", reverseSubstituteIfEnabled(value.toString()));
    }

    @Override
    public Optional<String> getTargetNamespace() {
        return YamlNodeSupport.getScalarValue(this.elementNode, "targetNamespace")
                .map(this::resolve);
    }

    @Override
    public void setTargetNamespace(String value) {
        YamlNodeSupport.setScalarValue(this.elementNode, "targetNamespace", reverseSubstituteIfEnabled(value));
    }

    @Override
    public void clearTargetNamespace() {
        YamlNodeSupport.removeEntry(this.elementNode, "targetNamespace");
    }

    @Override
    public String getClassName() {
        return resolve(YamlRuleSupport.requiredRaw(this.elementNode, "className"));
    }

    @Override
    public void setClassName(String value) {
        YamlNodeSupport.setScalarValue(this.elementNode, "className", reverseSubstituteIfEnabled(value));
    }

    @Override
    public StructureClassInstantiation getInstantiation() {
        return YamlNodeSupport.getScalarValue(this.elementNode, "instantiation")
                .map(this::resolve)
                .map(StructureClassInstantiation::fromString)
                .orElse(StructureClassInstantiation.DEFAULT);
    }

    @Override
    public void setInstantiation(StructureClassInstantiation value) {
        YamlNodeSupport.setScalarValue(
                this.elementNode,
                "instantiation",
                reverseSubstituteIfEnabled(value.name().toLowerCase()));
    }

    @Override
    public boolean useVersion() {
        return YamlNodeSupport.getScalarValue(this.elementNode, "useVersion")
                .map(this::resolve)
                .map(Boolean::parseBoolean)
                .orElse(false);
    }

    @Override
    public void setUseVersion(boolean value) {
        YamlNodeSupport.setScalarValue(this.elementNode, "useVersion", String.valueOf(value));
    }

    @Override
    public ImmutableList<INestedClassRule> getNestedClasses() {
        return ImmutableList.copyOf(getMutableNestedClasses());
    }

    @Override
    public ImmutableList<IMutableNestedClassRule> getMutableNestedClasses() {
        return YamlNodeSupport.sequenceElements(this.elementNode, "nestedClasses").stream()
                .map(node -> new YamlNestedClassRule(node, this.owner))
                .collect(ImmutableList.toImmutableList());
    }

    @Override
    public IMutableNestedClassRule addNestedClass() {
        final var newElementNode = new MappingNode(Tag.MAP, new java.util.ArrayList<>(), FlowStyle.BLOCK);
        YamlNodeSupport.ensureSequenceNode(this.elementNode, "nestedClasses")
                .getValue()
                .add(newElementNode);
        return new YamlNestedClassRule(newElementNode, this.owner);
    }

    @Override
    public void removeNestedClass(INestedClassRule value) {
        YamlNodeSupport.sequenceNode(this.elementNode, "nestedClasses").ifPresent(sequenceNode -> sequenceNode
                .getValue()
                .removeIf(node -> new YamlNestedClassRule((MappingNode) node, this.owner).equals(value)));
    }

    @Override
    public void clearNestedClasses() {
        YamlNodeSupport.sequenceNode(this.elementNode, "nestedClasses")
                .ifPresent(sequenceNode -> sequenceNode.getValue().clear());
    }

    @Override
    public IMutableNestedClassRule toMutable(INestedClassRule value) {
        return getMutableNestedClasses().stream()
                .filter(candidate -> candidate.equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "The given nested class rule is not part of this StructureDefinition rule's object graph."));
    }

    @Override
    public Optional<String> getRawValue(String fieldName) {
        validateSubstitutableFieldName(fieldName);
        return YamlNodeSupport.getScalarValue(this.elementNode, fieldName);
    }

    @Override
    public Optional<String> getComment() {
        return YamlNodeSupport.getComment(YamlRuleSupport.firstChildKeyNode(this.elementNode));
    }

    @Override
    public void setComment(String comment) {
        YamlNodeSupport.setComment(YamlRuleSupport.firstChildKeyNode(this.elementNode), comment);
    }

    @Override
    public void clearComment() {
        YamlNodeSupport.clearComment(YamlRuleSupport.firstChildKeyNode(this.elementNode));
    }

    @Override
    public Optional<String> getFieldComment(String fieldName) {
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "IStructureDefinitionRule", fieldName);
        return YamlRuleSupport.findFieldKeyNode(this.elementNode, fieldName).flatMap(YamlNodeSupport::getComment);
    }

    @Override
    public void setFieldComment(String fieldName, String comment) {
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "IStructureDefinitionRule", fieldName);
        YamlNodeSupport.setComment(YamlRuleSupport.requireFieldKeyNode(this.elementNode, fieldName), comment);
    }

    @Override
    public void clearFieldComment(String fieldName) {
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "IStructureDefinitionRule", fieldName);
        YamlRuleSupport.findFieldKeyNode(this.elementNode, fieldName).ifPresent(YamlNodeSupport::clearComment);
    }

    private String resolve(String raw) {
        return YamlRuleSupport.resolve(raw, this.owner.getVariables());
    }

    private String reverseSubstituteIfEnabled(String resolvedValue) {
        return YamlRuleSupport.reverseSubstituteIfEnabled(
                resolvedValue, this.owner.getVariables(), this.owner.isReverseSubstitutionEnabled());
    }

    private void validateSubstitutableFieldName(String fieldName) {
        if ("nestedClasses".equals(fieldName) || !FIELD_NAMES.contains(fieldName)) {
            throw new IllegalArgumentException(
                    "'%s' is not a substitutable scalar field of IStructureDefinitionRule".formatted(fieldName));
        }
    }
}
