package the.name.space.fhlintstone.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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
	void test_ContextInstantiation() {
		final var provider = new ContextProvider();
		provider.setFhirVersion(FhirVersionEnum.R4);
		final var context = provider.get();
		assertEquals(FhirVersionEnum.R4, context.getVersion().getVersion());
	}

	@Test
	void test_ContextIsSingleton() {
		final var provider = new ContextProvider();
		provider.setFhirVersion(FhirVersionEnum.R5);
		final var context1 = provider.get();
		final var context2 = provider.get();
		assertSame(context1, context2);
	}

	@Test
	void test_PreventVersionChangeAfterContextInstantiation() {
		final var provider = new ContextProvider();
		provider.setFhirVersion(FhirVersionEnum.R4);
		final var context = provider.get();
		assertNotNull(context);
		assertThrows(IllegalStateException.class, () -> {
			provider.setFhirVersion(FhirVersionEnum.R4B);
		});

	}

	@Test
	void test_PreventContextInstantiationWithoutVersion() {
		final var provider = new ContextProvider();
		assertThrows(IllegalStateException.class, provider::get);
	}

}
