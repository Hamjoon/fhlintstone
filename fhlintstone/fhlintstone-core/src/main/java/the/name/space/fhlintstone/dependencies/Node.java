package the.name.space.fhlintstone.dependencies;

import java.net.URI;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

import com.palantir.javapoet.ClassName;

import jakarta.annotation.Generated;

/**
 * Default implementation of {@link INode}.
 */
public class Node implements INode {

	private final Optional<IBaseResource> resource;
	private final URI resourceURI;
	private final Optional<ClassName> frameworkClass;

	@Generated("SparkTools")
	private Node(Builder builder) {
		this.resource = builder.resource;
		this.resourceURI = builder.resourceURI;
		this.frameworkClass = builder.frameworkClass;
	}

	@Override
	public Optional<IBaseResource> getResource() {
		return this.resource;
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
	 *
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
		private Optional<IBaseResource> resource = Optional.empty();
		private URI resourceURI;
		private Optional<ClassName> frameworkClass = Optional.empty();

		private Builder() {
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
		 * Builder method for frameworkClass parameter.
		 *
		 * @param frameworkClass field to set
		 * @return builder
		 */
		public Builder withFrameworkClass(Optional<ClassName> frameworkClass) {
			this.frameworkClass = frameworkClass;
			return this;
		}

		/**
		 * Builder method of the builder.
		 *
		 * @return built class
		 */
		public Node build() {
			return new Node(this);
		}
	}

	@Override
	public String toString() {
		if (this.frameworkClass.isPresent()) {
			return "Node [resourceURI=" + this.resourceURI + ", frameworkClass=" + this.frameworkClass.get() + "]";
		} else {
			return "Node [resourceURI=" + this.resourceURI + "]";
		}
	}

}
