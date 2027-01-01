package de.fhlintstone.fhir.elements;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ElementTreeNode_getId_Test {

    private static final String ELEMENT_ID = "foo.bar.baz";

    /**
     * Dependency of the target class: the snapshot element providing the id.
     */
    @Mock
    private IElementDefinitionAccessor snapshotElement;

    /**
     * The object under test.
     */
    private ElementTreeNode node;

    /**
     * Exact message produced by the "else" branch of the memoized supplier.
     */
    private static final String MISSING_ID_MESSAGE = "Element.id is missing";

    @BeforeEach
    void setupBeforeEach() {
        // given: a tree node backed by a mocked snapshot element
        node = ElementTreeNode.builder().withSnapshotElement(snapshotElement).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference under test; nothing else has to be closed.
        node = null;
    }

    /**
     * Builds a deterministic textual representation of all observable node state (exceptions tolerated).
     */
    private static String captureObservableState(final ElementTreeNode target) {
        return String.join("|", safeCall(target::hasChildren), safeCall(target::hasSlices), safeCall(() -> target.getChildren().size()), safeCall(() -> target.getSlices().size()), safeCall(() -> target.getChild("some-local-name").isPresent()));
    }

    /**
     * Invokes a state query and describes either its value or the throwable it produced.
     */
    private static String safeCall(final Supplier<Object> call) {
        try {
            return "value=" + call.get();
        } catch (final Throwable t) {
            return "exception=" + t.getClass().getSimpleName() + "(" + t.getMessage() + ")";
        }
    }

    /**
     * Creates a String of the requested length (avoids Java-version specific {@code String.repeat}).
     */
    private static String repeatedChar(final char c, final int count) {
        final StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    /**
     * All "present" id values that must be returned verbatim by {@code getId()}.
     */
    private static Stream<Arguments> presentIdValues() {
        return Stream.of(Arguments.of("Patient/123", "typical FHIR resource id"), Arguments.of("", "empty but present id"), Arguments.of("   ", "blank (whitespace only) id"), Arguments.of("  Element id with spaces & special chars #$/\"", "spaces & special characters"), Arguments.of(repeatedChar('x', 10_000), "very long id (10,000 characters)"), Arguments.of("Praktiker\u2013\uD83D\uDE00 \u00FCmlaut \t\n", "unicode, surrogate pair and control characters"));
    }

    @Test
    @DisplayName("getId() returns the id of the snapshot element when present")
    void test_GetId_ReturnsIdOfSnapshotElement() {
        // given
        when(snapshotElement.getId()).thenReturn(Optional.of(ELEMENT_ID));
        // when
        final String result = node.getId();
        // then
        assertEquals(ELEMENT_ID, result);
        verify(snapshotElement, times(1)).getId();
    }

    @Test
    @DisplayName("getId() is memoized: the snapshot element is queried only once")
    void test_GetId_IsMemoized() {
        // given
        when(snapshotElement.getId()).thenReturn(Optional.of(ELEMENT_ID));
        // when
        final String first = node.getId();
        final String second = node.getId();
        // then
        assertEquals(ELEMENT_ID, first);
        assertSame(first, second);
        verify(snapshotElement, times(1)).getId();
    }

    @Test
    @DisplayName("getId() throws IllegalStateException when the snapshot element has no id")
    void test_GetId_ThrowsIllegalStateException_OnMissingId() {
        // given
        when(snapshotElement.getId()).thenReturn(Optional.empty());
        // when / then
        final IllegalStateException exception = assertThrows(IllegalStateException.class, () -> node.getId());
        assertNotNull(exception.getMessage());
        assertEquals(MISSING_ID_MESSAGE, exception.getMessage());
        verify(snapshotElement, times(1)).getId();
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("presentIdValues")
    @DisplayName("getId() returns the present id of the snapshot element verbatim (all boundaries)")
    void test_GetId_ReturnsPresentIdVerbatim(final String id, final String scenario) {
        // given - the snapshot element provides a *present* Optional (even if blank/huge/unicode)
        when(snapshotElement.getId()).thenReturn(Optional.of(id));
        // when
        final String result = node.getId();
        // then - byte-for-byte identical, no trimming / escaping / truncation, no exception
        assertEquals(id, result);
        assertEquals(id.length(), result.length());
        verify(snapshotElement, times(1)).getId();
    }

    @Test
    @DisplayName("getId(): the memoized supplier is an instance field - two nodes resolve independently")
    void test_GetId_TwoNodesResolveTheirOwnIds() {
        // given - two completely independent nodes / sources
        final IElementDefinitionAccessor firstSource = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor secondSource = mock(IElementDefinitionAccessor.class);
        when(firstSource.getId()).thenReturn(Optional.of("a"));
        when(secondSource.getId()).thenReturn(Optional.of("b"));
        final ElementTreeNode firstNode = ElementTreeNode.builder().withSnapshotElement(firstSource).build();
        final ElementTreeNode secondNode = ElementTreeNode.builder().withSnapshotElement(secondSource).build();
        // when / then
        assertEquals("a", firstNode.getId());
        assertEquals("b", secondNode.getId());
        verify(firstSource, times(1)).getId();
        verify(secondSource, times(1)).getId();
    }

    @Test
    @DisplayName("getId(): failed resolutions are NOT memoized - the source is queried again")
    void test_GetId_FailingResolutionIsRecomputedOnEveryCall() {
        // given
        when(snapshotElement.getId()).thenReturn(Optional.empty());
        // when / then - two consecutive attempts must fail identically
        for (int attempt = 0; attempt < 2; attempt++) {
            final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> node.getId());
            assertEquals(MISSING_ID_MESSAGE, thrown.getMessage());
        }
        // Guava's Suppliers.memoize only caches successful values => 2 lookups happened
        verify(snapshotElement, times(2)).getId();
    }

    @Test
    @DisplayName("getId(): the resolved value is frozen even if the underlying source changes afterwards")
    void test_GetId_ValueIsFrozenAfterFirstSuccessfulResolution() {
        // given
        when(snapshotElement.getId()).thenReturn(Optional.of("Patient/42")).thenReturn(Optional.of("Patient/99"));
        // when
        final String first = node.getId();
        final String second = node.getId();
        // then - the memoized value wins, the re-stubbed source is never consulted
        assertEquals("Patient/42", first);
        assertEquals("Patient/42", second);
        verify(snapshotElement, times(1)).getId();
    }

    @Test
    @DisplayName("getId(): concurrent access consistently yields the resolved id")
    void test_GetId_ConcurrentAccessAlwaysReturnsSameId() throws Exception {
        // given
        when(snapshotElement.getId()).thenReturn(Optional.of("Patient/7"));
        final int threadCount = 8;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<String>> outcomes = new ArrayList<>(threadCount);
        try {
            for (int i = 0; i < threadCount; i++) {
                outcomes.add(pool.submit((Callable<String>) () -> {
                    startGate.await();
                    return node.getId();
                }));
            }
            startGate.countDown();
            // when / then - every thread must observe the very same id, no exception may escape
            for (final Future<String> outcome : outcomes) {
                assertEquals("Patient/7", outcome.get(10, TimeUnit.SECONDS));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("getId(): RuntimeException raised by the source propagates unwrapped")
    void test_GetId_PropagatesRuntimeExceptionUnchanged() {
        // given
        when(snapshotElement.getId()).thenThrow(new RuntimeException("boom"));
        // when
        final RuntimeException thrown = assertThrows(RuntimeException.class, () -> node.getId());
        // then - not swallowed, not wrapped into the domain exception
        assertEquals(RuntimeException.class, thrown.getClass());
        assertEquals("boom", thrown.getMessage());
    }

    @Test
    @DisplayName("getId(): a node built without a snapshot element fails with NullPointerException")
    void test_GetId_ThrowsNullPointerException_WhenSnapshotElementIsNull() {
        // given - defensive check: no snapshot element at all
        final ElementTreeNode broken = ElementTreeNode.builder().withSnapshotElement(null).build();
        // when / then
        assertThrows(NullPointerException.class, broken::getId);
    }

    @Test
    @DisplayName("getId(): building a node never resolves the id eagerly (also for id-less sources)")
    void test_ConstructionIsLazy_EvenWithIdLessSnapshotElement() {
        // given
        when(snapshotElement.getId()).thenReturn(Optional.empty());
        // when - building must succeed although the source would fail
        final ElementTreeNode lazilyBuilt = assertDoesNotThrow(() -> ElementTreeNode.builder().withSnapshotElement(snapshotElement).build());
        // then - nothing was resolved during construction ...
        verify(snapshotElement, never()).getId();
        // ... the failure only surfaces on the first getId() call
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, lazilyBuilt::getId);
        assertEquals(MISSING_ID_MESSAGE, thrown.getMessage());
    }

    @Test
    @DisplayName("getId(): the accessor is touched exactly once - at the moment getId() is first called")
    void test_IdIsResolvedExactlyOnceAtFirstGetIdInvocation() {
        // given - the node was built in @BeforeEach
        verify(snapshotElement, never()).getId();
        // when
        when(snapshotElement.getId()).thenReturn(Optional.of("Patient/1"));
        assertEquals("Patient/1", node.getId());
        // then
        verify(snapshotElement, times(1)).getId();
    }

    @Test
    @DisplayName("getId(): a null return value (contract violation) surfaces as NullPointerException")
    void test_GetId_ThrowsNullPointerException_WhenAccessorReturnsNull() {
        // given - the accessor violates its contract and returns null instead of an Optional
        when(snapshotElement.getId()).thenReturn(null);
        // when / then - id.isPresent() blows up, no silent null is returned
        assertThrows(NullPointerException.class, () -> node.getId());
    }

    @Test
    @DisplayName("getId(): a failed (null) resolution is not cached - a later valid response is picked up")
    void test_GetId_RecoversAfterNullContractViolation() {
        // given
        when(snapshotElement.getId()).thenReturn(null).thenReturn(Optional.of("Patient/null-case"));
        // when / then - first attempt fails ...
        assertThrows(NullPointerException.class, () -> node.getId());
        // ... the second attempt succeeds because nothing was memoized
        assertEquals("Patient/null-case", node.getId());
        verify(snapshotElement, times(2)).getId();
    }

    @Test
    @DisplayName("getId(): two failures followed by a recovery - the success becomes the frozen value")
    void test_GetId_FailsTwiceThenRecovers() {
        // given
        when(snapshotElement.getId()).thenReturn(Optional.empty()).thenReturn(Optional.empty()).thenReturn(Optional.of("Patient/recovered"));
        // when / then
        assertEquals(MISSING_ID_MESSAGE, assertThrows(IllegalStateException.class, () -> node.getId()).getMessage());
        assertEquals(MISSING_ID_MESSAGE, assertThrows(IllegalStateException.class, () -> node.getId()).getMessage());
        assertEquals("Patient/recovered", node.getId());
        assertEquals("Patient/recovered", node.getId());
        // the 4th call is served from the cache => only 3 lookups in total
        verify(snapshotElement, times(3)).getId();
    }

    @Test
    @DisplayName("getId(): success first, source explodes later - the cached value shields the caller")
    void test_GetId_SuccessThenFailure_CachedValueShieldsCaller() {
        // given
        when(snapshotElement.getId()).thenReturn(Optional.of("Patient/first")).thenThrow(new IllegalStateException("source exploded"));
        // when
        assertEquals("Patient/first", node.getId());
        // then - later failures never reach the caller
        assertEquals("Patient/first", node.getId());
        assertEquals("Patient/first", node.getId());
        verify(snapshotElement, times(1)).getId();
    }

    @Test
    @DisplayName("getId(): success first, source turns id-less later - the memoized value survives")
    void test_GetId_SuccessThenMissingValue_DoesNotThrow() {
        // given
        when(snapshotElement.getId()).thenReturn(Optional.of("Patient/first")).thenReturn(Optional.empty());
        // when
        assertEquals("Patient/first", node.getId());
        // then
        assertEquals("Patient/first", node.getId());
        verify(snapshotElement, times(1)).getId();
    }

    @Test
    @DisplayName("getId(): repeated calls hand out the very same String instance")
    void test_GetId_ReturnsIdenticalCachedInstance() {
        // given
        final String shared = new String("Patient/shared-instance");
        when(snapshotElement.getId()).thenReturn(Optional.of(shared));
        // when
        final String a = node.getId();
        final String b = node.getId();
        // then - the cached instance is handed out, never a copy
        assertSame(a, b);
        assertSame(shared, a);
    }

    @Test
    @DisplayName("getId(): resolving the id leaves all other observable node state untouched")
    void test_GetId_DoesNotMutateNodeState() {
        // given
        final String stateBeforeGetId = captureObservableState(node);
        when(snapshotElement.getId()).thenReturn(Optional.of("Patient/side-effect-free"));
        // when
        assertEquals("Patient/side-effect-free", node.getId());
        // then
        assertEquals(stateBeforeGetId, captureObservableState(node));
    }

    @Test
    @DisplayName("getId(): equals()/hashCode() neither compare nor resolve the excluded idSupplier")
    void test_EqualsAndHashCode_DoNotTriggerIdResolution() {
        // given - a twin sharing the same source and an "alien" node with another source
        final ElementTreeNode twin = ElementTreeNode.builder().withSnapshotElement(snapshotElement).build();
        final IElementDefinitionAccessor otherSource = mock(IElementDefinitionAccessor.class);
        final ElementTreeNode alien = ElementTreeNode.builder().withSnapshotElement(otherSource).build();
        // when / then
        assertEquals(node, twin);
        assertEquals(node.hashCode(), twin.hashCode());
        assertNotEquals(node, alien);
        // the idSupplier is @EqualsAndHashCode.Exclude => no id resolution happens here
        verify(snapshotElement, never()).getId();
        verify(otherSource, never()).getId();
    }

    @Test
    @DisplayName("getId(): concurrent failing resolutions always report the domain exception")
    void test_GetId_ConcurrentFailingResolution_AlwaysReportsDomainException() throws Exception {
        // given
        when(snapshotElement.getId()).thenReturn(Optional.empty());
        final int threadCount = 8;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<Throwable>> outcomes = new ArrayList<>(threadCount);
        try {
            for (int i = 0; i < threadCount; i++) {
                outcomes.add(pool.submit((Callable<Throwable>) () -> {
                    startGate.await();
                    try {
                        node.getId();
                        // unexpected success
                        return null;
                    } catch (final Throwable t) {
                        return t;
                    }
                }));
            }
            startGate.countDown();
            // when / then - every thread observes exactly the domain exception, nothing hangs
            for (final Future<Throwable> outcome : outcomes) {
                final Throwable thrown = outcome.get(10, TimeUnit.SECONDS);
                assertNotNull(thrown, "expected an IllegalStateException but getId() succeeded");
                assertEquals(IllegalStateException.class, thrown.getClass());
                assertEquals(MISSING_ID_MESSAGE, thrown.getMessage());
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("getId(): high volume concurrent access stays consistent and exception free")
    void test_GetId_HighVolumeConcurrentAccess_StaysConsistent() throws Exception {
        // given
        final String expected = "Patient/concurrent";
        when(snapshotElement.getId()).thenReturn(Optional.of(expected));
        final int threadCount = 50;
        final int callsPerThread = 100;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<Boolean>> outcomes = new ArrayList<>(threadCount);
        try {
            for (int i = 0; i < threadCount; i++) {
                outcomes.add(pool.submit((Callable<Boolean>) () -> {
                    startGate.await();
                    for (int call = 0; call < callsPerThread; call++) {
                        if (!expected.equals(node.getId())) {
                            return Boolean.FALSE;
                        }
                    }
                    return Boolean.TRUE;
                }));
            }
            startGate.countDown();
            // when / then - all 5000 invocations must return the correct value
            for (final Future<Boolean> outcome : outcomes) {
                assertTrue(outcome.get(30, TimeUnit.SECONDS), "every invocation must return '" + expected + "'");
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("getId(): behaves identically when invoked through the IElementTreeNode interface")
    void test_GetId_ViaInterfaceReference() {
        // given - polymorphic reference to the implementation under test
        final IElementTreeNode reference = node;
        when(snapshotElement.getId()).thenReturn(Optional.of("Observation/9"));
        // when / then
        assertEquals("Observation/9", reference.getId());
        verify(snapshotElement, times(1)).getId();
    }

    @Test
    @DisplayName("getId(): happy path resolution is not reported as an error condition")
    void test_GetId_HappyPath_DoesNotSurfaceAnErrorCondition() {
        // given
        when(snapshotElement.getId()).thenReturn(Optional.of("Patient/logged"));
        // when / then - the resolution passes through logger.entry()/exit() only;
        // no throwable (and hence no error-level event) is produced.
        final String result = assertDoesNotThrow(node::getId);
        assertEquals("Patient/logged", result);
    }

    @Test
    @DisplayName("getId(): failure path routes the domain exception through the throwing logging path")
    void test_GetId_FailurePath_RethrowsTheLoggedException() {
        // given
        when(snapshotElement.getId()).thenReturn(Optional.empty());
        // when - logger.throwing(...) logs the failure and returns the very same instance
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> node.getId());
        // then - the logged exception reaches the caller unchanged
        assertEquals(MISSING_ID_MESSAGE, thrown.getMessage());
        assertNotNull(thrown.getStackTrace());
    }

    @Test
    @DisplayName("getId(): java.lang.Error propagates unchanged and does not poison the memoized slot")
    void test_GetId_PropagatesAssertionError_AndDoesNotPoisonCache() {
        // given
        when(snapshotElement.getId()).thenThrow(new AssertionError("corrupted snapshot")).thenReturn(Optional.of("Patient/after-error"));
        // when
        final AssertionError thrown = assertThrows(AssertionError.class, () -> node.getId());
        // then - untouched ...
        assertEquals("corrupted snapshot", thrown.getMessage());
        // ... and nothing was cached, so the next call resolves normally
        assertEquals("Patient/after-error", node.getId());
        verify(snapshotElement, times(2)).getId();
    }

    @Test
    @DisplayName("getId(): a sneaky-thrown checked IOException reaches the caller unwrapped")
    void test_GetId_PropagatesSneakyCheckedIOException() {
        // given - smuggle a checked exception past the compiler via Mockito
        doAnswer(invocation -> {
            throw new IOException("disk offline");
        }).when(snapshotElement).getId();
        // when
        final IOException thrown = assertThrows(IOException.class, () -> node.getId());
        // then - no UndeclaredThrowableException, no wrapper, no domain exception
        assertEquals(IOException.class, thrown.getClass());
        assertEquals("disk offline", thrown.getMessage());
    }

    @Test
    @DisplayName("getId(): StackOverflowError is never converted into the domain exception")
    void test_GetId_PropagatesStackOverflowError() {
        // given
        when(snapshotElement.getId()).thenThrow(new StackOverflowError());
        // when / then - the else-branch is only reached for a genuinely absent Optional
        assertThrows(StackOverflowError.class, () -> node.getId());
        assertThrows(StackOverflowError.class, () -> node.getId());
        // nothing got cached, the fatal error is recomputed every time
        verify(snapshotElement, times(2)).getId();
    }

    @Test
    @DisplayName("getId(): foreign runtime exceptions are not masked by the domain exception")
    void test_GetId_PropagatesUnsupportedOperationException() {
        // given
        when(snapshotElement.getId()).thenThrow(new UnsupportedOperationException("source is read-only"));
        // when
        final UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> node.getId());
        // then
        assertEquals("source is read-only", thrown.getMessage());
    }
}
