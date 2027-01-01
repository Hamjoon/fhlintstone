package de.fhlintstone.fhir.elements;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;


import org.junit.Test;
import org.junit.Before;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElementTreeIteratorTest {

    /* ------------------------------------------------------------
     *  Minimal stub implementations required for the tests.
     *  They fulfil only the contract used by ElementTreeIterator.
     * ------------------------------------------------------------ */
    private static class SimpleElementTree implements IElementTree {
        // No behaviour needed for the iterator tests.
    }

    private static class SimpleElementDefinitionAccessor implements IElementDefinitionAccessor {
        // No behaviour needed for the iterator tests.
    }

    private static class SimpleElementBaseRelationship implements ElementBaseRelationship {
        // No behaviour needed for the iterator tests.
    }

    /** Very small immutable list that supports the operations used by the iterator. */
    private static class SimpleImmutableList<T> implements Iterable<T> {
        private final List<T> internal;

        SimpleImmutableList(List<T> list) {
            this.internal = Collections.unmodifiableList(new ArrayList<>(list));
        }

        /** Returns a new list with the elements in reverse order. */
        SimpleImmutableList<T> reverse() {
            List<T> rev = new ArrayList<>(internal);
            Collections.reverse(rev);
            return new SimpleImmutableList<>(rev);
        }

        @Override
        public Iterator<T> iterator() {
            return internal.iterator();
        }

        /** Helper for the tests – creates an immutable list from var‑args. */
        @SafeVarargs
        static <T> SimpleImmutableList<T> of(T... elements) {
            return new SimpleImmutableList<>(Arrays.asList(elements));
        }
    }

    /** Minimal concrete implementation of IElementTreeNode required for traversal. */
    private static class SimpleElementTreeNode implements IElementTreeNode {
        private final String id;
        private final SimpleImmutableList<IElementTreeNode> children;
        private final IElementTree tree = new SimpleElementTree();

        SimpleElementTreeNode(String id, IElementTreeNode... children) {
            this.id = id;
            // Cast is safe because we only ever store SimpleElementTreeNode instances.
            this.children = SimpleImmutableList.of(children);
        }

        @Override public IElementTree getTree() { return tree; }
        @Override public String getId() { return id; }
        @Override public String getLocalName() { return null; }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public IElementDefinitionAccessor getSnapshotElement() { return new SimpleElementDefinitionAccessor(); }
        @Override public Optional<IElementDefinitionAccessor> getDifferentialElement() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionAccessor> getBaseElement() { return Optional.empty(); }
        @Override public ElementBaseRelationship getBaseRelationship() { return new SimpleElementBaseRelationship(); }
        @Override public Optional<IElementTreeNode> getParent() { return Optional.empty(); }
        @Override public boolean hasChildren() { return !children.internal.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getChildren() { return (ImmutableList<IElementTreeNode>) children; }
        @Override public Optional<IElementTreeNode> getChild(String localName) { return Optional.empty(); }
        @Override public boolean hasSlices() { return false; }
        @Override public ImmutableList<IElementTreeNode> getSlices() { return SimpleImmutableList.of(); }
        @Override public Optional<IElementTreeNode> getSlice(String name) { return Optional.empty(); }
    }

    /* ------------------------------------------------------------
     *  Helper method to build a small deterministic tree.
     *
     *  Structure (pre‑order):
     *      root
     *        ├─ child1
     *        │    ├─ grandchild1
     *        │    └─ grandchild2
     *        └─ child2
     * ------------------------------------------------------------ */
    private IElementTreeNode buildSampleTree() {
        IElementTreeNode grandchild1 = new SimpleElementTreeNode("grandchild1");
        IElementTreeNode grandchild2 = new SimpleElementTreeNode("grandchild2");
        IElementTreeNode child1 = new SimpleElementTreeNode("child1", grandchild1, grandchild2);
        IElementTreeNode child2 = new SimpleElementTreeNode("child2");
        return new SimpleElementTreeNode("root", child1, child2);
    }

    /* ------------------------------------------------------------
     *  1️⃣  Basic functionality test – normal pre‑order traversal.
     * ------------------------------------------------------------ */
    @Test
    public void testPreOrderTraversal() {
        IElementTreeNode root = buildSampleTree();
        ElementTreeIterator it = new ElementTreeIterator(root);

        List<String> visited = new ArrayList<>();
        while (it.hasNext()) {
            visited.add(it.next().getId());
        }

        List<String> expected = Arrays.asList(
                "root",
                "child1",
                "grandchild1",
                "grandchild2",
                "child2"
        );
        assertEquals("Iterator should visit nodes in depth‑first pre‑order", expected, visited);
    }

    /* ------------------------------------------------------------
     *  2️⃣  Edge case – tree consisting of a single node.
     * ------------------------------------------------------------ */
    @Test
    public void testSingleNodeTree() {
        IElementTreeNode root = new SimpleElementTreeNode("only");
        ElementTreeIterator it = new ElementTreeIterator(root);

        assertTrue("hasNext should be true before first call to next()", it.hasNext());
        assertEquals("only", it.next().getId());
        assertFalse("hasNext should be false after the only element was consumed", it.hasNext());
    }

    /* ------------------------------------------------------------
     *  3️⃣  hasNext must be idempotent – calling it repeatedly does not
     *       advance the iterator.
     * ------------------------------------------------------------ */
    @Test
    public void testHasNextIdempotent() {
        IElementTreeNode root = buildSampleTree();
        ElementTreeIterator it = new ElementTreeIterator(root);

        assertTrue(it.hasNext());
        assertTrue(it.hasNext()); // second call should not change state
        assertEquals("root", it.next().getId());
    }

    /* ------------------------------------------------------------
     *  4️⃣  next() after exhaustion must throw NoSuchElementException.
     * ------------------------------------------------------------ */
    @Test(expected = NoSuchElementException.class)
    public void testNextThrowsWhenEmpty() {
        IElementTreeNode root = new SimpleElementTreeNode("lonely");
        ElementTreeIterator it = new ElementTreeIterator(root);

        // consume the only element
        it.next();
        // now iterator is empty – next() should throw
        it.next();
    }

    /* ------------------------------------------------------------
     *  5️⃣  Verify that children are processed in the original order.
     *      The implementation pushes a reversed list onto a stack;
     *      this test ensures the reversal logic works as intended.
     * ------------------------------------------------------------ */
    @Test
    public void testChildrenOrderIsPreserved() {
        // Build a node with three children in a known order.
        IElementTreeNode childA = new SimpleElementTreeNode("A");
        IElementTreeNode childB = new SimpleElementTreeNode("B");
        IElementTreeNode childC = new SimpleElementTreeNode("C");
        IElementTreeNode root = new SimpleElementTreeNode("root", childA, childB, childC);

        ElementTreeIterator it = new ElementTreeIterator(root);
        List<String> order = new ArrayList<>();

        while (it.hasNext()) {
            order.add(it.next().getId());
        }

        // Expected pre‑order: root, A, B, C
        List<String> expected = Arrays.asList("root", "A", "B", "C");
        assertEquals(expected, order);
    }

    /* ------------------------------------------------------------
     *  6️⃣  Constructor receives a null root – should throw NPE.
     *      (Even though the original class does not explicitly check,
     *       the stack.addFirst(null) will cause a NullPointerException
     *       when the iterator is used.)
     * ------------------------------------------------------------ */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullRoot() {
        // Passing null is illegal – the subsequent call to hasNext()
        // will trigger the NPE when the deque attempts to handle null.
        new ElementTreeIterator(null);
    }
}
