package the.name.space.fhlintstone.accessors.codesystem;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class ConceptDefinitionComponentAccessorR4Test {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(ConceptDefinitionComponentAccessorR4.class)
			.withPrefabValues(ConceptDefinitionComponent.class,
					mock(ConceptDefinitionComponent.class, "ConceptDefinitionComponent 1"),
					mock(ConceptDefinitionComponent.class, "ConceptDefinitionComponent 2"))
			.verify();
	}
}
