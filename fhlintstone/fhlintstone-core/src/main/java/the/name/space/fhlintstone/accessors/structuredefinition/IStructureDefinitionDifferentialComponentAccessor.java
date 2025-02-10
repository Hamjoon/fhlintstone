package the.name.space.fhlintstone.accessors.structuredefinition;

import com.google.common.collect.ImmutableList;

/**
 * Release-independent wrapper for a FHIR
 * StructureDefinition.DifferentialComponent. This interface and the
 * corresponding implementations are used to make as much of the rest of the
 * core library release-independent, i.e. shield it from the various HAPI FHIR
 * release package differences.
 */
public interface IStructureDefinitionDifferentialComponentAccessor {

	/**
	 * @return the element definitions of the view, if set
	 * @see org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent#hasElement()
	 * @see org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent#getElement()
	 */
	ImmutableList<IElementDefinitionAccessor> getElement();

}
