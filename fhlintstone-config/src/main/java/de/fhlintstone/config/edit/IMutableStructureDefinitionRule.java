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

import com.google.common.collect.ImmutableList;
import de.fhlintstone.config.api.INestedClassRule;
import de.fhlintstone.config.api.IStructureDefinitionRule;
import de.fhlintstone.config.api.StructureClassInstantiation;
import java.net.URI;

/**
 * The mutable view of a single StructureDefinition generation rule.
 */
public interface IMutableStructureDefinitionRule
        extends IStructureDefinitionRule, IMutableCommentable, IMutableSubstitutable {

    /**
     * Sets the canonical URL of the StructureDefinition to generate a class for.
     *
     * @param value the StructureDefinition's canonical URL
     */
    void setCanonicalURI(URI value);

    /**
     * Sets the target namespace to place the generated class in.
     *
     * @param value the target namespace
     */
    void setTargetNamespace(String value);

    /**
     * Removes the target namespace, if set, falling back to {@code IConfiguration.getDefaultNamespace()}.
     */
    void clearTargetNamespace();

    /**
     * Sets the name of the class to generate.
     *
     * @param value the class name
     */
    void setClassName(String value);

    /**
     * Sets the instantiation mode to use.
     *
     * @param value the instantiation mode
     */
    void setInstantiation(StructureClassInstantiation value);

    /**
     * Sets whether the generated class should pin the exact StructureDefinition version it was
     * generated from.
     *
     * @param value {@code true} if the version should be pinned
     */
    void setUseVersion(boolean value);

    /**
     * The mutable view of {@link #getNestedClasses()}.
     *
     * @return the nested class rules, in configured order
     */
    ImmutableList<IMutableNestedClassRule> getMutableNestedClasses();

    /**
     * Creates a new, empty nested class rule, appends it, and returns a handle to fill it in.
     *
     * @return the newly created nested class rule
     */
    IMutableNestedClassRule addNestedClass();

    /**
     * Removes a nested class rule.
     *
     * @param value the nested class rule to remove; a no-op if it is not currently part of this
     *     StructureDefinition rule
     */
    void removeNestedClass(INestedClassRule value);

    /**
     * Removes all nested class rules.
     */
    void clearNestedClasses();

    /**
     * Returns the mutable counterpart of a nested class rule that is already part of this
     * StructureDefinition rule's object graph.
     *
     * @param value the nested class rule to look up
     * @return the mutable handle for {@code value}
     * @throws IllegalArgumentException if {@code value} is not part of this rule's object graph
     */
    IMutableNestedClassRule toMutable(INestedClassRule value);
}
