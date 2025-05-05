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
package org.fhlintstone.accessors;

import java.net.URI;
import org.fhlintstone.accessors.codesystem.ICodeSystemAccessor;
import org.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import org.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import org.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import org.fhlintstone.accessors.valueset.IValueSetAccessor;
import org.hl7.fhir.instance.model.api.IBaseResource;

/**
 * Factory to provide accessor implementations.
 */
public interface IAccessorProvider {

    /**
     * Provides an {@link IStructureDefinitionAccessor} for a StructureDefinition
     * resource.
     *
     * @param resource the {@link IBaseResource} that contains the
     *                 StructureDefinition
     * @return the {@link IStructureDefinitionAccessor} wrapping the
     *         StructureDefinition
     */
    IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource);

    /**
     * Provides an {@link IStructureDefinitionAccessor} for a StructureDefinition
     * resource, identified by its URI.
     *
     * @param uri  the URI identifying the StructureDefinition
     * @return the {@link IStructureDefinitionAccessor} wrapping the
     *         StructureDefinition
     * @throws UnresolvableURIException
     */
    IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException;

    /**
     * Provides an {@link IValueSetAccessor} for a ValueSet resource.
     *
     * @param resource the {@link IBaseResource} that contains the ValueSet
     * @return the {@link IValueSetAccessor} wrapping the ValueSet
     */
    IValueSetAccessor provideValueSetAccessor(IBaseResource resource);

    /**
     * Provides an {@link IValueSetAccessor} for a ValueSet resource, identified by its URI.
     *
     * @param uri  the URI identifying the ValueSet
     * @return the {@link IValueSetAccessor} wrapping the ValueSet
     * @throws UnresolvableURIException
     */
    IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException;

    /**
     * Provides an {@link ICodeSystemAccessor} for a CodeSystem resource.
     *
     * @param resource the {@link IBaseResource} that contains the CodeSystem
     * @return the {@link ICodeSystemAccessor} wrapping the CodeSystem
     */
    ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource);

    /**
     * Provides an {@link ICodeSystemAccessor} for a CodeSystem resource, identified by its URI.
     *
     * @param uri  the URI identifying the CodeSystem
     * @return the {@link ICodeSystemAccessor} wrapping the CodeSystem
     * @throws UnresolvableURIException
     */
    ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException;

    /**
     * Provides an {@link IDependencyResourceVisitor} to determine the dependencies
     * of a number of resources.
     *
     * @return the {@link IDependencyResourceVisitor} for the current FHIR version
     */
    IDependencyResourceVisitor provideDependencyResourceVisitor();

    /**
     * Provides an {@link IFrameworkTypeLocator} to determine HAPI framework
     * implementations of FHIR resources.
     *
     * @return the {@link IFrameworkTypeLocator} for the current FHIR version
     */
    IFrameworkTypeLocator provideFrameworkTypeLocator();
}
