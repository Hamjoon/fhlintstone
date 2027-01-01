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
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
// Add other imports if necessary
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class TopLevelClass_getNestedClasses_Test {

    /**
     * System under test - re-created for every single test case.
     */
    private static TopLevelClass topLevelClass;

    /**
     * Collaborators of the system under test (added via the public API).
     */
    @Mock
    private INestedClass firstNestedClass;

    @Mock
    private INestedClass secondNestedClass;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a freshly built TopLevelClass without any nested class.
        // The class is created through the Lombok @SuperBuilder (setterPrefix = "with").
        topLevelClass = TopLevelClass.builder().build();
        assertNotNull(topLevelClass, "The class under test must be instantiated.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the class under test; the mocks are managed by
        // the Mockito extension and are re-created automatically before each test.
        topLevelClass = null;
    }

    /**
     * Invokes the focal method while explicitly asserting that no exception escapes.
     */
    private static ImmutableList<INestedClass> assertDoesNotCallExceptionalPath(final TopLevelClass target) {
        return assertDoesNotThrow(target::getNestedClasses);
    }

    /**
     * Applies the requested mutating operation to the given list. All operations are expected to be
     * rejected with an {@link UnsupportedOperationException} because the focal method returns an
     * immutable copy of the internal list.
     *
     * @param target    the list that shall be mutated
     * @param operation the identifier of the operation ("add", "addAtIndex", "set", "remove", "clear")
     * @param element   the element to insert/replace with
     */
    private static void mutate(final List<INestedClass> target, final String operation, final INestedClass element) {
        switch(operation) {
            case "add":
                target.add(element);
                break;
            case "addAtIndex":
                target.add(0, element);
                break;
            case "set":
                target.set(0, element);
                break;
            case "remove":
                target.remove(0);
                break;
            case "clear":
                target.clear();
                break;
            default:
                throw new IllegalArgumentException("Unknown mutation operation: " + operation);
        }
    }

    @Test
    @DisplayName("getNestedClasses() returns an empty list when no nested class was added")
    void testGetNestedClasses_WithoutNestedClasses_ReturnsEmptyImmutableList() {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        // WHEN
        final ImmutableList<INestedClass> actualNestedClasses = givenTopLevelClass.getNestedClasses();
        // THEN
        assertNotNull(actualNestedClasses, "getNestedClasses() must never return null.");
        assertTrue(actualNestedClasses.isEmpty(), "The returned list must be empty.");
        assertEquals(0, actualNestedClasses.size());
    }

    @Test
    @DisplayName("getNestedClasses() contains exactly the nested class that was added")
    void testGetNestedClasses_AfterAddingOneNestedClass_ReturnsThatNestedClass() {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        givenTopLevelClass.addNestedClass(firstNestedClass);
        // WHEN
        final ImmutableList<INestedClass> actualNestedClasses = givenTopLevelClass.getNestedClasses();
        // THEN
        assertEquals(1, actualNestedClasses.size());
        assertSame(firstNestedClass, actualNestedClasses.get(0));
        assertTrue(actualNestedClasses.contains(firstNestedClass));
    }

    @Test
    @DisplayName("getNestedClasses() preserves the insertion order of several nested classes")
    void testGetNestedClasses_AfterAddingSeveralNestedClasses_PreservesInsertionOrder() {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        givenTopLevelClass.addNestedClass(firstNestedClass);
        givenTopLevelClass.addNestedClass(secondNestedClass);
        // WHEN
        final ImmutableList<INestedClass> actualNestedClasses = givenTopLevelClass.getNestedClasses();
        // THEN
        assertEquals(2, actualNestedClasses.size());
        assertEquals(List.of(firstNestedClass, secondNestedClass), actualNestedClasses);
        assertSame(firstNestedClass, actualNestedClasses.get(0));
        assertSame(secondNestedClass, actualNestedClasses.get(1));
    }

    @Test
    @DisplayName("getNestedClasses() reflects nested classes that are added afterwards")
    void testGetNestedClasses_CalledRepeatedlyReflectsCurrentState() {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        final ImmutableList<INestedClass> givenNestedClassesBeforeAddition = givenTopLevelClass.getNestedClasses();
        assertTrue(givenNestedClassesBeforeAddition.isEmpty());
        // WHEN
        givenTopLevelClass.addNestedClass(firstNestedClass);
        final ImmutableList<INestedClass> actualNestedClasses = givenTopLevelClass.getNestedClasses();
        // THEN
        assertEquals(1, actualNestedClasses.size());
        assertSame(firstNestedClass, actualNestedClasses.get(0));
        // The previously delivered snapshot must stay untouched (defensive copy semantics).
        assertTrue(givenNestedClassesBeforeAddition.isEmpty());
    }

    @Test
    @DisplayName("getNestedClasses() returns an unmodifiable list")
    void testGetNestedClasses_ReturnedIsUnmodifiable() {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        givenTopLevelClass.addNestedClass(firstNestedClass);
        final ImmutableList<INestedClass> givenNestedClasses = givenTopLevelClass.getNestedClasses();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> givenNestedClasses.add(secondNestedClass));
        assertThrows(UnsupportedOperationException.class, () -> givenNestedClasses.set(0, secondNestedClass));
        assertThrows(UnsupportedOperationException.class, () -> givenNestedClasses.remove(0));
        // The internal state must not have been altered by the failed modification attempts.
        assertEquals(1, givenTopLevelClass.getNestedClasses().size());
        assertSame(firstNestedClass, givenTopLevelClass.getNestedClasses().get(0));
    }

    @Test
    @DisplayName("getNestedClasses() delivers independent snapshots on consecutive invocations")
    void testGetNestedClasses_ConsecutiveInvocationsDeliverIndependentSnapshots() {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        givenTopLevelClass.addNestedClass(firstNestedClass);
        // WHEN
        final ImmutableList<INestedClass> actualFirstSnapshot = givenTopLevelClass.getNestedClasses();
        final ImmutableList<INestedClass> actualSecondSnapshot = givenTopLevelClass.getNestedClasses();
        // THEN
        assertEquals(actualFirstSnapshot, actualSecondSnapshot);
        assertNotSame(actualFirstSnapshot, actualSecondSnapshot);
    }

    @Test
    @DisplayName("getNestedClasses() does not interact with its collaborators")
    void testGetNestedClasses_DoesNotInteractWithNestedClasses() {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        givenTopLevelClass.addNestedClass(firstNestedClass);
        // WHEN
        givenTopLevelClass.getNestedClasses();
        // THEN
        verifyNoInteractions(firstNestedClass);
        verifyNoInteractions(secondNestedClass);
    }

    @Test
    @DisplayName("getNestedClasses() repeatedly delivers a consistent empty list without shared mutable state")
    void testGetNestedClasses_WithoutNestedClasses_RepeatedInvocationsStayConsistent() {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        // WHEN
        final ImmutableList<INestedClass> firstCall = givenTopLevelClass.getNestedClasses();
        final ImmutableList<INestedClass> secondCall = givenTopLevelClass.getNestedClasses();
        // THEN
        // Both results must be empty and equal by content. Note: Guava's ImmutableList.copyOf()
        // returns the canonical (shared) empty instance for an empty input, therefore the two
        // results may legitimately be the very same object reference - the contract that matters
        // is content equality plus emptiness (no mutable state is exposed).
        assertNotNull(firstCall);
        assertNotNull(secondCall);
        assertTrue(firstCall.isEmpty());
        assertTrue(secondCall.isEmpty());
        assertEquals(firstCall, secondCall);
        assertEquals(0, firstCall.size());
        assertEquals(0, secondCall.size());
    }

    @ParameterizedTest(name = "{0} nested class(es) are returned in insertion order")
    @DisplayName("getNestedClasses() returns every added nested class in insertion order")
    @ValueSource(ints = { 1, 2, 3, 5, 10 })
    void testGetNestedClasses_VariousAmountsOfNestedClasses_AreReturnedInInsertionOrder(final int amount) {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        final List<INestedClass> expectedNestedClasses = new ArrayList<>(amount);
        for (int i = 0; i < amount; i++) {
            final INestedClass nestedClass = mock(INestedClass.class);
            expectedNestedClasses.add(nestedClass);
            givenTopLevelClass.addNestedClass(nestedClass);
        }
        // WHEN
        final ImmutableList<INestedClass> actualNestedClasses = givenTopLevelClass.getNestedClasses();
        // THEN
        assertEquals(amount, actualNestedClasses.size());
        assertEquals(expectedNestedClasses, actualNestedClasses);
        for (int i = 0; i < amount; i++) {
            assertSame(expectedNestedClasses.get(i), actualNestedClasses.get(i), "Element at index " + i + " must be the exact instance that was added.");
        }
    }

    @ParameterizedTest(name = "mutation operation \"{0}\" on the returned list is rejected")
    @DisplayName("getNestedClasses() rejects every mutating operation on a non-empty result")
    @ValueSource(strings = { "add", "addAtIndex", "set", "remove", "clear" })
    void testGetNestedClasses_AllMutatingOperationsOnNonEmptyResultThrow(final String operation) {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        givenTopLevelClass.addNestedClass(firstNestedClass);
        final ImmutableList<INestedClass> actualNestedClasses = givenTopLevelClass.getNestedClasses();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> mutate(actualNestedClasses, operation, secondNestedClass), "The operation '" + operation + "' must be rejected.");
        // The internal state stays untouched.
        assertEquals(1, givenTopLevelClass.getNestedClasses().size());
        assertSame(firstNestedClass, givenTopLevelClass.getNestedClasses().get(0));
    }

    @ParameterizedTest(name = "mutation operation \"{0}\" on the empty result is rejected")
    @DisplayName("getNestedClasses() rejects every mutating operation on an empty result")
    @ValueSource(strings = { "add", "addAtIndex", "set", "remove", "clear" })
    void testGetNestedClasses_AllMutatingOperationsOnEmptyResultThrow(final String operation) {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        final ImmutableList<INestedClass> actualNestedClasses = givenTopLevelClass.getNestedClasses();
        assertTrue(actualNestedClasses.isEmpty(), "Precondition: the result must be empty.");
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> mutate(actualNestedClasses, operation, firstNestedClass), "The operation '" + operation + "' must also be rejected for the empty immutable list.");
        assertEquals(0, givenTopLevelClass.getNestedClasses().size());
    }

    @Test
    @DisplayName("getNestedClasses() keeps duplicates - the same instance added twice appears twice")
    void testGetNestedClasses_SameInstanceAddedTwice_NoDeDuplicationOccurs() {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        givenTopLevelClass.addNestedClass(firstNestedClass);
        givenTopLevelClass.addNestedClass(firstNestedClass);
        // WHEN
        final ImmutableList<INestedClass> actualNestedClasses = givenTopLevelClass.getNestedClasses();
        // THEN
        assertEquals(2, actualNestedClasses.size());
        assertSame(firstNestedClass, actualNestedClasses.get(0));
        assertSame(firstNestedClass, actualNestedClasses.get(1));
    }

    @Test
    @DisplayName("getNestedClasses() retains two distinct instances distinguishable by identity")
    void testGetNestedClasses_TwoDistinctInstances_AreBothRetainedByIdentity() {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        final INestedClass nestedClassA = mock(INestedClass.class);
        final INestedClass nestedClassB = mock(INestedClass.class);
        assertNotSame(nestedClassA, nestedClassB, "Precondition: the two mocks must differ in identity.");
        givenTopLevelClass.addNestedClass(nestedClassA);
        givenTopLevelClass.addNestedClass(nestedClassB);
        // WHEN
        final ImmutableList<INestedClass> actualNestedClasses = givenTopLevelClass.getNestedClasses();
        // THEN
        assertEquals(2, actualNestedClasses.size());
        assertSame(nestedClassA, actualNestedClasses.get(0));
        assertSame(nestedClassB, actualNestedClasses.get(1));
    }

    @Test
    @DisplayName("getNestedClasses() tolerates a registered null nested class")
    void testGetNestedClasses_NullNestedClassRegistered_IsReturnedAsNullElement() {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        givenTopLevelClass.addNestedClass(null);
        // WHEN
        final ImmutableList<INestedClass> actualNestedClasses = assertDoesNotCallExceptionalPath(givenTopLevelClass);
        // THEN
        assertEquals(1, actualNestedClasses.size());
        assertNull(actualNestedClasses.get(0), "The null entry must be preserved by the copy operation.");
    }

    @Test
    @DisplayName("getNestedClasses() state is isolated between separate TopLevelClass instances")
    void testGetNestedClasses_StateIsIsolatedBetweenInstances() {
        // GIVEN
        final TopLevelClass givenTopLevelClassWithNestedClass = topLevelClass;
        givenTopLevelClassWithNestedClass.addNestedClass(firstNestedClass);
        final TopLevelClass givenOtherTopLevelClass = TopLevelClass.builder().build();
        // WHEN
        final ImmutableList<INestedClass> actualWithNestedClass = givenTopLevelClassWithNestedClass.getNestedClasses();
        final ImmutableList<INestedClass> actualWithoutNestedClass = givenOtherTopLevelClass.getNestedClasses();
        // THEN
        assertEquals(1, actualWithNestedClass.size());
        assertSame(firstNestedClass, actualWithNestedClass.get(0));
        assertNotNull(actualWithoutNestedClass);
        assertTrue(actualWithoutNestedClass.isEmpty(), "The nested class list must be a per-instance field, not shared state.");
        assertEquals(0, actualWithoutNestedClass.size());
        // Adding to one instance must never leak into the other one.
        givenOtherTopLevelClass.addNestedClass(secondNestedClass);
        assertEquals(1, givenOtherTopLevelClass.getNestedClasses().size());
        assertEquals(1, givenTopLevelClassWithNestedClass.getNestedClasses().size());
    }

    @Test
    @DisplayName("Two instances holding the same nested classes (same order) are equal")
    void testGetNestedClasses_IdenticalNestedClassLists_YieldEqualInstances() {
        // GIVEN
        final TopLevelClass givenClassA = TopLevelClass.builder().build();
        givenClassA.addNestedClass(firstNestedClass);
        givenClassA.addNestedClass(secondNestedClass);
        final TopLevelClass givenClassB = TopLevelClass.builder().build();
        givenClassB.addNestedClass(firstNestedClass);
        givenClassB.addNestedClass(secondNestedClass);
        // WHEN
        final ImmutableList<INestedClass> actualFromA = givenClassA.getNestedClasses();
        final ImmutableList<INestedClass> actualFromB = givenClassB.getNestedClasses();
        // THEN
        assertEquals(actualFromA, actualFromB);
        assertEquals(givenClassA, givenClassB, "@EqualsAndHashCode(callSuper = true) must treat identical nested class lists as equal.");
        assertEquals(givenClassA.hashCode(), givenClassB.hashCode());
    }

    @Test
    @DisplayName("Two instances with the same nested classes in reverse order are not equal")
    void testGetNestedClasses_DifferentNestedClassOrder_YieldsUnequalInstances() {
        // GIVEN
        final TopLevelClass givenClassA = TopLevelClass.builder().build();
        givenClassA.addNestedClass(firstNestedClass);
        givenClassA.addNestedClass(secondNestedClass);
        final TopLevelClass givenClassC = TopLevelClass.builder().build();
        givenClassC.addNestedClass(secondNestedClass);
        givenClassC.addNestedClass(firstNestedClass);
        // WHEN
        final ImmutableList<INestedClass> actualFromA = givenClassA.getNestedClasses();
        final ImmutableList<INestedClass> actualFromC = givenClassC.getNestedClasses();
        // THEN
        assertEquals(2, actualFromA.size());
        assertEquals(2, actualFromC.size());
        assertNotEquals(actualFromA, actualFromC, "The ordering of the nested classes must matter.");
        assertNotEquals(givenClassA, givenClassC);
    }

    @Test
    @DisplayName("getNestedClasses() honours the ImmutableList contract and never clones elements")
    void testGetNestedClasses_ReturnTypeAndElementIdentityAreStable() {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        givenTopLevelClass.addNestedClass(firstNestedClass);
        givenTopLevelClass.addNestedClass(secondNestedClass);
        // WHEN
        final ImmutableList<INestedClass> firstInvocation = givenTopLevelClass.getNestedClasses();
        final ImmutableList<INestedClass> secondInvocation = givenTopLevelClass.getNestedClasses();
        // THEN
        assertNotNull(firstInvocation);
        assertTrue(firstInvocation instanceof List, "The result must be assignable to java.util.List.");
        assertTrue(firstInvocation instanceof ImmutableList, "The result must be assignable to com.google.common.collect.ImmutableList.");
        assertEquals(2, firstInvocation.size());
        assertEquals(firstInvocation, secondInvocation);
        for (int i = 0; i < 2; i++) {
            assertSame(firstInvocation.get(i), secondInvocation.get(i), "Copying must not clone or replace the stored nested class references.");
        }
    }

    @Test
    @DisplayName("getNestedClasses() stays empty although the object was created through the builder")
    void testGetNestedClasses_BuilderConfigurationWithoutNestedClasses_ReturnsEmptyList() {
        // GIVEN: a fully builder-created instance (no nested class was ever registered, because
        // nested classes can only be added through addNestedClass(..)).
        final TopLevelClass givenTopLevelClass = TopLevelClass.builder().build();
        // WHEN
        final ImmutableList<INestedClass> actualNestedClasses = givenTopLevelClass.getNestedClasses();
        // THEN
        assertNotNull(actualNestedClasses);
        assertTrue(actualNestedClasses.isEmpty());
        assertEquals(0, actualNestedClasses.size());
        assertEquals(ImmutableList.of(), actualNestedClasses);
    }

    @Test
    @DisplayName("getNestedClasses() scales to 1000 nested classes preserving the exact order")
    void testGetNestedClasses_LargeNumberOfNestedClasses_PreservesSizeAndOrder() {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        final int count = 1000;
        final List<INestedClass> expectedNestedClasses = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            final INestedClass nestedClass = mock(INestedClass.class);
            expectedNestedClasses.add(nestedClass);
            givenTopLevelClass.addNestedClass(nestedClass);
        }
        // WHEN
        final ImmutableList<INestedClass> actualNestedClasses = givenTopLevelClass.getNestedClasses();
        // THEN
        assertEquals(count, actualNestedClasses.size(), "No truncation may occur.");
        assertEquals(expectedNestedClasses, actualNestedClasses);
        assertSame(expectedNestedClasses.get(0), actualNestedClasses.get(0), "First element must be intact.");
        assertSame(expectedNestedClasses.get(count - 1), actualNestedClasses.get(count - 1), "Last element must be intact.");
    }

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    @DisplayName("getNestedClasses() exposes the missing synchronization during a concurrent structural modification")
    void testGetNestedClasses_ConcurrentStructuralModificationDuringCopy() throws InterruptedException {
        // GIVEN: a TopLevelClass that is shared between a writer and a reader thread.
        final TopLevelClass givenTopLevelClass = topLevelClass;
        givenTopLevelClass.addNestedClass(firstNestedClass);
        final int numberOfWrites = 20_000;
        final int maximumNumberOfReads = 2_000;
        final CountDownLatch writerHasFinished = new CountDownLatch(1);
        final List<Class<?>> observedFailureTypes = Collections.synchronizedList(new ArrayList<>());
        final AtomicInteger observedFailures = new AtomicInteger();
        final Thread writerThread = new Thread(() -> {
            for (int i = 0; i < numberOfWrites; i++) {
                givenTopLevelClass.addNestedClass(firstNestedClass);
            }
            writerHasFinished.countDown();
        }, "top-level-class-writer");
        final Thread readerThread = new Thread(() -> {
            int reads = 0;
            while (reads < maximumNumberOfReads) {
                try {
                    givenTopLevelClass.getNestedClasses();
                } catch (RuntimeException e) {
                    // Documented failure path: the backing list is a plain, unsynchronized ArrayList,
                    // therefore ImmutableList.copyOf(..) may observe a torn/inconsistent state.
                    observedFailureTypes.add(e.getClass());
                    observedFailures.incrementAndGet();
                    return;
                }
                reads++;
            }
        }, "top-level-class-reader");
        // WHEN
        writerThread.start();
        readerThread.start();
        writerThread.join(TimeUnit.SECONDS.toMillis(20));
        readerThread.join(TimeUnit.SECONDS.toMillis(20));
        // THEN
        assertTrue(writerHasFinished.await(1, TimeUnit.SECONDS), "The writer thread must have completed.");
        assertFalse(writerThread.isAlive());
        assertFalse(readerThread.isAlive());
        // Every observed failure must stem from the known unprotected-copy behaviour.
        for (final Class<?> observedFailureType : observedFailureTypes) {
            assertTrue(observedFailureType == ConcurrentModificationException.class || observedFailureType == ArrayIndexOutOfBoundsException.class || observedFailureType == IndexOutOfBoundsException.class || observedFailureType == NullPointerException.class, "Unexpected exception type observed while copying a concurrently modified list: " + observedFailureType.getName());
        }
        // After all modifications the complete state must be visible (no lost updates).
        assertEquals(1 + numberOfWrites, givenTopLevelClass.getNestedClasses().size());
    }

    @Test
    @DisplayName("getNestedClasses() reflects a structural change of the internal list performed outside the public API")
    void testGetNestedClasses_ReflectiveTamperingOfTheInternalList() throws Exception {
        // GIVEN
        final TopLevelClass givenTopLevelClass = topLevelClass;
        givenTopLevelClass.addNestedClass(firstNestedClass);
        final ImmutableList<INestedClass> givenSnapshot = givenTopLevelClass.getNestedClasses();
        assertEquals(1, givenSnapshot.size());
        // Reach the private final field 'nestedClassList' through reflection to bypass addNestedClass(..).
        final Field nestedClassListField = TopLevelClass.class.getDeclaredField("nestedClassList");
        nestedClassListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        final List<INestedClass> internalNestedClassList = (List<INestedClass>) nestedClassListField.get(givenTopLevelClass);
        assertNotNull(internalNestedClassList, "Precondition: the internal list must exist.");
        // WHEN the internal list is tampered with behind the public API
        internalNestedClassList.clear();
        internalNestedClassList.add(secondNestedClass);
        // THEN: the previously delivered snapshot is unaffected (defensive copy),
        // while a subsequent invocation reflects the forced modification.
        assertEquals(1, givenSnapshot.size());
        assertSame(firstNestedClass, givenSnapshot.get(0));
        final ImmutableList<INestedClass> actualNestedClasses = givenTopLevelClass.getNestedClasses();
        assertEquals(1, actualNestedClasses.size());
        assertSame(secondNestedClass, actualNestedClasses.get(0));
        assertFalse(actualNestedClasses.contains(firstNestedClass));
    }
}
