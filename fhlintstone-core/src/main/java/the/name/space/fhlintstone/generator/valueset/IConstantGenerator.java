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

import com.google.common.collect.ImmutableList;

import the.name.space.fhlintstone.accessors.valueset.IValueSetAccessor;
import the.name.space.fhlintstone.generator.GeneratorException;

/**
 * Component of the {@link IValueSetGenerator} that determines which constants
 * to generate
 */
public interface IConstantGenerator {

	/**
	 * Generates the list of {@link EnumConstant} used by the
	 * {@link IValueSetGenerator}
	 *
	 * @param valueSetAccessor
	 * @return the list of constants
	 * @throws GeneratorException
	 */
	ImmutableList<EnumConstant> generateEnumConstants(IValueSetAccessor valueSetAccessor)
			throws GeneratorException;

}
