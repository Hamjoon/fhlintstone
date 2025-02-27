package the.name.space.fhlintstone.generator.structuredefinition;

import the.name.space.fhlintstone.generator.GeneratorException;

/**
 * Component of the {@link IStructureDefinitionGenerator} to produce the actual
 * Java code.
 */
public interface ICodeEmitter {

	/**
	 * Generates the Java code based on the input data provided.
	 *
	 * @param classData
	 * @param enumData
	 * @throws GeneratorException
	 */
	void generate(ClassData classData) throws GeneratorException;

}
