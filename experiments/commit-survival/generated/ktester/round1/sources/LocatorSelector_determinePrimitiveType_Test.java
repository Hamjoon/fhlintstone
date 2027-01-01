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
import static org.mockito.Mockito.never;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import com.google.common.base.Suppliers;
import com.palantir.javapoet.ParameterizedTypeName;
import java.lang.reflect.Field;
import java.util.Date;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_determinePrimitiveType_Test {

    /**
     * Mock of the only external dependency of the class under test.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * The object under test.
     */
    private LocatorSelector selector;

    /**
     * A framework type that is used as argument for the focal method.
     */
    private TypeName frameworkType;

    @BeforeEach
    void setupBeforeEach() {
        // given: a fresh instance of the class under test with a mocked context provider
        this.selector = new LocatorSelector(this.contextProvider);
        this.frameworkType = ClassName.get(org.hl7.fhir.r4.model.StringType.class);
    }

    @AfterEach
    void teardownAfterEach() {
        this.selector = null;
        this.frameworkType = null;
    }

    /**
     * Supplies the framework types used by {@link #test_DeterminePrimitiveType_ForwardsArgumentAndReturnsDelegateResult(TypeName, boolean)}
     * together with the expectation whether the delegate reports a primitive mapping.
     */
    static Stream<Arguments> delegatedFrameworkTypes() {
        return Stream.of(// well known primitive wrapper types -> mapped by the delegate
        Arguments.of(TypeName.get(String.class), true), Arguments.of(TypeName.get(Integer.class), true), // a complex / non primitive type -> no mapping
        Arguments.of(TypeName.get(Date.class), false), // a composite (parameterized) type name -> tolerated, no mapping
        Arguments.of(ParameterizedTypeName.get(List.class, String.class), false));
    }

    /**
     * Replaces the (private, final) memoizing supplier of the given selector with a fixed instance, so that
     * the delegation behaviour can be asserted without touching the real release dependent locator.
     */
    private IFrameworkTypeLocator installStubLocator() throws ReflectiveOperationException {
        final IFrameworkTypeLocator stub = mock(IFrameworkTypeLocator.class);
        replaceLocatorSupplier(this.selector, Suppliers.ofInstance(stub));
        return stub;
    }

    /**
     * Writes the given supplier into the private field {@code locatorSupplier} of the object under test.
     */
    private static void replaceLocatorSupplier(LocatorSelector target, com.google.common.base.Supplier<IFrameworkTypeLocator> replacement) throws ReflectiveOperationException {
        final Field field = LocatorSelector.class.getDeclaredField("locatorSupplier");
        field.setAccessible(true);
        // non-static final fields are writable after setAccessible(true)
        field.set(target, replacement);
    }

    /**
     * Sets the injected {@link IContextProvider} of the object under test to {@code null}.
     *
     * @return {@code true} if such a field has been found and cleared
     */
    private static boolean nullifyInjectedContextProvider(LocatorSelector target) throws ReflectiveOperationException {
        for (final Field field : LocatorSelector.class.getDeclaredFields()) {
            if (IContextProvider.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                field.set(target, null);
                return true;
            }
        }
        return false;
    }

    /**
     * Resolves an {@link FhirVersionEnum} constant by name, returning {@code null} if it does not exist.
     */
    private static FhirVersionEnum lookupFhirVersion(String name) {
        try {
            return FhirVersionEnum.valueOf(name);
        } catch (IllegalArgumentException notPresent) {
            return null;
        }
    }

    @Test
    void test_DeterminePrimitiveType_R4() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final Optional<TypeName> result = this.selector.determinePrimitiveType(this.frameworkType);
        // then
        assertThat(result).isNotNull();
    }

    @Test
    void test_DeterminePrimitiveType_IsConsistentForrepeatedInvocations() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final Optional<TypeName> first = this.selector.determinePrimitiveType(this.frameworkType);
        final Optional<TypeName> second = this.selector.determinePrimitiveType(this.frameworkType);
        // then
        assertThat(first).isEqualTo(second);
    }

    @Test
    void test_DeterminePrimitiveType_ResolvesDelegateLazilyAndCachesIt() {
        // given / then: no resolution takes place before the first invocation
        verify(this.contextProvider, never()).getFhirVersion();
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when: first invocation triggers the (memoized) creation of the delegate
        this.selector.determinePrimitiveType(this.frameworkType);
        verify(this.contextProvider, times(1)).getFhirVersion();
        // when: further invocations reuse the cached delegate
        this.selector.determinePrimitiveType(this.frameworkType);
        verify(this.contextProvider, times(1)).getFhirVersion();
    }

    @Test
    void test_DeterminePrimitiveType_UninitializedContext() {
        // given
        when(this.contextProvider.getFhirVersion()).thenThrow(IllegalStateException.class);
        // when / then
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> this.selector.determinePrimitiveType(this.frameworkType));
    }

    @Test
    void test_DeterminePrimitiveType_UnsupportedVersion() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> this.selector.determinePrimitiveType(this.frameworkType));
    }

    @Test
    void test_DeterminePrimitiveType_MissingFhirVersion() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // when / then
        assertThatExceptionOfType(java.util.NoSuchElementException.class).isThrownBy(() -> this.selector.determinePrimitiveType(this.frameworkType));
    }

    @Test
    void test_DeterminePrimitiveType_UsesMockedContextProvider() {
        // given: an independently created mock, used to prove no hidden state is required
        final IContextProvider otherContextProvider = mock(IContextProvider.class);
        when(otherContextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final LocatorSelector otherSelector = new LocatorSelector(otherContextProvider);
        // when
        final Optional<TypeName> result = otherSelector.determinePrimitiveType(this.frameworkType);
        // then
        assertThat(result).isNotNull();
        verify(otherContextProvider, times(1)).getFhirVersion();
    }

    /**
     * Scenario: repeated invocations reuse the memoized locator.
     *
     * <p>Both calls return equal results and the FHIR version of the context provider is queried exactly
     * once, i.e. the underlying {@code FrameworkTypeLocatorR4} is instantiated only once.
     */
    @Test
    void test_DeterminePrimitiveType_MemoizesTheResolvedLocatorAcrossInvocations() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when: two invocations with the very same argument
        final Optional<TypeName> first = this.selector.determinePrimitiveType(this.frameworkType);
        final Optional<TypeName> second = this.selector.determinePrimitiveType(this.frameworkType);
        // then: equal results ...
        assertThat(first).isNotNull().isEqualTo(second);
        // ... and the locator resolution (which reads the FHIR version) happened exactly once
        verify(this.contextProvider, times(1)).getFhirVersion();
    }

    /**
     * Scenario: a failing supplier body is <em>not</em> cached.
     *
     * <p>The first call runs into an unsupported FHIR version (R5) and throws; afterwards the context
     * provider reports R4, so a subsequent call can still resolve the locator successfully.
     */
    @Test
    void test_DeterminePrimitiveType_SupplierFailureIsNotCached_AndLaterSupportedVersionStillWorks() {
        // given: R5 on the first call, R4 on the second call
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5)).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when / then: the first call fails with the unsupported version
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> this.selector.determinePrimitiveType(this.frameworkType));
        // when: a second call now sees a supported version
        final Optional<TypeName> result = this.selector.determinePrimitiveType(this.frameworkType);
        // then: the failure was not memoized, the locator could be created afterwards
        assertThat(result).isNotNull();
        verify(this.contextProvider, times(2)).getFhirVersion();
    }

    /**
     * Scenario: pure delegation.
     *
     * <p>The argument is forwarded unchanged to the resolved locator and its {@link Optional} result is
     * returned verbatim - for primitives a present optional, for complex/composite types an empty one.
     * Because a stubbed locator is installed, the context provider is not touched at all.
     */
    @ParameterizedTest(name = "[{index}] frameworkType={0}, primitiveMapping={1}")
    @MethodSource("delegatedFrameworkTypes")
    void test_DeterminePrimitiveType_ForwardsArgumentAndReturnsDelegateResult(TypeName type, boolean primitiveMapping) throws ReflectiveOperationException {
        // given: a stubbed locator replaces the lazily resolved one
        final IFrameworkTypeLocator delegate = this.installStubLocator();
        final Optional<TypeName> delegateResult = primitiveMapping ? Optional.of(ClassName.get(String.class)) : Optional.empty();
        when(delegate.determinePrimitiveType(type)).thenReturn(delegateResult);
        // when
        final Optional<TypeName> result = this.selector.determinePrimitiveType(type);
        // then: the delegate result is returned unchanged and the argument was passed through verbatim
        assertThat(result).isEqualTo(delegateResult);
        verify(delegate).determinePrimitiveType(type);
        // the lazy resolution is bypassed completely by the installed stub
        verifyNoInteractions(this.contextProvider);
    }

    /**
     * Scenario: the delegation is parameterized, not hard coded.
     *
     * <p>Two different primitive framework types are handed to the real (lazily created) R4 locator; both
     * invocations yield a (possibly different) non-null {@link Optional} - i.e. the answer is computed by
     * the delegate for the given argument.
     */
    @Test
    void test_DeterminePrimitiveType_DelegatesIndependentlyForDifferentPrimitiveTypes() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final Optional<TypeName> stringResult = this.selector.determinePrimitiveType(TypeName.get(String.class));
        final Optional<TypeName> integerResult = this.selector.determinePrimitiveType(TypeName.get(Integer.class));
        // then: both delegations produced a result (never null)
        assertThat(stringResult).isNotNull();
        assertThat(integerResult).isNotNull();
        // the locator was still only resolved once
        verify(this.contextProvider, times(1)).getFhirVersion();
    }

    /**
     * Scenario: legacy releases fall into the {@code default} branch of the switch inside the supplier.
     */
    @ParameterizedTest(name = "[{index}] fhirVersion={0}")
    @EnumSource(value = FhirVersionEnum.class, names = { "DSTU2", "DSTU3" })
    void test_DeterminePrimitiveType_RejectsLegacyFhirVersions(FhirVersionEnum unsupportedVersion) {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(unsupportedVersion));
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> this.selector.determinePrimitiveType(this.frameworkType));
        // the offending version was at least determined before the failure
        verify(this.contextProvider, times(1)).getFhirVersion();
    }

    /**
     * Scenario: R4B is a known but (TODO #15) not yet implemented release - it must fail fast instead of
     * silently falling back to the R4 locator.
     */
    @Test
    void test_DeterminePrimitiveType_RejectsR4BUntilItsLocatorIsImplemented() {
        // given: R4B may not exist in every HAPI/FHIR version on the class path
        final FhirVersionEnum r4b = lookupFhirVersion("R4B");
        assumeTrue(r4b != null, "FhirVersionEnum.R4B is not available in the used HAPI FHIR version");
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(r4b));
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> this.selector.determinePrimitiveType(TypeName.get(Boolean.class)));
    }

    /**
     * Scenario: a persistently unsupported version keeps re-executing the supplier body, i.e. the failure
     * is neither swallowed nor cached as a result.
     */
    @Test
    void test_DeterminePrimitiveType_PersistentUnsupportedVersionReExecutesTheSupplier() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // when / then: both invocations throw ...
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> this.selector.determinePrimitiveType(this.frameworkType));
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> this.selector.determinePrimitiveType(this.frameworkType));
        // ... and the supplier ran twice (no cached failure, no cached success)
        verify(this.contextProvider, times(2)).getFhirVersion();
    }

    /**
     * Scenario: {@code Optional.orElseThrow()} inside the supplier propagates a {@link NoSuchElementException}.
     */
    @Test
    void test_DeterminePrimitiveType_MissingFhirVersionPropagatesNoSuchElementException() {
        // given
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // when / then
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> this.selector.determinePrimitiveType(this.frameworkType));
    }

    /**
     * Scenario: errors raised while determining the FHIR version are pass-through failures - they are not
     * translated into {@link UnsupportedFHIRVersionException}.
     */
    @Test
    void test_DeterminePrimitiveType_ContextProviderFailureIsPropagatedUnchanged() {
        // given
        final IllegalStateException initializationProblem = new IllegalStateException("context not initialized");
        when(this.contextProvider.getFhirVersion()).thenThrow(initializationProblem);
        // when / then: the very same exception instance leaves the focal method
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> this.selector.determinePrimitiveType(this.frameworkType)).isSameAs(initializationProblem);
    }

    /**
     * Scenario (misconfiguration): no context provider available at all - the supplier dereferences
     * {@code null} and fails with a {@link NullPointerException}.
     */
    @Test
    void test_DeterminePrimitiveType_MissingContextProviderLeadsToNullPointerException() throws ReflectiveOperationException {
        // given: remove the injected context provider (or build a selector without one)
        LocatorSelector target = this.selector;
        if (!nullifyInjectedContextProvider(target)) {
            target = new LocatorSelector(null);
        }
        final LocatorSelector selectorWithoutContext = target;
        // when / then
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> selectorWithoutContext.determinePrimitiveType(this.frameworkType));
    }

    /**
     * Scenario: the focal method performs no null validation - a {@code null} {@link TypeName} surfaces as
     * a {@link NullPointerException} from the delegation path (and is not converted into an
     * {@link UnsupportedFHIRVersionException}).
     */
    @Test
    void test_DeterminePrimitiveType_NullFrameworkTypeSurfacesAsNullPointerException() throws ReflectiveOperationException {
        // given: a locator that rejects null arguments (as any JavaPoet based type handling would)
        final IFrameworkTypeLocator delegate = this.installStubLocator();
        when(delegate.determinePrimitiveType(null)).thenThrow(new NullPointerException("frameworkType must not be null"));
        // when / then
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.selector.determinePrimitiveType(null));
        verify(delegate).determinePrimitiveType(null);
    }

    /**
     * Scenario: runtime failures of the resolved locator are forwarded verbatim and do not invalidate the
     * memoized locator instance.
     */
    @Test
    void test_DeterminePrimitiveType_DelegateRuntimeFailureIsForwardedAndLocatorStaysCached() throws ReflectiveOperationException {
        // given
        final IFrameworkTypeLocator delegate = this.installStubLocator();
        when(delegate.determinePrimitiveType(this.frameworkType)).thenThrow(new IllegalArgumentException("bad type"));
        // when / then: the first invocation propagates the failure unchanged
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.selector.determinePrimitiveType(this.frameworkType)).withMessage("bad type");
        // when: a second invocation
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.selector.determinePrimitiveType(this.frameworkType));
        // then: the very same locator instance is still in use (twice) and no lazy resolution occurred
        verify(delegate, times(2)).determinePrimitiveType(this.frameworkType);
        verifyNoInteractions(this.contextProvider);
    }

    /**
     * Scenario: the concrete locator cannot be constructed (failure inside the R4 branch). The exception is
     * surfaced to the caller and nothing is cached, so a later, working resolution still succeeds.
     */
    @Test
    void test_DeterminePrimitiveType_LocatorConstructionFailureIsNotCached() throws ReflectiveOperationException {
        // given: a memoizing supplier whose body always fails while building the locator
        final AtomicInteger constructionAttempts = new AtomicInteger();
        replaceLocatorSupplier(this.selector, Suppliers.memoize(() -> {
            constructionAttempts.incrementAndGet();
            throw new IllegalStateException("cannot build R4 locator");
        }));
        // when / then: the construction failure propagates and is retried on the next call
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> this.selector.determinePrimitiveType(this.frameworkType)).withMessage("cannot build R4 locator");
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> this.selector.determinePrimitiveType(this.frameworkType));
        assertThat(constructionAttempts).hasValue(2);
        // when: the resolution finally succeeds (working context / working locator)
        final IFrameworkTypeLocator workingDelegate = mock(IFrameworkTypeLocator.class);
        final TypeName primitiveType = ClassName.get(String.class);
        when(workingDelegate.determinePrimitiveType(this.frameworkType)).thenReturn(Optional.of(primitiveType));
        replaceLocatorSupplier(this.selector, Suppliers.ofInstance(workingDelegate));
        // then
        assertThat(this.selector.determinePrimitiveType(this.frameworkType)).contains(primitiveType);
    }
}
