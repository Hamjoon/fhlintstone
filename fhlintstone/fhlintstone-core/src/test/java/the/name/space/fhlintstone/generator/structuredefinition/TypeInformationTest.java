package the.name.space.fhlintstone.generator.structuredefinition;

import org.junit.jupiter.api.Test;

import com.palantir.javapoet.TypeName;

import nl.jqno.equalsverifier.EqualsVerifier;

class TypeInformationTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(TypeInformation.class)
			.withPrefabValues(TypeName.class, TypeName.CHAR, TypeName.INT)
			.verify();
	}
}
