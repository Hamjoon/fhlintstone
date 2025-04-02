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
package org.fhlintstone.accessors.valueset;

import java.util.Objects;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;

/**
 * Implementation of {@link IConceptReferenceComponentAccessor} for FHIR version
 * R4B. i.e. wrapping {@link ConceptReferenceComponent}.
 */
public final class ConceptReferenceComponentAccessorR4B implements IConceptReferenceComponentAccessor {

    private final ConceptReferenceComponent component;

    /**
     * Creates a new wrapper.
     *
     * @param component the {@link ConceptReferenceComponent} to wrap
     */
    public ConceptReferenceComponentAccessorR4B(ConceptReferenceComponent component) {
        super();
        this.component = component;
    }

    @Override
    public Optional<String> getCode() {
        if (this.component.hasCode()) {
            return Optional.of(this.component.getCode());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getDisplay() {
        if (this.component.hasDisplay()) {
            return Optional.of(this.component.getDisplay());
        } else {
            return Optional.empty();
        }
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
        final ConceptReferenceComponentAccessorR4B other = (ConceptReferenceComponentAccessorR4B) obj;
        return Objects.equals(this.component, other.component);
    }
}
