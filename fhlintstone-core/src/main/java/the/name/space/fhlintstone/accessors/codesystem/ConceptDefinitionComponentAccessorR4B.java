package the.name.space.fhlintstone.accessors.codesystem;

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

import java.util.Objects;
import java.util.Optional;

import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;

/**
 * Implementation of {@link IConceptDefinitionComponentAccessor} for FHIR
 * version R4B. i.e. wrapping {@link ConceptDefinitionComponent}.
 */
public final class ConceptDefinitionComponentAccessorR4B implements IConceptDefinitionComponentAccessor {

	private final ConceptDefinitionComponent concept;

	/**
	 * Creates a new wrapper.
	 *
	 * @param concept the concept to wrap
	 */
	public ConceptDefinitionComponentAccessorR4B(ConceptDefinitionComponent concept) {
		this.concept = concept;
	}

	@Override
	public Optional<String> getDisplay() {
		if (this.concept.hasDisplay()) {
			return Optional.of(this.concept.getDisplay());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public Optional<String> getCode() {
		if (this.concept.hasCode()) {
			return Optional.of(this.concept.getCode());
		} else {
			return Optional.empty();
		}
	}

	@Override
	public String toString() {
		return this.concept.toString();
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.concept);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		final ConceptDefinitionComponentAccessorR4B other = (ConceptDefinitionComponentAccessorR4B) obj;
		return Objects.equals(this.concept, other.concept);
	}
}
