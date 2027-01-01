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
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Property;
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
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class PropertyAccessorR5_getMaxCardinality_Test {

    /**
     * Value the wrapped {@link Property} is expected to report as max cardinality.
     */
    private static final int EXPECTED_MAX_CARDINALITY = 456;

    /**
     * Dependency of the focal class (accessor cache / factory).
     */
    private static IAccessorCache sharedCache;

    /**
     * Mocked collaborator wrapped by the focal class.
     */
    private Property wrappedProperty;

    /**
     * Mocked dependency injected into the focal class.
     */
    private IAccessorCache cache;

    /**
     * Object under test.
     */
    private PropertyAccessorR5 accessor;

    /**
     * Auto-closed resources (e.g. mocked statics) of this test instance.
     */
    private AutoCloseable closeable;

    @BeforeAll
    static void setupBeforeAll() {
        // Shared, immutable fixture available for every test of this class.
        sharedCache = mock(IAccessorCache.class, "shared accessor cache");
    }

    @BeforeEach
    void setupBeforeEach() {
        closeable = MockitoAnnotations.openMocks(this);
        // given: the wrapped property reports a fixed maximum cardinality
        wrappedProperty = mock(Property.class, "wrapped property");
        when(wrappedProperty.getMaxCardinality()).thenReturn(EXPECTED_MAX_CARDINALITY);
        // given: the accessor cache dependency (no behaviour required by the focal method)
        cache = mock(IAccessorCache.class, "accessor cache");
        // given: the object under test
        accessor = new PropertyAccessorR5(cache, wrappedProperty);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        wrappedProperty = null;
        cache = null;
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Exception e) {
                throw new IllegalStateException("Could not release test resources", e);
            }
            closeable = null;
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    /**
     * Creates an additional accessor bound to the given (doubled) property.
     */
    private PropertyAccessorR5 accessorWrapping(Property property) {
        return new PropertyAccessorR5(sharedCache, property);
    }

    /**
     * Creates a {@link Property} double reporting the supplied maximum cardinality.
     */
    private Property propertyReporting(int maxCardinality, String hint) {
        Property property = mock(Property.class, hint);
        when(property.getMaxCardinality()).thenReturn(maxCardinality);
        return property;
    }

    /**
     * Replaces the private {@code property} reference behind the public API's back.
     */
    private static void replacePropertyField(PropertyAccessorR5 target, Object value) throws Exception {
        final Field field = PropertyAccessorR5.class.getDeclaredField("property");
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Failure sources used by {@link #test_GetMaxCardinality_PropagatesDelegateFailuresUnchanged(Throwable)}.
     */
    static Stream<Arguments> delegateFailures() {
        return Stream.of(Arguments.of(new IllegalStateException("boom")), Arguments.of(new RuntimeException("boom")), Arguments.of(new UnsupportedOperationException("not supported")), Arguments.of(new StackOverflowError()));
    }

    @Test
    void test_GetMaxCardinality() {
        // when
        final var actual = accessor.getMaxCardinality();
        // then
        assertThat(actual).isEqualTo(EXPECTED_MAX_CARDINALITY);
        verify(wrappedProperty).getMaxCardinality();
    }

    @Test
    void test_GetMaxCardinality_DelegatesToWrappedProperty() {
        // given
        final var other = mock(Property.class, "other wrapped property");
        when(other.getMaxCardinality()).thenReturn(1);
        final var otherAccessor = new PropertyAccessorR5(sharedCache, other);
        // when
        final var delegated = otherAccessor.getMaxCardinality();
        // then
        assertThat(delegated).isEqualTo(1);
        assertThat(accessor.getMaxCardinality()).isNotEqualTo(delegated);
        verify(other).getMaxCardinality();
    }

    /**
     * Scenario: pure pass-through over the interesting value domain - fixed ("1"), repeating ("*"),
     * bounded, zero, near-overflow and even invalid/negative values are returned byte-for-byte.
     * The accessor performs no validation, clamping, saturation or normalization.
     */
    @ParameterizedTest(name = "delegated max cardinality ''{0}'' is returned unchanged")
    @ValueSource(ints = { 0, 1, 2, 5, 9, 456, Integer.MAX_VALUE - 1, Integer.MAX_VALUE, -1, Integer.MIN_VALUE })
    void test_GetMaxCardinality_ReturnsDelegatedValueVerbatim(int delegatedCardinality) {
        // given
        when(wrappedProperty.getMaxCardinality()).thenReturn(delegatedCardinality);
        // when
        final int actual = accessor.getMaxCardinality();
        // then
        assertThat(actual).isEqualTo(delegatedCardinality);
        verify(wrappedProperty).getMaxCardinality();
    }

    /**
     * Scenario: a falsy result (0) is a legitimate cardinality and must never be replaced by a
     * default such as 1 or {@link Integer#MAX_VALUE} (guards against implicit coercion).
     */
    @Test
    void test_GetMaxCardinality_ZeroIsNotCoercedIntoADefault() {
        // given
        when(wrappedProperty.getMaxCardinality()).thenReturn(0);
        // when / then
        assertThat(accessor.getMaxCardinality()).isZero();
    }

    /**
     * Scenario: repeated invocations are stable and side effect free, yet every call performs a fresh
     * read of the delegate - a changed value underneath is picked up immediately.
     */
    @Test
    void test_GetMaxCardinality_IsRepeatableAndNeverMemoized() {
        // given: the delegate answers 456 twice and then 3
        when(wrappedProperty.getMaxCardinality()).thenReturn(EXPECTED_MAX_CARDINALITY, 3);
        // when / then
        assertThat(accessor.getMaxCardinality()).isEqualTo(EXPECTED_MAX_CARDINALITY);
        assertThat(accessor.getMaxCardinality()).isEqualTo(EXPECTED_MAX_CARDINALITY);
        assertThat(accessor.getMaxCardinality()).isEqualTo(3);
        verify(wrappedProperty, times(3)).getMaxCardinality();
    }

    /**
     * Scenario: raising or lowering the upper bound of the wrapped model element is instantly visible
     * through the accessor - no cardinality is captured/snapshotted at construction time.
     */
    @ParameterizedTest(name = "delegate value changes from ''{0}'' to ''{1}''")
    @CsvSource({ "1, 4", "5, 0", "0, 7", "3, 2" })
    void test_GetMaxCardinality_ReadsThroughToCurrentDelegateState(int before, int after) {
        // given
        when(wrappedProperty.getMaxCardinality()).thenReturn(before);
        assertThat(accessor.getMaxCardinality()).isEqualTo(before);
        // when the wrapped model element is "mutated"
        when(wrappedProperty.getMaxCardinality()).thenReturn(after);
        // then
        assertThat(accessor.getMaxCardinality()).isEqualTo(after);
        verify(wrappedProperty, times(2)).getMaxCardinality();
    }

    /**
     * Scenario: the accessor is bound to the very {@link Property} instance it was built for; a
     * replacement instance elsewhere has no influence on its result.
     */
    @Test
    void test_GetMaxCardinality_StaysBoundToItsOwnPropertyInstance() {
        // given
        when(wrappedProperty.getMaxCardinality()).thenReturn(3);
        final Property replacement = propertyReporting(7, "replacement property");
        final PropertyAccessorR5 rebound = accessorWrapping(replacement);
        // when / then
        assertThat(accessor.getMaxCardinality()).isEqualTo(3);
        assertThat(rebound.getMaxCardinality()).isEqualTo(7);
        verify(wrappedProperty).getMaxCardinality();
        verify(replacement).getMaxCardinality();
    }

    /**
     * Scenario: several accessors wrapping the very same model instance all report the shared
     * cardinality - the result stems from the delegate, not from per-accessor state.
     */
    @Test
    void test_GetMaxCardinality_SharedPropertyInstanceAcrossAccessors() {
        // given
        when(wrappedProperty.getMaxCardinality()).thenReturn(7);
        final PropertyAccessorR5 sibling = accessorWrapping(wrappedProperty);
        // when / then
        assertThat(accessor.getMaxCardinality()).isEqualTo(7);
        assertThat(sibling.getMaxCardinality()).isEqualTo(7);
        verify(wrappedProperty, times(2)).getMaxCardinality();
    }

    /**
     * Scenario: the focal method is a read-only operation - besides the single getter call nothing
     * else is touched on the wrapped model element (no min-cardinality lookup, no mutation, no
     * secondary lookups).
     */
    @Test
    void test_GetMaxCardinality_IsAReadOnlySingleGetterCall() {
        // when
        assertThat(accessor.getMaxCardinality()).isEqualTo(EXPECTED_MAX_CARDINALITY);
        // then: exactly one interaction with the delegate happened
        verify(wrappedProperty).getMaxCardinality();
        verifyNoMoreInteractions(wrappedProperty);
    }

    /**
     * Scenario: unchecked exceptions and even {@link Error}s raised by the delegate travel through the
     * focal method untouched - the accessor neither catches, wraps, logs nor substitutes a "safe"
     * default cardinality.
     */
    @ParameterizedTest(name = "delegate failure ''{0}'' propagates unchanged")
    @MethodSource("delegateFailures")
    void test_GetMaxCardinality_PropagatesDelegateFailuresUnchanged(Throwable failure) {
        // given
        when(wrappedProperty.getMaxCardinality()).thenThrow(failure);
        // when / then
        assertThatThrownBy(accessor::getMaxCardinality).isSameAs(failure);
        verify(wrappedProperty).getMaxCardinality();
    }

    /**
     * Scenario: a checked throwable sneaked out of the delegate (possible because
     * {@code Answer#answer} declares {@code throws Throwable}) escapes the accessor as well, although
     * the focal method declares no {@code throws} clause.
     */
    @Test
    void test_GetMaxCardinality_LetsUndeclaredCheckedThrowableEscape() {
        // given
        final IOException ioException = new IOException("io");
        when(wrappedProperty.getMaxCardinality()).thenAnswer(invocation -> {
            throw ioException;
        });
        // when / then
        assertThatThrownBy(accessor::getMaxCardinality).isSameAs(ioException);
    }

    /**
     * Scenario: proof that no value is cached - once the delegate starts failing, the previously
     * computed result is not served anymore.
     */
    @Test
    void test_GetMaxCardinality_DoesNotServeACachedValueAfterTheDelegateStartsFailing() {
        // given
        when(wrappedProperty.getMaxCardinality()).thenReturn(3).thenThrow(new IllegalStateException("late failure"));
        // when / then
        assertThat(accessor.getMaxCardinality()).isEqualTo(3);
        assertThatThrownBy(accessor::getMaxCardinality).isInstanceOf(IllegalStateException.class).hasMessage("late failure");
        verify(wrappedProperty, times(2)).getMaxCardinality();
    }

    /**
     * Scenario: the single return statement dereferences the stored property without any defensive
     * null check, therefore a missing delegate surfaces as a {@link NullPointerException}.
     * (The reference is removed reflectively because the public API is expected to guard it.)
     */
    @Test
    void test_GetMaxCardinality_WithNullDelegate_ThrowsNullPointerException() throws Exception {
        // given: sanity - while the delegate reference is present the accessor works
        assertThat(accessor.getMaxCardinality()).isEqualTo(EXPECTED_MAX_CARDINALITY);
        // given: the private 'property' reference is removed behind the public API's back
        replacePropertyField(accessor, null);
        // when / then
        assertThatThrownBy(accessor::getMaxCardinality).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: type confusion variant - the JVM refuses to store a foreign reference into the
     * strongly typed {@code property} field, so a wrong cardinality can never be produced.
     */
    @Test
    void test_PrivatePropertyField_RejectsForeignReferences() throws Exception {
        // given: sanity - the fixture accessor reports the configured value
        assertThat(accessor.getMaxCardinality()).isEqualTo(EXPECTED_MAX_CARDINALITY);
        // when / then: the reflective assignment of an unrelated object is rejected
        assertThatThrownBy(() -> replacePropertyField(accessor, new Object())).isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * Scenario: fail-fast construction - a missing delegate must never turn into a bogus cardinality.
     * Either the creation entry point rejects the null delegate, or the resulting accessor fails
     * loudly on the focal method; in no case is a numeric result handed back.
     */
    @Test
    void test_MissingDelegate_NeverProducesACardinality() {
        // given: sanity check of the properly constructed fixture
        assertThat(accessor.getMaxCardinality()).isEqualTo(EXPECTED_MAX_CARDINALITY);
        // when
        final Throwable constructionFailure = catchThrowable(() -> accessorWrapping(null));
        // then
        if (constructionFailure != null) {
            assertThat(constructionFailure).isInstanceOf(RuntimeException.class);
        } else {
            final PropertyAccessorR5 broken = accessorWrapping(null);
            assertThat(catchThrowable(broken::getMaxCardinality)).isInstanceOf(NullPointerException.class);
        }
    }

    /**
     * Scenario: stress test of the stateless read path - many reader threads observe the accessor
     * while the delegate alternates its reported cardinality. Every observation must be a genuine
     * value and no exception may escape.
     */
    @Test
    void test_GetMaxCardinality_IsSafeUnderConcurrentReads() throws Exception {
        // given
        final int readers = 8;
        final int readsPerReader = 500;
        final AtomicInteger flip = new AtomicInteger();
        when(wrappedProperty.getMaxCardinality()).thenAnswer(invocation -> flip.getAndIncrement() % 2 == 0 ? 1 : 5);
        final Set<Integer> observed = ConcurrentHashMap.newKeySet();
        final ExecutorService pool = Executors.newFixedThreadPool(readers);
        try {
            final List<Future<List<Integer>>> futures = new ArrayList<>(readers);
            for (int reader = 0; reader < readers; reader++) {
                futures.add(pool.submit(() -> {
                    final List<Integer> local = new ArrayList<>(readsPerReader);
                    for (int i = 0; i < readsPerReader; i++) {
                        local.add(accessor.getMaxCardinality());
                    }
                    return local;
                }));
            }
            for (Future<List<Integer>> future : futures) {
                observed.addAll(future.get());
            }
        } finally {
            pool.shutdownNow();
        }
        // then
        assertThat(observed).containsExactlyInAnyOrder(1, 5);
        verify(wrappedProperty, times(readers * readsPerReader)).getMaxCardinality();
    }

    /**
     * Scenario: the focal method is safe inside a parallel stream (common in accessor aggregation
     * code) and yields order independent, deterministic results.
     */
    @Test
    void test_GetMaxCardinality_ProducesDeterministicResultsInParallelStreams() {
        // given: 100 accessors over distinct properties (0..99) plus the fixture accessor (456)
        final List<PropertyAccessorR5> accessors = new ArrayList<>();
        accessors.add(accessor);
        IntStream.rangeClosed(0, 99).forEach(i -> accessors.add(accessorWrapping(propertyReporting(i, "property #" + i))));
        final int[] expected = IntStream.concat(IntStream.rangeClosed(0, 99), IntStream.of(EXPECTED_MAX_CARDINALITY)).sorted().toArray();
        // when
        final int[] sequential = accessors.stream().mapToInt(PropertyAccessorR5::getMaxCardinality).toArray();
        final int[] parallel = accessors.parallelStream().mapToInt(PropertyAccessorR5::getMaxCardinality).toArray();
        // then
        assertThat(sequential).containsExactly(expected);
        assertThat(parallel).containsExactly(expected);
        assertThat(accessors.stream().map(PropertyAccessorR5::getMaxCardinality).collect(Collectors.toList())).hasSize(101);
    }
}
