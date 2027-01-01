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

// de.fhlintstone.fhir.elements.ElementTreeNode
// public boolean hasChildren()
public class ElementTreeNode_hasChildren_2_STest {

    @Test
    public void testHasChildren() {
        // Arrange: a tree node that is backed by an element definition accessor
        // but that carries no subordinate elements at all.
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);

        ElementTreeNode elementTreeNode = new ElementTreeNode(accessor);

        // Act
        boolean hasChildren = elementTreeNode.hasChildren();

        // Assert: a freshly created node without any child nodes reports no children.
        assertNotNull("hasChildren() must return a definite statement.", Boolean.valueOf(hasChildren));
        assertFalse("A node without child nodes must not report that it has children.", hasChildren);
    }
}
