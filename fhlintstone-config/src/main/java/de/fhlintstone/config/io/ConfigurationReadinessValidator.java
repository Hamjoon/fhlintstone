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

import de.fhlintstone.config.api.IConfiguration;
import de.fhlintstone.config.api.IStructureDefinitionRule;
import de.fhlintstone.config.api.IValueSetRule;
import de.fhlintstone.config.edit.IMutableConfiguration;
import de.fhlintstone.config.edit.IMutableNestedClassRule;
import de.fhlintstone.config.edit.IMutableStructureDefinitionRule;
import de.fhlintstone.config.edit.IMutableSubstitutable;
import java.util.Map;
import javax.lang.model.SourceVersion;

/**
 * Pre-flight check for everything a configuration needs before code can actually be generated from
 * it: every {@code ${key}} placeholder must be resolvable, at least one package source must be
 * configured, and every ValueSet/StructureDefinition rule must resolve to both a target namespace and
 * a valid Java type name. Deliberately not part of {@link ConfigurationRepository#load}, which allows
 * loading, editing, and saving a configuration template before every variable is known (e.g. an
 * interactive editing tool); frontends call this explicitly, immediately before {@code
 * IProcessor.execute(...)}, once the configuration is expected to be ready for a real generation run.
 */
public final class ConfigurationReadinessValidator {

    private ConfigurationReadinessValidator() {}

    /**
     * @param configuration the configuration to check
     * @throws ConfigurationValidationException if the configuration is not ready for code generation
     */
    public static void validate(IMutableConfiguration configuration) throws ConfigurationValidationException {
        checkVariables(configuration);
        checkPackageSourcesNotEmpty(configuration);
        checkValueSets(configuration);
        checkStructureDefinitions(configuration);
    }

    private static void checkVariables(IMutableConfiguration configuration) throws ConfigurationValidationException {
        final var variables = configuration.getVariables();
        checkField(configuration, "outputPath", variables, "configuration");
        checkField(configuration, "defaultNamespace", variables, "configuration");

        final var packageSources = configuration.getMutablePackageSources();
        for (var i = 0; i < packageSources.size(); i++) {
            checkField(packageSources.get(i), "sourceFile", variables, "packageSources[%d]".formatted(i));
        }

        final var valueSets = configuration.getMutableValueSets();
        for (var i = 0; i < valueSets.size(); i++) {
            final var location = "valueSets[%d]".formatted(i);
            final var valueSet = valueSets.get(i);
            checkField(valueSet, "canonicalURI", variables, location);
            checkField(valueSet, "targetNamespace", variables, location);
            checkField(valueSet, "enumName", variables, location);
        }

        final var structureDefinitions = configuration.getMutableStructureDefinitions();
        for (var i = 0; i < structureDefinitions.size(); i++) {
            checkStructureDefinitionVariables(
                    structureDefinitions.get(i), variables, "structureDefinitions[%d]".formatted(i));
        }
    }

    private static void checkStructureDefinitionVariables(
            IMutableStructureDefinitionRule structureDefinition, Map<String, String> variables, String location)
            throws ConfigurationValidationException {
        checkField(structureDefinition, "canonicalURI", variables, location);
        checkField(structureDefinition, "targetNamespace", variables, location);
        checkField(structureDefinition, "className", variables, location);

        final var nestedClasses = structureDefinition.getMutableNestedClasses();
        for (var j = 0; j < nestedClasses.size(); j++) {
            checkNestedClassVariables(
                    nestedClasses.get(j), variables, "nestedClasses[%d] of %s".formatted(j, location));
        }
    }

    private static void checkNestedClassVariables(
            IMutableNestedClassRule nestedClass, Map<String, String> variables, String location)
            throws ConfigurationValidationException {
        checkField(nestedClass, "elementId", variables, location);
        checkField(nestedClass, "className", variables, location);
        checkField(nestedClass, "superClass", variables, location);
    }

    private static void checkField(
            IMutableSubstitutable target, String fieldName, Map<String, String> variables, String location)
            throws ConfigurationValidationException {
        final var raw = target.getRawValue(fieldName);
        if (raw.isEmpty()) {
            return;
        }
        final var unresolvedKeys = VariableSubstitutor.findUnresolvedKeys(raw.get(), variables);
        if (!unresolvedKeys.isEmpty()) {
            throw new ConfigurationValidationException(
                    "'%s' of %s references undefined variable(s) %s.".formatted(fieldName, location, unresolvedKeys));
        }
    }

    private static void checkPackageSourcesNotEmpty(IConfiguration configuration)
            throws ConfigurationValidationException {
        if (configuration.getPackageSources().isEmpty()) {
            throw new ConfigurationValidationException(
                    "'packageSources' must not be empty; at least one FHIR NPM package is required to generate code.");
        }
    }

    private static void checkValueSets(IConfiguration configuration) throws ConfigurationValidationException {
        final var valueSets = configuration.getValueSets();
        for (var i = 0; i < valueSets.size(); i++) {
            final var valueSet = valueSets.get(i);
            final var location = "valueSets[%d]".formatted(i);
            checkTargetNamespace(valueSet, configuration, location);
            checkName(valueSet.getEnumName(), "enumName", location);
        }
    }

    private static void checkStructureDefinitions(IConfiguration configuration)
            throws ConfigurationValidationException {
        final var structureDefinitions = configuration.getStructureDefinitions();
        for (var i = 0; i < structureDefinitions.size(); i++) {
            final var structureDefinition = structureDefinitions.get(i);
            final var location = "structureDefinitions[%d]".formatted(i);
            checkTargetNamespace(structureDefinition, configuration, location);
            checkName(structureDefinition.getClassName(), "className", location);

            final var nestedClasses = structureDefinition.getNestedClasses();
            for (var j = 0; j < nestedClasses.size(); j++) {
                checkName(
                        nestedClasses.get(j).getClassName(),
                        "className",
                        "nestedClasses[%d] of %s".formatted(j, location));
            }
        }
    }

    private static void checkTargetNamespace(IValueSetRule valueSet, IConfiguration configuration, String location)
            throws ConfigurationValidationException {
        if (valueSet.getEffectiveTargetNamespace(configuration).isEmpty()) {
            throw new ConfigurationValidationException(
                    "%s has no 'targetNamespace', and the configuration has no top-level 'defaultNamespace' either."
                            .formatted(location));
        }
    }

    private static void checkTargetNamespace(
            IStructureDefinitionRule structureDefinition, IConfiguration configuration, String location)
            throws ConfigurationValidationException {
        if (structureDefinition.getEffectiveTargetNamespace(configuration).isEmpty()) {
            throw new ConfigurationValidationException(
                    "%s has no 'targetNamespace', and the configuration has no top-level 'defaultNamespace' either."
                            .formatted(location));
        }
    }

    private static void checkName(String name, String fieldName, String location)
            throws ConfigurationValidationException {
        if (!SourceVersion.isName(name)) {
            throw new ConfigurationValidationException(
                    "'%s' of %s ('%s') is not a valid Java type name.".formatted(fieldName, location, name));
        }
    }
}
