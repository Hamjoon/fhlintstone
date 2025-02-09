package the.name.space.fhlintstone.process.config;

import com.google.common.base.Strings;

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

	/**
	 * Converts a case-insensitive string to an enum value.
	 * @param str the string to convert
	 * @return the corresponding value
	 * @throws IllegalArgumentException on conversion errors
	 */
	public static StructureClassInstantiation fromString(String str) throws IllegalArgumentException {
		if (Strings.isNullOrEmpty(str)) {
			throw new IllegalArgumentException("Unable to convert empty string");
		}
		if (str.equalsIgnoreCase("abstract")) {
			return StructureClassInstantiation.ABSTRACT;
		} else if (str.equalsIgnoreCase("default")) {
			return StructureClassInstantiation.DEFAULT;
		} else if (str.equalsIgnoreCase("builder")) {
			return StructureClassInstantiation.BUILDER;
		} else {
			throw new IllegalArgumentException(
					String.format("Invalid instantiation setting '%s'. Valid values are abstract, default, builder.", str));
		}
	}
}