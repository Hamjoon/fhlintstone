package the.name.space.fhlintstone.dependencies;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

import com.google.common.collect.ImmutableList;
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
	private final List<IDependency> dependencies;

	@Generated("SparkTools")
	private Node(Builder builder) {
		this.resource = builder.resource;
		this.resourceType = builder.resourceType;
		this.resourceURI = builder.resourceURI;
		this.frameworkClass = builder.frameworkClass;
		this.dependencies = builder.dependencies;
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

	@Override
	public ImmutableList<IDependency> getDependencies() {
		return ImmutableList.copyOf(this.dependencies);
	}

	@Override
	public void addDependency(IDependency dependency) {
		this.dependencies.add(dependency);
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
		private final List<IDependency> dependencies = new ArrayList<>();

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
		 * Builder method for dependencies parameter.
		 * @param dependencies field to set
		 * @return builder
		 */
		public Builder withDependencies(List<IDependency> dependencies) {
			this.dependencies.addAll(dependencies);
			return this;
		}

		/**
		 * Builder method for dependencies parameter.
		 * @param dependency field to set
		 * @return builder
		 */
		public Builder withDependency(IDependency dependency) {
			this.dependencies.add(dependency);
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
