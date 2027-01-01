// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.ResourceUtilities;

import org.hl7.fhir.r4.model.Patient;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;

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
        final Object contents = utilities.readResourceURI(patient);

        // then: a result object is returned (never null)
        assertNotNull("readResourceURI must never return null", contents);

        // reading the same resource again must yield a result as well
        final Object contentsAgain = utilities.readResourceURI(patient);
        assertNotNull("readResourceURI must never return null", contentsAgain);
    }
}
