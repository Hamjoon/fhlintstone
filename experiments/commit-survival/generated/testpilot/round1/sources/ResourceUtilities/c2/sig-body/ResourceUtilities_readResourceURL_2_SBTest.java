// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.ResourceUtilities;
import org.hl7.fhir.r4.model.CapabilityStatement;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ResourceUtilities_readResourceURL_2_SBTest {

    @Test
    public void testReadResourceURL() {
        ResourceUtilities utilities = new ResourceUtilities();

        // A R4 MetadataResource (CapabilityStatement) carrying a URL must be reported back.
        String expectedUrl = "http://example.org/fhir/CapabilityStatement/test";

        CapabilityStatement resource = new CapabilityStatement();
        resource.setId("test");
        resource.setUrl(expectedUrl);

        Optional<String> actual = utilities.readResourceURL(resource);

        assertNotNull("readResourceURL must never return null", actual);
        assertTrue("A resource with a URL must yield a present Optional", actual.isPresent());
        assertEquals(expectedUrl, actual.get());

        // A R4 MetadataResource without a URL yields an empty Optional instead of a null value.
        CapabilityStatement resourceWithoutUrl = new CapabilityStatement();
        resourceWithoutUrl.setId("without-url");

        Optional<String> emptyResult = utilities.readResourceURL(resourceWithoutUrl);

        assertNotNull("readResourceURL must never return null", emptyResult);
        assertFalse("A resource without a URL must yield an empty Optional", emptyResult.isPresent());
    }
}
