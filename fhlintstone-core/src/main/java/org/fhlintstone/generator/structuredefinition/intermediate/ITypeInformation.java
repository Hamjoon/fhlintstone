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
package org.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import java.net.URI;
import java.util.Optional;
import org.fhlintstone.fhir.ClassAnnotation;
import org.fhlintstone.fhir.dependencies.IDependencyGraph;
import org.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.hl7.fhir.instance.model.api.IBaseResource;

/**
 * A representation of a FHIR type that is used to generated Java code. This is
 * generated from the {@link IDependencyGraph} and incorporates information
 * about the generated object that is required to refer to the type in other
 * dependent types.
 */
public interface ITypeInformation {

    /**
     * Returns the URI identifying the resource that contains the type.
     *
     * @return the URI identifying the resource
     */
    URI getResourceURI();

    /**
     * Returns the FHIR resource containing the type
     *
     * @return the FHIR resource containing the type
     */
    IBaseResource getResource();

    /**
     * Returns <code>true</code> if the generator is supposed to produce code for
     * this type, <code>false</code> for an existing framework type.
     *
     * @return <code>true</code> if the generator is supposed to produce code for
     *         this type, <code>false</code> for an existing framework type
     */
    boolean isGenerated();

    /**
     * Returns the name of the underlying FHIR definition, e.g. Patient.
     *
     * @return the name of the underlying FHIR definition
     */
    String getDefinitionName();

    /**
     * Returns the description of the underlying FHIR definition.
     *
     * @return the description of the underlying FHIR definition
     */
    Optional<String> getDescription();

    /**
     * Determines the type name (either generated or provided by the HAPI framework)
     * that represents the type.
     *
     * @return the type name
     */
    TypeName getTypeName();

    /**
     * Determines the {@link ClassAnnotation} which either has been applied to the
     * framework type or is to be added to the generated type.
     *
     * @return the {@link ClassAnnotation}
     */
    Optional<ClassAnnotation> getClassAnnotation();

    /**
     * Returns the configuration entry for the type, if present.
     *
     * @return the configuration entry for the type, if present
     */
    Optional<StructureDefinitionClassConfiguration> getConfiguration();

    /**
     * Returns the name of the parent type this type is derived from.
     *
     * @return the name of the parent type this type is derived from
     */
    Optional<TypeName> getParentTypeName();

    /**
     * Returns the list of attributes that have to be generated for this type. Note
     * that this list does <b>not</b> include the inherited fields!
     *
     * @return the list of attributes that have to be generated for this type
     */
    ImmutableList<ITypeAttribute> getAttributes();
}
