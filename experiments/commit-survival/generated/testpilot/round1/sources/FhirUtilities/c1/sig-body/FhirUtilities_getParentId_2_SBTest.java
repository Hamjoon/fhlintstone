// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.FhirUtilities;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

// de.fhlintstone.fhir.FhirUtilities
// public static Optional<String> getParentId(String elementId)
public class FhirUtilities_getParentId_2_SBTest {

    @Test
    public void testGetParentId() {
        // plain dot separated id -> everything in front of the last dot
        assertEquals(Optional.of("Patient.name"),
                FhirUtilities.getParentId("Patient.name.family"));

        // dots and colons combined -> the last occurring separator wins
        assertEquals(Optional.of("Questionnaire.item:linkId.answer"),
                FhirUtilities.getParentId("Questionnaire.item:linkId.answer.valueCoding"));

        // only a colon -> everything in front of the colon
        assertEquals(Optional.of("element"),
                FhirUtilities.getParentId("element:1"));

        // trailing separator -> everything in front of it
        assertEquals(Optional.of("Observation.has-member"),
                FhirUtilities.getParentId("Observation.has-member."));

        // no separator at all -> empty
        assertEquals(Optional.empty(),
                FhirUtilities.getParentId("Observation"));

        // separator at index 0 -> empty
        assertEquals(Optional.empty(),
                FhirUtilities.getParentId(".family"));
        assertEquals(Optional.empty(),
                FhirUtilities.getParentId(":1"));
    }
}
