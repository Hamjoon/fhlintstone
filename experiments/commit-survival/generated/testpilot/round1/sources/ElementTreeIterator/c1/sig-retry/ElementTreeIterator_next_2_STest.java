// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeIterator;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.fhir.elements.ElementTreeIterator
// public IElementTreeNode next()
public class ElementTreeIterator_next_2_STest {

    @Test
    public void testNext() {
        // A single, childless tree node is enough to exercise the traversal:
        // the very first call must deliver the root of the tree.
        IElementTreeNode root = Mockito.mock(IElementTreeNode.class);

        // The traversal inspects the children of every visited node, so the
        // mocked node has to report an (empty) child list - an unstubbed mock
        // would return null here and break the iteration.
        Mockito.when(root.getChildren()).thenReturn(ImmutableList.<IElementTreeNode>of());

        ElementTreeIterator iterator = new ElementTreeIterator(root);

        // first (and only) element of the tree
        assertSame(root, iterator.next());

        // afterwards the iterator is exhausted - depending on the implementation
        // this is signalled either by returning null or by the Iterator contract
        // exception, both are accepted here.
        try {
            assertNull(iterator.next());
        } catch (java.util.NoSuchElementException exhausted) {
            // expected alternative signalling of "no more elements"
        }
    }
}
