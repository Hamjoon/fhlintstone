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
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.MappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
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
import de.fhlintstone.utilities.StringUtilities;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.inject.Inject;
import javax.inject.Named;
import javax.lang.model.SourceVersion;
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
    private final IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private final IStructureDefinitionIntrospector structureDefinitionIntrospector;
    private final IElementTreeBuilder elementTreeBuilder;

    /**
     * Constructor for dependency injection
     *
     * @param packageRegistry                 the {@link IPackageRegistry} to use
     * @param accessorProvider                the {@link IAccessorProvider} to use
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
            IGeneratedTypeNameRegistry generatedTypeNameRegistry,
            IStructureDefinitionIntrospector structureDefinitionIntrospector,
            IElementTreeBuilder elementTreeBuilder) {
        super();
        this.packageRegistry = packageRegistry;
        this.accessorProvider = accessorProvider;
        this.generatedTypeNameRegistry = generatedTypeNameRegistry;
        this.structureDefinitionIntrospector = structureDefinitionIntrospector;
        this.elementTreeBuilder = elementTreeBuilder;
    }

    private IAccessorProvider getAccessorProvider() {
        return this.accessorProvider;
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<IFrameworkTypeLocator> typeLocatorSupplier = Suppliers.memoize(() ->
            // TODO #37 cache these instances in the accesorProvider - do not create a new
            // instance every time
            this.getAccessorProvider().provideFrameworkTypeLocator());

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
                    if (extensionType == ExtensionType.COMPLEX) {
                        newType = buildTopLevelComplexExtension(classConfiguration.get(), resource, uri, accessor);
                    } else {
                        newType = buildTopLevelStructure(classConfiguration.get(), resource, uri, accessor);
                    }
                    // Add the nested types after the top-level type has been created.
                    for (final var nestedConfiguration :
                            classConfiguration.get().getNestedClasses()) {
                        newType.addNestedType(buildNestedType(
                                classConfiguration.get(), nestedConfiguration, resource, uri, accessor));
                    }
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
     * @return
     * @throws GeneratorException
     */
    private ITypeInformation buildNestedType(
            StructureDefinitionClassConfiguration topLevelConfiguration,
            NestedClassConfiguration nestedConfiguration,
            IBaseResource resource,
            URI uri,
            IStructureDefinitionAccessor topLevelAccessor)
            throws GeneratorException {
        final var elementId = nestedConfiguration.getElementId();
        logger.entry(uri, elementId);
        logger.info("Adding nested type information for element {} of StructureDefinition {}", elementId, uri);

        // The existence of a nested type configuration means that something has to be generated.
        // Therefore we can disregard framework types here.

        // Obtain the element tree node that the nested type configuration refers to.
        final var elementTree = createElementTree(topLevelAccessor);
        final var elementNode = elementTree
                .getNode(elementId)
                .orElseThrow(() -> new GeneratorException(String.format(
                        "Unable to locate element %s in element tree of StructureDefinition %s",
                        elementId, topLevelAccessor.getName().orElse("(none)"))));

        // Determine the type code of the element (for now we assume there's only one type code and ignore the profile).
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

        final var nestedTypeName = this.generatedTypeNameRegistry
                .getNestedClassName(uri, elementId)
                .orElseThrow();
        final var newType = TypeInformation.builder()
                .withResourceURI(uri)
                .withResource(resource)
                .withElementId(Optional.of(elementId))
                .withGenerated(true)
                .withDefinitionName(typeCode)
                .withTypeName(nestedTypeName)
                .withClassAnnotation(Optional.of(ClassAnnotation.BLOCK))
                .withTopLevelConfiguration(Optional.of(topLevelConfiguration))
                .withNestedConfiguration(Optional.of(nestedConfiguration))
                .withParentTypeName(Optional.of(ClassName.bestGuess(nestedConfiguration.getSuperClass())))
                .build();
        generateStructureAttributes(newType, elementNode);
        return logger.exit(newType);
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
                .withResource(resource)
                .withDefinitionName(accessor.getName().orElseThrow())
                .withDescription(accessor.getDescription())
                .withGenerated(false)
                .withTypeName(frameworkType)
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
                .withResource(resource)
                .withDefinitionName(accessor.getName().orElseThrow())
                .withDescription(accessor.getDescription())
                .withGenerated(false)
                .withTypeName(this.typeLocatorSupplier.get().getExtensionType())
                .build();
        return logger.exit(newType);
    }

    /**
     * Creates the {@link ITypeInformation} for a StructureDefinition that describes
     * a complex extension.
     *
     * @param classConfiguration
     * @throws GeneratorException
     */
    private TypeInformation buildTopLevelComplexExtension(
            StructureDefinitionClassConfiguration classConfiguration,
            IBaseResource resource,
            URI uri,
            IStructureDefinitionAccessor accessor)
            throws GeneratorException {
        logger.entry(uri);
        final var newType = prepareTopLevelClassInformation(
                classConfiguration,
                resource,
                uri,
                accessor,
                this.typeLocatorSupplier.get().getBackboneElementType());
        final var elementTree = createElementTree(accessor);
        generateExtensionAttributes(newType, elementTree.getRootNode());
        return logger.exit(newType);
    }

    /**
     * Creates the {@link ITypeInformation} for a StructureDefinition that describes
     * a non-extension structure
     *
     * @param classConfiguration
     * @throws GeneratorException
     */
    private TypeInformation buildTopLevelStructure(
            StructureDefinitionClassConfiguration classConfiguration,
            IBaseResource resource,
            URI uri,
            IStructureDefinitionAccessor accessor)
            throws GeneratorException {
        logger.entry(uri);
        final var newType = prepareTopLevelClassInformation(
                classConfiguration, resource, uri, accessor, determineParentTypeName(accessor));
        final var elementTree = createElementTree(accessor);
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
            final IStructureDefinitionAccessor accessor,
            TypeName parentTypeName)
            throws GeneratorException {
        logger.entry(uri);
        final var typeName = this.generatedTypeNameRegistry
                .getClassName(classConfiguration.getStructureDefinition())
                .orElseThrow();
        final var classAnnotation = this.structureDefinitionIntrospector.getClassAnnotation(accessor);
        ensureSnapshotExists(uri, accessor);
        logger.debug(
                "Building type information for class {} from StructureDefinition {}", typeName.canonicalName(), uri);
        final var newType = TypeInformation.builder()
                .withResourceURI(uri)
                .withResource(resource)
                .withDefinitionName(accessor.getName().orElseThrow())
                .withDescription(accessor.getDescription())
                .withGenerated(true)
                .withTypeName(typeName)
                .withTopLevelConfiguration(Optional.of(classConfiguration))
                .withParentTypeName(Optional.of(parentTypeName))
                .withClassAnnotation(classAnnotation)
                .build();
        return logger.exit(newType);
    }

    /**
     * Determines the parent type the generated class is derived from.
     */
    private TypeName determineParentTypeName(final IStructureDefinitionAccessor accessor) throws GeneratorException {
        logger.entry(accessor);
        final var baseDefinition = accessor.getBaseDefinition();
        if (baseDefinition.isPresent()) {
            URI baseDefinitionURI;
            try {
                baseDefinitionURI =
                        this.typeLocatorSupplier.get().makeAbsoluteStructureDefinitionReference(baseDefinition.get());
            } catch (final URISyntaxException e) {
                throw logger.throwing(new GeneratorException(
                        String.format(
                                "Unable to resolve BaseDefinition %s of StructureDefinition %s.",
                                baseDefinition.get(), accessor.getUrl().orElse("(unknown)")),
                        e));
            }
            final var generatedType = this.generatedTypeNameRegistry.getClassName(baseDefinitionURI);
            if (generatedType.isPresent()) {
                return logger.exit(generatedType.get());
            }
            final var frameworkType = this.typeLocatorSupplier.get().determineType(baseDefinitionURI);
            if (frameworkType.isPresent()) {
                return logger.exit(frameworkType.get());
            }

            throw logger.throwing(new GeneratorException(String.format(
                    "BaseDefinition %s of StructureDefinition %s is neither a framework type nor configured for class generation",
                    baseDefinitionURI, accessor.getUrl().orElse("(unknown)"))));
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
                final var modelTypes = getModelTypes(valueNode.getSnapshotElement());
                final var valueSet = getBindingValueSet(valueNode.getSnapshotElement());
                final var element = slice.getSnapshotElement();
                final var attributeType = getAttributeType(slice.getId(), modelTypes);
                logger.debug("Generating attribute for inline extension element {}", slice.getId());
                information.addAttribute(TypeAttribute.builder()
                        .withJavaName(mapFhirNameToAttributeName(fhirName))
                        .withFhirName(fhirName)
                        .withElementId(slice.getId())
                        .withElement(element)
                        .withMin(mapMinCardinality(element))
                        .withMax(mapMaxCardinality(element))
                        .withAttributeType(attributeType)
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
                final var modelTypes = getModelTypes(slice.getId(), profileStrings);
                final var element = slice.getSnapshotElement();
                final var attributeType = getAttributeType(slice.getId(), modelTypes);
                final var typeProfile = element.getType().stream()
                        .flatMap(t -> t.getProfile().stream())
                        .map(canonical -> canonical.getValue().orElse(""))
                        .filter(s -> !Strings.isNullOrEmpty(s))
                        .findFirst();
                logger.debug("Generating attribute for nested extension element {}", slice.getId());
                information.addAttribute(TypeAttribute.builder()
                        .withJavaName(mapFhirNameToAttributeName(fhirName))
                        .withFhirName(fhirName)
                        .withElementId(slice.getId())
                        .withElement(element)
                        .withMin(mapMinCardinality(element))
                        .withMax(mapMaxCardinality(element))
                        .withAttributeType(attributeType)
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
                final var modelTypes = getModelTypes(node.getSnapshotElement());
                final var valueSet = getBindingValueSet(node.getSnapshotElement());
                final var element = node.getSnapshotElement();
                final var attributeType = getAttributeType(node.getId(), modelTypes);
                logger.debug("Generating attribute for added element {}", node.getId());

                information.addAttribute(TypeAttribute.builder()
                        .withJavaName(mapFhirNameToAttributeName(fhirName))
                        .withFhirName(fhirName)
                        .withElementId(node.getId())
                        .withElement(element)
                        .withMin(mapMinCardinality(element))
                        .withMax(mapMaxCardinality(element))
                        .withAttributeType(attributeType)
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

        final var modelTypes = getModelTypes(extensionNode.getId(), extensionProfiles);
        final var attributeType = getAttributeType(extensionNode.getId(), modelTypes);
        final var valueSet = getBindingValueSet(element);
        information.addAttribute(TypeAttribute.builder()
                .withJavaName(mapFhirNameToAttributeName(fhirName))
                .withFhirName(fhirName)
                .withElement(element)
                .withElementId(extensionNode.getId())
                .withMin(mapMinCardinality(element))
                .withMax(mapMaxCardinality(element))
                .withAttributeType(attributeType)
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
     * Determines the attribute name from the FHIR element name.
     *
     * @throws GeneratorException
     */
    private String mapFhirNameToAttributeName(String localName) throws GeneratorException {
        logger.entry(localName);
        var newName = StringUtilities.toFirstLower(localName);
        // turn some-thing into someThing
        newName = StringUtilities.separatorToCamelCase(newName, "-");
        // deal with attribute names like "class"...
        if (SourceVersion.isKeyword(newName)) {
            newName = "_" + newName;
        }
        if (!SourceVersion.isIdentifier(newName)) {
            throw logger.throwing(new GeneratorException(
                    String.format("Unable to determine valid identifier for FHIR attribute %s", localName)));
        }
        return logger.exit(newName);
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
     * Determines the HAPI types that represent the FHIR types of an element for a
     * non-extension element.
     */
    private ImmutableCollection<IMappedType> getModelTypes(IElementDefinitionAccessor element)
            throws GeneratorException {
        logger.entry(element);
        try {
            return logger.exit(this.typeLocatorSupplier
                    .get()
                    .determineModelTypes(
                            element,
                            uri -> Optional.ofNullable((TypeName) this.generatedTypeNameRegistry
                                    .getClassName(uri)
                                    .orElse(null))));
        } catch (final TypeLocatorException e) {
            throw logger.throwing(new GeneratorException(e.getMessage(), e));
        }
    }

    /**
     * Determines the HAPI types that represent the FHIR types of an element for an
     * extension element.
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
                modelTypes = getModelTypes(valueNode.getSnapshotElement());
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
                                .withTypeCodeURI(Optional.of(this.typeLocatorSupplier
                                        .get()
                                        .makeAbsoluteStructureDefinitionReference("Extension")))
                                .withPreferredType(Optional.of(
                                        this.typeLocatorSupplier.get().getExtensionType()))
                                .build());
                    } catch (final URISyntaxException e) {
                        // URI should be fixed, so this is unlikely to occur
                        throw logger.throwing(new GeneratorException(e.getMessage(), e));
                    }
                }
            }
            default -> throw logger.throwing(
                    new IllegalStateException("Extension type must be SIMPLE or COMPLEX at this point"));
        }
        return logger.exit(modelTypes);
    }

    /**
     * Determines Java type used to generate the attribute.
     * @param id the element/extension ID (only used for logging purposes)
     */
    private TypeName getAttributeType(String id, ImmutableCollection<IMappedType> modelTypes)
            throws GeneratorException {
        logger.entry(id);
        if (modelTypes.isEmpty()) {
            throw logger.throwing(new GeneratorException(String.format("No type for element %s found", id)));
        } else if (modelTypes.size() > 1) {
            return this.typeLocatorSupplier.get().getGenericType();
        }
        return modelTypes.stream().findFirst().orElseThrow().getType().orElseThrow();
    }
}
