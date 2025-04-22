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
package org.fhlintstone.generator.structuredefinition.intermediate;

import ca.uhn.fhir.model.api.annotation.Binding;
import ca.uhn.fhir.model.api.annotation.Child;
import ca.uhn.fhir.model.api.annotation.Description;
import ca.uhn.fhir.model.api.annotation.Extension;
import com.google.common.collect.ImmutableCollection;
import com.palantir.javapoet.TypeName;
import java.util.Optional;
import org.fhlintstone.accessors.implementations.IMappedType;
import org.fhlintstone.accessors.structuredefinition.IElementDefinitionAccessor;

/**
 * Describes an attribute of a {@link ITypeInformation}. This may be an
 * extension, a modifier extension or an entirely new attribute.
 *
 * Note that the following annotation attributes are not (yet) covered by this
 * object:
 * <ul>
 * <li>{@link Child#order()}</li>
 * <li>{@link Child#summary()}</li>
 * <li>{@link Extension#definedLocally()}</li>
 * <li>{@link Description#example()}</li>
 * </ul>
 *
 */
public interface ITypeAttribute {

    /**
     * Returns the name of the Java attribute. Note that this may be used as a a
     * prefix if more than one type is possible.
     *
     * @return the name of the Java attribute.
     */
    String getJavaName();

    /**
     * Returns the local name (the path element) of the FHIR element, e.g. lastUpdated for Patient.meta.lastUpdated. This can be
     * used to supply {@link Child#name()}.
     *
     * @return the local name of the FHIR element
     */
    String getFhirName();

    /**
     * Returns the full ID of the FHIR element definition, e.g. Patient.meta.lastUpdated.
     *
     * @return the ID of the FHIR element definition
     */
    String getElementId();

    /**
     * Returns the {@link IElementDefinitionAccessor} that describes the element.
     *
     * @return the {@link IElementDefinitionAccessor} that describes the element
     */
    IElementDefinitionAccessor getElement();

    /**
     * Returns the minimum cardinality. This can be used to supply
     * {@link Child#min()}.
     *
     * @return the minimum cardinality.
     */
    int getMin();

    /**
     * Returns the maximum cardinality. This can be used to supply
     * {@link Child#max()}. Use {@link Child#MAX_UNLIMITED} to denote an unlimited
     * number of occurrences.
     *
     * @return the maximum cardinality.
     */
    int getMax();

    /**
     * Returns the Java type used to implement the attribute. For elements that may
     * have more than one actual type, this will be a generic Type. This can be used
     * to supply {@link Child#type()}.
     *
     * @return the Java type used to implement the attribute
     */
    TypeName getAttributeType();

    /**
     * Returns the Java types that correspond to the types modeled for the
     * attribute. For single-type elements, this is equal to
     * {@link #getAttributeType()}. For multi-type elements (like
     * <code>value[x]</code>, this contains a list of the actual types. This can be
     * used to supply {@link Child#type()}.
     *
     * @return the Java types that correspond to the types modeled for the attribute
     */
    ImmutableCollection<IMappedType> getModelTypes();

    /**
     * Returns <code>true</code> if the attribute describes an extension. Can be
     * used to trigger the generation of an {@link Extension} annotation. If the
     * attribute specifies an extension, {@link #getExtensionUrl()} must also return
     * a value.
     *
     * @return <code>true</code> if the attribute describes an extension
     */
    boolean isExtension();

    /**
     * Returns <code>true</code> if the attribute is a modifier or modifier
     * extension. Can be used to supply {@link Child#modifier()} and
     * {@link Extension#isModifier()}.
     *
     * @return <code>true</code> if the attribute is a modifier or modifier
     *         extension.
     */
    boolean isModifier();

    /**
     * Returns the URL identifying the extension, if the attribute is an extension.
     * Can be used to supply {@link Extension#url()}.
     *
     * @return the URL identifying the extension, if the attribute is an extension
     */
    Optional<String> getExtensionUrl();

    /**
     * Returns a definition of the attribute that can be used to supply
     * {@link Description#value()}. This corresponds to the FHIR element
     * ElementDefinition.definition.
     *
     * @return a description of the attribute
     */
    Optional<String> getDefinition();

    /**
     * Returns a short definition of the attribute that can be used to supply
     * {@link Description#shortDefinition()}. This corresponds to the FHIR element
     * ElementDefinition.short.
     *
     * @return a short definition of the attribute
     */
    Optional<String> getShortDefinition();

    /**
     * Returns the identifier of the ValueSet the element is bound to, if any. Can
     * be used to supply {@link Binding#valueSet()}.
     *
     * @return the identifier of the ValueSet the element is bound to, if any
     */
    Optional<String> getBindingValueSet();
}
