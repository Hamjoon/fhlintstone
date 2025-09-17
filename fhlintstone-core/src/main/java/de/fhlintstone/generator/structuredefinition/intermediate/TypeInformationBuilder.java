/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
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
 *
 */
package de.fhlintstone.generator.structuredefinition.intermediate;

import ca.uhn.fhir.model.api.annotation.Child;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.ITypeSpecification;
import de.fhlintstone.accessors.implementations.MappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.implementations.TypeSpecification;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.fhir.ExtensionType;
import de.fhlintstone.fhir.IStructureDefinitionIntrospector;
import de.fhlintstone.fhir.dependencies.IDependencyNode;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeBuilder;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.extern.slf4j.XSlf4j;
import org.hl7.fhir.instance.model.api.IBaseResource;

/**
 * Default implementation of {@link ITypeInformationBuilder}.
 */
@Named
@XSlf4j
public class TypeInformationBuilder implements ITypeInformationBuilder {

    private final IPackageRegistry packageRegistry;
    private final IAccessorProvider accessorProvider;
    private final IFrameworkTypeLocator frameworkTypeLocator;
    private final IGeneratedTypeNameRegistry
            generatedTypeNameRegistry; // FIXME should not be needed any more after refactoring
    private final IStructureDefinitionIntrospector structureDefinitionIntrospector;
    private final IElementTreeBuilder elementTreeBuilder;

    /**
     * Constructor for dependency injection
     *
     * @param packageRegistry                 the {@link IPackageRegistry} to use
     * @param accessorProvider                the {@link IAccessorProvider} to use
     * @param frameworkTypeLocator the {@link IFrameworkTypeLocator} to use
     * @param generatedTypeNameRegistry       the {@link IGeneratedTypeNameRegistry}
     *                                        to use
     * @param structureDefinitionIntrospector the
     *                                        {@link IStructureDefinitionIntrospector}
     *                                        to use
     * @param elementTreeBuilder              the {@link IElementTreeBuilder} to use
     */
    @Inject
    public TypeInformationBuilder(
            IPackageRegistry packageRegistry,
            IAccessorProvider accessorProvider,
            IFrameworkTypeLocator frameworkTypeLocator,
            IGeneratedTypeNameRegistry generatedTypeNameRegistry,
            IStructureDefinitionIntrospector structureDefinitionIntrospector,
            IElementTreeBuilder elementTreeBuilder) {
        super();
        this.packageRegistry = packageRegistry;
        this.accessorProvider = accessorProvider;
        this.frameworkTypeLocator = frameworkTypeLocator;
        this.generatedTypeNameRegistry = generatedTypeNameRegistry;
        this.structureDefinitionIntrospector = structureDefinitionIntrospector;
        this.elementTreeBuilder = elementTreeBuilder;
    }

    @Override
    public Optional<ITypeInformation> buildTypeInformation(
            ProcessConfiguration configuration, IDependencyNode dependencyNode) throws GeneratorException {
        logger.entry(dependencyNode);
        Optional<? extends ITypeInformation> typeInformation;
        final var resource = resolveResource(dependencyNode);
        if (resource.isPresent()) {
            final var resourceType =
                    dependencyNode.getResourceType().orElse(FhirResourceType.fromResource(resource.get()));
            if (resourceType != FhirResourceType.STRUCTURE_DEFINITION) {
                throw logger.throwing(new GeneratorException(String.format(
                        "TypeInformationBuilder for Structure Definitions called for unsupported resource type %s",
                        resourceType)));
            }
            typeInformation = buildTopLevelType(configuration, dependencyNode, resource.get());
        } else {
            throw logger.throwing(new GeneratorException(
                    String.format("Resource %s can not be resolved", dependencyNode.getResourceURI())));
        }
        return logger.exit(typeInformation.map(t -> t));
    }

    /**
     * Retrieves the {@link IBaseResource} that contains the StructureDefinition.
     */
    private Optional<IBaseResource> resolveResource(final IDependencyNode dependencyNode) {
        logger.entry(dependencyNode);
        final var uri = dependencyNode.getResourceURI();
        var resource = dependencyNode.getResource();
        if (!resource.isPresent()) {
            try {
                resource = this.packageRegistry.getUniqueResource(uri);
            } catch (final AmbiguousResourceURIException e) {
                logger.warn("Unable to resolve resource {}", uri, e);
                resource = Optional.empty();
            }
        }
        if (resource.isEmpty()) {
            logger.warn("Ignoring unresolvable resource {}", uri);
        }
        return logger.exit(resource);
    }

    /**
     * Creates the top-level type information object for the configured StructureDefinition.
     */
    @SuppressWarnings("java:S3776") // can't be split up any more without making the intent hard to discern
    private Optional<? extends ITypeInformation> buildTopLevelType(
            ProcessConfiguration configuration, IDependencyNode dependencyNode, IBaseResource resource)
            throws GeneratorException {
        logger.entry(dependencyNode, resource);
        TypeInformation newType = null;
        final var uri = dependencyNode.getResourceURI();
        final var accessor = this.accessorProvider.provideStructureDefinitionAccessor(resource);
        final var classConfiguration = configuration.getStructureDefinition(uri);

        // First check for framework types (which do not have to be generated) and wrap
        // them accordingly.
        final var frameworkType = dependencyNode.getFrameworkType();
        if (frameworkType.isPresent()) {
            newType = buildTopLevelFrameworkType(resource, uri, accessor, frameworkType.get());
        } else {
            // Not a framework type - check for extensions (because we need to distinguish
            // between simple and complex extensions and non-extension types)
            final var extensionType = determineExtensionType(accessor);
            if (extensionType == ExtensionType.SIMPLE) {
                newType = buildTopLevelSimpleExtension(resource, uri, accessor);
            } else {
                if (classConfiguration.isPresent()) {
                    final var elementTree = createElementTree(accessor);
                    if (extensionType == ExtensionType.COMPLEX) {
                        newType = buildTopLevelComplexExtension(
                                classConfiguration.get(), resource, uri, accessor, elementTree);
                    } else {
                        newType =
                                buildTopLevelStructure(classConfiguration.get(), resource, uri, accessor, elementTree);
                    }
                    // Add the nested types after the top-level type has been created.
                    for (final var nestedConfiguration :
                            classConfiguration.get().getNestedClasses()) {
                        newType.addNestedType(buildNestedType(
                                classConfiguration.get(), nestedConfiguration, resource, uri, accessor, elementTree));
                    }
                    // Distribute the fixed values between top-level and nested classes.
                    generateFixedValues(newType, elementTree);
                } else {
                    logger.warn(
                            "No configuration entry found for StructureDefinition {}. No class will be generated for this StructureDefinition.",
                            uri);
                }
            }
        }
        return logger.exit(Optional.ofNullable(newType));
    }

    /**
     * Creates the nested type information object.
     *
     * @param elementTree
     * @return
     * @throws GeneratorException
     */
    private ITypeInformation buildNestedType(
            StructureDefinitionClassConfiguration topLevelConfiguration,
            NestedClassConfiguration nestedConfiguration,
            IBaseResource resource,
            URI uri,
            IStructureDefinitionAccessor topLevelAccessor,
            IElementTree elementTree)
            throws GeneratorException {
        final var elementId = nestedConfiguration.getElementId();
        logger.entry(uri, elementId);
        logger.info("Adding nested type information for element {} of StructureDefinition {}", elementId, uri);

        // The existence of a nested type configuration means that something has to be generated.
        // Therefore we can disregard framework types here.

        // Obtain the element tree node that the nested type configuration refers to.
        final var elementNode = elementTree
                .getNode(elementId)
                .orElseThrow(() -> new GeneratorException(String.format(
                        "Unable to locate element %s in element tree of StructureDefinition %s",
                        elementId, topLevelAccessor.getName().orElse("(none)"))));

        // Determine the type code of the element (for now we assume there's only one type code and ignore the profile).
        final var typeCode = determineNestedElementTypeCode(uri, topLevelAccessor, elementId, elementNode);

        // Determine the annotation to put on the nested class.
        Optional<ClassAnnotation> classAnnotation;
        URI baseDefinition;
        try {
            final var structureDefinitionReference =
                    this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode);
            final var structureDefinition =
                    this.accessorProvider.provideStructureDefinitionAccessor(structureDefinitionReference);
            classAnnotation = this.structureDefinitionIntrospector.getClassAnnotation(structureDefinition);
            baseDefinition = determineBaseDefinition(structureDefinition);
        } catch (final URISyntaxException e) {
            throw new GeneratorException(String.format(
                    "Unable to determine StructureDefinition URI from type code %s for element %s in element tree of StructureDefinition %s",
                    typeCode, elementId, topLevelAccessor.getName().orElse("(none)")));
        }

        final var newType = TypeInformation.builder()
                .withResourceURI(uri)
                .withVersionedResourceUrl(topLevelAccessor.getVersionedUrl())
                .withElementId(Optional.of(elementId))
                .withGenerated(true)
                .withDefinitionName(typeCode)
                .withClassAnnotation(classAnnotation)
                .withTopLevelConfiguration(Optional.of(topLevelConfiguration))
                .withNestedConfiguration(Optional.of(nestedConfiguration))
                .withBaseDefinition(baseDefinition)
                .build();
        generateStructureAttributes(newType, elementNode);
        return logger.exit(newType);
    }

    /**
     * Determine the type code of the element used to generate a nested class.
     * @param uri
     * @param topLevelAccessor
     * @param elementId
     * @param elementNode
     * @return
     * @throws GeneratorException
     */
    private String determineNestedElementTypeCode(
            URI uri,
            IStructureDefinitionAccessor topLevelAccessor,
            final String elementId,
            final IElementTreeNode elementNode)
            throws GeneratorException {
        logger.entry(elementNode);
        final var typeCodes = elementNode.getSnapshotElement().getType().stream()
                .map(type -> type.getCode())
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());
        if (typeCodes.isEmpty()) {
            throw new GeneratorException(String.format(
                    "Unable to determine type code of element %s in element tree of StructureDefinition %s",
                    elementId, topLevelAccessor.getName().orElse("(none)")));
        } else if (typeCodes.size() > 1) {
            throw new GeneratorException(String.format(
                    "Unable to process multiple type codes of element %s in element tree of StructureDefinition %s",
                    elementId, topLevelAccessor.getName().orElse("(none)")));
        }
        final var typeCode = typeCodes.iterator().next();
        logger.debug("Type code of element {} of StructureDefinition {} is {}", elementId, uri, typeCode);
        return logger.exit(typeCode);
    }

    /**
     * Determines the {@link ExtensionType} of the StructureDefinition, i.e. whether
     * it is a simple, a complex or no extension at all.
     */
    private ExtensionType determineExtensionType(final IStructureDefinitionAccessor accessor) {
        logger.entry(accessor);
        var extensionType = ExtensionType.NONE;
        try {
            extensionType = this.structureDefinitionIntrospector.getExtensionType(accessor);
        } catch (final GeneratorException e) {
            logger.warn(
                    "Unable to determine extension type of StructureDefinition {}, assuming this is not an Extension",
                    accessor.getUrl().orElseThrow(),
                    e);
        }
        return logger.exit(extensionType);
    }

    /**
     * Creates the {@link ITypeInformation} for a framework type.
     */
    private TypeInformation buildTopLevelFrameworkType(
            IBaseResource resource,
            final URI uri,
            final IStructureDefinitionAccessor accessor,
            final TypeName frameworkType)
            throws GeneratorException {
        logger.entry(uri);
        final Optional<ClassAnnotation> classAnnotation =
                this.structureDefinitionIntrospector.getClassAnnotationForFrameworkType(frameworkType);
        if (accessor.getSnapshot().isEmpty()) {
            throw new GeneratorException(
                    "Unable to work with framework types where the FHIR package does not contain a snapshot.");
        }
        logger.debug("StructureDefinition {} is a framework type that does not require a generated class", uri);
        final var newType = TypeInformation.builder()
                .withResourceURI(uri)
                .withDefinitionName(accessor.getName().orElseThrow())
                .withDescription(accessor.getDescription())
                .withGenerated(false)
                .withClassAnnotation(classAnnotation)
                .build();
        return logger.exit(newType);
    }

    /**
     * Creates the {@link ITypeInformation} for a StructureDefinition that describes
     * a simple extension.
     */
    private TypeInformation buildTopLevelSimpleExtension(
            IBaseResource resource, URI uri, IStructureDefinitionAccessor accessor) {
        logger.entry(uri);
        logger.debug("StructureDefinition {} is a simple extension that does not require a generated class", uri);
        final var newType = TypeInformation.builder()
                .withResourceURI(uri)
                .withDefinitionName(accessor.getName().orElseThrow())
                .withDescription(accessor.getDescription())
                .withGenerated(false)
                .build();
        return logger.exit(newType);
    }

    /**
     * Creates the {@link ITypeInformation} for a StructureDefinition that describes
     * a complex extension.
     *
     * @param classConfiguration
     * @param elementTree
     * @throws GeneratorException
     */
    private TypeInformation buildTopLevelComplexExtension(
            StructureDefinitionClassConfiguration classConfiguration,
            IBaseResource resource,
            URI uri,
            IStructureDefinitionAccessor accessor,
            IElementTree elementTree)
            throws GeneratorException {
        logger.entry(uri);
        final var newType = prepareTopLevelClassInformation(classConfiguration, resource, uri, accessor);
        generateExtensionAttributes(newType, elementTree.getRootNode());
        return logger.exit(newType);
    }

    /**
     * Creates the {@link ITypeInformation} for a StructureDefinition that describes
     * a non-extension structure
     *
     * @param classConfiguration
     * @param elementTree
     * @throws GeneratorException
     */
    private TypeInformation buildTopLevelStructure(
            StructureDefinitionClassConfiguration classConfiguration,
            IBaseResource resource,
            URI uri,
            IStructureDefinitionAccessor accessor,
            IElementTree elementTree)
            throws GeneratorException {
        logger.entry(uri);
        final var newType = prepareTopLevelClassInformation(classConfiguration, resource, uri, accessor);
        generateStructureAttributes(newType, elementTree.getRootNode());
        return logger.exit(newType);
    }

    /**
     * Prepares the type information object with properties that are common for all
     * generated classes. Precondition: The StructureDefinition describes a custom
     * structure or a complex extension (for simple extensions and framework types,
     * no class is generated).
     */
    private TypeInformation prepareTopLevelClassInformation(
            StructureDefinitionClassConfiguration classConfiguration,
            IBaseResource resource,
            final URI uri,
            final IStructureDefinitionAccessor accessor)
            throws GeneratorException {
        logger.entry(uri);
        final var classAnnotation = this.structureDefinitionIntrospector.getClassAnnotation(accessor);
        ensureSnapshotExists(uri, accessor);
        logger.debug("Building type information for StructureDefinition {}", uri);
        final var newType = TypeInformation.builder()
                .withResourceURI(uri)
                .withVersionedResourceUrl(accessor.getVersionedUrl())
                .withDefinitionName(accessor.getName().orElseThrow())
                .withDescription(accessor.getDescription())
                .withGenerated(true)
                .withTopLevelConfiguration(Optional.of(classConfiguration))
                .withBaseDefinition(determineBaseDefinition(accessor))
                .withClassAnnotation(classAnnotation)
                .build();
        return logger.exit(newType);
    }

    /**
     * Determines the base definition URI.
     * @param accessor
     * @return
     * @throws GeneratorException
     */
    private URI determineBaseDefinition(IStructureDefinitionAccessor accessor) throws GeneratorException {
        logger.entry(accessor);
        final var baseDefinition = accessor.getBaseDefinition();
        if (baseDefinition.isPresent()) {
            try {
                final var baseDefinitionURI =
                        this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(baseDefinition.get());
                return logger.exit(baseDefinitionURI);
            } catch (final URISyntaxException e) {
                throw logger.throwing(new GeneratorException(
                        String.format(
                                "Unable to resolve BaseDefinition %s of StructureDefinition %s.",
                                baseDefinition.get(), accessor.getUrl().orElse("(unknown)")),
                        e));
            }
        } else {
            throw logger.throwing(new GeneratorException(String.format(
                    "StructureDefinition %s has no baseDefinition, unable to determine parent type",
                    accessor.getUrl().orElse("(unknown)"))));
        }
    }

    /**
     * Ensures that the structure definition has a complete snapshot.
     */
    private void ensureSnapshotExists(final URI uri, final IStructureDefinitionAccessor accessor)
            throws GeneratorException {
        logger.entry(uri);
        if (accessor.getSnapshot().isEmpty()) {
            throw logger.throwing(
                    new GeneratorException(String.format("StructureDefinition %s does not have a snapshot", uri)));
        }
        // TODO #17 enable snapshot generation
        //			try {
        //				final var fhirPackage = this.packageRegistry.getPackageOfResource(uri);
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
        //				final var webUrl = url; // maybe use the "homepage" entry... probably...?
        //				final var profileName = url; // check whether this is correct - not uri.toString() ?
        //				this.profileUtilities.generateSnapshot(parentType.getAccessor(), accessor, url, webUrl, profileName);
        //			} catch (FHIRException | AmbiguousResourceURIException e) {
        //				throw this.logger
        //					.throwing(new GeneratorException(
        //							String.format("Unable to generate snapshot for StructureDefinition %s", uri), e));
        //			}
        logger.exit();
    }

    /**
     * Creates an {@link IElementTree} to extract the attribute information.
     */
    private IElementTree createElementTree(final IStructureDefinitionAccessor accessor) throws GeneratorException {
        logger.entry(accessor);
        Optional<IBaseResource> baseResource;
        try {
            baseResource = this.packageRegistry.getUniqueResource(URI.create(accessor.getBaseDefinition()
                    .orElseThrow(() -> new GeneratorException("StructureDefinition must have a baseDefinition set"))));
        } catch (final AmbiguousResourceURIException e) {
            throw new GeneratorException("Resource URI is not unique", e);
        }
        final var baseAccessor = this.accessorProvider.provideStructureDefinitionAccessor(
                baseResource.orElseThrow(() -> new GeneratorException("Unable to load resource")));
        final var elementTree = this.elementTreeBuilder.buildElementTree(accessor, baseAccessor);
        return logger.exit(elementTree);
    }

    /**
     * Generates the attributes used to represent the elements of a complex
     * extension.
     */
    private void generateExtensionAttributes(TypeInformation information, IElementTreeNode elementTreeNode)
            throws GeneratorException {
        logger.entry(elementTreeNode);
        // For a complex extension, we have to examine the slices of the element
        // Extension.extension.
        final var extensionNode = elementTreeNode
                .getChild("extension")
                .orElseThrow(
                        () -> new GeneratorException("A complex extension must have an Extension.extension element"));
        for (final var slice : extensionNode.getSlices()) {
            final var fhirName = slice.getSliceName().orElseThrow();
            // Each slice has to have the the type Extension - check that first.
            final var sliceTypes = slice.getSnapshotElement().getType();
            if (sliceTypes.size() != 1) {
                throw logger.throwing(new GeneratorException(String.format(
                        "Slice %s has no or multiple type entries, expected exactly one", slice.getId())));
            }
            final var sliceTypeCode = sliceTypes.get(0).getCode().orElse("(not set)");
            if (!sliceTypeCode.equals("Extension")) {
                throw logger.throwing(new GeneratorException(
                        String.format("Slice %s has type code %s, expected Extension", slice.getId(), sliceTypeCode)));
            }
            final var sliceTypeProfiles = sliceTypes.get(0).getProfile();
            if (sliceTypeProfiles.isEmpty()) {
                // This slice is an inline extension without a distinct type. We have to get the
                // Extension.extension.value[x] element to determine the type.
                final var valueNode = slice.getChild("value[x]")
                        .orElseThrow(() -> new GeneratorException(
                                String.format("Element Extension.value[x] is missing in element %s", slice.getId())));
                final var types = getTypes(valueNode.getSnapshotElement());
                final var modelTypes = getModelTypes(valueNode.getSnapshotElement(), information.getResourceURI());
                final var valueSet = getBindingValueSet(valueNode.getSnapshotElement());
                final var element = slice.getSnapshotElement();
                logger.debug("Generating attribute for inline extension element {}", slice.getId());
                information.addAttribute(TypeAttribute.builder()
                        .withFhirName(fhirName)
                        .withElementId(slice.getId())
                        .withMin(mapMinCardinality(element))
                        .withMax(mapMaxCardinality(element))
                        .withTypes(types)
                        .withModelTypes(modelTypes)
                        .withExtensionUrl(Optional.of(fhirName))
                        .withExtension(true)
                        .withModifier(false)
                        .withDefinition(element.getDefinition())
                        .withShortDefinition(element.getShort())
                        .withBindingValueSet(valueSet)
                        .build());
            } else {
                // This slice is a nested extension with a distinct type.
                final var profileStrings = sliceTypeProfiles.stream()
                        .map(canonical -> canonical.getValue().orElse(""))
                        .filter(s -> !Strings.isNullOrEmpty(s))
                        .toList();
                final var types = getTypesForExtension(slice.getSnapshotElement());
                final var modelTypes = getModelTypes(slice.getId(), profileStrings);
                final var element = slice.getSnapshotElement();
                final var typeProfile = element.getType().stream()
                        .flatMap(t -> t.getProfile().stream())
                        .map(canonical -> canonical.getValue().orElse(""))
                        .filter(s -> !Strings.isNullOrEmpty(s))
                        .findFirst();
                logger.debug("Generating attribute for nested extension element {}", slice.getId());
                information.addAttribute(TypeAttribute.builder()
                        .withFhirName(fhirName)
                        .withElementId(slice.getId())
                        .withMin(mapMinCardinality(element))
                        .withMax(mapMaxCardinality(element))
                        .withTypes(types)
                        .withModelTypes(modelTypes)
                        .withExtensionUrl(typeProfile)
                        .withExtension(true)
                        .withModifier(false)
                        .withDefinition(element.getDefinition())
                        .withShortDefinition(element.getShort())
                        .build());
            }
        }
        logger.exit();
    }

    /**
     * Generates the attributes used to represent the elements of a custom
     * structure.
     */
    private void generateStructureAttributes(TypeInformation information, IElementTreeNode elementTreeNode)
            throws GeneratorException {
        logger.entry(elementTreeNode);
        // For a custom structure, check the entire element tree. Note: We
        // only create attributes for the added nodes and extensions of the root node,
        // not for any extension or addition lower down in the tree.
        for (final var node : elementTreeNode.getChildren()) {
            final var fhirName = node.getLocalName();
            if (node.getBaseRelationship() == ElementBaseRelationship.ADDED) {
                final var types = getTypes(node.getSnapshotElement());
                final var modelTypes = getModelTypes(node.getSnapshotElement(), information.getResourceURI());
                final var valueSet = getBindingValueSet(node.getSnapshotElement());
                final var element = node.getSnapshotElement();
                logger.debug("Generating attribute for added element {}", node.getId());

                information.addAttribute(TypeAttribute.builder()
                        .withFhirName(fhirName)
                        .withElementId(node.getId())
                        .withMin(mapMinCardinality(element))
                        .withMax(mapMaxCardinality(element))
                        .withTypes(types)
                        .withModelTypes(modelTypes)
                        .withExtension(false)
                        .withModifier(false)
                        .withDefinition(element.getDefinition())
                        .withShortDefinition(element.getShort())
                        .withBindingValueSet(valueSet)
                        .build());
            }
            final var isExtension = fhirName.equals("extension");
            final var isModifierExtension = fhirName.equals("modifierExtension");
            if (isExtension || isModifierExtension) {
                for (final var extensionNode : node.getSlices()) {
                    // do not generate new attributes for extensions that are already present in the parent class
                    if (extensionNode.getBaseRelationship() != ElementBaseRelationship.UNCHANGED) {
                        generateAttributeForExtension(information, isExtension, isModifierExtension, extensionNode);
                    }
                }
            }
        }
        logger.exit();
    }

    /**
     * Generates an attribute for an extension that was added to a structure.
     */
    private void generateAttributeForExtension(
            TypeInformation information,
            final boolean isExtension,
            final boolean isModifierExtension,
            final IElementTreeNode extensionNode)
            throws GeneratorException {
        logger.entry(extensionNode);
        logger.debug(
                "Generating attribute for{}extension {}",
                (isModifierExtension ? " modifier " : " "),
                extensionNode.getId());
        final var fhirName = extensionNode.getSliceName().orElseThrow();
        final var element = extensionNode.getSnapshotElement();

        // the extension type is the profile of the type reference with type code
        // Extension
        final var extensionProfiles = element.getType().stream()
                .filter(type -> type.getCode().orElse("").equals("Extension"))
                .flatMap(type -> type.getProfile().stream())
                .map(canonical -> canonical.getValue().orElse(""))
                .filter(s -> !Strings.isNullOrEmpty(s))
                .toList();
        if (extensionProfiles.size() != 1) {
            throw logger.throwing(new GeneratorException(
                    String.format("Type of extension %s is not present or not unique", element.getId())));
        }

        final var types = getTypesForExtension(element);
        final var modelTypes = getModelTypes(extensionNode.getId(), extensionProfiles);
        final var valueSet = getBindingValueSet(element);
        information.addAttribute(TypeAttribute.builder()
                .withFhirName(fhirName)
                .withElementId(extensionNode.getId())
                .withMin(mapMinCardinality(element))
                .withMax(mapMaxCardinality(element))
                .withTypes(types)
                .withModelTypes(modelTypes)
                .withExtension(isExtension || isModifierExtension)
                .withModifier(isModifierExtension)
                .withExtensionUrl(Optional.of(extensionProfiles.getFirst()))
                .withDefinition(element.getDefinition())
                .withShortDefinition(element.getShort())
                .withBindingValueSet(valueSet)
                .build());
        logger.exit();
    }

    /**
     * Maps the minimum cardinality from the FHIR value to an integer usable by the
     * generator.
     */
    private int mapMinCardinality(IElementDefinitionAccessor element) throws GeneratorException {
        logger.entry(element);
        final var min = element.getMin();
        if (min.isEmpty()) {
            throw logger.throwing(
                    new GeneratorException(String.format("min cardinality of element %s is missing", element.getId())));
        }
        return logger.exit(min.get());
    }

    /**
     * Maps the maximum cardinality from the FHIR value to an integer usable by the
     * generator.
     */
    private int mapMaxCardinality(IElementDefinitionAccessor element) throws GeneratorException {
        final var max = element.getMax();
        if (max.isEmpty()) {
            throw logger.throwing(
                    new GeneratorException(String.format("max cardinality of element %s is missing", element.getId())));
        }
        final var maxValue = max.get();
        if (maxValue.equals("*")) {
            return logger.exit(Child.MAX_UNLIMITED);
        }
        try {
            return logger.exit(Integer.parseInt(maxValue));
        } catch (final NumberFormatException e) {
            throw logger.throwing(new GeneratorException(
                    String.format("max cardinality of element %s is not * or a valid number", element.getId()), e));
        }
    }

    /**
     * Determines the value set reference to add to the generated attribute.
     */
    private Optional<String> getBindingValueSet(IElementDefinitionAccessor element) {
        logger.entry(element);
        Optional<String> result = Optional.empty();
        final var binding = element.getBinding();
        if (binding.isPresent()) {
            result = binding.get().getValueSet();
        }
        return logger.exit(result);
    }

    /**
     * Converts the FHIR type specification of an element definition for a non-extension element.
     */
    private ImmutableCollection<ITypeSpecification> getTypes(IElementDefinitionAccessor element)
            throws GeneratorException {
        logger.entry(element);
        final var elementId = element.getId().orElse("(no ID)");
        final var result = new ArrayList<ITypeSpecification>();
        for (final var accessor : element.getType()) {
            try {
                final var typeCode = accessor.getCode()
                        .orElseThrow(() -> logger.throwing(new GeneratorException(
                                String.format("Invalid ElementDefinition %s: type.code is missing", elementId))));
                final var typeCodeURI = this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode);
                final var builder =
                        TypeSpecification.builder().withTypeCode(typeCode).withTypeCodeURI(typeCodeURI);
                for (final var profile : accessor.getProfile()) {
                    final var value = profile.getValue();
                    if (value.isPresent()) {
                        final var profileURI =
                                this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(value.get());
                        builder.withProfile(value.get()).withProfileURI(profileURI);
                    }
                }
                for (final var targetProfile : accessor.getTargetProfile()) {
                    final var value = targetProfile.getValue();
                    if (value.isPresent()) {
                        final var profileURI =
                                this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(value.get());
                        builder.withProfile(value.get()).withProfileURI(profileURI);
                    }
                }
                result.add(builder.build());
            } catch (final URISyntaxException e) {
                throw logger.throwing(new GeneratorException(
                        String.format("Invalid ElementDefinition %s: invalid URI", elementId), e));
            }
        }
        return logger.exit(ImmutableList.copyOf(result));
    }

    /**
     * Determines the FHIR type specification of a property
     * @param property
     * @return
     * @throws GeneratorException
     */
    private ImmutableCollection<ITypeSpecification> getTypes(IPropertyAccessor property) throws GeneratorException {
        logger.entry(property);
        try {
            final var typeCode = property.getTypeCode();
            final var typeCodeURI = this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode);
            final var spec = TypeSpecification.builder()
                    .withTypeCode(typeCode)
                    .withTypeCodeURI(typeCodeURI)
                    .build();
            return logger.exit(ImmutableList.of(spec));
        } catch (final URISyntaxException e) {
            throw logger.throwing(new GeneratorException(
                    String.format("Invalid property definition %s: invalid URI", property.getName()), e));
        }
    }

    /**
     * Determines the FHIR type specification of a property
     * @param property
     * @return
     * @throws GeneratorException
     */
    private ImmutableCollection<ITypeSpecification> getTypes(IBaseAccessor base) throws GeneratorException {
        logger.entry(base);
        try {
            final var typeCode = base.getFhirType().orElseThrow();
            final var typeCodeURI = this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(typeCode);
            final var spec = TypeSpecification.builder()
                    .withTypeCode(typeCode)
                    .withTypeCodeURI(typeCodeURI)
                    .build();
            return logger.exit(ImmutableList.of(spec));
        } catch (final URISyntaxException | NoSuchElementException e) {
            throw logger.throwing(new GeneratorException(
                    String.format(
                            "Invalid base definition %s: invalid URI",
                            base.getId().orElse("(no id)")),
                    e));
        }
    }

    /**
     * Determines the HAPI types that represent the FHIR types of an element for a
     * non-extension element.
     */
    private ImmutableCollection<IMappedType> getModelTypes(IElementDefinitionAccessor element, URI topLevelTypeURI)
            throws GeneratorException {
        logger.entry(element);
        final var elementId = element.getId().orElseThrow();
        try {
            final var modelTypes = this.frameworkTypeLocator.determineModelTypes(element, uri -> {
                ClassName preferredType = null;
                // first check if a nested type is available
                preferredType = this.generatedTypeNameRegistry
                        .getNestedClassName(topLevelTypeURI, elementId)
                        .orElse(null);
                if (preferredType == null) {
                    // no nested type, check for a top-level type
                    preferredType =
                            this.generatedTypeNameRegistry.getClassName(uri).orElse(null);
                }
                return Optional.ofNullable((TypeName) preferredType);
            });
            return logger.exit(modelTypes);
        } catch (final TypeLocatorException e) {
            throw logger.throwing(new GeneratorException(e.getMessage(), e));
        }
    }

    /**
     * Converts the FHIR type specification of an element definition for an extension element.
     */
    private ImmutableCollection<ITypeSpecification> getTypesForExtension(IElementDefinitionAccessor element)
            throws GeneratorException {
        logger.entry(element);
        final var extensionURIs = getExtensionURIs(element);
        // For a simple extension with a single type, we have to incorporate the
        // extension into the top-level class.
        if (extensionURIs.size() == 1) {
            final var extensionAccessor = getExtensionAccessor(extensionURIs.getFirst());
            final var extensionType = this.structureDefinitionIntrospector.getExtensionType(extensionAccessor);
            if (extensionType == ExtensionType.SIMPLE) {
                // For a simple extension, the type of the value[x] element determines the
                // attribute type (because the generated attributes will be incorporated into
                // the
                // top-level class).
                final var extensionElementTree = this.elementTreeBuilder.buildElementTree(extensionAccessor);
                final var valueNode = extensionElementTree
                        .getNode("Extension.value[x]")
                        .orElseThrow(() -> new GeneratorException(String.format(
                                "Element Extension.value[x] is missing in Extension %s",
                                extensionAccessor.getUrl().orElse("?"))));
                return logger.exit(getTypes(valueNode.getSnapshotElement()));
            }
        }
        // For a complex extension or a simple extension with multiple profiles, we
        // return the original reference because the extension
        // has to be generated as a separate class.
        return logger.exit(getTypes(element));
    }

    /**
     * Retrieves an accessor to examine an extension element.
     */
    private IStructureDefinitionAccessor getExtensionAccessor(URI extensionURI) throws GeneratorException {
        logger.entry(extensionURI);
        final IBaseResource extensionResource;
        try {
            extensionResource = this.packageRegistry
                    .getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, extensionURI)
                    .orElseThrow(() -> logger.throwing(new GeneratorException(
                            String.format("Type of extension %s could not be located", extensionURI))));
        } catch (final AmbiguousResourceURIException e) {
            throw logger.throwing(new GeneratorException(
                    String.format("Type of extension %s could not be located", extensionURI), e));
        }
        final var extensionAccessor = this.accessorProvider.provideStructureDefinitionAccessor(extensionResource);
        return logger.exit(extensionAccessor);
    }

    /**
     * Determines the profile URIs of an extension element.
     * @param element
     * @return
     * @throws GeneratorException
     */
    private List<URI> getExtensionURIs(IElementDefinitionAccessor element) throws GeneratorException {
        logger.entry(element);
        final var extensionProfiles = element.getType().stream()
                .filter(type -> type.getCode().orElse("").equals("Extension"))
                .flatMap(type -> type.getProfile().stream())
                .map(canonical -> canonical.getValue().orElse(""))
                .filter(s -> !Strings.isNullOrEmpty(s))
                .map(profile -> URI.create(profile))
                .toList();
        if (extensionProfiles.isEmpty()) {
            throw logger.throwing(new GeneratorException(String.format(
                    "Extension %s does not have a profile set", element.getId().orElse("(no ID)"))));
        }
        return logger.exit(extensionProfiles);
    }

    /**
     * Determines the HAPI types that represent the FHIR types of an element for an
     * extension element.
     *
     * @param id the element/extension ID (only used for logging purposes)
     */
    private ImmutableCollection<IMappedType> getModelTypes(final String id, final List<String> extensionProfiles)
            throws GeneratorException {
        logger.entry(id);
        final ImmutableCollection<IMappedType> modelTypes;
        final var extensionProfile = extensionProfiles.getFirst();
        final var extensionURI = URI.create(extensionProfile);
        final IBaseResource extensionResource;
        try {
            extensionResource = this.packageRegistry
                    .getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, extensionURI)
                    .orElseThrow(() -> logger.throwing(
                            new GeneratorException(String.format("Type of extension %s could not be located", id))));
        } catch (final AmbiguousResourceURIException e) {
            throw logger.throwing(
                    new GeneratorException(String.format("Type of extension %s could not be located", id), e));
        }
        final var extensionAccessor = this.accessorProvider.provideStructureDefinitionAccessor(extensionResource);
        final var extensionType = this.structureDefinitionIntrospector.getExtensionType(extensionAccessor);

        switch (extensionType) {
            case ExtensionType.SIMPLE -> {
                // for a simple extension, the type of the value[x] element determines the
                // attribute type
                final var extensionElementTree = this.elementTreeBuilder.buildElementTree(extensionAccessor);
                final var valueNode = extensionElementTree
                        .getNode("Extension.value[x]")
                        .orElseThrow(() -> new GeneratorException(
                                String.format("Element Extension.value[x] is missing in Extension %s", extensionURI)));
                modelTypes = getModelTypes(valueNode.getSnapshotElement(), extensionURI);
            }
            case ExtensionType.COMPLEX -> {
                // for a complex extension, try to locate a generated type
                final var generatedType = this.generatedTypeNameRegistry.getClassName(extensionURI);
                if (generatedType.isPresent()) {
                    modelTypes = ImmutableSet.of(MappedType.builder()
                            .withTypeCode(Optional.of("Extension"))
                            .withTypeCodeURI(
                                    Optional.of(URI.create("http://hl7.org/fhir/StructureDefinition/Extension")))
                            .withProfile(Optional.of(extensionProfile))
                            .withProfileURI(Optional.of(extensionURI))
                            .withPreferredType(Optional.of((TypeName) generatedType.get()))
                            .build());
                } else {
                    logger.warn(
                            "No generated type for Extension {}, defaulting to generic implementation", extensionURI);
                    try {
                        modelTypes = ImmutableSet.of(MappedType.builder()
                                .withTypeCode(Optional.of("Extension"))
                                .withTypeCodeURI(
                                        Optional.of(this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(
                                                "Extension")))
                                .withPreferredType(Optional.of(this.frameworkTypeLocator.getExtensionType()))
                                .build());
                    } catch (final URISyntaxException e) {
                        // URI should be fixed, so this is unlikely to occur
                        throw logger.throwing(new GeneratorException(e.getMessage(), e));
                    }
                }
            }
            default ->
                throw logger.throwing(
                        new IllegalStateException("Extension type must be SIMPLE or COMPLEX at this point"));
        }
        return logger.exit(modelTypes);
    }

    /**
     * Generates the fixed/pattern value information.
     * @throws GeneratorException
     */
    private void generateFixedValues(TypeInformation newType, IElementTree elementTree) throws GeneratorException {
        logger.entry(newType, elementTree);
        // We need a map of Element.id to the nested classes to route the fixed values
        // that belong to nested classes correctly.
        final var targetTypes = newType.getNestedTypes().stream()
                .map(nt -> (TypeInformation) nt)
                .collect(Collectors.toMap(nt -> nt.getElementId().orElseThrow(), nt -> nt));
        generateFixedValuesForType(newType, elementTree.getRootNode(), targetTypes);
        logger.exit();
    }

    /**
     * Generates the fixed/pattern values for either the top-level type or a nested
     * class
     *
     * @param newType     the target type to add the fixed values to
     * @param rootNode    the root node of the tree for the top-level structure or
     *                    the node that corresponds to the nested class
     * @param targetTypes a map of new target types to adress when encountering the
     *                    sub-tree
     * @throws GeneratorException
     */
    private void generateFixedValuesForType(
            TypeInformation newType, IElementTreeNode rootNode, Map<String, TypeInformation> targetTypes)
            throws GeneratorException {
        logger.entry(newType, rootNode);
        logger.info("Generating fixed values for element", rootNode.getId());
        for (final var childNode : rootNode.getChildren()) {
            generateFixedValuesForNode(childNode, targetTypes).forEach(newType::addFixedValue);
        }
        if (rootNode.hasSlices()) {
            // TODO #147 - include slices of regular elements in fixed/pattern value generation
            // TODO #148 - include extensions in fixed/pattern value generation
            logger.warn(
                    "Root element {} has slices - don't know how to handle these, ignoring them for now",
                    rootNode.getId());
        }
        logger.exit();
    }

    /**
     * Generates the fixed/pattern values for a node by either deferring to
     * {@link #generateFixedValuesForType(TypeInformation, IElementTreeNode, Map)}
     * for a new type or by creating a combined rule for the entire sub-tree of the
     * node.
     *
     * @param node the node to examine
     * @param targetTypes a map of new target types to address when encountering the
     *                    sub-tree
     * @return the fixed value description of the node, if needed
     * @throws GeneratorException
     */
    private ImmutableList<ITypeFixedValue> generateFixedValuesForNode(
            IElementTreeNode node, Map<String, TypeInformation> targetTypes) throws GeneratorException {
        logger.entry(node);
        if (targetTypes.containsKey(node.getId())) {
            // start a new sub-tree for the nested class
            generateFixedValuesForType(targetTypes.get(node.getId()), node, targetTypes);
            return logger.exit(ImmutableList.of());
        } else {
            final var result = new ArrayList<ITypeFixedValue>();
            // collect the fixed values of the child nodes and if necessary create a
            // combined value for the entire node
            if (node.hasChildren()) {
                generateFixedValuesForChildNodes(node, targetTypes).ifPresent(result::add);
            }
            // check whether the node has a fixed value or
            // pattern itself, unless it is excluded from fixed value generation
            if (!isElementExcludedFromFixedValues(node)) {
                generateFixedValueForNodeValue(node).ifPresent(result::add);
            }
            if (node.hasSlices()) {
                // TODO #147 - include slices of regular elements in fixed/pattern value generation
                // TODO #148 - include extensions in fixed/pattern value generation
                logger.warn(
                        "Slices of element {} are currently not included in fixed / pattern value determination",
                        node.getId());
            }
            return logger.exit(ImmutableList.copyOf(result));
        }
    }

    /**
     * For a node that has children, generate the fixed values for the child nodes and if necessary combine them into one value.
     * @param node the node to examine
     * @param targetTypes a map of new target types to address when encountering the
     *                    sub-tree
     * @return the fixed value description of the node, if needed
     * @throws GeneratorException
     */
    private Optional<ITypeFixedValue> generateFixedValuesForChildNodes(
            IElementTreeNode node, Map<String, TypeInformation> targetTypes) throws GeneratorException {
        logger.entry(node);
        final var topLevelTypeURI = node.getTree()
                .getStructureDefinition()
                .getUrl()
                .map(URI::create)
                .orElseThrow();
        final var snapshotElement = node.getSnapshotElement();
        final var childValues = new ArrayList<ITypeFixedValue>();
        for (final var child : node.getChildren()) {
            childValues.addAll(generateFixedValuesForNode(child, targetTypes));
        }
        if (!childValues.isEmpty()) {
            final var mappedType = getTypeForFixedValue(snapshotElement, topLevelTypeURI);
            if (mappedType.isPresent()) {
                final var nodeValue = TypeFixedValue.builder()
                        .withElementId(snapshotElement.getId().orElseThrow())
                        .withElementPath(snapshotElement.getPath().orElseThrow())
                        .withLocalName(node.getLocalName())
                        .withType(mappedType.get().getType().orElseThrow())
                        .withTypes(getTypes(snapshotElement))
                        .build();
                childValues.forEach(nodeValue::addComponentValue);
                return logger.exit(Optional.of(nodeValue));
            }
        }
        return logger.exit(Optional.empty());
    }

    /**
     * Determines whether a node is excluded from the fixed/pattern value generation.
     */
    private boolean isElementExcludedFromFixedValues(IElementTreeNode node) {
        logger.entry(node);
        final var elementId = node.getId();
        if (elementId.endsWith(".meta.profile") || elementId.equals("Extension.url")) {
            return logger.exit(true);
        }
        return logger.exit(false);
    }

    /**
     * Generates the value entry for a single node that has no children, if required.
     * @throws GeneratorException
     * @throws UnsupportedTypeException
     */
    private Optional<ITypeFixedValue> generateFixedValueForNodeValue(IElementTreeNode node)
            throws UnsupportedTypeException, GeneratorException {
        logger.entry(node);
        final var topLevelTypeURI = node.getTree()
                .getStructureDefinition()
                .getUrl()
                .map(URI::create)
                .orElseThrow();
        final var snapshotElement = node.getSnapshotElement();
        // an ElementDefinition can have either a fixed value or a pattern, but not both
        final var nodeFixedOrPattern = snapshotElement.getFixed().or(snapshotElement::getPattern);
        if (nodeFixedOrPattern.isPresent()) {
            if (nodeFixedOrPattern.get() instanceof final IPrimitiveTypeAccessor primitiveAccessor) {
                // we can use the primitive type to generate the value directly
                final var mappedType = getTypeForFixedValue(snapshotElement, topLevelTypeURI);
                if (mappedType.isPresent()) {
                    return logger.exit(Optional.of(TypeFixedValue.builder()
                            .withElementId(snapshotElement.getId().orElseThrow())
                            .withElementPath(snapshotElement.getPath().orElseThrow())
                            .withLocalName(node.getLocalName())
                            .withType(mappedType.get().getType().orElseThrow())
                            .withTypes(getTypes(snapshotElement))
                            .withValue(primitiveAccessor.getStringifiedValue())
                            .build()));
                }
            } else {
                // we have to examine the properties of the value and transfer them individually
                final var mappedType = getTypeForFixedValue(snapshotElement, topLevelTypeURI);
                if (mappedType.isPresent()) {
                    return logger.exit(generateFixedValueForProperties(
                            nodeFixedOrPattern.get(),
                            mappedType.get().getType().orElseThrow(),
                            snapshotElement.getId().orElseThrow(),
                            snapshotElement.getPath().orElseThrow(),
                            node.getLocalName()));
                }
            }
        }
        return logger.exit(Optional.empty());
    }

    /**
     * Generates the value entry for a (simple or complex) property container.
     * @throws GeneratorException
     */
    private Optional<ITypeFixedValue> generateFixedValueForProperties(
            final IBaseAccessor propertyContainer, TypeName type, String id, String path, String localName)
            throws GeneratorException {
        logger.entry(propertyContainer);
        final var properties = propertyContainer.children().stream()
                .filter(IPropertyAccessor::hasValues)
                .toList();
        if (!properties.isEmpty()) {
            final var nodeValue = TypeFixedValue.builder()
                    .withElementId(id)
                    .withElementPath(path)
                    .withLocalName(localName)
                    .withType(type)
                    .withTypes(getTypes(propertyContainer))
                    .build();
            for (final var property : properties) {
                if (property.getValues().size() > 1) {
                    logger.warn(
                            "Multiple values of property {} found - only first value will be used for code generation",
                            property.getName());
                }
                final var propertyId = id + "." + property.getName();
                final var propertyPath = path + "." + property.getName();
                final var propertyValue = property.getValues().get(0);
                if (propertyValue instanceof final IPrimitiveTypeAccessor primitiveValue) {
                    // we can use the primitive type to generate the value directly
                    final var stringifiedValue = primitiveValue.getStringifiedValue();
                    nodeValue.addComponentValue(TypeFixedValue.builder()
                            .withElementId(propertyId)
                            .withElementPath(propertyPath)
                            .withLocalName(property.getName())
                            .withType(this.frameworkTypeLocator.getPrimitiveType(
                                    stringifiedValue.orElseThrow().getDatatype()))
                            .withTypes(getTypes(property))
                            .withValue(stringifiedValue)
                            .build());
                } else {
                    // we have to examine the sub-properties
                    Optional<TypeName> propertyType = Optional.empty();
                    try {
                        final var propertyTypeReference =
                                this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(
                                        property.getTypeCode());
                        propertyType = this.frameworkTypeLocator.determineType(propertyTypeReference);
                    } catch (final URISyntaxException e) {
                        logger.debug("Error resolving type code {}", property.getTypeCode(), e);
                    }
                    if (propertyType.isPresent()) {
                        final var subPropertyValue = generateFixedValueForProperties(
                                propertyValue, propertyType.get(), propertyId, propertyPath, property.getName());
                        if (subPropertyValue.isPresent()) {
                            nodeValue.addComponentValue(subPropertyValue.get());
                        } else {
                            logger.warn(
                                    "Property {} has non-primitive value of type {} and did not provide any sub-properties and will be ignored",
                                    property.getName(),
                                    propertyValue.getClass().getCanonicalName());
                        }
                    } else {
                        logger.warn(
                                "Type of property {} ({}) cannot be resolved to a framework type and will be ignored",
                                property.getName(),
                                property.getTypeCode());
                    }
                }
            }
            return logger.exit(Optional.of(nodeValue));
        }
        return logger.exit(Optional.empty());
    }

    private Optional<IMappedType> getTypeForFixedValue(IElementDefinitionAccessor element, URI topLevelTypeURI) {
        logger.entry(element);
        try {
            final var types = getModelTypes(element, topLevelTypeURI);
            switch (types.size()) {
                case 0:
                    logger.warn(
                            "Unable to determine type to represent element {} as a fixed value, ignoring subtree",
                            element.getId().orElse("?"));
                    return logger.exit(Optional.empty());
                case 1:
                    return logger.exit(Optional.of(types.iterator().next()));
                default:
                    logger.warn(
                            "Unable to uniquely determine type to represent element {} as a fixed value, ignoring subtree",
                            element.getId().orElse("?"));
                    return logger.exit(Optional.empty());
            }
        } catch (final GeneratorException e) {
            logger.warn(
                    "Unable to determine types to represent element {} as a fixed value, ignoring subtree",
                    element.getId().orElse("?"),
                    e);
            return logger.exit(Optional.empty());
        }
    }
}
