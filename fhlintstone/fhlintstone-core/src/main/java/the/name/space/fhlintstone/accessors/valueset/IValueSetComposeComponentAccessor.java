package the.name.space.fhlintstone.accessors.valueset;

import com.google.common.collect.ImmutableList;

/**
 * Release-independent wrapper for a FHIR ValueSet Compose Component.
 * This interface and the corresponding implementations are used to make as much of the rest of the core library
 * release-independent, i.e. shield it from the various HAPI FHIR release package differences.
 */
public interface IValueSetComposeComponentAccessor {

	/**
	 * @return whether an exclude section is present
	 * @see org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent#hasExclude()
	 */
	boolean hasExclude();

	/**
	 * @return the wrapped contents of the exclude section
	 * @see org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent#getExclude()
	 */
	ImmutableList<IConceptSetComponentAccessor> getExclude();

	/**
	 * @return whether an include section is present
	 * @see org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent#hasInclude()
	 */
	boolean hasInclude();

	/**
	 * @return the wrapped contents of the include section
	 * @see org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent#getInclude()
	 */
	ImmutableList<IConceptSetComponentAccessor> getInclude();

}
