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
import de.fhlintstone.config.edit.IMutableSourceFHIRPackage;
import de.fhlintstone.config.io.VariableSubstitutor;
import java.io.File;
import java.util.Optional;
import lombok.EqualsAndHashCode;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;

/**
 * SnakeYAML-backed implementation of {@link IMutableSourceFHIRPackage}, wrapping a single element of
 * the {@code packageSources:} sequence.
 */
@EqualsAndHashCode
final class YamlSourceFHIRPackage implements IMutableSourceFHIRPackage {

    private static final ImmutableSet<String> FIELD_NAMES = ImmutableSet.of("sourceFile");

    private final MappingNode elementNode;
    private final YamlConfiguration owner;

    YamlSourceFHIRPackage(MappingNode elementNode, YamlConfiguration owner) {
        this.elementNode = elementNode;
        this.owner = owner;
    }

    @Override
    public Optional<File> getSourceFile() {
        return YamlNodeSupport.getScalarValue(this.elementNode, "sourceFile")
                .map(raw -> VariableSubstitutor.substitute(raw, this.owner.getVariables()))
                .map(File::new);
    }

    @Override
    public void setSourceFile(File value) {
        // File.getPath() uses the platform separator; YAML path values are always written with
        // forward slashes for portability, matching every example in the configuration schema.
        final var resolved = value.getPath().replace(File.separatorChar, '/');
        final var stored = this.owner.isReverseSubstitutionEnabled()
                ? VariableSubstitutor.reverseSubstitute(resolved, this.owner.getVariables())
                : resolved;
        YamlNodeSupport.setScalarValue(this.elementNode, "sourceFile", stored);
    }

    @Override
    public Optional<String> getRawValue(String fieldName) {
        validateFieldName(fieldName);
        return YamlNodeSupport.getScalarValue(this.elementNode, fieldName);
    }

    @Override
    public Optional<String> getComment() {
        return YamlNodeSupport.getComment(commentNode());
    }

    @Override
    public void setComment(String comment) {
        YamlNodeSupport.setComment(commentNode(), comment);
    }

    @Override
    public void clearComment() {
        YamlNodeSupport.clearComment(commentNode());
    }

    @Override
    public Optional<String> getFieldComment(String fieldName) {
        validateFieldName(fieldName);
        return YamlNodeSupport.getComment(commentNode());
    }

    @Override
    public void setFieldComment(String fieldName, String comment) {
        validateFieldName(fieldName);
        YamlNodeSupport.setComment(commentNode(), comment);
    }

    @Override
    public void clearFieldComment(String fieldName) {
        validateFieldName(fieldName);
        YamlNodeSupport.clearComment(commentNode());
    }

    /**
     * A comment written immediately before this element in a YAML sequence attaches to this
     * mapping's first child node, not to the mapping node itself; {@code sourceFile} is this
     * element's only field, so the object-level comment and the {@code sourceFile} field comment
     * share the same underlying node.
     */
    private Node commentNode() {
        return this.elementNode.getValue().isEmpty()
                ? this.elementNode
                : this.elementNode.getValue().get(0).getKeyNode();
    }

    private void validateFieldName(String fieldName) {
        if (!FIELD_NAMES.contains(fieldName)) {
            throw new IllegalArgumentException("'%s' is not a field of ISourceFHIRPackage".formatted(fieldName));
        }
    }
}
