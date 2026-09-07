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
package de.fhlintstone.config.edit;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import de.fhlintstone.config.api.IConfiguration;
import de.fhlintstone.config.api.ISourceFHIRPackage;
import de.fhlintstone.config.api.IStructureDefinitionRule;
import de.fhlintstone.config.api.IValueSetRule;

/**
 * The root of the mutable configuration model.
 */
public interface IMutableConfiguration extends IConfiguration, IMutableCommentable, IMutableSubstitutable {

    /**
     * The mutable view of the logging configuration section.
     *
     * @return the logging configuration
     */
    @Override
    IMutableLoggingConfig getLoggingConfig();

    /**
     * Sets the FHIR version to generate code for.
     *
     * @param value the FHIR version
     */
    void setFhirVersion(FhirVersionEnum value);

    /**
     * Sets the output directory to write generated source files to.
     *
     * @param value the output path
     */
    void setOutputPath(String value);

    /**
     * Sets the default target namespace.
     *
     * @param value the default namespace
     */
    void setDefaultNamespace(String value);

    /**
     * Removes the default target namespace, if set.
     */
    void clearDefaultNamespace();

    /**
     * The mutable view of {@link #getPackageSources()}.
     *
     * @return the package sources, in configured order
     */
    ImmutableList<IMutableSourceFHIRPackage> getMutablePackageSources();

    /**
     * Creates a new, empty package source, appends it, and returns a handle to fill it in.
     *
     * @return the newly created package source
     */
    IMutableSourceFHIRPackage addPackageSource();

    /**
     * Removes a package source.
     *
     * @param value the package source to remove; a no-op if it is not currently part of this
     *     configuration
     */
    void removePackageSource(ISourceFHIRPackage value);

    /**
     * Removes all package sources.
     */
    void clearPackageSources();

    /**
     * Returns the mutable counterpart of a package source that is already part of this
     * configuration's object graph.
     *
     * @param value the package source to look up
     * @return the mutable handle for {@code value}
     * @throws IllegalArgumentException if {@code value} is not part of this configuration's object
     *     graph
     */
    IMutableSourceFHIRPackage toMutable(ISourceFHIRPackage value);

    /**
     * The mutable view of {@link #getValueSets()}.
     *
     * @return the ValueSet rules, in configured order
     */
    ImmutableList<IMutableValueSetRule> getMutableValueSets();

    /**
     * Creates a new, empty ValueSet rule, appends it, and returns a handle to fill it in.
     *
     * @return the newly created ValueSet rule
     */
    IMutableValueSetRule addValueSet();

    /**
     * Removes a ValueSet rule.
     *
     * @param value the ValueSet rule to remove; a no-op if it is not currently part of this
     *     configuration
     */
    void removeValueSet(IValueSetRule value);

    /**
     * Removes all ValueSet rules.
     */
    void clearValueSets();

    /**
     * Returns the mutable counterpart of a ValueSet rule that is already part of this
     * configuration's object graph.
     *
     * @param value the ValueSet rule to look up
     * @return the mutable handle for {@code value}
     * @throws IllegalArgumentException if {@code value} is not part of this configuration's object
     *     graph
     */
    IMutableValueSetRule toMutable(IValueSetRule value);

    /**
     * The mutable view of {@link #getStructureDefinitions()}.
     *
     * @return the StructureDefinition rules, in configured order
     */
    ImmutableList<IMutableStructureDefinitionRule> getMutableStructureDefinitions();

    /**
     * Creates a new, empty StructureDefinition rule, appends it, and returns a handle to fill it in.
     *
     * @return the newly created StructureDefinition rule
     */
    IMutableStructureDefinitionRule addStructureDefinition();

    /**
     * Removes a StructureDefinition rule.
     *
     * @param value the StructureDefinition rule to remove; a no-op if it is not currently part of
     *     this configuration
     */
    void removeStructureDefinition(IStructureDefinitionRule value);

    /**
     * Removes all StructureDefinition rules.
     */
    void clearStructureDefinitions();

    /**
     * Returns the mutable counterpart of a StructureDefinition rule that is already part of this
     * configuration's object graph.
     *
     * @param value the StructureDefinition rule to look up
     * @return the mutable handle for {@code value}
     * @throws IllegalArgumentException if {@code value} is not part of this configuration's object
     *     graph
     */
    IMutableStructureDefinitionRule toMutable(IStructureDefinitionRule value);

    /**
     * The persisted substitution variables, i.e. the {@code variables:} section of the configuration
     * document. Values are resolved once against {@link #getTransientVariables()} (never against each
     * other); see {@code de.fhlintstone.config.io.VariableSubstitutor}.
     *
     * @return the persisted variable map
     */
    ImmutableMap<String, String> getPersistedVariables();

    /**
     * Sets a persisted substitution variable, overwriting any existing value for {@code key} without
     * warning.
     *
     * @param key the variable name
     * @param value the variable value
     */
    void setPersistedVariable(String key, String value);

    /**
     * Removes a persisted substitution variable.
     *
     * @param key the variable name
     */
    void removePersistedVariable(String key);

    /**
     * Removes all persisted substitution variables.
     */
    void clearPersistedVariables();

    /**
     * The transient substitution variables, i.e. those supplied externally when this configuration
     * was loaded (or set afterwards during an editing session). Never part of the configuration
     * document itself.
     *
     * @return the transient variable map
     */
    ImmutableMap<String, String> getTransientVariables();

    /**
     * Sets a transient substitution variable, overwriting any existing value for {@code key} without
     * warning.
     *
     * @param key the variable name
     * @param value the variable value
     */
    void setTransientVariable(String key, String value);

    /**
     * Removes a transient substitution variable.
     *
     * @param key the variable name
     */
    void removeTransientVariable(String key);

    /**
     * Removes all transient substitution variables.
     */
    void clearTransientVariables();

    /**
     * Sets whether setting a new value through this editing API replaces any substring matching a
     * known variable's resolved value with the corresponding {@code ${key}} placeholder before it is
     * stored (longest match wins). Enabled by default.
     *
     * @param value whether reverse substitution is enabled
     */
    void setReverseSubstitutionEnabled(boolean value);

    /**
     * Whether reverse substitution is currently enabled.
     *
     * @return {@code true} if enabled
     */
    boolean isReverseSubstitutionEnabled();
}
