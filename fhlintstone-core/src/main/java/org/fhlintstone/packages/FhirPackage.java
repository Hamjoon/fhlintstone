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
package org.fhlintstone.packages;

import com.google.common.collect.ImmutableMap;
import jakarta.annotation.Generated;
import java.io.File;
import java.net.URL;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.hl7.fhir.utilities.npm.NpmPackage;

/**
 * Default implementation of {@link IFhirPackage}.
 */
public final class FhirPackage implements IFhirPackage {

    private final NpmPackage npmPackage;
    private final File sourceFile;
    private final String name;
    private final String version;
    private final Optional<URL> canonicalURL;
    private final ImmutableMap<String, String> dependencies;

    @Generated("SparkTools")
    private FhirPackage(Builder builder) {
        this.npmPackage = builder.npmPackage;
        this.sourceFile = builder.sourceFile;
        this.name = builder.name;
        this.version = builder.version;
        this.canonicalURL = builder.canonicalURL;
        this.dependencies = builder.dependencies;
    }

    @Override
    public NpmPackage getNpmPackage() {
        return this.npmPackage;
    }

    @Override
    public File getSourceFile() {
        return this.sourceFile;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getVersion() {
        return this.version;
    }

    @Override
    public Optional<URL> getCanonicalURL() {
        return this.canonicalURL;
    }

    @Override
    public ImmutableMap<String, String> getDependencies() {
        return this.dependencies;
    }

    /**
     * Creates builder to build {@link FhirPackage}.
     *
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link FhirPackage}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private NpmPackage npmPackage;
        private File sourceFile;
        private String name;
        private String version;
        private Optional<URL> canonicalURL = Optional.empty();
        private ImmutableMap<String, String> dependencies;

        private Builder() {}

        /**
         * Builder method for npmPackage parameter.
         *
         * @param npmPackage field to set
         * @return builder
         */
        public Builder withNpmPackage(NpmPackage npmPackage) {
            this.npmPackage = npmPackage;
            return this;
        }

        /**
         * Builder method for sourceFile parameter.
         *
         * @param sourceFile field to set
         * @return builder
         */
        public Builder withSourceFile(File sourceFile) {
            this.sourceFile = sourceFile;
            return this;
        }

        /**
         * Builder method for name parameter.
         *
         * @param name field to set
         * @return builder
         */
        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        /**
         * Builder method for version parameter.
         *
         * @param version field to set
         * @return builder
         */
        public Builder withVersion(String version) {
            this.version = version;
            return this;
        }

        /**
         * Builder method for canonicalURL parameter.
         *
         * @param canonicalURL field to set
         * @return builder
         */
        public Builder withCanonicalURL(Optional<URL> canonicalURL) {
            this.canonicalURL = canonicalURL;
            return this;
        }

        /**
         * Builder method for dependencies parameter.
         *
         * @param dependencies field to set
         * @return builder
         */
        public Builder withDependencies(ImmutableMap<String, String> dependencies) {
            this.dependencies = dependencies;
            return this;
        }

        /**
         * Builder method for dependencies parameter.
         *
         * @param dependencies field to set
         * @return builder
         */
        public Builder withDependencies(Map<String, String> dependencies) {
            this.dependencies = ImmutableMap.copyOf(dependencies);
            return this;
        }

        /**
         * Builder method of the builder.
         *
         * @return built class
         */
        public IFhirPackage build() {
            return new FhirPackage(this);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                this.canonicalURL, this.dependencies, this.name, this.npmPackage, this.sourceFile, this.version);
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
        final FhirPackage other = (FhirPackage) obj;
        return Objects.equals(this.canonicalURL, other.canonicalURL)
                && Objects.equals(this.dependencies, other.dependencies)
                && Objects.equals(this.name, other.name)
                && Objects.equals(this.npmPackage, other.npmPackage)
                && Objects.equals(this.sourceFile, other.sourceFile)
                && Objects.equals(this.version, other.version);
    }
}
