package the.name.space.fhlintstone.accessors.valueset;

import java.util.Optional;

import com.google.common.collect.ImmutableList;

/**
 * Release-independent wrapper for a FHIR ValueSet Concept Set Component.
 * This interface and the corresponding implementations are used to make as much of the rest of the core library
 * release-independent, i.e. shield it from the various HAPI FHIR release package differences.
 */
public interface IConceptSetComponentAccessor {

	/**
	 * @return the system of the concept set, if set
	 * @see org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent#hasSystem()
	 * @see org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent#getSystem()
	 */
	Optional<String> getSystem();

	/**
	 * @return the ValueSets of the concept set, if present
	 * @see org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent#hasValueSet()
	 * @see org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent#getValueSet()
	 */
	ImmutableList<ICanonicalTypeAccessor> getValueSet();

	/**
	 * @return the filters of the concept set, if present
	 * @see org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent#hasFilter()
	 * @see org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent#getFilter()
	 */
	ImmutableList<IConceptSetFilterComponentAccessor> getFilter();

	/**
	 * @return the concepts of the concept set, if present
	 * @see org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent#hasConcept()
	 * @see org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent#getConcept()
	 */
	ImmutableList<IConceptReferenceComponentAccessor> getConcept();

}
