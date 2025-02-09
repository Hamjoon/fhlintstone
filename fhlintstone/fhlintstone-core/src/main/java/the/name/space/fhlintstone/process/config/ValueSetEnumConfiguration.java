package the.name.space.fhlintstone.process.config;

import java.net.URI;
import java.util.Optional;

import jakarta.annotation.Generated;

/**
 * This class describes the configuration used to generate an {@link Enum} for a
 * FHIR <a href="https://hl7.org/fhir/valueset.html">ValueSet</a>.
 */
public class ValueSetEnumConfiguration {

	private final URI valueSet;
	private final Optional<String> targetNamespace;
	private final String enumName;

	@Generated("SparkTools")
	private ValueSetEnumConfiguration(Builder builder) {
		this.valueSet = builder.valueSet;
		this.targetNamespace = builder.targetNamespace;
		this.enumName = builder.enumName;
	}

	/**
	 * @return the valueSet
	 */
	public URI getValueSet() {
		return this.valueSet;
	}

	/**
	 * @return the target namespace, if set
	 */
	public Optional<String> getTargetNamespace() {
		return this.targetNamespace;
	}

	/**
	 * @return the enum name
	 */
	public String getEnumName() {
		return this.enumName;
	}

	/**
	 * Creates builder to build {@link ValueSetEnumConfiguration}.
	 * @return created builder
	 */
	@Generated("SparkTools")
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Builder to build {@link ValueSetEnumConfiguration}.
	 */
	@Generated("SparkTools")
	public static final class Builder {
		private URI valueSet;
		private Optional<String> targetNamespace = Optional.empty();
		private String enumName;

		private Builder() {
		}

		/**
		 * Builder method for valueSet parameter.
		 * @param valueSet field to set
		 * @return builder
		 */
		public Builder withValueSet(URI valueSet) {
			this.valueSet = valueSet;
			return this;
		}

		/**
		 * Builder method for targetNamespace parameter.
		 * @param targetNamespace field to set
		 * @return builder
		 */
		public Builder withTargetNamespace(Optional<String> targetNamespace) {
			this.targetNamespace = targetNamespace;
			return this;
		}

		/**
		 * Builder method for targetNamespace parameter.
		 * @param targetNamespace field to set
		 * @return builder
		 */
		public Builder withTargetNamespace(String targetNamespace) {
			this.targetNamespace = Optional.of(targetNamespace);
			return this;
		}

		/**
		 * Builder method for enumName parameter.
		 * @param enumName field to set
		 * @return builder
		 */
		public Builder withEnumName(String enumName) {
			this.enumName = enumName;
			return this;
		}

		/**
		 * Builder method of the builder.
		 * @return built class
		 */
		public ValueSetEnumConfiguration build() {
			return new ValueSetEnumConfiguration(this);
		}
	}



}
