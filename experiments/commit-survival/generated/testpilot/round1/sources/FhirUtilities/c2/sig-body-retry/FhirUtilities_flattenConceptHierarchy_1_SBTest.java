// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.FhirUtilities;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FhirUtilities_flattenConceptHierarchy_1_SBTest {

    private static List<IConceptDefinitionComponentAccessor> newList(IConceptDefinitionComponentAccessor... concepts) {
        List<IConceptDefinitionComponentAccessor> result = new ArrayList<IConceptDefinitionComponentAccessor>();
        for (IConceptDefinitionComponentAccessor concept : concepts) {
            result.add(concept);
        }
        return result;
    }

    private static IConceptDefinitionComponentAccessor newConcept(List<IConceptDefinitionComponentAccessor> children) {
        IConceptDefinitionComponentAccessor concept = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(concept.getChildConcept()).thenReturn(children);
        return concept;
    }

    @Test
    public void testFlattenConceptHierarchy() {
        // root1 -> [ child1a, child1b ]
        // root2 -> [ child2a ]
        // child1a -> [ grandChild ]
        IConceptDefinitionComponentAccessor grandChild = newConcept(newList());
        IConceptDefinitionComponentAccessor child1a = newConcept(newList(grandChild));
        IConceptDefinitionComponentAccessor child1b = newConcept(newList());
        IConceptDefinitionComponentAccessor child2a = newConcept(newList());
        IConceptDefinitionComponentAccessor root1 = newConcept(newList(child1a, child1b));
        IConceptDefinitionComponentAccessor root2 = newConcept(newList(child2a));

        List<IConceptDefinitionComponentAccessor> input = new ArrayList<IConceptDefinitionComponentAccessor>();
        input.add(root1);
        input.add(root2);

        List<IConceptDefinitionComponentAccessor> result = FhirUtilities.flattenConceptHierarchy(input);

        assertNotNull("result must not be null", result);
        assertThat(result, Matchers.hasSize(6));
        assertThat(result, Matchers.containsInAnyOrder(Matchers.sameInstance(root1), Matchers.sameInstance(root2), Matchers.sameInstance(child1a), Matchers.sameInstance(child1b), Matchers.sameInstance(child2a), Matchers.sameInstance(grandChild)));

        // every element of the hierarchy is contained exactly once
        assertTrue(result.contains(root1));
        assertTrue(result.contains(root2));
        assertTrue(result.contains(child1a));
        assertTrue(result.contains(child1b));
        assertTrue(result.contains(child2a));
        assertTrue(result.contains(grandChild));

        // the source list must stay untouched
        assertThat(input, Matchers.hasSize(2));
        assertThat(input, Matchers.containsInAnyOrder(Matchers.sameInstance(root1), Matchers.sameInstance(root2)));

        // single root without children
        IConceptDefinitionComponentAccessor lonely = newConcept(newList());
        List<IConceptDefinitionComponentAccessor> singleInput = new ArrayList<IConceptDefinitionComponentAccessor>();
        singleInput.add(lonely);

        List<IConceptDefinitionComponentAccessor> singleResult = FhirUtilities.flattenConceptHierarchy(singleInput);

        assertNotNull("singleResult must not be null", singleResult);
        assertThat(singleResult, Matchers.hasSize(1));
        assertSame(lonely, singleResult.get(0));

        // empty input
        List<IConceptDefinitionComponentAccessor> emptyResult = FhirUtilities.flattenConceptHierarchy(new ArrayList<IConceptDefinitionComponentAccessor>());

        assertNotNull("emptyResult must not be null", emptyResult);
        assertThat(emptyResult, Matchers.hasSize(0));
    }
}
