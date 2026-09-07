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
import de.fhlintstone.config.edit.IMutableConfiguration;
import java.io.File;
import java.io.IOException;
import java.util.Map;

/**
 * Loads and saves YAML configuration documents.
 */
public interface IConfigurationRepository {

    /**
     * Loads a configuration document.
     *
     * @param file the file to read
     * @param transientVariables externally supplied substitution variables (e.g. from CLI {@code
     *     --define}/{@code --pass-env} or Maven {@code <variables>}), never persisted; empty if none
     * @return the loaded configuration
     * @throws ConfigurationValidationException if the document is structurally invalid (missing
     *     {@code configuration} section, unsupported YAML construct, missing/invalid required
     *     field); unresolvable {@code ${key}} placeholders are not checked here, see the separate
     *     pre-flight validation run before code generation
     * @throws IOException if {@code file} cannot be read
     * @throws org.yaml.snakeyaml.error.YAMLException if {@code file}'s content is not well-formed
     *     YAML
     */
    IMutableConfiguration load(File file, Map<String, String> transientVariables)
            throws ConfigurationValidationException, IOException;

    /**
     * Saves a configuration document, preserving comments and untouched sections.
     *
     * @param configuration the configuration to save; must have been obtained from {@link
     *     #load(File, Map)} on this repository
     * @param file the file to write
     * @throws IOException if {@code file} cannot be written
     * @throws IllegalArgumentException if {@code configuration} was not obtained from this
     *     repository
     */
    void save(IConfiguration configuration, File file) throws IOException;

    /**
     * Creates a new, independent, editable copy of an arbitrary configuration. Unlike {@link
     * de.fhlintstone.config.edit.IMutableConfiguration#toMutable(de.fhlintstone.config.api.ISourceFHIRPackage)}
     * and its siblings (which resolve an existing element within a graph), this always builds a
     * brand-new object graph, populated from {@code source}'s already-resolved getters - {@code
     * source} need not have originated from this repository, or from any YAML document at all.
     *
     * @param source the configuration to copy
     * @return the new, independent copy
     */
    IMutableConfiguration toMutable(IConfiguration source);
}
