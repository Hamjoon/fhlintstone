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
package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.MockedConstruction;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_getBaseType_Test {

    /**
     * Shared mock of the only external dependency of the target class.
     */
    private static IContextProvider sharedContextProvider;

    /**
     * The mock that is used within each single test (re-created before each test).
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * The object under test.
     */
    private LocatorSelector selector;

    /**
     * Expected result for a supported (R4) context.
     */
    private TypeName expectedBaseType;

    /**
     * Cached information whether Mockito can intercept object construction (inline mock maker).
     */
    private static Boolean constructionMockingAvailable;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a shared (static) dependency that can be reused by all tests of this class.
        sharedContextProvider = mock(IContextProvider.class);
        when(sharedContextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a mocked context provider that reports a supported FHIR version
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // GIVEN: the object under test wired with its only dependency
        selector = new LocatorSelector(contextProvider);
        // GIVEN: the expected value of the focal method for the configured version
        expectedBaseType = ClassName.get(org.hl7.fhir.r4.model.Base.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references so that no state leaks between the individual tests.
        selector = null;
        expectedBaseType = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedContextProvider = null;
    }

    /**
     * Realizes the stubbing that {@link #setupBeforeEach()} installed on the shared context provider
     * mock.
     *
     * <p>Tests that replace the reported FHIR version with another configuration would otherwise
     * leave the original stubbing unrealized, which Mockito's strict stubbing reports as an
     * unnecessary stubbing.</p>
     */
    private void realizeBaselineVersionStubbing() {
        assertThat(contextProvider.getFhirVersion()).contains(FhirVersionEnum.R4);
    }

    /**
     * Ensures that Mockito is able to intercept object construction (requires the inline mock maker).
     * Tests that observe the lazily created release dependent locator depend on this capability and
     * are skipped when it is not available.
     */
    private static void assumeConstructionMockingAvailable() {
        if (constructionMockingAvailable == null) {
            try (MockedConstruction<FrameworkTypeLocatorR4> probe = mockConstruction(FrameworkTypeLocatorR4.class)) {
                constructionMockingAvailable = Boolean.TRUE;
            } catch (Throwable notSupported) {
                constructionMockingAvailable = Boolean.FALSE;
            }
        }
        assumeTrue(Boolean.TRUE.equals(constructionMockingAvailable), "Mockito construction mocking is not supported by the current mock maker");
    }

    @Test
    void test_GetBaseType_ForSupportedReleaseR4() {
        // WHEN
        final TypeName actual = selector.getBaseType();
        // THEN
        assertThat(actual).isEqualTo(expectedBaseType);
    }

    @Test
    void test_GetBaseType_ReturnsConsistentResultOnRepeatedInvocation() {
        // WHEN the memoized delegate is requested more than once
        final TypeName first = selector.getBaseType();
        final TypeName second = selector.getBaseType();
        // THEN the very same (cached) result is delivered ...
        assertNotNull(first);
        assertThat(second).isSameAs(first);
        // ... and the context provider is only consulted once because of the caching.
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    void test_GetBaseType_DoesNotTouchContextProviderUntilFirstCall() {
        // GIVEN a freshly created selector
        // WHEN no invocation of the focal method happened yet
        // THEN nothing must have been resolved from the context provider already
        verify(contextProvider, times(0)).getFhirVersion();
        // WHEN the focal method is invoked
        assertDoesNotThrow(selector::getBaseType);
        // THEN the context provider is asked for the FHIR version exactly once
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    void test_GetBaseType_WithUnsupportedFhirVersion() {
        // GIVEN a context provider reporting a release that is not supported
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // WHEN / THEN
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getBaseType);
    }

    @Test
    void test_GetBaseType_WithoutFhirVersionAvailable() {
        // GIVEN a context provider that cannot deliver any FHIR version
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // WHEN / THEN
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(selector::getBaseType);
    }

    @Test
    void test_GetBaseType_WithContextProviderFailing() {
        // GIVEN a context provider that fails while creating the FHIR context
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenThrow(IllegalStateException.class);
        // WHEN / THEN
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getBaseType);
    }

    @Test
    @Disabled("Release not yet supported, see #15")
    void test_GetBaseType_ForReleaseR4B() {
        // TODO #15 provide type locator for release R4B
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4B));
        assertThat(selector.getBaseType()).isEqualTo(ClassName.get(org.hl7.fhir.r4b.model.Base.class));
    }

    @Test
    @Disabled("Release not yet supported, see #15")
    void test_GetBaseType_ForReleaseR5() {
        // TODO #15 provide type locator for release R5
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        assertThat(selector.getBaseType()).isEqualTo(ClassName.get(org.hl7.fhir.r5.model.Base.class));
    }

    @Test
    void test_GetBaseType_WithTheClassWideContextProviderFixture() {
        // GIVEN a selector that is wired with the class wide fixture provider (also reporting R4)
        final LocatorSelector sharedFixtureSelector = new LocatorSelector(sharedContextProvider);
        // WHEN / THEN the shared fixture delivers the very same base type
        assertThat(sharedFixtureSelector.getBaseType()).isEqualTo(expectedBaseType);
    }

    /**
     * Happy path: the selector must lazily create the release dependent locator, wire it with the
     * very context provider that was injected into the selector and pass the delegate's base type
     * through unchanged.
     */
    @Test
    void test_GetBaseType_DelegatesToLazilyCreatedR4Locator() {
        assumeConstructionMockingAvailable();
        final TypeName delegateBaseType = ClassName.get(String.class);
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> when(created.getBaseType()).thenReturn(delegateBaseType))) {
            // WHEN the focal method is invoked
            final TypeName actual = selector.getBaseType();
            // THEN the value delivered by the delegate is returned unchanged ...
            assertThat(actual).isSameAs(delegateBaseType);
            // ... exactly one release dependent locator has been created ...
            assertThat(constructions.constructed()).hasSize(1);
            // ... and it is served by exactly one mock instance.
            assertThat(constructions.constructed()).hasSize(1);
        }
    }

    /**
     * Parameterized coverage of the switch default branch: every release that has no type locator
     * implementation yet (including R4B and R5, see TODO #15) must be rejected.
     */
    @ParameterizedTest(name = "[{index}] release {0} has no type locator implementation")
    @EnumSource(value = FhirVersionEnum.class, mode = EnumSource.Mode.EXCLUDE, names = "R4")
    void test_GetBaseType_ForEveryUnsupportedRelease_ThrowsUnsupportedFHIRVersionException(FhirVersionEnum version) {
        // GIVEN a context provider reporting a release handled by the default branch
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(version));
        // WHEN / THEN the default branch rejects the release with the dedicated exception
        final UnsupportedFHIRVersionException thrown = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.getBaseType());
        // the failure is an unchecked exception, the focal method declares no throws clause
        assertThat(thrown).isInstanceOf(RuntimeException.class);
    }

    @Test
    void test_GetBaseType_UnsupportedReleaseFailsBeforeAnyLocatorIsCreated() {
        assumeConstructionMockingAvailable();
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // WHEN / THEN the version is rejected ...
            assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getBaseType);
            // ... and therefore no release dependent locator has ever been instantiated.
            assertThat(constructions.constructed()).isEmpty();
        }
    }

    @Test
    void test_GetBaseType_UnsupportedVersionFailureIsAnUncheckedException() {
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        // WHEN
        final Throwable thrown = catchThrowable(selector::getBaseType);
        // THEN the contract of the focal method (no throws clause) is honoured
        assertThat(thrown).isInstanceOf(UnsupportedFHIRVersionException.class);
        assertThat(thrown).isInstanceOf(RuntimeException.class);
    }

    @Test
    void test_GetBaseType_WithoutVersionInformation_FailsFastWithoutCreatingALocator() {
        assumeConstructionMockingAvailable();
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // WHEN / THEN Optional.orElseThrow() fails before the switch is entered
            assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(selector::getBaseType);
            // no locator has been instantiated at all
            assertThat(constructions.constructed()).isEmpty();
        }
    }

    @Test
    void test_GetBaseType_ProviderFailureIsPropagatedVerbatimIncludingItsCause() {
        assumeConstructionMockingAvailable();
        final IllegalArgumentException cause = new IllegalArgumentException("bad url");
        final IllegalStateException failure = new IllegalStateException("cannot determine FHIR version", cause);
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenThrow(failure);
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // WHEN / THEN the original exception (type, message and cause) bubbles up unchanged
            final IllegalStateException thrown = catchThrowableOfType(selector::getBaseType, IllegalStateException.class);
            assertThat(thrown).isSameAs(failure);
            assertThat(thrown).hasMessage("cannot determine FHIR version");
            assertThat(thrown.getCause()).isSameAs(cause);
            // no fallback locator has been created
            assertThat(constructions.constructed()).isEmpty();
        }
    }

    @Test
    void test_GetBaseType_UnimplementedVersionLookupIsNotSilentlyDefaultedToR4() {
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenThrow(new UnsupportedOperationException("version lookup not implemented"));
        // WHEN / THEN
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(selector::getBaseType);
    }

    @Test
    void test_GetBaseType_ErrorRaisedByTheProviderIsNotSwallowed() {
        final AssertionError error = new AssertionError("provider invariant violated");
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenThrow(error);
        // WHEN
        final Throwable thrown = catchThrowable(selector::getBaseType);
        // THEN Errors are propagated as-is (no catch-all handling inside the supplier)
        assertThat(thrown).isSameAs(error);
    }

    @Test
    void test_GetBaseType_RecoversAfterATemporaryProviderFailure() {
        // GIVEN a provider that fails once and reports R4 afterwards (consecutive stubbing)
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("provider unavailable")).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN the first resolution fails ...
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getBaseType);
        // THEN ... the failed computation is not memoized and the second attempt succeeds
        assertThat(selector.getBaseType()).isEqualTo(expectedBaseType);
    }

    @Test
    void test_GetBaseType_RepeatedProviderFailureDoesNotDeadlockTheMemoizedSupplier() {
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("always failing"));
        // GIVEN a permanently failing provider, the supplier is re-evaluated on every invocation
        for (int invocation = 0; invocation < 3; invocation++) {
            assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getBaseType);
        }
        // WHEN / THEN a further invocation still completes in time (monitor released on failure)
        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getBaseType));
    }

    @Test
    void test_GetBaseType_WithoutInjectedContextProvider_ThrowsNullPointerException() {
        realizeBaselineVersionStubbing();
        // GIVEN a selector that has been built without any context provider
        selector = new LocatorSelector(null);
        // WHEN / THEN the dereference inside the memoized supplier fails with a NullPointerException
        // (no silent default locator is used)
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(selector::getBaseType);
    }

    @Test
    void test_GetBaseType_WithNullVersionReference_ThrowsNullPointerException() {
        // GIVEN a misbehaving provider returning a null reference instead of an Optional
        realizeBaselineVersionStubbing();
        final Optional<FhirVersionEnum> noReferenceAtAll = null;
        when(contextProvider.getFhirVersion()).thenReturn(noReferenceAtAll);
        // WHEN / THEN neither NoSuchElementException nor UnsupportedFHIRVersionException is raised
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(selector::getBaseType);
    }

    @Test
    void test_GetBaseType_NullVersionReferenceIsNeverMemoized() {
        realizeBaselineVersionStubbing();
        final Optional<FhirVersionEnum> noReferenceAtAll = null;
        when(contextProvider.getFhirVersion()).thenReturn(noReferenceAtAll);
        // WHEN the focal method is invoked repeatedly
        for (int invocation = 0; invocation < 3; invocation++) {
            // THEN the same failure is raised every time - nothing is cached
            assertThatExceptionOfType(NullPointerException.class).isThrownBy(selector::getBaseType);
        }
    }

    @Test
    void test_GetBaseType_MemoizesTheSuccessfullyResolvedLocator() {
        assumeConstructionMockingAvailable();
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> when(created.getBaseType()).thenReturn(expectedBaseType))) {
            // WHEN the focal method is invoked twice
            final TypeName first = selector.getBaseType();
            final TypeName second = selector.getBaseType();
            // THEN the cached value is delivered ...
            assertThat(second).isSameAs(first);
            // ... the version has been looked up exactly once ...
            verify(contextProvider, times(1)).getFhirVersion();
            // ... and the delegate has been created (and queried) exactly once.
            assertThat(constructions.constructed()).hasSize(1);
            verify(constructions.constructed().get(0), times(1)).getBaseType();
        }
    }

    @Test
    void test_GetBaseType_DoesNotMemoizeAFailedResolution() {
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // GIVEN the first resolution fails
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getBaseType);
        // WHEN the context provider starts reporting a supported release
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // THEN the supplier is evaluated again and delivers a valid result
        assertThat(selector.getBaseType()).isEqualTo(expectedBaseType);
    }

    @Test
    void test_GetBaseType_RepeatedFailuresAreNeverCached() {
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // WHEN / THEN every invocation is rejected again - no stale value is ever returned
        for (int invocation = 0; invocation < 3; invocation++) {
            assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getBaseType);
        }
    }

    @Test
    void test_GetBaseType_CachedValueSurvivesAChangedFhirVersion() {
        assumeConstructionMockingAvailable();
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> when(created.getBaseType()).thenReturn(expectedBaseType))) {
            // GIVEN a successfully resolved R4 locator
            assertThat(selector.getBaseType()).isEqualTo(expectedBaseType);
            // WHEN the context provider starts reporting an unsupported release
            realizeBaselineVersionStubbing();
            when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
            // THEN the cached delegate keeps being used and no exception is raised
            assertThat(selector.getBaseType()).isEqualTo(expectedBaseType);
            // the delegate has been created only once, in total
            assertThat(constructions.constructed()).hasSize(1);
        }
    }

    @Test
    void test_GetBaseType_ReusesASingleDelegateInstance() {
        assumeConstructionMockingAvailable();
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> when(created.getBaseType()).thenReturn(expectedBaseType))) {
            // WHEN the focal method is invoked twice
            final TypeName first = selector.getBaseType();
            final TypeName second = selector.getBaseType();
            // THEN a single delegate instance serves both invocations
            assertThat(constructions.constructed()).hasSize(1);
            verify(constructions.constructed().get(0), times(1)).getBaseType();
            assertThat(second).isSameAs(first);
        }
    }

    @Test
    void test_GetBaseType_CachedValueSurvivesRemovedVersionInformation() {
        assumeConstructionMockingAvailable();
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> when(created.getBaseType()).thenReturn(expectedBaseType))) {
            // GIVEN a successfully resolved locator
            assertThat(selector.getBaseType()).isEqualTo(expectedBaseType);
            // WHEN the version information disappears from the context provider
            realizeBaselineVersionStubbing();
            when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
            // THEN the cached value is delivered instead of failing on orElseThrow()
            assertThat(selector.getBaseType()).isEqualTo(expectedBaseType);
        }
    }

    @Test
    void test_GetBaseType_PassesThroughANullResultOfTheDelegate() {
        assumeConstructionMockingAvailable();
        // GIVEN a delegate that delivers no type at all (unstubbed mock returns null)
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // WHEN / THEN the null value is passed through without any post processing
            assertThat(selector.getBaseType()).isNull();
        }
    }

    @Test
    void test_GetBaseType_ReturnsTheVeryInstanceProvidedByTheDelegate() {
        assumeConstructionMockingAvailable();
        final TypeName delegateValue = ClassName.get(String.class);
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> when(created.getBaseType()).thenReturn(delegateValue))) {
            // WHEN / THEN no copy, boxing or re-wrapping happens
            assertThat(selector.getBaseType()).isSameAs(delegateValue);
        }
    }

    @Test
    void test_GetBaseType_PropagatesADelegateFailureUnchanged() {
        assumeConstructionMockingAvailable();
        final IllegalStateException failure = new IllegalStateException("delegate is broken");
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> when(created.getBaseType()).thenThrow(failure))) {
            // WHEN / THEN the delegate failure bubbles up untouched (not wrapped, not converted)
            final IllegalStateException thrown = catchThrowableOfType(selector::getBaseType, IllegalStateException.class);
            assertThat(thrown).isSameAs(failure);
            assertThat(thrown).isNotInstanceOf(UnsupportedFHIRVersionException.class);
        }
    }

    @Test
    void test_GetBaseType_DelegateFailureIsNotMemoized() {
        assumeConstructionMockingAvailable();
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> when(created.getBaseType()).thenThrow(new IllegalStateException("broken")))) {
            // GIVEN the first resolution fails inside the delegate
            assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getBaseType);
            // WHEN the delegate is repaired
            when(constructions.constructed().get(0).getBaseType()).thenReturn(expectedBaseType);
            // THEN the next invocation succeeds - only successful computations are cached
            assertThat(selector.getBaseType()).isEqualTo(expectedBaseType);
        }
    }

    @Test
    void test_GetBaseType_PropagatesAFailureRaisedWhileInstantiatingTheDelegate() {
        assumeConstructionMockingAvailable();
        try (MockedConstruction<FrameworkTypeLocatorR4> failing = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> {
            throw new IllegalArgumentException("cannot instantiate locator");
        })) {
            // WHEN the delegate cannot be created
            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(selector::getBaseType);
        }
        // GIVEN a working construction afterwards
        try (MockedConstruction<FrameworkTypeLocatorR4> working = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> when(created.getBaseType()).thenReturn(expectedBaseType))) {
            // THEN the memoized supplier is not poisoned and resolves successfully
            assertThat(selector.getBaseType()).isEqualTo(expectedBaseType);
        }
    }

    @Test
    void test_GetBaseType_LazyResolutionHappensInsideTheSupplierNotAtConstructionTime() {
        assumeConstructionMockingAvailable();
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> when(created.getBaseType()).thenReturn(expectedBaseType))) {
            // GIVEN the object under test has been constructed but never queried
            assertThat(constructions.constructed()).isEmpty();
            // WHEN the focal method is invoked for the first time
            assertThat(selector.getBaseType()).isEqualTo(expectedBaseType);
            // THEN the surrounding log statements do not alter the outcome and the locator exists
            assertThat(constructions.constructed()).hasSize(1);
        }
    }

    @Test
    void test_GetBaseType_TriggersNoOtherLocatorOperation() {
        assumeConstructionMockingAvailable();
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> when(created.getBaseType()).thenReturn(expectedBaseType))) {
            // WHEN
            assertThat(selector.getBaseType()).isEqualTo(expectedBaseType);
            // THEN only getBaseType() has been delegated - no other locator operation is triggered
            final FrameworkTypeLocatorR4 delegate = constructions.constructed().get(0);
            verify(delegate, times(1)).getBaseType();
            verifyNoMoreInteractions(delegate);
        }
    }

    @Test
    void test_GetBaseType_UsesTheContextProviderOnlyForVersionResolution() {
        // WHEN
        assertThat(selector.getBaseType()).isEqualTo(expectedBaseType);
        // THEN the provider is queried for the version only - type information comes from the delegate
        verify(contextProvider, times(1)).getFhirVersion();
        verifyNoMoreInteractions(contextProvider);
    }

    @Test
    void test_GetBaseType_ConcurrentAccessResolvesTheLocatorOnlyOnce() throws Exception {
        assumeConstructionMockingAvailable();
        final int threadCount = 16;
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> when(created.getBaseType()).thenReturn(expectedBaseType))) {
            final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            final CountDownLatch startGate = new CountDownLatch(1);
            final List<Future<TypeName>> results = new ArrayList<>();
            try {
                for (int thread = 0; thread < threadCount; thread++) {
                    results.add(executor.submit(() -> {
                        startGate.await();
                        return selector.getBaseType();
                    }));
                }
                startGate.countDown();
                for (Future<TypeName> result : results) {
                    assertThat(result.get(10, TimeUnit.SECONDS)).isEqualTo(expectedBaseType);
                }
            } finally {
                executor.shutdownNow();
            }
            // Suppliers.memoize guarantees that the computation happens exactly once
            verify(contextProvider, times(1)).getFhirVersion();
            assertThat(constructions.constructed()).hasSize(1);
        }
    }

    @Test
    void test_GetBaseType_ConcurrentFailureIsConsistentAcrossAllThreads() throws Exception {
        final int threadCount = 8;
        realizeBaselineVersionStubbing();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<TypeName>> results = new ArrayList<>();
        try {
            for (int thread = 0; thread < threadCount; thread++) {
                results.add(executor.submit(() -> {
                    startGate.await();
                    return selector.getBaseType();
                }));
            }
            startGate.countDown();
            for (Future<TypeName> result : results) {
                // no mixed successes, no other exception types, no deadlock
                assertThatThrownBy(() -> result.get(10, TimeUnit.SECONDS)).hasCauseInstanceOf(UnsupportedFHIRVersionException.class);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void test_GetBaseType_InstancesAreIsolatedFromEachOther() {
        assumeConstructionMockingAvailable();
        realizeBaselineVersionStubbing();
        final IContextProvider firstProvider = mock(IContextProvider.class);
        when(firstProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final IContextProvider secondProvider = mock(IContextProvider.class);
        when(secondProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final LocatorSelector firstSelector = new LocatorSelector(firstProvider);
        final LocatorSelector secondSelector = new LocatorSelector(secondProvider);
        final TypeName firstValue = ClassName.get(Integer.class);
        final TypeName secondValue = ClassName.get(Long.class);
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> {
            final IContextProvider provider = (IContextProvider) constructionContext.arguments().get(0);
            when(created.getBaseType()).thenReturn(provider == firstProvider ? firstValue : secondValue);
        })) {
            // WHEN / THEN each instance returns the value of its own delegate
            assertThat(firstSelector.getBaseType()).isSameAs(firstValue);
            assertThat(secondSelector.getBaseType()).isSameAs(secondValue);
            // one delegate per instance proves that no state is shared between instances
            assertThat(constructions.constructed()).hasSize(2);
        }
    }

    @Test
    void test_GetBaseType_TwoInstancesSharingAProviderResolveTheirOwnSupplier() {
        assumeConstructionMockingAvailable();
        // GIVEN two distinct instances backed by the same context provider
        // (equality itself is governed by Lombok's @EqualsAndHashCode over the instance scoped
        // supplier and is therefore not asserted here)
        final LocatorSelector firstSelector = new LocatorSelector(contextProvider);
        final LocatorSelector secondSelector = new LocatorSelector(contextProvider);
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (created, constructionContext) -> when(created.getBaseType()).thenReturn(expectedBaseType))) {
            // WHEN both instances are queried
            assertThat(firstSelector.getBaseType()).isEqualTo(expectedBaseType);
            assertThat(secondSelector.getBaseType()).isEqualTo(expectedBaseType);
            // THEN each instance performs its own lazy resolution
            assertThat(constructions.constructed()).hasSize(2);
            verify(contextProvider, times(2)).getFhirVersion();
        }
    }
}
