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
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class ValueSetAccessorR4_getCompose_Test {

    /**
     * Shared (stateless) dependency of the object under test.
     */
    private static IAccessorCache cache;

    /**
     * Mock of the wrapped HAPI resource.
     */
    @Mock
    private ValueSet wrapped;

    /**
     * Object under test.
     */
    private ValueSetAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used as a collaborator/factory, therefore a
        // lightweight mock is sufficient here. It is shared by all test cases
        // because no state is kept inside of it.
        cache = mock(IAccessorCache.class);
        assertNotNull(cache);
    }

    @BeforeEach
    void setupBeforeEach() {
        // "given": build the object under test with its constructor arguments
        accessor = new ValueSetAccessorR4(cache, wrapped);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        // Make sure no stubbing/interaction leaks into the next test case
        reset(wrapped, cache);
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Creates a brand new {@link ValueSet} carrying a populated compose element (includes, excludes and
     * filters), i.e. {@code hasCompose() == true}.
     */
//     private static ValueSet newValueSetWithPopulatedCompose() {
//         final ValueSet valueSet = new ValueSet();
//         valueSet.setId("ValueSet/populated");
//         valueSet.setName("Populated ValueSet");
//         valueSet.setUrl("http://example.org/fhir/ValueSet/populated");
//         // Calling getCompose() on a HAPI model element lazily creates the child element, so the
//         // compose element is guaranteed to be non-null afterwards.
//         final ValueSetComposeComponent compose = valueSet.getCompose();
//         compose.addInclude();
//         compose.addExclude();
//         compose.addFilter();
//         return valueSet;
//     }

    /**
     * Creates a brand new {@link ValueSet} with only id/name/url set and <b>no</b> compose element,
     * i.e. {@code hasCompose() == false}.
     */
    private static ValueSet newValueSetWithoutCompose() {
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("ValueSet/plain");
        valueSet.setName("Plain ValueSet");
        valueSet.setUrl("http://example.org/fhir/ValueSet/plain");
        return valueSet;
    }

    @Test
    void test_GetCompose_WithoutValue() {
        // given
        when(wrapped.hasCompose()).thenReturn(false);
        // when
        final Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        // then
        assertAll("empty optional returned", () -> assertThat(result).isPresent().isEmpty(), () -> assertThat(result).isEmpty(), () -> verifyNoInteractions(cache));
    }

    @Test
    void test_GetCompose_WithValue() {
        // given
        final var compose = mock(ValueSetComposeComponent.class);
        final var wrappedValue = mock(IValueSetComposeComponentAccessor.class);
        when(wrapped.hasCompose()).thenReturn(true);
        when(wrapped.getCompose()).thenReturn(compose);
        when(cache.getAccessor(eq(compose), eq(IValueSetComposeComponentAccessor.class))).thenReturn(wrappedValue);
        // when
        final Optional<IValueSetComposeComponentAccessor> result = accessor.getCompose();
        // then
        assertAll("compose accessor returned", () -> assertThat(result).isPresent(), () -> assertThat(result).contains(wrappedValue), () -> verify(cache).getAccessor(compose, IValueSetComposeComponentAccessor.class));
    }

    @Test
    void test_GetCompose_DoesNotTouchCacheIfNoComposeIsPresent() {
        // given
        when(wrapped.hasCompose()).thenReturn(false);
        // when
        accessor.getCompose();
        // then
        verify(cache, never()).getAccessor(org.mockito.ArgumentMatchers.any(), eq(IValueSetComposeComponentAccessor.class));
    }

    @Test
    void test_GetCompose_IsRepeatable() {
        // given
        final var compose = mock(ValueSetComposeComponent.class);
        final var wrappedValue = mock(IValueSetComposeComponentAccessor.class);
        when(wrapped.hasCompose()).thenReturn(true);
        when(wrapped.getCompose()).thenReturn(compose);
        when(cache.getAccessor(eq(compose), eq(IValueSetComposeComponentAccessor.class))).thenReturn(wrappedValue);
        // when
        final var first = accessor.getCompose();
        final var second = accessor.getCompose();
        // then
        assertAll("stable result", () -> assertThat(first).contains(wrappedValue), () -> assertThat(second).contains(wrappedValue), () -> assertThat(first).isEqualTo(second));
    }

    @Test
    void test_GetCompose_WithoutWrappedResource() {
        // given / when / then
        assertThrows(NullPointerException.class, () -> new ValueSetAccessorR4(cache, null).getCompose());
    }

    @Test
    @DisplayName("getCompose(): compose element is present -> present Optional carrying the cached accessor")
    void test_GetCompose_WhenComposeIsPresent_ReturnsPresentOptional() {
        // CASE 1 (+ CASE 3): a ValueSet whose compose element is populated.
        // The accessor must be requested for the *very* compose instance held by the ValueSet and for
        // the accessor type IValueSetComposeComponentAccessor.class.
        final ValueSet valueSet = newValueSetWithPopulatedCompose();
        final ValueSetComposeComponent compose = valueSet.getCompose();
        final IValueSetComposeComponentAccessor cachedAccessor = mock(IValueSetComposeComponentAccessor.class);
        when(cache.getAccessor(eq(compose), eq(IValueSetComposeComponentAccessor.class))).thenReturn(cachedAccessor);
        final ValueSetAccessorR4 underTest = new ValueSetAccessorR4(cache, valueSet);
        // when
        final Optional<IValueSetComposeComponentAccessor> result = underTest.getCompose();
        // then
        assertAll("present Optional carrying the accessor delivered by the cache", () -> assertThat(result.isPresent()).isTrue(), () -> assertThat(result).contains(cachedAccessor), () -> verify(cache).getAccessor(same(compose), eq(IValueSetComposeComponentAccessor.class)));
        // CASE 2 (boundary): HAPI's hasCompose() only checks for a non-null compose element, therefore an
        // empty (but non-null) compose element must still yield a present Optional.
        final ValueSet emptyComposeValueSet = new ValueSet();
        emptyComposeValueSet.setId("ValueSet/empty-compose");
        final ValueSetComposeComponent emptyCompose = new ValueSetComposeComponent();
        emptyComposeValueSet.setCompose(emptyCompose);
        final IValueSetComposeComponentAccessor cachedForEmptyCompose = mock(IValueSetComposeComponentAccessor.class);
        when(cache.getAccessor(eq(emptyCompose), eq(IValueSetComposeComponentAccessor.class))).thenReturn(cachedForEmptyCompose);
        final Optional<IValueSetComposeComponentAccessor> resultForEmptyCompose = new ValueSetAccessorR4(cache, emptyComposeValueSet).getCompose();
        assertAll("an empty compose element is still treated as present", () -> assertThat(emptyComposeValueSet.hasCompose()).isTrue(), () -> assertThat(resultForEmptyCompose).isPresent(), () -> assertThat(resultForEmptyCompose).contains(cachedForEmptyCompose));
    }

    @Test
    @DisplayName("getCompose(): compose element is absent -> empty Optional and the cache is never queried")
    void test_GetCompose_WhenComposeIsAbsent_ReturnsEmptyOptional() {
        // CASE 1: a ValueSet with only id/url/name set - no compose element at all (compose == null).
        final ValueSet valueSet = newValueSetWithoutCompose();
        final ValueSetAccessorR4 underTest = new ValueSetAccessorR4(cache, valueSet);
        // when
        final Optional<IValueSetComposeComponentAccessor> result = underTest.getCompose();
        // then
        assertAll("false branch returns Optional.empty() without touching the cache", () -> assertThat(valueSet.hasCompose()).isFalse(), () -> assertThat(result.isPresent()).isFalse(), () -> assertThat(result).isEmpty(), () -> assertThat(result).isEqualTo(Optional.empty()), () -> verify(cache, never()).getAccessor(any(), eq(IValueSetComposeComponentAccessor.class)), () -> verifyNoInteractions(cache));
        // CASE 2: the compose field exists but is explicitly set to null -> hasCompose() is false as well.
        final ValueSet nullComposeValueSet = new ValueSet();
        nullComposeValueSet.setId("ValueSet/null-compose");
        nullComposeValueSet.setCompose(null);
        final Optional<IValueSetComposeComponentAccessor> resultForNullCompose = new ValueSetAccessorR4(cache, nullComposeValueSet).getCompose();
        assertAll("an explicitly null compose element also yields an empty Optional", () -> assertThat(nullComposeValueSet.hasCompose()).isFalse(), () -> assertThat(resultForNullCompose).isEmpty(), () -> verifyNoInteractions(cache));
    }

    @Test
    @DisplayName("getCompose(): cache interaction, idempotency and exceptional edge cases")
    void test_GetCompose_CacheInteractionAndEdgeCases() {
        // CASE 1: the cache cannot deliver an accessor for the compose element.
        // Optional.of(null) rejects the null value, therefore a NullPointerException is raised.
        final ValueSet withCompose = newValueSetWithPopulatedCompose();
        final IAccessorCache nullReturningCache = mock(IAccessorCache.class);
        when(nullReturningCache.getAccessor(any(), eq(IValueSetComposeComponentAccessor.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> new ValueSetAccessorR4(nullReturningCache, withCompose).getCompose());
        // CASE 2: the delegation to the inherited getCache() happens exactly once with the compose element
        // of the ValueSet and the accessor class IValueSetComposeComponentAccessor.class.
        final IAccessorCache recordingCache = mock(IAccessorCache.class);
        final IValueSetComposeComponentAccessor cachedAccessor = mock(IValueSetComposeComponentAccessor.class);
        final ValueSet delegatingValueSet = newValueSetWithPopulatedCompose();
        when(recordingCache.getAccessor(eq(delegatingValueSet.getCompose()), eq(IValueSetComposeComponentAccessor.class))).thenReturn(cachedAccessor);
        final Optional<IValueSetComposeComponentAccessor> delegated = new ValueSetAccessorR4(recordingCache, delegatingValueSet).getCompose();
        assertAll("delegation to the accessor cache happens exactly once", () -> assertThat(delegated).contains(cachedAccessor), () -> verify(recordingCache, times(1)).getAccessor(same(delegatingValueSet.getCompose()), eq(IValueSetComposeComponentAccessor.class)), () -> verifyNoMoreInteractions(recordingCache));
        // CASE 3: repeated calls for a ValueSet WITH a compose element return equal (identical) values.
        final IAccessorCache stableCache = mock(IAccessorCache.class);
        final IValueSetComposeComponentAccessor stableAccessor = mock(IValueSetComposeComponentAccessor.class);
        final ValueSet stableValueSet = newValueSetWithPopulatedCompose();
        when(stableCache.getAccessor(eq(stableValueSet.getCompose()), eq(IValueSetComposeComponentAccessor.class))).thenReturn(stableAccessor);
        final ValueSetAccessorR4 stableUnderTest = new ValueSetAccessorR4(stableCache, stableValueSet);
        final Optional<IValueSetComposeComponentAccessor> first = stableUnderTest.getCompose();
        final Optional<IValueSetComposeComponentAccessor> second = stableUnderTest.getCompose();
        assertAll("idempotent behaviour for a ValueSet with a compose element", () -> assertThat(first).contains(stableAccessor), () -> assertThat(second).contains(stableAccessor), () -> assertThat(first).isEqualTo(second), () -> verify(stableCache, times(2)).getAccessor(stableValueSet.getCompose(), IValueSetComposeComponentAccessor.class));
        // CASE 4: repeated calls for a ValueSet WITHOUT a compose element always return an empty Optional
        // and the cache stays completely untouched.
        final IAccessorCache idleCache = mock(IAccessorCache.class);
        final ValueSetAccessorR4 idleUnderTest = new ValueSetAccessorR4(idleCache, newValueSetWithoutCompose());
        assertAll("idempotent behaviour for a ValueSet without a compose element", () -> assertThat(idleUnderTest.getCompose()).isEmpty(), () -> assertThat(idleUnderTest.getCompose()).isEmpty(), () -> verifyNoInteractions(idleCache));
        // EDGE CASE (retained from the original suite): a missing wrapped resource is dereferenced
        // immediately while evaluating hasCompose().
        assertThrows(NullPointerException.class, () -> new ValueSetAccessorR4(cache, null).getCompose());
    }

    @Test
    @DisplayName("getCompose(): the presence decision is evaluated lazily on every single call")
    void test_GetCompose_ReflectsLateChangesOfTheComposeElement() {
        // CASE 1: the ValueSet is created WITHOUT a compose element and the accessor is built with it.
        // Adding a compose element afterwards must switch the method from the false branch to the true one.
        final ValueSet valueSet = newValueSetWithoutCompose();
        final IValueSetComposeComponentAccessor cachedAccessor = mock(IValueSetComposeComponentAccessor.class);
        final ValueSetAccessorR4 underTest = new ValueSetAccessorR4(cache, valueSet);
        final Optional<IValueSetComposeComponentAccessor> beforeMutation = underTest.getCompose();
        // the false branch never queries the cache
        verifyNoInteractions(cache);
        valueSet.setCompose(new ValueSetComposeComponent());
        when(cache.getAccessor(eq(valueSet.getCompose()), eq(IValueSetComposeComponentAccessor.class))).thenReturn(cachedAccessor);
        final Optional<IValueSetComposeComponentAccessor> afterMutation = underTest.getCompose();
        assertAll("adding a compose element switches to the true branch", () -> assertThat(beforeMutation).isEmpty(), () -> assertThat(valueSet.hasCompose()).isTrue(), () -> assertThat(afterMutation).contains(cachedAccessor));
        // CASE 2: the reverse transition - removing the compose element makes hasCompose() false again,
        // even though a present Optional has already been returned before.
        final ValueSet removableValueSet = newValueSetWithPopulatedCompose();
        final IValueSetComposeComponentAccessor removableAccessor = mock(IValueSetComposeComponentAccessor.class);
        when(cache.getAccessor(eq(removableValueSet.getCompose()), eq(IValueSetComposeComponentAccessor.class))).thenReturn(removableAccessor);
        final ValueSetAccessorR4 removableUnderTest = new ValueSetAccessorR4(cache, removableValueSet);
        final Optional<IValueSetComposeComponentAccessor> previouslyReturned = removableUnderTest.getCompose();
        removableValueSet.setCompose(null);
        final Optional<IValueSetComposeComponentAccessor> afterRemoval = removableUnderTest.getCompose();
        assertAll("removing the compose element switches back to the false branch", () -> assertThat(previouslyReturned).contains(removableAccessor), () -> assertThat(removableValueSet.hasCompose()).isFalse(), () -> assertThat(afterRemoval).isEmpty(), // the already returned Optional/accessor object is not invalidated
        () -> assertThat(previouslyReturned).contains(removableAccessor));
    }

    @Test
    @DisplayName("getCompose(): accessor cache is unavailable -> NPE only in the true branch")
    void test_GetCompose_WhenAccessorCacheIsUnavailable() {
        // CASE 1: the compose element exists but no cache has been injected, therefore the true branch
        // dereferences the null result of getCache() by calling .getAccessor(...) on it.
        final ValueSet withCompose = newValueSetWithPopulatedCompose();
        final ValueSetAccessorR4 withoutCache = new ValueSetAccessorR4(null, withCompose);
        assertAll("the true branch dereferences the missing accessor cache", () -> assertThat(withCompose.hasCompose()).isTrue(), () -> assertThrows(NullPointerException.class, withoutCache::getCompose));
        // CASE 2 (contrast): without a compose element the null cache is irrelevant - the else branch
        // never dereferences it, so an empty Optional is returned instead of an exception.
        final ValueSetAccessorR4 withoutCacheAndWithoutCompose = new ValueSetAccessorR4(null, newValueSetWithoutCompose());
        final Optional<IValueSetComposeComponentAccessor> result = withoutCacheAndWithoutCompose.getCompose();
        assertAll("the false branch never touches the cache", () -> assertThat(result).isEmpty());
    }
}