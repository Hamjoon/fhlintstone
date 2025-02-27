package the.name.space.fhlintstone.generator.valueset;

import org.junit.jupiter.api.Test;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;

import nl.jqno.equalsverifier.EqualsVerifier;

class EnumDataTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(EnumData.class)
			.withPrefabValues(ClassName.class, ClassName.get("pkg1", "Class1"), ClassName.get("pkg2", "Class2"))
			.withPrefabValues(TypeName.class, TypeName.CHAR, TypeName.INT)
			.verify();
	}
}
