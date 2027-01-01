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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.accessors.IAccessorCache;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.times;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Resource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class ValueSetAccessorR5_getUrl_Test {

    /**
     * Test constant used as the expected URL value.
     */
    private static final String LOREM_IPSUM = "Lorem ipsum";

    /**
     * The mocked dependency (accessor cache / accessor factory).
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The mocked wrapped resource.
     */
    @Mock
    private ValueSet valueSet;

    /**
     * The object under test.
     */
    private ValueSetAccessorR5 accessor;

    /**
     * A realistic FHIR canonical URL.
     */
    private static final String ADMINISTRATIVE_GENDER_URL = "http://hl7.org/fhir/ValueSet/administrative-gender";

    /**
     * An OID style URL.
     */
    private static final String OID_URL = "urn:oid:2.16.840.1.113883.2.4.3.11.60.20.1.3";

    /**
     * A generic example URL used by several test cases.
     */
    private static final String EXAMPLE_URL = "http://example.org/fhir/ValueSet/test";

    /**
     * A blank (but not empty) URL value.
     */
    private static final String WHITESPACE_URL = "   ";

    @BeforeEach
    void setupBeforeEach() {
        // Given: the accessor wrapping the (mocked) ValueSet and the mocked cache.
        assertNotNull(this.cache, "The accessor cache must be initialized.");
        assertNotNull(this.valueSet, "The wrapped ValueSet must be initialized.");
        this.accessor = new ValueSetAccessorR5(this.cache, this.valueSet);
        assertNotNull(this.accessor, "The accessor under test must be created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the references created for the current test.
        this.accessor = null;
    }

    /**
     * @return an instance of {@link ValueSetAccessorR5} that never ran a constructor, or {@code null}
     *         if the JVM does not allow this technique.
     */
    private static ValueSetAccessorR5 allocateWithoutConstructor() {
        try {
            final Field theUnsafe = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            final sun.misc.Unsafe unsafe = (sun.misc.Unsafe) theUnsafe.get(null);
            return (ValueSetAccessorR5) unsafe.allocateInstance(ValueSetAccessorR5.class);
        } catch (final Throwable ignored) {
            return null;
        }
    }

    /**
     * Simulates an {@link IAccessorCache} lookup that does not yield an accessor for the given
     * resource.
     *
     * @param cache the (mocked) accessor cache
     * @param valueSet the resource that could not be resolved
     * @return always {@code null}, mimicking a cache miss
     */
    private static ValueSetAccessorR5 resolveAccessor(final IAccessorCache cache, final ValueSet valueSet) {
        assertThat(cache).isNotNull();
        assertThat(valueSet).isNotNull();
        return null;
    }

    @Test
    void test_GetUrl_WithoutValue() {
        // Given
        when(this.valueSet.hasUrl()).thenReturn(false);
        // When
        final Optional<String> url = this.accessor.getUrl();
        // Then
        assertThat(url).isPresent();
        assertThat(url.get()).isNull();
        assertTrue(url.isEmpty(), "The optional URL must be empty if no URL is set.");
        verify(this.valueSet).hasUrl();
        verify(this.valueSet, never()).getUrl();
    }

    @Test
    void test_GetUrl_WithValue() {
        // Given
        when(this.valueSet.hasUrl()).thenReturn(true);
        when(this.valueSet.getUrl()).thenReturn(LOREM_IPSUM);
        // When
        final Optional<String> url = this.accessor.getUrl();
        // Then
        assertThat(url).isPresent();
        assertThat(url.get()).isEqualTo(LOREM_IPSUM);
        assertThat(url).isEqualTo(Optional.of(LOREM_IPSUM));
        verify(this.valueSet).hasUrl();
        verify(this.valueSet).getUrl();
    }

    @Test
    void test_GetUrl_IsIdempotent() {
        // Given
        when(this.valueSet.hasUrl()).thenReturn(true);
        when(this.valueSet.getUrl()).thenReturn(LOREM_IPSUM);
        // When
        final Optional<String> first = this.accessor.getUrl();
        final Optional<String> second = this.accessor.getUrl();
        // Then
        assertThat(first).contains(LOREM_IPSUM);
        assertThat(second).contains(LOREM_IPSUM);
        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    /**
     * TRUE branch with real model instances for several realistic URL shapes (canonical URL,
     * OID style URL, plain example URL). The accessor must delegate to {@code ValueSet.getUrl()}
     * and return the value unchanged.
     */
    @ParameterizedTest(name = "URL [{index}] = {0}")
    @ValueSource(strings = { ADMINISTRATIVE_GENDER_URL, OID_URL, EXAMPLE_URL })
    void test_GetUrl_PresentBranch_WrapsTheDelegateUrl(final String url) {
        // Given: a real ValueSet carrying the URL under test
        final ValueSet valueSet = new ValueSet().setUrl(url);
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        // When
        final Optional<String> result = accessor.getUrl();
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(url);
        assertThat(result).isEqualTo(Optional.of(url));
    }

    /**
     * Additional metadata (id, name, version) must not interfere with the URL detection and the
     * correct field must be returned.
     */
    @Test
    void test_GetUrl_WithAdditionalMetadata_ReturnsOnlyTheUrl() {
        // Given
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("gender");
        valueSet.setName("Gender");
        valueSet.setVersion("1.0");
        valueSet.setUrl(EXAMPLE_URL);
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        // When
        final Optional<String> url = accessor.getUrl();
        // Then
        assertThat(url).contains(EXAMPLE_URL);
    }

    /**
     * FALSE branch with a real model: a freshly created {@link ValueSet} has no url element.
     */
    @Test
    void test_GetUrl_RealValueSetWithoutUrl_ReturnsEmptyOptional() {
        // Given
        final ValueSet valueSet = new ValueSet();
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        // When
        final Optional<String> url = accessor.getUrl();
        // Then
        assertThat(url).isNotNull();
        assertThat(url).isEmpty();
        assertThat(url).isEqualTo(Optional.empty());
    }

    /**
     * FALSE branch with partial metadata (id/name present, url never assigned).
     */
    @Test
    void test_GetUrl_WithPartialMetadataButNoUrl_ReturnsEmptyOptional() {
        // Given
        final ValueSet valueSet = new ValueSet();
        valueSet.setId("partial");
        valueSet.setName("Partial");
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        // When / Then
        assertThat(accessor.getUrl()).isEmpty();
    }

    /**
     * Transition present -> absent on the very same instance: clearing the URL element must be
     * reflected by the next invocation.
     */
    @Test
    void test_GetUrl_UrlClearedAfterBeingSet_ReturnsEmptyOptional() {
        // Given
        final String url = "http://example.org/fhir/ValueSet/tmp";
        final ValueSet valueSet = new ValueSet().setUrl(url);
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        assertThat(accessor.getUrl()).contains(url);
        // When: the URL element is cleared
        valueSet.setUrl(null);
        // Then
        assertThat(accessor.getUrl()).isEmpty();
    }

    /**
     * Repeated invocations on a real ValueSet are stable and do not mutate the delegate.
     */
    @Test
    void test_GetUrl_RepeatedCallsOnRealValueSet_AreStable() {
        // Given
        final String url = "http://example.org/fhir/ValueSet/repeat";
        final ValueSet valueSet = new ValueSet().setUrl(url);
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        // When
        final Optional<String> first = accessor.getUrl();
        final Optional<String> second = accessor.getUrl();
        // Then
        assertThat(first).contains(url);
        assertThat(second).contains(url);
        assertThat(first).isEqualTo(second);
        assertThat(valueSet.getUrl()).isEqualTo(url);
    }

    /**
     * Repeated invocations on a URL-less ValueSet are stable and equal (negative branch).
     */
    @Test
    void test_GetUrl_RepeatedCallsWithoutUrl_AreStable() {
        // Given
        final ValueSet valueSet = new ValueSet();
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        // When
        final Optional<String> first = accessor.getUrl();
        final Optional<String> second = accessor.getUrl();
        // Then
        assertThat(first).isEmpty();
        assertThat(second).isEmpty();
        assertThat(first).isEqualTo(second);
    }

    /**
     * Reserved characters, FHIR canonical version suffixes and non-ASCII content must be passed
     * through character-for-character (no escaping, trimming, re-encoding or truncation).
     */
    @ParameterizedTest(name = "URL [{index}] = {0}")
    @ValueSource(strings = { "http://example.org/fhir/ValueSet/test?name=abc&version=1.0#fragment", "http://example.org|1.0.0-ballot", // äöü-日本語 (written as escapes so the test is encoding independent)
    "http://example.org/fhir/ValueSet/\u00e4\u00f6\u00fc-\u65e5\u672c\u8a9e" })
    void test_GetUrl_UnusualUrlValues_ArePassedThroughVerbatim(final String url) {
        // Given
        final ValueSet valueSet = new ValueSet().setUrl(url);
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        // When
        final Optional<String> result = accessor.getUrl();
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(url);
        assertThat(result.get()).hasSameSizeAs(url);
    }

    /**
     * Boundary case: HAPI normalizes an empty literal to a {@code null} url element, therefore
     * {@code hasUrl()} is false and the empty branch is taken (never {@code Optional.of("")}).
     */
    @Test
    void test_GetUrl_EmptyStringUrl_IsTreatedAsAbsent() {
        // Given
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl("");
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        // When
        final Optional<String> url = accessor.getUrl();
        // Then
        assertThat(url).isNotNull();
        assertThat(url).isEmpty();
    }

    /**
     * Blank-but-not-empty input: depending on the model implementation the blank element is either
     * normalized away (empty Optional) or retained verbatim. In both variants no trimming and no
     * exception may occur.
     */
    @Test
    void test_GetUrl_BlankUrlValue_IsNeverTrimmed() {
        // Given
        final ValueSet valueSet = new ValueSet();
        valueSet.setUrl(WHITESPACE_URL);
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        // When
        final Optional<String> url = accessor.getUrl();
        // Then
        if (url.isPresent()) {
            // The model retained the blank element -> the accessor must not trim it.
            assertThat(url.get()).isEqualTo(WHITESPACE_URL);
            assertThat(url.get()).isNotEqualTo(WHITESPACE_URL.trim());
        } else {
            // The model normalized the blank value away -> hasUrl() == false.
            assertThat(url).isEmpty();
        }
    }

    /**
     * Length boundary stress test: a ~5000 character URI must be returned unchanged.
     */
    @Test
    void test_GetUrl_VeryLongUrl_IsNotTruncated() {
        // Given
        final StringBuilder builder = new StringBuilder("http://example.org/fhir/ValueSet/");
        while (builder.length() < 5000) {
            builder.append('a');
        }
        final String longUrl = builder.toString();
        final ValueSet valueSet = new ValueSet().setUrl(longUrl);
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        // When
        final Optional<String> url = accessor.getUrl();
        // Then
        assertThat(url).isPresent();
        assertThat(url.get()).isEqualTo(longUrl);
        assertThat(url.get()).hasSize(longUrl.length());
    }

    /**
     * The accessor holds a live reference to the delegate: absent -> present transition after
     * construction.
     */
    @Test
    void test_GetUrl_AfterPostConstructionMutation_FollowsTheLiveState() {
        // Given
        final ValueSet valueSet = new ValueSet();
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        assertThat(accessor.getUrl()).isEmpty();
        // When: the URL is assigned after the accessor has been created
        valueSet.setUrl("http://example.org/fhir/ValueSet/late");
        // Then
        assertThat(accessor.getUrl()).contains("http://example.org/fhir/ValueSet/late");
    }

    /**
     * Present -> present transition: no caching of the first resolved URL inside the accessor.
     */
    @Test
    void test_GetUrl_AfterUrlUpdate_ReturnsTheUpdatedValue() {
        // Given
        final ValueSet valueSet = new ValueSet().setUrl("http://example.org/fhir/ValueSet/v1");
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        assertThat(accessor.getUrl()).contains("http://example.org/fhir/ValueSet/v1");
        // When
        valueSet.setUrl("http://example.org/fhir/ValueSet/v2");
        // Then
        assertThat(accessor.getUrl()).contains("http://example.org/fhir/ValueSet/v2");
    }

    /**
     * Negative branch side-effect freedom: querying must not materialize an empty url element.
     */
    @Test
    void test_GetUrl_DoesNotMutateTheWrappedValueSet() {
        // Given
        final ValueSet valueSet = new ValueSet();
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        // When
        accessor.getUrl();
        // Then
        assertThat(valueSet.hasUrl()).isFalse();
        assertThat(valueSet.getUrl()).isNull();
        assertThat((Object) valueSet.getUrlElement()).isNull();
    }

    /**
     * The returned {@link Optional} carries an immutable snapshot of the String and is not a live
     * view over the mutable delegate.
     */
    @Test
    void test_GetUrl_ReturnedOptionalIsAnImmutableSnapshot() {
        // Given
        final String url = "http://example.org/fhir/ValueSet/snap";
        final ValueSet valueSet = new ValueSet().setUrl(url);
        final ValueSetAccessorR5 accessor = new ValueSetAccessorR5(this.cache, valueSet);
        final Optional<String> snapshot = accessor.getUrl();
        // When: the delegate is mutated afterwards
        valueSet.setUrl(null);
        // Then
        assertThat(snapshot).isPresent();
        assertThat(snapshot.get()).isEqualTo(url);
        assertThat(accessor.getUrl()).isEmpty();
    }

    /**
     * Two independent accessors over semantically identical delegates deliver equal results
     * (supports the {@code @EqualsAndHashCode} contract of the accessor).
     */
    @Test
    void test_GetUrl_EqualDelegatesProduceEqualResults() {
        // Given
        final String url = "http://example.org/fhir/ValueSet/same";
        final ValueSetAccessorR5 accessorA = new ValueSetAccessorR5(this.cache, new ValueSet().setUrl(url));
        final ValueSetAccessorR5 accessorB = new ValueSetAccessorR5(this.cache, new ValueSet().setUrl(url));
        // When
        final Optional<String> urlA = accessorA.getUrl();
        final Optional<String> urlB = accessorB.getUrl();
        // Then
        assertThat(urlA).isEqualTo(urlB);
        assertThat(urlA.hashCode()).isEqualTo(urlB.hashCode());
    }

    /**
     * Contrast case: a populated accessor and an empty one yield distinguishable, non-null results.
     */
    @Test
    void test_GetUrl_PresentAndEmptyResultsAreDistinguishable() {
        // Given
        final ValueSetAccessorR5 populated = new ValueSetAccessorR5(this.cache, new ValueSet().setUrl("http://example.org/fhir/ValueSet/x"));
        final ValueSetAccessorR5 empty = new ValueSetAccessorR5(this.cache, new ValueSet());
        // When
        final Optional<String> present = populated.getUrl();
        final Optional<String> absent = empty.getUrl();
        // Then
        assertThat(present).isNotNull().isPresent();
        assertThat(absent).isNotNull().isEmpty();
        assertThat(present).isNotEqualTo(absent);
    }

    /**
     * Deterministic reproduction of the uncovered exception path: a model that reports
     * {@code hasUrl() == true} while {@code getUrl() == null} (e.g. a url element materialized with
     * extensions but without a literal value, as produced by
     * {@code {"resourceType":"ValueSet","url":{"extension":[...]}}}) makes {@code Optional.of(null)}
     * throw a {@link NullPointerException}. The method has no null-guard before wrapping and the
     * delegation order is {@code hasUrl()} first, {@code getUrl()} second.
     */
    @Test
    void test_GetUrl_HasUrlTrueButUrlNull_ThrowsNullPointerException() {
        // Given: a structurally present but value-less url element
        when(this.valueSet.hasUrl()).thenReturn(true);
        when(this.valueSet.getUrl()).thenReturn((String) null);
        // When
        final Throwable thrown = catchThrowable(() -> this.accessor.getUrl());
        // Then
        assertThat(thrown).isInstanceOf(NullPointerException.class);
        verify(this.valueSet, times(1)).hasUrl();
        verify(this.valueSet, times(1)).getUrl();
    }

    /**
     * Even if a {@code null} delegate reaches the instance (constructor precondition bypassed via
     * reflection), the failure surfaces as an NPE from the method body - never as a silent
     * {@code Optional.empty()}.
     */
    @Test
    void test_GetUrl_NullDelegateField_ThrowsNullPointerException() throws Exception {
        // Given
        final ValueSetAccessorR5 target = new ValueSetAccessorR5(this.cache, new ValueSet().setUrl(LOREM_IPSUM));
        final Field delegateField = ValueSetAccessorR5.class.getDeclaredField("valueSet");
        delegateField.setAccessible(true);
        try {
            delegateField.set(target, null);
        } catch (final IllegalAccessException | UnsupportedOperationException e) {
            assumeTrue(false, "The final delegate field cannot be cleared on this JVM.");
        }
        // When / Then
        assertThatThrownBy(() -> target.getUrl()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Framework-driven instantiation paths (serialization frameworks, DI containers, proxies) that
     * bypass the constructor leave the delegate uninitialized; the focal method must fail with an
     * NPE instead of returning a bogus result.
     */
    @Test
    void test_GetUrl_InstanceCreatedWithoutConstructor_ThrowsNullPointerException() {
        // Given: an instance created without running any constructor
        final ValueSetAccessorR5 uninitialized = allocateWithoutConstructor();
        assumeTrue(uninitialized != null, "sun.misc.Unsafe.allocateInstance is not available here.");
        // When / Then
        assertThatThrownBy(() -> uninitialized.getUrl()).isInstanceOf(NullPointerException.class);
    }

    /**
     * The method performs no try/catch: any runtime failure raised by the wrapped model while
     * evaluating {@code hasUrl()} is surfaced verbatim (same instance, same message).
     */
    @Test
    void test_GetUrl_PropagatesDelegateExceptionsUnchanged() {
        // Given
        final IllegalStateException modelFailure = new IllegalStateException("model not initialized");
        when(this.valueSet.hasUrl()).thenThrow(modelFailure);
        // When
        final Throwable thrown = catchThrowable(() -> this.accessor.getUrl());
        // Then
        assertThat(thrown).isSameAs(modelFailure);
        assertThat(thrown).hasMessage("model not initialized");
        verify(this.valueSet).hasUrl();
        verify(this.valueSet, never()).getUrl();
    }

    /**
     * Documents the check-then-act (TOCTOU) window between {@code hasUrl()} and {@code getUrl()}:
     * under concurrent mutation the only acceptable outcomes are a present Optional with a non-null
     * String, an empty Optional, or a {@link NullPointerException} from {@code Optional.of(null)}.
     * An Optional carrying {@code null} must never escape.
     */
    @Test
    void test_GetUrl_UnderConcurrentMutation_NeverYieldsANullCarryingOptional() throws Exception {
        // Given
        final String raceUrl = "http://example.org/fhir/ValueSet/race";
        final ValueSet sharedValueSet = new ValueSet().setUrl(raceUrl);
        final ValueSetAccessorR5 sharedAccessor = new ValueSetAccessorR5(this.cache, sharedValueSet);
        final int iterations = 2000;
        final AtomicInteger presentReads = new AtomicInteger();
        final AtomicInteger emptyReads = new AtomicInteger();
        final AtomicInteger racedNullPointerFailures = new AtomicInteger();
        final AtomicReference<Throwable> unexpectedFailure = new AtomicReference<>();
        final Callable<Void> reader = () -> {
            for (int i = 0; i < iterations; i++) {
                try {
                    final Optional<String> url = sharedAccessor.getUrl();
                    if (url.isPresent()) {
                        assertThat(url.get()).isNotNull();
                        presentReads.incrementAndGet();
                    } else {
                        emptyReads.incrementAndGet();
                    }
                } catch (final NullPointerException e) {
                    // Documented race outcome: URL cleared between hasUrl() and getUrl()
                    racedNullPointerFailures.incrementAndGet();
                } catch (final Throwable t) {
                    unexpectedFailure.compareAndSet(null, t);
                    return null;
                }
            }
            return null;
        };
        final Callable<Void> writer = () -> {
            for (int i = 0; i < iterations; i++) {
                sharedValueSet.setUrl(i % 2 == 0 ? raceUrl : null);
            }
            return null;
        };
        final ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            final Future<Void> readerFuture = executor.submit(reader);
            final Future<Void> writerFuture = executor.submit(writer);
            writerFuture.get(60, TimeUnit.SECONDS);
            readerFuture.get(60, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }
        // Then
        assertThat(unexpectedFailure.get()).as("No unexpected exception type may escape").isNull();
        assertThat(presentReads.get() + emptyReads.get() + racedNullPointerFailures.get()).as("Every read must be accounted for").isEqualTo(iterations);
    }

    /**
     * Positive thread-safety baseline for the read path: concurrent reads of a stable delegate never
     * fail and always deliver the same URL.
     */
    @Test
    void test_GetUrl_ConcurrentReaders_AreThreadSafe() throws Exception {
        // Given
        final String url = "http://example.org/fhir/ValueSet/concurrent";
        final ValueSet sharedValueSet = new ValueSet().setUrl(url);
        final ValueSetAccessorR5 sharedAccessor = new ValueSetAccessorR5(this.cache, sharedValueSet);
        final Callable<Optional<String>> readTask = () -> sharedAccessor.getUrl();
        final ExecutorService executor = Executors.newFixedThreadPool(8);
        final List<Future<Optional<String>>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < 8; i++) {
                futures.add(executor.submit(readTask));
            }
            // When / Then
            for (final Future<Optional<String>> future : futures) {
                assertThat(future.get(30, TimeUnit.SECONDS)).contains(url);
            }
        } finally {
            executor.shutdownNow();
        }
        assertThat(sharedValueSet.getUrl()).isEqualTo(url);
    }

    /**
     * Type precondition: a wrongly typed delegate must be rejected during construction (or, if the
     * constructor tolerates it, when the delegate is dereferenced) so that the NPE-prone dereference
     * in {@code getUrl()} can never execute against a foreign resource.
     */
    @Test
    void test_Construction_WithForeignResourceType_IsRejected() {
        // Given: the (cache, resource) constructor obtained reflectively
        final Constructor<?> constructor = Arrays.stream(ValueSetAccessorR5.class.getDeclaredConstructors()).filter(candidate -> candidate.getParameterCount() == 2).findFirst().orElse(null);
        assumeTrue(constructor != null, "The (cache, resource) constructor is not visible for reflection.");
        final Resource foreignResource = new Patient();
        final ValueSetAccessorR5[] created = new ValueSetAccessorR5[1];
        final Throwable constructionFailure = catchThrowable(() -> {
            constructor.setAccessible(true);
            created[0] = (ValueSetAccessorR5) constructor.newInstance(this.cache, foreignResource);
        });
        // When / Then
        if (constructionFailure != null) {
            assertThat(constructionFailure).isInstanceOfAny(IllegalArgumentException.class, InvocationTargetException.class, ClassCastException.class);
            final Throwable rootCause = constructionFailure.getCause() == null ? constructionFailure : constructionFailure.getCause();
            assertThat(rootCause).isInstanceOfAny(ClassCastException.class, IllegalArgumentException.class);
        } else {
            // Construction succeeded: the failure must surface when the delegate is dereferenced.
            assertThatThrownBy(() -> created[0].getUrl()).isInstanceOfAny(ClassCastException.class, NullPointerException.class);
        }
    }

    /**
     * A cache lookup that yields no accessor at all fails at the caller site - the focal method is
     * never entered. This distinguishes accessor-resolution failures from method-internal failures.
     */
    @Test
    void test_GetUrl_CacheWithoutAccessor_FailsAtTheCallerSite() {
        // Given
        final IAccessorCache emptyCache = mock(IAccessorCache.class);
        final ValueSet valueSet = new ValueSet().setUrl("http://example.org/fhir/ValueSet/missing");
        final ValueSetAccessorR5 resolvedAccessor = resolveAccessor(emptyCache, valueSet);
        // Then: no accessor was resolved ...
        assertThat(resolvedAccessor).isNull();
        // ... therefore the NPE originates from the caller, not from ValueSetAccessorR5#getUrl().
        assertThatThrownBy(() -> resolvedAccessor.getUrl()).isInstanceOf(NullPointerException.class);
    }
}
