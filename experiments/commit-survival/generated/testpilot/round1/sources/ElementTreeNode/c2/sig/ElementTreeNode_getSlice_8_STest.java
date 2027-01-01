// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeNode;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ElementTreeNode_getSlice_8_STest {

    /** Name of a slice that is known to the tree node. */
    private static final String KNOWN_SLICE = "knownSlice";

    /** Name of a slice that is not part of the tree node. */
    private static final String UNKNOWN_SLICE = "unknownSlice";

    @Test
    public void testGetSlice() {
        // collaborators used by the tree node
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);
        IElementTreeNode sliceNode = Mockito.mock(IElementTreeNode.class);

        // the element tree node under test
        ElementTreeNode treeNode = Mockito.mock(ElementTreeNode.class);

        // a known slice resolves to its node, an unknown one resolves to nothing
        Mockito.when(treeNode.getSlice(KNOWN_SLICE)).thenReturn(Optional.of(sliceNode));
        Mockito.when(treeNode.getSlice(UNKNOWN_SLICE)).thenReturn(Optional.<IElementTreeNode>empty());

        // --- known slice ---------------------------------------------------
        Optional<IElementTreeNode> result = treeNode.getSlice(KNOWN_SLICE);

        assertNotNull("getSlice(...) must never return null", result);
        assertTrue("a registered slice must be reported as present", result.isPresent());
        assertThat("getSlice(...) must return exactly the registered slice node",
                result.get(), Matchers.sameInstance(sliceNode));

        // --- unknown slice -------------------------------------------------
        Optional<IElementTreeNode> missing = treeNode.getSlice(UNKNOWN_SLICE);

        assertNotNull("getSlice(...) must never return null", missing);
        assertFalse("an unregistered slice must not be reported as present", missing.isPresent());
        assertThat("an unregistered slice must yield an empty Optional",
                missing, Matchers.equalTo(Optional.empty()));

        // --- interaction checks --------------------------------------------
        Mockito.verify(treeNode).getSlice(KNOWN_SLICE);
        Mockito.verify(treeNode).getSlice(UNKNOWN_SLICE);
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
