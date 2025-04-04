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

import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import jakarta.annotation.Generated;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Default implementation of {@link IClassAttributeAnnotation}.
 */
public final class ClassAttributeAnnotation implements IClassAttributeAnnotation {

    private final ClassName annotation;
    private final ImmutableMap<String, Object> parameters;

    @Generated("SparkTools")
    private ClassAttributeAnnotation(Builder builder) {
        this.annotation = builder.annotation;
        this.parameters = ImmutableMap.copyOf(builder.parameters);
    }

    @Override
    public ClassName getAnnotation() {
        return this.annotation;
    }

    @Override
    public ImmutableMap<String, Object> getParameters() {
        return this.parameters;
    }

    /**
     * Creates builder to build {@link ClassAttributeAnnotation}.
     *
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link ClassAttributeAnnotation}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private ClassName annotation;
        private Map<String, Object> parameters = new HashMap<>();

        private Builder() {}

        /**
         * Builder method for annotation parameter.
         *
         * @param annotation field to set
         * @return builder
         */
        public Builder withAnnotation(ClassName annotation) {
            this.annotation = annotation;
            return this;
        }

        /**
         * Builder method for parameters parameter.
         *
         * @param parameters field to set
         * @return builder
         */
        public Builder withParameters(Map<String, Object> parameters) {
            this.parameters = parameters;
            return this;
        }

        /**
         * Builder method for parameters parameter.
         *
         * @param name  the parameter name
         * @param value the parameter values
         * @return builder
         */
        public Builder withParameter(String name, String value) {
            this.parameters.put(name, value);
            return this;
        }

        /**
         * Builder method for parameters parameter.
         *
         * @param name  the parameter name
         * @param value the parameter values
         * @return builder
         */
        public Builder withParameter(String name, Integer value) {
            this.parameters.put(name, value);
            return this;
        }

        /**
         * Builder method for parameters parameter.
         *
         * @param name  the parameter name
         * @param value the parameter values
         * @return builder
         */
        public Builder withParameter(String name, Boolean value) {
            this.parameters.put(name, value);
            return this;
        }

        /**
         * Builder method for parameters parameter.
         *
         * @param name  the parameter name
         * @param value the parameter values
         * @return builder
         */
        public Builder withParameter(String name, TypeName value) {
            this.parameters.put(name, value);
            return this;
        }

        /**
         * Builder method for parameters parameter.
         *
         * @param name  the parameter name
         * @param value the parameter values
         * @return builder
         */
        public Builder withParameter(String name, TypeName[] value) {
            this.parameters.put(name, value);
            return this;
        }

        /**
         * Builder method of the builder.
         *
         * @return built class
         */
        public IClassAttributeAnnotation build() {
            return new ClassAttributeAnnotation(this);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.annotation, this.parameters);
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
        final ClassAttributeAnnotation other = (ClassAttributeAnnotation) obj;
        return Objects.equals(this.annotation, other.annotation) && Objects.equals(this.parameters, other.parameters);
    }

    @Override
    public String toString() {
        return "ClassAttributeAnnotation [annotation=" + this.annotation + ", parameters=" + this.parameters + "]";
    }
}
