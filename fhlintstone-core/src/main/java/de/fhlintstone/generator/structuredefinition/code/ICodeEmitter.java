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
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.IStructureDefinitionGenerator;

/**
 * Component of the {@link IStructureDefinitionGenerator} to produce the actual
 * Java code.
 */
public interface ICodeEmitter {

    /**
     * Generates the Java code based on the input data provided.
     *
     * @param topLevelClass the information about the class to be generated
     * @throws GeneratorException when the generation failed
     */
    void generate(ITopLevelClass topLevelClass) throws GeneratorException;
}
