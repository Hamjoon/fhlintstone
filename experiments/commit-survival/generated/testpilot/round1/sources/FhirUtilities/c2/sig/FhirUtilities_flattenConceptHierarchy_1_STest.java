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

import java.util.Collections;
import java.util.List;

// de.fhlintstone.fhir.FhirUtilities
// public static ImmutableList<IConceptDefinitionComponentAccessor> flattenConceptHierarchy(
//             List<IConceptDefinitionComponentAccessor> concepts)
public class FhirUtilities_flattenConceptHierarchy_1_STest {

    @Test
    public void testFlattenConceptHierarchy() {
        // 1) An empty concept list must simply result in an empty (but never null) flattened list.
        List<IConceptDefinitionComponentAccessor> emptyInput =
                Collections.<IConceptDefinitionComponentAccessor>emptyList();

        List<IConceptDefinitionComponentAccessor> emptyResult =
                FhirUtilities.flattenConceptHierarchy(emptyInput);

        assertNotNull("flattenConceptHierarchy must never return null", emptyResult);
        assertThat("An empty input must lead to an empty result", emptyResult, Matchers.empty());

        // 2) A single concept without any further hierarchy relations stays unchanged,
        //    i.e. it is contained exactly once in the flattened result.
        IConceptDefinitionComponentAccessor concept = Mockito.mock(
                IConceptDefinitionComponentAccessor.class, Mockito.RETURNS_DEEP_STUBS);

        List<IConceptDefinitionComponentAccessor> input =
                Collections.singletonList(concept);

        List<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(input);

        assertNotNull("flattenConceptHierarchy must never return null", result);
        assertThat("The given concept must be part of the flattened hierarchy",
                result, Matchers.hasItem(concept));
        assertThat("A concept without hierarchy relations must appear exactly once",
                result, Matchers.contains(concept));
    }
}
