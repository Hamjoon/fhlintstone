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

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.ITypeSpecification;
import de.fhlintstone.accessors.implementations.ITypeSpecification.TypeReference;
import de.fhlintstone.accessors.implementations.MappedType;
import de.fhlintstone.accessors.implementations.TypeSpecification;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Optional;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.extern.slf4j.XSlf4j;

/**
 * Default implementation of {@link ITypeMapper}.
 */
@Named
@XSlf4j
public class TypeMapper implements ITypeMapper {

    private final IAccessorProvider accessorProvider;
    private final IFrameworkTypeLocator frameworkTypeLocator;
    private final IGeneratedTypeNameRegistry generatedTypeNameRegistry;

    /**
     * Constructor for dependency injection.
     *
     * @param accessorProvider the {@link IAccessorProvider} to use
     * @param frameworkTypeLocator      the {@link IFrameworkTypeLocator} to use
     * @param generatedTypeNameRegistry the {@link IGeneratedTypeNameRegistry} to use
     */
    @Inject
    public TypeMapper(
            IAccessorProvider accessorProvider,
            IFrameworkTypeLocator frameworkTypeLocator,
            IGeneratedTypeNameRegistry generatedTypeNameRegistry) {
        super();
        this.accessorProvider = accessorProvider;
        this.frameworkTypeLocator = frameworkTypeLocator;
        this.generatedTypeNameRegistry = generatedTypeNameRegistry;
    }

    @Override
    public IMappedType determineSuperclass(ITypeInformation typeInformation) throws GeneratorException {
        logger.entry(typeInformation);
        IMappedType result = null;

        // check whether a top-level type is configured for the type
        final var baseDefinition = typeInformation.getBaseDefinition();
        final var generatedType = this.generatedTypeNameRegistry.getClassName(baseDefinition);
        if (generatedType.isPresent()) {
            result = MappedType.builder()
                    .withTypeCode(baseDefinition.toString())
                    .withTypeCodeURI(baseDefinition)
                    .withType(generatedType.get())
                    .build();
        } else {

            // no configured type preset - check for framework types
            final var classAnnotation = typeInformation.getClassAnnotation();
            if (classAnnotation.isPresent() && classAnnotation.get() == ClassAnnotation.BLOCK) {
                // for @Block classes, we always have to use BackboneElement
                result = MappedType.builder()
                        .withTypeCode(baseDefinition.toString())
                        .withTypeCodeURI(baseDefinition)
                        .withType(this.frameworkTypeLocator.getBackboneElementType())
                        .build();
            } else {
                result = mapFrameworkType(baseDefinition);
            }
        }
        return logger.exit(result);
    }

    @Override
    public IMappedType determineFrameworkSuperclass(ITypeInformation typeInformation) throws GeneratorException {
        logger.entry(typeInformation);
        final var result = determineFrameworkSuperclass(typeInformation, typeInformation.getCanonicalURI());
        logger.debug("Framework superclass of type {} is {}", typeInformation, result);
        return logger.exit(result);
    }

    private IMappedType determineFrameworkSuperclass(ITypeInformation typeInformation, URI canonicalURI)
            throws GeneratorException {
        logger.entry(canonicalURI);
        IMappedType result = null;

        // check whether a top-level type is configured for the type
        final var generatedType = this.generatedTypeNameRegistry.getClassName(canonicalURI);
        if (generatedType.isPresent()) {
            // yes - we have to follow the generated type to its supertype
            try {
                final var structureDefinition = this.accessorProvider.provideStructureDefinitionAccessor(canonicalURI);
                final var baseURI = this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(
                        structureDefinition.getBaseDefinition().orElseThrow());
                result = determineFrameworkSuperclass(typeInformation, baseURI);
            } catch (final URISyntaxException e) {
                throw logger.throwing(
                        new GeneratorException(String.format("The canonical URI %s is invalid", canonicalURI), e));
            }
        } else {
            // no - we should be able to determine a framework type directly
            final var classAnnotation = typeInformation.getClassAnnotation();
            if (classAnnotation.isPresent() && classAnnotation.get() == ClassAnnotation.BLOCK) {
                // for @Block classes, we always have to use BackboneElement
                result = MappedType.builder()
                        .withTypeCode(canonicalURI.toString())
                        .withTypeCodeURI(canonicalURI)
                        .withType(this.frameworkTypeLocator.getBackboneElementType())
                        .build();
            } else {
                result = mapFrameworkType(canonicalURI);
            }
        }
        return logger.exit(result);
    }

    @Override
    public ImmutableCollection<IMappedType> determineFrameworkSuperclass(
            ITypeInformation typeInformation, ITypeAttribute sourceAttribute) throws GeneratorException {
        logger.entry(sourceAttribute);
        final var result = determineFrameworkSuperclass(
                typeInformation, sourceAttribute.getElementId(), sourceAttribute.getTypes());
        logger.debug("Framework superclass of attribute {} of type {} is {}", sourceAttribute, typeInformation, result);
        return logger.exit(ImmutableList.copyOf(result));
    }

    @Override
    public ImmutableCollection<IMappedType> determineFrameworkSuperclass(
            ITypeInformation typeInformation,
            String elementID,
            ImmutableCollection<ITypeSpecification> typeSpecifications)
            throws GeneratorException {
        logger.entry(elementID);
        logger.debug("Searching for framework superclass of element {} of type {}", elementID, typeInformation);
        final var result = new ArrayList<IMappedType>();
        var superclassesFound = false;

        // check for a nested type for this specific attribute first
        final Optional<TypeName> nestedType =
                this.generatedTypeNameRegistry.getNestedSuperclassName(typeInformation.getCanonicalURI(), elementID);
        if (nestedType.isPresent()) {
            // a (configured) nested type can never be a framework type itself, but has to have a configured supertype
            // that may either be a framework type or a generated type itself
            logger.debug(
                    "Superclass of nested type configured for element {} of type {} is {}",
                    elementID,
                    typeInformation.getCanonicalURI(),
                    nestedType.get());


            for (final var sourceType : typeSpecifications) {
                if (sourceType.hasProfiles()) {
                    for (final var profile : sourceType.getProfiles()) {
                        result.add(MappedType.builder()
                                .withTypeCode(sourceType.getTypeCode().code())
                                .withTypeCodeURI(sourceType.getTypeCode().canonical())
                                .withProfile(Optional.of(profile.code()))
                                .withProfileURI(Optional.of(profile.canonical()))
                                .withType(nestedType.get())
                                .build());
                    }
                } else {
                    result.add(MappedType.builder()
                            .withTypeCode(sourceType.getTypeCode().code())
                            .withTypeCodeURI(sourceType.getTypeCode().canonical())
                            .withType(nestedType.get())
                            .build());
                }
            }
            superclassesFound = true;
        } else {
            logger.debug(
                    "No nested type found for element {} of StructureDefinition {}",
                    elementID,
                    typeInformation.getCanonicalURI());
        }

        if (!superclassesFound) {
            // no configured nested types found - use the type codes to search for framework classes
            determineFrameworkSuperclass(typeSpecifications, result);
        }

        logger.debug("Framework superclass of attribute {} of type {} is {}", elementID, typeInformation, result);
        return logger.exit(ImmutableList.copyOf(result));
    }

    private void determineFrameworkSuperclass(
            ImmutableCollection<ITypeSpecification> typeSpecifications, ArrayList<IMappedType> result)
            throws GeneratorException {
        logger.entry(typeSpecifications);
        // can we determine framework types from the current set of type specifications?
        final var frameworkTypes = this.frameworkTypeLocator.determineFrameworkTypes(typeSpecifications);
        if (!frameworkTypes.isEmpty()) {
            logger.debug("Framework types {} found for type specifications {}", frameworkTypes, typeSpecifications);
            result.addAll(frameworkTypes);
        } else {
            // no - determine the base type specifications and recurse
            logger.debug("No framework types found for type specifications {}", typeSpecifications);
            final var baseTypes = new ArrayList<ITypeSpecification>();
            for (final var typeSpecification : typeSpecifications) {
                var baseFound = false;
                for (final var profile : typeSpecification.getProfiles()) {
                    try {
                        final var profileAccessor =
                                this.accessorProvider.provideStructureDefinitionAccessor(profile.canonical());
                        final var profileBaseURI = this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(
                                profileAccessor.getBaseDefinition().orElseThrow());
                        baseTypes.add(TypeSpecification.builder()
                                .withType(profileBaseURI.toString(), profileBaseURI)
                                .build());
                        baseFound = true;
                    } catch (final URISyntaxException e) {
                        throw logger.throwing(new GeneratorException(
                                String.format("The canonical URI %s is invalid", profile.canonical()), e));
                    }
                }
                if (!baseFound) {
                    try {
                        final var typeAccessor = this.accessorProvider.provideStructureDefinitionAccessor(
                                typeSpecification.getTypeCode().canonical());
                        final var typeBaseURI = this.frameworkTypeLocator.makeAbsoluteStructureDefinitionReference(
                                typeAccessor.getBaseDefinition().orElseThrow());
                        baseTypes.add(TypeSpecification.builder()
                                .withType(typeBaseURI.toString(), typeBaseURI)
                                .build());
                    } catch (final URISyntaxException e) {
                        throw logger.throwing(new GeneratorException(
                                String.format(
                                        "The canonical URI %s is invalid",
                                        typeSpecification.getTypeCode().canonical()),
                                e));
                    }
                }
            }
            logger.debug("Recursive check for framework types of base types {}", baseTypes);
            determineFrameworkSuperclass(ImmutableList.copyOf(baseTypes), result);
        }
        logger.exit();
    }

    @Override
    public ImmutableCollection<IMappedType> determineAttributeTypes(
            ITypeInformation typeInformation, ITypeAttribute sourceAttribute) {
        logger.entry(sourceAttribute);
        final var result = new ArrayList<IMappedType>();

        // first check whether a nested type is available to represent the attribute
        mapNestedClassName(typeInformation, sourceAttribute, result);

        if (result.isEmpty()) {
            // no nested type - check whether a top-level type is configured for the type
            mapTopLevelClassName(sourceAttribute.getTypes(), result);
        }

        if (result.isEmpty()) {
            // no configured type at all - check for framework types
            result.addAll(this.frameworkTypeLocator.determineFrameworkTypes(sourceAttribute.getTypes()));
        }

        return logger.exit(ImmutableList.copyOf(result));
    }

    /**
     * Tries to determine a configured nested class name for the attribute. The nested classes are configured for an
     * element of the surrounding StructureDefinition.
     *
     * @param result
     */
    private void mapNestedClassName(
            ITypeInformation typeInformation, ITypeAttribute sourceAttribute, ArrayList<IMappedType> result) {
        logger.entry(sourceAttribute);
        final String elementID = sourceAttribute.getElementId();
        final var nestedType =
                this.generatedTypeNameRegistry.getNestedClassName(typeInformation.getCanonicalURI(), elementID);
        if (nestedType.isPresent()) {
            logger.debug(
                    "Using nested type {} to represent element {} as configured",
                    nestedType.get().canonicalName(),
                    elementID);
            for (final var typeSpecification : sourceAttribute.getTypes()) {
                final TypeReference typeCode = typeSpecification.getTypeCode();

                var typeMapped = false;
                // determine if there are profiles to be considered
                for (final var profile : typeSpecification.getProfiles()) {
                    result.add(MappedType.builder()
                            .withTypeCode(typeCode.code())
                            .withTypeCodeURI(typeCode.canonical())
                            .withProfile(Optional.of(profile.code()))
                            .withProfileURI(Optional.of(profile.canonical()))
                            .withType(nestedType.get())
                            .build());
                    typeMapped = true;
                }
                if (!typeMapped) {
                    // no profiles were specified --> map to the type code
                    result.add(MappedType.builder()
                            .withTypeCode(typeCode.code())
                            .withTypeCodeURI(typeCode.canonical())
                            .withType(nestedType.get())
                            .build());
                }
            }
        }
        logger.exit();
    }

    /**
     * Tries to determine a configured top-level class for set of type specifications.
     * @param typeSpecifications
     * @param result
     */
    private void mapTopLevelClassName(
            ImmutableCollection<ITypeSpecification> typeSpecifications, ArrayList<IMappedType> result) {
        logger.entry(typeSpecifications);
        for (final var typeSpecification : typeSpecifications) {
            final TypeReference typeCode = typeSpecification.getTypeCode();

            var typeMapped = false;
            // determine if there are profiles to be considered
            for (final var profile : typeSpecification.getProfiles()) {
                final var profileType = this.generatedTypeNameRegistry.getClassName(profile.canonical());
                if (profileType.isPresent()) {
                    result.add(MappedType.builder()
                            .withTypeCode(typeCode.code())
                            .withTypeCodeURI(typeCode.canonical())
                            .withProfile(Optional.of(profile.code()))
                            .withProfileURI(Optional.of(profile.canonical()))
                            .withType(profileType.get())
                            .build());
                    typeMapped = true;
                }
            }
            if (!typeMapped) {
                // no types were mapped using the profiles (or no profiles were specified) --> try the type code
                final var typeCodeType = this.generatedTypeNameRegistry.getClassName(typeCode.canonical());
                if (typeCodeType.isPresent()) {
                    result.add(MappedType.builder()
                            .withTypeCode(typeCode.code())
                            .withTypeCodeURI(typeCode.canonical())
                            .withType(typeCodeType.get())
                            .build());
                }
            }
        }

        logger.exit();
    }

    /**
     * Tries to determine a framework type for a canonical URI
     * @param canonicalURI
     * @return
     * @throws GeneratorException
     */
    private IMappedType mapFrameworkType(final URI canonicalURI) throws GeneratorException {
        final var typeSpecification = TypeSpecification.builder()
                .withType(canonicalURI.toString(), canonicalURI)
                .build();
        final var frameworkTypes = this.frameworkTypeLocator.determineFrameworkTypes(typeSpecification);
        switch (frameworkTypes.size()) {
            case 0:
                throw logger.throwing(new GeneratorException(String.format(
                        "The canonical URI %s is neither a framework type nor configured for class generation",
                        canonicalURI)));
            case 1:
                return logger.exit(frameworkTypes.iterator().next());
            default:
                throw logger.throwing(new GeneratorException(String.format(
                        "The canonical URI %s cannot be resolved to a type name unambiguously", canonicalURI)));
        }
    }

    @Override
    public boolean isDerivedFromPrimitiveType(ITypeInformation typeInformation) throws GeneratorException {
        logger.entry(typeInformation);
        final var frameworkSupertype = determineFrameworkSuperclass(typeInformation);
        final var result = this.frameworkTypeLocator.isDerivedFromPrimitiveType(frameworkSupertype.getType());
        return logger.exit(result);
    }

    @Override
    public boolean isDerivedFromPrimitiveType(ITypeInformation typeInformation, ITypeAttribute attributeInformation)
            throws GeneratorException {
        logger.entry(attributeInformation);
        final var frameworkSupertypes = determineFrameworkSuperclass(typeInformation, attributeInformation);
        switch (frameworkSupertypes.size()) {
            case 0:
                // no supertypes should never happen, but we treat it like a non-primitive descendant
                return logger.exit(false);
            case 1:
                final var frameworkSupertype = frameworkSupertypes.iterator().next();
                final var result = this.frameworkTypeLocator.isDerivedFromPrimitiveType(frameworkSupertype.getType());
                return logger.exit(result);
            default:
                // multiple supertypes will be handled using a generic Type, so not a descendant of PrimitiveType
                return logger.exit(false);
        }
    }
}
