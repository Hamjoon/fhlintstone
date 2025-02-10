package the.name.space.fhlintstone.generator.structuredefinition;

import java.net.URI;

import org.hl7.fhir.instance.model.api.IBaseResource;

import com.palantir.javapoet.TypeName;

import jakarta.annotation.Generated;

/**
 * An {@link ITypeInformationBuilder} for a type that is provided by the HAPI
 * framework.
 */
public class TypeInformation implements ITypeInformation {

	private final URI resourceURI;
	private final IBaseResource resource;
	private final boolean generated;
	private final TypeName typeName;

	@Generated("SparkTools")
	private TypeInformation(Builder builder) {
		this.resourceURI = builder.resourceURI;
		this.resource = builder.resource;
		this.generated = builder.generated;
		this.typeName = builder.typeName;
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
	public TypeName getTypeName() {
		return this.typeName;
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
		 * Builder method of the builder.
		 *
		 * @return built class
		 */
		public TypeInformation build() {
			return new TypeInformation(this);
		}
	}

}
