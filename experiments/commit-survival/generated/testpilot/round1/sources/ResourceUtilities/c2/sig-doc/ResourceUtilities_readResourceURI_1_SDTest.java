// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import ca.uhn.fhir.model.api.IBaseResource;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ResourceUtilities_readResourceURI_1_SDTest {

    @Test
    public void testReadResourceURI() {
        // A resource that carries no explicit URI/version information must still be
        // handled gracefully - the utility is expected to hand back a result object
        // instead of blowing up (or throwing an UnsupportedFHIRVersionException).
        IBaseResource resource = Mockito.mock(IBaseResource.class, Mockito.RETURNS_DEEP_STUBS);

        ResourceUtilities utilities = new ResourceUtilities();

        ResourceUtilities.ResourceURIContents contents = utilities.readResourceURI(resource);

        // The contract of readResourceURI(IBaseResource) is to always deliver a
        // ResourceURIContents holder describing the URI/version of the examined resource.
        assertNotNull("readResourceURI() must never return null", contents);
        assertThat(contents, Matchers.notNullValue());
        assertThat(contents, Matchers.instanceOf(ResourceUtilities.ResourceURIContents.class));
    }
}
