// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import ca.uhn.fhir.model.api.base.IBaseResource;
import de.fhlintstone.fhir.ResourceUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertNotNull;

// de.fhlintstone.fhir.ResourceUtilities
// public ResourceURIContents readResourceURI(IBaseResource resource)
// @Override
//     public ResourceURIContents readResourceURI(IBaseResource resource) {
//         logger.entry(resource);
//         final var resourceURL = readResourceURL(resource);
//         if (resourceURL.isPresent()) {
//             return logger.exit(parseResourceURI(resourceURL.get()));
//         } else {
//             return logger.exit(new ResourceURIContents(Optional.empty(), Optional.empty()));
//         }
//     }
public class ResourceUtilities_readResourceURI_1_SBTest {

    @Test
    public void testReadResourceURI() {
        // given: a resource that carries no URI information at all
        final ResourceUtilities utilities = new ResourceUtilities();
        final IBaseResource resource = Mockito.mock(IBaseResource.class);

        // when: the URI contents of that resource are read
        final var contents = utilities.readResourceURI(resource);

        // then: a result object is handed back (never null), even if the
        //       resource does not provide any URI to parse
        assertNotNull("readResourceURI() must always return a result object", contents);
    }
}
