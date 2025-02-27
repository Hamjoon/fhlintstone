package the.name.space.fhlintstone.accessors.valueset;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class ValueSetComposeComponentAccessorR4Test {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(ValueSetComposeComponentAccessorR4.class)
			.withIgnoredFields("logger", "includeSupplier", "excludeSupplier")
			.withPrefabValues(ValueSetComposeComponent.class,
					mock(ValueSetComposeComponent.class, "ValueSetComposeComponent 1"),
					mock(ValueSetComposeComponent.class, "ValueSetComposeComponent 2"))
			.verify();
	}
}
