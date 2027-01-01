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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ElementDefinitionAccessorR5_getMax_Test {

    /**
     * Mock of the wrapped FHIR R5 model object.
     */
    private static ElementDefinition wrappedElementDefinition;

    /**
     * Mock of the accessor cache (accessor factory).
     */
    private static IAccessorCache cache;

    /**
     * The object under test.
     */
    private ElementDefinitionAccessorR5 accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Shared, stateless collaborators that can safely be created once per class.
        wrappedElementDefinition = mock(ElementDefinition.class);
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh stubbing / instance under test for every single test case so that no
        // state leaks between tests. Only public API of the dependencies is used.
        when(wrappedElementDefinition.hasMax()).thenReturn(false);
        accessor = new ElementDefinitionAccessorR5(cache, wrappedElementDefinition);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references to the object under test; nothing else needs cleanup.
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Drop the shared mocks so they can be garbage collected.
        wrappedElementDefinition = null;
        cache = null;
    }

    /**
     * Model objects without any max element - all must yield {@link Optional#empty()}.
     */
    static Stream<ElementDefinition> elementDefinitionsWithoutMax() {
        return Stream.of(// freshly created model, no max at all
        new ElementDefinition(), // max explicitly cleared / nullified
        new ElementDefinition().setMax(null), // other attributes present, but max missing
        new ElementDefinition().setMin(0).setPath("Patient.address"));
    }

    /**
     * Boundary payloads: blanks, control characters, very long values and Unicode content.
     */
    static Stream<String> boundaryCardinalities() {
        return Stream.of(// single blank space
        " ", // leading tab and trailing newline
        "\t1..1\n", // very long payload
        "9".repeat(10_000), // cardinality followed by a non-breaking space
        "1..1\u00A0");
    }

    @Test
    void test_GetMax_WithoutValue() {
        // given
        final var elementDefinition = mock(ElementDefinition.class);
        when(elementDefinition.hasMax()).thenReturn(false);
        final var accessorCache = mock(IAccessorCache.class);
        final var target = new ElementDefinitionAccessorR5(accessorCache, elementDefinition);
        // when
        final Optional<String> result = target.getMax();
        // then
        assertThat(result).isEmpty();
        verify(elementDefinition).hasMax();
        verify(elementDefinition, never()).getMax();
    }

    @Test
    void test_GetMax_WithValue() {
        // given
        final var elementDefinition = mock(ElementDefinition.class);
        when(elementDefinition.hasMax()).thenReturn(true);
        when(elementDefinition.getMax()).thenReturn("1..1");
        final var accessorCache = mock(IAccessorCache.class);
        final var target = new ElementDefinitionAccessorR5(accessorCache, elementDefinition);
        // when
        final Optional<String> result = target.getMax();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("1..1");
        assertThat(result).contains("1..1");
        verify(elementDefinition).hasMax();
        verify(elementDefinition).getMax();
    }

    @Test
    void test_GetMax_WithEmptyStringValue() {
        // given
        final var elementDefinition = mock(ElementDefinition.class);
        when(elementDefinition.hasMax()).thenReturn(true);
        when(elementDefinition.getMax()).thenReturn("");
        final var accessorCache = mock(IAccessorCache.class);
        final var target = new ElementDefinitionAccessorR5(accessorCache, elementDefinition);
        // when
        final Optional<String> result = target.getMax();
        // then
        assertThat(result).contains("");
    }

    @Test
    void test_GetMax_DoesNotUseAccessorCache() {
        // given
        final var elementDefinition = mock(ElementDefinition.class);
        when(elementDefinition.hasMax()).thenReturn(true);
        when(elementDefinition.getMax()).thenReturn("0..*");
        final var accessorCache = mock(IAccessorCache.class);
        final var target = new ElementDefinitionAccessorR5(accessorCache, elementDefinition);
        // when
        final Optional<String> result = target.getMax();
        // then - getMax() simply forwards to the wrapped model object
        assertThat(result).contains("0..*");
        verifyNoInteractions(accessorCache);
    }

    @Test
    void test_GetMax_IsIdempotent() {
        // given
        final var elementDefinition = mock(ElementDefinition.class);
        when(elementDefinition.hasMax()).thenReturn(true);
        when(elementDefinition.getMax()).thenReturn("1");
        final var accessorCache = mock(IAccessorCache.class);
        final var target = new ElementDefinitionAccessorR5(accessorCache, elementDefinition);
        // when
        final Optional<String> first = target.getMax();
        final Optional<String> second = target.getMax();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(second).contains("1");
    }

    /**
     * Covers the "then" branch with several valid cardinality patterns: the raw value must be
     * wrapped with {@link Optional#of(Object)} and returned without any transformation.
     */
    @ParameterizedTest(name = "declared max \"{0}\" is returned verbatim")
    @ValueSource(strings = { "1..1", "0..*", "1..*" })
    void test_GetMax_WithDeclaredMax_ReturnsRawValue(final String max) {
        // given - a real HAPI model object carrying a max element
        final var elementDefinition = new ElementDefinition().setMax(max);
        final var accessorCache = mock(IAccessorCache.class);
        final var target = new ElementDefinitionAccessorR5(accessorCache, elementDefinition);
        // when
        final Optional<String> result = target.getMax();
        // then
        assertThat(elementDefinition.hasMax()).isTrue();
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(max);
    }

    /**
     * Same as above but driven through a mock, so the interaction with the model can be
     * verified precisely ("then" branch read exactly once).
     */
    @Test
    void test_GetMax_WithValue_MockedModel() {
        // given
        final var elementDefinition = mock(ElementDefinition.class);
        when(elementDefinition.hasMax()).thenReturn(true);
        when(elementDefinition.getMax()).thenReturn("1..1");
        final var accessorCache = mock(IAccessorCache.class);
        final var target = new ElementDefinitionAccessorR5(accessorCache, elementDefinition);
        // when
        final Optional<String> result = target.getMax();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo("1..1");
        assertThat(result).contains("1..1");
        verify(elementDefinition).hasMax();
        verify(elementDefinition).getMax();
    }

    /**
     * When further elements are populated (id/path) only the max value is extracted; all other
     * properties are ignored by the focal method.
     */
//     @Test
//     void test_GetMax_WithPopulatedModel_ExtractsOnlyMax() {
//         // given
//         final var elementDefinition = new ElementDefinition().setMax("0..1").setId("elem").setPath("Patient.name");
//         final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), elementDefinition);
//         // when
//         final Optional<String> result = target.getMax();
//         // then
//         assertThat(result).contains("0..1");
//     }

    /**
     * Covers the "else" branch: an absent max element must result in an empty Optional instead
     * of a {@code null} return value, regardless of other populated attributes.
     */
    @ParameterizedTest(name = "model without max yields Optional.empty()")
    @MethodSource("elementDefinitionsWithoutMax")
    void test_GetMax_WithoutMaxElement_ReturnsEmptyOptional(final ElementDefinition elementDefinition) {
        // given
        final var accessorCache = mock(IAccessorCache.class);
        final var target = new ElementDefinitionAccessorR5(accessorCache, elementDefinition);
        // when
        final Optional<String> result = target.getMax();
        // then
        assertThat(elementDefinition.hasMax()).isFalse();
        assertThat(result).isNotNull();
        assertThat(result.isPresent()).isFalse();
        assertThat(result).isEmpty();
    }

    /**
     * Mock driven variant of the "else" branch: the raw getter must never be touched.
     */
    @Test
    void test_GetMax_WithoutValue_MockedModelNeverReadsRawValue() {
        // given
        final var elementDefinition = mock(ElementDefinition.class);
        when(elementDefinition.hasMax()).thenReturn(false);
        final var accessorCache = mock(IAccessorCache.class);
        final var target = new ElementDefinitionAccessorR5(accessorCache, elementDefinition);
        // when
        final Optional<String> result = target.getMax();
        // then
        assertThat(result).isEmpty();
        verify(elementDefinition).hasMax();
        verify(elementDefinition, never()).getMax();
    }

    /**
     * The method is stateless/read-only: repeated invocations are deterministic and the wrapped
     * model object stays untouched.
     */
    @Test
    void test_GetMax_IsIdempotentAndDoesNotMutateModel() {
        // given
        final var elementDefinition = new ElementDefinition().setMax("1..1");
        final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), elementDefinition);
        // when
        final Optional<String> first = target.getMax();
        final Optional<String> second = target.getMax();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(second).contains("1..1");
        assertThat(elementDefinition.getMax()).isEqualTo("1..1");
        assertThat(elementDefinition.hasMax()).isTrue();
    }

    /**
     * The returned Optional can be consumed through standard Optional operations without
     * triggering a {@link java.util.NoSuchElementException}.
     */
    @Test
    void test_GetMax_ResultIsSafelyConsumableByOptionalOperations() {
        // given
        final var elementDefinition = new ElementDefinition().setMax("1..1");
        final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), elementDefinition);
        // when
        final Optional<String> result = target.getMax();
        // then
        assertThat(result.orElse(null)).isEqualTo("1..1");
        assertThat(result.map(String::length).orElse(-1)).isEqualTo(4);
        assertThat(result.orElseGet(() -> "fallback")).isEqualTo("1..1");
        assertThat(result.filter("1..1"::equals).orElse("none")).isEqualTo("1..1");
    }

    /**
     * Edge case with an empty max string: the branch decision is fully delegated to HAPI's
     * {@code hasMax()} implementation, so the result is either empty or contains "" - but never
     * {@code null} and never an exception.
     */
    @Test
    void test_GetMax_EmptyMaxString_FollowsUnderlyingHasMaxSemantics() {
        // given
        final var elementDefinition = new ElementDefinition().setMax("");
        final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), elementDefinition);
        // when
        final Optional<String> result = target.getMax();
        // then
        assertThat(result).isNotNull();
        if (elementDefinition.hasMax()) {
            assertThat(result).contains("");
        } else {
            assertThat(result).isEmpty();
        }
    }

    /**
     * Implicit precondition violation: the focal method dereferences the private final field
     * without a guard. A {@code null} model must surface as an unchecked
     * {@link NullPointerException} (either from the constructor or from the method itself) and
     * must NOT silently degrade into {@link Optional#empty()}.
     */
    @Test
    void test_GetMax_WithNullElementDefinition_ThrowsNullPointerException() {
        // given
        final var accessorCache = mock(IAccessorCache.class);
        // when / then - construction happens inside the assertion so that a rejection by the
        // constructor or by the focal method is accepted alike.
        assertThatThrownBy(() -> {
            final ElementDefinitionAccessorR5 broken = new ElementDefinitionAccessorR5(accessorCache, null);
            broken.getMax();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * State-corruption scenario performed via reflection (equivalent to an instance allocated
     * without constructor initialisation, e.g. through Objenesis/Unsafe): the private final
     * field stays/becomes {@code null}, therefore the very first read fails loudly.
     */
    @Test
    void test_GetMax_WithUninitialisedPrivateField_ThrowsNullPointerException() throws Exception {
        // given - a properly initialised accessor
        final var elementDefinition = new ElementDefinition().setMax("1..1");
        final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), elementDefinition);
        assertThat(target.getMax()).contains("1..1");
        // when - the backing field is nulled out reflectively (no constructor involved)
        final Field field = ElementDefinitionAccessorR5.class.getDeclaredField("elementDefinition");
        field.setAccessible(true);
        field.set(target, null);
        // then - the method re-reads the field on every invocation and fails loudly
        assertThatThrownBy(target::getMax).isInstanceOf(NullPointerException.class);
    }

    /**
     * Inconsistent model (contract violated): if the delegate claims presence but returns
     * {@code null}, the "then" branch must blow up through {@link Optional#of(Object)}'s own
     * null check instead of producing an Optional holding {@code null}.
     */
    @Test
    void test_GetMax_HasMaxTrueButNullValue_ThrowsNullPointerException() {
        // given
        final ElementDefinition spy = spy(new ElementDefinition());
        doReturn(true).when(spy).hasMax();
        doReturn(null).when(spy).getMax();
        final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), spy);
        // when / then
        assertThatThrownBy(target::getMax).isInstanceOf(NullPointerException.class);
    }

    /**
     * Short-circuit evaluation of the "else" branch: the raw value is only read when
     * {@code hasMax()} is true, hence a null-valued getter cannot leak into the result.
     */
    @Test
    void test_GetMax_HasMaxFalse_NeverReadsRawValueEvenIfItWouldBeNull() {
        // given
        final ElementDefinition spy = spy(new ElementDefinition());
        doReturn(false).when(spy).hasMax();
        lenient().doReturn(null).when(spy).getMax();
        final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), spy);
        // when
        final Optional<String> result = target.getMax();
        // then
        assertThat(result).isEmpty();
        verify(spy).hasMax();
        verify(spy, never()).getMax();
    }

    /**
     * Failures raised while evaluating the condition bubble up unchanged.
     */
    @Test
    void test_GetMax_PropagatesIllegalStateExceptionFromCondition() {
        // given
        final ElementDefinition spy = spy(new ElementDefinition());
        final IllegalStateException failure = new IllegalStateException("model corrupted");
        doThrow(failure).when(spy).hasMax();
        final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), spy);
        // when / then - type, message and instance identity are preserved
        assertThatThrownBy(target::getMax).isSameAs(failure).hasMessage("model corrupted");
    }

    /**
     * Failures inside the "then" branch body are not masked by the Optional wrapping.
     */
    @Test
    void test_GetMax_PropagatesRuntimeExceptionFromValueRead() {
        // given
        final ElementDefinition spy = spy(new ElementDefinition());
        final RuntimeException failure = new RuntimeException("read failure");
        doReturn(true).when(spy).hasMax();
        doThrow(failure).when(spy).getMax();
        final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), spy);
        // when / then
        assertThatThrownBy(target::getMax).isSameAs(failure).hasMessage("read failure");
    }

    /**
     * Even JVM level {@link Error}s are not intercepted - there is no broad catch clause.
     */
    @Test
    void test_GetMax_PropagatesErrorFromCondition() {
        // given
        final ElementDefinition spy = spy(new ElementDefinition());
        final StackOverflowError error = new StackOverflowError();
        doThrow(error).when(spy).hasMax();
        final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), spy);
        // when / then
        assertThatThrownBy(target::getMax).isSameAs(error);
    }

    /**
     * Proves that no trimming, sanitising, parsing or copying is applied: the exact string
     * (including control characters and Unicode) is transported byte-for-byte.
     */
    @ParameterizedTest(name = "boundary value of length {0} is returned unmodified")
    @MethodSource("boundaryCardinalities")
    void test_GetMax_BoundaryValuesAreReturnedVerbatim(final String max) {
        // given
        final var elementDefinition = new ElementDefinition().setMax(max);
        final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), elementDefinition);
        // when
        final Optional<String> result = target.getMax();
        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(max);
        assertThat(result.get()).isSameAs(elementDefinition.getMax());
    }

    /**
     * The accessor reads live state on every invocation: clearing the max element externally
     * switches the result from the "then" branch to the "else" branch without stale caching.
     */
    @Test
    void test_GetMax_ReflectsExternalMutationOfModel() {
        // given
        final var elementDefinition = new ElementDefinition().setMax("1..1");
        final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), elementDefinition);
        // when / then - first state
        assertThat(target.getMax()).contains("1..1");
        // when - model mutated externally (max removed)
        elementDefinition.setMax(null);
        // then
        assertThat(target.getMax()).isEmpty();
        // when - model mutated again
        elementDefinition.setMax("0..*");
        // then
        assertThat(target.getMax()).contains("0..*");
    }

    /**
     * Successive overwrites of the delegated setter are immediately visible.
     */
    @Test
    void test_GetMax_OnlyLastAssignedValueIsVisible() {
        // given
        final var elementDefinition = new ElementDefinition();
        elementDefinition.setMax("0..1").setMax("0..").setMax("*..*");
        final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), elementDefinition);
        // when
        final Optional<String> result = target.getMax();
        // then
        assertThat(result).contains("*..*");
    }

    /**
     * Two accessors sharing the same backing model return equal results and are themselves
     * equal according to the inherited {@code equals()}/{@code hashCode()} contract.
     */
    @Test
    void test_GetMax_SharedBackingObjectProducesEqualAccessors() {
        // given
        final var elementDefinition = new ElementDefinition().setMax("1..1");
        final var sharedCache = mock(IAccessorCache.class);
        final var first = new ElementDefinitionAccessorR5(sharedCache, elementDefinition);
        final var second = new ElementDefinitionAccessorR5(sharedCache, elementDefinition);
        // when
        final Optional<String> firstResult = first.getMax();
        final Optional<String> secondResult = second.getMax();
        // then
        assertThat(firstResult).isEqualTo(secondResult).contains("1..1");
        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    /**
     * Thread-safety check for the read-only accessor: concurrent invocations on a shared
     * immutable field must always deliver the same result without visibility problems.
     */
    @Test
    void test_GetMax_IsSafeUnderConcurrentAccess() throws Exception {
        // given
        final var elementDefinition = new ElementDefinition().setMax("1..1");
        final var target = new ElementDefinitionAccessorR5(mock(IAccessorCache.class), elementDefinition);
        final int threadCount = 8;
        final int invocationsPerThread = 1_000;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final List<Future<List<Optional<String>>>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                final Callable<List<Optional<String>>> task = () -> {
                    startSignal.await();
                    final List<Optional<String>> results = new ArrayList<>(invocationsPerThread);
                    for (int j = 0; j < invocationsPerThread; j++) {
                        results.add(target.getMax());
                    }
                    return results;
                };
                futures.add(pool.submit(task));
            }
            // when - release all workers simultaneously
            startSignal.countDown();
            // then - every single invocation delivered the expected value
            for (final Future<List<Optional<String>>> future : futures) {
                for (final Optional<String> result : future.get(30, TimeUnit.SECONDS)) {
                    assertThat(result).contains("1..1");
                }
            }
        } finally {
            pool.shutdownNow();
        }
    }
}