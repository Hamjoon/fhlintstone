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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableCollection;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InOrder;
import org.mockito.MockedConstruction;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_determineModelTypes_Test {

    /**
     * Dependency of the class under test: provides the FHIR version / context.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * Argument of the focal method.
     */
    @Mock
    private IElementDefinitionAccessor element;

    /**
     * The instance under test.
     */
    private LocatorSelector selector;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor only stores the context provider; the release-dependent locator is
        // resolved lazily on the first invocation of a delegated method. Hence the selector can
        // safely be created before the stubbing of the individual test cases.
        selector = new LocatorSelector(contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test, all collaborators are managed by
        // the Mockito extension and are re-created for the next test case automatically.
        selector = null;
    }

    /**
     * Stubs the context provider to report the given FHIR version.
     */
    private void givenFhirVersion(final FhirVersionEnum fhirVersion) {
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(fhirVersion));
    }

    /**
     * Creates an opaque placeholder for a mapped model type.
     */
    private static IMappedType mappedType() {
        return mock(IMappedType.class);
    }

    /**
     * Builds an immutable collection holding the given mapped types in the given order. Duplicates
     * and iteration order are preserved; calling this method without arguments yields an empty -
     * but never {@code null} - collection.
     */
//     private static ImmutableCollection<IMappedType> mappedTypes(final IMappedType... types) {
//         final ImmutableCollection.Builder<IMappedType> builder = ImmutableCollection.builder();
//         for (final IMappedType type : types) {
//             builder.add(type);
//         }
//         return builder.build();
//     }

    @Test
    void test_determineModelTypes_doesNotResolveLocatorBeforeFirstInvocation() {
        // given: a selector with a mocked context provider, no FHIR version configured yet
        // when: nothing is called on the selector
        // then: the release-dependent locator has not been resolved
        verify(contextProvider, never()).getFhirVersion();
    }

    @Test
    void test_determineModelTypes_withSupportedReleaseR4() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final ImmutableCollection<IMappedType> expected = mappedTypes(mappedType());
        final List<List<?>> constructorArguments = new ArrayList<>();
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> {
            constructorArguments.add(context.arguments());
            when(locator.determineModelTypes(element)).thenReturn(expected);
        })) {
            // when
            final ImmutableCollection<IMappedType> mappedTypesResult = selector.determineModelTypes(element);
            // then: the delegate's result is returned verbatim
            assertThat(mappedTypesResult).isSameAs(expected);
            // then: exactly one R4 locator has been built with the injected context provider
            assertThat(constructorArguments).hasSize(1);
            assertThat(constructorArguments.get(0)).isEqualTo(List.of(contextProvider));
            verify(contextProvider).getFhirVersion();
            verify(construction.constructed().get(0)).determineModelTypes(same(element));
        }
    }

    @Test
    void test_determineModelTypes_withUnsupportedFhirVersion() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.determineModelTypes(element));
    }

    @Test
    void test_determineModelTypes_withoutConfiguredFhirVersion() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // when / then
            assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.determineModelTypes(element));
            assertThat(construction.constructed()).isEmpty();
        }
    }

    @Test
    void test_determineModelTypes_withUninitializedContext() {
        // given
        final IllegalStateException infrastructureFailure = new IllegalStateException("context not ready");
        when(contextProvider.getFhirVersion()).thenThrow(infrastructureFailure);
        // when
        final Throwable thrown = catchThrowable(() -> selector.determineModelTypes(element));
        // then
        assertThat(thrown).isInstanceOf(IllegalStateException.class);
        assertSame(infrastructureFailure, thrown);
    }

    /**
     * Scenario: the R4 locator finds no mapped types for the given element.
     * Expected: an empty - but never {@code null} - {@link ImmutableCollection} is propagated, no
     * {@link NullPointerException} occurs.
     */
    @Test
    void test_determineModelTypes_propagatesEmptyResultOfTheDelegate() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenReturn(mappedTypes()))) {
            // when
            final ImmutableCollection<IMappedType> mappedTypesResult = selector.determineModelTypes(element);
            // then
            assertThat(mappedTypesResult).isNotNull().isEmpty();
        }
    }

    /**
     * Scenario: {@code null} is passed as element.
     * Expected: the selector performs no additional validation, the {@code null} reference is
     * handed over to the delegate by reference.
     */
    @Test
    void test_determineModelTypes_forwardsNullElementWithoutAddingValidation() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(isNull())).thenReturn(mappedTypes()))) {
            // when
            final ImmutableCollection<IMappedType> mappedTypesResult = selector.determineModelTypes(null);
            // then
            assertThat(mappedTypesResult).isNotNull();
            verify(construction.constructed().get(0)).determineModelTypes(isNull());
        }
    }

    /**
     * Scenario: every FHIR version except R4 (DSTU1, DSTU2, DSTU2_HL7ORG, DSTU3, R4B, R5, ...).
     * Expected: all of them fall into the {@code default} branch and are rejected with an
     * {@link UnsupportedFHIRVersionException}; no locator is instantiated at all.
     */
    @ParameterizedTest(name = "FHIR version {0} is rejected by the default branch of the switch")
    @EnumSource(value = FhirVersionEnum.class, mode = EnumSource.Mode.EXCLUDE, names = { "R4" })
    void test_determineModelTypes_rejectsEveryFhirVersionExceptR4(final FhirVersionEnum fhirVersion) {
        // given
        givenFhirVersion(fhirVersion);
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // when / then
            assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.determineModelTypes(element));
            // then: the failure happens before any locator could be created
            assertThat(construction.constructed()).isEmpty();
        }
    }

    /**
     * Scenario: unsupported version combined with a {@code null} element.
     * Expected: the version resolution happens strictly before the element is used, therefore the
     * deterministic version failure - and not a {@link NullPointerException} - is reported.
     */
    @Test
    void test_determineModelTypes_reportsUnsupportedVersionRegardlessOfTheElement() {
        // given
        givenFhirVersion(FhirVersionEnum.R5);
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.determineModelTypes(null));
    }

    /**
     * Scenario: exception hierarchy contract.
     * Expected: {@link UnsupportedFHIRVersionException} is unchecked, because it is thrown from
     * inside a {@link com.google.common.base.Supplier} lambda although the focal method only
     * declares {@link TypeLocatorException}.
     */
    @Test
    void test_unsupportedFhirVersionExceptionIsAnUncheckedThrowable() {
        assertThat(RuntimeException.class.isAssignableFrom(UnsupportedFHIRVersionException.class)).isTrue();
    }

    /**
     * Scenario: the context provider violates its contract and returns {@code null} instead of an
     * {@link Optional}.
     * Expected: a {@link NullPointerException} is raised while evaluating the guard clause; no
     * graceful handling is promised.
     */
    @Test
    void test_determineModelTypes_failsWhenContextProviderReturnsNullInsteadOfOptional() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(null);
        // when / then
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> selector.determineModelTypes(element));
    }

    /**
     * Scenario: JVM level {@link Error} raised by the context provider.
     * Expected: the error propagates unchanged, no locator is built and no domain exception is
     * synthesized.
     */
    @Test
    void test_determineModelTypes_propagatesJvmLevelErrorsOfTheContextProvider() {
        // given
        final OutOfMemoryError jvmFailure = new OutOfMemoryError("Metaspace");
        when(contextProvider.getFhirVersion()).thenThrow(jvmFailure);
        // when
        final Throwable thrown = catchThrowable(() -> selector.determineModelTypes(element));
        // then
        assertSame(jvmFailure, thrown);
    }

    /**
     * Scenario: dependency injection did not deliver a context provider at all.
     * Expected: a {@link NullPointerException} is raised while evaluating
     * {@code getContextProvider().getFhirVersion()}; no locator is created (there is no null-guard).
     */
    @Test
    void test_determineModelTypes_failsWhenNoContextProviderWasInjected() {
        // when / then (construction is part of the callable to be robust against validating ctors)
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> {
            final LocatorSelector selectorWithoutContext = new LocatorSelector(null);
            selectorWithoutContext.determineModelTypes(element);
        });
    }

    /**
     * Scenario: three invocations with three different elements against a warm R4 context.
     * Expected: the FHIR version is looked up exactly once, exactly one locator is constructed and
     * reused, while every invocation still delegates to that single instance.
     */
    @Test
    void test_determineModelTypes_resolvesAndCachesTheLocatorExactlyOnce() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final IElementDefinitionAccessor elementA = mock(IElementDefinitionAccessor.class);
        final IElementDefinitionAccessor elementB = mock(IElementDefinitionAccessor.class);
        final ImmutableCollection<IMappedType> resultA = mappedTypes(mappedType());
        final ImmutableCollection<IMappedType> resultB = mappedTypes(mappedType());
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> {
            when(locator.determineModelTypes(elementA)).thenReturn(resultA);
            when(locator.determineModelTypes(elementB)).thenReturn(resultB);
        })) {
            // when
            final ImmutableCollection<IMappedType> first = selector.determineModelTypes(elementA);
            final ImmutableCollection<IMappedType> second = selector.determineModelTypes(elementB);
            final ImmutableCollection<IMappedType> third = selector.determineModelTypes(elementA);
            // then
            assertThat(first).isSameAs(resultA);
            assertThat(second).isSameAs(resultB);
            assertThat(third).isSameAs(resultA);
            assertThat(construction.constructed()).hasSize(1);
            verify(contextProvider, times(1)).getFhirVersion();
            final IFrameworkTypeLocator locator = construction.constructed().get(0);
            verify(locator, times(2)).determineModelTypes(same(elementA));
            verify(locator, times(1)).determineModelTypes(same(elementB));
        }
    }

    /**
     * Scenario: the context provider would report an unsupported version on a second lookup.
     * Expected: the memoization freezes the resolved locator, therefore later context changes
     * cannot alter the outcome of the focal method.
     */
    @Test
    void test_determineModelTypes_freezesTheResolvedLocatorAgainstLaterContextChanges() throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4)).thenReturn(Optional.of(FhirVersionEnum.R5));
        final ImmutableCollection<IMappedType> expected = mappedTypes(mappedType());
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenReturn(expected))) {
            // when / then
            assertThat(selector.determineModelTypes(element)).isSameAs(expected);
            assertThat(selector.determineModelTypes(element)).isSameAs(expected);
            verify(contextProvider, times(1)).getFhirVersion();
            assertThat(construction.constructed()).hasSize(1);
        }
    }

    /**
     * Scenario: the first lookup reports an unsupported version (R5), afterwards the context is
     * repaired to R4.
     * Expected: the first invocation fails, the second one succeeds - a failed load is not cached,
     * so the selector is not poisoned permanently.
     */
    @Test
    void test_determineModelTypes_retriesInitializationAfterUnsupportedVersionFailure() throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5)).thenReturn(Optional.of(FhirVersionEnum.R4));
        final ImmutableCollection<IMappedType> expected = mappedTypes(mappedType());
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenReturn(expected))) {
            // when / then: the cold call fails ...
            assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.determineModelTypes(element));
            assertThat(construction.constructed()).isEmpty();
            // ... and the repaired call succeeds
            assertThat(selector.determineModelTypes(element)).isSameAs(expected);
            assertThat(construction.constructed()).hasSize(1);
            verify(contextProvider, times(2)).getFhirVersion();
        }
    }

    /**
     * Scenario: the first lookup delivers no version at all, later lookups deliver R4.
     * Expected: {@link NoSuchElementException} on the first call, normal delegation afterwards.
     */
    @Test
    void test_determineModelTypes_retriesInitializationAfterMissingVersion() throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final ImmutableCollection<IMappedType> expected = mappedTypes(mappedType());
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenReturn(expected))) {
            // when / then
            assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.determineModelTypes(element));
            assertThat(selector.determineModelTypes(element)).isSameAs(expected);
            verify(contextProvider, times(2)).getFhirVersion();
            assertThat(construction.constructed()).hasSize(1);
        }
    }

    /**
     * Scenario: a transient infrastructure hiccup of the context provider followed by a healthy
     * state.
     * Expected: the transient exception does not corrupt the memoized state, the second invocation
     * succeeds.
     */
    @Test
    void test_determineModelTypes_retriesInitializationAfterTransientInfrastructureFailure() throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("context not ready")).thenReturn(Optional.of(FhirVersionEnum.R4));
        final ImmutableCollection<IMappedType> expected = mappedTypes(mappedType());
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenReturn(expected))) {
            // when / then
            assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> selector.determineModelTypes(element));
            assertThat(selector.determineModelTypes(element)).isSameAs(expected);
            verify(contextProvider, times(2)).getFhirVersion();
            assertThat(construction.constructed()).hasSize(1);
        }
    }

    /**
     * Scenario: the delegate cannot resolve the model types and raises its declared checked
     * exception.
     * Expected: the very same exception instance is propagated - no wrapping, no swallowing.
     */
    @Test
    void test_determineModelTypes_propagatesTypeLocatorExceptionOfTheDelegate() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final TypeLocatorException delegateFailure = mock(TypeLocatorException.class);
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenThrow(delegateFailure))) {
            // when
            final Throwable thrown = catchThrowable(() -> selector.determineModelTypes(element));
            // then
            assertThat(thrown).isInstanceOf(TypeLocatorException.class);
            assertSame(delegateFailure, thrown);
        }
    }

    /**
     * Scenario: the delegate fails unexpectedly with an unchecked exception.
     * Expected: the runtime failure bubbles up untouched and is not converted into an
     * {@link UnsupportedFHIRVersionException}.
     */
    @Test
    void test_determineModelTypes_propagatesRuntimeFailureOfTheDelegate() {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final RuntimeException delegateFailure = new IllegalStateException("cannot resolve model types");
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenThrow(delegateFailure))) {
            // when
            final Throwable thrown = catchThrowable(() -> selector.determineModelTypes(element));
            // then
            assertSame(delegateFailure, thrown);
        }
    }

    /**
     * Scenario: the delegate raises a catastrophic {@link StackOverflowError}.
     * Expected: the error is propagated untouched and - in contrast to initialization failures -
     * the locator stays memoized, so a subsequent invocation reuses the very same instance.
     */
    @Test
    void test_determineModelTypes_propagatesErrorOfTheDelegateAndKeepsTheMemoizedLocator() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final StackOverflowError catastrophic = new StackOverflowError();
        final ImmutableCollection<IMappedType> expected = mappedTypes(mappedType());
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenThrow(catastrophic).thenReturn(expected))) {
            // when / then: the error escapes
            assertSame(catastrophic, catchThrowable(() -> selector.determineModelTypes(element)));
            // ... and the locator is still cached
            assertThat(selector.determineModelTypes(element)).isSameAs(expected);
            verify(contextProvider, times(1)).getFhirVersion();
            assertThat(construction.constructed()).hasSize(1);
        }
    }

    /**
     * Scenario: the delegate returns a non-empty collection holding duplicates.
     * Expected: the very same instance is returned (identity equality), size, iteration order and
     * duplicates are preserved - no copying, filtering, sorting or re-wrapping.
     */
    @Test
    void test_determineModelTypes_returnsTheVerySameCollectionInstanceProducedByTheDelegate() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final IMappedType first = mappedType();
        final IMappedType second = mappedType();
        final ImmutableCollection<IMappedType> expected = mappedTypes(first, second, first);
        try (MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenReturn(expected))) {
            // when
            final ImmutableCollection<IMappedType> result = selector.determineModelTypes(element);
            // then
            assertSame(expected, result);
            assertThat(result).containsExactly(first, second, first);
        }
    }

    /**
     * Scenario: the same element is passed twice in a row.
     * Expected: only the locator is memoized - the per-element resolution always runs, therefore
     * the delegate is invoked twice with the identical argument reference.
     */
    @Test
    void test_determineModelTypes_doesNotCacheResultsOnSelectorLevel() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final ImmutableCollection<IMappedType> expected = mappedTypes(mappedType());
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenReturn(expected))) {
            // when
            final ImmutableCollection<IMappedType> first = selector.determineModelTypes(element);
            final ImmutableCollection<IMappedType> second = selector.determineModelTypes(element);
            // then
            assertThat(first).isEqualTo(second);
            verify(construction.constructed().get(0), times(2)).determineModelTypes(same(element));
        }
    }

    /**
     * Scenario: the single argument overload is invoked although a two-argument overload exists.
     * Expected: only {@code determineModelTypes(element)} of the delegate is called, the overload
     * with the preferred type mapper is never touched.
     */
    @Test
    void test_determineModelTypes_delegatesToTheSingleArgumentOverloadOnly() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final ImmutableCollection<IMappedType> expected = mappedTypes(mappedType());
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenReturn(expected))) {
            // when
            selector.determineModelTypes(element);
            // then
            final IFrameworkTypeLocator locator = construction.constructed().get(0);
            verify(locator).determineModelTypes(same(element));
            verify(locator, never()).determineModelTypes(any(IElementDefinitionAccessor.class), any());
        }
    }

    /**
     * Scenario: a plain mock is passed as element.
     * Expected: the selector performs no pre-inspection/validation/reflection on the argument, the
     * mock is handed over by reference and no interaction with it happens inside the selector.
     */
    @Test
    void test_determineModelTypes_treatsTheElementAsAnOpaqueToken() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final ImmutableCollection<IMappedType> expected = mappedTypes(mappedType());
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenReturn(expected))) {
            // when
            final ImmutableCollection<IMappedType> result = selector.determineModelTypes(element);
            // then
            assertThat(result).isSameAs(expected);
            verify(construction.constructed().get(0)).determineModelTypes(same(element));
            verifyNoInteractions(element);
        }
    }

    /**
     * Scenario: cold call (nothing resolved yet).
     * Expected: the FHIR version is resolved before the delegate is asked for model types - a
     * future refactor must not resolve model types with an unresolved/unversioned context.
     */
    @Test
    void test_determineModelTypes_resolvesTheVersionBeforeDelegating() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final ImmutableCollection<IMappedType> expected = mappedTypes(mappedType());
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenReturn(expected))) {
            // when
            selector.determineModelTypes(element);
            // then
            final IFrameworkTypeLocator locator = construction.constructed().get(0);
            final InOrder inOrder = inOrder(contextProvider, locator);
            inOrder.verify(contextProvider).getFhirVersion();
            inOrder.verify(locator).determineModelTypes(element);
            inOrder.verifyNoMoreInteractions();
        }
    }

    /**
     * Scenario: two independently constructed selectors sharing one context provider.
     * Expected: each selector builds its own locator (no static/shared locator cache) and both
     * return equivalent results.
     */
    @Test
    void test_determineModelTypes_memoizesTheLocatorPerSelectorInstance() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final LocatorSelector anotherSelector = new LocatorSelector(contextProvider);
        final ImmutableCollection<IMappedType> expected = mappedTypes(mappedType());
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenReturn(expected))) {
            // when
            final ImmutableCollection<IMappedType> first = selector.determineModelTypes(element);
            final ImmutableCollection<IMappedType> second = anotherSelector.determineModelTypes(element);
            // then
            assertThat(first).isSameAs(expected);
            assertThat(second).isSameAs(expected);
            assertThat(construction.constructed()).hasSize(2);
            assertThat(construction.constructed().get(0)).isNotSameAs(construction.constructed().get(1));
            verify(contextProvider, times(2)).getFhirVersion();
        }
    }

    /**
     * Scenario: selector A runs against R4, selector B against an unsupported version.
     * Expected: the failure state is confined to the failing instance and does not influence the
     * healthy one.
     */
    @Test
    void test_determineModelTypes_confinesUnsupportedVersionFailureToTheFailingInstance() throws Exception {
        // given
        final IContextProvider failingContext = mock(IContextProvider.class);
        when(failingContext.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        givenFhirVersion(FhirVersionEnum.R4);
        final LocatorSelector failingSelector = new LocatorSelector(failingContext);
        final ImmutableCollection<IMappedType> expected = mappedTypes(mappedType());
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenReturn(expected))) {
            // when / then: the failing instance rejects the call ...
            assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> failingSelector.determineModelTypes(element));
            // ... while the healthy instance keeps working
            assertThat(selector.determineModelTypes(element)).isSameAs(expected);
            assertThat(construction.constructed()).hasSize(1);
        }
    }

    /**
     * Scenario: the delegate calls back into the selector while the outer call is being served.
     * Expected: because initialization has already completed, the nested invocation is served from
     * the cached locator without recursion and both results are delivered correctly.
     */
    @Test
    void test_determineModelTypes_servesNestedInvocationsFromTheCachedLocator() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final IElementDefinitionAccessor nestedElement = mock(IElementDefinitionAccessor.class);
        final ImmutableCollection<IMappedType> outerResult = mappedTypes(mappedType());
        final ImmutableCollection<IMappedType> nestedResult = mappedTypes(mappedType());
        final AtomicReference<ImmutableCollection<IMappedType>> nestedCallResult = new AtomicReference<>();
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> {
            when(locator.determineModelTypes(nestedElement)).thenReturn(nestedResult);
            when(locator.determineModelTypes(element)).thenAnswer(invocation -> {
                nestedCallResult.set(selector.determineModelTypes(nestedElement));
                return outerResult;
            });
        })) {
            // when
            final ImmutableCollection<IMappedType> result = selector.determineModelTypes(element);
            // then
            assertThat(result).isSameAs(outerResult);
            assertThat(nestedCallResult.get()).isSameAs(nestedResult);
            verify(contextProvider, times(1)).getFhirVersion();
            assertThat(construction.constructed()).hasSize(1);
        }
    }

    /**
     * Scenario: ten parallel callers hit a cold selector.
     * Expected: {@code Suppliers.memoize} serializes initialization, therefore exactly one locator
     * is constructed, the version is looked up once and every participant receives the very same
     * non-null result without any exception.
     */
    @Test
    void test_determineModelTypes_initializesTheLocatorExactlyOnceUnderConcurrentAccess() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final ImmutableCollection<IMappedType> expected = mappedTypes(mappedType());
        final int participatingThreads = 10;
        try (MockedConstruction<FrameworkTypeLocatorR4> construction = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineModelTypes(element)).thenReturn(expected))) {
            final ExecutorService executor = Executors.newFixedThreadPool(participatingThreads);
            final List<Future<ImmutableCollection<IMappedType>>> futures = new ArrayList<>();
            try {
                // when
                for (int i = 0; i < participatingThreads; i++) {
                    futures.add(executor.submit(() -> selector.determineModelTypes(element)));
                }
                for (final Future<ImmutableCollection<IMappedType>> future : futures) {
                    assertThat(future.get(10, TimeUnit.SECONDS)).isSameAs(expected);
                }
            } finally {
                executor.shutdownNow();
            }
            // then
            assertThat(construction.constructed()).hasSize(1);
            verify(contextProvider, times(1)).getFhirVersion();
        }
    }
}