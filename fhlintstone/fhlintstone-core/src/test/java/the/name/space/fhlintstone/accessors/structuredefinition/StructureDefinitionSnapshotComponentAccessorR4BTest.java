package the.name.space.fhlintstone.accessors.structuredefinition;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class StructureDefinitionSnapshotComponentAccessorR4BTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(StructureDefinitionSnapshotComponentAccessorR4B.class)
			.withIgnoredFields("elementSupplier")
			.withPrefabValues(StructureDefinitionSnapshotComponent.class,
					mock(StructureDefinitionSnapshotComponent.class, "StructureDefinitionSnapshotComponent 1"),
					mock(StructureDefinitionSnapshotComponent.class, "StructureDefinitionSnapshotComponent 2"))
			.verify();
	}
}
