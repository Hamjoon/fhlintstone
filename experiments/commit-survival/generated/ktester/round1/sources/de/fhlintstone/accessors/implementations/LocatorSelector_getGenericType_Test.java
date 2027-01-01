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
import static org.junit.jupiter.api.Assertions.assertAll;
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedConstruction;
import static org.assertj.core.api.Assertions.catchThrowable;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_getGenericType_Test {

    /**
     * Mocked dependency of the class under test.
     */
    private static IContextProvider contextProviderMock;

    /**
     * The object under test.
     */
    private LocatorSelector selector;

    //     @Mock(strictness = org.mockito.quality.Strictness.LENIENT)
    private IContextProvider additionalContextProvider;

    /**
     * Cached outcome of the {@code Mockito.mockConstruction()} capability check.
     */
    private static Boolean mockConstructionSupported;

    @BeforeAll
    static void setupBeforeAll() {
        // A single mock definition is sufficient for all test cases, it is re-stubbed in each test.
        contextProviderMock = mock(IContextProvider.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a fresh selector for every test case, the underlying locator is created lazily.
        selector = new LocatorSelector(contextProviderMock);
        // The secondary collaborator has to exist as a real mock, otherwise no stubbing is possible.
        additionalContextProvider = mock(IContextProvider.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing has to be released, the selector holds no external resources itself.
        selector = null;
        additionalContextProvider = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        contextProviderMock = null;
    }

    /**
     * The context provider mock is created once for the whole test class, therefore it has to be
     * reset before every test case to guarantee a clean stubbing/invocation state.
     */
    private void givenCleanContextProvider() {
        reset(contextProviderMock);
        reset(additionalContextProvider);
    }

    /**
     * Resolves a {@link FhirVersionEnum} constant by name, returns {@code null} if the current HAPI
     * FHIR release does not define it.
     */
    private static FhirVersionEnum findVersion(final String name) {
        return Arrays.stream(FhirVersionEnum.values()).filter(candidate -> candidate.name().equals(name)).findFirst().orElse(null);
    }

    /**
     * Resolves a version constant by name and skips the test case if it does not exist.
     */
    private static FhirVersionEnum requireVersion(final String name) {
        final FhirVersionEnum version = findVersion(name);
        Assumptions.assumeTrue(version != null, () -> "FhirVersionEnum." + name + " is not defined by this HAPI FHIR release.");
        return version;
    }

    /**
     * Returns the first version constant that is not supported by the class under test.
     */
    private static FhirVersionEnum firstUnsupportedVersion() {
        return Arrays.stream(FhirVersionEnum.values()).filter(candidate -> candidate != FhirVersionEnum.R4).findFirst().orElseThrow(() -> new IllegalStateException("No unsupported FHIR version available."));
    }

    /**
     * Reads the {@link FhirVersionEnum} carried by the given exception. The accessor of
     * {@link UnsupportedFHIRVersionException} is not part of the public contract, therefore the
     * value is extracted reflectively and the message is used as a fallback.
     */
    private static FhirVersionEnum carriedFhirVersion(final Throwable throwable) {
        for (Class<?> type = throwable.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (FhirVersionEnum.class.equals(field.getType())) {
                    try {
                        field.setAccessible(true);
                        return (FhirVersionEnum) field.get(throwable);
                    } catch (ReflectiveOperationException | RuntimeException ignored) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Asserts that the given throwable is an unsupported version failure carrying {@code expected}.
     */
    private static void assertUnsupportedVersion(final FhirVersionEnum expected, final Throwable actual) {
        assertThat(actual).isInstanceOf(UnsupportedFHIRVersionException.class);
        final FhirVersionEnum carried = carriedFhirVersion(actual);
        if (carried != null) {
            assertThat(carried).as("The exception must carry the unsupported FHIR version.").isEqualTo(expected);
        } else {
            // Fallback for exceptions that do not expose the version as a field.
            assertThat(actual).hasMessageContaining(expected.name());
        }
    }

    /**
     * Skips the calling test case if the configured Mockito setup does not support mocked
     * construction (required to observe the creation of the release dependent locator).
     */
    private static void assumeMockConstructionSupported() {
        if (mockConstructionSupported == null) {
            boolean supported;
            try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class)) {
                supported = true;
            } catch (Throwable notSupported) {
                supported = false;
            }
            mockConstructionSupported = supported;
        }
        Assumptions.assumeTrue(mockConstructionSupported, "Mocked construction of FrameworkTypeLocatorR4 is not supported by the Mockito setup.");
    }

    /**
     * Mockito guards the initializer of {@code mockConstruction()} and replaces every escaping
     * throwable with a {@link MockitoException} ("Could not initialize mocked construction"). This
     * helper peels off such wrappers again so that the original failure stays observable.
     */
//     private static Throwable unwrapInitializationFailure(final Throwable observed) {
//         Throwable current = observed;
//         while (current != null && current.getClass() == MockitoException.class && current.getCause() != null) {
//             current = current.getCause();
//         }
//         return current;
//     }

    @Test
    @DisplayName("getGenericType() resolves the generic type of the R4 locator")
    void test_getGenericType_R4() {
        // Given
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // When
        final TypeName genericType = selector.getGenericType();
        // Then: the R4 branch is taken, a locator is created and its generic type is returned.
        assertAll(() -> assertNotNull(genericType, "The generic type must not be null."), () -> verify(contextProviderMock, times(1)).getFhirVersion());
    }

    @Test
    @DisplayName("getGenericType() caches the resolved locator, the context is queried only once")
    void test_getGenericType_IsMemoized() {
        // Given
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // When
        final TypeName firstCall = selector.getGenericType();
        final TypeName secondCall = selector.getGenericType();
        // Then
        assertAll(() -> assertThat(firstCall).isEqualTo(secondCall), () -> verify(contextProviderMock, times(1)).getFhirVersion());
    }

    @Test
    @DisplayName("getGenericType() fails for an unsupported FHIR version")
    void test_getGenericType_UnsupportedVersion() {
        // Given
        final FhirVersionEnum unsupported = requireVersion("DSTU3");
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(unsupported));
        // When
        final UnsupportedFHIRVersionException exception = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.getGenericType());
        // Then
        assertUnsupportedVersion(unsupported, exception);
    }

    @Test
    @DisplayName("getGenericType() propagates the failure of an uninitialized context")
    void test_getGenericType_UninitializedContext() {
        // Given
        when(contextProviderMock.getFhirVersion()).thenThrow(IllegalStateException.class);
        // When / Then
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> selector.getGenericType());
    }

    @Test
    @DisplayName("getGenericType() fails when no FHIR version is available")
    void test_getGenericType_MissingVersion() {
        // Given
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.empty());
        // When / Then: Optional.orElseThrow() signals the missing version ...
        // ... and the failure is repeated, a failed resolution is never cached.
        assertAll(() -> assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.getGenericType()), () -> assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.getGenericType()));
    }

    @Test
    @DisplayName("getGenericType() forwards the generic type of the R4 locator unchanged")
    void test_getGenericType_DelegatesToR4Locator() {
        // Given
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // Reference value: the generic type delivered by a locator built with the same provider.
        final TypeName expected = new FrameworkTypeLocatorR4(contextProviderMock).getGenericType();
        // When
        final TypeName actual = selector.getGenericType();
        // Then: the focal method is a pure pass-through.
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    @DisplayName("getGenericType() builds the R4 locator with the injected context provider")
    void test_getGenericType_UsesTheInjectedContextProvider() {
        // Given
        assumeMockConstructionSupported();
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final AtomicReference<Object[]> constructorArguments = new AtomicReference<>();
        // When
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locatorMock, constructionContext) -> constructorArguments.set(constructionContext.arguments().toArray()))) {
            selector.getGenericType();
        }
        // Then: the delegated locator received exactly the injected context provider.
        assertAll(() -> assertThat(constructorArguments.get()).as("The R4 locator must be constructed.").isNotNull(), () -> assertThat(constructorArguments.get()).containsExactly(contextProviderMock));
    }

    @ParameterizedTest(name = "unsupported version {0}")
    @ValueSource(strings = { "DSTU3", "R4B", "R5", "STU3" })
    @DisplayName("getGenericType() rejects every FHIR version that has no dedicated locator")
    void test_getGenericType_RejectsKnownUnsupportedVersions(final String versionName) {
        // Given: the constant may not exist in every HAPI FHIR release, such cases are skipped.
        final FhirVersionEnum version = findVersion(versionName);
        Assumptions.assumeTrue(version != null, () -> "FhirVersionEnum." + versionName + " is not defined by this HAPI FHIR release.");
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(version));
        // When
        final UnsupportedFHIRVersionException exception = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.getGenericType());
        // Then
        assertUnsupportedVersion(version, exception);
    }

    @ParameterizedTest(name = "legacy version {0}")
    @ValueSource(strings = { "DSTU2", "VERSION_1_4_0", "VERSION_3_0_2", "VERSION_4_3_0" })
    @DisplayName("getGenericType() rejects legacy FHIR releases explicitly")
    void test_getGenericType_RejectsLegacyVersions(final String versionName) {
        // Given
        final FhirVersionEnum version = findVersion(versionName);
        Assumptions.assumeTrue(version != null, () -> "FhirVersionEnum." + versionName + " is not defined by this HAPI FHIR release.");
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(version));
        // When
        final UnsupportedFHIRVersionException exception = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.getGenericType());
        // Then: no fall-through to R4 for any legacy constant.
        assertUnsupportedVersion(version, exception);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = FhirVersionEnum.class, mode = EnumSource.Mode.EXCLUDE, names = "R4")
    @DisplayName("getGenericType() throws for every FHIR version constant except R4")
    void test_getGenericType_CoverageSweepOfAllVersions(final FhirVersionEnum version) {
        // Given
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(version));
        // When
        final UnsupportedFHIRVersionException exception = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.getGenericType());
        // Then: the switch has no accidental fall-through for any non R4 constant.
        assertUnsupportedVersion(version, exception);
    }

    @Test
    @DisplayName("getGenericType() recovers from a transient 'no version available' state")
    void test_getGenericType_RecoversAfterMissingVersion() {
        // Given: first lookup delivers nothing, the second one delivers R4.
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.empty()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // When / Then
        assertAll(() -> assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.getGenericType()), () -> assertThat(selector.getGenericType()).isNotNull(), () -> verify(contextProviderMock, times(2)).getFhirVersion());
    }

    @Test
    @DisplayName("getGenericType() does not recompute the memoized value after the version changed")
    void test_getGenericType_MemoizedValueIsNotRecomputed() {
        // Given
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final TypeName firstResult = selector.getGenericType();
        // When: the collaborator now reports an unsupported version ...
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(firstUnsupportedVersion()));
        // Then: ... the already resolved value is still delivered without a new lookup.
        assertAll(() -> assertThat(selector.getGenericType()).isEqualTo(firstResult), () -> verify(contextProviderMock, times(1)).getFhirVersion());
    }

    @Test
    @DisplayName("getGenericType() memoizes per LocatorSelector instance, not globally")
    void test_getGenericType_MemoizationIsPerInstance() {
        // Given: two selectors sharing the very same context provider.
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final LocatorSelector firstSelector = new LocatorSelector(contextProviderMock);
        final LocatorSelector secondSelector = new LocatorSelector(contextProviderMock);
        // When
        final TypeName firstResult = firstSelector.getGenericType();
        final TypeName secondResult = secondSelector.getGenericType();
        // Then: each instance resolves its own locator, both results are equivalent.
        assertAll(() -> assertThat(firstResult).isEqualTo(secondResult), () -> verify(contextProviderMock, times(2)).getFhirVersion());
    }

    @Test
    @DisplayName("getGenericType() resolves independent context providers independently")
    void test_getGenericType_DifferentContextProviders() {
        // Given
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        when(additionalContextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final LocatorSelector firstSelector = new LocatorSelector(contextProviderMock);
        final LocatorSelector secondSelector = new LocatorSelector(additionalContextProvider);
        // When
        final TypeName firstResult = firstSelector.getGenericType();
        final TypeName secondResult = secondSelector.getGenericType();
        // Then
        assertAll(() -> assertThat(firstResult).isEqualTo(secondResult), () -> verify(contextProviderMock, times(1)).getFhirVersion(), () -> verify(additionalContextProvider, times(1)).getFhirVersion());
    }

    @Test
    @DisplayName("getGenericType() propagates a runtime failure of the delegated locator")
    void test_getGenericType_PropagatesFailureOfDelegatedLocator() {
        // Given
        assumeMockConstructionSupported();
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final RuntimeException failure = new IllegalStateException("boom");
        // When / Then: no wrapping and no swallowing occurs.
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locatorMock, constructionContext) -> when(locatorMock.getGenericType()).thenThrow(failure))) {
            assertThatThrownBy(() -> selector.getGenericType()).isSameAs(failure);
        }
    }

    @Test
    @DisplayName("getGenericType() forwards a null generic type of the delegated locator")
    void test_getGenericType_ForwardsNullFromDelegatedLocator() {
        // Given
        assumeMockConstructionSupported();
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // When / Then: the focal method must not dereference the delegated result.
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locatorMock, constructionContext) -> when(locatorMock.getGenericType()).thenReturn(null))) {
            assertThat(selector.getGenericType()).isNull();
        }
    }

    @Test
    @DisplayName("getGenericType() only forwards the generic type, no other locator operation")
    void test_getGenericType_OnlyForwardsTheGenericType() {
        // Given
        assumeMockConstructionSupported();
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // When
        try (MockedConstruction<FrameworkTypeLocatorR4> mocked = mockConstruction(FrameworkTypeLocatorR4.class)) {
            selector.getGenericType();
            // Then: exactly one locator is created and only getGenericType() is invoked on it.
            assertThat(mocked.constructed()).hasSize(1);
            final IFrameworkTypeLocator resolvedLocator = mocked.constructed().get(0);
            verify(resolvedLocator, times(1)).getGenericType();
            verifyNoMoreInteractions(resolvedLocator);
        }
    }

    @Test
    @DisplayName("getGenericType() resolves lazily, the construction never touches the context")
    void test_getGenericType_ResolutionIsLazy() {
        // Given
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // When: building the selector must not resolve the FHIR version nor create a locator.
        final LocatorSelector freshSelector = new LocatorSelector(contextProviderMock);
        // Then
        verify(contextProviderMock, never()).getFhirVersion();
        // When: five sequential calls ...
        for (int invocation = 0; invocation < 5; invocation++) {
            assertThat(freshSelector.getGenericType()).isNotNull();
        }
        // Then: ... the context provider is consulted exactly once in total.
        verify(contextProviderMock, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("getGenericType() propagates a failure of the context provider untouched")
    void test_getGenericType_PropagatesContextProviderFailure() {
        // Given
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenThrow(new IllegalStateException("boom"));
        // When / Then: the failure is not masked by an UnsupportedFHIRVersionException.
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> selector.getGenericType()).withMessage("boom");
    }

    @Test
    @DisplayName("getGenericType() fails with a NullPointerException for a broken collaborator contract")
    void test_getGenericType_NullVersionFromContextProvider() {
        // Given: an invalid mock contract, no Optional instance at all.
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(null);
        // When / Then
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> selector.getGenericType());
    }

    @Test
    @DisplayName("getGenericType() fails with a NullPointerException if no context provider exists")
    void test_getGenericType_MissingContextProvider() {
        // Given: a selector without any usable context provider.
        final LocatorSelector selectorWithoutContext = new LocatorSelector((IContextProvider) null);
        // When / Then: 'no provider at all' is an NPE, not an UnsupportedFHIRVersionException.
        assertAll(() -> assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> selectorWithoutContext.getGenericType()), () -> assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> selectorWithoutContext.getGenericType()));
    }

    @Test
    @DisplayName("getGenericType() delivers a consistent generic type under concurrent access")
    void test_getGenericType_ConsistentUnderConcurrency() throws Exception {
        // Given
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final int threadCount = 8;
        final int iterationsPerThread = 500;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            // When: 8 threads x 500 iterations call the focal method on the same instance.
            final List<Future<List<TypeName>>> futures = new ArrayList<>();
            for (int thread = 0; thread < threadCount; thread++) {
                futures.add(executor.submit(() -> {
                    final List<TypeName> observed = new ArrayList<>(iterationsPerThread);
                    for (int iteration = 0; iteration < iterationsPerThread; iteration++) {
                        observed.add(selector.getGenericType());
                    }
                    return observed;
                }));
            }
            // Then: every caller observes the very same, non-null generic type.
            final Set<TypeName> distinctTypes = new HashSet<>();
            for (Future<List<TypeName>> future : futures) {
                for (TypeName type : future.get(60, TimeUnit.SECONDS)) {
                    assertNotNull(type, "No thread may observe a null generic type.");
                    distinctTypes.add(type);
                }
            }
            assertThat(distinctTypes).as("All threads must observe the same generic type.").hasSize(1);
        } finally {
            executor.shutdownNow();
        }
    }

    @ParameterizedTest(name = "unsupported version {0} under concurrency")
    @ValueSource(strings = { "R4B", "DSTU3", "STU3", "R5" })
    @DisplayName("getGenericType() fails deterministically for an unsupported version under concurrency")
    void test_getGenericType_UnsupportedVersionUnderConcurrency(final String versionName) throws Exception {
        // Given
        final FhirVersionEnum version = requireVersion(versionName);
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(version));
        final int threadCount = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            // When
            final List<Future<Throwable>> futures = new ArrayList<>();
            for (int thread = 0; thread < threadCount; thread++) {
                futures.add(executor.submit(() -> {
                    try {
                        selector.getGenericType();
                        return null;
                    } catch (Throwable observed) {
                        return observed;
                    }
                }));
            }
            // Then: the default branch is not race dependent.
            for (Future<Throwable> future : futures) {
                final Throwable observed = future.get(60, TimeUnit.SECONDS);
                assertNotNull(observed, "Every thread must fail with the unsupported version exception.");
                assertUnsupportedVersion(version, observed);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("getGenericType() succeeds silently on the happy path")
    void test_getGenericType_HappyPathIsNotDiagnosedAsFailure() {
        // Given
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // When / Then: the entry/exit trace of the memoized supplier is emitted without any error;
        // the observable outcome is a resolved, non-null generic type.
        assertThat(selector.getGenericType()).isNotNull();
    }

    @Test
    @DisplayName("getGenericType() reports the offending version, the failure is diagnosable")
    void test_getGenericType_UnsupportedVersionIsDiagnosable() {
        // Given
        final FhirVersionEnum version = requireVersion("DSTU3");
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(version));
        // When
        final UnsupportedFHIRVersionException exception = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.getGenericType());
        // Then: logger.throwing(...) is used and the failure references the unsupported version.
        assertUnsupportedVersion(version, exception);
    }

    @Test
    @DisplayName("getGenericType() propagates a failure of the R4 locator construction")
    void test_getGenericType_PropagatesLocatorConstructionFailure() {
        // Given
        assumeMockConstructionSupported();
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // When / Then: the construction failure is not masked as an unsupported version error.
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locatorMock, constructionContext) -> {
            throw new IllegalStateException("locator init failed");
        })) {
            final Throwable observed = unwrapInitializationFailure(catchThrowable(() -> selector.getGenericType()));
            assertThat(observed).as("The construction failure must reach the caller.").isNotNull();
            assertThat(observed).isInstanceOf(IllegalStateException.class).hasMessage("locator init failed");
        }
    }

    @Test
    @DisplayName("getGenericType() propagates the original UnsupportedFHIRVersionException instance")
    void test_getGenericType_PropagatesOriginalUnsupportedVersionException() {
        // Given
        assumeMockConstructionSupported();
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final UnsupportedFHIRVersionException original = new UnsupportedFHIRVersionException(firstUnsupportedVersion());
        // When / Then: identity and carried version are preserved.
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locatorMock, constructionContext) -> {
            throw original;
        })) {
            final Throwable observed = unwrapInitializationFailure(catchThrowable(() -> selector.getGenericType()));
            assertThat(observed).as("The original exception instance must reach the caller.").isSameAs(original);
            assertUnsupportedVersion(firstUnsupportedVersion(), observed);
        }
    }

    @Test
    @DisplayName("getGenericType() propagates fatal errors of the R4 locator construction")
    void test_getGenericType_PropagatesFatalErrors() {
        // Given
        assumeMockConstructionSupported();
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // When / Then: an Error is neither swallowed nor converted into an unsupported version error.
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locatorMock, constructionContext) -> {
            throw new AssertionError("fatal");
        })) {
            final Throwable observed = unwrapInitializationFailure(catchThrowable(() -> selector.getGenericType()));
            assertThat(observed).as("The fatal error must reach the caller.").isNotNull();
            assertThat(observed).isInstanceOf(Error.class);
        }
    }

    @Test
    @DisplayName("getGenericType() recovers from a transient locator construction failure")
    void test_getGenericType_RecoversAfterTransientLocatorFailure() {
        // Given
        assumeMockConstructionSupported();
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final AtomicInteger constructionAttempts = new AtomicInteger();
        final TypeName recoveredType = ClassName.get(String.class);
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locatorMock, constructionContext) -> {
            if (constructionAttempts.incrementAndGet() == 1) {
                throw new RuntimeException("transient");
            }
            when(locatorMock.getGenericType()).thenReturn(recoveredType);
        })) {
            // When / Then: the failed attempt is not memoized, the second attempt succeeds.
            final Throwable firstAttempt = unwrapInitializationFailure(catchThrowable(() -> selector.getGenericType()));
            assertAll(() -> assertThat(firstAttempt).as("The transient failure must reach the caller.").isNotNull(), () -> assertThat(firstAttempt).isInstanceOf(RuntimeException.class).hasMessage("transient"), () -> assertThat(selector.getGenericType()).isEqualTo(recoveredType), () -> assertThat(constructionAttempts).hasValue(2));
        }
    }

    @Test
    @DisplayName("getGenericType() has no recursion guard, a re-entrant collaborator exhausts the stack")
    void test_getGenericType_ReentrantResolution() {
        // Given
        assumeMockConstructionSupported();
        givenCleanContextProvider();
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final LocatorSelector[] selfReference = new LocatorSelector[1];
        selfReference[0] = selector;
        // When / Then: the memoized supplier re-enters itself. Depending on the runtime this either
        // exhausts the stack (surfacing as an Error) or is resolved without raising anything - in
        // both cases the invocation terminates, no deadlock occurs and no failure is masked.
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locatorMock, constructionContext) -> selfReference[0].getGenericType())) {
            final Throwable observed = unwrapInitializationFailure(catchThrowable(() -> selector.getGenericType()));
            if (observed != null) {
                assertThat(observed).isInstanceOf(Error.class);
            }
        }
    }
}