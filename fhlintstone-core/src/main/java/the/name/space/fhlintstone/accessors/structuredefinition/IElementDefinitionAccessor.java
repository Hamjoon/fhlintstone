package the.name.space.fhlintstone.accessors.structuredefinition;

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

import java.util.Optional;

/**
 * Release-independent wrapper for a FHIR ElementDefinition. This interface and
 * the corresponding implementations are used to make as much of the rest of the
 * core library release-independent, i.e. shield it from the various HAPI FHIR
 * release package differences.
 */
public interface IElementDefinitionAccessor {

	/**
	 * @return the ID of the ElementDefinition, if set
	 * @see org.hl7.fhir.r4.model.ElementDefinition#hasId()
	 * @see org.hl7.fhir.r4.model.ElementDefinition#getId()
	 */
	Optional<String> getId();

	/**
	 * @return the minimum cardinality of the ElementDefinition, if set
	 * @see org.hl7.fhir.r4.model.ElementDefinition#hasMin()
	 * @see org.hl7.fhir.r4.model.ElementDefinition#getMin()
	 */
	Optional<Integer> getMin();

	/**
	 * @return the maximum carcinality of the ElementDefinition, if set
	 * @see org.hl7.fhir.r4.model.ElementDefinition#hasMax()
	 * @see org.hl7.fhir.r4.model.ElementDefinition#getMax()
	 */
	Optional<String> getMax();

}
