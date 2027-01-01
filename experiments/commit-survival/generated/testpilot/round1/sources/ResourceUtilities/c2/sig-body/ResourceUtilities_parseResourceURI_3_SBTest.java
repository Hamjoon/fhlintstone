// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.ResourceUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceUtilities_parseResourceURI_3_SBTest {

    @Test
    public void testParseResourceURI() {
        final ResourceUtilities utilities = new ResourceUtilities();

        // A URI containing characters that are not allowed in a URI (a blank)
        // cannot be parsed by java.net.URI, therefore the implementation is
        // expected to translate the URISyntaxException into an
        // IllegalArgumentException carrying a descriptive message.
        final String malformedResourceURI = "Patient/123 not a valid uri|4.0.1";

        try {
            utilities.parseResourceURI(malformedResourceURI);
            fail("Expected an IllegalArgumentException for the malformed resource URI: " + malformedResourceURI);
        } catch (final IllegalArgumentException e) {
            assertTrue(
                    "Unexpected exception message: " + e.getMessage(),
                    String.valueOf(e.getMessage()).contains("Malformed resource URI"));
        }
    }
}
