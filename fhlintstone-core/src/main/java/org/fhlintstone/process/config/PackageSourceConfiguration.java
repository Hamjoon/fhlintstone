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

import jakarta.annotation.Generated;
import java.io.File;
import java.util.Objects;
import java.util.Optional;

/**
 * The configuration of a package source (currently always a file, but might be
 * extended to cover e.g. package downloads in the future).
 */
public final class PackageSourceConfiguration {

    private final Optional<File> sourceFile;

    @Generated("SparkTools")
    private PackageSourceConfiguration(Builder builder) {
        this.sourceFile = builder.sourceFile;
    }

    /**
     * Returns the package source file, if any.
     *
     * @return the package source file, if any
     */
    public Optional<File> getSourceFile() {
        return this.sourceFile;
    }

    /**
     * Creates builder to build {@link PackageSourceConfiguration}.
     *
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link PackageSourceConfiguration}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private Optional<File> sourceFile = Optional.empty();

        private Builder() {}

        /**
         * Builder method for sourceFile parameter.
         *
         * @param sourceFile field to set
         * @return builder
         */
        public Builder withSourceFile(Optional<File> sourceFile) {
            this.sourceFile = sourceFile;
            return this;
        }

        /**
         * Builder method for sourceFile parameter.
         *
         * @param sourceFile field to set
         * @return builder
         */
        public Builder withSourceFile(File sourceFile) {
            this.sourceFile = Optional.of(sourceFile);
            return this;
        }

        /**
         * Builder method of the builder.
         *
         * @return built class
         */
        public PackageSourceConfiguration build() {
            return new PackageSourceConfiguration(this);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.sourceFile);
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
        final PackageSourceConfiguration other = (PackageSourceConfiguration) obj;
        return Objects.equals(this.sourceFile, other.sourceFile);
    }
}
