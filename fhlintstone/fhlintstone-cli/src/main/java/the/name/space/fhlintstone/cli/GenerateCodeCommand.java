package the.name.space.fhlintstone.cli;

import java.io.File;
import java.util.concurrent.Callable;

import javax.inject.Inject;
import javax.inject.Named;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import jakarta.xml.bind.JAXBException;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;
import the.name.space.fhlintstone.cli.config.GeneratorConfiguration;
import the.name.space.fhlintstone.cli.config.IConfigurationParser;
import the.name.space.fhlintstone.process.IProcessor;
import the.name.space.fhlintstone.process.ProcessException;

/**
 * The <a href="https://picocli.info/#_subcommands">subcommands</a> to generate the Java code.
 */
@Named
@Command(name = "generate-code", description = "Generates the Java implementation as specified by the configuration file")
public class GenerateCodeCommand implements Callable<Integer> {

	final XLogger logger = XLoggerFactory.getXLogger(GenerateCodeCommand.class);

	private final IConfigurationParser configurationParser;

	private final IProcessor processor;

	@Parameters(index = "0", arity = "1", description = "the generator configuration file to use")
	private File configFile;

	/**
	 * Constructor for dependency injection
	 * @param configurationParser the {@link IConfigurationParser} to use
	 * @param processor the {@link IProcessor} to use
	 */
	@Inject
	public GenerateCodeCommand(IConfigurationParser configurationParser, IProcessor processor) {
		super();
		this.configurationParser = configurationParser;
		this.processor = processor;
	}

	@Override
	public Integer call() {
		Integer rc = 0;
		this.logger.entry();
		this.logger.info("Loading configuration from file {}", this.configFile.getName());
		GeneratorConfiguration configuration = null;
		try {
			configuration = this.configurationParser.parseGeneratorConfiguration(this.configFile);
		} catch (final JAXBException e) {
			this.logger.error("Unable to parse configuration file", e);
			rc = 1;
		}
		if (configuration != null) {
			try {
				this.logger.info("Starting generator...");
				this.processor.execute(configuration.toProcessorConfiguration());
				this.logger.info("Done.");
			} catch (final ProcessException e) {
				this.logger.error(e.getMessage(), e);
				rc = 2;
			}
		}
		return this.logger.exit(rc);
	}

}
