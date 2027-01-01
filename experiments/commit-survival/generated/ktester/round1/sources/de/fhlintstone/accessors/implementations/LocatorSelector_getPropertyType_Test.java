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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedConstruction;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_getPropertyType_Test {

    /**
     * Shared collaborator, recreated for every test case to keep them independent.
     */
    private static IContextProvider sharedContextProvider;

    /**
     * Mock replacing the release dependent context provider.
     */
    private IContextProvider contextProvider;

    /**
     * The object under test.
     */
    private LocatorSelector selector;

    @BeforeAll
    static void setupBeforeAll() {
        // No expensive global resources are required for these tests. A placeholder instance is
        // created here only to demonstrate that heavyweight initialization would happen once.
        sharedContextProvider = mock(IContextProvider.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        contextProvider = mock(IContextProvider.class);
        selector = new LocatorSelector(contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        selector = null;
        contextProvider = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedContextProvider = null;
    }

    /**
     * All known FHIR versions - used for exhaustive switch coverage.
     */
    static Stream<FhirVersionEnum> allFhirVersions() {
        return Arrays.stream(FhirVersionEnum.values());
    }

    /**
     * Every FHIR version which currently has <b>no</b> registered type locator (i.e. != R4).
     */
    static Stream<FhirVersionEnum> nonR4FhirVersions() {
        return Arrays.stream(FhirVersionEnum.values()).filter(version -> version != FhirVersionEnum.R4);
    }

    /**
     * Arbitrary (but deterministic) version hitting the {@code default} branch of the switch.
     */
    static FhirVersionEnum anyUnsupportedVersion() {
        return Arrays.stream(FhirVersionEnum.values()).filter(version -> version != FhirVersionEnum.R4).findFirst().orElseThrow();
    }

    @Test
    void test_getPropertyType_delegatesToReleaseDependentLocator() {
        // given
        final TypeName delegateResult = TypeName.get(String.class);
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (MockedConstruction<FrameworkTypeLocatorR4> locators = mockConstruction(FrameworkTypeLocatorR4.class, (mockLocator, constructionContext) -> when(mockLocator.getPropertyType()).thenReturn(delegateResult))) {
            // when
            final TypeName propertyType = selector.getPropertyType();
            // then
            assertThat(propertyType).isNotNull();
            // pure delegation: identical instance, nothing is computed inside LocatorSelector
            assertThat(propertyType).isSameAs(delegateResult);
            // exactly one release dependent locator has been resolved
            assertThat(locators.constructed()).hasSize(1);
        }
    }

    @Test
    void test_getPropertyType_isStableAcrossInvocations() {
        // given
        final TypeName delegateResult = TypeName.get(String.class);
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (MockedConstruction<FrameworkTypeLocatorR4> locators = mockConstruction(FrameworkTypeLocatorR4.class, (mockLocator, constructionContext) -> when(mockLocator.getPropertyType()).thenReturn(delegateResult))) {
            // when
            final TypeName first = selector.getPropertyType();
            final TypeName second = selector.getPropertyType();
            // then
            assertThat(first).isNotNull();
            assertThat(second).isSameAs(first);
            // the locator (and therefore the version lookup) happens exactly once
            assertThat(locators.constructed()).hasSize(1);
            verify(contextProvider, times(1)).getFhirVersion();
        }
    }

    @Test
    void test_UninitializedContext() {
        // given
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("context not initialized"));
        // when / then
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getPropertyType).withMessage("context not initialized");
    }

    @Test
    void test_MissingFhirVersion() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // when / then
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(selector::getPropertyType);
    }

    @Test
    void test_UnsupportedVersion() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getPropertyType);
    }

    /**
     * Construction detail: the memoized supplier must wire the delegate locator with the very same
     * {@link IContextProvider} instance that was injected into {@link LocatorSelector} (identity,
     * not equality).
     */
    @Test
    void test_getPropertyType_injectsOriginalContextProviderIntoDelegate() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // the constructor arguments are captured while the construction takes place, because the
        // construction contexts are not retrievable after the fact with the available Mockito API
        final List<Object> capturedConstructorArguments = new ArrayList<>();
        try (MockedConstruction<FrameworkTypeLocatorR4> locators = mockConstruction(FrameworkTypeLocatorR4.class, (mockLocator, constructionContext) -> {
            capturedConstructorArguments.addAll(constructionContext.arguments());
            when(mockLocator.getPropertyType()).thenReturn(TypeName.get(String.class));
        })) {
            // when
            selector.getPropertyType();
            // then
            assertThat(locators.constructed()).hasSize(1);
            assertThat(capturedConstructorArguments).hasSize(1);
            assertThat(capturedConstructorArguments.get(0)).isSameAs(contextProvider);
        }
    }

    /**
     * Boundary check on the returned value: primitive {@link TypeName}s must be forwarded unchanged
     * (no transformation, no default/hard coded type).
     */
    @Test
    void test_getPropertyType_forwardsPrimitiveTypeNameUnchanged() {
        // given
        final TypeName intType = TypeName.get(int.class);
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (MockedConstruction<FrameworkTypeLocatorR4> locators = mockConstruction(FrameworkTypeLocatorR4.class, (mockLocator, constructionContext) -> when(mockLocator.getPropertyType()).thenReturn(intType))) {
            // when
            final TypeName propertyType = selector.getPropertyType();
            // then
            assertThat(propertyType).isSameAs(intType);
        }
    }

    /**
     * Null-result boundary: the focal method performs no null check, therefore a {@code null}
     * {@link TypeName} from the delegate must be passed through unchanged.
     */
    @Test
    void test_getPropertyType_propagatesNullFromDelegate() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (MockedConstruction<FrameworkTypeLocatorR4> locators = mockConstruction(FrameworkTypeLocatorR4.class, (mockLocator, constructionContext) -> when(mockLocator.getPropertyType()).thenReturn(null))) {
            // when
            final TypeName propertyType = selector.getPropertyType();
            // then
            assertThat(propertyType).isNull();
        }
    }

    /**
     * Failures raised by the delegate locator must not be wrapped, swallowed or replaced: the
     * identical exception instance must reach the caller.
     */
    @Test
    void test_getPropertyType_propagatesFailureOfDelegateLocator() {
        // given
        final IllegalStateException boom = new IllegalStateException("boom");
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (MockedConstruction<FrameworkTypeLocatorR4> locators = mockConstruction(FrameworkTypeLocatorR4.class, (mockLocator, constructionContext) -> when(mockLocator.getPropertyType()).thenThrow(boom))) {
            // when / then
            assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getPropertyType).isSameAs(boom).withMessage("boom");
        }
    }

    /**
     * Default branch of the switch statement: every version without a registered locator (DSTU1,
     * DSTU2, STU3, R4B, R5 ...) must raise {@link UnsupportedFHIRVersionException}. The concrete
     * constants are derived from the enum itself, so the test automatically stays complete.
     */
    @ParameterizedTest(name = "unsupported FHIR version {0} raises UnsupportedFHIRVersionException")
    @MethodSource("nonR4FhirVersions")
    void test_getPropertyType_unsupportedFhirVersionThrows(final FhirVersionEnum fhirVersion) {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(fhirVersion));
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getPropertyType);
    }

    /**
     * Exhaustive regression guard for TODO #15: only R4 may resolve to a locator, every other
     * constant of {@link FhirVersionEnum} must fail loudly.
     */
    @ParameterizedTest(name = "FHIR version {0} - only R4 resolves successfully")
    @MethodSource("allFhirVersions")
    void test_getPropertyType_onlyR4ResolvesToALocator(final FhirVersionEnum fhirVersion) {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(fhirVersion));
        if (fhirVersion == FhirVersionEnum.R4) {
            try (MockedConstruction<FrameworkTypeLocatorR4> locators = mockConstruction(FrameworkTypeLocatorR4.class, (mockLocator, constructionContext) -> when(mockLocator.getPropertyType()).thenReturn(TypeName.get(String.class)))) {
                // when
                final TypeName propertyType = selector.getPropertyType();
                // then
                assertThat(propertyType).isNotNull();
                assertThat(locators.constructed()).hasSize(1);
            }
        } else {
            // when / then
            assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getPropertyType);
        }
    }

    /**
     * The memoized supplier freezes the decision taken during the first evaluation: a later change
     * of the reported FHIR version is ignored and must not trigger any re-resolution.
     */
    @Test
    void test_getPropertyType_freezesResolvedLocatorIgnoringLaterVersionChanges() {
        // given
        final TypeName delegateResult = TypeName.get(String.class);
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (MockedConstruction<FrameworkTypeLocatorR4> locators = mockConstruction(FrameworkTypeLocatorR4.class, (mockLocator, constructionContext) -> when(mockLocator.getPropertyType()).thenReturn(delegateResult))) {
            // when - first resolution uses R4
            final TypeName first = selector.getPropertyType();
            // ... the context provider now claims an unsupported version (must never be read again)
            lenient().when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
            final TypeName second = selector.getPropertyType();
            // then
            assertThat(second).isSameAs(first);
            assertThat(locators.constructed()).hasSize(1);
            verify(contextProvider, times(1)).getFhirVersion();
        }
    }

    /**
     * Guava's {@code memoize} does <b>not</b> cache exceptions: a failing first evaluation is
     * recomputed on the next call and raises the same exception type again.
     */
    @Test
    void test_getPropertyType_failureIsNotCached() {
        // given
        final FhirVersionEnum unsupported = anyUnsupportedVersion();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(unsupported));
        // when / then - both invocations fail identically
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getPropertyType);
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getPropertyType);
        // the version is queried again because nothing could be memoized
        verify(contextProvider, times(2)).getFhirVersion();
    }

    /**
     * Combines the non-caching of exceptions with the caching behaviour of the locator: a failing
     * delegate call does not invalidate the outcome of a subsequent successful call.
     */
    @Test
    void test_getPropertyType_recoversAfterFailingDelegateCall() {
        // given
        final TypeName booleanType = TypeName.get(boolean.class);
        final AtomicInteger constructions = new AtomicInteger();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (MockedConstruction<FrameworkTypeLocatorR4> locators = mockConstruction(FrameworkTypeLocatorR4.class, (mockLocator, constructionContext) -> {
            if (constructions.incrementAndGet() == 1) {
                // first created locator fails ...
                when(mockLocator.getPropertyType()).thenThrow(new IllegalStateException("first call fails"));
            } else {
                // ... every following one succeeds
                when(mockLocator.getPropertyType()).thenReturn(booleanType);
            }
        })) {
            // when
            assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getPropertyType);
            final TypeName recovered = selector.getPropertyType();
            // then
            assertThat(recovered).isSameAs(booleanType);
            assertThat(locators.constructed()).isNotEmpty();
        }
    }

    /**
     * Edge case: a missing context provider must surface as a {@link NullPointerException} instead
     * of silently returning a wrong type.
     */
    @Test
    void test_getPropertyType_missingContextProviderThrowsNullPointerException() {
        // given - a selector without any context provider
        // when / then - the failure occurs while resolving the FHIR version
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> {
            final LocatorSelector brokenSelector = new LocatorSelector(null);
            brokenSelector.getPropertyType();
        });
    }
}
