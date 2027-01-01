// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import ca.uhn.fhir.parser.IParser;
import de.fhlintstone.process.ContextProvider;
import org.hl7.fhir.r4.model.Patient;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

public class ContextProvider_newJsonParser_3_SUTest {

    @Test
    public void testNewJsonParser() {
        final ContextProvider contextProvider = new ContextProvider();

        // the factory method must deliver a usable JSON parser
        final IParser jsonParser = contextProvider.newJsonParser();
        assertNotNull("newJsonParser() must not return null", jsonParser);
        assertThat(jsonParser, Matchers.instanceOf(IParser.class));

        // the returned parser is able to render a resource as JSON
        final Patient patient = new Patient();
        patient.setId("Patient/example");
        patient.addName().setFamily("Lintstone").addGiven("Fhir");

        final String encoded = jsonParser.encodeResourceToString(patient);
        assertNotNull(encoded);
        assertThat(encoded, Matchers.containsString("\"resourceType\""));
        assertThat(encoded, Matchers.containsString("Patient"));
        assertThat(encoded, Matchers.containsString("Lintstone"));

        // a further parser from the same provider reads the very same content back
        final IParser anotherJsonParser = contextProvider.newJsonParser();
        assertNotNull(anotherJsonParser);

        final Object parsed = anotherJsonParser.parseResource(encoded);
        assertTrue(parsed instanceof Patient);

        final Patient decoded = (Patient) parsed;

        // the logical id survives the round trip (either as plain id part or as full id)
        final String decodedId = decoded.getIdElement().getValue();
        assertNotNull("the decoded resource must carry an id", decodedId);
        assertThat(decodedId, Matchers.containsString("example"));

        // HumanName exposes the family name via getFamily()
        assertEquals("Lintstone", decoded.getNameFirstRep().getFamily());
        assertThat(decoded.getNameFirstRep().getGiven(), Matchers.hasItem("Fhir"));
    }
}
