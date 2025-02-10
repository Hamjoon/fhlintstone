package the.name.space.fhlintstone.generator.structuredefinition;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.inject.Inject;
import javax.inject.Named;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;

import the.name.space.fhlintstone.accessors.IAccessorProvider;
import the.name.space.fhlintstone.dependencies.IDependencyGraph;
import the.name.space.fhlintstone.dependencies.INode;
import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.generator.structuredefinition.IStructureDefinitionIntrospector.ExtensionType;
import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
import the.name.space.fhlintstone.packages.FhirResourceType;
import the.name.space.fhlintstone.packages.IPackageRegistry;
import the.name.space.fhlintstone.process.config.ProcessConfiguration;

/**
 * Default implementation of {@link ITypeInformationBuilder}.
 */
@Named
public class TypeInformationBuilder implements ITypeInformationBuilder {

	final XLogger logger = XLoggerFactory.getXLogger(TypeInformationBuilder.class);

	private final IPackageRegistry packageRegistry;

	private final IAccessorProvider accessorProvider;

	private final IStructureDefinitionIntrospector structureDefinitionIntrospector;

	/**
	 * Constructor for dependency injection
	 *
	 * @param packageRegistry                 the {@link IPackageRegistry} to use
	 * @param accessorProvider                the {@link IAccessorProvider} to use
	 * @param structureDefinitionIntrospector the
	 *                                        {@link IStructureDefinitionIntrospector}
	 *                                        to use
	 */
	@Inject
	public TypeInformationBuilder(IPackageRegistry packageRegistry, IAccessorProvider accessorProvider,
			IStructureDefinitionIntrospector structureDefinitionIntrospector) {
		super();
		this.packageRegistry = packageRegistry;
		this.accessorProvider = accessorProvider;
		this.structureDefinitionIntrospector = structureDefinitionIntrospector;
	}

	@Override
	public ImmutableList<ITypeInformation> buildTypeInformation(ProcessConfiguration configuration,
			IDependencyGraph dependencyGraph, ImmutableMap<URI, TypeName> enumNames) throws GeneratorException {
		this.logger.entry(dependencyGraph);
		final var worker = new TypeInformationBuilderInternal(configuration, enumNames, dependencyGraph);
		return this.logger.exit(worker.buildTypeInformation());
	}

	private class TypeInformationBuilderInternal {

		final XLogger logger = XLoggerFactory.getXLogger(TypeInformationBuilder.TypeInformationBuilderInternal.class);

		// input data
		private final ProcessConfiguration configuration;
		private final ImmutableMap<URI, TypeName> enumNames;
		private final IDependencyGraph dependencyGraph;

		// working data
		private final List<ITypeInformation> result = new ArrayList<>();
		private final Map<URI, ITypeInformation> resultByURI = new HashMap<>();

		TypeInformationBuilderInternal(ProcessConfiguration configuration, ImmutableMap<URI, TypeName> enumNames,
				IDependencyGraph dependencyGraph) {
			super();
			this.configuration = configuration;
			this.enumNames = enumNames;
			this.dependencyGraph = dependencyGraph;
		}

		public ImmutableList<ITypeInformation> buildTypeInformation() {
			this.logger.entry();
			for (final var node : this.dependencyGraph.getOrderedNodeList()) {
				final var resource = resolveResource(node);
				if (resource.isPresent()) {
					Optional<ITypeInformation> typeInformation = Optional.empty();
					final var resourceType = FhirResourceType.fromResource(resource.get());
					switch (resourceType) {
						case VALUE_SET:
							// already handled by IValueSetGenerator
							break;
						case STRUCTURE_DEFINITION:
							typeInformation = buildTypeInformationForStructureDefinition(node, resource.get());
							break;
						default:
							this.logger.warn("Ignoring unexpected resource type {}", resourceType);
					}
					if (typeInformation.isPresent()) {
						this.result.add(typeInformation.get());
						this.resultByURI.put(typeInformation.get().getResourceURI(), typeInformation.get());
					}
				}
			}
			return this.logger.exit(ImmutableList.copyOf(this.result));
		}

		private Optional<IBaseResource> resolveResource(final INode node) {
			this.logger.entry(node);
			final var uri = node.getResourceURI();
			var resource = node.getResource();
			if (!resource.isPresent()) {
				try {
					resource = TypeInformationBuilder.this.packageRegistry.getUniqueResource(uri);
				} catch (final AmbiguousResourceURIException e) {
					this.logger.warn("Unable to resolve resource {}", uri, e);
					resource = Optional.empty();
				}
			}
			if (resource.isEmpty()) {
				this.logger.warn("Ignoring unresolvable resource {}", uri);
			}
			return this.logger.exit(resource);
		}

		private Optional<ITypeInformation> buildTypeInformationForStructureDefinition(INode node,
				IBaseResource resource) {
			this.logger.entry(node, resource);
			Optional<ITypeInformation> result = Optional.empty();
			final var uri = node.getResourceURI();

			// First check for framework types (which do not have to be generated) and wrap
			// them accordingly.
			final var frameworkType = node.getFrameworkType();
			if (frameworkType.isPresent()) {
				result = Optional
					.of(TypeInformation
						.builder()
						.withResource(resource)
						.withResourceURI(uri)
						.withTypeName(node.getFrameworkType().get())
						.withGenerated(false)
						.build());
			} else {
				// Not a framework type - check for extensions (because we need to distinguish
				// between simple and complex extensions)
				final var accessor = TypeInformationBuilder.this.accessorProvider
					.provideStructureDefinitionAccessor(resource);
				var extensionType = ExtensionType.NONE;
				try {
					extensionType = TypeInformationBuilder.this.structureDefinitionIntrospector
						.getExtensionType(accessor);
				} catch (final GeneratorException e) {
					this.logger
						.warn("Unable to determine extension type of StructureDefinition {}, assuming this is not an Extension",
								uri, e);
				}
				if (extensionType == ExtensionType.SIMPLE) {
					this.logger
						.info("StructureDefinition {} is a simple extension that does not require a generated class");
					result = Optional
						.of(TypeInformation
							.builder()
							.withResource(resource)
							.withResourceURI(uri)
							// TODO add type info
							// .withTypeName(node.getFrameworkType().get())
							.withGenerated(false)
							.build());
				} else {
					// either COMPLEX or NONE - check whether a configuration entry exists.

					final var classConfiguration = this.configuration
						.getStructureDefinitionClasses()
						.stream()
						.filter(c -> c.getStructureDefinition().equals(uri))
						.findAny();
					if (classConfiguration.isPresent()) {
						final var classTargetNamespace = classConfiguration.get().getTargetNamespace();
						final var namespace = classTargetNamespace.isPresent() ? classTargetNamespace.get()
								: this.configuration
									.getDefaultNamespace()
									.orElseThrow(() -> new IllegalStateException(
											"Either default namespace or per-class namespace has to be configured"));
						result = Optional
							.of(TypeInformation
								.builder()
								.withResource(resource)
								.withResourceURI(uri)
								.withTypeName(ClassName.get(namespace, classConfiguration.get().getClassName()))
								.withGenerated(true)
								.build());
					} else {
						this.logger
							.warn("No configuration entry found for StructureDefinition {}. No class will be generated for this StructureDefinition.",
									uri);
					}

				}
			}
			return this.logger.exit(result);
		}

	}

}
