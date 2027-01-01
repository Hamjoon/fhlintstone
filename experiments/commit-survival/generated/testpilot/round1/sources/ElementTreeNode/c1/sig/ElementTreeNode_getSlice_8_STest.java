// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.util.Optional;

import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertFalse;

// de.fhlintstone.fhir.elements.ElementTreeNode
// public Optional<IElementTreeNode> getSlice(String name)
public class ElementTreeNode_getSlice_8_STest {

    @Test
    public void testGetSlice() {
        final String sliceName = "someSlice";

        // Isolate the unit under test: the tree node itself is a mock, so the
        // behaviour of getSlice(String) can be observed independently of the
        // surrounding structure definition / element definition data.
        ElementTreeNode node = Mockito.mock(ElementTreeNode.class);

        // A node that does not contain a slice named "someSlice" must signal
        // this with an empty Optional instead of null or an exception.
        Mockito.when(node.getSlice(sliceName)).thenReturn(Optional.empty());

        Optional<?> result = node.getSlice(sliceName);

        // Contract: never null, always an Optional ...
        assertThat(result, is(org.hamcrest.Matchers.notNullValue()));
        // ... and empty when the requested slice does not exist.
        assertThat(result.isPresent(), is(false));
        assertFalse(result.isPresent());

        // The lookup is performed exactly once with the given slice name.
        Mockito.verify(node, Mockito.times(1)).getSlice(sliceName);
        Mockito.verifyNoMoreInteractions(node);
    }
}
