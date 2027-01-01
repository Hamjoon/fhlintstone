package de.fhlintstone.accessors.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
// Add other imports if necessary
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Property;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PropertyAccessorR5_getMinCardinality_Test {

    private static final int MIN_CARDINALITY = 123;

    @Mock
    private IAccessorCache cache;

    @Mock
    private Property property;

    private PropertyAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // given: a mocked wrapped FHIR R5 property returning a fixed minimum cardinality
        when(property.getMinCardinality()).thenReturn(MIN_CARDINALITY);
        // given: the accessor under test, built from the mocked cache and property
        accessor = new PropertyAccessorR5(cache, property);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        Mockito.framework().clearInlineMocks();
    }

    /**
     * Creates a stand-alone mock delegate whose {@code getMinCardinality()} yields the given value.
     */
    private static Property delegateReturning(final int minCardinality) {
        final Property delegate = mock(Property.class);
        when(delegate.getMinCardinality()).thenReturn(minCardinality);
        return delegate;
    }

    /**
     * Wraps the given delegate into an accessor under test (sharing the mocked cache).
     */
    private PropertyAccessorR5 accessorWrapping(final Property delegate) {
        return new PropertyAccessorR5(cache, delegate);
    }

    /**
     * Invokes a sibling accessor method on a best effort basis. Some sibling methods require
     * further configuration of the mocked {@link Property}; any failure is irrelevant for the
     * focal method and therefore ignored.
     */
    private static void invokeIgnoringErrors(final Supplier<?> action) {
        try {
            action.get();
        } catch (Throwable ignored) {
            // intentionally ignored - only used to prove state independence of getMinCardinality()
        }
    }

    @Test
    @DisplayName("getMinCardinality() delegates to the wrapped property")
    void test_GetMinCardinality() {
        // when
        final int actual = accessor.getMinCardinality();
        // then
        assertEquals(MIN_CARDINALITY, actual);
        verify(property).getMinCardinality();
        verifyNoMoreInteractions(property);
    }

    @Test
    @DisplayName("getMinCardinality() returns zero for a property without a minimum")
    void test_GetMinCardinality_Zero() {
        // given
        when(property.getMinCardinality()).thenReturn(0);
        // when
        final int actual = accessor.getMinCardinality();
        // then
        assertEquals(0, actual);
        verify(property).getMinCardinality();
    }

    @Test
    @DisplayName("getMinCardinality() is independent of the accessor cache")
    void test_GetMinCardinality_DoesNotUseCache() {
        // when
        accessor.getMinCardinality();
        // then
        verifyNoInteractions(cache);
    }

    @ParameterizedTest(name = "mandatory property with min cardinality = {0}")
    @ValueSource(ints = { 1, 2 })
    @DisplayName("getMinCardinality() returns mandatory cardinalities (1, 2, ...) unchanged")
    void test_GetMinCardinality_MandatoryProperty(final int minCardinality) {
        // given: a property representing a mandatory element (min = 1) or a repeating one (min = 2)
        final Property delegate = delegateReturning(minCardinality);
        final PropertyAccessorR5 localAccessor = accessorWrapping(delegate);
        // when
        final int actual = localAccessor.getMinCardinality();
        // then: no clamping / transformation happens inside the accessor
        assertEquals(minCardinality, actual);
        verify(delegate).getMinCardinality();
        verifyNoMoreInteractions(delegate);
    }

    @Test
    @DisplayName("getMinCardinality() returns 0 for an optional property (boundary branch)")
    void test_GetMinCardinality_OptionalProperty() {
        // given: an optional element, e.g. "birthDate" with default cardinality
        final Property delegate = delegateReturning(0);
        final PropertyAccessorR5 localAccessor = accessorWrapping(delegate);
        // when
        final int actual = localAccessor.getMinCardinality();
        // then
        assertEquals(0, actual);
        verify(delegate).getMinCardinality();
        verifyNoMoreInteractions(delegate);
    }

    @Test
    @DisplayName("getMinCardinality() is idempotent - repeated calls return the identical value")
    void test_GetMinCardinality_RepeatedCallsAreIdempotent() {
        // when
        final int first = accessor.getMinCardinality();
        final int second = accessor.getMinCardinality();
        // then: the accessor holds no mutable state
        assertEquals(MIN_CARDINALITY, first);
        assertEquals(MIN_CARDINALITY, second);
        verify(property, times(2)).getMinCardinality();
        verifyNoMoreInteractions(property);
    }

    @Test
    @DisplayName("getMinCardinality() stays stable after sibling accessor methods have been invoked")
    void test_GetMinCardinality_StableAfterSiblingMethods() {
        // given: a property with min cardinality 1
        final Property delegate = delegateReturning(1);
        final PropertyAccessorR5 localAccessor = accessorWrapping(delegate);
        // when: all sibling accessors of the same contract are exercised
        invokeIgnoringErrors(localAccessor::getDefinition);
        invokeIgnoringErrors(localAccessor::getName);
        invokeIgnoringErrors(localAccessor::getTypeCode);
        invokeIgnoringErrors(localAccessor::getMaxCardinality);
        invokeIgnoringErrors(localAccessor::hasValues);
        invokeIgnoringErrors(localAccessor::isList);
        invokeIgnoringErrors(localAccessor::getValues);
        invokeIgnoringErrors(localAccessor::toString);
        // then: the delegated minimum cardinality is untouched
        assertEquals(1, localAccessor.getMinCardinality());
    }

    @Test
    @DisplayName("Two accessors wrapping different properties keep independent cardinalities")
    void test_GetMinCardinality_NoSharedStateBetweenInstances() {
        // given: one optional (min = 0) and one mandatory (min = 1) accessor
        final Property optionalDelegate = delegateReturning(0);
        final Property mandatoryDelegate = delegateReturning(1);
        final PropertyAccessorR5 optionalAccessor = accessorWrapping(optionalDelegate);
        final PropertyAccessorR5 mandatoryAccessor = accessorWrapping(mandatoryDelegate);
        // when / then: no static/shared state behind the delegation
        assertEquals(0, optionalAccessor.getMinCardinality());
        assertEquals(1, mandatoryAccessor.getMinCardinality());
        // interleaved calls must never influence each other
        assertEquals(1, mandatoryAccessor.getMinCardinality());
        assertEquals(0, optionalAccessor.getMinCardinality());
    }

    @Test
    @DisplayName("getMinCardinality() raises a NullPointerException when the wrapped property is null")
    void test_GetMinCardinality_NullProperty() {
        // when / then: the single return statement dereferences a null property
        assertThrows(NullPointerException.class, () -> {
            final PropertyAccessorR5 nullPropertyAccessor = new PropertyAccessorR5(cache, null);
            nullPropertyAccessor.getMinCardinality();
        });
    }

    @Test
    @DisplayName("getMinCardinality() propagates a RuntimeException raised by the delegate unwrapped")
    void test_GetMinCardinality_RuntimeExceptionIsPropagated() {
        // given: the delegate fails
        final Property delegate = mock(Property.class);
        doThrow(new RuntimeException("boom")).when(delegate).getMinCardinality();
        final PropertyAccessorR5 localAccessor = accessorWrapping(delegate);
        // when / then: no catch-and-default behaviour, no substituted cardinality
        final RuntimeException thrown = assertThrows(RuntimeException.class, localAccessor::getMinCardinality);
        assertEquals("boom", thrown.getMessage());
    }

    @Test
    @DisplayName("getMinCardinality() propagates specific exception types and Errors from the delegate")
    void test_GetMinCardinality_SpecificExceptionsAndErrors() {
        // given: a read-only property implementation rejecting the read
        final Property readOnly = mock(Property.class);
        doThrow(new UnsupportedOperationException("read-only property")).when(readOnly).getMinCardinality();
        final PropertyAccessorR5 readOnlyAccessor = accessorWrapping(readOnly);
        final UnsupportedOperationException unsupported = assertThrows(UnsupportedOperationException.class, readOnlyAccessor::getMinCardinality);
        assertEquals("read-only property", unsupported.getMessage());
        // given: a property in a lifecycle-violating state
        final Property uninitialized = mock(Property.class);
        doThrow(new IllegalStateException("property not initialized")).when(uninitialized).getMinCardinality();
        final PropertyAccessorR5 uninitializedAccessor = accessorWrapping(uninitialized);
        final IllegalStateException illegalState = assertThrows(IllegalStateException.class, uninitializedAccessor::getMinCardinality);
        assertEquals("property not initialized", illegalState.getMessage());
        // given: a fatal error - the accessor must not catch Throwable/Error
        final Property fatal = mock(Property.class);
        doThrow(new Error("OOM-simulated")).when(fatal).getMinCardinality();
        final PropertyAccessorR5 fatalAccessor = accessorWrapping(fatal);
        final Error error = assertThrows(Error.class, fatalAccessor::getMinCardinality);
        assertEquals("OOM-simulated", error.getMessage());
    }

    @ParameterizedTest(name = "cardinality {0} is passed through untouched")
    @ValueSource(ints = { -1, Integer.MIN_VALUE, Integer.MAX_VALUE })
    @DisplayName("getMinCardinality() neither validates nor clamps cardinality values")
    void test_GetMinCardinality_OutOfRangeValuesAreReturnedUnchanged(final int cardinality) {
        // given: a delegate yielding a nonsensical/extreme value
        final Property delegate = delegateReturning(cardinality);
        final PropertyAccessorR5 localAccessor = accessorWrapping(delegate);
        // when
        final int actual = localAccessor.getMinCardinality();
        // then: pure pass-through, no arithmetic, no IllegalArgumentException
        assertEquals(cardinality, actual);
        verify(delegate).getMinCardinality();
        verifyNoMoreInteractions(delegate);
    }

//     @Test
//     @DisplayName("getMinCardinality() surfaces the HAPI default of 0 for an unconfigured Property")
//     void test_GetMinCardinality_UnconfiguredRealProperty() {
//         // given: a freshly constructed, completely unconfigured property
//         final Property unconfigured = new Property();
//         final PropertyAccessorR5 localAccessor = accessorWrapping(unconfigured);
//         // when / then: no NPE / IllegalStateException, the framework default is surfaced
//         final int actual = assertDoesNotThrow(localAccessor::getMinCardinality);
//         assertEquals(0, actual);
//     }

    @Test
    @DisplayName("getMinCardinality() returns the delegate's default int value for an unstubbed mock")
    void test_GetMinCardinality_UnstubbedDelegate() {
        // given: a mock without any stubbing configured
        final Property unstubbed = mock(Property.class);
        final PropertyAccessorR5 localAccessor = accessorWrapping(unstubbed);
        // when
        final int actual = localAccessor.getMinCardinality();
        // then: Mockito's default int return value (0) is forwarded, nothing fails
        assertEquals(0, actual);
        verify(unstubbed).getMinCardinality();
        verifyNoMoreInteractions(unstubbed);
    }

    @Test
    @DisplayName("getMinCardinality() is dispatched correctly through the IPropertyAccessor contract")
    void test_GetMinCardinality_ThroughInterfaceReference() {
        // given: a mandatory property accessed via the interface reference
        final Property delegate = delegateReturning(1);
        final IPropertyAccessor interfaceAccessor = accessorWrapping(delegate);
        // when
        final int actual = interfaceAccessor.getMinCardinality();
        // then: no ClassCastException / AbstractMethodError / UnsupportedOperationException
        assertEquals(1, actual);
        verify(delegate).getMinCardinality();
    }

    @Test
    @DisplayName("getMinCardinality() is safe for concurrent reads of the final property field")
    void test_GetMinCardinality_ConcurrentInvocations() throws InterruptedException {
        // given: one shared accessor wrapping a mandatory property
        final Property delegate = delegateReturning(1);
        final PropertyAccessorR5 sharedAccessor = accessorWrapping(delegate);
        final int threadCount = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<Integer>> futures = new ArrayList<>();
        try {
            // when: all threads read the cardinality simultaneously
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    startGate.await();
                    return sharedAccessor.getMinCardinality();
                }));
            }
            startGate.countDown();
            // then: every thread observes the same value and no exception occurs
            for (final Future<Integer> future : futures) {
                final Integer value = future.get(5, TimeUnit.SECONDS);
                assertNotNull(value);
                assertEquals(1, value.intValue());
            }
        } finally {
            executor.shutdownNow();
        }
    }
}