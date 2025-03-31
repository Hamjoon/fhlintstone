package org.fhlintstone.accessors.codesystem;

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

import org.fhlintstone.accessors.model.ITypeAccessor;
import org.fhlintstone.accessors.model.TypeAccessorR5;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;

/**
 * Implementation of {@link IConceptPropertyComponentAccessor} for FHIR
 * version R5. i.e. wrapping {@link ConceptPropertyComponent}.
 */
public final class ConceptPropertyComponentAccessorR5 implements IConceptPropertyComponentAccessor {

    private final ConceptPropertyComponent property;

    /**
     * Creates a new wrapper.
     *
     * @param property the property to wrap
     */
    public ConceptPropertyComponentAccessorR5(ConceptPropertyComponent property) {
        this.property = property;
    }

    @Override
    public Optional<String> getCode() {
        if (this.property.hasCode()) {
            return Optional.of(this.property.getCode());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<ITypeAccessor> getValue() {
        property.getValueStringType();
        if (this.property.hasValue()) {
            return Optional.of(new TypeAccessorR5(this.property.getValue()));
        } else {
            return Optional.empty();
        }
    }

    @Override
    public String toString() {
        return this.property.toString();
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.property);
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
        final ConceptPropertyComponentAccessorR5 other = (ConceptPropertyComponentAccessorR5) obj;
        return Objects.equals(this.property, other.property);
    }
}
