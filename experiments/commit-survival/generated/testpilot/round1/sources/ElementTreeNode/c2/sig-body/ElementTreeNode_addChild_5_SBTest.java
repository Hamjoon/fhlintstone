// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

// de.fhlintstone.fhir.elements.ElementTreeNode
// void addChild(IElementTreeNode node)
// void addChild(IElementTreeNode node) {
//         logger.entry(node);
//         this.childNodes.add(node);
//         this.nodeListCache.invalidate(NodeListKey.CHILDREN);
//         this.childByLocalNameCache.invalidate(node.getLocalName());
//         logger.exit();
//     }
public class ElementTreeNode_addChild_5_SBTest {

    @Test
    public void testAddChild() throws Exception {
        // given
        ElementTreeNode node = new ElementTreeNode();

        IElementTreeNode firstChild = Mockito.mock(IElementTreeNode.class);
        Mockito.when(firstChild.getLocalName()).thenReturn("first");

        IElementTreeNode secondChild = Mockito.mock(IElementTreeNode.class);
        Mockito.when(secondChild.getLocalName()).thenReturn("second");

        // when
        node.addChild(firstChild);
        node.addChild(secondChild);

        // then - both nodes are appended, in insertion order
        List<IElementTreeNode> childNodes = readChildNodes(node);
        assertNotNull("the child node list must not be null", childNodes);
        assertThat(childNodes.size(), Matchers.is(2));
        assertThat(childNodes, Matchers.contains(firstChild, secondChild));

        // then - the local name of every added child is taken into account
        //       (used to invalidate the childByLocalName cache)
        Mockito.verify(firstChild).getLocalName();
        Mockito.verify(secondChild).getLocalName();
    }

    /**
     * Reads the internal child node list of the given tree node.
     */
    @SuppressWarnings("unchecked")
    private static List<IElementTreeNode> readChildNodes(ElementTreeNode node) throws Exception {
        Field childNodesField = ElementTreeNode.class.getDeclaredField("childNodes");
        childNodesField.setAccessible(true);
        return (List<IElementTreeNode>) childNodesField.get(node);
    }
}
