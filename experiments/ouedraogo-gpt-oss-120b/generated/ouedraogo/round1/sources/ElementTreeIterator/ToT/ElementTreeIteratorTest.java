package de.fhlintstone.fhir.elements;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;


import org.junit.Test;
import org.junit.Before;

import java.util.*;
import java.util.function.Consumer;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ElementTreeIteratorTest {

    /**
     * Minimal stub for {@link de.fhlintstone.fhir.elements.ImmutableList}.
     * The real library provides this interface; we only need the methods
     * used by {@link ElementTreeIterator}.
     */
    private static class SimpleImmutableList<E> implements ImmutableList<E> {
        private final List<E> delegate;

        SimpleImmutableList(List<E> list) {
            this.delegate = Collections.unmodifiableList(new ArrayList<>(list));
        }

        @Override
        public ImmutableList<E> reverse() {
            List<E> rev = new ArrayList<>(delegate);
            Collections.reverse(rev);
            return new SimpleImmutableList<>(rev);
        }

        @Override
        public void forEach(Consumer<? super E> action) {
            delegate.forEach(action);
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        // The remaining methods of ImmutableList are not needed for the tests
        // and therefore are left with default (unsupported) implementations.
        @Override public int size() { throw new UnsupportedOperationException(); }
        @Override public boolean isEmpty() { throw new UnsupportedOperationException(); }
        @Override public boolean contains(Object o) { throw new UnsupportedOperationException(); }
        @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
        @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
        @Override public boolean containsAll(Collection<?> c) { throw new UnsupportedOperationException(); }
        @Override public E get(int index) { throw new UnsupportedOperationException(); }
        @Override public int indexOf(Object o) { throw new UnsupportedOperationException(); }
        @Override public int lastIndexOf(Object o) { throw new UnsupportedOperationException(); }
        @Override public ListIterator<E> listIterator() { throw new UnsupportedOperationException(); }
        @Override public ListIterator<E> listIterator(int index) { throw new UnsupportedOperationException(); }
        @Override public List<E> subList(int fromIndex, int toIndex) { throw new UnsupportedOperationException(); }
    }

    /**
     * Very small concrete implementation of {@link IElementTreeNode} that
     * only implements the methods required for traversal.
     */
    private static class SimpleNode implements IElementTreeNode {
        private final String id;
        private final String localName;
        private final SimpleImmutableList<IElementTreeNode> children;
        private final Optional<IElementTreeNode> parent;

        SimpleNode(String id, String localName, List<IElementTreeNode> children, IElementTreeNode parent) {
            this.id = id;
            this.localName = localName;
            this.children = new SimpleImmutableList<>(children);
            this.parent = Optional.ofNullable(parent);
        }

        // ----- Boiler‑plate methods not relevant for the iterator -----------------

        @Override public IElementTree getTree() { throw new UnsupportedOperationException(); }
        @Override public String getId() { return id; }
        @Override public String getLocalName() { return localName; }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public IElementDefinitionAccessor getSnapshotElement() { throw new UnsupportedOperationException(); }
        @Override public Optional<IElementDefinitionAccessor> getDifferentialElement() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionAccessor> getBaseElement() { return Optional.empty(); }
        @Override public ElementBaseRelationship getBaseRelationship() { throw new UnsupportedOperationException(); }
        @Override public Optional<IElementTreeNode> getParent() { return parent; }
        @Override public boolean hasChildren() { return !children.iterator().hasNext() ? false : true; }
        @Override public ImmutableList<IElementTreeNode> getChildren() { return children; }
        @Override public Optional<IElementTreeNode> getChild(String localName) { throw new UnsupportedOperationException(); }
        @Override public boolean hasSlices() { return false; }
        @Override public ImmutableList<IElementTreeNode> getSlices() { throw new UnsupportedOperationException(); }
        @Override public Optional<IElementTreeNode> getSlice(String name) { throw new UnsupportedOperationException(); }
    }

    private IElementTreeNode root;
    private IElementTreeNode childA;
    private IElementTreeNode childB;
    private IElementTreeNode childAA;

    @Before
    public void setUp() {
        // Build the following tree (pre‑order NLR):
        // root
        // ├─ childA
        // │   └─ childAA
        // └─ childB
        childAA = new SimpleNode("3", "childAA", Collections.emptyList(), null);
        childA  = new SimpleNode("2", "childA", List.of(childAA), null);
        childB  = new SimpleNode("4", "childB", Collections.emptyList(), null);
        // set proper parent references (not required for iterator but keeps the model consistent)
        ((SimpleNode) childAA).parent = Optional.of(childA);
        ((SimpleNode) childA).parent = Optional.ofNullable(null); // root has no parent
        root = new SimpleNode("1", "root", List.of(childA, childB), null);
        ((SimpleNode) childA).parent = Optional.of(root);
        ((SimpleNode) childB).parent = Optional.of(root);
    }

    /**
     * Test that {@link ElementTreeIterator#hasNext()} reports correctly before,
     * during and after iteration.
     */
    @Test
    public void testHasNextBehaviour() {
        ElementTreeIterator it = new ElementTreeIterator(root);
        // Initially we have elements
        assertTrue(it.hasNext());

        // Consume all elements
        List<IElementTreeNode> visited = new ArrayList<>();
        while (it.hasNext()) {
            visited.add(it.next());
        }

        // After full consumption hasNext must be false
        assertFalse(it.hasNext());

        // Verify that we visited exactly 4 nodes (root + 3 descendants)
        assertThat(visited, hasSize(4));
    }

    /**
     * Verify that the iterator traverses the tree in depth‑first pre‑order
     * (NLR) and that the internal stack handling (reverse order) yields the
     * correct visitation sequence.
     */
    @Test
    public void testPreOrderTraversal() {
        ElementTreeIterator it = new ElementTreeIterator(root);
        List<String> ids = new ArrayList<>();

        while (it.hasNext()) {
            ids.add(it.next().getId());
        }

        // Expected order: root, childA, childAA, childB
        assertThat(ids, contains("1", "2", "3", "4"));
    }

    /**
     * Ensure that calling {@link ElementTreeIterator#next()} when no elements
     * remain throws {@link NoSuchElementException}.
     */
    @Test(expected = NoSuchElementException.class)
    public void testNextThrowsWhenEmpty() {
        ElementTreeIterator it = new ElementTreeIterator(root);
        // Exhaust the iterator
        while (it.hasNext()) {
            it.next();
        }
        // This call must throw
        it.next();
    }

    /**
     * Edge case: a tree consisting of a single node (no children).
     * The iterator should return that node once and then be exhausted.
     */
    @Test
    public void testSingleNodeTree() {
        IElementTreeNode solitary = new SimpleNode("solo", "solo", Collections.emptyList(), null);
        ElementTreeIterator it = new ElementTreeIterator(solitary);

        assertTrue(it.hasNext());
        assertEquals("solo", it.next().getId());
        assertFalse(it.hasNext());
    }

    /**
     * Verify that the iterator does not modify the original children collection.
     * The {@code reverse()} call should operate on a copy, leaving the source list
     * order unchanged.
     */
    @Test
    public void testChildrenListNotMutated() {
        // Build a node with two children in a known order
        IElementTreeNode left  = new SimpleNode("L", "left", Collections.emptyList(), null);
        IElementTreeNode right = new SimpleNode("R", "right", Collections.emptyList(), null);
        SimpleNode parent = new SimpleNode("P", "parent", List.of(left, right), null);

        // Capture the order before iteration
        List<IElementTreeNode> originalOrder = new ArrayList<>(parent.getChildren());

        // Iterate
        ElementTreeIterator it = new ElementTreeIterator(parent);
        it.next(); // visits parent
        // children should still be in original order
        List<IElementTreeNode> afterOrder = new ArrayList<>(parent.getChildren());

        assertThat(afterOrder, is(originalOrder));
    }
}
