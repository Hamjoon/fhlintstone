// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.FhirUtilities;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import com.google.common.collect.ImmutableList;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class FhirUtilities_flattenConceptHierarchy_1_SBTest {

    /**
     * Creates a mocked concept definition component whose child concepts are the given ones.
     */
    private static IConceptDefinitionComponentAccessor mockConcept(
            final ImmutableList<IConceptDefinitionComponentAccessor> childConcepts) {
        final IConceptDefinitionComponentAccessor concept =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(concept.getChildConcept()).thenReturn(childConcepts);
        return concept;
    }

    @Test
    public void testFlattenConceptHierarchy() {
        // leaf concepts without any children
        final IConceptDefinitionComponentAccessor leafA =
                mockConcept(ImmutableList.<IConceptDefinitionComponentAccessor>of());
        final IConceptDefinitionComponentAccessor leafB =
                mockConcept(ImmutableList.<IConceptDefinitionComponentAccessor>of());

        // second level concepts
        final IConceptDefinitionComponentAccessor midA =
                mockConcept(ImmutableList.of(leafA));
        final IConceptDefinitionComponentAccessor midB =
                mockConcept(ImmutableList.of(leafB));

        // root concept
        final IConceptDefinitionComponentAccessor root =
                mockConcept(ImmutableList.of(midA, midB));

        final List<IConceptDefinitionComponentAccessor> concepts =
                new ArrayList<IConceptDefinitionComponentAccessor>(Arrays.asList(root));

        final List<IConceptDefinitionComponentAccessor> flattened =
                FhirUtilities.flattenConceptHierarchy(concepts);

        // breadth first order: root, its children, then the grandchildren
        assertNotNull("flattenConceptHierarchy must not return null", flattened);
        assertEquals("all concepts of the hierarchy must be contained", 5, flattened.size());
        assertSame("first element must be the root concept", root, flattened.get(0));
        assertSame("second element must be the first child of the root", midA, flattened.get(1));
        assertSame("third element must be the second child of the root", midB, flattened.get(2));
        assertSame("fourth element must be the child of the first child", leafA, flattened.get(3));
        assertSame("fifth element must be the child of the second child", leafB, flattened.get(4));

        // the input list must not be modified
        assertEquals("input list must stay unchanged", 1, concepts.size());
        assertSame(root, concepts.get(0));

        // an empty hierarchy results in an empty flattened list
        final List<IConceptDefinitionComponentAccessor> emptyResult =
                FhirUtilities.flattenConceptHierarchy(
                        new ArrayList<IConceptDefinitionComponentAccessor>());
        assertNotNull(emptyResult);
        assertTrue("empty input must lead to an empty result", emptyResult.isEmpty());

        // a single concept without children is flattened to a list containing only itself
        final List<IConceptDefinitionComponentAccessor> singleResult =
                FhirUtilities.flattenConceptHierarchy(
                        new ArrayList<IConceptDefinitionComponentAccessor>(
                                Arrays.asList(leafA)));
        assertEquals(1, singleResult.size());
        assertSame(leafA, singleResult.get(0));
    }
}
