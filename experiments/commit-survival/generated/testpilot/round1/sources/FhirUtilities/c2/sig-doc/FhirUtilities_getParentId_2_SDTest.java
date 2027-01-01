// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.FhirUtilities;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class FhirUtilities_getParentId_2_SDTest {

    @Test
    public void testGetParentId() {
        // An element id made of several segments uses everything in front of the
        // last dot as its parent id.
        assertEquals(Optional.of("Questionnaire.item"),
                FhirUtilities.getParentId("Questionnaire.item.linkId"));

        // A shorter id still returns the remaining prefix as parent id.
        assertEquals(Optional.of("Questionnaire"),
                FhirUtilities.getParentId("Questionnaire.item"));

        // An id without any dot has no parent at all.
        assertEquals(Optional.empty(), FhirUtilities.getParentId("linkId"));
        assertFalse(FhirUtilities.getParentId("linkId").isPresent());
    }
}
