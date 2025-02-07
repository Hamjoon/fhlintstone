package the.name.space.fhlintstone.generator.valueset;

import the.name.space.fhlintstone.generator.GeneratorException;

/**
 * Component of the {@link IValueSetGenerator} to produce the actual Java code.
 */
public interface ICodeEmitter {

	/**
	 * Generates the Java code based on the input data provided.
	 *
	 * @param enumData
	 * @throws GeneratorException
	 */
	void generate(EnumData enumData) throws GeneratorException;

}
