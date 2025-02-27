package the.name.space.fhlintstone.accessors.structuredefinition;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class ElementDefinitionAccessorR5Test {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(ElementDefinitionAccessorR5.class)
			.withPrefabValues(ElementDefinition.class, mock(ElementDefinition.class, "ElementDefinition 1"),
					mock(ElementDefinition.class, "ElementDefinition 2"))
			.verify();
	}
}
