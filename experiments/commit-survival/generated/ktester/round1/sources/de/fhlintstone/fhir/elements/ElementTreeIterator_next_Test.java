package de.fhlintstone.fhir.elements;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
// Add other imports if necessary
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.mockito.ArgumentMatchers.any;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ElementTreeIterator_next_Test {

    /**
     * Number of times the root node is expected to hand out its children.
     */
    private static final int EXPECTED_CHILDREN_LOOKUP = 1;

    /**
     * The single dependency of the class under test.
     */
    private IElementTreeNode rootNode;

    /**
     * The class under test.
     */
    private ElementTreeIterator testObject;

    /**
     * Safety net so that a broken traversal can never hang the whole test run.
     */
    private static final int TRAVERSAL_GUARD = 10_000;

    /**
     * Length of the artificial chain used by the "no stack overflow" test.
     */
    private static final int DEEP_CHAIN_LENGTH = 1_000;

    /**
     * Depth of the artificial complete binary tree used by the volume test.
     */
    private static final int BALANCED_TREE_DEPTH = 8;

    /**
     * Maps mocked nodes back to readable labels for meaningful assertion messages.
     */
    private final Map<IElementTreeNode, String> nodeLabels = new IdentityHashMap<>();

    /**
     * Exception used to prove that the iterator never translates foreign error types.
     */
    private static final class MyTreeException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        MyTreeException(String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a root node whose children container is resolved through deep stubs,
        // so that "getChildren().reverse().forEach(...)" inside next() can be executed
        // without knowing the concrete container type.
        this.rootNode = mock(IElementTreeNode.class, Mockito.RETURNS_DEEP_STUBS);
        // GIVEN: the iterator seeded with the root node (constructor parameter).
        this.testObject = new ElementTreeIterator(this.rootNode);
    }

    @AfterEach
    void teardownAfterEach() {
        this.testObject = null;
        this.rootNode = null;
        this.nodeLabels.clear();
    }

    /**
     * Registers a readable label for a mocked node.
     */
    private IElementTreeNode labelNode(IElementTreeNode node, String label) {
        this.nodeLabels.put(node, label);
        return node;
    }

    /**
     * Creates a mocked node whose children chain is resolved through deep stubs.
     */
    private IElementTreeNode newNode(String label) {
        return labelNode(mock(IElementTreeNode.class, Mockito.RETURNS_DEEP_STUBS), label);
    }

    /**
     * Wires {@code children} to {@code parent}: the reversed view handed out by the children
     * container yields the children in reverse document order, exactly like an in-place
     * {@code List.reverse()} followed by a normal iteration.
     */
    private void linkChildren(IElementTreeNode parent, IElementTreeNode... children) {
        final var container = parent.getChildren();
        final var reversedView = container.reverse();
        final List<IElementTreeNode> reversedOrder = new ArrayList<>(Arrays.asList(children));
        Collections.reverse(reversedOrder);
        doAnswer(invocation -> {
            final Consumer<IElementTreeNode> consumer = invocation.getArgument(0);
            for (IElementTreeNode child : reversedOrder) {
                consumer.accept(child);
            }
            return null;
        }).when(reversedView).forEach(any());
    }

    /**
     * Replaces the content of the traversal stack; the first argument is removed first.
     */
    private static void seedStack(ElementTreeIterator iterator, IElementTreeNode... elements) {
        final Deque<IElementTreeNode> stack = stackOf(iterator);
        stack.clear();
        for (IElementTreeNode element : elements) {
            stack.addLast(element);
        }
    }

    /**
     * Consumes an iterator until it signals the end and returns the labels of all elements.
     */
    private List<String> drain(ElementTreeIterator iterator) {
        final List<String> delivered = new ArrayList<>();
        while (delivered.size() <= TRAVERSAL_GUARD) {
            try {
                delivered.add(labelOf(iterator.next()));
            } catch (NoSuchElementException exhausted) {
                return delivered;
            }
        }
        throw new AssertionError("The iterator did not terminate after " + TRAVERSAL_GUARD + " elements.");
    }

    private String labelOf(IElementTreeNode node) {
        return this.nodeLabels.getOrDefault(node, "node@" + System.identityHashCode(node));
    }

    @Test
    @DisplayName("next() returns the root node as the very first element of the traversal")
    void testNextReturnsRootNodeFirst() {
        // GIVEN - see setupBeforeEach()
        // WHEN
        final var actual = this.testObject.next();
        // THEN
        assertSame(this.rootNode, actual, "The first element must be the root node.");
        verify(this.rootNode, times(EXPECTED_CHILDREN_LOOKUP)).getChildren();
    }

    @Test
    @DisplayName("next() never returns null while an element is available")
    void testNextNeverReturnsNull() {
        // GIVEN - see setupBeforeEach()
        // WHEN
        final var actual = this.testObject.next();
        // THEN
        assertNotNull(actual, "next() must not return null.");
    }

    @Test
    @DisplayName("next() asks the returned node for its children so they can be pushed onto the stack")
    void testNextRequestsChildrenOfReturnedNode() {
        // GIVEN
        final var childrenContainer = this.rootNode.getChildren();
        // WHEN
        this.testObject.next();
        // THEN
        verify(childrenContainer, times(EXPECTED_CHILDREN_LOOKUP)).reverse();
    }

    @Test
    @DisplayName("next() throws NoSuchElementException once the traversal is exhausted")
    void testNextThrowsNoSuchElementExceptionWhenExhausted() {
        // GIVEN: the root node has already been delivered by a previous call
        this.testObject.next();
        // WHEN / THEN
        assertThrows(NoSuchElementException.class, () -> this.testObject.next(), "An exhausted iterator must signal the end with NoSuchElementException.");
    }

    @Test
    @DisplayName("next() keeps throwing NoSuchElementException for every further invocation")
    void testNextKeepsThrowingNoSuchElementException() {
        // GIVEN: the iterator is exhausted
        this.testObject.next();
        // WHEN / THEN
        assertAll(() -> assertThrows(NoSuchElementException.class, () -> this.testObject.next()), () -> assertThrows(NoSuchElementException.class, () -> this.testObject.next()), () -> assertThrows(NoSuchElementException.class, () -> this.testObject.next()));
        verify(this.rootNode, times(EXPECTED_CHILDREN_LOOKUP)).getChildren();
        verifyNoMoreInteractions(this.rootNode);
    }

    /**
     * Reads the private traversal stack of the class under test (state inspection / preparation).
     */
    @SuppressWarnings("unchecked")
    private static Deque<IElementTreeNode> stackOf(ElementTreeIterator iterator) {
        try {
            final Field stackField = ElementTreeIterator.class.getDeclaredField("stack");
            stackField.setAccessible(true);
            return (Deque<IElementTreeNode>) stackField.get(iterator);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot access the traversal stack.", e);
        }
    }

    @Test
    @DisplayName("next() throws NoSuchElementException when the internal stack holds no element at all")
    void testNextOnCompletelyEmptyStackThrows() {
        // GIVEN: a brand new iterator whose stack is emptied again, i.e. no root was ever added
        stackOf(this.testObject).clear();
        // WHEN / THEN
        assertThrows(NoSuchElementException.class, () -> this.testObject.next(), "The 'stack.isEmpty()' branch must be taken.");
        verifyNoInteractions(this.rootNode, "No node may be touched when the stack is empty.");
    }

    @Test
    @DisplayName("next() exhausts a single leaf node after exactly one delivery")
    void testSingleLeafNodeIsExhaustedAfterOneCall() {
        // GIVEN
        labelNode(this.rootNode, "A");
        // WHEN
        final var first = this.testObject.next();
        // THEN
        assertSame(this.rootNode, first);
        assertTrue(stackOf(this.testObject).isEmpty(), "No child was pushed, so the stack must be empty.");
        assertThrows(NoSuchElementException.class, () -> this.testObject.next());
    }

    @ParameterizedTest(name = "a node with {0} children delivers exactly {1} elements")
    @CsvSource({ "0,1", "1,2", "2,3", "999,1000" })
    @DisplayName("next() delivers every element of the tree exactly once and then stays exhausted")
    void testIteratorIsExhaustedAfterExactlyTheRightAmountOfElements(int childCount, int expectedTotal) {
        // GIVEN
        labelNode(this.rootNode, "root");
        final IElementTreeNode[] children = new IElementTreeNode[childCount];
        for (int i = 0; i < childCount; i++) {
            children[i] = newNode("child-" + i);
        }
        linkChildren(this.rootNode, children);
        final ElementTreeIterator iterator = new ElementTreeIterator(this.rootNode);
        // WHEN
        final List<String> delivered = drain(iterator);
        // THEN
        final List<String> expectedChildren = new ArrayList<>();
        for (int i = 0; i < childCount; i++) {
            expectedChildren.add("child-" + i);
        }
        assertEquals(expectedTotal, delivered.size(), "Every element must be delivered exactly once.");
        assertEquals("root", delivered.get(0));
        assertEquals(expectedChildren, delivered.subList(1, delivered.size()));
        assertTrue(stackOf(iterator).isEmpty());
        assertThrows(NoSuchElementException.class, iterator::next, "The iterator must stay exhausted instead of resetting itself.");
    }

    @Test
    @DisplayName("next() returns a leaf root instance and pushes nothing back onto the stack")
    void testLeafRootNodeIsReturnedAsSameInstance() {
        // GIVEN - the deep stubbed children container hands out nothing (leaf)
        // WHEN
        final var actual = this.testObject.next();
        // THEN
        assertSame(this.rootNode, actual, "The very same instance must be returned.");
        assertTrue(stackOf(this.testObject).isEmpty(), "A leaf must not push anything.");
        verify(this.rootNode, times(EXPECTED_CHILDREN_LOOKUP)).getChildren();
    }

    @Test
    @DisplayName("next() delivers the single child of a node before becoming exhausted")
    void testSingleChildChain() {
        // GIVEN
        labelNode(this.rootNode, "A");
        final var child = newNode("B");
        linkChildren(this.rootNode, child);
        // WHEN
        final var first = this.testObject.next();
        final var second = this.testObject.next();
        // THEN
        assertSame(this.rootNode, first, "The root must be delivered first.");
        assertSame(child, second, "Exactly one child must be pushed and delivered.");
        assertTrue(stackOf(this.testObject).isEmpty());
        assertThrows(NoSuchElementException.class, () -> this.testObject.next());
    }

    @Test
    @DisplayName("next() preserves the natural document order of siblings")
    void testSiblingsAreDeliveredInDocumentOrder() {
        // GIVEN
        labelNode(this.rootNode, "A");
        linkChildren(this.rootNode, newNode("B"), newNode("C"), newNode("D"));
        // WHEN / THEN
        assertEquals(List.of("A", "B", "C", "D"), drain(this.testObject), "reverse() + addFirst() must restore the document order of the siblings.");
    }

    @Test
    @DisplayName("next() performs a depth-first pre-order traversal of nested children")
    void testDepthFirstPreOrderTraversal() {
        // GIVEN: A -> [B, C], B -> [D, E]
        labelNode(this.rootNode, "A");
        final var b = newNode("B");
        final var c = newNode("C");
        linkChildren(this.rootNode, b, c);
        linkChildren(b, newNode("D"), newNode("E"));
        // WHEN / THEN
        assertEquals(List.of("A", "B", "D", "E", "C"), drain(this.testObject), "The subtree of B must be completed before the pending sibling C is delivered.");
    }

    @Test
    @DisplayName("next() interleaves parents and grandchildren of a multi level tree correctly")
    void testMultiLevelTreePreOrderTraversal() {
        // GIVEN: A -> [B, C]; B -> [D, E]; C -> [F, G]
        labelNode(this.rootNode, "A");
        final var b = newNode("B");
        final var c = newNode("C");
        linkChildren(this.rootNode, b, c);
        linkChildren(b, newNode("D"), newNode("E"));
        linkChildren(c, newNode("F"), newNode("G"));
        // WHEN / THEN
        assertEquals(List.of("A", "B", "D", "E", "C", "F", "G"), drain(this.testObject), "No element may be lost or duplicated.");
    }

    @Test
    @DisplayName("hasNext() reports exactly the elements that next() can still deliver")
    void testHasNextIsConsistentWithNext() {
        // GIVEN
        labelNode(this.rootNode, "A");
        linkChildren(this.rootNode, newNode("B"), newNode("C"));
        final ElementTreeIterator iterator = new ElementTreeIterator(this.rootNode);
        // WHEN
        final List<String> delivered = new ArrayList<>();
        int safetyCounter = 0;
        while (iterator.hasNext()) {
            delivered.add(labelOf(iterator.next()));
            assertTrue(++safetyCounter < TRAVERSAL_GUARD, "hasNext() must eventually turn false.");
        }
        // THEN
        assertEquals(List.of("A", "B", "C"), delivered);
        assertFalse(iterator.hasNext(), "No element may remain once the traversal is finished.");
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    @DisplayName("hasNext() is true as long as the traversal stack still holds pending elements")
    void testHasNextIsTrueWhileElementsArePending() {
        // GIVEN
        final var pending = newNode("P");
        seedStack(this.testObject, pending);
        // WHEN / THEN
        assertTrue(this.testObject.hasNext(), "A pending element must be reported by hasNext().");
        assertSame(pending, this.testObject.next());
    }

    @Test
    @DisplayName("next() propagates a NullPointerException when a node reports no children collection")
    void testNullChildrenCollectionPropagatesNullPointerException() {
        // GIVEN
        when(this.rootNode.getChildren()).thenReturn(null);
        // WHEN / THEN: the failure is not swallowed nor translated
        assertThrows(NullPointerException.class, () -> this.testObject.next(), "Calling reverse() on a null collection must surface to the caller.");
    }

    @Test
    @DisplayName("next() traverses a very wide node without recursion problems")
    void testWideNodeIsTraversedIteratively() {
        // GIVEN: a node with 1000 leaf children
        labelNode(this.rootNode, "A");
        final IElementTreeNode[] children = new IElementTreeNode[1000];
        for (int i = 0; i < children.length; i++) {
            children[i] = newNode("c" + i);
        }
        linkChildren(this.rootNode, children);
        final ElementTreeIterator iterator = new ElementTreeIterator(this.rootNode);
        // WHEN
        final List<String> delivered = drain(iterator);
        // THEN
        assertEquals(1001, delivered.size(), "Root plus all 1000 children must be delivered.");
        assertEquals("A", delivered.get(0));
        assertEquals("c0", delivered.get(1));
        assertEquals("c999", delivered.get(1000));
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    @DisplayName("next() has no cycle detection and therefore keeps delivering elements forever")
    void testCyclicTreeIsNotDetected() {
        // GIVEN: A -> B -> A (a cycle)
        labelNode(this.rootNode, "A");
        final var b = newNode("B");
        linkChildren(this.rootNode, b);
        linkChildren(b, this.rootNode);
        final ElementTreeIterator iterator = new ElementTreeIterator(this.rootNode);
        // WHEN / THEN: the number of calls is bounded by the test, not by the iterator
        for (int i = 0; i < 20; i++) {
            assertNotNull(iterator.next(), "Call #" + i + " must deliver an element.");
        }
        assertDoesNotThrow(() -> {
            iterator.next();
        }, "The iterator documents the lack of cycle detection by never stopping on its own.");
    }

    @Test
    @DisplayName("two iterators over the same tree advance completely independently")
    void testIteratorsOverTheSameTreeAreIndependent() {
        // GIVEN: A -> [B, C]; B -> [D]
        labelNode(this.rootNode, "A");
        final var b = newNode("B");
        linkChildren(this.rootNode, b, newNode("C"));
        linkChildren(b, newNode("D"));
        final ElementTreeIterator first = new ElementTreeIterator(this.rootNode);
        final ElementTreeIterator second = new ElementTreeIterator(this.rootNode);
        // WHEN: both iterators are advanced alternately
        final List<String> interleaved = new ArrayList<>();
        for (int round = 0; round < 4; round++) {
            interleaved.add(labelOf(first.next()));
            interleaved.add(labelOf(second.next()));
        }
        // THEN: the stack belongs to the instance, so neither iterator consumes the other's elements
        assertEquals(List.of("A", "A", "B", "B", "D", "D", "C", "C"), interleaved);
        assertEquals(List.of(), drain(first));
        assertEquals(List.of(), drain(second));
    }

    @Test
    @DisplayName("exhausting one iterator neither corrupts nor resurrects another one")
    void testFreshIteratorRestartsAtTheRoot() {
        // GIVEN
        labelNode(this.rootNode, "A");
        linkChildren(this.rootNode, newNode("B"), newNode("C"));
        final ElementTreeIterator exhausted = new ElementTreeIterator(this.rootNode);
        assertEquals(List.of("A", "B", "C"), drain(exhausted));
        // WHEN
        final ElementTreeIterator fresh = new ElementTreeIterator(this.rootNode);
        // THEN
        assertEquals("A", labelOf(fresh.next()), "A fresh iterator must start at the root again.");
        assertThrows(NoSuchElementException.class, exhausted::next, "The exhausted iterator must stay exhausted.");
    }

    @Test
    @DisplayName("next() propagates UnsupportedOperationException raised by an immutable children collection")
    void testUnsupportedOperationExceptionFromReverseIsPropagated() {
        // GIVEN: an immutable list cannot be reversed in place
        final var container = this.rootNode.getChildren();
        doThrow(new UnsupportedOperationException("list is immutable")).when(container).reverse();
        // WHEN / THEN
        final var thrown = assertThrows(UnsupportedOperationException.class, () -> this.testObject.next(), "The failure must not be masked as NoSuchElementException.");
        assertEquals("list is immutable", thrown.getMessage());
        // AND: the root has already been popped, therefore it is permanently lost
        assertThrows(NoSuchElementException.class, () -> this.testObject.next());
    }

    @Test
    @DisplayName("next() tolerates an empty immutable children collection")
    void testEmptyImmutableChildrenCollectionIsTolerated() {
        // GIVEN: an empty immutable collection - reversing it performs no mutation at all,
        //        which is modelled by a reversed view that simply hands out nothing
        // WHEN
        final var actual = this.testObject.next();
        // THEN
        assertSame(this.rootNode, actual, "An empty children collection must not cause any exception.");
        assertTrue(stackOf(this.testObject).isEmpty());
    }

    @Test
    @DisplayName("next() propagates the NullPointerException raised when a children collection contains null")
    void testNullChildCausesNullPointerException() {
        // GIVEN: children [B, null]; the reversed view yields null first
        final var b = newNode("B");
        final var reversedView = this.rootNode.getChildren().reverse();
        doAnswer(invocation -> {
            final Consumer<IElementTreeNode> consumer = invocation.getArgument(0);
            // ArrayDeque forbids nulls
            consumer.accept(null);
            consumer.accept(b);
            return null;
        }).when(reversedView).forEach(any());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> this.testObject.next(), "ArrayDeque.addFirst(null) must fail loudly.");
        assertTrue(stackOf(this.testObject).isEmpty(), "The push loop aborted before anything was stored, so the element is lost.");
        assertThrows(NoSuchElementException.class, () -> this.testObject.next());
    }

    @Test
    @DisplayName("next() propagates ConcurrentModificationException raised while reversing the children")
    void testConcurrentModificationDuringReverseIsPropagated() {
        // GIVEN: the model is structurally modified while the iterator walks it
        final var container = this.rootNode.getChildren();
        doThrow(new ConcurrentModificationException()).when(container).reverse();
        // WHEN / THEN
        assertThrows(ConcurrentModificationException.class, () -> this.testObject.next(), "The exception must surface unchanged - the iterator offers no thread-safety.");
    }

    @Test
    @DisplayName("next() propagates ConcurrentModificationException raised while handing out the children")
    void testConcurrentModificationDuringForEachIsPropagated() {
        // GIVEN
        final var reversedView = this.rootNode.getChildren().reverse();
        doThrow(new ConcurrentModificationException()).when(reversedView).forEach(any());
        // WHEN / THEN
        assertThrows(ConcurrentModificationException.class, () -> this.testObject.next());
    }

    @Test
    @DisplayName("next() propagates IllegalStateException from getChildren() and loses the current element")
    void testIllegalStateExceptionFromGetChildrenIsPropagated() {
        // GIVEN
        when(this.rootNode.getChildren()).thenThrow(new IllegalStateException("node not initialized"));
        // WHEN
        final var thrown = assertThrows(IllegalStateException.class, () -> this.testObject.next());
        // THEN: no wrapping, no rollback, no retry semantics
        assertEquals("node not initialized", thrown.getMessage());
        assertThrows(NoSuchElementException.class, () -> this.testObject.next(), "The element was already removed from the stack before the failure occurred.");
    }

    @Test
    @DisplayName("next() preserves the exact runtime exception type thrown by getChildren()")
    void testCustomRuntimeExceptionTypeIsPreserved() {
        // GIVEN
        when(this.rootNode.getChildren()).thenThrow(new MyTreeException("broken tree"));
        // WHEN
        final var thrown = assertThrows(MyTreeException.class, () -> this.testObject.next());
        // THEN
        assertEquals("broken tree", thrown.getMessage(), "The iterator must not catch broad exceptions and translate them.");
    }

    @Test
    @DisplayName("next() delegates the reversal to the children collection of the model (in place)")
    void testChildrenCollectionIsReversedInPlace() {
        // GIVEN
        final var container = this.rootNode.getChildren();
        final var reversedView = container.reverse();
        doAnswer(invocation -> {
            final Consumer<IElementTreeNode> consumer = invocation.getArgument(0);
            consumer.accept(newNode("B"));
            consumer.accept(newNode("C"));
            return null;
        }).when(reversedView).forEach(any());
        // ignore the invocations performed by the test setup itself
        clearInvocations(this.rootNode, container, reversedView);
        // WHEN
        this.testObject.next();
        // THEN: the iterator neither copies nor sorts - it mutates/consumes the model directly
        verify(container, times(EXPECTED_CHILDREN_LOOKUP)).reverse();
        verify(reversedView, times(EXPECTED_CHILDREN_LOOKUP)).forEach(any());
    }

    @Test
    @DisplayName("next() does not de-duplicate identical child references")
    void testDuplicateChildReferencesAreDeliveredRepeatedly() {
        // GIVEN: the same node instance is listed twice
        labelNode(this.rootNode, "A");
        final var b = newNode("B");
        linkChildren(this.rootNode, b, b);
        // WHEN
        final var root = this.testObject.next();
        final var firstVisit = this.testObject.next();
        final var secondVisit = this.testObject.next();
        // THEN
        assertSame(this.rootNode, root);
        assertSame(b, firstVisit, "List positions - not identities - are the traversal unit.");
        assertSame(b, secondVisit);
        assertThrows(NoSuchElementException.class, () -> this.testObject.next());
    }

    @Test
    @DisplayName("next() traverses a very deep chain iteratively without overflowing the JVM stack")
    void testDeepChainIsTraversedWithoutStackOverflow() {
        // GIVEN: a chain of DEEP_CHAIN_LENGTH nodes, each having exactly one child
        final IElementTreeNode[] chain = new IElementTreeNode[DEEP_CHAIN_LENGTH];
        for (int i = 0; i < DEEP_CHAIN_LENGTH; i++) {
            chain[i] = newNode("n" + i);
        }
        for (int i = 0; i + 1 < DEEP_CHAIN_LENGTH; i++) {
            linkChildren(chain[i], chain[i + 1]);
        }
        final ElementTreeIterator iterator = new ElementTreeIterator(chain[0]);
        // WHEN / THEN: an explicit Deque replaces the call stack
        for (int i = 0; i < DEEP_CHAIN_LENGTH; i++) {
            assertSame(chain[i], iterator.next(), "Element #" + i + " must be delivered in order.");
        }
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    @DisplayName("next() visits every node of a large balanced tree exactly once")
    void testBalancedTreeIsFullyTraversed() {
        // GIVEN: a complete binary tree of the configured depth (2^depth - 1 nodes)
        final int totalNodes = (1 << BALANCED_TREE_DEPTH) - 1;
        final IElementTreeNode[] nodes = new IElementTreeNode[totalNodes];
        for (int i = 0; i < totalNodes; i++) {
            nodes[i] = newNode("node-" + i);
        }
        for (int i = 0; i < totalNodes; i++) {
            final int left = (2 * i) + 1;
            final int right = (2 * i) + 2;
            if (left < totalNodes && right < totalNodes) {
                linkChildren(nodes[i], nodes[left], nodes[right]);
            } else if (left < totalNodes) {
                linkChildren(nodes[i], nodes[left]);
            }
        }
        final ElementTreeIterator iterator = new ElementTreeIterator(nodes[0]);
        // WHEN
        final Set<IElementTreeNode> visited = new HashSet<>();
        for (int i = 0; i < totalNodes; i++) {
            visited.add(iterator.next());
        }
        // THEN: no pending element is lost or duplicated under heavy push/pop churn
        assertEquals(totalNodes, visited.size(), "Every node must be delivered exactly once.");
        assertThrows(NoSuchElementException.class, iterator::next);
    }
}
