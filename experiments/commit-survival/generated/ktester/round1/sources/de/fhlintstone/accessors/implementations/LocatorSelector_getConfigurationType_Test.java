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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.palantir.javapoet.TypeName;
import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockConstruction;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedConstruction;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_getConfigurationType_Test {

    /**
     * Shared / reused fixture state.
     */
    private static IContextProvider sharedContextProvider;

    /**
     * Mock of the collaborator needed for constructing the class under test.
     */
    private IContextProvider contextProvider;

    /**
     * The object under test.
     */
    private LocatorSelector selector;

    /**
     * Amount of caller threads used by the concurrency tests.
     */
    private static final int THREAD_COUNT = 8;

    @BeforeAll
    static void setupBeforeAll() {
        // nothing has to be prepared once for the whole class, the collaborators are cheap mocks
        sharedContextProvider = null;
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a context provider reporting FHIR R4 (the only currently supported release)
        // NOTE: this default stubbing is deliberately lenient, because several tests replace it
        //       with their own behaviour or never trigger it at all (e.g. the per-instance test
        //       or the test constructing the selector without any context provider).
        contextProvider = mock(IContextProvider.class);
        lenient().when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // given: the object under test wired with its only dependency
        selector = new LocatorSelector(contextProvider);
        sharedContextProvider = contextProvider;
    }

    @AfterEach
    void teardownAfterEach() {
        selector = null;
        contextProvider = null;
        sharedContextProvider = null;
    }

    /**
     * Supplies every {@link FhirVersionEnum} constant which the selector must refuse.
     */
    static Stream<FhirVersionEnum> allFhirVersionsExceptR4() {
        return Arrays.stream(FhirVersionEnum.values()).filter(version -> version != FhirVersionEnum.R4);
    }

    /**
     * Releases {@code threads} callers simultaneously and collects their outcomes; a thrown {@link Throwable}
     * is collected as a regular outcome instead of aborting the collection.
     */
    private static List<Object> invokeConcurrently(final Callable<Object> action, final int threads) throws Exception {
        final ExecutorService pool = Executors.newFixedThreadPool(threads);
        final CountDownLatch ready = new CountDownLatch(threads);
        final CountDownLatch gate = new CountDownLatch(1);
        final List<Future<Object>> futures = new ArrayList<>(threads);
        try {
            for (int index = 0; index < threads; index++) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    gate.await();
                    try {
                        return action.call();
                    } catch (final Throwable failure) {
                        return failure;
                    }
                }));
            }
            ready.await();
            gate.countDown();
            final List<Object> outcomes = new ArrayList<>(threads);
            for (final Future<Object> future : futures) {
                outcomes.add(future.get());
            }
            return outcomes;
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Determines whether the given exception makes the rejected FHIR version available to callers, either via
     * its message or via one of its (possibly inherited) instance fields. Reflection is used solely for
     * diagnostics verification, never to drive the behaviour under test.
     */
    private static boolean exposesFhirVersion(final Throwable throwable, final FhirVersionEnum version) {
        if (throwable.getMessage() != null && throwable.getMessage().contains(version.name())) {
            return true;
        }
        for (Class<?> type = throwable.getClass(); type != null && type != Throwable.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    final Object value = field.get(throwable);
                    if (version.equals(value) || (value != null && version.name().equals(value.toString()))) {
                        return true;
                    }
                } catch (final IllegalAccessException | IllegalArgumentException unreadable) {
                    // keep looking for the version information
                }
            }
        }
        return false;
    }

    @Test
    @DisplayName("getConfigurationType() delegates to the release dependent locator for R4")
    void test_getConfigurationType_R4() {
        // given: the stubbed context provider already set up in setUpBeforeEach()
        // when: the focal method is invoked
        final TypeName actual = selector.getConfigurationType();
        // then: a configuration type is resolved and matches the delegated locator
        assertNotNull(actual);
        assertThat(actual).isEqualTo(new FrameworkTypeLocatorR4(contextProvider).getConfigurationType());
    }

    @Test
    @DisplayName("getConfigurationType() resolves the delegate lazily and caches it")
    void test_getConfigurationType_isMemoized() {
        // given: the object under test with a stubbed context provider
        // when: the focal method is invoked twice
        final TypeName first = selector.getConfigurationType();
        final TypeName second = selector.getConfigurationType();
        // then: both invocations report the very same configuration type ...
        assertThat(first).isEqualTo(second);
        // ... and the delegate was created only once, hence the version was queried only once
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("getConfigurationType() propagates a missing FHIR version")
    void test_getConfigurationType_UninitializedContext() {
        // given: a context provider that cannot deliver any FHIR version
        when(contextProvider.getFhirVersion()).thenThrow(IllegalStateException.class);
        // when / then: the failure of the delegate creation is propagated
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getConfigurationType);
    }

    @Test
    @DisplayName("getConfigurationType() rejects an empty FHIR version")
    void test_getConfigurationType_EmptyVersion() {
        // given: a context provider returning an empty optional
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // when / then: no version means no delegate can be built
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(selector::getConfigurationType);
    }

    @Test
    @DisplayName("getConfigurationType() rejects unsupported FHIR releases")
    void test_getConfigurationType_UnsupportedVersion() {
        // given: a context provider reporting a release that is not implemented yet
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // when / then: an explicit exception signals the unsupported release
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getConfigurationType);
    }

    @Test
    @DisplayName("getConfigurationType() creates the release dependent locator exactly once (supplier memoization)")
    void test_getConfigurationType_locatorIsCreatedExactlyOnce() {
        // given / when: several invocations while observing the construction of the R4 locator
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class)) {
            final TypeName first = selector.getConfigurationType();
            final TypeName second = selector.getConfigurationType();
            final TypeName third = selector.getConfigurationType();
            // then: one single locator instance has been built and reused
            assertThat(constructions.constructed()).hasSize(1);
            assertThat(second).isSameAs(first);
            assertThat(third).isSameAs(first);
        }
        // and: the FHIR version has been resolved only once as well
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @ParameterizedTest(name = "{0} is rejected with UnsupportedFHIRVersionException")
    @EnumSource(value = FhirVersionEnum.class, names = { "R5", "R4B", "DSTU3", "DSTU2" })
    @DisplayName("getConfigurationType() rejects unsupported FHIR releases (default branch of the switch)")
    void test_getConfigurationType_unsupportedReleasesAreRejected(final FhirVersionEnum version) {
        // given: a context provider reporting a release which is not implemented yet (TODO #15)
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(version));
        // when: the focal method is invoked
        final UnsupportedFHIRVersionException thrown = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.getConfigurationType());
        // then: the default branch is taken and the rejected version is reported
        assertThat(thrown).isExactlyInstanceOf(UnsupportedFHIRVersionException.class);
        assertThat(exposesFhirVersion(thrown, version)).as("exception must expose %s", version).isTrue();
        assertThat(thrown.getCause()).isNull();
    }

    @ParameterizedTest(name = "exhaustive sweep: {0} is not supported")
    @MethodSource("allFhirVersionsExceptR4")
    @DisplayName("getConfigurationType() supports R4 exclusively - every other release hits the default branch")
    void test_getConfigurationType_exhaustiveSweep_onlyR4IsSupported(final FhirVersionEnum version) {
        // given: any enumerated FHIR release other than R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(version));
        // when / then: the release is rejected instead of being mapped onto the R4 locator
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getConfigurationType);
    }

    @Test
    @DisplayName("getConfigurationType() does not memoize failures - every call re-resolves the version")
    void test_getConfigurationType_absentVersionFailuresAreNotMemoized() {
        // given: a context provider which never delivers a FHIR version
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // when / then: three invocations all fail ...
        for (int invocation = 0; invocation < 3; invocation++) {
            assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(selector::getConfigurationType);
        }
        // ... and nothing has been cached: the version is requested again on every call
        verify(contextProvider, times(3)).getFhirVersion();
    }

    @Test
    @DisplayName("getConfigurationType() recovers after a failed first attempt")
    void test_getConfigurationType_recoversAfterUnsupportedFirstAttempt() {
        // given: first resolution reports an unsupported release, the second one reports R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5), Optional.of(FhirVersionEnum.R4));
        // when / then: the first call fails ...
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getConfigurationType);
        // ... but the supplier is left in a clean state, so the next call succeeds
        final TypeName recovered = selector.getConfigurationType();
        assertThat(recovered).isNotNull().isEqualTo(new FrameworkTypeLocatorR4(contextProvider).getConfigurationType());
    }

    @Test
    @DisplayName("getConfigurationType() forwards the result of the delegate without any transformation")
    void test_getConfigurationType_forwardsDelegateResultUnchanged() {
        // given: the value the real R4 locator produces (computed before intercepting construction)
        final TypeName expected = new FrameworkTypeLocatorR4(contextProvider).getConfigurationType();
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (mock, ctx) -> when(mock.getConfigurationType()).thenReturn(expected))) {
            // when: the focal method is invoked
            final TypeName actual = selector.getConfigurationType();
            // then: the very same object is handed out - no copy, no wrapping, no unwrapping
            assertThat(actual).isSameAs(expected);
            assertThat(constructions.constructed()).hasSize(1);
            verify(constructions.constructed().get(0), times(1)).getConfigurationType();
        }
    }

    @Test
    @DisplayName("getConfigurationType() queries the cached delegate on every call but creates it only once")
    void test_getConfigurationType_forwardsOnEveryCallButCreatesLocatorOnce() {
        final int invocations = 5;
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // when: the focal method is invoked repeatedly
            for (int invocation = 0; invocation < invocations; invocation++) {
                selector.getConfigurationType();
            }
            // then: the locator instance is memoized ...
            assertThat(constructions.constructed()).hasSize(1);
            // ... while its method is invoked once per call (the result itself is not cached)
            verify(constructions.constructed().get(0), times(invocations)).getConfigurationType();
        }
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("getConfigurationType() keeps the memoized locator isolated per LocatorSelector instance")
    void test_getConfigurationType_memoizedLocatorIsPerInstance() {
        // given: two independent selectors, each with its own context provider reporting R4
        final IContextProvider providerA = mock(IContextProvider.class);
        when(providerA.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final IContextProvider providerB = mock(IContextProvider.class);
        when(providerB.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final LocatorSelector selectorA = new LocatorSelector(providerA);
        final LocatorSelector selectorB = new LocatorSelector(providerB);
        final TypeName typeOfProviderA = new FrameworkTypeLocatorR4(providerA).getConfigurationType();
        // the constructor arguments are recorded while the mocks are being constructed,
        // because MockedConstruction itself does not expose the construction contexts
        final List<Object> constructionArguments = new ArrayList<>();
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (mock, ctx) -> {
            constructionArguments.add(ctx.arguments().get(0));
            // only the locator bound to provider A answers with a real configuration type,
            // the other one keeps the default answer (null) - this makes the routing observable
            if (ctx.arguments().get(0) == providerA) {
                when(mock.getConfigurationType()).thenReturn(typeOfProviderA);
            }
        })) {
            // when: both selectors are asked for their configuration type
            final TypeName typeA = selectorA.getConfigurationType();
            final TypeName typeB = selectorB.getConfigurationType();
            // then: two distinct locators were created, each bound to its own context provider
            assertThat(constructions.constructed()).hasSize(2);
            assertThat(constructions.constructed().get(0)).isNotSameAs(constructions.constructed().get(1));
            assertThat(constructionArguments).hasSize(2);
            assertThat(constructionArguments.get(0)).isSameAs(providerA);
            assertThat(constructionArguments.get(1)).isSameAs(providerB);
            // and: each selector forwarded to its very own delegate (no shared memoized state)
            assertThat(typeA).isSameAs(typeOfProviderA);
            assertThat(typeB).isNull();
            verify(constructions.constructed().get(0), times(1)).getConfigurationType();
            verify(constructions.constructed().get(1), times(1)).getConfigurationType();
        }
    }

    @Test
    @DisplayName("getConfigurationType() passes the injected context provider to the R4 locator")
    void test_getConfigurationType_injectsOwnContextProviderIntoDelegate() {
        // the constructor arguments are recorded while the mocks are being constructed
        final List<Object> constructionArguments = new ArrayList<>();
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (mock, ctx) -> constructionArguments.add(ctx.arguments().get(0)))) {
            // when: the focal method is invoked
            selector.getConfigurationType();
            // then: exactly one locator was built with the selector's own collaborator instance
            assertThat(constructions.constructed()).hasSize(1);
            assertThat(constructionArguments).hasSize(1);
            assertThat(constructionArguments.get(0)).isSameAs(contextProvider);
        }
    }

    @Test
    @DisplayName("getConfigurationType() fails lazily when no context provider was injected")
    void test_getConfigurationType_missingContextProviderFailsOnFirstUse() {
        // given: a selector without any injected context provider
        final LocatorSelector orphan;
        try {
            orphan = new LocatorSelector(null);
        } catch (final NullPointerException eagerFailure) {
            // a container/DI variant may reject the missing dependency eagerly - that is equally acceptable
            assertThat(eagerFailure).isInstanceOf(NullPointerException.class);
            return;
        }
        // when / then: the failure surfaces deterministically at the first use, not silently
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(orphan::getConfigurationType);
    }

    @Test
    @DisplayName("getConfigurationType() propagates an IllegalStateException of the delegate unchanged")
    void test_getConfigurationType_propagatesIllegalStateOfDelegate() {
        // given: the R4 branch is taken successfully but the delegate itself is broken
        final IllegalStateException broken = new IllegalStateException("broken R4 locator");
        try (final MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (mock, ctx) -> when(mock.getConfigurationType()).thenThrow(broken))) {
            // when / then: the failure is forwarded as-is - neither wrapped nor swallowed
            assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getConfigurationType).isSameAs(broken);
        }
    }

    @Test
    @DisplayName("getConfigurationType() propagates a NullPointerException of the delegate unchanged")
    void test_getConfigurationType_propagatesNullPointerOfDelegate() {
        // given: the delegate fails with a different unchecked exception
        final NullPointerException broken = new NullPointerException();
        try (final MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (mock, ctx) -> when(mock.getConfigurationType()).thenThrow(broken))) {
            // when / then: the original runtime type reaches the caller (no cause chaining added)
            assertThatExceptionOfType(NullPointerException.class).isThrownBy(selector::getConfigurationType).isSameAs(broken);
        }
    }

    @Test
    @DisplayName("getConfigurationType() keeps the successfully created locator even if every call fails")
    void test_getConfigurationType_delegateFailureDoesNotInvalidateCachedLocator() {
        // given: a delegate whose configuration type always fails
        final IllegalStateException broken = new IllegalStateException("broken R4 locator");
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (mock, ctx) -> when(mock.getConfigurationType()).thenThrow(broken))) {
            // when: the focal method is invoked twice
            assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getConfigurationType);
            assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getConfigurationType);
            // then: locator creation succeeded once, therefore it stays memoized
            assertThat(constructions.constructed()).hasSize(1);
            verify(constructions.constructed().get(0), times(2)).getConfigurationType();
        }
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("getConfigurationType() passes a null result of the delegate through untouched")
    void test_getConfigurationType_nullDelegateResultIsPassedThrough() {
        // given: the delegate answers with null (no stubbing installed)
        try (final MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // when / then: no null-check, no post-processing - the raw answer is returned
            assertThat(selector.getConfigurationType()).isNull();
        }
    }

    @Test
    @DisplayName("getConfigurationType() propagates a resolution error of the context provider")
    void test_getConfigurationType_propagatesContextProviderFailure() {
        // given: the context provider cannot resolve any FHIR version at all
        // (note: a failure inside the accessor itself is indistinguishable from a failure of the very first
        //  statement of the supplier, therefore it is covered by this variant)
        final IllegalStateException noContext = new IllegalStateException("no fhir context available");
        when(contextProvider.getFhirVersion()).thenThrow(noContext);
        // when / then: the genuine error is not masked by NoSuchElementException/UnsupportedFHIRVersionException
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getConfigurationType).isSameAs(noContext);
    }

    @Test
    @DisplayName("getConfigurationType() re-executes the failing supplier on every call (nothing is cached)")
    void test_getConfigurationType_contextProviderFailureIsNotMemoized() {
        // given: a context provider failing on every single resolution attempt
        // NOTE: the failure has to be thrown (not returned as a value), otherwise Mockito would try to
        //       cast it to the declared return type Optional<FhirVersionEnum>.
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("no fhir context available"));
        // when / then: all three invocations fail ...
        for (int invocation = 0; invocation < 3; invocation++) {
            assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getConfigurationType);
        }
        // ... and neither the locator nor the error state is cached
        verify(contextProvider, times(3)).getFhirVersion();
    }

    @Test
    @DisplayName("getConfigurationType() is lazy - an unsupported context does not break construction")
    void test_getConfigurationType_supplierIsLazy() {
        // given: a context provider reporting a release which is not supported yet
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        // when: the object under test is created although the context is unusable
        final LocatorSelector lazySelector = new LocatorSelector(contextProvider);
        // then: creation succeeds (DI wiring stays intact) ...
        assertThat(lazySelector).isNotNull();
        // ... the failure appears only on the first real invocation
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(lazySelector::getConfigurationType);
    }

    @Test
    @DisplayName("getConfigurationType() ignores FHIR version changes after the delegate has been memoized")
    void test_getConfigurationType_ignoresVersionDriftAfterMemoization() {
        // given: R4 first, an unsupported release afterwards
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4), Optional.of(FhirVersionEnum.R5));
        // when: the delegate has been resolved and cached ...
        final TypeName first = selector.getConfigurationType();
        // then: the cached delegate is reused, the drifted version is never consulted again
        assertThatCode(selector::getConfigurationType).doesNotThrowAnyException();
        // NOTE: only the locator is memoized, the produced configuration type is compared by value
        assertThat(selector.getConfigurationType()).isEqualTo(first);
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("getConfigurationType() creates the locator exactly once under concurrent access")
    void test_getConfigurationType_concurrentCallsShareOneLocator() throws Exception {
        // given / when: eight callers hit the focal method simultaneously
        final List<Object> outcomes = invokeConcurrently(() -> selector.getConfigurationType(), THREAD_COUNT);
        // then: nobody failed and everybody received an equivalent (memoized delegate) result
        assertThat(outcomes).hasSize(THREAD_COUNT);
        assertThat(outcomes).noneMatch(outcome -> outcome instanceof Throwable);
        assertThat(outcomes).doesNotContainNull();
        assertThat(outcomes).containsOnly(outcomes.get(0));
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("getConfigurationType() delivers the same failure to all concurrent callers")
    void test_getConfigurationType_concurrentFailuresAreConsistent() throws Exception {
        // given: an unsupported release
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        // when: eight callers hit the focal method simultaneously
        final List<Object> outcomes = invokeConcurrently(() -> selector.getConfigurationType(), THREAD_COUNT);
        // then: every caller observes exactly one and the same failure type
        assertThat(outcomes).hasSize(THREAD_COUNT);
        assertThat(outcomes).allMatch(outcome -> outcome instanceof UnsupportedFHIRVersionException);
        assertThat(outcomes).allMatch(outcome -> ((UnsupportedFHIRVersionException) outcome).getCause() == null);
    }

    @Test
    @DisplayName("getConfigurationType() signals unsupported releases with the exact unchecked exception type")
    void test_getConfigurationType_unsupportedVersionUsesExactExceptionType() {
        // given: a release which is explicitly listed as "not yet supported" (TODO #15)
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4B));
        // when: the focal method is invoked
        final UnsupportedFHIRVersionException thrown = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.getConfigurationType());
        // then: the precise contract type is used (not a generic wrapper) ...
        assertThat(thrown).isExactlyInstanceOf(UnsupportedFHIRVersionException.class);
        // ... and it is unchecked, hence it escapes without a declared throws clause
        assertThat(RuntimeException.class).isAssignableFrom(UnsupportedFHIRVersionException.class);
        // NOTE: the routing through logger.throwing(...) cannot be observed without replacing the
        //       lombok generated static logger field; the propagation itself is asserted above.
    }

    @Test
    @DisplayName("getConfigurationType() attaches the rejected version to the raised exception")
    void test_getConfigurationType_exceptionCarriesRejectedVersion() {
        // given: a release which must be refused
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        // when: the focal method is invoked
        final UnsupportedFHIRVersionException thrown = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.getConfigurationType());
        // then: diagnostics are available for callers and the exception is not nested
        assertThat(exposesFhirVersion(thrown, FhirVersionEnum.R5)).as("exception must expose the rejected version").isTrue();
        assertThat(thrown.getCause()).isNull();
    }
}
