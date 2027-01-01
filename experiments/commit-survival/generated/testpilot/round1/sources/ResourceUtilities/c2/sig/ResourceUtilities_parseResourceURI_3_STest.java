// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.fhir.ResourceUtilities
// public ResourceURIContents parseResourceURI(String resourceURL)
public class ResourceUtilities_parseResourceURI_3_STest {

    @Test
    public void testParseResourceURI() throws Exception {
        ResourceUtilities utilities = new ResourceUtilities();

        // a fully qualified FHIR resource URI (server + base + resource type + id + history)
        String resourceURL = "http://hapi.fhir.org/baseR4/Patient/1234/_history/5678";

        // the result is kept as Object so that the test does not depend on the
        // visibility/nesting of the concrete return type
        Object contents = utilities.parseResourceURI(resourceURL);

        assertNotNull("parseResourceURI() must deliver a result for a valid resource URI", contents);
        assertEquals("parseResourceURI() must return a ResourceURIContents instance",
                "ResourceURIContents", contents.getClass().getSimpleName());

        // parsing the very same URI again has to work as well (no state left over)
        Object contentsAgain = utilities.parseResourceURI(resourceURL);
        assertNotNull("repeated parsing of the same resource URI must not fail", contentsAgain);
        assertEquals("repeated parsing must stay consistent",
                contents.getClass().getSimpleName(), contentsAgain.getClass().getSimpleName());
    }
}
