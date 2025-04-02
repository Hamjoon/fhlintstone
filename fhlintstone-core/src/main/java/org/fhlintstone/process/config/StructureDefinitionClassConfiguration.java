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
 * This class describes the configuration used to generate an {@link Class} for
 * a FHIR <a href=
 * "https://hl7.org/fhir/structuredefinition.html">StructureDefinition</a>.
 */
public final class StructureDefinitionClassConfiguration {

    private final URI structureDefinition;
    private final Optional<String> targetNamespace;
    private final String className;
    private final StructureClassInstantiation instantiation;

    @Generated("SparkTools")
    private StructureDefinitionClassConfiguration(Builder builder) {
        this.structureDefinition = builder.structureDefinition;
        this.targetNamespace = builder.targetNamespace;
        this.className = builder.className;
        this.instantiation = builder.instantiation;
    }

    /**
     * @return the structureDefinition
     */
    public URI getStructureDefinition() {
        return this.structureDefinition;
    }

    /**
     * @return the targetNamespace
     */
    public Optional<String> getTargetNamespace() {
        return this.targetNamespace;
    }

    /**
     * @return the className
     */
    public String getClassName() {
        return this.className;
    }

    /**
     * @return the instantiation
     */
    public StructureClassInstantiation getInstantiation() {
        return this.instantiation;
    }

    /**
     * Creates builder to build {@link StructureDefinitionClassConfiguration}.
     *
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link StructureDefinitionClassConfiguration}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private URI structureDefinition;
        private Optional<String> targetNamespace = Optional.empty();
        private String className;
        private StructureClassInstantiation instantiation;

        private Builder() {}

        /**
         * Builder method for structureDefinition parameter.
         *
         * @param structureDefinition field to set
         * @return builder
         */
        public Builder withStructureDefinition(URI structureDefinition) {
            this.structureDefinition = structureDefinition;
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
         * Builder method for className parameter.
         *
         * @param className field to set
         * @return builder
         */
        public Builder withClassName(String className) {
            this.className = className;
            return this;
        }

        /**
         * Builder method for instantiation parameter.
         *
         * @param instantiation field to set
         * @return builder
         */
        public Builder withInstantiation(StructureClassInstantiation instantiation) {
            this.instantiation = instantiation;
            return this;
        }

        /**
         * Builder method of the builder.
         *
         * @return built class
         */
        public StructureDefinitionClassConfiguration build() {
            return new StructureDefinitionClassConfiguration(this);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.className, this.instantiation, this.structureDefinition, this.targetNamespace);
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
        final StructureDefinitionClassConfiguration other = (StructureDefinitionClassConfiguration) obj;
        return Objects.equals(this.className, other.className)
                && this.instantiation == other.instantiation
                && Objects.equals(this.structureDefinition, other.structureDefinition)
                && Objects.equals(this.targetNamespace, other.targetNamespace);
    }
}
