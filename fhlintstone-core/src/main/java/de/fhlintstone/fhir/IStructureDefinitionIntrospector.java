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
package de.fhlintstone.fhir;

import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import java.util.Optional;

/**
 * Provides several complex operations to gather information on FHIR
 * StructureDefinitions.
 */
public interface IStructureDefinitionIntrospector {

    /**
     * Determines the {@link ExtensionType} of a StructureDefinition.
     *
     * @param accessor
     * @return the {@link ExtensionType} of the StructureDefinition
     * @throws GeneratorException
     */
    ExtensionType getExtensionType(IStructureDefinitionAccessor accessor) throws GeneratorException;

    /**
     * Determines the {@link ClassAnnotation} from an existing framework type.
     *
     * @param frameworkType the type to examine
     * @return the {@link ClassAnnotation}, if any
     */
    Optional<ClassAnnotation> getClassAnnotationForFrameworkType(TypeName frameworkType);

    /**
     * Determines the {@link ClassAnnotation} used for a FHIR StructureDefinition.
     *
     * @param structureDefinition the StructureDefinition to examine
     * @return the {@link ClassAnnotation}, if any
     * @throws GeneratorException
     */
    Optional<ClassAnnotation> getClassAnnotation(IStructureDefinitionAccessor structureDefinition)
            throws GeneratorException;

    /**
     * Determines whether the type of the element referred to will be derived from the HAPI PrimititveType.
     * This is used to implement the equality checks because certain methods are only available for PrimitiveTypes and Lists thereof.
     * Note that for this reason this method has to return false for multi-type attributes.
     * @param elementDefinition the element definition to examine
     * @return <code>true</code> if the type of the element will be derived from the HAPI PrimititveType
     * @throws GeneratorException
     * @see de.fhlintstone.accessors.implementations.IFrameworkTypeLocator#isDerivedFromPrimitiveType(TypeName)
     *
     * @deprecated until further refactoring. This method is temporarily replaced by
     * {@link de.fhlintstone.accessors.implementations.IFrameworkTypeLocator#isDerivedFromPrimitiveType(TypeName)}
     * as the current implementation isn't handling slices correctly.
     * @see <a href="https://codeberg.org/Fhlintstone/fhlintstone/issues/160">Deprecation issue</a>
     * @see <a href="https://codeberg.org/Fhlintstone/fhlintstone/pulls/164">Deprecation PR</a>
     */
    @Deprecated
    boolean isDerivedFromPrimitiveType(IElementDefinitionAccessor elementDefinition) throws GeneratorException;
}
