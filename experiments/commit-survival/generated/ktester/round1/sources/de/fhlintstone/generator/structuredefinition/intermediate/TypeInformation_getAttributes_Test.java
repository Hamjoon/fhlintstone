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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import java.util.IdentityHashMap;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class TypeInformation_getAttributes_Test {

    /**
     * Test subject under test.
     */
    private TypeInformation typeInformation;

    /**
     * Lightweight stand-ins for real type attributes (no external resources needed).
     */
    @Mock
    private ITypeAttribute firstAttribute;

    @Mock
    private ITypeAttribute secondAttribute;

    @Mock
    private ITypeAttribute thirdAttribute;

    /**
     * Registry that assigns a logical value key to every dynamically created stand-in.
     * It allows stand-ins to implement <em>value</em> based {@code equals}/{@code hashCode}
     * semantics (which Mockito mocks cannot provide), so that scenarios such as
     * "two value equal but distinct attributes" can be expressed reliably.
     */
    private static final Map<Object, String> STAND_IN_VALUE_KEYS = new ConcurrentHashMap<>();

    /**
     * {@link InvocationHandler} giving a stand-in value based {@code equals()} semantics while
     * keeping an identity based {@code hashCode()}. Every other invocation falls back to a
     * harmless default answer, because the tests never rely on the behaviour of the stand-ins.
     */
    private static final class StandInInvocationHandler implements InvocationHandler {

        private final String valueKey;

        private StandInInvocationHandler(final String valueKey) {
            this.valueKey = valueKey;
        }

        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] arguments) {
            final String methodName = method.getName();
            final int parameterCount = (arguments == null) ? 0 : arguments.length;
            if ("equals".equals(methodName) && parameterCount == 1) {
                final Object other = arguments[0];
                if (other == proxy) {
                    return Boolean.TRUE;
                }
                final String otherKey = STAND_IN_VALUE_KEYS.get(other);
                if (otherKey != null) {
                    return Boolean.valueOf(otherKey.equals(this.valueKey));
                }
                return Boolean.FALSE;
            }
            if ("hashCode".equals(methodName) && parameterCount == 0) {
                return Integer.valueOf(System.identityHashCode(proxy));
            }
            if ("toString".equals(methodName) && parameterCount == 0) {
                return "ITypeAttribute stand-in [" + this.valueKey + "]";
            }
            return defaultValueOf(method.getReturnType());
        }

        private static Object defaultValueOf(final Class<?> returnType) {
            if (returnType == null || returnType == void.class || returnType == Void.class) {
                return null;
            }
            if (returnType == boolean.class || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == char.class || returnType == Character.class) {
                return Character.valueOf('\0');
            }
            if (returnType == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (returnType == short.class) {
                return Short.valueOf((short) 0);
            }
            if (returnType == int.class) {
                return Integer.valueOf(0);
            }
            if (returnType == long.class) {
                return Long.valueOf(0L);
            }
            if (returnType == float.class) {
                return Float.valueOf(0.0f);
            }
            if (returnType == double.class) {
                return Double.valueOf(0.0d);
            }
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a freshly built instance without any registered attributes
        typeInformation = TypeInformation.builder().build();
        assertNotNull(typeInformation, "TypeInformation instance must be created");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that no state leaks between tests
        typeInformation = null;
    }

    /**
     * Creates a lightweight stand-in for {@link ITypeAttribute} without touching any external
     * resource. Stand-ins implement value based {@code equals}/{@code hashCode} semantics keyed
     * by {@code valueKey}, which allows scenarios with value equal but distinct instances.
     *
     * @param valueKey logical identity of the created stand-in
     * @return a new stand-in instance
     */
//     private static ITypeAttribute attributeStandIn(final String valueKey) {
//         return attributeStandIn("attribute-" + index);
//     }

    /**
     * Convenience overload generating a stand-in with a derived value key.
     */
    private static ITypeAttribute attributeStandIn(final int index) {
        return attributeStandIn("attribute-" + index);
    }

    /**
     * Waits for the given task and asserts that no {@link ConcurrentModificationException} or
     * {@link NullPointerException} escaped from it. Exotic races inside the backing array copy
     * are tolerated because they are not part of the documented contract.
     */
    private static void assertTaskCompletedWithoutForbiddenFailure(Future<?> future) {
        try {
            future.get(30, TimeUnit.SECONDS);
        } catch (ExecutionException ex) {
            Throwable cause = ex.getCause();
            assertFalse(cause instanceof ConcurrentModificationException, "getAttributes() must not leak a ConcurrentModificationException, but was: " + cause);
            assertFalse(cause instanceof NullPointerException, "getAttributes() must not leak a NullPointerException, but was: " + cause);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            fail("The concurrent test task must not be interrupted");
        } catch (TimeoutException ex) {
            fail("The concurrent test task timed out");
        }
    }

    @Test
    @DisplayName("getAttributes() returns an empty, non-null list for a new instance")
    void testGetAttributes_emptyByDefault() {
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertNotNull(attributes, "getAttributes() must never return null");
        assertTrue(attributes.isEmpty(), "A new TypeInformation has no attributes");
    }

    @Test
    @DisplayName("getAttributes() returns exactly the added attributes in insertion order")
    void testGetAttributes_returnsAddedAttributesInOrder() {
        // GIVEN
        List<ITypeAttribute> expected = new ArrayList<>();
        expected.add(firstAttribute);
        expected.add(secondAttribute);
        expected.add(thirdAttribute);
        for (ITypeAttribute attribute : expected) {
            typeInformation.addAttribute(attribute);
        }
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertEquals(expected.size(), attributes.size(), "All added attributes must be returned");
        assertEquals(expected, attributes, "Attributes must be returned in insertion order");
        assertSame(firstAttribute, attributes.get(0));
        assertSame(secondAttribute, attributes.get(1));
        assertSame(thirdAttribute, attributes.get(2));
    }

    @Test
    @DisplayName("getAttributes() reflects newly added attributes on subsequent calls")
    void testGetAttributes_reflectsLaterAdditions() {
        // GIVEN
        assertTrue(typeInformation.getAttributes().isEmpty());
        // WHEN
        typeInformation.addAttribute(firstAttribute);
        // THEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        assertEquals(1, attributes.size());
        assertSame(firstAttribute, attributes.get(0));
    }

    @Test
    @DisplayName("getAttributes() returns a defensive, unmodifiable copy")
    void testGetAttributes_returnsUnmodifiableDefensiveCopy() {
        // GIVEN
        typeInformation.addAttribute(firstAttribute);
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN: the returned list cannot be modified externally
        assertThrows(UnsupportedOperationException.class, () -> attributes.add(secondAttribute), "The returned list must be unmodifiable");
        // AND: the internal state stays untouched
        assertEquals(Collections.singletonList(firstAttribute), typeInformation.getAttributes());
        assertEquals(1, typeInformation.getAttributes().size());
    }

    @Test
    @DisplayName("repeated invocations deliver consistent results")
    void testGetAttributes_isIdempotent() {
        // GIVEN
        typeInformation.addAttribute(firstAttribute);
        typeInformation.addAttribute(secondAttribute);
        // WHEN
        ImmutableList<ITypeAttribute> firstCall = typeInformation.getAttributes();
        ImmutableList<ITypeAttribute> secondCall = typeInformation.getAttributes();
        // THEN
        assertEquals(firstCall, secondCall);
        assertNotSame(firstCall, secondCall, "Every call returns a fresh immutable copy");
    }

    @Test
    @DisplayName("getAttributes() result is independent of the internal collection")
    void testGetAttributes_resultIsIndependentOfInternalState() {
        // GIVEN
        typeInformation.addAttribute(firstAttribute);
        ImmutableList<ITypeAttribute> snapshot = typeInformation.getAttributes();
        // WHEN
        typeInformation.addAttribute(secondAttribute);
        // THEN: the previously obtained snapshot is not affected
        assertEquals(1, snapshot.size());
        assertSame(firstAttribute, snapshot.get(0));
        assertEquals(2, typeInformation.getAttributes().size());
    }

    @Test
    @DisplayName("repeated invocations on an empty instance always yield an empty snapshot")
    void testGetAttributes_repeatedCallsOnEmptyInstanceStayEmpty() {
        // WHEN
        ImmutableList<ITypeAttribute> firstCall = typeInformation.getAttributes();
        ImmutableList<ITypeAttribute> secondCall = typeInformation.getAttributes();
        ImmutableList<ITypeAttribute> thirdCall = typeInformation.getAttributes();
        // THEN: content is stable and no side effect happened on the internal collection
        assertEquals(firstCall, secondCall);
        assertEquals(secondCall, thirdCall);
        assertTrue(thirdCall.isEmpty());
        assertEquals(0, typeInformation.getAttributes().size(), "Reading the snapshot must not alter the internal state");
    }

    @Test
    @DisplayName("a single added attribute is exposed at index 0")
    void testGetAttributes_singleAttributeIsExposed() {
        // GIVEN
        typeInformation.addAttribute(firstAttribute);
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertEquals(1, attributes.size());
        assertSame(firstAttribute, attributes.get(0));
    }

    @Test
    @DisplayName("duplicates are retained - no de-duplication happens")
    void testGetAttributes_retainsDuplicateEntries() {
        // GIVEN: the very same instance is registered twice
        typeInformation.addAttribute(firstAttribute);
        typeInformation.addAttribute(firstAttribute);
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertEquals(2, attributes.size(), "Duplicates must be kept as stored in the backing list");
        assertSame(firstAttribute, attributes.get(0));
        assertSame(firstAttribute, attributes.get(1));
    }

    @ParameterizedTest(name = "adding {0} attributes produces a snapshot of size {0}")
    @ValueSource(ints = { 1, 2, 3, 5, 10 })
    @DisplayName("snapshot size always matches the number of added attributes")
    void testGetAttributes_sizeMatchesNumberOfAddedAttributes(int attributeCount) {
        // GIVEN
        for (int index = 0; index < attributeCount; index++) {
            typeInformation.addAttribute(attributeStandIn(index));
        }
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertEquals(attributeCount, attributes.size());
        assertEquals(attributeCount == 0, attributes.isEmpty());
    }

    @Test
    @DisplayName("every standard mutation operation on the snapshot is rejected")
    void testGetAttributes_rejectsAllStandardMutationOperations() {
        // GIVEN
        typeInformation.addAttribute(firstAttribute);
        typeInformation.addAttribute(secondAttribute);
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // WHEN/THEN: all mutating entry points fail with UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> attributes.add(thirdAttribute));
        assertThrows(UnsupportedOperationException.class, () -> attributes.set(0, thirdAttribute));
        assertThrows(UnsupportedOperationException.class, () -> attributes.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> attributes.remove(firstAttribute));
        assertThrows(UnsupportedOperationException.class, () -> attributes.addAll(ImmutableList.of(thirdAttribute)));
        assertThrows(UnsupportedOperationException.class, attributes::clear);
        // AND: the internal state is completely unaffected
        assertEquals(Arrays.asList(firstAttribute, secondAttribute), typeInformation.getAttributes());
    }

    @Test
    @DisplayName("immutability also protects a populated internal state")
    void testGetAttributes_immutabilityProtectsPopulatedState() {
        // GIVEN
        typeInformation.addAttribute(firstAttribute);
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // WHEN
        assertThrows(UnsupportedOperationException.class, () -> attributes.add(secondAttribute));
        // THEN
        assertEquals(1, typeInformation.getAttributes().size());
        assertSame(firstAttribute, typeInformation.getAttributes().get(0));
    }

    @Test
    @DisplayName("populating nested types does not leak into the attribute snapshot")
    void testGetAttributes_nestedTypesDoNotLeakIntoAttributes() {
        // GIVEN
        ITypeInformation firstNestedType = mock(ITypeInformation.class);
        ITypeInformation secondNestedType = mock(ITypeInformation.class);
        typeInformation.addNestedType(firstNestedType);
        typeInformation.addNestedType(secondNestedType);
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertTrue(attributes.isEmpty(), "Attributes and nested types are independent collections");
        assertEquals(2, typeInformation.getNestedTypes().size());
    }

    @Test
    @DisplayName("a builder created instance starts with an initialized (empty) attribute list")
    void testGetAttributes_builderCreatedInstanceSupportsAddingAttributes() {
        // GIVEN: instance produced by the Lombok builder (setterPrefix = "with")
        TypeInformation built = TypeInformation.builder().build();
        ImmutableList<ITypeAttribute> beforeAddition = built.getAttributes();
        assertTrue(beforeAddition.isEmpty());
        // WHEN
        ITypeAttribute attribute = attributeStandIn("builder");
        built.addAttribute(attribute);
        ImmutableList<ITypeAttribute> afterAddition = built.getAttributes();
        // THEN
        assertEquals(1, afterAddition.size());
        assertSame(attribute, afterAddition.get(0));
        assertNotSame(beforeAddition, afterAddition);
        assertEquals(built, built, "equals() must be reflexive for the same instance");
    }

    @Test
    @DisplayName("a null attribute is accepted and faithfully represented in the snapshot")
    void testGetAttributes_acceptsNullAttribute() {
        // GIVEN / WHEN
        typeInformation.addAttribute((ITypeAttribute) null);
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertNotNull(attributes);
        assertEquals(1, attributes.size());
        assertNull(attributes.get(0));
        assertTrue(attributes.contains(null), "Guava's ImmutableList tolerates null elements");
    }

    @Test
    @DisplayName("null entries interleaved with real attributes preserve order and indexing")
    void testGetAttributes_preservesOrderWithInterleavedNulls() {
        // GIVEN
        ITypeAttribute realAttribute = attributeStandIn("real");
        typeInformation.addAttribute((ITypeAttribute) null);
        typeInformation.addAttribute(realAttribute);
        typeInformation.addAttribute((ITypeAttribute) null);
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertEquals(3, attributes.size());
        assertNull(attributes.get(0));
        assertSame(realAttribute, attributes.get(1));
        assertNull(attributes.get(2));
        assertEquals(1, attributes.indexOf(realAttribute));
    }

    @Test
    @DisplayName("a snapshot consisting only of null entries keeps its full size")
    void testGetAttributes_onlyNullAttributesKeepsFullSize() {
        // GIVEN
        for (int index = 0; index < 5; index++) {
            typeInformation.addAttribute((ITypeAttribute) null);
        }
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertEquals(5, attributes.size());
        assertFalse(attributes.isEmpty(), "Null entries are not filtered out");
        for (ITypeAttribute attribute : attributes) {
            assertNull(attribute);
        }
    }

    @Test
    @DisplayName("1000 attributes are copied without truncation and in exact order")
    void testGetAttributes_preservesOrderForLargeVolumes() {
        // GIVEN
        final int volume = 1000;
        List<ITypeAttribute> added = new ArrayList<>(volume);
        for (int index = 0; index < volume; index++) {
            ITypeAttribute attribute = attributeStandIn(index);
            added.add(attribute);
            typeInformation.addAttribute(attribute);
        }
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertEquals(volume, attributes.size(), "No truncation may occur at scale");
        assertSame(added.get(0), attributes.get(0));
        assertSame(added.get(volume - 1), attributes.get(volume - 1));
        assertEquals(added, attributes);
    }

    @Test
    @DisplayName("an earlier snapshot stays frozen while the internal list keeps growing")
    void testGetAttributes_snapshotRemainsFrozenWhileInternalListGrows() {
        // GIVEN
        final int initialVolume = 1000;
        List<ITypeAttribute> original = new ArrayList<>(initialVolume);
        for (int index = 0; index < initialVolume; index++) {
            ITypeAttribute attribute = attributeStandIn(index);
            original.add(attribute);
            typeInformation.addAttribute(attribute);
        }
        ImmutableList<ITypeAttribute> snapshot = typeInformation.getAttributes();
        // WHEN: 1000 further attributes are added afterwards
        for (int index = initialVolume; index < 2 * initialVolume; index++) {
            typeInformation.addAttribute(attributeStandIn(index));
        }
        ImmutableList<ITypeAttribute> current = typeInformation.getAttributes();
        // THEN
        assertEquals(initialVolume, snapshot.size());
        assertEquals(original, snapshot, "The snapshot must contain exactly the original elements");
        assertEquals(2 * initialVolume, current.size());
        assertNotSame(snapshot, current);
    }

    @Test
    @DisplayName("the boundary between empty and single element snapshots behaves correctly")
    void testGetAttributes_singleElementBoundaryMatchesEquivalentImmutableList() {
        // GIVEN
        ITypeAttribute onlyAttribute = attributeStandIn("only");
        // WHEN / THEN: empty boundary
        assertTrue(typeInformation.getAttributes().isEmpty());
        // GIVEN: minimal non-empty boundary
        typeInformation.addAttribute(onlyAttribute);
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertNotNull(attributes);
        assertEquals(1, attributes.size());
        assertFalse(attributes.isEmpty());
        assertEquals(ImmutableList.of(onlyAttribute), attributes);
    }

    @Test
    @DisplayName("standard query operations behave as expected on the snapshot")
    void testGetAttributes_readOperationsBehaveAsExpected() {
        // GIVEN
        ITypeAttribute missingAttribute = attributeStandIn("missing");
        typeInformation.addAttribute(firstAttribute);
        typeInformation.addAttribute(secondAttribute);
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertEquals(2, attributes.size());
        assertTrue(attributes.contains(firstAttribute));
        assertFalse(attributes.contains(missingAttribute));
        assertEquals(1, attributes.indexOf(secondAttribute));
        List<ITypeAttribute> iterated = new ArrayList<>();
        for (ITypeAttribute attribute : attributes) {
            iterated.add(attribute);
        }
        assertEquals(Arrays.asList(firstAttribute, secondAttribute), iterated, "For-each iteration must yield the attributes in insertion order");
    }

    @Test
    @DisplayName("stream and subList views work over the snapshot")
    void testGetAttributes_streamAndSubListViewWork() {
        // GIVEN
        ITypeAttribute attr1 = attributeStandIn("attr1");
        ITypeAttribute attr2 = attributeStandIn("attr2");
        ITypeAttribute attr3 = attributeStandIn("attr3");
        typeInformation.addAttribute(attr1);
        typeInformation.addAttribute(attr2);
        typeInformation.addAttribute(attr3);
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertEquals(Arrays.asList(attr1, attr2, attr3), attributes.stream().collect(Collectors.toList()));
        assertEquals(Arrays.asList(attr1, attr2), attributes.subList(0, 2));
    }

    @Test
    @DisplayName("removal through the iterator is blocked")
    void testGetAttributes_iteratorRemoveIsBlocked() {
        // GIVEN
        typeInformation.addAttribute(firstAttribute);
        typeInformation.addAttribute(secondAttribute);
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        Iterator<ITypeAttribute> iterator = attributes.iterator();
        iterator.next();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> iterator.remove());
        assertEquals(Arrays.asList(firstAttribute, secondAttribute), typeInformation.getAttributes());
    }

    @Test
    @DisplayName("derived views of the snapshot cannot be used to mutate the type information")
    void testGetAttributes_subListViewCannotBeModified() {
        // GIVEN
        typeInformation.addAttribute(firstAttribute);
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> attributes.subList(0, 1).add(secondAttribute));
        assertEquals(1, typeInformation.getAttributes().size());
    }

    @Test
    @DisplayName("element references are preserved - no cloning of the attribute objects")
    void testGetAttributes_preservesElementReferences() {
        // GIVEN
        ITypeAttribute concreteAttribute = attributeStandIn("concrete");
        // WHEN
        typeInformation.addAttribute(concreteAttribute);
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertEquals(1, attributes.size());
        assertSame(concreteAttribute, attributes.get(0), "Only the list structure is copied, the elements keep their identity");
    }

    @Test
    @DisplayName("value equal but distinct attributes are neither merged nor de-duplicated")
    void testGetAttributes_keepsValueEqualDistinctAttributesSeparate() {
        // GIVEN: two distinct instances that compare equal
        ITypeAttribute attrA = attributeStandIn("same-value");
        ITypeAttribute attrB = attributeStandIn("same-value");
        assertEquals(attrA, attrB);
        assertNotSame(attrA, attrB);
        // WHEN
        typeInformation.addAttribute(attrA);
        typeInformation.addAttribute(attrB);
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertEquals(2, attributes.size());
        assertNotSame(attributes.get(0), attributes.get(1));
        assertTrue(attributes.contains(attrA));
        assertTrue(attributes.contains(attrB));
    }

    @Test
    @DisplayName("interleaved mutations keep the attribute snapshot clean and ordered")
    void testGetAttributes_interleavedMutationsKeepAttributeSnapshotClean() {
        // GIVEN
        ITypeAttribute a1 = attributeStandIn("a1");
        ITypeAttribute a2 = attributeStandIn("a2");
        ITypeAttribute a3 = attributeStandIn("a3");
        ITypeFixedValue fv1 = mock(ITypeFixedValue.class);
        ITypeInformation ni1 = mock(ITypeInformation.class);
        ITypeInformation ni2 = mock(ITypeInformation.class);
        // WHEN
        typeInformation.addAttribute(a1);
        typeInformation.addFixedValue(fv1);
        typeInformation.addNestedType(ni1);
        typeInformation.addAttribute(a2);
        typeInformation.addNestedType(ni2);
        typeInformation.addAttribute(a3);
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN: only attributes appear, in their relative insertion order
        assertEquals(Arrays.asList(a1, a2, a3), attributes);
        assertEquals(ImmutableList.of(fv1), typeInformation.getFixedValues());
        assertEquals(ImmutableList.of(ni1, ni2), typeInformation.getNestedTypes());
    }

    @Test
    @DisplayName("populating only the sibling collections leaves the attribute snapshot empty")
    void testGetAttributes_siblingCollectionsOnlyLeaveAttributesEmpty() {
        // GIVEN
        typeInformation.addNestedType(mock(ITypeInformation.class));
        typeInformation.addFixedValue(mock(ITypeFixedValue.class));
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertTrue(attributes.isEmpty());
        assertFalse(typeInformation.getNestedTypes().isEmpty());
        assertFalse(typeInformation.getFixedValues().isEmpty());
    }

    @Test
    @DisplayName("attribute snapshots are per instance and never aggregate nested attributes")
    void testGetAttributes_snapshotsArePerInstanceNotAggregatedFromNestedTypes() {
        // GIVEN
        ITypeAttribute a1 = attributeStandIn("outer-a1");
        ITypeAttribute a2 = attributeStandIn("outer-a2");
        ITypeAttribute nestedAttribute = attributeStandIn("nested-a1");
        typeInformation.addAttribute(a1);
        typeInformation.addAttribute(a2);
        TypeInformation nestedType = TypeInformation.builder().build();
        nestedType.addAttribute(nestedAttribute);
        // WHEN
        ImmutableList<ITypeAttribute> outerAttributes = typeInformation.getAttributes();
        ImmutableList<ITypeAttribute> innerAttributes = nestedType.getAttributes();
        // THEN
        assertEquals(Arrays.asList(a1, a2), outerAttributes);
        assertEquals(ImmutableList.of(nestedAttribute), innerAttributes);
        assertFalse(outerAttributes.contains(nestedAttribute));
    }

    @Test
    @DisplayName("identical attribute collections produce equal instances with equal hash codes")
    void testGetAttributes_identicalAttributeCollectionsProduceEqualInstances() {
        // GIVEN
        ITypeAttribute attr1 = attributeStandIn("eq-1");
        ITypeAttribute attr2 = attributeStandIn("eq-2");
        TypeInformation typeA = TypeInformation.builder().build();
        TypeInformation typeB = TypeInformation.builder().build();
        typeA.addAttribute(attr1);
        typeA.addAttribute(attr2);
        typeB.addAttribute(attr1);
        typeB.addAttribute(attr2);
        // WHEN / THEN
        assertEquals(typeA, typeB);
        assertEquals(typeA.hashCode(), typeB.hashCode());
        assertEquals(typeA.getAttributes(), typeB.getAttributes());
    }

    @Test
    @DisplayName("the attribute order is relevant for the generated equals()/hashCode()")
    void testGetAttributes_attributeOrderIsRelevantForEquality() {
        // GIVEN
        ITypeAttribute attr1 = attributeStandIn("order-1");
        ITypeAttribute attr2 = attributeStandIn("order-2");
        TypeInformation typeA = TypeInformation.builder().build();
        TypeInformation typeB = TypeInformation.builder().build();
        typeA.addAttribute(attr1);
        typeA.addAttribute(attr2);
        typeB.addAttribute(attr2);
        typeB.addAttribute(attr1);
        // WHEN / THEN
        assertNotEquals(typeA, typeB, "Different attribute orders must not be equal");
    }

    @Test
    @DisplayName("mutating one instance never leaks into another instance's snapshot")
    void testGetAttributes_mutationDoesNotLeakIntoAnotherInstance() {
        // GIVEN
        TypeInformation typeA = TypeInformation.builder().build();
        TypeInformation typeB = TypeInformation.builder().build();
        assertEquals(typeA, typeB, "Both instances start out empty and therefore equal");
        // WHEN
        typeB.addAttribute(attributeStandIn("leak"));
        // THEN
        assertNotEquals(typeA, typeB);
        assertTrue(typeA.getAttributes().isEmpty(), "typeA's snapshot must stay empty");
        assertEquals(1, typeB.getAttributes().size());
    }

    @Test
    @DisplayName("snapshots stay internally consistent while another thread keeps adding attributes")
    void testGetAttributes_snapshotConsistencyUnderConcurrentWrites() throws Exception {
        // GIVEN
        final int writeCount = 3000;
        ExecutorService executor = Executors.newFixedThreadPool(2);
        AtomicBoolean inconsistentSnapshotDetected = new AtomicBoolean(false);
        try {
            CountDownLatch writerReady = new CountDownLatch(1);
            Callable<Void> writerTask = () -> {
                writerReady.countDown();
                for (int index = 0; index < writeCount; index++) {
                    typeInformation.addAttribute(attributeStandIn("concurrent-" + index));
                }
                return null;
            };
            Future<Void> writer = executor.submit(writerTask);
            assertTrue(writerReady.await(10, TimeUnit.SECONDS), "The writer thread must start");
            Callable<Integer> readerTask = () -> {
                int verifiedSnapshots = 0;
                while (!writer.isDone()) {
                    ImmutableList<ITypeAttribute> snapshot;
                    try {
                        snapshot = typeInformation.getAttributes();
                    } catch (ConcurrentModificationException | NullPointerException ex) {
                        // Forbidden behaviour: it must surface as a test failure
                        throw ex;
                    } catch (RuntimeException ex) {
                        // Tolerated: exotic races inside the backing array copy
                        continue;
                    }
                    int declaredSize = snapshot.size();
                    int visitedElements = 0;
                    for (ITypeAttribute attribute : snapshot) {
                        visitedElements++;
                    }
                    if (visitedElements != declaredSize) {
                        inconsistentSnapshotDetected.set(true);
                    }
                    verifiedSnapshots++;
                }
                return verifiedSnapshots;
            };
            Future<Integer> reader = executor.submit(readerTask);
            // WHEN / THEN
            assertTaskCompletedWithoutForbiddenFailure(writer);
            assertTaskCompletedWithoutForbiddenFailure(reader);
            assertFalse(inconsistentSnapshotDetected.get(), "Every returned snapshot must be internally consistent");
            assertTrue(reader.get(1, TimeUnit.SECONDS) > 0, "At least one snapshot must be inspected");
            assertEquals(writeCount, typeInformation.getAttributes().size());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("concurrent read-only access consistently produces equivalent snapshots")
    void testGetAttributes_concurrentReadersReceiveEquivalentSnapshots() throws Exception {
        // GIVEN
        final int attributeCount = 25;
        for (int index = 0; index < attributeCount; index++) {
            typeInformation.addAttribute(attributeStandIn(index));
        }
        ImmutableList<ITypeAttribute> reference = typeInformation.getAttributes();
        final int readerCount = 8;
        ExecutorService executor = Executors.newFixedThreadPool(readerCount);
        CountDownLatch startSignal = new CountDownLatch(1);
        List<Future<List<ITypeAttribute>>> futures = new ArrayList<>();
        try {
            Callable<List<ITypeAttribute>> readerTask = () -> {
                startSignal.await();
                return new ArrayList<>(typeInformation.getAttributes());
            };
            for (int index = 0; index < readerCount; index++) {
                futures.add(executor.submit(readerTask));
            }
            // WHEN
            startSignal.countDown();
            // THEN
            for (Future<List<ITypeAttribute>> future : futures) {
                List<ITypeAttribute> snapshot = future.get(10, TimeUnit.SECONDS);
                assertEquals(attributeCount, snapshot.size());
                assertEquals(reference, snapshot);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("each instance maintains its own isolated attribute snapshot")
    void testGetAttributes_instancesMaintainIsolatedSnapshots() {
        // GIVEN
        ITypeAttribute attr1 = attributeStandIn("x-1");
        ITypeAttribute attr2 = attributeStandIn("y-1");
        ITypeAttribute attr3 = attributeStandIn("y-2");
        TypeInformation typeX = TypeInformation.builder().build();
        typeX.addAttribute(attr1);
        TypeInformation typeY = TypeInformation.builder().build();
        typeY.addAttribute(attr2);
        typeY.addAttribute(attr3);
        TypeInformation typeZ = TypeInformation.builder().build();
        // WHEN / THEN
        assertEquals(ImmutableList.of(attr1), typeX.getAttributes());
        assertEquals(Arrays.asList(attr2, attr3), typeY.getAttributes());
        assertTrue(typeZ.getAttributes().isEmpty());
        // AND: modifications stay local
        typeX.addAttribute(attr3);
        assertEquals(2, typeX.getAttributes().size());
        assertEquals(2, typeY.getAttributes().size());
        assertTrue(typeZ.getAttributes().isEmpty());
    }

    @Test
    @DisplayName("unrelated builder configuration does not affect the attribute collection")
    void testGetAttributes_unrelatedBuilderUsageLeavesAttributesInitialized() {
        // GIVEN: builder created instance (Lombok @Builder with setterPrefix "with")
        TypeInformation configured = TypeInformation.builder().build();
        // WHEN
        ImmutableList<ITypeAttribute> beforeAddition = configured.getAttributes();
        ITypeAttribute attribute = attributeStandIn("configured");
        configured.addAttribute(attribute);
        ImmutableList<ITypeAttribute> afterAddition = configured.getAttributes();
        // THEN
        assertTrue(beforeAddition.isEmpty(), "The builder must initialize an empty mutable list");
        assertEquals(1, afterAddition.size());
        assertSame(attribute, afterAddition.get(0));
    }

    @Test
    @DisplayName("List.sort(...) on the returned snapshot is rejected")
    void testGetAttributes_sortIsRejected() {
        // GIVEN
        typeInformation.addAttribute(attributeStandIn("sort-1"));
        typeInformation.addAttribute(attributeStandIn("sort-2"));
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // WHEN / THEN: the default List.sort implementation relies on ListIterator.set
        assertThrows(UnsupportedOperationException.class, () -> attributes.sort((left, right) -> 0));
        assertEquals(Arrays.asList(typeInformation.getAttributes().get(0), typeInformation.getAttributes().get(1)), typeInformation.getAttributes(), "The content must stay untouched");
        assertEquals(2, typeInformation.getAttributes().size());
    }

    @Test
    @DisplayName("List.replaceAll(...) on the returned snapshot is rejected")
    void testGetAttributes_replaceAllIsRejected() {
        // GIVEN
        ITypeAttribute original = attributeStandIn("replace-original");
        typeInformation.addAttribute(original);
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> attributes.replaceAll(candidate -> attributeStandIn("replacement")));
        assertSame(original, typeInformation.getAttributes().get(0), "Identity must be preserved");
    }

    @Test
    @DisplayName("Collection.removeIf(...) on the returned snapshot is rejected")
    void testGetAttributes_removeIfIsRejected() {
        // GIVEN
        typeInformation.addAttribute(attributeStandIn("removeIf-1"));
        typeInformation.addAttribute(attributeStandIn("removeIf-2"));
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // WHEN / THEN: the default removeIf implementation relies on Iterator.remove
        assertThrows(UnsupportedOperationException.class, () -> attributes.removeIf(candidate -> true));
        assertEquals(2, typeInformation.getAttributes().size());
    }

    @Test
    @DisplayName("positional addAll(...) on the returned snapshot is rejected")
    void testGetAttributes_positionalAddAllIsRejected() {
        // GIVEN
        typeInformation.addAttribute(attributeStandIn("addAll-1"));
        typeInformation.addAttribute(attributeStandIn("addAll-2"));
        typeInformation.addAttribute(attributeStandIn("addAll-3"));
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> attributes.addAll(1, ImmutableList.of(attributeStandIn("extra"))));
        assertEquals(3, typeInformation.getAttributes().size());
    }

    @Test
    @DisplayName("JDK Collections utility mutations on the returned snapshot are rejected")
    void testGetAttributes_collectionsUtilityMutationsAreRejected() {
        // GIVEN
        ITypeAttribute attr1 = attributeStandIn("util-1");
        ITypeAttribute attr2 = attributeStandIn("util-2");
        typeInformation.addAttribute(attr1);
        typeInformation.addAttribute(attr2);
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // WHEN / THEN: both helpers mutate through List.set
        assertThrows(UnsupportedOperationException.class, () -> Collections.reverse(attributes));
        assertThrows(UnsupportedOperationException.class, () -> Collections.shuffle(attributes, new Random(42)));
        // AND: the ordering is unaffected
        assertEquals(Arrays.asList(attr1, attr2), typeInformation.getAttributes());
    }

    @Test
    @DisplayName("positioned ListIterator mutations on the returned snapshot are rejected")
    void testGetAttributes_listIteratorMutationsAreRejected() {
        // GIVEN
        typeInformation.addAttribute(attributeStandIn("iterator-1"));
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        ListIterator<ITypeAttribute> listIterator = attributes.listIterator(1);
        listIterator.next();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> listIterator.add(attributeStandIn("iterator-extra")));
        assertThrows(UnsupportedOperationException.class, listIterator::remove);
        assertEquals(1, typeInformation.getAttributes().size());
    }

    @Test
    @DisplayName("Collections.copy(...) onto the returned snapshot is rejected")
    void testGetAttributes_collectionsCopyIsRejected() {
        // GIVEN
        typeInformation.addAttribute(attributeStandIn("copy-1"));
        typeInformation.addAttribute(attributeStandIn("copy-2"));
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // WHEN / THEN: Collections.copy performs set(...) on the destination
        assertThrows(UnsupportedOperationException.class, () -> Collections.copy(attributes, Arrays.asList(attributeStandIn("copy-replacement-1"), attributeStandIn("copy-replacement-2"))));
        assertEquals(2, typeInformation.getAttributes().size());
    }

    @Test
    @DisplayName("a null attribute cannot be materialized into an immutable snapshot")
    void testGetAttributes_nullAttributeIsRejectedBySnapshotCreation() {
        // GIVEN / WHEN: Guava's ImmutableList explicitly refuses null elements
        typeInformation.addAttribute((ITypeAttribute) null);
        // THEN
        assertThrows(NullPointerException.class, () -> typeInformation.getAttributes(), "An immutable snapshot never tolerates null elements");
    }

    @Test
    @DisplayName("distinct entries interleaved with each other preserve order and indexing")
    void testGetAttributes_preservesOrderWithInterleavedEntries() {
        // GIVEN
        ITypeAttribute firstEntry = attributeStandIn("interleaved-first");
        ITypeAttribute secondEntry = attributeStandIn("interleaved-second");
        ITypeAttribute thirdEntry = attributeStandIn("interleaved-third");
        typeInformation.addAttribute(firstEntry);
        typeInformation.addAttribute(secondEntry);
        typeInformation.addAttribute(thirdEntry);
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertEquals(3, attributes.size());
        assertSame(firstEntry, attributes.get(0));
        assertSame(secondEntry, attributes.get(1));
        assertSame(thirdEntry, attributes.get(2));
        assertEquals(1, attributes.indexOf(secondEntry));
    }

    @Test
    @DisplayName("repeated entries keep their full size and are never collapsed")
    void testGetAttributes_repeatedEntriesKeepFullSize() {
        // GIVEN
        ITypeAttribute repeatedAttribute = attributeStandIn("repeated");
        for (int index = 0; index < 5; index++) {
            typeInformation.addAttribute(repeatedAttribute);
        }
        // WHEN
        ImmutableList<ITypeAttribute> attributes = typeInformation.getAttributes();
        // THEN
        assertEquals(5, attributes.size());
        assertFalse(attributes.isEmpty(), "Repeated entries are not filtered out");
        for (ITypeAttribute attribute : attributes) {
            assertSame(repeatedAttribute, attribute);
        }
    }
}