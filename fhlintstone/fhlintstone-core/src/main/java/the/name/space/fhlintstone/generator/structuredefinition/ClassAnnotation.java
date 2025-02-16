package the.name.space.fhlintstone.generator.structuredefinition;

import ca.uhn.fhir.model.api.annotation.Block;
import ca.uhn.fhir.model.api.annotation.DatatypeDef;
import ca.uhn.fhir.model.api.annotation.ResourceDef;

/**
 * Which of the HAPI annotations to place on the generated class.
 */
public enum ClassAnnotation {
	/**
	 * Annotate the class with a {@link ResourceDef} annotation. The
	 * <code>name</code> property is not set (according to the annotation
	 * documentation). The <code>id</code> property is currently not set. The
	 * <code>profile</code> property is set to the StructureDefinition URI.
	 */
	RESOURCE,

	/**
	 * Annotate the class with a {@link DatatypeDef} annotation. The
	 * <code>name</code> property is set to the StructureDefinition name.
	 *
	 * TODO determine whether and how to set isSpecialization and profileOf
	 */
	DATATYPE,

	/**
	 * Annotate the class with a {@link Block} annotation. No properties will be set
	 * on the annotation.
	 */
	BLOCK;
}