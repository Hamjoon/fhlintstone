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
package de.fhlintstone.accessors.model;

import com.palantir.javapoet.ClassName;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import java.util.Optional;

/**
 * Release-independent wrapper for a FHIR ValueSet.
 *
 * This interface and the corresponding implementations are used to make as much
 * of the rest of the core library release-independent, i.e. shield it from the
 * various HAPI FHIR release package differences.
 *
 * @see org.hl7.fhir.r4.model.ValueSet
 * @see org.hl7.fhir.r4b.model.ValueSet
 * @see org.hl7.fhir.r5.model.ValueSet
 */
public interface IValueSetAccessor extends IMetadataResourceAccessor {

    /**
     * Returns the name of the ValueSet, if set.
     *
     * @return the name of the ValueSet, if set
     * @see org.hl7.fhir.r4.model.ValueSet#hasName()
     * @see org.hl7.fhir.r4.model.ValueSet#getName()
     * @see org.hl7.fhir.r4b.model.ValueSet#hasName()
     * @see org.hl7.fhir.r4b.model.ValueSet#getName()
     * @see org.hl7.fhir.r5.model.ValueSet#hasName()
     * @see org.hl7.fhir.r5.model.ValueSet#getName()
     */
    Optional<String> getName();

    /**
     * Returns the URL of the ValueSet, if set.
     *
     * @return the URL of the ValueSet, if set
     * @see org.hl7.fhir.r4.model.ValueSet#hasUrl()
     * @see org.hl7.fhir.r4.model.ValueSet#getUrl()
     * @see org.hl7.fhir.r4b.model.ValueSet#hasUrl()
     * @see org.hl7.fhir.r4b.model.ValueSet#getUrl()
     * @see org.hl7.fhir.r5.model.ValueSet#hasUrl()
     * @see org.hl7.fhir.r5.model.ValueSet#getUrl()
     */
    Optional<String> getUrl();

    /**
     * Returns the description of the ValueSet, if set.
     *
     * @return the description of the ValueSet, if set
     * @see org.hl7.fhir.r4.model.ValueSet#hasDescription()
     * @see org.hl7.fhir.r4.model.ValueSet#getDescription()
     * @see org.hl7.fhir.r4b.model.ValueSet#hasDescription()
     * @see org.hl7.fhir.r4b.model.ValueSet#getDescription()
     * @see org.hl7.fhir.r5.model.ValueSet#hasDescription()
     * @see org.hl7.fhir.r5.model.ValueSet#getDescription()
     */
    Optional<String> getDescription();

    /**
     * Returns the class name used to represent a FHIR Coding.
     *
     * @return the class name used to represent a FHIR Coding
     * @deprecated use {@link IFrameworkTypeLocator#getCodingType()} instead
     */
    @Deprecated
    ClassName getCodingType();

    /**
     * Returns the compose component of the ValueSet, if set.
     *
     * @return the compose component of the ValueSet, if set
     * @see org.hl7.fhir.r4.model.ValueSet#hasCompose()
     * @see org.hl7.fhir.r4.model.ValueSet#getCompose()
     * @see org.hl7.fhir.r4b.model.ValueSet#hasCompose()
     * @see org.hl7.fhir.r4b.model.ValueSet#getCompose()
     * @see org.hl7.fhir.r5.model.ValueSet#hasCompose()
     * @see org.hl7.fhir.r5.model.ValueSet#getCompose()
     */
    Optional<IValueSetComposeComponentAccessor> getCompose();
}
