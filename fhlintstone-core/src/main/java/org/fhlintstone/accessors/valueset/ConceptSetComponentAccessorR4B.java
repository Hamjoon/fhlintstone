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
import java.util.Optional;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.extern.slf4j.XSlf4j;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;

/**
 * Implementation of {@link IConceptSetComponentAccessor} for FHIR version R4.
 * i.e. wrapping {@link ConceptSetComponent}.
 */
@EqualsAndHashCode
@XSlf4j
public final class ConceptSetComponentAccessorR4B implements IConceptSetComponentAccessor {

    @Getter(AccessLevel.PRIVATE)
    private final ConceptSetComponent component;

    /**
     * Creates a new wrapper.
     *
     * @param component the {@link ConceptSetComponent} to wrap
     */
    public ConceptSetComponentAccessorR4B(ConceptSetComponent component) {
        super();
        this.component = component;
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    @EqualsAndHashCode.Exclude
    private final Supplier<ImmutableList<IConceptReferenceComponentAccessor>> conceptSupplier =
            Suppliers.memoize(() -> {
                logger.entry();
                final var result = new ArrayList<IConceptReferenceComponentAccessor>();
                for (final var concept : this.getComponent().getConcept()) {
                    result.add(new ConceptReferenceComponentAccessorR4B(concept));
                }
                return logger.exit(ImmutableList.copyOf(result));
            });

    @Override
    public ImmutableList<IConceptReferenceComponentAccessor> getConcept() {
        return this.conceptSupplier.get();
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    @EqualsAndHashCode.Exclude
    private final Supplier<ImmutableList<IConceptSetFilterComponentAccessor>> filterSupplier = Suppliers.memoize(() -> {
        logger.entry();
        final var result = new ArrayList<IConceptSetFilterComponentAccessor>();
        for (final var filter : this.getComponent().getFilter()) {
            result.add(new ConceptSetFilterComponentAccessorR4B(filter));
        }
        return logger.exit(ImmutableList.copyOf(result));
    });

    @Override
    public ImmutableList<IConceptSetFilterComponentAccessor> getFilter() {
        return this.filterSupplier.get();
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    @EqualsAndHashCode.Exclude
    private final Supplier<ImmutableList<ICanonicalTypeAccessor>> valueSetSupplier = Suppliers.memoize(() -> {
        logger.entry();
        final var result = new ArrayList<ICanonicalTypeAccessor>();
        for (final var valueSet : this.getComponent().getValueSet()) {
            result.add(new CanonicalTypeAccessorR4B(valueSet));
        }
        return logger.exit(ImmutableList.copyOf(result));
    });

    @Override
    public ImmutableList<ICanonicalTypeAccessor> getValueSet() {
        return this.valueSetSupplier.get();
    }

    @Override
    public Optional<String> getSystem() {
        if (this.component.hasSystem()) {
            return Optional.of(this.component.getSystem());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public String toString() {
        return this.component.toString();
    }
}
