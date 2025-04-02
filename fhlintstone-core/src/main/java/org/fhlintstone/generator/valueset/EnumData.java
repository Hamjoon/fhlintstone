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
package org.fhlintstone.generator.valueset;

/*-
 * #%L
 * Fhlintstone FHIR implementation generator
 * %%
 * Copyright (C) 2025 Fhlintstone authors and contributors
 * %%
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
 * #L%
 */

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import jakarta.annotation.Generated;
import java.util.Objects;
import java.util.Optional;

/**
 * The information transferred from the {@link IValueSetGenerator} to the
 * {@link ICodeEmitter}.
 */
public final class EnumData {

    private final ClassName className;
    private final String valueSetName;
    private final String valueSetURL;
    private final Optional<String> description;
    private final TypeName codingType;
    private final String outputPath;
    private final ImmutableList<EnumConstant> enumConstants;

    @Generated("SparkTools")
    private EnumData(Builder builder) {
        this.className = builder.className;
        this.valueSetName = builder.valueSetName;
        this.valueSetURL = builder.valueSetURL;
        this.description = builder.description;
        this.codingType = builder.codingType;
        this.outputPath = builder.outputPath;
        this.enumConstants = builder.enumConstants;
    }

    /**
     * @return the className
     */
    public ClassName getClassName() {
        return this.className;
    }

    /**
     * @return the valueSetName
     */
    public String getValueSetName() {
        return this.valueSetName;
    }

    /**
     * @return the valueSetURL
     */
    public String getValueSetURL() {
        return this.valueSetURL;
    }

    /**
     * @return the description
     */
    public Optional<String> getDescription() {
        return this.description;
    }

    /**
     * @return the codingType
     */
    public TypeName getCodingType() {
        return this.codingType;
    }

    /**
     * @return the outputPath
     */
    public String getOutputPath() {
        return this.outputPath;
    }

    /**
     * @return the enumConstants
     */
    public ImmutableList<EnumConstant> getEnumConstants() {
        return this.enumConstants;
    }

    /**
     * Creates builder to build {@link EnumData}.
     *
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link EnumData}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private ClassName className;
        private String valueSetName;
        private String valueSetURL;
        private Optional<String> description = Optional.empty();
        private TypeName codingType;
        private String outputPath;
        private ImmutableList<EnumConstant> enumConstants;

        private Builder() {}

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
         * Builder method for valueSetName parameter.
         *
         * @param valueSetName field to set
         * @return builder
         */
        public Builder withValueSetName(String valueSetName) {
            this.valueSetName = valueSetName;
            return this;
        }

        /**
         * Builder method for valueSetURL parameter.
         *
         * @param valueSetURL field to set
         * @return builder
         */
        public Builder withValueSetURL(String valueSetURL) {
            this.valueSetURL = valueSetURL;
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
         * Builder method for codingType parameter.
         *
         * @param codingType field to set
         * @return builder
         */
        public Builder withCodingType(TypeName codingType) {
            this.codingType = codingType;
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
         * Builder method for enumConstants parameter.
         *
         * @param enumConstants field to set
         * @return builder
         */
        public Builder withEnumConstants(ImmutableList<EnumConstant> enumConstants) {
            this.enumConstants = enumConstants;
            return this;
        }

        /**
         * Builder method of the builder.
         *
         * @return built class
         */
        public EnumData build() {
            return new EnumData(this);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                this.className,
                this.codingType,
                this.description,
                this.enumConstants,
                this.outputPath,
                this.valueSetName,
                this.valueSetURL);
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
        final EnumData other = (EnumData) obj;
        return Objects.equals(this.className, other.className)
                && Objects.equals(this.codingType, other.codingType)
                && Objects.equals(this.description, other.description)
                && Objects.equals(this.enumConstants, other.enumConstants)
                && Objects.equals(this.outputPath, other.outputPath)
                && Objects.equals(this.valueSetName, other.valueSetName)
                && Objects.equals(this.valueSetURL, other.valueSetURL);
    }
}
