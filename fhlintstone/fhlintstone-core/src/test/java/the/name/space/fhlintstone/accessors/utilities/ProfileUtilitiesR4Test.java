package the.name.space.fhlintstone.accessors.utilities;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r4.context.SimpleWorkerContext;
import org.hl7.fhir.utilities.validation.ValidationMessage;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class ProfileUtilitiesR4Test {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(ProfileUtilitiesR4.class)
			.withIgnoredFields("logger")
			.withPrefabValues(SimpleWorkerContext.class, mock(SimpleWorkerContext.class, "SimpleWorkerContext 1"),
					mock(SimpleWorkerContext.class, "SimpleWorkerContext 2"))
			.withPrefabValues(ValidationMessage.class, mock(ValidationMessage.class, "ValidationMessage 1"),
					mock(ValidationMessage.class, "ValidationMessage 2"))
			.verify();
	}
}
