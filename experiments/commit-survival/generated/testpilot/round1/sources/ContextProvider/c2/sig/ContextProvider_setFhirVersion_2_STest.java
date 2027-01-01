// Use this package and copy the imports your test needs.
package de.fhlintstone.process;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.process.ContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.process.ContextProvider
// public void setFhirVersion(FhirVersionEnum fhirVersion) throws IllegalStateException
public class ContextProvider_setFhirVersion_2_STest {

    @Test
    public void testSetFhirVersion() {
        // arrange: a fresh provider plus the first supported FHIR version
        ContextProvider contextProvider = new ContextProvider();
        FhirVersionEnum[] supportedVersions = FhirVersionEnum.values();
        assertTrue("FhirVersionEnum must provide at least one version", supportedVersions.length > 0);
        FhirVersionEnum fhirVersion = supportedVersions[0];

        // act: setting the FHIR version must not fail for a valid value
        contextProvider.setFhirVersion(fhirVersion);

        // assert: the provider now hands out exactly the version that was set
        assertThat("the FHIR version should have been stored",
                contextProvider.getFhirVersion(), Matchers.is(fhirVersion));

        // setting the very same version again stays consistent
        contextProvider.setFhirVersion(fhirVersion);
        assertThat("re-setting the same FHIR version must stay consistent",
                contextProvider.getFhirVersion(), Matchers.is(fhirVersion));
    }
}
