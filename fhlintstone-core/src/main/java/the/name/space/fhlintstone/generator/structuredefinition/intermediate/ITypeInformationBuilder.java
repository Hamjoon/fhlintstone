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

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.TypeName;

import the.name.space.fhlintstone.dependencies.IDependencyGraph;
import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.process.config.ProcessConfiguration;

/**
 * Component that takes an {@link IDependencyGraph} and turns it into a list of
 * {@link ITypeInformation}s to generate classes to represent
 * StructureDefinitions.
 */
public interface ITypeInformationBuilder {

	/**
	 * Creates a list of {@link ITypeInformation} items to generate structures
	 * contained in the {@link IDependencyGraph}.
	 *
	 * @param configuration
	 * @param dependencyGraph
	 * @param enumNames
	 * @return a list of {@link ITypeInformation} items
	 * @throws GeneratorException
	 */
	ImmutableList<ITypeInformation> buildTypeInformation(ProcessConfiguration configuration,
			IDependencyGraph dependencyGraph, ImmutableMap<URI, TypeName> enumNames) throws GeneratorException;

}
