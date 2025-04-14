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
package org.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import java.util.Optional;

/**
 * An attribute of a generated class that is described by {@link IClassData}.
 */
public interface IClassAttribute {

    /**
     * @return the name of the attribute
     */
    String getName();

    /**
     * @return the ID of the FHIR element
     */
    String getElementId();

    /**
     * @return the description of the attribute
     */
    Optional<String> getDescription();

    /**
     * Returns the base type of the attribute. For single elements, this is the actual type of the
     * attribute. For elements that can occur more than once, this type returned by this method has
     * to be be wrapped into a list by the code generator.
     * @see #isMultiple()
     * @return the attribute type
     */
    TypeName getAttributeType();

    /**
     * If the attribute represents a simple Element of a primitive type (i.e. a StringType, a BooleanType,
     * an IntegerType, ...), then the primitive type returned by this method is the Java type for which a
     * the interface methods are generated (like String, boolean, int, ...).
     * @return the Java type that is contained in the primitive Element.
     */
    Optional<TypeName> getPrimitiveType();

    /**
     * For multi-typed Elements, this collection contains the types that are specified by the
     * StructureDefinition. For other elements, it only contains the value returned by {@link #getAttributeType()}.
     * @return the types that are specified by the StructureDefinition.
     */
    ImmutableList<TypeName> getModelTypes();

    /**
     * Determines whether this is a single attribute (ElementDefinition.max == 1) or if a List needs to be generated.
     * @return <code>true</code> if a List has to be generated
     *
     */
    boolean isMultiple();

    /**
     * @return the annotations of the attribute
     */
    ImmutableList<IClassAttributeAnnotation> getAnnotations();
}
