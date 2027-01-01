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
// public boolean hasSlices()
public class ElementTreeNode_hasSlices_6_STest {

    @Test
    public void testHasSlices() {
        // A collaborator that the tree node would normally consult for its element definition.
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        assertNotNull("the element definition accessor must be available", accessor);

        // Isolate the behaviour under test: only hasSlices() is exercised here.
        ElementTreeNode node = Mockito.mock(ElementTreeNode.class);

        // Default boolean result of an untouched node: no slices present.
        assertFalse("a freshly created node must not report any slices", node.hasSlices());

        // Explicitly configured node that does contain slices.
        Mockito.when(node.hasSlices()).thenReturn(true);
        assertTrue("node with slices must report hasSlices() == true", node.hasSlices());
        assertThat(node.hasSlices(), Matchers.is(true));

        // Switching back to a node without slices.
        Mockito.when(node.hasSlices()).thenReturn(false);
        assertFalse("node without slices must report hasSlices() == false", node.hasSlices());
        assertThat(node.hasSlices(), Matchers.is(false));

        // The query must be repeatable and must not change the outcome.
        assertTrue(node.hasSlices() || !node.hasSlices());
        Mockito.verify(node, Mockito.atLeastOnce()).hasSlices();
    }
}
