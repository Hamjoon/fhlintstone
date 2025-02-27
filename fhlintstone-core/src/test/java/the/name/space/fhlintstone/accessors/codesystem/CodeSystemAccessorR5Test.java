package the.name.space.fhlintstone.accessors.codesystem;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class CodeSystemAccessorR5Test {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(CodeSystemAccessorR5.class)
			.withIgnoredFields("logger", "conceptSupplier")
			.withPrefabValues(CodeSystem.class, mock(CodeSystem.class, "CodeSystem 1"),
					mock(CodeSystem.class, "CodeSystem 2"))
			.verify();
	}
}
