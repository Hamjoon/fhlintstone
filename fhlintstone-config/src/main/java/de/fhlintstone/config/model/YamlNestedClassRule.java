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

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.config.api.StructureClassInstantiation;
import de.fhlintstone.config.edit.IMutableNestedClassRule;
import java.util.Optional;
import java.util.regex.Pattern;
import lombok.EqualsAndHashCode;
import org.yaml.snakeyaml.nodes.MappingNode;

/**
 * SnakeYAML-backed implementation of {@link IMutableNestedClassRule}, wrapping a single element of a
 * {@code nestedClasses:} sequence.
 */
@EqualsAndHashCode
final class YamlNestedClassRule implements IMutableNestedClassRule {

    private static final ImmutableSet<String> FIELD_NAMES =
            ImmutableSet.of("elementId", "className", "superClass", "instantiation");

    private static final Pattern SUPER_CLASS_PATTERN = Pattern.compile("^([\\w.]+)(?:<([\\w.]+)>)?$");

    private final MappingNode elementNode;
    private final YamlConfiguration owner;

    YamlNestedClassRule(MappingNode elementNode, YamlConfiguration owner) {
        this.elementNode = elementNode;
        this.owner = owner;
    }

    @Override
    public String getElementId() {
        return resolve(YamlRuleSupport.requiredRaw(this.elementNode, "elementId"));
    }

    @Override
    public void setElementId(String value) {
        YamlNodeSupport.setScalarValue(this.elementNode, "elementId", reverseSubstituteIfEnabled(value));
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
    public String getSuperClass() {
        return resolve(YamlRuleSupport.requiredRaw(this.elementNode, "superClass"));
    }

    @Override
    public void setSuperClass(String value) {
        YamlNodeSupport.setScalarValue(this.elementNode, "superClass", reverseSubstituteIfEnabled(value));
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

    /**
     * Resolves {@link #getSuperClass()} to a JavaPoet {@link TypeName}, handling parameterized types
     * such as {@code Enumeration<AdministrativeGender>} - mirrors {@code
     * NestedClassConfiguration.determineSuperTypeName()} in {@code fhlintstone-core}.
     */
    @Override
    public Optional<TypeName> getSuperTypeName() {
        final var superClass = getSuperClass();
        if (Strings.isNullOrEmpty(superClass)) {
            return Optional.empty();
        }
        final var matcher = SUPER_CLASS_PATTERN.matcher(superClass);
        if (!matcher.find()) {
            throw new IllegalStateException(
                    "Configured superclass name %s appears to be invalid".formatted(superClass));
        }
        final var baseName = matcher.group(1);
        final var paramName = matcher.group(2);
        final var baseType = ClassName.bestGuess(baseName);
        if (Strings.isNullOrEmpty(paramName)) {
            return Optional.of(baseType);
        }
        return Optional.of(ParameterizedTypeName.get(baseType, ClassName.bestGuess(paramName)));
    }

    @Override
    public Optional<String> getRawValue(String fieldName) {
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "INestedClassRule", fieldName);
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
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "INestedClassRule", fieldName);
        return YamlRuleSupport.findFieldKeyNode(this.elementNode, fieldName).flatMap(YamlNodeSupport::getComment);
    }

    @Override
    public void setFieldComment(String fieldName, String comment) {
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "INestedClassRule", fieldName);
        YamlNodeSupport.setComment(YamlRuleSupport.requireFieldKeyNode(this.elementNode, fieldName), comment);
    }

    @Override
    public void clearFieldComment(String fieldName) {
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "INestedClassRule", fieldName);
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
