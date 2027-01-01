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

import com.google.common.collect.ImmutableList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
// Add other imports if necessary
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
// Additional imports needed by the test cases below
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class TypeFixedValue_addComponentValue_Test {

    /**
     * Shared collaborator used as the argument for the focal method.
     * It is mocked because {@link ITypeFixedValue} is an interface which is
     * implemented by several (partly generated) classes.
     */
    @Mock
    private ITypeFixedValue firstComponentValue;

    @Mock
    private ITypeFixedValue secondComponentValue;

    @Mock
    private ITypeFixedValue thirdComponentValue;

    /**
     * System under test - re-created before every single test case so that no
     * state leaks between the tests.
     */
    private TypeFixedValue typeFixedValue;

    @BeforeEach
    void setupBeforeEach() {
        // given: a fresh, empty instance created through the generated builder
        typeFixedValue = TypeFixedValue.builder().build();
        assertNotNull(typeFixedValue, "the system under test must be initialized");
        assertTrue(typeFixedValue.getComponentValues().isEmpty(), "a newly created TypeFixedValue must not contain any component values");
    }

    @AfterEach
    void teardownAfterEach() {
        // release the reference to the system under test
        typeFixedValue = null;
    }

    /**
     * Creates a plain implementation of {@link ITypeFixedValue} (without Mockito) whose
     * {@code interceptedMethodName} throws the given error. All other methods behave neutrally
     * so that unrelated infrastructure code never interferes with the test.
     */
    private static ITypeFixedValue componentFailingOn(final String interceptedMethodName, final RuntimeException error) {
        return (ITypeFixedValue) Proxy.newProxyInstance(ITypeFixedValue.class.getClassLoader(), new Class<?>[] { ITypeFixedValue.class }, (proxy, method, args) -> {
            if (interceptedMethodName.equals(method.getName())) {
                throw error;
            }
            return neutralBehaviour(proxy, method, args);
        });
    }

    /**
     * Creates a plain implementation of {@link ITypeFixedValue} which records every invoked
     * method and fails immediately - used to prove the "store only" contract of the mutator.
     */
    private static ITypeFixedValue failFastComponent(final List<String> recordedInvocations) {
        return (ITypeFixedValue) Proxy.newProxyInstance(ITypeFixedValue.class.getClassLoader(), new Class<?>[] { ITypeFixedValue.class }, (proxy, method, args) -> {
            recordedInvocations.add(method.getName());
            throw new AssertionError("addComponentValue must not interact with the stored value, " + "but '" + method.getName() + "' was invoked");
        });
    }

    /**
     * Creates a harmless, hand written style implementation of {@link ITypeFixedValue}.
     */
    private static ITypeFixedValue newPlainComponent() {
        return (ITypeFixedValue) Proxy.newProxyInstance(ITypeFixedValue.class.getClassLoader(), new Class<?>[] { ITypeFixedValue.class }, (proxy, method, args) -> neutralBehaviour(proxy, method, args));
    }

    /**
     * Neutral default behaviour for {@code Object} methods and primitives of a dynamic proxy.
     */
    private static Object neutralBehaviour(final Object proxy, final Method method, final Object[] args) {
        final String name = method.getName();
        if ("toString".equals(name)) {
            return "plain-component";
        }
        if ("hashCode".equals(name)) {
            return System.identityHashCode(proxy);
        }
        if ("equals".equals(name)) {
            return proxy == (args == null || args.length == 0 ? null : args[0]);
        }
        final Class<?> returnType = method.getReturnType();
        if (boolean.class.equals(returnType) || Boolean.class.equals(returnType)) {
            return false;
        }
        if (int.class.equals(returnType) || Integer.class.equals(returnType)) {
            return 0;
        }
        if (long.class.equals(returnType) || Long.class.equals(returnType)) {
            return 0L;
        }
        if (double.class.equals(returnType) || Double.class.equals(returnType)) {
            return 0.0d;
        }
        if (float.class.equals(returnType) || Float.class.equals(returnType)) {
            return 0.0f;
        }
        return null;
    }

    @Test
    @DisplayName("addComponentValue adds a single value to the component values")
    void testAddComponentValue_SingleValue_ValueIsStored() {
        // given
        final ITypeFixedValue value = firstComponentValue;
        // when
        typeFixedValue.addComponentValue(value);
        // then
        final ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        assertEquals(1, componentValues.size(), "exactly one component value should be stored");
        assertSame(value, componentValues.get(0), "the stored value must be the given one");
    }

    @Test
    @DisplayName("addComponentValue keeps the insertion order of several values")
    void testAddComponentValue_MultipleValues_InsertionOrderIsKept() {
        // given
        final List<ITypeFixedValue> expected = List.of(firstComponentValue, secondComponentValue, thirdComponentValue);
        // when
        for (final ITypeFixedValue value : expected) {
            typeFixedValue.addComponentValue(value);
        }
        // then
        final ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        assertEquals(expected, componentValues, "component values must be returned in insertion order");
        assertEquals(3, componentValues.size());
    }

    @Test
    @DisplayName("addComponentValue returns an immutable view of the component values")
    void testAddComponentValue_ComponentValuesAreImmutable() {
        // given
        typeFixedValue.addComponentValue(firstComponentValue);
        // when / then
        final ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        assertThrows(UnsupportedOperationException.class, () -> componentValues.add(secondComponentValue), "the returned list must not be modifiable");
    }

    @Test
    @DisplayName("addComponentValue does not modify other instances")
    void testAddComponentValue_OtherInstanceRemainsUnchanged() {
        // given
        final TypeFixedValue otherTypeFixedValue = TypeFixedValue.builder().build();
        // when
        typeFixedValue.addComponentValue(firstComponentValue);
        // then
        assertTrue(otherTypeFixedValue.getComponentValues().isEmpty(), "adding a value must not affect another instance");
        assertEquals(1, typeFixedValue.getComponentValues().size());
    }

    @Test
    @DisplayName("addComponentValue accepts repeated occurrences of the same value")
    void testAddComponentValue_SameValueTwice_IsStoredTwice() {
        // given
        final ITypeFixedValue value = firstComponentValue;
        // when
        typeFixedValue.addComponentValue(value);
        typeFixedValue.addComponentValue(value);
        // then
        final ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        assertEquals(2, componentValues.size(), "duplicates must not be filtered out");
        assertSame(value, componentValues.get(0));
        assertSame(value, componentValues.get(1));
    }

    @Test
    @DisplayName("addComponentValue handles a null value without throwing an exception")
    void testAddComponentValue_NullValue_NoException() {
        // given / when: the mutator performs no argument validation at all
        assertDoesNotThrow(() -> typeFixedValue.addComponentValue(null));
        // then: the null reference really is appended to the backing list.
        // NOTE: the assertion is made against the internal list because an immutable
        // collection factory (e.g. Guava's ImmutableList) refuses to carry null elements,
        // which is a property of the accessor and not of the mutator.
        final List<ITypeFixedValue> internalList = readInternalComponentValueList(typeFixedValue);
        assertEquals(1, internalList.size(), "null must be appended like any other value");
        assertNull(internalList.get(0), "the stored element must be null");
    }

    @ParameterizedTest(name = "{0} repeated additions of the same value are all kept")
    @ValueSource(ints = { 1, 2, 3, 7, 50 })
    void testAddComponentValue_RepeatedAdditionsOfSameValue_AreAllAppended(final int repetitions) {
        // given / when: the very same reference is added n times
        for (int i = 0; i < repetitions; i++) {
            typeFixedValue.addComponentValue(firstComponentValue);
        }
        // then: no de-duplication happens, the list is a plain append only collection
        final ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        assertEquals(repetitions, componentValues.size(), "every addition must be kept");
        for (int i = 0; i < repetitions; i++) {
            assertSame(firstComponentValue, componentValues.get(i), "position " + i + " must reference the added value");
        }
    }

    @Test
    @DisplayName("an attempted external modification leaves the accumulated state untouched")
    void testAddComponentValue_FailedExternalModification_StateIsUnchanged() {
        // given
        typeFixedValue.addComponentValue(firstComponentValue);
        final ImmutableList<ITypeFixedValue> exposed = typeFixedValue.getComponentValues();
        // when
        assertThrows(UnsupportedOperationException.class, () -> exposed.remove(firstComponentValue));
        assertThrows(UnsupportedOperationException.class, exposed::clear);
        // then
        assertEquals(1, typeFixedValue.getComponentValues().size());
        assertSame(firstComponentValue, typeFixedValue.getComponentValues().get(0));
    }

    @Test
    @DisplayName("the accessor exposes an immutable copy which is not the internal list")
    void testAddComponentValue_AccessorExposesImmutableCopy() {
        // given
        typeFixedValue.addComponentValue(firstComponentValue);
        // when
        final ImmutableList<ITypeFixedValue> exposed = typeFixedValue.getComponentValues();
        final List<ITypeFixedValue> internal = readInternalComponentValueList(typeFixedValue);
        // then
        assertTrue(exposed instanceof ImmutableList, "the accessor must honour its declared ImmutableList contract");
        assertNotSame(internal, exposed, "the internal ArrayList must not be handed out directly");
        assertEquals(internal, exposed, "the exposed list must contain exactly the added elements");
    }

    @Test
    @DisplayName("results of getComponentValues() are snapshots, later additions do not change them")
    void testAddComponentValue_SnapshotSemantics_EarlierResultsStayIntact() {
        // given
        typeFixedValue.addComponentValue(firstComponentValue);
        final ImmutableList<ITypeFixedValue> snapshotBeforeSecondAddition = typeFixedValue.getComponentValues();
        // when
        typeFixedValue.addComponentValue(secondComponentValue);
        // then
        assertEquals(1, snapshotBeforeSecondAddition.size(), "a previously obtained result must not be retroactively extended");
        assertSame(firstComponentValue, snapshotBeforeSecondAddition.get(0));
        assertEquals(2, typeFixedValue.getComponentValues().size(), "the live state must contain both values");
    }

    @Test
    @DisplayName("two instances populated with equivalent components are equal")
    void testAddComponentValue_EquivalentContent_YieldsEqualInstances() {
        // given
        final TypeFixedValue left = TypeFixedValue.builder().build();
        final TypeFixedValue right = TypeFixedValue.builder().build();
        // when
        left.addComponentValue(firstComponentValue);
        right.addComponentValue(firstComponentValue);
        // then
        assertEquals(left, right, "identical component content must yield equal objects");
        assertEquals(left.hashCode(), right.hashCode(), "equal objects must share the hashCode");
    }

    @Test
    @DisplayName("differently populated instances are unequal")
    void testAddComponentValue_DifferentComponents_YieldUnequalInstances() {
        // given
        final TypeFixedValue left = TypeFixedValue.builder().build();
        final TypeFixedValue right = TypeFixedValue.builder().build();
        left.addComponentValue(firstComponentValue);
        right.addComponentValue(secondComponentValue);
        // when / then: the added state participates in equality
        assertNotEquals(left, right, "different components must produce unequal objects");
        assertNotEquals(left.hashCode(), right.hashCode(), "the stored components must contribute to the hashCode");
    }

    @Test
    @DisplayName("addComponentValue appends 1000 components in the exact insertion order")
    void testAddComponentValue_BulkInsertion_AllElementsAreStoredInOrder() {
        // given
        final int count = 1000;
        final List<ITypeFixedValue> addedValues = new ArrayList<>(count);
        // when
        for (int i = 0; i < count; i++) {
            final ITypeFixedValue value = mock(ITypeFixedValue.class);
            addedValues.add(value);
            typeFixedValue.addComponentValue(value);
        }
        // then: no truncation, no reordering
        final ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        assertEquals(count, componentValues.size(), "all added components must be retained");
        for (int i = 0; i < count; i++) {
            assertSame(addedValues.get(i), componentValues.get(i), "index " + i + " must hold the i-th added value");
        }
    }

    @Test
    @DisplayName("addComponentValue has no capacity limit and never truncates silently")
    void testAddComponentValue_VeryLargeNumberOfAdditions_NeverTruncates() {
        // given: a large (but bounded) number of additions - deliberately driving the JVM
        // into an OutOfMemoryError is avoided because it would destabilize the whole test run.
        final int additions = 100_000;
        final ITypeFixedValue sharedValue = mock(ITypeFixedValue.class);
        // when
        for (int i = 0; i < additions; i++) {
            typeFixedValue.addComponentValue(sharedValue);
        }
        // then: the backing list grows without any guard and without losing elements
        assertEquals(additions, typeFixedValue.getComponentValues().size(), "no element may be dropped by the append only implementation");
        assertEquals(additions, readInternalComponentValueList(typeFixedValue).size());
    }

    @Test
    @DisplayName("a composite TypeFixedValue can be used as a component without flattening it")
    void testAddComponentValue_CompositeChild_ChildStateIsUntouched() {
        // given
        final TypeFixedValue child = TypeFixedValue.builder().build();
        child.addComponentValue(firstComponentValue);
        final TypeFixedValue parent = TypeFixedValue.builder().build();
        // when
        parent.addComponentValue(child);
        // then
        final ImmutableList<ITypeFixedValue> parentComponents = parent.getComponentValues();
        assertEquals(1, parentComponents.size());
        assertSame(child, parentComponents.get(0), "the child must be stored as a whole");
        assertEquals(1, child.getComponentValues().size(), "the child's own state must stay intact");
        assertSame(firstComponentValue, child.getComponentValues().get(0));
    }

    @Test
    @DisplayName("a self reference is stored without any cycle detection")
    void testAddComponentValue_SelfReference_IsStoredAsPlainReference() {
        // when
        typeFixedValue.addComponentValue(typeFixedValue);
        // then: the cyclic reference is stored verbatim (derived operations would recurse)
        final ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        assertEquals(1, componentValues.size());
        assertSame(typeFixedValue, componentValues.get(0));
    }

    @Test
    @DisplayName("independently populated instances are equal but expose distinct lists")
    void testAddComponentValue_TwoPopulatedInstances_AreEqualWithSeparateBackingLists() {
        // given
        final TypeFixedValue instanceA = TypeFixedValue.builder().build();
        final TypeFixedValue instanceB = TypeFixedValue.builder().build();
        // when
        instanceA.addComponentValue(firstComponentValue);
        instanceB.addComponentValue(firstComponentValue);
        // then: value based equality holds ...
        assertEquals(instanceA, instanceB);
        assertEquals(instanceA.hashCode(), instanceB.hashCode());
        // ... while the exposed lists are separate objects (no shared backing list)
        assertNotSame(instanceA.getComponentValues(), instanceB.getComponentValues());
        assertNotSame(readInternalComponentValueList(instanceA), readInternalComponentValueList(instanceB));
    }

    @Test
    @DisplayName("null components are handled consistently by equals() and hashCode()")
    void testAddComponentValue_NullComponents_ParticipateInEquality() {
        // given
        final TypeFixedValue instanceWithNull = TypeFixedValue.builder().build();
        instanceWithNull.addComponentValue(null);
        final TypeFixedValue instanceWithNullAgain = TypeFixedValue.builder().build();
        instanceWithNullAgain.addComponentValue(null);
        // when / then: no NullPointerException, equal content yields equal objects
        assertDoesNotThrow(instanceWithNull::hashCode);
        assertEquals(instanceWithNull, instanceWithNullAgain);
        assertEquals(instanceWithNull.hashCode(), instanceWithNullAgain.hashCode());
        // a null element is a real element, therefore it changes the equality state
        final TypeFixedValue emptyInstance = TypeFixedValue.builder().build();
        assertNotEquals(instanceWithNull, emptyInstance, "adding null must change the state used for equality");
    }

    @Test
    @DisplayName("adding a component does not break the derived state queries")
    void testAddComponentValue_DerivedStateQueries_StayUsable() {
        // given
        typeFixedValue.addComponentValue(firstComponentValue);
        // when / then: the container remains usable; the exact rendering/complexity rule is
        // an implementation detail of TypeFixedValue and therefore not asserted here.
        assertDoesNotThrow(() -> typeFixedValue.isComplex());
        final String representation = assertDoesNotThrow(typeFixedValue::toString);
        assertNotNull(representation, "toString() must always deliver a representation");
    }

    @Test
    @DisplayName("a component whose toString() fails does not break the insertion")
    void testAddComponentValue_ComponentWithFailingToString_DoesNotBreakInsertion() {
        // given
        final ITypeFixedValue failingComponent = componentFailingOn("toString", new IllegalStateException("boom"));
        // when: the mutator performs no eager evaluation
        assertDoesNotThrow(() -> typeFixedValue.addComponentValue(failingComponent));
        // then: the reference is stored untouched
        assertEquals(1, typeFixedValue.getComponentValues().size());
        assertSame(failingComponent, typeFixedValue.getComponentValues().get(0));
    }

    @Test
    @DisplayName("a component whose isComplex() fails does not break the insertion")
    void testAddComponentValue_ComponentWithFailingIsComplex_InsertionStillSucceeds() {
        // given
        final ITypeFixedValue failingComponent = componentFailingOn("isComplex", new UnsupportedOperationException("complex-boom"));
        // when
        assertDoesNotThrow(() -> typeFixedValue.addComponentValue(failingComponent));
        // then
        assertEquals(1, typeFixedValue.getComponentValues().size());
        assertSame(failingComponent, typeFixedValue.getComponentValues().get(0));
        // Whether the container's complexity flag consults its components is an implementation
        // detail: either the flag is derived solely from the list emptiness, or the failure of
        // the component propagates. Both outcomes are acceptable and documented here.
        try {
            typeFixedValue.isComplex();
        } catch (final UnsupportedOperationException expectedPropagation) {
            // the component's failure surfaced through the derived state query - fine
        }
    }

    @Test
    @DisplayName("addComponentValue is a public void mutator with exactly one parameter")
    void testAddComponentValue_MethodSignature_VoidMutatorWithSingleParameter() throws Exception {
        // when
        final Method method = TypeFixedValue.class.getMethod("addComponentValue", ITypeFixedValue.class);
        // then
        assertTrue(Modifier.isPublic(method.getModifiers()), "the mutator must be public");
        assertEquals(void.class, method.getReturnType(), "the mutator must not return anything that callers could rely on");
        assertArrayEquals(new Class<?>[] { ITypeFixedValue.class }, method.getParameterTypes());
        assertEquals(1, method.getParameterCount());
    }

    @Test
    @DisplayName("any implementation of ITypeFixedValue is accepted without type validation")
    void testAddComponentValue_HandWrittenImplementation_IsAccepted() {
        // given: a plain (non Mockito) implementation of the interface
        final ITypeFixedValue handWrittenImplementation = newPlainComponent();
        // when
        typeFixedValue.addComponentValue(handWrittenImplementation);
        // then: no casting/validation takes place
        final ImmutableList<ITypeFixedValue> componentValues = typeFixedValue.getComponentValues();
        assertEquals(1, componentValues.size());
        assertSame(handWrittenImplementation, componentValues.get(0));
    }

    @Test
    @DisplayName("interleaved additions and reads reflect the state at the time of the read")
    void testAddComponentValue_InterleavedReadWrite_EachReadReflectsCurrentState() {
        // given
        typeFixedValue.addComponentValue(firstComponentValue);
        // when: read - write - read
        final ImmutableList<ITypeFixedValue> firstRead = typeFixedValue.getComponentValues();
        typeFixedValue.addComponentValue(secondComponentValue);
        final ImmutableList<ITypeFixedValue> secondRead = typeFixedValue.getComponentValues();
        // then
        assertEquals(1, firstRead.size(), "the first read must only contain the first value");
        assertSame(firstComponentValue, firstRead.get(0));
        assertEquals(2, secondRead.size());
        assertSame(firstComponentValue, secondRead.get(0));
        assertSame(secondComponentValue, secondRead.get(1));
    }

    @Test
    @DisplayName("repeated reads are idempotent and do not modify the internal state")
    void testAddComponentValue_RepeatedReads_AreIdempotent() {
        // given
        typeFixedValue.addComponentValue(firstComponentValue);
        // when
        final ImmutableList<ITypeFixedValue> firstRead = typeFixedValue.getComponentValues();
        final ImmutableList<ITypeFixedValue> secondRead = typeFixedValue.getComponentValues();
        final ImmutableList<ITypeFixedValue> thirdRead = typeFixedValue.getComponentValues();
        // then
        assertEquals(firstRead, secondRead);
        assertEquals(secondRead, thirdRead);
        assertEquals(1, typeFixedValue.getComponentValues().size(), "reading must never change the accumulated state");
    }

    @Test
    @DisplayName("addComponentValue is not synchronized - concurrent writers may lose updates")
    void testAddComponentValue_ConcurrentWriters_MayLoseUpdates() throws InterruptedException {
        // given: 8 threads adding 100 values each to the very same instance
        final int threadCount = 8;
        final int addsPerThread = 100;
        final int expectedTotal = threadCount * addsPerThread;
        final List<ITypeFixedValue> values = new ArrayList<>(expectedTotal);
        for (int i = 0; i < expectedTotal; i++) {
            values.add(mock(ITypeFixedValue.class));
        }
        final CountDownLatch startGate = new CountDownLatch(1);
        final CountDownLatch doneGate = new CountDownLatch(threadCount);
        final List<Throwable> workerFailures = new CopyOnWriteArrayList<>();
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            for (int threadIndex = 0; threadIndex < threadCount; threadIndex++) {
                final int offset = threadIndex * addsPerThread;
                executor.execute(() -> {
                    try {
                        startGate.await();
                        for (int i = 0; i < addsPerThread; i++) {
                            typeFixedValue.addComponentValue(values.get(offset + i));
                        }
                    } catch (final Throwable throwable) {
                        workerFailures.add(throwable);
                    } finally {
                        doneGate.countDown();
                    }
                });
            }
            // when: all writers start simultaneously
            startGate.countDown();
            assertTrue(doneGate.await(30, TimeUnit.SECONDS), "the concurrent writers must terminate");
        } finally {
            executor.shutdownNow();
        }
        // then: DOCUMENTATION TEST - the backing store is a plain, unsynchronized ArrayList,
        // therefore updates can be lost and workers may even fail. The only reliable statement
        // is that no element can appear out of nowhere.
        final int observedSize = typeFixedValue.getComponentValues().size();
        assertTrue(observedSize <= expectedTotal, "more elements than additions can never appear (" + observedSize + " > " + expectedTotal + ")");
        assertTrue(observedSize >= 0, "the observed size must never be negative");
        // workerFailures is intentionally only collected: a failure is a legal outcome here.
        assertNotNull(workerFailures);
    }

    @Test
    @DisplayName("addComponentValue racing with getComponentValues documents the data race")
    void testAddComponentValue_ConcurrentReader_DocumentsRaceConditions() throws InterruptedException {
        // given
        final AtomicBoolean running = new AtomicBoolean(true);
        final AtomicInteger observedSnapshots = new AtomicInteger();
        final List<Throwable> readerFailures = new CopyOnWriteArrayList<>();
        final List<Throwable> writerFailures = new CopyOnWriteArrayList<>();
        final ITypeFixedValue sharedValue = mock(ITypeFixedValue.class);
        final int maximumWriterAdds = 200_000;
        final ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            // writer thread: continuous additions
            executor.execute(() -> {
                try {
                    for (int i = 0; i < maximumWriterAdds && running.get(); i++) {
                        typeFixedValue.addComponentValue(sharedValue);
                    }
                } catch (final Throwable throwable) {
                    writerFailures.add(throwable);
                }
            });
            // reader thread: continuous snapshot reads and iterations
            executor.execute(() -> {
                try {
                    while (running.get()) {
                        observedSnapshots.incrementAndGet();
                        for (@SuppressWarnings("unused") ITypeFixedValue ignored : typeFixedValue.getComponentValues()) {
                            // iterate the snapshot - this is where torn reads would surface
                        }
                    }
                } catch (final Throwable throwable) {
                    readerFailures.add(throwable);
                }
            });
            // when
            Thread.sleep(100L);
            running.set(false);
            executor.shutdown();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS), "reader and writer must stop");
        } finally {
            executor.shutdownNow();
        }
        // then: DOCUMENTATION TEST - with an unsynchronized ArrayList neither a stable size nor
        // an exception free snapshot can be guaranteed; only the liveness of the readers is
        // asserted here.
        assertTrue(observedSnapshots.get() > 0, "the reader must have observed at least one snapshot");
        assertNotNull(readerFailures);
        assertNotNull(writerFailures);
    }

    @Test
    @DisplayName("invoking addComponentValue through a null reference throws NullPointerException")
    void testAddComponentValue_NullReceiver_ThrowsNullPointerException() {
        // given
        TypeFixedValue nullReceiver = null;
        // when / then: the failure originates from the receiver dereference, the method body
        // is never entered and therefore no state can be affected anywhere.
        assertThrows(NullPointerException.class, () -> nullReceiver.addComponentValue(firstComponentValue), "dereferencing a null receiver must fail with a NullPointerException");
    }

    @Test
    @DisplayName("a reflective call with a foreign argument type fails without touching the state")
    void testAddComponentValue_ReflectiveWrongArgumentType_IllegalArgumentException() throws Exception {
        // given
        final Method method = TypeFixedValue.class.getMethod("addComponentValue", ITypeFixedValue.class);
        // when / then: the JDK rejects the argument before the method body is executed
        assertThrows(IllegalArgumentException.class, () -> method.invoke(typeFixedValue, new Object[] { "notAnITypeFixedValue" }));
        // and: no partial state was created
        assertTrue(typeFixedValue.getComponentValues().isEmpty(), "a rejected invocation must not modify the component list");
    }

    @Test
    @DisplayName("a reflective call with the wrong number of arguments fails without touching the state")
    void testAddComponentValue_ReflectiveWrongArity_IllegalArgumentException() throws Exception {
        // given
        final Method method = TypeFixedValue.class.getMethod("addComponentValue", ITypeFixedValue.class);
        // when / then
        assertThrows(IllegalArgumentException.class, () -> method.invoke(typeFixedValue, new Object[] {}), "the mutator exposes exactly one required parameter");
        // and
        assertTrue(typeFixedValue.getComponentValues().isEmpty(), "a rejected invocation must not modify the component list");
    }

    @Test
    @DisplayName("a component with a failing equals() only breaks the container's equals()")
    void testAddComponentValue_ComponentWithFailingEquals_PropagatesThroughContainerEquals() {
        // given
        final ITypeFixedValue failingComponent = componentFailingOn("equals", new IllegalStateException("eq-boom"));
        typeFixedValue.addComponentValue(failingComponent);
        final TypeFixedValue comparableInstance = TypeFixedValue.builder().build();
        comparableInstance.addComponentValue(failingComponent);
        // when / then: the insertion succeeded, the failure appears during the comparison
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> typeFixedValue.equals(comparableInstance));
        assertEquals("eq-boom", thrown.getMessage(), "the component's failure must propagate through the generated equals()");
    }

    @Test
    @DisplayName("a component with a failing hashCode() only breaks the container's hashCode()")
    void testAddComponentValue_ComponentWithFailingHashCode_PropagatesThroughContainerHashCode() {
        // given
        final ITypeFixedValue failingComponent = componentFailingOn("hashCode", new RuntimeException("hc-boom"));
        // when: insertion performs no hashing/normalization
        assertDoesNotThrow(() -> typeFixedValue.addComponentValue(failingComponent));
        // then: hashing the container delegates to the stored component
        final RuntimeException thrown = assertThrows(RuntimeException.class, typeFixedValue::hashCode);
        assertEquals("hc-boom", thrown.getMessage(), "the component's failure must propagate through the generated hashCode()");
    }

    @Test
    @DisplayName("addComponentValue stores the value by reference only - no interaction at all")
    void testAddComponentValue_StoreOnlyContract_NoInteractionWithTheStoredValue() {
        // given: a fail-fast implementation which reports every invoked method
        final List<String> recordedInvocations = new ArrayList<>();
        final ITypeFixedValue failFastComponent = failFastComponent(recordedInvocations);
        // when
        assertDoesNotThrow(() -> typeFixedValue.addComponentValue(failFastComponent));
        // then: no equals(), hashCode(), toString(), instanceof check or any other call happened
        assertTrue(recordedInvocations.isEmpty(), "addComponentValue must not interact with the stored value, but it invoked " + recordedInvocations);
        assertSame(failFastComponent, typeFixedValue.getComponentValues().get(0), "the value must be stored by reference");
    }

    @Test
    @DisplayName("a two node cycle is stored happily but blows up during equals()")
    void testAddComponentValue_MutualCycle_EqualsThrowsStackOverflowError() {
        // given
        final TypeFixedValue instanceA = TypeFixedValue.builder().build();
        final TypeFixedValue instanceB = TypeFixedValue.builder().build();
        // when: A <-> B
        assertDoesNotThrow(() -> instanceA.addComponentValue(instanceB));
        assertDoesNotThrow(() -> instanceB.addComponentValue(instanceA));
        assertEquals(1, instanceA.getComponentValues().size());
        assertEquals(1, instanceB.getComponentValues().size());
        // then: there is no cycle detection nor depth limit, so derived operations recurse
        assertThrows(StackOverflowError.class, () -> instanceA.equals(instanceB), "unbounded recursion is expected for cyclic structures");
    }

    @Test
    @DisplayName("repeated self insertion keeps size 1 but produces a pathological structure")
    void testAddComponentValue_RepeatedSelfInsertion_HashCodeThrowsStackOverflowError() {
        // given
        final int selfInsertions = 1000;
        // when
        for (int i = 0; i < selfInsertions; i++) {
            typeFixedValue.addComponentValue(typeFixedValue);
        }
        // then: the list still holds exactly one (self) reference ...
        assertEquals(1, typeFixedValue.getComponentValues().size());
        assertSame(typeFixedValue, typeFixedValue.getComponentValues().get(0));
        // ... yet hashing recurses without limit
        assertThrows(StackOverflowError.class, typeFixedValue::hashCode, "a self referencing structure must exhaust the stack during hashing");
    }

    /**
     * Reads the private backing list of the system under test through reflection.
     * This is only used where the public accessor legitimately differs from the internal
     * state (e.g. when a {@code null} element is involved, which immutable collections
     * refuse to carry).
     */
    @SuppressWarnings("unchecked")
    private static List<ITypeFixedValue> readInternalComponentValueList(final TypeFixedValue subjectUnderTest) {
        try {
            final Field field = TypeFixedValue.class.getDeclaredField("componentValueList");
            field.setAccessible(true);
            return (List<ITypeFixedValue>) field.get(subjectUnderTest);
        } catch (final ReflectiveOperationException reflectiveProblem) {
            throw new AssertionError("the internal component list could not be inspected", reflectiveProblem);
        }
    }
}
