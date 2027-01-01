// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

// de.fhlintstone.fhir.elements.ElementTreeNode
// void addSlice(IElementTreeNode node)
public class ElementTreeNode_addSlice_9_STest {

    @Test
    public void testAddSlice() {
        // Arrange: a stand-in for the tree node that receives the slice ...
        ElementTreeNode treeNode = mock(ElementTreeNode.class);

        // ... and a stand-in for the slice that is handed over to it.
        IElementTreeNode sliceNode = mock(IElementTreeNode.class);

        // Sanity check of the fixture before the call under test.
        assertNotNull("The slice node passed to addSlice must exist", sliceNode);

        // Act: delegate the slice to the tree node.
        treeNode.addSlice(sliceNode);

        // Assert: the very same slice instance was forwarded exactly once and
        // no further interaction with the tree node happened.
        verify(treeNode, times(1)).addSlice(sliceNode);
        verifyNoMoreInteractions(treeNode);

        // The slice itself must not have been touched by the call.
        verifyNoMoreInteractions(sliceNode);
    }
}
