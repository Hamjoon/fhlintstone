package the.name.space.fhlintstone.cli.config;

import java.io.File;

import javax.inject.Named;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;

/**
 * Default implementation of {@link IConfigurationParser}.
 */
@Named
public class ConfigurationParser implements IConfigurationParser {

	final XLogger logger = XLoggerFactory.getXLogger(ConfigurationParser.class);

	@Override
	public GeneratorConfiguration parseGeneratorConfiguration(File inputFile) throws JAXBException {
		this.logger.entry(inputFile);
		final var context = JAXBContext.newInstance(GeneratorConfiguration.class);
		final var unmarshaller = context.createUnmarshaller();
		final var result = (GeneratorConfiguration) unmarshaller.unmarshal(inputFile);
		return this.logger.exit(result);
	}

}
