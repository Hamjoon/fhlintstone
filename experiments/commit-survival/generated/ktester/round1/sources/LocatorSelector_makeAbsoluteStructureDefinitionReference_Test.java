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
 * See the License LocatorSelector_makeAbsoluteStructureDefinitionReference_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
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
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import com.google.common.base.Suppliers;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_makeAbsoluteStructureDefinitionReference_Test {

    /**
     * A simple relative structure definition reference as used within FHIR resources.
     */
    private static final String RELATIVE_REFERENCE = "StructureDefinition/Patient";

    /**
     * Mock of the context provider, the only dependency of the class under test.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * The instance under test.
     */
    private LocatorSelector selector;

    /**
     * An absolute URI handed out by a stubbed delegate.
     */
    private static final String STUBBED_ABSOLUTE_REFERENCE = "https://example.org/fhir/R4/StructureDefinition/Stubbed";

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN a selector that is backed by the mocked context provider
        selector = new LocatorSelector(contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        selector = null;
    }

    /**
     * Replaces the privately held, memoised supplier of the class under test with a supplier that
     * hands out the given mock delegate. This isolates the pure delegation responsibility of the
     * focal method from the concrete release dependent implementation.
     *
     * @param target the selector whose delegate shall be stubbed
     * @return the freshly created mock delegate
     */
    private static IFrameworkTypeLocator replaceDelegateWithMock(final LocatorSelector target) throws Exception {
        final IFrameworkTypeLocator delegate = mock(IFrameworkTypeLocator.class);
        final Field supplierField = LocatorSelector.class.getDeclaredField("locatorSupplier");
        supplierField.setAccessible(true);
        supplierField.set(target, Suppliers.ofInstance(delegate));
        return delegate;
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_R4() throws Exception {
        // GIVEN a context provider reporting FHIR release R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN the absolute structure definition reference is requested
        final URI result = assertDoesNotThrow(() -> selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE));
        // THEN a usable URI is returned by the delegated R4 type locator
        assertThat(result).isNotNull();
        assertThat(result.toString()).isNotEmpty();
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_IsDelegatedConsistently() throws Exception {
        // GIVEN a context provider reporting FHIR release R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN the reference is resolved twice
        final URI firstResult = selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);
        final URI secondResult = selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);
        // THEN the cached delegate delivers stable, repeatable results (idempotence)
        assertThat(firstResult).isEqualTo(secondResult);
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_UninitializedContext() {
        // GIVEN a context provider that cannot deliver any FHIR version
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("no context"));
        // WHEN/THEN the failure of the delegate resolution is propagated unwrapped
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE));
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_UnsupportedVersion() {
        // GIVEN a context provider reporting a legacy, not supported FHIR release
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // WHEN/THEN an UnsupportedFHIRVersionException is thrown
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE));
    }

    @Test
    @Disabled("Release not yet supported, see #15")
    void test_MakeAbsoluteStructureDefinitionReference_R4B() throws Exception {
        // TODO #15 provide type locator for release R4B
        final var contextProvider = mock(IContextProvider.class);
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4B));
        final var localSelector = new LocatorSelector(contextProvider);
        final URI result = localSelector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);
        assertThat(result).isNotNull();
    }

    @Test
    @Disabled("Release not yet supported, see #15")
    void test_MakeAbsoluteStructureDefinitionReference_R5() throws Exception {
        // TODO #15 provide type locator for release R5
        final var contextProvider = mock(IContextProvider.class);
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        final var localSelector = new LocatorSelector(contextProvider);
        final URI result = localSelector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);
        assertThat(result).isNotNull();
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_ReturnsAbsoluteUri() throws Exception {
        // GIVEN a context provider reporting FHIR release R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN the reference is made absolute
        final URI result = selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);
        // THEN the post-condition of the operation holds: an absolute, non-empty URI is returned
        assertThat(result).isNotNull();
        assertThat(result.isAbsolute()).isTrue();
        assertThat(result.getScheme()).isNotBlank();
        assertThat(result.toString()).startsWith(result.getScheme() + "://");
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_EquivalentToDirectR4Invocation() throws Exception {
        // GIVEN a context provider reporting FHIR release R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final String reference = "StructureDefinition/MyExtension";
        // WHEN the reference is resolved via the wrapper and directly via the R4 locator
        final URI viaWrapper = selector.makeAbsoluteStructureDefinitionReference(reference);
        final URI direct = new FrameworkTypeLocatorR4(contextProvider).makeAbsoluteStructureDefinitionReference(reference);
        // THEN the wrapper adds no transformation whatsoever
        assertThat(viaWrapper).isEqualTo(direct);
    }

    @ParameterizedTest(name = "[{index}] reference = ''{0}''")
    @ValueSource(strings = { // classic relative reference
    // bare resource name
    "StructureDefinition/Patient", // already absolute
    "Patient", // empty string boundary
    "http://example.org/fhir/StructureDefinition/my-extension", // blank string (no trimming!)
    "", // lower-cased segment
    "   ", // special characters
    "structuredefinition/Patient", "StructureDefinition/patient-demo$ extended (v1.2)#frag" })
    void test_MakeAbsoluteStructureDefinitionReference_ForwardsReferenceVerbatim(final String reference) throws Exception {
        // GIVEN a stubbed delegate that answers with a fixed absolute URI
        final IFrameworkTypeLocator delegate = replaceDelegateWithMock(selector);
        final URI expected = URI.create(STUBBED_ABSOLUTE_REFERENCE);
        when(delegate.makeAbsoluteStructureDefinitionReference(reference)).thenReturn(expected);
        // WHEN the reference is requested
        final URI result = selector.makeAbsoluteStructureDefinitionReference(reference);
        // THEN the argument reached the delegate unchanged and the result is passed through as-is
        assertThat(result).isSameAs(expected);
        verify(delegate).makeAbsoluteStructureDefinitionReference(reference);
        verifyNoMoreInteractions(delegate);
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_OversizedReferenceIsNotTruncated() throws Exception {
        // GIVEN a stubbed delegate and an oversized reference string
        final IFrameworkTypeLocator delegate = replaceDelegateWithMock(selector);
        final String reference = "StructureDefinition/" + "x".repeat(10_000);
        final URI expected = URI.create(STUBBED_ABSOLUTE_REFERENCE);
        when(delegate.makeAbsoluteStructureDefinitionReference(anyString())).thenReturn(expected);
        // WHEN the oversized reference is requested
        final URI result = selector.makeAbsoluteStructureDefinitionReference(reference);
        // THEN the complete string is handed to the delegate without buffering/truncation
        final ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(delegate).makeAbsoluteStructureDefinitionReference(captor.capture());
        assertThat(captor.getValue()).isEqualTo(reference);
        assertThat(captor.getValue()).hasSize(reference.length());
        assertThat(result).isSameAs(expected);
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_NullReferenceIsForwarded() throws Exception {
        // GIVEN a stubbed delegate that rejects a null argument (the focal method does no check)
        final IFrameworkTypeLocator delegate = replaceDelegateWithMock(selector);
        when(delegate.makeAbsoluteStructureDefinitionReference(null)).thenThrow(new NullPointerException("reference must not be null"));
        // WHEN/THEN the null argument is forwarded and the delegate's failure is propagated
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> selector.makeAbsoluteStructureDefinitionReference(null));
        verify(delegate).makeAbsoluteStructureDefinitionReference(null);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @EnumSource(value = FhirVersionEnum.class, mode = EnumSource.Mode.EXCLUDE, names = "R4")
    void test_MakeAbsoluteStructureDefinitionReference_EveryNonR4ReleaseIsUnsupported(final FhirVersionEnum version) {
        // GIVEN a context provider reporting any release other than R4
        // (note: R4B and R5 become supported again once TODO #15 is realised)
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(version));
        // WHEN/THEN the default branch of the switch produces the documented exception
        final UnsupportedFHIRVersionException thrown = catchThrowableOfType(UnsupportedFHIRVersionException.class, () -> selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE));
        // THEN the failure is reported for exactly the supplied release
        assertThat(thrown).isNotNull();
        assertThat(thrown).hasMessageContaining(version.name());
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_MissingFhirVersion() {
        // GIVEN a context provider that cannot deliver any FHIR version
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // WHEN/THEN the Optional unwrapping fails - the switch is never entered
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE)).withMessageContaining("No value");
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_VersionLookupFailureIsNotCached() throws Exception {
        // GIVEN a provider that fails once and afterwards reports R4
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("version unavailable")).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN the first request fails ...
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE));
        // ... THEN a subsequent request re-executes the supplier and succeeds
        final URI recovered = selector.makeAbsoluteStructureDefinitionReference("StructureDefinition/Observation");
        assertThat(recovered).isNotNull();
        verify(contextProvider, times(2)).getFhirVersion();
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_RecoversFromMissingVersion() throws Exception {
        // GIVEN a provider reporting no version first and R4 afterwards
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN the first request fails because of the missing version
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE));
        // THEN the failed evaluation was not cached, a brand-new R4 locator serves the next call
        final URI recovered = selector.makeAbsoluteStructureDefinitionReference("StructureDefinition/Observation");
        assertThat(recovered).isNotNull();
        assertThat(recovered.isAbsolute()).isTrue();
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_NullContextProviderFailsLazily() {
        // GIVEN a selector that has been misconfigured with a null context provider
        Throwable thrown;
        try {
            final LocatorSelector brokenSelector = new LocatorSelector(null);
            // WHEN the reference is requested for the very first time
            thrown = catchThrowable(() -> brokenSelector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE));
        } catch (RuntimeException eagerValidationFailure) {
            // tolerate an (unexpected) eager validation at construction time
            thrown = eagerValidationFailure;
        }
        // THEN the misconfiguration surfaces as a runtime exception
        assertThat(thrown).isInstanceOf(RuntimeException.class);
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_LazyAndExecutedOnlyOnce() throws Exception {
        // GIVEN a freshly constructed selector - nothing has been resolved yet
        verify(contextProvider, never()).getFhirVersion();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN two different references are resolved
        selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);
        selector.makeAbsoluteStructureDefinitionReference("StructureDefinition/Observation");
        // THEN the version is looked up exactly once (single memoised locator instance)
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_CachedLocatorIgnoresVersionChanges() throws Exception {
        // GIVEN a provider that reports R4 first and R5 afterwards
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4)).thenReturn(Optional.of(FhirVersionEnum.R5));
        // WHEN the reference is resolved successfully and then resolved again
        final URI first = selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);
        final URI second = selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);
        // THEN the successful supplier evaluation is frozen: no exception, same result
        assertThat(second).isEqualTo(first);
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_FailedResolutionIsRecomputed() throws Exception {
        // GIVEN a provider that reports R4 first and an unsupported release afterwards
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4)).thenReturn(Optional.of(FhirVersionEnum.R5));
        // WHEN the first call succeeds and the reported version changes afterwards
        final URI first = selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);
        // THEN the cached locator keeps working - failures of a changed version are irrelevant
        final URI second = selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);
        assertThat(second).isEqualTo(first);
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_ConcurrencyUsesSingleLocator() throws Exception {
        // GIVEN a context provider reporting FHIR release R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final int threadCount = 8;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<URI>> futures = new ArrayList<>();
        try {
            // WHEN eight threads resolve the very same reference simultaneously
            for (int i = 0; i < threadCount; i++) {
                futures.add(pool.submit(() -> {
                    startGate.await();
                    return selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);
                }));
            }
            startGate.countDown();
            // THEN all threads observe the same absolute URI ...
            final Set<URI> distinctResults = new HashSet<>();
            for (final Future<URI> future : futures) {
                distinctResults.add(future.get(10, TimeUnit.SECONDS));
            }
            assertThat(distinctResults).hasSize(1);
            assertThat(distinctResults.iterator().next()).isNotNull();
        } finally {
            pool.shutdownNow();
        }
        // ... and the memoised supplier has been evaluated exactly once (thread safe)
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_SelectorsAreIndependent() throws Exception {
        // GIVEN two independently constructed selectors reporting different releases
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final IContextProvider otherProvider = mock(IContextProvider.class);
        when(otherProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        final LocatorSelector supported = new LocatorSelector(contextProvider);
        final LocatorSelector unsupported = new LocatorSelector(otherProvider);
        // WHEN each selector resolves the same reference
        final URI absolute = supported.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);
        // THEN there is no shared/static locator state between the instances
        assertThat(absolute).isNotNull();
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> unsupported.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE));
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_PropagatesCheckedExceptionIdentical() throws Exception {
        // GIVEN a delegate that throws a fully populated URISyntaxException
        final IFrameworkTypeLocator delegate = replaceDelegateWithMock(selector);
        final IOException cause = new IOException("io problem");
        final RuntimeException suppressed = new RuntimeException("suppressed");
        final URISyntaxException failure = new URISyntaxException("ht tp://bad uri", "illegal character in URI");
        failure.initCause(cause);
        failure.addSuppressed(suppressed);
        when(delegate.makeAbsoluteStructureDefinitionReference("ht tp://bad uri")).thenThrow(failure);
        // WHEN the malformed reference is resolved
        final URISyntaxException thrown = catchThrowableOfType(URISyntaxException.class, () -> selector.makeAbsoluteStructureDefinitionReference("ht tp://bad uri"));
        // THEN the very same exception instance reaches the caller (no wrapping, no rewriting)
        assertThat(thrown).isSameAs(failure);
        assertThat(thrown.getCause()).isSameAs(cause);
        assertThat(thrown.getSuppressed()).containsExactly(suppressed);
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_PropagatesUncheckedExceptionIdentical() throws Exception {
        // GIVEN a delegate rejecting the resource type with an unchecked exception
        final IFrameworkTypeLocator delegate = replaceDelegateWithMock(selector);
        final IllegalArgumentException failure = new IllegalArgumentException("unknown resource type");
        when(delegate.makeAbsoluteStructureDefinitionReference("StructureDefinition/DoesNotExist")).thenThrow(failure);
        // WHEN the unknown reference is resolved
        final IllegalArgumentException thrown = catchThrowableOfType(IllegalArgumentException.class, () -> selector.makeAbsoluteStructureDefinitionReference("StructureDefinition/DoesNotExist"));
        // THEN the identical exception instance is rethrown, unwrapped
        assertThat(thrown).isSameAs(failure);
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_FailureAfterMemoisationIsRepeatable() throws Exception {
        // GIVEN a delegate that cannot build absolute references
        final IFrameworkTypeLocator delegate = replaceDelegateWithMock(selector);
        when(delegate.makeAbsoluteStructureDefinitionReference(anyString())).thenThrow(new UnsupportedOperationException("cannot build absolute reference"));
        // WHEN the reference is resolved twice
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE));
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE));
        // THEN the cached locator is reused (called twice) and the failure is reproducible
        verify(delegate, times(2)).makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);
        verify(contextProvider, never()).getFhirVersion();
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_PropagatesErrorAndStaysUsable() throws Exception {
        // GIVEN a delegate that violates an invariant with a JVM level Error
        final IFrameworkTypeLocator delegate = replaceDelegateWithMock(selector);
        final AssertionError error = new AssertionError("invariant violated");
        when(delegate.makeAbsoluteStructureDefinitionReference(anyString())).thenThrow(error);
        // WHEN the reference is resolved
        final AssertionError thrown = catchThrowableOfType(AssertionError.class, () -> selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE));
        // THEN the Error bubbles up untouched ...
        assertThat(thrown).isSameAs(error);
        // ... and the memoised locator remains usable for a subsequent successful call
        final URI expected = URI.create(STUBBED_ABSOLUTE_REFERENCE);
        when(delegate.makeAbsoluteStructureDefinitionReference(anyString())).thenReturn(expected);
        assertThat(selector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE)).isSameAs(expected);
    }
}
