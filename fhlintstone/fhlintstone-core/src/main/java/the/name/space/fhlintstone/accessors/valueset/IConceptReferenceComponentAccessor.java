package the.name.space.fhlintstone.accessors.valueset;

import java.util.Optional;

/**
 * Release-independent wrapper for a FHIR ValueSet Reference Component.
 * This interface and the corresponding implementations are used to make as much of the rest of the core library
 * release-independent, i.e. shield it from the various HAPI FHIR release package differences.
 */
public interface IConceptReferenceComponentAccessor {

	/**
	 * @return the display string of the concept, if set
	 * @see org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent#hasDisplay()
	 * @see org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent#getDisplay()
	 */
	Optional<String> getDisplay();

	/**
	 * @return the code of the concept, if set
	 * @see org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent#hasCode()
	 * @see org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent#getCode()
	 */
	Optional<String> getCode();

}
