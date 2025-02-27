package the.name.space.fhlintstone.accessors.codesystem;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class ConceptDefinitionComponentAccessorR4BTest {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(ConceptDefinitionComponentAccessorR4B.class)
			.withPrefabValues(ConceptDefinitionComponent.class,
					mock(ConceptDefinitionComponent.class, "ConceptDefinitionComponent 1"),
					mock(ConceptDefinitionComponent.class, "ConceptDefinitionComponent 2"))
			.verify();
	}
}
