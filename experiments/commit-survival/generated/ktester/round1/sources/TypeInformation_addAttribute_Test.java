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
 * See the License TypeInformation_addAttribute_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.generator.structuredefinition.intermediate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import java.util.ArrayList;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class TypeInformation_addAttribute_Test {

    /**
     * The system under test.
     */
    private static TypeInformation sut;

    /**
     * Additional (independent) instances used TypeInformation_addAttribute_Testisolation between test cases.
     */
    private static TypeInformation otherSut;

    /**
     * Mocked collaborator / parameter of the focal method.
     */
    @Mock
    private ITypeAttribute firstAttribute;

    @Mock
    private ITypeAttribute secondAttribute;

    @Mock
    private ITypeAttribute thirdAttribute;

    /**
     * Maps dynamically created attribute stubs to their logical (value semantic) name.
     */
    private static final Map<Object, String> ATTRIBUTE_NAMES = new IdentityHashMap<>();

    /**
     * Class loader used to create the lightweight attribute stubs.
     */
    private static final ClassLoader STUB_CLASS_LOADER = ITypeAttribute.class.getClassLoader();

    /**
     * Interface array reused by all stub factories.
     */
    private static final Class<?>[] STUB_INTERFACES = new Class<?>[] { ITypeAttribute.class };

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a freshly built TypeInformation without any attribute
        sut = TypeInformation.builder().build();
        otherSut = TypeInformation.builder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that no state leaks into the next test case
        sut = null;
        otherSut = null;
    }

    /**
     * Verifies the observable contract of {@link TypeInformation#getAttributes()} for attribute lists
     * that contain {@code null} entries. Two outcomes are considered valid:
     * <ol>
     *   <li>the {@code null} placeholder is exposed and the full size is kept, or</li>
     *   <li>the immutable materialisation (e.g. {@code ImmutableList.copyOf}) rejects the {@code null}
     *       and fails loudly with a {@link NullPointerException}.</li>
     * </ol>
     * Silently dropping the entry (size mismatch) is a defect and fails the test.
     *
     * @param target       the instance to inspect
     * @param expectedSize the number of registered entries
     */
    private static void assertAttributeReadContract(TypeInformation target, int expectedSize) {
        try {
            ImmutableList<ITypeAttribute> attributes = target.getAttributes();
            assertEquals(expectedSize, attributes.size(), "Every registered entry (including null placeholders) must be exposed.");
        } catch (NullPointerException nullRejectedByImmutableConversion) {
            // Valid alternative contract: the conversion surfaces the invalid entry instead of hiding it.
        }
    }

    /**
     * Creates a lightweight {@link ITypeAttribute} stub (dynamic proxy) with value semantics based on
     * the given name. Proxies are used instead of Mockito mocks so that thousands of instances can be
     * created cheaply in the stress test.
     *
     * @param name the logical name defining the value of the stub
     * @return a new attribute stub
     */
    private static ITypeAttribute attributeNamed(final String name) {
        InvocationHandler handler = new InvocationHandler() {

            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                switch(method.getName()) {
                    case "equals":
                        if (proxy == args[0]) {
                            return Boolean.TRUE;
                        }
                        if (args == null || args.length != 1 || !(args[0] instanceof ITypeAttribute)) {
                            return Boolean.FALSE;
                        }
                        return name.equals(ATTRIBUTE_NAMES.get(args[0]));
                    case "hashCode":
                        return name.hashCode();
                    case "toString":
                        return "Attribute[" + name + "]";
                    default:
                        return defaultValueFor(method.getReturnType());
                }
            }
        };
        ITypeAttribute attribute = (ITypeAttribute) Proxy.newProxyInstance(STUB_CLASS_LOADER, STUB_INTERFACES, handler);
        ATTRIBUTE_NAMES.put(attribute, name);
        return attribute;
    }

    /**
     * Creates a mutable attribute stub whose textual representation follows the given state holder.
     * Used to prove that no defensive copy/snapshot is taken when the attribute is registered.
     *
     * @param state the mutable state backing the stub
     * @return a new mutable attribute stub
     */
    private static ITypeAttribute mutableAttribute(final AtomicReference<String> state) {
        InvocationHandler handler = new InvocationHandler() {

            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                switch(method.getName()) {
                    case "toString":
                        return "MutableAttribute[" + state.get() + "]";
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "equals":
                        return proxy == (args == null || args.length != 1 ? null : args[0]);
                    default:
                        return defaultValueFor(method.getReturnType());
                }
            }
        };
        return (ITypeAttribute) Proxy.newProxyInstance(STUB_CLASS_LOADER, STUB_INTERFACES, handler);
    }

    /**
     * Creates an attribute stub that fails loudly (with {@link AssertionError}) whenever
     * {@code equals}, {@code hashCode} or {@code toString} is invoked.
     *
     * @param equalsCalls   counter incremented on {@code equals}
     * @param hashCodeCalls counter incremented on {@code hashCode}
     * @param toStringCalls counter incremented on {@code toString}
     * @return a new "exploding" attribute stub
     */
    private static ITypeAttribute explodingAttribute(final AtomicInteger equalsCalls, final AtomicInteger hashCodeCalls, final AtomicInteger toStringCalls) {
        InvocationHandler handler = new InvocationHandler() {

            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                switch(method.getName()) {
                    case "equals":
                        equalsCalls.incrementAndGet();
                        throw new AssertionError("equals() must not be invoked by addAttribute().");
                    case "hashCode":
                        hashCodeCalls.incrementAndGet();
                        throw new AssertionError("hashCode() must not be invoked by addAttribute().");
                    case "toString":
                        toStringCalls.incrementAndGet();
                        throw new AssertionError("toString() must not be invoked by addAttribute().");
                    default:
                        return defaultValueFor(method.getReturnType());
                }
            }
        };
        return (ITypeAttribute) Proxy.newProxyInstance(STUB_CLASS_LOADER, STUB_INTERFACES, handler);
    }

    /**
     * Provides a sensible default return value for unimplemented stub methods.
     *
     * @param returnType the declared return type of the intercepted method
     * @return the default value for primitive types, {@code null} otherwise
     */
    private static Object defaultValueFor(Class<?> returnType) {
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
        if (returnType == double.class) {
            return 0D;
        }
        return null;
    }

    @Test
    @DisplayName("addAttribute() adds a single attribute to the attribute list")
    void testAddAttribute_SingleAttribute_AddsAttributeToList() {
        // GIVEN
        assertNotNull(sut.getAttributes(), "The attribute list must never be null.");
        assertTrue(sut.getAttributes().isEmpty(), "The attribute list must be empty initially.");
        // WHEN
        sut.addAttribute(firstAttribute);
        // THEN
        ImmutableList<ITypeAttribute> attributes = sut.getAttributes();
        assertNotNull(attributes);
        assertEquals(1, attributes.size(), "Exactly one attribute should have been added.");
        assertSame(firstAttribute, attributes.get(0), "The stored attribute must be the given one.");
    }

    @Test
    @DisplayName("addAttribute() keeps the insertion order of several attributes")
    void testAddAttribute_MultipleAttributes_KeepsInsertionOrder() {
        // GIVEN
        assertNotNull(sut);
        // WHEN
        sut.addAttribute(firstAttribute);
        sut.addAttribute(secondAttribute);
        sut.addAttribute(thirdAttribute);
        // THEN
        ImmutableList<ITypeAttribute> attributes = sut.getAttributes();
        assertEquals(3, attributes.size(), "All three attributes should be present.");
        assertSame(firstAttribute, attributes.get(0), "Index 0 must hold the first added attribute.");
        assertSame(secondAttribute, attributes.get(1), "Index 1 must hold the second added attribute.");
        assertSame(thirdAttribute, attributes.get(2), "Index 2 must hold the third added attribute.");
    }

    @Test
    @DisplayName("addAttribute() does not affect another TypeInformation instance")
    void testAddAttribute_OtherInstanceRemainsUnchanged() {
        // GIVEN
        assertNotNull(sut);
        assertNotNull(otherSut);
        // WHEN
        sut.addAttribute(firstAttribute);
        // THEN
        assertEquals(1, sut.getAttributes().size());
        assertTrue(otherSut.getAttributes().isEmpty(), "Adding an attribute must not modify another TypeInformation instance.");
    }

    @Test
    @DisplayName("addAttribute() supports duplicate attributes")
    void testAddAttribute_DuplicateAttribute_IsAddedTwice() {
        // GIVEN
        assertNotNull(sut);
        // WHEN: the very same instance is registered twice
        sut.addAttribute(firstAttribute);
        sut.addAttribute(firstAttribute);
        // THEN: a plain list append keeps both entries
        List<ITypeAttribute> attributes = new ArrayList<>(sut.getAttributes());
        assertEquals(2, attributes.size(), "Duplicates are allowed and must be kept.");
        assertFalse(attributes.isEmpty());
        assertSame(firstAttribute, attributes.get(0));
        assertSame(firstAttribute, attributes.get(1));
    }

    @Test
    @DisplayName("addAttribute() only stores the given attribute (no interaction expected)")
    void testAddAttribute_NoUnexpectedInteractionWithAttribute() {
        // GIVEN
        assertNotNull(sut);
        // WHEN
        sut.addAttribute(firstAttribute);
        // THEN: the attribute is only stored, no further behaviour is triggered
        verify(firstAttribute, never()).hashCode();
        verify(firstAttribute, never()).equals(org.mockito.ArgumentMatchers.any());
        assertEquals(1, sut.getAttributes().size());
    }

    @Test
    @DisplayName("addAttribute() works with a manually created mock as well")
    void testAddAttribute_ManuallyCreatedMock_IsStored() {
        // GIVEN
        ITypeAttribute manualAttribute = mock(ITypeAttribute.class);
        assertNotNull(manualAttribute);
        // WHEN
        sut.addAttribute(manualAttribute);
        // THEN
        ImmutableList<ITypeAttribute> attributes = sut.getAttributes();
        assertEquals(1, attributes.size());
        assertSame(manualAttribute, attributes.get(0));
    }

    @Test
    @DisplayName("Baseline: a freshly built TypeInformation exposes an empty, non-null attribute list")
    void testGetAttributes_NoAttributeRegisteredYet_ReturnsEmptyList() {
        // GIVEN / WHEN: no call to addAttribute() happened at all
        ImmutableList<ITypeAttribute> attributes = sut.getAttributes();
        // THEN: getAttributes() works without a prior mutation and yields an empty list
        assertNotNull(attributes, "getAttributes() must never return null.");
        assertTrue(attributes.isEmpty(), "The attribute list must be empty initially.");
        assertEquals(0, attributes.size());
    }

    @Test
    @DisplayName("addAttribute() only mutates the attribute collection")
    void testAddAttribute_FixedValuesAndNestedTypes_RemainUnaffected() {
        // GIVEN
        ITypeFixedValue fixedValue = mock(ITypeFixedValue.class);
        ITypeInformation nestedType = mock(ITypeInformation.class);
        assertNotNull(sut);
        // WHEN: attributes are interleaved with the other mutators
        sut.addAttribute(firstAttribute);
        sut.addFixedValue(fixedValue);
        sut.addNestedType(nestedType);
        sut.addAttribute(secondAttribute);
        // THEN: the attribute collection only contains the added attributes ...
        ImmutableList<ITypeAttribute> attributes = sut.getAttributes();
        assertEquals(2, attributes.size(), "addAttribute() must not touch the other collections.");
        assertSame(firstAttribute, attributes.get(0));
        assertSame(secondAttribute, attributes.get(1));
        // ... and the sibling collections are driven by their own mutators only.
        assertEquals(1, sut.getFixedValues().size());
        assertSame(fixedValue, sut.getFixedValues().get(0));
        assertEquals(1, sut.getNestedTypes().size());
        assertSame(nestedType, sut.getNestedTypes().get(0));
    }

    @Test
    @DisplayName("addAttribute() accepts a null attribute without throwing")
    void testAddAttribute_NullAttribute_IsAcceptedAndStored() {
        // GIVEN
        assertNotNull(sut);
        // WHEN: a null attribute is supplied (the backing ArrayList permits nulls)
        assertDoesNotThrow(() -> sut.addAttribute(null), "addAttribute(null) must not fail.");
        // THEN: the internal list holds exactly one (null) entry ...
        List<ITypeAttribute> internalList = readInternalAttributeList(sut);
        assertEquals(1, internalList.size(), "The null entry must be registered.");
        assertNull(internalList.get(0), "The registered entry is the null reference itself.");
        // ... and the observable contract of getAttributes() is honoured (see helper).
        assertAttributeReadContract(sut, 1);
    }

    @Test
    @DisplayName("getAttributes() returns an unmodifiable list that cannot corrupt the internal state")
    void testGetAttributes_AfterAddAttribute_ExposedListIsUnmodifiable() {
        // GIVEN
        sut.addAttribute(firstAttribute);
        ImmutableList<ITypeAttribute> attributes = sut.getAttributes();
        // WHEN / THEN: every mutation attempt on the exposed list is rejected ...
        assertTrue(attributes instanceof ImmutableList, "getAttributes() must expose a com.google.common.collect.ImmutableList.");
        assertThrows(UnsupportedOperationException.class, () -> attributes.add(secondAttribute), "Adding through the exposed list must be rejected.");
        assertThrows(UnsupportedOperationException.class, () -> attributes.remove(0), "Removing through the exposed list must be rejected.");
        assertThrows(UnsupportedOperationException.class, () -> attributes.set(0, secondAttribute), "Setting through the exposed list must be rejected.");
        // ... and the internal state stays untouched.
        ImmutableList<ITypeAttribute> reread = sut.getAttributes();
        assertEquals(1, reread.size(), "The internal attribute list must stay unchanged.");
        assertSame(firstAttribute, reread.get(0));
    }

    @Test
    @DisplayName("Reusing one builder produces a fresh instance with an empty attribute list")
    void testAddAttribute_BuilderReuse_SecondBuiltInstanceIsEmpty() {
        // GIVEN: a single builder is used twice
        var builder = TypeInformation.builder();
        TypeInformation first = builder.build();
        // WHEN: an attribute is added to the first instance and a second one is built
        first.addAttribute(firstAttribute);
        TypeInformation second = builder.build();
        // THEN: no state leaks from the first into the second instance
        assertEquals(1, first.getAttributes().size());
        assertSame(firstAttribute, first.getAttributes().get(0));
        assertTrue(second.getAttributes().isEmpty(), "Building again from the same builder must not leak previously added attributes.");
        assertFalse(first.equals(second), "The two instances hold different attribute states.");
    }

    @Test
    @DisplayName("Identical accumulation states produce equal instances (same hash code)")
    void testEqualsHashCode_SameAttributeOnBothInstances_InstancesAreEqual() {
        // GIVEN
        TypeInformation first = TypeInformation.builder().build();
        TypeInformation second = TypeInformation.builder().build();
        // WHEN: the very same attribute instance is accumulated on both objects
        first.addAttribute(firstAttribute);
        second.addAttribute(firstAttribute);
        // THEN: the generated equals/hashCode are driven by the attribute list content
        assertEquals(first, second, "Identical attribute accumulation must yield object equality.");
        assertEquals(first.hashCode(), second.hashCode(), "Equal objects must share the hash code.");
        // Control: extending only one side breaks the equality
        second.addAttribute(secondAttribute);
        assertFalse(first.equals(second), "Different accumulation states must not be equal.");
    }

    @Test
    @DisplayName("Insertion order recorded by addAttribute participates in equality")
    void testEqualsHashCode_ValueEqualAttributesInDifferentOrder_AreNotEqual() {
        // GIVEN: two proper value objects (value based equals/hashCode)
        ITypeAttribute valueOne = attributeNamed("value-1");
        ITypeAttribute valueTwo = attributeNamed("value-2");
        assertEquals(valueOne, attributeNamed("value-1"), "Sanity check: value semantics by name.");
        assertEquals(attributeNamed("value-1").hashCode(), valueOne.hashCode());
        TypeInformation first = TypeInformation.builder().build();
        TypeInformation second = TypeInformation.builder().build();
        TypeInformation sameOrderControl = TypeInformation.builder().build();
        // WHEN: the same two elements are accumulated in a different order
        first.addAttribute(valueOne);
        first.addAttribute(valueTwo);
        second.addAttribute(valueTwo);
        second.addAttribute(valueOne);
        sameOrderControl.addAttribute(valueOne);
        sameOrderControl.addAttribute(valueTwo);
        // THEN: the order is significant ...
        assertFalse(first.equals(second), "[value-1, value-2] and [value-2, value-1] are different accumulation states.");
        // ... while an identical order still yields equality.
        assertEquals(first, sameOrderControl);
    }

    @Test
    @DisplayName("addAttribute() causes an observable state change reflected in hashCode()")
    void testHashCode_AfterAddAttribute_ReflectsTheStateChange() {
        // GIVEN
        int hashBefore = sut.hashCode();
        // WHEN
        sut.addAttribute(firstAttribute);
        int hashAfter = sut.hashCode();
        // THEN: the derived value is not stale and remains stable for repeated reads
        assertNotEquals(hashBefore, hashAfter, "The hash code must change once an attribute has been registered.");
        assertEquals(hashAfter, sut.hashCode(), "Reading the state must not change it.");
    }

    @ParameterizedTest(name = "{0} attributes are appended in exact insertion order")
    @ValueSource(ints = { 1, 2, 10, 100, 1000 })
    @DisplayName("Repeated appends scale correctly and preserve the exact insertion order")
    void testAddAttribute_LargeNumberOfAttributes_PreservesOrderAndAllElements(int amount) {
        // GIVEN
        ITypeAttribute[] attributes = new ITypeAttribute[amount];
        for (int index = 0; index < amount; index++) {
            attributes[index] = attributeNamed("attribute-" + index);
        }
        // WHEN: the attributes are appended sequentially while the backing list grows
        for (int index = 0; index < amount; index++) {
            sut.addAttribute(attributes[index]);
        }
        // THEN: nothing is lost, overwritten or reordered
        ImmutableList<ITypeAttribute> result = sut.getAttributes();
        assertEquals(amount, result.size(), "All appended attributes must be present.");
        for (int index = 0; index < amount; index++) {
            assertSame(attributes[index], result.get(index), "Element at index " + index + " must be the one that was added at that position.");
        }
    }

    @Test
    @DisplayName("Interleaving addAttribute() with the other mutators keeps three ordered collections")
    void testAddAttribute_InterleavedWithOtherMutators_EveryCollectionKeepsItsOwnOrder() {
        // GIVEN
        ITypeFixedValue fixedValueOne = mock(ITypeFixedValue.class);
        ITypeFixedValue fixedValueTwo = mock(ITypeFixedValue.class);
        ITypeInformation nestedType = mock(ITypeInformation.class);
        // WHEN
        sut.addAttribute(firstAttribute);
        sut.addFixedValue(fixedValueOne);
        sut.addNestedType(nestedType);
        sut.addAttribute(secondAttribute);
        sut.addFixedValue(fixedValueTwo);
        sut.addAttribute(thirdAttribute);
        // THEN: each collection keeps its own insertion order
        assertEquals(ImmutableList.of(firstAttribute, secondAttribute, thirdAttribute), sut.getAttributes());
        assertEquals(ImmutableList.of(fixedValueOne, fixedValueTwo), sut.getFixedValues());
        assertEquals(ImmutableList.of(nestedType), sut.getNestedTypes());
    }

    @Test
    @DisplayName("addAttribute() stores the reference - later mutations are visible (no snapshot)")
    void testAddAttribute_MutableAttribute_ReferenceIsStoredWithoutCopying() {
        // GIVEN: an attribute whose textual representation can be changed after registration
        AtomicReference<String> state = new AtomicReference<>("x");
        ITypeAttribute mutableAttribute = mutableAttribute(state);
        // WHEN
        sut.addAttribute(mutableAttribute);
        // THEN: the stored element is the very same instance ...
        ImmutableList<ITypeAttribute> attributes = sut.getAttributes();
        assertEquals(1, attributes.size());
        assertSame(mutableAttribute, attributes.get(0), "No defensive copy may be created.");
        // ... and it reflects the mutated state afterwards.
        assertEquals("MutableAttribute[x]", attributes.get(0).toString());
        state.set("y");
        assertEquals("MutableAttribute[y]", attributes.get(0).toString(), "Later mutations of the attribute must be visible through getAttributes().");
    }

    @Test
    @DisplayName("addAttribute() triggers no callback (equals/hashCode/toString) on the attribute")
    void testAddAttribute_AttributeWithFailingCallbacks_IsOnlyAppended() {
        // GIVEN: an attribute that explodes whenever Object contract methods are used
        AtomicInteger equalsCalls = new AtomicInteger();
        AtomicInteger hashCodeCalls = new AtomicInteger();
        AtomicInteger toStringCalls = new AtomicInteger();
        ITypeAttribute explodingAttribute = explodingAttribute(equalsCalls, hashCodeCalls, toStringCalls);
        // WHEN: the attribute is registered and read back
        ImmutableList<ITypeAttribute> attributes = assertDoesNotThrow(() -> {
            sut.addAttribute(explodingAttribute);
            return sut.getAttributes();
        }, "Neither addAttribute() nor getAttributes() may invoke the failing callbacks.");
        // THEN: the attribute is simply appended, no validation/comparison/logging happened
        assertEquals(1, attributes.size());
        assertSame(explodingAttribute, attributes.get(0));
        assertEquals(0, equalsCalls.get(), "equals() must never be invoked.");
        assertEquals(0, hashCodeCalls.get(), "hashCode() must never be invoked.");
        assertEquals(0, toStringCalls.get(), "toString() must never be invoked.");
    }

    @Test
    @DisplayName("Null placeholders keep their position in a mixed sequence")
    void testAddAttribute_MixedNullAndNonNullEntries_PositionsArePreserved() {
        // GIVEN
        assertNotNull(sut);
        // WHEN
        sut.addAttribute(null);
        sut.addAttribute(firstAttribute);
        sut.addAttribute(null);
        // THEN: the nulls occupy their slots instead of being filtered out
        List<ITypeAttribute> internalList = readInternalAttributeList(sut);
        assertEquals(3, internalList.size(), "All three registrations must be kept.");
        assertNull(internalList.get(0), "Index 0 is the first null placeholder.");
        assertSame(firstAttribute, internalList.get(1), "The valid entry keeps its position.");
        assertNull(internalList.get(2), "Index 2 is the second null placeholder.");
        assertAttributeReadContract(sut, 3);
    }

    @Test
    @DisplayName("Null entries participate in the order sensitive equality")
    void testEqualsHashCode_NullEntriesAreOrdinaryListElements() {
        // GIVEN
        TypeInformation first = TypeInformation.builder().build();
        TypeInformation second = TypeInformation.builder().build();
        // WHEN: the same elements are accumulated with swapped null positions
        first.addAttribute(null);
        first.addAttribute(firstAttribute);
        second.addAttribute(firstAttribute);
        second.addAttribute(null);
        // THEN: [null, attr] and [attr, null] are different states - nulls are not normalised away
        assertFalse(first.equals(second), "Null placeholders must be treated as ordinary list elements in equals().");
    }

    @Test
    @DisplayName("Reads always reflect the current state produced by addAttribute() (no caching)")
    void testGetAttributes_ReadsAlwaysReflectTheCurrentState() {
        // GIVEN: the initial read
        assertTrue(sut.getAttributes().isEmpty(), "Before any mutation the list must be empty.");
        // WHEN: one attribute is added and the state is read again
        sut.addAttribute(firstAttribute);
        ImmutableList<ITypeAttribute> afterFirstAddition = sut.getAttributes();
        // THEN: no stale/cached result is returned
        assertEquals(1, afterFirstAddition.size());
        assertSame(firstAttribute, afterFirstAddition.get(0));
        // WHEN: a further attribute is added
        sut.addAttribute(secondAttribute);
        // THEN: the read reflects the newest state
        assertEquals(2, sut.getAttributes().size());
    }

    @Test
    @DisplayName("Repeated retrieval is stable and idempotent")
    void testGetAttributes_RepeatedReads_AreStableAndIdempotent() {
        // GIVEN
        sut.addAttribute(firstAttribute);
        // WHEN: the attributes are read several times consecutively
        ImmutableList<ITypeAttribute> firstRead = sut.getAttributes();
        ImmutableList<ITypeAttribute> secondRead = sut.getAttributes();
        ImmutableList<ITypeAttribute> thirdRead = sut.getAttributes();
        // THEN: all reads deliver the same size and content, reading consumes nothing
        assertEquals(firstRead.size(), secondRead.size());
        assertEquals(firstRead, secondRead);
        assertEquals(secondRead, thirdRead);
        assertSame(firstAttribute, thirdRead.get(0));
        assertEquals(1, sut.getAttributes().size(), "Reading must not alter the stored state.");
    }

    @Test
    @DisplayName("A stored null either survives the immutable conversion or fails loudly")
    void testGetAttributes_NullAttribute_PropagationThroughImmutableConversion() {
        // CASE 1: a lone null entry
        TypeInformation singleNull = TypeInformation.builder().build();
        assertDoesNotThrow(() -> singleNull.addAttribute(null), "addAttribute() itself must never throw for a null argument.");
        assertEquals(1, readInternalAttributeList(singleNull).size(), "The null entry is registered in the internal list.");
        assertAttributeReadContract(singleNull, 1);
        // CASE 2: a null entry between two valid attributes
        TypeInformation mixed = TypeInformation.builder().build();
        mixed.addAttribute(firstAttribute);
        mixed.addAttribute(null);
        mixed.addAttribute(secondAttribute);
        // The failure (if any) originates from the immutable materialisation, not from the append:
        assertEquals(3, readInternalAttributeList(mixed).size(), "All three entries are stored, therefore the append succeeded.");
        assertNull(readInternalAttributeList(mixed).get(1));
        assertSame(firstAttribute, readInternalAttributeList(mixed).get(0));
        assertSame(secondAttribute, readInternalAttributeList(mixed).get(2));
        assertAttributeReadContract(mixed, 3);
    }

    /**
     * Reads the internal backing list of attributes via reflection. This is the only reliable way to
     * distinguish the behaviour of {@code addAttribute()} (the append) from the behaviour of
     * {@code getAttributes()} (the immutable materialisation).
     *
     * @param target the instance whose internal list should be inspected
     * @return the live internal attribute list
     */
    @SuppressWarnings("unchecked")
    private static List<ITypeAttribute> readInternalAttributeList(TypeInformation target) {
        try {
            Field attributeListField = TypeInformation.class.getDeclaredField("attributeList");
            attributeListField.setAccessible(true);
            return (List<ITypeAttribute>) attributeListField.get(target);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            throw new IllegalStateException("Unable to inspect the internal attribute list.", ex);
        }
    }
}
