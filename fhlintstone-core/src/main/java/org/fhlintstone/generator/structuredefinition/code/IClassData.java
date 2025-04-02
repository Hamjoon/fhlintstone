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
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import java.util.Optional;
import org.fhlintstone.fhir.ClassAnnotation;
import org.fhlintstone.generator.structuredefinition.IStructureDefinitionGenerator;

/**
 * The information transferred from the {@link IStructureDefinitionGenerator} to
 * the {@link ICodeEmitter}.
 */
public interface IClassData {

    /**
     * @return the path to write the class to
     */
    String getOutputPath();

    /**
     * @return the name of the generated class
     */
    ClassName getClassName();

    /**
     * @return the type the class is derived from
     */
    TypeName getSuperclassName();

    /**
     * @return <code>true</code> if an abstract class should be generated
     */
    boolean isAbstractClasss();

    /**
     * @return the name of the FHIR StructureDefinition
     */
    String getStructureDefinitionName();

    /**
     * @return the URL of the FHIR StructureDefinition
     */
    String getStructureDefinitionURL();

    /**
     * @return the description of the StructureDefinition
     */
    Optional<String> getDescription();

    /**
     * @return the class annotation mode
     * @see ClassAnnotation
     */
    Optional<ClassAnnotation> getClassAnnotation();

    /**
     * @return the list of attributes
     */
    ImmutableList<IClassAttribute> getAttributes();
}
