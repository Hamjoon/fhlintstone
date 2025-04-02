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
package org.fhlintstone.generator.structuredefinition;

/*-
 * #%L
 * Fhlintstone FHIR implementation generator
 * %%
 * Copyright (C) 2025 Fhlintstone authors and contributors
 * %%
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
 * #L%
 */

import org.fhlintstone.generator.GeneratorException;
import org.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import org.fhlintstone.process.config.ProcessConfiguration;

/**
 * Interface of the generator that creates a Java class to represent a FHIR
 * StructureDefinition.
 */
public interface IStructureDefinitionGenerator {

    /**
     * Generates the source code to represent a StructureDefinition.
     *
     * @param globalConfiguration the overall configuration
     * @param typeInformation     collected information about the type to generate
     * @throws GeneratorException in case of errors
     */
    void generate(ProcessConfiguration globalConfiguration, ITypeInformation typeInformation) throws GeneratorException;
}
