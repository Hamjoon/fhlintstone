package de.fhlintstone.fhir;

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

public class FhirUtilities_flattenConceptHierarchy_1_SDTest {

    @Test
    public void testFlattenConceptHierarchy() {
        // Leaf node: no children.
        IConceptDefinitionComponentAccessor leaf =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(leaf.getConcept())
                .thenReturn(Collections.<IConceptDefinitionComponentAccessor>emptyList());

        // Middle node: has the leaf as its only child.
        IConceptDefinitionComponentAccessor middle =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(middle.getConcept())
                .thenReturn(Collections.singletonList(leaf));

        // Sibling leaf node: no children.
        IConceptDefinitionComponentAccessor sibling =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(sibling.getConcept())
                .thenReturn(Collections.<IConceptDefinitionComponentAccessor>emptyList());

        // Root node: has the middle node and the sibling leaf as children.
        IConceptDefinitionComponentAccessor root =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(root.getConcept())
                .thenReturn(Arrays.asList(middle, sibling));

        List<IConceptDefinitionComponentAccessor> input =
                Collections.singletonList(root);

        com.google.common.collect.ImmutableList<IConceptDefinitionComponentAccessor> result =
                FhirUtilities.flattenConceptHierarchy(input);

        // Depth-first, pre-order traversal: root, middle, leaf, sibling.
        assertThat(result, Matchers.contains(root, middle, leaf, sibling));
    }
}
