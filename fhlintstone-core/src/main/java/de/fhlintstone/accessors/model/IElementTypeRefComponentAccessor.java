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

import com.google.common.collect.ImmutableList;
import java.util.Optional;

/**
 * Release-independent wrapper for a FHIR ElementDefinition.type instance.
 *
 * This interface and the corresponding implementations are used to make as much
 * of the rest of the core library release-independent, i.e. shield it from the
 * various HAPI FHIR release package differences.
 *
 * @see org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent
 * @see org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent
 * @see org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent
 */
public interface IElementTypeRefComponentAccessor extends IElementAccessor {

    /**
     * Returns the type code of the ElementDefinition type reference, if set.
     *
     * @return the type code of the ElementDefinition type reference, if set
     * @see org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent#hasCode()
     * @see org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent#getCode()
     * @see org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent#hasCode()
     * @see org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent#getCode()
     * @see org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent#hasCode()
     * @see org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent#getCode()
     */
    Optional<String> getCode();

    /**
     * Returns the profiles of the ElementDefinition type reference, if set.
     *
     * @return the profiles of the ElementDefinition type reference, if set
     * @see org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent#hasProfile()
     * @see org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent#getProfile()
     * @see org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent#hasProfile()
     * @see org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent#getProfile()
     * @see org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent#hasProfile()
     * @see org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent#getProfile()
     */
    ImmutableList<ICanonicalTypeAccessor> getProfile();
}
