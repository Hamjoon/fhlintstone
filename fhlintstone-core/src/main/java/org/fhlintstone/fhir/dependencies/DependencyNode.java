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
package org.fhlintstone.fhir.dependencies;

import com.palantir.javapoet.TypeName;
import jakarta.annotation.Generated;
import java.net.URI;
import java.util.Objects;
import java.util.Optional;
import org.fhlintstone.packages.FhirResourceType;
import org.hl7.fhir.instance.model.api.IBaseResource;

/**
 * Default implementation of {@link IDependencyNode}.
 */
public final class DependencyNode implements IDependencyNode {

    private final URI resourceURI;
    private final Optional<IBaseResource> resource;
    private final Optional<FhirResourceType> resourceType;
    private final Optional<TypeName> frameworkType;

    @Generated("SparkTools")
    private DependencyNode(Builder builder) {
        this.resourceURI = builder.resourceURI;
        this.resource = builder.resource;
        this.resourceType = builder.resourceType;
        this.frameworkType = builder.frameworkType;
    }

    @Override
    public URI getResourceURI() {
        return this.resourceURI;
    }

    @Override
    public Optional<IBaseResource> getResource() {
        return this.resource;
    }

    @Override
    public Optional<FhirResourceType> getResourceType() {
        return this.resourceType;
    }

    @Override
    public Optional<TypeName> getFrameworkType() {
        return this.frameworkType;
    }

    @Override
    public String toString() {
        if (this.frameworkType.isPresent()) {
            return "DependencyNode [resourceURI=" + this.resourceURI + ", frameworkType" + this.frameworkType.get()
                    + "]";
        } else {
            return "DependencyNode [resourceURI=" + this.resourceURI + "]";
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.frameworkType, this.resource, this.resourceType, this.resourceURI);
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
        final DependencyNode other = (DependencyNode) obj;
        return Objects.equals(this.frameworkType, other.frameworkType)
                && Objects.equals(this.resource, other.resource)
                && Objects.equals(this.resourceType, other.resourceType)
                && Objects.equals(this.resourceURI, other.resourceURI);
    }

    /**
     * Creates builder to build {@link DependencyNode}.
     *
     * @return created builder
     */
    @Generated("SparkTools")
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder to build {@link DependencyNode}.
     */
    @Generated("SparkTools")
    public static final class Builder {
        private URI resourceURI;
        private Optional<IBaseResource> resource = Optional.empty();
        private Optional<FhirResourceType> resourceType = Optional.empty();
        private Optional<TypeName> frameworkType = Optional.empty();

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
        public Builder withResource(Optional<IBaseResource> resource) {
            this.resource = resource;
            return this;
        }

        /**
         * Builder method for resourceType parameter.
         *
         * @param resourceType field to set
         * @return builder
         */
        public Builder withResourceType(Optional<FhirResourceType> resourceType) {
            this.resourceType = resourceType;
            return this;
        }

        /**
         * Builder method for frameworkType parameter.
         *
         * @param frameworkType field to set
         * @return builder
         */
        public Builder withFrameworkType(Optional<TypeName> frameworkType) {
            this.frameworkType = frameworkType;
            return this;
        }

        /**
         * Builder method of the builder.
         *
         * @return built class
         */
        public DependencyNode build() {
            return new DependencyNode(this);
        }
    }
}
