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

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import java.net.URI;
import java.util.Optional;

/**
 * A generation rule for a single StructureDefinition-based class.
 */
public interface IStructureDefinitionRule extends ICommentable {

    /**
     * The canonical URL of the StructureDefinition to generate a class for.
     *
     * @return the StructureDefinition's canonical URL
     */
    URI getCanonicalURI();

    /**
     * The target namespace to place the generated class in.
     *
     * @return the target namespace, or {@link Optional#empty()} to fall back to
     *     {@link IConfiguration#getDefaultNamespace()}
     */
    Optional<String> getTargetNamespace();

    /**
     * The name of the class to generate.
     *
     * @return the class name
     */
    String getClassName();

    /**
     * The instantiation mode to use.
     *
     * @return the instantiation mode
     */
    StructureClassInstantiation getInstantiation();

    /**
     * Whether the generated class should pin the exact StructureDefinition version it was generated
     * from.
     *
     * @return {@code true} if the version should be pinned
     */
    boolean useVersion();

    /**
     * The nested classes (components, anonymous local types) to generate alongside this class.
     *
     * @return the nested class rules, in configured order
     */
    ImmutableList<INestedClassRule> getNestedClasses();

    /**
     * Resolves the target namespace to actually use, falling back to the configuration's default
     * namespace if none is set on this rule.
     *
     * @param configuration the configuration to fall back to
     * @return the effective target namespace, or {@link Optional#empty()} if neither this rule nor
     *     {@code configuration} defines one
     */
    default Optional<String> getEffectiveTargetNamespace(IConfiguration configuration) {
        return getTargetNamespace().or(configuration::getDefaultNamespace);
    }

    /**
     * Resolves the fully-qualified name of the class to generate.
     *
     * @param configuration the configuration to fall back to for the target namespace
     * @return the resolved class name, or {@link Optional#empty()} if no target namespace can be
     *     determined
     */
    default Optional<ClassName> getResolvedClassName(IConfiguration configuration) {
        return getEffectiveTargetNamespace(configuration).map(ns -> ClassName.get(ns, getClassName()));
    }

    /**
     * Whether this class should be generated as abstract.
     *
     * @return {@code true} if {@link #getInstantiation()} is {@link StructureClassInstantiation#ABSTRACT}
     */
    default boolean isAbstract() {
        return getInstantiation() == StructureClassInstantiation.ABSTRACT;
    }
}
