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

public class FhirUtilities_getParentId_2_SBDTest {

    @Test
    public void testGetParentId() {
        // A colon separated id: everything before the last ':' is the parent.
        assertEquals(Optional.of("Questionnaire:item"),
                FhirUtilities.getParentId("Questionnaire:item:1"));

        // A dot separated id: everything before the last '.' is the parent.
        assertEquals(Optional.of("Questionnaire.item.link"),
                FhirUtilities.getParentId("Questionnaire.item.link:href"));

        // Only the first part of a multi level id is cut off (last separator wins).
        assertEquals(Optional.of("Patient.name.family"),
                FhirUtilities.getParentId("Patient.name.family.use"));

        // The last used separator decides, even if another kind appears earlier.
        assertEquals(Optional.of("Observation.component:code"),
                FhirUtilities.getParentId("Observation.component:code.coding"));

        // An id without any separator has no parent.
        assertEquals(Optional.empty(), FhirUtilities.getParentId("Questionnaire"));
        assertEquals(Optional.empty(), FhirUtilities.getParentId("abc"));

        // An empty string has no parent.
        assertEquals(Optional.empty(), FhirUtilities.getParentId(""));

        // A separator at index zero does not yield a parent.
        assertEquals(Optional.empty(), FhirUtilities.getParentId(".item"));
        assertEquals(Optional.empty(), FhirUtilities.getParentId(":item"));

        // The result must never be null.
        assertNotNull(FhirUtilities.getParentId("StructureMap.group.rule.source"));
    }
}
