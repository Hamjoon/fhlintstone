package the.name.space.fhlintstone.generator.valueset;

import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class EnumConstantTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier.forClass(EnumConstant.class).verify();
	}
}
