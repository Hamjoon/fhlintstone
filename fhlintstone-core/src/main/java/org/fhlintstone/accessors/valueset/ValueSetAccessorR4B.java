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

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.palantir.javapoet.ClassName;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.extern.slf4j.XSlf4j;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4b.model.Coding;
import org.hl7.fhir.r4b.model.ValueSet;

/**
 * Implementation of {@link IValueSetAccessor} for FHIR version R4v. i.e.
 * wrapping {@link ValueSet}.
 */
@EqualsAndHashCode
@XSlf4j
public final class ValueSetAccessorR4B implements IValueSetAccessor {

    @Getter(AccessLevel.PRIVATE)
    private final ValueSet valueSet;

    /**
     * Casting constructor.
     *
     * @param resource the resource (assumed to be a {@link ValueSet}).
     */
    public ValueSetAccessorR4B(IBaseResource resource) {
        if (resource instanceof final ValueSet vs) {
            this.valueSet = vs;
        } else {
            throw new IllegalArgumentException(String.format(
                    "Expected type org.hl7.fhir.r4b.model.ValueSet, actual type %s",
                    resource.getClass().getCanonicalName()));
        }
    }

    @Override
    public Optional<String> getName() {
        if (this.valueSet.hasName()) {
            return Optional.of(this.valueSet.getName());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getUrl() {
        if (this.valueSet.hasUrl()) {
            return Optional.of(this.valueSet.getUrl());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getDescription() {
        if (this.valueSet.hasDescription()) {
            return Optional.of(this.valueSet.getDescription());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public ClassName getCodingType() {
        return ClassName.get(Coding.class);
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    @EqualsAndHashCode.Exclude
    private final Supplier<Optional<IValueSetComposeComponentAccessor>> composeSupplier = Suppliers.memoize(() -> {
        if (this.getValueSet().hasCompose()) {
            return Optional.of(
                    new ValueSetComposeComponentAccessorR4B(this.getValueSet().getCompose()));
        } else {
            return Optional.empty();
        }
    });

    @Override
    public Optional<IValueSetComposeComponentAccessor> getCompose() {
        return this.composeSupplier.get();
    }

    @Override
    public String toString() {
        return this.valueSet.toString();
    }
}
