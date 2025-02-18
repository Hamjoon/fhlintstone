package the.name.space.fhlintstone.accessors.structuredefinition;

import java.util.Optional;

import com.google.common.collect.ImmutableList;

import the.name.space.fhlintstone.accessors.extension.IExtensionAccessor;

/**
 * Release-independent wrapper for a FHIR StructureDefinition. This interface
 * and the corresponding implementations are used to make as much of the rest of
 * the core library release-independent, i.e. shield it from the various HAPI
 * FHIR release package differences.
 */
public interface IStructureDefinitionAccessor {

	/**
	 * @return the name of the StructureDefinition, if set
	 * @see org.hl7.fhir.r4.model.StructureDefinition#hasName()
	 * @see org.hl7.fhir.r4.model.StructureDefinition#getName()
	 */
	Optional<String> getName();

	/**
	 * @return the URL of the StructureDefinition, if set
	 * @see org.hl7.fhir.r4.model.StructureDefinition#hasUrl()
	 * @see org.hl7.fhir.r4.model.StructureDefinition#getUrl()
	 */
	Optional<String> getUrl();

	/**
	 * @return the description of the StructureDefinition, if set
	 * @see org.hl7.fhir.r4.model.StructureDefinition#hasDescription()
	 * @see org.hl7.fhir.r4.model.StructureDefinition#getDescription()
	 */
	Optional<String> getDescription();

	/**
	 * @return the type of the StructureDefinition, if set
	 * @see org.hl7.fhir.r4.model.StructureDefinition#hasType()
	 * @see org.hl7.fhir.r4.model.StructureDefinition#getType()
	 */
	Optional<String> getType();

	/**
	 * @return the baseDefinition of the StructureDefinition, if set
	 * @see org.hl7.fhir.r4.model.StructureDefinition#hasBaseDefinition()
	 * @see org.hl7.fhir.r4.model.StructureDefinition#getBaseDefinition()
	 */
	Optional<String> getBaseDefinition();

	/**
	 * @return the snapshot structure of the StructureDefinition, if set
	 * @see org.hl7.fhir.r4.model.StructureDefinition#hasSnapshot()
	 * @see org.hl7.fhir.r4.model.StructureDefinition#getSnapshot()
	 */
	Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot();

	/**
	 * @return the differential structure of the StructureDefinition, if set
	 * @see org.hl7.fhir.r4.model.StructureDefinition#hasSnapshot()
	 * @see org.hl7.fhir.r4.model.StructureDefinition#getSnapshot()
	 */
	Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential();

	/**
	 * @return the Extensions of the StructureDefinition, if any
	 * @see org.hl7.fhir.r4.model.StructureDefinition#hasExtension()
	 * @see org.hl7.fhir.r4.model.StructureDefinition#getExtension()
	 */
	ImmutableList<IExtensionAccessor> getExtensions();

	/**
	 * @return the Modifier Extensions of the StructureDefinition, if any
	 * @see org.hl7.fhir.r4.model.StructureDefinition#hasModifierExtension()
	 * @see org.hl7.fhir.r4.model.StructureDefinition#getModifierExtension()
	 */
	ImmutableList<IExtensionAccessor> getModifierExtensions();

}
