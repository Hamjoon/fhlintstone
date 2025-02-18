package the.name.space.fhlintstone.accessors.structuredefinition;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class StructureDefinitionDifferentialComponentAccessorR4Test {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(StructureDefinitionDifferentialComponentAccessorR4.class)
			.withIgnoredFields("elementSupplier")
			.withPrefabValues(StructureDefinitionDifferentialComponent.class,
					mock(StructureDefinitionDifferentialComponent.class, "StructureDefinitionDifferentialComponent 1"),
					mock(StructureDefinitionDifferentialComponent.class, "StructureDefinitionDifferentialComponent 2"))
			.verify();
	}
}
