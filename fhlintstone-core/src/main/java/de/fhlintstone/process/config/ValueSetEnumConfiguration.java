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
package de.fhlintstone.process.config;

import com.google.common.collect.ImmutableSet;
import de.fhlintstone.config.api.IValueSetRule;
import java.net.URI;
import java.util.Optional;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * This class describes the configuration used to generate an {@link Enum} for a
 * FHIR <a href="https://hl7.org/fhir/valueset.html">ValueSet</a>.
 */
@EqualsAndHashCode
@Builder(setterPrefix = "with")
public final class ValueSetEnumConfiguration implements IValueSetRule {

    private static final ImmutableSet<String> FIELD_NAMES =
            ImmutableSet.of("canonicalURI", "targetNamespace", "enumName");

    /**
     * The URI identifying the ValueSet.
     */
    private final URI valueSet;

    /**
     * The target namespace to use instead of the default namespace.
     */
    @Getter
    @Builder.Default
    private final Optional<String> targetNamespace = Optional.empty();

    /**
     * The name of the enum to generate.
     */
    @Getter
    private final String enumName;

    @Override
    public URI getCanonicalURI() {
        return this.valueSet;
    }

    /**
     * @deprecated use {@link #getCanonicalURI()} instead.
     */
    @Deprecated
    public URI getValueSet() {
        return getCanonicalURI();
    }

    @Override
    public Optional<String> getComment() {
        return Optional.empty();
    }

    @Override
    public Optional<String> getFieldComment(String fieldName) {
        if (!FIELD_NAMES.contains(fieldName)) {
            throw new IllegalArgumentException("'%s' is not a field of IValueSetRule".formatted(fieldName));
        }
        return Optional.empty();
    }
}
