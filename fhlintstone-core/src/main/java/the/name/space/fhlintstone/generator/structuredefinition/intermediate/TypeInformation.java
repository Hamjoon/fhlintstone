package the.name.space.fhlintstone.generator.structuredefinition.intermediate;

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

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;

import jakarta.annotation.Generated;
import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.generator.structuredefinition.code.ClassAnnotation;
import the.name.space.fhlintstone.process.config.StructureDefinitionClassConfiguration;

/**
 * An {@link ITypeInformationBuilder} for a type that is provided by the HAPI
 * framework.
 */
public final class TypeInformation implements ITypeInformation {

	private final URI resourceURI;
	private final IBaseResource resource;
	private final IStructureDefinitionAccessor accessor;
	private final boolean generated;
	private final TypeName typeName;
	private final Optional<ClassAnnotation> classAnnotation;
	private final Optional<StructureDefinitionClassConfiguration> configuration;
	private final Optional<ITypeInformation> parentType;
	private final List<ITypeAttribute> attributes = new ArrayList<>();

	@Generated("SparkTools")
	private TypeInformation(Builder builder) {
		this.resourceURI = builder.resourceURI;
		this.resource = builder.resource;
		this.accessor = builder.accessor;
		this.generated = builder.generated;
		this.typeName = builder.typeName;
		this.classAnnotation = builder.classAnnotation;
		this.configuration = builder.configuration;
		this.parentType = builder.parentType;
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
	public IStructureDefinitionAccessor getAccessor() {
		return this.accessor;
	}

	@Override
	public boolean isGenerated() {
		return this.generated;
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
	public Optional<ITypeInformation> getParentType() {
		return this.parentType;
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
		private IStructureDefinitionAccessor accessor;
		private boolean generated;
		private TypeName typeName;
		private Optional<ClassAnnotation> classAnnotation = Optional.empty();
		private Optional<StructureDefinitionClassConfiguration> configuration = Optional.empty();
		private Optional<ITypeInformation> parentType = Optional.empty();

		private Builder() {
		}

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
		 * Builder method for accessor parameter.
		 *
		 * @param accessor field to set
		 * @return builder
		 */
		public Builder withAccessor(IStructureDefinitionAccessor accessor) {
			this.accessor = accessor;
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
		 * Builder method for parentType parameter.
		 *
		 * @param parentType field to set
		 * @return builder
		 */
		public Builder withParentType(Optional<ITypeInformation> parentType) {
			this.parentType = parentType;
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

	@Override
	public int hashCode() {
		return Objects
			.hash(this.accessor, this.attributes, this.classAnnotation, this.configuration, this.generated,
					this.parentType, this.resource, this.resourceURI, this.typeName);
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
		return Objects.equals(this.accessor, other.accessor) && Objects.equals(this.attributes, other.attributes)
				&& Objects.equals(this.classAnnotation, other.classAnnotation)
				&& Objects.equals(this.configuration, other.configuration) && this.generated == other.generated
				&& Objects.equals(this.parentType, other.parentType) && Objects.equals(this.resource, other.resource)
				&& Objects.equals(this.resourceURI, other.resourceURI) && Objects.equals(this.typeName, other.typeName);
	}

}
