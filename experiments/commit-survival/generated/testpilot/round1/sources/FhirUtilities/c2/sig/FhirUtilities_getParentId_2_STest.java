// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.FhirUtilities;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.fhir.FhirUtilities
// public static Optional<String> getParentId(String elementId)
public class FhirUtilities_getParentId_2_STest {

    @Test
    public void testGetParentId() {
        // An element id consisting of a single part has no parent.
        assertThat(FhirUtilities.getParentId("text"), Matchers.is(Optional.<String>empty()));

        // A qualified element id yields everything in front of the last separator.
        assertThat(FhirUtilities.getParentId("concept.text"),
                Matchers.is(Optional.of("concept")));

        // Only the last separator is used as the boundary.
        assertThat(FhirUtilities.getParentId("code.coding.display"),
                Matchers.is(Optional.of("code.coding")));

        // The returned value never contains the separator itself.
        String parentId = FhirUtilities.getParentId("extension.value").get();
        assertFalse(parentId.contains("."));
        assertEquals("extension", parentId);
    }
}
