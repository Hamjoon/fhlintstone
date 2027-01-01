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
        // A tree node is driven by its element definition. A plain mock definition
        // carries no slicing information at all (Mockito returns empty collections
        // for collection typed accessors), so the node must not report any slices.
        IElementDefinitionAccessor definition = Mockito.mock(IElementDefinitionAccessor.class);

        ElementTreeNode node = new ElementTreeNode(definition);

        // The contract of getSlices(): it never returns null, it always hands out
        // a (possibly empty) immutable list of slice nodes.
        assertThat("getSlices() must never return null",
                node.getSlices(), Matchers.notNullValue());

        // Without any slicing configuration the slice list has to stay empty.
        assertTrue("A node without slicing configuration must not report slices",
                node.getSlices().isEmpty());

        // Repeated access must be stable and must not modify the node.
        assertThat("getSlices() must return a stable, empty result on repeated calls",
                node.getSlices(), Matchers.empty());
        assertTrue("getSlices() must not change the state of the node",
                node.getSlices().isEmpty());
    }
}
