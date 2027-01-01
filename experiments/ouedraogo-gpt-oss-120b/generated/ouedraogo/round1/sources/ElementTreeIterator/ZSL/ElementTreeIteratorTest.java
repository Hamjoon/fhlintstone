package de.fhlintstone.fhir.elements;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;


import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.Consumer;
import java.util.NoSuchElementException;

/**
 * Unit tests for {@link ElementTreeIterator}.
 *
 * The tests use simple concrete implementations of the library interfaces
 * (see the inner classes {@code SimpleNode}, {@code SimpleTree} and
 * {@code ImmutableList}) so that no external mocking frameworks are required.
 */
public class ElementTreeIteratorTest {

    /** Simple immutable list implementation sufficient for the iterator tests. */
    private static final class ImmutableList<T> implements Iterable<T> {
        private final List<T> backing;

        private ImmutableList(List<T> backing) {
            this.backing = Collections.unmodifiableList(new ArrayList<>(backing));
        }

        /** Factory method used by the test nodes. */
        static <T> ImmutableList<T> of(List<T> list) {
            return new ImmutableList<>(list);
        }

        /** Returns a new {@code ImmutableList} with the elements in reverse order. */
        ImmutableList<T> reverse() {
            List<T> rev = new ArrayList<>(backing);
            Collections.reverse(rev);
            return new ImmutableList<>(rev);
        }

        @Override
        public Iterator<T> iterator() {
            return backing.iterator();
        }

        /** Convenience for {@code forEach} used by {@link ElementTreeIterator}. */
        void forEach(Consumer<? super T> action) {
            backing.forEach(action);
        }

        /** Returns true if the list contains no elements. */
        boolean isEmpty() {
            return backing.isEmpty();
        }

        @Override
        public String toString() {
            return backing.toString();
        }
    }

    /** Minimal stub of {@link IElementTree}. No behavior is required for the iterator. */
    private static final class SimpleTree implements IElementTree {
        // No methods to implement for the current test suite.
    }

    /**
     * Simple concrete implementation of {@link IElementTreeNode}.
     * Only the methods required for the iterator logic are fully implemented;
     * the rest return harmless default values.
     */
    private static final class SimpleNode implements IElementTreeNode {
        private final String id;
        private final String localName;
        private final SimpleNode parent;
        private final List<SimpleNode> children = new ArrayList<>();

        SimpleNode(String id, String localName) {
            this(id, localName, null);
        }

        SimpleNode(String id, String localName, SimpleNode parent) {
            this.id = id;
            this.localName = localName;
            this.parent = parent;
        }

        /** Adds a child to this node and returns the child for convenience. */
        SimpleNode addChild(SimpleNode child) {
            children.add(child);
            return child;
        }

        @Override public IElementTree getTree() { return new SimpleTree(); }
        @Override public String getId() { return id; }
        @Override public String getLocalName() { return localName; }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public IElementDefinitionAccessor getSnapshotElement() { return null; }
        @Override public Optional<IElementDefinitionAccessor> getDifferentialElement() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionAccessor> getBaseElement() { return Optional.empty(); }
        @Override public ElementBaseRelationship getBaseRelationship() { return null; }
        @Override public Optional<IElementTreeNode> getParent() { return Optional.ofNullable(parent); }
        @Override public boolean hasChildren() { return !children.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getChildren() {
            // Cast is safe because SimpleNode implements IElementTreeNode
            @SuppressWarnings("unchecked")
            List<IElementTreeNode> list = (List<IElementTreeNode>) (List<?>) children;
            return ImmutableList.of(list);
        }
        @Override public Optional<IElementTreeNode> getChild(String localName) {
            return children.stream()
                    .filter(c -> c.getLocalName().equals(localName))
                    .findFirst()
                    .map(c -> (IElementTreeNode) c);
        }
        @Override public boolean hasSlices() { return false; }
        @Override public ImmutableList<IElementTreeNode> getSlices() { return ImmutableList.of(Collections.emptyList()); }
        @Override public Optional<IElementTreeNode> getSlice(String name) { return Optional.empty(); }

        @Override public String toString() {
            return "Node(" + id + ")";
        }
    }

    /** Helper to build a small test tree:
     *
     * <pre>
     *        root
     *      /  |  \
     *    A    B   C
     *   / \
     *  D   E
     * </pre>
     */
    private SimpleNode buildSampleTree() {
        SimpleNode root = new SimpleNode("root", "root");
        SimpleNode nodeA = root.addChild(new SimpleNode("A", "A", root));
        SimpleNode nodeB = root.addChild(new SimpleNode("B", "B", root));
        SimpleNode nodeC = root.addChild(new SimpleNode("C", "C", root));

        nodeA.addChild(new SimpleNode("D", "D", nodeA));
        nodeA.addChild(new SimpleNode("E", "E", nodeA));

        return root;
    }

    @Test
    public void testHasNextAndPreOrderTraversal() {
        SimpleNode root = buildSampleTree();
        ElementTreeIterator it = new ElementTreeIterator(root);

        List<String> visited = new ArrayList<>();
        while (it.hasNext()) {
            IElementTreeNode node = it.next();
            visited.add(node.getId());
        }

        // Expected pre‑order (depth‑first) traversal
        List<String> expected = Arrays.asList("root", "A", "D", "E", "B", "C");
        assertEquals("Traversal order should follow depth‑first pre‑order", expected, visited);
    }

    @Test
    public void testHasNextAfterExhaustion() {
        SimpleNode root = new SimpleNode("solo", "solo");
        ElementTreeIterator it = new ElementTreeIterator(root);

        assertTrue("Iterator should have next before first call to next()", it.hasNext());
        assertEquals("solo", it.next().getId());

        assertFalse("Iterator should report no next after the only element is consumed", it.hasNext());

        // Subsequent calls to hasNext must continue to return false
        assertFalse(it.hasNext());
    }

    @Test(expected = NoSuchElementException.class)
    public void testNextThrowsWhenEmpty() {
        SimpleNode root = new SimpleNode("only", "only");
        ElementTreeIterator it = new ElementTreeIterator(root);

        // Consume the single element
        assertTrue(it.hasNext());
        it.next();

        // Now the iterator is empty – next() must throw
        it.next();
    }

    @Test
    public void testChildrenOrderIsReversedBeforeStackPush() {
        // Build a node with children in a known order: X, Y, Z
        SimpleNode root = new SimpleNode("root", "root");
        SimpleNode childX = root.addChild(new SimpleNode("X", "X", root));
        SimpleNode childY = root.addChild(new SimpleNode("Y", "Y", root));
        SimpleNode childZ = root.addChild(new SimpleNode("Z", "Z", root));

        // No grandchildren – we only care about the order of the direct children
        ElementTreeIterator it = new ElementTreeIterator(root);

        // First element is the root
        assertEquals("root", it.next().getId());

        // The iterator should now return children in the original order X, Y, Z
        // because the implementation reverses the list before pushing onto the stack.
        List<String> childOrder = new ArrayList<>();
        while (it.hasNext()) {
            childOrder.add(it.next().getId());
        }

        List<String> expected = Arrays.asList("X", "Y", "Z");
        assertEquals("Children should be visited in the original list order", expected, childOrder);
    }

    @Test
    public void testDeepTreeTraversal() {
        // Build a deeper tree:
        // root
        // └─ A
        //    └─ B
        //       └─ C
        SimpleNode root = new SimpleNode("root", "root");
        SimpleNode nodeA = root.addChild(new SimpleNode("A", "A", root));
        SimpleNode nodeB = nodeA.addChild(new SimpleNode("B", "B", nodeA));
        SimpleNode nodeC = nodeB.addChild(new SimpleNode("C", "C", nodeB));

        ElementTreeIterator it = new ElementTreeIterator(root);
        List<String> visited = new ArrayList<>();
        while (it.hasNext()) {
            visited.add(it.next().getId());
        }

        List<String> expected = Arrays.asList("root", "A", "B", "C");
        assertThat(visited, is(expected));
    }
}
