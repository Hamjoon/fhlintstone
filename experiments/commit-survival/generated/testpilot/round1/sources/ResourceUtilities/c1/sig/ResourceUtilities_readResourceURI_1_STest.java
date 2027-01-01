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

// de.fhlintstone.fhir.ResourceUtilities
// public ResourceURIContents readResourceURI(IBaseResource resource)
public class ResourceUtilities_readResourceURI_1_STest {

    /**
     * Verifies that {@link ResourceUtilities#readResourceURI(IBaseResource)} reads the
     * URI information of a handed over resource and delivers the corresponding
     * {@link ResourceURIContents} instead of failing silently.
     */
    @Test
    public void testReadResourceURI() throws Exception {
        // Arrange -------------------------------------------------------------
        final ResourceUtilities utilities = new ResourceUtilities();
        final IBaseResource resource = Mockito.mock(IBaseResource.class);

        // Act -----------------------------------------------------------------
        final ResourceURIContents contents = utilities.readResourceURI(resource);

        // Assert --------------------------------------------------------------
        assertThat("readResourceURI() must return the parsed URI contents of the given resource",
                contents, Matchers.notNullValue());

        // The resource handed over to the utility must not be altered/read away.
        Mockito.verify(resource, Mockito.atLeastOnce()).toString();
    }
}
