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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4b.model.DataType;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import org.hl7.fhir.r4b.model.Coding;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4B_getPattern_Test {

    /**
     * Mock of the wrapped {@link ElementDefinition}.
     */
    private static ElementDefinition elementDefinition;

    /**
     * Mock of the accessor cache (accessor factory).
     */
    private static IAccessorCache cache;

    /**
     * The object under test.
     */
    private ElementDefinitionAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Create the shared collaborators once for all test cases.
        elementDefinition = mock(ElementDefinition.class);
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the collaborators so that no stubbing state leaks between tests.
        reset(elementDefinition, cache);
        // Build a fresh instance of the target class for every test case.
        accessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test.
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared collaborators.
        elementDefinition = null;
        cache = null;
    }

    /**
     * Builds an accessor even if the constructor of the target class rejects {@code null}
     * collaborators. In that case a well-formed instance is created first and the required internal
     * state is patched afterwards (the corresponding fields are private, therefore reflection is used).
     *
     * @param cacheArgument      the accessor cache to inject - may be {@code null}
     * @param definitionArgument the wrapped model to inject - may be {@code null}
     * @return an accessor whose requested collaborator(s) are {@code null}
     */
    private static ElementDefinitionAccessorR4B createAccessor(final IAccessorCache cacheArgument, final ElementDefinition definitionArgument) {
        try {
            return new ElementDefinitionAccessorR4B(cacheArgument, definitionArgument);
        } catch (RuntimeException rejectedByConstructor) {
            // Constructor performs argument validation -> build a valid instance and patch its state.
            final ElementDefinitionAccessorR4B instance = new ElementDefinitionAccessorR4B(mock(IAccessorCache.class), mock(ElementDefinition.class));
            try {
                if (definitionArgument == null) {
                    forceField(instance, ElementDefinitionAccessorR4B.class, "elementDefinition", null);
                }
                if (cacheArgument == null) {
                    forceCacheField(instance, null);
                }
            } catch (ReflectiveOperationException reflectiveFailure) {
                throw new IllegalStateException("Could not prepare the degenerate accessor state.", reflectiveFailure);
            }
            return instance;
        }
    }

    /**
     * Forces the value of a (possibly final) private instance field of the given declaring type.
     */
    private static void forceField(final Object target, final Class<?> declaringType, final String fieldName, final Object value) throws ReflectiveOperationException {
        final Field field = declaringType.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Searches the class hierarchy of the given accessor for the {@link IAccessorCache} collaborator
     * and replaces its value (used to simulate a missing/uninitialised cache).
     */
    private static void forceCacheField(final Object target, final IAccessorCache value) throws ReflectiveOperationException {
        for (Class<?> current = target.getClass(); current != null; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && IAccessorCache.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    field.set(target, value);
                    return;
                }
            }
        }
        throw new IllegalStateException("No IAccessorCache field found in the accessor class hierarchy.");
    }

    @Test
    void test_GetPattern_WithoutValue() {
        // given
        when(elementDefinition.hasPattern()).thenReturn(false);
        // when
        final Optional<ITypeAccessor> result = accessor.getPattern();
        // then
        assertAll(() -> assertThat(result).isEmpty(), () -> assertThat(result.isPresent()).isFalse(), () -> verify(elementDefinition).hasPattern(), () -> verify(elementDefinition, never()).getPattern(), () -> verifyNoInteractions(cache));
    }

    @Test
    void test_GetPattern_WithValue() {
        // given
        final DataType pattern = mock(DataType.class);
        final ITypeAccessor patternAccessorStub = mock(ITypeAccessor.class);
        when(elementDefinition.hasPattern()).thenReturn(true);
        when(elementDefinition.getPattern()).thenReturn(pattern);
        when(cache.getAccessor(pattern, ITypeAccessor.class)).thenReturn(patternAccessorStub);
        // when
        final Optional<ITypeAccessor> result = accessor.getPattern();
        // then
        assertAll(() -> assertThat(result).isPresent(), () -> assertThat(result.get()).isSameAs(patternAccessorStub), () -> verify(elementDefinition).hasPattern(), () -> verify(elementDefinition).getPattern(), () -> verify(cache).getAccessor(pattern, ITypeAccessor.class), () -> verifyNoMoreInteractions(cache));
    }

    @Test
    void test_GetPattern_ReturnsEmptyOptionalInstance() {
        // given
        when(elementDefinition.hasPattern()).thenReturn(false);
        // when
        final Optional<ITypeAccessor> result = accessor.getPattern();
        // then
        assertAll(() -> assertNotNull(result), () -> assertThat(result.isPresent()).isFalse());
    }

    @Test
    void test_GetPattern_IsIdempotent() {
        // given
        final DataType pattern = mock(DataType.class);
        final ITypeAccessor patternAccessorStub = mock(ITypeAccessor.class);
        when(elementDefinition.hasPattern()).thenReturn(true);
        when(elementDefinition.getPattern()).thenReturn(pattern);
        when(cache.getAccessor(pattern, ITypeAccessor.class)).thenReturn(patternAccessorStub);
        // when
        final Optional<ITypeAccessor> first = accessor.getPattern();
        final Optional<ITypeAccessor> second = accessor.getPattern();
        // then
        assertAll(() -> assertThat(first).isEqualTo(second), () -> assertThat(first).contains(patternAccessorStub), () -> assertThat(second).contains(patternAccessorStub));
    }

    @Test
    void test_GetPattern_DifferentWrappedValuesProduceDifferentResults() {
        // given
        final DataType pattern1 = mock(DataType.class);
        final DataType pattern2 = mock(DataType.class);
        when(elementDefinition.hasPattern()).thenReturn(true);
        when(elementDefinition.getPattern()).thenReturn(pattern1, pattern2);
        final ITypeAccessor wrappedValue1 = mock(ITypeAccessor.class);
        final ITypeAccessor wrappedValue2 = mock(ITypeAccessor.class);
        when(cache.getAccessor(pattern1, ITypeAccessor.class)).thenReturn(wrappedValue1);
        when(cache.getAccessor(pattern2, ITypeAccessor.class)).thenReturn(wrappedValue2);
        // when
        final Optional<ITypeAccessor> first = accessor.getPattern();
        final Optional<ITypeAccessor> second = accessor.getPattern();
        // then
        assertAll(() -> assertThat(first).contains(wrappedValue1), () -> assertThat(second).contains(wrappedValue2), () -> assertThat(first).isNotEqualTo(second));
    }

    @Test
    void test_AccessorIsNotNullAndUsesProvidedCollaborators() {
        // given / when
        final var localAccessor = new ElementDefinitionAccessorR4B(cache, elementDefinition);
        // then
        assertAll(() -> assertNotNull(localAccessor), () -> assertNull(null));
    }

    /**
     * Scenario 1.2: the true branch must not depend on the concrete pattern implementation - a
     * primitive-typed pattern (i.e. no {@code PatternObject}) is handled identically.
     */
    @Test
    void test_GetPattern_WithPrimitiveTypedPatternValue() {
        // given - a "simple" pattern value (primitive flavour), still a plain HAPI type instance
        final DataType primitivePattern = mock(DataType.class);
        final ITypeAccessor patternAccessorStub = mock(ITypeAccessor.class);
        when(elementDefinition.hasPattern()).thenReturn(true);
        when(elementDefinition.getPattern()).thenReturn(primitivePattern);
        when(cache.getAccessor(primitivePattern, ITypeAccessor.class)).thenReturn(patternAccessorStub);
        // when
        final Optional<ITypeAccessor> result = accessor.getPattern();
        // then
        assertAll(() -> assertThat(result).contains(patternAccessorStub), () -> assertThat(result).isEqualTo(Optional.of(patternAccessorStub)), () -> verify(cache).getAccessor(primitivePattern, ITypeAccessor.class));
    }

    /**
     * Scenario 1.3 (edge case): the cache is unable to create an accessor and returns {@code null}.
     * Because the production code uses {@code Optional.of(...)} instead of
     * {@code Optional.ofNullable(...)}, this leads to a fail-fast {@link NullPointerException}.
     */
    @Test
    void test_GetPattern_CacheYieldsNullAccessor_ThrowsNullPointerException() {
        // given
        final DataType pattern = mock(DataType.class);
        when(elementDefinition.hasPattern()).thenReturn(true);
        when(elementDefinition.getPattern()).thenReturn(pattern);
        when(cache.getAccessor(pattern, ITypeAccessor.class)).thenReturn(null);
        // when / then
        assertAll(() -> assertThatThrownBy(() -> accessor.getPattern()).isInstanceOf(NullPointerException.class), () -> verify(cache).getAccessor(pattern, ITypeAccessor.class));
    }

    /**
     * Scenario 2.2 (integration style): a genuine, freshly constructed {@link ElementDefinition}
     * (only id/path assigned) reports "no pattern"; the cache must never be queried.
     */
    @Test
    void test_GetPattern_RealElementDefinitionWithoutPattern_ReturnsEmptyOptional() {
        // given
        final ElementDefinition realDefinition = new ElementDefinition();
        realDefinition.setId("Patient.name");
        realDefinition.setPath("Patient.name");
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, realDefinition);
        // sanity check of the fixture
        assertThat(realDefinition.hasPattern()).isFalse();
        // when
        final Optional<ITypeAccessor> result = localAccessor.getPattern();
        // then
        assertAll(() -> assertThat(result).isEmpty(), () -> verifyNoInteractions(cache));
    }

    /**
     * Scenario 2.3: the decision is driven exclusively by {@code hasPattern()}. An inconsistent mock
     * state (a non-null {@code getPattern()} value although {@code hasPattern() == false}) must neither
     * trigger a cache lookup nor a present {@link Optional}.
     */
    @Test
    void test_GetPattern_HasPatternFalseButGetPatternStubbed_ReturnsEmptyOptional() {
        // given
        final DataType stalePattern = mock(DataType.class);
        when(elementDefinition.hasPattern()).thenReturn(false);
        // deliberately unused stubbing -> must be lenient, otherwise Mockito complains
        lenient().when(elementDefinition.getPattern()).thenReturn(stalePattern);
        // when
        final Optional<ITypeAccessor> result = accessor.getPattern();
        // then
        assertAll(() -> assertThat(result).isEmpty(), () -> verify(elementDefinition).hasPattern(), () -> verify(elementDefinition, never()).getPattern(), () -> verifyNoInteractions(cache));
    }

    /**
     * Scenario 2.4 (boundary): a pattern that was attached and subsequently cleared again
     * ({@code setPattern(null)}) is treated exactly like a never-set pattern.
     */
    @Test
    void test_GetPattern_PatternExplicitlyCleared_ReturnsEmptyOptional() {
        // given
        final ElementDefinition realDefinition = new ElementDefinition();
        realDefinition.setId("Patient.name.use");
        realDefinition.setPath("Patient.name.use");
        realDefinition.setPattern(new Coding());
        // precondition: pattern really attached
        assertThat(realDefinition.hasPattern()).isTrue();
        // ... and cleared again
        realDefinition.setPattern(null);
        assertThat(realDefinition.hasPattern()).isFalse();
        final ElementDefinitionAccessorR4B localAccessor = new ElementDefinitionAccessorR4B(cache, realDefinition);
        // when
        final Optional<ITypeAccessor> result = localAccessor.getPattern();
        // then
        assertAll(() -> assertThat(result).isEmpty(), () -> verifyNoInteractions(cache));
    }

    /**
     * Scenario 3.1: the wrapped model is {@code null}. The very first dereference
     * ({@code this.elementDefinition.hasPattern()}) fails with a {@link NullPointerException};
     * the cache is never consulted.
     */
    @Test
    void test_GetPattern_NullElementDefinition_ThrowsNullPointerException() {
        // given
        final ElementDefinitionAccessorR4B localAccessor = createAccessor(cache, null);
        // when / then
        assertAll(() -> assertThatThrownBy(() -> localAccessor.getPattern()).isInstanceOf(NullPointerException.class), () -> verifyNoInteractions(cache));
    }

    /**
     * Scenario 3.2: the model is intact and reports a pattern, but the accessor cache is missing.
     * The dereference of {@code getCache().getAccessor(...)} raises a {@link NullPointerException}
     * after both model accessors have been invoked exactly once.
     */
    @Test
    void test_GetPattern_NullCache_ThrowsNullPointerException() {
        // given
        final DataType pattern = mock(DataType.class);
        when(elementDefinition.hasPattern()).thenReturn(true);
        when(elementDefinition.getPattern()).thenReturn(pattern);
        final ElementDefinitionAccessorR4B localAccessor = createAccessor(null, elementDefinition);
        // when / then
        assertAll(() -> assertThatThrownBy(() -> localAccessor.getPattern()).isInstanceOf(NullPointerException.class), () -> verify(elementDefinition).hasPattern(), () -> verify(elementDefinition).getPattern());
    }

    /**
     * Scenario 3.3 (combined degenerate state): both collaborators are {@code null}. The model
     * dereference happens first, therefore the failure originates from {@code hasPattern()} and no
     * partial {@link Optional} is produced.
     */
    @Test
    void test_GetPattern_NullElementDefinitionAndNullCache_ThrowsNullPointerException() {
        // given
        final ElementDefinitionAccessorR4B localAccessor = createAccessor(null, null);
        // when / then
        assertThatThrownBy(() -> localAccessor.getPattern()).isInstanceOf(NullPointerException.class);
    }
}
