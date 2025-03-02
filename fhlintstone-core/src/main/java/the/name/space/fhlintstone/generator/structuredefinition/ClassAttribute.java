package the.name.space.fhlintstone.generator.structuredefinition;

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

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;

import jakarta.annotation.Generated;

/**
 * An attribute of a generated class that is described by {@link ClassData}.
 */
public final class ClassAttribute {

	private final String name;
	private final Optional<String> description;
	private final TypeName attributeType;
	private final ImmutableList<ClassAttributeAnnotation> annotations;

	@Generated("SparkTools")
	private ClassAttribute(Builder builder) {
		this.name = builder.name;
		this.description = builder.description;
		this.attributeType = builder.attributeType;
		this.annotations = ImmutableList.copyOf(builder.annotations);
	}

	/**
	 * @return the name
	 */
	public String getName() {
		return this.name;
	}

	/**
	 * @return the description of the attribute
	 */
	public Optional<String> getDescription() {
		return this.description;
	}

	/**
	 * @return the attributeType
	 */
	public TypeName getAttributeType() {
		return this.attributeType;
	}

	/**
	 * @return the annotations
	 */
	public ImmutableList<ClassAttributeAnnotation> getAnnotations() {
		return this.annotations;
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.annotations, this.attributeType, this.description, this.name);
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
				&& Objects.equals(this.description, other.description) && Objects.equals(this.name, other.name);
	}

	@Override
	public String toString() {
		return "ClassAttribute [name=" + this.name + ", attributeType=" + this.attributeType + "]";
	}

	/**
	 * Creates builder to build {@link ClassAttribute}.
	 *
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
		private Optional<String> description;
		private TypeName attributeType;
		private final List<ClassAttributeAnnotation> annotations = new ArrayList<>();

		private Builder() {
		}

		/**
		 * Builder method for name parameter.
		 *
		 * @param name field to set
		 * @return builder
		 */
		public Builder withName(String name) {
			this.name = name;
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
		 * Builder method for annotations parameter.
		 *
		 * @param annotations field to set
		 * @return builder
		 */
		public Builder withAnnotations(Collection<ClassAttributeAnnotation> annotations) {
			this.annotations.addAll(annotations);
			return this;
		}

		/**
		 * Builder method for annotations parameter.
		 *
		 * @param annotation field to set
		 * @return builder
		 */
		public Builder withAnnotation(ClassAttributeAnnotation annotation) {
			this.annotations.add(annotation);
			return this;
		}

		/**
		 * Builder method of the builder.
		 *
		 * @return built class
		 */
		public ClassAttribute build() {
			return new ClassAttribute(this);
		}
	}

}
