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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.Extension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@ExtendWith(MockitoExtension.class)
class CanonicalTypeAccessorR4_getValue_Test {

    /**
     * Value used by the wrapped {@link CanonicalType} in the positive case.
     */
    private static final String LOREM_IPSUM = "Lorem ipsum";

    /**
     * Dependency of the target class (accessor cache / accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The wrapped FHIR R4 primitive type.
     */
    @Mock
    private CanonicalType canonicalType;

    /**
     * The object under test.
     */
    private CanonicalTypeAccessorR4 accessor;

    /**
     * Typical FHIR canonical reference used throughout the tests.
     */
    private static final String CANONICAL_URL = "http://hl7.org/fhir/StructureDefinition/patient";

    /**
     * Values used by the concurrency stress test.
     */
    private static final String VALUE_V1 = "http://example.com/v1";

    private static final String VALUE_V2 = "http://example.com/v2";

    /**
     * Iteration counts of the concurrency stress test (kept small enough to stay fast).
     */
    private static final int WRITE_ITERATIONS = 100_000;

    private static final int READ_ITERATIONS = 50_000;

    private static final int READER_COUNT = 4;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: the accessor is instantiated with its dependencies
        assertNotNull(accessor = new CanonicalTypeAccessorR4(cache, canonicalType));
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test (no external resources held)
        accessor = null;
    }

    /**
     * Builds an accessor around a real (non mocked) {@link CanonicalType} element. The mocked
     * cache is reused because {@code getValue()} never touches it.
     */
    private CanonicalTypeAccessorR4 accessorFor(final CanonicalType element) {
        return new CanonicalTypeAccessorR4(cache, element);
    }

    /**
     * Elements used by the state sweep matrix.
     */
    private static Stream<Arguments> stateSweepElements() {
        final CanonicalType unset = new CanonicalType();
        final CanonicalType emptyString = new CanonicalType();
        emptyString.setValue("");
        final CanonicalType whitespaceOnly = new CanonicalType("   ");
        final CanonicalType idOnly = new CanonicalType();
        idOnly.setId("elem-1");
        final CanonicalType extensionOnly = new CanonicalType();
        extensionOnly.addExtension(new Extension("http://example.com/extensions#only"));
        final StringBuilder longValue = new StringBuilder("http://example.com/");
        for (int i = 0; i < 10_000; i++) {
            longValue.append('a');
        }
        final CanonicalType veryLong = new CanonicalType(longValue.toString());
        return Stream.of(Arguments.of("unset value", unset), Arguments.of("empty string value", emptyString), Arguments.of("whitespace only value", whitespaceOnly), Arguments.of("id only element", idOnly), Arguments.of("extension only element", extensionOnly), Arguments.of("10000+ character value", veryLong));
    }

    @Test
    void test_GetValue_WithoutValue() {
        // GIVEN: the wrapped canonical type does not hold any value
        when(canonicalType.hasValue()).thenReturn(false);
        // WHEN: the focal method is invoked
        final Optional<String> actual = accessor.getValue();
        // THEN: an empty optional is returned and no value is read from the wrapper
        assertThat(actual).isEmpty();
        verify(canonicalType).hasValue();
        verify(canonicalType, never()).getValue();
    }

    @Test
    void test_GetValue_WithValue() {
        // GIVEN: the wrapped canonical type holds a value
        when(canonicalType.hasValue()).thenReturn(true);
        when(canonicalType.getValue()).thenReturn(LOREM_IPSUM);
        // WHEN: the focal method is invoked
        final Optional<String> actual = accessor.getValue();
        // THEN: the wrapped value is returned
        assertThat(actual).isPresent().contains(LOREM_IPSUM);
        verify(canonicalType).hasValue();
        verify(canonicalType).getValue();
    }

    /**
     * True branch with real elements: constructor value, setter value and URN/OID notation are
     * all wrapped into a present {@link Optional} without any normalization.
     */
    @ParameterizedTest(name = "[{index}] canonical value = ''{0}''")
    @ValueSource(strings = { "http://hl7.org/fhir/StructureDefinition/patient", "Canonical/Example", "urn:oid:1.2.3.4.5" })
    void test_GetValue_TrueBranch_ReturnsWrappedValue(final String value) {
        // GIVEN: a canonical type carrying a value (assigned via the constructor)
        final CanonicalType element = new CanonicalType(value);
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN: the raw value is exposed inside a present optional
        assertThat(element.hasValue()).isTrue();
        assertThat(actual).isNotNull().isPresent().contains(value);
    }

    /**
     * True branch when the value arrives through the setter instead of the constructor.
     */
    @Test
    void test_GetValue_TrueBranch_ValueAssignedViaSetter() {
        // GIVEN
        final CanonicalType element = new CanonicalType();
        element.setValue("Canonical/Example");
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN
        assertThat(actual).isPresent().contains("Canonical/Example");
    }

    /**
     * Boundary case: a non-null but empty string. The accessor applies no emptiness check of its
     * own - the decision is delegated completely to {@link CanonicalType#hasValue()}.
     */
    @Test
    void test_GetValue_EmptyString_MirrorsHasValue() {
        // GIVEN
        final CanonicalType element = new CanonicalType();
        element.setValue("");
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN: presence follows hasValue() exactly (no additional emptiness check)
        assertThat(actual).isNotNull();
        assertThat(actual.isPresent()).isEqualTo(element.hasValue());
        if (actual.isPresent()) {
            assertThat(actual.get()).isEmpty();
        }
    }

    /**
     * False branch: the value was never assigned at all.
     */
    @Test
    void test_GetValue_FalseBranch_NoValueEverSet() {
        // GIVEN
        final CanonicalType element = new CanonicalType();
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN: an empty optional (never null, never an exception)
        assertThat(element.hasValue()).isFalse();
        assertThat(actual).isNotNull().isNotPresent().isEqualTo(Optional.empty());
    }

    /**
     * False branch after the value has been explicitly reset to {@code null}.
     */
    @Test
    void test_GetValue_FalseBranch_ValueResetToNull() {
        // GIVEN
        final CanonicalType element = new CanonicalType("http://example.com/Value");
        // equivalent to clearing the primitive value
        element.setValue(null);
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN: the live state is read, therefore the result is empty
        assertThat(actual).isNotNull().isEmpty();
    }

    /**
     * False branch after the value has been removed again (clear semantics).
     */
    @Test
    void test_GetValue_FalseBranch_AfterClearingTheValue() {
        // GIVEN
        final CanonicalType element = new CanonicalType("http://example.com/Value");
        // clearValue() semantics: remove the primitive value
        element.setValue(null);
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN
        assertThat(element.hasValue()).isFalse();
        assertThat(actual).isEmpty();
    }

    /**
     * The method is idempotent and side effect free for a populated element.
     */
    @Test
    void test_GetValue_RepeatedCalls_AreIdempotentAndDoNotMutate() {
        // GIVEN
        final CanonicalType element = new CanonicalType(CANONICAL_URL);
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> first = accessorUnderTest.getValue();
        final Optional<String> second = accessorUnderTest.getValue();
        // THEN
        assertThat(first).isEqualTo(second).contains(CANONICAL_URL);
        assertThat(element.getValue()).isEqualTo(CANONICAL_URL);
    }

    /**
     * The empty branch is repeatable and never yields a {@code null} reference.
     */
    @Test
    void test_GetValue_RepeatedCallsOnEmptyElement_NeverReturnNull() {
        // GIVEN
        final CanonicalType element = new CanonicalType();
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> first = accessorUnderTest.getValue();
        final Optional<String> second = accessorUnderTest.getValue();
        // THEN
        assertThat(first).isNotNull().isEmpty();
        assertThat(second).isNotNull().isEmpty();
    }

    /**
     * Additional FHIR metadata (extensions) must not influence the returned primitive value.
     */
    @Test
    void test_GetValue_IgnoresExtensions() {
        // GIVEN
        final CanonicalType element = new CanonicalType();
        element.setValue(CANONICAL_URL);
        element.addExtension(new Extension("http://example.com/extensions#ignored"));
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN
        assertThat(actual).contains(CANONICAL_URL);
    }

    /**
     * {@code getValue()} is a pure getter: it never consults the injected cache.
     */
    @Test
    void test_GetValue_DoesNotInteractWithTheAccessorCache() {
        // GIVEN
        final CanonicalType element = new CanonicalType(CANONICAL_URL);
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        accessorUnderTest.getValue();
        // THEN
        verifyNoInteractions(cache);
    }

    /**
     * Fragments, version suffixes, relative references and non conforming content pass through.
     */
    @ParameterizedTest(name = "[{index}] raw value = ''{0}''")
    @ValueSource(strings = { "http://example.com/StructureDefinition/patient#local-fragment", "http://example.com/ValueSet/example|2.0.0", "StructureDefinition/patient", "not a valid uri with spaces and umlauts \u00e4\u00f6\u00fc" })
    void test_GetValue_SpecialFormats_ArePassedThroughUnchanged(final String value) {
        // GIVEN
        final CanonicalType element = new CanonicalType(value);
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN: no parsing, no truncation, no validation, no encoding
        assertThat(actual).isPresent().contains(value);
    }

    /**
     * Leading/trailing blanks are neither trimmed nor normalized.
     */
    @Test
    void test_GetValue_LeadingAndTrailingBlanks_AreNotTrimmed() {
        // GIVEN
        final String value = "  http://example.com/Value  ";
        final CanonicalType element = new CanonicalType(value);
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN
        assertThat(actual).contains(value);
    }

    /**
     * A very large canonical is returned in full - no truncation, no allocation problems.
     */
    @Test
    void test_GetValue_VeryLongValue_IsNotTruncated() {
        // GIVEN
        final StringBuilder builder = new StringBuilder("http://example.com/");
        for (int i = 0; i < 10_000; i++) {
            builder.append('a');
        }
        final String value = builder.toString();
        final CanonicalType element = new CanonicalType(value);
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN
        assertThat(actual).isPresent();
        assertThat(actual.get()).hasSize(value.length()).isEqualTo(value);
    }

    /**
     * Whitespace only content is neither trimmed nor treated as absent.
     */
    @Test
    void test_GetValue_WhitespaceOnlyContent_MirrorsHasValue() {
        // GIVEN
        final CanonicalType element = new CanonicalType("   ");
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN: the accessor delegates entirely to hasValue()
        assertThat(actual).isNotNull();
        assertThat(actual.isPresent()).isEqualTo(element.hasValue());
        if (actual.isPresent()) {
            assertThat(actual.get()).isEqualTo("   ");
        }
    }

    /**
     * The accessor always reads the live state across set / clear / set transitions.
     */
    @Test
    void test_GetValue_ReadsLiveStateAcrossSetClearSetTransitions() {
        // GIVEN
        final CanonicalType element = new CanonicalType();
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN / THEN: first assignment
        element.setValue("A");
        assertThat(accessorUnderTest.getValue()).contains("A");
        // WHEN / THEN: value cleared again
        element.setValue(null);
        assertThat(accessorUnderTest.getValue()).isEmpty();
        // WHEN / THEN: value assigned anew
        element.setValue("B");
        assertThat(accessorUnderTest.getValue()).contains("B");
    }

    /**
     * Overwrite semantics: the most recently assigned value wins.
     */
    @Test
    void test_GetValue_OverwrittenValueIsReturned() {
        // GIVEN
        final CanonicalType element = new CanonicalType("http://example.com/Value");
        element.setValue("http://example.com/Other");
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN
        assertThat(actual).contains("http://example.com/Other");
    }

    /**
     * An element id is metadata only and does not count as a value.
     */
    @Test
    void test_GetValue_IdOnlyElement_HasNoValue() {
        // GIVEN
        final CanonicalType element = new CanonicalType();
        element.setId("elem-1");
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN
        assertThat(element.hasValue()).isFalse();
        assertThat(actual).isEmpty();
    }

    /**
     * The HAPI primitive is unwrapped into a plain {@link String}.
     */
    @Test
    void test_GetValue_ReturnsPlainStringInsideAnOptional() {
        // GIVEN
        final CanonicalType element = new CanonicalType(CANONICAL_URL);
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN
        assertThat(actual).isInstanceOf(Optional.class);
        assertThat(actual.get()).isInstanceOf(String.class).isNotInstanceOf(CanonicalType.class);
    }

    /**
     * Polymorphic dispatch through the interface binding resolves to the R4 implementation.
     */
    @Test
    void test_GetValue_ThroughInterfaceReference_UsesTheR4Implementation() {
        // GIVEN
        final CanonicalType element = new CanonicalType(CANONICAL_URL);
        final ICanonicalTypeAccessor accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> actual = accessorUnderTest.getValue();
        // THEN
        assertThat(accessorUnderTest).isInstanceOf(CanonicalTypeAccessorR4.class);
        assertThat(actual).contains(CANONICAL_URL);
    }

    /**
     * The presence flag of the result never disagrees with the state of the wrapped element.
     */
    @Test
    void test_GetValue_PresenceFlagNeverDisagreesWithHasValue() {
        // GIVEN: a populated and an empty element
        final CanonicalType populated = new CanonicalType(CANONICAL_URL);
        final CanonicalType empty = new CanonicalType();
        // WHEN
        final Optional<String> populatedResult = accessorFor(populated).getValue();
        final Optional<String> emptyResult = accessorFor(empty).getValue();
        // THEN
        assertThat(populatedResult.isPresent()).isEqualTo(populated.hasValue());
        assertThat(emptyResult.isEmpty()).isEqualTo(!empty.hasValue());
    }

    /**
     * Defensive boundary test: there is no null guard, therefore dereferencing the wrapped element
     * surfaces as a {@link NullPointerException} (either at construction or at invocation) and the
     * method never silently returns {@code null}.
     */
    @Test
    void test_GetValue_NullWrappedElement_ThrowsNullPointerException() {
        // WHEN / THEN: invalid construction with a null element fails loudly
        assertThatThrownBy(() -> {
            final CanonicalTypeAccessorR4 invalid = new CanonicalTypeAccessorR4(cache, null);
            invalid.getValue();
        }).isInstanceOf(NullPointerException.class);
    }

    /**
     * Blind unwrapping of the empty branch result raises the standard {@code NoSuchElementException}.
     */
    @Test
    void test_GetValue_EmptyResult_UnwrappingGetThrowsNoSuchElementException() {
        // GIVEN
        final CanonicalType element = new CanonicalType();
        final Optional<String> actual = accessorFor(element).getValue();
        // THEN: the accessor itself completed normally ...
        assertThat(actual).isEmpty();
        // ... but the consumer's .get() call fails
        assertThatThrownBy(actual::get).isInstanceOf(NoSuchElementException.class).hasMessage("No value present");
    }

    /**
     * {@code orElseThrow()} propagates a standard exception - no exception translation layer.
     */
    @Test
    void test_GetValue_EmptyResult_OrElseThrowProducesStandardException() {
        // GIVEN
        final CanonicalType element = new CanonicalType();
        // clear the value afterwards
        element.setValue(null);
        final Optional<String> actual = accessorFor(element).getValue();
        // WHEN / THEN
        assertThat(actual).isEmpty();
        assertThatThrownBy(actual::orElseThrow).isInstanceOf(NoSuchElementException.class);
    }

    /**
     * Graceful (non exceptional) consumption paths of the empty branch result.
     */
    @Test
    void test_GetValue_EmptyResult_FallbackPathsAreSafe() {
        // GIVEN
        final CanonicalType element = new CanonicalType();
        final Optional<String> actual = accessorFor(element).getValue();
        // WHEN / THEN: no exception is thrown on either fallback path
        assertThat(actual.orElse("fallback")).isEqualTo("fallback");
        assertThat(actual.orElse(null)).isNull();
        assertThat(actual.orElse("fallback")).isEqualTo(actual.orElse("fallback"));
    }

    /**
     * Counterpart: a populated element can never trigger {@code NoSuchElementException}.
     */
    @Test
    void test_GetValue_PresentResult_GetReturnsTheValueWithoutException() {
        // GIVEN
        final CanonicalType element = new CanonicalType("http://example.com/Value");
        final Optional<String> actual = accessorFor(element).getValue();
        // WHEN / THEN
        assertThat(actual.get()).isEqualTo("http://example.com/Value");
    }

    /**
     * Functional pipelines compose safely with the empty branch result.
     */
    @Test
    void test_GetValue_EmptyResult_ComposesSafelyWithFunctionalPipelines() {
        // GIVEN
        final CanonicalType element = new CanonicalType();
        final Optional<String> actual = accessorFor(element).getValue();
        // WHEN / THEN: mapping produces an empty stream and ifPresent is never invoked
        assertThat(actual.map(String::toUpperCase).stream().count()).isZero();
        actual.ifPresent(value -> fail("ifPresent consumer must not be invoked for an empty result"));
    }

    /**
     * An already delivered result is an immutable snapshot, unaffected by later overwrites.
     */
    @Test
    void test_GetValue_PreviouslyReturnedOptionalIsNotAffectedByLaterMutation() {
        // GIVEN
        final CanonicalType element = new CanonicalType("http://example.com/A");
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> first = accessorUnderTest.getValue();
        element.setValue("http://example.com/B");
        final Optional<String> second = accessorUnderTest.getValue();
        // THEN
        assertThat(first).contains("http://example.com/A");
        assertThat(second).contains("http://example.com/B");
    }

    /**
     * Clearing the element after a successful call cannot invalidate a delivered result.
     */
    @Test
    void test_GetValue_ClearingAfterGetValueKeepsTheDeliveredSnapshot() {
        // GIVEN
        final CanonicalType element = new CanonicalType("http://example.com/A");
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> first = accessorUnderTest.getValue();
        // clear the value
        element.setValue(null);
        final Optional<String> second = accessorUnderTest.getValue();
        // THEN: no IllegalStateException / ConcurrentModificationException is raised
        assertThat(first).contains("http://example.com/A");
        assertThat(second).isEmpty();
    }

    /**
     * Every invocation creates a fresh {@link Optional} wrapper - nothing is cached.
     */
    @Test
    void test_GetValue_EveryInvocationCreatesANewOptionalInstance() {
        // GIVEN
        final CanonicalType element = new CanonicalType(CANONICAL_URL);
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN
        final Optional<String> first = accessorUnderTest.getValue();
        final Optional<String> second = accessorUnderTest.getValue();
        // THEN
        assertThat(first).isEqualTo(second);
        assertThat(first).isNotSameAs(second);
    }

    /**
     * Stress test: HAPI primitives are not thread safe, therefore the read-only path must degrade
     * gracefully (possibly stale observations) instead of failing loudly.
     */
    @Test
    void test_GetValue_ConcurrentReadsDuringMutation_NeverFail() throws Exception {
        // GIVEN: one shared element mutated by a single writer thread
        final CanonicalType shared = new CanonicalType(VALUE_V1);
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(shared);
        final Set<Optional<String>> observed = ConcurrentHashMap.newKeySet();
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final CountDownLatch startSignal = new CountDownLatch(1);
        final ExecutorService executor = Executors.newFixedThreadPool(READER_COUNT + 1);
        try {
            // WHEN: one writer mutates while several readers repeatedly call getValue()
            final Future<?> writer = executor.submit(() -> {
                try {
                    startSignal.await();
                    for (int i = 0; i < WRITE_ITERATIONS; i++) {
                        shared.setValue((i & 1) == 0 ? VALUE_V1 : VALUE_V2);
                    }
                } catch (Throwable t) {
                    failure.compareAndSet(null, t);
                }
            });
            final List<Future<?>> readers = new ArrayList<>();
            for (int r = 0; r < READER_COUNT; r++) {
                readers.add(executor.submit(() -> {
                    try {
                        startSignal.await();
                        for (int i = 0; i < READ_ITERATIONS; i++) {
                            final Optional<String> result = accessorUnderTest.getValue();
                            if (result == null) {
                                throw new IllegalStateException("getValue() must never return null");
                            }
                            observed.add(result);
                        }
                    } catch (Throwable t) {
                        failure.compareAndSet(null, t);
                    }
                }));
            }
            startSignal.countDown();
            writer.get(30, TimeUnit.SECONDS);
            for (final Future<?> reader : readers) {
                reader.get(30, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
        // THEN: nothing threw, no null was handed out and only the written values were observed
        assertThat(failure.get()).isNull();
        assertThat(observed).isNotEmpty().doesNotContainNull();
        assertThat(observed).containsOnly(Optional.of(VALUE_V1), Optional.of(VALUE_V2));
    }

    /**
     * Two independently wired accessors must never mix up their results (no shared/static state).
     */
    @Test
    void test_GetValue_IndependentAccessorsHaveNoCrossTalk() throws Exception {
        // GIVEN
        final CanonicalType populated = new CanonicalType("http://example.com/One");
        final CanonicalType empty = new CanonicalType();
        final CanonicalTypeAccessorR4 accessorOne = accessorFor(populated);
        final CanonicalTypeAccessorR4 accessorTwo = accessorFor(empty);
        final Set<Optional<String>> resultsOne = ConcurrentHashMap.newKeySet();
        final Set<Optional<String>> resultsTwo = ConcurrentHashMap.newKeySet();
        final AtomicReference<Throwable> failure = new AtomicReference<>();
        final ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            // WHEN: both accessors are read concurrently from separate threads
            final Future<?> futureOne = executor.submit(() -> {
                try {
                    for (int i = 0; i < READ_ITERATIONS; i++) {
                        resultsOne.add(accessorOne.getValue());
                    }
                } catch (Throwable t) {
                    failure.compareAndSet(null, t);
                }
            });
            final Future<?> futureTwo = executor.submit(() -> {
                try {
                    for (int i = 0; i < READ_ITERATIONS; i++) {
                        resultsTwo.add(accessorTwo.getValue());
                    }
                } catch (Throwable t) {
                    failure.compareAndSet(null, t);
                }
            });
            futureOne.get(30, TimeUnit.SECONDS);
            futureTwo.get(30, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }
        // THEN: each accessor consistently reports its own element
        assertThat(failure.get()).isNull();
        assertThat(resultsOne).containsExactly(Optional.of("http://example.com/One"));
        assertThat(resultsTwo).containsExactly(Optional.empty());
    }

    /**
     * Consolidated matrix proving that - apart from a {@code null} wrapped element - {@code
     * getValue()} has no reachable failure path: it performs no validation, parsing or trimming and
     * strictly mirrors {@link CanonicalType#hasValue()}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stateSweepElements")
    void test_GetValue_StateSweep_NeverThrowsAndMirrorsHasValue(final String description, final CanonicalType element) {
        // GIVEN
        final CanonicalTypeAccessorR4 accessorUnderTest = accessorFor(element);
        // WHEN: the focal method must not throw for any non-null wrapped element
        final Optional<String> actual;
        try {
            actual = accessorUnderTest.getValue();
        } catch (final RuntimeException e) {
            fail("getValue() must not throw for element '" + description + "': " + e);
            return;
        }
        // THEN: the result is never null and follows hasValue() exactly
        assertThat(actual).isNotNull();
        assertThat(actual.isPresent()).isEqualTo(element.hasValue());
        if (actual.isPresent()) {
            assertThat(actual.get()).isEqualTo(element.getValue());
        }
    }
}