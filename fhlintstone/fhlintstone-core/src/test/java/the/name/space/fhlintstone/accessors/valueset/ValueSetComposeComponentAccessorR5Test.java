package the.name.space.fhlintstone.accessors.valueset;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class ValueSetComposeComponentAccessorR5Test {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(ValueSetComposeComponentAccessorR5.class)
			.withIgnoredFields("logger", "includeSupplier", "excludeSupplier")
			.withPrefabValues(ValueSetComposeComponent.class,
					mock(ValueSetComposeComponent.class, "ValueSetComposeComponent 1"),
					mock(ValueSetComposeComponent.class, "ValueSetComposeComponent 2"))
			.verify();
	}
}
