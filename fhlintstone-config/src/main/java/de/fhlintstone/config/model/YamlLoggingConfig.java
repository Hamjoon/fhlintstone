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

import com.google.common.collect.ImmutableMap;
import de.fhlintstone.config.api.ILoggingConfig;
import de.fhlintstone.config.edit.IMutableLoggingConfig;
import de.fhlintstone.config.io.VariableSubstitutor;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Optional;
import lombok.EqualsAndHashCode;
import org.slf4j.event.Level;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;

/**
 * SnakeYAML-backed implementation of {@link IMutableLoggingConfig}, wrapping the (optional) {@code
 * logging:} root document section.
 *
 * Unlike the per-list-entry model classes, this class does not wrap a fixed node reference: the
 * {@code logging:} section may not exist yet when this wrapper is created, so every read falls back
 * to {@link Level#INFO}/an empty map (mirroring {@link ILoggingConfig#NONE})
 * and every write lazily creates the section (and its comment-bearing key node) on {@code owner} on
 * first use.
 */
@EqualsAndHashCode
final class YamlLoggingConfig implements IMutableLoggingConfig {

    private final YamlConfiguration owner;

    YamlLoggingConfig(YamlConfiguration owner) {
        this.owner = owner;
    }

    @Override
    public Level getDefaultLevel() {
        return this.owner
                .loggingNode()
                .flatMap(node -> YamlNodeSupport.getScalarValue(node, "defaultLevel"))
                .map(this::resolve)
                .map(YamlLoggingConfig::parseLevel)
                .orElse(Level.INFO);
    }

    @Override
    public void setDefaultLevel(Level value) {
        YamlNodeSupport.setScalarValue(
                this.owner.ensureLoggingNode(), "defaultLevel", reverseSubstituteIfEnabled(formatLevel(value)));
    }

    @Override
    public ImmutableMap<String, Level> getClassLevels() {
        return this.owner
                .loggingNode()
                .flatMap(node -> YamlNodeSupport.mappingNode(node, "classLevels"))
                .map(this::readClassLevels)
                .orElseGet(ImmutableMap::of);
    }

    private ImmutableMap<String, Level> readClassLevels(MappingNode classLevelsNode) {
        final var result = ImmutableMap.<String, Level>builder();
        YamlNodeSupport.scalarEntries(classLevelsNode)
                .forEach((className, rawLevel) -> result.put(className, parseLevel(resolve(rawLevel))));
        return result.buildKeepingLast();
    }

    @Override
    public void setClassLevel(String className, Level value) {
        final var loggingNode = this.owner.ensureLoggingNode();
        final var classLevelsNode = YamlNodeSupport.ensureMappingNode(loggingNode, "classLevels");
        YamlNodeSupport.setScalarValue(classLevelsNode, className, reverseSubstituteIfEnabled(formatLevel(value)));
    }

    @Override
    public void clearClassLevel(String className) {
        this.owner
                .loggingNode()
                .flatMap(node -> YamlNodeSupport.mappingNode(node, "classLevels"))
                .ifPresent(classLevelsNode -> YamlNodeSupport.removeEntry(classLevelsNode, className));
    }

    @Override
    public void clearClassLevels() {
        this.owner
                .loggingNode()
                .flatMap(node -> YamlNodeSupport.mappingNode(node, "classLevels"))
                .ifPresent(classLevelsNode -> classLevelsNode.setValue(new ArrayList<>()));
    }

    @Override
    public Optional<String> getComment() {
        return this.owner.loggingKeyNode().flatMap(YamlNodeSupport::getComment);
    }

    @Override
    public void setComment(String comment) {
        YamlNodeSupport.setComment(this.owner.ensureLoggingKeyNode(), comment);
    }

    @Override
    public void clearComment() {
        this.owner.loggingKeyNode().ifPresent(YamlNodeSupport::clearComment);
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

    private static Level parseLevel(String raw) {
        return Level.valueOf(raw.toUpperCase(Locale.ROOT));
    }

    private static String formatLevel(Level level) {
        return level.name().toLowerCase(Locale.ROOT);
    }

    private String resolve(String raw) {
        return VariableSubstitutor.substitute(raw, this.owner.getVariables());
    }

    private String reverseSubstituteIfEnabled(String resolvedValue) {
        return this.owner.isReverseSubstitutionEnabled()
                ? VariableSubstitutor.reverseSubstitute(resolvedValue, this.owner.getVariables())
                : resolvedValue;
    }

    private void validateFieldName(String fieldName) {
        if (!ILoggingConfig.FIELD_NAMES.contains(fieldName)) {
            throw new IllegalArgumentException("'%s' is not a field of ILoggingConfig".formatted(fieldName));
        }
    }

    private Optional<Node> findFieldKeyNode(String fieldName) {
        return this.owner.loggingNode().flatMap(node -> YamlNodeSupport.findEntry(node, fieldName)
                .map(tuple -> tuple.getKeyNode()));
    }

    private Node requireFieldKeyNode(String fieldName) {
        return findFieldKeyNode(fieldName)
                .orElseThrow(() -> new IllegalStateException(
                        "Field '%s' is not currently set; cannot attach a comment to it.".formatted(fieldName)));
    }
}
