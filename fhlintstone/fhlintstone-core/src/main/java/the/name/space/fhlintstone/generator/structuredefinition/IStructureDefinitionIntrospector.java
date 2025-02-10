package the.name.space.fhlintstone.generator.structuredefinition;

import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.generator.GeneratorException;

/**
 * Provides several complex operations to gather information on FHIR
 * StructureDefinitions.
 */
public interface IStructureDefinitionIntrospector {

	/**
	 * Describes whether a StructureDefinition is an Extension and if it is, whether
	 * it is a simple or a complex Extension.
	 */
	public enum ExtensionType {
		/**
		 * The StructureDefinition is not an Extension.
		 */
		NONE,

		/**
		 * The StructureDefinition is a simple extension. Simple extensions have only a
		 * value and no nested extensions.
		 */
		SIMPLE,

		/**
		 * The StructureDefinition is a complex extension. Complex extensions contain
		 * one or more nested extensions and no value.
		 */
		COMPLEX;
	}

	/**
	 * Determines the {@link ExtensionType} of a StructureDefinition.
	 *
	 * @param accessor
	 * @return the {@link ExtensionType} of the StructureDefinition
	 * @throws GeneratorException
	 */
	ExtensionType getExtensionType(IStructureDefinitionAccessor accessor) throws GeneratorException;

}
