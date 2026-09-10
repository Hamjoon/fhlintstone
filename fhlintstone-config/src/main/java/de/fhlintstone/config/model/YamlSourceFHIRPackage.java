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
                .map(raw -> YamlRuleSupport.resolve(raw, this.owner.getVariables()))
                .map(File::new);
    }

    @Override
    public void setSourceFile(File value) {
        // File.getPath() uses the platform separator; YAML path values are always written with
        // forward slashes for portability, matching every example in the configuration schema.
        final var resolved = value.getPath().replace(File.separatorChar, '/');
        final var stored = YamlRuleSupport.reverseSubstituteIfEnabled(
                resolved, this.owner.getVariables(), this.owner.isReverseSubstitutionEnabled());
        YamlNodeSupport.setScalarValue(this.elementNode, "sourceFile", stored);
    }

    @Override
    public Optional<String> getRawValue(String fieldName) {
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "ISourceFHIRPackage", fieldName);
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
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "ISourceFHIRPackage", fieldName);
        return YamlNodeSupport.getComment(commentNode());
    }

    @Override
    public void setFieldComment(String fieldName, String comment) {
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "ISourceFHIRPackage", fieldName);
        YamlNodeSupport.setComment(commentNode(), comment);
    }

    @Override
    public void clearFieldComment(String fieldName) {
        YamlRuleSupport.validateFieldName(FIELD_NAMES, "ISourceFHIRPackage", fieldName);
        YamlNodeSupport.clearComment(commentNode());
    }

    /**
     * {@code sourceFile} is this element's only field, so the object-level comment and the {@code
     * sourceFile} field comment share the same underlying node (see {@link
     * YamlRuleSupport#firstChildKeyNode(MappingNode)}).
     */
    private Node commentNode() {
        return YamlRuleSupport.firstChildKeyNode(this.elementNode);
    }
}
