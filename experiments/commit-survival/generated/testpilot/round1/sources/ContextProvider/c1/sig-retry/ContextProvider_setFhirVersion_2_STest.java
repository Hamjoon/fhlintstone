// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.ContextProvider;
import ca.uhn.fhir.context.FhirVersionEnum;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.process.ContextProvider
// public void setFhirVersion(FhirVersionEnum fhirVersion) throws IllegalStateException
public class ContextProvider_setFhirVersion_2_STest {

    @Test
    public void testSetFhirVersion() throws Exception {
        // arrange
        ContextProvider contextProvider = new ContextProvider();
        FhirVersionEnum fhirVersion = FhirVersionEnum.values()[0];

        // act
        contextProvider.setFhirVersion(fhirVersion);

        // assert
        assertNotNull("The context provider must be available after setting the FHIR version", contextProvider);
        assertThat("The FHIR version stored in the context provider must equal the version that was set",
                contextProvider.getFhirVersion(), Matchers.is(fhirVersion));

        // setting the very same version again must stay consistent
        contextProvider.setFhirVersion(fhirVersion);
        assertThat("Repeatedly setting the same FHIR version must keep the stored version unchanged",
                contextProvider.getFhirVersion(), Matchers.is(fhirVersion));
    }
}
