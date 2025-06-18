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

import com.google.common.collect.ImmutableCollection;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import java.util.function.Function;

/**
 * Utility to determine the HAPI framework class that represents a resource.
 */
public interface IFrameworkTypeLocator {

    /**
     * Determines the framework type (if any) to represent the resource
     *
     * @param resourceURI the URI (including the http prefix!)
     * @return the framework type
     */
    Optional<TypeName> determineType(URI resourceURI);

    /**
     * Determines the HAPI types that represent the FHIR types of an element for a
     * non-extension element.
     * @param element the ElementDefinition accessor to examine
     * @return a collection of the HAPI types that can be used to represent the element
     * @throws TypeLocatorException if the element is an extension or has invalid type information.
     */
    ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element)
            throws TypeLocatorException;

    /**
     * Determines the HAPI types that represent the FHIR types of an element for a
     * non-extension element. This variant first tries to resolve the type name using a function
     * provided by the caller and only resorts to HAPI types if that function does not yield any results.
     * @param element the ElementDefinition accessor to examine
     * @param preferredTypeMapper the function to map a StructureDefinition URI to a TypeName
     * @return a collection of the HAPI types that can be used to represent the element
     * @throws TypeLocatorException if the element is an extension or has invalid type information.
     */
    ImmutableCollection<IMappedType> determineModelTypes(
            IElementDefinitionAccessor element, Function<URI, Optional<TypeName>> preferredTypeMapper)
            throws TypeLocatorException;

    /**
     * Determines the framework implementation of a {@link PrimitiveDatatype}.
     *
     * @param type the {@link PrimitiveDatatype}
     * @return the framework implementation of the type
     */
    TypeName getPrimitiveType(PrimitiveDatatype type);

    /**
     * Determines the framework configuration class.
     *
     * @return the framework configuration class
     */
    TypeName getConfigurationType();

    /**
     * Determines the framework type to be used as a backbone element.
     *
     * @return the framework type to be used as a backbone element
     */
    TypeName getBackboneElementType();

    /**
     * Determines the framework type to be used for a simple extension.
     *
     * @return the framework type to be used for a simple extension
     */
    TypeName getExtensionType();

    /**
     * Determines the framework type used as a base object type
     *
     * @return the framework type used as a base object type
     */
    TypeName getBaseType();

    /**
     * Determines the framework type to be used as a generic type (e.g. for multi-typed attributes).
     *
     * @return the framework type to be used as a generic type
     */
    TypeName getGenericType();

    /**
     * Determines the class name used to represent a FHIR Coding.
     *
     * @return the class name used to represent a FHIR Coding
     */
    TypeName getCodingType();

    /**
     * Determines the framework type to be used as a property type.
     *
     * @return the framework type to be used as a property type
     */
    TypeName getPropertyType();

    /**
     * Determines whether the type name provided is derived from the HAPI PrimititveType.
     * @param type the type name to check
     * @return <code>true</code> if the type name provided is derived from the HAPI PrimititveType
     */
    boolean isDerivedFromPrimitiveType(TypeName type);

    /**
     * Determines the name of the method in the Base implementation that takes a Base reference,
     * performs a type check and cast and returns the value of that type
     * @param targetType the target type to cast to
     * @return the name of the casting method, or an empty value if no method exists
     */
    Optional<String> getBaseCastingMethod(TypeName targetType);

    /**
     * Creates a URI for the StructureDefinition reference, adding the prefix for
     * FHIR default types if necessary.
     *
     * @param reference
     * @return a URI for the StructureDefinition reference
     * @throws URISyntaxException
     */
    URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException;

    /**
     * Creates a URI for the ValueSet reference, adding the prefix for FHIR default
     * ValueSets if necessary.
     *
     * @param reference
     * @return a URI for the ValueSet reference
     * @throws URISyntaxException
     */
    URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException;

    /**
     * Determines the basic Java type (e.g. Integer, String) for a framework element type (e.g. IntegerType, StringType).
     * @param frameworkType the framework element type to check
     * @return the matching basic Java type, if any
     */
    Optional<TypeName> determinePrimitiveType(TypeName frameworkType);
}
