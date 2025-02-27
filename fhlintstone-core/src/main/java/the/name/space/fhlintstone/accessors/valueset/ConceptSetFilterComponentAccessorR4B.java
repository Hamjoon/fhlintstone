package the.name.space.fhlintstone.accessors.valueset;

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

import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;

/**
 * Implementation of {@link IConceptSetFilterComponentAccessor} for FHIR version
 * R4B. i.e. wrapping {@link ConceptSetFilterComponent}.
 */
public final class ConceptSetFilterComponentAccessorR4B implements IConceptSetFilterComponentAccessor {

	private final ConceptSetFilterComponent component;

	/**
	 * Creates a new wrapper
	 *
	 * @param component the {@link ConceptSetFilterComponent} to wrap
	 */
	public ConceptSetFilterComponentAccessorR4B(ConceptSetFilterComponent component) {
		super();
		this.component = component;
	}

	@Override
	public String toString() {
		return this.component.toString();
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.component);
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
		final ConceptSetFilterComponentAccessorR4B other = (ConceptSetFilterComponentAccessorR4B) obj;
		return Objects.equals(this.component, other.component);
	}
}
