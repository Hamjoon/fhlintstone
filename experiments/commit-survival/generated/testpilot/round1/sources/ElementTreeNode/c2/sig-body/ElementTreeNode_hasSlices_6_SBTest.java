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
// @Override
//     public boolean hasSlices() {
//         return !this.sliceNodes.isEmpty();
//     }
public class ElementTreeNode_hasSlices_6_SBTest {

    @Test
    public void testHasSlices() {
        // A mocked element definition accessor is sufficient, because hasSlices()
        // only inspects the (initially empty) collection of slice nodes.
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);

        ElementTreeNode elementTreeNode = new ElementTreeNode(accessor);

        // No slice nodes have been added, therefore hasSlices() must report false.
        assertFalse("A newly created ElementTreeNode must not report any slices.",
                elementTreeNode.hasSlices());

        // The very same result is expected on a repeated call (no state is changed).
        assertThat(elementTreeNode.hasSlices(), Matchers.is(false));
    }
}
