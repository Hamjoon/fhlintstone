// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public boolean hasChildren()
// @Override
//     public boolean hasChildren() {
//         return !this.childNodes.isEmpty();
//     }
public class ElementTreeNode_hasChildren_2_SBTest {

    @Test
    public void testHasChildren() {
        // A freshly created tree node has no child nodes yet,
        // therefore hasChildren() must report false.
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        ElementTreeNode node = new ElementTreeNode(accessor);

        assertFalse("A newly created ElementTreeNode must not report any children.",
                node.hasChildren());
    }
}
