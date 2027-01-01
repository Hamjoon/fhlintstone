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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.DataType;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.times;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.DecimalType;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.hl7.fhir.r4b.model.Element;
// import org.hl7.fhir.r4.model.Element;
// import org.hl7.fhir.r5.model.Element;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR5_getPattern_Test {

    /**
     * Shared dependency of the target class (accessor cache / factory).
     */
    private static IAccessorCache sharedCache;

    /**
     * The wrapped (mocked) FHIR object handed over to the target class.
     */
    private ElementDefinition wrappedElementDefinition;

    /**
     * The mocked pattern value returned by the wrapped element definition.
     */
    private DataType patternValue;

    /**
     * The mocked accessor which is expected to be delivered by the cache.
     */
    private ITypeAccessor wrappedPatternAccessor;

    /**
     * The instance under test.
     */
    private ElementDefinitionAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is stateless for these tests, therefore a single
        // (shared) mock instance is sufficient for all test cases.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a fresh set of collaborators for every single test case
        wrappedElementDefinition = mock(ElementDefinition.class);
        patternValue = mock(DataType.class);
        wrappedPatternAccessor = mock(ITypeAccessor.class);
        accessor = new ElementDefinitionAccessorR5(sharedCache, wrappedElementDefinition);
        assertNotNull(accessor, "The accessor under test must not be null.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release all references so that no state leaks into other test cases
        accessor = null;
        wrappedPatternAccessor = null;
        patternValue = null;
        wrappedElementDefinition = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    /**
     * Puts the wrapped element definition into the state "a pattern is populated" and returns the
     * very same {@link Element} instance which {@code ElementDefinition#getPattern()} yields.
     *
     * @return the mocked pattern element handed back by the wrapped element definition
     */
//     private Element givenPopulatedPattern() {
//         final DataType patternValueMock = mock(DataType.class);
//         when(wrappedElementDefinition.hasPattern()).thenReturn(true);
//         when(wrappedElementDefinition.getPattern()).thenReturn(patternValueMock);
//         return patternValueMock;
//     }

    /**
     * Creates an accessor which owns its <b>own</b> (fresh) cache mock. Needed for all scenarios
     * which verify that the cache has <em>not</em> been touched at all - the shared cache mock is
     * reused by several test cases and therefore cannot be inspected for "zero interactions".
     *
     * @param cache the isolated cache mock which should be used by the new accessor
     * @return a freshly instantiated accessor under test
     */
    private ElementDefinitionAccessorR5 givenAccessorWithIsolatedCache(final IAccessorCache cache) {
        return new ElementDefinitionAccessorR5(cache, wrappedElementDefinition);
    }

    /**
     * Forces the private field {@code elementDefinition} of the target class to a given value.
     * Used exclusively to reproduce broken/invalid internal state which cannot be produced through
     * the public API.
     *
     * @param target          the accessor whose internal state shall be manipulated
     * @param elementDefinition the value which shall be injected (may be {@literal null})
     * @throws ReflectiveOperationException if the reflective access fails
     */
    private static void forceElementDefinition(final ElementDefinitionAccessorR5 target, final ElementDefinition elementDefinition) throws ReflectiveOperationException {
        final Field field = ElementDefinitionAccessorR5.class.getDeclaredField("elementDefinition");
        field.setAccessible(true);
        field.set(target, elementDefinition);
    }

    /**
     * Supplies the different FHIR value types which may be used inside a pattern element.
     *
     * @return the parameter stream for {@link #test_GetPattern_ForDifferentFhirValueTypes(String, Class)}
     */
    static Stream<Arguments> providePatternValueTypes() {
        return Stream.of(Arguments.of("primitive string pattern", StringType.class), Arguments.of("primitive decimal pattern", DecimalType.class), Arguments.of("primitive boolean pattern", BooleanType.class), Arguments.of("complex coding pattern", Coding.class));
    }

    @Test
    void test_GetPattern_WithoutValue() {
        // Given
        final ElementDefinition bareDefinition = new ElementDefinition();
        bareDefinition.setId("ElementDefinition.id");
        bareDefinition.setPath("Patient.name.family");
        bareDefinition.setMin(0);
        bareDefinition.setMax("1");
        final IAccessorCache isolatedCache = mock(IAccessorCache.class);
        final ElementDefinitionAccessorR5 isolatedAccessor = new ElementDefinitionAccessorR5(isolatedCache, bareDefinition);
        // When
        final Optional<ITypeAccessor> result = isolatedAccessor.getPattern();
        // Then
        assertThat(bareDefinition.hasPattern()).isFalse();
        assertThat(result).isEmpty();
        assertThat(result).isNotPresent();
        verifyNoInteractions(isolatedCache);
    }

    @Test
    void test_GetPattern_WithValue() {
        // Given
        when(wrappedElementDefinition.hasPattern()).thenReturn(true);
        when(wrappedElementDefinition.getPattern()).thenReturn(patternValue);
        when(sharedCache.getAccessor(eq(patternValue), eq(ITypeAccessor.class))).thenReturn(wrappedPatternAccessor);
        // When
        final Optional<ITypeAccessor> result = accessor.getPattern();
        // Then
        assertThat(result).isPresent();
        assertThat(result).contains(wrappedPatternAccessor);
        verify(wrappedElementDefinition).getPattern();
        verify(sharedCache).getAccessor(patternValue, ITypeAccessor.class);
    }

    @Test
    void test_GetPattern_CacheIsQueriedExactlyOnce() {
        // Given
        when(wrappedElementDefinition.hasPattern()).thenReturn(true);
        when(wrappedElementDefinition.getPattern()).thenReturn(patternValue);
        when(sharedCache.getAccessor(any(DataType.class), eq(ITypeAccessor.class))).thenReturn(wrappedPatternAccessor);
        // When
        accessor.getPattern();
        // Then
        verify(sharedCache, times(1)).getAccessor(patternValue, ITypeAccessor.class);
    }

    /**
     * Delegation correctness on the true branch: the cache must be queried with <em>exactly</em> the
     * same {@link Element} instance stored inside the element definition and with the type token
     * {@code ITypeAccessor.class}.
     */
    @Test
    void test_GetPattern_DelegatesToCacheWithTheVerySamePatternInstance() {
        // Given
        final DataType patternValueMock = givenPopulatedPattern();
        when(sharedCache.getAccessor(any(DataType.class), eq(ITypeAccessor.class))).thenReturn(wrappedPatternAccessor);
        // When
        accessor.getPattern();
        // Then - the wrapped definition really hands out the very same instance ...
        assertThat(wrappedElementDefinition.getPattern()).isSameAs(patternValueMock);
        // ... and that very instance (plus the correct type token) is passed to the cache
        verify(sharedCache).getAccessor(same(patternValueMock), eq(ITypeAccessor.class));
        verify(sharedCache).getAccessor(same(patternValueMock), eq(ITypeAccessor.class));
    }

    /**
     * Idempotency on the true branch: repeated invocations return equal, present optionals holding
     * the identical accessor instance and no side effects occur.
     */
    @Test
    void test_GetPattern_IsIdempotent() {
        // Given
        final DataType patternValueMock = givenPopulatedPattern();
        when(sharedCache.getAccessor(eq(patternValueMock), eq(ITypeAccessor.class))).thenReturn(wrappedPatternAccessor);
        // When
        final Optional<ITypeAccessor> firstResult = accessor.getPattern();
        final Optional<ITypeAccessor> secondResult = accessor.getPattern();
        // Then
        assertThat(firstResult).isPresent().contains(wrappedPatternAccessor);
        assertThat(secondResult).isPresent().contains(wrappedPatternAccessor);
        assertThat(firstResult).isEqualTo(secondResult);
        verify(sharedCache, times(2)).getAccessor(patternValueMock, ITypeAccessor.class);
    }

    /**
     * Else branch with an explicitly cleared pattern: resetting the pattern (i.e.
     * {@code setPattern(null)}) makes {@code hasPattern()} evaluate to {@literal false}, therefore
     * an empty optional is returned and no accessor lookup happens.
     */
    @Test
    void test_GetPattern_WithExplicitlyClearedPattern() {
        // Given - the element definition "had" a pattern which has been removed again, so the
        // guard clause evaluates to false
        when(wrappedElementDefinition.hasPattern()).thenReturn(false);
        final IAccessorCache isolatedCache = mock(IAccessorCache.class);
        final ElementDefinitionAccessorR5 isolatedAccessor = givenAccessorWithIsolatedCache(isolatedCache);
        // When
        final Optional<ITypeAccessor> result = isolatedAccessor.getPattern();
        // Then
        assertThat(result).isEmpty();
        verify(wrappedElementDefinition).hasPattern();
        verify(wrappedElementDefinition, never()).getPattern();
        verifyNoInteractions(isolatedCache);
    }

    /**
     * Else branch robustness: other populated elements (here {@code id}/{@code path}) do not
     * influence the result - {@code getPattern()} stays empty and is independent of the other
     * accessors.
     */
    @Test
    void test_GetPattern_RemainsEmptyWhileOtherElementsArePresent() {
        // Given
        when(wrappedElementDefinition.hasPattern()).thenReturn(false);
        when(wrappedElementDefinition.getId()).thenReturn("Patient.name.family");
        when(wrappedElementDefinition.getPath()).thenReturn("Patient.name");
        final IAccessorCache isolatedCache = mock(IAccessorCache.class);
        final ElementDefinitionAccessorR5 isolatedAccessor = givenAccessorWithIsolatedCache(isolatedCache);
        // When
        final Optional<ITypeAccessor> result = isolatedAccessor.getPattern();
        // Then
        assertThat(result).isEmpty();
        // ... while unrelated accessors are still able to deliver their values
        assertThat(isolatedAccessor.getPath()).contains("Patient.name");
        verify(isolatedCache, never()).getAccessor(any(DataType.class), eq(ITypeAccessor.class));
    }

    /**
     * Defensive edge case on the true branch: if the cache cannot resolve the pattern (returns
     * {@literal null}), {@code Optional.of(..)} propagates a {@link NullPointerException} instead of
     * returning an empty optional.
     */
    @Test
    void test_GetPattern_CacheResolvesNull_ThrowsNullPointerExpection() {
        // Given
        final DataType patternValueMock = givenPopulatedPattern();
        when(sharedCache.getAccessor(eq(patternValueMock), eq(ITypeAccessor.class))).thenReturn(null);
        // When / Then
        assertThatThrownBy(() -> accessor.getPattern()).isInstanceOf(NullPointerException.class);
        verify(sharedCache).getAccessor(patternValueMock, ITypeAccessor.class);
    }

    /**
     * Error propagation on the true branch: an exception raised by the cache is not swallowed but
     * rethrown unchanged.
     */
    @Test
    void test_GetPattern_CacheThrowsException_ExceptionPropagates() {
        // Given
        final DataType patternValueMock = givenPopulatedPattern();
        final IllegalArgumentException cacheFailure = new IllegalArgumentException("Unable to resolve accessor for the given pattern.");
        when(sharedCache.getAccessor(eq(patternValueMock), eq(ITypeAccessor.class))).thenThrow(cacheFailure);
        // When / Then
        assertThatThrownBy(() -> accessor.getPattern()).isSameAs(cacheFailure).isInstanceOf(IllegalArgumentException.class).hasMessage("Unable to resolve accessor for the given pattern.");
    }

    /**
     * Null-safety sanity check: a pattern element which holds no meaningful value (an "empty"
     * element) is treated as "no pattern" by FHIR R5 semantics, therefore an empty optional is
     * returned and the cache is not consulted for the pattern.
     */
    @Test
    void test_GetPattern_EmptyPatternElement_YieldsEmptyOptional() {
        // Given - an empty element makes hasPattern() evaluate to false
        when(wrappedElementDefinition.hasPattern()).thenReturn(false);
        final IAccessorCache isolatedCache = mock(IAccessorCache.class);
        final ElementDefinitionAccessorR5 isolatedAccessor = givenAccessorWithIsolatedCache(isolatedCache);
        // When
        final Optional<ITypeAccessor> result = isolatedAccessor.getPattern();
        // Then
        assertThat(result).isEmpty();
        verify(isolatedCache, never()).getAccessor(any(DataType.class), eq(ITypeAccessor.class));
        verifyNoInteractions(isolatedCache);
    }

    /**
     * True branch for various value types: primitive as well as complex patterns are wrapped
     * identically - the concrete value type has no influence on the branching logic. Falsy looking
     * values (e.g. {@code false}) are not mistaken for "no pattern".
     *
     * @param description human readable description of the current scenario
     * @param valueType   the FHIR data type carried by the pattern element
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("providePatternValueTypes")
    void test_GetPattern_ForDifferentFhirValueTypes(final String description, final Class<? extends DataType> valueType) {
        // Given
        final DataType typedValue = mock(valueType);
        // The accessor never inspects the value itself - the concrete type only documents the
        // scenario (e.g. new Element(new StringType("abc"))).
        when(wrappedElementDefinition.hasPattern()).thenReturn(true);
        when(wrappedElementDefinition.getPattern()).thenReturn(typedValue);
        when(sharedCache.getAccessor(eq(typedValue), eq(ITypeAccessor.class))).thenReturn(wrappedPatternAccessor);
        // When
        final Optional<ITypeAccessor> result = accessor.getPattern();
        // Then
        assertThat(result).describedAs(description).isPresent().contains(wrappedPatternAccessor);
        verify(sharedCache).getAccessor(typedValue, ITypeAccessor.class);
    }

    /**
     * Uncovered exception scenario: the accessor holds a {@literal null} element definition. The
     * guard clause dereferences the field immediately, therefore a {@link NullPointerException} is
     * thrown instead of silently returning an empty optional.
     *
     * @throws ReflectiveOperationException if the internal state cannot be manipulated
     */
    @Test
    void test_GetPattern_NullElementDefinition_ThrowsNullPointerExpection() throws ReflectiveOperationException {
        // Given
        final IAccessorCache isolatedCache = mock(IAccessorCache.class);
        final ElementDefinitionAccessorR5 isolatedAccessor = givenAccessorWithIsolatedCache(isolatedCache);
        forceElementDefinition(isolatedAccessor, null);
        // When / Then
        assertThatThrownBy(() -> isolatedAccessor.getPattern()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(isolatedCache);
    }

    /**
     * Repeat-invocation variant of the null element definition scenario: every single invocation
     * throws the very same kind of exception, proving that neither memoisation nor defensive null
     * handling exists.
     *
     * @throws ReflectiveOperationException if the internal state cannot be manipulated
     */
    @Test
    void test_GetPattern_NullElementDefinition_AlwaysThrowsOnRepeatedInvocation() throws ReflectiveOperationException {
        // Given
        final IAccessorCache isolatedCache = mock(IAccessorCache.class);
        final ElementDefinitionAccessorR5 isolatedAccessor = givenAccessorWithIsolatedCache(isolatedCache);
        forceElementDefinition(isolatedAccessor, null);
        // When / Then
        assertThatThrownBy(() -> isolatedAccessor.getPattern()).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> isolatedAccessor.getPattern()).isInstanceOf(NullPointerException.class);
        // The accessor stays in the same broken state - no lazy initialisation masks the error
        forceElementDefinition(isolatedAccessor, null);
        assertThatThrownBy(() -> isolatedAccessor.getPattern()).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(isolatedCache);
    }
}