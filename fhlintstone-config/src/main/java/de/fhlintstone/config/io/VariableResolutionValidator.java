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

import de.fhlintstone.config.edit.IMutableConfiguration;
import de.fhlintstone.config.edit.IMutableNestedClassRule;
import de.fhlintstone.config.edit.IMutableStructureDefinitionRule;
import de.fhlintstone.config.edit.IMutableSubstitutable;
import java.util.Map;

/**
 * Pre-flight check for {@code ${key}} placeholders that cannot be resolved against a configuration's
 * effective variable map. Deliberately not part of {@link ConfigurationRepository#load}, which allows
 * loading, editing, and saving a configuration template before every variable is known (e.g. an
 * interactive editing tool); frontends call this explicitly, immediately before {@code
 * IProcessor.execute(...)}, once every variable a real generation run needs is expected to be in place.
 */
public final class VariableResolutionValidator {

    private VariableResolutionValidator() {}

    /**
     * Checks every substitutable field of {@code configuration} and its nested rules for {@code
     * ${key}} placeholders that are not resolvable against {@link IMutableConfiguration#getVariables()}.
     *
     * @param configuration the configuration to check
     * @throws ConfigurationValidationException if any field references an undefined variable
     */
    public static void validate(IMutableConfiguration configuration) throws ConfigurationValidationException {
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
            checkStructureDefinition(structureDefinitions.get(i), variables, "structureDefinitions[%d]".formatted(i));
        }
    }

    private static void checkStructureDefinition(
            IMutableStructureDefinitionRule structureDefinition, Map<String, String> variables, String location)
            throws ConfigurationValidationException {
        checkField(structureDefinition, "canonicalURI", variables, location);
        checkField(structureDefinition, "targetNamespace", variables, location);
        checkField(structureDefinition, "className", variables, location);

        final var nestedClasses = structureDefinition.getMutableNestedClasses();
        for (var j = 0; j < nestedClasses.size(); j++) {
            checkNestedClass(nestedClasses.get(j), variables, "nestedClasses[%d] of %s".formatted(j, location));
        }
    }

    private static void checkNestedClass(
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
}
