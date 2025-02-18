package the.name.space.fhlintstone.accessors.valueset;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class ConceptSetFilterComponentAccessorR5Test {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(ConceptSetFilterComponentAccessorR5.class)
			.withPrefabValues(ConceptSetFilterComponent.class,
					mock(ConceptSetFilterComponent.class, "ConceptSetFilterComponent 1"),
					mock(ConceptSetFilterComponent.class, "ConceptSetFilterComponent 2"))
			.verify();
	}
}
