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
package org.fhlintstone.accessors.structuredefinition;

import java.util.Objects;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4b.model.Enumerations.BindingStrength;

/**
 * Implementation of {@link IElementDefinitionBindingComponentAccessor} for FHIR
 * Release R4B.
 */
public final class ElementDefinitionBindingComponentAccessorR4B implements IElementDefinitionBindingComponentAccessor {

    private final ElementDefinitionBindingComponent bindingComponent;

    ElementDefinitionBindingComponentAccessorR4B(ElementDefinitionBindingComponent bindingComponent) {
        this.bindingComponent = bindingComponent;
    }

    @Override
    public Optional<Boolean> isRequired() {
        if (this.bindingComponent.hasStrength()) {
            return Optional.of(this.bindingComponent.getStrength() == BindingStrength.REQUIRED);
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getValueSet() {
        if (this.bindingComponent.hasValueSet()) {
            return Optional.of(this.bindingComponent.getValueSet());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public String toString() {
        return this.bindingComponent.toString();
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.bindingComponent);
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
        final ElementDefinitionBindingComponentAccessorR4B other = (ElementDefinitionBindingComponentAccessorR4B) obj;
        return Objects.equals(this.bindingComponent, other.bindingComponent);
    }
}
