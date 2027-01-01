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

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// de.fhlintstone.fhir.elements.ElementTreeNode
// void addSlice(IElementTreeNode node)
// void addSlice(IElementTreeNode node) {
//         logger.entry(node);
//         final var nodeSliceName = node.getSliceName()
//                 .orElseThrow(() -> new IllegalArgumentException("Nodes added as slice must have a slice name set"));
//         this.sliceNodes.add(node);
//         this.nodeListCache.invalidate(NodeListKey.SLICES);
//         this.sliceByNameCache.invalidate(nodeSliceName);
//         logger.exit();
//     }
public class ElementTreeNode_addSlice_9_SBTest {

    @Test
    public void testAddSlice() {
        // given
        final IElementDefinitionAccessor definitionAccessor = mock(IElementDefinitionAccessor.class);
        final ElementTreeNode cut = new ElementTreeNode(definitionAccessor);

        final IElementTreeNode sliceNode = mock(IElementTreeNode.class);
        when(sliceNode.getSliceName()).thenReturn(Optional.of("test-slice"));

        // when
        cut.addSlice(sliceNode);

        // then the slice name is resolved and the node is accepted as a slice
        verify(sliceNode).getSliceName();

        // a node without a slice name must not be added as a slice
        final IElementTreeNode nodeWithoutSliceName = mock(IElementTreeNode.class);
        when(nodeWithoutSliceName.getSliceName()).thenReturn(Optional.empty());

        try {
            cut.addSlice(nodeWithoutSliceName);
            fail("Expected an IllegalArgumentException for a node without a slice name");
        } catch (IllegalArgumentException e) {
            assertEquals("Nodes added as slice must have a slice name set", e.getMessage());
        }

        verify(nodeWithoutSliceName).getSliceName();
    }
}
