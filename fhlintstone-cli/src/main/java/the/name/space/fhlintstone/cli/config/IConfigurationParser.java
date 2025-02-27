package the.name.space.fhlintstone.cli.config;

import java.io.File;

import jakarta.xml.bind.JAXBException;

/**
 * A parser that reads a configuration file and returns the unmarshalled representation.
 */
public interface IConfigurationParser {

	/**
	 * Reads a configuration file and returns the unmarshalled representation.
	 * @param inputFile the configuration file to read
	 * @return the contents of the configuration
	 * @throws JAXBException
	 */
	GeneratorConfiguration parseGeneratorConfiguration(File inputFile) throws JAXBException;

}