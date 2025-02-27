package the.name.space.fhlintstone.generator.valueset;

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

import com.palantir.javapoet.TypeName;

import the.name.space.fhlintstone.generator.GeneratorException;
import the.name.space.fhlintstone.process.config.ProcessConfiguration;
import the.name.space.fhlintstone.process.config.ValueSetEnumConfiguration;

/**
 * Interface of the generator that creates a Java enum to represent a FHIR
 * ValueSet.
 */
public interface IValueSetGenerator {

	/**
	 * Generates the source code to represent a ValueSet.
	 *
	 * @param globalConfiguration       the overall configuration
	 * @param valueSetEnumConfiguration the configuration of the enum to generate
	 * @return the name of the generated type
	 * @throws GeneratorException in case of errors
	 */
	TypeName generate(ProcessConfiguration globalConfiguration, ValueSetEnumConfiguration valueSetEnumConfiguration)
			throws GeneratorException;

}
