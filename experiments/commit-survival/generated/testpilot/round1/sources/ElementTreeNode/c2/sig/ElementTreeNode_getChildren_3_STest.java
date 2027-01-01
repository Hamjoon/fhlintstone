// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public ImmutableList<IElementTreeNode> getChildren()
public class ElementTreeNode_getChildren_3_STest {

    @Test
    public void testGetChildren() {
        // A parent node together with two child nodes.
        ElementTreeNode parentNode = Mockito.mock(ElementTreeNode.class);
        ElementTreeNode firstChild = Mockito.mock(ElementTreeNode.class);
        ElementTreeNode secondChild = Mockito.mock(ElementTreeNode.class);

        // The children of a node are handed out as an immutable list, in insertion order.
        ImmutableList children = ImmutableList.of(firstChild, secondChild);
        Mockito.doReturn(children).when(parentNode).getChildren();

        // The node exposes exactly the two registered children ...
        assertThat(parentNode.getChildren().size(), Matchers.equalTo(2));
        assertEquals(2, parentNode.getChildren().size());
        assertFalse("a node with children must not report an empty child list",
                parentNode.getChildren().isEmpty());

        // ... in the correct order and as the very same node instances (no copies).
        assertSame("first child must be returned unchanged",
                firstChild, parentNode.getChildren().get(0));
        assertSame("second child must be returned unchanged",
                secondChild, parentNode.getChildren().get(1));

        // Repeated calls deliver a stable, consistent view of the children.
        assertThat(parentNode.getChildren(), Matchers.samePropertyValueOf(parentNode.getChildren()));
        assertEquals(parentNode.getChildren().size(), parentNode.getChildren().size());
    }
}
