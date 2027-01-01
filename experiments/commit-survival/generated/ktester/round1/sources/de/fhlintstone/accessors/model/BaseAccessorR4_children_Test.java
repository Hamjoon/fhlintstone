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
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Property;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class BaseAccessorR4_children_Test {

    /**
     * Shared (immutable) test fixtures.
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
     * The object under test - created fresh for every test.
     */
    private BaseAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // given: the children of the underlying FHIR base object
        property1 = mock(Property.class, "property 1");
        property2 = mock(Property.class, "property 2");
        property3 = mock(Property.class, "property 3");
        base = mock(Base.class);
        when(base.children()).thenReturn(List.of(property1, property2, property3));
        // given: the accessors that the cache hands out for those children
        propertyAccessor1 = mock(IPropertyAccessor.class, "accessor 1");
        propertyAccessor2 = mock(IPropertyAccessor.class, "accessor 2");
        propertyAccessor3 = mock(IPropertyAccessor.class, "accessor 3");
        cache = mock(IAccessorCache.class);
        when(cache.getAccessor(property1, IPropertyAccessor.class)).thenReturn(propertyAccessor1);
        when(cache.getAccessor(property2, IPropertyAccessor.class)).thenReturn(propertyAccessor2);
        when(cache.getAccessor(property3, IPropertyAccessor.class)).thenReturn(propertyAccessor3);
    }

    @BeforeEach
    void setupBeforeEach() {
        accessor = new BaseAccessorR4(cache, base);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
        base = null;
        property1 = null;
        property2 = null;
        property3 = null;
        propertyAccessor1 = null;
        propertyAccessor2 = null;
        propertyAccessor3 = null;
    }

    /**
     * Builds a stubbed {@link Base} whose {@code children()} returns exactly the given children.
     */
//     private static Base baseWithChildren(Base... children) {
//         final Base stub = mock(Base.class);
//         when(stub.children()).thenReturn(Arrays.asList(children));
//         return stub;
//     }

    /**
     * Registers a cache stub for {@code child} and returns the accessor that will be handed out.
     */
    private static IPropertyAccessor stubAccessorFor(IAccessorCache cache, Base child) {
        final IPropertyAccessor propertyAccessor = mock(IPropertyAccessor.class);
        when(cache.getAccessor(child, IPropertyAccessor.class)).thenReturn(propertyAccessor);
        return propertyAccessor;
    }

    /**
     * Replaces the (private, final) wrapped {@code Base} of the accessor via reflection.
     */
    private static void setBaseField(BaseAccessorR4 target, Base value) throws ReflectiveOperationException {
        final Field field = BaseAccessorR4.class.getDeclaredField("base");
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Removes the cache provider held (possibly inherited) by the accessor via reflection.
     */
    private static void detachCacheProvider(BaseAccessorR4 target) throws ReflectiveOperationException {
        Field candidate = null;
        search: for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (IAccessorCache.class.isAssignableFrom(field.getType())) {
                    candidate = field;
                    break search;
                }
                if (candidate == null && field.getName().toLowerCase(Locale.ROOT).contains("cache")) {
                    // fallback: cache holder with a wrapper type (e.g. a supplier)
                    candidate = field;
                }
            }
        }
        assertNotNull(candidate, "could not locate the cache provider field of " + target.getClass());
        candidate.setAccessible(true);
        candidate.set(target, null);
    }

    @Test
    void test_children_returnsAccessorForEachChildOfTheBase() {
        // shared fixtures -> start from a clean invocation log
        clearInvocations(base, cache);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then
        assertThat(children).isNotNull().hasSize(3).containsExactly(propertyAccessor1, propertyAccessor2, propertyAccessor3);
        verify(base).children();
        verify(cache).getAccessor(property1, IPropertyAccessor.class);
        verify(cache).getAccessor(property2, IPropertyAccessor.class);
        verify(cache).getAccessor(property3, IPropertyAccessor.class);
    }

    @Test
    void test_children_returnsImmutableList() {
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then
        assertThrows(UnsupportedOperationException.class, () -> children.add(propertyAccessor1));
    }

    @Test
    void test_children_isStableAcrossInvocations() {
        // shared fixtures -> start from a clean invocation log
        clearInvocations(base, cache);
        // when
        final ImmutableList<IPropertyAccessor> first = accessor.children();
        final ImmutableList<IPropertyAccessor> second = accessor.children();
        // then
        assertThat(first).isEqualTo(second);
        verify(base, times(2)).children();
    }

    @Test
    @DisplayName("Group 1.1 - empty source list yields an empty ImmutableList and never touches the cache")
    void test_children_emptySourceList_returnsEmptyImmutableList() {
        // given: a Base that reports no children at all
        final Base emptyBase = mock(Base.class);
        when(emptyBase.children()).thenReturn(Collections.emptyList());
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, emptyBase);
        // when
        final ImmutableList<IPropertyAccessor> children = localAccessor.children();
        // then: collecting an empty stream yields an empty (but non null) immutable list
        assertThat(children).isNotNull();
        assertThat(children).isEmpty();
        assertThat(children).isInstanceOf(ImmutableList.class);
        verify(emptyBase).children();
        verifyNoInteractions(localCache);
    }

//     @Test
//     @DisplayName("Group 1.2 - single child is mapped to the accessor handed out by the cache")
//     void test_children_singleChild_mapsSingleAccessor() {
//         // given
//         final Property onlyChild = mock(Property.class);
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         final IPropertyAccessor onlyAccessor = stubAccessorFor(localCache, onlyChild);
//         final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, baseWithChildren(onlyChild));
//         // when
//         final ImmutableList<IPropertyAccessor> children = localAccessor.children();
//         // then
//         assertThat(children).hasSize(1).containsExactly(onlyAccessor);
//         verify(localCache).getAccessor(onlyChild, IPropertyAccessor.class);
//     }

//     @Test
//     @DisplayName("Group 1.3 - several children are mapped one-to-one preserving the source order")
//     void test_children_multipleChildren_preserveOrderAndMapOneToOne() {
//         // given: Observation like structure with three distinct children
//         final Property valueQuantity = mock(Property.class);
//         final Property subject = mock(Property.class);
//         final Property effectiveDateTime = mock(Property.class);
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         final IPropertyAccessor accValueQuantity = stubAccessorFor(localCache, valueQuantity);
//         final IPropertyAccessor accSubject = stubAccessorFor(localCache, subject);
//         final IPropertyAccessor accEffective = stubAccessorFor(localCache, effectiveDateTime);
//         final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, baseWithChildren(valueQuantity, subject, effectiveDateTime));
//         // when
//         final ImmutableList<IPropertyAccessor> children = localAccessor.children();
//         // then
//         assertThat(children).hasSize(3).containsExactly(accValueQuantity, accSubject, accEffective);
//     }

//     @Test
//     @DisplayName("Group 1.4 - duplicate children are NOT deduplicated")
//     void test_children_duplicateChildren_areNotDeduplicated() {
//         // given: the very same child occurs twice in the source list
//         final Property duplicated = mock(Property.class);
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         final IPropertyAccessor duplicatedAccessor = stubAccessorFor(localCache, duplicated);
//         final Base localBase = mock(Base.class);
//         when(localBase.children()).thenReturn(List.of(duplicated, duplicated));
//         final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, localBase);
//         // when
//         final ImmutableList<IPropertyAccessor> children = localAccessor.children();
//         // then
//         assertThat(children).hasSize(2).containsExactly(duplicatedAccessor, duplicatedAccessor);
//         verify(localCache, times(2)).getAccessor(duplicated, IPropertyAccessor.class);
//     }

    @Test
    @DisplayName("Group 1.5 - the returned collection is a real ImmutableList (mutation rejected)")
    void test_children_resultIsImmutable_addAndSetAreRejected() {
        // shared fixtures -> clean invocation log
        clearInvocations(base, cache);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        // then: any mutation attempt fails ...
        assertThrows(UnsupportedOperationException.class, () -> children.add(propertyAccessor1));
        assertThrows(UnsupportedOperationException.class, () -> children.set(0, propertyAccessor2));
        // ... and leaves the list untouched
        assertThat(children).containsExactly(propertyAccessor1, propertyAccessor2, propertyAccessor3);
    }

//     @Test
//     @DisplayName("Group 2.1 - the cache is asked once per child with the exact child and the accessor token")
//     void test_children_delegatesToCacheWithExactChildAndTypeToken() {
//         // given
//         final Property childA = mock(Property.class);
//         final Property childB = mock(Property.class);
//         final Property childC = mock(Property.class);
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         stubAccessorFor(localCache, childA);
//         stubAccessorFor(localCache, childB);
//         stubAccessorFor(localCache, childC);
//         final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, baseWithChildren(childA, childB, childC));
//         // when
//         localAccessor.children();
//         // then: exact child instances + IPropertyAccessor.class token, exactly once per child
//         final ArgumentCaptor<Property> childCaptor = ArgumentCaptor.forClass(Property.class);
//         verify(localCache, times(3)).getAccessor(childCaptor.capture(), eq(IPropertyAccessor.class));
//         assertThat(childCaptor.getAllValues()).containsExactly(childA, childB, childC);
//         verifyNoMoreInteractions(localCache);
//     }

//     @Test
//     @DisplayName("Group 2.2 - a null result from the cache fails fast with a NullPointerException")
//     void test_children_cacheReturnsNull_throwsNullPointerException() {
//         // given: the cache knows the first child but returns null for the second one
//         final Property childA = mock(Property.class);
//         final Property childB = mock(Property.class);
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         when(localCache.getAccessor(childA, IPropertyAccessor.class)).thenReturn(mock(IPropertyAccessor.class));
//         when(localCache.getAccessor(childB, IPropertyAccessor.class)).thenReturn((IPropertyAccessor) null);
//         final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, baseWithChildren(childA, childB));
//         // when / then: ImmutableList.toImmutableList() rejects nulls -> no partial list escapes
//         assertThrows(NullPointerException.class, localAccessor::children);
//     }

    @Test
    @DisplayName("Group 2.3 - a memoized accessor is reported once per child occurrence")
    void test_children_memoizedAccessorIsReportedOncePerOccurrence() {
        // given: a memoizing cache handing out ONE accessor instance for the repeated child
        final Property repeatedChild = mock(Property.class);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final IPropertyAccessor memoized = mock(IPropertyAccessor.class);
        when(localCache.getAccessor(repeatedChild, IPropertyAccessor.class)).thenReturn(memoized);
        final Base localBase = mock(Base.class);
        when(localBase.children()).thenReturn(List.of(repeatedChild, repeatedChild));
        final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, localBase);
        // when
        final ImmutableList<IPropertyAccessor> children = localAccessor.children();
        // then
        assertThat(children).hasSize(2).containsExactly(memoized, memoized);
        verify(localCache, times(2)).getAccessor(repeatedChild, IPropertyAccessor.class);
    }

    @Test
    @DisplayName("Group 3.1 - failures of Base.children() propagate unwrapped")
    void test_children_baseEnumerationFails_propagatesRuntimeException() {
        // given
        final Base brokenBase = mock(Base.class);
        final RuntimeException boom = new RuntimeException("cannot enumerate children");
        when(brokenBase.children()).thenThrow(boom);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, brokenBase);
        // when
        final RuntimeException thrown = assertThrows(RuntimeException.class, localAccessor::children);
        // then: the very same exception, nothing swallowed nor wrapped
        assertThat(thrown).isSameAs(boom);
        verifyNoInteractions(localCache);
    }

//     @Test
//     @DisplayName("Group 3.2 - failures of the cache lookup propagate unwrapped")
//     void test_children_cacheLookupFails_propagatesIllegalStateException() {
//         // given
//         final Property child = mock(Property.class);
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         when(localCache.getAccessor(child, IPropertyAccessor.class)).thenThrow(new IllegalStateException("unknown node type"));
//         final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, baseWithChildren(child));
//         // when / then
//         final IllegalStateException thrown = assertThrows(IllegalStateException.class, localAccessor::children);
//         assertThat(thrown).hasMessage("unknown node type");
//     }

    @Test
    @DisplayName("Group 3.3 - a null Base raises a NullPointerException instead of returning an empty list")
    void test_children_nullBase_throwsNullPointerException() throws ReflectiveOperationException {
        // given: an accessor whose wrapped Base is unavailable
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, mock(Base.class));
        setBaseField(localAccessor, null);
        // when / then
        assertThrows(NullPointerException.class, localAccessor::children);
        verifyNoInteractions(localCache);
    }

//     @Test
//     @DisplayName("Group 4.1 - the result is a detached snapshot, later source mutations do not apply")
//     void test_children_snapshotIsDetachedFromLaterSourceMutations() {
//         // given: a MUTABLE source list with three children
//         final Property childA = mock(Property.class);
//         final Property childB = mock(Property.class);
//         final Property childC = mock(Property.class);
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         final IPropertyAccessor accChildA = stubAccessorFor(localCache, childA);
//         final IPropertyAccessor accChildB = stubAccessorFor(localCache, childB);
//         final IPropertyAccessor accChildC = stubAccessorFor(localCache, childC);
//         final List<Property> mutableSource = new ArrayList<>(List.of(childA, childB, childC));
//         final Base localBase = mock(Base.class);
//         when(localBase.children()).thenReturn(mutableSource);
//         final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, localBase);
//         // when: the projection is taken ...
//         final ImmutableList<IPropertyAccessor> snapshot = localAccessor.children();
//         // ... and the source list is changed afterwards
//         mutableSource.remove(childC);
//         // then: the snapshot kept the three children it saw
//         assertThat(snapshot).hasSize(3);
//         assertThat(snapshot).containsExactly(accChildA, accChildB, accChildC);
//         assertThat(snapshot).hasSize(3);
//     }

//     @Test
//     @DisplayName("Group 4.2 - an unmodifiable source list is only read, never mutated")
//     void test_children_unmodifiableSourceList_isReadSuccessfully() {
//         // given
//         final Property child = mock(Property.class);
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         final IPropertyAccessor childAccessor = stubAccessorFor(localCache, child);
//         final Base localBase = mock(Base.class);
//         when(localBase.children()).thenReturn(Collections.unmodifiableList(new ArrayList<>(List.of(child))));
//         final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, localBase);
//         // when
//         final ImmutableList<IPropertyAccessor> children = assertDoesNotThrow(localAccessor::children);
//         // then
//         assertThat(children).hasSize(1).containsExactly(childAccessor);
//     }

//     @Test
//     @DisplayName("Group 4.3 - a null element coming straight from the source list fails fast")
//     void test_children_nullElementInSourceList_throwsNullPointerException() {
//         // given: [childA, null] - the cache is NOT stubbed for the null key (default: null)
//         final Property childA = mock(Property.class);
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         stubAccessorFor(localCache, childA);
//         final Base localBase = mock(Base.class);
//         when(localBase.children()).thenReturn(Arrays.asList(childA, null));
//         final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, localBase);
//         // when / then
//         assertThrows(NullPointerException.class, localAccessor::children);
//         verify(localCache).getAccessor(childA, IPropertyAccessor.class);
//     }

    @Test
    @DisplayName("Group 5.1 - 1000 children are mapped one-to-one at scale")
    void test_children_thousandChildren_mapsEveryChildExactlyOnce() {
        // given
        final int size = 1000;
        final List<Property> source = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            source.add(mock(Property.class));
        }
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final IPropertyAccessor sharedAccessor = mock(IPropertyAccessor.class);
        when(localCache.getAccessor(any(), eq(IPropertyAccessor.class))).thenReturn(sharedAccessor);
        final Base localBase = mock(Base.class);
        when(localBase.children()).thenReturn(source);
        final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, localBase);
        // when
        final ImmutableList<IPropertyAccessor> children = localAccessor.children();
        // then: linear one-to-one mapping, nothing skipped nor duplicated
        assertThat(children).hasSize(size).containsOnly(sharedAccessor);
        verify(localCache, times(size)).getAccessor(any(), eq(IPropertyAccessor.class));
        // spot checks prove that the traversal really walked the whole list
        verify(localCache).getAccessor(source.get(0), IPropertyAccessor.class);
        verify(localCache).getAccessor(source.get(size / 2), IPropertyAccessor.class);
        verify(localCache).getAccessor(source.get(size - 1), IPropertyAccessor.class);
    }

//     @Test
//     @DisplayName("Group 5.2 - the very last element of the source list is included (no off-by-one)")
//     void test_children_lastElementOfSourceListIsIncluded() {
//         // given
//         final Property first = mock(Property.class);
//         final Property middle = mock(Property.class);
//         final Property last = mock(Property.class);
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         stubAccessorFor(localCache, first);
//         stubAccessorFor(localCache, middle);
//         final IPropertyAccessor lastAccessor = stubAccessorFor(localCache, last);
//         final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, baseWithChildren(first, middle, last));
//         // when
//         final ImmutableList<IPropertyAccessor> children = localAccessor.children();
//         // then
//         assertThat(children).hasSize(3);
//         assertThat(children.get(2)).isSameAs(lastAccessor);
//         verify(localCache).getAccessor(last, IPropertyAccessor.class);
//     }

    @Test
    @DisplayName("Group 6.1 - repeated invocations are deterministic and recomputed (2N cache lookups)")
    void test_children_repeatedInvocationsAreDeterministic() {
        // shared fixtures -> clean invocation log
        clearInvocations(base, cache);
        // when
        final ImmutableList<IPropertyAccessor> first = accessor.children();
        final ImmutableList<IPropertyAccessor> second = accessor.children();
        // then: equal content and order, recomputed on every call
        assertThat(first).isEqualTo(second).hasSize(3);
        verify(base, times(2)).children();
        verify(cache, times(2)).getAccessor(property1, IPropertyAccessor.class);
        verify(cache, times(2)).getAccessor(property2, IPropertyAccessor.class);
        verify(cache, times(2)).getAccessor(property3, IPropertyAccessor.class);
    }

    @Test
    @DisplayName("Group 6.2 - the result honours the ImmutableList value/random-access contract")
    void test_children_resultHonoursImmutableListValueContract() {
        // shared fixtures -> clean invocation log
        clearInvocations(base, cache);
        // when
        final ImmutableList<IPropertyAccessor> children = accessor.children();
        final ImmutableList<IPropertyAccessor> expected = ImmutableList.of(propertyAccessor1, propertyAccessor2, propertyAccessor3);
        // then
        assertThat(children).isInstanceOf(ImmutableList.class).isEqualTo(expected);
        assertThat(children.hashCode()).isEqualTo(expected.hashCode());
        assertThat(children).contains(propertyAccessor1);
        assertThat(children.indexOf(propertyAccessor2)).isEqualTo(1);
        assertThat(children).hasSize(3).isNotEmpty();
        assertThat(children.isEmpty()).isFalse();
    }

//     @Test
//     @DisplayName("Group 7.1 - a wrongly typed cache result triggers a ClassCastException at the mapping stage")
//     void test_children_cacheReturnsForeignType_throwsClassCastException() {
//         // given: the cache hands out something that is NOT an IPropertyAccessor
//         final Property child = mock(Property.class);
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         // thenAnswer bypasses the compile time generic check - the erased lookup returns Object
//         when(localCache.getAccessor(any(), any())).thenAnswer(invocation -> new Object());
//         final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, baseWithChildren(child));
//         // when / then: the compiler inserted checkcast fails instead of leaking a bad list
//         assertThrows(ClassCastException.class, localAccessor::children);
//     }

//     @Test
//     @DisplayName("Group 7.2 - heterogeneous accessor implementations keep their runtime type")
//     void test_children_heterogeneousAccessorsKeepTheirRuntimeTypes() {
//         // given: mixed kinds of children mapped through the same type token
//         final Property primitiveChild = mock(Property.class);
//         final Property complexChildA = mock(Property.class);
//         final Property complexChildB = mock(Property.class);
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         final IPropertyAccessor primitiveAccessor = stubAccessorFor(localCache, primitiveChild);
//         final IPropertyAccessor complexAccessorA = stubAccessorFor(localCache, complexChildA);
//         final IPropertyAccessor complexAccessorB = stubAccessorFor(localCache, complexChildB);
//         final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, baseWithChildren(primitiveChild, complexChildA, complexChildB));
//         // when
//         final ImmutableList<IPropertyAccessor> children = localAccessor.children();
//         // then
//         assertThat(children).hasSize(3);
//         children.forEach(child -> assertThat(child).isInstanceOf(IPropertyAccessor.class));
//         assertThat(children).containsExactly(primitiveAccessor, complexAccessorA, complexAccessorB);
//     }

//     @Test
//     @DisplayName("Group 8.1 - children() is a pure read-only projection (no further interactions)")
//     void test_children_hasNoSideEffectsBeyondListingAndCacheLookups() {
//         // given
//         final Property childA = mock(Property.class);
//         final Property childB = mock(Property.class);
//         final IAccessorCache localCache = mock(IAccessorCache.class);
//         stubAccessorFor(localCache, childA);
//         stubAccessorFor(localCache, childB);
//         final Base localBase = mock(Base.class);
//         when(localBase.children()).thenReturn(List.of(childA, childB));
//         final BaseAccessorR4 localAccessor = spy(new BaseAccessorR4(localCache, localBase));
//         // when
//         localAccessor.children();
//         // then: only the documented interactions happened - no lazy parsing, no mutation
//         verify(localBase).children();
//         verify(localCache).getAccessor(childA, IPropertyAccessor.class);
//         verify(localCache).getAccessor(childB, IPropertyAccessor.class);
//         verifyNoMoreInteractions(localBase, localCache);
//         // and no name based child resolution was triggered
//         verify(localAccessor, never()).getChildByName(anyString());
//     }

    @Test
    @DisplayName("Group 8.2 - concurrent invocations return complete, equivalent lists")
    void test_children_concurrentInvocationsProduceCompleteEquivalentLists() throws Exception {
        // given
        final int threadCount = 8;
        final int invocationsPerThread = 25;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<ImmutableList<IPropertyAccessor>>> futures = new ArrayList<>();
        try {
            for (int t = 0; t < threadCount; t++) {
                final Callable<ImmutableList<IPropertyAccessor>> task = () -> {
                    // align all threads to hit the pipeline simultaneously
                    startGate.await();
                    ImmutableList<IPropertyAccessor> result = ImmutableList.of();
                    for (int i = 0; i < invocationsPerThread; i++) {
                        result = accessor.children();
                    }
                    return result;
                };
                futures.add(pool.submit(task));
            }
            // when
            startGate.countDown();
            // then: every thread observed a complete, undamaged list
            for (Future<ImmutableList<IPropertyAccessor>> future : futures) {
                final ImmutableList<IPropertyAccessor> result = future.get(30, TimeUnit.SECONDS);
                assertThat(result).hasSize(3).containsExactly(propertyAccessor1, propertyAccessor2, propertyAccessor3);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("Group 9.1 - a null child list from the Base fails fast instead of yielding 'no children'")
    void test_children_nullSourceList_throwsNullPointerException() {
        // given: a malformed / not yet parsed resource whose children() is null
        final Base malformedBase = mock(Base.class);
        when(malformedBase.children()).thenReturn((List<Property>) null);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, malformedBase);
        // when / then
        assertThrows(NullPointerException.class, localAccessor::children);
        verifyNoInteractions(localCache);
    }

    @Test
    @DisplayName("Group 9.2 - a missing cache provider surfaces as a NullPointerException")
    void test_children_missingCacheProvider_throwsNullPointerException() throws ReflectiveOperationException {
        // given: the accessor holds exactly one child but has no usable cache provider
        final Property child = mock(Property.class);
        final Base localBase = mock(Base.class);
        when(localBase.children()).thenReturn(List.of(child));
        final BaseAccessorR4 localAccessor = new BaseAccessorR4(mock(IAccessorCache.class), localBase);
        detachCacheProvider(localAccessor);
        // when / then: no silent fallback - dereferencing the missing cache blows up
        assertThrows(NullPointerException.class, localAccessor::children);
        verify(localBase).children();
    }

    @Test
    @DisplayName("Group 9.3 - a null child is forwarded verbatim as cache key (no pre-filtering)")
    void test_children_nullChildIsForwardedToTheCacheVerbatim() {
        // given: the source list holds a single null child AND the cache can answer for the null key
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final IPropertyAccessor nullKeyAccessor = mock(IPropertyAccessor.class);
        when(localCache.getAccessor(isNull(), eq(IPropertyAccessor.class))).thenReturn(nullKeyAccessor);
        final Base localBase = mock(Base.class);
        when(localBase.children()).thenReturn(Arrays.asList((Property) null));
        final BaseAccessorR4 localAccessor = new BaseAccessorR4(localCache, localBase);
        // when
        final ImmutableList<IPropertyAccessor> children = localAccessor.children();
        // then: the null was NOT skipped - the result is governed purely by the cache
        assertThat(children).hasSize(1).containsExactly(nullKeyAccessor);
        verify(localCache).getAccessor(isNull(), IPropertyAccessor.class);
    }
}