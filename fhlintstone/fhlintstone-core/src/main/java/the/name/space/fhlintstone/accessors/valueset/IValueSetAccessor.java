package the.name.space.fhlintstone.accessors.valueset;

import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

import com.palantir.javapoet.ClassName;

import the.name.space.fhlintstone.accessors.codesystem.ICodeSystemAccessor;

/**
 * Release-independent wrapper for a FHIR ValueSet. This interface and the
 * corresponding implementations are used to make as much of the rest of the
 * core library release-independent, i.e. shield it from the various HAPI FHIR
 * release package differences.
 */
public interface IValueSetAccessor {

	/**
	 * @return the name of the ValueSet, if set
	 * @see org.hl7.fhir.r4.model.ValueSet#hasName()
	 * @see org.hl7.fhir.r4.model.ValueSet#getName()
	 */
	Optional<String> getName();

	/**
	 * @return the URL of the ValueSet, if set
	 * @see org.hl7.fhir.r4.model.ValueSet#hasUrl()
	 * @see org.hl7.fhir.r4.model.ValueSet#getUrl()
	 */
	Optional<String> getUrl();

	/**
	 * @return the description of the ValueSet, if set
	 * @see org.hl7.fhir.r4.model.ValueSet#hasDescription()
	 * @see org.hl7.fhir.r4.model.ValueSet#getDescription()
	 */
	Optional<String> getDescription();

	/**
	 * Returns the class name used to represent a FHIR Coding.
	 *
	 * @return the class name used to represent a FHIR Coding
	 */
	ClassName getCodingType();

	/**
	 * @return the compose component of the ValueSet, if set
	 * @see org.hl7.fhir.r4.model.ValueSet#hasCompose()
	 * @see org.hl7.fhir.r4.model.ValueSet#getCompose()
	 */
	Optional<IValueSetComposeComponentAccessor> getCompose();

	/**
	 * Provides an accessor for a CodeSystem of the matching FHIR version.
	 *
	 * @param resource the resource that contains the CodeSystem
	 * @return the accessor wrapping the CodeSystem
	 */
	// FIXME move to AccessorProvider
	ICodeSystemAccessor loadCodeSystem(IBaseResource resource);

}
