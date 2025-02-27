package the.name.space.fhlintstone.accessors.implementations;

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

import com.palantir.javapoet.TypeName;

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
	Optional<TypeName> determineFrameworkType(URI resourceURI);

}
