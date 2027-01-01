// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

// /**
//      * Reads the URI and version information of a resource.
//      *
//      * @param resource the {@link IBaseResource} to examine
//      * @return a {@link IResourceUtilities.ResourceURIContents} object containing
//      *         the URI and version information, if present
//      */
// de.fhlintstone.fhir.ResourceUtilities
// public ResourceURIContents readResourceURI(IBaseResource resource)

import de.fhlintstone.fhir.ResourceUtilities;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ResourceUtilities_readResourceURI_1_SDTest {

    @Test
    public void testReadResourceURI() throws Exception {
        // Build a stand-in for a FHIR resource that carries identification information.
        // Note: IBaseResource does not declare getId()/getIdBase()/getResourceType()
        // in this class path, so those accessors must not be stubbed here.
        // Deep stubs make sure that any accessor the implementation reaches for
        // yields a usable (non crashing) value instead of a bare null.
        IBaseResource resource = Mockito.mock(IBaseResource.class, Mockito.RETURNS_DEEP_STUBS);

        ResourceUtilities utilities = new ResourceUtilities();

        // Exercise the method under test.
        IResourceUtilities.ResourceURIContents contents = utilities.readResourceURI(resource);

        // The method must always hand back a result object (URI/version may be empty,
        // but the container itself is never null).
        assertThat("readResourceURI() must return a ResourceURIContents object",
                contents, Matchers.notNullValue());
    }
}
