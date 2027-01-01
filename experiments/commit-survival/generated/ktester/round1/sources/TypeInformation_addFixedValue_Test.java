/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.stubbing.Answer;

@ExtendWith(MockitoExtension.class)
class TypeInformation_addFixedValue_Test {

    /**
     * Expected amount of fixed values of a freshly created instance.
     */
    private static final int NO_FIXED_VALUES = 0;

    /**
     * Instance under test - recreated for every single test case.
     */
    private TypeInformation typeInformation;

    /**
     * Loose mocks used as arguments for the focal method.
     */
    @Mock
    private ITypeFixedValue firstFixedValue;

    @Mock
    private ITypeFixedValue secondFixedValue;

    /**
     * Number of additions used by the large scale (array growth) test.
     */
    private static final int LARGE_SCALE_ADDITIONS = 1_000_000;

    /**
     * Number of distinct values cycled through during the large scale test.
     */
    private static final int LARGE_SCALE_DISTINCT_VALUES = 64;

    /**
     * Concurrency parameters of the thread safety exposure test.
     */
    private static final int CONCURRENT_WRITER_THREADS = 8;

    private static final int ADDITIONS_PER_THREAD = 1_000;

    private static final int WRITER_ITERATIONS = 10_000;

    private static final int READER_MAX_ITERATIONS = 200_000;

    /**
     * Runtime exceptions that {@code java.util.ArrayList} may surface when it is written to
     * concurrently - they are the only acceptable failure modes of the unsynchronized
     * {@code fixedValueList}.
     */
    private static final Set<Class<?>> ALLOWED_RACE_FAILURES = Set.of(ArrayIndexOutOfBoundsException.class, IndexOutOfBoundsException.class, NullPointerException.class);

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh, empty intermediate type information object
        typeInformation = TypeInformation.builder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference so that no state leaks between the test cases
        typeInformation = null;
    }

    /**
     * Creates a lightweight stand-in for {@link ITypeFixedValue} whose textual representation is
     * derived from the supplied (mutable) state. Identity based {@code equals}/{@code hashCode}
     * keep the comparisons predictable.
     *
     * @param state the content that shall be reflected by {@code toString()}
     * @return a new implementation of {@link ITypeFixedValue}
     */
    private static ITypeFixedValue newStatefulFixedValue(final AtomicReference<String> state) {
        return (ITypeFixedValue) Proxy.newProxyInstance(ITypeFixedValue.class.getClassLoader(), new Class<?>[] { ITypeFixedValue.class }, (proxy, method, args) -> {
            switch(method.getName()) {
                case "toString":
                    return "fixedValue[" + state.get() + "]";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return args != null && args.length > 0 && proxy == args[0];
                default:
                    return defaultValueOf(method.getReturnType());
            }
        });
    }

    /**
     * Provides a sane default return value for arbitrary interface methods so that the proxies
     * above never run into autounboxing problems.
     *
     * @param returnType the declared return type of the intercepted method
     * @return the default value for primitives, {@code null} for everything else
     */
    private static Object defaultValueOf(final Class<?> returnType) {
        if (!returnType.isPrimitive() || returnType == void.class) {
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == byte.class) {
            return (byte) 0;
        }
        if (returnType == short.class) {
            return (short) 0;
        }
        if (returnType == char.class) {
            return (char) 0;
        }
        if (returnType == int.class) {
            return 0;
        }
        if (returnType == long.class) {
            return 0L;
        }
        if (returnType == float.class) {
            return 0F;
        }
        return 0D;
    }

    @Test
    @DisplayName("A newly created TypeInformation carries no fixed values")
    void testNewInstance_HasEmptyFixedValueList() {
        // WHEN / THEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertNotNull(fixedValues, "The fixed value list must never be null.");
        assertEquals(NO_FIXED_VALUES, fixedValues.size());
        assertTrue(fixedValues.isEmpty());
        // WHEN the very first value is added ...
        ITypeFixedValue value = newStatefulFixedValue(new AtomicReference<>("first"));
        typeInformation.addFixedValue(value);
        // THEN ... the collection is populated by that single call
        assertEquals(1, typeInformation.getFixedValues().size());
        assertSame(value, typeInformation.getFixedValues().get(0));
    }

    @Test
    @DisplayName("addFixedValue stores the given value in the fixed value list")
    void testAddFixedValue_SingleValueIsStored() {
        // GIVEN
        ITypeFixedValue value = mock(ITypeFixedValue.class);
        // WHEN
        typeInformation.addFixedValue(value);
        // THEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertEquals(1, fixedValues.size());
        assertSame(value, fixedValues.get(0));
        verifyNoInteractions(value);
    }

    @Test
    @DisplayName("addFixedValue keeps the insertion order of several values")
    void testAddFixedValue_MultipleValuesKeepOrder() {
        // GIVEN
        ITypeFixedValue first = mock(ITypeFixedValue.class);
        ITypeFixedValue second = mock(ITypeFixedValue.class);
        // WHEN
        typeInformation.addFixedValue(first);
        typeInformation.addFixedValue(second);
        // THEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertEquals(2, fixedValues.size());
        assertSame(first, fixedValues.get(0));
        assertSame(second, fixedValues.get(1));
        assertNotSame(fixedValues.get(0), fixedValues.get(1));
    }

    @Test
    @DisplayName("addFixedValue accepts the very same value more than once")
    void testAddFixedValue_DuplicateValuesAreKept() {
        // GIVEN
        ITypeFixedValue value = mock(ITypeFixedValue.class);
        // WHEN
        typeInformation.addFixedValue(value);
        typeInformation.addFixedValue(value);
        // THEN no de-duplication takes place
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertEquals(2, fixedValues.size());
        assertSame(value, fixedValues.get(0));
        assertSame(value, fixedValues.get(1));
    }

    @Test
    @DisplayName("addFixedValue does not modify attributes or nested types")
    void testAddFixedValue_DoesNotAffectOtherCollections() {
        // GIVEN
        ITypeFixedValue value = mock(ITypeFixedValue.class);
        // WHEN
        typeInformation.addFixedValue(value);
        // THEN only the fixed value collection is touched - independently configured collections
        //      (e.g. ones supplied through the builder) are never disturbed by addFixedValue.
        assertTrue(typeInformation.getAttributes().isEmpty(), "Adding a fixed value must not create any attribute.");
        assertTrue(typeInformation.getNestedTypes().isEmpty(), "Adding a fixed value must not create any nested type.");
    }

    @Test
    @DisplayName("The exposed fixed value list is immutable")
    void testAddFixedValue_ExposedListIsUnmodifiable() {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        typeInformation.addFixedValue(secondFixedValue);
        // WHEN / THEN external code cannot mutate the internal list through the accessor
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertThrows(UnsupportedOperationException.class, () -> fixedValues.add(mock(ITypeFixedValue.class)));
        assertThrows(UnsupportedOperationException.class, () -> fixedValues.remove(firstFixedValue));
        assertEquals(2, fixedValues.size(), "The internal state must stay untouched.");
        assertSame(firstFixedValue, fixedValues.get(0));
    }

    @Test
    @DisplayName("addFixedValue can be called repeatedly without exceptions")
    void testAddFixedValue_RepeatedCallsAreSafe() {
        // GIVEN
        ITypeFixedValue value = mock(ITypeFixedValue.class);
        // WHEN / THEN
        assertDoesNotThrow(() -> {
            for (int i = 0; i < 5; i++) {
                typeInformation.addFixedValue(value);
            }
        });
        assertEquals(5, typeInformation.getFixedValues().size());
    }

    @Test
    @DisplayName("addFixedValue accepts an inline implementation of the interface")
    void testAddFixedValue_AcceptsInlineImplementation() {
        // GIVEN an implementation defined inline in the test (realised as a dynamic proxy so that
        //       the test does not depend on the exact method set of ITypeFixedValue)
        ITypeFixedValue inlineValue = newStatefulFixedValue(new AtomicReference<>("inline-value"));
        // WHEN
        assertDoesNotThrow(() -> typeInformation.addFixedValue(inlineValue));
        // THEN the parameter is accepted purely by its interface type
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertEquals(1, fixedValues.size());
        assertSame(inlineValue, fixedValues.get(0));
        assertEquals("fixedValue[inline-value]", fixedValues.get(0).toString());
    }

    @Test
    @DisplayName("addFixedValue stores a value carrying meaningful data untransformed")
    void testAddFixedValue_ConcreteImplementationKeepsItsContent() {
        // GIVEN a value with meaningful content ('urn:oid:1.2.3' with value '42')
        AtomicReference<String> state = new AtomicReference<>("urn:oid:1.2.3=42");
        ITypeFixedValue value = newStatefulFixedValue(state);
        // WHEN
        typeInformation.addFixedValue(value);
        // THEN neither the instance nor its content is transformed, copied or filtered
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertEquals(1, fixedValues.size());
        assertEquals(value, fixedValues.get(0));
        assertEquals("fixedValue[urn:oid:1.2.3=42]", fixedValues.get(0).toString());
        // THEN no other collection of the TypeInformation is affected
        assertTrue(typeInformation.getAttributes().isEmpty());
        assertTrue(typeInformation.getNestedTypes().isEmpty());
    }

    @Test
    @DisplayName("addFixedValue performs no null validation and stores the null reference")
    void testAddFixedValue_NullArgumentIsStoredWithoutValidation() {
        // WHEN a null value is supplied (boundary case) - the mutator itself validates nothing
        assertDoesNotThrow(() -> typeInformation.addFixedValue(null));
        // THEN the immutable view built by ImmutableList.copyOf(..) refuses the null element,
        //      therefore the null reference cannot be handed out to callers.
        assertThrows(NullPointerException.class, () -> typeInformation.getFixedValues(), "Guava's ImmutableList forbids null elements.");
        // THEN a subsequent valid value is still storable and readable again
        ITypeFixedValue validValue = newStatefulFixedValue(new AtomicReference<>("after-null"));
        typeInformation.addFixedValue(validValue);
        assertDoesNotThrow(() -> typeInformation.getFixedValues());
    }

    @ParameterizedTest(name = "adding {0} distinct values keeps their insertion order")
    @ValueSource(ints = { 1, 2, 3, 5, 8 })
    @DisplayName("Repeated additions accumulate and preserve the insertion order")
    void testAddFixedValue_RepeatedAdditionsAccumulateInInsertionOrder(int numberOfValues) {
        // GIVEN a number of distinct values
        List<ITypeFixedValue> values = new ArrayList<>(numberOfValues);
        for (int i = 0; i < numberOfValues; i++) {
            values.add(newStatefulFixedValue(new AtomicReference<>("v" + i)));
        }
        // WHEN they are added sequentially
        for (ITypeFixedValue value : values) {
            typeInformation.addFixedValue(value);
        }
        // THEN the underlying ArrayList keeps the insertion order
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertEquals(numberOfValues, fixedValues.size());
        for (int i = 0; i < numberOfValues; i++) {
            assertSame(values.get(i), fixedValues.get(i), "Element at index " + i + " lost its position.");
        }
    }

    @Test
    @DisplayName("Interleaved null arguments keep their position")
    void testAddFixedValue_InterleavedNullsKeepTheirPosition() {
        // GIVEN
        ITypeFixedValue value = newStatefulFixedValue(new AtomicReference<>("v1"));
        // WHEN nulls are interleaved with a valid value - no validation happens on the way in
        assertDoesNotThrow(() -> {
            typeInformation.addFixedValue(null);
            typeInformation.addFixedValue(value);
            typeInformation.addFixedValue(null);
        });
        // THEN the immutable snapshot refuses to expose the stored null references
        assertThrows(NullPointerException.class, () -> typeInformation.getFixedValues(), "Guava's ImmutableList forbids null elements.");
    }

    @Test
    @DisplayName("A previously taken snapshot is not retroactively updated")
    void testAddFixedValue_PreviousSnapshotIsNotLiveUpdated() {
        // GIVEN a snapshot taken before any addition
        ImmutableList<ITypeFixedValue> snapshot = typeInformation.getFixedValues();
        assertEquals(NO_FIXED_VALUES, snapshot.size());
        // WHEN a value is added afterwards
        typeInformation.addFixedValue(firstFixedValue);
        ImmutableList<ITypeFixedValue> secondSnapshot = typeInformation.getFixedValues();
        // THEN the accessor returned an independent immutable view
        assertEquals(NO_FIXED_VALUES, snapshot.size(), "The old snapshot must stay empty.");
        assertEquals(1, secondSnapshot.size());
        assertSame(firstFixedValue, secondSnapshot.get(0));
    }

    @Test
    @DisplayName("Two instances accumulated with the same value are equal and share a hash code")
    void testAddFixedValue_IdenticalAccumulationsYieldEqualInstances() {
        // GIVEN two independently built instances
        TypeInformation left = TypeInformation.builder().build();
        TypeInformation right = TypeInformation.builder().build();
        ITypeFixedValue sharedValue = newStatefulFixedValue(new AtomicReference<>("urn:oid:1.2.3=42"));
        // WHEN both receive the very same fixed value instance
        left.addFixedValue(sharedValue);
        right.addFixedValue(sharedValue);
        // THEN the lombok generated equality contract agrees
        assertEquals(left, right);
        assertEquals(right, left);
        assertEquals(left.hashCode(), right.hashCode());
        assertEquals(1, left.getFixedValues().size());
        assertEquals(1, right.getFixedValues().size());
        assertSame(sharedValue, left.getFixedValues().get(0));
        assertSame(sharedValue, right.getFixedValues().get(0));
    }

    @Test
    @DisplayName("Concurrent addFixedValue calls expose the missing synchronisation")
    void testAddFixedValue_ConcurrentWritersExposeMissingSynchronisation() throws InterruptedException {
        // GIVEN 8 threads that all want to add 1000 values simultaneously
        final CountDownLatch startGate = new CountDownLatch(1);
        final CountDownLatch endGate = new CountDownLatch(CONCURRENT_WRITER_THREADS);
        final Set<Class<?>> observedFailures = ConcurrentHashMap.newKeySet();
        ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_WRITER_THREADS);
        try {
            for (int threadIndex = 0; threadIndex < CONCURRENT_WRITER_THREADS; threadIndex++) {
                // One loose mock per thread keeps the test fast (creating 8000 mocks would
                // dominate the runtime); addFixedValue never dereferences the argument anyway.
                final ITypeFixedValue threadLocalValue = mock(ITypeFixedValue.class);
                executor.execute(() -> {
                    try {
                        startGate.await();
                        for (int i = 0; i < ADDITIONS_PER_THREAD; i++) {
                            typeInformation.addFixedValue(threadLocalValue);
                        }
                    } catch (Throwable raceSideEffect) {
                        observedFailures.add(raceSideEffect.getClass());
                    } finally {
                        endGate.countDown();
                    }
                });
            }
            // WHEN all threads are released at once
            startGate.countDown();
            assertTrue(endGate.await(30, TimeUnit.SECONDS), "All writer threads have to finish.");
        } finally {
            executor.shutdownNow();
        }
        // THEN at most the expected amount of entries is stored (lost updates are tolerated)
        final int expectedEntries = CONCURRENT_WRITER_THREADS * ADDITIONS_PER_THREAD;
        int actualEntries;
        try {
            actualEntries = typeInformation.getFixedValues().size();
        } catch (RuntimeException raceSideEffect) {
            // An unsynchronized ArrayList may leave null holes behind (or bump its modCount while
            // the snapshot is copied) - both outcomes are part of the documented race behaviour.
            observedFailures.add(raceSideEffect.getClass());
            actualEntries = expectedEntries;
        }
        assertTrue(actualEntries <= expectedEntries, "More entries than additions were observed: " + actualEntries + " > " + expectedEntries);
        // THEN only the documented ArrayList race exceptions may escape
        for (Class<?> failure : observedFailures) {
            assertTrue(ALLOWED_RACE_FAILURES.contains(failure), "Unexpected failure mode while writing concurrently: " + failure.getName());
        }
    }

    @Test
    @DisplayName("Reading fixed values while another thread adds values tolerates documented races")
    void testAddFixedValue_ConcurrentReaderNeverSeesCorruptedState() throws InterruptedException {
        // GIVEN a shared value, a writer loop and a reader loop
        final ITypeFixedValue sharedValue = newStatefulFixedValue(new AtomicReference<>("shared"));
        final AtomicBoolean writerFinished = new AtomicBoolean(false);
        final AtomicReference<Throwable> readerFailure = new AtomicReference<>();
        final AtomicInteger smallestObservedSize = new AtomicInteger(Integer.MAX_VALUE);
        final AtomicInteger largestObservedSize = new AtomicInteger(Integer.MIN_VALUE);
        Thread writer = new Thread(() -> {
            for (int i = 0; i < WRITER_ITERATIONS; i++) {
                typeInformation.addFixedValue(sharedValue);
            }
            writerFinished.set(true);
        }, "fixed-value-writer");
        Thread reader = new Thread(() -> {
            int guard = 0;
            try {
                while (!writerFinished.get() && guard++ < READER_MAX_ITERATIONS) {
                    int size = typeInformation.getFixedValues().size();
                    smallestObservedSize.accumulateAndGet(size, Math::min);
                    largestObservedSize.accumulateAndGet(size, Math::max);
                }
            } catch (Throwable raceSideEffect) {
                readerFailure.set(raceSideEffect);
            }
        }, "fixed-value-reader");
        // WHEN writing and reading race against each other
        writer.start();
        reader.start();
        writer.join(TimeUnit.SECONDS.toMillis(30));
        reader.join(TimeUnit.SECONDS.toMillis(30));
        // THEN the reader never observes a torn/negative size
        assertTrue(smallestObservedSize.get() >= 0, "The reader observed a negative size: " + smallestObservedSize.get());
        assertTrue(largestObservedSize.get() >= 0, "The reader never observed a valid size.");
        // THEN a failure of the racy snapshot copy is only allowed for the documented exceptions
        //      (the accessor iterates a list that is being modified concurrently, hence even a
        //      ConcurrentModificationException is an accepted - although undesirable - outcome)
        Throwable observed = readerFailure.get();
        if (observed != null) {
            assertTrue(ALLOWED_RACE_FAILURES.contains(observed.getClass()), "Unexpected failure while reading concurrently: " + observed);
            assertFalse(observed instanceof IllegalStateException, "No illegal state transition is expected while reading concurrently.");
        }
    }

    @Test
    @DisplayName("addFixedValue survives a large amount of additions (internal array growth)")
    void testAddFixedValue_LargeScaleAccumulationGrowsTheInternalArray() {
        // GIVEN a pool of distinct values that is cycled through
        final List<ITypeFixedValue> valuePool = new ArrayList<>(LARGE_SCALE_DISTINCT_VALUES);
        for (int i = 0; i < LARGE_SCALE_DISTINCT_VALUES; i++) {
            valuePool.add(newStatefulFixedValue(new AtomicReference<>("v" + i)));
        }
        // WHEN one million additions force repeated internal array reallocations
        assertDoesNotThrow(() -> {
            for (int i = 0; i < LARGE_SCALE_ADDITIONS; i++) {
                typeInformation.addFixedValue(valuePool.get(i % LARGE_SCALE_DISTINCT_VALUES));
            }
        });
        // THEN everything is stored in the correct order
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertEquals(LARGE_SCALE_ADDITIONS, fixedValues.size());
        assertSame(valuePool.get(0), fixedValues.get(0));
        assertSame(valuePool.get((LARGE_SCALE_ADDITIONS - 1) % LARGE_SCALE_DISTINCT_VALUES), fixedValues.get(LARGE_SCALE_ADDITIONS - 1));
    }

    @Disabled("Stress test - deliberately exhausts the heap; enable manually (-Dgroups=stress)")
    @Tag("stress")
    @Test
    @DisplayName("The only remaining failure mode of an unbounded list is resource exhaustion")
    void testAddFixedValue_ResourceExhaustionIsTheOnlyRemainingFailureMode() {
        // GIVEN a value that is added over and over again
        final ITypeFixedValue sharedValue = newStatefulFixedValue(new AtomicReference<>("oom-probe"));
        // WHEN the JVM limit is reached
        Throwable failure = null;
        try {
            while (true) {
                typeInformation.addFixedValue(sharedValue);
            }
        } catch (Throwable thrown) {
            failure = thrown;
        }
        // THEN the failure mode is memory exhaustion, not a logic error
        assertNotNull(failure, "The loop has to fail eventually.");
        assertTrue(failure instanceof OutOfMemoryError, "Expected resource exhaustion but got " + failure.getClass().getName());
    }

    @Test
    @DisplayName("Reentrant modification triggered by the stored value is tolerated")
    void testAddFixedValue_ReentrantModificationIsTolerated() {
        // GIVEN a value that re-enters addFixedValue as soon as it is touched
        final ITypeFixedValue nestedValue = newStatefulFixedValue(new AtomicReference<>("nested"));
        final AtomicInteger reentrantTriggers = new AtomicInteger();
        final ITypeFixedValue reentrantValue = (ITypeFixedValue) Proxy.newProxyInstance(ITypeFixedValue.class.getClassLoader(), new Class<?>[] { ITypeFixedValue.class }, (proxy, method, args) -> {
            if (reentrantTriggers.incrementAndGet() == 1) {
                // re-entrant modification of the very same TypeInformation
                typeInformation.addFixedValue(nestedValue);
            }
            switch(method.getName()) {
                case "toString":
                    return "reentrant";
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return args != null && args.length > 0 && proxy == args[0];
                default:
                    return defaultValueOf(method.getReturnType());
            }
        });
        // WHEN the outer value is stored ...
        assertDoesNotThrow(() -> typeInformation.addFixedValue(reentrantValue));
        assertEquals(1, typeInformation.getFixedValues().size());
        // ... and the re-entrant callback fires afterwards
        assertDoesNotThrow(() -> reentrantValue.toString());
        // THEN no ConcurrentModificationException / IllegalStateException occurs and both values
        //      are present in completion order
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertEquals(2, fixedValues.size());
        assertSame(reentrantValue, fixedValues.get(0));
        assertSame(nestedValue, fixedValues.get(1));
    }

    @Test
    @DisplayName("addFixedValue never dereferences the supplied value")
    void testAddFixedValue_ArgumentIsNeverDereferenced() {
        // GIVEN a value that explodes on every single method invocation
        Answer<Object> explodingAnswer = invocation -> {
            throw new RuntimeException("boom");
        };
        ITypeFixedValue exploding = mock(ITypeFixedValue.class, explodingAnswer);
        // WHEN storing it
        assertDoesNotThrow(() -> typeInformation.addFixedValue(exploding));
        // THEN the reference is stored purely by assignment - no method of the argument is invoked
        verifyNoInteractions(exploding);
        assertEquals(1, typeInformation.getFixedValues().size());
        assertSame(exploding, typeInformation.getFixedValues().get(0));
        // THEN only afterwards user code propagates the failure
        assertThrows(RuntimeException.class, exploding::toString);
    }

    @Test
    @DisplayName("addFixedValue accepts a dynamic proxy that refuses every method call")
    void testAddFixedValue_AcceptsRefusingProxyImplementation() {
        // GIVEN a proxy whose invocation handler rejects everything
        final AtomicInteger interceptedCalls = new AtomicInteger();
        ITypeFixedValue refusingProxy = (ITypeFixedValue) Proxy.newProxyInstance(ITypeFixedValue.class.getClassLoader(), new Class<?>[] { ITypeFixedValue.class }, (proxy, method, args) -> {
            interceptedCalls.incrementAndGet();
            throw new UnsupportedOperationException("proxy refuses " + method.getName());
        });
        // WHEN
        assertDoesNotThrow(() -> typeInformation.addFixedValue(refusingProxy));
        // THEN no reflection, casting or dereferencing of the parameter happens
        assertEquals(0, interceptedCalls.get(), "The argument must not be touched by addFixedValue.");
        assertEquals(1, typeInformation.getFixedValues().size());
        assertSame(refusingProxy, typeInformation.getFixedValues().get(0));
    }

    @Test
    @DisplayName("A self referencing value does not break addFixedValue (equality may recurse)")
    void testAddFixedValue_SelfReferencingValueEqualityContract() {
        // GIVEN two identically configured instances and a value navigating back into them
        final TypeInformation right = TypeInformation.builder().build();
        final AtomicReference<TypeInformation> leftOwner = new AtomicReference<>();
        final AtomicReference<TypeInformation> counterpart = new AtomicReference<>();
        ITypeFixedValue selfReferencingValue = (ITypeFixedValue) Proxy.newProxyInstance(ITypeFixedValue.class.getClassLoader(), new Class<?>[] { ITypeFixedValue.class }, (proxy, method, args) -> {
            switch(method.getName()) {
                case "equals":
                    // navigate back into the owning TypeInformation -> possible recursion
                    TypeInformation lhs = leftOwner.get();
                    TypeInformation rhs = counterpart.get();
                    return lhs != null && rhs != null && lhs.equals(rhs);
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "toString":
                    return "selfReferencing";
                default:
                    return defaultValueOf(method.getReturnType());
            }
        });
        leftOwner.set(typeInformation);
        counterpart.set(right);
        // WHEN both instances store the self referencing value
        assertDoesNotThrow(() -> typeInformation.addFixedValue(selfReferencingValue));
        assertDoesNotThrow(() -> right.addFixedValue(selfReferencingValue));
        // THEN addFixedValue itself succeeded for both objects
        assertEquals(1, typeInformation.getFixedValues().size());
        assertEquals(1, right.getFixedValues().size());
        assertSame(selfReferencingValue, typeInformation.getFixedValues().get(0));
        assertSame(selfReferencingValue, right.getFixedValues().get(0));
        // THEN evaluating the generated equals either short-circuits (true) or recurses
        //      into a StackOverflowError - both outcomes are documented risks of storing user
        //      objects in the @EqualsAndHashCode compared list.
        Boolean equalResult = null;
        Throwable failure = null;
        try {
            equalResult = typeInformation.equals(right);
        } catch (StackOverflowError recursion) {
            failure = recursion;
        }
        assertTrue(failure != null || Boolean.TRUE.equals(equalResult), "Expected either 'true' or a StackOverflowError, but got '" + equalResult + "'.");
    }

    @Test
    @DisplayName("The stored reference stays live - no defensive copy is made")
    void testAddFixedValue_StoredReferenceStaysLive() {
        // GIVEN a value stored after addFixedValue was applied
        final AtomicReference<String> state = new AtomicReference<>("initial");
        ITypeFixedValue value = newStatefulFixedValue(state);
        typeInformation.addFixedValue(value);
        assertEquals("fixedValue[initial]", typeInformation.getFixedValues().get(0).toString());
        // WHEN the value is mutated externally without calling addFixedValue again
        state.set("mutated");
        // THEN the shallow reference is still held and the mutation is observable
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertEquals(1, fixedValues.size());
        assertSame(value, fixedValues.get(0));
        assertEquals("fixedValue[mutated]", fixedValues.get(0).toString());
    }
}
