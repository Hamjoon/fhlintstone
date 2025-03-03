package the.name.space.fhlintstone.process;

/*-
 * #%L
 * Fhlintstone FHIR implementation generator
 * %%
 * Copyright (C) 2025 Fhlintstone authors and contributors
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Optional;

import javax.inject.Inject;
import javax.inject.Named;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.TypeName;

import the.name.space.fhlintstone.dependencies.DependencyException;
import the.name.space.fhlintstone.dependencies.IDependency.Origin;
import the.name.space.fhlintstone.dependencies.IDependencyGraph;
import the.name.space.fhlintstone.dependencies.IDependencyGraphBuilder;
import the.name.space.fhlintstone.dependencies.IDependencyNode;
import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.generator.structuredefinition.IStructureDefinitionGenerator;
import the.name.space.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import the.name.space.fhlintstone.generator.structuredefinition.intermediate.ITypeInformationBuilder;
import the.name.space.fhlintstone.generator.valueset.IValueSetGenerator;
import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
import the.name.space.fhlintstone.packages.IPackageRegistry;
import the.name.space.fhlintstone.packages.PackageFileException;
import the.name.space.fhlintstone.process.config.ProcessConfiguration;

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
	private final ITypeInformationBuilder typeInformationBuilder;
	private final IStructureDefinitionGenerator structureDefinitionGenerator;

	/**
	 * Constructor for dependency injection.
	 *
	 * @param contextProvider              the {@link IContextProvider} to use
	 * @param packageRegistry              the {@link IPackageRegistry} to use
	 * @param dependencyGraphBuilder       the {@link IDependencyGraphBuilder} to
	 *                                     use
	 * @param valueSetGenerator            the {@link IValueSetGenerator} to use
	 * @param typeInformationBuilder       the {@link ITypeInformationBuilder} to
	 *                                     use
	 * @param structureDefinitionGenerator the {@link IStructureDefinitionGenerator}
	 *                                     to use
	 */
	@Inject
	public Processor(IContextProvider contextProvider, IPackageRegistry packageRegistry,
			IDependencyGraphBuilder dependencyGraphBuilder, IValueSetGenerator valueSetGenerator,
			ITypeInformationBuilder typeInformationBuilder,
			IStructureDefinitionGenerator structureDefinitionGenerator) {
		this.contextProvider = contextProvider;
		this.packageRegistry = packageRegistry;
		this.dependencyGraphBuilder = dependencyGraphBuilder;
		this.valueSetGenerator = valueSetGenerator;
		this.typeInformationBuilder = typeInformationBuilder;
		this.structureDefinitionGenerator = structureDefinitionGenerator;
	}

	@Override
	public void execute(ProcessConfiguration configuration) throws ProcessException {
		this.logger.entry(configuration);
		configureFhirVersion(configuration);
		registerPackages(configuration);
		final var dependencyGraph = checkDependencies(configuration);
		final var enumNames = generateEnums(configuration);
		generateClasses(configuration, dependencyGraph, enumNames);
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
				throw this.logger
					.throwing(new ProcessException(String.format("FHIR version %s is not yet supported", fhirVersion)));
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
			// TODO introduce a configuration for ignored dependencies, then turn this from
			// a warning into an exception
			this.logger
				.warn("The following package-level dependencies can not be resolved: {}",
						String.join(", ", unmetDependencies));
		}
		this.logger.exit();
	}

	/**
	 * Checks whether all dependencies are included in the configuration.
	 *
	 * @param configuration
	 * @throws ProcessException
	 */
	private IDependencyGraph checkDependencies(ProcessConfiguration configuration) throws ProcessException {
		this.logger.entry(configuration);

		final var relevantOrigins = ImmutableSet
			.of(Origin.BASE_DEFINITION, Origin.BINDING_VALUE_SET, Origin.TYPE_CODE, Origin.TYPE_PROFILE
			// Origin.TYPE_TARGET_PROFILE,
			// Origin.COMPOSE_CODE_SYSTEM,
			// Origin.COMPOSE_VALUE_SET,
			// Origin.CODE_SYSTEM_SUPPLEMENTS,
			// Origin.CODE_SYSTEM_VALUE_SET;
			);

		final var configuredResources = collectConfiguredResources(configuration);
		final var dependencyGraph = buildDependencyGraph(configuration);
		final var missingDependencies = new ArrayList<IDependencyNode>();
		final var nodesWithoutFrameworkImplementation = dependencyGraph
			.getNodes()
			.stream()
			.filter(n -> n.getFrameworkType().isEmpty())
			.toList();
		for (final var node : nodesWithoutFrameworkImplementation) {
			final URI resourceURI = node.getResourceURI();
			if (!configuredResources.contains(resourceURI)) {
				final var origins = dependencyGraph.getDependentOrigins(node);
				if (!Collections.disjoint(origins, relevantOrigins)) {
					missingDependencies.add(node);
				}
			}
		}
		if (!missingDependencies.isEmpty()) {
			missingDependencies.sort((o1, o2) -> o1.getResourceURI().toString().compareTo(o2.getResource().toString()));
			this.logger
				.warn("The following {} resource(s) are a dependency of the configured resources, but not covered by the configuration or the HAPI base classes.",
						missingDependencies.size());
			for (final var node : missingDependencies) {
				this.logger.warn("  {}", node.getResourceURI());
				final var deps = new ArrayList<>(dependencyGraph.getDependents(node));
				deps.sort((o1, o2) -> {
					final var k1 = o1.getOrigin().toString() + "|" + o1.getDependent().getResourceURI();
					final var k2 = o2.getOrigin().toString() + "|" + o2.getDependent().getResourceURI();
					return k1.compareTo(k2);
				});
				for (final var dep : deps) {
					this.logger.warn("    used as {} by {}", dep.getOrigin(), dep.getDependent().getResourceURI());
				}
			}
		}
		return this.logger.exit(dependencyGraph);
	}

	/**
	 * Determines the URIs of all configured resources.
	 *
	 * @param configuration
	 * @return
	 */
	private ImmutableSet<URI> collectConfiguredResources(ProcessConfiguration configuration) {
		this.logger.entry(configuration);
		final var result = new HashSet<URI>();
		configuration.getValueSetEnums().stream().map(c -> c.getValueSet()).forEach(result::add);
		configuration
			.getStructureDefinitionClasses()
			.stream()
			.map(c -> c.getStructureDefinition())
			.forEach(result::add);
		return this.logger.exit(ImmutableSet.copyOf(result));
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
			throw this.logger
				.throwing(new ProcessException(
						String.format("Unable to add Resource %s to the dependency graph builder", resourceURI), e));
		}
		this.logger.exit();
	}

	/**
	 * Generates the Enums for ValueSets as configured. For the Enums, the order of
	 * generation is irrelevant.
	 *
	 * @param configuration
	 * @throws ProcessException
	 */
	private ImmutableMap<URI, TypeName> generateEnums(ProcessConfiguration configuration) throws ProcessException {
		this.logger.entry(configuration);
		final var nameMap = new HashMap<URI, TypeName>();
		final var valueSetEnumConfigurations = configuration.getValueSetEnums();
		if (valueSetEnumConfigurations.isEmpty()) {
			this.logger.info("No ValueSet / enum generation rules configured.");
		} else {
			for (final var valueSetEnumConfiguration : valueSetEnumConfigurations) {
				try {
					final var typeName = this.valueSetGenerator.generate(configuration, valueSetEnumConfiguration);
					nameMap.put(valueSetEnumConfiguration.getValueSet(), typeName);
				} catch (final GeneratorException e) {
					throw this.logger
						.throwing(new ProcessException(String
							.format("Unable to generate an enum to represent the value set %s",
									valueSetEnumConfiguration.getValueSet()),
								e));
				}
			}
		}
		return this.logger.exit(ImmutableMap.copyOf(nameMap));
	}

	/**
	 * Generates the classes for the StructureDefinitions as configured. The order
	 * of generation is irrelevant, as long as the type information is built
	 * according to the dependency graph.
	 *
	 * @param configuration
	 * @param dependencyGraph
	 * @param enumNames
	 * @throws ProcessException
	 * @throws GeneratorException
	 */
	private void generateClasses(ProcessConfiguration configuration, IDependencyGraph dependencyGraph,
			ImmutableMap<URI, TypeName> enumNames) throws ProcessException {
		this.logger.entry();
		ImmutableList<ITypeInformation> typeInformations;
		try {
			typeInformations = this.typeInformationBuilder
				.buildTypeInformation(configuration, dependencyGraph, enumNames);
		} catch (final GeneratorException e) {
			throw this.logger
				.throwing(new ProcessException("Unable to generate StructureDefinition type information", e));
		}
		for (final var typeInformation : typeInformations) {
			if (typeInformation.isGenerated()) {
				try {
					this.structureDefinitionGenerator.generate(configuration, typeInformation);
				} catch (final GeneratorException e) {
					throw this.logger
						.throwing(new ProcessException(String
							.format("Unable to generate StructureDefinition class %s", typeInformation.getTypeName()),
								e));
				}
			}
		}
		this.logger.exit();
	}

}
