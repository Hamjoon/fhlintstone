package the.name.space.fhlintstone.process.config;

import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class PackageSourceConfigurationTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier.forClass(PackageSourceConfiguration.class).verify();
	}
}
