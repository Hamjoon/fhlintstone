package the.name.space.fhlintstone.accessors.extension;

import static org.mockito.Mockito.mock;

import org.hl7.fhir.r5.model.Extension;
import org.junit.jupiter.api.Test;

import nl.jqno.equalsverifier.EqualsVerifier;

class ExtensionAccessorR5Test {

	@Test
	void test_EqualsContract() {
		EqualsVerifier
			.forClass(ExtensionAccessorR5.class)
			.withPrefabValues(Extension.class, mock(Extension.class, "Extension 1"),
					mock(Extension.class, "Extension 2"))
			.verify();
	}
}
