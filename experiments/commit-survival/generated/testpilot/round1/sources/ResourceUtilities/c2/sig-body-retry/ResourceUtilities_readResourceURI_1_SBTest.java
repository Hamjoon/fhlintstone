// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        // A plain mock stands in for a resource that carries no readable URL information,
        // so every accessor used while looking up the resource URL simply yields nothing.
        IBaseResource resource = Mockito.mock(IBaseResource.class);

        ResourceUtilities utilities = new ResourceUtilities();

        // Exercise the method under test.
        // ResourceURIContents is a nested type of ResourceUtilities, so it has to be
        // referenced through its declaring outer class.
        ResourceUtilities.ResourceURIContents contents = utilities.readResourceURI(resource);

        // The method must never return null: either a parsed URI or an empty result.
        assertNotNull("readResourceURI must always deliver a ResourceURIContents", contents);
        assertThat(contents, Matchers.notNullValue());
    }
}
