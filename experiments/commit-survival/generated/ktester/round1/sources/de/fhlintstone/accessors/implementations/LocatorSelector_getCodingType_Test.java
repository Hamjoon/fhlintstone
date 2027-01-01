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
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import java.util.NoSuchElementException;
import org.hl7.fhir.r4.model.Coding;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MockitoExtension.class)
class LocatorSelector_getCodingType_Test {

    /**
     * Shared dependency: provides the FHIR version to the class under test.
     */
    private IContextProvider contextProvider;

    /**
     * The object under test.
     */
    private LocatorSelector selector;

    @BeforeEach
    void setupBeforeEach() {
        // given: a mocked context provider and a fresh selector instance
        contextProvider = mock(IContextProvider.class);
        selector = new LocatorSelector(contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        selector = null;
        contextProvider = null;
    }

    /**
     * The JavaPoet type that the R4 locator is expected to report for the {@code Coding} data type.
     */
    private static TypeName expectedCodingType() {
        return ClassName.get(Coding.class);
    }

    /**
     * Asserts that the supplied exception reports the rejected FHIR release. The exact wording of
     * the message is not part of the public contract, therefore both the enum constant name and
     * the textual representation of the enum value are accepted.
     */
    private static void assertThatReleaseIsReported(final UnsupportedFHIRVersionException exception, final FhirVersionEnum version) {
        final String message = String.valueOf(exception.getMessage());
        assertThat(message).as("Exception message must not be empty").isNotEmpty();
        assertThat(message.contains(version.name()) || message.contains(String.valueOf(version))).as("Exception must reference the rejected release <%s>", version).isTrue();
    }

    @Test
    @DisplayName("getCodingType() resolves the R4 Coding type")
    void test_GetCodingType_R4() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final TypeName codingType = selector.getCodingType();
        // then
        assertThat(codingType).isEqualTo(ClassName.get(org.hl7.fhir.r4.model.Coding.class));
        verify(contextProvider).getFhirVersion();
    }

    @Test
    @DisplayName("getCodingType() delivers a stable result although the locator is memoized")
    void test_GetCodingType_IsStable() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final TypeName firstCall = selector.getCodingType();
        final TypeName secondCall = selector.getCodingType();
        // then
        assertThat(secondCall).isEqualTo(firstCall);
        assertThat(secondCall).isEqualTo(ClassName.get(org.hl7.fhir.r4.model.Coding.class));
    }

    @Test
    @DisplayName("getCodingType() fails if the context has not been initialized")
    void test_UninitializedContext() {
        // given
        when(contextProvider.getFhirVersion()).thenThrow(IllegalStateException.class);
        // when / then
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> selector.getCodingType());
    }

    @Test
    @DisplayName("getCodingType() fails for unsupported FHIR releases")
    void test_UnsupportedVersion() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.getCodingType());
    }

    @Test
    @DisplayName("getCodingType() delivers a valid, non-empty JavaPoet type for the R4 branch")
    void test_GetCodingType_R4_ReturnsUsableTypeName() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final TypeName returnedValue = selector.getCodingType();
        // then: the delegated result is a usable, reflexive equal type referring to 'Coding'
        assertThat(returnedValue).isNotNull();
        assertThat(returnedValue).isEqualTo(returnedValue);
        assertThat(returnedValue == returnedValue).isTrue();
        assertThat(returnedValue.toString()).contains("Coding");
    }

    @Test
    @DisplayName("getCodingType() reads the FHIR version from the context provider exactly once")
    void test_GetCodingType_R4_ReadsVersionExactlyOnce() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        selector.getCodingType();
        // then: the lambda body of the memoized supplier was executed exactly once
        verify(contextProvider, times(1)).getFhirVersion();
        verify(contextProvider, atLeastOnce()).getFhirVersion();
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @EnumSource(value = FhirVersionEnum.class, mode = EnumSource.Mode.EXCLUDE, names = "R4")
    @DisplayName("getCodingType() rejects every FHIR release that is not R4")
    void test_GetCodingType_AllUnsupportedVersions(final FhirVersionEnum version) {
        // given: any release besides R4 (e.g. DSTU1, DSTU2, STU3, R4B, R5)
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(version));
        // when
        final UnsupportedFHIRVersionException exception = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.getCodingType());
        // then: the default branch is taken and the offending release is reported
        assertThatReleaseIsReported(exception, version);
    }

    @Test
    @DisplayName("getCodingType() fails for the legacy release DSTU2")
    void test_GetCodingType_LegacyDstu2_IsRejected() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU2));
        // when
        final UnsupportedFHIRVersionException exception = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.getCodingType());
        // then
        assertThatReleaseIsReported(exception, FhirVersionEnum.DSTU2);
    }

    @Test
    @DisplayName("getCodingType() fails for the newer release R5 which is not implemented yet")
    void test_GetCodingType_FutureReleaseR5_IsRejected() {
        // given: TODO #15 - no locator for R5 exists yet, therefore resolution must fail fast
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        // when
        final UnsupportedFHIRVersionException exception = assertThrows(UnsupportedFHIRVersionException.class, () -> selector.getCodingType());
        // then
        assertThatReleaseIsReported(exception, FhirVersionEnum.R5);
    }

    @Test
    @DisplayName("getCodingType() fails if the context cannot deliver any FHIR version")
    void test_GetCodingType_MissingVersion() {
        // given: an empty optional aborts the supplier before the switch statement is reached
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        // when / then
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.getCodingType());
    }

    @Test
    @DisplayName("getCodingType() fails with a NullPointerException if the provider returns a null optional")
    void test_GetCodingType_NullVersionOptional() {
        // given: a misbehaving provider handing out 'null' instead of an optional instance
        when(contextProvider.getFhirVersion()).thenReturn(null);
        // when / then: documented current behaviour - the optional is dereferenced directly
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> selector.getCodingType());
    }

    @Test
    @DisplayName("getCodingType() treats a null-valued optional exactly like an absent version")
    void test_GetCodingType_EmptyOptionalBuiltFromNullValue() {
        // given: Optional.ofNullable(null) is semantically identical to Optional.empty()
        when(contextProvider.getFhirVersion()).thenReturn(Optional.ofNullable(null));
        // when / then: abort happens in orElseThrow(), no domain specific exception is raised
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.getCodingType());
    }

    @Test
    @DisplayName("getCodingType() delivers a stable result although the locator is memoized")
    void test_GetCodingType_IsMemoized() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        final TypeName firstCall = selector.getCodingType();
        final TypeName secondCall = selector.getCodingType();
        // then: the very same instance is cached and reused
        assertThat(secondCall).isSameAs(firstCall);
        assertThat(secondCall).isEqualTo(expectedCodingType());
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    @DisplayName("getCodingType() re-evaluates the supplier after a failed resolution")
    void test_GetCodingType_FailureIsNotCached() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU2));
        // when / then: Guava does not cache failed computations, so both calls fail
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.getCodingType());
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.getCodingType());
        // the supplier body was executed for every invocation
        verify(contextProvider, times(2)).getFhirVersion();
    }

//     @Test
//     @DisplayName("getCodingType() can succeed later although a previous resolution failed")
//     void test_GetCodingType_LazyResolutionCanSucceedAfterFailure() {
//         // given: first lookup reports an unsupported release, the following one reports R4
//         when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.STU3)).thenReturn(Optional.of(FhirVersionEnum.R4));
//         // expect: the first attempt fails ...
//         assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.getCodingType());
//         // ... but the lazy initialization is not poisoned and succeeds afterwards
//         assertThat(selector.getCodingType()).isEqualTo(expectedCodingType());
//     }

    @Test
    @DisplayName("getCodingType() forwards the request to the underlying R4 locator")
    void test_GetCodingType_DelegatesToR4Locator() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final FrameworkTypeLocatorR4 delegate = new FrameworkTypeLocatorR4(contextProvider);
        // when
        final TypeName codingType = selector.getCodingType();
        // then: identical to the delegated result and clearly distinct from other type accessors
        assertThat(codingType).isEqualTo(delegate.getCodingType());
        assertThat(codingType).isNotEqualTo(delegate.getBaseType());
        assertThat(codingType).isNotEqualTo(delegate.getPropertyType());
    }

    @Test
    @DisplayName("getCodingType() works without static initialization problems of the model classes")
    void test_GetCodingType_NoStaticInitializationProblems() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when / then: no UnsupportedOperationException / NoClassDefFoundError is triggered
        final TypeName codingType = selector.getCodingType();
        // the returned type is fully qualified and non-null
        assertThat(codingType).isNotNull();
        assertThat(codingType.isPrimitive()).isFalse();
        assertThat(codingType.toString()).contains(".");
    }

    @Test
    @DisplayName("getCodingType() fails with a NullPointerException if no context provider was injected")
    void test_GetCodingType_NullContextProvider() {
        // given: a selector whose injection point was left empty
        final LocatorSelector brokenSelector = new LocatorSelector(null);
        // when / then: getContextProvider() is dereferenced before any version lookup happens,
        // therefore an NPE (and not the domain specific exception) is propagated
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(brokenSelector::getCodingType);
    }

    @Test
    @DisplayName("getCodingType() keeps failing consistently for a permanently broken selector")
    void test_GetCodingType_BrokenSelectorFailsConsistently() {
        // given
        final LocatorSelector brokenSelector = new LocatorSelector(null);
        // when / then: nothing is cached for a failed computation, both calls behave identically
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(brokenSelector::getCodingType);
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(brokenSelector::getCodingType);
    }
}