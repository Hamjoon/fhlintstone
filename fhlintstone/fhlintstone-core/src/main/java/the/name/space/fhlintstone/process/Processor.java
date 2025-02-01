package the.name.space.fhlintstone.process;

import java.io.File;
import java.util.Optional;

import javax.inject.Inject;
import javax.inject.Named;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import the.name.space.fhlintstone.packages.IPackageRegistry;
import the.name.space.fhlintstone.packages.PackageFileException;

/**
 * Default implementation of {@link IProcessor}.
 */
@Named
public class Processor implements IProcessor {

	final XLogger logger = XLoggerFactory.getXLogger(Processor.class);

	private final IContextProvider contextProvider;
	private final IPackageRegistry packageRegistry;

	/**
	 * Constructor for dependency injection.
	 *
	 * @param contextProvider the {@link IContextProvider} to use
	 * @param packageRegistry the {@link IPackageRegistry} to use
	 */
	@Inject
	public Processor(IContextProvider contextProvider, IPackageRegistry packageRegistry) {
		this.contextProvider = contextProvider;
		this.packageRegistry = packageRegistry;
	}

	@Override
	public void execute(ProcessConfiguration configuration) throws ProcessException {
		this.logger.entry(configuration);

		final var fhirVersion = configuration.getFhirVersion();
		this.logger.debug("Using FHIR version {}", fhirVersion);
		this.contextProvider.setFhirVersion(fhirVersion);

		final var packageSources = configuration.getPackageSources();
		if (packageSources.isEmpty()) {
			throw new ProcessException("No source packages have been specified");
		}
		for (final var packageSource : packageSources) {
			final Optional<File> sourceFile = packageSource.getSourceFile();
			if (sourceFile.isPresent()) {
				try {
					this.packageRegistry.register(sourceFile.get());
				} catch (final PackageFileException e) {
					throw new ProcessException("Unable to register a source package", e);
				}
			} else {
				throw new ProcessException("Unable to register a source package");
			}
		}

		// TODO continue implementation of this method

		this.logger.exit();
	}

}
