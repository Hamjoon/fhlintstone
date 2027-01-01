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

import java.net.URI;

// de.fhlintstone.fhir.ResourceUtilities
// public URI determineURIFromTypeCode(String typeCode)
// @Override
//     public URI determineURIFromTypeCode(String typeCode) {
//         // TODO #13 add unit tests for this method
//         logger.entry(typeCode);
//         String url = "";
//         if (typeCode.startsWith("http://hl7.org/fhirpath/")) {
//             // see https://build.fhir.org/fhirpath.html#types
//             switch (typeCode) {
//                 case "http://hl7.org/fhirpath/System.Boolean":
//                     url = "http://hl7.org/fhir/StructureDefinition/boolean";
//                     break;
//                 case "http://hl7.org/fhirpath/System.String":
//                     url = "http://hl7.org/fhir/StructureDefinition/string";
//                     break;
//                 case "http://hl7.org/fhirpath/System.Integer":
//                     url = "http://hl7.org/fhir/StructureDefinition/integer";
//                     break;
//                 case "http://hl7.org/fhirpath/System.Long":
//                     url = "http://hl7.org/fhir/StructureDefinition/integer64";
//                     break;
//                 case "http://hl7.org/fhirpath/System.Decimal":
//                     url = "http://hl7.org/fhir/StructureDefinition/decimal";
//                     break;
//                 case "http://hl7.org/fhirpath/System.DateTime":
//                     url = "http://hl7.org/fhir/StructureDefinition/dateTime";
//                     break;
//                 case "http://hl7.org/fhirpath/System.Time":
//                     url = "http://hl7.org/fhir/StructureDefinition/time";
//                     break;
//                 case "http://hl7.org/fhirpath/System.Quantity":
//                     url = "http://hl7.org/fhir/StructureDefinition/Quantity";
//                     break;
//                 default:
//                     throw logger.throwing(
//                             new IllegalArgumentException(String.format("Unknown FHIRpath type %s", typeCode)));
//             }
//         } else if (!typeCode.startsWith("http")) {
//             url = "http://hl7.org/fhir/StructureDefinition/" + typeCode;
//         } else {
//             url = typeCode;
//         }
//         final var result = URI.create(url);
//         return logger.exit(result);
//     }
public class ResourceUtilities_determineURIFromTypeCode_4_SBTest {

    @Test
    public void testDetermineURIFromTypeCode() {
        final ResourceUtilities resourceUtilities = new ResourceUtilities();

        // 1) A known FHIRPath system type is mapped to the corresponding StructureDefinition URL.
        final URI stringUri = resourceUtilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.String");
        assertThat(stringUri, Matchers.is(URI.create("http://hl7.org/fhir/StructureDefinition/string")));

        final URI booleanUri = resourceUtilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Boolean");
        assertThat(booleanUri, Matchers.is(URI.create("http://hl7.org/fhir/StructureDefinition/boolean")));

        final URI integerUri = resourceUtilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Integer");
        assertThat(integerUri, Matchers.is(URI.create("http://hl7.org/fhir/StructureDefinition/integer")));

        final URI longUri = resourceUtilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Long");
        assertThat(longUri, Matchers.is(URI.create("http://hl7.org/fhir/StructureDefinition/integer64")));

        final URI decimalUri = resourceUtilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Decimal");
        assertThat(decimalUri, Matchers.is(URI.create("http://hl7.org/fhir/StructureDefinition/decimal")));

        final URI dateTimeUri = resourceUtilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.DateTime");
        assertThat(dateTimeUri, Matchers.is(URI.create("http://hl7.org/fhir/StructureDefinition/dateTime")));

        final URI timeUri = resourceUtilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Time");
        assertThat(timeUri, Matchers.is(URI.create("http://hl7.org/fhir/StructureDefinition/time")));

        final URI quantityUri = resourceUtilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Quantity");
        assertThat(quantityUri, Matchers.is(URI.create("http://hl7.org/fhir/StructureDefinition/Quantity")));

        // 2) An unknown FHIRPath system type leads to an IllegalArgumentException.
        try {
            resourceUtilities.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Unknown");
            fail("Expected an IllegalArgumentException for an unknown FHIRPath type.");
        } catch (final IllegalArgumentException expected) {
            assertThat(expected.getMessage(), Matchers.containsString("http://hl7.org/fhirpath/System.Unknown"));
        }

        // 3) A plain type code is prefixed with the StructureDefinition base URL.
        final URI patientUri = resourceUtilities.determineURIFromTypeCode("Patient");
        assertThat(patientUri, Matchers.is(URI.create("http://hl7.org/fhir/StructureDefinition/Patient")));

        // 4) An already existing URL is returned unchanged.
        final URI givenUrl = URI.create("http://example.org/StructureDefinition/my-structure");
        final URI resultUrl = resourceUtilities.determineURIFromTypeCode(givenUrl.toString());
        assertThat(resultUrl, Matchers.is(givenUrl));
    }
}
