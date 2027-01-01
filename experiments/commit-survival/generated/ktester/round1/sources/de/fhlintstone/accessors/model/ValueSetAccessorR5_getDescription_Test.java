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
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ValueSetAccessorR5_getDescription_Test {

    /**
     * The mocked, wrapped {@link ValueSet} resource.
     */
    private ValueSet wrapped;

    /**
     * The mocked accessor cache (accessor factory).
     */
    private IAccessorCache cache;

    /**
     * The accessor under test.
     */
    private ValueSetAccessorR5 accessor;

    /**
     * Marker exception kept private to avoid clashing with {@link NoSuchFieldException}.
     */
    private static final class NoSuchFieldElement extends RuntimeException {

        private static final long serialVersionUID = 1L;
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a wrapped ValueSet and a mocked accessor cache
        this.wrapped = mock(ValueSet.class);
        this.cache = mock(IAccessorCache.class);
        // given: the accessor under test wrapping the mocked ValueSet
        this.accessor = new ValueSetAccessorR5(this.cache, this.wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        this.wrapped = null;
        this.cache = null;
        this.accessor = null;
    }

    static Stream<Arguments> presentDescriptions() {
        return // newlines, XML-like markup, unicode and emoji must survive unchanged
        Stream.// newlines, XML-like markup, unicode and emoji must survive unchanged
        of(// newlines, XML-like markup, unicode and emoji must survive unchanged
        Arguments.of("A comprehensive list of clinical codes."), // ~8.5k characters: large values must not be truncated
        Arguments.of("Multi\nline <b>markup</b> & unicode: äöü ß – 中文 \uD83D\uDE00"), Arguments.of(repeat("lorem ipsum dolor sit amet ", 250)));
    }

    static Stream<Arguments> absentDescriptions() {
        // only url/name/id set, description never assigned
        final var onlyUrlNameId = new ValueSet();
        onlyUrlNameId.setId("vs-1");
        onlyUrlNameId.setName("some name");
        onlyUrlNameId.setUrl("http://example.org/ValueSet/x");
        // explicit null assignment must be treated as 'not present' (no NPE)
        final var explicitlyNull = new ValueSet();
        explicitlyNull.setDescription((String) null);
        // state transition: set and then cleared again
        final var setAndCleared = new ValueSet();
        setAndCleared.setDescription("text");
        setAndCleared.setDescription((String) null);
        return Stream.of(Arguments.of("only url/name/id set", onlyUrlNameId), Arguments.of("explicit setDescription(null)", explicitlyNull), Arguments.of("set and then cleared", setAndCleared));
    }

    /**
     * Builds a String consisting of {@code unit} repeated {@code times} times (avoids relying on
     * {@code String#repeat(int)}).
     */
    private static String repeat(final String unit, final int times) {
        final var builder = new StringBuilder(unit.length() * times);
        for (int i = 0; i < times; i++) {
            builder.append(unit);
        }
        return builder.toString();
    }

    /**
     * Invokes a sibling accessor and silently ignores any failure - the sibling methods are not
     * part of the unit under test and must not influence these assertions.
     */
    private static void invokeAndIgnoreFailures(final Supplier<?> siblingAccessorCall) {
        try {
            siblingAccessorCall.get();
        } catch (RuntimeException notUnderTest) {
            // intentionally ignored
        }
    }

    /**
     * Sets a (possibly private/final) declared field of the given target, searching the whole
     * class hierarchy. Used exclusively to simulate corrupted/uninitialized accessor states.
     */
    private static void setDeclaredField(final Object target, final String fieldName, final Object value) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                final Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldElement ignored) {
                // continue searching in the super class
            }
        }
        throw new NoSuchFieldException(fieldName);
    }

    /**
     * Creates an instance of {@link ValueSetAccessorR5} without executing any constructor (similar
     * to Objenesis), leaving all fields at their default values.
     */
    private static ValueSetAccessorR5 allocateWithoutConstructor() throws Exception {
        final Class<?> unsafeType = Class.forName("sun.misc.Unsafe");
        final Field theUnsafe = unsafeType.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        final Object unsafe = theUnsafe.get(null);
        final Method allocateInstance = unsafeType.getMethod("allocateInstance", Class.class);
        return (ValueSetAccessorR5) allocateInstance.invoke(unsafe, ValueSetAccessorR5.class);
    }

    @Test
    void test_GetDescription_WithoutValue() {
        // given
        when(this.wrapped.hasDescription()).thenReturn(false);
        // when
        final var result = this.accessor.getDescription();
        // then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetDescription_WithValue() {
        // given
        when(this.wrapped.hasDescription()).thenReturn(true);
        when(this.wrapped.getDescription()).thenReturn("Lorem ipsum");
        // when
        final var result = this.accessor.getDescription();
        // then
        assertThat(result).contains("Lorem ipsum");
    }

    /**
     * Scenario: the wrapped {@link ValueSet} really carries a description, so the 'if' branch is
     * executed and the plain String is wrapped into a present {@link Optional}.
     * Covered values: a normal text, markup/unicode/emoji content and a very long text
     * (no truncation, escaping, trimming or encoding may be applied).
     */
    @ParameterizedTest(name = "[{index}] description length = {0}")
    @MethodSource("presentDescriptions")
    @DisplayName("Wraps a present description verbatim into a present Optional")
    void test_GetDescription_DescriptionPresent(final String description) {
        // given: a real (unmocked) FHIR resource carrying the description under test
        final var valueSet = new ValueSet().setDescription(description);
        final var localAccessor = new ValueSetAccessorR5(this.cache, valueSet);
        clearInvocations(this.cache);
        // when
        final var result = localAccessor.getDescription();
        // then
        assertThat(result).isNotNull().isPresent();
        assertThat(result.get()).isEqualTo(description);
        assertThat(result.get()).hasSameSizeAs(description);
        // the focal method is a pure read of the resource: the cache layer stays untouched
        verifyNoInteractions(this.cache);
    }

    /**
     * Scenario: the description is assigned twice before the method is called. The accessor must
     * always reflect the <em>current</em> state of the wrapped resource (no stale snapshot).
     */
    @Test
    @DisplayName("Reflects the current state of the wrapped resource (last write wins)")
    void test_GetDescription_DescriptionOverwritten() {
        // given
        final var valueSet = new ValueSet().setDescription("first").setDescription("second");
        final var localAccessor = new ValueSetAccessorR5(this.cache, valueSet);
        // when
        final var result = localAccessor.getDescription();
        // then
        assertThat(result).contains("second");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentDescriptions")
    @DisplayName("'else' branch: no description element yields Optional.empty()")
    void test_GetDescription_DescriptionAbsent(final String label, final ValueSet valueSet) {
        // given
        final var localAccessor = new ValueSetAccessorR5(this.cache, valueSet);
        clearInvocations(this.cache);
        // when
        final var result = localAccessor.getDescription();
        // then: an empty Optional is returned instead of null
        assertThat(result).isNotNull();
        assertThat(result.isPresent()).isFalse();
        assertThat(result.isEmpty()).isTrue();
        assertThat(result.orElse(null)).isNull();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
        verifyNoInteractions(this.cache);
    }

    /**
     * Scenario: empty or whitespace-only descriptions. The accessor must mirror the semantics of
     * {@link ValueSet#hasDescription()} exactly, must never return {@code null} and must never
     * trim/normalize the value.
     */
    @ParameterizedTest(name = "[{index}] description = \"{0}\"")
    @ValueSource(strings = { "", "   ", "\t", "\n" })
    @DisplayName("Degenerate values mirror ValueSet#hasDescription() semantics")
    void test_GetDescription_DegenerateValues(final String description) {
        // given
        final var valueSet = new ValueSet().setDescription(description);
        final var localAccessor = new ValueSetAccessorR5(this.cache, valueSet);
        final boolean resourceReportsDescription = valueSet.hasDescription();
        // when
        final var result = localAccessor.getDescription();
        // then: never null, and consistent with the guard of the resource
        assertThat(result).isNotNull();
        if (resourceReportsDescription) {
            // present but verbatim - no trimming, no normalization
            assertThat(result.get()).isEqualTo(description);
        } else {
            assertThat(result).isEmpty();
        }
    }

    /**
     * Scenario: idempotency. The method is a pure read operation, hence repeated invocations on
     * the same instance deliver equal, independent results (present or empty) and produce no
     * caching side effects.
     */
    @Test
    @DisplayName("Repeated invocations are idempotent")
    void test_GetDescription_RepeatedInvocationIsIdempotent() {
        // given: one accessor with a description and one without
        final var presentAccessor = new ValueSetAccessorR5(this.cache, new ValueSet().setDescription("desc-A"));
        final var emptyAccessor = new ValueSetAccessorR5(this.cache, new ValueSet());
        clearInvocations(this.cache);
        // when
        final var first = presentAccessor.getDescription();
        final var second = presentAccessor.getDescription();
        final var third = emptyAccessor.getDescription();
        final var fourth = emptyAccessor.getDescription();
        // then
        assertThat(first).isNotNull().isEqualTo(second).contains("desc-A");
        assertThat(third).isNotNull().isEqualTo(fourth).isEmpty();
        verifyNoInteractions(this.cache);
    }

    /**
     * Scenario: {@code getDescription()} must neither mutate shared state nor be affected by the
     * sibling accessors of {@link ValueSetAccessorR5}. Failures of the sibling accessors (which
     * are outside the scope of these tests) are deliberately ignored here.
     */
    @Test
    @DisplayName("Isolated from the sibling accessors getName()/getUrl()/getCompose()")
    void test_GetDescription_UnaffectedBySiblingAccessors() {
        // given
        final var valueSet = new ValueSet().setDescription("desc-A");
        final var localAccessor = new ValueSetAccessorR5(this.cache, valueSet);
        // when: the focal method is called before, between and after the sibling accessors
        final var before = localAccessor.getDescription();
        invokeAndIgnoreFailures(localAccessor::getName);
        invokeAndIgnoreFailures(localAccessor::getUrl);
        invokeAndIgnoreFailures(localAccessor::getCompose);
        final var after = localAccessor.getDescription();
        // then
        assertThat(before).contains("desc-A");
        assertThat(after).isEqualTo(before).contains("desc-A");
        assertThat(valueSet.getDescription()).isEqualTo("desc-A");
    }

    /**
     * Scenario: a {@code null} resource must fail fast with a {@link NullPointerException}
     * (either during construction or on the {@code this.valueSet.hasDescription()} dereference).
     * Returning {@code null} instead of an Optional is never acceptable.
     */
    @Test
    @DisplayName("Null wrapped resource fails fast with NullPointerException")
    void test_GetDescription_NullValueSetFailsFast() {
        assertThatThrownBy(() -> new ValueSetAccessorR5(this.cache, (ValueSet) null).getDescription()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: a completely fresh resource (no id, url, name, version, ...) safely takes the
     * 'else' branch.
     */
    @Test
    @DisplayName("Completely empty resource yields Optional.empty()")
    void test_GetDescription_FreshEmptyResource() {
        // given
        final var localAccessor = new ValueSetAccessorR5(this.cache, new ValueSet());
        // when / then
        assertThat(localAccessor.getDescription()).isNotNull().isEmpty();
    }

    /**
     * Fault injection: the guard claims a description exists while the getter returns {@code null}.
     * {@link Optional#of(Object)} must fail fast instead of masking the inconsistency.
     */
    @Test
    @DisplayName("hasDescription()==true with null description surfaces as NullPointerException")
    void test_GetDescription_InconsistentStateThrowsNullPointer() {
        // given
        when(this.wrapped.hasDescription()).thenReturn(true);
        when(this.wrapped.getDescription()).thenReturn(null);
        // when / then
        assertThatThrownBy(this.accessor::getDescription).isInstanceOf(NullPointerException.class);
    }

    /**
     * Short-circuit verification: when the guard is {@code false}, the description getter must
     * never be invoked, so no hidden/stale value can leak out.
     */
    @Test
    @DisplayName("Guard short-circuits: getDescription() is never read when hasDescription() is false")
    void test_GetDescription_ShortCircuitsWhenGuardIsFalse() {
        // given
        when(this.wrapped.hasDescription()).thenReturn(false);
        // when
        final var result = this.accessor.getDescription();
        // then
        assertThat(result).isNotNull().isEmpty();
        verify(this.wrapped, never()).getDescription();
    }

    /**
     * Scenario: runtime exceptions raised by the underlying FHIR resource propagate verbatim
     * (type + message) - they are neither swallowed nor converted into an empty Optional.
     */
    @Test
    @DisplayName("Propagates a RuntimeException raised by the wrapped resource")
    void test_GetDescription_PropagatesRuntimeException() {
        // given
        final var corruptValueSet = spy(new ValueSet());
        doReturn(true).when(corruptValueSet).hasDescription();
        doThrow(new IllegalStateException("corrupt element")).when(corruptValueSet).getDescription();
        final var localAccessor = new ValueSetAccessorR5(this.cache, corruptValueSet);
        // when / then
        assertThatThrownBy(localAccessor::getDescription).isInstanceOf(IllegalStateException.class).hasMessage("corrupt element");
    }

    /**
     * Scenario: a failing guard call surfaces to the caller; the 'else' branch is never evaluated.
     */
    @Test
    @DisplayName("Propagates an exception raised by the hasDescription() guard")
    void test_GetDescription_PropagatesExceptionFromGuard() {
        // given
        when(this.wrapped.hasDescription()).thenThrow(new UnsupportedOperationException("read-only resource"));
        // when / then
        assertThatThrownBy(this.accessor::getDescription).isInstanceOf(UnsupportedOperationException.class).hasMessage("read-only resource");
    }

    /**
     * Scenario: {@link AssertionError}s (fatal FHIR invariant violations) are not trapped by the
     * accessor - there is no catch block absorbing Throwables.
     */
    @Test
    @DisplayName("Propagates an Error raised by the wrapped resource")
    void test_GetDescription_PropagatesError() {
        // given
        when(this.wrapped.hasDescription()).thenReturn(true);
        when(this.wrapped.getDescription()).thenThrow(new AssertionError("fhir invariant violated"));
        // when / then
        assertThatThrownBy(this.accessor::getDescription).isInstanceOf(AssertionError.class).hasMessage("fhir invariant violated");
    }

    /**
     * Scenario: an instance created without invoking any constructor (deserialization / reflection
     * frameworks) keeps {@code valueSet == null}; the focal method must fail fast with an NPE
     * originating from the dereference {@code this.valueSet.hasDescription()}.
     */
    @Test
    @DisplayName("Instance created without a constructor fails fast with NullPointerException")
    void test_GetDescription_InstanceBypassingConstructorFailsFast()throws Exception {
        ValueSetAccessorR5 uninitialized = null;
        try {
            uninitialized = allocateWithoutConstructor();
        } catch (ReflectiveOperationException | LinkageError unsupportedJvmLayout) {
            // e.g. a JVM configuration without access to sun.misc.Unsafe - the test is skipped
        }
        Assumptions.assumeTrue(uninitialized != null, "Instantiation without a constructor is unavailable in this JVM");
        assertThatThrownBy(uninitialized::getDescription).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: the accessor keeps a <em>live</em> reference to the wrapped resource (nothing is
     * extracted eagerly). Corrupting/uninitializing the private field afterwards therefore leads
     * to an immediate NPE, while earlier invocations were served correctly.
     */
    @Test
    @DisplayName("Live reference to the wrapped resource: corrupted state throws NullPointerException")
    void test_GetDescription_ValueSetFieldResetToNullThrows() throws Exception {
        // given: a properly initialized accessor
        final var localAccessor = new ValueSetAccessorR5(this.cache, new ValueSet().setDescription("initial"));
        // sanity check: no eager extraction/snapshotting happens
        assertThat(localAccessor.getDescription()).contains("initial");
        // when: the private final field is reset to null via reflection
        setDeclaredField(localAccessor, "valueSet", null);
        // then
        assertThatThrownBy(localAccessor::getDescription).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: {@code getDescription()} is a pure read of the wrapped resource, so a {@code null}
     * cache is either tolerated (and the result is delivered) or rejected during construction.
     * A {@code null} Optional is never an acceptable outcome.
     */
    @Test
    @DisplayName("Null accessor cache: either works or fails fast during construction")
    void test_GetDescription_NullAccessorCache() {
        // given
        final var valueSet = new ValueSet().setDescription("cache-free description");
        try {
            final var localAccessor = new ValueSetAccessorR5(null, valueSet);
            // then: the cache is not consulted by the focal method
            assertThat(localAccessor.getDescription()).contains("cache-free description");
        } catch (NullPointerException constructionFailure) {
            // acceptable alternative contract: the super class enforces a non-null cache
            // (the focal method is simply never reached)
        }
    }

    /**
     * Scenario: completely invalid construction (null cache <em>and</em> null resource) must fail
     * fast with a {@link NullPointerException} before any Optional could be produced.
     */
    @Test
    @DisplayName("Fully invalid construction fails fast")
    void test_GetDescription_FullyInvalidConstructionFailsFast() {
        assertThatThrownBy(() -> {
            final var invalid = new ValueSetAccessorR5(null, (ValueSet) null);
            invalid.getDescription();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Scenario: zero coupling to the cache layer - a broken cache must not influence the result.
     */
    @Test
    @DisplayName("A failing accessor cache has no influence on the result")
    void test_GetDescription_FailingCacheHasNoInfluence() {
        // given: a cache whose every interaction blows up
        final IAccessorCache brokenCache = mock(IAccessorCache.class, invocation -> {
            throw new IllegalStateException("cache down");
        });
        final var valueSet = new ValueSet().setDescription("desc-from-resource");
        try {
            final var localAccessor = new ValueSetAccessorR5(brokenCache, valueSet);
            // then: the description is read straight from the resource
            assertThat(localAccessor.getDescription()).contains("desc-from-resource");
        } catch (IllegalStateException constructionFailure) {
            // acceptable alternative: eager cache validation during construction
            assertThat(constructionFailure).hasMessageContaining("cache down");
        }
    }

    /**
     * Scenario: thread-safety/idempotency stress test for the read-only path - 8 threads x 1000
     * invocations on a shared accessor must all deliver the same present Optional.
     */
    @Test
    @DisplayName("Concurrent readers observe consistent results")
    void test_GetDescription_ConcurrentReadersAreConsistent() throws Exception {
        // given
        final var sharedAccessor = new ValueSetAccessorR5(this.cache, new ValueSet().setDescription("thread-safe"));
        final int threads = 8;
        final int iterations = 1000;
        final ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            final List<Future<List<Optional<String>>>> futures = new ArrayList<>();
            for (int t = 0; t < threads; t++) {
                futures.add(executor.submit(() -> {
                    final List<Optional<String>> results = new ArrayList<>(iterations);
                    for (int i = 0; i < iterations; i++) {
                        results.add(sharedAccessor.getDescription());
                    }
                    return results;
                }));
            }
            final List<Optional<String>> all = new ArrayList<>();
            for (final Future<List<Optional<String>>> future : futures) {
                all.addAll(future.get(30, TimeUnit.SECONDS));
            }
            // then: 8000 equal, present Optionals - no null, no exception
            assertThat(all).hasSize(threads * iterations).doesNotContainNull();
            assertThat(all).allMatch(result -> result.isPresent() && "thread-safe".equals(result.get()));
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Scenario: documents the inherent race between the {@code hasDescription()} guard and the
     * {@code getDescription()} read while another thread mutates the resource. Every completed
     * invocation must return a non-null Optional; an explicit NPE from {@code Optional.of(...)}
     * is the only acceptable failure mode.
     */
    @Test
    @DisplayName("Concurrent mutation never yields a null Optional")
    void test_GetDescription_ConcurrentMutationNeverReturnsNull() throws Exception {
        // given
        final var valueSet = new ValueSet();
        final var sharedAccessor = new ValueSetAccessorR5(this.cache, valueSet);
        final AtomicBoolean running = new AtomicBoolean(true);
        final AtomicInteger mutations = new AtomicInteger();
        final int expectedReads = 5000;
        final ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            final Future<?> writer = executor.submit(() -> {
                while (running.get()) {
                    valueSet.setDescription(mutations.incrementAndGet() % 2 == 0 ? "desc" : null);
                }
                return null;
            });
            final Future<Integer> reader = executor.submit(() -> {
                int reads = 0;
                while (reads < expectedReads) {
                    final Optional<String> result = sharedAccessor.getDescription();
                    if (result == null) {
                        throw new AssertionError("getDescription() must never return null");
                    }
                    reads++;
                }
                return reads;
            });
            // when
            assertThat(reader.get(30, TimeUnit.SECONDS)).isEqualTo(expectedReads);
            // then: the writer must not blow up either (its failure would surface as ExecutionException)
            writer.get(30, TimeUnit.SECONDS);
        } catch (java.util.concurrent.ExecutionException raced) {
            // only an explicit NullPointerException caused by the guard/read race is acceptable
            assertThat(raced).hasCauseInstanceOf(NullPointerException.class);
        } finally {
            running.set(false);
            executor.shutdownNow();
        }
    }

    /**
     * Scenario: functional-style aggregation over many accessors via a parallel stream.
     */
    @Test
    @DisplayName("Safe for parallel-stream aggregation over many accessors")
    void test_GetDescription_ParallelStreamAggregation() {
        // given: 100 accessors, half with a description, half without
        final List<ValueSetAccessorR5> accessors = IntStream.range(0, 100).mapToObj(i -> {
            final var valueSet = new ValueSet();
            if (i % 2 == 0) {
                valueSet.setDescription("desc-" + i);
            }
            return new ValueSetAccessorR5(this.cache, valueSet);
        }).collect(Collectors.toList());
        // when
        final List<Optional<String>> results = accessors.parallelStream().map(ValueSetAccessorR5::getDescription).collect(Collectors.toList());
        // then
        assertThat(results).hasSize(100).doesNotContainNull();
        assertThat(results.stream().filter(Optional::isPresent).count()).isEqualTo(50);
        assertThat(results.stream().filter(result -> !result.isPresent()).count()).isEqualTo(50);
    }

    /**
     * Scenario: contract test for the Optional returned by the 'if' branch - it is immutable.
     */
    @Test
    @DisplayName("Returned Optional is immutable")
    void test_GetDescription_ReturnedOptionalIsImmutable() {
        // given
        final var localAccessor = new ValueSetAccessorR5(this.cache, new ValueSet().setDescription("immutable check"));
        // when
        final var result = localAccessor.getDescription();
        // then: no mutation API exists on Optional - the delivered value stays stable
        assertThat(result).isNotNull().isPresent();
        assertThat(result.get()).isEqualTo("immutable check");
        assertThat(result).isEqualTo(localAccessor.getDescription());
        assertThat(result.get()).isEqualTo("immutable check");
    }

    /**
     * Scenario: the most common consumer pattern - the empty branch composes safely with standard
     * Optional pipelines and never throws {@link NoSuchElementException}.
     */
    @Test
    @DisplayName("Empty Optional composes safely with Optional pipelines")
    void test_GetDescription_EmptyOptionalComposesSafely() {
        // given
        final var localAccessor = new ValueSetAccessorR5(this.cache, new ValueSet());
        // when / then
        assertThat(localAccessor.getDescription().map(String::trim).orElse("<none>")).isEqualTo("<none>");
    }

    /**
     * Scenario: purity - the focal method is a strictly read-only operation on both the wrapped
     * FHIR resource and the accessor cache.
     */
    @Test
    @DisplayName("Read-only: neither the resource nor the cache is modified")
    void test_GetDescription_IsSideEffectFree() {
        // given
        final var valueSet = new ValueSet();
        valueSet.setId("vs-id");
        valueSet.setUrl("http://example.org/ValueSet/x");
        valueSet.setDescription("side-effect check");
        final var localAccessor = new ValueSetAccessorR5(this.cache, valueSet);
        clearInvocations(this.cache);
        // when
        final var result = localAccessor.getDescription();
        // then
        assertThat(result).contains("side-effect check");
        assertThat(valueSet.hasDescription()).isTrue();
        assertThat(valueSet.getDescription()).isEqualTo("side-effect check");
        assertThat(valueSet.getId()).isEqualTo("vs-id");
        assertThat(valueSet.getUrl()).isEqualTo("http://example.org/ValueSet/x");
        verifyNoInteractions(this.cache);
    }

    /**
     * Scenario: consistency between the focal method's result and the class-level equality
     * contract introduced by {@code @EqualsAndHashCode(callSuper = true)}.
     */
    @Test
    @DisplayName("Structurally equal resources yield equal results and equal accessors")
    void test_GetDescription_EqualResourcesYieldEqualResults() {
        // given: two accessors sharing one cache and wrapping structurally equal resources
        final var first = new ValueSetAccessorR5(this.cache, new ValueSet().setDescription("equal"));
        final var second = new ValueSetAccessorR5(this.cache, new ValueSet().setDescription("equal"));
        // when
        final var firstResult = first.getDescription();
        final var secondResult = second.getDescription();
        // then
        assertThat(firstResult).isEqualTo(secondResult).contains("equal");
        assertThat(firstResult.hashCode()).isEqualTo(secondResult.hashCode());
        assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }
}