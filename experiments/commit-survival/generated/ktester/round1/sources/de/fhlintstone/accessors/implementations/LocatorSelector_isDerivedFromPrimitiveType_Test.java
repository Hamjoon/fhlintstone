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
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.same;
import com.google.common.base.Suppliers;
import java.lang.reflect.Field;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LocatorSelector_isDerivedFromPrimitiveType_Test {

    /**
     * The mocked dependency of the class under test.
     */
    private static IContextProvider contextProvider;

    /**
     * The object under test.
     */
    private LocatorSelector selector;

    /**
     * A well-known primitive framework type of the R4 model.
     */
    private static TypeName primitiveType;

    /**
     * A well-known complex framework type of the R4 model.
     */
    private static TypeName complexType;

    /**
     * Fixture type simulating a generated backbone element (i.e. a complex type).
     */
    static final class SomeBackboneElement {
        // fixture only
    }

    @BeforeAll
    static void setupBeforeAll() {
        primitiveType = ClassName.get(org.hl7.fhir.r4.model.StringType.class);
        complexType = ClassName.get(org.hl7.fhir.r4.model.Patient.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        contextProvider = mock(IContextProvider.class);
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        selector = new LocatorSelector(contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        selector = null;
        contextProvider = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        primitiveType = null;
        complexType = null;
    }

    /**
     * Replaces the memoized locator supplier of the object under test with a supplier that hands out
     * the given delegate. This isolates the <em>facade</em> behaviour (forwarding, caching) from the
     * logic of the release specific locator implementation.
     *
     * @param delegate the locator that shall be handed out by the facade
     */
    private void installDelegate(final IFrameworkTypeLocator delegate) throws ReflectiveOperationException {
        final Field supplierField = LocatorSelector.class.getDeclaredField("locatorSupplier");
        supplierField.setAccessible(true);
        supplierField.set(selector, Suppliers.ofInstance(delegate));
    }

    /**
     * Builds a standalone {@link IContextProvider} reporting the given FHIR version.
     */
    private static IContextProvider providerReporting(final Optional<FhirVersionEnum> version) {
        final IContextProvider provider = mock(IContextProvider.class);
        when(provider.getFhirVersion()).thenReturn(version);
        return provider;
    }

    static Stream<Arguments> wellKnownR4TypeNames() {
        return Stream.of(arguments(ClassName.get(StringType.class), true, "StringType is a FHIR primitive datatype"), arguments(ClassName.get(IntegerType.class), true, "IntegerType is a FHIR primitive datatype"), arguments(ClassName.get(BooleanType.class), true, "BooleanType is a FHIR primitive datatype"), arguments(ClassName.get(Patient.class), false, "Patient is a complex resource type"), arguments(ClassName.get(BackboneElement.class), false, "BackboneElement is a complex backbone type"));
    }

    static Stream<TypeName> arbitraryTypeNames() {
        return Stream.of(TypeName.get(String.class), TypeName.get(Integer.class), TypeName.get(Object.class), ClassName.get(SomeBackboneElement.class));
    }

    @Test
    void test_isDerivedFromPrimitiveType_withPrimitiveType_returnsTrue() {
        // happy path: a known FHIR primitive datatype is reported as primitive
        assertThat(selector.isDerivedFromPrimitiveType(primitiveType)).isTrue();
    }

    @Test
    void test_isDerivedFromPrimitiveType_withComplexType_returnsFalse() {
        // negative branch: a complex resource type is not derived from a primitive datatype
        assertThat(selector.isDerivedFromPrimitiveType(complexType)).isFalse();
    }

    @Test
    void test_isDerivedFromPrimitiveType_defersToReleaseSpecificLocator() {
        // the release dependent locator must be created lazily and only once
        assertThat(selector.isDerivedFromPrimitiveType(primitiveType)).isTrue();
        assertThat(selector.isDerivedFromPrimitiveType(complexType)).isFalse();
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    void test_isDerivedFromPrimitiveType_isConsistentForRepeatedInvocation() {
        final boolean firstResult = selector.isDerivedFromPrimitiveType(primitiveType);
        final boolean secondResult = selector.isDerivedFromPrimitiveType(primitiveType);
        assertThat(secondResult).isEqualTo(firstResult);
    }

    @Test
    void test_isDerivedFromPrimitiveType_unsupportedVersion() {
        final var unsupportedProvider = mock(IContextProvider.class);
        when(unsupportedProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        final var unsupportedSelector = new LocatorSelector(unsupportedProvider);
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> unsupportedSelector.isDerivedFromPrimitiveType(primitiveType));
    }

    @Test
    void test_isDerivedFromPrimitiveType_uninitializedContext() {
        final var uninitializedProvider = mock(IContextProvider.class);
        when(uninitializedProvider.getFhirVersion()).thenThrow(IllegalStateException.class);
        final var uninitializedSelector = new LocatorSelector(uninitializedProvider);
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> uninitializedSelector.isDerivedFromPrimitiveType(primitiveType));
    }

    @Test
    void test_isDerivedFromPrimitiveType_missingVersion() {
        final var emptyProvider = mock(IContextProvider.class);
        when(emptyProvider.getFhirVersion()).thenReturn(Optional.empty());
        final var emptySelector = new LocatorSelector(emptyProvider);
        assertThatExceptionOfType(java.util.NoSuchElementException.class).isThrownBy(() -> emptySelector.isDerivedFromPrimitiveType(primitiveType));
    }

    /**
     * Semantic coverage of the R4 delegation for well-known framework types: every FHIR primitive
     * datatype yields {@code true}, every complex type yields {@code false}.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("wellKnownR4TypeNames")
    void test_isDerivedFromPrimitiveType_delegatesToR4Locator(final TypeName type, final boolean expected, final String description) {
        // given the context provider reports R4 (stubbed in @BeforeEach) ...
        // when the facade is queried ...
        final boolean actual = selector.isDerivedFromPrimitiveType(type);
        // then the answer of the lazily created R4 locator is returned unchanged
        assertThat(actual).as(description).isEqualTo(expected);
    }

    /**
     * Boundary cases with arbitrary {@link TypeName}s (java.lang types and a backbone fixture): the
     * facade must not interpret or transform the query, it simply returns the answer of an
     * independently created R4 locator.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("arbitraryTypeNames")
    void test_isDerivedFromPrimitiveType_matchesIndependentlyCreatedR4Locator(final TypeName type) {
        final IFrameworkTypeLocator referenceLocator = new FrameworkTypeLocatorR4(contextProvider);
        assertThat(selector.isDerivedFromPrimitiveType(type)).as("the facade must forward the query to the release specific locator").isEqualTo(referenceLocator.isDerivedFromPrimitiveType(type));
    }

    /**
     * Argument pass-through verification: the very same {@link TypeName} instance is handed over to
     * the delegate (no copying, wrapping or transformation) and the facade stays deterministic for
     * repeated queries.
     */
    @Test
    void test_isDerivedFromPrimitiveType_forwardsTypeNameInstanceUnchanged() throws Exception {
        // given a controllable delegate standing in for the release specific locator
        final IFrameworkTypeLocator delegate = mock(IFrameworkTypeLocator.class);
        when(delegate.isDerivedFromPrimitiveType(primitiveType)).thenReturn(true, false);
        installDelegate(delegate);
        // when the facade is queried twice with the exact same instance
        final boolean firstResult = selector.isDerivedFromPrimitiveType(primitiveType);
        final boolean secondResult = selector.isDerivedFromPrimitiveType(primitiveType);
        // then the delegate answers are propagated and the reference is passed through untouched
        assertThat(firstResult).isTrue();
        assertThat(secondResult).isFalse();
        verify(delegate, times(2)).isDerivedFromPrimitiveType(same(primitiveType));
    }

    @Test
    void test_isDerivedFromPrimitiveType_memoizesLocator_forRepeatedQueries() {
        // three successive queries with different type names ...
        assertThat(selector.isDerivedFromPrimitiveType(primitiveType)).isTrue();
        assertThat(selector.isDerivedFromPrimitiveType(complexType)).isFalse();
        assertThat(selector.isDerivedFromPrimitiveType(TypeName.get(Object.class))).isFalse();
        // ... must still resolve the FHIR version (and therefore build the locator) exactly once
        verify(contextProvider, times(1)).getFhirVersion();
    }

    /**
     * Null-input boundary: the facade performs no validation whatsoever, hence the observable
     * behaviour is fully defined by the delegate.
     */
    @Test
    void test_isDerivedFromPrimitiveType_nullTypeName_isForwardedToDelegate() throws Exception {
        final IFrameworkTypeLocator delegate = mock(IFrameworkTypeLocator.class);
        when(delegate.isDerivedFromPrimitiveType(null)).thenReturn(false);
        installDelegate(delegate);
        // no exception is produced by the facade itself
        final Throwable thrown = catchThrowable(() -> selector.isDerivedFromPrimitiveType(null));
        assertThat(thrown).isNull();
        assertThat(selector.isDerivedFromPrimitiveType(null)).isFalse();
        verify(delegate, times(2)).isDerivedFromPrimitiveType(null);
    }

    /**
     * Every FHIR release other than R4 hits the {@code default} branch of the switch statement and
     * fails fast with {@link UnsupportedFHIRVersionException} before any delegation happens.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @EnumSource(value = FhirVersionEnum.class, names = { "R5", "R4B", "DSTU3", "INITIAL" })
    void test_isDerivedFromPrimitiveType_unsupportedFhirVersion_throwsUnsupportedFHIRVersionException(final FhirVersionEnum version) {
        final IContextProvider provider = providerReporting(Optional.of(version));
        final LocatorSelector versionSelector = new LocatorSelector(provider);
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).as("release %s is not supported yet (TODO #15)", version).isThrownBy(() -> versionSelector.isDerivedFromPrimitiveType(primitiveType));
        // the version was resolved exactly once before the failure occurred
        verify(provider, times(1)).getFhirVersion();
    }

    /**
     * An empty {@link Optional} signals emptiness through {@code orElseThrow()} and therefore leads
     * to {@link NoSuchElementException} instead of a misleading boolean answer.
     */
    @Test
    void test_isDerivedFromPrimitiveType_emptyVersionOptional_throwsNoSuchElementException() {
        final IContextProvider provider = providerReporting(Optional.empty());
        final LocatorSelector emptySelector = new LocatorSelector(provider);
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> emptySelector.isDerivedFromPrimitiveType(primitiveType));
    }

    /**
     * A failed supplier evaluation is not memoized by Guava's {@code Suppliers.memoize}: once a valid
     * FHIR version becomes available the locator can still be built.
     */
    @Test
    void test_isDerivedFromPrimitiveType_missingVersionIsNotMemoized() {
        final IContextProvider provider = mock(IContextProvider.class);
        when(provider.getFhirVersion()).thenReturn(Optional.empty(), Optional.of(FhirVersionEnum.R4));
        final LocatorSelector recoveringSelector = new LocatorSelector(provider);
        // first attempt fails ...
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> recoveringSelector.isDerivedFromPrimitiveType(primitiveType));
        // ... the second attempt succeeds because the failure was not cached
        assertThat(recoveringSelector.isDerivedFromPrimitiveType(primitiveType)).isTrue();
        verify(provider, times(2)).getFhirVersion();
    }

    /**
     * Arbitrary runtime failures raised while resolving the FHIR version are forwarded untouched and
     * are neither swallowed nor translated into {@link UnsupportedFHIRVersionException}.
     */
    @Test
    void test_isDerivedFromPrimitiveType_propagatesContextProviderFailureUntouched() {
        final IContextProvider provider = mock(IContextProvider.class);
        final IllegalStateException failure = new IllegalStateException("no FHIR context bound");
        when(provider.getFhirVersion()).thenThrow(failure);
        final LocatorSelector failingSelector = new LocatorSelector(provider);
        final Throwable thrown = catchThrowable(() -> failingSelector.isDerivedFromPrimitiveType(primitiveType));
        // the very same exception instance escapes the facade
        assertThat(thrown).isSameAs(failure);
        assertThat(thrown).isNotInstanceOf(UnsupportedFHIRVersionException.class);
    }

    /**
     * Extends the "failures are not cached" guarantee to arbitrary exceptions.
     */
    @Test
    void test_isDerivedFromPrimitiveType_contextProviderFailureIsNotMemoized() {
        final IContextProvider provider = mock(IContextProvider.class);
        final RuntimeException failure = new RuntimeException("context provider broken");
        when(provider.getFhirVersion()).thenThrow(failure).thenReturn(Optional.of(FhirVersionEnum.R4));
        final LocatorSelector retrySelector = new LocatorSelector(provider);
        assertThat(catchThrowable(() -> retrySelector.isDerivedFromPrimitiveType(primitiveType))).isSameAs(failure);
        // the second invocation builds the R4 locator successfully
        assertThat(retrySelector.isDerivedFromPrimitiveType(primitiveType)).isTrue();
        verify(provider, times(2)).getFhirVersion();
    }

    /**
     * The facade assumes a wired context provider: with a {@code null} provider the very first
     * statement of the supplier dereferences {@code null} and fails with {@link NullPointerException}
     * instead of {@link UnsupportedFHIRVersionException}.
     */
    @Test
    void test_isDerivedFromPrimitiveType_nullContextProvider_throwsNullPointerException() {
        final LocatorSelector unwiredSelector = new LocatorSelector(null);
        final Throwable thrown = catchThrowable(() -> unwiredSelector.isDerivedFromPrimitiveType(primitiveType));
        assertThat(thrown).isInstanceOf(NullPointerException.class);
        assertThat(thrown).isNotInstanceOf(UnsupportedFHIRVersionException.class);
    }

    /**
     * Boundary between the two failure modes: a version-less {@link Optional} produces
     * {@link NoSuchElementException}, whereas an {@link Optional} delivering {@code null} produces a
     * {@link NullPointerException} raised by the {@code switch} statement.
     */
    @Test
    @SuppressWarnings("unchecked")
    void test_isDerivedFromPrimitiveType_optionalDeliveringNullVersion_throwsNullPointerException() {
        final Optional<FhirVersionEnum> nullDeliveringOptional = mock(Optional.class);
        when(nullDeliveringOptional.orElseThrow()).thenReturn(null);
        final IContextProvider provider = mock(IContextProvider.class);
        when(provider.getFhirVersion()).thenReturn(nullDeliveringOptional);
        final LocatorSelector nullVersionSelector = new LocatorSelector(provider);
        final Throwable thrown = catchThrowable(() -> nullVersionSelector.isDerivedFromPrimitiveType(primitiveType));
        assertThat(thrown).isInstanceOf(NullPointerException.class);
        assertThat(thrown).isNotInstanceOf(NoSuchElementException.class);
    }
}
