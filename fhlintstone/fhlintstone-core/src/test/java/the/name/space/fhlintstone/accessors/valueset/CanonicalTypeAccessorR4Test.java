package the.name.space.fhlintstone.accessors.valueset;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class CanonicalTypeAccessorR4Test {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(CanonicalTypeAccessorR4.class)
			.withPrefabValues(CanonicalType.class, mock(CanonicalType.class, "CanonicalType 1"),
					mock(CanonicalType.class, "CanonicalType 2"))
			.verify();
	}
}
