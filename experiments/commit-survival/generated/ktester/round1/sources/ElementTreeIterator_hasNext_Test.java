package de.fhlintstone.fhir.elements;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
// Add other imports if necessary
import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ElementTreeIterator_hasNext_Test {

    /**
     * A collaborator / dependency of the class under test.
     * The iterator requires at least one tree node to be pushed onto its
     * internal stack, therefore a (mocked) node is used as "given" value.
     */
    @Mock
    private IElementTreeNode rootNode;

    /**
     * Additional nodes are only used to build up richer "given" situations.
     */
    @Mock
    private IElementTreeNode secondNode;

    /**
     * The object under test.
     */
    private ElementTreeIterator elementTreeIterator;

    /**
     * Name of the private field that backs the traversal.
     */
    private static final String STACK_FIELD = "stack";

    /**
     * A real (non-Mockito) deque whose {@code isEmpty()} explodes with the supplied exception.
     * Used to prove that {@code hasNext()} contains no catch block and no fallback value.
     */
    private static final class ExplodingDeque extends ArrayDeque<IElementTreeNode> {

        private static final long serialVersionUID = 1L;

        private final RuntimeException failure;

        ExplodingDeque(RuntimeException failure) {
            this.failure = failure;
        }

        @Override
        public boolean isEmpty() {
            throw failure;
        }
    }

    /**
     * A read-only view on a deque: every mutating operation is booby-trapped with an
     * {@link UnsupportedOperationException}, whereas the read operations
     * ({@code isEmpty()}, {@code size()}, ...) delegate to the backing store.
     */
    private static final class ReadOnlyDequeView extends ArrayDeque<IElementTreeNode> {

        private static final long serialVersionUID = 1L;

        ReadOnlyDequeView(Collection<? extends IElementTreeNode> backingStore) {
            super(backingStore);
        }

        private static UnsupportedOperationException readOnly() {
            return new UnsupportedOperationException("read-only deque view");
        }

        @Override
        public boolean add(IElementTreeNode element) {
            throw readOnly();
        }

        @Override
        public void addFirst(IElementTreeNode element) {
            throw readOnly();
        }

        @Override
        public void addLast(IElementTreeNode element) {
            throw readOnly();
        }

        @Override
        public boolean offer(IElementTreeNode element) {
            throw readOnly();
        }

        @Override
        public boolean offerFirst(IElementTreeNode element) {
            throw readOnly();
        }

        @Override
        public boolean offerLast(IElementTreeNode element) {
            throw readOnly();
        }

        @Override
        public void push(IElementTreeNode element) {
            throw readOnly();
        }

        @Override
        public IElementTreeNode pop() {
            throw readOnly();
        }

        @Override
        public IElementTreeNode poll() {
            throw readOnly();
        }

        @Override
        public IElementTreeNode pollFirst() {
            throw readOnly();
        }

        @Override
        public IElementTreeNode pollLast() {
            throw readOnly();
        }

        @Override
        public IElementTreeNode remove() {
            throw readOnly();
        }

        @Override
        public IElementTreeNode removeFirst() {
            throw readOnly();
        }

        @Override
        public IElementTreeNode removeLast() {
            throw readOnly();
        }

        @Override
        public boolean remove(Object o) {
            throw readOnly();
        }

        @Override
        public void clear() {
            throw readOnly();
        }

        @Override
        public boolean addAll(Collection<? extends IElementTreeNode> c) {
            throw readOnly();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw readOnly();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw readOnly();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mocks are created by the MockitoExtension, no manual initialization required.
        // GIVEN: a freshly created iterator that already holds the root node.
        elementTreeIterator = new ElementTreeIterator(rootNode);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test so that no state leaks into
        // the following test cases.
        elementTreeIterator = null;
        reset(rootNode, secondNode);
    }

    /**
     * Resolves the private "stack" field of the class under test.
     */
    private static Field stackField() throws NoSuchFieldException {
        Field field = ElementTreeIterator.class.getDeclaredField(STACK_FIELD);
        field.setAccessible(true);
        return field;
    }

    /**
     * Replaces the internal stack of the given iterator with the supplied deque.
     */
    private static void injectStack(ElementTreeIterator iterator, Deque<IElementTreeNode> stack) throws Exception {
        stackField().set(iterator, stack);
    }

    /**
     * Creates an iterator whose internal stack is guaranteed to be empty.
     */
    private ElementTreeIterator newEmptyIterator() throws Exception {
        ElementTreeIterator iterator = new ElementTreeIterator(rootNode);
        injectStack(iterator, new ArrayDeque<IElementTreeNode>());
        return iterator;
    }

    /**
     * Builds a stack pre-filled with {@code count} (possibly identical) mocked nodes.
     */
    private static Deque<IElementTreeNode> stackWith(IElementTreeNode node, int count) {
        Deque<IElementTreeNode> stack = new ArrayDeque<>();
        for (int i = 0; i < count; i++) {
            stack.push(node);
        }
        return stack;
    }

    /**
     * Small helper avoiding the overload ambiguity of {@code Assertions.assertDoesNotThrow}.
     */
    private static void assertDoesNotThrowLike(org.junit.jupiter.api.function.Executable executable, String message) {
        org.junit.jupiter.api.Assertions.assertDoesNotThrow((org.junit.jupiter.api.function.Executable) executable);
        assertNotNull(message);
    }

    static Stream<Arguments> explodingThrowables() {
        return Stream.of(Arguments.of("StackOverflowError", new StackOverflowError()), Arguments.of("OutOfMemoryError", new OutOfMemoryError("element tree too deep")), Arguments.of("AssertionError", new AssertionError("invariant violated")));
    }

    @Test
    @DisplayName("hasNext() returns true as long as the traversal still holds nodes")
    void testHasNextReturnsTrueIfNodesAreAvailable() {
        // GIVEN
        assertNotNull(elementTreeIterator, "The iterator must have been created.");
        // WHEN
        boolean result = elementTreeIterator.hasNext();
        // THEN
        assertTrue(result, "hasNext() must be true because the root node is available.");
    }

    @Test
    @DisplayName("hasNext() delivers a stable result for repeated invocations")
    void testHasNextReturnsStableResultOnRepeatedCalls() {
        // GIVEN
        boolean firstCall = elementTreeIterator.hasNext();
        // WHEN
        boolean secondCall = elementTreeIterator.hasNext();
        boolean thirdCall = elementTreeIterator.hasNext();
        // THEN
        assertTrue(firstCall);
        assertTrue(secondCall, "hasNext() must not change its result between calls.");
        assertTrue(thirdCall, "hasNext() must not change its result between calls.");
    }

    @Test
    @DisplayName("hasNext() does not consume or modify any node of the tree")
    void testHasNextDoesNotTouchAnyNode() {
        // GIVEN
        reset(rootNode, secondNode);
        ElementTreeIterator iterator = new ElementTreeIterator(secondNode);
        // WHEN
        boolean result = iterator.hasNext();
        // THEN
        assertTrue(result);
        verifyNoInteractions(rootNode);
        verifyNoInteractions(secondNode);
        verifyNoMoreInteractions(rootNode, secondNode);
    }

    @Test
    @DisplayName("hasNext() throws no exception for a validly initialized iterator")
    void testHasNextThrowsNoException() {
        // GIVEN
        ElementTreeIterator iterator = new ElementTreeIterator(rootNode);
        // WHEN / THEN
        assertDoesNotThrowLike(() -> iterator.hasNext(), "hasNext() must not throw any exception.");
    }

    /**
     * Reads the internal stack of the given iterator (white-box inspection only).
     */
    @SuppressWarnings("unchecked")
    private static Deque<IElementTreeNode> readStack(ElementTreeIterator iterator) throws Exception {
        return (Deque<IElementTreeNode>) stackField().get(iterator);
    }

    /**
     * Creates an unstubbed {@link Deque} mock (Mockito default answer => isEmpty() == false).
     */
    @SuppressWarnings("unchecked")
    private static Deque<IElementTreeNode> newDequeMock() {
        return mock(Deque.class);
    }

    @Test
    @DisplayName("GROUP 1a: a brand-new iterator with an empty stack reports hasNext() == false")
    void testHasNextOnFreshIteratorWithEmptyStack() throws Exception {
        // GIVEN a freshly created iterator whose internal stack is provably empty
        ElementTreeIterator iterator = newEmptyIterator();
        assertEquals(0, readStack(iterator).size(), "Precondition: the stack must be empty.");
        // WHEN
        boolean result = iterator.hasNext();
        // THEN the negation of '!stack.isEmpty()' evaluates to false
        assertFalse(result, "An empty stack means that no further element can be delivered.");
    }

    @Test
    @DisplayName("GROUP 1b: repeated hasNext() calls on an empty stack stay false and mutate nothing")
    void testHasNextIsIdempotentOnEmptyStack() throws Exception {
        // GIVEN
        ElementTreeIterator iterator = newEmptyIterator();
        // WHEN / THEN polling repeatedly must not change the outcome nor the state
        for (int call = 1; call <= 5; call++) {
            assertFalse(iterator.hasNext(), "Call #" + call + " must still report false.");
        }
        assertEquals(0, readStack(iterator).size(), "hasNext() is a pure query and must not touch the stack.");
    }

    @Test
    @DisplayName("GROUP 1c: next() after hasNext() == false honours the Iterator contract")
    void testNextAfterFalseHasNextThrowsNoSuchElementException() throws Exception {
        // GIVEN
        ElementTreeIterator iterator = newEmptyIterator();
        // WHEN
        boolean hasNext = iterator.hasNext();
        // THEN
        assertFalse(hasNext);
        assertThrows(NoSuchElementException.class, iterator::next, "Because hasNext() reported false, next() must fail with NoSuchElementException.");
    }

    @ParameterizedTest(name = "GROUP 2a: stack holding {0} node(s) reports hasNext() == true")
    @ValueSource(ints = { 1, 3 })
    void testHasNextReturnsTrueWhenStackHoldsNodes(int nodeCount) throws Exception {
        // GIVEN a stack filled with exactly 'nodeCount' mocked tree nodes
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, stackWith(mock(IElementTreeNode.class), nodeCount));
        // WHEN
        boolean result = iterator.hasNext();
        // THEN the FALSE branch of the negation operator is covered
        assertTrue(result, "A non-empty stack must always report further elements.");
    }

    @Test
    @DisplayName("GROUP 2b: a null reference cannot be buffered by ArrayDeque, a null-tolerant deque still reports true")
    void testNullElementHandling() throws Exception {
        // GIVEN the standard ArrayDeque rejects nulls at insertion time ...
        ElementTreeIterator iterator = newEmptyIterator();
        Deque<IElementTreeNode> arrayDeque = new ArrayDeque<>();
        assertThrows(NullPointerException.class, () -> arrayDeque.addLast(null), "ArrayDeque forbids null elements, therefore the '[null]' scenario cannot be built with it.");
        // ... but a null-tolerant Deque implementation accepts them
        Deque<IElementTreeNode> nullTolerant = new LinkedList<>();
        nullTolerant.add(null);
        injectStack(iterator, nullTolerant);
        // WHEN / THEN hasNext() only looks at the size and never dereferences the element
        assertTrue(iterator.hasNext(), "A deque holding a single (null) reference is non-empty and must be reported as such.");
    }

    @Test
    @DisplayName("GROUP 3a: hasNext() switches from true to false once the last node was consumed")
    void testTransitionFromTrueToFalseWhileDraining() throws Exception {
        // GIVEN one buffered node
        ElementTreeIterator iterator = newEmptyIterator();
        Deque<IElementTreeNode> stack = new ArrayDeque<>();
        stack.push(mock(IElementTreeNode.class));
        injectStack(iterator, stack);
        // WHEN the buffered element is consumed (mirroring what next() does internally)
        boolean beforeConsumption = iterator.hasNext();
        stack.pop();
        boolean afterConsumption = iterator.hasNext();
        // THEN both outcomes of the very same method are exercised
        assertTrue(beforeConsumption, "A buffered node keeps the iteration alive.");
        assertFalse(afterConsumption, "An emptied stack terminates the iteration.");
    }

    @ParameterizedTest(name = "GROUP 3b: partial consumption of {0} nodes keeps hasNext() == true")
    @ValueSource(ints = { 2, 5 })
    void testPartialConsumptionKeepsIteratorAlive(int bufferedNodes) throws Exception {
        // GIVEN a stack with several nodes
        ElementTreeIterator iterator = newEmptyIterator();
        Deque<IElementTreeNode> stack = stackWith(mock(IElementTreeNode.class), bufferedNodes);
        injectStack(iterator, stack);
        // WHEN only a single node is removed
        stack.pop();
        // THEN the iteration must not terminate prematurely
        assertTrue(iterator.hasNext(), "As long as at least one node remains buffered, hasNext() must stay true.");
    }

    @Test
    @DisplayName("GROUP 4a: hasNext() leaves the internal stack completely untouched")
    void testHasNextDoesNotChangeInternalStack() throws Exception {
        // GIVEN
        ElementTreeIterator iterator = newEmptyIterator();
        Deque<IElementTreeNode> stackBefore = readStack(iterator);
        int sizeBefore = stackBefore.size();
        // WHEN
        iterator.hasNext();
        // THEN neither the instance nor the size changed
        assertSame(stackBefore, readStack(iterator), "The backing deque instance must not be replaced.");
        assertEquals(sizeBefore, readStack(iterator).size(), "hasNext() must be side-effect free.");
    }

    @Test
    @DisplayName("GROUP 4b: concurrent read-only hasNext() queries never fail")
    void testConcurrentHasNextQueriesAreSafe() throws Exception {
        // GIVEN an idle iterator with an empty stack
        ElementTreeIterator iterator = newEmptyIterator();
        final int threadCount = 8;
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        try {
            // WHEN hasNext() is queried from several threads simultaneously
            List<Future<Boolean>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(pool.submit(() -> iterator.hasNext()));
            }
            // THEN every thread observes the same (false) result and no exception is raised
            for (Future<Boolean> future : futures) {
                assertFalse(future.get(5, TimeUnit.SECONDS), "Every concurrent read-only query must consistently report false.");
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @ParameterizedTest(name = "GROUP 5: bulk removal strategy '{0}' leads to hasNext() == false")
    @ValueSource(strings = { "clear", "pollLast" })
    void testHasNextAfterBulkRemoval(String removalStrategy) throws Exception {
        // GIVEN two buffered nodes
        ElementTreeIterator iterator = newEmptyIterator();
        Deque<IElementTreeNode> stack = new ArrayDeque<>(Arrays.asList(mock(IElementTreeNode.class), mock(IElementTreeNode.class)));
        injectStack(iterator, stack);
        assertTrue(iterator.hasNext(), "Precondition: two nodes are buffered.");
        // WHEN all nodes are removed in one go (head-side or tail-side)
        if ("clear".equals(removalStrategy)) {
            stack.clear();
        } else {
            while (!stack.isEmpty()) {
                stack.pollLast();
            }
        }
        // THEN the emptiness is picked up regardless of the removal orientation
        assertFalse(iterator.hasNext(), "hasNext() must react to size == 0 independently of how the stack was drained.");
    }

    @Test
    @DisplayName("GROUP 6a: hasNext() caches nothing and turns true again after re-population")
    void testFalseToTrueTransitionAfterRepopulating() throws Exception {
        // GIVEN an empty stack
        ElementTreeIterator iterator = newEmptyIterator();
        assertFalse(iterator.hasNext(), "Baseline: nothing is buffered.");
        // WHEN nodes are pushed back onto the very same iterator
        injectStack(iterator, new ArrayDeque<>(Arrays.asList(mock(IElementTreeNode.class))));
        // THEN the method is re-evaluated on every invocation
        assertTrue(iterator.hasNext(), "A previously emptied stack must be reported as non-empty again.");
    }

    @Test
    @DisplayName("GROUP 6b: three push/pop cycles alternate true/false without stale state")
    void testRepeatedCyclesToggleStateCorrectly() throws Exception {
        // GIVEN
        ElementTreeIterator iterator = newEmptyIterator();
        // WHEN / THEN the state is toggled three times
        for (int cycle = 1; cycle <= 3; cycle++) {
            Deque<IElementTreeNode> stack = new ArrayDeque<>(Arrays.asList(mock(IElementTreeNode.class)));
            injectStack(iterator, stack);
            assertTrue(iterator.hasNext(), "Cycle " + cycle + ": populated stack must report true.");
            stack.pop();
            assertFalse(iterator.hasNext(), "Cycle " + cycle + ": drained stack must report false.");
        }
    }

//     @Test
//     @DisplayName("GROUP 7: hasNext() is implementation agnostic (pre-sized, linked and wrapped deques)")
//     void testHasNextIsImplementationAgnostic() throws Exception {
//         // GIVEN / WHEN / THEN a physically allocated but logically empty ArrayDeque
//         ElementTreeIterator preSized = newEmptyIterator();
//         injectStack(preSized, new ArrayDeque<IElementTreeNode>(16));
//         assertFalse(preSized.hasNext(), "Allocated storage is irrelevant - only the logical size counts.");
//         // GIVEN / WHEN / THEN a completely different Deque implementation holding one node
//         ElementTreeIterator linked = newEmptyIterator();
//         Deque<IElementTreeNode> linkedList = new LinkedList<>();
//         linkedList.add(mock(IElementTreeNode.class));
//         injectStack(linked, linkedList);
//         assertTrue(linked.hasNext(), "Any Deque holding an element must report true.");
//         // GIVEN / WHEN / THEN a decorated (LIFO view) deque delegating to a spied ArrayDeque
//         ElementTreeIterator wrapped = newEmptyIterator();
//         @SuppressWarnings("unchecked")
//         Deque<IElementTreeNode> delegate = spy(new ArrayDeque<IElementTreeNode>());
//         injectStack(wrapped, Collections.asLifoQueue(delegate));
//         assertFalse(wrapped.hasNext(), "An empty wrapped deque must report false.");
//         verify(delegate, times(1)).isEmpty();
//     }

    @Test
    @DisplayName("GROUP 8a: populating one iterator never influences another instance")
    void testIteratorsDoNotShareState() throws Exception {
        // GIVEN two independent iterators, only the first one is populated
        ElementTreeIterator iteratorA = newEmptyIterator();
        injectStack(iteratorA, new ArrayDeque<>(Arrays.asList(mock(IElementTreeNode.class))));
        ElementTreeIterator iteratorB = newEmptyIterator();
        // WHEN / THEN the readiness is strictly per instance
        assertTrue(iteratorA.hasNext(), "Iterator A holds a node.");
        assertFalse(iteratorB.hasNext(), "Iterator B must not be affected by iterator A.");
    }

    @Test
    @DisplayName("GROUP 8b: among five iterators exactly the populated one reports true")
    void testOnlyPopulatedInstanceAmongFiveReportsTrue() throws Exception {
        // GIVEN five independent iterators
        List<ElementTreeIterator> iterators = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            iterators.add(newEmptyIterator());
        }
        // WHEN only the third one receives two nodes
        injectStack(iterators.get(2), stackWith(mock(IElementTreeNode.class), 2));
        // THEN exactly one instance reports true
        for (int i = 0; i < iterators.size(); i++) {
            assertEquals(i == 2, iterators.get(i).hasNext(), "Iterator #" + i + " must report its own state only.");
        }
    }

    @Test
    @DisplayName("GROUP 9a: a hostile element that explodes on every call is never dereferenced")
    void testHostileElementIsNeverDereferenced() throws Exception {
        // GIVEN a mock that throws on ANY invocation (toString/equals/hashCode included)
        IElementTreeNode hostileNode = mock(IElementTreeNode.class, invocation -> {
            throw new RuntimeException("hostile element must never be touched by hasNext()");
        });
        ElementTreeIterator iterator = newEmptyIterator();
        Deque<IElementTreeNode> stack = new ArrayDeque<>();
        stack.push(hostileNode);
        injectStack(iterator, stack);
        // WHEN / THEN a pure emptiness query succeeds without propagating the hostile failure
        assertTrue(iterator.hasNext(), "The hostile element must remain completely untouched.");
    }

    @Test
    @DisplayName("GROUP 9b: hasNext() consists of exactly one Deque.isEmpty() delegation")
    void testHasNextIsASingleIsEmptyDelegation() throws Exception {
        // GIVEN a mocked deque plus two nodes that must stay untouched
        @SuppressWarnings("unchecked")
        Deque<IElementTreeNode> stack = newDequeMock();
        when(stack.isEmpty()).thenReturn(true);
        IElementTreeNode nodeA = mock(IElementTreeNode.class);
        IElementTreeNode nodeB = mock(IElementTreeNode.class);
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, stack);
        // WHEN
        boolean result = iterator.hasNext();
        // THEN only the emptiness query happened
        assertTrue(result);
        verifyNoInteractions(nodeA, nodeB);
        verify(stack, times(1)).isEmpty();
        verifyNoMoreInteractions(stack);
    }

    @Test
    @DisplayName("GROUP 10a: a nulled 'stack' field surfaces as NullPointerException")
    void testNullifiedStackFieldCausesNullPointerException() throws Exception {
        // GIVEN the private field forcibly set to null (uninitialised state simulation)
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, null);
        // WHEN / THEN the dereference of the field fails loudly (no graceful 'false')
        assertThrows(NullPointerException.class, iterator::hasNext, "'!this.stack.isEmpty()' dereferences the field, hence an NPE is the observable outcome.");
    }

    @Test
    @DisplayName("GROUP 10b: an IllegalStateException raised by the deque propagates unchanged")
    void testIllegalStateExceptionFromDequePropagates() throws Exception {
        // GIVEN a deque that fails on isEmpty()
        @SuppressWarnings("unchecked")
        Deque<IElementTreeNode> stack = newDequeMock();
        IllegalStateException boom = new IllegalStateException("boom");
        when(stack.isEmpty()).thenThrow(boom);
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, stack);
        // WHEN / THEN the failure bubbles up with the very same instance
        assertSame(boom, assertThrows(IllegalStateException.class, iterator::hasNext), "hasNext() must neither swallow nor wrap the failure.");
    }

    @Test
    @DisplayName("GROUP 10c: the result is driven exclusively by isEmpty(), a contradicting size() is ignored")
    void testHasNextIsDrivenByIsEmptyNotSize() throws Exception {
        // GIVEN contradictory stubs: isEmpty() says 'non-empty', size() says 'empty'
        @SuppressWarnings("unchecked")
        Deque<IElementTreeNode> stack = newDequeMock();
        when(stack.isEmpty()).thenReturn(false);
        lenient().when(stack.size()).thenReturn(0);
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, stack);
        // WHEN
        boolean result = iterator.hasNext();
        // THEN isEmpty() wins and size() is never consulted
        assertTrue(result, "hasNext() must be based on isEmpty(), not on size() > 0.");
        verify(stack, never()).size();
    }

    @ParameterizedTest(name = "GROUP 11: stack size {0} satisfies hasNext() == (size > 0)")
    @ValueSource(ints = { 0, 1, 2, 1000 })
    void testEquivalenceClassSweepOverStackSizes(int stackSize) throws Exception {
        // GIVEN a stack holding exactly 'stackSize' nodes (a shared mock keeps the setup cheap)
        ElementTreeIterator iterator = newEmptyIterator();
        IElementTreeNode sharedNode = mock(IElementTreeNode.class);
        injectStack(iterator, stackWith(sharedNode, stackSize));
        // WHEN
        boolean result = iterator.hasNext();
        // THEN the general invariant holds for every partition (boundary, minimal, deep)
        assertEquals(stackSize, readStack(iterator).size(), "Precondition: the stack holds the expected amount.");
        assertEquals(stackSize > 0, result, "Invariant hasNext() == !stack.isEmpty() must hold for every stack size.");
    }

    @Test
    @DisplayName("GROUP 12: duplicated references are treated as ordinary buffered elements")
    void testDuplicateReferencesKeepIterationAlive() throws Exception {
        // GIVEN the very same node instance added twice
        ElementTreeIterator iterator = newEmptyIterator();
        IElementTreeNode sameNode = mock(IElementTreeNode.class);
        Deque<IElementTreeNode> stack = new ArrayDeque<>(Arrays.asList(sameNode, sameNode));
        injectStack(iterator, stack);
        // WHEN the first occurrence is removed
        assertTrue(iterator.hasNext(), "Two identical references still form a non-empty stack.");
        stack.pop();
        // THEN one duplicate left keeps the traversal alive ...
        assertTrue(iterator.hasNext(), "Removing one of two identical entries must not end the iteration.");
        // ... and only the second pop terminates it
        stack.pop();
        assertFalse(iterator.hasNext(), "Once the last (duplicated) entry is gone, hasNext() is false.");
    }

    @Test
    @DisplayName("GROUP 13a: a hand-written deque raising UnsupportedOperationException is propagated verbatim")
    void testUnsupportedOperationExceptionFromHandWrittenDequePropagates() throws Exception {
        // GIVEN a REAL (non-Mockito) deque whose isEmpty() is unsupported
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, new ExplodingDeque(new UnsupportedOperationException("isEmpty unsupported")));
        // WHEN / THEN the exception escapes with its exact message - no catch, no fallback
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, iterator::hasNext);
        assertEquals("isEmpty unsupported", thrown.getMessage());
    }

    @Test
    @DisplayName("GROUP 13b: a ConcurrentModificationException is re-thrown as the very same instance")
    void testConcurrentModificationExceptionPropagatesAsSameInstance() throws Exception {
        // GIVEN a fail-fast deque
        @SuppressWarnings("unchecked")
        Deque<IElementTreeNode> stack = newDequeMock();
        ConcurrentModificationException cme = new ConcurrentModificationException("fail-fast");
        when(stack.isEmpty()).thenThrow(cme);
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, stack);
        // WHEN / THEN the original instance (identity!) reaches the caller
        assertSame(cme, assertThrows(ConcurrentModificationException.class, iterator::hasNext), "The exception must not be copied, wrapped or replaced by 'false'.");
    }

    @Test
    @DisplayName("GROUP 13c: an NPE from the delegated isEmpty() leaves the field intact")
    void testNullPointerExceptionOriginatesFromDelegatedIsEmpty() throws Exception {
        // GIVEN a perfectly valid deque that blows up internally
        @SuppressWarnings("unchecked")
        Deque<IElementTreeNode> stack = newDequeMock();
        when(stack.isEmpty()).thenThrow(new NullPointerException("deque internal state lost"));
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, stack);
        // WHEN
        assertThrows(NullPointerException.class, iterator::hasNext);
        // THEN the field still references the injected deque => the NPE came from isEmpty()
        Deque<IElementTreeNode> remaining = readStack(iterator);
        assertNotNull(remaining, "hasNext() must not reset its own state while failing.");
        assertSame(stack, remaining);
        assertNotSame(null, remaining);
    }

    @ParameterizedTest(name = "GROUP 14: {0} escapes hasNext() unwrapped")
    @MethodSource("explodingThrowables")
    void testErrorsEscapeUnwrapped(String label, Throwable thrown) throws Exception {
        // GIVEN a deque that fails catastrophically
        @SuppressWarnings("unchecked")
        Deque<IElementTreeNode> stack = newDequeMock();
        when(stack.isEmpty()).thenThrow(thrown);
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, stack);
        // WHEN / THEN the Throwable passes through untouched (no over-broad 'catch (Throwable)')
        assertSame(thrown, assertThrows(Throwable.class, iterator::hasNext), label + " must not be converted into a boolean result.");
    }

    @Test
    @DisplayName("GROUP 15a: reflective invocation wraps failures into InvocationTargetException")
    void testReflectiveInvocationWrapsFailureInInvocationTargetException() throws Exception {
        // GIVEN a failing deque
        @SuppressWarnings("unchecked")
        Deque<IElementTreeNode> stack = newDequeMock();
        IllegalStateException boom = new IllegalStateException("boom");
        when(stack.isEmpty()).thenThrow(boom);
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, stack);
        // WHEN hasNext() is reached through the reflection API
        Method hasNext = ElementTreeIterator.class.getMethod("hasNext");
        InvocationTargetException wrapper = assertThrows(InvocationTargetException.class, () -> hasNext.invoke(iterator));
        // THEN the original exception survives as cause/target
        assertSame(boom, wrapper.getTargetException());
        assertSame(boom, wrapper.getCause());
    }

    @Test
    @DisplayName("GROUP 15b: reflective invocation on an empty stack returns the boxed value FALSE")
    void testReflectiveInvocationOnEmptyStackReturnsBoxedFalse() throws Exception {
        // GIVEN
        ElementTreeIterator iterator = newEmptyIterator();
        Method hasNext = ElementTreeIterator.class.getMethod("hasNext");
        // WHEN
        Object result = hasNext.invoke(iterator);
        // THEN no wrapper appears and the autoboxed contract holds
        assertNotNull(result, "The reflected boolean must be autoboxed, never null.");
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    @DisplayName("GROUP 16a: a misspelled field name fails loudly instead of silently skipping injection")
    void testTypoFieldNameFailsLoudly() throws Exception {
        // WHEN the injection helper looks for a non-existing field
        NoSuchFieldException failure = assertThrows(NoSuchFieldException.class, () -> ElementTreeIterator.class.getDeclaredField("stackk"), "The suite must break loudly if the private field is ever renamed.");
        // THEN the untouched (emptied) iterator still answers correctly
        assertNotNull(failure);
        ElementTreeIterator untouched = newEmptyIterator();
        assertFalse(untouched.hasNext(), "Without any injection the iterator reports its real state.");
    }

    @Test
    @DisplayName("GROUP 16b: assigning a non-Deque collection is rejected by the field setter")
    void testWrongTypeIsRejectedByFieldSetter() throws Exception {
        // GIVEN
        ElementTreeIterator iterator = newEmptyIterator();
        Field field = stackField();
        // WHEN a structurally similar but incompatible collection is assigned
        IllegalArgumentException failure = assertThrows(IllegalArgumentException.class, () -> field.set(iterator, new ArrayList<IElementTreeNode>()));
        // THEN the iterator keeps its original stack and stays usable
        assertNotNull(failure);
        assertNotNull(readStack(iterator), "The rejected assignment must not destroy the original state.");
        assertFalse(iterator.hasNext());
    }

    @Test
    @DisplayName("GROUP 16c: reflective access to the private field is permitted in the current JVM configuration")
    void testReflectiveAccessIsPermittedInCurrentJvm() throws Exception {
        // GIVEN the private field of the class under test
        Field field = ElementTreeIterator.class.getDeclaredField(STACK_FIELD);
        // WHEN accessibility is requested
        boolean accessible = true;
        try {
            field.setAccessible(true);
        } catch (InaccessibleObjectException e) {
            accessible = false;
        }
        // THEN strong encapsulation must be off - otherwise all reflection based scenarios are skipped
        Assumptions.assumeTrue(accessible, "Strong encapsulation is active; run with '--add-opens java.base/java.util=ALL-UNNAMED'.");
        assertTrue(field.isAccessible());
    }

    @Test
    @DisplayName("GROUP 17a: a read-only deque holding one node reports true without any mutation attempt")
    void testReadOnlyDequeWithElementsReportsTrue() throws Exception {
        // GIVEN every write path of the deque is booby-trapped
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, new ReadOnlyDequeView(Arrays.asList(mock(IElementTreeNode.class))));
        // WHEN a plain call is made (an UnsupportedOperationException would fail the test)
        boolean result = iterator.hasNext();
        // THEN the pure emptiness query succeeds
        assertTrue(result, "hasNext() must not attempt any mutating operation.");
    }

    @Test
    @DisplayName("GROUP 17b: the same read-only deque, backed by an empty store, reports false")
    void testReadOnlyEmptyDequeReportsFalse() throws Exception {
        // GIVEN an empty read-only view
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, new ReadOnlyDequeView(Collections.emptyList()));
        // WHEN
        boolean result = iterator.hasNext();
        // THEN both boolean outcomes are reachable without touching a single mutator
        assertFalse(result, "hasNext() must not attempt any mutating operation.");
    }

    @Test
    @DisplayName("GROUP 18a: an unstubbed deque mock yields the default answer false")
    void testUnstubbedDequeMockYieldsDefaultFalse() throws Exception {
        // GIVEN a deque mock without any stubbing (Mockito default: isEmpty() == false)
        @SuppressWarnings("unchecked")
        Deque<IElementTreeNode> stack = newDequeMock();
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, stack);
        // WHEN / THEN hasNext() blindly trusts the Deque contract
        assertFalse(iterator.hasNext(), "An unstubbed collaborator yields the default boolean - a classic source of red tests.");
        verify(stack, times(1)).isEmpty();
    }

    @Test
    @DisplayName("GROUP 18b: a spy on a real deque executes genuine emptiness logic and is called exactly once")
    void testSpyOnRealDequeExecutesGenuineEmptinessLogic() throws Exception {
        // GIVEN a real ArrayDeque holding one node, wrapped by a Mockito spy
        @SuppressWarnings("unchecked")
        Deque<IElementTreeNode> spyDeque = spy(new ArrayDeque<IElementTreeNode>(Arrays.asList(mock(IElementTreeNode.class))));
        ElementTreeIterator iterator = newEmptyIterator();
        injectStack(iterator, spyDeque);
        // WHEN
        boolean result = iterator.hasNext();
        // THEN the genuine semantics apply and exactly one delegation is recorded
        assertTrue(result);
        verify(spyDeque, times(1)).isEmpty();
        verifyNoMoreInteractions(spyDeque);
    }
}