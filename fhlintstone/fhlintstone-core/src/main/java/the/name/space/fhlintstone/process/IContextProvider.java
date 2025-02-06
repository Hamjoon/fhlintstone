package the.name.space.fhlintstone.process;

import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBase;
import org.hl7.fhir.instance.model.api.IBaseResource;

import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import ca.uhn.fhir.parser.IParser;

/**
 * Provides access to the {@link FhirContext}. The context is created on first
 * request according to the FHIR version that has to be set beforehand.
 */
public interface IContextProvider {

	/**
	 * Returns the FHIR version, if set.
	 *
	 * @return the FHIR version, if set
	 */
	Optional<FhirVersionEnum> getFhirVersion();

	/**
	 * Changes the FHIR version to use. This method may be called any number of
	 * times before the {@link FhirContext} is obtained for the first time. Any
	 * attempt to change the FHIR version after the {@link FhirContext} has been
	 * created will yield an {@link IllegalStateException}
	 *
	 * @param fhirVersion
	 * @throws IllegalStateException if a {@link FhirContext} with a different
	 *                               version has already been created.
	 */
	void setFhirVersion(final FhirVersionEnum fhirVersion) throws IllegalStateException;

	/**
	 * Create and return a new JSON parser.
	 *
	 * @return a new JSON parser
	 * @see FhirContext#newJsonParser()
	 */
	IParser newJsonParser();

	/**
	 * Returns the scanned runtime model for the given type.
	 *
	 * @param theElementName
	 * @return the model, if any
	 * @see FhirContext#getElementDefinition(String)
	 */
	Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(final String theElementName);

	/**
	 * Returns the scanned runtime model for the given type.
	 *
	 * @param theElementType
	 * @return the model, if any
	 * @see FhirContext#getElementDefinition(Class)
	 */
	Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(final Class<? extends IBase> theElementType);

	/**
	 * Returns the scanned runtime model for the given type.
	 *
	 * @param theResourceName
	 * @return the definition, if any
	 * @see FhirContext#getResourceDefinition(String)
	 */
	Optional<RuntimeResourceDefinition> getResourceDefinition(final String theResourceName);

	/**
	 * Returns the scanned runtime model for the given type.
	 *
	 * @param theResource
	 * @return the definition, if any
	 * @see FhirContext#getResourceDefinition(IBaseResource)
	 */
	Optional<RuntimeResourceDefinition> getResourceDefinition(final IBaseResource theResource);

}
