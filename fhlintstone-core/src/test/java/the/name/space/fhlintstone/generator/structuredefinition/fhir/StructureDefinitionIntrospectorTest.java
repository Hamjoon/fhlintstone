package the.name.space.fhlintstone.generator.structuredefinition.fhir;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Patient.PatientCommunicationComponent;
import org.junit.jupiter.api.Test;

import com.palantir.javapoet.ClassName;

import the.name.space.fhlintstone.generator.structuredefinition.code.ClassAnnotation;
import the.name.space.fhlintstone.generator.structuredefinition.fhir.StructureDefinitionIntrospector;

class StructureDefinitionIntrospectorTest {

	// TODO add test for getExtensionType

	@Test
	void test_determineClassAnnotationForFrameworkType_ForResource() {
		final var introspector = new StructureDefinitionIntrospector();
		final var annotation = introspector.getClassAnnotationForFrameworkType(ClassName.get(Patient.class));
		assertEquals(ClassAnnotation.RESOURCE, annotation.orElseThrow());
	}

	@Test
	void test_determineClassAnnotationForFrameworkType_ForDatatype() {
		final var introspector = new StructureDefinitionIntrospector();
		final var annotation = introspector.getClassAnnotationForFrameworkType(ClassName.get(Address.class));
		assertEquals(ClassAnnotation.DATATYPE, annotation.orElseThrow());
	}

	@Test
	void test_determineClassAnnotationForFrameworkType_ForBlock() {
		final var introspector = new StructureDefinitionIntrospector();
		final var annotation = introspector
			.getClassAnnotationForFrameworkType(ClassName.get(PatientCommunicationComponent.class));
		assertEquals(ClassAnnotation.BLOCK, annotation.orElseThrow());
	}

	@Test
	void test_determineClassAnnotationForFrameworkType_ForOtherType() {
		final var introspector = new StructureDefinitionIntrospector();
		final var annotation = introspector.getClassAnnotationForFrameworkType(ClassName.get(Base.class));
		assertTrue(annotation.isEmpty());
	}

}
