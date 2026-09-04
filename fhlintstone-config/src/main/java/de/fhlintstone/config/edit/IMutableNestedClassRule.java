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

import de.fhlintstone.config.api.INestedClassRule;
import de.fhlintstone.config.api.StructureClassInstantiation;

/**
 * The mutable view of a single nested class generation rule.
 */
public interface IMutableNestedClassRule extends INestedClassRule, IMutableCommentable, IMutableSubstitutable {

    /**
     * Sets the full ID of the element for which the nested class is generated.
     *
     * @param value the element ID
     */
    void setElementId(String value);

    /**
     * Sets the name of the nested class to generate.
     *
     * @param value the class name
     */
    void setClassName(String value);

    /**
     * Sets the name of the superclass the nested class is derived from.
     *
     * @param value the superclass name
     */
    void setSuperClass(String value);

    /**
     * Sets the instantiation mode to use.
     *
     * @param value the instantiation mode
     */
    void setInstantiation(StructureClassInstantiation value);
}
