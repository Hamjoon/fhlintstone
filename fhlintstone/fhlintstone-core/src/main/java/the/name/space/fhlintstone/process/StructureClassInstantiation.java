package the.name.space.fhlintstone.process;

/**
 * Describes how the generated class can be instantiated.
 */
public enum StructureClassInstantiation {
	/**
	 * Make the class abstract to prevent instantiation.
	 */
	ABSTRACT,

	/**
	 * Generate a default constructor with no further provisions.
	 */
	DEFAULT,

	/**
	 * Generate a mandatory builder.
	 */
	BUILDER;
}