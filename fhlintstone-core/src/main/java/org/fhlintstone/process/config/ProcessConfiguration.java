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
package org.fhlintstone.process.config;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.processing.Generated;

/**
 * This class describes the configuration used to generate the source code.
 */
public final class ProcessConfiguration {

    private final FhirVersionEnum fhirVersion;
    private final String outputPath;
    private final Optional<String> defaultNamespace;
    private final ImmutableList<PackageSourceConfiguration> packageSources;
    private final ImmutableList<ValueSetEnumConfiguration> valueSetEnums;
    private final ImmutableList<StructureDefinitionClassConfiguration> structureDefinitionClasses;

    @Generated("SparkTools")
    private ProcessConfiguration(Builder builder) {
        this.fhirVersion = builder.fhirVersion;
        this.outputPath = builder.outputPath;
        this.defaultNamespace = builder.defaultNamespace;
        this.packageSources = ImmutableList.copyOf(builder.packageSources);
        this.valueSetEnums = ImmutableList.copyOf(builder.valueSetEnums);
        this.structureDefinitionClasses = ImmutableList.copyOf(builder.structureDefinitionClasses);
    }

    /**
     * Returns the FHIR version to use.
     *
     * @return the FHIR version to use
     */
    public FhirVersionEnum getFhirVersion() {
        return this.fhirVersion;
    }

    /**
     * Returns the output path to use.
     *
     * @return the output path to use
     */
    public String getOutputPath() {
        return this.outputPath;
    }

    /**
     * Returns the default target namespace, if set.
     *
     * @return the default target namespace, if set
     */
    public Optional<String> getDefaultNamespace() {
        return this.defaultNamespace;
    }

    /**
     * Returns the configured package sources.
     *
     * @return the configured package sources
     */
    public ImmutableList<PackageSourceConfiguration> getPackageSources() {
        return this.packageSources;
    }

    /**
     * Returns the configured enums to generate for ValueSets.
     *
     * @return the configured enums to generate for ValueSets
     */
    public ImmutableList<ValueSetEnumConfiguration> getValueSetEnums() {
        return this.valueSetEnums;
    }

    /**
     * Returns the configured classes to generate for StructureDefinitions.
     *
     * @return the configured classes to generate for StructureDefinitions
     */
    public ImmutableList<StructureDefinitionClassConfiguration> getStructureDefinitionClasses() {
        return this.structureDefinitionClasses;
    }

    /**
     * Creates builder to build {@link ProcessConfiguration}.
     *
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link ProcessConfiguration}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private FhirVersionEnum fhirVersion;
        private String outputPath;
        private Optional<String> defaultNamespace = Optional.empty();
        private final List<PackageSourceConfiguration> packageSources = new ArrayList<>();
        private final List<ValueSetEnumConfiguration> valueSetEnums = new ArrayList<>();
        private final List<StructureDefinitionClassConfiguration> structureDefinitionClasses = new ArrayList<>();

        private Builder() {}

        /**
         * Builder method for fhirVersion parameter.
         *
         * @param fhirVersion field to set
         * @return builder
         */
        public Builder withFhirVersion(FhirVersionEnum fhirVersion) {
            this.fhirVersion = fhirVersion;
            return this;
        }

        /**
         * Builder method for outputPath parameter.
         *
         * @param outputPath field to set
         * @return builder
         */
        public Builder withOutputPath(String outputPath) {
            this.outputPath = outputPath;
            return this;
        }

        /**
         * Builder method for defaultNamespace parameter.
         *
         * @param defaultNamespace field to set
         * @return builder
         */
        public Builder withDefaultNamespace(Optional<String> defaultNamespace) {
            this.defaultNamespace = defaultNamespace;
            return this;
        }

        /**
         * Builder method for packageSources parameter.
         *
         * @param packageSources field to set
         * @return builder
         */
        public Builder withPackageSources(Collection<PackageSourceConfiguration> packageSources) {
            this.packageSources.addAll(packageSources);
            return this;
        }

        /**
         * Builder method for valueSetEnums parameter.
         *
         * @param valueSetEnums field to set
         * @return builder
         */
        public Builder withValueSetEnums(Collection<ValueSetEnumConfiguration> valueSetEnums) {
            this.valueSetEnums.addAll(valueSetEnums);
            return this;
        }

        /**
         * Builder method for structureDefinitionClasses parameter.
         *
         * @param structureDefinitionClasses field to set
         * @return builder
         */
        public Builder withStructureDefinitionClasses(
                Collection<StructureDefinitionClassConfiguration> structureDefinitionClasses) {
            this.structureDefinitionClasses.addAll(structureDefinitionClasses);
            return this;
        }

        /**
         * Builder method of the builder.
         *
         * @return built class
         */
        public ProcessConfiguration build() {
            return new ProcessConfiguration(this);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                this.defaultNamespace,
                this.fhirVersion,
                this.outputPath,
                this.packageSources,
                this.structureDefinitionClasses,
                this.valueSetEnums);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final ProcessConfiguration other = (ProcessConfiguration) obj;
        return Objects.equals(this.defaultNamespace, other.defaultNamespace)
                && this.fhirVersion == other.fhirVersion
                && Objects.equals(this.outputPath, other.outputPath)
                && Objects.equals(this.packageSources, other.packageSources)
                && Objects.equals(this.structureDefinitionClasses, other.structureDefinitionClasses)
                && Objects.equals(this.valueSetEnums, other.valueSetEnums);
    }
}
