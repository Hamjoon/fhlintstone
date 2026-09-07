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
package de.fhlintstone.config.io;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.config.api.IConfiguration;
import de.fhlintstone.config.api.StructureClassInstantiation;
import de.fhlintstone.config.edit.IMutableConfiguration;
import de.fhlintstone.config.edit.IMutableStructureDefinitionRule;
import de.fhlintstone.config.model.YamlConfiguration;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import javax.inject.Named;
import javax.inject.Singleton;
import lombok.extern.slf4j.XSlf4j;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.DumperOptions.FlowStyle;
import org.yaml.snakeyaml.DumperOptions.ScalarStyle;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.SequenceNode;
import org.yaml.snakeyaml.nodes.Tag;

/**
 * Default implementation of {@link IConfigurationRepository}, based on SnakeYAML's comment-preserving
 * node API (see ADR-02/ADR-03).
 */
@Named
@Singleton
@XSlf4j
public class ConfigurationRepository implements IConfigurationRepository {

    private static final ImmutableSet<FhirVersionEnum> SUPPORTED_FHIR_VERSIONS =
            ImmutableSet.of(FhirVersionEnum.R4, FhirVersionEnum.R4B, FhirVersionEnum.R5);

    @Override
    public IMutableConfiguration load(File file, Map<String, String> transientVariables)
            throws ConfigurationValidationException, IOException {
        logger.entry(file, transientVariables);
        final var loaderOptions = new LoaderOptions();
        loaderOptions.setProcessComments(true);
        final Node root;
        try (var reader = new FileReader(file, StandardCharsets.UTF_8)) {
            root = new Yaml(loaderOptions).compose(reader);
        }
        if (root == null) {
            throw logger.throwing(
                    new ConfigurationValidationException("The configuration file %s is empty.".formatted(file)));
        }
        rejectAnchorsAndMergeKeys(root, file);
        if (!(root instanceof MappingNode rootMapping)) {
            throw logger.throwing(new ConfigurationValidationException(
                    "The configuration file %s must contain a YAML mapping at the root level.".formatted(file)));
        }
        final var configurationEntry = findEntry(rootMapping, "configuration")
                .orElseThrow(() -> logger.throwing(new ConfigurationValidationException(
                        "The configuration file %s does not contain a 'configuration' section.".formatted(file))));
        if (!(configurationEntry.getValueNode() instanceof MappingNode configurationNode)) {
            throw logger.throwing(new ConfigurationValidationException(
                    "The 'configuration' section in %s must be a YAML mapping.".formatted(file)));
        }
        final var variablesNode = findEntry(rootMapping, "variables")
                .map(NodeTuple::getValueNode)
                .filter(MappingNode.class::isInstance)
                .map(MappingNode.class::cast)
                .orElse(null);
        final var loggingNode = findEntry(rootMapping, "logging")
                .map(NodeTuple::getValueNode)
                .filter(MappingNode.class::isInstance)
                .map(MappingNode.class::cast)
                .orElse(null);
        final var effectiveTransientVariables =
                transientVariables == null ? Map.<String, String>of() : transientVariables;

        final var configuration = new YamlConfiguration(
                rootMapping,
                configurationEntry.getKeyNode(),
                configurationNode,
                variablesNode,
                loggingNode,
                effectiveTransientVariables);
        validate(configuration, configurationNode, file);
        return logger.exit(configuration);
    }

    @Override
    public IMutableConfiguration toMutable(IConfiguration source) {
        logger.entry(source);
        final var rootNode = new MappingNode(Tag.MAP, new ArrayList<>(), FlowStyle.BLOCK);
        final var configurationKeyNode = new ScalarNode(Tag.STR, "configuration", null, null, ScalarStyle.PLAIN);
        final var configurationNode = new MappingNode(Tag.MAP, new ArrayList<>(), FlowStyle.BLOCK);
        rootNode.setValue(new ArrayList<>(List.of(new NodeTuple(configurationKeyNode, configurationNode))));

        final var copy = new YamlConfiguration(rootNode, configurationKeyNode, configurationNode, null, null, Map.of());
        copy.setReverseSubstitutionEnabled(false);

        copy.setFhirVersion(source.getFhirVersion());
        copy.setOutputPath(source.getOutputPath());
        source.getDefaultNamespace().ifPresent(copy::setDefaultNamespace);

        for (final var packageSource : source.getPackageSources()) {
            final var target = copy.addPackageSource();
            packageSource.getSourceFile().ifPresent(target::setSourceFile);
        }
        for (final var valueSet : source.getValueSets()) {
            final var target = copy.addValueSet();
            target.setCanonicalURI(valueSet.getCanonicalURI());
            valueSet.getTargetNamespace().ifPresent(target::setTargetNamespace);
            target.setEnumName(valueSet.getEnumName());
        }
        for (final var structureDefinition : source.getStructureDefinitions()) {
            final var target = copy.addStructureDefinition();
            target.setCanonicalURI(structureDefinition.getCanonicalURI());
            structureDefinition.getTargetNamespace().ifPresent(target::setTargetNamespace);
            target.setClassName(structureDefinition.getClassName());
            target.setInstantiation(structureDefinition.getInstantiation());
            target.setUseVersion(structureDefinition.useVersion());
            for (final var nestedClass : structureDefinition.getNestedClasses()) {
                final var nestedTarget = target.addNestedClass();
                nestedTarget.setElementId(nestedClass.getElementId());
                nestedTarget.setClassName(nestedClass.getClassName());
                nestedTarget.setSuperClass(nestedClass.getSuperClass());
                nestedTarget.setInstantiation(nestedClass.getInstantiation());
            }
        }
        source.getVariables().forEach(copy::setPersistedVariable);
        final var loggingConfig = copy.getLoggingConfig();
        loggingConfig.setDefaultLevel(source.getLoggingConfig().getDefaultLevel());
        source.getLoggingConfig().getClassLevels().forEach(loggingConfig::setClassLevel);

        copy.setReverseSubstitutionEnabled(true);
        return logger.exit(copy);
    }

    @Override
    public void save(IConfiguration configuration, File file) throws IOException {
        logger.entry(configuration, file);
        if (!(configuration instanceof YamlConfiguration yamlConfiguration)) {
            throw new IllegalArgumentException(
                    "save() only supports configurations obtained from this repository's load(...), but got %s."
                            .formatted(configuration.getClass()));
        }
        final var dumperOptions = new DumperOptions();
        dumperOptions.setProcessComments(true);
        try (var writer = new FileWriter(file, StandardCharsets.UTF_8)) {
            new Yaml(dumperOptions).serialize(yamlConfiguration.getRootNode(), writer);
        }
        logger.exit();
    }

    private void validate(YamlConfiguration configuration, MappingNode configurationNode, File file)
            throws ConfigurationValidationException {
        if (getScalarValue(configurationNode, "outputPath").isEmpty()) {
            throw logger.throwing(new ConfigurationValidationException(
                    "The required field 'outputPath' is missing in %s.".formatted(file)));
        }
        if (getScalarValue(configurationNode, "fhirVersion").isEmpty()) {
            throw logger.throwing(new ConfigurationValidationException(
                    "The required field 'fhirVersion' is missing in %s.".formatted(file)));
        }
        final FhirVersionEnum fhirVersion;
        try {
            fhirVersion = configuration.getFhirVersion();
        } catch (final IllegalArgumentException e) {
            throw logger.throwing(new ConfigurationValidationException(
                    "'%s' is not a valid FHIR version in %s; supported values are %s."
                            .formatted(
                                    getScalarValue(configurationNode, "fhirVersion")
                                            .orElseThrow(),
                                    file,
                                    SUPPORTED_FHIR_VERSIONS),
                    e));
        }
        if (!SUPPORTED_FHIR_VERSIONS.contains(fhirVersion)) {
            throw logger.throwing(new ConfigurationValidationException(
                    "'%s' is not a supported FHIR version in %s; supported values are %s."
                            .formatted(fhirVersion, file, SUPPORTED_FHIR_VERSIONS)));
        }
        validateValueSets(configuration, file);
        validateStructureDefinitions(configuration, file);
        validateLogging(configuration, file);
    }

    private void validateLogging(YamlConfiguration configuration, File file) throws ConfigurationValidationException {
        try {
            configuration.getLoggingConfig().getDefaultLevel();
        } catch (final IllegalArgumentException e) {
            throw logger.throwing(new ConfigurationValidationException(
                    "The 'logging' section in %s has an invalid 'defaultLevel' value; valid values are error, warn, info, debug, trace."
                            .formatted(file),
                    e));
        }
        try {
            configuration.getLoggingConfig().getClassLevels();
        } catch (final IllegalArgumentException e) {
            throw logger.throwing(new ConfigurationValidationException(
                    "The 'logging' section in %s contains an invalid class log level value; valid values are error, warn, info, debug, trace."
                            .formatted(file),
                    e));
        }
    }

    private void validateValueSets(YamlConfiguration configuration, File file) throws ConfigurationValidationException {
        final var valueSets = configuration.getMutableValueSets();
        for (var i = 0; i < valueSets.size(); i++) {
            final var valueSet = valueSets.get(i);
            if (valueSet.getRawValue("canonicalURI").isEmpty()) {
                throw logger.throwing(new ConfigurationValidationException(
                        "'valueSets' entry %d in %s is missing the required field 'canonicalURI'.".formatted(i, file)));
            }
            if (valueSet.getRawValue("enumName").isEmpty()) {
                throw logger.throwing(new ConfigurationValidationException(
                        "'valueSets' entry %d in %s is missing the required field 'enumName'.".formatted(i, file)));
            }
            try {
                valueSet.getCanonicalURI();
            } catch (final IllegalArgumentException e) {
                throw logger.throwing(new ConfigurationValidationException(
                        "'valueSets' entry %d in %s has an invalid 'canonicalURI' URI.".formatted(i, file), e));
            }
        }
    }

    private void validateStructureDefinitions(YamlConfiguration configuration, File file)
            throws ConfigurationValidationException {
        final var structureDefinitions = configuration.getMutableStructureDefinitions();
        for (var i = 0; i < structureDefinitions.size(); i++) {
            final var structureDefinition = structureDefinitions.get(i);
            final var location = "'structureDefinitions' entry %d in %s".formatted(i, file);
            if (structureDefinition.getRawValue("canonicalURI").isEmpty()) {
                throw logger.throwing(new ConfigurationValidationException(
                        "%s is missing the required field 'canonicalURI'.".formatted(location)));
            }
            if (structureDefinition.getRawValue("className").isEmpty()) {
                throw logger.throwing(new ConfigurationValidationException(
                        "%s is missing the required field 'className'.".formatted(location)));
            }
            try {
                structureDefinition.getCanonicalURI();
            } catch (final IllegalArgumentException e) {
                throw logger.throwing(new ConfigurationValidationException(
                        "%s has an invalid 'canonicalURI' URI.".formatted(location), e));
            }
            validateInstantiation(structureDefinition::getInstantiation, location);
            validateNestedClasses(structureDefinition, location);
        }
    }

    private void validateNestedClasses(IMutableStructureDefinitionRule structureDefinition, String parentLocation)
            throws ConfigurationValidationException {
        final var nestedClasses = structureDefinition.getMutableNestedClasses();
        for (var j = 0; j < nestedClasses.size(); j++) {
            final var nestedClass = nestedClasses.get(j);
            final var location = "'nestedClasses' entry %d of %s".formatted(j, parentLocation);
            if (nestedClass.getRawValue("elementId").isEmpty()) {
                throw logger.throwing(new ConfigurationValidationException(
                        "%s is missing the required field 'elementId'.".formatted(location)));
            }
            if (nestedClass.getRawValue("className").isEmpty()) {
                throw logger.throwing(new ConfigurationValidationException(
                        "%s is missing the required field 'className'.".formatted(location)));
            }
            if (nestedClass.getRawValue("superClass").isEmpty()) {
                throw logger.throwing(new ConfigurationValidationException(
                        "%s is missing the required field 'superClass'.".formatted(location)));
            }
            try {
                nestedClass.getSuperTypeName();
            } catch (final IllegalStateException e) {
                throw logger.throwing(new ConfigurationValidationException(
                        "%s has an invalid 'superClass' value.".formatted(location), e));
            }
            validateInstantiation(nestedClass::getInstantiation, location);
        }
    }

    private void validateInstantiation(Supplier<StructureClassInstantiation> getter, String location)
            throws ConfigurationValidationException {
        try {
            getter.get();
        } catch (final IllegalArgumentException e) {
            throw logger.throwing(new ConfigurationValidationException(
                    "%s has an invalid 'instantiation' value; valid values are abstract, default, builder."
                            .formatted(location),
                    e));
        }
    }

    private static void rejectAnchorsAndMergeKeys(Node node, File file) throws ConfigurationValidationException {
        if (node.getAnchor() != null) {
            throw new ConfigurationValidationException(
                    "The configuration file %s uses a YAML anchor ('&%s'), which is not supported; use ${key} variable substitution instead."
                            .formatted(file, node.getAnchor()));
        }
        if (node instanceof MappingNode mappingNode) {
            for (final var tuple : mappingNode.getValue()) {
                if (tuple.getKeyNode() instanceof ScalarNode keyNode && "<<".equals(keyNode.getValue())) {
                    throw new ConfigurationValidationException(
                            "The configuration file %s uses a YAML merge key ('<<'), which is not supported; use ${key} variable substitution instead."
                                    .formatted(file));
                }
                rejectAnchorsAndMergeKeys(tuple.getKeyNode(), file);
                rejectAnchorsAndMergeKeys(tuple.getValueNode(), file);
            }
        } else if (node instanceof SequenceNode sequenceNode) {
            for (final var child : sequenceNode.getValue()) {
                rejectAnchorsAndMergeKeys(child, file);
            }
        }
    }

    private static Optional<NodeTuple> findEntry(MappingNode mapping, String key) {
        return mapping.getValue().stream()
                .filter(tuple -> tuple.getKeyNode() instanceof ScalarNode keyNode
                        && keyNode.getValue().equals(key))
                .findFirst();
    }

    private static Optional<String> getScalarValue(MappingNode mapping, String key) {
        return findEntry(mapping, key)
                .map(NodeTuple::getValueNode)
                .filter(ScalarNode.class::isInstance)
                .map(node -> ((ScalarNode) node).getValue());
    }
}
