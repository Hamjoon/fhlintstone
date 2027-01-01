// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.FhirUtilities;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.FhirUtilities
// public static Optional<String> getParentId(String elementId)
// public static Optional<String> getParentId(String elementId) {
//         logger.entry(elementId);
//         final var childIndex = elementId.lastIndexOf(".");
//         final var sliceIndex = elementId.lastIndexOf(":");
//         final var lastElementIndex = Math.max(childIndex, sliceIndex);
//
//         if (lastElementIndex <= 0) {
//             return logger.exit(Optional.empty());
//         }
//
//         return logger.exit(Optional.of(elementId.substring(0, lastElementIndex)));
//     }
public class FhirUtilities_getParentId_2_SBTest {

    @Test
    public void testGetParentId() {
        // A single "." separates the child element from its parent.
        Optional<String> result = FhirUtilities.getParentId("Questionnaire.item.linkId");
        assertTrue(result.isPresent());
        assertEquals("Questionnaire.item", result.get());
        assertThat(result, Matchers.is(Optional.of("Questionnaire.item")));

        // A single ":" (slice) separates the sliced element from its parent.
        result = FhirUtilities.getParentId("Observation.hasMember:target");
        assertTrue(result.isPresent());
        assertEquals("Observation.hasMember", result.get());

        // The last occurring separator wins, even if it is a "." after a ":".
        result = FhirUtilities.getParentId("a:b.c");
        assertTrue(result.isPresent());
        assertEquals("a:b", result.get());

        // The last occurring separator wins, even if it is a ":" after a ".".
        result = FhirUtilities.getParentId("a.b:c");
        assertTrue(result.isPresent());
        assertEquals("a.b", result.get());

        // Deeper paths only drop the very last part.
        result = FhirUtilities.getParentId("StructureMap.group.rule.source.valueId");
        assertTrue(result.isPresent());
        assertEquals("StructureMap.group.rule.source", result.get());

        // An id without any separator has no parent.
        result = FhirUtilities.getParentId("Patient");
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);

        // An empty id has no parent.
        result = FhirUtilities.getParentId("");
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);

        // A separator at index 0 means there is nothing in front of it -> no parent.
        result = FhirUtilities.getParentId(".linkId");
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);

        result = FhirUtilities.getParentId(":target");
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);

        // A trailing separator yields the whole id as parent.
        result = FhirUtilities.getParentId("CodeSystem.concept.");
        assertTrue(result.isPresent());
        assertEquals("CodeSystem.concept", result.get());
    }
}
