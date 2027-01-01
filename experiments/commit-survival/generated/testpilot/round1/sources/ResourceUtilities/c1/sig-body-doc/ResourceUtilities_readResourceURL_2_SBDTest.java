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

import java.util.Optional;

public class ResourceUtilities_readResourceURL_2_SBDTest {

    @Test
    public void testReadResourceURL() {
        // Obtain a ResourceUtilities instance whose real (default) behaviour is executed
        ResourceUtilities utilities = Mockito.mock(ResourceUtilities.class, Mockito.CALLS_REAL_METHODS);

        // An R4 MetadataResource (CodeSystem) carrying a URL -> the URL is returned
        org.hl7.fhir.r4.model.CodeSystem codeSystem = new org.hl7.fhir.r4.model.CodeSystem();
        codeSystem.setUrl("http://example.org/fhir/CodeSystem/test-codes");

        Optional<String> url = utilities.readResourceURL(codeSystem);

        assertThat(url, Matchers.notNullValue());
        assertTrue("Expected the URL of the resource to be reported", url.isPresent());
        assertEquals("http://example.org/fhir/CodeSystem/test-codes", url.get());

        // A resource that is no MetadataResource (and therefore has no URL) -> empty Optional
        org.hl7.fhir.r4.model.Bundle bundle = new org.hl7.fhir.r4.model.Bundle();

        Optional<String> noUrl = utilities.readResourceURL(bundle);

        assertThat(noUrl, Matchers.notNullValue());
        assertFalse("Expected an empty Optional for a resource without a URL", noUrl.isPresent());
    }
}
