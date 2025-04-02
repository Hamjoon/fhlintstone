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
import java.net.URI;
import java.util.Objects;
import java.util.Optional;

/**
 * This class describes the configuration used to generate an {@link Enum} for a
 * FHIR <a href="https://hl7.org/fhir/valueset.html">ValueSet</a>.
 */
public final class ValueSetEnumConfiguration {

    private final URI valueSet;
    private final Optional<String> targetNamespace;
    private final String enumName;

    @Generated("SparkTools")
    private ValueSetEnumConfiguration(Builder builder) {
        this.valueSet = builder.valueSet;
        this.targetNamespace = builder.targetNamespace;
        this.enumName = builder.enumName;
    }

    /**
     * @return the valueSet
     */
    public URI getValueSet() {
        return this.valueSet;
    }

    /**
     * @return the target namespace, if set
     */
    public Optional<String> getTargetNamespace() {
        return this.targetNamespace;
    }

    /**
     * @return the enum name
     */
    public String getEnumName() {
        return this.enumName;
    }

    /**
     * Creates builder to build {@link ValueSetEnumConfiguration}.
     *
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link ValueSetEnumConfiguration}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private URI valueSet;
        private Optional<String> targetNamespace = Optional.empty();
        private String enumName;

        private Builder() {}

        /**
         * Builder method for valueSet parameter.
         *
         * @param valueSet field to set
         * @return builder
         */
        public Builder withValueSet(URI valueSet) {
            this.valueSet = valueSet;
            return this;
        }

        /**
         * Builder method for targetNamespace parameter.
         *
         * @param targetNamespace field to set
         * @return builder
         */
        public Builder withTargetNamespace(Optional<String> targetNamespace) {
            this.targetNamespace = targetNamespace;
            return this;
        }

        /**
         * Builder method for targetNamespace parameter.
         *
         * @param targetNamespace field to set
         * @return builder
         */
        public Builder withTargetNamespace(String targetNamespace) {
            this.targetNamespace = Optional.of(targetNamespace);
            return this;
        }

        /**
         * Builder method for enumName parameter.
         *
         * @param enumName field to set
         * @return builder
         */
        public Builder withEnumName(String enumName) {
            this.enumName = enumName;
            return this;
        }

        /**
         * Builder method of the builder.
         *
         * @return built class
         */
        public ValueSetEnumConfiguration build() {
            return new ValueSetEnumConfiguration(this);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.enumName, this.targetNamespace, this.valueSet);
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
        final ValueSetEnumConfiguration other = (ValueSetEnumConfiguration) obj;
        return Objects.equals(this.enumName, other.enumName)
                && Objects.equals(this.targetNamespace, other.targetNamespace)
                && Objects.equals(this.valueSet, other.valueSet);
    }
}
