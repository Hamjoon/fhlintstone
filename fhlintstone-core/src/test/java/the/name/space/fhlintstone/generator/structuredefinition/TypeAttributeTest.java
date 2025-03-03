package the.name.space.fhlintstone.generator.structuredefinition;

import org.junit.jupiter.api.Test;

import com.palantir.javapoet.TypeName;

import nl.jqno.equalsverifier.EqualsVerifier;

class TypeAttributeTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(TypeAttribute.class)
			.withPrefabValues(TypeName.class, TypeName.BOOLEAN, TypeName.BYTE)
			.verify();
	}
}
