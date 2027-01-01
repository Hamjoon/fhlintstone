// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import java.net.URI;

import de.fhlintstone.fhir.ResourceUtilities;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.fhir.ResourceUtilities
// public URI determineURIFromTypeCode(String typeCode)
public class ResourceUtilities_determineURIFromTypeCode_4_STest {

    @Test
    public void testDetermineURIFromTypeCode() {
        ResourceUtilities resourceUtilities = new ResourceUtilities();

        final String typeCode = "Patient";

        URI uri = resourceUtilities.determineURIFromTypeCode(typeCode);

        // A URI must be determined for a known FHIR type code.
        assertNotNull("determineURIFromTypeCode(\"" + typeCode + "\") must not return null", uri);

        // The determined URI must actually contain something.
        assertTrue("The determined URI must not be empty", uri.toString().trim().length() > 0);

        // The determined URI must refer to the given type code.
        assertTrue("The determined URI must refer to the type code '" + typeCode + "' but was: " + uri,
                uri.toString().toLowerCase().contains(typeCode.toLowerCase()));

        // Determining the URI for the same type code must be stable.
        assertEquals("Determining the URI twice for the same type code must yield the same result",
                uri, resourceUtilities.determineURIFromTypeCode(typeCode));
    }
}
