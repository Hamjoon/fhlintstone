package the.name.space.fhlintstone.accessors.structuredefinition;

import java.util.Optional;

/**
 * Release-independent wrapper for a FHIR ElementDefinition. This interface and
 * the corresponding implementations are used to make as much of the rest of the
 * core library release-independent, i.e. shield it from the various HAPI FHIR
 * release package differences.
 */
public interface IElementDefinitionAccessor {

	/**
	 * @return the ID of the ElementDefinition, if set
	 * @see org.hl7.fhir.r4.model.ElementDefinition#hasId()
	 * @see org.hl7.fhir.r4.model.ElementDefinition#getId()
	 */
	Optional<String> getId();

	/**
	 * @return the minimum cardinality of the ElementDefinition, if set
	 * @see org.hl7.fhir.r4.model.ElementDefinition#hasMin()
	 * @see org.hl7.fhir.r4.model.ElementDefinition#getMin()
	 */
	Optional<Integer> getMin();

	/**
	 * @return the maximum carcinality of the ElementDefinition, if set
	 * @see org.hl7.fhir.r4.model.ElementDefinition#hasMax()
	 * @see org.hl7.fhir.r4.model.ElementDefinition#getMax()
	 */
	Optional<String> getMax();

}
