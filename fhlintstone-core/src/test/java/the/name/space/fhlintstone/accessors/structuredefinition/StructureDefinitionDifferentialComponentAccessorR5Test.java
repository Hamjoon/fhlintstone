package the.name.space.fhlintstone.accessors.structuredefinition;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class StructureDefinitionDifferentialComponentAccessorR5Test {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(StructureDefinitionDifferentialComponentAccessorR5.class)
			.withPrefabValues(StructureDefinition.class, mock(StructureDefinition.class, "StructureDefinition 1"),
					mock(StructureDefinition.class, "StructureDefinition 2"))
			.verify();
	}
}
