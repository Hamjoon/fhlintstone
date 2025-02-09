package the.name.space.fhlintstone.accessors.codesystem;

import java.util.Optional;

/**
 * Release-independent wrapper for a canonical type reference used in a FHIR CodeSystem concept.
 * This interface and the corresponding implementations are used to make as much of the rest of the core library
 * release-independent, i.e. shield it from the various HAPI FHIR release package differences.
 */
public interface IConceptDefinitionComponentAccessor {

	/**
	 * @return the display string of the concept, if set
	 * @see org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent#hasDisplay()
	 * @see org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent#getDisplay()
	 */
	Optional<String> getDisplay();

	/**
	 * @return the code of the concept, if set
	 * @see org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent#hasCode()
	 * @see org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent#getCode()
	 */
	Optional<String> getCode();
}
