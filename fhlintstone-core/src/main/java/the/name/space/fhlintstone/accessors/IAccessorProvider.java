package the.name.space.fhlintstone.accessors;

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

import org.hl7.fhir.instance.model.api.IBaseResource;

import the.name.space.fhlintstone.accessors.codesystem.ICodeSystemAccessor;
import the.name.space.fhlintstone.accessors.dependencies.IDependencyResourceVisitor;
import the.name.space.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.accessors.valueset.IValueSetAccessor;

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
	 * Provides an {@link IValueSetAccessor} for a ValueSet resource.
	 *
	 * @param resource the {@link IBaseResource} that contains the ValueSet
	 * @return the {@link IValueSetAccessor} wrapping the ValueSet
	 */
	IValueSetAccessor provideValueSetAccessor(IBaseResource resource);

	/**
	 * Provides an {@link ICodeSystemAccessor} for a CodeSystem resource.
	 *
	 * @param resource the {@link IBaseResource} that contains the CodeSystem
	 * @return the {@link ICodeSystemAccessor} wrapping the CodeSystem
	 */
	ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource);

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
