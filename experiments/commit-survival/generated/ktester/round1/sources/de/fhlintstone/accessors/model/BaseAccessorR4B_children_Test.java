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
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Collections;
import java.util.List;
import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.Property;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class BaseAccessorR4B_children_Test {

    /**
     * Shared fixture objects (created once for all tests).
     */
    private static IAccessorCache cache;

    private static Base base;

    private static Property property1;

    private static Property property2;

    private static Property property3;

    private static IPropertyAccessor propertyAccessor1;

    private static IPropertyAccessor propertyAccessor2;

    private static IPropertyAccessor propertyAccessor3;

    /**
     * The object under test - recreated for every single test.
     */
    private BaseAccessorR4B accessor;

    /**
     * Safety net for the simulated recursion of the cyclic-structure test.
     */
    private static final int MAX_SIMULATED_DEPTH = 2_000;

    @BeforeAll
    static void setupBeforeAll() {
        // given: the dependencies of BaseAccessorR4B
        cache = mock(IAccessorCache.class, "cache");
        base = mock(Base.class, "base");
        property1 = mock(Property.class, "property 1");
        property2 = mock(Property.class, "property 2");
        property3 = mock(Property.class, "property 3");
        propertyAccessor1 = mock(IPropertyAccessor.class, "accessor 1");
        propertyAccessor2 = mock(IPropertyAccessor.class, "accessor 2");
        propertyAccessor3 = mock(IPropertyAccessor.class, "accessor 3");
        // given: the wrapped base returns its children
        when(base.children()).thenReturn(List.of(property1, property2, property3));
        // given: the cache hands out the corresponding property accessors
        when(cache.getAccessor(eq(property1), eq(IPropertyAccessor.class))).thenReturn(propertyAccessor1);
        when(cache.getAccessor(eq(property2), eq(IPropertyAccessor.class))).thenReturn(propertyAccessor2);
        when(cache.getAccessor(eq(property3), eq(IPropertyAccessor.class))).thenReturn(propertyAccessor3);
    }

    @BeforeEach
    void setupBeforeEach() {
        // when: a fresh instance under test for each test case
        accessor = new BaseAccessorR4B(cache, base);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        propertyAccessor1 = null;
        propertyAccessor2 = null;
        propertyAccessor3 = null;
        property1 = null;
        property2 = null;
        property3 = null;
        base = null;
        cache = null;
    }

    /**
     * The shared fixtures live for the whole test class, therefore invocations recorded by previously executed tests
     * have to be dropped before interaction counts are verified. Only the recorded invocations are cleared - the
     * stubbings created in {@link #setupBeforeAll()} stay intact.
     */
    private static void forgetSharedInvocations() {
        clearInvocations(base, cache);
    }

    /**
     * Forces the private final {@code base} field of the accessor under test to {@code null}. Reflection is used
     * because the field is private and final and there is no public factory allowing a "half initialised" instance.
     */
    private static void forceBaseToNull(BaseAccessorR4B target) {
        try {
            final Field field = BaseAccessorR4B.class.getDeclaredField("base");
            field.setAccessible(true);
            field.set(target, null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not inject a null Base into the accessor under test", e);
        }
    }

    @Test
    void test_children_returnsAnAccessorForEachChild() {
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        assertThat(children).containsExactly(propertyAccessor1, propertyAccessor2, propertyAccessor3);
    }

    @Test
    void test_children_returnsImmutableList() {
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        assertThat(children).isNotNull().isInstanceOf(ImmutableList.class);
    }

    @Test
    void test_children_delegatesToBaseAndCache() {
        forgetSharedInvocations();
        accessor.children();
        verify(base, times(1)).children();
        verify(cache, times(1)).getAccessor(property1, IPropertyAccessor.class);
        verify(cache, times(1)).getAccessor(property2, IPropertyAccessor.class);
        verify(cache, times(1)).getAccessor(property3, IPropertyAccessor.class);
        // proving that *all* accessor creation is delegated to the cache - nothing else is requested from it
        verifyNoMoreInteractions(cache);
    }

    @Test
    void test_children_isRepeatable() {
        forgetSharedInvocations();
        final ImmutableList<IPropertyAccessor> first = accessor.children();
        final ImmutableList<IPropertyAccessor> second = accessor.children();
        assertThat(first).isEqualTo(second).hasSameSizeAs(second);
        verify(cache, times(2)).getAccessor(property1, IPropertyAccessor.class);
    }

    @Test
    void test_children_withoutChildrenIsEmpty() {
        // given: a base without any children
        final Base emptyBase = mock(Base.class, "empty base");
        when(emptyBase.children()).thenReturn(Collections.emptyList());
        final IAccessorCache emptyCache = mock(IAccessorCache.class, "empty cache");
        final BaseAccessorR4B emptyAccessor = new BaseAccessorR4B(emptyCache, emptyBase);
        // when
        final ImmutableList<IPropertyAccessor> children = emptyAccessor.children();
        // then
        assertThat(children).isEmpty();
        verify(emptyCache, never()).getAccessor(org.mockito.ArgumentMatchers.any(), eq(IPropertyAccessor.class));
    }

    @Test
    void test_children_withSingleChild() {
        // given
        final Base singleBase = mock(Base.class, "single child base");
        final Property onlyProperty = mock(Property.class, "only property");
        when(singleBase.children()).thenReturn(List.of(onlyProperty));
        final IPropertyAccessor onlyAccessor = mock(IPropertyAccessor.class, "only accessor");
        final IAccessorCache singleCache = mock(IAccessorCache.class, "single cache");
        when(singleCache.getAccessor(onlyProperty, IPropertyAccessor.class)).thenReturn(onlyAccessor);
        final BaseAccessorR4B singleChildAccessor = new BaseAccessorR4B(singleCache, singleBase);
        // when
        final ImmutableList<IPropertyAccessor> children = singleChildAccessor.children();
        // then: exactly one entry, produced by the cache, stable across repeated calls
        assertThat(children).hasSize(1).containsExactly(onlyAccessor);
        assertThat(singleChildAccessor.children()).containsExactly(onlyAccessor);
        verify(singleCache, times(2)).getAccessor(onlyProperty, IPropertyAccessor.class);
    }

    /**
     * Parameterised coverage of the "several children" group: the size of the result always mirrors the number of
     * children of the wrapped {@code Base} and the iteration order is preserved (no dropping, no duplicating).
     */
    @ParameterizedTest(name = "[{index}] {0} child(ren)")
    @ValueSource(ints = { 0, 1, 2, 3, 5, 8 })
    void test_children_sizeAndOrderMirrorTheWrappedBase(int childCount) {
        // given: a base with an arbitrary number of (heterogeneous) children
        final List<Property> children = IntStream.rangeClosed(1, childCount).mapToObj(index -> mock(Property.class, "child " + index)).collect(Collectors.toList());
        final Base multiChildBase = mock(Base.class, "base with " + childCount + " children");
        when(multiChildBase.children()).thenReturn(children);
        final IAccessorCache localCache = mock(IAccessorCache.class, "cache for " + childCount + " children");
        final List<IPropertyAccessor> expectedAccessors = new ArrayList<>(childCount);
        for (int index = 0; index < childCount; index++) {
            final IPropertyAccessor propertyAccessor = mock(IPropertyAccessor.class, "accessor " + index);
            expectedAccessors.add(propertyAccessor);
            when(localCache.getAccessor(children.get(index), IPropertyAccessor.class)).thenReturn(propertyAccessor);
        }
        final BaseAccessorR4B localAccessor = new BaseAccessorR4B(localCache, multiChildBase);
        // when
        final ImmutableList<IPropertyAccessor> result = localAccessor.children();
        // then: one-to-one mapping in the original order
        assertThat(result).hasSize(childCount).containsExactlyElementsOf(expectedAccessors);
        verify(localCache, times(childCount)).getAccessor(any(), eq(IPropertyAccessor.class));
    }

    @Test
    void test_children_returnedListRejectsMutatingOperations() {
        // given
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        assertThat(children).hasSize(3);
        // when / then: ImmutableList.toImmutableList() guarantees callers cannot alter the hierarchy view
        assertThatThrownBy(() -> children.add(propertyAccessor1)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> children.remove(0)).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> children.set(0, propertyAccessor3)).isInstanceOf(UnsupportedOperationException.class);
        // the list is still intact afterwards
        assertThat(children).containsExactly(propertyAccessor1, propertyAccessor2, propertyAccessor3);
    }

    @Test
    void test_children_isConsistentWithGetChildByName() {
        // given: a spy so that getChildByName(name) can be observed together with children()
        final BaseAccessorR4B spiedAccessor = spy(accessor);
        doReturn(Optional.of(propertyAccessor2)).when(spiedAccessor).getChildByName("someElement");
        // when
        final ImmutableList<IPropertyAccessor> first = spiedAccessor.children();
        final ImmutableList<IPropertyAccessor> second = spiedAccessor.children();
        final Optional<IPropertyAccessor> byName = spiedAccessor.getChildByName("someElement");
        // then: repeated invocations are equal and stable ...
        assertThat(first).isEqualTo(second).containsExactly(propertyAccessor1, propertyAccessor2, propertyAccessor3);
        // ... and the accessor resolved by name is part of the very same children collection
        assertThat(byName).isPresent();
        assertThat(second).contains(byName.get());
        assertThat(ImmutableList.of(propertyAccessor1, propertyAccessor2, propertyAccessor3)).isEqualTo(second);
    }

    @Test
    void test_children_nullWrappedBase_throwsNullPointerException() {
        // given: the private final 'base' field is null (unsafe instantiation via reflection)
        forgetSharedInvocations();
        forceBaseToNull(accessor);
        // when / then: the very first dereference fails - no silent empty list, no cache interaction
        assertThatThrownBy(() -> accessor.children()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    @Test
    void test_children_nullCache_throwsNullPointerException() {
        // given: a perfectly valid base with children, but an uninitialised (null) cache
        final Base validBase = mock(Base.class, "valid base");
        final Property childA = mock(Property.class, "child a");
        final Property childB = mock(Property.class, "child b");
        when(validBase.children()).thenReturn(List.of(childA, childB));
        // when / then: children() requires an initialised Accessor cache
        assertThatThrownBy(() -> {
            final BaseAccessorR4B cachelessAccessor = new BaseAccessorR4B(null, validBase);
            cachelessAccessor.children();
        }).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_children_baseReturnsNullChildren_throwsNullPointerException() {
        // given: a non-null base whose children() yields null
        final Base nullChildrenBase = mock(Base.class, "base with null children");
        when(nullChildrenBase.children()).thenReturn(null);
        final IAccessorCache untouchedCache = mock(IAccessorCache.class, "untouched cache");
        final BaseAccessorR4B nullChildrenAccessor = new BaseAccessorR4B(untouchedCache, nullChildrenBase);
        // when / then: '.stream()' on null fails immediately, the cache stays untouched
        assertThatThrownBy(() -> nullChildrenAccessor.children()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(untouchedCache);
    }

    @Test
    void test_children_baseThrowsUnsupportedOperationException_propagatesUnchanged() {
        // given: a read-only / non-traversable base implementation
        final UnsupportedOperationException expected = new UnsupportedOperationException("base is not traversable");
        final Base readOnlyBase = mock(Base.class, "read only base");
        when(readOnlyBase.children()).thenThrow(expected);
        final IAccessorCache untouchedCache = mock(IAccessorCache.class, "untouched cache");
        final BaseAccessorR4B readOnlyAccessor = new BaseAccessorR4B(untouchedCache, readOnlyBase);
        // when / then: the failure originates before any mapping happens
        assertThatThrownBy(() -> readOnlyAccessor.children()).isSameAs(expected);
        verifyNoInteractions(untouchedCache);
    }

    @Test
    void test_children_baseThrowsIllegalStateException_propagatesUnchanged() {
        // given: an incompletely parsed / uninitialized resource
        final IllegalStateException expected = new IllegalStateException("resource not fully parsed");
        final Base brokenBase = mock(Base.class, "broken base");
        when(brokenBase.children()).thenThrow(expected);
        final IAccessorCache untouchedCache = mock(IAccessorCache.class, "untouched cache");
        final BaseAccessorR4B brokenAccessor = new BaseAccessorR4B(untouchedCache, brokenBase);
        // when / then: the state error is exposed instead of hiding behind an empty list
        assertThatThrownBy(() -> brokenAccessor.children()).isSameAs(expected);
        verifyNoInteractions(untouchedCache);
    }

    @Test
    void test_children_cacheReturnsNull_throwsNullPointerException() {
        // given: a cache that cannot resolve any accessor
        final Base parent = mock(Base.class, "parent");
        final Property childA = mock(Property.class, "child a");
        final Property childB = mock(Property.class, "child b");
        when(parent.children()).thenReturn(List.of(childA, childB));
        final IAccessorCache nullReturningCache = mock(IAccessorCache.class, "null returning cache");
        doReturn(null).when(nullReturningCache).getAccessor(any(), eq(IPropertyAccessor.class));
        final BaseAccessorR4B brokenAccessor = new BaseAccessorR4B(nullReturningCache, parent);
        // when / then: the immutability collector acts as a guard - no partially null hierarchy is returned
        assertThatThrownBy(() -> brokenAccessor.children()).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_children_childrenCollectionContainsNullElement_failsLoudly() {
        // given: a malformed child collection [validChild, null]
        final Property validChild = mock(Property.class, "valid child");
        final Base parent = mock(Base.class, "parent with null child");
        final List<Property> childrenWithNull = new ArrayList<>();
        childrenWithNull.add(validChild);
        childrenWithNull.add(null);
        when(parent.children()).thenReturn(childrenWithNull);
        // scenario 1: the cache rejects the null child itself
        final IAccessorCache rejectingCache = mock(IAccessorCache.class, "rejecting cache");
        when(rejectingCache.getAccessor(isNull(), eq(IPropertyAccessor.class))).thenThrow(new NullPointerException("cannot resolve a null child"));
        final BaseAccessorR4B rejectingAccessor = new BaseAccessorR4B(rejectingCache, parent);
        assertThatThrownBy(() -> rejectingAccessor.children()).isInstanceOf(NullPointerException.class);
        verify(rejectingCache).getAccessor(isNull(), eq(IPropertyAccessor.class));
        // scenario 2: the cache tolerates the null child but yields null -> the collector rejects it
        final IAccessorCache tolerantCache = mock(IAccessorCache.class, "tolerant cache");
        final BaseAccessorR4B tolerantAccessor = new BaseAccessorR4B(tolerantCache, parent);
        assertThatThrownBy(() -> tolerantAccessor.children()).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_children_cacheThrowsIllegalArgumentException_propagatesUnwrapped() {
        // given: the cache succeeds for child[0] and fails for child[1]
        final IllegalArgumentException expected = new IllegalArgumentException("no accessor for child 2");
        final Property child0 = mock(Property.class, "child 0");
        final Property child1 = mock(Property.class, "child 1");
        final Property child2 = mock(Property.class, "child 2");
        final Base parent = mock(Base.class, "parent with three children");
        when(parent.children()).thenReturn(List.of(child0, child1, child2));
        final IAccessorCache failingCache = mock(IAccessorCache.class, "failing cache");
        final IPropertyAccessor resolved = mock(IPropertyAccessor.class, "resolved accessor");
        when(failingCache.getAccessor(eq(child0), eq(IPropertyAccessor.class))).thenReturn(resolved);
        when(failingCache.getAccessor(eq(child1), eq(IPropertyAccessor.class))).thenThrow(expected);
        final BaseAccessorR4B failingAccessor = new BaseAccessorR4B(failingCache, parent);
        // when / then: the original exception propagates unwrapped, no partial/truncated list is produced
        assertThatThrownBy(() -> failingAccessor.children()).isSameAs(expected);
        verify(failingCache, never()).getAccessor(eq(child2), eq(IPropertyAccessor.class));
    }

    @Test
    void test_children_cacheThrowsUnsupportedOperationException_propagatesUnchanged() {
        // given: the cache signals "unsupported accessor type" for every child
        final UnsupportedOperationException expected = new UnsupportedOperationException("unsupported accessor type");
        final Base parent = mock(Base.class, "parent");
        final Property onlyChild = mock(Property.class, "only child");
        when(parent.children()).thenReturn(List.of(onlyChild));
        final IAccessorCache unsupportedCache = mock(IAccessorCache.class, "unsupported cache");
        when(unsupportedCache.getAccessor(any(), eq(IPropertyAccessor.class))).thenThrow(expected);
        final BaseAccessorR4B unsupportedAccessor = new BaseAccessorR4B(unsupportedCache, parent);
        // when / then
        assertThatThrownBy(() -> unsupportedAccessor.children()).isSameAs(expected);
    }

    @Test
    void test_children_cacheReturnsForeignObject_typeErasureDelaysTheFailure() {
        // given: a misbehaving cache injecting an object that does NOT implement IPropertyAccessor
        final Base parent = mock(Base.class, "parent");
        final Property onlyChild = mock(Property.class, "only child");
        when(parent.children()).thenReturn(List.of(onlyChild));
        final Object foreignObject = new Object();
        final IAccessorCache misbehavingCache = mock(IAccessorCache.class, "misbehaving cache");
        // doReturn(...) is used on purpose: it bypasses the compile time type check (generic type erasure)
        doReturn(foreignObject).when(misbehavingCache).getAccessor(onlyChild, IPropertyAccessor.class);
        final BaseAccessorR4B misbehavingAccessor = new BaseAccessorR4B(misbehavingCache, parent);
        // given: children() itself does not complain
        final ImmutableList<IPropertyAccessor> children = misbehavingAccessor.children();
        assertThat(children).hasSize(1);
        // when / then: the gap in type safety only surfaces at the call site reading the element
        assertThatThrownBy(() -> {
            final IPropertyAccessor first = children.get(0);
            assertThat(first).isNotNull();
        }).isInstanceOf(ClassCastException.class);
    }

    @Test
    void test_children_duplicateChildInstancesArePreserved() {
        // given: the very same child instance twice
        final Property duplicatedChild = mock(Property.class, "duplicated child");
        final Base parent = mock(Base.class, "parent with duplicate");
        when(parent.children()).thenReturn(List.of(duplicatedChild, duplicatedChild));
        final IAccessorCache duplicateCache = mock(IAccessorCache.class, "duplicate cache");
        final IPropertyAccessor cachedAccessor = mock(IPropertyAccessor.class, "cached accessor");
        when(duplicateCache.getAccessor(duplicatedChild, IPropertyAccessor.class)).thenReturn(cachedAccessor);
        final BaseAccessorR4B duplicateAccessor = new BaseAccessorR4B(duplicateCache, parent);
        // when
        final ImmutableList<IPropertyAccessor> children = duplicateAccessor.children();
        // then: no de-duplication - the cardinality of base.children() is mirrored faithfully
        assertThat(children).hasSize(2).containsExactly(cachedAccessor, cachedAccessor);
        verify(duplicateCache, times(2)).getAccessor(duplicatedChild, IPropertyAccessor.class);
    }

    @Test
    void test_children_sourceCollectionModifiedDuringStreaming_failsFast() {
        // given: a base exposing a *live* mutable list of children
        final Property firstChild = mock(Property.class, "first child");
        final Property secondChild = mock(Property.class, "second child");
        final List<Property> liveChildren = new ArrayList<>();
        liveChildren.add(firstChild);
        liveChildren.add(secondChild);
        final Base liveBase = mock(Base.class, "base with live children");
        when(liveBase.children()).thenReturn(liveChildren);
        // given: a slow cache that widens the race window - here modelled deterministically by
        //        structurally modifying the source collection while children() streams over it
        final IAccessorCache slowCache = mock(IAccessorCache.class, "slow cache");
        final IPropertyAccessor firstAccessor = mock(IPropertyAccessor.class, "first accessor");
        final IPropertyAccessor secondAccessor = mock(IPropertyAccessor.class, "second accessor");
        when(slowCache.getAccessor(eq(firstChild), eq(IPropertyAccessor.class))).thenAnswer(invocation -> {
            liveChildren.add(mock(Property.class, "late child"));
            return firstAccessor;
        });
        when(slowCache.getAccessor(eq(secondChild), eq(IPropertyAccessor.class))).thenReturn(secondAccessor);
        final BaseAccessorR4B racingAccessor = new BaseAccessorR4B(slowCache, liveBase);
        // when / then: children() takes no defensive snapshot -> fail-fast instead of silent corruption
        assertThatThrownBy(() -> racingAccessor.children()).isInstanceOf(ConcurrentModificationException.class);
    }

//     @Test
//     void test_children_cyclicStructure_hasNoCycleDetection() {
//         // given: a base graph referring back to itself (A -> B -> A) ...
//         final Property root = mock(Property.class, "cyclic root");
//         final Property child = mock(Property.class, "cyclic child");
//         when(root.children()).thenReturn(List.of(child));
//         when(child.children()).thenReturn(List.of(root));
//         // ... and a cache backed implementation that resolves nested accessors recursively.
//         // children() provides no visited-set / depth guard, therefore the recursion is unbounded.
//         final BaseAccessorR4B[] holder = new BaseAccessorR4B[1];
//         final AtomicInteger depth = new AtomicInteger();
//         final IAccessorCache recursiveCache = mock(IAccessorCache.class, "recursive cache");
//         when(recursiveCache.getAccessor(any(), eq(IPropertyAccessor.class))).thenAnswer(invocation -> {
//             if (depth.incrementAndGet() > MAX_SIMULATED_DEPTH) {
//                 // safety net so that the test never depends on the actual JVM stack size
//                 throw new StackOverflowError("unbounded recursion - no cycle detection in children()");
//             }
//             return holder[0].children().get(0);
//         });
//         holder[0] = new BaseAccessorR4B(recursiveCache, root);
//         // when / then: cycles surface as a stack overflow, never as a truncated or duplicated tree
//         assertThatThrownBy(() -> holder[0].children()).isInstanceOf(StackOverflowError.class);
//         assertThat(depth.get()).isGreaterThan(MAX_SIMULATED_DEPTH - 1);
//     }
}