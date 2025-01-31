package the.name.space.fhlintstone.process;

import javax.inject.Inject;
import javax.inject.Named;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Default implementation of {@link IProcessor}.
 */
@Named
public class Processor implements IProcessor {

	final XLogger logger = XLoggerFactory.getXLogger(Processor.class);

	private final IContextProvider contextProvider;

	/**
	 * Constructor for dependency injection.
	 * @param contextProvider the {@link IContextProvider} to use
	 */
	@Inject
	public Processor(IContextProvider contextProvider) {
		this.contextProvider = contextProvider;
	}

	@Override
	public void execute(ProcessConfiguration configuration) {
		this.logger.entry(configuration);

		this.contextProvider.setFhirVersion(configuration.getFhirVersion());

		// TODO continue implementation of this method

		this.logger.exit();
	}

}
