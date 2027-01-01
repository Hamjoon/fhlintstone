
package de.fhlintstone.fhir.elements;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.fhir.elements.ElementTreeIterator;
import de.fhlintstone.fhir.elements.IElementTreeNode;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Tests for {@link ElementTreeIterator}, the depth-first pre-order (NLR) iterator over an
 * {@link IElementTree}.
 *
 * <p>The class under test is {@code final} and its only constructor is package private, so this
 * test intentionally lives in {@code de.fhlintstone.fhir.elements}. The iterator touches exactly
 * two members of {@link IElementTreeNode}: {@code getChildren()} (whose result is reversed and
 * pushed onto the stack) and {@code getId()} (used here for readable assertions). Because no
 * concrete {@code IElementTreeNode} implementation or factory is part of the public API surface,
 * minimal Mockito doubles are used - they never stand in for the behaviour under test, and the
 * children list handed back is a real immutable list instance, because the iterator calls
 * {@code getChildren().reverse()} on it.</p>
 */
public class ElementTreeIteratorTest {

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /**
     * Creates a test node identified by {@code id} and carrying the given children.
     */
    private static IElementTreeNode node(String id, IElementTreeNode... children) {
        final IElementTreeNode node = Mockito.mock(IElementTreeNode.class);
        Mockito.when(node.getId()).thenReturn(id);
        Mockito.when(node.getChildren()).thenReturn(childrenOf(children));
        return node;
    }

    /**
     * A real (immutable) list instance is mandatory here: the iterator invokes
     * {@code reverse()} on whatever {@code getChildren()} returns.
     */
    private static ImmutableList<IElementTreeNode> childrenOf(IElementTreeNode... children) {
        return ImmutableList.copyOf(Arrays.asList(children));
    }

    /** Drains the iterator and collects the nodes in visitation order. */
    private static List<IElementTreeNode> drain(final Iterator<IElementTreeNode> iterator) {
        final List<IElementTreeNode> drained = new ArrayList<>();
        while (iterator.hasNext()) {
            drained.add(iterator.next());
        }
        return drained;
    }

    /** Collects the ids of all nodes an iterator yields, in visitation order. */
    private static List<String> idsOf(final Iterator<IElementTreeNode> iterator) {
        final List<String> ids = new ArrayList<>();
        for (final IElementTreeNode node : drain(iterator)) {
            ids.add(node.getId());
        }
        return ids;
    }

    /** Asserts that {@code next()} reports exhaustion according to the {@link Iterator} contract. */
    private static void assertNextThrows(final ElementTreeIterator iterator) {
        try {
            iterator.next();
            fail("Expected a NoSuchElementException, but next() returned normally");
        } catch (final NoSuchElementException expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------
    // Construction / hasNext()
    // ------------------------------------------------------------------

    @Test
    public void constructorSeedsTheIteratorWithTheRootElement() {
        final IElementTreeNode root = node("root");

        final ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertTrue("A freshly created iterator must offer the root element", iterator.hasNext());
    }

    @Test
    public void hasNextIsRepeatableAndDoesNotConsume() {
        final IElementTreeNode child = node("child");
        final IElementTreeNode root = node("root", child);
        final ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertTrue(iterator.hasNext());
        assertTrue(iterator.hasNext());
        assertTrue(iterator.hasNext());

        assertSame("The first element must be the root", root, iterator.next());
        assertTrue("The child must still be pending", iterator.hasNext());

        assertSame(child, iterator.next());
        assertFalse(iterator.hasNext());
    }

    // ------------------------------------------------------------------
    // next() - typical traversal behaviour
    // ------------------------------------------------------------------

    @Test
    public void nextReturnsTheRootElementFirst() {
        final IElementTreeNode root = node("root");

        final ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertSame(root, iterator.next());
        assertFalse("A childless tree is exhausted after the root", iterator.hasNext());
    }

    @Test
    public void iteratesDepthFirstPreOrder() {
        //      root
        //     /    \
        //    a      b
        //          |
        //          c
        final IElementTreeNode c = node("c");
        final IElementTreeNode b = node("b", c);
        final IElementTreeNode a = node("a");
        final IElementTreeNode root = node("root", a, b);

        final ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertThat(idsOf(iterator), Matchers.contains("root", "a", "b", "c"));
    }

    @Test
    public void siblingsAreVisitedInDocumentOrder() {
        final IElementTreeNode root = node("root", node("first"), node("second"), node("third"));

        final ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertThat("The reverse()/addFirst pairing must preserve document order",
                idsOf(iterator), Matchers.contains("root", "first", "second", "third"));
    }

    @Test
    public void iteratesASingleDeepBranch() {
        final IElementTreeNode level5 = node("level-5");
        final IElementTreeNode level4 = node("level-4", level5);
        final IElementTreeNode level3 = node("level-3", level4);
        final IElementTreeNode level2 = node("level-2", level3);
        final IElementTreeNode level1 = node("level-1", level2);

        final ElementTreeIterator iterator = new ElementTreeIterator(level1);

        assertThat(idsOf(iterator),
                Matchers.contains("level-1", "level-2", "level-3", "level-4", "level-5"));
    }

    @Test
    public void iteratesWideAndDeepBranchesInPreOrder() {
        //        w
        //     /  |  \
        //    p   q   rr
        //    |       |  \
        //    p1      r1  r2
        //            |
        //            r1a
        final IElementTreeNode p1 = node("p1");
        final IElementTreeNode p = node("p", p1);
        final IElementTreeNode q = node("q");
        final IElementTreeNode r1a = node("r1a");
        final IElementTreeNode r1 = node("r1", r1a);
        final IElementTreeNode r2 = node("r2");
        final IElementTreeNode rr = node("rr", r1, r2);
        final IElementTreeNode root = node("w", p, q, rr);

        final ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertThat(idsOf(iterator),
                Matchers.contains("w", "p", "p1", "q", "rr", "r1", "r1a", "r2"));
    }

    @Test
    public void visitsEveryNodeExactlyOnce() {
        final IElementTreeNode b2a = node("b2a");
        final IElementTreeNode b1 = node("b1");
        final IElementTreeNode b2 = node("b2", b2a);
        final IElementTreeNode b = node("b", b1, b2);
        final IElementTreeNode a1 = node("a1");
        final IElementTreeNode a = node("a", a1);
        final IElementTreeNode root = node("r0", a, b);

        final List<IElementTreeNode> visited = drain(new ElementTreeIterator(root));

        assertEquals(7, visited.size());
        assertEquals("No node may be yielded twice",
                7L, visited.stream().map(IElementTreeNode::getId).distinct().count());

        final List<String> ids = new ArrayList<>();
        visited.forEach(each -> ids.add(each.getId()));
        assertThat(ids, Matchers.contains("r0", "a", "a1", "b", "b1", "b2", "b2a"));
    }

    @Test
    public void iteratorsOverTheSameRootAreIndependent() {
        final IElementTreeNode root = node("root", node("child"));

        final ElementTreeIterator first = new ElementTreeIterator(root);
        final ElementTreeIterator second = new ElementTreeIterator(root);

        assertThat(idsOf(first), Matchers.contains("root", "child"));
        assertFalse("The first iterator is exhausted", first.hasNext());

        assertTrue("The traversal state is per iterator, the second one still starts at the root",
                second.hasNext());
        assertSame(root, second.next());
        assertTrue(second.hasNext());
    }

    // ------------------------------------------------------------------
    // Exhaustion / error handling
    // ------------------------------------------------------------------

    @Test
    public void hasNextIsFalseAfterTheTreeHasBeenConsumed() {
        final ElementTreeIterator iterator = new ElementTreeIterator(node("root", node("child")));

        assertTrue(iterator.hasNext());
        iterator.next();
        assertTrue(iterator.hasNext());
        iterator.next();

        assertFalse(iterator.hasNext());
        assertFalse("hasNext() stays false once exhausted", iterator.hasNext());
    }

    @Test
    public void nextBeyondTheLastElementThrowsNoSuchElementException() {
        final ElementTreeIterator iterator = new ElementTreeIterator(node("root"));
        assertSame(node("ignored"), iterator.next());

        assertFalse(iterator.hasNext());
        assertNextThrows(iterator);
    }

    @Test
    public void nextKeepsThrowingWhileTheIteratorIsExhausted() {
        final IElementTreeNode root = node("root", node("child"));
        final ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertSame(root, iterator.next());
        assertFalse(iterator.hasNext());

        assertNextThrows(iterator);
        assertNextThrows(iterator);
        assertNextThrows(iterator);

        assertFalse("Failed next() calls must not corrupt the traversal state", iterator.hasNext());
    }

    @Test
    public void constructorRejectsANullRootElement() {
        try {
            new ElementTreeIterator(null);
            fail("Expected a NullPointerException for a null root element");
        } catch (final NullPointerException expected) {
            // ArrayDeque refuses null elements -> the constructor fails fast
            assertNotNull(expected);
        }
    }

    @Test
    public void removeIsUnsupported() {
        final ElementTreeIterator iterator = new ElementTreeIterator(node("root", node("child")));

        try {
            iterator.remove();
            fail("Expected an UnsupportedOperationException");
        } catch (final UnsupportedOperationException expected) {
            // Inherited default implementation of Iterator#remove()
            assertNotNull(expected);
        }

        assertTrue("A failed remove() must not consume anything", iterator.hasNext());
    }
}

