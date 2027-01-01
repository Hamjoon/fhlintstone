// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.FhirUtilities;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class FhirUtilities_getParentId_2_SBDTest {

    @Test
    public void testGetParentId() {
        // Parent is everything before the last '.' or ':' separator.
        assertEquals(Optional.of("ConceptDefinition"),
                FhirUtilities.getParentId("ConceptDefinition:123"));
        assertEquals(Optional.of("ConceptDefinition"),
                FhirUtilities.getParentId("ConceptDefinition.concept[0]"));
        assertEquals(Optional.of("CodeSystem.designation[0]"),
                FhirUtilities.getParentId("CodeSystem.designation[0].language"));
        assertEquals(Optional.of("ValueSet.compose.include:1"),
                FhirUtilities.getParentId("ValueSet.compose.include:1.concept"));

        // No separator at all -> no parent.
        assertFalse(FhirUtilities.getParentId("ConceptDefinition").isPresent());
        assertEquals(Optional.empty(), FhirUtilities.getParentId("ConceptDefinition"));

        // Separator at the very beginning (index 0) -> no parent.
        assertFalse(FhirUtilities.getParentId(":123").isPresent());
        assertFalse(FhirUtilities.getParentId(".concept[0]").isPresent());

        // Empty / null-ish input -> no parent.
        assertFalse(FhirUtilities.getParentId("").isPresent());
        assertEquals(Optional.empty(), FhirUtilities.getParentId(""));
    }
}
