// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import de.fhlintstone.process.ContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import ca.uhn.fhir.parser.IParser;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Patient;

public class ContextProvider_newJsonParser_3_SUTest {

    @Test
    public void testNewJsonParser() {
        final ContextProvider contextProvider = new ContextProvider();

        final IParser jsonParser = contextProvider.newJsonParser();

        // the factory method must hand out a usable parser instance
        assertNotNull("newJsonParser() must not return null", jsonParser);
        assertThat(jsonParser, Matchers.instanceOf(IParser.class));

        // the returned parser has to work as a JSON parser (round trip)
        final Patient patient = new Patient();
        patient.setId("Patient/example");

        final HumanName name = patient.addName();
        name.setFamily("Lintstone");
        name.addGiven("Fhir");

        final String encoded = jsonParser.setPrettyPrint(true).encodeResourceToString(patient);
        assertThat(encoded, Matchers.notNullValue());
        assertTrue("the parser must produce JSON", encoded.trim().startsWith("{"));
        assertThat(encoded, Matchers.containsString("\"resourceType\" : \"Patient\""));
        assertThat(encoded, Matchers.containsString("Lintstone"));

        final Patient decoded = (Patient) jsonParser.parseResource(encoded);
        assertNotNull(decoded);
        assertEquals("Patient/example", decoded.getIdElement().getValue());
        assertEquals("Lintstone", decoded.getNameFirstRep().getFamily());
        assertEquals("Fhir", decoded.getNameFirstRep().getGivenAsSingleString());
    }
}
