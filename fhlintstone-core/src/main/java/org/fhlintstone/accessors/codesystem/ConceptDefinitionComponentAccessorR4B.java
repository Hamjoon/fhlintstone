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
package org.fhlintstone.accessors.codesystem;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import java.util.Objects;
import java.util.Optional;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.slf4j.ext.XLogger;
import org.slf4j.ext.XLoggerFactory;

/**
 * Implementation of {@link IConceptDefinitionComponentAccessor} for FHIR
 * version R4B. i.e. wrapping {@link ConceptDefinitionComponent}.
 */
public final class ConceptDefinitionComponentAccessorR4B implements IConceptDefinitionComponentAccessor {

    final XLogger logger = XLoggerFactory.getXLogger(ConceptDefinitionComponentAccessorR4.class);

    private final ConceptDefinitionComponent concept;

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<ImmutableList<IConceptPropertyComponentAccessor>> propertySupplier =
            Suppliers.memoize(() -> {
                this.logger.entry();
                final var result = this.getConcept().getProperty().stream()
                        .map(ConceptPropertyComponentAccessorR4B::new)
                        .toList();
                return this.logger.exit(ImmutableList.copyOf(result));
            });

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    private final Supplier<ImmutableList<IConceptDefinitionComponentAccessor>> childConceptSupplier =
            Suppliers.memoize(() -> {
                this.logger.entry();
                final var result = this.getConcept().getConcept().stream()
                        .map(ConceptDefinitionComponentAccessorR4B::new)
                        .toList();
                return this.logger.exit(ImmutableList.copyOf(result));
            });

    /**
     * Creates a new wrapper.
     *
     * @param concept the concept to wrap
     */
    public ConceptDefinitionComponentAccessorR4B(ConceptDefinitionComponent concept) {
        this.concept = concept;
    }

    private ConceptDefinitionComponent getConcept() {
        return this.concept;
    }

    @Override
    public Optional<String> getDisplay() {
        if (this.concept.hasDisplay()) {
            return Optional.of(this.concept.getDisplay());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getCode() {
        if (this.concept.hasCode()) {
            return Optional.of(this.concept.getCode());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
        return this.propertySupplier.get();
    }

    @Override
    public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
        return this.childConceptSupplier.get();
    }

    @Override
    public String toString() {
        return this.concept.toString();
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.concept);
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
        final ConceptDefinitionComponentAccessorR4B other = (ConceptDefinitionComponentAccessorR4B) obj;
        return Objects.equals(this.concept, other.concept);
    }
}
