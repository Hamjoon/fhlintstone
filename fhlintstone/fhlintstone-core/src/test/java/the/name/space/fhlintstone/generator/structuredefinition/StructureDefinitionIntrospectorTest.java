package the.name.space.fhlintstone.generator.structuredefinition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Patient.PatientCommunicationComponent;
import org.junit.jupiter.api.Test;

import com.palantir.javapoet.ClassName;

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
