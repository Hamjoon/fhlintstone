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
package de.fhlintstone.config.edit;

import java.util.Optional;

/**
 * Generic mixin for accessing the raw (not variable-substituted) value of a field, as it is
 * literally stored in the underlying configuration document. The corresponding read-only getter on
 * {@code config.api} always returns the resolved value instead (see {@code VariableSubstitutor} in
 * {@code de.fhlintstone.config.io}).
 */
public interface IMutableSubstitutable {

    /**
     * Returns the raw value of a field, with any {@code ${key}} placeholders left intact.
     * This method only allows access to scalar fields that are supported for variable substitution.
     *
     * @param fieldName the case-sensitive property name of the field, e.g. {@code "outputPath"}
     * @return the raw value, or {@link Optional#empty()} if the field is valid but not set
     * @throws IllegalArgumentException if {@code fieldName} does not name a declared scalar property
     *     of the corresponding read-only interface that is supported for variable substitution
     */
    Optional<String> getRawValue(String fieldName);
}
