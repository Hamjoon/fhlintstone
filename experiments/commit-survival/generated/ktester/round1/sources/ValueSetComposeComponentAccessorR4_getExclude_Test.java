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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.List;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import com.google.common.collect.ImmutableList;
import java.lang.reflect.Field;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ValueSetComposeComponentAccessorR4_getExclude_Test {

    /**
     * Marker used to identify the tested accessor type.
     */
    private static Class<?> testedClass;

    /**
     * Mocked HAPI R4 backbone element wrapped by the accessor.
     */
    private ValueSetComposeComponent wrapped;

    /**
     * Mocked accessor cache (acting as accessor factory).
     */
    private IAccessorCache cache;

    /**
     * Instance under test.
     */
    private ValueSetComposeComponentAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Class level information which is shared between all test cases.
        testedClass = ValueSetComposeComponentAccessorR4.class;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh mocks for every test case to keep the stubbing strictness clean.
        wrapped = mock(ValueSetComposeComponent.class);
        cache = mock(IAccessorCache.class);
        accessor = new ValueSetComposeComponentAccessorR4(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        cache = null;
        wrapped = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        testedClass = null;
    }

    /**
     * Stubs the mocked cache with an <em>identity</em> based lookup table.
     *
     * <p>HAPI model objects implement value based {@code equals()}, therefore argument matchers such as
     * {@code eq(element)} cannot distinguish structurally equal components. An {@link IdentityHashMap}
     * guarantees that every FHIR element receives its very own accessor mock.</p>
     *
     * @return the table allowing callers to look up the accessor created for a given FHIR element
     */
    private Map<Object, IConceptSetComponentAccessor> stubIdentityBasedCache() {
        final Map<Object, IConceptSetComponentAccessor> accessorsByIdentity = new IdentityHashMap<>();
        when(cache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenAnswer(invocation -> {
            final Object element = invocation.getArgument(0);
            return accessorsByIdentity.computeIfAbsent(element, key -> mock(IConceptSetComponentAccessor.class));
        });
        return accessorsByIdentity;
    }

    /**
     * Verifies that the cache has not been asked for <em>any</em> accessor.
     */
    private void verifyNoCacheLookups() {
        verify(cache, never()).getAccessor(any(), any());
    }

    /**
     * Common fixture: two exclude components are wired through the cache and mapped exactly once.
     *
     * @return the immutable list produced by {@link ValueSetComposeComponentAccessorR4#getExclude()}
     */
    private ImmutableList<IConceptSetComponentAccessor> givenTwoExcludeComponents() {
        final ConceptSetComponent first = mock(ConceptSetComponent.class);
        final ConceptSetComponent second = mock(ConceptSetComponent.class);
        when(wrapped.getExclude()).thenReturn(List.of(first, second));
        final IConceptSetComponentAccessor firstAccessor = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor secondAccessor = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(first, IConceptSetComponentAccessor.class)).thenReturn(firstAccessor);
        when(cache.getAccessor(second, IConceptSetComponentAccessor.class)).thenReturn(secondAccessor);
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        assertThat(result).containsExactly(firstAccessor, secondAccessor);
        return result;
    }

    /**
     * Applies a mutating {@link List} operation to the given target list.
     */
    private static void applyMutation(final List<IConceptSetComponentAccessor> target, final String mutation) {
        switch(mutation) {
            case "add":
                target.add(mock(IConceptSetComponentAccessor.class));
                break;
            case "remove":
                target.remove(0);
                break;
            case "set":
                target.set(0, mock(IConceptSetComponentAccessor.class));
                break;
            case "clear":
                target.clear();
                break;
            default:
                throw new IllegalArgumentException("Unsupported mutation: " + mutation);
        }
    }

    /**
     * Nulls out the injected accessor cache by reflective means so that the laziness of the stream
     * pipeline can be observed. If no cache field exists in the hierarchy the test is skipped.
     */
    private static void forceNullCache(final ValueSetComposeComponentAccessorR4 target) {
        boolean injected = false;
        for (Class<?> type = target.getClass(); type != null && !injected; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (IAccessorCache.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        field.set(target, null);
                        injected = true;
                    } catch (final ReflectiveOperationException ignored) {
                        // fall through - the assumption below skips the test case
                    }
                    break;
                }
            }
        }
        Assumptions.assumeTrue(injected, "No IAccessorCache field found in the accessor hierarchy - cannot simulate a null cache.");
    }

    /**
     * Provides distinct cache failure modes for the parameterized propagation test.
     */
    static Stream<Arguments> cacheFailures() {
        return Stream.of(Arguments.of(IllegalArgumentException.class, "Unsupported resource type"), Arguments.of(IllegalStateException.class, "cache closed"), Arguments.of(RuntimeException.class, "boom"));
    }

    @Test
    void test_GetExclude_NoList() {
        // GIVEN: the wrapped compose component does not provide any exclude entries
        // (a mocked list returning type yields an empty list by default)
        when(wrapped.hasExclude()).thenReturn(false);
        // WHEN
        final var result = accessor.getExclude();
        // THEN
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetExclude_EmptyList() {
        // GIVEN
        when(wrapped.getExclude()).thenReturn(List.of());
        // WHEN
        final var result = accessor.getExclude();
        // THEN
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetExclude_ListWithContent() {
        // GIVEN
        final var value1 = mock(ConceptSetComponent.class);
        final var value2 = mock(ConceptSetComponent.class);
        final var value3 = mock(ConceptSetComponent.class);
        when(wrapped.getExclude()).thenReturn(List.of(value1, value2, value3));
        final var wrappedValue1 = mock(IConceptSetComponentAccessor.class);
        final var wrappedValue2 = mock(IConceptSetComponentAccessor.class);
        final var wrappedValue3 = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(value1, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(value2, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue2);
        when(cache.getAccessor(value3, IConceptSetComponentAccessor.class)).thenReturn(wrappedValue3);
        // WHEN
        final var result = accessor.getExclude();
        // THEN
        assertThat(result).containsExactly(wrappedValue1, wrappedValue2, wrappedValue3);
    }

    @Test
    void test_AccessorIsCreatedForWrappedComponent() {
        // GIVEN / WHEN / THEN: the accessor under test must be of the tested type
        assertThat(accessor).isNotNull().isInstanceOf(testedClass);
    }

    /**
     * The mocked compose component provides no exclude elements at all (Mockito's default answer for a
     * {@link List} returning method is an empty list). The stream/map short circuits and an empty,
     * non-null immutable list is produced - the cache is never consulted.
     */
    @Test
    void test_GetExclude_NoExcludeElements_ReturnsEmptyImmutableList() {
        // GIVEN: no stubbing required, the mock returns an empty list by default
        // WHEN
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // THEN
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).isInstanceOf(ImmutableList.class);
        verifyNoCacheLookups();
    }

    /**
     * Explicitly clearing the exclude list of a real compose component confirms that the accessor
     * reflects the current (empty) state of the model and still returns an empty immutable list.
     */
    @Test
    void test_GetExclude_ClearedExcludeList_ReturnsEmptyImmutableList() {
        // GIVEN
        final ValueSetComposeComponent realComponent = new ValueSetComposeComponent();
        realComponent.addExclude(new ConceptSetComponent());
        realComponent.getExclude().clear();
        final ValueSetComposeComponentAccessorR4 realAccessor = new ValueSetComposeComponentAccessorR4(cache, realComponent);
        // WHEN
        final ImmutableList<IConceptSetComponentAccessor> result = realAccessor.getExclude();
        // THEN
        assertThat(result).isNotNull().isEmpty();
    }

    /**
     * Exactly one exclude element is present. The single element mapping path of the stream is used and
     * the returned element is <em>the very instance</em> delivered by the cache (no wrapper creation).
     */
    @Test
    void test_GetExclude_SingleComponent_IsResolvedThroughTheCache() {
        // GIVEN
        final ConceptSetComponent only = mock(ConceptSetComponent.class);
        when(wrapped.getExclude()).thenReturn(List.of(only));
        final IConceptSetComponentAccessor cachedAccessor = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(only, IConceptSetComponentAccessor.class)).thenReturn(cachedAccessor);
        // WHEN
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // THEN
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isSameAs(cachedAccessor);
        assertThat(result).containsExactly(cachedAccessor);
    }

    /**
     * Varying collection sizes (including the empty boundary) are mapped one-to-one and the original
     * order of the exclude elements is preserved (no sorting/filtering happens).
     */
    @ParameterizedTest(name = "[{index}] elementCount={0}")
    @ValueSource(ints = { 0, 1, 2, 3, 5, 17 })
    void test_GetExclude_MapsEveryElementInOriginalOrder(final int elementCount) {
        // GIVEN
        final List<ConceptSetComponent> components = new ArrayList<>(elementCount);
        for (int i = 0; i < elementCount; i++) {
            components.add(new ConceptSetComponent());
        }
        when(wrapped.getExclude()).thenReturn(components);
        final Map<Object, IConceptSetComponentAccessor> accessorsByIdentity;
        if (elementCount > 0) {
            accessorsByIdentity = stubIdentityBasedCache();
        } else {
            accessorsByIdentity = new IdentityHashMap<>();
        }
        // WHEN
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // THEN
        assertThat(result).hasSize(elementCount);
        for (int i = 0; i < elementCount; i++) {
            assertThat(result.get(i)).isSameAs(accessorsByIdentity.get(components.get(i)));
        }
    }

    /**
     * Heterogeneous exclude components (some real FHIR objects, some mocks, some "empty") are mapped
     * uniformly - the mapping does not depend on the internal content of a component.
     */
    @Test
    void test_GetExclude_HeterogeneousComponentsAreMappedUniformly() {
        // GIVEN
        final ConceptSetComponent realEmpty = new ConceptSetComponent();
        final ConceptSetComponent mocked = mock(ConceptSetComponent.class);
        final ConceptSetComponent realOther = new ConceptSetComponent();
        when(wrapped.getExclude()).thenReturn(Arrays.asList(realEmpty, mocked, realOther));
        final Map<Object, IConceptSetComponentAccessor> accessorsByIdentity = stubIdentityBasedCache();
        // WHEN
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // THEN
        assertThat(result).hasSize(3);
        assertThat(result.get(0)).isSameAs(accessorsByIdentity.get(realEmpty));
        assertThat(result.get(1)).isSameAs(accessorsByIdentity.get(mocked));
        assertThat(result.get(2)).isSameAs(accessorsByIdentity.get(realOther));
    }

    /**
     * Exactly one cache lookup per exclude element, always with the matching element and target type.
     */
    @Test
    void test_GetExclude_PerformsExactlyOneCacheLookupPerElement() {
        // GIVEN
        final ConceptSetComponent first = mock(ConceptSetComponent.class);
        final ConceptSetComponent second = mock(ConceptSetComponent.class);
        final ConceptSetComponent third = mock(ConceptSetComponent.class);
        when(wrapped.getExclude()).thenReturn(List.of(first, second, third));
        stubIdentityBasedCache();
        // WHEN
        accessor.getExclude();
        // THEN
        verify(cache, times(3)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
        verify(cache).getAccessor(first, IConceptSetComponentAccessor.class);
        verify(cache).getAccessor(second, IConceptSetComponentAccessor.class);
        verify(cache).getAccessor(third, IConceptSetComponentAccessor.class);
        verifyNoMoreInteractions(cache);
    }

    /**
     * The collected result equals the pre-stored accessors in insertion order.
     */
    @Test
    void test_GetExclude_ResultContainsExactlyTheCachedAccessors() {
        // GIVEN
        final ConceptSetComponent first = mock(ConceptSetComponent.class);
        final ConceptSetComponent second = mock(ConceptSetComponent.class);
        when(wrapped.getExclude()).thenReturn(List.of(first, second));
        final IConceptSetComponentAccessor firstAccessor = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor secondAccessor = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(first, IConceptSetComponentAccessor.class)).thenReturn(firstAccessor);
        when(cache.getAccessor(second, IConceptSetComponentAccessor.class)).thenReturn(secondAccessor);
        // WHEN
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // THEN
        assertThat(result).isEqualTo(ImmutableList.of(firstAccessor, secondAccessor));
        assertThat(result).containsExactly(firstAccessor, secondAccessor);
    }

    /**
     * The returned object is a Guava {@link ImmutableList} (and therefore a {@link List}).
     */
    @Test
    void test_GetExclude_ReturnsAGuavaImmutableList() {
        // GIVEN
        final ImmutableList<IConceptSetComponentAccessor> result = givenTwoExcludeComponents();
        // THEN
        assertThat(result).isInstanceOf(ImmutableList.class).isInstanceOf(List.class);
    }

    /**
     * Every mutating operation on the returned view is rejected.
     */
    @ParameterizedTest(name = "mutation \"{0}\" is rejected")
    @ValueSource(strings = { "add", "remove", "set", "clear" })
    void test_GetExclude_ResultRejectsMutation(final String mutation) {
        // GIVEN
        final ImmutableList<IConceptSetComponentAccessor> result = givenTwoExcludeComponents();
        // WHEN / THEN
        assertThatThrownBy(() -> applyMutation(result, mutation)).isInstanceOf(UnsupportedOperationException.class);
    }

    /**
     * Repeated invocations are consistent/idempotent in content and side effect free.
     */
    @Test
    void test_GetExclude_RepeatedInvocationsReturnEqualLists() {
        // GIVEN
        final ConceptSetComponent only = mock(ConceptSetComponent.class);
        when(wrapped.getExclude()).thenReturn(List.of(only));
        final IConceptSetComponentAccessor cached = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(only, IConceptSetComponentAccessor.class)).thenReturn(cached);
        // WHEN
        final ImmutableList<IConceptSetComponentAccessor> first = accessor.getExclude();
        final ImmutableList<IConceptSetComponentAccessor> second = accessor.getExclude();
        // THEN
        assertThat(second).isEqualTo(first).hasSameHashCodeAs(first);
        verify(cache, times(2)).getAccessor(only, IConceptSetComponentAccessor.class);
    }

    /**
     * A null exclude collection is not guarded against - the NPE surfaces to the caller.
     */
    @Test
    void test_GetExclude_NullExcludeCollection_PropagatesNullPointer() {
        // GIVEN
        when(wrapped.getExclude()).thenAnswer(invocation -> null);
        // WHEN / THEN
        assertThatThrownBy(accessor::getExclude).isInstanceOf(NullPointerException.class);
        verifyNoCacheLookups();
    }

    /**
     * The cache's exception is propagated unchanged - no wrapping/translation occurs.
     */
    @ParameterizedTest(name = "{0}(\"{1}\") is propagated unchanged")
    @MethodSource("cacheFailures")
    void test_GetExclude_CacheFailureIsPropagatedUnchanged(final Class<? extends RuntimeException> failureType, final String message) throws ReflectiveOperationException {
        // GIVEN
        final ConceptSetComponent only = mock(ConceptSetComponent.class);
        when(wrapped.getExclude()).thenReturn(List.of(only));
        final RuntimeException failure = failureType.getDeclaredConstructor(String.class).newInstance(message);
        when(cache.getAccessor(only, IConceptSetComponentAccessor.class)).thenThrow(failure);
        // WHEN / THEN
        assertThatThrownBy(accessor::getExclude).isSameAs(failure).isInstanceOf(failureType).hasMessage(message);
    }

    /**
     * The accessor requires a non-null compose component.
     */
    @Test
    void test_GetExclude_NullComposeComponent_FailsWithNullPointer() {
        // GIVEN / WHEN / THEN: either the constructor or the invocation raises the NPE
        assertThatThrownBy(() -> {
            final ValueSetComposeComponentAccessorR4 broken = new ValueSetComposeComponentAccessorR4(cache, null);
            broken.getExclude();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * {@code Stream.map} is lazy: a null cache is only dereferenced inside the mapper lambda, therefore
     * an empty model returns an empty list while a non-empty model raises an NPE.
     */
    @ParameterizedTest(name = "elements={0}, expectFailure={1}")
    @CsvSource({ "0, false", "1, true" })
    void test_GetExclude_NullCacheIsOnlyDereferencedWhenElementsExist(final int elementCount, final boolean expectFailure) {
        // GIVEN
        final ValueSetComposeComponent realComponent = new ValueSetComposeComponent();
        for (int i = 0; i < elementCount; i++) {
            realComponent.addExclude(mock(ConceptSetComponent.class));
        }
        final ValueSetComposeComponentAccessorR4 nullCacheAccessor = new ValueSetComposeComponentAccessorR4(cache, realComponent);
        forceNullCache(nullCacheAccessor);
        // WHEN / THEN
        if (expectFailure) {
            assertThatThrownBy(nullCacheAccessor::getExclude).isInstanceOf(NullPointerException.class);
        } else {
            assertThat(nullCacheAccessor.getExclude()).isNotNull().isEmpty();
        }
    }

    /**
     * Guava's immutable collector rejects null elements instead of silently filtering them.
     */
    @Test
    void test_GetExclude_CacheReturnsNull_ForSingleElement_ThrowsNullPointer() {
        // GIVEN
        final ConceptSetComponent only = mock(ConceptSetComponent.class);
        when(wrapped.getExclude()).thenReturn(List.of(only));
        when(cache.getAccessor(only, IConceptSetComponentAccessor.class)).thenReturn((IConceptSetComponentAccessor) null);
        // WHEN / THEN
        assertThatThrownBy(accessor::getExclude).isInstanceOf(NullPointerException.class);
    }

    /**
     * The failing pipeline short circuits: resolution stops at the first null producing element.
     */
    @Test
    void test_GetExclude_StopsAtTheFirstNullProducingElement() {
        // GIVEN
        final ConceptSetComponent first = mock(ConceptSetComponent.class);
        final ConceptSetComponent second = mock(ConceptSetComponent.class);
        final ConceptSetComponent third = mock(ConceptSetComponent.class);
        when(wrapped.getExclude()).thenReturn(List.of(first, second, third));
        final Map<Object, IConceptSetComponentAccessor> resolutionTable = new IdentityHashMap<>();
        final IConceptSetComponentAccessor firstAccessor = mock(IConceptSetComponentAccessor.class);
        resolutionTable.put(first, firstAccessor);
        // 'second' deliberately resolves to null, 'third' is never reached
        when(cache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenAnswer(invocation -> resolutionTable.get(invocation.getArgument(0)));
        // WHEN / THEN
        assertThatThrownBy(accessor::getExclude).isInstanceOf(NullPointerException.class);
        verify(cache, times(2)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
    }

    /**
     * The null rejection of the collector only triggers for elements that are actually produced.
     */
    @Test
    void test_GetExclude_EmptyModel_ToleratesNullReturningCache() {
        // GIVEN
        lenient().when(cache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn((IConceptSetComponentAccessor) null);
        // WHEN
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // THEN
        assertThat(result).isNotNull().isEmpty();
        verifyNoCacheLookups();
    }

    /**
     * Evaluation stops after the failing element and no partially populated list leaks out.
     */
    @Test
    void test_GetExclude_FailureInMiddleOfCollection_StopsEvaluation() {
        // GIVEN
        final ConceptSetComponent first = mock(ConceptSetComponent.class);
        final ConceptSetComponent second = mock(ConceptSetComponent.class);
        final ConceptSetComponent third = mock(ConceptSetComponent.class);
        when(wrapped.getExclude()).thenReturn(List.of(first, second, third));
        final RuntimeException boom = new RuntimeException("boom");
        final Map<Object, IConceptSetComponentAccessor> resolutionTable = new IdentityHashMap<>();
        resolutionTable.put(first, mock(IConceptSetComponentAccessor.class));
        resolutionTable.put(third, mock(IConceptSetComponentAccessor.class));
        when(cache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenAnswer(invocation -> {
            final Object element = invocation.getArgument(0);
            if (element == second) {
                throw boom;
            }
            return resolutionTable.get(element);
        });
        // WHEN / THEN
        assertThatThrownBy(accessor::getExclude).isSameAs(boom);
        verify(cache, times(2)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
    }

    /**
     * A null entry of the FHIR list is forwarded verbatim to the cache - no null filtering happens.
     */
    @Test
    void test_GetExclude_NullEntryIsForwardedVerbatimToTheCache() {
        // GIVEN
        final ConceptSetComponent valid = mock(ConceptSetComponent.class);
        when(wrapped.getExclude()).thenReturn(Arrays.asList(valid, null));
        final IConceptSetComponentAccessor validAccessor = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(valid, IConceptSetComponentAccessor.class)).thenReturn(validAccessor);
        // WHEN / THEN
        assertThatThrownBy(accessor::getExclude).isInstanceOf(NullPointerException.class);
        verify(cache).getAccessor(isNull(), eq(IConceptSetComponentAccessor.class));
    }

    /**
     * A foreign object (wrong runtime type) is passed untouched to the cache; the cache's validation
     * exception propagates - the accessor performs no type checks of its own.
     */
    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void test_GetExclude_ForeignElementIsPassedUntouchedToTheCache() {
        // GIVEN
        final Object foreignElement = new Object();
        final List rawElements = new ArrayList();
        rawElements.add(foreignElement);
        when(wrapped.getExclude()).thenReturn(rawElements);
        final IllegalArgumentException failure = new IllegalArgumentException("Cannot create accessor for " + foreignElement.getClass());
        when(cache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenAnswer(invocation -> {
            if (invocation.getArgument(0) != foreignElement) {
                throw new AssertionError("Unexpected element handed over to the cache");
            }
            throw failure;
        });
        // WHEN / THEN
        assertThatThrownBy(accessor::getExclude).isSameAs(failure);
    }

    /**
     * Duplicates are preserved (not de-duplicated) and keep their positions.
     */
    @Test
    void test_GetExclude_DuplicateElementsArePreserved() {
        // GIVEN
        final ConceptSetComponent duplicated = mock(ConceptSetComponent.class);
        when(wrapped.getExclude()).thenReturn(Arrays.asList(duplicated, duplicated));
        final IConceptSetComponentAccessor shared = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(duplicated, IConceptSetComponentAccessor.class)).thenReturn(shared);
        // WHEN
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // THEN
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(shared);
        assertThat(result.get(1)).isSameAs(shared);
    }

    /**
     * Element wise equals/hashCode contract of the returned list for equal-but-not-identical inputs.
     */
    @Test
    void test_GetExclude_EqualButDistinctElementsYieldAnEqualResult() {
        // GIVEN two distinct but structurally equal FHIR components
        final ConceptSetComponent first = new ConceptSetComponent();
        final ConceptSetComponent second = new ConceptSetComponent();
        when(wrapped.getExclude()).thenReturn(List.of(first, second));
        final Map<Object, IConceptSetComponentAccessor> resolutionTable = new IdentityHashMap<>();
        final IConceptSetComponentAccessor firstAccessor = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor secondAccessor = mock(IConceptSetComponentAccessor.class);
        resolutionTable.put(first, firstAccessor);
        resolutionTable.put(second, secondAccessor);
        when(cache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenAnswer(invocation -> resolutionTable.get(invocation.getArgument(0)));
        // WHEN
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        // THEN
        final ImmutableList<IConceptSetComponentAccessor> expected = ImmutableList.of(firstAccessor, secondAccessor);
        assertThat(result).isEqualTo(expected);
        assertThat(result).hasSameHashCodeAs(expected);
        assertThat(result.get(0)).isNotSameAs(result.get(1));
    }

    /**
     * No defensive copy is taken, therefore iterator/stream level failures surface directly.
     */
    @Test
    void test_GetExclude_CorruptedModelPropagatesConcurrentModification() {
        // GIVEN a list which fails as soon as it is streamed
        final List<ConceptSetComponent> corrupted = new ArrayList<>() {

            private static final long serialVersionUID = 1L;

            @Override
            public Stream<ConceptSetComponent> stream() {
                throw new ConcurrentModificationException("modified while being read");
            }
        };
        when(wrapped.getExclude()).thenReturn(corrupted);
        // WHEN / THEN
        assertThatThrownBy(accessor::getExclude).isInstanceOf(ConcurrentModificationException.class).hasMessageContaining("modified while being read");
        verifyNoCacheLookups();
    }

    /**
     * Neither the R4 model nor unrelated cache functionality is touched by the read-only accessor.
     */
    @Test
    void test_GetExclude_DoesNotModifyTheUnderlyingModel() {
        // GIVEN
        final ConceptSetComponent first = mock(ConceptSetComponent.class);
        final ConceptSetComponent second = mock(ConceptSetComponent.class);
        final List<ConceptSetComponent> exclude = new ArrayList<>(List.of(first, second));
        when(wrapped.getExclude()).thenReturn(exclude);
        stubIdentityBasedCache();
        // WHEN
        accessor.getExclude();
        // THEN
        assertThat(exclude).hasSize(2);
        assertThat(exclude.get(0)).isSameAs(first);
        assertThat(exclude.get(1)).isSameAs(second);
        verify(wrapped).getExclude();
        verifyNoMoreInteractions(wrapped);
        verify(cache, times(2)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
        verifyNoMoreInteractions(cache);
    }

    /**
     * Ten consecutive invocations re-compute the mapping (no memoization/snapshotting).
     */
    @Test
    void test_GetExclude_RecomputesTheMappingOnEveryInvocation() {
        // GIVEN
        final ConceptSetComponent only = mock(ConceptSetComponent.class);
        when(wrapped.getExclude()).thenReturn(List.of(only));
        final IConceptSetComponentAccessor cached = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(only, IConceptSetComponentAccessor.class)).thenReturn(cached);
        // WHEN / THEN
        for (int i = 0; i < 10; i++) {
            assertThat(accessor.getExclude()).containsExactly(cached);
        }
        verify(cache, times(10)).getAccessor(only, IConceptSetComponentAccessor.class);
    }

    /**
     * Growing list: the model is re-read on every invocation instead of using a construction snapshot.
     */
    @Test
    void test_GetExclude_RereadsTheModelOnEveryInvocation() {
        // GIVEN a real compose component without any exclude element
        final ValueSetComposeComponent realComponent = new ValueSetComposeComponent();
        final ValueSetComposeComponentAccessorR4 realAccessor = new ValueSetComposeComponentAccessorR4(cache, realComponent);
        assertThat(realAccessor.getExclude()).isEmpty();
        // AND a new exclude component is added afterwards
        final ConceptSetComponent added = mock(ConceptSetComponent.class);
        realComponent.addExclude(added);
        final IConceptSetComponentAccessor addedAccessor = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(added, IConceptSetComponentAccessor.class)).thenReturn(addedAccessor);
        // WHEN / THEN
        assertThat(realAccessor.getExclude()).containsExactly(addedAccessor);
    }

    /**
     * Insertion in the middle changes the order of subsequent reads; old lists stay untouched.
     */
    @Test
    void test_GetExclude_OrderFollowsTheCurrentModelState() {
        // GIVEN
        final ValueSetComposeComponent realComponent = new ValueSetComposeComponent();
        final ConceptSetComponent a = mock(ConceptSetComponent.class);
        final ConceptSetComponent b = mock(ConceptSetComponent.class);
        final ConceptSetComponent c = mock(ConceptSetComponent.class);
        realComponent.addExclude(a);
        realComponent.addExclude(b);
        realComponent.addExclude(c);
        final ValueSetComposeComponentAccessorR4 realAccessor = new ValueSetComposeComponentAccessorR4(cache, realComponent);
        final IConceptSetComponentAccessor accessorA = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor accessorB = mock(IConceptSetComponentAccessor.class);
        final IConceptSetComponentAccessor accessorC = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(a, IConceptSetComponentAccessor.class)).thenReturn(accessorA);
        when(cache.getAccessor(b, IConceptSetComponentAccessor.class)).thenReturn(accessorB);
        when(cache.getAccessor(c, IConceptSetComponentAccessor.class)).thenReturn(accessorC);
        // WHEN the model is read the first time
        final ImmutableList<IConceptSetComponentAccessor> before = realAccessor.getExclude();
        assertThat(before).containsExactly(accessorA, accessorB, accessorC);
        // AND an additional component is inserted in the middle of the live FHIR list
        final ConceptSetComponent inserted = mock(ConceptSetComponent.class);
        final IConceptSetComponentAccessor insertedAccessor = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(inserted, IConceptSetComponentAccessor.class)).thenReturn(insertedAccessor);
        realComponent.getExclude().add(1, inserted);
        // THEN the second read reflects the mutated model while the previous list stays intact
        final ImmutableList<IConceptSetComponentAccessor> after = realAccessor.getExclude();
        assertThat(after).hasSize(4).containsExactly(accessorA, insertedAccessor, accessorB, accessorC);
        assertThat(before).hasSize(3);
    }

    /**
     * Stress boundary: the stream + collect path scales linearly for very large value sets.
     */
    @Test
    void test_GetExclude_LargeCollectionIsProcessedWithinBudget() {
        // GIVEN
        final int size = 10_000;
        final List<ConceptSetComponent> components = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            components.add(new ConceptSetComponent());
        }
        when(wrapped.getExclude()).thenReturn(components);
        final IConceptSetComponentAccessor sharedAccessor = mock(IConceptSetComponentAccessor.class);
        when(cache.getAccessor(any(), eq(IConceptSetComponentAccessor.class))).thenReturn(sharedAccessor);
        // WHEN
        final long start = System.nanoTime();
        final ImmutableList<IConceptSetComponentAccessor> result = accessor.getExclude();
        final Duration elapsed = Duration.ofNanos(System.nanoTime() - start);
        // THEN
        assertThat(result).hasSize(size);
        assertThat(elapsed).isLessThan(Duration.ofSeconds(30));
        verify(cache, times(size)).getAccessor(any(), eq(IConceptSetComponentAccessor.class));
    }

    /**
     * Search, slicing and traversal work as expected for typical consumers.
     */
    @Test
    void test_GetExclude_ReturnedListSupportsTypicalReadOnlyOperations() {
        // GIVEN
        final ImmutableList<IConceptSetComponentAccessor> result = givenTwoExcludeComponents();
        final IConceptSetComponentAccessor second = result.get(1);
        // WHEN / THEN
        assertThat(result).contains(second);
        assertThat(result.indexOf(second)).isEqualTo(1);
        assertThat(result.subList(0, 1)).containsExactly(result.get(0));
        assertThat(result.stream().count()).isEqualTo(2);
        assertThatCode(() -> result.forEach(java.util.Objects::requireNonNull)).doesNotThrowAnyException();
    }

    /**
     * The concrete collection type chosen by the implementation ({@code com.google.common.collect.ImmutableList})
     * is {@link java.io.Serializable} and supports all read-only operations. Serializing the <em>elements</em>
     * itself depends on the accessor implementations and is therefore out of scope here.
     */
    @Test
    void test_GetExclude_ReturnedListIsSerializable() {
        // GIVEN
        final ImmutableList<IConceptSetComponentAccessor> result = givenTwoExcludeComponents();
        // THEN
        assertThat(result).isInstanceOf(java.io.Serializable.class);
        assertThatCode(() -> {
            result.size();
            result.iterator().hasNext();
            result.isEmpty();
        }).doesNotThrowAnyException();
    }
}
