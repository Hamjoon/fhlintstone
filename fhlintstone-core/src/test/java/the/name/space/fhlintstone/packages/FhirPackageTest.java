package the.name.space.fhlintstone.packages;

import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class FhirPackageTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier.forClass(FhirPackage.class).verify();
	}
}
