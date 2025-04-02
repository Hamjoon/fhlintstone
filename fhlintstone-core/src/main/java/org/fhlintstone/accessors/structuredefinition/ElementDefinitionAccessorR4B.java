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

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import java.util.Objects;
import java.util.Optional;
import org.hl7.fhir.r4b.model.ElementDefinition;

/**
 * Implementation of {@link IElementDefinitionAccessor} for FHIR Release R4B.
 */
public final class ElementDefinitionAccessorR4B implements IElementDefinitionAccessor {

    private final ElementDefinition elementDefinition;

    ElementDefinitionAccessorR4B(ElementDefinition elementDefinition) {
        this.elementDefinition = elementDefinition;
    }

    private ElementDefinition getElementDefinition() {
        return this.elementDefinition;
    }

    @Override
    public Optional<String> getId() {
        if (this.elementDefinition.hasId()) {
            return Optional.of(this.elementDefinition.getId());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Integer> getMin() {
        if (this.elementDefinition.hasMin()) {
            return Optional.of(this.elementDefinition.getMin());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getMax() {
        if (this.elementDefinition.hasMax()) {
            return Optional.of(this.elementDefinition.getMax());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getDefinition() {
        if (this.elementDefinition.hasDefinition()) {
            return Optional.of(this.elementDefinition.getDefinition());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getShort() {
        if (this.elementDefinition.hasShort()) {
            return Optional.of(this.elementDefinition.getShort());
        } else {
            return Optional.empty();
        }
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<Optional<IElementDefinitionBindingComponentAccessor>> bindingSupplier =
            Suppliers.memoize(() -> {
                if (this.getElementDefinition().hasBinding()) {
                    return Optional.of(new ElementDefinitionBindingComponentAccessorR4B(
                            this.getElementDefinition().getBinding()));
                } else {
                    return Optional.empty();
                }
            });

    @Override
    public Optional<IElementDefinitionBindingComponentAccessor> getBinding() {
        return this.bindingSupplier.get();
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<ImmutableList<IElementTypeRefComponentAccessor>> typeSupplier = Suppliers.memoize(() -> {
        if (this.getElementDefinition().hasType()) {
            return ImmutableList.copyOf(this.getElementDefinition().getType().stream()
                    .map(ElementTypeRefComponentAccessorR4B::new)
                    .toList());
        } else {
            return ImmutableList.of();
        }
    });

    @Override
    public ImmutableList<IElementTypeRefComponentAccessor> getType() {
        return this.typeSupplier.get();
    }

    @Override
    public String toString() {
        return this.elementDefinition.toString();
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.elementDefinition);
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
        final ElementDefinitionAccessorR4B other = (ElementDefinitionAccessorR4B) obj;
        return Objects.equals(this.elementDefinition, other.elementDefinition);
    }
}
