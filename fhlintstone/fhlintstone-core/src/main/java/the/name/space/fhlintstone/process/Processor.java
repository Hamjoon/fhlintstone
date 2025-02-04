package the.name.space.fhlintstone.process;

import java.io.File;
import java.util.Optional;

import javax.inject.Inject;
import javax.inject.Named;

import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.generator.valueset.IValueSetGenerator;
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
	private final IValueSetGenerator valueSetGenerator;

	/**
	 * Constructor for dependency injection.
	 *
	 * @param contextProvider the {@link IContextProvider} to use
	 * @param packageRegistry the {@link IPackageRegistry} to use
	 * @param valueSetGenerator the {@link IValueSetGenerator} to use
	 */
	@Inject
	public Processor(IContextProvider contextProvider, IPackageRegistry packageRegistry, IValueSetGenerator valueSetGenerator) {
		this.contextProvider = contextProvider;
		this.packageRegistry = packageRegistry;
		this.valueSetGenerator = valueSetGenerator;
	}

	@Override
	public void execute(ProcessConfiguration configuration) throws ProcessException {
		this.logger.entry(configuration);
		configureFhirVersion(configuration);
		registerPackages(configuration);
		generateEnums(configuration);

		// TODO continue implementation of this method

		this.logger.exit();
	}

	private void configureFhirVersion(ProcessConfiguration configuration) {
		this.logger.entry(configuration);
		final var fhirVersion = configuration.getFhirVersion();
		this.logger.debug("Using FHIR version {}", fhirVersion);
		// TODO ensure that FHIR version is supported before going any further
		this.contextProvider.setFhirVersion(fhirVersion);
		this.logger.exit();
	}

	private void registerPackages(ProcessConfiguration configuration) throws ProcessException {
		this.logger.entry(configuration);
		final var packageSources = configuration.getPackageSources();
		if (packageSources.isEmpty()) {
			throw this.logger.throwing(new ProcessException("No source packages have been specified"));
		}
		for (final var packageSource : packageSources) {
			final Optional<File> sourceFile = packageSource.getSourceFile();
			if (sourceFile.isPresent()) {
				try {
					this.packageRegistry.register(sourceFile.get());
				} catch (final PackageFileException e) {
					throw this.logger.throwing(new ProcessException("Unable to register a source package", e));
				}
			} else {
				throw this.logger.throwing(new ProcessException("Unable to register a source package"));
			}
		}
		final var unmetDependencies = this.packageRegistry.getUnmetPackageDependencies();
		if (!unmetDependencies.isEmpty()) {
			throw this.logger.throwing(new ProcessException(
					String.format("The following package-level dependencies can not be resolved: %s",
							String.join(", ", unmetDependencies))));
		}
		this.logger.exit();
	}

	private void generateEnums(ProcessConfiguration configuration) throws ProcessException {
		this.logger.entry(configuration);
		final var valueSetEnumConfigurations = configuration.getValueSetEnums();
		if (valueSetEnumConfigurations.isEmpty()) {
			this.logger.info("No ValueSet / enum generation rules configured.");
		} else {
			for (final var valueSetEnumConfiguration: valueSetEnumConfigurations)	{
				try {
					this.valueSetGenerator.generate(configuration, valueSetEnumConfiguration);
				} catch (final GeneratorException e) {
					throw this.logger.throwing(new ProcessException(
							String.format("Unable to generate an enum to represent the value set %s",
									valueSetEnumConfiguration.getValueSet()), e));
				}
			}
		}
		this.logger.exit();
	}


}
