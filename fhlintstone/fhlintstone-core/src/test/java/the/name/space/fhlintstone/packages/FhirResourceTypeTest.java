package the.name.space.fhlintstone.packages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.Test;

class FhirResourceTypeTest {

	@Test
	void test_FromString_WithValidType() {
		assertEquals(FhirResourceType.VALUE_SET, FhirResourceType.fromString("ValueSet"));
	}

	@Test
	void test_FromString_WithInvalidType() {
		assertThrows(IllegalArgumentException.class, () -> {
			FhirResourceType.fromString("FooBar");
		});
	}

	@Test
	void test_FromResource_WithValidType() {
		final var resource = mock(IBaseResource.class);
		when(resource.fhirType()).thenReturn("StructureDefinition");
		assertEquals(FhirResourceType.STRUCTURE_DEFINITION, FhirResourceType.fromResource(resource));
	}

	@Test
	void test_FromResource_WithInalidType() {
		final var resource = mock(IBaseResource.class);
		when(resource.fhirType()).thenReturn("BooFar");
		assertThrows(IllegalArgumentException.class, () -> {
			FhirResourceType.fromResource(resource);
		});
	}

	@Test
	void test_FromResource_WithNoType() {
		final var resource = mock(IBaseResource.class);
		when(resource.fhirType()).thenReturn("");
		assertThrows(IllegalArgumentException.class, () -> {
			FhirResourceType.fromResource(resource);
		});
	}

	@Test
	void test_ToString() {
		assertEquals("CodeSystem", FhirResourceType.CODE_SYSTEM.toString());
	}

}
