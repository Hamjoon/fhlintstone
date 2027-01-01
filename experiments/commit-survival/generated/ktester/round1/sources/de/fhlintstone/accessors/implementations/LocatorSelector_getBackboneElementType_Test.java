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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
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
import com.palantir.javapoet.ClassName;
import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import static org.assertj.core.api.Assertions.catchThrowable;
import java.lang.reflect.Field;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import com.google.common.base.Suppliers;
import com.palantir.javapoet.TypeName;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_getBackboneElementType_Test {

    /**
     * Package of the release dependent HAPI FHIR model classes.
     */
    private static final String R4_MODEL_PACKAGE = "org.hl7.fhir.r4.model";

    @Mock
    private IContextProvider contextProvider;

    private LocatorSelector selector;

    /**
     * Simple name of the backbone element class inside {@link #R4_MODEL_PACKAGE}.
     */
    private static final String BACKBONE_ELEMENT_SIMPLE_NAME = "BackboneElement";

    /**
     * Domain specific runtime exception proving that no exception translation occurs.
     */
    private static final class ContextNotAvailableException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        private ContextNotAvailableException(final String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a locator selector that defers to the release dependent implementation
        selector = new LocatorSelector(contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        selector = null;
    }

    /**
     * The backbone element type reported by the release R4 locator.
     */
    private static ClassName expectedR4BackboneElementType() {
        return ClassName.get(R4_MODEL_PACKAGE, BACKBONE_ELEMENT_SIMPLE_NAME);
    }

    /**
     * All FHIR releases that currently fall into the {@code default} branch of the switch.
     */
    static Stream<FhirVersionEnum> unsupportedFhirVersions() {
        return Stream.of(FhirVersionEnum.R4B, FhirVersionEnum.R5, FhirVersionEnum.DSTU3, FhirVersionEnum.DSTU2);
    }

    /**
     * White box helper: replaces the memoized release dependent locator of the selector under
     * test with a given stub. This is the only way to observe the delegation contract of
     * {@code getBackboneElementType()} because the concrete locator is created internally.
     *
     * @param target   the selector under test
     * @param delegate the locator that shall be used instead of the release dependent one
     * @throws ReflectiveOperationException if the internal supplier field cannot be replaced
     */
    private static void installStubDelegate(final LocatorSelector target, final IFrameworkTypeLocator delegate) throws ReflectiveOperationException {
        final Field supplierField = LocatorSelector.class.getDeclaredField("locatorSupplier");
        supplierField.setAccessible(true);
        supplierField.set(target, Suppliers.ofInstance(delegate));
    }

    @Test
    void test_R4() {
        // GIVEN
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN
        final var result = selector.getBackboneElementType();
        // THEN
        assertThat(result).isEqualTo(ClassName.get(R4_MODEL_PACKAGE, "BackboneElement"));
    }

    @Test
    @Disabled("Release not yet supported, see #15")
    void test_R4B() {
        // TODO #15 provide type locator for release R4B
        // GIVEN
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4B));
        // WHEN
        final var result = selector.getBackboneElementType();
        // THEN
        assertThat(result).isEqualTo(ClassName.get("org.hl7.fhir.r4b.model", "BackboneElement"));
    }

    @Test
    @Disabled("Release not yet supported, see #15")
    void test_R5() {
        // TODO #15 provide type locator for release R5
        // GIVEN
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        // WHEN
        final var result = selector.getBackboneElementType();
        // THEN
        assertThat(result).isEqualTo(ClassName.get("org.hl7.fhir.r5.model", "BackboneElement"));
    }

    @Test
    void test_DelegateIsCreatedLazily() {
        // GIVEN: no FHIR version has been requested during construction
        verifyNoInteractions(contextProvider);
        // WHEN
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final var firstResult = selector.getBackboneElementType();
        final var secondResult = selector.getBackboneElementType();
        // THEN: the release dependent locator is resolved (and cached) only once
        assertThat(firstResult).isEqualTo(secondResult);
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    void test_UninitializedContext() {
        // GIVEN
        when(contextProvider.getFhirVersion()).thenThrow(IllegalStateException.class);
        // WHEN / THEN
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getBackboneElementType);
    }

    @Test
    void test_UnsupportedVersion() {
        // GIVEN
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // WHEN / THEN
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getBackboneElementType);
    }

    @Test
    void test_MissingFhirVersion() {
        // GIVEN: no FHIR version can be determined
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // WHEN / THEN: Optional.orElseThrow() fails fast - no locator is instantiated and no
        // UnsupportedFHIRVersionException is raised
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(selector::getBackboneElementType);
    }

    @Test
    void test_UsesInjectedContextProvider() {
        // GIVEN: an independent mock provider that reports release R4
        final var otherContextProvider = mock(IContextProvider.class);
        when(otherContextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final var otherSelector = new LocatorSelector(otherContextProvider);
        // WHEN
        final var result = otherSelector.getBackboneElementType();
        // THEN
        assertThat(result).isEqualTo(ClassName.get(R4_MODEL_PACKAGE, "BackboneElement"));
        verify(otherContextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("R4: the backbone element type is resolved without error and is not null")
    void test_R4_ResolvesNonNullBackboneElementType() {
        // GIVEN: the context provider reports release R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN
        final TypeName result = selector.getBackboneElementType();
        // THEN: the memoized supplier has been resolved, FrameworkTypeLocatorR4 has been
        // instantiated and its backbone element type has been forwarded unchanged
        assertThat(result).isNotNull();
        assertThat(result).isInstanceOf(TypeName.class);
        assertThat(result).isEqualTo(expectedR4BackboneElementType());
    }

    @Test
    @DisplayName("R4: repeated calls reuse the memoized locator (evaluated only once)")
    void test_R4_RepeatedCallsReuseMemoizedLocator() {
        // GIVEN
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN: the focal method is invoked twice
        final var firstResult = selector.getBackboneElementType();
        final var secondResult = selector.getBackboneElementType();
        // THEN: both calls deliver the very same type ...
        assertThat(firstResult).isEqualTo(secondResult);
        // ... and the release dependent locator has been created only once (Suppliers.memoize),
        // which is observable by the single FHIR version lookup
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("R4: the injected context provider drives the release decision")
    void test_R4_UsesTheInjectedContextProvider() {
        // GIVEN: the selector under test owns the mocked context provider
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN
        final var result = selector.getBackboneElementType();
        // THEN: exactly this provider instance has been consulted (and handed over to the
        // release dependent locator) - the resulting type stems from the R4 model package
        assertThat(result).isEqualTo(expectedR4BackboneElementType());
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @ParameterizedTest(name = "Unsupported release {0} leads to UnsupportedFHIRVersionException")
    @MethodSource("unsupportedFhirVersions")
    @DisplayName("Unsupported FHIR releases hit the default branch of the switch")
    void test_UnsupportedFhirVersions(final FhirVersionEnum fhirVersion) {
        // GIVEN: a release that is not yet implemented (see TODO #15)
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(fhirVersion));
        // WHEN / THEN: the default branch throws instead of instantiating a locator
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getBackboneElementType);
    }

    @Test
    @DisplayName("A null Optional from the context provider surfaces as NullPointerException")
    void test_NullOptionalFromContextProvider() {
        // GIVEN: the context provider violates its contract and returns null
        when(contextProvider.getFhirVersion()).thenReturn(null);
        // WHEN / THEN: the unguarded dereference propagates as documented current behaviour
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(selector::getBackboneElementType);
    }

    @Test
    @DisplayName("A failed resolution is not cached - the next call re-evaluates the supplier")
    void test_FailedResolutionIsEvaluatedAgain() {
        // GIVEN: the first lookup reports an unsupported release, the second one reports R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5)).thenReturn(Optional.of(FhirVersionEnum.R4));
        // WHEN: the first call fails ...
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(selector::getBackboneElementType);
        // ... and a subsequent call resolves the R4 locator successfully
        final var result = selector.getBackboneElementType();
        // THEN: the failure was not memoized, therefore the supplier ran a second time
        assertThat(result).isEqualTo(expectedR4BackboneElementType());
        verify(contextProvider, times(2)).getFhirVersion();
    }

    @Test
    void test_ResolutionIsLazy() {
        // GIVEN: merely constructing the selector must not touch the context provider
        verifyNoInteractions(contextProvider);
        // WHEN: the release dependent locator is requested for the first time
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final var result = selector.getBackboneElementType();
        // THEN: exactly one resolution took place and the R4 type is delivered
        assertThat(result).isEqualTo(expectedR4BackboneElementType());
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("Every invocation delegates to the single resolved locator instance")
    void test_DelegatesOnEveryInvocation() throws ReflectiveOperationException {
        // GIVEN: a stubbed release independent locator installed as the (memoized) delegate
        final IFrameworkTypeLocator delegate = mock(IFrameworkTypeLocator.class);
        final TypeName expected = expectedR4BackboneElementType();
        when(delegate.getBackboneElementType()).thenReturn(expected);
        installStubDelegate(selector, delegate);
        // WHEN: the focal method is invoked three times
        final var first = selector.getBackboneElementType();
        final var second = selector.getBackboneElementType();
        final var third = selector.getBackboneElementType();
        // THEN: the delegate is asked on every call and always delivers the same instance ...
        assertThat(first).isSameAs(expected);
        assertThat(second).isSameAs(first);
        assertThat(third).isSameAs(first);
        verify(delegate, times(3)).getBackboneElementType();
        // ... while the release decision itself is never re-taken
        verifyNoInteractions(contextProvider);
    }

    @Test
    @DisplayName("A null result of the delegate is passed through unchanged")
    void test_NullDelegateResultIsPassedThrough() throws ReflectiveOperationException {
        // GIVEN: a delegate that does not report any backbone element type
        final IFrameworkTypeLocator delegate = mock(IFrameworkTypeLocator.class);
        when(delegate.getBackboneElementType()).thenReturn(null);
        installStubDelegate(selector, delegate);
        // WHEN / THEN: the focal method performs no null checking, hence null is returned as is
        assertThat(selector.getBackboneElementType()).isNull();
        verify(delegate, times(1)).getBackboneElementType();
    }

    @Test
    @DisplayName("A missing context provider surfaces as NullPointerException")
    void test_NullContextProvider() {
        // GIVEN: a selector that has been created without any context provider
        // WHEN: the release dependent locator shall be resolved
        final Throwable thrown = catchThrowable(() -> new LocatorSelector(null).getBackboneElementType());
        // THEN: the unguarded dereference raises a NullPointerException ...
        assertThat(thrown).isInstanceOf(NullPointerException.class);
        // ... and it is never translated into an UnsupportedFHIRVersionException
        assertThat(thrown).isNotInstanceOf(UnsupportedFHIRVersionException.class);
        verifyNoInteractions(contextProvider);
    }

    @Test
    @DisplayName("An IllegalStateException of the context lookup is propagated untouched")
    void test_IllegalStateExceptionIsPropagatedUntouched() {
        // GIVEN: the context lookup fails with a dedicated instance
        final IllegalStateException failure = new IllegalStateException("context not initialized");
        when(contextProvider.getFhirVersion()).thenThrow(failure);
        // WHEN / THEN: the very same exception instance leaves the focal method
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(selector::getBackboneElementType).isSameAs(failure).withMessage("context not initialized");
    }

//     @Test
//     @DisplayName("A domain specific runtime exception is rethrown without wrapping")
//     void test_DomainSpecificRuntimeExceptionIsPropagatedUntouched() {
//         // GIVEN: a domain specific failure of the context lookup
//         final ContextNotAvailableException failure = new ContextNotAvailableException("no FHIR context available");
//         when(contextProvider.getFhirVersion()).thenThrow(failure);
//         // WHEN / THEN: the memoized supplier neither swallows nor wraps the exception
//         assertThatExceptionOfType(ContextNotAvailableException.class).isThrownBy(selector::getBackboneElementType).isSameAs(failure).withMessage("no FHIR context available");
//         assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isNotInstanceOf(Exception.class.getClass() == null ? Class.forName("") : Class.forName("java.lang.Throwable"));
//     }
}