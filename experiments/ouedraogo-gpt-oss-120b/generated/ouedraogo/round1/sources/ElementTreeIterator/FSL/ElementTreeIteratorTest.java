package de.fhlintstone.fhir.elements;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;


import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Consumer;
import java.util.NoSuchElementException;

/**
 * Test suite for {@link ElementTreeIterator}.
 *
 * <p>The tests use lightweight concrete implementations of the library
 * interfaces ({@link IElementTreeNode}, {@link IElementTree},
 * {@link IElementDefinitionAccessor}, {@link ElementBaseRelationship},
 * {@link ImmutableList}) that are defined inside the test class.  This
 * satisfies the requirement to avoid mocking or subclassing the library’s
 * abstract types while still exercising the iterator logic.</p>
 */
public class ElementTreeIteratorTest {

    /* --------------------------------------------------------------------- */
    /* Helper stub implementations                                            */
    /* --------------------------------------------------------------------- */

    /** Minimal stub for {@link IElementTree}. */
    private static class StubTree implements IElementTree {
        // No behaviour required for the iterator tests.
    }

    /** Minimal stub for {@link IElementDefinitionAccessor}. */
    private static class StubElementDefinitionAccessor implements IElementDefinitionAccessor {
        // No behaviour required for the iterator tests.
    }

    /** Minimal stub for {@link ElementBaseRelationship}. */
    private static class StubBaseRelationship implements ElementBaseRelationship {
        // No behaviour required for the iterator tests.
    }

    /** Very small immutable‑list implementation that supports the operations
     * used by {@link ElementTreeIterator}. */
    private static final class SimpleImmutableList<E> implements ImmutableList<E> {
        private final List<E> backing;

        SimpleImmutableList(List<E> list) {
            this.backing = Collections.unmodifiableList(new ArrayList<>(list));
        }

        /** Returns a view of the list in reverse order. */
        @Override
        public List<E> reverse() {
            List<E> rev = new ArrayList<>(backing);
            Collections.reverse(rev);
            return rev;
        }

        /** Executes the given consumer for each element in the list. */
        @Override
        public void forEach(Consumer<? super E> action) {
            backing.forEach(action);
        }

        /** Utility to create a list from var‑args. */
        @SafeVarargs
        static <T> SimpleImmutableList<T> of(T... elements) {
            return new SimpleImmutableList<>(Arrays.asList(elements));
        }
    }

    /** Concrete implementation of {@link IElementTreeNode} used only for the
     * iterator tests.  All methods not needed for traversal return simple
     * defaults (null, empty {@link Optional}, or empty lists). */
    private static final class TestNode implements IElementTreeNode {
        private final String id;
        private final String localName;
        private final List<TestNode> children = new ArrayList<>();
        private final TestNode parent; // may be null for the root

        TestNode(String id, String localName) {
            this(id, localName, null);
        }

        TestNode(String id, String localName, TestNode parent) {
            this.id = id;
            this.localName = localName;
            this.parent = parent;
        }

        /** Adds a child to this node and returns the child for convenience. */
        TestNode addChild(TestNode child) {
            children.add(child);
            return child;
        }

        @Override public IElementTree getTree() { return new StubTree(); }
        @Override public String getId() { return id; }
        @Override public String getLocalName() { return localName; }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public IElementDefinitionAccessor getSnapshotElement() { return new StubElementDefinitionAccessor(); }
        @Override public Optional<IElementDefinitionAccessor> getDifferentialElement() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionAccessor> getBaseElement() { return Optional.empty(); }
        @Override public ElementBaseRelationship getBaseRelationship() { return new StubBaseRelationship(); }
        @Override public Optional<IElementTreeNode> getParent() { return Optional.ofNullable(parent); }
        @Override public boolean hasChildren() { return !children.isEmpty(); }
        @Override public ImmutableList<IElementTreeNode> getChildren() {
            // Cast is safe because TestNode implements IElementTreeNode
            @SuppressWarnings("unchecked")
            List<IElementTreeNode> casted = (List<IElementTreeNode>) (List<?>) children;
            return SimpleImmutableList.of(casted.toArray(new IElementTreeNode[0]));
        }
        @Override public Optional<IElementTreeNode> getChild(String localName) {
            return children.stream()
                    .filter(c -> c.getLocalName().equals(localName))
                    .findFirst()
                    .map(c -> (IElementTreeNode) c);
        }
        @Override public boolean hasSlices() { return false; }
        @Override public ImmutableList<IElementTreeNode> getSlices() { return SimpleImmutableList.of(); }
        @Override public Optional<IElementTreeNode> getSlice(String name) { return Optional.empty(); }
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    /** Helper that builds a small tree:
     *
     * <pre>
     * root
     * ├─ a
     * │  ├─ a1
     * │  └─ a2
     * └─ b
     * </pre>
     *
     * Expected pre‑order traversal: root, a, a1, a2, b
     */
    private TestNode buildSampleTree() {
        TestNode root = new TestNode("root", "root");
        TestNode a = root.addChild(new TestNode("a", "a", root));
        TestNode b = root.addChild(new TestNode("b", "b", root));

        a.addChild(new TestNode("a1", "a1", a));
        a.addChild(new TestNode("a2", "a2", a));

        // b has no children
        return root;
    }

    @Test
    public void testPreOrderTraversalMatchesExpectedSequence() {
        TestNode root = buildSampleTree();
        ElementTreeIterator iterator = new ElementTreeIterator(root);

        List<String> visited = new ArrayList<>();
        while (iterator.hasNext()) {
            visited.add(iterator.next().getId());
        }

        List<String> expected = Arrays.asList("root", "a", "a1", "a2", "b");
        assertEquals("Iterator should visit nodes in pre‑order (depth‑first, left‑to‑right)",
                expected, visited);
    }

    @Test
    public void testHasNextReflectsRemainingElements() {
        TestNode root = new TestNode("single", "single");
        ElementTreeIterator iterator = new ElementTreeIterator(root);

        // Initially there is one element
        assertTrue("hasNext() should be true before first call to next()", iterator.hasNext());

        // After consuming the only element, hasNext must be false
        IElementTreeNode node = iterator.next();
        assertEquals("single", node.getId());
        assertFalse("hasNext() should be false after the last element has been returned", iterator.hasNext());
    }

    @Test
    public void testNextThrowsWhenNoElementsRemain() {
        TestNode root = new TestNode("sole", "sole");
        ElementTreeIterator iterator = new ElementTreeIterator(root);

        // Consume the sole element
        iterator.next();

        // Subsequent call must throw NoSuchElementException
        try {
            iterator.next();
            fail("Expected NoSuchElementException when calling next() on exhausted iterator");
        } catch (NoSuchElementException e) {
            // Expected path – test passes
        }
    }

    @Test
    public void testIteratorWorksWithDeeplyNestedStructure() {
        // Build a chain: root → n1 → n2 → n3
        TestNode root = new TestNode("root", "root");
        TestNode n1 = root.addChild(new TestNode("n1", "n1", root));
        TestNode n2 = n1.addChild(new TestNode("n2", "n2", n1));
        TestNode n3 = n2.addChild(new TestNode("n3", "n3", n2));

        ElementTreeIterator iterator = new ElementTreeIterator(root);
        List<String> ids = new ArrayList<>();
        while (iterator.hasNext()) {
            ids.add(iterator.next().getId());
        }

        List<String> expected = Arrays.asList("root", "n1", "n2", "n3");
        assertEquals("Deeply nested chain should be visited in order from root to leaf", expected, ids);
    }

    @Test
    public void testChildrenOrderIsPreservedDuringTraversal() {
        // root has children c1, c2, c3 in that order
        TestNode root = new TestNode("root", "root");
        TestNode c1 = root.addChild(new TestNode("c1", "c1", root));
        TestNode c2 = root.addChild(new TestNode("c2", "c2", root));
        TestNode c3 = root.addChild(new TestNode("c3", "c3", root));

        // Add a child to c2 to make the traversal a bit more interesting
        c2.addChild(new TestNode("c2a", "c2a", c2));

        ElementTreeIterator iterator = new ElementTreeIterator(root);
        List<String> order = new ArrayList<>();
        while (iterator.hasNext()) {
            order.add(iterator.next().getId());
        }

        // Expected pre‑order: root, c1, c2, c2a, c3
        List<String> expected = Arrays.asList("root", "c1", "c2", "c2a", "c3");
        assertEquals("Children must be visited in the original left‑to‑right order", expected, order);
    }

    @Test
    public void testIteratorDoesNotModifyOriginalChildrenList() {
        TestNode root = new TestNode("root", "root");
        TestNode child = root.addChild(new TestNode("child", "child", root));
        List<IElementTreeNode> originalChildren = new ArrayList<>(root.getChildren().reverse());

        // Run iterator – it will internally reverse the list but must not alter the source
        ElementTreeIterator iterator = new ElementTreeIterator(root);
        iterator.next(); // consume root
        iterator.next(); // consume child

        // After iteration, the original list captured before must still contain the same elements
        List<IElementTreeNode> afterIteration = new ArrayList<>(root.getChildren().reverse());
        assertEquals("The node's children collection must stay unchanged after iteration",
                originalChildren, afterIteration);
    }
}
