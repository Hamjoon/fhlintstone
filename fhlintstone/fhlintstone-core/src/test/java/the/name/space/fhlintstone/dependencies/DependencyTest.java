package the.name.space.fhlintstone.dependencies;

import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class DependencyTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier.forClass(Dependency.class).verify();
	}
}
