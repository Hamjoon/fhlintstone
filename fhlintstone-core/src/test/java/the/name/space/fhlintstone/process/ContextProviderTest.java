package the.name.space.fhlintstone.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ca.uhn.fhir.context.FhirVersionEnum;

class ContextProviderTest {

	@Test
	void test_ChangeVersionBeforeContextInstantiation() {
		final var provider = new ContextProvider();
		assertTrue(provider.getFhirVersion().isEmpty());
		provider.setFhirVersion(FhirVersionEnum.R4);
		assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().orElseThrow());
		provider.setFhirVersion(FhirVersionEnum.R5);
		assertEquals(FhirVersionEnum.R5, provider.getFhirVersion().orElseThrow());
	}

	@Test
	void test_PreventVersionChangeAfterContextInstantiation() {
		final var provider = new ContextProvider();
		provider.setFhirVersion(FhirVersionEnum.R4);
		final var parser = provider.newJsonParser();
		assertNotNull(parser);
		assertThrows(IllegalStateException.class, () -> {
			provider.setFhirVersion(FhirVersionEnum.R4B);
		});

	}

	@Test
	void test_PreventContextInstantiationWithoutVersion() {
		final var provider = new ContextProvider();
		assertThrows(IllegalStateException.class, provider::newJsonParser);
	}

}
