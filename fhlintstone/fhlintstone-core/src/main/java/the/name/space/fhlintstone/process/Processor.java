package the.name.space.fhlintstone.process;

import java.io.File;
import java.net.URI;
import java.util.Optional;

import javax.inject.Inject;
import javax.inject.Named;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import the.name.space.fhlintstone.dependencies.DependencyException;
import the.name.space.fhlintstone.dependencies.IDependencyGraph;
import the.name.space.fhlintstone.dependencies.IDependencyGraphBuilder;
import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.generator.valueset.IValueSetGenerator;
import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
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
	private final IDependencyGraphBuilder dependencyGraphBuilder;
	private final IValueSetGenerator valueSetGenerator;

	/**
	 * Constructor for dependency injection.
	 *
	 * @param contextProvider        the {@link IContextProvider} to use
	 * @param packageRegistry        the {@link IPackageRegistry} to use
	 * @param dependencyGraphBuilder the {@link IDependencyGraphBuilder} to use
	 * @param valueSetGenerator      the {@link IValueSetGenerator} to use
	 */
	@Inject
	public Processor(IContextProvider contextProvider, IPackageRegistry packageRegistry,
			IDependencyGraphBuilder dependencyGraphBuilder, IValueSetGenerator valueSetGenerator) {
		this.contextProvider = contextProvider;
		this.packageRegistry = packageRegistry;
		this.dependencyGraphBuilder = dependencyGraphBuilder;
		this.valueSetGenerator = valueSetGenerator;
	}

	@Override
	public void execute(ProcessConfiguration configuration) throws ProcessException {
		this.logger.entry(configuration);
		configureFhirVersion(configuration);
		registerPackages(configuration);
		final var dependencyGraph = buildDependencyGraph(configuration);
		generateEnums(configuration);

		// TODO continue implementation of this method

		this.logger.exit();
	}

	/**
	 * Configures the framework to use the correct FHIR version.
	 *
	 * @param configuration
	 * @throws ProcessException
	 */
	private void configureFhirVersion(ProcessConfiguration configuration) throws ProcessException {
		this.logger.entry(configuration);
		final var fhirVersion = configuration.getFhirVersion();
		if (fhirVersion == null) {
			throw this.logger.throwing(new ProcessException("FHIR version is not configured"));
		}
		switch (fhirVersion) {
		case R4, R4B, R5:
			this.logger.debug("Using FHIR version {}", fhirVersion);
		this.contextProvider.setFhirVersion(fhirVersion);
		break;
		default:
			// TODO introduce new exception to make it easier to locate version switch
			// statements
			throw this.logger.throwing(new ProcessException(String.format("FHIR version %s is not yet supported", fhirVersion)));
		}
		this.logger.exit();
	}

	/**
	 * Ensures that the FHIR packages are loaded and accessible as configured.
	 *
	 * @param configuration
	 * @throws ProcessException
	 */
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
			// TODO introduce a configuration for ignored dependencies, then turn this from a warning into an exception
			this.logger.warn("The following package-level dependencies can not be resolved: {}",
					String.join(", ", unmetDependencies));
		}
		this.logger.exit();
	}

	/**
	 * Creates a dependency graph of the required objects.
	 *
	 * @param configuration
	 * @return
	 * @throws ProcessException
	 */
	private IDependencyGraph buildDependencyGraph(ProcessConfiguration configuration) throws ProcessException {
		this.logger.entry(configuration);
		for (final var valueSetConfig : configuration.getValueSetEnums()) {
			addResourceToDependencyGraph(valueSetConfig.getValueSet());
		}
		for (final var structureDefinitionConfig : configuration.getStructureDefinitionClasses()) {
			addResourceToDependencyGraph(structureDefinitionConfig.getStructureDefinition());
		}
		try {
			return this.logger.exit(this.dependencyGraphBuilder.build());
		} catch (final DependencyException e) {
			throw this.logger.throwing(new ProcessException("Error building dependency graph", e));
		}
	}

	/**
	 * Adds a resource (by URI) to the dependency graph builder.
	 *
	 * @param resourceURI
	 * @throws AmbiguousResourceURIException
	 * @throws ProcessException
	 * @throws DependencyException
	 */
	private void addResourceToDependencyGraph(final URI resourceURI) throws ProcessException {
		this.logger.entry(resourceURI);
		Optional<IBaseResource> resource;
		try {
			resource = this.packageRegistry.getUniqueResource(resourceURI);
		} catch (final AmbiguousResourceURIException e) {
			throw this.logger
			.throwing(new ProcessException(String.format("Unable to load Resource %s", resourceURI), e));
		}
		if (resource.isEmpty()) {
			throw this.logger.throwing(new ProcessException(String.format("Unable to load Resource %s", resourceURI)));
		}
		try {
			this.dependencyGraphBuilder.addResource(resource.get());
		} catch (final DependencyException e) {
			throw this.logger.throwing(new ProcessException(
					String.format("Unable to add Resource %s to the dependency graph builder", resourceURI), e));
		}
		this.logger.exit();
	}

	/**
	 * Generates the Enums for ValueSets as configured.
	 *
	 * @param configuration
	 * @throws ProcessException
	 */
	private void generateEnums(ProcessConfiguration configuration) throws ProcessException {
		this.logger.entry(configuration);
		final var valueSetEnumConfigurations = configuration.getValueSetEnums();
		if (valueSetEnumConfigurations.isEmpty()) {
			this.logger.info("No ValueSet / enum generation rules configured.");
		} else {
			for (final var valueSetEnumConfiguration : valueSetEnumConfigurations) {
				try {
					this.valueSetGenerator.generate(configuration, valueSetEnumConfiguration);
				} catch (final GeneratorException e) {
					throw this.logger.throwing(new ProcessException(
							String.format("Unable to generate an enum to represent the value set %s",
									valueSetEnumConfiguration.getValueSet()),
							e));
				}
			}
		}
		this.logger.exit();
	}

}
