// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import de.fhlintstone.process.ContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import ca.uhn.fhir.parser.IParser;
import org.hl7.fhir.r4.model.Patient;

// usage #1
//      * Executes the demonstration (main entry point).
//      */
//     public static void run() {
//
//         final var context = FhirContext.forR4();
//         context.registerCustomType(ColorExtension.class);
//         context.registerCustomType(SpecializedPatient.class);
//
//         final var sampleResource = ResourceLoader.readResource("Patient-3ca1884d-d3f0-495d-8ac6-87c71f8fff7e.json");
//         if (sampleResource.isPresent()) {
//             final var patient = context.newJsonParser().parseResource(SpecializedPatient.class, sampleResource.get());
//
//             logger.info(
//                     "Resource is a SpecializedPatient with ID {} named {}",
//                     patient.getId(),
//                     patient.getNameFirstRep().getText());
//             logger.info(
//                     "The assigned phonetic letters are {}",
//                     patient.getPhonetic().stream().map(l -> l.getValue()).toList());
//             logger.info("The color preference data is:");
// usage #2
//
//         final var context = FhirContext.forR4();
//         context.registerCustomType(ColorExtension.class);
//         context.registerCustomType(SpecializedPatient.class);
//
//         final var patient = buildPatient();
//
//         final var renderedXML = context.newXmlParser().setPrettyPrint(true).encodeResourceToString(patient);
//         logger.info("SpecializedPatient rendered as XML:\n{}", renderedXML);
//
//         final var renderedJSON = context.newJsonParser().setPrettyPrint(true).encodeResourceToString(patient);
//         logger.info("SpecializedPatient rendered as JSON:\n{}", renderedJSON);
//
//         final var sampleResource = ResourceLoader.readResource("Patient-3ca1884d-d3f0-495d-8ac6-87c71f8fff7e.json");
//         if (sampleResource.isPresent()) {
//             showJsonDifferences(sampleResource.get(), renderedJSON);
//         }
//     }
//
//     /**
// de.fhlintstone.process.ContextProvider
// public IParser newJsonParser()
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
        patient.addName().addFamily("Lintstone").addGiven("Fhir");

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
