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
package de.fhlintstone.config.api;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.net.URI;
import java.util.Optional;

/**
 * The root of the read-only configuration model: global settings, the FHIR packages to read source
 * artifacts from, and the generation rules to apply to them.
 */
public interface IConfiguration extends ICommentable {

    /**
     * The FHIR version to generate code for.
     *
     * @return the FHIR version
     */
    FhirVersionEnum getFhirVersion();

    /**
     * The output directory to write generated source files to.
     *
     * @return the output path
     */
    String getOutputPath();

    /**
     * The default target namespace, used as a fallback wherever a generation rule does not set its
     * own target namespace.
     *
     * @return the default namespace, or {@link Optional#empty()} if not set
     */
    Optional<String> getDefaultNamespace();

    /**
     * The FHIR NPM packages to read source artifacts from.
     *
     * @return the package sources, in configured order
     */
    ImmutableList<ISourceFHIRPackage> getPackageSources();

    /**
     * The ValueSet enum generation rules.
     *
     * @return the ValueSet rules, in configured order
     */
    ImmutableList<IValueSetRule> getValueSets();

    /**
     * The StructureDefinition class generation rules.
     *
     * @return the StructureDefinition rules, in configured order
     */
    ImmutableList<IStructureDefinitionRule> getStructureDefinitions();

    /**
     * The effective (already merged) substitution variables, i.e. persisted variables with any
     * externally supplied transient variables of the same name overriding them.
     *
     * @return the effective variable map
     */
    ImmutableMap<String, String> getVariables();

    /**
     * The logging configuration.
     *
     * @return the logging configuration, or {@link ILoggingConfig#NONE} if not configured
     */
    default ILoggingConfig getLoggingConfig() {
        return ILoggingConfig.NONE;
    }

    /**
     * Looks up a StructureDefinition generation rule by its canonical URL.
     *
     * @param uri the canonical URL to look up
     * @return the matching rule, or {@link Optional#empty()} if none of {@link #getStructureDefinitions()}
     *     matches
     */
    default Optional<IStructureDefinitionRule> getStructureDefinition(URI uri) {
        return getStructureDefinitions().stream()
                .filter(rule -> rule.getCanonicalURI().equals(uri))
                .findAny();
    }
}
