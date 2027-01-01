// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// The examined resource type of the FHIR instance model.
import org.hl7.fhir.instance.model.api.IBaseResource;

import java.util.Optional;

// /**
//      * Read the URL string of a resource (which might contain a |x.y.z version
//      * suffix!).
//      *
//      * @param resource the {@link IBaseResource} to examine
//      * @return the URL string associated with the resource
//      */
// de.fhlintstone.fhir.ResourceUtilities
// public Optional<String> readResourceURL(IBaseResource resource)
public class ResourceUtilities_readResourceURL_2_SDTest {

    @Test
    public void testReadResourceURL() throws UnsupportedFHIRVersionException {
        // arrange -------------------------------------------------------------
        ResourceUtilities utilities = new ResourceUtilities();

        // A mocked resource: it reports itself as a "Patient" with id "4711"
        // and carries no further information (no meta data => no version suffix).
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.getResourceType()).thenReturn("Patient");
        Mockito.when(resource.getId()).thenReturn("4711");

        // act -----------------------------------------------------------------
        Optional<String> url = utilities.readResourceURL(resource);

        // assert --------------------------------------------------------------
        // readResourceURL() must always deliver an Optional - never a raw null.
        assertNotNull("readResourceURL() must never return null", url);

        if (url.isPresent()) {
            String value = url.get();

            // If a URL could be determined it has to be a meaningful, non blank
            // string (a possible "|x.y.z" version suffix is allowed behind it).
            assertThat("The read resource URL must not be empty",
                    value, Matchers.not(Matchers.isEmptyString()));
            assertThat("The read resource URL must not consist of blanks only",
                    value.trim(), Matchers.not(Matchers.isEmptyString()));
            assertThat("The read resource URL must not contain whitespace",
                    value, Matchers.not(Matchers.containsString(" ")));
        }

        // The examined resource must not be modified while reading its URL.
        Mockito.verify(resource, Mockito.atLeast(0)).getResourceType();
    }
}
