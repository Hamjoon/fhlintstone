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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4B_getDifferential_Test {

    /**
     * Type token used for the lookup in the accessor cache.
     */
    private static Class<IStructureDefinitionDifferentialComponentAccessor> differentialAccessorClass;

    /**
     * Dependency of the target class (accessor factory / cache).
     */
    private IAccessorCache cache;

    /**
     * The wrapped (external) resource.
     */
    private StructureDefinition wrapped;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        differentialAccessorClass = IStructureDefinitionDifferentialComponentAccessor.class;
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: the external dependencies of the target class
        cache = mock(IAccessorCache.class);
        wrapped = mock(StructureDefinition.class);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        wrapped = null;
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        differentialAccessorClass = null;
    }

    /**
     * Overwrites the privately held (final) delegate of the accessor - used to simulate a corrupted
     * internal state. Reflection is used because the field is not accessible otherwise.
     */
    private static void overwriteInternalStructureDefinition(final StructureDefinitionAccessorR4B target, final StructureDefinition replacement) throws ReflectiveOperationException {
        final Field field = StructureDefinitionAccessorR4B.class.getDeclaredField("structureDefinition");
        field.setAccessible(true);
        field.set(target, replacement);
    }

    /**
     * Variants of a "non-empty" differential. From the accessor's point of view only the fact that
     * {@code hasDifferential() == true} matters, therefore each variant is represented by a distinct
     * differential instance.
     */
    static Stream<Arguments> presentDifferentialVariants() {
        return Stream.of(Arguments.of("differential containing a single element (path 'id')", mock(StructureDefinitionDifferentialComponent.class)), Arguments.of("differential containing several elements ('id', 'url', 'type')", mock(StructureDefinitionDifferentialComponent.class)), Arguments.of("differential containing only extension/modifier-extension elements", mock(StructureDefinitionDifferentialComponent.class)));
    }

    @Test
    void test_GetDifferential_WithoutValue() {
        // given
        when(wrapped.hasDifferential()).thenReturn(false);
        // when
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();
        // then
        assertThat(result).isEmpty();
        verify(wrapped, never()).getDifferential();
        verifyNoInteractions(cache);
    }

    @Test
    void test_GetDifferential_WithValue() {
        // given
        final var differential = mock(StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(differential);
        final var expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(cache.getAccessor(differential, differentialAccessorClass)).thenReturn(expected);
        // when
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains(expected);
        assertThat(result.get()).isInstanceOf(differentialAccessorClass);
        verify(cache).getAccessor(differential, differentialAccessorClass);
    }

    @Test
    void test_GetDifferential_ReturnsSameResultOnRepeatedInvocation() {
        // given
        final var differential = mock(StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(differential);
        final var expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(cache.getAccessor(differential, differentialAccessorClass)).thenReturn(expected);
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        // when
        final Optional<IStructureDefinitionDifferentialComponentAccessor> first = accessor.getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> second = accessor.getDifferential();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).contains(expected);
    }

    /**
     * Scenario: several flavours of a non-empty differential (single element, multiple elements,
     * extension-only elements). All of them trigger the true branch, because HAPI's
     * {@code Element#hasDifferential()} is {@code true} for any non-null, non-empty composite.
     * Expected: present {@link Optional} containing the cached accessor.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("presentDifferentialVariants")
    void test_GetDifferential_PresentDifferentialVariants(final String scenario, final StructureDefinitionDifferentialComponent differential) {
        // given
        final var expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(differential);
        when(cache.getAccessor(differential, differentialAccessorClass)).thenReturn(expected);
        // when
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();
        // then
        assertThat(result).describedAs(scenario).isPresent();
        assertThat(result).contains(expected);
        verify(cache).getAccessor(same(differential), eq(differentialAccessorClass));
    }

    /**
     * Scenario: delegation contract of the true branch.
     * Expected: {@code getAccessor(...)} is invoked exactly once, with the very same differential
     * instance obtained from the wrapped resource and with the exact target accessor class.
     */
    @Test
    void test_GetDifferential_DelegatesToCacheExactlyOnceWithTheVerySameDifferentialInstance() {
        // given
        final var differential = mock(StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(differential);
        final var expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(cache.getAccessor(differential, differentialAccessorClass)).thenReturn(expected);
        // when
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();
        // then
        assertThat(result).contains(expected);
        verify(cache, times(1)).getAccessor(same(differential), same(differentialAccessorClass));
        verifyNoMoreInteractions(cache);
    }

    /**
     * Scenario: an explicitly assigned but <em>empty</em> differential composite. HAPI reports
     * {@code hasDifferential() == false} for such an empty composite.
     * Expected: treated as "not present" -> {@link Optional#empty()}.
     */
    @Test
    void test_GetDifferential_ExplicitlyAssignedButEmptyDifferential() {
        // given
        when(wrapped.hasDifferential()).thenReturn(false);
        // when
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();
        // then
        assertThat(result).isEmpty();
        verify(wrapped, never()).getDifferential();
        verifyNoInteractions(cache);
    }

    /**
     * Scenario: a fully populated resource (name, url, type, description) without any differential.
     * Expected: {@link Optional#empty()} and short-circuit behaviour - the accessor cache is never
     * queried at all.
     */
    @Test
    void test_GetDifferential_FullyPopulatedResourceWithoutDifferential() {
        // given: a real resource which is populated, but carries no differential
        final StructureDefinition populated = new StructureDefinition().setName("Patient Definition").setUrl("http://hl7.org/fhir/StructureDefinition/Patient").setType("Patient").setDescription("A fully populated resource without any differential.");
        accessor = new StructureDefinitionAccessorR4B(cache, populated);
        // when
        final Optional<IStructureDefinitionDifferentialComponentAccessor> result = accessor.getDifferential();
        // then
        assertThat(result).isEmpty();
        verifyNoInteractions(cache);
    }

    /**
     * Scenario: the cache cannot build an accessor and returns {@code null}.
     * Expected: a {@link NullPointerException}, because the true branch uses {@code Optional.of}
     * (not {@code Optional.ofNullable}) - it must not silently fall back to an empty {@link Optional}.
     */
    @Test
    void test_GetDifferential_CacheReturnsNull_ThrowsNullPointerException() {
        // given
        final var differential = mock(StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(differential);
        when(cache.getAccessor(differential, differentialAccessorClass)).thenReturn(null);
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        // when / then
        assertThatThrownBy(accessor::getDifferential).isInstanceOf(NullPointerException.class);
        verify(cache).getAccessor(differential, differentialAccessorClass);
    }

    /**
     * Scenario: the cache violates the requested type contract and returns a foreign accessor.
     * Expected: a {@link ClassCastException} caused by the implicit checkcast to
     * {@link IStructureDefinitionDifferentialComponentAccessor}.
     */
    @Test
    void test_GetDifferential_CacheReturnsForeignType_ThrowsClassCastException() {
        // given
        final var differential = mock(StructureDefinitionDifferentialComponent.class);
        final IExtensionAccessor wrongAccessor = mock(IExtensionAccessor.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(differential);
        doReturn(wrongAccessor).when(cache).getAccessor(differential, differentialAccessorClass);
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        // when / then
        assertThatThrownBy(accessor::getDifferential).isInstanceOf(ClassCastException.class);
    }

    /**
     * Scenario: infrastructure failure while creating the accessor.
     * Expected: the {@link IllegalStateException} is propagated unchanged - it must not be masked as
     * {@link Optional#empty()}.
     */
    @Test
    void test_GetDifferential_CacheThrows_PropagatesExceptionUnchanged() {
        // given
        final var differential = mock(StructureDefinitionDifferentialComponent.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(differential);
        when(cache.getAccessor(differential, differentialAccessorClass)).thenThrow(new IllegalStateException("accessor creation failed"));
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        // when / then
        assertThatThrownBy(accessor::getDifferential).isInstanceOf(IllegalStateException.class).hasMessage("accessor creation failed");
    }

    /**
     * Scenario: the cache delivers a different accessor instance on every call.
     * Expected: the accessor performs no memoisation of its own - every invocation re-delegates to
     * the cache, so the result always mirrors the current cache content.
     */
    @Test
    void test_GetDifferential_NoMemoisation_EveryInvocationReDelegatesToTheCache() {
        // given
        final var differential = mock(StructureDefinitionDifferentialComponent.class);
        final var first = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        final var second = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(differential);
        when(cache.getAccessor(differential, differentialAccessorClass)).thenReturn(first, second);
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        // when
        final Optional<IStructureDefinitionDifferentialComponentAccessor> resultFirst = accessor.getDifferential();
        final Optional<IStructureDefinitionDifferentialComponentAccessor> resultSecond = accessor.getDifferential();
        // then
        assertThat(resultFirst).contains(first);
        assertThat(resultSecond).contains(second);
        verify(cache, times(2)).getAccessor(same(differential), eq(differentialAccessorClass));
    }

    /**
     * Scenario: the accessor is built with a {@code null} delegate.
     * Expected: a {@link NullPointerException} while evaluating
     * {@code this.structureDefinition.hasDifferential()}; the cache is never touched.
     */
    @Test
    void test_GetDifferential_NullStructureDefinition_ThrowsNullPointerException() {
        // given
        accessor = new StructureDefinitionAccessorR4B(cache, null);
        // when / then
        assertThatThrownBy(accessor::getDifferential).isInstanceOf(NullPointerException.class);
        verifyNoInteractions(cache);
    }

    /**
     * Scenario: a working accessor whose internal delegate is subsequently corrupted to {@code null}.
     * Expected: the first invocation succeeds, every further invocation throws a
     * {@link NullPointerException} - nothing is cached internally that could mask the corrupted
     * state.
     */
    @Test
    void test_GetDifferential_InternalStateCorruptedToNull_ThrowsOnSubsequentInvocation() throws ReflectiveOperationException {
        // given: a valid, working accessor
        final var differential = mock(StructureDefinitionDifferentialComponent.class);
        final var expected = mock(IStructureDefinitionDifferentialComponentAccessor.class);
        when(wrapped.hasDifferential()).thenReturn(true);
        when(wrapped.getDifferential()).thenReturn(differential);
        when(cache.getAccessor(differential, differentialAccessorClass)).thenReturn(expected);
        accessor = new StructureDefinitionAccessorR4B(cache, wrapped);
        assertThat(accessor.getDifferential()).contains(expected);
        // when: the internal delegate is replaced by null (state corruption)
        overwriteInternalStructureDefinition(accessor, null);
        // then: the null-dereference happens again, the cache is queried exactly once in total
        assertThatThrownBy(accessor::getDifferential).isInstanceOf(NullPointerException.class);
        verify(cache, times(1)).getAccessor(differential, differentialAccessorClass);
    }
}
