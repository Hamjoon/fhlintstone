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
import java.util.ArrayList;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.extern.slf4j.XSlf4j;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4b.model.CodeSystem;

/**
 * Implementation of {@link ICodeSystemAccessor} for FHIR version R4B. i.e.
 * wrapping {@link CodeSystem}.
 */
@EqualsAndHashCode
@XSlf4j
public final class CodeSystemAccessorR4B implements ICodeSystemAccessor {

    @Getter(AccessLevel.PRIVATE)
    private final CodeSystem codeSystem;

    /**
     * Creates a new wrapper, checking the type of the resource.
     *
     * @param resource the resource to wrap. Expected to be a CodeSystem reference.
     */
    public CodeSystemAccessorR4B(IBaseResource resource) {
        if (resource instanceof final CodeSystem cs) {
            this.codeSystem = cs;
        } else {
            throw logger.throwing(new IllegalArgumentException(String.format(
                    "Expected org.hl7.fhir.r4b.model.CodeSystem, received %s",
                    resource.getClass().getCanonicalName())));
        }
    }

    @Override
    public Optional<String> getName() {
        if (this.codeSystem.hasName()) {
            return Optional.of(this.codeSystem.getName());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getUrl() {
        if (this.codeSystem.hasUrl()) {
            return Optional.of(this.codeSystem.getUrl());
        } else {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> getDescription() {
        if (this.codeSystem.hasDescription()) {
            return Optional.of(this.codeSystem.getDescription());
        } else {
            return Optional.empty();
        }
    }

    @SuppressWarnings("java:S4738") // Java supplier does not support memoization
    @EqualsAndHashCode.Exclude
    private final Supplier<ImmutableList<IConceptDefinitionComponentAccessor>> conceptSupplier =
            Suppliers.memoize(() -> {
                logger.entry();
                final var result = new ArrayList<IConceptDefinitionComponentAccessor>();
                for (final var concept : this.getCodeSystem().getConcept()) {
                    result.add(new ConceptDefinitionComponentAccessorR4B(concept));
                }
                return logger.exit(ImmutableList.copyOf(result));
            });

    @Override
    public ImmutableList<IConceptDefinitionComponentAccessor> getConcept() {
        return this.conceptSupplier.get();
    }

    @Override
    public String toString() {
        return this.codeSystem.toString();
    }
}
