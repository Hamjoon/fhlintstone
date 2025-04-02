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
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.fhlintstone.accessors.structuredefinition.IElementDefinitionAccessor;

/**
 * Default implementation of {@link ITypeAttribute}.
 */
public final class TypeAttribute implements ITypeAttribute {

    private final String javaName;
    private final String fhirName;
    private final IElementDefinitionAccessor element;
    private final int min;
    private final int max;
    private final TypeName attributeType;
    private final ImmutableList<TypeName> modelTypes;
    private final boolean extension;
    private final boolean modifier;
    private final Optional<String> extensionUrl;
    private final Optional<String> definition;
    private final Optional<String> shortDefinition;
    private final Optional<String> bindingValueSet;

    @Generated("SparkTools")
    private TypeAttribute(Builder builder) {
        this.javaName = builder.javaName;
        this.fhirName = builder.fhirName;
        this.element = builder.element;
        this.min = builder.min;
        this.max = builder.max;
        this.attributeType = builder.attributeType;
        this.modelTypes = ImmutableList.copyOf(builder.modelTypes);
        this.extension = builder.extension;
        this.modifier = builder.modifier;
        this.extensionUrl = builder.extensionUrl;
        this.definition = builder.definition;
        this.shortDefinition = builder.shortDefinition;
        this.bindingValueSet = builder.bindingValueSet;
    }

    @Override
    public String getJavaName() {
        return this.javaName;
    }

    @Override
    public String getFhirName() {
        return this.fhirName;
    }

    @Override
    public IElementDefinitionAccessor getElement() {
        return this.element;
    }

    @Override
    public int getMin() {
        return this.min;
    }

    @Override
    public int getMax() {
        return this.max;
    }

    @Override
    public TypeName getAttributeType() {
        return this.attributeType;
    }

    @Override
    public ImmutableList<TypeName> getModelTypes() {
        return this.modelTypes;
    }

    @Override
    public boolean isExtension() {
        return this.extension;
    }

    @Override
    public boolean isModifier() {
        return this.modifier;
    }

    @Override
    public Optional<String> getExtensionUrl() {
        return this.extensionUrl;
    }

    @Override
    public Optional<String> getDefinition() {
        return this.definition;
    }

    @Override
    public Optional<String> getShortDefinition() {
        return this.shortDefinition;
    }

    @Override
    public Optional<String> getBindingValueSet() {
        return this.bindingValueSet;
    }

    @Override
    public String toString() {
        return "TypeAttribute [javaName=" + this.javaName + ", fhirName=" + this.fhirName + ", definition="
                + this.definition + "]";
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                this.attributeType,
                this.bindingValueSet,
                this.definition,
                this.element,
                this.extension,
                this.extensionUrl,
                this.fhirName,
                this.javaName,
                this.max,
                this.min,
                this.modelTypes,
                this.modifier,
                this.shortDefinition);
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
        final TypeAttribute other = (TypeAttribute) obj;
        return Objects.equals(this.attributeType, other.attributeType)
                && Objects.equals(this.bindingValueSet, other.bindingValueSet)
                && Objects.equals(this.definition, other.definition)
                && Objects.equals(this.element, other.element)
                && this.extension == other.extension
                && Objects.equals(this.extensionUrl, other.extensionUrl)
                && Objects.equals(this.fhirName, other.fhirName)
                && Objects.equals(this.javaName, other.javaName)
                && this.max == other.max
                && this.min == other.min
                && Objects.equals(this.modelTypes, other.modelTypes)
                && this.modifier == other.modifier
                && Objects.equals(this.shortDefinition, other.shortDefinition);
    }

    /**
     * Creates builder to build {@link TypeAttribute}.
     *
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link TypeAttribute}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private String javaName;
        private String fhirName;
        private IElementDefinitionAccessor element;
        private int min;
        private int max;
        private TypeName attributeType;
        private final List<TypeName> modelTypes = new ArrayList<>();
        private boolean extension;
        private boolean modifier;
        private Optional<String> extensionUrl = Optional.empty();
        private Optional<String> definition = Optional.empty();
        private Optional<String> shortDefinition = Optional.empty();
        private Optional<String> bindingValueSet = Optional.empty();

        private Builder() {}

        /**
         * Builder method for javaName parameter.
         *
         * @param javaName field to set
         * @return builder
         */
        public Builder withJavaName(String javaName) {
            this.javaName = javaName;
            return this;
        }

        /**
         * Builder method for fhirName parameter.
         *
         * @param fhirName field to set
         * @return builder
         */
        public Builder withFhirName(String fhirName) {
            this.fhirName = fhirName;
            return this;
        }

        /**
         * Builder method for element parameter.
         *
         * @param element field to set
         * @return builder
         */
        public Builder withElement(IElementDefinitionAccessor element) {
            this.element = element;
            return this;
        }

        /**
         * Builder method for min parameter.
         *
         * @param min field to set
         * @return builder
         */
        public Builder withMin(int min) {
            this.min = min;
            return this;
        }

        /**
         * Builder method for max parameter.
         *
         * @param max field to set
         * @return builder
         */
        public Builder withMax(int max) {
            this.max = max;
            return this;
        }

        /**
         * Builder method for attributeType parameter.
         *
         * @param attributeType field to set
         * @return builder
         */
        public Builder withAttributeType(TypeName attributeType) {
            this.attributeType = attributeType;
            return this;
        }

        /**
         * Builder method for modelTypes parameter.
         *
         * @param modelTypes field to set
         * @return builder
         */
        public Builder withModelTypes(Collection<TypeName> modelTypes) {
            this.modelTypes.addAll(modelTypes);
            return this;
        }

        /**
         * Builder method for modelTypes parameter.
         *
         * @param modelType field to set
         * @return builder
         */
        public Builder withModelType(TypeName modelType) {
            this.modelTypes.add(modelType);
            return this;
        }

        /**
         * Builder method for extension parameter.
         *
         * @param extension field to set
         * @return builder
         */
        public Builder withExtension(boolean extension) {
            this.extension = extension;
            return this;
        }

        /**
         * Builder method for modifier parameter.
         *
         * @param modifier field to set
         * @return builder
         */
        public Builder withModifier(boolean modifier) {
            this.modifier = modifier;
            return this;
        }

        /**
         * Builder method for extensionUrl parameter.
         *
         * @param extensionUrl field to set
         * @return builder
         */
        public Builder withExtensionUrl(Optional<String> extensionUrl) {
            this.extensionUrl = extensionUrl;
            return this;
        }

        /**
         * Builder method for definition parameter.
         *
         * @param definition field to set
         * @return builder
         */
        public Builder withDefinition(Optional<String> definition) {
            this.definition = definition;
            return this;
        }

        /**
         * Builder method for shortDefinition parameter.
         *
         * @param shortDefinition field to set
         * @return builder
         */
        public Builder withShortDefinition(Optional<String> shortDefinition) {
            this.shortDefinition = shortDefinition;
            return this;
        }

        /**
         * Builder method for bindingValueSet parameter.
         *
         * @param bindingValueSet field to set
         * @return builder
         */
        public Builder withBindingValueSet(Optional<String> bindingValueSet) {
            this.bindingValueSet = bindingValueSet;
            return this;
        }

        /**
         * Builder method of the builder.
         *
         * @return built class
         */
        public TypeAttribute build() {
            return new TypeAttribute(this);
        }
    }
}
