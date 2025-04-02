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

import jakarta.annotation.Generated;
import java.util.Objects;
import java.util.Optional;

/**
 * An enum constant representing a ValueSet value.
 */
public final class EnumConstant {

    private final String constantName;
    private final String code;
    private final String system;
    private final Optional<String> display;

    @Generated("SparkTools")
    private EnumConstant(Builder builder) {
        this.constantName = builder.constantName;
        this.code = builder.code;
        this.system = builder.system;
        this.display = builder.display;
    }

    /**
     * @return the constantName
     */
    public String getConstantName() {
        return this.constantName;
    }

    /**
     * @return the code
     */
    public String getCode() {
        return this.code;
    }

    /**
     * @return the system
     */
    public String getSystem() {
        return this.system;
    }

    /**
     * @return the display text
     */
    public Optional<String> getDisplay() {
        return this.display;
    }

    /**
     * Creates builder to build {@link EnumConstant}.
     *
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link EnumConstant}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private String constantName;
        private String code;
        private String system;
        private Optional<String> display = Optional.empty();

        private Builder() {}

        /**
         * Builder method for constantName parameter.
         *
         * @param constantName field to set
         * @return builder
         */
        public Builder withConstantName(String constantName) {
            this.constantName = constantName;
            return this;
        }

        /**
         * Builder method for code parameter.
         *
         * @param code field to set
         * @return builder
         */
        public Builder withCode(String code) {
            this.code = code;
            return this;
        }

        /**
         * Builder method for system parameter.
         *
         * @param system field to set
         * @return builder
         */
        public Builder withSystem(String system) {
            this.system = system;
            return this;
        }

        /**
         * Builder method for display parameter.
         *
         * @param display field to set
         * @return builder
         */
        public Builder withDisplay(Optional<String> display) {
            this.display = display;
            return this;
        }

        /**
         * Builder method of the builder.
         *
         * @return built class
         */
        public EnumConstant build() {
            return new EnumConstant(this);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.code, this.constantName, this.display, this.system);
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
        final EnumConstant other = (EnumConstant) obj;
        return Objects.equals(this.code, other.code)
                && Objects.equals(this.constantName, other.constantName)
                && Objects.equals(this.display, other.display)
                && Objects.equals(this.system, other.system);
    }
}
