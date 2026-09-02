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

import de.fhlintstone.config.api.ICommentable;

/**
 * Generic mixin for writable access to comments attached to a configuration element, both on the
 * object itself and on individual fields.
 */
public interface IMutableCommentable extends ICommentable {

    /**
     * Sets the comment attached to this element as a whole.
     *
     * @param comment the comment to set
     */
    void setComment(String comment);

    /**
     * Removes the comment attached to this element as a whole, if any.
     */
    void clearComment();

    /**
     * Sets the comment attached to a specific field of this element.
     *
     * @param fieldName the case-sensitive property name of the field, e.g. {@code "targetNamespace"}
     * @param comment the comment to set
     * @throws IllegalArgumentException if {@code fieldName} does not name a declared property of
     *     this interface
     */
    void setFieldComment(String fieldName, String comment);

    /**
     * Removes the comment attached to a specific field of this element, if any.
     *
     * @param fieldName the case-sensitive property name of the field, e.g. {@code "targetNamespace"}
     * @throws IllegalArgumentException if {@code fieldName} does not name a declared property of
     *     this interface
     */
    void clearFieldComment(String fieldName);
}
