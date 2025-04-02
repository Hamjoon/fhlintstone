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

import com.google.common.collect.ImmutableList;
import java.util.Objects;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;

/**
 * Implementation of {@link IElementTypeRefComponentAccessor} for FHIR Release
 * R4B.
 */
public final class ElementTypeRefComponentAccessorR4B implements IElementTypeRefComponentAccessor {

    private final TypeRefComponent typeRefComponent;

    ElementTypeRefComponentAccessorR4B(TypeRefComponent typeRefComponent) {
        this.typeRefComponent = typeRefComponent;
    }

    @Override
    public Optional<String> getCode() {
        if (this.typeRefComponent.hasCode()) {
            return Optional.of(this.typeRefComponent.getCode());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public ImmutableList<String> getProfile() {
        if (this.typeRefComponent.hasProfile()) {
            return ImmutableList.copyOf(this.typeRefComponent.getProfile().stream()
                    .map(CanonicalType::asStringValue)
                    .toList());
        } else {
            return ImmutableList.of();
        }
    }

    @Override
    public String toString() {
        return this.typeRefComponent.toString();
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.typeRefComponent);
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
        final ElementTypeRefComponentAccessorR4B other = (ElementTypeRefComponentAccessorR4B) obj;
        return Objects.equals(this.typeRefComponent, other.typeRefComponent);
    }
}
