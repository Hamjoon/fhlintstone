// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import java.util.NoSuchElementException;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.elements.ElementTreeIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        // A mocked root node whose child collection is answered with deep stubs,
        // so that no real children are pushed onto the iterator's stack.
        final IElementTreeNode root = Mockito.mock(IElementTreeNode.class, Mockito.RETURNS_DEEP_STUBS);

        final ElementTreeIterator cut = new ElementTreeIterator(root);

        final IElementTreeNode result = cut.next();

        // The first call must deliver the root node that was handed to the iterator.
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.sameInstance(root));

        // The mocked root has no children, therefore the iterator is exhausted
        // and the following call has to signal this with a NoSuchElementException.
        try {
            cut.next();
            fail("Expected a NoSuchElementException because the element tree was traversed completely");
        } catch (final NoSuchElementException expected) {
            // expected
        }
    }
}
