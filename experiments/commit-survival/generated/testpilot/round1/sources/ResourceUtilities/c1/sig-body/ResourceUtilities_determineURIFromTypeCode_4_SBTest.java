// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import java.net.URI;

import de.fhlintstone.fhir.ResourceUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ResourceUtilities_determineURIFromTypeCode_4_SBTest {

    @Test
    public void testDetermineURIFromTypeCode() {
        // Create an instance whose real implementation is used, so that
        // determineURIFromTypeCode(String) can be tested without knowing
        // the (version dependent) constructor signature.
        final ResourceUtilities utilities =
                Mockito.mock(ResourceUtilities.class, Mockito.CALLS_REAL_METHODS);

        // 1) A plain type code is expanded to a StructureDefinition URL.
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"),
                utilities.determineURIFromTypeCode("Patient"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/boolean"),
                utilities.determineURIFromTypeCode("boolean"));

        // 2) An already existing URL (starting with "http") is taken unchanged.
        final String observationUrl = "http://hl7.org/fhir/StructureDefinition/Observation";
        assertEquals(URI.create(observationUrl),
                utilities.determineURIFromTypeCode(observationUrl));

        // 3) FHIRPath system types are mapped to their StructureDefinition URLs.
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/boolean"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Boolean"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/string"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.String"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/integer"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Integer"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/integer64"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Long"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/decimal"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Decimal"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/dateTime"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.DateTime"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/time"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Time"));
        assertEquals(URI.create("http://hl7.org/fhir/StructureDefinition/Quantity"),
                utilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Quantity"));

        // 4) An unknown FHIRPath type leads to an IllegalArgumentException.
        final String unknownTypeCode = "http://hl7.org/fhirpath/System.Unknown";
        try {
            utilities.determineURIFromTypeCode(unknownTypeCode);
            fail("Expected an IllegalArgumentException for the unknown FHIRPath type " + unknownTypeCode);
        } catch (IllegalArgumentException e) {
            assertTrue("Unexpected message: " + e.getMessage(),
                    e.getMessage() != null && e.getMessage().contains("Unknown FHIRpath type"));
        }
    }
}
