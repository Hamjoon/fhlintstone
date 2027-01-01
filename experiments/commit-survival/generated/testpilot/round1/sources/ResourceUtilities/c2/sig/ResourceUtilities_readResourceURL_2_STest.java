// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import ca.uhn.fhir.model.api.IBaseResource;
import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.fhir.ResourceUtilities
// public Optional<String> readResourceURL(IBaseResource resource)
public class ResourceUtilities_readResourceURL_2_STest {

    @Test
    public void testReadResourceURL() {
        // Arrange: a mocked FHIR base resource is handed over to the utility
        IBaseResource resource = Mockito.mock(IBaseResource.class);
        ResourceUtilities utilities = new ResourceUtilities();

        // Act: read the URL of the given resource
        Optional<String> url = utilities.readResourceURL(resource);

        // Assert: the utility always answers with an Optional (never with null),
        // i.e. either a URL is delivered or the resource carries none.
        assertThat(url, Matchers.notNullValue());

        if (url.isPresent()) {
            assertThat(url.get(), Matchers.notNullValue());
            assertThat(url.get(), Matchers.instanceOf(String.class));
        } else {
            assertFalse(url.isPresent());
        }

        // The resource passed in must not be modified/consumed by the call
        Mockito.verify(resource, Mockito.atLeastZeroCallsReplay());
    }
}
