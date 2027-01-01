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
import java.util.Collections;
import java.util.List;

// de.fhlintstone.fhir.FhirUtilities
// public static ImmutableList<IConceptDefinitionComponentAccessor> flattenConceptHierarchy(
//             List<IConceptDefinitionComponentAccessor> concepts)
public class FhirUtilities_flattenConceptHierarchy_1_SBTest {

    @Test
    public void testFlattenConceptHierarchy() {
        // ---- build a small concept hierarchy ------------------------------------
        // root1 --> [ child1a, child1b ]
        // root2 --> [ child2a ]
        // child1a --> [ grandChild ]
        final IConceptDefinitionComponentAccessor root1 =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor root2 =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor child1a =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor child1b =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor child2a =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor grandChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        Mockito.when(root1.getChildConcept())
                .thenReturn(Arrays.asList(child1a, child1b));
        Mockito.when(root2.getChildConcept())
                .thenReturn(new ArrayList<>(Collections.singletonList(child2a)));
        Mockito.when(child1a.getChildConcept())
                .thenReturn(new ArrayList<>(Collections.singletonList(grandChild)));
        Mockito.when(child1b.getChildConcept())
                .thenReturn(Collections.<IConceptDefinitionComponentAccessor>emptyList());
        Mockito.when(child2a.getChildConcept())
                .thenReturn(Collections.<IConceptDefinitionComponentAccessor>emptyList());
        Mockito.when(grandChild.getChildConcept())
                .thenReturn(Collections.<IConceptDefinitionComponentAccessor>emptyList());

        // ---- breadth first flattening over several roots ------------------------
        final List<IConceptDefinitionComponentAccessor> input =
                new ArrayList<>(Arrays.asList(root1, root2));

        final List<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(input);

        assertNotNull("result must not be null", result);
        assertThat(result, Matchers.hasSize(6));
        assertThat(result, Matchers.contains(
                Matchers.sameInstance(root1),
                Matchers.sameInstance(root2),
                Matchers.sameInstance(child1a),
                Matchers.sameInstance(child1b),
                Matchers.sameInstance(child2a),
                Matchers.sameInstance(grandChild)));

        // every element of the hierarchy is contained exactly once
        assertTrue(result.contains(root1));
        assertTrue(result.contains(root2));
        assertTrue(result.contains(child1a));
        assertTrue(result.contains(child1b));
        assertTrue(result.contains(child2a));
        assertTrue(result.contains(grandChild));

        // the source list must stay untouched
        assertThat(input, Matchers.contains(
                Matchers.sameInstance(root1),
                Matchers.sameInstance(root2)));

        // ---- single root without children ---------------------------------------
        final IConceptDefinitionComponentAccessor lonely =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(lonely.getChildConcept())
                .thenReturn(Collections.<IConceptDefinitionComponentAccessor>emptyList());

        final List<IConceptDefinitionComponentAccessor singleResult =
                FhirUtilities.flattenConceptHierarchy(
                        new ArrayList<>(Collections.singletonList(lonely)));

        assertThat(singleResult, Matchers.hasSize(1));
        assertSame(lonely, singleResult.get(0));

        // ---- empty input ---------------------------------------------------------
        final List<IConceptDefinitionComponentAccessor emptyResult =
                FhirUtilities.flattenConceptHierarchy(
                        new ArrayList<IConceptDefinitionComponentAccessor>());

        assertThat(emptyResult, Matchers.empty());
    }
}
