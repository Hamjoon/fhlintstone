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
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import jakarta.annotation.Generated;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.fhlintstone.fhir.ClassAnnotation;

/**
 * Default implementation of {@link IClassData}.
 */
public final class ClassData implements IClassData {

    private final String outputPath;
    private final ClassName className;
    private final TypeName superclassName;
    private final boolean abstractClasss;
    private final String structureDefinitionName;
    private final String structureDefinitionURL;
    private final Optional<String> description;
    private final Optional<ClassAnnotation> classAnnotation;
    private final List<IClassAttribute> attributes = new ArrayList<>();

    @Generated("SparkTools")
    private ClassData(Builder builder) {
        this.outputPath = builder.outputPath;
        this.className = builder.className;
        this.superclassName = builder.superclassName;
        this.abstractClasss = builder.abstractClasss;
        this.structureDefinitionName = builder.structureDefinitionName;
        this.structureDefinitionURL = builder.structureDefinitionURL;
        this.description = builder.description;
        this.classAnnotation = builder.classAnnotation;
    }

    @Override
    public String getOutputPath() {
        return this.outputPath;
    }

    @Override
    public ClassName getClassName() {
        return this.className;
    }

    @Override
    public TypeName getSuperclassName() {
        return this.superclassName;
    }

    @Override
    public boolean isAbstractClasss() {
        return this.abstractClasss;
    }

    @Override
    public String getStructureDefinitionName() {
        return this.structureDefinitionName;
    }

    @Override
    public String getStructureDefinitionURL() {
        return this.structureDefinitionURL;
    }

    @Override
    public Optional<String> getDescription() {
        return this.description;
    }

    @Override
    public Optional<ClassAnnotation> getClassAnnotation() {
        return this.classAnnotation;
    }

    @Override
    public ImmutableList<IClassAttribute> getAttributes() {
        return ImmutableList.copyOf(this.attributes);
    }

    /**
     * Adds an attribute to the class.
     *
     * @param attribute the attribute to add
     */
    public void addAttribute(IClassAttribute attribute) {
        this.attributes.add(attribute);
    }

    /**
     * Creates builder to build {@link ClassData}.
     *
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link ClassData}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private String outputPath;
        private ClassName className;
        private TypeName superclassName;
        private boolean abstractClasss;
        private String structureDefinitionName;
        private String structureDefinitionURL;
        private Optional<String> description = Optional.empty();
        private Optional<ClassAnnotation> classAnnotation = Optional.empty();

        private Builder() {}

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
         * Builder method for className parameter.
         *
         * @param className field to set
         * @return builder
         */
        public Builder withClassName(ClassName className) {
            this.className = className;
            return this;
        }

        /**
         * Builder method for superclassName parameter.
         *
         * @param superclassName field to set
         * @return builder
         */
        public Builder withSuperclassName(TypeName superclassName) {
            this.superclassName = superclassName;
            return this;
        }

        /**
         * Builder method for abstractClasss parameter.
         *
         * @param abstractClasss field to set
         * @return builder
         */
        public Builder withAbstractClasss(boolean abstractClasss) {
            this.abstractClasss = abstractClasss;
            return this;
        }

        /**
         * Builder method for structureDefinitionName parameter.
         *
         * @param structureDefinitionName field to set
         * @return builder
         */
        public Builder withStructureDefinitionName(String structureDefinitionName) {
            this.structureDefinitionName = structureDefinitionName;
            return this;
        }

        /**
         * Builder method for structureDefinitionURL parameter.
         *
         * @param structureDefinitionURL field to set
         * @return builder
         */
        public Builder withStructureDefinitionURL(String structureDefinitionURL) {
            this.structureDefinitionURL = structureDefinitionURL;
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
         * Builder method of the builder.
         *
         * @return built class
         */
        public ClassData build() {
            return new ClassData(this);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                this.abstractClasss,
                this.attributes,
                this.classAnnotation,
                this.className,
                this.description,
                this.outputPath,
                this.structureDefinitionName,
                this.structureDefinitionURL,
                this.superclassName);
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
        final ClassData other = (ClassData) obj;
        return this.abstractClasss == other.abstractClasss
                && Objects.equals(this.attributes, other.attributes)
                && Objects.equals(this.classAnnotation, other.classAnnotation)
                && Objects.equals(this.className, other.className)
                && Objects.equals(this.description, other.description)
                && Objects.equals(this.outputPath, other.outputPath)
                && Objects.equals(this.structureDefinitionName, other.structureDefinitionName)
                && Objects.equals(this.structureDefinitionURL, other.structureDefinitionURL)
                && Objects.equals(this.superclassName, other.superclassName);
    }
}
