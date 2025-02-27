package the.name.space.fhlintstone.generator.structuredefinition;

import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.process.config.ProcessConfiguration;

/**
 * Interface of the generator that creates a Java class to represent a FHIR
 * StructureDefinition.
 */
public interface IStructureDefinitionGenerator {

	/**
	 * Generates the source code to represent a StructureDefinition.
	 *
	 * @param globalConfiguration the overall configuration
	 * @param typeInformation     collected information about the type to generate
	 * @throws GeneratorException in case of errors
	 */
	void generate(ProcessConfiguration globalConfiguration, ITypeInformation typeInformation) throws GeneratorException;

}
