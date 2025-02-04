package the.name.space.fhlintstone.dependencies;

import java.net.URI;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

import com.palantir.javapoet.ClassName;

import jakarta.annotation.Generated;
import the.name.space.fhlintstone.packages.FhirResourceType;

/**
 * Default implementation of {@link INode}.
 */
public class Node implements INode {

	private final IBaseResource resource;
	private final FhirResourceType resourceType;
	private final URI resourceURI;
	private final Optional<ClassName> frameworkClass;

	@Generated("SparkTools")
	private Node(Builder builder) {
		this.resource = builder.resource;
		this.resourceType = builder.resourceType;
		this.resourceURI = builder.resourceURI;
		this.frameworkClass = builder.frameworkClass;
	}

	@Override
	public IBaseResource getResource() {
		return this.resource;
	}

	@Override
	public FhirResourceType getResourceType() {
		return this.resourceType;
	}

	@Override
	public URI getResourceURI() {
		return this.resourceURI;
	}

	@Override
	public Optional<ClassName> getFrameworkClass() {
		return this.frameworkClass;
	}

	/**
	 * Creates builder to build {@link Node}.
	 * @return created builder
	 */
	@Generated("SparkTools")
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Builder to build {@link Node}.
	 */
	@Generated("SparkTools")
	public static final class Builder {
		private IBaseResource resource;
		private FhirResourceType resourceType;
		private URI resourceURI;
		private Optional<ClassName> frameworkClass = Optional.empty();

		private Builder() {
		}

		/**
		 * Builder method for resource parameter.
		 * @param resource field to set
		 * @return builder
		 */
		public Builder withResource(IBaseResource resource) {
			this.resource = resource;
			return this;
		}

		/**
		 * Builder method for resourceType parameter.
		 * @param resourceType field to set
		 * @return builder
		 */
		public Builder withResourceType(FhirResourceType resourceType) {
			this.resourceType = resourceType;
			return this;
		}

		/**
		 * Builder method for resourceURI parameter.
		 * @param resourceURI field to set
		 * @return builder
		 */
		public Builder withResourceURI(URI resourceURI) {
			this.resourceURI = resourceURI;
			return this;
		}

		/**
		 * Builder method for frameworkClass parameter.
		 * @param frameworkClass field to set
		 * @return builder
		 */
		public Builder withFrameworkClass(Optional<ClassName> frameworkClass) {
			this.frameworkClass = frameworkClass;
			return this;
		}

		/**
		 * Builder method of the builder.
		 * @return built class
		 */
		public Node build() {
			return new Node(this);
		}
	}


}
