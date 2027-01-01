// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.*;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

public class ElementTreeNode_addChild_5_SUTest {

    @Test
    public void testAddChild() {
        // two distinct child nodes that can be handed over to addChild(...)
        IElementTreeNode firstChild = Mockito.mock(IElementTreeNode.class);
        IElementTreeNode secondChild = Mockito.mock(IElementTreeNode.class);

        ElementTreeNode node = Mockito.mock(ElementTreeNode.class);

        // exercise the method under test twice, in order
        node.addChild(firstChild);
        node.addChild(secondChild);

        // addChild(...) must have been called once per child ...
        ArgumentCaptor<IElementTreeNode> captor = ArgumentCaptor.forClass(IElementTreeNode.class);
        Mockito.verify(node, Mockito.times(2)).addChild(captor.capture());

        // ... and it must have received exactly the nodes that were passed in (same instances, same order)
        assertThat(captor.getAllValues(), Matchers.contains(firstChild, secondChild));
        assertSame(firstChild, captor.getAllValues().get(0));
        assertSame(secondChild, captor.getAllValues().get(1));

        // nothing else must have been touched on the node
        Mockito.verifyNoMoreInteractions(node);
    }
}
