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
package org.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import jakarta.annotation.Generated;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.fhlintstone.fhir.ClassAnnotation;
import org.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.hl7.fhir.instance.model.api.IBaseResource;

/**
 * An {@link ITypeInformationBuilder} for a type that is provided by the HAPI
 * framework.
 */
public final class TypeInformation implements ITypeInformation {

    private final URI resourceURI;
    private final IBaseResource resource;
    private final boolean generated;
    private final TypeName typeName;
    private final String definitionName;
    private final Optional<String> description;
    private final Optional<ClassAnnotation> classAnnotation;
    private final Optional<StructureDefinitionClassConfiguration> configuration;
    private final Optional<TypeName> parentTypeName;
    private final List<ITypeAttribute> attributes = new ArrayList<>();

    @Generated("SparkTools")
    private TypeInformation(Builder builder) {
        this.resourceURI = builder.resourceURI;
        this.resource = builder.resource;
        this.generated = builder.generated;
        this.typeName = builder.typeName;
        this.definitionName = builder.definitionName;
        this.description = builder.description;
        this.classAnnotation = builder.classAnnotation;
        this.configuration = builder.configuration;
        this.parentTypeName = builder.parentTypeName;
    }

    @Override
    public URI getResourceURI() {
        return this.resourceURI;
    }

    @Override
    public IBaseResource getResource() {
        return this.resource;
    }

    @Override
    public boolean isGenerated() {
        return this.generated;
    }

    @Override
    public String getDefinitionName() {
        return this.definitionName;
    }

    @Override
    public Optional<String> getDescription() {
        return this.description;
    }

    @Override
    public TypeName getTypeName() {
        return this.typeName;
    }

    @Override
    public Optional<ClassAnnotation> getClassAnnotation() {
        return this.classAnnotation;
    }

    @Override
    public Optional<StructureDefinitionClassConfiguration> getConfiguration() {
        return this.configuration;
    }

    @Override
    public Optional<TypeName> getParentTypeName() {
        return this.parentTypeName;
    }

    @Override
    public ImmutableList<ITypeAttribute> getAttributes() {
        return ImmutableList.copyOf(this.attributes);
    }

    /**
     * Adds an attribute to the type information.
     *
     * @param attribute the attribute to add
     */
    public void addAttribute(ITypeAttribute attribute) {
        this.attributes.add(attribute);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                this.attributes,
                this.classAnnotation,
                this.configuration,
                this.definitionName,
                this.description,
                this.generated,
                this.parentTypeName,
                this.resource,
                this.resourceURI,
                this.typeName);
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
        final TypeInformation other = (TypeInformation) obj;
        return Objects.equals(this.attributes, other.attributes)
                && Objects.equals(this.classAnnotation, other.classAnnotation)
                && Objects.equals(this.configuration, other.configuration)
                && Objects.equals(this.definitionName, other.definitionName)
                && Objects.equals(this.description, other.description)
                && this.generated == other.generated
                && Objects.equals(this.parentTypeName, other.parentTypeName)
                && Objects.equals(this.resource, other.resource)
                && Objects.equals(this.resourceURI, other.resourceURI)
                && Objects.equals(this.typeName, other.typeName);
    }

    /**
     * Creates builder to build {@link TypeInformation}.
     *
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link TypeInformation}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private URI resourceURI;
        private IBaseResource resource;
        private boolean generated;
        private TypeName typeName;
        private String definitionName;
        private Optional<String> description = Optional.empty();
        private Optional<ClassAnnotation> classAnnotation = Optional.empty();
        private Optional<StructureDefinitionClassConfiguration> configuration = Optional.empty();
        private Optional<TypeName> parentTypeName = Optional.empty();

        private Builder() {}

        /**
         * Builder method for resourceURI parameter.
         *
         * @param resourceURI field to set
         * @return builder
         */
        public Builder withResourceURI(URI resourceURI) {
            this.resourceURI = resourceURI;
            return this;
        }

        /**
         * Builder method for resource parameter.
         *
         * @param resource field to set
         * @return builder
         */
        public Builder withResource(IBaseResource resource) {
            this.resource = resource;
            return this;
        }

        /**
         * Builder method for generated parameter.
         *
         * @param generated field to set
         * @return builder
         */
        public Builder withGenerated(boolean generated) {
            this.generated = generated;
            return this;
        }

        /**
         * Builder method for typeName parameter.
         *
         * @param typeName field to set
         * @return builder
         */
        public Builder withTypeName(TypeName typeName) {
            this.typeName = typeName;
            return this;
        }

        /**
         * Builder method for definitionName parameter.
         *
         * @param definitionName field to set
         * @return builder
         */
        public Builder withDefinitionName(String definitionName) {
            this.definitionName = definitionName;
            return this;
        }

        /**
         * Builder method for description parameter.
         *
         * @param description field to set
         * @return builder
         */
        public Builder withDescription(Optional<String> description) {
            this.description = description;
            return this;
        }

        /**
         * Builder method for classAnnotation parameter.
         *
         * @param classAnnotation field to set
         * @return builder
         */
        public Builder withClassAnnotation(Optional<ClassAnnotation> classAnnotation) {
            this.classAnnotation = classAnnotation;
            return this;
        }

        /**
         * Builder method for configuration parameter.
         *
         * @param configuration field to set
         * @return builder
         */
        public Builder withConfiguration(Optional<StructureDefinitionClassConfiguration> configuration) {
            this.configuration = configuration;
            return this;
        }

        /**
         * Builder method for parentTypeName parameter.
         *
         * @param parentTypeName field to set
         * @return builder
         */
        public Builder withParentTypeName(Optional<TypeName> parentTypeName) {
            this.parentTypeName = parentTypeName;
            return this;
        }

        /**
         * Builder method of the builder.
         *
         * @return built class
         */
        public TypeInformation build() {
            return new TypeInformation(this);
        }
    }
}
