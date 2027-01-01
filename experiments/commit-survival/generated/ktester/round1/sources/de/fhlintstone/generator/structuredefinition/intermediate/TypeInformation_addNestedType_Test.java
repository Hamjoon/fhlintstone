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
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.ByteArrayOutputStream;
import java.io.NotSerializableException;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class TypeInformation_addNestedType_Test {

    /**
     * The object under test ({@link TypeInformation}).
     */
    private TypeInformation typeInformation;

    /**
     * Test doubles used as nested types, because {@code addNestedType(..)} only stores
     * the given reference inside the internal list of nested types.
     */
    @Mock
    private ITypeInformation firstNestedType;

    @Mock
    private ITypeInformation secondNestedType;

    @Mock
    private ITypeInformation thirdNestedType;

    @BeforeEach
    void setupBeforeEach() {
        // "given": a freshly created instance of the focal class under test.
        typeInformation = TypeInformation.builder().build();
        assertNotNull(typeInformation, "The type information under test must not be null.");
    }

    @AfterEach
    void teardownAfterEach() {
        typeInformation = null;
    }

    /**
     * Supplies the non mutable / fixed size backing collections used by the parameterized test.
     *
     * @return the arguments for the unmodifiable backing collection test
     */
    static Stream<Arguments> unmodifiableBackings() {
        return Stream.of(Arguments.of("com.google.common.collect.ImmutableList.of()", ImmutableList.of(), UnsupportedOperationException.class), Arguments.of("java.util.List.of()", List.of(), UnsupportedOperationException.class), Arguments.of("java.util.Arrays.asList(..) fixed-size view", Arrays.asList(new ITypeInformation[0]), UnsupportedOperationException.class), Arguments.of("java.util.Collections.emptyList()", Collections.emptyList(), UnsupportedOperationException.class));
    }

    /**
     * Overwrites the private final backing field {@code nestedTypeList} of the given instance.
     * This is used exclusively to simulate corrupted / artificially allocated instances.
     *
     * @param target      the instance whose backing list shall be replaced
     * @param replacement the collection which shall be installed (may be {@code null})
     * @throws Exception if the reflective access fails
     */
    private static void forceNestedTypeList(final TypeInformation target, final List<ITypeInformation> replacement) throws Exception {
        final Field field = TypeInformation.class.getDeclaredField("nestedTypeList");
        field.setAccessible(true);
        field.set(target, replacement);
    }

    /**
     * Creates an {@link ITypeInformation} implementation which is <b>not</b> a
     * {@link TypeInformation}; all methods simply return neutral default values.
     *
     * @return a foreign implementation of the interface
     */
    private static ITypeInformation newForeignImplementation() {
        return (ITypeInformation) Proxy.newProxyInstance(ITypeInformation.class.getClassLoader(), new Class<?>[] { ITypeInformation.class }, (proxy, method, arguments) -> defaultValueOf(method.getReturnType()));
    }

    /**
     * Creates a hostile {@link ITypeInformation} implementation whose {@code hashCode()},
     * {@code equals(Object)} and {@code toString()} all fail. It proves that the focal method
     * never dereferences its argument.
     *
     * @return a hostile implementation of the interface
     */
    private static ITypeInformation newHostileImplementation() {
        return (ITypeInformation) Proxy.newProxyInstance(ITypeInformation.class.getClassLoader(), new Class<?>[] { ITypeInformation.class }, (proxy, method, arguments) -> {
            switch(method.getName()) {
                case "hashCode":
                    throw new IllegalStateException("hashCode() must not be invoked!");
                case "equals":
                    throw new IllegalStateException("equals() must not be invoked!");
                case "toString":
                    throw new IllegalStateException("toString() must not be invoked!");
                default:
                    return defaultValueOf(method.getReturnType());
            }
        });
    }

    /**
     * Produces a harmless default value for the given return type.
     *
     * @param returnType the return type of the intercepted method
     * @return a neutral default value or {@code null} for object types
     */
    private static Object defaultValueOf(final Class<?> returnType) {
        if (ImmutableList.class.isAssignableFrom(returnType)) {
            return ImmutableList.of();
        }
        if (List.class.isAssignableFrom(returnType)) {
            return new ArrayList<>();
        }
        if (returnType == int.class) {
            return 0;
        }
        if (returnType == long.class) {
            return 0L;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == double.class) {
            return 0d;
        }
        if (returnType == float.class) {
            return 0f;
        }
        if (returnType == short.class) {
            return (short) 0;
        }
        if (returnType == byte.class) {
            return (byte) 0;
        }
        if (returnType == char.class) {
            return (char) 0;
        }
        return null;
    }

    @Test
    @DisplayName("addNestedType(ITypeInformation) stores a single nested type")
    void test_AddNestedType_SingleNestedType_NestedTypeIsStored() {
        // given - a freshly built instance holds no nested type (setup step of the fixture)
        final ITypeInformation nestedType = firstNestedType;
        assertTrue(typeInformation.getNestedTypes().isEmpty(), "A newly created type information must not contain any nested type.");
        // when
        typeInformation.addNestedType(nestedType);
        // then
        final ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertNotNull(nestedTypes, "The nested types must never be null.");
        assertEquals(1, nestedTypes.size(), "Exactly one nested type is expected.");
        assertSame(nestedType, nestedTypes.get(0), "The stored nested type must be the given one.");
    }

    @Test
    @DisplayName("addNestedType(ITypeInformation) keeps the insertion order of multiple nested types")
    void test_AddNestedType_MultipleNestedTypes_InsertionOrderIsKept() {
        // given
        final ITypeInformation first = firstNestedType;
        final ITypeInformation second = secondNestedType;
        final ITypeInformation third = thirdNestedType;
        // when
        typeInformation.addNestedType(first);
        typeInformation.addNestedType(second);
        typeInformation.addNestedType(third);
        // then
        final ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(3, nestedTypes.size(), "All three nested types are expected.");
        assertSame(first, nestedTypes.get(0), "The first added nested type must stay at index 0.");
        assertSame(second, nestedTypes.get(1), "The second added nested type must stay at index 1.");
        assertSame(third, nestedTypes.get(2), "The third added nested type must stay at index 2.");
    }

    @Test
    @DisplayName("addNestedType(ITypeInformation) allows the same nested type more than once")
    void test_AddNestedType_SameNestedTypeTwice_ListContainsTwoEntries() {
        // given
        final ITypeInformation nestedType = firstNestedType;
        // when
        typeInformation.addNestedType(nestedType);
        typeInformation.addNestedType(nestedType);
        // then
        final ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(2, nestedTypes.size(), "The nested type list is a plain list, therefore duplicates are kept.");
        assertSame(nestedType, nestedTypes.get(0));
        assertSame(nestedType, nestedTypes.get(1));
    }

    @Test
    @DisplayName("addNestedType(ITypeInformation) does not change the attributes and fixed values")
    void test_AddNestedType_OtherCollectionsAreNotAffected() {
        // given
        final int attributesBefore = typeInformation.getAttributes().size();
        final int fixedValuesBefore = typeInformation.getFixedValues().size();
        // when
        typeInformation.addNestedType(firstNestedType);
        // then
        assertEquals(attributesBefore, typeInformation.getAttributes().size(), "Adding a nested type must not influence the attributes.");
        assertEquals(fixedValuesBefore, typeInformation.getFixedValues().size(), "Adding a nested type must not influence the fixed values.");
    }

    @Test
    @DisplayName("addNestedType(ITypeInformation) stores a real (non mock) instance by reference")
    void test_AddNestedType_RealInstance_StoredAsIsWithoutCopying() {
        // given - a genuine second TypeInformation instead of a test double
        final TypeInformation realNestedType = TypeInformation.builder().build();
        // when
        typeInformation.addNestedType(realNestedType);
        // then - the very same reference is exposed (no cloning, copying or wrapping)
        final ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(1, nestedTypes.size());
        assertSame(realNestedType, nestedTypes.get(0), "The reference must be stored as-is without any defensive copy.");
    }

    @ParameterizedTest(name = "#{index}: adding {0} distinct nested types preserves the insertion order")
    @ValueSource(ints = { 1, 2, 3, 5, 17 })
    void test_AddNestedType_ParameterizedAmount_AppendsInInsertionOrder(final int amount) {
        // given
        final List<ITypeInformation> added = new ArrayList<>(amount);
        // when
        for (int i = 0; i < amount; i++) {
            final ITypeInformation nestedType = mock(ITypeInformation.class);
            added.add(nestedType);
            typeInformation.addNestedType(nestedType);
        }
        // then
        final ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(amount, nestedTypes.size());
        for (int i = 0; i < amount; i++) {
            assertSame(added.get(i), nestedTypes.get(i), "Element at index " + i + " must match the insertion order.");
        }
    }

    @Test
    @DisplayName("addNestedType(ITypeInformation) stores two logically equal but distinct instances")
    void test_AddNestedType_EqualButDistinctInstances_BothAreStored() {
        // given - two containers with identical (empty) state are equals() according to Lombok
        final TypeInformation firstContainer = TypeInformation.builder().build();
        final TypeInformation secondContainer = TypeInformation.builder().build();
        assertTrue(firstContainer.equals(secondContainer), "Precondition: both containers are equal.");
        // when
        typeInformation.addNestedType(firstContainer);
        typeInformation.addNestedType(secondContainer);
        // then - equality of the contained objects does not influence the add operation
        final ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(2, nestedTypes.size(), "No uniqueness check exists, therefore both entries are stored.");
        assertSame(firstContainer, nestedTypes.get(0));
        assertSame(secondContainer, nestedTypes.get(1));
    }

    @Test
    @DisplayName("addNestedType(null) does not validate - the failure surfaces in getNestedTypes()")
    void test_AddNestedType_NullArgument_NoExceptionOnAddButNullPointerOnRead() {
        // when - the backing list is an ArrayList which tolerates null elements
        assertDoesNotThrow(() -> typeInformation.addNestedType((ITypeInformation) null), "The focal method performs no null validation at all.");
        // then - the produced immutable view rejects null elements
        assertThrows(NullPointerException.class, () -> typeInformation.getNestedTypes(), "ImmutableList does not permit null elements, therefore the read fails.");
    }

    @Test
    @DisplayName("addNestedType accepts a mixed sequence of null and non null values")
    void test_AddNestedType_MixedNullSequence_FailureIsDeferredToTheImmutableView() {
        // when
        assertDoesNotThrow(() -> typeInformation.addNestedType((ITypeInformation) null));
        assertDoesNotThrow(() -> typeInformation.addNestedType(firstNestedType));
        assertDoesNotThrow(() -> typeInformation.addNestedType((ITypeInformation) null));
        assertDoesNotThrow(() -> typeInformation.addNestedType(secondNestedType));
        // then - all four insertions succeeded, but the immutable projection blows up
        assertThrows(NullPointerException.class, () -> typeInformation.getNestedTypes());
    }

    @Test
    @DisplayName("addNestedType works on a container without any prior nested type")
    void test_AddNestedType_EmptyBaseline_LateAdditionStillWorks() {
        // given
        assertNotNull(typeInformation.getNestedTypes(), "The accessor must never return null.");
        assertEquals(0, typeInformation.getNestedTypes().size());
        // when
        typeInformation.addNestedType(firstNestedType);
        // then
        assertEquals(1, typeInformation.getNestedTypes().size(), "The collection is initialised and internally mutable.");
        assertSame(firstNestedType, typeInformation.getNestedTypes().get(0));
    }

    @Test
    @DisplayName("getNestedTypes() returns an unmodifiable snapshot while further additions are possible")
    void test_AddNestedType_AfterPreviousAccessorCall_ViewIsUnmodifiableSnapshot() {
        // given
        typeInformation.addNestedType(firstNestedType);
        final ImmutableList<ITypeInformation> previousView = typeInformation.getNestedTypes();
        // when
        typeInformation.addNestedType(secondNestedType);
        final ImmutableList<ITypeInformation> currentView = typeInformation.getNestedTypes();
        // then - the previously obtained view is a defensive snapshot ...
        assertEquals(1, previousView.size(), "The old view is a snapshot and stays unchanged.");
        assertThrows(UnsupportedOperationException.class, () -> previousView.add(thirdNestedType), "The accessor must hand out an unmodifiable collection.");
        // ... while the freshly obtained view reflects the current content.
        assertEquals(2, currentView.size());
        assertSame(firstNestedType, currentView.get(0));
        assertSame(secondNestedType, currentView.get(1));
    }

    @Test
    @DisplayName("addNestedType is public, takes exactly one ITypeInformation and returns void")
    void test_AddNestedType_StructuralContract_VerifiedViaReflection() throws NoSuchMethodException {
        // when
        final Method focalMethod = TypeInformation.class.getMethod("addNestedType", ITypeInformation.class);
        // then
        assertNotNull(focalMethod, "The focal method must exist with the documented signature.");
        assertTrue(Modifier.isPublic(focalMethod.getModifiers()), "The focal method must be public.");
        assertEquals(TypeInformation.class, focalMethod.getDeclaringClass(), "The method must be declared by the focal class itself.");
        assertEquals(1, focalMethod.getParameterCount(), "Exactly one parameter is expected.");
        assertEquals(ITypeInformation.class, focalMethod.getParameterTypes()[0], "The parameter must be typed as ITypeInformation.");
        assertEquals(void.class, focalMethod.getReturnType(), "The method returns void.");
    }

    @Test
    @DisplayName("addNestedType accepts any ITypeInformation implementation (loose coupling)")
    void test_AddNestedType_ForeignImplementation_IsAccepted() {
        // given - an implementation which is NOT a TypeInformation
        final ITypeInformation foreignImplementation = newForeignImplementation();
        assertFalse(foreignImplementation instanceof TypeInformation, "Precondition: the implementation is not a TypeInformation.");
        // when
        assertDoesNotThrow(() -> typeInformation.addNestedType(foreignImplementation));
        // then
        final ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(1, nestedTypes.size());
        assertSame(foreignImplementation, nestedTypes.get(0), "Any ITypeInformation implementation is accepted.");
    }

    @Test
    @DisplayName("addNestedType performs no interaction whatsoever with the handed over object")
    void test_AddNestedType_MockedArgument_NoInteractionIsPerformed() {
        // given
        final ITypeInformation mockNested = mock(ITypeInformation.class);
        // when
        typeInformation.addNestedType(mockNested);
        // then - only the reference is stored
        assertEquals(1, typeInformation.getNestedTypes().size());
        verifyNoInteractions(mockNested);
    }

    @Test
    @DisplayName("addNestedType never dereferences the argument (hostile hashCode/equals/toString)")
    void test_AddNestedType_HostileArgument_NoDereferencingDuringInsertion() {
        // given - every Object method of the argument throws an IllegalStateException
        final ITypeInformation hostile = newHostileImplementation();
        // when - the insertion must not trigger hashing, comparison or logging
        assertDoesNotThrow(() -> typeInformation.addNestedType(hostile));
        // then - the exception would only surface if somebody evaluates the argument later on
        final ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(1, nestedTypes.size());
        assertSame(hostile, nestedTypes.get(0));
    }

    @Test
    @DisplayName("addNestedType leaves a fully populated argument completely untouched")
    void test_AddNestedType_PopulatedArgument_RemainsUnchanged() {
        // given
        final TypeInformation child = TypeInformation.builder().build();
        final ITypeAttribute attribute = mock(ITypeAttribute.class);
        final ITypeFixedValue fixedValue = mock(ITypeFixedValue.class);
        child.addNestedType(firstNestedType);
        child.addNestedType(secondNestedType);
        child.addAttribute(attribute);
        child.addFixedValue(fixedValue);
        // when
        typeInformation.addNestedType(child);
        // then - neither modified nor copied
        assertEquals(1, typeInformation.getNestedTypes().size());
        assertSame(child, typeInformation.getNestedTypes().get(0));
        assertEquals(2, child.getNestedTypes().size(), "The registered child keeps its nested types.");
        assertEquals(1, child.getAttributes().size(), "The registered child keeps its attributes.");
        assertEquals(1, child.getFixedValues().size(), "The registered child keeps its fixed values.");
    }

    @Test
    @DisplayName("the nested type list is a genuine per-instance field (not static/shared)")
    void test_AddNestedType_TwoIndependentInstances_ListsAreIsolated() {
        // given
        final TypeInformation first = TypeInformation.builder().build();
        final TypeInformation second = TypeInformation.builder().build();
        // when
        first.addNestedType(firstNestedType);
        // then
        assertEquals(1, first.getNestedTypes().size());
        assertSame(firstNestedType, first.getNestedTypes().get(0));
        assertEquals(0, second.getNestedTypes().size(), "The list must not be shared between instances.");
    }

    @Test
    @DisplayName("two containers registered with different nested types stay isolated")
    void test_AddNestedType_DifferentRegistrations_ContainersStayIsolated() {
        // given
        final TypeInformation first = TypeInformation.builder().build();
        final TypeInformation second = TypeInformation.builder().build();
        // when
        first.addNestedType(firstNestedType);
        second.addNestedType(secondNestedType);
        // then
        assertEquals(1, first.getNestedTypes().size());
        assertSame(firstNestedType, first.getNestedTypes().get(0));
        assertEquals(1, second.getNestedTypes().size());
        assertSame(secondNestedType, second.getNestedTypes().get(0));
    }

    @Test
    @DisplayName("the same nested type may legally be registered in several parents (aliasing)")
    void test_AddNestedType_SharedNestedType_InTwoParents() {
        // given
        final TypeInformation shared = TypeInformation.builder().build();
        final TypeInformation parentA = TypeInformation.builder().build();
        final TypeInformation parentB = TypeInformation.builder().build();
        // when
        parentA.addNestedType(shared);
        parentB.addNestedType(shared);
        // then - ownership is not transferred, no defensive copy is made
        assertEquals(1, parentA.getNestedTypes().size());
        assertSame(shared, parentA.getNestedTypes().get(0));
        assertEquals(1, parentB.getNestedTypes().size());
        assertSame(shared, parentB.getNestedTypes().get(0));
        assertEquals(0, shared.getNestedTypes().size(), "The shared object stays untouched.");
    }

    @Test
    @DisplayName("multi level nesting registers only a direct child relationship")
    void test_AddNestedType_MultiLevelHierarchy_NotFlattened() {
        // given
        final TypeInformation grandChild = TypeInformation.builder().build();
        final TypeInformation child = TypeInformation.builder().build();
        child.addNestedType(grandChild);
        // when
        typeInformation.addNestedType(child);
        // then
        assertEquals(1, typeInformation.getNestedTypes().size());
        assertSame(child, typeInformation.getNestedTypes().get(0));
        assertEquals(1, child.getNestedTypes().size(), "The hierarchy must not be flattened into the parent.");
        assertSame(grandChild, child.getNestedTypes().get(0));
    }

    @Test
    @DisplayName("a self reference (cycle) is accepted because no reachability check exists")
    void test_AddNestedType_SelfReference_CycleIsAccepted() {
        // when
        assertDoesNotThrow(() -> typeInformation.addNestedType(typeInformation));
        // then
        final ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(1, nestedTypes.size());
        assertSame(typeInformation, nestedTypes.get(0), "Consumers walking the tree have to guard against infinite recursion.");
    }

    @Test
    @DisplayName("a deeply chained structure (root -> c1 -> c2 -> c3) is built without errors")
    void test_AddNestedType_DeepChain_DepthDoesNotAffectAppendBehaviour() {
        // given
        final TypeInformation root = TypeInformation.builder().build();
        final TypeInformation c1 = TypeInformation.builder().build();
        final TypeInformation c2 = TypeInformation.builder().build();
        final TypeInformation c3 = TypeInformation.builder().build();
        // when
        root.addNestedType(c1);
        c1.addNestedType(c2);
        c2.addNestedType(c3);
        // then
        assertEquals(1, root.getNestedTypes().size());
        assertSame(c1, root.getNestedTypes().get(0));
        assertEquals(1, c1.getNestedTypes().size());
        assertSame(c2, c1.getNestedTypes().get(0));
        assertEquals(1, c2.getNestedTypes().size());
        assertSame(c3, c2.getNestedTypes().get(0));
        assertEquals(0, c3.getNestedTypes().size());
    }

    @Test
    @DisplayName("10,000 distinct nested types are appended preserving order (list growth)")
    void test_AddNestedType_TenThousandDistinctTypes_SizeAndOrderPreserved() {
        // given
        final int count = 10_000;
        final List<ITypeInformation> expected = new ArrayList<>(count);
        // when
        for (int i = 0; i < count; i++) {
            final TypeInformation child = TypeInformation.builder().build();
            expected.add(child);
            typeInformation.addNestedType(child);
        }
        // then
        final ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(count, nestedTypes.size());
        assertSame(expected.get(0), nestedTypes.get(0), "The first element must stay first.");
        assertSame(expected.get(count - 1), nestedTypes.get(count - 1), "The last element must stay last.");
    }

    @Test
    @DisplayName("the same instance added 1,000 times is never de-duplicated")
    void test_AddNestedType_ThousandDuplicates_AllEntriesAreStored() {
        // given
        final int repetitions = 1_000;
        // when
        for (int i = 0; i < repetitions; i++) {
            typeInformation.addNestedType(firstNestedType);
        }
        // then
        final ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(repetitions, nestedTypes.size(), "Pure list semantics accept duplicates.");
        for (int i = 0; i < repetitions; i++) {
            assertSame(firstNestedType, nestedTypes.get(i));
        }
    }

    @Test
    @DisplayName("two freshly built instances are equal (baseline for mutation checks)")
    void test_AddNestedType_BaselineEquality_OfFreshInstances() {
        // given
        final TypeInformation first = TypeInformation.builder().build();
        final TypeInformation second = TypeInformation.builder().build();
        // then
        assertTrue(first.equals(second), "Two empty containers must be equal.");
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    @DisplayName("registrations become part of the logical identity of the container")
    void test_AddNestedType_IdenticalContent_YieldsEqualContainers() {
        // given
        final TypeInformation first = TypeInformation.builder().build();
        final TypeInformation second = TypeInformation.builder().build();
        // when
        first.addNestedType(firstNestedType);
        second.addNestedType(firstNestedType);
        // then
        assertTrue(first.equals(second), "The nestedTypeList participates in the generated equality contract.");
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    @DisplayName("equality is order sensitive with respect to the insertion order")
    void test_AddNestedType_DifferentInsertionOrder_ContainersAreNotEqual() {
        // given
        final TypeInformation first = TypeInformation.builder().build();
        final TypeInformation second = TypeInformation.builder().build();
        // when
        first.addNestedType(firstNestedType);
        first.addNestedType(secondNestedType);
        second.addNestedType(secondNestedType);
        second.addNestedType(firstNestedType);
        // then
        assertEquals(2, first.getNestedTypes().size());
        assertEquals(2, second.getNestedTypes().size());
        assertFalse(first.equals(second), "Same elements in a different order must not be considered equal.");
    }

    @Test
    @DisplayName("the hash code changes after a registration (mutable-state hazard)")
    void test_AddNestedType_HashCodeChangesAfterRegistration() {
        // given
        final int hashBefore = typeInformation.hashCode();
        // when
        typeInformation.addNestedType(firstNestedType);
        final int hashAfter = typeInformation.hashCode();
        // then - a TypeInformation used as hash key becomes unreachable after mutation
        assertNotEquals(hashBefore, hashAfter, "The hash code is derived from the mutated nested type list.");
    }

    @Test
    @DisplayName("interleaved mutations of all three collections do not disturb each other")
    void test_AddNestedType_InterleavedWithSiblingMutators_AllCollectionsCorrect() {
        // given
        final ITypeAttribute attribute = mock(ITypeAttribute.class);
        final ITypeFixedValue fixedValue = mock(ITypeFixedValue.class);
        // when
        typeInformation.addAttribute(attribute);
        typeInformation.addNestedType(firstNestedType);
        typeInformation.addFixedValue(fixedValue);
        // then
        assertEquals(1, typeInformation.getAttributes().size());
        assertSame(attribute, typeInformation.getAttributes().get(0));
        assertEquals(1, typeInformation.getNestedTypes().size());
        assertSame(firstNestedType, typeInformation.getNestedTypes().get(0));
        assertEquals(1, typeInformation.getFixedValues().size());
        assertSame(fixedValue, typeInformation.getFixedValues().get(0));
    }

    @Test
    @DisplayName("reads do not lock or freeze the container - late registration still works")
    void test_AddNestedType_AfterAccessorUsage_LateRegistrationWorks() {
        // given - the sibling accessors are used first
        assertTrue(typeInformation.getAttributes().isEmpty());
        assertTrue(typeInformation.getFixedValues().isEmpty());
        // when
        typeInformation.addNestedType(firstNestedType);
        // then
        assertEquals(1, typeInformation.getNestedTypes().size());
        assertTrue(typeInformation.getAttributes().isEmpty(), "Attributes stay empty.");
        assertTrue(typeInformation.getFixedValues().isEmpty(), "Fixed values stay empty.");
    }

    @Test
    @DisplayName("adding attributes afterwards neither resets nor reorders the nested types")
    void test_AddNestedType_AttributeAddedAfterwards_NestedTypesKeepOrder() {
        // given
        final ITypeAttribute attribute = mock(ITypeAttribute.class);
        // when
        typeInformation.addNestedType(firstNestedType);
        typeInformation.addNestedType(secondNestedType);
        typeInformation.addAttribute(attribute);
        // then
        final ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(2, nestedTypes.size());
        assertSame(firstNestedType, nestedTypes.get(0));
        assertSame(secondNestedType, nestedTypes.get(1));
        assertEquals(1, typeInformation.getAttributes().size());
        assertSame(attribute, typeInformation.getAttributes().get(0));
    }

    @Test
    @DisplayName("single threaded control run: 8 x 1,000 sequential additions yield 8,000 entries")
    void test_AddNestedType_SingleThreadedControlRun_AllEntriesPresentInOrder() {
        // given
        final int iterations = 8;
        final int perIteration = 1_000;
        final List<ITypeInformation> expected = new ArrayList<>(iterations * perIteration);
        // when - deterministic baseline used to interpret the concurrent scenario
        for (int i = 0; i < iterations * perIteration; i++) {
            final TypeInformation child = TypeInformation.builder().build();
            expected.add(child);
            typeInformation.addNestedType(child);
        }
        // then
        final ImmutableList<ITypeInformation> nestedTypes = typeInformation.getNestedTypes();
        assertEquals(iterations * perIteration, nestedTypes.size());
        for (int i = 0; i < expected.size(); i++) {
            assertSame(expected.get(i), nestedTypes.get(i), "The invocation order must be preserved.");
        }
    }

    @Test
    @Disabled("Documents a known limitation: addNestedType(..) is NOT thread-safe. The backing " + "ArrayList is unsynchronised, therefore concurrent additions may lose updates or " + "raise an ArrayIndexOutOfBoundsException. No guarantee can be asserted here - the " + "deterministic expectation is covered by the single threaded control test above.")
    @DisplayName("concurrent additions on the same instance have an unspecified outcome")
    void test_AddNestedType_ConcurrentAdditions_BehaviourIsUnspecified() throws InterruptedException {
        // given
        final int threads = 8;
        final int perThread = 1_000;
        final ExecutorService executor = Executors.newFixedThreadPool(threads);
        final CountDownLatch startSignal = new CountDownLatch(1);
        // when - 8 threads hammer the very same instance without external synchronization
        for (int t = 0; t < threads; t++) {
            executor.submit(() -> {
                startSignal.await();
                for (int i = 0; i < perThread; i++) {
                    typeInformation.addNestedType(mock(ITypeInformation.class));
                }
                return null;
            });
        }
        startSignal.countDown();
        executor.shutdown();
        assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS), "Threads must terminate.");
        // then - the resulting size is unspecified (may be < threads * perThread)
        assertNotEquals(threads * perThread, typeInformation.getNestedTypes().size(), "Lost updates are expected because the backing list is not thread-safe.");
    }

    @Test
    @DisplayName("a null backing list makes addNestedType throw a NullPointerException immediately")
    void test_AddNestedType_NullInternalList_ThrowsNullPointerExceptionImmediately() throws Exception {
        // given - emulate an allocation route which skips the field initializers
        //         (Objenesis / Unsafe.allocateInstance / bytecode generation) by forcing null
        forceNestedTypeList(typeInformation, null);
        assertNull(readNestedTypeList(typeInformation), "Precondition: the backing list is null.");
        // when / then - the failure happens inside the focal method, not in the accessor
        assertThrows(NullPointerException.class, () -> typeInformation.addNestedType(TypeInformation.builder().build()));
    }

    @ParameterizedTest(name = "[{index}] backing collection \"{0}\" leads to {2}")
    @MethodSource("unmodifiableBackings")
    @DisplayName("a non mutable backing collection leaks an UnsupportedOperationException")
    void test_AddNestedType_UnmodifiableBackingCollection_ThrowsUnsupportedOperation(final String description, final List<ITypeInformation> backing, final Class<? extends Throwable> expectedException) throws Exception {
        // given - the focal method blindly trusts the mutability of its own collection
        forceNestedTypeList(typeInformation, backing);
        // when / then - the exception escapes unwrapped and nothing gets stored
        assertThrows(expectedException, () -> typeInformation.addNestedType(TypeInformation.builder().build()));
        assertEquals(0, readNestedTypeList(typeInformation).size(), "Nothing must be stored for the collection \"" + description + "\".");
    }

    @Test
    @DisplayName("TypeInformation is not serializable - no half-initialized round trip is possible")
    void test_AddNestedType_SerializationAttempt_ThrowsNotSerializableException() {
        // given
        final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        // when / then
        assertThrows(NotSerializableException.class, () -> {
            try (ObjectOutputStream stream = new ObjectOutputStream(buffer)) {
                stream.writeObject(typeInformation);
            }
        }, "The standard framework routes cannot create a half-initialized instance.");
    }

    /**
     * Reads the private final backing field {@code nestedTypeList} for verification purposes.
     *
     * @param target the instance to inspect
     * @return the currently installed backing collection
     * @throws Exception if the reflective access fails
     */
    @SuppressWarnings("unchecked")
    private static List<ITypeInformation> readNestedTypeList(final TypeInformation target) throws Exception {
        final Field field = TypeInformation.class.getDeclaredField("nestedTypeList");
        field.setAccessible(true);
        return (List<ITypeInformation>) field.get(target);
    }
}
