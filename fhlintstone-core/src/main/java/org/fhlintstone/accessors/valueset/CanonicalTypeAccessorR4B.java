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
import org.hl7.fhir.r4b.model.CanonicalType;

/**
 * Implementation of {@link ICanonicalTypeAccessor} for FHIR version R4B. i.e.
 * wrapping {@link CanonicalType}.
 */
public final class CanonicalTypeAccessorR4B implements ICanonicalTypeAccessor {

    private final CanonicalType type;

    /**
     * Creates a new wrapper.
     *
     * @param type the {@link CanonicalType} to wrap
     */
    public CanonicalTypeAccessorR4B(CanonicalType type) {
        this.type = type;
    }

    @Override
    public Optional<String> getValue() {
        if (this.type.hasValue()) {
            return Optional.of(this.type.getValue());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public String toString() {
        return this.type.toString();
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.type);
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
        final CanonicalTypeAccessorR4B other = (CanonicalTypeAccessorR4B) obj;
        return Objects.equals(this.type, other.type);
    }
}
