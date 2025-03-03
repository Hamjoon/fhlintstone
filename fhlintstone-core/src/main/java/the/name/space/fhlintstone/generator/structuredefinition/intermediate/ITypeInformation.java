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
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;

import the.name.space.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import the.name.space.fhlintstone.dependencies.IDependencyGraph;
import the.name.space.fhlintstone.generator.structuredefinition.code.ClassAnnotation;
import the.name.space.fhlintstone.process.config.StructureDefinitionClassConfiguration;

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
	 * Returns a wrapper to access the StructureDefinition contents.
	 *
	 * @return a wrapper to access the StructureDefinition contents
	 */
	IStructureDefinitionAccessor getAccessor();

	/**
	 * Returns <code>true</code> if the generator is supposed to produce code for
	 * this type, <code>false</code> for an existing framework type.
	 *
	 * @return <code>true</code> if the generator is supposed to produce code for
	 *         this type, <code>false</code> for an existing framework type
	 */
	boolean isGenerated();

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
	 * Returns the parent type this type is derived from.
	 *
	 * @return the parent type this type is derived from
	 */
	Optional<ITypeInformation> getParentType();

	/**
	 * Returns the list of attributes that have to be generated for this type. Note
	 * that this list does <b>not</b> include the inherited fields!
	 *
	 * @return the list of attributes that have to be generated for this type
	 */
	ImmutableList<ITypeAttribute> getAttributes();

}
