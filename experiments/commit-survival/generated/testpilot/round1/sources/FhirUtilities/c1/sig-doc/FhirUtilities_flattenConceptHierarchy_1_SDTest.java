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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Flatten a hierarchical concept tree (usually from a code system).
 * @param concepts A list of concepts on the first level of the hierachy to flatten
 * @return A flattened list of all concepts in the hierarchy
 */
// de.fhlintstone.fhir.FhirUtilities
// public static ImmutableList<IConceptDefinitionComponentAccessor> flattenConceptHierarchy(
//         List<IConceptDefinitionComponentAccessor> concepts)
public class FhirUtilities_flattenConceptHierarchy_1_SDTest {

    @Test
    public void testFlattenConceptHierarchy() {
        // build a small hierarchy:
        //   A
        //    \-- B
        //          \-- C
        //   D
        IConceptDefinitionComponentAccessor conceptA = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor conceptB = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor conceptC = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        IConceptDefinitionComponentAccessor conceptD = Mockito.mock(IConceptDefinitionComponentAccessor.class);

        List<IConceptDefinitionComponentAccessor> noChildren = Collections
                .<IConceptDefinitionComponentAccessor>emptyList();

        Mockito.when(conceptA.getConcept()).thenReturn(Arrays.<IConceptDefinitionComponentAccessor>asList(conceptB));
        Mockito.when(conceptB.getConcept()).thenReturn(Arrays.<IConceptDefinitionComponentAccessor>asList(conceptC));
        Mockito.when(conceptC.getConcept()).thenReturn(noChildren);
        Mockito.when(conceptD.getConcept()).thenReturn(noChildren);

        List<IConceptDefinitionComponentAccessor> topLevel = Arrays.<IConceptDefinitionComponentAccessor>asList(conceptA, conceptD);

        List<IConceptDefinitionComponentAccessor> flattened = FhirUtilities.flattenConceptHierarchy(topLevel);

        // all concepts of the hierarchy are contained exactly once ...
        assertNotNull("flattened hierarchy must not be null", flattened);
        assertEquals("all concepts of the hierarchy must be flattened", 4, flattened.size());

        // ... in depth first order, keeping the original instances
        assertThat(flattened, Matchers.contains(Matchers.sameInstance(conceptA), Matchers.sameInstance(conceptB),
                Matchers.sameInstance(conceptC), Matchers.sameInstance(conceptD)));

        // an empty hierarchy stays empty
        List<IConceptDefinitionComponentAccessor> emptyResult = FhirUtilities
                .flattenConceptHierarchy(Collections.<IConceptDefinitionComponentAccessor>emptyList());
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
    }
}
