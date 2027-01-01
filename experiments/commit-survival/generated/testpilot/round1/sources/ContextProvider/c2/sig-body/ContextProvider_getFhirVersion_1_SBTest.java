// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ca.uhn.fhir.model.api.FhirVersionEnum;
import de.fhlintstone.process.ContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Optional;

// de.fhlintstone.process.ContextProvider
// public Optional<FhirVersionEnum> getFhirVersion()
// @Override
//     public Optional<FhirVersionEnum> getFhirVersion() {
//         return this.fhirVersion;
//     }
public class ContextProvider_getFhirVersion_1_SBTest {

    @Test
    public void testGetFhirVersion() throws Exception {
        // Create an instance whose real (non-stubbed) methods are executed, so that
        // the production code of getFhirVersion() is really exercised.
        ContextProvider provider = Mockito.mock(ContextProvider.class, Mockito.CALLS_REAL_METHODS);

        // Inject the state that getFhirVersion() simply hands out again.
        Field fhirVersionField = ContextProvider.class.getDeclaredField("fhirVersion");
        fhirVersionField.setAccessible(true);

        // Case 1: a FHIR version is present -> it must be returned unchanged.
        Optional<FhirVersionEnum> expected = Optional.of(FhirVersionEnum.DSTU3);
        fhirVersionField.set(provider, expected);

        Optional<FhirVersionEnum> actual = provider.getFhirVersion();

        assertThat(actual, Matchers.notNullValue());
        assertThat(actual, Matchers.equalTo(expected));
        assertTrue("the returned Optional must carry a value", actual.isPresent());
        assertEquals(FhirVersionEnum.DSTU3, actual.get());

        // Case 2: no FHIR version available -> an empty Optional must be returned.
        fhirVersionField.set(provider, Optional.<FhirVersionEnum>empty());

        Optional<FhirVersionEnum> emptyResult = provider.getFhirVersion();

        assertThat(emptyResult, Matchers.notNullValue());
        assertThat(emptyResult, Matchers.equalTo(Optional.<FhirVersionEnum>empty()));
        assertFalse("the returned Optional must be empty", emptyResult.isPresent());
    }
}
