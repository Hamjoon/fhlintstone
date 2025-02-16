package the.name.space.fhlintstone.generator.structuredefinition;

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