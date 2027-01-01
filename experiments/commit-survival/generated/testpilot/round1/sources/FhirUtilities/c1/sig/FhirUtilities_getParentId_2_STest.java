// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.FhirUtilities;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.fhir.FhirUtilities
// public static Optional<String> getParentId(String elementId)
public class FhirUtilities_getParentId_2_STest {

    @Test
    public void testGetParentId() {
        // ---- a hierarchical element id ------------------------------------
        final String elementId = "Questionnaire.item.linkage";

        Optional<String> parentId = FhirUtilities.getParentId(elementId);

        // the method always answers with an Optional – "no parent" is signalled
        // with Optional.empty(), therefore the result itself must never be null
        assertNotNull("getParentId(...) must never return null", parentId);

        if (parentId.isPresent()) {
            final String parent = parentId.get();

            assertNotNull("present parent id must not be null", parent);
            assertTrue("parent id must not be blank", parent.trim().length() > 0);
            assertTrue("parent id '" + parent + "' has to be derived from element id '"
                            + elementId + "'", elementId.contains(parent));
            assertTrue("parent id must be shorter than the element id",
                    parent.length() < elementId.length());
        }

        // ---- the evaluation must be stable / side effect free --------------
        assertEquals("repeated calls must return the same result",
                parentId, FhirUtilities.getParentId(elementId));

        // ---- a flat id without any hierarchy information --------------------
        final String flatId = "Observation";

        Optional<String> flatParentId = FhirUtilities.getParentId(flatId);
        assertNotNull("getParentId(...) must never return null", flatParentId);

        if (flatParentId.isPresent()) {
            final String flatParent = flatParentId.get();
            assertNotNull(flatParent);
            assertTrue("parent id must not be blank", flatParent.trim().length() > 0);
            assertTrue("parent id '" + flatParent + "' has to be derived from element id '"
                    + flatId + "'", flatId.contains(flatParent));
        }
    }
}
