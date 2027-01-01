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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// de.fhlintstone.fhir.FhirUtilities
// public static ImmutableList<IConceptDefinitionComponentAccessor> flattenConceptHierarchy(
//             List<IConceptDefinitionComponentAccessor> concepts)
public class FhirUtilities_flattenConceptHierarchy_1_STest {

    @Test
    public void testFlattenConceptHierarchy() {
        // 1) An empty hierarchy has nothing to flatten -> an empty (but never null) result.
        List<IConceptDefinitionComponentAccessor> emptyInput =
                Collections.<IConceptDefinitionComponentAccessor>emptyList();

        List<IConceptDefinitionComponentAccessor> emptyResult =
                FhirUtilities.flattenConceptHierarchy(emptyInput);

        assertNotNull("flattenConceptHierarchy must never return null", emptyResult);
        assertTrue("An empty concept hierarchy must flatten to an empty list",
                emptyResult.isEmpty());

        // 2) Concepts that do not carry any nested components are kept as they are,
        //    in their original order, and the result is a fresh, non-null list.
        IConceptDefinitionComponentAccessor first =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor second =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        List<IConceptDefinitionComponentAccessor> concepts =
                new ArrayList<IConceptDefinitionComponentAccessor>(Arrays.asList(first, second));

        List<IConceptDefinitionComponentAccessor> flattened =
                FhirUtilities.flattenConceptHierarchy(concepts);

        assertNotNull("flattenConceptHierarchy must never return null", flattened);
        assertThat("Every concept of the hierarchy has to appear in the flattened result",
                flattened, Matchers.hasItems(first, second));
        assertThat("Flattening concepts without nested components must not drop or duplicate entries",
                flattened, Matchers.hasSize(concepts.size()));

        // 3) The source list must not be modified by the flattening.
        assertThat("The input list must stay untouched",
                concepts, Matchers.contains(first, second));
    }
}
