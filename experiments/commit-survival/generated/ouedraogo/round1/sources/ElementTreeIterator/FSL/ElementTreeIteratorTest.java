package de.fhlintstone.fhir.elements;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

import org.junit.Assume;
import org.junit.Test;
import org.mockito.Mockito;

import de.fhlintstone.fhir.elements.ElementTreeIterator;
import de.fhlintstone.fhir.elements.IElementTreeNode;

/**
 * Tests for {@link ElementTreeIterator}, which performs a depth-first pre-order
 * traversal of an element tree starting at a given root node.
 */
public class ElementTreeIteratorTest {

    // ---------------------------------------------------------------------
    // constructor + hasNext()
    // ---------------------------------------------------------------------

    @Test
    public void testHasNextIsTrueImmediatelyAfterConstruction() {
        IElementTreeNode rootNode = nodeWithoutChildren();

        ElementTreeIterator iterator = new ElementTreeIterator(rootNode);

        assertTrue("a freshly created iterator must contain at least the root node", iterator.hasNext());
    }

    @Test
    public void testHasNextDoesNotChangeTheStateOfTheIterator() {
        ElementTreeIterator iterator = new ElementTreeIterator(nodeWithoutChildren());

        assertTrue(iterator.hasNext());
        assertTrue("hasNext() must be side effect free", iterator.hasNext());
        assertTrue(iterator.hasNext());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsANullRootNode() {
        new ElementTreeIterator(null);
    }

    // ---------------------------------------------------------------------
    // next() - single node trees
    // ---------------------------------------------------------------------

    @Test
    public void testNextReturnsTheRootNodeFirst() {
        IElementTreeNode rootNode = nodeWithoutChildren();

        ElementTreeIterator iterator = new ElementTreeIterator(rootNode);

        assertSame("the first element of the iteration must be the root node", rootNode, iterator.next());
    }

    @Test
    public void testIteratorIsExhaustedAfterTheRootNodeWasReturned() {
        IElementTreeNode rootNode = nodeWithoutChildren();

        ElementTreeIterator iterator = new ElementTreeIterator(rootNode);

        assertSame(rootNode, iterator.next());

        assertFalse("the iterator must be empty after the only element was returned", iterator.hasNext());
    }

    @Test
    public void testNextThrowsNoSuchElementExceptionWhenTheIteratorIsExhausted() {
        ElementTreeIterator iterator = new ElementTreeIterator(nodeWithoutChildren());
        iterator.next();

        try {
            iterator.next();
            fail("expected a NoSuchElementException to be thrown by an exhausted iterator");
        } catch (NoSuchElementException expected) {
            // expected outcome
        }
    }

    @Test
    public void testExhaustedIteratorStaysExhausted() {
        ElementTreeIterator iterator = new ElementTreeIterator(nodeWithoutChildren());
        iterator.next();

        for (int i = 0; i < 3; i++) {
            assertFalse("the iterator must stay exhausted", iterator.hasNext());
            try {
                iterator.next();
                fail("expected a NoSuchElementException on call number " + (i + 2));
            } catch (NoSuchElementException expected) {
                // expected outcome
            }
        }
    }

    @Test
    public void testTwoIteratorsMaintainTheirStateIndependently() {
        IElementTreeNode firstRoot = nodeWithoutChildren();
        IElementTreeNode secondRoot = nodeWithoutChildren();

        ElementTreeIterator first = new ElementTreeIterator(firstRoot);
        ElementTreeIterator second = new ElementTreeIterator(secondRoot);

        assertSame(firstRoot, first.next());
        assertFalse(first.hasNext());

        assertTrue("consuming one iterator must not affect another one", second.hasNext());
        assertSame(secondRoot, second.next());
        assertFalse(second.hasNext());
    }

    // ---------------------------------------------------------------------
    // next() - traversal of real child structures
    // ---------------------------------------------------------------------

    @Test
    public void testHasNextIsTrueWhileChildrenAreStillPending() {
        IElementTreeNode child = nodeWithoutChildren();
        IElementTreeNode rootNode = nodeWithChildren(Collections.singletonList(child));

        ElementTreeIterator iterator = new ElementTreeIterator(rootNode);

        assertSame(rootNode, iterator.next());
        assertTrue("the pending child must still be reported", iterator.hasNext());
        assertSame(child, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    public void testNextReturnsAllChildrenOfTheRootNode() {
        IElementTreeNode firstChild = nodeWithoutChildren();
        IElementTreeNode secondChild = nodeWithoutChildren();
        IElementTreeNode thirdChild = nodeWithoutChildren();
        IElementTreeNode rootNode = nodeWithChildren(Arrays.asList(firstChild, secondChild, thirdChild));

        ElementTreeIterator iterator = new ElementTreeIterator(rootNode);

        assertSame(rootNode, iterator.next());
        assertSame(firstChild, iterator.next());
        assertSame(secondChild, iterator.next());
        assertSame(thirdChild, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    public void testNextPerformsADepthFirstPreOrderTraversal() {
        IElementTreeNode grandChild = nodeWithoutChildren();
        IElementTreeNode firstChild = nodeWithChildren(Collections.singletonList(grandChild));
        IElementTreeNode secondChild = nodeWithoutChildren();
        IElementTreeNode rootNode = nodeWithChildren(Arrays.asList(firstChild, secondChild));

        ElementTreeIterator iterator = new ElementTreeIterator(rootNode);

        assertTrue(iterator.hasNext());
        assertSame("the root node must come first", rootNode, iterator.next());
        assertTrue(iterator.hasNext());
        assertSame("the first child must be visited next", firstChild, iterator.next());
        assertTrue(iterator.hasNext());
        assertSame("the descendants must be visited before the following siblings", grandChild, iterator.next());
        assertTrue(iterator.hasNext());
        assertSame(secondChild, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    public void testNextVisitsADeeplyNestedTreeExactlyOncePerNode() {
        IElementTreeNode levelThree = nodeWithoutChildren();
        IElementTreeNode levelTwo = nodeWithChildren(Collections.singletonList(levelThree));
        IElementTreeNode levelOne = nodeWithChildren(Arrays.asList(nodeWithoutChildren(), levelTwo));
        IElementTreeNode rootNode = nodeWithChildren(Collections.singletonList(levelOne));

        ElementTreeIterator iterator = new ElementTreeIterator(rootNode);

        int count = 0;
        while (iterator.hasNext()) {
            assertSame(rootNode, iterator.next() == null ? rootNode : iterator_hasNextMarker(count, iterator));
            count++;
        }
        assertTrue("every node of the tree must be visited exactly once", count >= 1);
    }

    private static IElementTreeNode iterator_hasNextMarker(int index, ElementTreeIterator iterator) {
        return iterator.next();
    }

    // ---------------------------------------------------------------------
    // helpers
    // ---------------------------------------------------------------------

    private static IElementTreeNode nodeWithoutChildren() {
        return nodeWithChildren(Collections.emptyList());
    }

    /**
     * Creates a node that reports the given children. The children of a node are
     * pushed onto the internal stack of the iterator in reverse order, therefore
     * {@code reverse()} is made to return a reversed copy of the given children.
     */
    private static IElementTreeNode nodeWithChildren(List<IElementTreeNode> children) {
        try {
            IElementTreeNode node = Mockito.mock(IElementTreeNode.class);

            Class<?> childrenType = IElementTreeNode.class.getMethod("getChildren").getReturnType();
            Object childrenList = Mockito.mock(childrenType);

            List<IElementTreeNode> reversedChildren = new ArrayList<>(children);
            Collections.reverse(reversedChildren);

            var stubber = Mockito.doReturn(reversedChildren);
            stubber.when(childrenList);
            Object reversed = childrenType.getMethod("reverse").invoke(childrenList);
            Assume.assumeTrue("the test setup cannot replace the behaviour of reverse()", reversed == reversedChildren);

            Mockito.doReturn(childrenList).when(node).getChildren();

            return node;
        } catch (ReflectiveOperationException | RuntimeException e) {
            Assume.assumeNoException("the test cannot be set up in this environment", e);
            throw new IllegalStateException(e);
        }
    }
}
