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
// public ImmutableList<IElementTreeNode> getSlices()
public class ElementTreeNode_getSlices_7_STest {

    @Test
    public void testGetSlices() {
        // The node is built on top of an element definition accessor; the mock provides
        // a fully controlled (i.e. empty) definition, so no slices can be resolved.
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);

        ElementTreeNode node = new ElementTreeNode(accessor);

        // getSlices() must never hand out null - it always returns an (immutable) list.
        assertNotNull("getSlices() must never return null", node.getSlices());

        // Without any sliced definitions the resulting slice list is empty.
        assertTrue("a node without slicing must report no slices", node.getSlices().isEmpty());
        assertThat(node.getSlices(), Matchers.hasSize(0));

        // Repeated calls must deliver a consistent view of the slices.
        assertEquals("getSlices() must be stable between calls",
                node.getSlices(), node.getSlices());
    }
}
