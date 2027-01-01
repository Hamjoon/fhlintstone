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
package de.fhlintstone.process;

import ca.uhn.fhir.context.FhirVersionEnum;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
// Add other imports if necessary
import java.util.Optional;
import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import org.hl7.fhir.instance.model.api.IBase;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class ContextProvider_getFhirVersion_Test {

    private static IContextProvider sharedProvider;

    private ContextProvider provider;

    /**
     * Minimal functional interface so that arbitrary (also throwing) operations can be captured
     * without running into overloaded assertion API ambiguities.
     */
    @FunctionalInterface
    private interface Operation {

        void run() throws Throwable;
    }

    @BeforeAll
    static void setupBeforeAll() {
        // A single, immutable reference used as a "shared" fixture for all tests.
        sharedProvider = new ContextProvider();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for every test so that no state leaks between tests.
        provider = new ContextProvider();
    }

    @AfterEach
    void teardownAfterEach() {
        provider = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedProvider = null;
    }

    /**
     * Executes the given operation and returns the thrown {@link Throwable},
     * or {@literal null} if the operation completed without any exception.
     */
    private static Throwable invokeAndCapture(final Operation operation) {
        try {
            operation.run();
            return null;
        } catch (final Throwable throwable) {
            return throwable;
        }
    }

    /**
     * Asserts that a (possibly failing) sibling operation neither resets nor corrupts the FHIR
     * version state that is exposed through {@link ContextProvider#getFhirVersion()}.
     *
     * @param target           the provider under test (expected to be unconfigured)
     * @param failingOperation the sibling operation whose failure must stay isolated
     */
    private static void assertVersionStateRemainsEmpty(final ContextProvider target, final Operation failingOperation) {
        final Throwable failure = invokeAndCapture(failingOperation);
        if (failure != null) {
            assertTrue(failure instanceof RuntimeException, "A failing sibling operation is expected to fail fast with a runtime exception, but threw: " + failure);
        }
        final Optional<FhirVersionEnum> version = target.getFhirVersion();
        assertNotNull(version, "getFhirVersion() must never return null.");
        assertTrue(version.isEmpty(), "The FHIR version must still be unset after the sibling operation failed.");
        assertEquals(Optional.empty(), version);
        assertDoesNotThrow(() -> {
            target.getFhirVersion();
        }, "getFhirVersion() must remain usable and side effect free after a sibling failure.");
    }

    @Test
    @DisplayName("getFhirVersion() is empty before any version has been set")
    void test_GetFhirVersionIsEmptyByDefault() {
        // given
        final var target = provider;
        // when
        final Optional<FhirVersionEnum> actual = target.getFhirVersion();
        // then
        assertNotNull(actual, "The returned Optional must never be null.");
        assertTrue(actual.isEmpty(), "No FHIR version has been set yet.");
        assertFalse(actual.isPresent(), "isPresent() must be false on a fresh provider.");
        assertEquals(Optional.empty(), actual, "The result must equal Optional.empty().");
    }

    @Test
    @DisplayName("getFhirVersion() returns the previously set version")
    void test_GetFhirVersionReturnsSetVersion() {
        // given
        final var target = provider;
        final FhirVersionEnum expected = FhirVersionEnum.R4;
        // when
        target.setFhirVersion(expected);
        final Optional<FhirVersionEnum> actual = target.getFhirVersion();
        // then
        assertTrue(actual.isPresent(), "The FHIR version must be present.");
        assertEquals(expected, actual.get());
        assertEquals(expected, actual.orElseThrow());
    }

    @Test
    @DisplayName("getFhirVersion() always returns the very same version")
    void test_GetFhirVersionIsStable() {
        // given
        final var target = provider;
        target.setFhirVersion(FhirVersionEnum.R5);
        // when
        final Optional<FhirVersionEnum> first = target.getFhirVersion();
        final Optional<FhirVersionEnum> second = target.getFhirVersion();
        // then
        assertEquals(first, second);
        assertEquals(FhirVersionEnum.R5, first.orElseThrow());
        assertEquals(FhirVersionEnum.R5, second.orElseThrow());
    }

    @Test
    @DisplayName("getFhirVersion() reflects the latest allowed version change")
    void test_GetFhirVersionReflectsVersionChange() {
        // given
        final var target = provider;
        target.setFhirVersion(FhirVersionEnum.R4);
        // when
        target.setFhirVersion(FhirVersionEnum.R5);
        final Optional<FhirVersionEnum> actual = target.getFhirVersion();
        // then
        assertEquals(FhirVersionEnum.R5, actual.orElseThrow());
        assertNotEquals(FhirVersionEnum.R4, actual.orElseThrow());
    }

    @Test
    @DisplayName("getFhirVersion() of a fresh instance is independent from another instance")
    void test_GetFhirVersionIsInstanceSpecific() {
        // given
        final var other = new ContextProvider();
        other.setFhirVersion(FhirVersionEnum.DSTU3);
        // when
        final Optional<FhirVersionEnum> untouched = provider.getFhirVersion();
        final Optional<FhirVersionEnum> configured = other.getFhirVersion();
        // then
        assertTrue(untouched.isEmpty(), "The untouched provider must stay empty.");
        assertEquals(FhirVersionEnum.DSTU3, configured.orElseThrow());
    }

    @Test
    @DisplayName("getFhirVersion() does not throw and stays usable after context instantiation")
    void test_GetFhirVersionAfterContextInstantiation() {
        // given
        final var target = provider;
        target.setFhirVersion(FhirVersionEnum.R4B);
        // when
        assertNotNull(target.newJsonParser(), "A parser must be created for the set version.");
        final Optional<FhirVersionEnum> actual = target.getFhirVersion();
        // then
        assertEquals(FhirVersionEnum.R4B, actual.orElseThrow());
    }

    @Test
    @DisplayName("getFhirVersion() is unaffected by a rejected version change")
    void test_GetFhirVersionUnchangedAfterRejectedChange() {
        // given
        final var target = provider;
        target.setFhirVersion(FhirVersionEnum.R4);
        assertNotNull(target.newJsonParser(), "The context/parser must be usable for the configured version.");
        // when - a second configuration attempt is rejected
        assertThrows(IllegalStateException.class, () -> {
            target.setFhirVersion(FhirVersionEnum.R5);
        }, "Re-configuring an already initialized provider must be rejected.");
        final Optional<FhirVersionEnum> actual = target.getFhirVersion();
        // then - the previously stored version is still retrievable and uncorrupted
        assertNotNull(actual);
        assertTrue(actual.isPresent(), "The previously configured version must stay retrievable.");
        assertEquals(FhirVersionEnum.R4, actual.orElseThrow());
    }

    @Test
    @DisplayName("getFhirVersion() works on the statically prepared provider")
    void test_GetFhirVersionOnSharedProvider() {
        // given
        final var target = sharedProvider;
        // when / then
        assertNotNull(target.getFhirVersion());
        assertEquals(Optional.empty(), target.getFhirVersion());
    }

    @Test
    @DisplayName("getFhirVersion() is side effect free and repeatable on a brand new instance")
    void test_GetFhirVersionIsSideEffectFreeOnFreshInstance() {
        // given
        final var target = new ContextProvider();
        // when - the accessor is invoked several times in a row
        final Optional<FhirVersionEnum> first = target.getFhirVersion();
        final Optional<FhirVersionEnum> second = target.getFhirVersion();
        assertDoesNotThrow(() -> {
            target.getFhirVersion();
        }, "Reading the FHIR version must never throw an exception.");
        // then - the observable state is identical for every invocation
        assertNotNull(first, "The returned Optional must never be null.");
        assertEquals(Optional.empty(), first);
        assertEquals(Optional.empty(), second);
        assertEquals(Optional.empty(), target.getFhirVersion());
        assertEquals(Optional.empty().hashCode(), target.getFhirVersion().hashCode(), "The accessor must honour the general contract of Optional.equals/hashCode.");
    }

    @ParameterizedTest(name = "[{index}] getFhirVersion() exposes {0} after it has been configured")
    @EnumSource(FhirVersionEnum.class)
    @DisplayName("getFhirVersion() returns exactly the version that has been set")
    void test_GetFhirVersionReturnsConfiguredVersion(final FhirVersionEnum fhirVersion) {
        // given - a brand new provider per parameter invocation (no state leakage)
        final var target = new ContextProvider();
        // when
        target.setFhirVersion(fhirVersion);
        final Optional<FhirVersionEnum> actual = target.getFhirVersion();
        // then
        assertNotNull(actual, "The returned Optional must never be null.");
        assertTrue(actual.isPresent(), "The configured version must be present.");
        assertEquals(fhirVersion, actual.get(), "The getter must expose the configured version unchanged.");
        assertEquals(Optional.of(fhirVersion), actual);
        assertEquals(fhirVersion, actual.orElseThrow());
    }

    @Test
    @DisplayName("getFhirVersion() handles the oldest and the newest available version constant")
    void test_GetFhirVersionHandlesOldestAndNewestVersionConstant() {
        // given - dynamic boundaries, so the test survives additions/removals of enum constants
        final FhirVersionEnum[] allVersions = FhirVersionEnum.values();
        assertTrue(allVersions.length > 0, "FhirVersionEnum must provide at least one constant.");
        final FhirVersionEnum oldest = allVersions[0];
        final FhirVersionEnum newest = allVersions[allVersions.length - 1];
        // given / when / then - the oldest constant (e.g. DSTU1) is propagated unchanged
        final var oldestProvider = new ContextProvider();
        oldestProvider.setFhirVersion(oldest);
        assertEquals(Optional.of(oldest), oldestProvider.getFhirVersion(), "The oldest version constant must be exposed unchanged.");
        // given / when / then - the newest constant (e.g. R5) is propagated unchanged
        final var newestProvider = new ContextProvider();
        newestProvider.setFhirVersion(newest);
        assertEquals(Optional.of(newest), newestProvider.getFhirVersion(), "The newest version constant must be exposed unchanged.");
        // then - different constants lead to different results
        assertNotEquals(oldestProvider.getFhirVersion(), newestProvider.getFhirVersion());
    }

    @ParameterizedTest(name = "[{index}] repeated reads of getFhirVersion() stay stable for {0}")
    @EnumSource(FhirVersionEnum.class)
    @DisplayName("getFhirVersion() is idempotent and never degrades back to empty")
    void test_GetFhirVersionIsIdempotent(final FhirVersionEnum fhirVersion) {
        // given
        final var target = new ContextProvider();
        target.setFhirVersion(fhirVersion);
        final Optional<FhirVersionEnum> expected = Optional.of(fhirVersion);
        // when - the accessor is stressed with many consecutive reads
        for (int i = 0; i < 25; i++) {
            // then
            assertEquals(expected, target.getFhirVersion(), "Read #" + i + " must still return the configured version.");
            assertTrue(target.getFhirVersion().isPresent(), "The stored version must never degrade back to Optional.empty().");
        }
        assertEquals(expected, target.getFhirVersion());
    }

    @Test
    @DisplayName("getFhirVersion() is a pure accessor without any side effects")
    void test_GetFhirVersionIsAPureAccessor() {
        // given - a spied provider so that interactions can be verified
        final ContextProvider spiedProvider = spy(new ContextProvider());
        spiedProvider.setFhirVersion(FhirVersionEnum.R4);
        // forget the configuration call
        clearInvocations(spiedProvider);
        // when
        final Optional<FhirVersionEnum> actual = spiedProvider.getFhirVersion();
        // then - the value is delivered and nothing else is touched
        assertEquals(Optional.of(FhirVersionEnum.R4), actual);
        verify(spiedProvider, never()).setFhirVersion(any());
        verify(spiedProvider, never()).newJsonParser();
        verify(spiedProvider, never()).getElementDefinition(anyString());
        verify(spiedProvider, never()).getResourceDefinition(anyString());
    }

    @Test
    @DisplayName("the Optional returned by getFhirVersion() cannot be manipulated externally")
    void test_GetFhirVersionReturnedOptionalIsImmutable() {
        // given
        final var target = new ContextProvider();
        target.setFhirVersion(FhirVersionEnum.R4);
        // when - the caller takes a snapshot and derives a new Optional from it
        final Optional<FhirVersionEnum> snapshot = target.getFhirVersion();
        final Optional<FhirVersionEnum> filtered = snapshot.filter(FhirVersionEnum.R4::equals);
        // then - the internal state is untouched and still readable
        assertTrue(filtered.isPresent(), "The snapshot must contain the configured version.");
        assertEquals(Optional.of(FhirVersionEnum.R4), snapshot);
        assertEquals(Optional.of(FhirVersionEnum.R4), target.getFhirVersion(), "Deriving values from the returned Optional must not change the provider state.");
    }

    @Test
    @DisplayName("getFhirVersion() keeps reporting empty after a null configuration attempt")
    void test_GetFhirVersionStaysEmptyAfterNullConfiguration() {
        // given
        final var target = new ContextProvider();
        // when - an invalid (null) configuration is attempted
        final Throwable failure = invokeAndCapture(() -> target.setFhirVersion(null));
        // then - the accessor must never expose a present but invalid version
        final Optional<FhirVersionEnum> actual = target.getFhirVersion();
        assertNotNull(actual, "The returned Optional must never be null.");
        assertTrue(actual.isEmpty(), "A null configuration must not turn the version into a present one.");
        assertEquals(Optional.empty(), actual);
        if (failure != null) {
            assertTrue(failure instanceof IllegalStateException || failure instanceof IllegalArgumentException || failure instanceof NullPointerException, "A null FHIR version must be rejected with a state/argument violation, but got: " + failure);
        }
    }

    @Test
    @DisplayName("getFhirVersion() is unaffected by a failing parser creation")
    void test_GetFhirVersionUnaffectedByFailingParserCreation() {
        // given
        final var target = provider;
        // when / then - a failing lazy operation must not reset or corrupt the version state
        assertVersionStateRemainsEmpty(target, () -> target.newJsonParser());
    }

    @Test
    @DisplayName("newJsonParser() without a configured version fails but keeps getFhirVersion() empty")
    void test_NewJsonParserFailureLeavesVersionEmpty() {
        // given
        final var target = provider;
        // when - no FHIR version is available, therefore no parser can be created
        assertThrows(RuntimeException.class, () -> {
            target.newJsonParser();
        }, "Creating a parser without a configured FHIR version must fail.");
        // then - the accessor stays usable and reports the empty state
        assertEquals(Optional.empty(), target.getFhirVersion());
        assertDoesNotThrow(() -> {
            target.getFhirVersion();
        }, "getFhirVersion() must not propagate the failure of a sibling operation.");
    }

    @Test
    @DisplayName("getFhirVersion() is unaffected by illegal element definition lookups")
    void test_GetFhirVersionUnaffectedByIllegalElementDefinitionLookups() {
        // given
        final var target = provider;
        // when / then - class based lookup with a null argument
        assertVersionStateRemainsEmpty(target, () -> target.getElementDefinition((Class<? extends IBase>) null));
        // when / then - name based lookup with a null argument
        assertVersionStateRemainsEmpty(target, () -> target.getElementDefinition((String) null));
        // finally - the accessor is still usable and reports the empty state
        assertEquals(Optional.empty(), target.getFhirVersion());
    }

    @Test
    @DisplayName("getFhirVersion() is unaffected by illegal resource definition lookups")
    void test_GetFhirVersionUnaffectedByIllegalResourceDefinitionLookups() {
        // given
        final var target = provider;
        // when / then - name based lookup with a null argument
        assertVersionStateRemainsEmpty(target, () -> target.getResourceDefinition((String) null));
        // when / then - resource based lookup with a null argument
        assertVersionStateRemainsEmpty(target, () -> target.getResourceDefinition((IBaseResource) null));
        // finally - the accessor is still usable and reports the empty state
        assertEquals(Optional.empty(), target.getFhirVersion());
    }

    @Test
    @DisplayName("successful sibling lookups leave the reported FHIR version untouched")
    void test_GetFhirVersionUnaffectedBySuccessfulSiblingLookups() {
        // given
        final var target = new ContextProvider();
        target.setFhirVersion(FhirVersionEnum.R4);
        // when
        final Optional<RuntimeResourceDefinition> patientResource = target.getResourceDefinition("Patient");
        final Optional<BaseRuntimeElementDefinition<?>> patientElement = target.getElementDefinition("Patient");
        // then
        assertNotNull(patientResource, "The result must never be null.");
        assertNotNull(patientElement, "The result must never be null.");
        assertTrue(patientResource.isPresent(), "HAPI FHIR knows the Patient resource for R4.");
        assertEquals(Optional.of(FhirVersionEnum.R4), target.getFhirVersion(), "Successful lookups must not change the reported FHIR version.");
    }
}
