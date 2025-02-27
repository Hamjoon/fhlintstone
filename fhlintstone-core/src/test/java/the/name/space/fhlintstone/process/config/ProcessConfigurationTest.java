package the.name.space.fhlintstone.process.config;

import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class ProcessConfigurationTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier.forClass(ProcessConfiguration.class).verify();
	}
}
