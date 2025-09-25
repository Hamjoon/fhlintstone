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
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.ITypeSpecification;
import de.fhlintstone.accessors.implementations.ITypeSpecification.TypeReference;
import de.fhlintstone.accessors.implementations.MappedType;
import de.fhlintstone.accessors.implementations.TypeSpecification;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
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

    private final IFrameworkTypeLocator frameworkTypeLocator;
    private final IGeneratedTypeNameRegistry generatedTypeNameRegistry;

    /**
     * Constructor for dependency injection.
     *
     * @param frameworkTypeLocator      the {@link IFrameworkTypeLocator} to use
     * @param generatedTypeNameRegistry the {@link IGeneratedTypeNameRegistry} to use
     */
    @Inject
    public TypeMapper(
            IFrameworkTypeLocator frameworkTypeLocator, IGeneratedTypeNameRegistry generatedTypeNameRegistry) {
        super();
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
                final var typeSpecification = createBaseTypeSpecification(typeInformation);
                final var frameworkTypes = this.frameworkTypeLocator.determineFrameworkTypes(typeSpecification);
                switch (frameworkTypes.size()) {
                    case 0:
                        throw logger.throwing(new GeneratorException(String.format(
                                "BaseDefinition %s of StructureDefinition %s is neither a framework type nor configured for class generation",
                                typeInformation.getBaseDefinition(), typeInformation.getResourceURI())));
                    case 1:
                        result = frameworkTypes.iterator().next();
                        break;
                    default:
                        throw logger.throwing(new GeneratorException(String.format(
                                "BaseDefinition %s of StructureDefinition %s cannot be resolved to a type name unambiguously",
                                typeInformation.getBaseDefinition(), typeInformation.getResourceURI())));
                }
            }
        }
        return logger.exit(result);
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
                this.generatedTypeNameRegistry.getNestedClassName(typeInformation.getResourceURI(), elementID);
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

    private ITypeSpecification createBaseTypeSpecification(ITypeInformation typeInformation) {
        logger.entry(typeInformation);
        final var baseDefinition = typeInformation.getBaseDefinition();
        final var result = TypeSpecification.builder()
                .withType(baseDefinition.toString(), baseDefinition)
                .build();
        return logger.exit(result);
    }
}
