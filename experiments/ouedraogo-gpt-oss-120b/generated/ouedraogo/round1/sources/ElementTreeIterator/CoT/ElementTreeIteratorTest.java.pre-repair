package de.fhlintstone.fhir.elements;

import de.fhlintstone.fhir.elements.ElementTreeIterator;
import de.fhlintstone.fhir.elements.IElementTreeNode;
import de.fhlintstone.fhir.elements.IElementTree;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.fhir.elements.ElementBaseRelationship;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import static org.junit.Assert.*;

public class ElementTreeIteratorTest {

    /** -----------------------------------------------------------------------
     *  Helper concrete implementations of the library interfaces.
     *  ---------------------------------------------------------------------*/

    /** Minimal stub for IElementTree – not used by the iterator itself. */
    private static class SimpleElementTree implements IElementTree {
        // all methods are irrelevant for the iterator tests; provide empty bodies
    }

    /** Minimal stub for IElementDefinitionAccessor – not used by the iterator. */
    private static class SimpleElementDefinitionAccessor implements IElementDefinitionAccessor {
        // empty implementation
    }

    /** Minimal stub for ElementBaseRelationship – not used by the iterator. */
    private static class SimpleElementBaseRelationship extends ElementBaseRelationship {
        // empty implementation
    }

    /**
     * Simple mutable implementation of {@link IElementTreeNode} that is sufficient
     * for building a tree structure needed by the iterator tests.
     */
    private static class SimpleElementTreeNode implements IElementTreeNode {
        private final String id;
        private final String localName;
        private final List<IElementTreeNode> children = new ArrayList<>();
        private SimpleElementTreeNode parent = null;

        SimpleElementTreeNode(String id, String localName) {
            this.id = id;
            this.localName = localName;
        }

        /** Adds a child and sets its parent reference. */
        SimpleElementTreeNode addChild(SimpleElementTreeNode child) {
            child.parent = this;
            this.children.add(child);
            return this;
        }

        @Override public IElementTree getTree() { return new SimpleElementTree(); }
        @Override public String getId() { return id; }
        @Override public String getLocalName() { return localName; }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public IElementDefinitionAccessor getSnapshotElement() { return new SimpleElementDefinitionAccessor(); }
        @Override public Optional<IElementDefinitionAccessor> getDifferentialElement() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionAccessor> getBaseElement() { return Optional.empty(); }
        @Override public ElementBaseRelationship getBaseRelationship() { return new SimpleElementBaseRelationship(); }
        @Override public Optional<IElementTreeNode> getParent() { return Optional.ofNullable(parent); }
        @Override public boolean hasChildren() { return !children.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getChildren() { return ImmutableList.copyOf(children); }
        @Override public Optional<IElementTreeNode> getChild(String localName) {
            return children.stream()
                    .filter(c -> c.getLocalName().equals(localName))
                    .findFirst();
        }
        @Override public boolean hasSlices() { return false; }
        @Override public ImmutableList<IElementTreeNode> getSlices() { return ImmutableList.of(); }
        @Override public Optional<IElementTreeNode> getSlice(String name) { return Optional.empty(); }
    }

    /** -----------------------------------------------------------------------
     *  Public methods of ElementTreeIterator (extracted)
     *  ---------------------------------------------------------------------*/
    // boolean hasNext()
    // IElementTreeNode next()

    /** -----------------------------------------------------------------------
     *  Basic functionality tests
     *  ---------------------------------------------------------------------*/

    @Test
    public void testHasNextIsTrueInitially() {
        SimpleElementTreeNode root = new SimpleElementTreeNode("root", "Root");
        ElementTreeIterator it = new ElementTreeIterator(root);
        assertTrue("Iterator should have next element when created with a non‑null root", it.hasNext());
    }

    @Test
    public void testNextReturnsRootAndAdvances() {
        SimpleElementTreeNode root = new SimpleElementTreeNode("root", "Root");
        ElementTreeIterator it = new ElementTreeIterator(root);
        IElementTreeNode first = it.next();
        assertEquals("Root", first.getId());
        assertFalse("After consuming the only element, hasNext should be false", it.hasNext());
    }

    @Test
    public void testPreOrderTraversalOrder() {
        // Build tree:
        //        root
        //       /    \
        //   childA  childB
        //    /
        // grandA1
        SimpleElementTreeNode root = new SimpleElementTreeNode("root", "Root");
        SimpleElementTreeNode childA = new SimpleElementTreeNode("A", "ChildA");
        SimpleElementTreeNode childB = new SimpleElementTreeNode("B", "ChildB");
        SimpleElementTreeNode grandA1 = new SimpleElementTreeNode("A1", "GrandA1");

        root.addChild(childA).addChild(childB);
        childA.addChild(grandA1);

        ElementTreeIterator it = new ElementTreeIterator(root);
        List<String> visited = new ArrayList<>();
        while (it.hasNext()) {
            visited.add(it.next().getId());
        }

        // Expected pre‑order: root, childA, grandA1, childB
        List<String> expected = List.of("root", "A", "A1", "B");
        assertEquals("Pre‑order traversal should follow NLR sequence", expected, visited);
    }

    @Test
    public void testHasNextBecomesFalseAfterFullIteration() {
        SimpleElementTreeNode root = new SimpleElementTreeNode("root", "Root");
        ElementTreeIterator it = new ElementTreeIterator(root);
        it.next(); // consume the sole element
        assertFalse("hasNext must be false after the only element has been consumed", it.hasNext());
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case and exception tests
     *  ---------------------------------------------------------------------*/

    @Test(expected = NoSuchElementException.class)
    public void testNextThrowsWhenNoElementsRemain() {
        SimpleElementTreeNode root = new SimpleElementTreeNode("root", "Root");
        ElementTreeIterator it = new ElementTreeIterator(root);
        it.next(); // first (and only) element
        // second call should trigger NoSuchElementException
        it.next();
    }

    @Test
    public void testIteratorOnNodeWithoutChildren() {
        SimpleElementTreeNode leaf = new SimpleElementTreeNode("leaf", "Leaf");
        ElementTreeIterator it = new ElementTreeIterator(leaf);
        assertTrue("Iterator should have next for a single leaf node", it.hasNext());
        IElementTreeNode node = it.next();
        assertEquals("leaf", node.getId());
        assertFalse("After leaf is consumed, iterator must report no further elements", it.hasNext());
    }

    @Test
    public void testChildrenOrderIsPreservedDuringTraversal() {
        // children added in order [first, second, third]
        SimpleElementTreeNode root = new SimpleElementTreeNode("root", "Root");
        SimpleElementTreeNode first = new SimpleElementTreeNode("1", "First");
        SimpleElementTreeNode second = new SimpleElementTreeNode("2", "Second");
        SimpleElementTreeNode third = new SimpleElementTreeNode("3", "Third");

        root.addChild(first).addChild(second).addChild(third);

        ElementTreeIterator it = new ElementTreeIterator(root);
        it.next(); // skip root

        List<String> order = new ArrayList<>();
        while (it.hasNext()) {
            order.add(it.next().getId());
        }

        // Because the iterator reverses the children before pushing onto the stack,
        // the resulting visitation order must match the original insertion order.
        List<String> expected = List.of("1", "2", "3");
        assertEquals("Children must be visited in the order they were added", expected, order);
    }

    @Test
    public void testIteratorHandlesDeeplyNestedStructureWithoutStackOverflow() {
        // Build a linear chain of 1000 nodes
        SimpleElementTreeNode root = new SimpleElementTreeNode("0", "Node0");
        SimpleElementTreeNode current = root;
        for (int i = 1; i <= 1000; i++) {
            SimpleElementTreeNode next = new SimpleElementTreeNode(String.valueOf(i), "Node" + i);
            current.addChild(next);
            current = next;
        }

        ElementTreeIterator it = new ElementTreeIterator(root);
        int count = 0;
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals("Iterator should traverse all 1001 nodes in a deep chain", 1001, count);
    }
}
