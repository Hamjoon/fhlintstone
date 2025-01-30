package the.name.space.fhlintstone.cli.config;

import java.io.File;

import jakarta.xml.bind.JAXBException;

public interface IConfigurationParser {

	GeneratorConfiguration parseGeneratorConfiguration(File inputFile) throws JAXBException;

}