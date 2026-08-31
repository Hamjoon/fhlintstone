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
package de.fhlintstone.process.config;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.config.api.IConfiguration;
import de.fhlintstone.config.api.ISourceFHIRPackage;
import de.fhlintstone.config.api.IStructureDefinitionRule;
import de.fhlintstone.config.api.IValueSetRule;
import java.util.Optional;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Singular;

/**
 * This class describes the configuration used to generate the source code.
 */
// doNotUseGetters: getPackageSources()/getValueSets()/getStructureDefinitions() wrap the raw fields
// in ImmutableList.copyOf(...), which EqualsVerifier's null-safety check can't handle when called
// through equals()/hashCode().
@EqualsAndHashCode(doNotUseGetters = true)
@Builder(setterPrefix = "with")
public final class ProcessConfiguration implements IConfiguration {

    private static final ImmutableSet<String> FIELD_NAMES = ImmutableSet.of(
            "fhirVersion",
            "outputPath",
            "defaultNamespace",
            "packageSources",
            "valueSets",
            "structureDefinitions",
            "variables");

    /**
     * The FHIR version to use.
     */
    @Getter
    private final FhirVersionEnum fhirVersion;

    /**
     * The output path to use.
     */
    @Getter
    private final String outputPath;

    /**
     * The default target namespace, if set.
     */
    @Getter
    @Builder.Default
    private final Optional<String> defaultNamespace = Optional.empty();

    /**
     * The configured package sources.
     */
    @Singular
    private final ImmutableList<PackageSourceConfiguration> packageSources;

    /**
     * The configured enums to generate for ValueSets.
     */
    @Getter
    @Singular
    private final ImmutableList<ValueSetEnumConfiguration> valueSetEnums;

    /**
     * The configured classes to generate for StructureDefinitions.
     */
    @Getter
    @Singular
    private final ImmutableList<StructureDefinitionClassConfiguration> structureDefinitionClasses;

    @Override
    public ImmutableList<ISourceFHIRPackage> getPackageSources() {
        return ImmutableList.copyOf(this.packageSources);
    }

    @Override
    public ImmutableList<IValueSetRule> getValueSets() {
        return ImmutableList.copyOf(this.valueSetEnums);
    }

    @Override
    public ImmutableList<IStructureDefinitionRule> getStructureDefinitions() {
        return ImmutableList.copyOf(this.structureDefinitionClasses);
    }

    @Override
    public ImmutableMap<String, String> getVariables() {
        return ImmutableMap.of();
    }

    @Override
    public Optional<String> getComment() {
        return Optional.empty();
    }

    @Override
    public Optional<String> getFieldComment(String fieldName) {
        if (!FIELD_NAMES.contains(fieldName)) {
            throw new IllegalArgumentException("'%s' is not a field of IConfiguration".formatted(fieldName));
        }
        return Optional.empty();
    }
}
