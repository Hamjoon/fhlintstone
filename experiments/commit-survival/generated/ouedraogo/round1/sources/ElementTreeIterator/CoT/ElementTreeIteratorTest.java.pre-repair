package de.fhlintstone.fhir.elements;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import de.fhlintstone.fhir.elements.ElementTreeIterator;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.fhir.elements.IElementTreeNode;

import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit tests for {@link ElementTreeIterator}, which performs a depth-first pre-order
 * traversal of an {@link IElementTree}.
 */
public class ElementTreeIteratorTest {

    /* ================================================================== */
    /* Test helpers / minimal deterministic node implementation           */
    /* ================================================================== */

    /**
     * Minimal, side-effect free node used to build test trees. Only the behaviour that the
     * iterator relies on ({@link #getChildren()}, {@link #getId()}) matters here.
     */
    private static class TestNode implements IElementTreeNode {

        private final String id;
        private final List<IElementTreeNode> children = new ArrayList<>();
        private int childrenAccessCount = 0;

        TestNode(String id, IElementTreeNode... initialChildren) {
            this.id = id;
            this.children.addAll(Arrays.asList(initialChildren));
        }

        int childrenAccessCount() {
            return this.childrenAccessCount;
        }

        void addChild(IElementTreeNode child) {
            this.children.add(child);
        }

        @Override
        public IElementTree getTree() {
            return null;
        }

        @Override
        public String getId() {
            return this.id;
        }

        @Override
        public String getLocalName() {
            return this.id;
        }

        @Override
        public Optional<String> getSliceName() {
            return Optional.empty();
        }

        @Override
        public IElementDefinitionAccessor getSnapshotElement() {
            return null;
        }

        @Override
        public Optional<IElementDefinitionAccessor> getDifferentialElement() {
            return Optional.empty();
        }

        @Override
        public Optional<IElementDefinitionAccessor> getBaseElement() {
            return Optional.empty();
        }

        @Override
        public ElementBaseRelationship getBaseRelationship() {
            return null;
        }

        @Override
        public Optional<IElementTreeNode> getParent() {
            return Optional.empty();
        }

        @Override
        public boolean hasChildren() {
            return !this.children.isEmpty();
        }

        @Override
        public ImmutableList<IElementTreeNode> getChildren() {
            this.childrenAccessCount++;
            return ImmutableList.copyOf(this.children);
        }

        @Override
        public Optional<IElementTreeNode> getChild(String localName) {
            return this.children.stream()
                    .filter(candidate -> Objects.equals(candidate.getLocalName(), localName))
                    .findFirst();
        }

        @Override
        public boolean hasSlices() {
            return false;
        }

        @Override
        public ImmutableList<IElementTreeNode> getSlices() {
            return ImmutableList.of();
        }

        @Override
        public Optional<IElementTreeNode> getSlice(String name) {
            return Optional.empty();
        }
    }

    /** A node that fails while its children are being read. */
    private static class FailingChildrenNode extends TestNode {

        FailingChildrenNode(String id) {
            super(id);
        }

        @Override
        public ImmutableList<IElementTreeNode> getChildren() {
            throw new IllegalStateException("children are not available");
        }
    }

    /**
     * root
     * |- a
     * |  |- a1
     * |  |- a2
     * |     |- a2x
     * |- b
     * |- c
     *    |- c1
     *       |- c1a
     *       |- c1b
     */
    private static TestNode sampleTree() {
        TestNode a2x = new TestNode("a2x");
        TestNode a2 = new TestNode("a2", a2x);
        TestNode a1 = new TestNode("a1");
        TestNode a = new TestNode("a", a1, a2);
        TestNode b = new TestNode("b");
        TestNode c1a = new TestNode("c1a");
        TestNode c1b = new TestNode("c1b");
        TestNode c1 = new TestNode("c1", c1a, c1b);
        TestNode c = new TestNode("c", c1);
        return new TestNode("root", a, b, c);
    }

    /** Deterministic balanced tree: 1 + b + b^2 + ... nodes, all ids unique. */
    private static TestNode buildBalancedTree(int depth, int branching, String prefix) {
        if (depth <= 0) {
            return new TestNode(prefix + "-leaf");
        }
        TestNode node = new TestNode(prefix);
        for (int i = 0; i < branching; i++) {
            node.addChild(buildBalancedTree(depth - 1, branching, prefix + "-" + i));
        }
        return node;
    }

    /** A chain of {@code length} nodes: node-0 -> node-1 -> ... -> node-(length-1). */
    private static TestNode buildChain(int length) {
        TestNode root = new TestNode("node-" + (length - 1));
        for (int i = length - 2; i >= 0; i--) {
            root = new TestNode("node-" + i, root);
        }
        return root;
    }

    /** Drains the iterator into a list of node ids. */
    private static List<String> drainIds(ElementTreeIterator iterator) {
        List<String> ids = new ArrayList<>();
        while (iterator.hasNext()) {
            ids.add(iterator.next().getId());
        }
        return ids;
    }

    /** Independent (iterative) reference implementation of pre-order traversal. */
    private static List<String> referencePreOrder(IElementTreeNode root) {
        List<String> ids = new ArrayList<>();
        Deque<IElementTreeNode> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            IElementTreeNode node = stack.pop();
            ids.add(node.getId());
            List<IElementTreeNode> children = new ArrayList<>(node.getChildren());
            for (int i = children.size() - 1; i >= 0; i--) {
                stack.push(children.get(i));
            }
        }
        return ids;
    }

    private static int countNodes(IElementTreeNode root) {
        int count = 0;
        Deque<IElementTreeNode> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            IElementTreeNode node = stack.pop();
            count++;
            for (IElementTreeNode child : node.getChildren()) {
                stack.push(child);
            }
        }
        return count;
    }

    /* ================================================================== */
    /* Basic functionality                                                */
    /* ================================================================== */

    @Test
    public void constructorSeedsTheIteratorWithTheRootNode() {
        TestNode root = sampleTree();

        ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertTrue("A freshly created iterator must report a next element", iterator.hasNext());
        assertSame(root, iterator.next());
    }

    @Test
    public void nextWalksTheTreeInDepthFirstPreOrder() {
        ElementTreeIterator iterator = new ElementTreeIterator(sampleTree());

        List<String> visited = drainIds(iterator);

        assertEquals(Arrays.asList("root", "a", "a1", "a2", "a2x", "b", "c", "c1", "c1a", "c1b"),
                visited);
    }

    @Test
    public void nextReturnsTheVerySameNodeInstances() {
        TestNode a2x = new TestNode("a2x");
        TestNode a2 = new TestNode("a2", a2x);
        TestNode a1 = new TestNode("a1");
        TestNode a = new TestNode("a", a1, a2);
        TestNode b = new TestNode("b");
        TestNode c1a = new TestNode("c1a");
        TestNode c1b = new TestNode("c1b");
        TestNode c1 = new TestNode("c1", c1a, c1b);
        TestNode c = new TestNode("c", c1);
        TestNode root = new TestNode("root", a, b, c);

        List<IElementTreeNode> expected = Arrays.asList(root, a, a1, a2, a2x, b, c, c1, c1a, c1b);
        ElementTreeIterator iterator = new ElementTreeIterator(root);

        int index = 0;
        while (iterator.hasNext()) {
            assertSame(expected.get(index++), iterator.next());
        }
        assertEquals(expected.size(), index);
    }

    @Test
    public void hasNextIsRepeatableAndDoesNotAdvanceTheTraversal() {
        ElementTreeIterator iterator = new ElementTreeIterator(new TestNode("solo"));

        assertTrue(iterator.hasNext());
        assertTrue(iterator.hasNext());
        assertTrue(iterator.hasNext());
        assertNotNull(iterator.next());
    }

    @Test
    public void hasNextAndNextCanBeInterleaved() {
        ElementTreeIterator iterator = new ElementTreeIterator(sampleTree());

        int visited = 0;
        while (iterator.hasNext()) {
            assertNotNull(iterator.next());
            visited++;
        }

        assertEquals(10, visited);
        assertFalse(iterator.hasNext());
    }

    @Test
    public void traversalMatchesAnIndependentReferenceTraversal() {
        TestNode tree = buildBalancedTree(4, 3, "n");

        List<String> actual = drainIds(new ElementTreeIterator(tree));
        List<String> expected = referencePreOrder(tree);

        assertEquals(expected, actual);
        assertEquals(countNodes(tree), actual.size());
    }

    @Test
    public void everyNodeIsDeliveredExactlyOnce() {
        TestNode tree = buildBalancedTree(3, 3, "n");
        ElementTreeIterator iterator = new ElementTreeIterator(tree);

        Map<String, Integer> occurrences = new HashMap<>();
        while (iterator.hasNext()) {
            String id = iterator.next().getId();
            occurrences.merge(id, 1, Integer::sum);
        }

        assertEquals(countNodes(tree), occurrences.size());
        for (Integer count : occurrences.values()) {
            assertEquals(Integer.valueOf(1), count);
        }
    }

    @Test
    public void partialConsumptionLeavesTheIteratorStillUsable() {
        ElementTreeIterator iterator = new ElementTreeIterator(sampleTree());

        assertEquals("root", iterator.next().getId());
        assertEquals("a", iterator.next().getId());
        assertEquals("a1", iterator.next().getId());

        assertTrue(iterator.hasNext());
        List<String> rest = drainIds(iterator);
        assertEquals(Arrays.asList("a2", "a2x", "b", "c", "c1", "c1a", "c1b"), rest);
    }

    @Test
    public void siblingOrderIsPreserved() {
        List<TestNode> children = new ArrayList<>();
        TestNode root = new TestNode("root");
        for (int i = 0; i < 25; i++) {
            TestNode child = new TestNode("child-" + i);
            children.add(child);
            root.addChild(child);
        }

        List<String> visited = drainIds(new ElementTreeIterator(root));

        List<String> expected = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            expected.add("child-" + i);
        }
        assertEquals(expected, visited);
    }

    @Test
    public void deeplyNestedChainsAreTraversedWithoutRecursionErrors() {
        int depth = 5000;
        ElementTreeIterator iterator = new ElementTreeIterator(buildChain(depth));

        List<String> visited = drainIds(iterator);

        assertEquals(depth, visited.size());
        assertEquals("node-0", visited.get(0));
        assertEquals("node-" + (depth - 1), visited.get(depth - 1));
    }

    @Test
    public void wideTreesAreTraversedCompletely() {
        TestNode root = new TestNode("root");
        for (int i = 0; i < 1000; i++) {
            root.addChild(new TestNode("leaf-" + i, new TestNode("grandchild-" + i)));
        }

        List<String> visited = drainIds(new ElementTreeIterator(root));

        assertEquals(2001, visited.size());
        assertEquals("root", visited.get(0));
        assertEquals("leaf-0", visited.get(1));
        assertEquals("grandchild-0", visited.get(2));
        assertEquals("leaf-999", visited.get(1999));
        assertEquals("grandchild-999", visited.get(2000));
    }

    @Test
    public void traversalDoesNotModifyTheUnderlyingTree() {
        TestNode root = sampleTree();
        int childCountBefore = root.getChildren().size();

        List<String> firstPass = drainIds(new ElementTreeIterator(root));
        List<String> secondPass = drainIds(new ElementTreeIterator(root));

        assertEquals(childCountBefore, root.getChildren().size());
        assertEquals(firstPass, secondPass);
    }

    @Test
    public void childrenAreReadExactlyOncePerVisitedNode() {
        TestNode left = new TestNode("left");
        TestNode right = new TestNode("right");
        TestNode root = new TestNode("root", left, right);

        drainIds(new ElementTreeIterator(root));

        assertEquals(1, root.childrenAccessCount());
        assertEquals(1, left.childrenAccessCount());
        assertEquals(1, right.childrenAccessCount());
    }

    @Test
    public void twoIteratorsOverTheSameTreeAreIndependent() {
        TestNode root = sampleTree();

        ElementTreeIterator first = new ElementTreeIterator(root);
        ElementTreeIterator second = new ElementTreeIterator(root);

        assertEquals("root", first.next().getId());
        assertEquals("a", first.next().getId());

        assertTrue(second.hasNext());
        assertEquals(referencePreOrder(root), drainIds(second));
    }

    /* ================================================================== */
    /* Edge cases and exception handling                                  */
    /* ================================================================== */

    @Test
    public void constructorRejectsANullRootNode() {
        try {
            new ElementTreeIterator(null);
            fail("Expected a NullPointerException for a null root node");
        } catch (NullPointerException expected) {
            // expected: ArrayDeque.addFirst(null) refuses null elements
        }
    }

    @Test
    public void hasNextIsFalseOnceTheTreeHasBeenFullyConsumed() {
        ElementTreeIterator iterator = new ElementTreeIterator(new TestNode("only"));

        assertTrue(iterator.hasNext());
        iterator.next();

        assertFalse(iterator.hasNext());
        assertFalse(iterator.hasNext());
    }

    @Test
    public void nextOnAnExhaustedIteratorThrowsNoSuchElementException() {
        ElementTreeIterator iterator = new ElementTreeIterator(new TestNode("only"));
        iterator.next();

        try {
            iterator.next();
            fail("Expected a NoSuchElementException from an exhausted iterator");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    @Test
    public void repeatedCallsOnAnExhaustedIteratorStayConsistent() {
        ElementTreeIterator iterator = new ElementTreeIterator(sampleTree());
        while (iterator.hasNext()) {
            iterator.next();
        }

        for (int i = 0; i < 3; i++) {
            assertFalse(iterator.hasNext());
            try {
                iterator.next();
                fail("Expected a NoSuchElementException on call number " + (i + 1));
            } catch (NoSuchElementException expected) {
                // expected
            }
        }
    }

    @Test
    public void removeIsNotSupported() {
        ElementTreeIterator iterator = new ElementTreeIterator(sampleTree());

        try {
            iterator.remove();
            fail("Expected an UnsupportedOperationException from remove()");
        } catch (UnsupportedOperationException expected) {
            // expected: Iterator.remove() is not overridden
        }
    }

    @Test
    public void forEachRemainingVisitsAllNodesInPreOrderAndExhaustsTheIterator() {
        ElementTreeIterator iterator = new ElementTreeIterator(sampleTree());
        List<String> collected = new ArrayList<>();

        iterator.forEachRemaining(node -> collected.add(node.getId()));

        assertEquals(Arrays.asList("root", "a", "a1", "a2", "a2x", "b", "c", "c1", "c1a", "c1b"),
                collected);
        assertFalse(iterator.hasNext());
    }

    @Test
    public void forEachRemainingRejectsANullConsumer() {
        ElementTreeIterator iterator = new ElementTreeIterator(new TestNode("solo"));

        try {
            iterator.forEachRemaining(null);
            fail("Expected a NullPointerException for a null consumer");
        } catch (NullPointerException expected) {
            // expected: Iterator.forEachRemaining() contract
        }
    }

    @Test
    public void failuresRaisedWhileReadingChildrenPropagateFromNext() {
        FailingChildrenNode root = new FailingChildrenNode("broken");
        ElementTreeIterator iterator = new ElementTreeIterator(root);

        assertTrue(iterator.hasNext());
        try {
            iterator.next();
            fail("Expected the failure raised by getChildren() to propagate");
        } catch (IllegalStateException expected) {
            // expected
        }

        // The failing node has already been popped, so nothing is left to visit.
        assertFalse(iterator.hasNext());
        try {
            iterator.next();
            fail("Expected a NoSuchElementException after the failed node was consumed");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }

    @Test
    public void childrenAddedBeforeANodeIsExpandedAreStillPickedUp() {
        TestNode root = new TestNode("root");
        ElementTreeIterator iterator = new ElementTreeIterator(root);

        TestNode lateChild = new TestNode("late");
        root.addChild(lateChild);

        List<IElementTreeNode> visited = new ArrayList<>();
        while (iterator.hasNext()) {
            visited.add(iterator.next());
        }

        assertEquals(2, visited.size());
        assertSame(root, visited.get(0));
        assertSame(lateChild, visited.get(1));
    }

    @Test
    public void nodesWithoutChildrenDoNotDisturbTheRemainingTraversal() {
        TestNode lonelyLeft = new TestNode("left");
        TestNode middle = new TestNode("middle");
        TestNode lonelyRight = new TestNode("right");
        TestNode root = new TestNode("root", lonelyLeft, middle, lonelyRight);

        List<String> visited = drainIds(new ElementTreeIterator(root));

        assertEquals(Arrays.asList("root", "left", "middle", "right"), visited);
    }

    @Test
    public void iteratorHandlesATreeWhereEveryLevelHasASingleChild() {
        int depth = 200;
        TestNode root = new TestNode("root");
        TestNode current = root;
        for (int i = 0; i < depth; i++) {
            TestNode child = new TestNode("level-" + i);
            current.addChild(child);
            current = child;
        }

        List<String> visited = drainIds(new ElementTreeIterator(root));

        assertEquals(depth + 1, visited.size());
        assertEquals("root", visited.get(0));
        assertEquals("level-" + (depth - 1), visited.get(depth));
    }
}
