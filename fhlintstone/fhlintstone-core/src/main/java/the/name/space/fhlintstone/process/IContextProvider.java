package the.name.space.fhlintstone.process;


import java.util.Optional;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.FhirVersionEnum;

/**
 * Provides access to the {@link FhirContext}. The context is created on first request according to the FHIR version that has to be set beforehand.
 */
public interface IContextProvider {

	/**
	 * Returns the FHIR version, if set.
	 * @return the FHIR version, if set
	 */
	Optional<FhirVersionEnum> getFhirVersion();

	/**
	 * Changes the FHIR version to use. This method may be called any number of times before the {@link FhirContext} is obtained for the first time.
	 * Any attempt to change the FHIR version after the {@link FhirContext} has been created will yield an {@link IllegalStateException}
	 * @param fhirVersion
	 * @throws IllegalStateException if a {@link FhirContext} with a different version has already been created.
	 */
	void setFhirVersion(FhirVersionEnum fhirVersion) throws IllegalStateException;

	/**
	 * Returns the {@link FhirContext} instance.
	 * @return the {@link FhirContext} instance
	 */
	FhirContext get();

}
