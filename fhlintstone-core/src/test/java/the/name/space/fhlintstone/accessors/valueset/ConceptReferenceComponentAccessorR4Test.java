package the.name.space.fhlintstone.accessors.valueset;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class ConceptReferenceComponentAccessorR4Test {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(ConceptReferenceComponentAccessorR4.class)
			.withPrefabValues(ConceptReferenceComponent.class,
					mock(ConceptReferenceComponent.class, "ConceptReferenceComponent 1"),
					mock(ConceptReferenceComponent.class, "ConceptReferenceComponent 2"))
			.verify();
	}
}
