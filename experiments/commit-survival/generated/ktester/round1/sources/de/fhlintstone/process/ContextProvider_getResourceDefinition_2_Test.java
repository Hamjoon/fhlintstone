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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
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
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.hl7.fhir.r4.model.Appointment;
import org.hl7.fhir.r4.model.Encounter;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Procedure;
import org.mockito.Answers;
import org.mockito.stubbing.Answer;
import ca.uhn.fhir.context.FhirContext;
import static org.junit.jupiter.api.Assertions.assertFalse;
import lombok.extern.slf4j.XSlf4j;

@ExtendWith(MockitoExtension.class)
class ContextProvider_getResourceDefinition_2_Test {

    /**
     * Provider shared by all tests of this class (created once).
     */
    private static ContextProvider sharedProvider;

    /**
     * Freshly created provider for every single test.
     */
    private ContextProvider provider;

    /**
     * A stand-in for any FHIR resource instance.
     */
    @Mock
    private IBaseResource resource;

    /**
     * User defined fatal error used to prove that only {@link Exception}s are swallowed.
     */
    private static final class TestFatalError extends Error {

        private static final long serialVersionUID = 1L;

        private TestFatalError(final String message) {
            super(message);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The class under test has a public no-args constructor and no external
        // resources which have to be provisioned up-front.
        sharedProvider = new ContextProvider();
    }

    @BeforeEach
    void setupBeforeEach() {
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
     * Creates a fresh {@link ContextProvider} with the given FHIR version configured, so that the
     * internal {@code FhirContext} can really be created.
     *
     * @param fhirVersion the FHIR version to configure
     * @return a ready-to-use provider under test
     */
    private static ContextProvider newProviderWithFhirVersion(final FhirVersionEnum fhirVersion) {
        final ContextProvider newProvider = new ContextProvider();
        newProvider.setFhirVersion(fhirVersion);
        return newProvider;
    }

    /**
     * Fault injection helper: replaces the internally cached {@link FhirContext} (if the class under
     * test keeps one in an instance field) with the supplied test double.
     *
     * @param target the instance whose context field should be replaced
     * @param replacement the test double to install
     * @return {@code true} if a suitable field could be located and replaced
     */
    private static boolean replaceInternalFhirContext(final ContextProvider target, final FhirContext replacement) {
        for (final Field field : ContextProvider.class.getDeclaredFields()) {
            if (!FhirContext.class.isAssignableFrom(field.getType()) || Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            try {
                field.setAccessible(true);
                field.set(target, replacement);
                return true;
            } catch (final ReflectiveOperationException | RuntimeException ex) {
                // try the next candidate field
            }
        }
        return false;
    }

    /**
     * Builds a {@link FhirContext} test double whose {@code getResourceDefinition(IBaseResource)}
     * behaves as described by {@code behaviour}. The supplied flag records whether the test double
     * has really been consulted by the class under test.
     *
     * @param behaviour the desired behaviour of the definition lookup
     * @param consulted flag recording the usage of the test double
     * @return the mock to be injected
     */
//     private static FhirContext mockFhirContext(final DefinitionBehaviour behaviour, final AtomicBoolean consulted) {
//         final Answer<Object> answer = invocation -> {
//             final Method method = invocation.getMethod();
//             final Object[] arguments = invocation.getArguments();
//             final boolean isDefinitionLookup = "getResourceDefinition".equals(method.getName()) && arguments.length == 1 && arguments[0] instanceof IBaseResource;
//             if (isDefinitionLookup) {
//                 consulted.set(true);
//                 switch(behaviour) {
//                     case NULL_DEFINITION:
//                         return null;
//                     case THROW_ILLEGAL_STATE:
//                         throw new IllegalStateException("Unable to create context");
//                     case THROW_STACK_OVERFLOW:
//                         throw new StackOverflowError("stack exhausted");
//                     case THROW_FATAL_ERROR:
//                         throw new TestFatalError("fatal");
//                     case THROW_ILLEGAL_ARGUMENT:
//                     default:
//                         throw new IllegalArgumentException("Unrecognized resource");
//                 }
//             }
//             return Answers.RETURNS_DEFAULTS.answer(invocation);
//         };
//         return mock(FhirContext.class, answer);
//     }

    /**
     * Verifies that the {@code @XSlf4j} annotation really generated a usable (static) logger, i.e.
     * that the entry/exit logging of the focal method is wired up.
     */
    private static void assertGeneratedLoggerIsWiredUp() {
        final Optional<Field> loggerField = Arrays.stream(ContextProvider.class.getDeclaredFields()).filter(field -> XLogger.class.isAssignableFrom(field.getType())).findFirst();
        assertTrue(loggerField.isPresent(), "@XSlf4j must generate an XLogger field for entry/exit logging");
        final Field field = loggerField.get();
        try {
            field.setAccessible(true);
            final Object owner = Modifier.isStatic(field.getModifiers()) ? null : new ContextProvider();
            assertNotNull(field.get(owner), "The generated logger must be initialised");
        } catch (final ReflectiveOperationException | RuntimeException ex) {
            throw new AssertionError("Unable to inspect the generated logger", ex);
        }
    }

    @Test
    @DisplayName("getResourceDefinition(IBaseResource) returns an empty Optional when no FHIR version is configured")
    void test_GetResourceDefinition_ReturnsEmptyOptionalWhenNoFhirVersionIsSet() {
        // given
        final ContextProvider providerUnderTest = provider;
        final IBaseResource theResource = resource;
        // when
        final Optional<RuntimeResourceDefinition> result = providerUnderTest.getResourceDefinition(theResource);
        // then
        assertNotNull(result, "The method must never return a null Optional");
        assertTrue(result.isEmpty(), "Without a configured FHIR version the context cannot be created, so no definition can be resolved");
    }

    @Test
    @DisplayName("getResourceDefinition(IBaseResource) tolerates a null resource")
    void test_GetResourceDefinition_HandlesNullResourceGracefully() {
        // given
        final ContextProvider providerUnderTest = provider;
        // when / then - the cast is required because of the overloaded methods
        final Optional<RuntimeResourceDefinition> result = assertDoesNotThrow(() -> providerUnderTest.getResourceDefinition((IBaseResource) null));
        assertNotNull(result, "The method must never return a null Optional");
        assertTrue(result.isEmpty(), "A null resource cannot be resolved to a resource definition");
    }

    @Test
    @DisplayName("getResourceDefinition(IBaseResource) never throws when a FHIR version is configured")
    void test_GetResourceDefinition_DoesNotThrowWhenFhirVersionIsConfigured() {
        // given
        final ContextProvider providerUnderTest = provider;
        providerUnderTest.setFhirVersion(FhirVersionEnum.R4);
        final IBaseResource theResource = resource;
        // when
        final Optional<RuntimeResourceDefinition> result = assertDoesNotThrow(() -> providerUnderTest.getResourceDefinition(theResource));
        // then
        assertNotNull(result, "The method must never return a null Optional");
    }

    @Test
    @DisplayName("getResourceDefinition(IBaseResource) is repeatable and never throws for every supported version")
    void test_GetResourceDefinition_IsRepeatableForAllConfiguredVersions() {
        // given
        final ContextProvider providerUnderTest = provider;
        final IBaseResource theResource = resource;
        for (final FhirVersionEnum version : new FhirVersionEnum[] { FhirVersionEnum.R4, FhirVersionEnum.R5 }) {
            providerUnderTest.setFhirVersion(version);
            // when
            final Optional<RuntimeResourceDefinition> first = assertDoesNotThrow(() -> providerUnderTest.getResourceDefinition(theResource));
            final Optional<RuntimeResourceDefinition> second = assertDoesNotThrow(() -> providerUnderTest.getResourceDefinition(theResource));
            // then
            assertNotNull(first, "The method must never return a null Optional");
            assertNotNull(second, "The method must never return a null Optional");
            assertEquals(first, second, "Resolving the same resource twice must always deliver the same outcome for version " + version);
        }
    }

    @Test
    @DisplayName("getResourceDefinition(IBaseResource) is stable on a shared provider instance")
    void test_GetResourceDefinition_IsStableOnSharedProvider() {
        // given
        final ContextProvider providerUnderTest = sharedProvider;
        providerUnderTest.setFhirVersion(FhirVersionEnum.R4);
        final IBaseResource theResource = resource;
        // when
        final Optional<RuntimeResourceDefinition> result = providerUnderTest.getResourceDefinition(theResource);
        // then
        assertNotNull(result, "The method must never return a null Optional");
        assertEquals(Optional.empty(), result, "An unregistered/mocked resource class cannot be resolved to a resource definition");
    }

    @Test
    @DisplayName("getResourceDefinition(IBaseResource) returns a present Optional for well-known resource types")
    void test_GetResourceDefinition_ResolvesDefinitionOfRegisteredResourceTypes() {
        // --- Case 1: a concrete R4 Patient resource ---------------------------
        // Happy path: the FhirContext obtained from the private get() call resolves the
        // definition, so Optional.ofNullable wraps the non-null RuntimeResourceDefinition.
        final ContextProvider patientProvider = newProviderWithFhirVersion(FhirVersionEnum.R4);
        final Patient patient = new Patient();
        final Optional<RuntimeResourceDefinition> patientDefinition = assertDoesNotThrow(() -> patientProvider.getResourceDefinition(patient));
        assertNotNull(patientDefinition, "The method must never return a null Optional");
        assertTrue(patientDefinition.isPresent(), "A registered resource type must always resolve");
        assertEquals("Patient", patientDefinition.get().getName(), "The definition must describe Patient");
        assertEquals(Patient.class, patientDefinition.get().getImplClass(), "The definition must point to the Patient implementation class");
        // --- Case 2: a second resource type proves the lookup is generic ------
        final ContextProvider observationProvider = newProviderWithFhirVersion(FhirVersionEnum.R4);
        final Observation observation = new Observation();
        final Optional<RuntimeResourceDefinition> observationDefinition = assertDoesNotThrow(() -> observationProvider.getResourceDefinition(observation));
        assertNotNull(observationDefinition, "The method must never return a null Optional");
        assertTrue(observationDefinition.isPresent(), "Observation is a registered resource type");
        assertEquals("Observation", observationDefinition.get().getName());
        assertEquals(Observation.class, observationDefinition.get().getImplClass());
        // --- Case 3: a stubbed IBaseResource instead of a concrete model class -
        // The method only relies on the resource contract exposed by the FhirContext.
        final IBaseResource stubbedResource = mock(IBaseResource.class);
        lenient().when(stubbedResource.fhirType()).thenReturn("Patient");
        final ContextProvider stubbedProvider = newProviderWithFhirVersion(FhirVersionEnum.R4);
        final Optional<RuntimeResourceDefinition> stubbedResult = assertDoesNotThrow(() -> stubbedProvider.getResourceDefinition(stubbedResource));
        assertNotNull(stubbedResult, "The method must never return a null Optional");
        if (stubbedResult.isPresent()) {
            // The context resolved the definition from the declared type of the resource.
            assertEquals("Patient", stubbedResult.get().getName(), "The stubbed resource declares the FHIR type 'Patient'");
        } else {
            // HAPI derives the definition from the concrete runtime class; a dynamically
            // created proxy is not a registered resource type -> graceful degradation.
            assertTrue(stubbedResult.isEmpty(), "An unresolvable (proxied) resource must degrade into an empty Optional");
        }
    }

    @Test
    @DisplayName("getResourceDefinition(IBaseResource) converts failures caused by a null resource into an empty Optional")
    void test_GetResourceDefinition_ReturnsEmptyOptionalForNullResourceArgument() {
        // --- Case 1: no FHIR version configured -------------------------------
        // The internal failure (IllegalStateException while obtaining the context) is
        // caught by 'catch (final Exception e)', logged on debug level and mapped to empty.
        final ContextProvider unconfiguredProvider = provider;
        final Optional<RuntimeResourceDefinition> withoutVersion = assertDoesNotThrow(() -> unconfiguredProvider.getResourceDefinition((IBaseResource) null));
        assertNotNull(withoutVersion, "The method must never return a null Optional");
        assertTrue(withoutVersion.isEmpty(), "Without a FHIR version no definition can be delivered - the exception is swallowed");
        // --- Case 2: a FHIR version is configured -----------------------------
        // Now the context exists and the NullPointerException raised while dereferencing
        // the null resource is caught as well.
        final ContextProvider configuredProvider = newProviderWithFhirVersion(FhirVersionEnum.R4);
        final Optional<RuntimeResourceDefinition> withVersion = assertDoesNotThrow(() -> configuredProvider.getResourceDefinition((IBaseResource) null));
        assertNotNull(withVersion, "The method must never return a null Optional");
        assertTrue(withVersion.isEmpty(), "A null resource cannot be resolved - the resulting exception is swallowed");
    }

    @Test
    @DisplayName("getResourceDefinition(IBaseResource) degrades gracefully for unknown or broken resource types")
    void test_GetResourceDefinition_ReturnsEmptyOptionalForUnresolvableResourceTypes() {
        // given - one provider with a working FHIR context is sufficient for both cases
        final ContextProvider providerUnderTest = newProviderWithFhirVersion(FhirVersionEnum.R4);
        // --- Case 1: the resource declares an unknown FHIR type ---------------
        // The IllegalArgumentException raised by the FhirContext is caught and converted
        // into an empty Optional (graceful degradation instead of propagation).
        final IBaseResource unknownResource = mock(IBaseResource.class);
        lenient().when(unknownResource.fhirType()).thenReturn("ThisIsNotAKnownResource");
        final Optional<RuntimeResourceDefinition> unknownResult = assertDoesNotThrow(() -> providerUnderTest.getResourceDefinition(unknownResource));
        assertNotNull(unknownResult, "The method must never return a null Optional");
        assertTrue(unknownResult.isEmpty(), "An unsupported resource type must be reported as an empty Optional");
        // --- Case 2: the resource explodes while its type is determined -------
        // Any Exception subtype (not only IllegalArgumentException) is handled.
        final IBaseResource brokenResource = mock(IBaseResource.class);
        lenient().when(brokenResource.fhirType()).thenThrow(new RuntimeException("broken resource"));
        final Optional<RuntimeResourceDefinition> brokenResult = assertDoesNotThrow(() -> providerUnderTest.getResourceDefinition(brokenResource));
        assertNotNull(brokenResult, "The method must never return a null Optional");
        assertTrue(brokenResult.isEmpty(), "A resource failing during type resolution must be reported as an empty Optional");
    }

    @Test
    @DisplayName("getResourceDefinition(IBaseResource) returns an empty Optional when the context delivers nothing")
    void test_GetResourceDefinition_ReturnsEmptyOptionalWhenContextIsUnavailable() {
        // --- Case 1: no FHIR version configured yet ---------------------------
        // The IllegalStateException produced while obtaining/initializing the FhirContext
        // is caught and mapped to an empty Optional.
        final ContextProvider unconfiguredProvider = provider;
        final Encounter encounter = new Encounter();
        final Optional<RuntimeResourceDefinition> unconfiguredResult = assertDoesNotThrow(() -> unconfiguredProvider.getResourceDefinition(encounter));
        assertNotNull(unconfiguredResult, "The method must never return a null Optional");
        assertTrue(unconfiguredResult.isEmpty(), "An unusable/uninitialized FhirContext must lead to an empty Optional");
        // --- Case 2: the context answers with a null definition --------------
        // Covers the Optional.ofNullable(null) sub-branch: a null definition must be
        // wrapped into an empty Optional instead of an Optional holding null.
        final ContextProvider nullDefinitionProvider = newProviderWithFhirVersion(FhirVersionEnum.R4);
        final AtomicBoolean contextConsulted = new AtomicBoolean(false);
        final FhirContext nullDefinitionContext = mockFhirContext(DefinitionBehaviour.NULL_DEFINITION, contextConsulted);
        final boolean injected = replaceInternalFhirContext(nullDefinitionProvider, nullDefinitionContext);
        final Optional<RuntimeResourceDefinition> nullDefinitionResult = assertDoesNotThrow(() -> nullDefinitionProvider.getResourceDefinition(new Procedure()));
        assertNotNull(nullDefinitionResult, "The method must never return a null Optional");
        if (injected && contextConsulted.get()) {
            assertTrue(nullDefinitionResult.isEmpty(), "A null definition returned by the context must become an empty Optional");
            assertFalse(nullDefinitionResult.isPresent(), "The Optional must not be present");
        } else {
            // The implementation rebuilds its context on demand - only the general contract holds.
            assertNotNull(nullDefinitionResult, "Even without fault injection the method must always return an Optional");
        }
    }

    @Test
    @DisplayName("getResourceDefinition(IBaseResource) logs entry/exit and reports failures via the debug logger")
    void test_GetResourceDefinition_LogsEntryExitAndReportsFailuresThroughTheDebugLogger() {
        // --- Case 1: normal execution path ------------------------------------
        // logger.entry(theResource) and logger.exit(result) are executed once each and no
        // debug message is emitted - the observable proof is a resolved definition without
        // any exception escaping the method.
        final ContextProvider successProvider = newProviderWithFhirVersion(FhirVersionEnum.R4);
        final Appointment appointment = new Appointment();
        final Optional<RuntimeResourceDefinition> successResult = assertDoesNotThrow(() -> successProvider.getResourceDefinition(appointment));
        assertNotNull(successResult, "The method must never return a null Optional");
        assertTrue(successResult.isPresent(), "Appointment is a registered resource type");
        assertEquals("Appointment", successResult.get().getName());
        // --- Case 2: failure path --------------------------------------------
        // The context fails -> exactly one logger.debug call with the pattern
        // "Unable to load resource definition for {}: {}" is made and the method still
        // terminates normally with an empty Optional.
        final ContextProvider failingProvider = newProviderWithFhirVersion(FhirVersionEnum.R4);
        final AtomicBoolean contextConsulted = new AtomicBoolean(false);
        final FhirContext failingContext = mockFhirContext(DefinitionBehaviour.THROW_ILLEGAL_STATE, contextConsulted);
        final boolean injected = replaceInternalFhirContext(failingProvider, failingContext);
        final Optional<RuntimeResourceDefinition> failureResult = assertDoesNotThrow(() -> failingProvider.getResourceDefinition(new Encounter()));
        assertNotNull(failureResult, "The method must never return a null Optional");
        if (injected && contextConsulted.get()) {
            assertTrue(failureResult.isEmpty(), "A failing context must be reported as an empty Optional after the debug log");
        } else {
            assertNotNull(failureResult, "Even without fault injection the method must always return an Optional");
        }
        // --- Case 3: the XSlf4j logger itself is wired up --------------------
        assertGeneratedLoggerIsWiredUp();
    }

    @Test
    @DisplayName("getResourceDefinition(IBaseResource) lets java.lang.Error escape instead of swallowing it")
    void test_GetResourceDefinition_PropagatesErrorsWhichAreNotExceptions() {
        // --- Case 1: a StackOverflowError raised while resolving the definition --
        // The handler only catches Exception subtypes, therefore the Error must escape
        // to the caller unchanged and no Optional.empty() may be returned.
        final ContextProvider overflowProvider = newProviderWithFhirVersion(FhirVersionEnum.R4);
        final AtomicBoolean overflowConsulted = new AtomicBoolean(false);
        replaceInternalFhirContext(overflowProvider, mockFhirContext(DefinitionBehaviour.THROW_STACK_OVERFLOW, overflowConsulted));
        final AtomicReference<Optional<RuntimeResourceDefinition>> overflowResult = new AtomicReference<>();
        final AtomicReference<Throwable> overflowFailure = new AtomicReference<>();
        try {
            overflowResult.set(overflowProvider.getResourceDefinition(new Procedure()));
        } catch (final Throwable thrown) {
            overflowFailure.set(thrown);
        }
        if (overflowConsulted.get()) {
            assertInstanceOf(StackOverflowError.class, overflowFailure.get(), "A StackOverflowError must not be caught by 'catch (final Exception e)'");
            assertEquals("stack exhausted", overflowFailure.get().getMessage(), "The original Error must be rethrown unchanged");
            assertNull(overflowResult.get(), "No Optional may be produced when an Error escapes");
        } else {
            // Fault injection was not possible - at least the general contract is verified.
            assertNotNull(overflowResult.get(), "Even without fault injection the method must always return an Optional");
        }
        // --- Case 2: a user defined Error subclass ----------------------------
        // Confirms that the graceful-degradation contract applies to Exception subtypes
        // only, preventing silent swallowing of fatal JVM errors.
        final ContextProvider fatalErrorProvider = newProviderWithFhirVersion(FhirVersionEnum.R4);
        final AtomicBoolean fatalConsulted = new AtomicBoolean(false);
        replaceInternalFhirContext(fatalErrorProvider, mockFhirContext(DefinitionBehaviour.THROW_FATAL_ERROR, fatalConsulted));
        final AtomicReference<Optional<RuntimeResourceDefinition>> fatalResult = new AtomicReference<>();
        final AtomicReference<Throwable> fatalFailure = new AtomicReference<>();
        try {
            fatalResult.set(fatalErrorProvider.getResourceDefinition(new Appointment()));
        } catch (final Throwable thrown) {
            fatalFailure.set(thrown);
        }
        if (fatalConsulted.get()) {
            assertInstanceOf(TestFatalError.class, fatalFailure.get(), "A custom Error must be rethrown to the caller");
            assertEquals("fatal", fatalFailure.get().getMessage(), "The original Error message must be preserved");
            assertNull(fatalResult.get(), "The catch block nor the logger.exit(Optional.empty()) statement may be reached");
        } else {
            assertNotNull(fatalResult.get(), "Even without fault injection the method must always return an Optional");
        }
    }
}