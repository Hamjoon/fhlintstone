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

/**
 * Tests for {@link FhirUtilities#getParentId(String)}.
 */
public class FhirUtilities_getParentId_2_SDTest {

    @Test
    public void testGetParentId() {
        // A fully qualified element id yields everything in front of the last separator.
        Optional<String> parentId = FhirUtilities.getParentId("Questionnaire.item.linkId");
        assertNotNull("getParentId must never return null", parentId);
        assertTrue("The parent id must be present for a nested element id", parentId.isPresent());
        assertEquals("Questionnaire.item", parentId.get());

        // Deeper nesting keeps all intermediate levels.
        assertThat(FhirUtilities.getParentId("StructureMap.group.rule.source"),
                Matchers.is(Optional.of("StructureMap.group.rule")));

        // Indices behind the last separator belong to the element itself, not to the parent.
        assertThat(FhirUtilities.getParentId("Questionnaire.item[0].item[1].text"),
                Matchers.is(Optional.of("Questionnaire.item[0].item[1]")));

        // A root level element id has no parent.
        Optional<String> rootParentId = FhirUtilities.getParentId("Questionnaire");
        assertNotNull("getParentId must never return null", rootParentId);
        assertFalse("A root element id has no parent", rootParentId.isPresent());
    }
}
