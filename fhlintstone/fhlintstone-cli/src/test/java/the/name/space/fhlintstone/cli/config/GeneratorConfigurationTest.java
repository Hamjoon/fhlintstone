package the.name.space.fhlintstone.cli.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ca.uhn.fhir.context.FhirVersionEnum;

class GeneratorConfigurationTest {

	@ParameterizedTest
	@EnumSource(FhirVersionEnum.class)
	void test_FhirVersion(FhirVersionEnum theVersion) {
		final var configIn = new GeneratorConfiguration();
		configIn.setFhirVersion(theVersion);
		final var configOut = configIn.toProcessorConfiguration();
		assertEquals(theVersion, configOut.getFhirVersion());
	}

}
