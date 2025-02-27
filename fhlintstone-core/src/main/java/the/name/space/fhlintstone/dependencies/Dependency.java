package the.name.space.fhlintstone.dependencies;

import java.util.Objects;
import java.util.Optional;

import jakarta.annotation.Generated;

/**
 * Default implementation of {@link IDependency}.
 */
public final class Dependency implements IDependency {

	private final INode dependent;
	private final INode dependency;
	private final Origin origin;
	private final Optional<INode> fallback;

	@Generated("SparkTools")
	private Dependency(Builder builder) {
		this.dependent = builder.dependent;
		this.dependency = builder.dependency;
		this.origin = builder.origin;
		this.fallback = builder.fallback;
	}

	@Override
	public INode getDependent() {
		return this.dependent;
	}

	@Override
	public INode getDependency() {
		return this.dependency;
	}

	@Override
	public Origin getOrigin() {
		return this.origin;
	}

	@Override
	public Optional<INode> getFallback() {
		return this.fallback;
	}

	/**
	 * Creates builder to build {@link Dependency}.
	 *
	 * @return created builder
	 */
	@Generated("SparkTools")
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Builder to build {@link Dependency}.
	 */
	@Generated("SparkTools")
	public static final class Builder {
		private INode dependent;
		private INode dependency;
		private Origin origin;
		private Optional<INode> fallback = Optional.empty();

		private Builder() {
		}

		/**
		 * Builder method for dependent parameter.
		 *
		 * @param dependent field to set
		 * @return builder
		 */
		public Builder withDependent(INode dependent) {
			this.dependent = dependent;
			return this;
		}

		/**
		 * Builder method for dependency parameter.
		 *
		 * @param dependency field to set
		 * @return builder
		 */
		public Builder withDependency(INode dependency) {
			this.dependency = dependency;
			return this;
		}

		/**
		 * Builder method for origin parameter.
		 *
		 * @param origin field to set
		 * @return builder
		 */
		public Builder withOrigin(Origin origin) {
			this.origin = origin;
			return this;
		}

		/**
		 * Builder method for fallback parameter.
		 *
		 * @param fallback field to set
		 * @return builder
		 */
		public Builder withFallback(Optional<INode> fallback) {
			this.fallback = fallback;
			return this;
		}

		/**
		 * Builder method for fallback parameter.
		 *
		 * @param fallback field to set
		 * @return builder
		 */
		public Builder withFallback(INode fallback) {
			this.fallback = Optional.of(fallback);
			return this;
		}

		/**
		 * Builder method of the builder.
		 *
		 * @return built class
		 */
		public Dependency build() {
			return new Dependency(this);
		}
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.dependency, this.dependent, this.fallback, this.origin);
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
		final Dependency other = (Dependency) obj;
		return Objects.equals(this.dependency, other.dependency) && Objects.equals(this.dependent, other.dependent)
				&& Objects.equals(this.fallback, other.fallback) && this.origin == other.origin;
	}

	@Override
	public String toString() {
		return "Dependency [dependent=" + this.dependent.getResourceURI() + ", dependency="
				+ this.dependency.getResourceURI() + ", origin=" + this.origin + "]";
	}

}
