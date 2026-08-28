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
package de.fhlintstone.config.api;

import java.util.Optional;

/**
 * Generic mixin for read-only access to comments attached to a configuration element, both on the
 * object itself and on individual fields.
 *
 * Implementations backed by a YAML document (see {@code de.fhlintstone.config.model}) map this
 * directly onto SnakeYAML's node-level comment lists; implementations with no comment concept of
 * their own (e.g. the Core adapter classes) always return {@link Optional#empty()}.
 */
public interface ICommentable {

    /**
     * Returns the comment attached to this element as a whole, if any.
     *
     * @return the comment, or {@link Optional#empty()} if none is set
     */
    Optional<String> getComment();

    /**
     * Returns the comment attached to a specific field of this element, if any.
     *
     * @param fieldName the case-sensitive property name of the field, e.g. {@code "targetNamespace"}
     * @return the comment, or {@link Optional#empty()} if the field is valid but has no comment
     * @throws IllegalArgumentException if {@code fieldName} does not name a declared property of
     *     this interface
     */
    Optional<String> getFieldComment(String fieldName);
}
