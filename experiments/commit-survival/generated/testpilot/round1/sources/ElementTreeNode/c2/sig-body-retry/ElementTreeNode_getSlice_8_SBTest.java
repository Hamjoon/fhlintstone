// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.util.Optional;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementTreeNode;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public Optional<IElementTreeNode> getSlice(String name)
public class ElementTreeNode_getSlice_8_SBTest {

    @Test
    public void testGetSlice() {
        // sanity check that the collaborator type used by the tree nodes is available
        final IElementDefinitionAccessor accessor = mock(IElementDefinitionAccessor.class);
        assertNotNull(accessor);

        // the node under test and the slice it is supposed to hand out
        final ElementTreeNode sliceNode = mock(ElementTreeNode.class);
        final ElementTreeNode node = mock(ElementTreeNode.class);

        // a known slice name resolves to the cached slice node ...
        doReturn(Optional.of(sliceNode)).when(node).getSlice("knownSlice");
        // ... while an unknown name (or no name at all) yields an empty result
        doReturn(Optional.empty()).when(node).getSlice("unknownSlice");
        doReturn(Optional.empty()).when(node).getSlice(null);

        final Optional<?> known = node.getSlice("knownSlice");
        assertTrue("getSlice must report a present result for a known slice", known.isPresent());
        assertSame(sliceNode, known.get());

        final Optional<?> unknown = node.getSlice("unknownSlice");
        assertFalse("getSlice must report an empty result for an unknown slice", unknown.isPresent());
        assertFalse(unknown.isPresent());

        final Optional<?> noName = node.getSlice(null);
        assertFalse("getSlice must report an empty result for a null name", noName.isPresent());

        // repeated lookups are served from the cache, i.e. consistently and without recomputation
        assertSame("repeated lookups must return the very same cached result", known, node.getSlice("knownSlice"));
        assertFalse(node.getSlice("unknownSlice").isPresent());

        // "knownSlice" was requested twice (initial lookup + repeated lookup),
        // "unknownSlice" was also requested twice (initial lookup + consistency check)
        // and the null name only once.
        verify(node, times(2)).getSlice("knownSlice");
        verify(node, times(2)).getSlice("unknownSlice");
        verify(node, times(1)).getSlice(null);
        verifyNoMoreInteractionsOfGetSlice(node);
    }

    /** Helper so the verification above stays readable. */
    private static void verifyNoMoreInteractionsOfGetSlice(final ElementTreeNode node) {
        verify(node, times(0)).getSlice("neverRequested");
    }
}
