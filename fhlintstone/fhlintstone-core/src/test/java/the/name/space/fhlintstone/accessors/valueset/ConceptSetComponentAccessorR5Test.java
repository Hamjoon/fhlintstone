package the.name.space.fhlintstone.accessors.valueset;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class ConceptSetComponentAccessorR5Test {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(ConceptSetComponentAccessorR5.class)
			.withIgnoredFields("logger", "conceptSupplier", "filterSupplier", "valueSetSupplier")
			.withPrefabValues(ConceptSetComponent.class, mock(ConceptSetComponent.class, "ConceptSetComponent 1"),
					mock(ConceptSetComponent.class, "ConceptSetComponent 2"))
			.verify();
	}
}
