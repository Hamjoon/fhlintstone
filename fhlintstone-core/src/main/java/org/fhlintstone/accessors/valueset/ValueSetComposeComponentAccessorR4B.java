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
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.extern.slf4j.XSlf4j;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;

/**
 * Implementation of {@link IValueSetComposeComponentAccessor} for FHIR version
 * R4B. i.e. wrapping {@link ValueSet}.
 */
@EqualsAndHashCode
@XSlf4j
public final class ValueSetComposeComponentAccessorR4B implements IValueSetComposeComponentAccessor {

    @Getter(AccessLevel.PRIVATE)
    private final ValueSetComposeComponent composeComponent;

    /**
     * Creates a new wrapper.
     *
     * @param composeComponent the {@link ValueSetComposeComponent} to wrap
     */
    public ValueSetComposeComponentAccessorR4B(ValueSetComposeComponent composeComponent) {
        super();
        this.composeComponent = composeComponent;
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    @EqualsAndHashCode.Exclude
    private final Supplier<ImmutableList<IConceptSetComponentAccessor>> includeSupplier = Suppliers.memoize(() -> {
        logger.entry();
        final var result = new ArrayList<IConceptSetComponentAccessor>();
        for (final var include : this.getComposeComponent().getInclude()) {
            result.add(new ConceptSetComponentAccessorR4B(include));
        }
        return logger.exit(ImmutableList.copyOf(result));
    });

    /**
     * @return the wrapped contents of the include section
     * @see org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent#getInclude()
     */
    @Override
    public ImmutableList<IConceptSetComponentAccessor> getInclude() {
        return this.includeSupplier.get();
    }

    /**
     * @return whether an include section is present
     * @see org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent#hasInclude()
     */
    @Override
    public boolean hasInclude() {
        return this.composeComponent.hasInclude();
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    @EqualsAndHashCode.Exclude
    private final Supplier<ImmutableList<IConceptSetComponentAccessor>> excludeSupplier = Suppliers.memoize(() -> {
        logger.entry();
        final var result = new ArrayList<IConceptSetComponentAccessor>();
        for (final var exclude : this.getComposeComponent().getExclude()) {
            result.add(new ConceptSetComponentAccessorR4B(exclude));
        }
        return logger.exit(ImmutableList.copyOf(result));
    });

    /**
     * @return the wrapped contents of the exclude section
     * @see org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent#getExclude()
     */
    @Override
    public ImmutableList<IConceptSetComponentAccessor> getExclude() {
        return this.excludeSupplier.get();
    }

    /**
     * @return whether an exclude section is present
     * @see org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent#hasExclude()
     */
    @Override
    public boolean hasExclude() {
        return this.composeComponent.hasExclude();
    }

    @Override
    public String toString() {
        return this.composeComponent.toString();
    }
}
