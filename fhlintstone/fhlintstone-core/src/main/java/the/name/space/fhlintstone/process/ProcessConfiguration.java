package the.name.space.fhlintstone.process;

import javax.annotation.processing.Generated;

import ca.uhn.fhir.context.FhirVersionEnum;

/**
 * This class describes the configuration used to generate the source code.
 */
public class ProcessConfiguration {

	private final FhirVersionEnum fhirVersion;

	@Generated("SparkTools")
	private ProcessConfiguration(Builder builder) {
		this.fhirVersion = builder.fhirVersion;
	}

	/**
	 * Returns the FHIR version to use.
	 * @return the FHIR version to use
	 */
	public FhirVersionEnum getFhirVersion() {
		return this.fhirVersion;
	}

	/**
	 * Creates builder to build {@link ProcessConfiguration}.
	 * @return created builder
	 */
	@Generated("SparkTools")
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Builder to build {@link ProcessConfiguration}.
	 */
	@Generated("SparkTools")
	public static final class Builder {
		private FhirVersionEnum fhirVersion;

		private Builder() {
		}

		/**
		 * Builder method for fhirVersion parameter.
		 * @param fhirVersion field to set
		 * @return builder
		 */
		public Builder withFhirVersion(FhirVersionEnum fhirVersion) {
			this.fhirVersion = fhirVersion;
			return this;
		}

		/**
		 * Builder method of the builder.
		 * @return built class
		 */
		public ProcessConfiguration build() {
			return new ProcessConfiguration(this);
		}
	}



}
