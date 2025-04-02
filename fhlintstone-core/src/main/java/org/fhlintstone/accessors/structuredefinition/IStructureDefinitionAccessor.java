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
package org.fhlintstone.accessors.structuredefinition;

import com.google.common.collect.ImmutableList;
import java.util.Optional;
import org.fhlintstone.accessors.extension.IExtensionAccessor;

/**
 * Release-independent wrapper for a FHIR StructureDefinition. This interface
 * and the corresponding implementations are used to make as much of the rest of
 * the core library release-independent, i.e. shield it from the various HAPI
 * FHIR release package differences.
 */
public interface IStructureDefinitionAccessor {

    /**
     * @return the name of the StructureDefinition, if set
     * @see org.hl7.fhir.r4.model.StructureDefinition#hasName()
     * @see org.hl7.fhir.r4.model.StructureDefinition#getName()
     */
    Optional<String> getName();

    /**
     * @return the URL of the StructureDefinition, if set
     * @see org.hl7.fhir.r4.model.StructureDefinition#hasUrl()
     * @see org.hl7.fhir.r4.model.StructureDefinition#getUrl()
     */
    Optional<String> getUrl();

    /**
     * @return the description of the StructureDefinition, if set
     * @see org.hl7.fhir.r4.model.StructureDefinition#hasDescription()
     * @see org.hl7.fhir.r4.model.StructureDefinition#getDescription()
     */
    Optional<String> getDescription();

    /**
     * @return the type of the StructureDefinition, if set
     * @see org.hl7.fhir.r4.model.StructureDefinition#hasType()
     * @see org.hl7.fhir.r4.model.StructureDefinition#getType()
     */
    Optional<String> getType();

    /**
     * @return the baseDefinition of the StructureDefinition, if set
     * @see org.hl7.fhir.r4.model.StructureDefinition#hasBaseDefinition()
     * @see org.hl7.fhir.r4.model.StructureDefinition#getBaseDefinition()
     */
    Optional<String> getBaseDefinition();

    /**
     * @return the snapshot structure of the StructureDefinition, if set
     * @see org.hl7.fhir.r4.model.StructureDefinition#hasSnapshot()
     * @see org.hl7.fhir.r4.model.StructureDefinition#getSnapshot()
     */
    Optional<IStructureDefinitionSnapshotComponentAccessor> getSnapshot();

    /**
     * @return the differential structure of the StructureDefinition, if set
     * @see org.hl7.fhir.r4.model.StructureDefinition#hasDifferential()
     * @see org.hl7.fhir.r4.model.StructureDefinition#getDifferential()
     */
    Optional<IStructureDefinitionDifferentialComponentAccessor> getDifferential();

    /**
     * @return the Extensions of the StructureDefinition, if any
     * @see org.hl7.fhir.r4.model.StructureDefinition#hasExtension()
     * @see org.hl7.fhir.r4.model.StructureDefinition#getExtension()
     */
    ImmutableList<IExtensionAccessor> getExtensions();

    /**
     * @return the Modifier Extensions of the StructureDefinition, if any
     * @see org.hl7.fhir.r4.model.StructureDefinition#hasModifierExtension()
     * @see org.hl7.fhir.r4.model.StructureDefinition#getModifierExtension()
     */
    ImmutableList<IExtensionAccessor> getModifierExtensions();
}
