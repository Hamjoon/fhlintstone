package the.name.space.fhlintstone.process.config;

import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class StructureDefinitionClassConfigurationTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier.forClass(StructureDefinitionClassConfiguration.class).verify();
	}
}
