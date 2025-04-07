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
package org.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import jakarta.annotation.Generated;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Default implementation of {@link IClassAttribute}.
 */
public final class ClassAttribute implements IClassAttribute {

    private final String name;
    private final Optional<String> description;
    private final TypeName attributeType;
    private final boolean multiple;
    private final ImmutableList<IClassAttributeAnnotation> annotations;

    @Generated("SparkTools")
    private ClassAttribute(Builder builder) {
        this.name = builder.name;
        this.description = builder.description;
        this.attributeType = builder.attributeType;
        this.multiple = builder.multiple;
        this.annotations = ImmutableList.copyOf(builder.annotations);
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public Optional<String> getDescription() {
        return this.description;
    }

    @Override
    public TypeName getAttributeType() {
        return this.attributeType;
    }

    @Override
    public boolean isMultiple() {
        return this.multiple;
    }

    @Override
    public ImmutableList<IClassAttributeAnnotation> getAnnotations() {
        return this.annotations;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.annotations, this.attributeType, this.description, this.multiple, this.name);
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
        final ClassAttribute other = (ClassAttribute) obj;
        return Objects.equals(this.annotations, other.annotations)
                && Objects.equals(this.attributeType, other.attributeType)
                && Objects.equals(this.description, other.description)
                && this.multiple == other.multiple
                && Objects.equals(this.name, other.name);
    }

    @Override
    public String toString() {
        return "ClassAttribute [name=" + this.name + ", attributeType=" + this.attributeType + "]";
    }

    /**
     * Creates builder to build {@link ClassAttribute}.
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link ClassAttribute}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private String name;
        private Optional<String> description = Optional.empty();
        private TypeName attributeType;
        private boolean multiple;
        private final List<IClassAttributeAnnotation> annotations = new ArrayList<IClassAttributeAnnotation>();

        private Builder() {}

        /**
         * Builder method for name parameter.
         * @param name field to set
         * @return builder
         */
        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        /**
         * Builder method for description parameter.
         * @param description field to set
         * @return builder
         */
        public Builder withDescription(Optional<String> description) {
            this.description = description;
            return this;
        }

        /**
         * Builder method for attributeType parameter.
         * @param attributeType field to set
         * @return builder
         */
        public Builder withAttributeType(TypeName attributeType) {
            this.attributeType = attributeType;
            return this;
        }

        /**
         * Builder method for multiple parameter.
         * @param multiple field to set
         * @return builder
         */
        public Builder withMultiple(boolean multiple) {
            this.multiple = multiple;
            return this;
        }

        /**
         * Builder method for annotations parameter.
         * @param annotations  field to set
         * @return  builder
         */
        public Builder withAnnotations(Collection<IClassAttributeAnnotation> annotations) {
            this.annotations.addAll(annotations);
            return this;
        }

        /**
         * Builder method for annotations parameter.
         * @param annotation  field to set
         * @return  builder
         */
        public Builder withAnnotation(IClassAttributeAnnotation annotation) {
            this.annotations.add(annotation);
            return this;
        }

        /**
         * Builder method of the builder.
         * @return  built class
         */
        public IClassAttribute build() {
            return new ClassAttribute(this);
        }
    }
}
