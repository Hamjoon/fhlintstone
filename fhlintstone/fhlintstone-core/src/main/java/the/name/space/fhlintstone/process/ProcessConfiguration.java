package the.name.space.fhlintstone.process;

import javax.annotation.processing.Generated;

import ca.uhn.fhir.context.FhirVersionEnum;

public class ProcessConfiguration {

	private final FhirVersionEnum fhirVersion;

	@Generated("SparkTools")
	private ProcessConfiguration(Builder builder) {
		this.fhirVersion = builder.fhirVersion;
	}

	public FhirVersionEnum getFhirVersion() {
		return this.fhirVersion;
	}

	@Generated("SparkTools")
	public static Builder builder() {
		return new Builder();
	}

	@Generated("SparkTools")
	public static final class Builder {
		private FhirVersionEnum fhirVersion;

		private Builder() {
		}

		public Builder withFhirVersion(FhirVersionEnum fhirVersion) {
			this.fhirVersion = fhirVersion;
			return this;
		}

		public ProcessConfiguration build() {
			return new ProcessConfiguration(this);
		}
	}



}
