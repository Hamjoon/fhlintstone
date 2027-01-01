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
import java.util.function.Consumer;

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
    @SuppressWarnings("unchecked")
    public void testNext() {
        // --- build a small tree: root -> [childOne, childTwo] (both leaves) ---
        //
        // IElementTreeNode#getChildren() does not return a java.util.List but an
        // ImmutableList, therefore the returned containers cannot simply be
        // replaced by ArrayList instances (that caused the
        // WrongTypeOfReturnValue error).  Deep stubs are used instead: every
        // intermediate container of the fluent chain
        // getChildren() -> reverse() -> forEach(...) is mocked automatically,
        // so the tree can be steered without knowing the concrete container type.
        final IElementTreeNode childOne =
                Mockito.mock(IElementTreeNode.class, Mockito.RETURNS_DEEP_STUBS);
        final IElementTreeNode childTwo =
                Mockito.mock(IElementTreeNode.class, Mockito.RETURNS_DEEP_STUBS);
        final IElementTreeNode root =
                Mockito.mock(IElementTreeNode.class, Mockito.RETURNS_DEEP_STUBS);

        // the reversed view of the root's children hands out the children in
        // reverse document order - exactly what the iterator pushes onto its stack
        final List<IElementTreeNode> reversedChildren = Arrays.asList(childTwo, childOne);

        Mockito.doAnswer(invocation -> {
            final Consumer<IElementTreeNode> action =
                    (Consumer<IElementTreeNode>) invocation.getArguments()[0];
            for (final IElementTreeNode child : reversedChildren) {
                action.accept(child);
            }
            return null;
        }).when(root.getChildren().reverse()).forEach(Mockito.any());

        // the leaves have no children at all -> their deep stubbed 'forEach'
        // simply does nothing, which keeps them leaves

        final ElementTreeIterator iterator = new ElementTreeIterator(root);

        // the root is handed out first ...
        assertTrue(iterator.hasNext());
        assertSame(root, iterator.next());

        // ... afterwards the children were pushed in reverse order, so they are
        // returned in their original document order (depth first, pre-order):
        // addFirst(childTwo) -> [childTwo], addFirst(childOne) -> [childOne, childTwo]
        assertSame(childOne, iterator.next());
        assertSame(childTwo, iterator.next());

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
        Mockito.verify(root, Mockito.atLeastOnce()).getChildren();
        Mockito.verify(childOne, Mockito.atLeastOnce()).getChildren();
        Mockito.verify(childTwo, Mockito.atLeastOnce()).getChildren();
    }
}
