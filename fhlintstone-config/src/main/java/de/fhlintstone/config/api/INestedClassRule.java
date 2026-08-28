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

import com.palantir.javapoet.TypeName;
import java.util.Optional;

/**
 * A generation rule for a nested class representing a component or an anonymous local type within a
 * {@link IStructureDefinitionRule}.
 */
public interface INestedClassRule extends ICommentable {

    /**
     * The full ID of the element for which the nested class is generated (e.g. {@code Patient.name}).
     *
     * @return the element ID
     */
    String getElementId();

    /**
     * The name of the nested class to generate.
     *
     * @return the class name
     */
    String getClassName();

    /**
     * The name of the superclass the nested class is derived from.
     *
     * @return the superclass name
     */
    String getSuperClass();

    /**
     * The instantiation mode to use.
     *
     * @return the instantiation mode
     */
    StructureClassInstantiation getInstantiation();

    /**
     * Resolves {@link #getSuperClass()} to a JavaPoet {@link TypeName}, handling parameterized types
     * such as {@code Enumeration<AdministrativeGender>}.
     *
     * @return the resolved superclass type name, or {@link Optional#empty()} if no superclass is set
     */
    Optional<TypeName> getSuperTypeName();

    /**
     * Whether this class should be generated as abstract.
     *
     * @return {@code true} if {@link #getInstantiation()} is {@link StructureClassInstantiation#ABSTRACT}
     */
    default boolean isAbstract() {
        return getInstantiation() == StructureClassInstantiation.ABSTRACT;
    }
}
