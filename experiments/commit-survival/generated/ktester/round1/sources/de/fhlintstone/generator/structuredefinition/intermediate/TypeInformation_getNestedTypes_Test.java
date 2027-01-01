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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.params.provider.EnumSource;
import java.util.Comparator;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class TypeInformation_getNestedTypes_Test {

    /**
     * The object under test.
     */
    private TypeInformation underTest;

    /**
     * Stand-ins for nested type information. They are mocked because the concrete
     * implementations are out of scope of this unit test - {@code getNestedTypes()}
     * must only return the very same references that were handed over via
     * {@link TypeInformation#addNestedType(ITypeInformation)}.
     */
    @Mock
    private ITypeInformation firstNestedType;

    @Mock
    private ITypeInformation secondNestedType;

    @Mock
    private ITypeInformation thirdNestedType;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN a freshly created instance without any nested type information
        underTest = TypeInformation.builder().build();
        assertNotNull(underTest, "The instance under test must not be null.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test - the mocks are managed
        // by the Mockito extension and are re-created before every test.
        underTest = null;
    }

    /**
     * Builds a list of mocked nested types. The order of the pool is fixed so that
     * the expected insertion order can be verified deterministically.
     *
     * @param numberOfNestedTypes the amount of nested types to be provided
     * @return an immutable list of nested type stand-ins
     */
    private List<ITypeInformation> buildNestedTypes(final int numberOfNestedTypes) {
        final List<ITypeInformation> pool = new ArrayList<>();
        pool.add(firstNestedType);
        pool.add(secondNestedType);
        pool.add(thirdNestedType);
        switch(numberOfNestedTypes) {
            case 1:
                return Collections.singletonList(firstNestedType);
            case 2:
                return ImmutableList.of(firstNestedType, secondNestedType);
            case 3:
                return ImmutableList.of(firstNestedType, secondNestedType, thirdNestedType);
            default:
                throw new IllegalArgumentException("Unsupported number of nested types: " + numberOfNestedTypes);
        }
    }

    /**
     * Applies the given mutator operation to the supplied (immutable) list.
     *
     * @param operation the mutator operation to be executed
     * @param target    the list returned by {@code getNestedTypes()}
     */
//     private void apply(final MutatingOperation operation, final ImmutableList<ITypeInformation> target) {
//         switch(operation) {
//             case ADD:
//                 target.add(thirdNestedType);
//                 break;
//             case ADD_ALL:
//                 target.addAll(ImmutableList.of(firstNestedType, secondNestedType));
//                 break;
//             case CLEAR:
//                 target.clear();
//                 break;
//             case REMOVE:
//                 target.remove(firstNestedType);
//                 break;
//             case SET:
//                 target.set(0, secondNestedType);
//                 break;
//             case REMOVE_IF:
//                 target.removeIf(candidate -> true);
//                 break;
//             case REPLACE_ALL:
//                 target.replaceAll(candidate -> secondNestedType);
//                 break;
//             case ITERATOR_REMOVE:
//                 final Iterator<ITypeInformation> iterator = target.iterator();
//                 iterator.next();
//                 iterator.remove();
//                 break;
//             case SORT:
//                 target.sort(Comparator.comparing((final ITypeInformation value) -> String.valueOf(value)));
//                 break;
//             default:
//                 throw new IllegalArgumentException("Unsupported mutator operation: " + operation);
//         }
//     }

    @Test
    @DisplayName("getNestedTypes() returns an empty list if no nested type was added")
    void test_getNestedTypes_emptyByDefault() {
        // GIVEN a new TypeInformation instance (see setupBeforeEach())
        // WHEN the nested types are requested
        ImmutableList<ITypeInformation> nestedTypes = underTest.getNestedTypes();
        // THEN the result is not null, empty and of the expected type
        assertNotNull(nestedTypes, "getNestedTypes() must never return null.");
        assertTrue(nestedTypes.isEmpty(), "A fresh instance must not contain any nested type.");
        assertEquals(0, nestedTypes.size());
        assertInstanceOf(ImmutableList.class, nestedTypes, "getNestedTypes() must return an ImmutableList.");
    }

    @ParameterizedTest(name = "addNestedType() called {0} time(s)")
    @ValueSource(ints = { 1, 2, 3 })
    @DisplayName("getNestedTypes() returns every added nested type in insertion order")
    void test_getNestedTypes_returnsAllAddedNestedTypes(final int numberOfNestedTypes) {
        // GIVEN a list of nested types to be registered
        final List<ITypeInformation> expected = buildNestedTypes(numberOfNestedTypes);
        // WHEN every one of them is added to the instance under test
        for (final ITypeInformation nestedType : expected) {
            underTest.addNestedType(nestedType);
        }
        // THEN all of them are returned in the very same order
        final ImmutableList<ITypeInformation> actual = underTest.getNestedTypes();
        assertNotNull(actual);
        assertEquals(expected.size(), actual.size(), "Every added nested type must be returned.");
        assertEquals(expected, actual, "The nested types must be returned in insertion order.");
        // AND the identity of every single element is preserved
        for (int index = 0; index < expected.size(); index++) {
            assertSame(expected.get(index), actual.get(index), "Element #" + index + " must be returned by reference.");
        }
        // AND no interaction beyond registration took place
        for (final ITypeInformation nestedType : expected) {
            verify(nestedType, never()).toString();
        }
    }

    @Test
    @DisplayName("getNestedTypes() keeps duplicates and allows repeated registrations")
    void test_getNestedTypes_keepsDuplicates() {
        // GIVEN the same nested type registered twice and another one afterwards
        underTest.addNestedType(firstNestedType);
        underTest.addNestedType(secondNestedType);
        underTest.addNestedType(firstNestedType);
        // WHEN the nested types are requested
        ImmutableList<ITypeInformation> nestedTypes = underTest.getNestedTypes();
        // THEN all three entries are present, duplicates included
        assertEquals(3, nestedTypes.size());
        assertEquals(firstNestedType, nestedTypes.get(0));
        assertEquals(secondNestedType, nestedTypes.get(1));
        assertEquals(firstNestedType, nestedTypes.get(2));
    }

    @Test
    @DisplayName("getNestedTypes() returns an unmodifiable view")
    void test_getNestedTypes_isUnmodifiable() {
        // GIVEN an instance holding at least one nested type
        underTest.addNestedType(firstNestedType);
        final ImmutableList<ITypeInformation> nestedTypes = underTest.getNestedTypes();
        // WHEN an attempt is made to modify the returned collection
        // THEN the modification is rejected
        assertThrows(UnsupportedOperationException.class, () -> nestedTypes.add(secondNestedType), "The returned list must not be modifiable.");
        assertThrows(UnsupportedOperationException.class, () -> nestedTypes.remove(firstNestedType), "The returned list must not be modifiable.");
        assertThrows(UnsupportedOperationException.class, () -> nestedTypes.set(0, secondNestedType), "The returned list must not be modifiable.");
        // AND the internal state stays untouched
        assertEquals(1, underTest.getNestedTypes().size());
    }

    @Test
    @DisplayName("getNestedTypes() hands out a defensive copy instead of the internal list")
    void test_getNestedTypes_returnsDefensiveCopy() {
        // GIVEN an instance holding two nested types
        underTest.addNestedType(firstNestedType);
        underTest.addNestedType(secondNestedType);
        // WHEN the nested types are requested twice
        ImmutableList<ITypeInformation> firstCall = underTest.getNestedTypes();
        ImmutableList<ITypeInformation> secondCall = underTest.getNestedTypes();
        // THEN both results are equal in content ...
        assertEquals(firstCall, secondCall);
        // ... but are independent instances (no leaking of the internal list)
        assertNotSame(firstCall, secondCall, "Each invocation must return its own immutable copy.");
        // AND registering further nested types afterwards is reflected correctly
        underTest.addNestedType(thirdNestedType);
        assertEquals(2, firstCall.size(), "An already handed out copy must not change retroactively.");
        assertEquals(3, underTest.getNestedTypes().size());
    }

    @Test
    @DisplayName("getNestedTypes() is repeatable and side effect free")
    void test_getNestedTypes_hasNoSideEffects() {
        // GIVEN an instance with a single nested type
        underTest.addNestedType(firstNestedType);
        // WHEN the nested types are requested several times
        ImmutableList<ITypeInformation> firstResult = underTest.getNestedTypes();
        ImmutableList<ITypeInformation> secondResult = underTest.getNestedTypes();
        ImmutableList<ITypeInformation> thirdResult = underTest.getNestedTypes();
        // THEN every call delivers the same content
        assertEquals(firstResult, secondResult);
        assertEquals(secondResult, thirdResult);
        assertEquals(1, firstResult.size());
        assertSame(firstNestedType, firstResult.get(0), "The registered instance itself must be returned.");
        // AND no additional nested type has been created implicitly
        assertEquals(1, underTest.getNestedTypes().size());
    }

    @Test
    @DisplayName("getNestedTypes() takes part in the equality contract of TypeInformation")
    void test_getNestedTypes_supportsEqualityContract() {
        // GIVEN two instances carrying the same nested types
        final TypeInformation left = TypeInformation.builder().build();
        final TypeInformation right = TypeInformation.builder().build();
        left.addNestedType(firstNestedType);
        left.addNestedType(secondNestedType);
        right.addNestedType(firstNestedType);
        right.addNestedType(secondNestedType);
        // WHEN their nested types are compared
        // THEN the instances are considered equal
        assertEquals(left.getNestedTypes(), right.getNestedTypes());
        assertEquals(left, right);
        assertEquals(left.hashCode(), right.hashCode());
        // GIVEN a third instance with an additional nested type
        final TypeInformation other = TypeInformation.builder().build();
        other.addNestedType(firstNestedType);
        other.addNestedType(thirdNestedType);
        // THEN it differs from the previous ones
        assertNotEquals(left.getNestedTypes(), other.getNestedTypes());
        assertNotEquals(left, other);
    }

    @Test
    @DisplayName("getNestedTypes() returns the exact instance registered via addNestedType()")
    void test_getNestedTypes_preservesInstanceIdentity() {
        // GIVEN a single nested type registration
        underTest.addNestedType(firstNestedType);
        // WHEN the nested types are requested
        ImmutableList<ITypeInformation> nestedTypes = underTest.getNestedTypes();
        // THEN exactly one element is exposed ...
        assertEquals(1, nestedTypes.size());
        // ... and it is the very same reference (identity, not equality)
        assertSame(firstNestedType, nestedTypes.get(0), "getNestedTypes() must hand out the registered instance itself.");
    }

    @Test
    @DisplayName("getNestedTypes() is repeatable and delivers equal but distinct copies")
    void test_getNestedTypes_repeatedCallsReturnEqualButDistinctInstances() {
        // GIVEN an instance holding two nested types
        underTest.addNestedType(firstNestedType);
        underTest.addNestedType(secondNestedType);
        // WHEN the nested types are requested twice
        ImmutableList<ITypeInformation> firstCall = underTest.getNestedTypes();
        ImmutableList<ITypeInformation> secondCall = underTest.getNestedTypes();
        // THEN both results carry the same content ...
        assertEquals(firstCall, secondCall);
        assertEquals(ImmutableList.of(firstNestedType, secondNestedType), firstCall);
        // ... but each invocation produces its own immutable list instance
        assertNotSame(firstCall, secondCall, "Every invocation must create a new immutable copy.");
    }

    @Test
    @DisplayName("getNestedTypes() hands out a defensive snapshot of the internal list")
    void test_getNestedTypes_returnsDefensiveSnapshot() {
        // GIVEN an instance holding one nested type
        underTest.addNestedType(firstNestedType);
        // WHEN the current state is snapshotted ...
        ImmutableList<ITypeInformation> snapshot = underTest.getNestedTypes();
        // ... and a further nested type is registered afterwards
        underTest.addNestedType(secondNestedType);
        // THEN the already handed out snapshot is unchanged ...
        assertEquals(1, snapshot.size(), "An already returned list must not change retroactively.");
        assertSame(firstNestedType, snapshot.get(0));
        // ... while a new invocation reflects the current state
        ImmutableList<ITypeInformation> updated = underTest.getNestedTypes();
        assertEquals(2, updated.size());
        assertEquals(ImmutableList.of(firstNestedType, secondNestedType), updated);
    }

    @Test
    @DisplayName("getNestedTypes() fails fast with a NullPointerException if a null nested type was registered")
    void test_getNestedTypes_nullNestedType_throwsNullPointerException() {
        // GIVEN a null entry inside the backing (mutable) nested type list
        underTest.addNestedType(null);
        // WHEN the nested types are requested
        // THEN the immutable copy refuses to be built and fails fast
        assertThrows(NullPointerException.class, () -> underTest.getNestedTypes(), "ImmutableList.copyOf() rejects null elements - nulls must never be registered.");
        // AND the instance under test is still usable for further registrations
        underTest.addNestedType(firstNestedType);
        ImmutableList<ITypeInformation> nestedTypes = underTest.getNestedTypes();
        assertEquals(1, nestedTypes.size());
        assertSame(firstNestedType, nestedTypes.get(0));
    }

    @Test
    @DisplayName("getNestedTypes() preserves multiplicity and ordering of duplicated entries")
    void test_getNestedTypes_preservesMultiplicityAndOrderOfDuplicates() {
        // GIVEN [nestedA, nestedA, nestedB] registered in that exact order
        underTest.addNestedType(firstNestedType);
        underTest.addNestedType(firstNestedType);
        underTest.addNestedType(secondNestedType);
        // WHEN the nested types are requested
        ImmutableList<ITypeInformation> nestedTypes = underTest.getNestedTypes();
        // THEN neither the multiplicity nor the relative order got lost
        assertEquals(3, nestedTypes.size(), "No de-duplication may happen - the backing collection is an ArrayList.");
        assertEquals(ImmutableList.of(firstNestedType, firstNestedType, secondNestedType), nestedTypes);
        assertSame(firstNestedType, nestedTypes.get(0));
        assertSame(firstNestedType, nestedTypes.get(1));
        assertSame(secondNestedType, nestedTypes.get(2));
    }

//     @ParameterizedTest(name = "{0}() is rejected")
//     @EnumSource(MutatingOperation.class)
//     @DisplayName("getNestedTypes() blocks the whole mutator surface of the returned snapshot")
//     void test_getNestedTypes_rejectsAnyFurtherMutation(final MutatingOperation operation) {
//         // GIVEN an immutable snapshot holding two nested types
//         underTest.addNestedType(firstNestedType);
//         underTest.addNestedType(secondNestedType);
//         final ImmutableList<ITypeInformation> returnedList = underTest.getNestedTypes();
//         // WHEN any mutator operation is attempted on the returned snapshot
//         // THEN it is rejected with an UnsupportedOperationException
//         assertThrows(UnsupportedOperationException.class, () -> apply(operation, returnedList), "The operation " + operation + "() must be blocked by ImmutableList semantics.");
//         // AND the snapshot as well as the internal state stay untouched
//         assertEquals(2, returnedList.size());
//         assertSame(firstNestedType, returnedList.get(0));
//         assertSame(secondNestedType, returnedList.get(1));
//         assertEquals(ImmutableList.of(firstNestedType, secondNestedType), underTest.getNestedTypes());
//     }

    @Test
    @DisplayName("getNestedTypes() also rejects Collections.sort() on the returned snapshot")
    void test_getNestedTypes_rejectsExternalSorting() {
        // GIVEN an immutable snapshot ordered as [nestedB, nestedA]
        underTest.addNestedType(secondNestedType);
        underTest.addNestedType(firstNestedType);
        final ImmutableList<ITypeInformation> returnedList = underTest.getNestedTypes();
        // WHEN an external sort is attempted
        // THEN it fails fast instead of silently reordering the caller visible list
        assertThrows(UnsupportedOperationException.class, () -> Collections.sort(returnedList), "Sorting an immutable snapshot must be rejected.");
        // AND the original insertion order is preserved
        assertEquals(ImmutableList.of(secondNestedType, firstNestedType), returnedList);
    }
}