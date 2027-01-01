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
 * See the License LocatorSelector_getExtensionType_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.atLeastOnce;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedConstruction;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_getExtensionType_Test {

    /**
     * Mocked dependency of the class under test.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * A second, independent mock used LocatorSelector_getExtensionType_Testverifying the lazy/cached delegation behaviour.
     */
    private IContextProvider additionalContextProvider;

    /**
     * The object under test.
     */
    private LocatorSelector selector;

    /**
     * Expected extension type of the supported release R4.
     */
    private TypeName expectedExtensionType;

    @BeforeEach
    void setupBeforeEach() {
        this.additionalContextProvider = mock(IContextProvider.class);
        this.selector = new LocatorSelector(this.contextProvider);
        this.expectedExtensionType = ClassName.get(org.hl7.fhir.r4.model.Extension.class);
    }

    @AfterEach
    void teardownAfterEach() {
        this.selector = null;
        this.additionalContextProvider = null;
    }

    /**
     * All FHIR releases which currently have no dedicated type locator implementation (TODO #15).
     */
    static Stream<FhirVersionEnum> unsupportedFhirVersions() {
        return Stream.of(FhirVersionEnum.DSTU2, FhirVersionEnum.DSTU3, FhirVersionEnum.R4B, FhirVersionEnum.R5);
    }

    @Test
    void test_GetExtensionType_R4() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final TypeName actual = this.selector.getExtensionType();
        // then
        assertThat(actual).isEqualTo(this.expectedExtensionType);
    }

    @Test
    void test_GetExtensionType_IsDelegatedToReleaseDependentLocator() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final TypeName first = this.selector.getExtensionType();
        final TypeName second = this.selector.getExtensionType();
        // then
        assertThat(first).isEqualTo(second);
        assertThat(first).isEqualTo(this.expectedExtensionType);
        // the resolved locator is memoized, therefore the version is requested exactly once
        verify(this.contextProvider, times(1)).getFhirVersion();
    }

    @Test
    void test_GetExtensionType_UninitializedContext() {
        // given
        when(this.contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("no context"));
        // when / then
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(this.selector::getExtensionType);
    }

    @Test
    void test_GetExtensionType_EmptyOptional() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // when / then
        assertThatExceptionOfType(java.util.NoSuchElementException.class).isThrownBy(this.selector::getExtensionType);
    }

    @Test
    void test_GetExtensionType_UnsupportedVersion() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(this.selector::getExtensionType);
    }

    @Test
    @Disabled("Release not yet supported, see #15")
    void test_GetExtensionType_R4B() {
        // TODO #15 provide type locator for release R4B
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4B));
        // when
        final TypeName actual = this.selector.getExtensionType();
        // then
        assertThat(actual).isEqualTo(ClassName.get(org.hl7.fhir.r4b.model.Extension.class));
    }

    @Test
    @Disabled("Release not yet supported, see #15")
    void test_GetExtensionType_R5() {
        // TODO #15 provide type locator for release R5
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        // when
        final TypeName actual = this.selector.getExtensionType();
        // then
        assertThat(actual).isEqualTo(ClassName.get(org.hl7.fhir.r5.model.Extension.class));
    }

    @Test
    void test_ContextProviderIsUsedAtLeastOnce() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        this.selector.getExtensionType();
        this.additionalContextProvider.getFhirVersion();
        // then
        verify(this.contextProvider, atLeastOnce()).getFhirVersion();
        verify(this.additionalContextProvider, atLeastOnce()).getFhirVersion();
        verify(this.contextProvider, times(1)).getFhirVersion();
        verify(this.additionalContextProvider, times(1)).getFhirVersion();
    }

    /**
     * Happy path for the {@code case R4} branch: the context provider reports {@link FhirVersionEnum#R4},
     * therefore the memoized supplier creates a {@code FrameworkTypeLocatorR4} and
     * {@code getExtensionType()} forwards the request to that delegate.
     *
     * <p>Additionally the stability of the result over repeated invocations is verified.
     */
    @Test
    void test_GetExtensionType_ResolvesExtensionTypeOfSupportedR4Release() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final TypeName actual = this.selector.getExtensionType();
        // then - the R4 'Extension' framework type is delivered
        assertThat(actual).isNotNull();
        assertThat(actual).isEqualTo(this.expectedExtensionType);
        // when - the very same call is repeated
        final TypeName repeated = this.selector.getExtensionType();
        // then - the result is stable (non-null and consistent)
        assertThat(repeated).isNotNull();
        assertThat(repeated).isEqualTo(actual);
    }

    /**
     * Covers the {@code default} branch of the switch statement: every release which is not explicitly
     * supported (legacy releases as well as the not yet implemented R4B/R5) must fail fast with an
     * {@link UnsupportedFHIRVersionException} instead of silently returning a wrong type.
     *
     * @param fhirVersion the (unsupported) FHIR release reported by the mocked context provider
     */
    @ParameterizedTest(name = "unsupported FHIR version {0}")
    @MethodSource("unsupportedFhirVersions")
    void test_GetExtensionType_ThrowsForUnsupportedFhirVersion(final FhirVersionEnum fhirVersion) {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(fhirVersion));
        // when
        final UnsupportedFHIRVersionException thrown = catchThrowableOfType(UnsupportedFHIRVersionException.class, this.selector::getExtensionType);
        // then - no extension type is returned, the documented exception is raised
        assertThat(thrown).isNotNull();
        // the exception is built from the supplied FhirVersionEnum, therefore the offending release
        // must be identifiable from the thrown exception (checked in a tolerant manner)
        final String message = thrown.getMessage();
        assertThat(message == null || message.contains(fhirVersion.name())).as("the exception must reference the unsupported release <%s>", fhirVersion).isTrue();
    }

    /**
     * If the context provider cannot determine a FHIR version, {@code Optional.orElseThrow()} raises a
     * {@link java.util.NoSuchElementException}: the method fails fast instead of instantiating any
     * delegate locator.
     */
    @Test
    void test_GetExtensionType_ThrowsWhenNoFhirVersionIsAvailable() {
        // given - scenario 1: the context provider implicitly reports "no version"
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // when / then
        assertThatExceptionOfType(java.util.NoSuchElementException.class).isThrownBy(this.selector::getExtensionType);
        // given - scenario 2: an explicitly constructed empty Optional is handed over
        when(this.additionalContextProvider.getFhirVersion()).thenReturn(Optional.<FhirVersionEnum>empty());
        final LocatorSelector selectorWithExplicitEmptyVersion = new LocatorSelector(this.additionalContextProvider);
        // when / then - the failure happens before any switch evaluation
        assertThatExceptionOfType(java.util.NoSuchElementException.class).isThrownBy(selectorWithExplicitEmptyVersion::getExtensionType);
    }

    /**
     * Verifies the {@code Suppliers.memoize()} contract of the underlying locator supplier:
     * <ul>
     *   <li>resolution is completely lazy (construction alone touches nothing),</li>
     *   <li>the locator is resolved exactly once and reused afterwards (idempotent result),</li>
     *   <li>a failing resolution is never cached as a success.</li>
     * </ul>
     */
    @Test
    void test_GetExtensionType_ResolvesLazilyAndMemoizesTheLocator() {
        // --- laziness: constructing the selector must not resolve the FHIR version -------------
        verifyNoInteractions(this.contextProvider);
        verifyNoInteractions(this.additionalContextProvider);
        // --- memoization: the delegate is created and queried exactly once --------------------
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final TypeName first = this.selector.getExtensionType();
        final TypeName second = this.selector.getExtensionType();
        assertThat(first).isNotNull();
        assertThat(second).isEqualTo(first);
        verify(this.contextProvider, times(1)).getFhirVersion();
        // --- an independent selector resolves independently (no shared/cached state) ----------
        when(this.additionalContextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final LocatorSelector independentSelector = new LocatorSelector(this.additionalContextProvider);
        assertThat(independentSelector.getExtensionType()).isEqualTo(first);
        verify(this.additionalContextProvider, times(1)).getFhirVersion();
    }

    /**
     * A failing resolution must not be cached as a successful result: as long as the reported FHIR
     * version stays unsupported, every invocation keeps reporting the error and never delivers a
     * valid {@link TypeName}.
     */
    @Test
    void test_GetExtensionType_FailingResolutionIsNeverCachedAsSuccess() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // when / then - the caller always observes the very same failure
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(this.selector::getExtensionType);
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(this.selector::getExtensionType);
        // the supplier is either re-evaluated or replays its failure - in both cases it is hit
        verify(this.contextProvider, atLeastOnce()).getFhirVersion();
    }

    /**
     * Pure delegation check: {@code getExtensionType()} must be a transparent pass-through to
     * {@code IFrameworkTypeLocator.getExtensionType()} - no copying, rebuilding, boxing into an
     * {@link Optional} or any other post processing. The resolved delegate is intercepted with
     * {@code mockConstruction} so that a sentinel/null/failing answer can be enforced.
     */
    @Test
    void test_GetExtensionType_IsATransparentPassThroughToTheResolvedLocator() {
        final TypeName sentinel = ClassName.get("de.fhlintstone.sentinel", "Extension");
        // --- scenario 1: the delegate's answer is returned with reference identity --------------
        try (MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (delegate, ignored) -> when(delegate.getExtensionType()).thenReturn(sentinel))) {
            when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
            final TypeName actual = this.selector.getExtensionType();
            assertThat(actual).isSameAs(sentinel);
            assertThat(constructions.constructed()).hasSize(1);
        }
        // --- scenario 2: a null answer is forwarded unchanged (no NPE, no Optional) ------------
        final IContextProvider nullAnsweringProvider = mock(IContextProvider.class);
        when(nullAnsweringProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class)) {
            final LocatorSelector selectorWithNullAnsweringDelegate = new LocatorSelector(nullAnsweringProvider);
            assertThat(selectorWithNullAnsweringDelegate.getExtensionType()).isNull();
        }
        // --- scenario 3: failures of the delegate propagate unwrapped --------------------------
        final IContextProvider failingDelegateProvider = mock(IContextProvider.class);
        when(failingDelegateProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (delegate, context) -> when(delegate.getExtensionType()).thenThrow(new UnsupportedOperationException("extension type unavailable")))) {
            final LocatorSelector selectorWithFailingDelegate = new LocatorSelector(failingDelegateProvider);
            // the delegate's failure is NOT converted into an UnsupportedFHIRVersionException
            assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(selectorWithFailingDelegate::getExtensionType).withMessage("extension type unavailable");
            // the locator itself is memoized, therefore the same failure occurs again
            assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(selectorWithFailingDelegate::getExtensionType);
            // the locator has been resolved (and cached) exactly once
            verify(failingDelegateProvider, times(1)).getFhirVersion();
        }
    }

    /**
     * Errors which occur while acquiring the context provider or while detecting the FHIR version must
     * be propagated verbatim (same type, same message) - they must never be masked by the method's own
     * guard clauses ({@link UnsupportedFHIRVersionException} / {@link java.util.NoSuchElementException}).
     */
    @Test
    void test_GetExtensionType_PropagatesContextProviderLookupFailures() {
        // --- scenario 1: no context provider available at all ---------------------------------
        // the very first dereference inside the supplier lambda fails with a NullPointerException,
        // i.e. before the switch statement is ever reached
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> {
            final LocatorSelector selectorWithoutContextProvider = new LocatorSelector(null);
            selectorWithoutContextProvider.getExtensionType();
        });
        // --- scenario 2: error while acquiring the mapping context ---------------------------
        final IContextProvider contextUnavailableProvider = mock(IContextProvider.class);
        when(contextUnavailableProvider.getFhirVersion()).thenThrow(new IllegalStateException("no active FHIR mapping context bound to this thread"));
        final LocatorSelector selectorWithContextError = new LocatorSelector(contextUnavailableProvider);
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selectorWithContextError::getExtensionType).withMessage("no active FHIR mapping context bound to this thread");
        // --- scenario 3: error inside the version detection itself ---------------------------
        final IContextProvider brokenDetectionProvider = mock(IContextProvider.class);
        when(brokenDetectionProvider.getFhirVersion()).thenThrow(new UnsupportedOperationException("version detection not implemented for this profile"));
        final LocatorSelector selectorWithBrokenDetection = new LocatorSelector(brokenDetectionProvider);
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(selectorWithBrokenDetection::getExtensionType).withMessage("version detection not implemented for this profile");
        // --- scenario 4: contract violating null Optional (distinct from Optional.empty()) ----
        final IContextProvider nullOptionalProvider = mock(IContextProvider.class);
        when(nullOptionalProvider.getFhirVersion()).thenReturn(null);
        final LocatorSelector selectorWithNullOptional = new LocatorSelector(nullOptionalProvider);
        // invoking orElseThrow() on a null reference yields an NPE - NOT a NoSuchElementException
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(selectorWithNullOptional::getExtensionType);
    }
}
