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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.Type;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.times;
import java.lang.reflect.Field;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.UriType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4_getPattern_Test {

    /**
     * Shared (immutable) fixture state created once per class.
     */
    private static IAccessorCache sharedCache;

    /**
     * State recreated for every single test.
     */
    private ElementDefinition wrapped;

    private IAccessorCache cache;

    private ElementDefinitionAccessorR4 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Nothing global has to be prepared, but a reusable cache instance is
        // created here so that subclasses / further tests may rely on it.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: the wrapped model object and the accessor factory
        wrapped = mock(ElementDefinition.class);
        cache = mock(IAccessorCache.class);
        accessor = new ElementDefinitionAccessorR4(cache, wrapped);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that no mock leaks into another test
        accessor = null;
        cache = null;
        wrapped = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    static Stream<Arguments> elementDefinitionsLackingAPattern() {
        return Stream.of(Arguments.of("no pattern assigned at all (pattern stays null)", definitionWithoutPattern()), Arguments.of("pattern explicitly cleared back to null", definitionWithClearedPattern()), Arguments.of("non-null but semantically empty StringType pattern", definitionWithEmptyPattern()));
    }

    static Stream<Arguments> elementDefinitionsContainingAPattern() {
        return Stream.of(Arguments.of("primitive StringType pattern", definitionWithPattern(new StringType("John Doe"))), Arguments.of("complex Coding pattern", definitionWithPattern(new Coding("http://terminology.hl7.org/CodeSystem/v2-0001", "N", "Administrative Sex"))), Arguments.of("BooleanType pattern", definitionWithPattern(new BooleanType(true))), Arguments.of("numeric DecimalType pattern", definitionWithPattern(new DecimalType("3.14159"))), Arguments.of("StringType with special characters / unicode", definitionWithPattern(new StringType("\u0000 \"'\\ <>& \u00e9\u00e8\u00fc \u65e5\u672c\u8a9e"))));
    }

    /**
     * A minimal, valid element definition that carries no pattern.
     */
    private static ElementDefinition definitionWithoutPattern() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name");
        elementDefinition.setMin(0);
        elementDefinition.setMax("*");
        return elementDefinition;
    }

    /**
     * A pattern is assigned and immediately cleared again (back to {@code null}).
     */
    private static ElementDefinition definitionWithClearedPattern() {
        final ElementDefinition elementDefinition = definitionWithoutPattern();
        elementDefinition.setPattern(new StringType("abc"));
        elementDefinition.setPattern(null);
        return elementDefinition;
    }

    /**
     * A non-null but semantically empty pattern ({@code isEmpty() == true}).
     */
    private static ElementDefinition definitionWithEmptyPattern() {
        final ElementDefinition elementDefinition = definitionWithoutPattern();
        elementDefinition.setPattern(new StringType());
        return elementDefinition;
    }

    /**
     * An element definition carrying the supplied pattern.
     */
    private static ElementDefinition definitionWithPattern(Type pattern) {
        final ElementDefinition elementDefinition = definitionWithoutPattern();
        elementDefinition.setPattern(pattern);
        return elementDefinition;
    }

    @Test
    void test_GetPattern_WithoutValue() {
        // given
        when(wrapped.hasPattern()).thenReturn(false);
        // when
        final Optional<ITypeAccessor> actual = accessor.getPattern();
        // then
        assertThat(actual).isEmpty();
        verify(wrapped).hasPattern();
        verify(wrapped, never()).getPattern();
        verify(cache, never()).getAccessor(any(), eq(ITypeAccessor.class));
    }

    @Test
    void test_GetPattern_WithValue() {
        // given
        final var value = mock(Type.class);
        when(wrapped.hasPattern()).thenReturn(true);
        when(wrapped.getPattern()).thenReturn(value);
        final var wrappedValue = mock(ITypeAccessor.class);
        when(cache.getAccessor(value, ITypeAccessor.class)).thenReturn(wrappedValue);
        // when
        final Optional<ITypeAccessor> actual = accessor.getPattern();
        // then
        assertThat(actual).isPresent();
        assertThat(actual).contains(wrappedValue);
        verify(wrapped).hasPattern();
        verify(wrapped).getPattern();
        verify(cache).getAccessor(value, ITypeAccessor.class);
    }

    @Test
    void test_GetPattern_WithRealModelObject() {
        // given - a real (non mocked) model element carrying a pattern
        final var pattern = new StringType("Lorem ipsum");
        final var elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Lorem.ipsum");
        elementDefinition.setPattern(pattern);
        final var localCache = mock(IAccessorCache.class);
        final var wrappedValue = mock(ITypeAccessor.class);
        when(localCache.getAccessor(eq(pattern), eq(ITypeAccessor.class))).thenReturn(wrappedValue);
        final var localAccessor = new ElementDefinitionAccessorR4(localCache, elementDefinition);
        // when
        final Optional<ITypeAccessor> actual = localAccessor.getPattern();
        // then
        assertThat(actual).contains(wrappedValue);
        verify(localCache).getAccessor(pattern, ITypeAccessor.class);
    }

    /**
     * Normal branch coverage: an {@link ElementDefinition} without any pattern must yield an empty
     * {@link Optional} instead of a wrapped accessor and the cache must never be consulted.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("elementDefinitionsLackingAPattern")
    void testGetPatternReturnsEmptyWhenPatternIsAbsent(String scenario, ElementDefinition elementDefinition) {
        // given - precondition: the HAPI model itself reports "no pattern"
        assertThat(elementDefinition.hasPattern()).isFalse();
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final ElementDefinitionAccessorR4 localAccessor = new ElementDefinitionAccessorR4(localCache, elementDefinition);
        // when
        final Optional<ITypeAccessor> actual = localAccessor.getPattern();
        // then
        assertThat(actual).isEmpty();
        assertThat(actual.isPresent()).isFalse();
        assertThatThrownBy(actual::get).isInstanceOf(NoSuchElementException.class);
        // no lookup on the cache is performed at all
        verify(localCache, never()).getAccessor(any(), eq(ITypeAccessor.class));
    }

    /**
     * Happy path for several {@link Type} flavours: the Optional must be populated with whatever the
     * accessor cache produced and the cache must receive <em>exactly</em> the pattern instance that
     * was stored in the {@link ElementDefinition}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("elementDefinitionsContainingAPattern")
    void testGetPatternReturnsTypeAccessorWhenPatternIsPresent(String scenario, ElementDefinition elementDefinition) {
        // given
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final ITypeAccessor stubAccessor = mock(ITypeAccessor.class);
        when(localCache.getAccessor(any(), eq(ITypeAccessor.class))).thenReturn(stubAccessor);
        final ElementDefinitionAccessorR4 localAccessor = new ElementDefinitionAccessorR4(localCache, elementDefinition);
        // when
        final Optional<ITypeAccessor> actual = localAccessor.getPattern();
        // then
        assertThat(actual).isPresent();
        assertThat(actual).contains(stubAccessor);
        // identity check: the very same pattern object is forwarded to the cache
        verify(localCache).getAccessor(same(elementDefinition.getPattern()), eq(ITypeAccessor.class));
    }

    /**
     * Collaboration test: proves the method forwards the pattern object and the
     * {@code ITypeAccessor.class} token to the cache and returns exactly what the cache produces.
     */
    @Test
    void testGetPatternDelegatesToAccessorCache() {
        // given
        final var pattern = new UriType("http://example.org/fhir/StructureDefinition/x");
        final var elementDefinition = definitionWithPattern(pattern);
        final IAccessorCache cacheStub = mock(IAccessorCache.class);
        final ITypeAccessor stubAccessor = mock(ITypeAccessor.class);
        when(cacheStub.getAccessor(same(pattern), eq(ITypeAccessor.class))).thenReturn(stubAccessor);
        final var localAccessor = new ElementDefinitionAccessorR4(cacheStub, elementDefinition);
        // when
        final Optional<ITypeAccessor> actual = localAccessor.getPattern();
        // then
        assertThat(actual).contains(stubAccessor);
        assertThat(actual.get()).isSameAs(stubAccessor);
        verify(cacheStub, times(1)).getAccessor(same(pattern), eq(ITypeAccessor.class));
    }

    /**
     * Negative / robustness case: when the cache cannot resolve an accessor (returns {@code null})
     * the method does not guard against it - {@link Optional#of(Object)} blows up with a
     * {@link NullPointerException}.
     */
    @Test
    void testGetPatternPropagatesNullResultOfTheAccessorCache() {
        // given
        final var pattern = new IntegerType();
        pattern.setValue(42);
        final var elementDefinition = definitionWithPattern(pattern);
        final IAccessorCache cacheStub = mock(IAccessorCache.class);
        when(cacheStub.getAccessor(same(pattern), eq(ITypeAccessor.class))).thenReturn(null);
        final var localAccessor = new ElementDefinitionAccessorR4(cacheStub, elementDefinition);
        // when / then
        assertThatThrownBy(localAccessor::getPattern).isInstanceOf(NullPointerException.class);
        verify(cacheStub).getAccessor(same(pattern), eq(ITypeAccessor.class));
    }

    /**
     * Idempotency check: repeated calls are stable, do not consume/mutate state and always delegate
     * to the cache with the same pattern instance.
     */
    @Test
    void testGetPatternIsIdempotentOnRepeatedInvocation() {
        // given
        final var pattern = new StringType("first");
        final var elementDefinition = definitionWithPattern(pattern);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final ITypeAccessor stubAccessor = mock(ITypeAccessor.class);
        when(localCache.getAccessor(any(), eq(ITypeAccessor.class))).thenReturn(stubAccessor);
        final var localAccessor = new ElementDefinitionAccessorR4(localCache, elementDefinition);
        // when - two consecutive calls without any mutation in between
        final Optional<ITypeAccessor> first = localAccessor.getPattern();
        final Optional<ITypeAccessor> second = localAccessor.getPattern();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains(stubAccessor);
        assertThat(second).contains(stubAccessor);
        verify(localCache, times(2)).getAccessor(same(pattern), eq(ITypeAccessor.class));
    }

    /**
     * State-dependency check: the result is computed per invocation from the current state of the
     * wrapped {@link ElementDefinition} and is therefore not cached inside the accessor.
     */
    @Test
    void testGetPatternReflectsStateChangesOfTheWrappedElementDefinition() {
        // given - accessor built for an element without pattern
        final var elementDefinition = definitionWithoutPattern();
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final ITypeAccessor stubAccessor = mock(ITypeAccessor.class);
        when(localCache.getAccessor(any(), eq(ITypeAccessor.class))).thenReturn(stubAccessor);
        final var localAccessor = new ElementDefinitionAccessorR4(localCache, elementDefinition);
        // when - first call happens before the pattern exists
        final Optional<ITypeAccessor> before = localAccessor.getPattern();
        // and - the pattern is added afterwards
        final var pattern = new StringType("second");
        elementDefinition.setPattern(pattern);
        final Optional<ITypeAccessor> after = localAccessor.getPattern();
        // then
        assertThat(before).isEmpty();
        assertThat(after).isPresent();
        assertThat(after).contains(stubAccessor);
        // the cache was only ever asked for the newly added pattern
        verify(localCache).getAccessor(same(pattern), eq(ITypeAccessor.class));
    }

    /**
     * Cross-method isolation: {@code getPattern()} must only expose the pattern component and never
     * confuse it with the {@code fixed} component.
     */
    @Test
    void testGetPatternDoesNotExposeTheFixedComponent() {
        // given
        final var pattern = new StringType("keep");
        final var fixed = new StringType("other");
        final var elementDefinition = definitionWithoutPattern();
        elementDefinition.setPattern(pattern);
        elementDefinition.setFixed(fixed);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final ITypeAccessor patternAccessor = mock(ITypeAccessor.class);
        final ITypeAccessor fixedAccessor = mock(ITypeAccessor.class);
        when(localCache.getAccessor(same(pattern), eq(ITypeAccessor.class))).thenReturn(patternAccessor);
        when(localCache.getAccessor(same(fixed), eq(ITypeAccessor.class))).thenReturn(fixedAccessor);
        final var localAccessor = new ElementDefinitionAccessorR4(localCache, elementDefinition);
        // when
        final Optional<ITypeAccessor> actualPattern = localAccessor.getPattern();
        final Optional<ITypeAccessor> actualFixed = localAccessor.getFixed();
        // then
        assertThat(actualPattern).contains(patternAccessor);
        assertThat(actualFixed).contains(fixedAccessor);
        assertThat(actualPattern).isNotEqualTo(actualFixed);
        assertThat(actualPattern.get()).isNotSameAs(actualFixed.get());
    }

    /**
     * Null-object scenario: the focal method unconditionally dereferences the stored
     * {@link ElementDefinition}; a missing definition must surface as an exception (either raised by
     * the constructor or by the method itself) rather than as an empty {@link Optional}.
     */
    @Test
    void testGetPatternFailsWhenElementDefinitionIsMissing() {
        // when - building an accessor without any model object and invoking the focal method
        final Throwable thrown = catchThrowable(() -> new ElementDefinitionAccessorR4(cache, null).getPattern());
        // then
        assertThat(thrown).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
        // the cache is never consulted
        verify(cache, never()).getAccessor(any(), eq(ITypeAccessor.class));
    }

    /**
     * Defensive robustness case: even though the field is conceptually immutable, forcing it to
     * {@code null} reflectively proves that the method has no null-guard.
     */
    @Test
    void testGetPatternThrowsNullPointerWhenStoredElementDefinitionIsNulledReflectively() throws Exception {
        // given - a fully valid accessor
        final var elementDefinition = definitionWithPattern(new StringType("abc"));
        final var localAccessor = new ElementDefinitionAccessorR4(cache, elementDefinition);
        // and - the private final field is forcibly reset to null
        final Field field = ElementDefinitionAccessorR4.class.getDeclaredField("elementDefinition");
        field.setAccessible(true);
        field.set(localAccessor, null);
        // when / then
        assertThatThrownBy(localAccessor::getPattern).isInstanceOf(NullPointerException.class);
        verify(cache, never()).getAccessor(any(), eq(ITypeAccessor.class));
    }
}
