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
 * See the License LocatorSelector_makeAbsoluteValueSetReference_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verifyNoInteractions;
import com.google.common.base.Suppliers;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_makeAbsoluteValueSetReference_Test {

    /**
     * A typical relative value set reference used within FHIR resources.
     */
    private static final String RELATIVE_VALUE_SET_REFERENCE = "ValueSet/patient";

    /**
     * A second, distinct reference used to check that references are resolved individually.
     */
    private static final String OTHER_RELATIVE_VALUE_SET_REFERENCE = "ValueSet/administrative-gender";

    /**
     * Shared, reusable mock used LocatorSelector_makeAbsoluteValueSetReference_Testthe expensive one-time initialization in {@code @BeforeAll}.
     */
    private static IContextProvider sharedContextProvider;

    /**
     * Mocked dependency of the class under test.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * The object under test.
     */
    private LocatorSelector selector;

    /**
     * Allows capturing invocations which may throw checked as well as unchecked throwables.
     */
    @FunctionalInterface
    private interface ThrowingInvocation {

        URI invoke() throws Throwable;
    }

    /**
     * Immutable snapshot of one focal-method invocation: either a resulting URI or the thrown throwable.
     */
    private static final class Outcome {

        private final URI value;

        private final Throwable failure;

        private Outcome(final URI value, final Throwable failure) {
            this.value = value;
            this.failure = failure;
        }

        private static Outcome success(final URI value) {
            return new Outcome(value, null);
        }

        private static Outcome failure(final Throwable failure) {
            return new Outcome(null, failure);
        }

        private boolean succeeded() {
            return failure == null;
        }

        private URI value() {
            return value;
        }

        private Throwable failure() {
            return failure;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Create the (relatively expensive) collaborator mock only once per test class.
        sharedContextProvider = mock(IContextProvider.class);
        when(sharedContextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh mock per test to guarantee isolation of the interaction verification.
        reset(contextProvider);
        // GIVEN a release independent selector wired to a mocked context provider
        selector = new LocatorSelector(contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        selector = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedContextProvider = null;
    }

    private static Stream<Arguments> delegationReferences() {
        return Stream.of(// relative reference
        Arguments.of("ValueSet/example"), // already absolute reference (pass-through)
        Arguments.of("http://hl7.org/fhir/ValueSet/example"), // empty reference - outcome is defined solely by the delegate
        Arguments.of(""), // illegal URI syntax - the delegate's exception must escape unwrapped
        Arguments.of("ValueSet/illegal reference with spaces and \\ characters"), // null reference - whatever the delegate does must be propagated unchanged
        Arguments.of((Object) null));
    }

    /**
     * All FHIR releases which must currently be rejected (everything but R4).
     */
    private static List<FhirVersionEnum> unsupportedVersions() {
        return Stream.of(FhirVersionEnum.values()).filter(version -> version != FhirVersionEnum.R4).collect(Collectors.toList());
    }

    /**
     * An arbitrary unsupported release; resolved dynamically to stay compilable across HAPI versions.
     */
    private static FhirVersionEnum anyUnsupportedVersion() {
        return Stream.of(FhirVersionEnum.values()).filter(version -> version != FhirVersionEnum.R4).findFirst().orElseThrow(() -> new IllegalStateException("no non-R4 FHIR version available"));
    }

    private static Stream<Arguments> unusualButLegalReferences() {
        return Stream.of(// fragment component
        Arguments.of("ValueSet/example|#myFragment"), // query parameters
        Arguments.of("ValueSet/example?version=1.0.0"), // non ASCII characters
        Arguments.of("ValueSet/umlaut-\u00e4\u00f6\u00fc-\u00df"), // very long identifier (length boundary)
        Arguments.of("ValueSet/" + "a".repeat(10000)), // whitespace only (blank but not empty)
        Arguments.of("   "));
    }

    private static Outcome resolve(final ThrowingInvocation invocation) {
        try {
            return Outcome.success(invocation.invoke());
        } catch (final Throwable thrown) {
            return Outcome.failure(thrown);
        }
    }

    /**
     * Executes the focal method and captures either its result or its failure.
     */
    private Outcome resolveViaSelector(final String reference) {
        return resolve(() -> selector.makeAbsoluteValueSetReference(reference));
    }

    /**
     * Executes the very same operation on a freshly created release dependent locator. The instantiation
     * is part of the captured invocation so that a possibly failing construction is treated exactly like a
     * failing resolution (both are equally delegated by the class under test).
     */
    private Outcome resolveViaReleaseLocator(final String reference) {
        return resolve(() -> new FrameworkTypeLocatorR4(contextProvider).makeAbsoluteValueSetReference(reference));
    }

    /**
     * Asserts that {@link LocatorSelector#makeAbsoluteValueSetReference(String)} is a pure forwarder:
     * success/failure, resulting URI and failure type/message must match the release dependent locator.
     */
    private void assertBehavesLikeReleaseLocator(final String reference) {
        final Outcome viaSelector = resolveViaSelector(reference);
        final Outcome viaLocator = resolveViaReleaseLocator(reference);
        assertThat(viaSelector.succeeded()).as("selector and R4 locator must agree on success/failure for <%s>", reference).isEqualTo(viaLocator.succeeded());
        if (viaLocator.succeeded()) {
            assertThat(viaSelector.value()).as("returned URI").isEqualTo(viaLocator.value());
        } else {
            assertThat(viaSelector.failure()).as("failure must not be wrapped").isNotNull();
            assertThat(viaSelector.failure().getClass()).as("exception type must originate from the delegate").isEqualTo(viaLocator.failure().getClass());
            assertThat(viaSelector.failure().getMessage()).as("exception message must originate from the delegate").isEqualTo(viaLocator.failure().getMessage());
        }
    }

    /**
     * Verifies that the rejection carries information about the offending FHIR release.
     */
    private static void assertThatIdentifiesRelease(final UnsupportedFHIRVersionException exception, final FhirVersionEnum expectedVersion) {
        boolean identified = exception.getMessage() != null && exception.getMessage().contains(expectedVersion.name());
        if (!identified) {
            // fallback: a dedicated accessor exposing the unsupported version
            for (final Method accessor : exception.getClass().getMethods()) {
                if (accessor.getParameterCount() == 0 && FhirVersionEnum.class.equals(accessor.getReturnType())) {
                    try {
                        identified = expectedVersion.equals(accessor.invoke(exception));
                    } catch (final ReflectiveOperationException | RuntimeException ignored) {
                        // inaccessible accessor - simply try the next one
                    }
                    if (identified) {
                        break;
                    }
                }
            }
        }
        assertThat(identified).as("the exception must identify the unsupported release %s", expectedVersion).isTrue();
    }

    /**
     * Replaces the memoized delegate of the class under test (via reflection, the field is private) so
     * that the strict single-method delegation contract can be verified with a recording mock.
     */
    private void installDelegateLocator(final IFrameworkTypeLocator delegateLocator) throws Exception {
        final Field locatorSupplierField = LocatorSelector.class.getDeclaredField("locatorSupplier");
        locatorSupplierField.setAccessible(true);
        locatorSupplierField.set(selector, Suppliers.ofInstance(delegateLocator));
    }

    @Test
    @DisplayName("makeAbsoluteValueSetReference returns an absolute URI LocatorSelector_makeAbsoluteValueSetReference_Testthe supported release R4")
    void test_makeAbsoluteValueSetReference_R4() throws Exception {
        // GIVEN a context provider reporting FHIR version R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN the relative reference is made absolute
        final URI absoluteReference = selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE);
        // THEN a usable, absolute URI is returned
        assertThat(absoluteReference).isNotNull();
        assertThat(absoluteReference.isAbsolute()).isTrue();
        assertThat(absoluteReference.toString()).contains("ValueSet");
        verify(contextProvider).getFhirVersion();
        verifyNoMoreInteractions(contextProvider);
    }

//     @Test
//     @DisplayName("makeAbsoluteValueSetReference resolves distinct references consistently")
//     void test_makeAbsoluteValueSetReference_DistinctReferences() throws Exception {
//         // GIVEN a context provider reporting FHIR version R4
//         when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
//         // WHEN two different relative references are resolved
//         final URI first = selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE);
//         final URI second = selector.makeAbsoluteValueSetReference(OTHER_RELATIVE_VALUE_SET_REFERENCE);
//         // THEN both results are absolute and differ from each other
//         assertThat(first).isNotNull().isAbsolute();
//         assertThat(second).isNotNull().isAbsolute();
//         assertThat(second).isNotEqualTo(first);
//     }

    @Test
    @DisplayName("makeAbsoluteValueSetReference is idempotent and caches the delegate locator")
    void test_makeAbsoluteValueSetReference_CachesDelegateLocator() throws Exception {
        // GIVEN a context provider reporting FHIR version R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN the very same reference is resolved twice
        final URI firstInvocation = selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE);
        final URI secondInvocation = selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE);
        // THEN the outcome is stable ...
        assertThat(secondInvocation).isEqualTo(firstInvocation);
        // ... and the release dependent locator was created (and therefore the version queried) only once
        verify(contextProvider, times(1)).getFhirVersion();
        verifyNoMoreInteractions(contextProvider);
    }

    @Test
    @DisplayName("makeAbsoluteValueSetReference fails LocatorSelector_makeAbsoluteValueSetReference_Testan unsupported FHIR release")
    void test_makeAbsoluteValueSetReference_UnsupportedVersion() {
        // GIVEN a context provider reporting an unsupported FHIR version
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // WHEN / THEN resolving the reference signals the unsupported release
        assertThrows(UnsupportedFHIRVersionException.class, () -> selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE));
        verify(contextProvider).getFhirVersion();
    }

    @Test
    @DisplayName("makeAbsoluteValueSetReference propagates a missing/uninitialized FHIR context")
    void test_makeAbsoluteValueSetReference_UninitializedContext() {
        // GIVEN a context provider which cannot deliver any version information
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("context not initialized"));
        // WHEN / THEN the failure of the underlying context provider is propagated unchanged
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE));
        assertThat(thrown).hasMessage("context not initialized");
        assertThat(thrown).isNotInstanceOf(UnsupportedFHIRVersionException.class);
        verify(contextProvider).getFhirVersion();
    }

    @Test
    @DisplayName("makeAbsoluteValueSetReference rejects a malformed reference")
    void test_makeAbsoluteValueSetReference_MalformedReference() {
        // GIVEN a context provider reporting FHIR version R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN / THEN a syntactically invalid reference leads to an exception (defined by the delegate)
        assertThrows(Exception.class, () -> selector.makeAbsoluteValueSetReference("!!! illegal reference !!!"));
    }

    /**
     * Happy path / boundary variants: relative reference, already absolute reference, empty reference,
     * an illegal reference and {@code null}. In all cases the focal method must behave exactly like the
     * release dependent locator - it adds no validation, encoding or wrapping of its own.
     */
    @ParameterizedTest(name = "[{index}] <{0}>")
    @MethodSource("delegationReferences")
    @DisplayName("Group 1: the reference is forwarded verbatim to the release dependent R4 locator")
    void test_delegation_to_the_r4_locator_is_faithful(final String reference) {
        // GIVEN a context provider reporting the supported release R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN / THEN the selector behaves exactly like the R4 locator for the very same input
        assertBehavesLikeReleaseLocator(reference);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedVersions")
    @DisplayName("Group 2: every FHIR release other than R4 is rejected with UnsupportedFHIRVersionException")
    void test_unsupported_versions_are_rejected(final FhirVersionEnum version) {
        // GIVEN a context provider reporting a release which is not implemented (TODO #15)
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(version));
        // WHEN / THEN the 'default' branch of the memoized supplier rejects the release
        final UnsupportedFHIRVersionException thrown = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE));
        // ... and the rejection identifies the offending release (message or dedicated accessor)
        assertThat(thrown).isNotNull();
        assertThatIdentifiesRelease(thrown, version);
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("Group 3: missing FHIR version information aborts with NoSuchElementException (before the switch)")
    void test_missing_fhir_version_information() {
        // GIVEN a context provider which cannot determine the FHIR version at all
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // WHEN / THEN Optional.orElseThrow() aborts the supplier - the switch is never reached
        final Throwable thrown = assertThrows(NoSuchElementException.class, () -> selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE));
        assertThat(thrown).isNotInstanceOf(UnsupportedFHIRVersionException.class);
        verify(contextProvider).getFhirVersion();
    }

    @Test
    @DisplayName("Group 4: the memoized locator is created exactly once although several references are resolved")
    void test_memoized_locator_is_created_only_once() throws Exception {
        // GIVEN a context provider reporting FHIR version R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN two distinct references are resolved through the same selector
        final URI first = selector.makeAbsoluteValueSetReference("ValueSet/a");
        final URI second = selector.makeAbsoluteValueSetReference("ValueSet/b");
        // THEN both are resolved correctly ...
        assertThat(first).isNotNull();
        assertThat(second).isNotNull();
        // ... while the release dependent locator (and thus the version lookup) happened only once
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("Group 4: an already cached locator survives a later change of the reported FHIR version")
    void test_cached_locator_survives_a_later_version_change() throws Exception {
        // GIVEN a context provider whose reported version may change underneath the selector
        final AtomicReference<FhirVersionEnum> reportedVersion = new AtomicReference<>(FhirVersionEnum.R4);
        when(contextProvider.getFhirVersion()).thenAnswer(invocation -> Optional.of(reportedVersion.get()));
        // WHEN the first reference is resolved successfully ...
        final URI first = selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE);
        // ... and afterwards the context reports an unsupported release
        reportedVersion.set(anyUnsupportedVersion());
        final Outcome second = resolveViaSelector(RELATIVE_VALUE_SET_REFERENCE);
        // THEN the cached R4 locator is reused: no exception, identical result
        assertThat(first).isNotNull();
        assertThat(second.succeeded()).as("the memoized locator must not be rebuilt").isTrue();
        assertThat(second.value()).isEqualTo(first);
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("Group 4: a failed supplier evaluation must never yield a bogus (null) locator")
    void test_failed_lookup_followed_by_a_valid_lookup() {
        // GIVEN a context provider which initially provides no version information
        final AtomicReference<Optional<FhirVersionEnum>> reportedVersion = new AtomicReference<>(Optional.empty());
        when(contextProvider.getFhirVersion()).thenAnswer(invocation -> reportedVersion.get());
        // WHEN the very first lookup fails ...
        assertThrows(NoSuchElementException.class, () -> selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE));
        // ... and the context becomes usable afterwards
        reportedVersion.set(Optional.of(FhirVersionEnum.R4));
        final Outcome retry = resolveViaSelector(RELATIVE_VALUE_SET_REFERENCE);
        // THEN the instance is not silently poisoned: either the computation is retried and a proper
        // URI is delivered, or the earlier failure is reported again - but never a null/garbage result.
        if (retry.succeeded()) {
            assertThat(retry.value()).isNotNull();
        } else {
            assertThat(retry.failure()).isNotNull().isNotInstanceOf(NullPointerException.class);
        }
    }

    @Test
    @DisplayName("Group 5: constructing the selector never touches the context provider")
    void test_construction_is_lazy() {
        // WHEN a brand new selector is built on top of an exploding context provider
        final LocatorSelector lazilyWiredSelector = new LocatorSelector(contextProvider);
        // THEN nothing has been read from the collaborator yet ...
        verifyNoInteractions(contextProvider);
        // ... and only the first focal-method call triggers the deferred evaluation
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> lazilyWiredSelector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE));
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("Group 5: an unusable context defers its failure to the first focal-method call")
    void test_missing_version_fails_on_first_call_only() {
        // GIVEN a context provider without version information - construction alone must not fail
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // WHEN / THEN the failure surfaces exactly at the invocation of the focal method
        assertThrows(NoSuchElementException.class, () -> selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE));
    }

    @Test
    @DisplayName("Group 5: an unsupported release defers its failure to the first focal-method call")
    void test_unsupported_version_fails_on_first_call_only() {
        // GIVEN a context provider reporting an unsupported release
        final FhirVersionEnum unsupported = anyUnsupportedVersion();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(unsupported));
        // WHEN / THEN the rejection originates from the focal method, not from the constructor
        assertThrows(UnsupportedFHIRVersionException.class, () -> selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE));
    }

    @ParameterizedTest(name = "[{index}] <{0}>")
    @MethodSource("unusualButLegalReferences")
    @DisplayName("Group 6: unusual references are neither parsed, trimmed nor encoded by the selector")
    void test_unusual_references_are_forwarded_verbatim(final String reference) {
        // GIVEN a context provider reporting FHIR version R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN / THEN the outcome is defined solely by the release dependent locator
        assertBehavesLikeReleaseLocator(reference);
    }

    @Test
    @DisplayName("Group 6: a very long reference is forwarded without truncation")
    void test_very_long_reference_is_not_truncated() {
        // GIVEN a context provider reporting FHIR version R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final String identifier = "a".repeat(10000);
        // WHEN an extremely long reference is resolved
        final Outcome outcome = resolveViaSelector("ValueSet/" + identifier);
        // THEN either the delegate accepts it and the full identifier is preserved ...
        Assumptions.assumeTrue(outcome.succeeded(), "the release locator rejects overly long references");
        assertThat(outcome.value().toString()).endsWith(identifier);
    }

    @Test
    @DisplayName("Group 7: repeated calls with an unsupported release never deliver a URI")
    void test_repeated_calls_with_unsupported_release() {
        // GIVEN a context provider stably reporting an unsupported release
        final FhirVersionEnum unsupported = anyUnsupportedVersion();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(unsupported));
        // WHEN the focal method is invoked repeatedly with different references
        assertThrows(UnsupportedFHIRVersionException.class, () -> selector.makeAbsoluteValueSetReference("ValueSet/a"));
        final Outcome second = resolveViaSelector("ValueSet/b");
        // THEN no URI is ever returned; the failure is reported consistently
        assertThat(second.succeeded()).as("no URI may be returned for an unsupported release").isFalse();
        assertThat(second.failure()).isNotNull().isNotInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Group 7: repeated calls without version information never reach the version switch")
    void test_repeated_calls_without_version_information() {
        // GIVEN a context provider which never delivers a FHIR version
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // WHEN the focal method is invoked twice
        assertThrows(NoSuchElementException.class, () -> selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE));
        final Outcome second = resolveViaSelector(RELATIVE_VALUE_SET_REFERENCE);
        // THEN the outcome is a failure in both cases and never an 'unsupported version' rejection
        assertThat(second.succeeded()).isFalse();
        assertThat(second.failure()).isNotInstanceOf(UnsupportedFHIRVersionException.class);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = { "R4B", "NONE" })
    @DisplayName("Group 8: unimplemented/degenerate releases are rejected and identified by the exception")
    void test_specific_unsupported_constants_are_identified(final String constantName) {
        // GIVEN the requested enum constant - skipped if the used HAPI FHIR version does not define it
        final FhirVersionEnum version;
        try {
            version = FhirVersionEnum.valueOf(constantName);
        } catch (final IllegalArgumentException notDefinedByThisHapiVersion) {
            Assumptions.assumeTrue(false, "FhirVersionEnum." + constantName + " is not defined");
            return;
        }
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(version));
        // WHEN / THEN the default branch rejects the release instead of silently using the R4 locator
        final UnsupportedFHIRVersionException thrown = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE));
        assertThat(thrown).isNotNull();
        assertThatIdentifiesRelease(thrown, version);
    }

    @Test
    @DisplayName("Group 9: 16 parallel callers share exactly one memoized locator (R4)")
    void test_concurrent_resolution_with_supported_version() throws Exception {
        // GIVEN a context provider reporting the supported release R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final int threadCount = 16;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        try {
            // WHEN all threads resolve the very same reference simultaneously
            final List<Future<URI>> futures = new ArrayList<>(threadCount);
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    startGate.await();
                    return selector.makeAbsoluteValueSetReference("ValueSet/shared");
                }));
            }
            startGate.countDown();
            // THEN every caller observes the same, non-null URI ...
            final Set<URI> observedResults = new HashSet<>();
            for (final Future<URI> future : futures) {
                observedResults.add(future.get(30, TimeUnit.SECONDS));
            }
            assertThat(observedResults).hasSize(1);
            assertThat(observedResults.iterator().next()).isNotNull();
        } finally {
            executor.shutdownNow();
        }
        // ... and the locator was initialised exactly once (no half-built state leaked)
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("Group 9: parallel callers uniformly observe the unsupported-release failure")
    void test_concurrent_resolution_with_unsupported_version() throws Exception {
        // GIVEN a context provider reporting an unsupported release
        final FhirVersionEnum unsupported = anyUnsupportedVersion();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(unsupported));
        final int threadCount = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Throwable> observedFailures = new ArrayList<>();
        try {
            // WHEN all threads try to resolve a reference at the same time
            final List<Future<URI>> futures = new ArrayList<>(threadCount);
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    startGate.await();
                    return selector.makeAbsoluteValueSetReference("ValueSet/shared");
                }));
            }
            startGate.countDown();
            for (final Future<URI> future : futures) {
                try {
                    final URI unexpected = future.get(30, TimeUnit.SECONDS);
                    observedFailures.add(new AssertionError("no URI may be returned, but received: " + unexpected));
                } catch (final ExecutionException expectedFailure) {
                    observedFailures.add(expectedFailure.getCause());
                }
            }
        } finally {
            executor.shutdownNow();
        }
        // THEN nobody receives a URI, at least one caller sees the real rejection and no caller sees
        // a partially constructed locator (i.e. no NullPointerException escapes)
        assertThat(observedFailures).hasSize(threadCount);
        assertThat(observedFailures).allMatch(failure -> failure instanceof UnsupportedFHIRVersionException || failure instanceof IllegalStateException);
        assertThat(observedFailures).anyMatch(failure -> failure instanceof UnsupportedFHIRVersionException);
    }

    @Test
    @DisplayName("Group 10: exactly one downstream call is issued with the unmodified argument")
    void test_exactly_one_downstream_invocation_with_unmodified_argument() throws Exception {
        // GIVEN a selector whose (memoized) delegate is replaced by a recording stand-in
        final IFrameworkTypeLocator delegateLocator = mock(IFrameworkTypeLocator.class);
        final URI expectedUri = URI.create("http://hl7.org/fhir/ValueSet/delegated");
        when(delegateLocator.makeAbsoluteValueSetReference("ValueSet/delegated")).thenReturn(expectedUri);
        installDelegateLocator(delegateLocator);
        // WHEN the focal method is invoked
        final URI result = selector.makeAbsoluteValueSetReference("ValueSet/delegated");
        // THEN the very same instance is returned ...
        assertThat(result).isSameAs(expectedUri);
        // ... exactly one downstream call happened, with the unmodified argument and no sibling API call
        verify(delegateLocator, times(1)).makeAbsoluteValueSetReference("ValueSet/delegated");
        verifyNoMoreInteractions(delegateLocator);
        // ... and the release lookup was not needed anymore
        verifyNoInteractions(contextProvider);
    }

    @Test
    @DisplayName("Group 10: repeated identical inputs yield stable, equal results")
    void test_repeated_identical_inputs_are_deterministic() throws Exception {
        // GIVEN a context provider reporting FHIR version R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN the same reference is resolved three times through the cached locator
        final URI uri1 = selector.makeAbsoluteValueSetReference("ValueSet/deterministic");
        final URI uri2 = selector.makeAbsoluteValueSetReference("ValueSet/deterministic");
        final URI uri3 = selector.makeAbsoluteValueSetReference("ValueSet/deterministic");
        // THEN the results are stable and non-null
        assertThat(uri1).isNotNull().isEqualTo(uri2).isEqualTo(uri3);
    }

    @Test
    @DisplayName("Group 11: a missing context provider injection surfaces as a raw NullPointerException")
    void test_null_context_provider_surfaces_as_npe() {
        // GIVEN / WHEN a selector without any context provider is asked for an absolute reference
        // (the supplier dereferences the collaborator before the Optional/switch logic is evaluated)
        final Throwable thrown = assertThrows(NullPointerException.class, () -> {
            final LocatorSelector selectorWithoutContext = new LocatorSelector(null);
            selectorWithoutContext.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE);
        });
        // THEN the failure is neither translated into an 'unsupported version' nor an empty-Optional error
        assertThat(thrown).isNotInstanceOf(UnsupportedFHIRVersionException.class).isNotInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("Group 11: a null Optional returned by the collaborator surfaces as a NullPointerException")
    void test_null_optional_from_collaborator_surfaces_as_npe() {
        // GIVEN a collaborator violating its contract by returning null instead of Optional.empty()
        when(contextProvider.getFhirVersion()).thenReturn(null);
        // WHEN / THEN the '.orElseThrow()' call site reports an unchecked NullPointerException
        final Throwable thrown = assertThrows(NullPointerException.class, () -> selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE));
        assertThat(thrown).isNotInstanceOf(UnsupportedFHIRVersionException.class);
    }

    @Test
    @DisplayName("Group 11: runtime failures of the version lookup propagate verbatim")
    void test_runtime_failure_of_version_lookup_propagates_verbatim() {
        // GIVEN a collaborator exploding while determining the FHIR version
        final UnsupportedOperationException boom = new UnsupportedOperationException("version lookup not supported");
        when(contextProvider.getFhirVersion()).thenThrow(boom);
        // WHEN / THEN the exception escapes unchanged - no translation layer exists
        final UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE));
        assertThat(thrown).isSameAs(boom);
    }

    @Test
    @DisplayName("Group 11: an 'unsupported version' raised by the collaborator is not swallowed")
    void test_unsupported_version_exception_of_collaborator_is_propagated() {
        // GIVEN a collaborator raising the very same exception type itself
        final FhirVersionEnum unsupported = anyUnsupportedVersion();
        final UnsupportedFHIRVersionException boom = new UnsupportedFHIRVersionException(unsupported);
        when(contextProvider.getFhirVersion()).thenThrow(boom);
        // WHEN / THEN the caller sees the original instance (not a second, self-created one)
        final UnsupportedFHIRVersionException thrown = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.makeAbsoluteValueSetReference(RELATIVE_VALUE_SET_REFERENCE));
        assertThat(thrown).isSameAs(boom);
    }
}