package the.name.space.fhlintstone.accessors.codesystem;

import java.util.Optional;

import com.google.common.collect.ImmutableList;

/**
 * Release-independent wrapper for a FHIR CodeSystem.
 * This interface and the corresponding implementations are used to make as much of the rest of the core library
 * release-independent, i.e. shield it from the various HAPI FHIR release package differences.
 */
public interface ICodeSystemAccessor {

	/**
	 * @return the name of the CodeSystem, if set
	 * @see org.hl7.fhir.r4.model.ValueSet#hasName()
	 * @see org.hl7.fhir.r4.model.ValueSet#getName()
	 */
	Optional<String> getName();

	/**
	 * @return the URL of the CodeSystem, if set
	 * @see org.hl7.fhir.r4.model.ValueSet#hasUrl()
	 * @see org.hl7.fhir.r4.model.ValueSet#getUrl()
	 */
	Optional<String> getUrl();

	/**
	 * @return the description of the CodeSystem, if set
	 * @see org.hl7.fhir.r4.model.ValueSet#hasDescription()
	 * @see org.hl7.fhir.r4.model.ValueSet#getDescription()
	 */
	Optional<String> getDescription();

	/**
	 * @return the concepts of the code system, if any
	 * @see org.hl7.fhir.r4.model.CodeSystem#hasConcept()
	 * @see org.hl7.fhir.r4.model.CodeSystem#getConcept()
	 */
	ImmutableList<IConceptDefinitionComponentAccessor> getConcept();
}
