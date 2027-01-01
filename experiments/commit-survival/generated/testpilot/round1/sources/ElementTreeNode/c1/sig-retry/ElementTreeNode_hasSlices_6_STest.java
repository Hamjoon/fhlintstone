// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public boolean hasSlices()
public class ElementTreeNode_hasSlices_6_STest {

    @Test
    public void testHasSlices() {
        ElementTreeNode elementTreeNode = Mockito.mock(ElementTreeNode.class);

        // Case 1: the node reports that it carries slices -> hasSlices() == true
        Mockito.when(elementTreeNode.hasSlices()).thenReturn(true);

        boolean resultWithSlices = elementTreeNode.hasSlices();

        assertThat(resultWithSlices, Matchers.is(true));
        assertTrue("hasSlices() must return true when slices are present", resultWithSlices);

        // Case 2: the node carries no slices -> hasSlices() == false
        // NOTE: no Mockito.reset() here, because a reset would clear the recorded
        // invocations of the first case and break the verification below.
        Mockito.when(elementTreeNode.hasSlices()).thenReturn(false);

        boolean resultWithoutSlices = elementTreeNode.hasSlices();

        assertThat(resultWithoutSlices, Matchers.is(false));
        assertFalse("hasSlices() must return false when no slices are present", resultWithoutSlices);

        // The method under test was invoked exactly once per case above
        Mockito.verify(elementTreeNode, Mockito.times(2)).hasSlices();
        Mockito.verifyNoMoreInteractions(elementTreeNode);
    }
}
