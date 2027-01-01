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

public class FhirUtilities_flattenConceptHierarchy_1_SBDTest {

    @Test
    public void testFlattenConceptHierarchy() {
        // Build a small hierarchy:
        //   parentOne
        //     |- childOne
        //     |    `- grandChild
        //     `- childTwo
        //   parentTwo (leaf)
        final IConceptDefinitionComponentAccessor grandChild =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor childOne =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor childTwo =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor parentOne =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        final IConceptDefinitionComponentAccessor parentTwo =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);

        Mockito.doReturn(Collections.singletonList(grandChild)).when(childOne).getChildConcept();
        Mockito.doReturn(Collections.<IConceptDefinitionComponentAccessor>emptyList()).when(childTwo).getChildConcept();
        Mockito.doReturn(Arrays.asList(childOne, childTwo)).when(parentOne).getChildConcept();
        Mockito.doReturn(Collections.<IConceptDefinitionComponentAccessor>emptyList()).when(parentTwo).getChildConcept();

        final List<IConceptDefinitionComponentAccessor> topLevel =
                new ArrayList<>(Arrays.asList(parentOne, parentTwo));

        final List<IConceptDefinitionComponentAccessor> flattened =
                FhirUtilities.flattenConceptHierarchy(topLevel);

        // All five concepts of the hierarchy are part of the result ...
        assertNotNull(flattened);
        assertThat(flattened.size(), Matchers.equalTo(5));
        assertThat(flattened, Matchers.contains(parentOne, parentTwo, childOne, childTwo, grandChild));

        // ... breadth first: a child is never placed before its own parent ...
        assertTrue(flattened.indexOf(childOne) > flattened.indexOf(parentOne));
        assertTrue(flattened.indexOf(grandChild) > flattened.indexOf(childOne));
        // ... and the second top level concept comes directly after the first one ...
        assertTrue(flattened.indexOf(parentTwo) == 1);
        assertTrue(flattened.indexOf(childOne) > flattened.indexOf(parentTwo));

        // ... every concept occurs exactly once ...
        assertEquals(5L, flattened.stream().distinct().count());

        // ... and the handed in list stays untouched ...
        assertThat(topLevel, Matchers.contains(parentOne, parentTwo));

        // A hierarchy without any concept results in an empty flattened list.
        final List<IConceptDefinitionComponentAccessor> emptyResult =
                FhirUtilities.flattenConceptHierarchy(new ArrayList<IConceptDefinitionComponentAccessor>());
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());

        // A single concept without children is returned unchanged.
        final List<IConceptDefinitionComponentAccessor> singleResult =
                FhirUtilities.flattenConceptHierarchy(new ArrayList<>(Collections.singletonList(parentTwo)));
        assertThat(singleResult, Matchers.contains(parentTwo));

        Mockito.verify(childOne).getChildConcept();
        Mockito.verify(childTwo).getChildConcept();
        Mockito.verify(parentOne).getChildConcept();
        Mockito.verify(parentTwo).getChildConcept();
    }
}
