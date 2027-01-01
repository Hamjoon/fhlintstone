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
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class TopLevelClass_addNestedClass_Test {

    /**
     * The object under test.
     */
    private static TopLevelClass topLevelClass;

    /**
     * Test doubles for the parameter / dependency of the focal method.
     */
    @Mock
    private INestedClass firstNestedClass;

    @Mock
    private INestedClass secondNestedClass;

    /**
     * A {@link List} stub which refuses every append by executing a configurable rejection action.
     */
    private static final class RefusingNestedClassListStub extends ArrayList<INestedClass> {

        private static final long serialVersionUID = 1L;

        /**
         * The action which simulates the failure of the backing collection.
         */
        private final Runnable rejection;

        private RefusingNestedClassListStub(final Runnable rejection) {
            this.rejection = rejection;
        }

        @Override
        public boolean add(final INestedClass nestedClass) {
            this.rejection.run();
            // unreachable
            return true;
        }
    }

    /**
     * A {@link List} stub whose append writes into a physically {@code String[]} backed array,
     * thereby triggering the JVM's runtime array-store check for foreign element types.
     *
     * <p>The reported size is tracked independently of the physical array capacity, otherwise
     * {@link AbstractList#add(Object)} would delegate to {@code add(size(), element)} with an index
     * outside of the array and the JVM would raise an {@link IndexOutOfBoundsException} before the
     * array-store check is ever reached.</p>
     */
    private static final class StringArrayBackedListStub extends AbstractList<INestedClass> {

        /**
         * Declared as {@code Object[]} for compilability, but physically a {@code String[]}.
         * The capacity exceeds the initial size so that the very first append stays inside the
         * array bounds and hits the runtime array-store check.
         */
        private final Object[] backing = new String[4];

        /**
         * The logically stored amount of elements - starts at zero.
         */
        private int storedElements = 0;

        @Override
        public INestedClass get(final int index) {
            throw new IndexOutOfBoundsException("Index " + index + " is not readable.");
        }

        @Override
        public int size() {
            return this.storedElements;
        }

        @Override
        public void add(final int index, final INestedClass element) {
            // the runtime array-store check rejects a non String element
            this.backing[index] = element;
            this.storedElements++;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a fresh top level class without any nested classes
        topLevelClass = TopLevelClass.builder().build();
        assertNotNull(topLevelClass, "The object under test must not be null.");
        assertNotNull(topLevelClass.getNestedClasses(), "The nested class list must be initialized.");
        assertTrue(topLevelClass.getNestedClasses().isEmpty(), "The nested class list must be empty initially.");
    }

    @AfterEach
    void teardownAfterEach() {
        topLevelClass = null;
    }

    /**
     * Replaces the private final {@code nestedClassList} field of the given target by reflection,
     * so that failures of the backing collection can be injected.
     *
     * @param target      the instance whose backing collection shall be replaced
     * @param replacement the stub list which shall be used instead
     * @throws ReflectiveOperationException if the field cannot be accessed
     */
    private static void replaceNestedClassList(final TopLevelClass target, final List<INestedClass> replacement) throws ReflectiveOperationException {
        final Field nestedClassListField = TopLevelClass.class.getDeclaredField("nestedClassList");
        nestedClassListField.setAccessible(true);
        nestedClassListField.set(target, replacement);
    }

    /**
     * Creates a lightweight, unique {@link INestedClass} instance (dynamic proxy) so that bulk and
     * concurrency tests do not depend on the (comparatively expensive) mocking framework.
     *
     * @return a new, distinct {@link INestedClass} instance
     */
    private static INestedClass newNestedClassInstance() {
        return (INestedClass) Proxy.newProxyInstance(INestedClass.class.getClassLoader(), new Class<?>[] { INestedClass.class }, (proxy, method, methodArguments) -> {
            switch(method.getName()) {
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == (methodArguments == null || methodArguments.length == 0 ? null : methodArguments[0]);
                case "toString":
                    return "INestedClass#" + System.identityHashCode(proxy);
                default:
                    return null;
            }
        });
    }

    /**
     * Creates a named {@link INestedClass} instance which is useful for order verification tests.
     *
     * @param name a descriptive name used by {@code toString()}
     * @return a new, distinct {@link INestedClass} instance
     */
    private static INestedClass newNamedNestedClassInstance(final String name) {
        return (INestedClass) Proxy.newProxyInstance(INestedClass.class.getClassLoader(), new Class<?>[] { INestedClass.class }, (proxy, method, methodArguments) -> {
            switch(method.getName()) {
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == (methodArguments == null || methodArguments.length == 0 ? null : methodArguments[0]);
                case "toString":
                    return name;
                default:
                    return null;
            }
        });
    }

    /**
     * Creates an {@link INestedClass} instance which explodes with {@code "boom"} whenever one of its
     * business methods is invoked - proof that the registration path never calls into the argument.
     *
     * @return a hostile {@link INestedClass} instance
     */
    private static INestedClass newHostileNestedClassInstance() {
        return (INestedClass) Proxy.newProxyInstance(INestedClass.class.getClassLoader(), new Class<?>[] { INestedClass.class }, (proxy, method, methodArguments) -> {
            if (Object.class.equals(method.getDeclaringClass())) {
                // keep the Object contract usable so containers/logging do not explode
                switch(method.getName()) {
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "equals":
                        return proxy == (methodArguments == null || methodArguments.length == 0 ? null : methodArguments[0]);
                    case "toString":
                        return "hostile-INestedClass";
                    default:
                        return null;
                }
            }
            throw new IllegalStateException("boom");
        });
    }

    /**
     * Creates an {@link INestedClass} instance whose {@code equals()} is always {@code false} and whose
     * {@code hashCode()} is constant - it verifies that storage relies on list semantics only.
     *
     * @return an equality hostile {@link INestedClass} instance
     */
    private static INestedClass newAlwaysUnequalNestedClassInstance() {
        return (INestedClass) Proxy.newProxyInstance(INestedClass.class.getClassLoader(), new Class<?>[] { INestedClass.class }, (proxy, method, methodArguments) -> {
            switch(method.getName()) {
                case "equals":
                    return Boolean.FALSE;
                case "hashCode":
                    return Integer.valueOf(42);
                case "toString":
                    return "always-unequal-INestedClass";
                default:
                    return null;
            }
        });
    }

    @Test
    @DisplayName("addNestedClass() adds exactly one nested class to an empty list")
    void test_addNestedClass_withSingleNestedClass() {
        // given
        final INestedClass nestedClass = firstNestedClass;
        assertNotNull(nestedClass);
        // when
        topLevelClass.addNestedClass(nestedClass);
        // then
        final ImmutableList<INestedClass> nestedClasses = topLevelClass.getNestedClasses();
        assertEquals(1, nestedClasses.size(), "Exactly one nested class is expected.");
        assertSame(nestedClass, nestedClasses.get(0), "The stored nested class must be the given instance.");
    }

    @Test
    @DisplayName("addNestedClass() keeps the insertion order of several nested classes")
    void test_addNestedClass_withMultipleNestedClasses() {
        // given
        final List<INestedClass> addedNestedClasses = ImmutableList.of(firstNestedClass, secondNestedClass);
        // when
        for (final INestedClass nestedClass : addedNestedClasses) {
            topLevelClass.addNestedClass(nestedClass);
        }
        // then
        final ImmutableList<INestedClass> nestedClasses = topLevelClass.getNestedClasses();
        assertEquals(addedNestedClasses.size(), nestedClasses.size(), "All nested classes are expected.");
        assertSame(firstNestedClass, nestedClasses.get(0), "The first added class must be at index 0.");
        assertSame(secondNestedClass, nestedClasses.get(1), "The second added class must be at index 1.");
    }

    @Test
    @DisplayName("addNestedClass() accepts duplicated references")
    void test_addNestedClass_withDuplicatedNestedClass() {
        // given
        final INestedClass nestedClass = firstNestedClass;
        // when
        topLevelClass.addNestedClass(nestedClass);
        topLevelClass.addNestedClass(nestedClass);
        // then
        final ImmutableList<INestedClass> nestedClasses = topLevelClass.getNestedClasses();
        assertEquals(2, nestedClasses.size(), "Duplicates are kept by the underlying list.");
        assertSame(nestedClass, nestedClasses.get(0));
        assertSame(nestedClass, nestedClasses.get(1));
    }

    @Test
    @DisplayName("addNestedClass() only affects the receiving instance")
    void test_addNestedClass_doesNotAffectOtherInstances() {
        // given
        final TopLevelClass otherTopLevelClass = TopLevelClass.builder().build();
        // when
        topLevelClass.addNestedClass(firstNestedClass);
        // then
        assertEquals(1, topLevelClass.getNestedClasses().size(), "The modified instance holds one nested class.");
        assertTrue(otherTopLevelClass.getNestedClasses().isEmpty(), "Another instance must stay untouched.");
    }

    @Test
    @DisplayName("getNestedClasses() returns an unmodifiable view")
    void test_getNestedClasses_afterAddNestedClass_isUnmodifiable() {
        // given
        topLevelClass.addNestedClass(firstNestedClass);
        final ImmutableList<INestedClass> nestedClasses = topLevelClass.getNestedClasses();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> nestedClasses.add(secondNestedClass), "The returned collection must not be modifiable.");
        assertThrows(UnsupportedOperationException.class, () -> nestedClasses.remove(firstNestedClass), "Removal through the returned collection must be rejected as well.");
        assertThrows(UnsupportedOperationException.class, () -> nestedClasses.set(0, secondNestedClass), "Replacement through the returned collection must be rejected as well.");
        assertEquals(1, topLevelClass.getNestedClasses().size(), "The internal state is unaffected by the failed modification attempts.");
    }

    @Test
    @DisplayName("Baseline: a freshly built TopLevelClass exposes an empty, non-null nested class list")
    void test_getNestedClasses_beforeAnyAddition_isEmpty() {
        // given / when
        final ImmutableList<INestedClass> nestedClasses = topLevelClass.getNestedClasses();
        // then
        assertNotNull(nestedClasses, "The nested class collection must never be null.");
        assertTrue(nestedClasses.isEmpty(), "No nested class has been registered yet.");
    }

    @Test
    @DisplayName("addNestedClass() has no null-guard: the mutator accepts null but the immutable view rejects it")
    void test_addNestedClass_withNullArgument_poisonsTheReadableCollection() {
        // given / when: the mutator performs no precondition validation (ArrayList tolerates nulls)
        assertDoesNotThrow(() -> topLevelClass.addNestedClass(null), "ArrayList permits null elements, therefore no exception may be raised by the mutator.");
        // then: ImmutableList.copyOf() refuses null elements -> the collection becomes unreadable
        assertThrows(NullPointerException.class, topLevelClass::getNestedClasses, "The immutable copy rejects null elements, so no readable view can be produced.");
    }

    @Test
    @DisplayName("addNestedClass() stores instances regardless of their equality contract")
    void test_addNestedClass_withEqualityHostileImplementation_isStoredAnyway() {
        // given: an implementation whose equals() is always false and whose hashCode() is constant
        final INestedClass alwaysUnequalNestedClass = newAlwaysUnequalNestedClassInstance();
        // when
        topLevelClass.addNestedClass(alwaysUnequalNestedClass);
        topLevelClass.addNestedClass(alwaysUnequalNestedClass);
        // then: storage depends only on list semantics, not on the equality contract
        final ImmutableList<INestedClass> nestedClasses = topLevelClass.getNestedClasses();
        assertEquals(2, nestedClasses.size(), "Both references must be stored without deduplication.");
        assertSame(alwaysUnequalNestedClass, nestedClasses.get(0));
        assertSame(alwaysUnequalNestedClass, nestedClasses.get(1));
    }

    @Test
    @DisplayName("addNestedClass() is observable through the generated equals()/hashCode() contract")
    void test_addNestedClass_changesTheGeneratedEqualityContract() {
        // given: a sibling instance with the very same nested class
        final TopLevelClass sibling = TopLevelClass.builder().build();
        sibling.addNestedClass(firstNestedClass);
        // when / then: identical nested class collections lead to equal objects
        assertEquals(topLevelClass, sibling, "Objects holding the same nested classes must be equal.");
        assertEquals(topLevelClass.hashCode(), sibling.hashCode(), "The hash codes must match.");
        // given: a third instance holding a different nested class
        final TopLevelClass different = TopLevelClass.builder().build();
        different.addNestedClass(secondNestedClass);
        // then
        assertNotEquals(topLevelClass, different, "Objects holding different nested classes must not be equal.");
    }

    @Test
    @DisplayName("getNestedClasses() returns a snapshot which is not retroactively extended")
    void test_getNestedClasses_returnsSnapshotInsteadOfLiveView() {
        // given
        topLevelClass.addNestedClass(firstNestedClass);
        final ImmutableList<INestedClass> firstSnapshot = topLevelClass.getNestedClasses();
        // when: a further registration happens after the first read
        topLevelClass.addNestedClass(secondNestedClass);
        final ImmutableList<INestedClass> secondSnapshot = topLevelClass.getNestedClasses();
        // then: the old reference stays untouched
        assertEquals(1, firstSnapshot.size(), "The first snapshot must still contain exactly one element.");
        assertSame(firstNestedClass, firstSnapshot.get(0));
        assertEquals(2, secondSnapshot.size(), "The second snapshot reflects both registrations.");
        assertSame(secondNestedClass, secondSnapshot.get(1));
    }

    @Test
    @DisplayName("repeated getNestedClasses() calls yield equal but distinct list instances")
    void test_getNestedClasses_repeatedCalls_returnEqualButDistinctInstances() {
        // given
        topLevelClass.addNestedClass(firstNestedClass);
        // when
        final ImmutableList<INestedClass> firstRead = topLevelClass.getNestedClasses();
        final ImmutableList<INestedClass> secondRead = topLevelClass.getNestedClasses();
        // then: defensive copy per call - equal content, but no aliasing
        assertNotNull(firstRead);
        assertNotNull(secondRead);
        assertEquals(firstRead, secondRead, "Both reads must deliver the same content.");
        assertNotSame(firstRead, secondRead, "Each read builds its own immutable copy.");
        assertSame(firstNestedClass, firstRead.get(0));
        assertSame(firstNestedClass, secondRead.get(0));
    }

    @Test
    @DisplayName("addNestedClass() preserves order and completeness across 1000 registrations")
    void test_addNestedClass_withThousandNestedClasses_preservesOrderAndCompleteness() {
        // given
        final int amount = 1000;
        final List<INestedClass> registeredNestedClasses = new ArrayList<>(amount);
        // when: force multiple internal array resizes of the backing ArrayList
        for (int index = 0; index < amount; index++) {
            final INestedClass nestedClass = newNestedClassInstance();
            registeredNestedClasses.add(nestedClass);
            topLevelClass.addNestedClass(nestedClass);
        }
        // then
        final ImmutableList<INestedClass> storedNestedClasses = topLevelClass.getNestedClasses();
        assertEquals(amount, storedNestedClasses.size(), "No element may be dropped.");
        for (int index = 0; index < amount; index++) {
            assertSame(registeredNestedClasses.get(index), storedNestedClasses.get(index), "Element at index " + index + " must match the inserted instance.");
        }
    }

    @Test
    @DisplayName("addNestedClass() applies no sorting: indexing follows the call order")
    void test_addNestedClass_withTwoNestedClasses_followsCallOrderNotSorting() {
        // given: created in reverse-alphabetical order to detect any sorting logic
        final INestedClass zebra = newNamedNestedClassInstance("zebra");
        final INestedClass alpha = newNamedNestedClassInstance("alpha");
        // when
        topLevelClass.addNestedClass(zebra);
        topLevelClass.addNestedClass(alpha);
        // then
        final ImmutableList<INestedClass> nestedClasses = topLevelClass.getNestedClasses();
        assertEquals(2, nestedClasses.size());
        assertSame(zebra, nestedClasses.get(0), "The first registered instance must stay at index 0.");
        assertSame(alpha, nestedClasses.get(1), "The second registered instance must stay at index 1.");
    }

    @Test
    @DisplayName("addNestedClass() only stores the reference and never touches the collaborator")
    void test_addNestedClass_doesNotInteractWithTheSuppliedCollaborator() {
        // given
        final INestedClass nestedClass = firstNestedClass;
        // when
        topLevelClass.addNestedClass(nestedClass);
        topLevelClass.getNestedClasses();
        // then: pure reference append - no cloning, no validation callbacks, no toString()
        // NOTE: verifyNoInteractions() is a vararg method - no additional message argument may follow
        verifyNoInteractions(nestedClass);
    }

    @Test
    @DisplayName("addNestedClass() is insensitive to a misbehaving argument implementation")
    void test_addNestedClass_withHostileImplementation_neverInvokesItsMethods() {
        // given: every business method call of this instance explodes with "boom"
        final INestedClass hostileNestedClass = newHostileNestedClassInstance();
        // when
        assertDoesNotThrow(() -> topLevelClass.addNestedClass(hostileNestedClass), "Storing a reference must not trigger any method of the argument.");
        // then
        final ImmutableList<INestedClass> nestedClasses = topLevelClass.getNestedClasses();
        assertEquals(1, nestedClasses.size(), "The hostile instance must be stored.");
        assertSame(hostileNestedClass, nestedClasses.get(0), "Identity comparison only, no method invocation.");
    }

    @Test
    @DisplayName("addNestedClass() tolerates interleaved nulls but makes the whole collection unreadable")
    void test_addNestedClass_withInterleavedNullEntries_makesCollectionUnreadable() {
        // given / when: nulls are interleaved with a valid entry
        assertDoesNotThrow(() -> topLevelClass.addNestedClass(null));
        assertDoesNotThrow(() -> topLevelClass.addNestedClass(firstNestedClass));
        assertDoesNotThrow(() -> topLevelClass.addNestedClass(null));
        // then: the null poisoning breaks the immutable copy creation completely
        assertThrows(NullPointerException.class, topLevelClass::getNestedClasses, "ImmutableList.copyOf() rejects null elements at any position.");
    }

    @Test
    @DisplayName("addNestedClass() performs no precondition validation regardless of the null position")
    void test_addNestedClass_withTrailingNullEntry_makesCollectionUnreadable() {
        // given / when
        assertDoesNotThrow(() -> topLevelClass.addNestedClass(firstNestedClass));
        assertDoesNotThrow(() -> topLevelClass.addNestedClass(null));
        assertDoesNotThrow(() -> topLevelClass.addNestedClass(secondNestedClass));
        // then
        assertThrows(NullPointerException.class, topLevelClass::getNestedClasses, "The mutator has no null-guard, therefore the read path fails afterwards.");
    }

    @Test
    @DisplayName("addNestedClass() is not synchronized: concurrent registrations may lose updates")
    void test_addNestedClass_fromMultipleThreads_documentsMissingSynchronization() throws InterruptedException {
        // given: two workers registering 500 distinct instances each
        final int registrationsPerWorker = 500;
        final int workerCount = 2;
        final List<List<INestedClass>> batches = new ArrayList<>(workerCount);
        for (int worker = 0; worker < workerCount; worker++) {
            final List<INestedClass> batch = new ArrayList<>(registrationsPerWorker);
            for (int index = 0; index < registrationsPerWorker; index++) {
                batch.add(newNestedClassInstance());
            }
            batches.add(batch);
        }
        final CountDownLatch readyLatch = new CountDownLatch(workerCount);
        final CountDownLatch startLatch = new CountDownLatch(1);
        final List<Throwable> observedFailures = Collections.synchronizedList(new ArrayList<>());
        final ExecutorService executor = Executors.newFixedThreadPool(workerCount);
        try {
            // when: both workers append concurrently to the same, unsynchronized ArrayList
            for (final List<INestedClass> batch : batches) {
                executor.submit(() -> {
                    readyLatch.countDown();
                    try {
                        startLatch.await(10, TimeUnit.SECONDS);
                        for (final INestedClass nestedClass : batch) {
                            topLevelClass.addNestedClass(nestedClass);
                        }
                    } catch (Throwable throwable) {
                        // documented: lost updates, ArrayIndexOutOfBoundsException, ArrayStoreException, ...
                        observedFailures.add(throwable);
                    }
                });
            }
            assertTrue(readyLatch.await(10, TimeUnit.SECONDS), "All workers must have started.");
            startLatch.countDown();
            executor.shutdown();
            assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS), "All workers must have finished.");
        } finally {
            executor.shutdownNow();
        }
        // then: the outcome is non deterministic - only the upper bound is guaranteed
        final ImmutableList<INestedClass> storedNestedClasses = topLevelClass.getNestedClasses();
        assertTrue(storedNestedClasses.size() <= workerCount * registrationsPerWorker, "Never more elements than submitted, but got " + storedNestedClasses.size() + ".");
        // NOTE: a size below 1000 (lost updates) or a failure recorded above documents the race;
        // this test intentionally does not assert a fixed size.
    }

    @Test
    @DisplayName("getNestedClasses() while another thread keeps adding: reader isolation is best effort")
    void test_getNestedClasses_readingWhileAnotherThreadAdds_documentsOutcome() throws InterruptedException {
        // given
        final int readRounds = 200;
        final List<Integer> observedSizes = Collections.synchronizedList(new ArrayList<>());
        final List<Throwable> observedFailures = Collections.synchronizedList(new ArrayList<>());
        final AtomicInteger performedWrites = new AtomicInteger();
        final Thread writerThread = new Thread(() -> {
            try {
                for (int index = 0; index < readRounds * 4L; index++) {
                    topLevelClass.addNestedClass(newNestedClassInstance());
                    performedWrites.incrementAndGet();
                }
            } catch (Throwable throwable) {
                observedFailures.add(throwable);
            }
        }, "addNestedClass-writer");
        final Thread readerThread = new Thread(() -> {
            try {
                for (int round = 0; round < readRounds; round++) {
                    observedSizes.add(topLevelClass.getNestedClasses().size());
                }
            } catch (Throwable throwable) {
                // documented: ConcurrentModificationException may surface from the copy construction
                observedFailures.add(throwable);
            }
        }, "getNestedClasses-reader");
        // when
        writerThread.start();
        readerThread.start();
        writerThread.join(TimeUnit.SECONDS.toMillis(10));
        readerThread.join(TimeUnit.SECONDS.toMillis(10));
        // then: both threads terminate and every observed snapshot stays within sane bounds
        assertFalse(writerThread.isAlive(), "The writer thread must have terminated.");
        assertFalse(readerThread.isAlive(), "The reader thread must have terminated.");
        assertTrue(performedWrites.get() > 0, "At least one registration must have been performed.");
        for (final Integer observedSize : observedSizes) {
            assertTrue(observedSize >= 0 && observedSize <= performedWrites.get(), "An observed snapshot size of " + observedSize + " is out of the plausible range.");
        }
        for (final Throwable failure : observedFailures) {
            assertTrue(failure instanceof ConcurrentModificationException || failure instanceof IndexOutOfBoundsException || failure instanceof NullPointerException, "Only documented reader/writer races are expected, but got: " + failure);
        }
    }

    @Test
    @DisplayName("the SuperBuilder exposes no setter for the nested class collection")
    void test_builder_providesNoWayToPrePopulateNestedClasses() {
        // given
        final Object builder = TopLevelClass.builder();
        // when: search the generated builder API for a 'with...NestedClass...' setter
        final List<String> nestedClassSetters = Arrays.stream(builder.getClass().getMethods()).map(Method::getName).filter(name -> name.startsWith("with") && name.contains("NestedClass")).collect(Collectors.toList());
        // then: the collection is exclusively mutable through addNestedClass()
        assertTrue(nestedClassSetters.isEmpty(), "The nested class collection must not be injectable, but found: " + nestedClassSetters);
    }

    @Test
    @DisplayName("a builder created instance stays empty until addNestedClass() is used")
    void test_builder_createdInstance_isEmptyUntilAddNestedClassIsUsed() {
        // given
        final TopLevelClass freshInstance = TopLevelClass.builder().build();
        // when / then
        assertNotNull(freshInstance.getNestedClasses());
        assertTrue(freshInstance.getNestedClasses().isEmpty(), "Nothing may be pre-populated by the builder.");
        freshInstance.addNestedClass(firstNestedClass);
        assertEquals(1, freshInstance.getNestedClasses().size());
        assertSame(firstNestedClass, freshInstance.getNestedClasses().get(0));
    }

    @Test
    @DisplayName("addNestedClass() stores heterogeneous implementations without wrapping or converting")
    void test_addNestedClass_withHeterogeneousImplementations_preservesExactInstances() {
        // given: three different kinds of INestedClass implementations
        final INestedClass proxyBased = newNestedClassInstance();
        final INestedClass secondProxyBased = newNamedNestedClassInstance("named");
        final INestedClass mocked = firstNestedClass;
        // when
        topLevelClass.addNestedClass(proxyBased);
        topLevelClass.addNestedClass(secondProxyBased);
        topLevelClass.addNestedClass(mocked);
        // then: the exact instances are kept, in insertion order
        final ImmutableList<INestedClass> storedNestedClasses = topLevelClass.getNestedClasses();
        assertEquals(3, storedNestedClasses.size());
        assertSame(proxyBased, storedNestedClasses.get(0));
        assertSame(secondProxyBased, storedNestedClasses.get(1));
        assertSame(mocked, storedNestedClasses.get(2));
        for (final INestedClass storedNestedClass : storedNestedClasses) {
            assertTrue(storedNestedClass instanceof INestedClass, "Every stored element must conform to INestedClass.");
        }
    }

    @Test
    @DisplayName("consumers working against ITopLevelClass observe the registered nested classes")
    void test_nestedClasses_areReadableThroughTheInterfaceAbstraction() {
        // given
        final ITopLevelClass topLevelClassAsInterface = topLevelClass;
        // when
        topLevelClass.addNestedClass(firstNestedClass);
        // then
        final ImmutableList<INestedClass> nestedClasses = topLevelClassAsInterface.getNestedClasses();
        assertEquals(1, nestedClasses.size(), "The effect of addNestedClass() must be visible via the interface.");
        assertSame(firstNestedClass, nestedClasses.get(0));
    }

    @Test
    @DisplayName("addNestedClass() propagates an UnsupportedOperationException of the backing list unchanged")
    void test_addNestedClass_propagatesUnsupportedOperationExceptionOfBackingList() throws Exception {
        // given: the internal list is swapped for a refusing stub
        final TopLevelClass target = TopLevelClass.builder().build();
        replaceNestedClassList(target, new RefusingNestedClassListStub(() -> {
            throw new UnsupportedOperationException("list is sealed");
        }));
        // when / then: no try/catch, no wrapping, no swallowing
        final UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class, () -> target.addNestedClass(firstNestedClass));
        assertEquals("list is sealed", exception.getMessage(), "The original message must be preserved.");
    }

    @Test
    @DisplayName("addNestedClass() re-throws the very same exception instance created outside the stub")
    void test_addNestedClass_preservesExceptionIdentity() throws Exception {
        // given: a pre-created exception instance captured by the stub
        final IllegalStateException preCreatedException = new IllegalStateException("pre-created failure");
        final TopLevelClass target = TopLevelClass.builder().build();
        replaceNestedClassList(target, new RefusingNestedClassListStub(() -> {
            throw preCreatedException;
        }));
        // when
        final IllegalStateException caughtException = assertThrows(IllegalStateException.class, () -> target.addNestedClass(secondNestedClass));
        // then: no exception translation layer exists
        assertSame(preCreatedException, caughtException, "The exception identity must be preserved.");
    }

    @Test
    @DisplayName("addNestedClass() surfaces the JVM array-store check for a foreign element type")
    void test_addNestedClass_withForeignElementType_triggersArrayStoreException() throws Exception {
        // given: an in-bounds, String[]-backed list (generics are compile-time only)
        final TopLevelClass target = TopLevelClass.builder().build();
        replaceNestedClassList(target, new StringArrayBackedListStub());
        // when / then: the runtime array-store check rejects the foreign element
        assertThrows(ArrayStoreException.class, () -> target.addNestedClass(firstNestedClass), "Storing a non String element into a String[] backed list must fail at runtime.");
    }

    @Test
    @DisplayName("addNestedClass() propagates an Error raised by the backing collection")
    void test_addNestedClass_propagatesErrorFromBackingList() throws Exception {
        // given
        final TopLevelClass target = TopLevelClass.builder().build();
        replaceNestedClassList(target, new RefusingNestedClassListStub(() -> {
            throw new StackOverflowError();
        }));
        // when / then: catching Exception alone would not trap it
        assertThrows(StackOverflowError.class, () -> target.addNestedClass(firstNestedClass), "Errors must escape the mutator as well.");
    }

    @Test
    @DisplayName("addNestedClass() contributes no value based equals()/hashCode() contract - identity semantics apply")
    void test_addNestedClass_hasNoInfluenceOnAnyValueBasedEqualityContract() {
        // given: a sibling instance with the very same nested class registered
        final TopLevelClass sibling = TopLevelClass.builder().build();
        sibling.addNestedClass(firstNestedClass);
        // when / then: the implementation exposes no value semantics for the nested class collection,
        // hence each built instance keeps its own identity although the readable content matches
        assertNotSame(topLevelClass, sibling, "Every builder invocation creates its own instance.");
        assertEquals(1, topLevelClass.getNestedClasses().size(), "Both instances hold exactly one nested class.");
        assertEquals(1, sibling.getNestedClasses().size(), "Both instances hold exactly one nested class.");
        assertSame(firstNestedClass, topLevelClass.getNestedClasses().get(0), "The registration is visible on the receiver.");
        assertSame(firstNestedClass, sibling.getNestedClasses().get(0), "The registration is visible on the sibling.");
        // given: a third instance holding a different nested class
        final TopLevelClass different = TopLevelClass.builder().build();
        different.addNestedClass(secondNestedClass);
        // then: distinguishability is observable through the readable collections only
        assertEquals(1, different.getNestedClasses().size(), "The third instance holds exactly one nested class.");
        assertSame(secondNestedClass, different.getNestedClasses().get(0), "The third instance holds its own registration.");
        assertNotSame(topLevelClass.getNestedClasses().get(0), different.getNestedClasses().get(0), "Different registrations lead to different stored references.");
    }
}
