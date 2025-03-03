package the.name.space.fhlintstone.generator.structuredefinition.code;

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

import org.junit.jupiter.api.Test;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;

import nl.jqno.equalsverifier.EqualsVerifier;
import the.name.space.fhlintstone.generator.structuredefinition.code.ClassAttribute;

class ClassAttributeTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(ClassAttribute.class)
			.withPrefabValues(TypeName.class, TypeName.BOOLEAN, TypeName.BYTE)
			.withPrefabValues(ClassName.class, ClassName.get("foo", "Bar"), ClassName.get("boo", "Far"))
			.verify();
	}
}
