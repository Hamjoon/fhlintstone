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

import de.fhlintstone.config.api.IValueSetRule;
import java.net.URI;

/**
 * The mutable view of a single ValueSet generation rule.
 */
public interface IMutableValueSetRule extends IValueSetRule, IMutableCommentable, IMutableSubstitutable {

    /**
     * Sets the canonical URL of the ValueSet to generate an enum for.
     *
     * @param value the ValueSet's canonical URL
     */
    void setCanonicalURI(URI value);

    /**
     * Sets the target namespace to place the generated enum in.
     *
     * @param value the target namespace
     */
    void setTargetNamespace(String value);

    /**
     * Removes the target namespace, if set, falling back to {@code IConfiguration.getDefaultNamespace()}.
     */
    void clearTargetNamespace();

    /**
     * Sets the name of the enum to generate.
     *
     * @param value the enum name
     */
    void setEnumName(String value);
}
