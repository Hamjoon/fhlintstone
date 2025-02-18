package the.name.space.fhlintstone.dependencies;

import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;

import com.palantir.javapoet.TypeName;

import nl.jqno.equalsverifier.EqualsVerifier;

class NodeTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(Node.class)
			.withPrefabValues(TypeName.class, mock(TypeName.class, "TypeName 1"), mock(TypeName.class, "TypeName 2"))
			.verify();
	}
}
