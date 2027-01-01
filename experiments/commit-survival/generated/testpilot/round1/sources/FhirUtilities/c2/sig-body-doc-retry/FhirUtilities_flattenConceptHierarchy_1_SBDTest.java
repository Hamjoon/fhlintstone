// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.FhirUtilities;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FhirUtilities_flattenConceptHierarchy_1_SBDTest {

    /**
     * Creates a mocked concept definition component accessor that reports the given child concepts.
     */
    private static IConceptDefinitionComponentAccessor newConcept(
            final List<IConceptDefinitionComponentAccessor> childConcepts) {
        final IConceptDefinitionComponentAccessor accessor =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(accessor.getChildConcept())
                .thenReturn(ImmutableList.<IConceptDefinitionComponentAccessor>copyOf(childConcepts));
        return accessor;
    }

    @Test
    public void testFlattenConceptHierarchy() {
        // an empty hierarchy stays empty
        assertThat(FhirUtilities.flattenConceptHierarchy(
                        Collections.<IConceptDefinitionComponentAccessor>emptyList()),
                Matchers.empty());

        // a single concept without children is returned unchanged
        final IConceptDefinitionComponentAccessor lonely =
                newConcept(Collections.<IConceptDefinitionComponentAccessor>emptyList());
        assertThat(FhirUtilities.flattenConceptHierarchy(Arrays.asList(lonely)),
                Matchers.contains(lonely));

        // build a small tree:
        //   root1 -> childA -> grandChild
        //   root2 -> childB
        final IConceptDefinitionComponentAccessor grandChild =
                newConcept(Collections.<IConceptDefinitionComponentAccessor>emptyList());
        final IConceptDefinitionComponentAccessor childA =
                newConcept(Arrays.asList(grandChild));
        final IConceptDefinitionComponentAccessor childB =
                newConcept(Collections.<IConceptDefinitionComponentAccessor>emptyList());
        final IConceptDefinitionComponentAccessor root1 =
                newConcept(Arrays.asList(childA));
        final IConceptDefinitionComponentAccessor root2 =
                newConcept(Arrays.asList(childB));

        final List<IConceptDefinitionComponentAccessor> topLevel = Arrays.asList(root1, root2);

        final List<IConceptDefinitionComponentAccessor> flattened =
                FhirUtilities.flattenConceptHierarchy(topLevel);

        // breadth first: both top level concepts come first, then their children, then the grandchildren
        assertThat(flattened, Matchers.contains(root1, root2, childA, childB, grandChild));
        assertEquals(5, flattened.size());

        // every concept of the hierarchy occurs exactly once
        assertThat(flattened, Matchers.hasItem(root1));
        assertThat(flattened, Matchers.hasItem(root2));
        assertThat(flattened, Matchers.hasItem(childA));
        assertThat(flattened, Matchers.hasItem(childB));
        assertThat(flattened, Matchers.hasItem(grandChild));

        // the input list must not be modified
        assertEquals(2, topLevel.size());
        assertThat(topLevel, Matchers.contains(root1, root2));

        // the child accessors were queried
        Mockito.verify(root1).getChildConcept();
        Mockito.verify(root2).getChildConcept();
        Mockito.verify(childA).getChildConcept();
        Mockito.verify(childB).getChildConcept();
        Mockito.verify(grandChild).getChildConcept();
    }
}
