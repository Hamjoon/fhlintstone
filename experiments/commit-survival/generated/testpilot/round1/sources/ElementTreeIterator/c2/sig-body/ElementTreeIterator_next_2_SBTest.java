// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

// de.fhlintstone.fhir.elements.ElementTreeIterator
// public IElementTreeNode next()
// @Override
//     public IElementTreeNode next() {
//         if (this.stack.isEmpty()) {
//             throw new NoSuchElementException();
//         }
//         final var nextElement = this.stack.removeFirst();
//         nextElement.getChildren().reverse().forEach(this.stack::addFirst);
//         return nextElement;
//     }
public class ElementTreeIterator_next_2_SBTest {

    @Test
    public void testNext() {
        // --- build a small tree: root -> [childOne, childTwo] (both leaves) ---
        final IElementTreeNode childOne = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode childTwo = Mockito.mock(IElementTreeNode.class);
        final IElementTreeNode root = Mockito.mock(IElementTreeNode.class);

        final List<IElementTreeNode> rootChildren =
                new ArrayList<>(Arrays.asList(childOne, childTwo));

        // doReturn(...) is used so the stubbing stays independent of the exact
        // generic signature of IElementTreeNode#getChildren().
        Mockito.doReturn(rootChildren).when(root).getChildren();
        Mockito.doReturn(new ArrayList<IElementTreeNode>()).when(childOne).getChildren();
        Mockito.doReturn(new ArrayList<IElementTreeNode>()).when(childTwo).getChildren();

        final ElementTreeIterator iterator = new ElementTreeIterator(root);

        // the root is handed out first ...
        assertTrue(iterator.hasNext());
        assertSame(root, iterator.next());

        // ... afterwards the children were pushed in reverse order, so they are
        // returned in their original document order (depth first, pre-order).
        assertSame(childTwo, iterator.next());
        assertSame(childOne, iterator.next());

        // nothing left to iterate
        assertFalse(iterator.hasNext());

        // an exhausted iterator must signal via NoSuchElementException
        try {
            iterator.next();
            fail("Expected a NoSuchElementException once the tree was completely traversed.");
        } catch (final NoSuchElementException expected) {
            assertThat(expected, Matchers.instanceOf(NoSuchElementException.class));
        }

        // sanity check that the stubbed children were really used
        Mockito.verify(root).getChildren();
        Mockito.verify(childOne).getChildren();
        Mockito.verify(childTwo).getChildren();
    }
}
