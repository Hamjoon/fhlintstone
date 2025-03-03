package the.name.space.fhlintstone.generator.structuredefinition.intermediate;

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
import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.dependencies.IDependencyGraph;
import the.name.space.fhlintstone.dependencies.IDependencyNode;
import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.generator.structuredefinition.code.ClassAnnotation;
import the.name.space.fhlintstone.generator.structuredefinition.fhir.ExtensionType;
import the.name.space.fhlintstone.generator.structuredefinition.fhir.IStructureDefinitionIntrospector;
import the.name.space.fhlintstone.packages.AmbiguousResourceURIException;
import the.name.space.fhlintstone.packages.FhirResourceType;
import the.name.space.fhlintstone.packages.IPackageRegistry;
import the.name.space.fhlintstone.process.config.ProcessConfiguration;
import the.name.space.fhlintstone.process.config.StructureDefinitionClassConfiguration;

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

		public ImmutableList<ITypeInformation> buildTypeInformation() throws GeneratorException {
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
						case CODE_SYSTEM:
							// not required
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

		private Optional<IBaseResource> resolveResource(final IDependencyNode dependencyNode) {
			this.logger.entry(dependencyNode);
			final var uri = dependencyNode.getResourceURI();
			var resource = dependencyNode.getResource();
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

		private Optional<ITypeInformation> buildTypeInformationForStructureDefinition(IDependencyNode dependencyNode,
				IBaseResource resource) throws GeneratorException {
			this.logger.entry(dependencyNode, resource);
			Optional<ITypeInformation> newType = Optional.empty();
			final var uri = dependencyNode.getResourceURI();
			final var accessor = TypeInformationBuilder.this.accessorProvider
				.provideStructureDefinitionAccessor(resource);

			// First check for framework types (which do not have to be generated) and wrap
			// them accordingly.
			final var frameworkType = dependencyNode.getFrameworkType();
			if (frameworkType.isPresent()) {
				final Optional<ClassAnnotation> classAnnotation = TypeInformationBuilder.this.structureDefinitionIntrospector
					.getClassAnnotationForFrameworkType(frameworkType.get());
				if (accessor.getSnapshot().isEmpty()) {
					throw new GeneratorException(
							"Unable to work with framework types where the FHIR package does not contain a snapshot.");
				}

				this.logger
					.info("StructureDefinition {} is a framework type that does not require a generated class", uri);
				newType = Optional
					.of(TypeInformation
						.builder()
						.withResourceURI(uri)
						.withResource(resource)
						.withAccessor(accessor)
						.withGenerated(false)
						.withTypeName(frameworkType.get())
						.withClassAnnotation(classAnnotation)
						.build());
			} else {
				// Not a framework type - check for extensions (because we need to distinguish
				// between simple and complex extensions)
				final var extensionType = determineExtensionType(accessor);
				if (extensionType == ExtensionType.SIMPLE) {
					this.logger
						.info("StructureDefinition {} is a simple extension that does not require a generated class",
								uri);
					newType = Optional
						.of(TypeInformation
							.builder()
							.withResourceURI(uri)
							.withResource(resource)
							.withAccessor(accessor)
							.withGenerated(false)
							// TODO add type info
							// .withTypeName(node.getFrameworkType().get())
							.build());
				} else {
					// either COMPLEX or NONE - check whether a configuration entry exists.
					final var classConfiguration = this.configuration
						.getStructureDefinitionClasses()
						.stream()
						.filter(c -> c.getStructureDefinition().equals(uri))
						.findAny();
					if (classConfiguration.isPresent()) {
						final var typeName = determineTargetClassName(classConfiguration.get());
						final var parentType = determineParentType(accessor);
						final Optional<ClassAnnotation> classAnnotation = determineClassAnnotationForGeneratedType(
								extensionType, parentType);
						ensureSnapshotExists(uri, accessor, parentType);

						this.logger
							.info("Generating class {} for StructureDefinition {}", typeName.canonicalName(), uri);
						newType = Optional
							.of(TypeInformation
								.builder()
								.withResourceURI(uri)
								.withResource(resource)
								.withAccessor(accessor)
								.withGenerated(true)
								.withTypeName(typeName)
								.withConfiguration(classConfiguration)
								.withParentType(Optional.of(parentType))
								.withClassAnnotation(classAnnotation)
								.build());
					} else {
						this.logger
							.warn("No configuration entry found for StructureDefinition {}. No class will be generated for this StructureDefinition.",
									uri);
					}

				}
			}
			return this.logger.exit(newType);
		}

		/**
		 * Determines the {@link ExtensionType} of the StructureDefinition, i.e. whether
		 * it is a simple, a complex or no extension at all.
		 *
		 * @param accessor
		 * @return
		 */
		private ExtensionType determineExtensionType(final IStructureDefinitionAccessor accessor) {
			this.logger.entry(accessor);
			var extensionType = ExtensionType.NONE;
			try {
				extensionType = TypeInformationBuilder.this.structureDefinitionIntrospector.getExtensionType(accessor);
			} catch (final GeneratorException e) {
				this.logger
					.warn("Unable to determine extension type of StructureDefinition {}, assuming this is not an Extension",
							accessor.getUrl().orElseThrow(), e);
			}
			return this.logger.exit(extensionType);
		}

		/**
		 * Determines the fully-qualified {@link ClassName} of the generated class. This
		 * mostly resolves the target namespace.
		 *
		 * @param classConfiguration
		 * @return
		 */
		private ClassName determineTargetClassName(final StructureDefinitionClassConfiguration classConfiguration) {
			this.logger.entry(classConfiguration);
			final var classTargetNamespace = classConfiguration.getTargetNamespace();
			final var namespace = classTargetNamespace.isPresent() ? classTargetNamespace.get()
					: this.configuration
						.getDefaultNamespace()
						.orElseThrow(() -> new IllegalStateException(
								"Either default namespace or per-class namespace has to be configured"));
			final var typeName = ClassName.get(namespace, classConfiguration.getClassName());
			return this.logger.exit(typeName);
		}

		/**
		 * Determines the parent type the current type is derived from.
		 *
		 * @param uri
		 * @param accessor
		 * @return
		 * @throws GeneratorException
		 */
		private ITypeInformation determineParentType(final IStructureDefinitionAccessor accessor)
				throws GeneratorException {
			this.logger.entry(accessor);
			final var baseDefinition = accessor.getBaseDefinition();
			if (baseDefinition.isPresent()) {
				final var baseDefinitionURI = URI.create(baseDefinition.get()); // TODO add prefix? check!
				if (this.resultByURI.containsKey(baseDefinitionURI)) {
					return this.logger.exit(this.resultByURI.get(baseDefinitionURI));
				} else {
					throw this.logger
						.throwing(new GeneratorException(String
							.format("BaseDefinition %s of StructureDefinition %s is neither a framework type nor configured for class generation",
									baseDefinitionURI, accessor.getUrl().orElseThrow())));
				}
			} else {
				throw this.logger
					.throwing(new GeneratorException(String
						.format("StructureDefinition %s has no baseDefinition, unable to determine parent type",
								accessor.getUrl().orElseThrow())));
			}
		}

		/**
		 * Determines the {@link ClassAnnotation} for a generated class.
		 *
		 * @param extensionType
		 * @param parentType
		 * @return
		 */
		private Optional<ClassAnnotation> determineClassAnnotationForGeneratedType(final ExtensionType extensionType,
				final ITypeInformation parentType) {
			this.logger.entry(extensionType, parentType);
			Optional<ClassAnnotation> classAnnotation;
			if (extensionType != ExtensionType.NONE) {
				// If this element is an extension, for now always generate a @Block annotation.
				classAnnotation = Optional.of(ClassAnnotation.BLOCK);
			} else {
				// Inherit the annotation type from the parent type.
				classAnnotation = parentType.getClassAnnotation();
			}
			return this.logger.exit(classAnnotation);
		}

		/**
		 * Ensures that the structure definition has a complete snapshot.
		 *
		 * @param uri
		 * @param accessor
		 * @param parentType
		 * @throws GeneratorException
		 */
		private void ensureSnapshotExists(final URI uri, final IStructureDefinitionAccessor accessor,
				final ITypeInformation parentType) throws GeneratorException {
			this.logger.entry(uri);
			if (accessor.getSnapshot().isEmpty()) {
				throw this.logger
					.throwing(new GeneratorException(
							String.format("StructureDefinition %s does not have a snapshot", uri)));
			}
//			try {
//				final var fhirPackage = TypeInformationBuilder.this.packageRegistry.getPackageOfResource(uri);
//				if (fhirPackage.isEmpty()) {
//					throw this.logger
//						.throwing(new GeneratorException(
//								String.format("Unable to determine package for StructureDefinition %s", uri)));
//				}
//				final var canonicalURL = fhirPackage.get().getCanonicalURL();
//				String url = "";
//				if (canonicalURL.isEmpty()) {
//					this.logger
//						.warn("Package {} of StructureDefinition {} is missing a canonical URL",
//								fhirPackage.get().getName(), uri);
//				} else {
//					url = canonicalURL.get().toString();
//				}
//				final var webUrl = url; // TODO should use the "homepage" entry... probably...?
//				final var profileName = url; // TODO check whether this is correct - not uri.toString() ?
//				this.profileUtilities.generateSnapshot(parentType.getAccessor(), accessor, url, webUrl, profileName);
//			} catch (FHIRException | AmbiguousResourceURIException e) {
//				throw this.logger
//					.throwing(new GeneratorException(
//							String.format("Unable to generate snapshot for StructureDefinition %s", uri), e));
//			}
			this.logger.exit();
		}

	}

}
