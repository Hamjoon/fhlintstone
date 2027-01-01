// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.ResourceUtilities;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;

/**
 * Tests for {@link ResourceUtilities#parseResourceURI(String)}.
 */
public class ResourceUtilities_parseResourceURI_3_STest {

    @Test
    public void testParseResourceURI() {
        ResourceUtilities utilities = new ResourceUtilities();

        // A typical FHIR REST URI: server + base + resource type + resource id (+ version id).
        String resourceURI = "http://hapi.fhir.org/baseR4/Patient/1234/_history/1";

        // The result is kept as Object so that the test only relies on the documented
        // contract of parseResourceURI(String): a valid resource URI is parsed and
        // delivered as a ResourceURIContents instance (never null).
        Object contents = utilities.parseResourceURI(resourceURI);

        assertNotNull("parseResourceURI() has to deliver the parsed contents of a valid resource URI",
                contents);
    }
}
