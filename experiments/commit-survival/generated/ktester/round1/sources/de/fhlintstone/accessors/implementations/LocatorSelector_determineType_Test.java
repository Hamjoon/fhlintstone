package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.net.URI;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedConstruction;
import com.palantir.javapoet.TypeName;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_determineType_Test {

    /**
     * A structure definition reference of a well known R4 resource.
     */
    private static final URI PATIENT_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");

    /**
     * A structure definition reference of another well known R4 resource.
     */
    private static final URI OBSERVATION_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");

    @Mock
    private IContextProvider contextProvider;

    @InjectMocks
    private LocatorSelector selector;

    /**
     * A relative (non absolute) structure definition style reference.
     */
    private static final URI RELATIVE_OBSERVATION_URI = URI.create("StructureDefinition/Observation");

    /**
     * A reference whose resource type has no corresponding framework type.
     */
    private static final URI UNKNOWN_RESOURCE_URI = URI.create("http://hl7.org/fhir/StructureDefinition/UnknownResource");

    /**
     * An empty URI - boundary condition.
     */
    private static final URI EMPTY_URI = URI.create("");

    /**
     * An opaque URI carrying query and fragment parts.
     */
    private static final URI OPAQUE_URI = URI.create("opaque:name-with-query?a=b#frag");

    /**
     * A structured URI with percent encoding, query and fragment parts.
     */
    private static final URI ENCODED_URI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient%20name?_id=1#entry");

    /**
     * A representative framework type used as delegation result.
     */
    private static final TypeName STRING_TYPE_NAME = TypeName.get(String.class);

    /**
     * Plain {@link URI} subtype - proves that subclasses are accepted without additional checks.
     */
//     private static final class ExtendedStructureDefinitionUri extends URI {

        private static final long serialVersionUID = 1L;

        ExtendedStructureDefinitionUri() {
            super("http://hl7.org/fhir/StructureDefinition/Patient");
        }
    }

    /**
     * {@link URI} whose accessors fail - proves that the argument is never inspected.
     */
//     private static final class BlindUri extends URI {

        private static final long serialVersionUID = 1L;

        BlindUri() {
            super("http://hl7.org/fhir/StructureDefinition/Patient");
        }

        @Override
        public String toString() {
            throw new UnsupportedOperationException("LocatorSelector must not inspect the URI");
        }

        @Override
        public String getPath() {
            throw new UnsupportedOperationException("LocatorSelector must not inspect the URI");
        }
    }

    /**
     * Supplies the delegation scenarios of {@link #testDetermineType_delegatesToTheReleaseSpecificLocator}.
     */
    static Stream<Arguments> delegationScenarios() {
        return Stream.of(// absolute, well known resource
        Arguments.of(PATIENT_URI, Optional.<TypeName>of(STRING_TYPE_NAME)), // relative reference - the selector performs no preprocessing
        Arguments.of(RELATIVE_OBSERVATION_URI, Optional.<TypeName>of(STRING_TYPE_NAME)), // unknown resource - empty Optional instead of null
        Arguments.of(UNKNOWN_RESOURCE_URI, Optional.<TypeName>empty()));
    }

    /**
     * Creates an additional {@link LocatorSelector} bound to the given context provider.
     *
     * <p>
     * The class under test obtains its context provider through dependency injection, therefore the
     * helper first looks for a suitable constructor and falls back to reflective field injection. This
     * keeps the tests independent of the concrete injection strategy without touching private members
     * of the focal method itself.
     */
    private static LocatorSelector newSelector(final IContextProvider contextProvider) {
        try {
            for (final Constructor<?> constructor : LocatorSelector.class.getDeclaredConstructors()) {
                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                if (parameterTypes.length == 1 && IContextProvider.class.isAssignableFrom(parameterTypes[0])) {
                    constructor.setAccessible(true);
                    return instantiate(constructor, contextProvider);
                }
            }
            final Constructor<LocatorSelector> defaultConstructor = LocatorSelector.class.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            final LocatorSelector instance = instantiate(defaultConstructor);
            for (final Field field : LocatorSelector.class.getDeclaredFields()) {
                if (IContextProvider.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    field.set(instance, contextProvider);
                    return instance;
                }
            }
            throw new IllegalStateException("LocatorSelector provides no injection point for IContextProvider");
        } catch (final ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to create a LocatorSelector instance for testing", exception);
        }
    }

    /**
     * Invokes the given constructor and rethrows the original cause of a failing instantiation.
     */
    private static LocatorSelector instantiate(final Constructor<?> constructor, final Object... arguments) throws ReflectiveOperationException {
        try {
            return (LocatorSelector) constructor.newInstance(arguments);
        } catch (final InvocationTargetException exception) {
            final Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw new IllegalStateException(cause);
        }
    }

    @Test
    void test_determineType_R4() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final var result = selector.determineType(PATIENT_URI);
        // then
        assertAll("determineType returns an Optional for a supported release", () -> assertThat(result).isNotNull(), () -> assertThat(result).isInstanceOf(Optional.class));
    }

    @Test
    void test_determineType_R4_doesNotThrow() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when / then
        assertDoesNotThrow(() -> selector.determineType(OBSERVATION_URI));
    }

    @Test
    void test_determineType_cachesUnderlyingLocator() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        selector.determineType(PATIENT_URI);
        selector.determineType(OBSERVATION_URI);
        selector.determineType(PATIENT_URI);
        // then - the release dependent locator is memoized, the version is queried only once
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    void test_determineType_UnsupportedVersion() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // when / then
        assertThrows(UnsupportedFHIRVersionException.class, () -> selector.determineType(PATIENT_URI));
    }

    @Test
    void test_determineType_UninitializedContext() {
        // given
        when(contextProvider.getFhirVersion()).thenThrow(IllegalStateException.class);
        // when / then
        assertThrows(IllegalStateException.class, () -> selector.determineType(PATIENT_URI));
    }

    @Test
    void test_determineType_MissingVersion() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // when / then
        assertThrows(NoSuchElementException.class, () -> selector.determineType(PATIENT_URI));
    }

    @Test
    void test_determineType_QueriesContextProvider() {
        // given
        final var contextProviderMock = mock(IContextProvider.class);
        when(contextProviderMock.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final var localSelector = new LocatorSelector(contextProviderMock);
        // when
        localSelector.determineType(PATIENT_URI);
        // then
        verify(contextProviderMock, times(1)).getFhirVersion();
    }

    /**
     * Supported release (R4): the memoized supplier creates exactly one {@link FrameworkTypeLocatorR4}
     * and forwards the URI verbatim. Depending on the URI the delegate answers with a mapped type or
     * with {@link Optional#empty()} - the selector never returns {@literal null} nor throws.
     */
    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("delegationScenarios")
    void testDetermineType_delegatesToTheReleaseSpecificLocator(final URI resourceUri, final Optional<TypeName> delegateResult) {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineType(any())).thenReturn(delegateResult))) {
            // when
            final Optional<TypeName> result = selector.determineType(resourceUri);
            // then
            assertAll("the URI is delegated to a freshly created R4 locator", () -> assertThat(result).isNotNull(), () -> assertThat(result).isInstanceOf(Optional.class), () -> assertThat(result).isEqualTo(delegateResult), () -> assertThat(constructions.constructed()).hasSize(1), () -> verify(constructions.constructed().get(0)).determineType(same(resourceUri)));
        }
    }

    /**
     * Null URI boundary condition: {@code determineType} contains no defensive check, the {@literal null}
     * reference is handed to the delegate unchanged.
     */
    @Test
    void testDetermineType_passesNullResourceUriThrough() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineType(any())).thenReturn(Optional.empty()))) {
            // when
            final Optional<TypeName> result = selector.determineType(null);
            // then
            assertAll("the null URI is forwarded without any defensive check", () -> assertThat(result).isNotNull(), () -> assertThat(constructions.constructed()).hasSize(1), () -> verify(constructions.constructed().get(0)).determineType(isNull()));
        }
    }

    /**
     * Empty, opaque, percent encoded URIs and {@link URI} subtypes are accepted and transported
     * byte-for-byte to the delegate (identity check).
     */
    @Test
    void testDetermineType_forwardsStructuredAndOpaqueUrisUnchanged() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final List<URI> uris = Arrays.asList(EMPTY_URI, OPAQUE_URI, ENCODED_URI, new ExtendedStructureDefinitionUri());
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineType(any())).thenReturn(Optional.of(STRING_TYPE_NAME)))) {
            // when / then - no exception, no normalization, no re-parsing
            for (final URI uri : uris) {
                assertThat(selector.determineType(uri)).isEqualTo(Optional.of(STRING_TYPE_NAME));
            }
            // then - the very same instances reached the single memoized delegate
            final FrameworkTypeLocatorR4 delegate = constructions.constructed().get(0);
            for (final URI uri : uris) {
                verify(delegate).determineType(same(uri));
            }
        }
    }

    /**
     * A {@link URI} whose accessors fail proves that the selector never inspects the argument before
     * delegating it.
     */
    @Test
    void testDetermineType_doesNotInspectTheSuppliedUri() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final URI blindUri = new BlindUri();
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineType(any())).thenReturn(Optional.of(STRING_TYPE_NAME)))) {
            // when
            final Optional<TypeName> result = selector.determineType(blindUri);
            // then
            assertAll("the URI object is forwarded verbatim", () -> assertThat(result).isEqualTo(Optional.of(STRING_TYPE_NAME)), () -> verify(constructions.constructed().get(0)).determineType(same(blindUri)));
        }
    }

    /**
     * Every release other than R4 falls into the {@code default} branch of the switch inside the
     * memoized supplier (this includes DSTU2, DSTU3, R4B and R5) and is rejected with the dedicated
     * unchecked exception.
     */
    @ParameterizedTest(name = "[{index}] rejects {0}")
    @EnumSource(value = FhirVersionEnum.class, mode = EnumSource.Mode.EXCLUDE, names = "R4")
    void testDetermineType_rejectsUnsupportedFhirVersions(final FhirVersionEnum version) {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(version));
        // when
        final UnsupportedFHIRVersionException thrown = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.determineType(PATIENT_URI));
        // then - dedicated, unchecked exception carrying the offending version
        assertAll("unsupported releases are rejected lazily and explicitly", () -> assertThat(thrown).isInstanceOf(UnsupportedFHIRVersionException.class), () -> assertThat(thrown).isInstanceOf(RuntimeException.class), () -> assertThat(thrown).hasMessageContaining(version.name()));
    }

    /**
     * Failures are never memoized: each invocation re-resolves the version and reports the currently
     * configured (unsupported) release again.
     */
    @Test
    void testDetermineType_reportsCurrentVersionOnEveryRejection() {
        // given - first call sees R5, second call sees DSTU3
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5)).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // when / then
        final UnsupportedFHIRVersionException first = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.determineType(PATIENT_URI));
        final UnsupportedFHIRVersionException second = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.determineType(PATIENT_URI));
        assertAll("the supplier is re-evaluated after a failed computation", () -> assertThat(first).hasMessageContaining(FhirVersionEnum.R5.name()), () -> assertThat(second).hasMessageContaining(FhirVersionEnum.DSTU3.name()), () -> verify(contextProvider, times(2)).getFhirVersion());
    }

    /**
     * The context provider cannot supply any version: {@code Optional.orElseThrow()} aborts the supplier
     * with {@link NoSuchElementException} (not with the domain exception).
     */
    @Test
    void testDetermineType_missingFhirVersionRaisesNoSuchElement() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // when / then
        assertThrows(NoSuchElementException.class, () -> selector.determineType(PATIENT_URI));
        verify(contextProvider, times(1)).getFhirVersion();
    }

    /**
     * A failure of the context provider while querying the FHIR version is not translated into a domain
     * exception - the very same runtime exception bubbles up untouched.
     */
    @Test
    void testDetermineType_propagatesContextProviderFailureUnchanged() {
        // given
        final IllegalStateException failure = new IllegalStateException("FHIR context not initialized");
        when(contextProvider.getFhirVersion()).thenThrow(failure);
        // when
        final IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> selector.determineType(PATIENT_URI));
        // then
        assertAll("the raw runtime exception is propagated", () -> assertThat(thrown).isSameAs(failure), () -> assertThat(thrown).hasMessage("FHIR context not initialized"));
    }

    /**
     * Missing injected context provider: the supplier dereferences a {@literal null} provider and fails
     * with a {@link NullPointerException} instead of a meaningful domain exception.
     */
    @Test
    void testDetermineType_withoutInjectedContextProviderRaisesNullPointer() {
        // given
        final LocatorSelector orphanSelector = newSelector(null);
        // when / then
        assertThrows(NullPointerException.class, () -> orphanSelector.determineType(OBSERVATION_URI));
    }

    /**
     * Transient context failure: because Guava's {@code Suppliers.memoize} discards failed computations,
     * the selector recovers as soon as the context becomes available.
     */
    @Test
    void testDetermineType_recoversAfterTransientContextFailures() {
        // given - two failures followed by a healthy context
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("first failure")).thenThrow(new IllegalStateException("second failure")).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when / then - the first two invocations fail ...
        assertThrows(IllegalStateException.class, () -> selector.determineType(PATIENT_URI));
        assertThrows(IllegalStateException.class, () -> selector.determineType(PATIENT_URI));
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineType(any())).thenReturn(Optional.of(STRING_TYPE_NAME)))) {
            // ... the third invocation succeeds and builds the locator
            assertThat(selector.determineType(PATIENT_URI)).isEqualTo(Optional.of(STRING_TYPE_NAME));
            assertThat(constructions.constructed()).hasSize(1);
        }
        verify(contextProvider, times(3)).getFhirVersion();
    }

    /**
     * Persistent context failure: every invocation re-attempts locator creation (no negative caching).
     */
    @Test
    void testDetermineType_neverCachesFailedLocatorCreation() {
        // given
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("still broken"));
        // when / then
        assertThrows(IllegalStateException.class, () -> selector.determineType(PATIENT_URI));
        assertThrows(IllegalStateException.class, () -> selector.determineType(PATIENT_URI));
        verify(contextProvider, times(2)).getFhirVersion();
    }

    /**
     * Unchecked exceptions raised by the delegated R4 locator reach the caller unwrapped - the selector
     * adds no error handling around the delegation.
     */
    @Test
    void testDetermineType_propagatesDelegateExceptionsUnwrapped() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final IllegalArgumentException failure = new IllegalArgumentException("malformed structure definition URI");
        try (final MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineType(any())).thenThrow(failure))) {
            // when
            final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> selector.determineType(URI.create("http://hl7.org/fhir/StructureDefinition///Patient")));
            // then
            assertThat(thrown).isSameAs(failure);
        }
    }

    /**
     * Contract violation of the delegate: a {@literal null} result is returned as-is, the selector
     * performs no null normalization towards {@link Optional#empty()}.
     */
    @Test
    void testDetermineType_returnsNullWhenDelegateReturnsNull() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        try (final MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineType(any())).thenReturn(null))) {
            // when / then
            assertThat(selector.determineType(PATIENT_URI)).isNull();
        }
    }

    /**
     * Failure during instantiation of the R4 locator (not during version resolution) surfaces to the
     * caller and remains retryable.
     */
    @Test
    void testDetermineType_propagatesLocatorConstructionFailures() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when / then - the construction phase fails
        try (final MockedConstruction<FrameworkTypeLocatorR4> ignored = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> {
            throw new IllegalStateException("locator cannot be built");
        })) {
            assertThrows(IllegalStateException.class, () -> selector.determineType(PATIENT_URI));
        }
        // then - the failure is not cached, a subsequent call re-attempts the construction
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineType(any())).thenReturn(Optional.of(STRING_TYPE_NAME)))) {
            assertThat(selector.determineType(PATIENT_URI)).isEqualTo(Optional.of(STRING_TYPE_NAME));
            assertThat(constructions.constructed()).hasSize(1);
        }
    }

    /**
     * Fatal {@link Error}s from the delegate are not swallowed and the memoized locator stays cached.
     */
    @Test
    void testDetermineType_propagatesErrorsRaisedByDelegate() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final StackOverflowError error = new StackOverflowError("simulated delegate failure");
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineType(any())).thenThrow(error).thenReturn(Optional.of(STRING_TYPE_NAME)))) {
            // when - the Error is propagated as-is
            final StackOverflowError thrown = assertThrows(StackOverflowError.class, () -> selector.determineType(PATIENT_URI));
            // then - the same locator instance serves the next call (still cached)
            assertThat(thrown).isSameAs(error);
            assertThat(selector.determineType(PATIENT_URI)).isEqualTo(Optional.of(STRING_TYPE_NAME));
            assertThat(constructions.constructed()).hasSize(1);
            verify(constructions.constructed().get(0), times(2)).determineType(any());
        }
    }

    /**
     * A successful locator creation freezes the resolved version: later context changes are ignored and
     * the very same delegate instance serves all URIs.
     */
    @Test
    void testDetermineType_freezesResolvedVersionAfterSuccessfulCreation() {
        // given - R4 first, R5 afterwards
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4)).thenReturn(Optional.of(FhirVersionEnum.R5));
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineType(any())).thenReturn(Optional.of(STRING_TYPE_NAME)))) {
            // when
            final Optional<TypeName> first = selector.determineType(PATIENT_URI);
            final Optional<TypeName> second = selector.determineType(OBSERVATION_URI);
            // then - no UnsupportedFHIRVersionException, a single locator handles both URIs
            assertAll("the successful computation is memoized", () -> assertThat(first).isEqualTo(Optional.of(STRING_TYPE_NAME)), () -> assertThat(second).isEqualTo(Optional.of(STRING_TYPE_NAME)), () -> assertThat(constructions.constructed()).hasSize(1), () -> verify(constructions.constructed().get(0)).determineType(same(PATIENT_URI)), () -> verify(constructions.constructed().get(0)).determineType(same(OBSERVATION_URI)));
        }
        verify(contextProvider, times(1)).getFhirVersion();
    }

    /**
     * Two {@link LocatorSelector} instances resolve their locators independently - the memoized state is
     * per instance, not shared globally.
     */
    @Test
    void testDetermineType_memoizesIndependentlyPerInstance() {
        // given
        final IContextProvider r4Provider = mock(IContextProvider.class);
        final IContextProvider r5Provider = mock(IContextProvider.class);
        when(r4Provider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        when(r5Provider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        final LocatorSelector r4Selector = newSelector(r4Provider);
        final LocatorSelector r5Selector = newSelector(r5Provider);
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineType(any())).thenReturn(Optional.of(STRING_TYPE_NAME)))) {
            // when / then
            assertAll("each instance owns its own memoized locator", () -> assertThat(r4Selector.determineType(PATIENT_URI)).isEqualTo(Optional.of(STRING_TYPE_NAME)), () -> assertThat(assertThrows(UnsupportedFHIRVersionException.class, () -> r5Selector.determineType(PATIENT_URI))).hasMessageContaining(FhirVersionEnum.R5.name()), () -> assertThat(constructions.constructed()).hasSize(1));
        }
        verify(r4Provider, times(1)).getFhirVersion();
        verify(r5Provider, times(1)).getFhirVersion();
    }

    /**
     * The supplier is lazy: constructing the selector neither resolves the version nor validates it.
     */
    @Test
    void testDetermineType_defersLocatorResolutionUntilFirstInvocation() {
        // given - an unsupported version is already configured
        final IContextProvider provider = mock(IContextProvider.class);
        when(provider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        // when - construction alone must not fail nor touch the context provider
        final LocatorSelector lazySelector = assertDoesNotThrow(() -> newSelector(provider));
        verifyNoInteractions(provider);
        // then - the version is resolved (and rejected) on the first determineType call
        assertThrows(UnsupportedFHIRVersionException.class, () -> lazySelector.determineType(PATIENT_URI));
        verify(provider, times(1)).getFhirVersion();
    }

    /**
     * Thread safety of the memoized supplier: concurrent callers trigger exactly one locator creation
     * and all of them receive equivalent results.
     */
    @Test
    void testDetermineType_memoizesLocatorUnderConcurrentAccess() throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final int threadCount = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startSignal = new CountDownLatch(1);
        try (final MockedConstruction<FrameworkTypeLocatorR4> constructions = mockConstruction(FrameworkTypeLocatorR4.class, (locator, context) -> when(locator.determineType(any())).thenReturn(Optional.of(STRING_TYPE_NAME)))) {
            final List<Future<Optional<TypeName>>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    startSignal.await();
                    return selector.determineType(PATIENT_URI);
                }));
            }
            startSignal.countDown();
            // when / then - every thread gets an equivalent result without exceptions
            for (final Future<Optional<TypeName>> future : futures) {
                assertThat(future.get(10, TimeUnit.SECONDS)).isEqualTo(Optional.of(STRING_TYPE_NAME));
            }
            assertThat(constructions.constructed()).hasSize(1);
        } finally {
            executor.shutdownNow();
        }
        verify(contextProvider, times(1)).getFhirVersion();
    }
}