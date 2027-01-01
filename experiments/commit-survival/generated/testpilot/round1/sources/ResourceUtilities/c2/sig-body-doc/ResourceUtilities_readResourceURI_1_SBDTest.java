// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.ResourceUtilities;

import java.net.URI;

import org.hl7.fhir.r4.model.Patient;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@link ResourceUtilities#readResourceURI(org.hl7.fhir.instance.model.api.IBaseResource)}.
 */
public class ResourceUtilities_readResourceURI_1_SBDTest {

    @Test
    public void testReadResourceURI() throws Exception {
        // given: a resource that carries a (fully qualified) resource URI
        final Patient patient = new Patient();
        patient.setId("http://example.com/fhir/Patient/123");

        final ResourceUtilities utilities = new ResourceUtilities();

        // when: the URI/version information of the resource is read
        final var contents = utilities.readResourceURI(patient);

        // then: a result object is returned and the resource URI is contained in it
        assertNotNull("readResourceURI must never return null", contents);
        assertTrue("the resource URI must be present", contents.getURI().isPresent());
        assertEquals(URI.create("http://example.com/fhir/Patient/123"), contents.getURI().get());

        // the version information is always handed out as an Optional (never as null)
        assertNotNull("the version information must be provided as an Optional", contents.getVersion());
    }
}
