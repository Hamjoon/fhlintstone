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
package de.fhlintstone.accessors.implementations;

import ca.uhn.fhir.context.FhirContext;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashSet;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;
import lombok.extern.slf4j.XSlf4j;

/**
 * Base class for all {@link IFrameworkTypeLocator} implementations.
 */
@XSlf4j
abstract class FrameworkTypeLocatorBase implements IFrameworkTypeLocator {

    /**
     * The common prefix for HL7 StructureDefinition URLs
     */
    public static final String HL7_STRUCTURE_DEFINITION_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

    /**
     * The common prefix for HL7 ValueSet URLs
     */
    public static final String HL7_VALUE_SET_PREFIX = "http://hl7.org/fhir/ValueSet/";

    private final IContextProvider contextProvider;

    /**
     * Default constructor
     *
     * @param contextProvider the {@link IContextProvider} to use
     */
    FrameworkTypeLocatorBase(IContextProvider contextProvider) {
        super();
        this.contextProvider = contextProvider;
    }

    @Override
    public Optional<TypeName> determineType(URI resourceURI) {
        logger.entry(resourceURI);
        final var uriString = resourceURI.toString();
        Optional<TypeName> result = getWiredImplementation(uriString);
        if (result.isEmpty() && uriString.startsWith(HL7_STRUCTURE_DEFINITION_PREFIX)) {
            final var name = uriString.substring(HL7_STRUCTURE_DEFINITION_PREFIX.length());

            final var elementDefinition = this.contextProvider.getElementDefinition(name);
            if (elementDefinition.isPresent()) {
                result = Optional.of(ClassName.get(elementDefinition.get().getImplementingClass()));
            }

            if (result.isEmpty()) {
                final var resourceDefinition = this.contextProvider.getResourceDefinition(name);
                if (resourceDefinition.isPresent()) {
                    result = Optional.of(ClassName.get(resourceDefinition.get().getImplementingClass()));
                }
            }
        }

        return logger.exit(result);
    }

    /**
     * Attempts to determine the class using a manual wiring. This is necessary
     * because the HAPI {@link FhirContext} will not return abstract or base types
     * like BackbonElement, Element or Resource.
     *
     * @param resourceURI the URI of the resource to lookup
     * @return the framework type, if mapped
     */
    protected abstract Optional<TypeName> getWiredImplementation(String resourceURI);

    @Override
    public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
        logger.entry(reference);
        final var canonicalWithoutVersion = removeVersion(reference);
        var typeCodeURI = new URI(canonicalWithoutVersion);
        if (!typeCodeURI.isAbsolute()) {
            typeCodeURI = new URI(HL7_STRUCTURE_DEFINITION_PREFIX + canonicalWithoutVersion);
        }
        return logger.exit(typeCodeURI);
    }

    @Override
    public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException {
        logger.entry(reference);
        final var canonicalWithoutVersion = removeVersion(reference);
        var typeCodeURI = new URI(canonicalWithoutVersion);
        if (!typeCodeURI.isAbsolute()) {
            typeCodeURI = new URI(HL7_VALUE_SET_PREFIX + canonicalWithoutVersion);
        }
        return logger.exit(typeCodeURI);
    }

    private String removeVersion(String reference) {
        logger.entry(reference);
        // TODO #192 process thg version information instead of dropping it
        final var pattern = Pattern.compile("^(.*)\\|[0-9\\.]+$");
        final var matcher = pattern.matcher(reference);
        if (matcher.find()) {
            logger.warn("Dropping version specifier from canonical URL {}", reference);
            return logger.exit(matcher.group(1));
        }
        return logger.exit(reference);
    }

    @Override
    public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element)
            throws TypeLocatorException {
        logger.entry(element);
        return logger.exit(determineModelTypes(element, uri -> Optional.empty()));
    }

    @Override
    public ImmutableCollection<IMappedType> determineModelTypes(
            IElementDefinitionAccessor element, Function<URI, Optional<TypeName>> preferredTypeMapper)
            throws TypeLocatorException {
        logger.entry(element);
        final String elementId = element.getId().orElse("(no ID)");
        final var types = element.getType();
        if (types.isEmpty()) {
            // Quoting https://hl7.org/fhir/R4/elementdefinition-definitions.html#ElementDefinition.type:
            // "The Type of the element can be left blank in a differential constraint,
            // in which case the type is inherited from the resource."
            // Not sure about the first part of that statement - we're seeing blank types in snapshots as
            // well - but what's important that we have to fall back to the type of the resource.
            // Or rather, the caller will have to do so because we don't have access to the
            // parent resource within the accessor layer.
            logger.debug("Element {} does not have any type information", elementId);
            return logger.exit(ImmutableSet.of());
        }
        final var result = new HashSet<IMappedType>();
        for (final var type : types) {
            // try to get the type from the (more specific) profile first; if that
            // fails, revert to the type code
            if (!getModelTypesFromProfile(elementId, type, preferredTypeMapper, result)) {
                getModelTypesFromCode(elementId, type, preferredTypeMapper, result);
            }
        }
        return logger.exit(ImmutableSet.copyOf(result));
    }

    /**
     * Attempts to determine the HAPI types that represent the FHIR types of an
     * element for a non-extension element from the profiles defined in the FHIR
     * ElementDefinition.
     * @return <code>true</code> if a type was identified
     * @throws URISyntaxException
     */
    private boolean getModelTypesFromProfile(
            final String elementId,
            final IElementTypeRefComponentAccessor type,
            Function<URI, Optional<TypeName>> preferredTypeMapper,
            final HashSet<IMappedType> result)
            throws TypeLocatorException {
        logger.entry(elementId);
        final var typeCode = type.getCode().orElseThrow(); // will be refactored in the next step
        URI typeCodeURI;
        try {
            typeCodeURI = makeAbsoluteStructureDefinitionReference(typeCode);
        } catch (final URISyntaxException e) {
            throw logger.throwing(new TypeLocatorException(e.getMessage(), e));
        }

        var typeFound = false;
        // determine if there is a generated type for the profile
        for (final var profile : type.getProfile()) {
            try {
                final URI profileURI = makeAbsoluteStructureDefinitionReference(
                        profile.getValue().orElseThrow());
                final var preferredType = preferredTypeMapper.apply(profileURI);
                if (preferredType.isPresent()) {
                    result.add(MappedType.builder()
                            .withProfile(profile.getValue())
                            .withProfileURI(Optional.of(profileURI))
                            .withTypeCode(typeCode)
                            .withTypeCodeURI(typeCodeURI)
                            .withType(preferredType.get())
                            .build());
                    typeFound = true;
                } else {
                    final var frameworkType = determineType(profileURI);
                    if (frameworkType.isPresent()) {
                        result.add(MappedType.builder()
                                .withProfile(profile.getValue())
                                .withProfileURI(Optional.of(profileURI))
                                .withTypeCode(typeCode)
                                .withTypeCodeURI(typeCodeURI)
                                .withType(frameworkType.get())
                                .build());
                        typeFound = true;
                    } else {
                        logger.debug(
                                "Type profile {} of element {} is neither a generated type nor a framework type",
                                profile,
                                elementId);
                    }
                }
            } catch (final URISyntaxException e) {
                throw logger.throwing(new TypeLocatorException(
                        String.format("Element %s has an invalid type profile URI", elementId), e));
            }
        }
        return logger.exit(typeFound);
    }

    /**
     * Attempts to determine the HAPI types that represent the FHIR types of an
     * element for a non-extension element from the type code defined in the FHIR
     * ElementDefinition.
     * @param preferredTypeMapper
     */
    private void getModelTypesFromCode(
            final String elementId,
            final IElementTypeRefComponentAccessor type,
            Function<URI, Optional<TypeName>> preferredTypeMapper,
            final HashSet<IMappedType> result)
            throws TypeLocatorException {
        logger.entry(elementId);
        // no type for the profile, can we find a type for the type code?
        final var typeCode = type.getCode().orElseThrow(); // will be refactored in the next step
        try {
            final URI typeCodeURI = makeAbsoluteStructureDefinitionReference(typeCode);
            final var preferredType = preferredTypeMapper.apply(typeCodeURI);
            if (preferredType.isPresent()) {
                // Currently, there is no known use case for this branch: We have yet to find a standard
                // type (that can be referenced by the type code alone without specifying a
                // profile) that is not mapped to a HAPI type and for which we have to generate
                // our own implementation.
                result.add(MappedType.builder()
                        .withTypeCode(typeCode)
                        .withTypeCodeURI(typeCodeURI)
                        .withType(preferredType.get())
                        .build());
            } else {
                final var frameworkType = determineType(typeCodeURI);
                if (frameworkType.isPresent()) {
                    result.add(MappedType.builder()
                            .withTypeCode(typeCode)
                            .withTypeCodeURI(typeCodeURI)
                            .withType(frameworkType.get())
                            .build());
                } else {
                    logger.warn("Type code of element {} is neither a generated type nor a framework type", elementId);
                }
            }
        } catch (final URISyntaxException e) {
            throw logger.throwing(
                    new TypeLocatorException(String.format("Element %s has an invalid type code URI", elementId), e));
        }
        logger.exit();
    }
}
