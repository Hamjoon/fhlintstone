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
import de.fhlintstone.config.edit.IMutableValueSetRule;
import java.net.URI;
import java.util.Optional;
import lombok.EqualsAndHashCode;
import org.yaml.snakeyaml.nodes.MappingNode;

/**
 * SnakeYAML-backed implementation of {@link IMutableValueSetRule}, wrapping a single element of the
 * {@code valueSets:} sequence.
 */
@EqualsAndHashCode
final class YamlValueSetRule implements IMutableValueSetRule {

    private static final ImmutableSet<String> FIELD_NAMES =
            ImmutableSet.of("canonicalURI", "targetNamespace", "enumName");

    private final MappingNode elementNode;
    private final YamlConfiguration owner;

    YamlValueSetRule(MappingNode elementNode, YamlConfiguration owner) {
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
    public String getEnumName() {
        return resolve(YamlRuleSupport.requiredRaw(this.elementNode, "enumName"));
    }

    @Override
    public void setEnumName(String value) {
        YamlNodeSupport.setScalarValue(this.elementNode, "enumName", reverseSubstituteIfEnabled(value));
    }

    @Override
    public Optional<String> getRawValue(String fieldName) {
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "IValueSetRule", fieldName);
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
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "IValueSetRule", fieldName);
        return YamlRuleSupport.findFieldKeyNode(this.elementNode, fieldName).flatMap(YamlNodeSupport::getComment);
    }

    @Override
    public void setFieldComment(String fieldName, String comment) {
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "IValueSetRule", fieldName);
        YamlNodeSupport.setComment(YamlRuleSupport.requireFieldKeyNode(this.elementNode, fieldName), comment);
    }

    @Override
    public void clearFieldComment(String fieldName) {
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "IValueSetRule", fieldName);
        YamlRuleSupport.findFieldKeyNode(this.elementNode, fieldName).ifPresent(YamlNodeSupport::clearComment);
    }

    private String resolve(String raw) {
        return YamlRuleSupport.resolve(raw, this.owner.getVariables());
    }

    private String reverseSubstituteIfEnabled(String resolvedValue) {
        return YamlRuleSupport.reverseSubstituteIfEnabled(
                resolvedValue, this.owner.getVariables(), this.owner.isReverseSubstitutionEnabled());
    }
}
