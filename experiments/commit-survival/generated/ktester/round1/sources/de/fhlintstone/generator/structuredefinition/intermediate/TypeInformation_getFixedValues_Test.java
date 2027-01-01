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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import java.util.List;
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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class TypeInformation_getFixedValues_Test {

    /**
     * Shared, reusable fixtures for all test cases (created once per class).
     */
    private static List<ITypeFixedValue> sharedFixedValues;

    /**
     * The object under test.
     */
    private TypeInformation typeInformation;

    /**
     * Test doubles used as fixed values.
     */
    @Mock
    private ITypeFixedValue firstFixedValue;

    @Mock
    private ITypeFixedValue secondFixedValue;

    @BeforeAll
    static void setupBeforeAll() {
        // Nothing needs to be prepared globally, but keep the shared fixture container ready.
        sharedFixedValues = ImmutableList.of();
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a freshly created target object (built through the generated builder)
        typeInformation = TypeInformation.builder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        typeInformation = null;
        sharedFixedValues = ImmutableList.of();
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedFixedValues = null;
    }

    /**
     * All mutation attempts of the {@link java.util.List} contract that must be rejected by the
     * immutable implementation.
     */
    static Stream<Arguments> mutationAttempts() {
        return Stream.of(Arguments.of("add(element)", (Consumer<ImmutableList<ITypeFixedValue>>) list -> list.add(mock(ITypeFixedValue.class))), Arguments.of("addAll(collection)", (Consumer<ImmutableList<ITypeFixedValue>>) list -> list.addAll(ImmutableList.of(mock(ITypeFixedValue.class)))), Arguments.of("remove(index)", (Consumer<ImmutableList<ITypeFixedValue>>) list -> list.remove(0)), Arguments.of("remove(element)", (Consumer<ImmutableList<ITypeFixedValue>>) list -> {
            list.remove(mock(ITypeFixedValue.class));
        }), Arguments.of("set(index, element)", (Consumer<ImmutableList<ITypeFixedValue>>) list -> list.set(0, mock(ITypeFixedValue.class))), Arguments.of("clear()", (Consumer<ImmutableList<ITypeFixedValue>>) list -> list.clear()));
    }

    @Test
    @DisplayName("getFixedValues() returns an empty collection if no fixed value was added")
    void testGetFixedValues_emptyByDefault() {
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // THEN: never null, always a valid (empty) list
        assertNotNull(fixedValues, "getFixedValues() must never return null.");
        assertTrue(fixedValues.isEmpty(), "Expected no fixed values by default.");
        assertEquals(0, fixedValues.size());
        // AND the concrete implementation is a Guava ImmutableList (not a plain ArrayList)
        assertTrue(fixedValues instanceof ImmutableList, "Expected an ImmutableList implementation even for the empty case.");
        assertTrue(sharedFixedValues.isEmpty(), "Shared fixture container stays empty.");
    }

    @Test
    @DisplayName("getFixedValues() returns exactly the fixed values that were added")
    void testGetFixedValues_returnsAddedFixedValues() {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        typeInformation.addFixedValue(secondFixedValue);
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // THEN
        assertEquals(2, fixedValues.size());
        assertSame(firstFixedValue, fixedValues.get(0), "First fixed value must be kept.");
        assertSame(secondFixedValue, fixedValues.get(1), "Second fixed value must be kept.");
    }

    @Test
    @DisplayName("getFixedValues() preserves the insertion order")
    void testGetFixedValues_preservesInsertionOrder() {
        // GIVEN
        typeInformation.addFixedValue(secondFixedValue);
        typeInformation.addFixedValue(firstFixedValue);
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // THEN
        assertEquals(List.of(secondFixedValue, firstFixedValue), fixedValues);
    }

    @Test
    @DisplayName("getFixedValues() keeps duplicate entries")
    void testGetFixedValues_keepsDuplicates() {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        typeInformation.addFixedValue(firstFixedValue);
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // THEN: no set-like uniqueness is applied
        assertEquals(2, fixedValues.size());
        assertSame(firstFixedValue, fixedValues.get(0));
        assertSame(firstFixedValue, fixedValues.get(1));
    }

    @Test
    @DisplayName("getFixedValues() returns an immutable view of the internal state")
    void testGetFixedValues_isImmutable() {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> fixedValues.add(secondFixedValue));
        assertThrows(UnsupportedOperationException.class, () -> fixedValues.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> fixedValues.set(0, secondFixedValue));
        assertThrows(UnsupportedOperationException.class, () -> fixedValues.clear());
    }

    @Test
    @DisplayName("getFixedValues() returns a defensive copy of the internal state")
    void testGetFixedValues_returnsDefensiveCopy() {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        ImmutableList<ITypeFixedValue> snapshot = typeInformation.getFixedValues();
        // WHEN the target object is modified afterwards
        typeInformation.addFixedValue(secondFixedValue);
        // THEN the previously handed out result stays untouched
        assertEquals(1, snapshot.size(), "Previously returned collection must not change.");
        assertFalse(snapshot.contains(secondFixedValue));
        // AND a new invocation reflects the current state
        ImmutableList<ITypeFixedValue> updated = typeInformation.getFixedValues();
        assertEquals(2, updated.size());
        assertNotSame(snapshot, updated, "Each call must return a new collection instance.");
        assertEquals(snapshot, updated.subList(0, 1), "Content of the old snapshot must still match.");
    }

    @Test
    @DisplayName("repeated invocations of getFixedValues() deliver consistent results")
    void testGetFixedValues_isIdempotent() {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        // WHEN
        ImmutableList<ITypeFixedValue> firstCall = typeInformation.getFixedValues();
        ImmutableList<ITypeFixedValue> secondCall = typeInformation.getFixedValues();
        // THEN
        assertEquals(firstCall, secondCall);
        assertNotSame(firstCall, secondCall);
    }

    @ParameterizedTest(name = "#{index}: {0} fixed value(s) are exposed")
    @ValueSource(ints = { 0, 1, 2, 5 })
    @DisplayName("the size of the returned snapshot matches the number of added fixed values")
    void testGetFixedValues_sizeMatchesNumberOfAddedValues(int numberOfValues) {
        // GIVEN
        for (int i = 0; i < numberOfValues; i++) {
            typeInformation.addFixedValue(mock(ITypeFixedValue.class));
        }
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // THEN
        assertEquals(numberOfValues, fixedValues.size());
        assertEquals(numberOfValues == 0, fixedValues.isEmpty());
        assertTrue(fixedValues instanceof ImmutableList);
    }

    @Test
    @DisplayName("getFixedValues() returns exactly the single fixed value that was added (identity)")
    void testGetFixedValues_singleFixedValueKeepsIdentity() {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // THEN: copyOf() keeps the element references untouched
        assertEquals(1, fixedValues.size());
        assertSame(firstFixedValue, fixedValues.get(0), "The very same instance must be returned.");
        assertTrue(fixedValues.contains(firstFixedValue));
    }

    @Test
    @DisplayName("getFixedValues() returns all three fixed values in insertion order")
    void testGetFixedValues_multipleFixedValuesInInsertionOrder() {
        // GIVEN
        ITypeFixedValue thirdFixedValue = mock(ITypeFixedValue.class);
        typeInformation.addFixedValue(firstFixedValue);
        typeInformation.addFixedValue(secondFixedValue);
        typeInformation.addFixedValue(thirdFixedValue);
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // THEN
        assertEquals(3, fixedValues.size());
        assertSame(firstFixedValue, fixedValues.get(0));
        assertSame(secondFixedValue, fixedValues.get(1));
        assertSame(thirdFixedValue, fixedValues.get(2));
        assertEquals(List.of(firstFixedValue, secondFixedValue, thirdFixedValue), fixedValues);
    }

    @Test
    @DisplayName("getFixedValues() keeps distinct instances at their own positions")
    void testGetFixedValues_keepsDistinctInstances() {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        typeInformation.addFixedValue(secondFixedValue);
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // THEN: both occurrences survive and positional lookups behave correctly
        assertEquals(2, fixedValues.size());
        assertTrue(fixedValues.contains(firstFixedValue));
        assertEquals(0, fixedValues.indexOf(firstFixedValue));
        assertEquals(0, fixedValues.lastIndexOf(firstFixedValue));
        assertEquals(1, fixedValues.indexOf(secondFixedValue));
        assertEquals(1, fixedValues.lastIndexOf(secondFixedValue));
    }

    @Test
    @DisplayName("getFixedValues() preserves a single null fixed value")
    void testGetFixedValues_acceptsNullFixedValue() {
        // GIVEN / WHEN: boundary case - a null fixed value is added once
        ImmutableList<ITypeFixedValue> fixedValues = assertDoesNotThrow(() -> {
            typeInformation.addFixedValue(null);
            return typeInformation.getFixedValues();
        });
        // THEN: the null is preserved instead of being dropped or raising an error
        assertEquals(1, fixedValues.size());
        assertNull(fixedValues.get(0));
        assertTrue(fixedValues.contains(null));
    }

    @Test
    @DisplayName("getFixedValues() mixes null and non-null fixed values keeping the order")
    void testGetFixedValues_mixedNullAndNonNullFixedValues() {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        typeInformation.addFixedValue(null);
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // THEN
        assertEquals(2, fixedValues.size());
        assertSame(firstFixedValue, fixedValues.get(0), "Non-null entry keeps its position.");
        assertNull(fixedValues.get(1), "Null entry keeps its position.");
    }

    @ParameterizedTest(name = "mutation '{0}' is rejected")
    @MethodSource("mutationAttempts")
    @DisplayName("every mutation attempt on the returned snapshot throws and leaves the state intact")
    void testGetFixedValues_rejectsEveryMutationAttempt(String description, Consumer<ImmutableList<ITypeFixedValue>> mutation) {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> mutation.accept(fixedValues), "Mutation '" + description + "' must be rejected.");
        // AND the internal state is not corrupted by the failed attempt
        ImmutableList<ITypeFixedValue> afterFailure = typeInformation.getFixedValues();
        assertEquals(1, afterFailure.size());
        assertSame(firstFixedValue, afterFailure.get(0));
    }

    @Test
    @DisplayName("iteration works but removing through the iterator is rejected")
    void testGetFixedValues_iteratorRemoveIsRejected() {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // WHEN a for-each iteration is performed ...
        int visited = 0;
        for (ITypeFixedValue value : fixedValues) {
            visited++;
            assertSame(firstFixedValue, value);
        }
        // THEN ... it completes normally
        assertEquals(1, visited);
        // AND removal through the iterator is rejected
        Iterator<ITypeFixedValue> iterator = fixedValues.iterator();
        iterator.next();
        assertThrows(UnsupportedOperationException.class, iterator::remove);
    }

    @Test
    @DisplayName("sub-list views inherit the immutability guard")
    void testGetFixedValues_subListIsImmutable() {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        typeInformation.addFixedValue(secondFixedValue);
        List<ITypeFixedValue> subView = typeInformation.getFixedValues().subList(0, 1);
        // WHEN / THEN
        assertEquals(1, subView.size());
        assertThrows(UnsupportedOperationException.class, () -> subView.set(0, secondFixedValue));
        assertThrows(UnsupportedOperationException.class, () -> subView.add(firstFixedValue));
        assertThrows(UnsupportedOperationException.class, () -> subView.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> subView.clear());
    }

    @Test
    @DisplayName("snapshots obtained before further additions stay frozen")
    void testGetFixedValues_snapshotsAreFrozen() {
        // GIVEN / WHEN: retrieve, add, retrieve, add, retrieve
        typeInformation.addFixedValue(firstFixedValue);
        ImmutableList<ITypeFixedValue> snapshot1 = typeInformation.getFixedValues();
        typeInformation.addFixedValue(secondFixedValue);
        ImmutableList<ITypeFixedValue> snapshot2 = typeInformation.getFixedValues();
        typeInformation.addFixedValue(mock(ITypeFixedValue.class));
        ImmutableList<ITypeFixedValue> snapshot3 = typeInformation.getFixedValues();
        // THEN every snapshot is frozen at its point-in-time content
        assertEquals(1, snapshot1.size());
        assertEquals(2, snapshot2.size());
        assertEquals(3, snapshot3.size());
        assertEquals(ImmutableList.of(firstFixedValue), snapshot1);
        assertEquals(ImmutableList.of(firstFixedValue, secondFixedValue), snapshot2);
    }

    @Test
    @DisplayName("ten consecutive reads never accumulate elements internally")
    void testGetFixedValues_tenConsecutiveReadsAreStable() {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        ImmutableList<ITypeFixedValue> expected = ImmutableList.of(firstFixedValue);
        // WHEN / THEN
        for (int i = 0; i < 10; i++) {
            ImmutableList<ITypeFixedValue> current = typeInformation.getFixedValues();
            assertEquals(expected, current, "Iteration " + i + " must return the unchanged snapshot.");
            assertEquals(1, current.size());
        }
    }

    @Test
    @DisplayName("repeated reads deliver independent yet equal snapshots with stable hash codes")
    void testGetFixedValues_snapshotEqualityAndHashConsistency() {
        // GIVEN
        typeInformation.addFixedValue(firstFixedValue);
        // WHEN
        ImmutableList<ITypeFixedValue> result1 = typeInformation.getFixedValues();
        ImmutableList<ITypeFixedValue> result2 = typeInformation.getFixedValues();
        // THEN: independent objects ...
        assertNotSame(result1, result2);
        // ... with identical content, element identities and hash codes
        assertEquals(result1, result2);
        assertEquals(result1.hashCode(), result2.hashCode());
        assertSame(firstFixedValue, result1.get(0));
        assertSame(firstFixedValue, result2.get(0));
    }

    @Test
    @DisplayName("standard read-only List queries work on the returned snapshot")
    void testGetFixedValues_supportsReadOnlyQueries() {
        // GIVEN
        ITypeFixedValue thirdFixedValue = mock(ITypeFixedValue.class);
        typeInformation.addFixedValue(firstFixedValue);
        typeInformation.addFixedValue(secondFixedValue);
        typeInformation.addFixedValue(thirdFixedValue);
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // THEN: none of the query operations throws and all deliver correct results
        assertTrue(fixedValues.contains(secondFixedValue));
        assertEquals(1, fixedValues.indexOf(secondFixedValue));
        assertEquals(1, fixedValues.lastIndexOf(secondFixedValue));
        assertEquals(ImmutableList.of(secondFixedValue, thirdFixedValue), fixedValues.subList(1, 3));
        assertEquals(3, fixedValues.stream().count());
        assertEquals(2, fixedValues.stream().filter(v -> v == secondFixedValue).count());
    }

    @Test
    @DisplayName("getFixedValues() scales to 1000 entries preserving the full insertion order")
    void testGetFixedValues_bulkInsertionPreservesOrder() {
        // GIVEN: 1000 distinct fixed values
        final int size = 1000;
        List<ITypeFixedValue> inserted = IntStream.range(0, size).mapToObj(i -> mock(ITypeFixedValue.class)).collect(Collectors.toList());
        inserted.forEach(typeInformation::addFixedValue);
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // THEN: no truncation and correct indexed access
        assertEquals(size, fixedValues.size());
        for (int i = 0; i < size; i++) {
            assertSame(inserted.get(i), fixedValues.get(i), "Index " + i + " must match insertion order.");
        }
        // AND iteration reflects the very same order end-to-end
        Iterator<ITypeFixedValue> iterator = fixedValues.iterator();
        for (int i = 0; i < size; i++) {
            assertSame(inserted.get(i), iterator.next(), "Iterator step " + i + " mismatch.");
        }
        assertFalse(iterator.hasNext());
    }

    @Test
    @DisplayName("getFixedValues() only exposes fixed values and is independent from other collections")
    void testGetFixedValues_independentFromAttributesAndNestedTypes() {
        // GIVEN
        ITypeAttribute attribute = mock(ITypeAttribute.class);
        ITypeInformation nestedType = mock(ITypeInformation.class);
        typeInformation.addAttribute(attribute);
        typeInformation.addNestedType(nestedType);
        typeInformation.addFixedValue(firstFixedValue);
        typeInformation.addFixedValue(secondFixedValue);
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // THEN: only the fixed values are exposed ...
        assertEquals(2, fixedValues.size());
        assertEquals(List.of(firstFixedValue, secondFixedValue), fixedValues);
        // ... while the other collections are untouched
        assertEquals(ImmutableList.of(attribute), typeInformation.getAttributes());
        assertEquals(ImmutableList.of(nestedType), typeInformation.getNestedTypes());
    }

    @Test
    @DisplayName("getFixedValues() stays empty although attributes and nested types were added")
    void testGetFixedValues_emptyDespiteOtherState() {
        // GIVEN
        typeInformation.addAttribute(mock(ITypeAttribute.class));
        typeInformation.addNestedType(mock(ITypeInformation.class));
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        // THEN
        assertTrue(fixedValues.isEmpty());
        assertEquals(0, fixedValues.size());
        assertTrue(fixedValues instanceof ImmutableList);
    }

    @Test
    @DisplayName("interleaving addFixedValue with other mutations neither resets nor leaks state")
    void testGetFixedValues_interleavedWithOtherCollections() {
        // GIVEN
        ITypeAttribute attribute = mock(ITypeAttribute.class);
        ITypeInformation nestedType = mock(ITypeInformation.class);
        // WHEN the collections are filled alternately
        typeInformation.addFixedValue(firstFixedValue);
        typeInformation.addAttribute(attribute);
        typeInformation.addFixedValue(secondFixedValue);
        typeInformation.addNestedType(nestedType);
        // THEN
        ImmutableList<ITypeFixedValue> fixedValues = typeInformation.getFixedValues();
        assertEquals(2, fixedValues.size());
        assertEquals(List.of(firstFixedValue, secondFixedValue), fixedValues);
        assertEquals(ImmutableList.of(attribute), typeInformation.getAttributes());
        assertEquals(ImmutableList.of(nestedType), typeInformation.getNestedTypes());
    }

    @Test
    @DisplayName("getFixedValues() behaves identically when accessed through the interface")
    void testGetFixedValues_throughInterfaceReference() {
        // GIVEN
        ITypeInformation interfaceView = typeInformation;
        typeInformation.addFixedValue(firstFixedValue);
        // WHEN
        ImmutableList<ITypeFixedValue> fixedValues = interfaceView.getFixedValues();
        // THEN
        assertEquals(1, fixedValues.size());
        assertSame(firstFixedValue, fixedValues.get(0));
    }

    @Test
    @DisplayName("concrete and interface references observe one shared state")
    void testGetFixedValues_sharedStateBetweenConcreteAndInterfaceReferences() {
        // GIVEN
        ITypeInformation interfaceView = typeInformation;
        // WHEN mutating through the concrete reference ...
        typeInformation.addFixedValue(firstFixedValue);
        // THEN ... the interface reference observes the very same content
        assertEquals(1, interfaceView.getFixedValues().size());
        assertSame(firstFixedValue, interfaceView.getFixedValues().get(0));
        assertEquals(typeInformation.getFixedValues(), interfaceView.getFixedValues());
    }

    @Test
    @DisplayName("equally populated instances expose equal fixed value snapshots")
    void testGetFixedValues_equalInstancesExposeEqualSnapshots() {
        // GIVEN: two independently built instances receiving the same values in the same order
        TypeInformation other = TypeInformation.builder().build();
        typeInformation.addFixedValue(firstFixedValue);
        typeInformation.addFixedValue(secondFixedValue);
        other.addFixedValue(firstFixedValue);
        other.addFixedValue(secondFixedValue);
        // WHEN / THEN
        assertEquals(typeInformation, other);
        assertEquals(typeInformation.hashCode(), other.hashCode());
        assertEquals(typeInformation.getFixedValues(), other.getFixedValues());
        assertEquals(2, other.getFixedValues().size());
    }

    @Test
    @DisplayName("one additional fixed value makes the instances unequal")
    void testGetFixedValues_additionalValueBreaksEquality() {
        // GIVEN
        TypeInformation other = TypeInformation.builder().build();
        typeInformation.addFixedValue(firstFixedValue);
        other.addFixedValue(firstFixedValue);
        // WHEN an extra fixed value is added to one instance only
        typeInformation.addFixedValue(secondFixedValue);
        // THEN the divergence is visible in the snapshots ...
        assertEquals(1, other.getFixedValues().size());
        assertEquals(2, typeInformation.getFixedValues().size());
        // ... and in the generated equals()/hashCode()
        assertNotEquals(typeInformation, other);
    }

    @Test
    @DisplayName("attributes and nested types do not influence the fixed values snapshot")
    void testGetFixedValues_fixedValueSnapshotIgnoresOtherState() {
        // GIVEN: identical fixed values but different surrounding state
        TypeInformation other = TypeInformation.builder().build();
        other.addAttribute(mock(ITypeAttribute.class));
        other.addNestedType(mock(ITypeInformation.class));
        typeInformation.addFixedValue(firstFixedValue);
        other.addFixedValue(firstFixedValue);
        // WHEN the snapshots are compared
        ImmutableList<ITypeFixedValue> mine = typeInformation.getFixedValues();
        ImmutableList<ITypeFixedValue> theirs = other.getFixedValues();
        // THEN the fixed value contribution is identical for both instances
        assertEquals(mine, theirs);
        assertEquals(mine.hashCode(), theirs.hashCode());
        assertEquals(1, mine.size());
        assertSame(firstFixedValue, mine.get(0));
    }

    @Test
    @DisplayName("invoking getFixedValues() on a null reference raises NullPointerException")
    void testGetFixedValues_nullReceiverThrows() {
        // GIVEN a lookup that delivers no instance at all
        TypeInformation absent = Optional.ofNullable((TypeInformation) null).orElse(null);
        assertNull(absent);
        // WHEN / THEN the instance method cannot be dispatched on null
        assertThrows(NullPointerException.class, () -> absent.getFixedValues());
    }

//     @Test
//     @DisplayName("reflective invocation with a null target surfaces a NullPointerException")
//     void testGetFixedValues_reflectiveNullTarget() throws NoSuchMethodException {
//         // GIVEN
//         Method method = TypeInformation.class.getMethod("getFixedValues", new Class<?>[0]);
//         // WHEN invoking the method with a null target
//         Throwable thrown = catchThrowable(() -> method.invoke(null));
//         // THEN a NullPointerException is observable (directly or wrapped by reflection)
//         assertNotNull(thrown, "Reflective invocation with a null target must fail.");
//         Throwable effectiveCause = thrown instanceof InvocationTargetException ? thrown.getCause() : thrown;
//         assertTrue(effectiveCause instanceof NullPointerException, "Expected a NullPointerException cause but got: " + effectiveCause);
//     }

    @Test
    @DisplayName("null behaviour is identical when reached through the interface reference")
    void testGetFixedValues_nullReceiverThroughInterface() {
        // GIVEN
        ITypeInformation absent = null;
        // WHEN / THEN no interface level null tolerance exists
        assertThrows(NullPointerException.class, () -> absent.getFixedValues());
    }
}