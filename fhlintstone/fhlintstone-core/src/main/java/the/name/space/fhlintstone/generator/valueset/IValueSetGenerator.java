package the.name.space.fhlintstone.generator.valueset;

import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.process.config.ProcessConfiguration;
import the.name.space.fhlintstone.process.config.ValueSetEnumConfiguration;

/**
 * Interface of the generator that creates a Java enum to represent a FHIR ValueSet.
 */
public interface IValueSetGenerator {

	/**
	 * Generates the source code to represent a ValueSet.
	 * @param globalConfiguration the overall configuration
	 * @param valueSetEnumConfiguration the configuration of the enum to generate
	 * @throws GeneratorException in case of errors
	 */
	void generate(ProcessConfiguration globalConfiguration, ValueSetEnumConfiguration valueSetEnumConfiguration) throws GeneratorException;

}
