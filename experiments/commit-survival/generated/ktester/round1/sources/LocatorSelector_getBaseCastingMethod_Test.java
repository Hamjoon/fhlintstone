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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.catchThrowable;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_getBaseCastingMethod_Test {

    /**
     * Any framework type is sufficient, the target type is passed through to the delegate.
     */
    private static final TypeName TARGET_TYPE = ClassName.get(org.hl7.fhir.r4.model.Base.class);

    private IContextProvider contextProvider;

    private LocatorSelector selector;

    /**
     * Primitive {@code int} - simplest possible target type.
     */
    private static final TypeName PRIMITIVE_INT_TYPE = TypeName.get(int.class);

    /**
     * Boxed {@link Integer} - boundary between primitive and object types.
     */
    private static final TypeName BOXED_INTEGER_TYPE = TypeName.get(Integer.class);

    /**
     * Plain {@link String} type, used for the "read only context" scenario.
     */
    private static final TypeName STRING_TYPE = TypeName.get(String.class);

    /**
     * Special JavaPoet type name - must not trigger any special handling.
     */
    private static final TypeName VOID_TYPE = TypeName.get(void.class);

    /**
     * A FHIR release that is not supported by the locator under test.
     */
    private static final FhirVersionEnum UNSUPPORTED_FHIR_VERSION = FhirVersionEnum.DSTU3;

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

    /**
     * Target types used by {@link #test_getBaseCastingMethod_R4(String, TypeName)}.
     */
    static Stream<Arguments> r4TargetTypes() {
        return Stream.of(// primitive type -> the delegate answers with the base casting method name
        Arguments.of("primitive int", PRIMITIVE_INT_TYPE), // boxed primitive -> passed through unchanged
        Arguments.of("boxed java.lang.Integer", BOXED_INTEGER_TYPE), // complex model type -> no base casting method, delegate answers empty
        Arguments.of("complex model type", TARGET_TYPE), // special JavaPoet type name -> no special handling, no NPE
        Arguments.of("TypeName.VOID", VOID_TYPE));
    }

//     @Test
//     @DisplayName("getBaseCastingMethod() resolves the release dependent locator for R4")
//     void test_getBaseCastingMethod_R4() {
//         // given
//         when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
//         // when
//         final Optional<String> castingMethod = selector.getBaseCastingMethod(targetType);
//         // then
//         assertThat(castingMethod).describedAs("result for target type '%s' must not be null", description).isNotNull();
//         castingMethod.ifPresent(method -> assertThat(method).isNotEmpty());
//         verify(contextProvider).getFhirVersion();
//     }

    @Test
    @DisplayName("getBaseCastingMethod() creates the release dependent locator lazily and caches it")
    void test_getBaseCastingMethod_isLazyAndCached() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when - several invocations with different target types
        final Optional<String> first = selector.getBaseCastingMethod(PRIMITIVE_INT_TYPE);
        final Optional<String> second = selector.getBaseCastingMethod(STRING_TYPE);
        final Optional<String> third = selector.getBaseCastingMethod(VOID_TYPE);
        // then - the FHIR version is queried only once because the locator is memoized
        verify(contextProvider, times(1)).getFhirVersion();
        assertThat(first).isNotNull();
        assertThat(second).isNotNull();
        assertThat(third).isNotNull();
    }

    @Test
    @DisplayName("getBaseCastingMethod() fails for an unsupported FHIR version")
    void test_getBaseCastingMethod_unsupportedVersion() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(UNSUPPORTED_FHIR_VERSION));
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.getBaseCastingMethod(PRIMITIVE_INT_TYPE));
        verify(contextProvider).getFhirVersion();
    }

    @Test
    @DisplayName("getBaseCastingMethod() fails if the FHIR context has not been initialized")
    void test_getBaseCastingMethod_uninitializedContext() {
        // given
        when(contextProvider.getFhirVersion()).thenThrow(new IllegalStateException("FHIR context has not been initialized"));
        // when / then
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> selector.getBaseCastingMethod(TARGET_TYPE));
    }

    @Test
    @DisplayName("getBaseCastingMethod() fails if the FHIR version is unknown")
    void test_getBaseCastingMethod_missingVersion() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // when / then
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.getBaseCastingMethod(PRIMITIVE_INT_TYPE));
        verify(contextProvider).getFhirVersion();
    }

    /**
     * Scenario: repeated queries for the very same target type deliver a stable result, i.e. the
     * facade is stateless besides the memoized locator.
     */
    @Test
    @DisplayName("getBaseCastingMethod() returns a stable result for repeated identical queries")
    void test_getBaseCastingMethod_R4_isStableForRepeatedQueries() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final Optional<String> first = selector.getBaseCastingMethod(PRIMITIVE_INT_TYPE);
        final Optional<String> second = selector.getBaseCastingMethod(PRIMITIVE_INT_TYPE);
        // then
        assertThat(second).isEqualTo(first);
        verify(contextProvider, times(1)).getFhirVersion();
    }

    /**
     * Scenario (legacy release): DSTU3 must be rejected through the default branch of the switch.
     */
    @Test
    @DisplayName("getBaseCastingMethod() fails for the legacy FHIR version DSTU3")
    void test_getBaseCastingMethod_dstu3IsRejected() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.getBaseCastingMethod(PRIMITIVE_INT_TYPE));
    }

    /**
     * Scenario: {@code Suppliers.memoize} does not cache failed evaluations. Therefore a call that
     * failed because of an unsupported version is re-evaluated later on and may succeed once the
     * context provides a supported version.
     */
    @Test
    @DisplayName("getBaseCastingMethod() does not cache a failed supplier evaluation")
    void test_getBaseCastingMethod_failureIsNotCached() {
        // given - first lookup reports an unsupported version, second one reports R4
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3)).thenReturn(Optional.of(FhirVersionEnum.R4));
        // expect - the first call fails ...
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.getBaseCastingMethod(PRIMITIVE_INT_TYPE));
        // ... while the second call re-executes the supplier and delegates successfully
        final Optional<String> castingMethod = selector.getBaseCastingMethod(PRIMITIVE_INT_TYPE);
        assertThat(castingMethod).isNotNull();
        verify(contextProvider, times(2)).getFhirVersion();
    }

    /**
     * Scenario: the memoized locator is stable. Changing the FHIR version reported by the context
     * provider after the first successful resolution must not influence later delegations and must
     * not raise an {@link UnsupportedFHIRVersionException}.
     */
    @Test
    @DisplayName("getBaseCastingMethod() ignores a later change of the FHIR version")
    void test_getBaseCastingMethod_memoizedLocatorIgnoresLaterVersionChange() {
        // given - the version is read dynamically so it can be mutated during the test
        final AtomicReference<FhirVersionEnum> currentVersion = new AtomicReference<>(FhirVersionEnum.R4);
        when(contextProvider.getFhirVersion()).thenAnswer(invocation -> Optional.of(currentVersion.get()));
        // when - resolve once with R4 ...
        final Optional<String> beforeChange = selector.getBaseCastingMethod(PRIMITIVE_INT_TYPE);
        // ... and afterwards report an unsupported version
        currentVersion.set(FhirVersionEnum.R5);
        final Optional<String> afterChange = selector.getBaseCastingMethod(PRIMITIVE_INT_TYPE);
        // then - the already memoized locator keeps answering, the version is read only once
        assertThat(afterChange).isEqualTo(beforeChange);
        verify(contextProvider, times(1)).getFhirVersion();
    }

    /**
     * Scenario (null-safety boundary): a {@code null} target type is forwarded untouched. Whatever
     * the underlying locator does with it (typically a {@link NullPointerException}) is propagated
     * unchanged - the facade adds no wrapping, no default value and no empty {@link Optional}.
     */
    @Test
    @DisplayName("getBaseCastingMethod() forwards a null target type without translating failures")
    void test_getBaseCastingMethod_nullTargetType() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final Throwable thrown = catchThrowable(() -> selector.getBaseCastingMethod(null));
        // then - any failure comes from the delegate, never from the facade itself
        assertThat(thrown).describedAs("the facade must not translate the delegate's behaviour").isNotInstanceOf(UnsupportedFHIRVersionException.class).isNotInstanceOf(NoSuchElementException.class);
    }

    /**
     * Scenario: the collaborator was never injected. The supplier dereferences the null provider,
     * hence a plain {@link NullPointerException} surfaces - neither an
     * {@link UnsupportedFHIRVersionException} nor a {@link NoSuchElementException} is produced.
     */
    @Test
    @DisplayName("getBaseCastingMethod() fails with NPE if no context provider is available")
    void test_getBaseCastingMethod_withoutContextProvider() {
        // given - a selector whose collaborator reference is null
        // when / then
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> new LocatorSelector(null).getBaseCastingMethod(PRIMITIVE_INT_TYPE));
    }

    /**
     * Scenario: infrastructure failure of the context provider. The very same exception instance
     * bubbles up - the facade performs no exception translation whatsoever.
     */
    @Test
    @DisplayName("getBaseCastingMethod() propagates a runtime failure of the context provider as-is")
    void test_getBaseCastingMethod_contextProviderThrows() {
        // given
        final IllegalStateException failure = new IllegalStateException("FHIR version could not be determined");
        when(contextProvider.getFhirVersion()).thenThrow(failure);
        // when / then
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> selector.getBaseCastingMethod(PRIMITIVE_INT_TYPE)).isSameAs(failure);
    }

    /**
     * Scenario: the context provider violates its contract and returns {@code null} instead of an
     * {@link Optional}. The eager {@code orElseThrow()} dereference fails with NPE, proving that no
     * defensive pre-check for a null {@link Optional} exists.
     */
    @Test
    @DisplayName("getBaseCastingMethod() fails with NPE if the provider returns a null Optional")
    void test_getBaseCastingMethod_nullOptionalFromContextProvider() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(null);
        // when / then
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> selector.getBaseCastingMethod(BOXED_INTEGER_TYPE));
    }

    /**
     * Scenario: the provider rejects the read with an {@link UnsupportedOperationException}. The
     * exception propagates unchanged, no locator instance is created and - because the failed
     * evaluation is not memoized - a later corrected call still succeeds.
     */
    @Test
    @DisplayName("getBaseCastingMethod() propagates UnsupportedOperationException and retries later")
    void test_getBaseCastingMethod_readOnlyContext() {
        // given - first lookup is rejected, the second one delivers a supported version
        when(contextProvider.getFhirVersion()).thenThrow(new UnsupportedOperationException("read-only context")).thenReturn(Optional.of(FhirVersionEnum.R4));
        // expect - the rejection is not translated ...
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> selector.getBaseCastingMethod(STRING_TYPE));
        // ... and the supplier is evaluated again on the next call
        final Optional<String> castingMethod = selector.getBaseCastingMethod(STRING_TYPE);
        assertThat(castingMethod).isNotNull();
        verify(contextProvider, times(2)).getFhirVersion();
    }
}