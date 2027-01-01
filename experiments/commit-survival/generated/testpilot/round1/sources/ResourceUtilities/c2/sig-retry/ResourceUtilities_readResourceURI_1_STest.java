// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.instance.model.api.IBaseResource;

// de.fhlintstone.fhir.ResourceUtilities
// public ResourceURIContents readResourceURI(IBaseResource resource)
public class ResourceUtilities_readResourceURI_1_STest {

    @Test
    public void testReadResourceURI() throws UnsupportedFHIRVersionException {
        // Arrange: a stand-in resource that the utility is asked to inspect
        ResourceUtilities utilities = new ResourceUtilities();
        IBaseResource resource = Mockito.mock(IBaseResource.class);

        // Act
        ResourceUtilities.ResourceURIContents contents = utilities.readResourceURI(resource);

        // Assert: the URI information of the given resource is handed back
        // (a result object is produced instead of failing on the passed resource)
        assertThat("readResourceURI() must return the URI contents of the given resource",
                contents, Matchers.notNullValue());

        // Reading the very same resource again must yield the same result
        ResourceUtilities.ResourceURIContents contentsAgain = utilities.readResourceURI(resource);
        assertThat("repeated calls must deliver the same URI contents",
                contentsAgain, Matchers.sameInstance(contents));
    }
}
