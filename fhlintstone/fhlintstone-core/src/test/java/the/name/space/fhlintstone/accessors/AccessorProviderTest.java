package the.name.space.fhlintstone.accessors;

import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class AccessorProviderTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier.forClass(AccessorProvider.class).withIgnoredFields("logger").verify();
	}

}
