package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ca.uhn.fhir.context.FhirVersionEnum;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.MockedConstruction;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_getPrimitiveType_Test {

    /**
     * A primitive datatype that is supported by the accessors (used as input parameter).
     */
    private static PrimitiveDatatype primitiveDatatype;

    @Mock
    private IContextProvider contextProvider;

    private LocatorSelector fixture;

    /**
     * Distinct sentinel {@link TypeName}s used to recognise what a mocked delegate returned.
     * They are selected deterministically by the ordinal of the requested datatype.
     */
    private static final TypeName[] SENTINEL_TYPES = { TypeName.get(String.class), TypeName.get(Integer.class), TypeName.get(Boolean.class), TypeName.get(Long.class), TypeName.get(Double.class), TypeName.get(Byte.class), TypeName.get(Character.class), TypeName.get(Short.class), TypeName.get(BigDecimal.class), TypeName.get(Object.class) };

    @BeforeAll
    static void setupBeforeAll() {
        // Determine any supported primitive datatype once for all tests, so that the
        // test does not depend on the concrete naming of the enum constants.
        final PrimitiveDatatype[] supportedTypes = PrimitiveDatatype.values();
        primitiveDatatype = supportedTypes[0];
    }

    @BeforeEach
    void setupBeforeEach() {
        // The only dependency of the class under test is the context provider (mocked above).
        fixture = new LocatorSelector(contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        fixture = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        primitiveDatatype = null;
    }

    /**
     * Deterministic, datatype dependent sentinel type name.
     */
    private static TypeName sentinelFor(final PrimitiveDatatype type) {
        return SENTINEL_TYPES[type.ordinal() % SENTINEL_TYPES.length];
    }

    /**
     * Any FHIR release that is certainly not supported by the class under test.
     */
    private static FhirVersionEnum unsupportedFhirVersion() {
        return Arrays.stream(FhirVersionEnum.values()).filter(version -> version != FhirVersionEnum.R4).findFirst().orElseThrow(() -> new IllegalStateException("no unsupported FHIR version available"));
    }

    private static PrimitiveDatatype[] allDatatypes() {
        return PrimitiveDatatype.values();
    }

    @Test
    @DisplayName("getPrimitiveType() defers to the release dependent locator for release R4")
    void test_GetPrimitiveType_R4() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final TypeName actual = fixture.getPrimitiveType(primitiveDatatype);
        // then
        assertThat(actual).isNotNull();
        verify(contextProvider, atLeastOnce()).getFhirVersion();
    }

    @Test
    @DisplayName("getPrimitiveType() creates the release dependent locator lazily")
    void test_GetPrimitiveType_LazyInitialization() {
        // given / then: constructing the selector must not touch the context provider
        verifyNoInteractions(contextProvider);
        assertThat(fixture).isNotNull();
    }

    @Test
    @DisplayName("getPrimitiveType() caches the release dependent locator between invocations")
    void test_GetPrimitiveType_CachesDelegatedLocator() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final TypeName first = fixture.getPrimitiveType(primitiveDatatype);
        final TypeName second = fixture.getPrimitiveType(primitiveDatatype);
        // then
        assertThat(second).isEqualTo(first);
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("getPrimitiveType() rejects unsupported FHIR releases")
    void test_GetPrimitiveType_UnsupportedVersion() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype));
    }

    @Test
    @DisplayName("getPrimitiveType() propagates an uninitialized context")
    void test_GetPrimitiveType_UninitializedContext() {
        // given
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("no FHIR version set"));
        // when / then
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype));
    }

    @Test
    @DisplayName("getPrimitiveType() fails if no FHIR version is available")
    void test_GetPrimitiveType_MissingVersion() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // when / then
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @EnumSource(PrimitiveDatatype.class)
    @DisplayName("getPrimitiveType() forwards every primitive datatype to the R4 locator")
    void test_GetPrimitiveType_DelegatesEveryDatatypeToR4Locator(final PrimitiveDatatype type) {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // when
            fixture.getPrimitiveType(type);
            // then: exactly one locator was created and asked for exactly this datatype
            assertThat(constructed.constructed()).hasSize(1);
            verify(constructed.constructed().get(0)).getPrimitiveType(type);
            verify(contextProvider).getFhirVersion();
        }
    }

//     @Test
//     @DisplayName("getPrimitiveType() wires the injected context provider into the created locator")
//     void test_GetPrimitiveType_PassesContextProviderToCreatedLocator() {
//         // given
//         final AtomicReference<Object[]> constructorArguments = new AtomicReference<>();
//         try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class, (mock, context) -> constructorArguments.set(context.arguments()))) {
//             when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
//             // when
//             fixture.getPrimitiveType(primitiveDatatype);
//             // then: the very same provider instance is handed to the release dependent locator
//             assertThat(constructorArguments.get()).containsExactly(contextProvider);
//             assertThat(constructed.constructed()).hasSize(1);
//         }
//     }

    @Test
    @DisplayName("getPrimitiveType() evaluates the lazy supplier exactly once for many datatypes")
    void test_GetPrimitiveType_SupplierEvaluatedOnlyOnce() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class)) {
            final PrimitiveDatatype[] types = allDatatypes();
            final int samples = Math.min(types.length, 5);
            // when: several datatypes are requested in a row
            for (int i = 0; i < samples; i++) {
                fixture.getPrimitiveType(types[i]);
            }
            // then: one locator only, version resolved once, every argument forwarded once
            assertThat(constructed.constructed()).hasSize(1);
            verify(contextProvider, times(1)).getFhirVersion();
            final FrameworkTypeLocatorR4 delegate = constructed.constructed().get(0);
            for (int i = 0; i < samples; i++) {
                verify(delegate).getPrimitiveType(types[i]);
            }
        }
    }

    @Test
    @DisplayName("getPrimitiveType() freezes the FHIR release decision made during first evaluation")
    void test_GetPrimitiveType_VersionIsReadOnlyOnce() {
        // given: R4 first, unsupported releases on all subsequent queries
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4)).thenReturn(Optional.of(unsupportedFhirVersion())).thenReturn(Optional.of(unsupportedFhirVersion()));
        final TypeName first = fixture.getPrimitiveType(primitiveDatatype);
        // when / then: the memoized locator shields later calls from the changed version
        assertThat(fixture.getPrimitiveType(primitiveDatatype)).isEqualTo(first);
        assertThat(fixture.getPrimitiveType(primitiveDatatype)).isEqualTo(first);
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("getPrimitiveType() keeps working although the provider stops reporting a version")
    void test_GetPrimitiveType_ProviderStopsReportingVersion() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4)).thenReturn(Optional.empty());
        final TypeName first = fixture.getPrimitiveType(primitiveDatatype);
        // when / then: orElseThrow() is not re-executed after the first successful evaluation
        assertThat(first).isNotNull();
        assertThat(fixture.getPrimitiveType(primitiveDatatype)).isEqualTo(first);
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("getPrimitiveType() memoizes per instance - no locator leaks between selectors")
    void test_GetPrimitiveType_MemoizationIsPerInstance() {
        // given: two independent selectors with two independent providers
        final IContextProvider workingProvider = mock(IContextProvider.class);
        final IContextProvider failingProvider = mock(IContextProvider.class);
        when(workingProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        when(failingProvider.getFhirVersion()).thenReturn(Optional.of(unsupportedFhirVersion()));
        final LocatorSelector working = new LocatorSelector(workingProvider);
        final LocatorSelector failing = new LocatorSelector(failingProvider);
        // when / then
        assertThat(working.getPrimitiveType(primitiveDatatype)).isNotNull();
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> failing.getPrimitiveType(primitiveDatatype));
        verify(failingProvider, times(1)).getFhirVersion();
        verify(workingProvider, atLeastOnce()).getFhirVersion();
        verifyNoInteractions(contextProvider);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @EnumSource(value = FhirVersionEnum.class, mode = EnumSource.Mode.EXCLUDE, names = "R4")
    @DisplayName("getPrimitiveType() rejects every FHIR release other than R4")
    void test_GetPrimitiveType_RejectsEveryUnsupportedRelease(final FhirVersionEnum version) {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(version));
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // when / then: the default branch fails fast and no locator is built
            assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype));
            assertThat(constructed.constructed()).isEmpty();
            verify(contextProvider).getFhirVersion();
        }
    }

    @Test
    @DisplayName("getPrimitiveType() rejects an unsupported release independently of the datatype")
    void test_GetPrimitiveType_UnsupportedVersionIsIndependentOfDatatype() {
        // given
        final FhirVersionEnum version = unsupportedFhirVersion();
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(version));
        final PrimitiveDatatype[] types = allDatatypes();
        // when / then: the failure does not depend on the requested datatype
        for (final PrimitiveDatatype type : types) {
            assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> fixture.getPrimitiveType(type));
        }
    }

    @Test
    @DisplayName("getPrimitiveType() keeps rejecting an unsupported release on repeated invocations")
    void test_GetPrimitiveType_UnsupportedVersionFailsRepeatedly() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(unsupportedFhirVersion()));
        // when / then: Guava's memoize does not cache failures, therefore the supplier is retried
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype));
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype));
        verify(contextProvider, times(2)).getFhirVersion();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @EnumSource(value = FhirVersionEnum.class, mode = EnumSource.Mode.EXCLUDE, names = "R4")
    @DisplayName("getPrimitiveType() reports unsupported releases as unchecked domain exceptions")
    void test_GetPrimitiveType_UnsupportedVersionExceptionContract(final FhirVersionEnum version) {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(version));
        // when
        final Throwable thrown = catchThrowable(() -> fixture.getPrimitiveType(primitiveDatatype));
        // then: domain exception, unchecked, no spurious cause attached
        assertThat(thrown).isInstanceOf(UnsupportedFHIRVersionException.class).isInstanceOf(RuntimeException.class).hasCause(null);
    }

    @Test
    @DisplayName("getPrimitiveType() fails with NPE if the provider returns a null Optional")
    void test_GetPrimitiveType_NullOptional() {
        // given: a misbehaving provider returns null instead of Optional.empty()
        when(contextProvider.getFhirVersion()).thenReturn(null);
        // when / then: no defensive null handling -> orElseThrow() dereferences null
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype));
    }

    @Test
    @DisplayName("getPrimitiveType() propagates provider failures without building a locator")
    void test_GetPrimitiveType_ProviderFailureBuildsNoLocator() {
        // given
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("transient"));
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // when / then
            assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype)).withMessage("transient");
            assertThat(constructed.constructed()).isEmpty();
        }
    }

    @Test
    @DisplayName("getPrimitiveType() retries the lazy supplier after a transient provider failure")
    void test_GetPrimitiveType_ProviderRecoversAfterFailure() {
        // given: first query fails, second one reports R4
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("transient")).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // when / then: the failure is not memoized, the supplier is evaluated again
            assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype));
            assertThat(constructed.constructed()).isEmpty();
            assertThat(fixture.getPrimitiveType(primitiveDatatype)).isNotNull();
            assertThat(constructed.constructed()).hasSize(1);
            verify(contextProvider, times(2)).getFhirVersion();
        }
    }

    @Test
    @DisplayName("getPrimitiveType() propagates an Error raised while resolving the version")
    void test_GetPrimitiveType_ProviderRaisesError() {
        // given
        final AssertionError configurationBroken = new AssertionError("configuration broken");
        when(contextProvider.getFhirVersion()).thenThrow(configurationBroken);
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // when / then: Errors are neither swallowed nor translated into domain exceptions
            assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype)).isSameAs(configurationBroken);
            assertThat(constructed.constructed()).isEmpty();
        }
    }

    @Test
    @DisplayName("getPrimitiveType() recovers after a fatal Error inside the lazy supplier")
    void test_GetPrimitiveType_RecoversAfterFatalError() {
        // given
        final OutOfMemoryError fatal = new OutOfMemoryError("simulated");
        when(contextProvider.getFhirVersion()).thenThrow(fatal).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when / then: no poisoned state remains in the memoized supplier
        assertThatExceptionOfType(OutOfMemoryError.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype)).isSameAs(fatal);
        assertThat(fixture.getPrimitiveType(primitiveDatatype)).isNotNull();
        verify(contextProvider, times(2)).getFhirVersion();
    }

    @Test
    @DisplayName("getPrimitiveType() fails fast if no context provider was supplied at all")
    void test_GetPrimitiveType_NullContextProvider() {
        // given: boundary case - the selector was built without a provider
        final LocatorSelector selectorWithoutProvider = new LocatorSelector((IContextProvider) null);
        // when / then: documenting the current fail-fast behaviour (NPE, not a domain exception)
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> selectorWithoutProvider.getPrimitiveType(primitiveDatatype));
    }

    @Test
    @DisplayName("getPrimitiveType() forwards a null datatype verbatim to the delegated locator")
    void test_GetPrimitiveType_NullDatatypeIsForwarded() {
        // given
        final TypeName sentinel = sentinelFor(primitiveDatatype);
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class, (mock, context) -> when(mock.getPrimitiveType(any())).thenReturn(sentinel))) {
            when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
            // when: no null validation is performed by the focal method
            final TypeName actual = fixture.getPrimitiveType(null);
            // then
            assertThat(actual).isEqualTo(sentinel);
            assertThat(constructed.constructed()).hasSize(1);
            verify(constructed.constructed().get(0)).getPrimitiveType(null);
            verify(contextProvider, times(1)).getFhirVersion();
        }
    }

    @Test
    @DisplayName("getPrimitiveType() resolves the locator even for a null datatype")
    void test_GetPrimitiveType_NullDatatypeStillResolvesLocator() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class)) {
            // when
            fixture.getPrimitiveType(null);
            // then: locator resolution happens independently of the datatype value
            assertThat(constructed.constructed()).hasSize(1);
            verify(contextProvider).getFhirVersion();
        }
    }

    @Test
    @DisplayName("getPrimitiveType() propagates a RuntimeException of the delegate unwrapped")
    void test_GetPrimitiveType_PropagatesDelegateRuntimeException() {
        // given
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class, (mock, context) -> when(mock.getPrimitiveType(any())).thenThrow(new IllegalStateException("boom")))) {
            when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
            // when / then: neither caught nor wrapped
            assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype)).withMessage("boom");
            assertThat(constructed.constructed()).hasSize(1);
        }
    }

    @Test
    @DisplayName("getPrimitiveType() propagates an UnsupportedOperationException of the delegate")
    void test_GetPrimitiveType_PropagatesUnsupportedOperation() {
        // given
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class, (mock, context) -> when(mock.getPrimitiveType(any())).thenThrow(new UnsupportedOperationException("not implemented")))) {
            when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
            // when / then
            assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype)).withMessage("not implemented");
        }
    }

    @Test
    @DisplayName("getPrimitiveType() propagates datatype specific delegate failures and keeps the locator")
    void test_GetPrimitiveType_PropagatesDatatypeSpecificFailure() {
        // given
        final PrimitiveDatatype[] types = allDatatypes();
        final PrimitiveDatatype failingType = types[0];
        final PrimitiveDatatype otherType = types.length > 1 ? types[1] : types[0];
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class, (mock, context) -> when(mock.getPrimitiveType(any())).thenAnswer(invocation -> {
            final PrimitiveDatatype requested = invocation.getArgument(0);
            if (requested == failingType) {
                throw new IllegalArgumentException("unsupported primitive datatype");
            }
            return sentinelFor(requested);
        }))) {
            when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
            // when / then: the failure is not translated into a domain exception
            assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> fixture.getPrimitiveType(failingType)).withMessage("unsupported primitive datatype");
            // and the memoized locator stays usable
            if (otherType != failingType) {
                assertThat(fixture.getPrimitiveType(otherType)).isEqualTo(sentinelFor(otherType));
            }
            assertThat(constructed.constructed()).hasSize(1);
        }
    }

    @Test
    @DisplayName("getPrimitiveType() propagates an Error raised by the delegated locator")
    void test_GetPrimitiveType_PropagatesDelegateError() {
        // given
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class, (mock, context) -> when(mock.getPrimitiveType(any())).thenThrow(new AssertionError("bad mapping")))) {
            when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
            // when / then: no broad catch block exists
            assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype)).withMessage("bad mapping");
        }
    }

    @Test
    @DisplayName("getPrimitiveType() keeps the memoized locator although a delegated call failed")
    void test_GetPrimitiveType_DelegateFailureDoesNotInvalidateLocator() {
        // given: the very first delegated call blows up, later ones succeed
        final AtomicInteger invocations = new AtomicInteger();
        final TypeName sentinel = sentinelFor(primitiveDatatype);
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class, (mock, context) -> when(mock.getPrimitiveType(any())).thenAnswer(invocation -> {
            if (invocations.incrementAndGet() == 1) {
                throw new StackOverflowError("simulated deep recursion");
            }
            return sentinelFor(invocation.getArgument(0));
        }))) {
            when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
            // when
            assertThatExceptionOfType(StackOverflowError.class).isThrownBy(() -> fixture.getPrimitiveType(primitiveDatatype));
            // then: the supplier body is not re-executed, the same locator answers
            assertThat(fixture.getPrimitiveType(primitiveDatatype)).isEqualTo(sentinel);
            assertThat(constructed.constructed()).hasSize(1);
            verify(contextProvider, times(1)).getFhirVersion();
        }
    }

    @Test
    @DisplayName("getPrimitiveType() returns null if the delegate returns null")
    void test_GetPrimitiveType_PassesNullResultThrough() {
        // given: an unstubbed construction mock returns null by default
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class)) {
            when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
            // when / then: no null validation, no Optional wrapping
            assertThat(fixture.getPrimitiveType(primitiveDatatype)).isNull();
            assertThat(constructed.constructed()).hasSize(1);
        }
    }

    @Test
    @DisplayName("getPrimitiveType() performs no sanity check on the returned TypeName")
    void test_GetPrimitiveType_PassesUnexpectedResultThrough() {
        // given: the delegate answers with a parameterized, non primitive type
        final TypeName parameterized = TypeName.get(List.class);
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class, (mock, context) -> when(mock.getPrimitiveType(any())).thenReturn(parameterized))) {
            when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
            // when / then
            assertThat(fixture.getPrimitiveType(primitiveDatatype)).isEqualTo(parameterized);
        }
    }

    @Test
    @DisplayName("getPrimitiveType() hands the very same TypeName instance back on repeated calls")
    void test_GetPrimitiveType_ReturnsIdenticalInstance() {
        // given
        final TypeName sentinel = sentinelFor(primitiveDatatype);
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class, (mock, context) -> when(mock.getPrimitiveType(any())).thenReturn(sentinel))) {
            when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
            // when
            final TypeName first = fixture.getPrimitiveType(primitiveDatatype);
            final TypeName second = fixture.getPrimitiveType(primitiveDatatype);
            // then: stable identity, but the delegate is really asked twice (no per-datatype cache)
            assertThat(second).isSameAs(first);
            verify(constructed.constructed().get(0), times(2)).getPrimitiveType(primitiveDatatype);
        }
    }

    @Test
    @DisplayName("getPrimitiveType() never returns a stale result of a previously requested datatype")
    void test_GetPrimitiveType_NoStaleResultsBetweenDatatypes() {
        // given
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class, (mock, context) -> when(mock.getPrimitiveType(any())).thenAnswer(invocation -> sentinelFor(invocation.getArgument(0))))) {
            when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
            final PrimitiveDatatype[] types = allDatatypes();
            final PrimitiveDatatype first = types[0];
            final PrimitiveDatatype second = types[Math.min(1, types.length - 1)];
            // when
            final TypeName firstResult = fixture.getPrimitiveType(first);
            final TypeName secondResult = fixture.getPrimitiveType(second);
            final TypeName thirdResult = fixture.getPrimitiveType(first);
            // then
            assertThat(firstResult).isEqualTo(sentinelFor(first));
            assertThat(thirdResult).isEqualTo(sentinelFor(first));
            if (second != first) {
                assertThat(secondResult).isEqualTo(sentinelFor(second)).isNotEqualTo(firstResult);
                verify(constructed.constructed().get(0)).getPrimitiveType(second);
            }
            verify(constructed.constructed().get(0), times(2)).getPrimitiveType(first);
            verify(contextProvider, times(1)).getFhirVersion();
        }
    }

    @Test
    @DisplayName("getPrimitiveType() neither alters nor replaces the computed result (logging wrapper)")
    void test_GetPrimitiveType_LoggingDoesNotAlterResult() {
        // given: the observable contract of logger.entry()/logger.exit(result) is that the very
        // same object leaves the supplier and is returned to the caller.
        final TypeName sentinel = sentinelFor(primitiveDatatype);
        try (MockedConstruction<FrameworkTypeLocatorR4> constructed = mockConstruction(FrameworkTypeLocatorR4.class, (mock, context) -> when(mock.getPrimitiveType(any())).thenReturn(sentinel))) {
            when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
            // when
            final TypeName actual = fixture.getPrimitiveType(primitiveDatatype);
            // then
            assertThat(actual).isSameAs(sentinel);
            assertThat(constructed.constructed()).hasSize(1);
        }
    }

    @Test
    @DisplayName("getPrimitiveType() rethrows the domain exception untouched (logging wrapper)")
    void test_GetPrimitiveType_LoggingRethrowsOriginalException() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(unsupportedFhirVersion()));
        // when
        final Throwable first = catchThrowable(() -> fixture.getPrimitiveType(primitiveDatatype));
        final Throwable second = catchThrowable(() -> fixture.getPrimitiveType(primitiveDatatype));
        // then: logger.throwing(...) rethrows the original exception, nothing is swallowed
        assertThat(first).isInstanceOf(UnsupportedFHIRVersionException.class);
        assertThat(second).isInstanceOf(UnsupportedFHIRVersionException.class);
        assertThat(second).hasMessage(first.getMessage());
        assertThat(second.getCause()).isNull();
    }

    @Test
    @DisplayName("getPrimitiveType() serves concurrent callers correctly and consistently")
    void test_GetPrimitiveType_ConcurrentInvocation() throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final PrimitiveDatatype[] types = allDatatypes();
        final List<PrimitiveDatatype> requests = new ArrayList<>(Arrays.asList(types));
        // request every datatype a second time so that results can be compared across threads
        requests.addAll(Arrays.asList(types));
        final ExecutorService pool = Executors.newFixedThreadPool(Math.min(requests.size(), 8));
        final List<Future<TypeName>> futures = new ArrayList<>();
        try {
            for (final PrimitiveDatatype request : requests) {
                futures.add(pool.submit(() -> fixture.getPrimitiveType(request)));
            }
            final List<TypeName> results = new ArrayList<>();
            for (final Future<TypeName> future : futures) {
                results.add(future.get(30, TimeUnit.SECONDS));
            }
            // then: no thread failed and equal requests yielded equal results
            assertThat(results).hasSize(requests.size());
            for (final TypeName result : results) {
                assertThat(result).isNotNull();
            }
            for (int i = 0; i < types.length; i++) {
                assertThat(results.get(i + types.length)).as("datatype %s must be mapped identically for both threads", types[i]).isEqualTo(results.get(i));
            }
        } finally {
            pool.shutdownNow();
        }
        verify(contextProvider, atLeastOnce()).getFhirVersion();
    }

    @Test
    @DisplayName("getPrimitiveType() reports the unsupported release to every concurrent caller")
    void test_GetPrimitiveType_ConcurrentUnsupportedVersion() throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(unsupportedFhirVersion()));
        final int threadCount = 4;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final List<Future<TypeName>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                futures.add(pool.submit(() -> fixture.getPrimitiveType(primitiveDatatype)));
            }
            // when / then: every thread observes the domain exception, never a half-built locator
            for (final Future<TypeName> future : futures) {
                final Throwable cause;
                try {
                    future.get(30, TimeUnit.SECONDS);
                    throw new AssertionError("expected the concurrent invocation to fail");
                } catch (final ExecutionException expected) {
                    cause = expected.getCause();
                }
                assertThat(cause).isInstanceOf(UnsupportedFHIRVersionException.class);
            }
        } finally {
            pool.shutdownNow();
        }
    }
}