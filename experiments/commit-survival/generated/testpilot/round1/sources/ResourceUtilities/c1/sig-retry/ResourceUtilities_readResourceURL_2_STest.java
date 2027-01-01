// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;

import ca.uhn.fhir.context.FhirContext;

// de.fhlintstone.fhir.ResourceUtilities
// public Optional<String> readResourceURL(IBaseResource resource)
public class ResourceUtilities_readResourceURL_2_STest {

    @Test
    public void testReadResourceURL() throws UnsupportedFHIRVersionException {
        // A resource that carries no "url" element at all.
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.fhirType()).thenReturn("Patient");

        // FIX: a bare mock reports no FHIR version, so ResourceUtilities aborted with
        // "No FHIR version reported for resource" before it could even look for a url.
        // The mocked resource therefore has to state which FHIR version it belongs to.
        Mockito.when(resource.getStructureFhirVersionEnum())
               .thenReturn(FhirContext.VersionEnum.R4);

        ResourceUtilities utilities = new ResourceUtilities();

        Optional<String> url = utilities.readResourceURL(resource);

        // The contract is an Optional: it must never be null ...
        assertNotNull("readResourceURL() must always return an Optional, never null", url);

        // ... and for a resource without a url it must report "nothing read".
        assertThat("A resource without a url element must result in an empty Optional",
                url, Matchers.equalTo(Optional.<String>empty()));
    }
}
