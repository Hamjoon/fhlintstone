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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBase;
import org.hl7.fhir.r4.model.Patient;
import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.FhirVersionEnum;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.Encounter;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.StringType;
import ca.uhn.fhir.context.FhirContext;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ContextProvider_getElementDefinition_2_Test {

    /**
     * Element name that the HAPI runtime definition for {@link Patient} is registered with.
     */
    private static final String EXPECTED_PATIENT_ELEMENT_NAME = "Patient";

    /**
     * Version used by the tests which require a usable {@code FhirContext}.
     */
    private static FhirVersionEnum fhirVersionUnderTest;

    /**
     * The object under test - freshly created for every single test.
     */
    private ContextProvider underTest;

    /**
     * Element name that the HAPI runtime definition for {@link Observation} is registered with.
     */
    private static final String EXPECTED_OBSERVATION_ELEMENT_NAME = "Observation";

    /**
     * Element name HAPI uses for the {@code string} primitive.
     */
    private static final String EXPECTED_PRIMITIVE_STRING_ELEMENT_NAME = "string";

    /**
     * Number of parallel lookups used by the concurrency smoke tests.
     */
    private static final int CONCURRENT_LOOKUP_COUNT = 8;

    /**
     * Timeout for a single asynchronous lookup.
     */
    private static final long ASYNC_TIMEOUT_SECONDS = 30L;

    @BeforeAll
    static void setupBeforeAll() {
        // Global fixtures shared by all tests of this class.
        fhirVersionUnderTest = FhirVersionEnum.R4;
    }

    @BeforeEach
    void setupBeforeEach() {
        // ContextProvider offers a default constructor without any parameters and
        // builds its FhirContext lazily, therefore a plain instantiation is sufficient.
        underTest = new ContextProvider();
    }

    @AfterEach
    void teardownAfterEach() {
        underTest = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        fhirVersionUnderTest = null;
    }

    /**
     * Brings the provider into a state where the underlying {@code FhirContext}
     * can be created (a FHIR version has to be defined before the first usage).
     */
    private void givenConfiguredFhirVersion() {
        underTest.setFhirVersion(fhirVersionUnderTest);
    }

    /**
     * Configures a FHIR version and afterwards replaces the internally used {@link FhirContext}
     * with the supplied instance (which may be {@code null} in order to simulate an unusable
     * context).
     *
     * <p>If the production class does not expose a mutable {@code FhirContext} field the scenario
     * cannot be controlled and is therefore skipped instead of failing.</p>
     */
    private void givenContextReplacement(final FhirContext replacement) {
        givenConfiguredFhirVersion();
        final boolean replaced = replaceInternalFhirContext(underTest, replacement);
        Assumptions.assumeTrue(replaced, "ContextProvider does not expose a mutable FhirContext field - the scenario which requires a " + "controlled FhirContext is skipped.");
    }

    /**
     * Patches the first non-static field of type {@link FhirContext} found in the provider (or one
     * of its super classes) with the given value.
     *
     * @return {@code true} if a suitable field could be located and patched
     */
    private static boolean replaceInternalFhirContext(final ContextProvider target, final FhirContext replacement) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (FhirContext.class.isAssignableFrom(field.getType()) && !Modifier.isStatic(field.getModifiers())) {
                    try {
                        field.setAccessible(true);
                        field.set(target, replacement);
                        return true;
                    } catch (final RuntimeException | IllegalAccessException e) {
                        // field is final/inaccessible -> scenario cannot be prepared
                        return false;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Locates the static logger field generated by Lombok's {@code @XSlf4j}.
     */
    private static Field findStaticLoggerField() {
        for (final Field field : ContextProvider.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && (org.slf4j.Logger.class.isAssignableFrom(field.getType()) || field.getType().getName().endsWith("XLogger"))) {
                return field;
            }
        }
        return null;
    }

    /**
     * Resource types which are registered in the R4 structure definitions.
     */
    static Stream<Arguments> registeredResourceTypes() {
        return Stream.of(Arguments.of(Patient.class, EXPECTED_PATIENT_ELEMENT_NAME), Arguments.of(Observation.class, EXPECTED_OBSERVATION_ELEMENT_NAME));
    }

    /**
     * Types for which the mocked context deliberately answers {@code null}.
     */
    static Stream<Arguments> typesResolvedAsNullByTheContext() {
        return Stream.of(Arguments.of(IBase.class), Arguments.of(Encounter.class));
    }

    @Test
    @DisplayName("getElementDefinition(Class) returns an empty Optional while no FHIR version is configured")
    void test_GetElementDefinition_EmptyIfNoFhirVersionIsConfigured() {
        // given - no version set, the internal FhirContext cannot be created
        // when
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition(Patient.class));
        // then - the failure is swallowed and signalled by an empty Optional
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isEmpty(), "An empty Optional is expected because the FHIR context is not available.");
    }

    @Test
    @DisplayName("getElementDefinition(Class) returns the runtime definition of a known FHIR resource")
    void test_GetElementDefinition_ReturnsDefinitionForKnownResourceType() {
        // given
        givenConfiguredFhirVersion();
        // when
        final Optional<BaseRuntimeElementDefinition<?>> result = underTest.getElementDefinition(Patient.class);
        // then
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isPresent(), "A definition for Patient must be resolvable.");
        final BaseRuntimeElementDefinition<?> definition = result.orElseThrow();
        assertNotNull(definition, "The element definition itself must not be null.");
        assertEquals(EXPECTED_PATIENT_ELEMENT_NAME, definition.getName(), "Unexpected element name for the Patient resource definition.");
    }

    @Test
    @DisplayName("getElementDefinition(Class) returns an empty Optional for an unsupported type")
    void test_GetElementDefinition_EmptyForUnsupportedType() {
        // given
        givenConfiguredFhirVersion();
        // when
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition(anyNonFhirType()));
        // then
        assertNotNull(result, "The returned Optional must never be null.");
        assertFalse(result.isPresent(), "No element definition can exist for a non FHIR type such as java.lang.String.");
    }

    @Test
    @DisplayName("getElementDefinition(Class) tolerates a null element type")
    void test_GetElementDefinition_EmptyForNullElementType() {
        // given
        givenConfiguredFhirVersion();
        // when - the cast is necessary to resolve the overloaded method unambiguously
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition((Class<? extends IBase>) null));
        // then - the lookup failure is converted into Optional.empty() and logged at debug level
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isEmpty(), "An invalid element type must be reported by an empty Optional.");
    }

    @Test
    @DisplayName("getElementDefinition(Class) delivers a stable result on repeated invocation")
    void test_GetElementDefinition_IsStableOnRepeatedInvocation() {
        // given
        givenConfiguredFhirVersion();
        // when
        final Optional<BaseRuntimeElementDefinition<?>> firstCall = underTest.getElementDefinition(Patient.class);
        final Optional<BaseRuntimeElementDefinition<?>> secondCall = underTest.getElementDefinition(Patient.class);
        // then
        assertNotNull(firstCall);
        assertNotNull(secondCall);
        assertEquals(firstCall.isPresent(), secondCall.isPresent(), "Both invocations must agree on availability of the definition.");
        if (firstCall.isPresent() && secondCall.isPresent()) {
            assertEquals(firstCall.orElseThrow().getName(), secondCall.orElseThrow().getName(), "Both invocations must deliver the very same element definition.");
        }
    }

    @Test
    @DisplayName("getElementDefinition(Class) works for a further supported FHIR version")
    void test_GetElementDefinition_SupportedByAnotherFhirVersion() {
        // given
        underTest.setFhirVersion(FhirVersionEnum.R4B);
        // when
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition(Patient.class));
        // then
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isPresent(), "A definition for Patient must be resolvable for the configured FHIR version.");
    }

    /**
     * Creates a class which implements {@link IBase} but is unknown to any HAPI structure
     * definition, so the context lookup is guaranteed to fail.
     */
    @SuppressWarnings("unchecked")
    private static Class<? extends IBase> anyUnknownIbaseType() {
        final Class<?> proxyClass = Proxy.getProxyClass(ContextProvider_getElementDefinition_2_Test.class.getClassLoader(), IBase.class);
        return (Class<? extends IBase>) proxyClass;
    }

    /**
     * A type which is not a FHIR type at all ({@link String}) - expressed via an unchecked cast.
     */
    @SuppressWarnings("unchecked")
    private static Class<? extends IBase> anyNonFhirType() {
        return (Class<? extends IBase>) (Class<?>) String.class;
    }

    @ParameterizedTest(name = "[{index}] {1} must resolve to its runtime element definition")
    @MethodSource("registeredResourceTypes")
    @DisplayName("getElementDefinition(Class) returns the runtime definition of a registered resource type")
    void test_GetElementDefinition_ReturnsDefinitionForRegisteredResourceType(final Class<? extends IBase> theElementType, final String expectedElementName) {
        // given - a usable FhirContext
        givenConfiguredFhirVersion();
        // when - the lookup must not propagate any exception
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition(theElementType));
        // then - Optional.ofNullable(...) wraps the non-null definition
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isPresent(), "A definition for " + expectedElementName + " must be resolvable.");
        assertEquals(expectedElementName, result.orElseThrow().getName(), "Unexpected element name for the requested resource type.");
    }

    @Test
    @DisplayName("getElementDefinition(Class) delegates data types (StringType) to the FhirContext as well")
    @SuppressWarnings("rawtypes")
    void test_GetElementDefinition_ResolvesPrimitiveOrDataType() {
        // given
        givenConfiguredFhirVersion();
        // when - a non-resource IBase subtype is submitted
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition(StringType.class));
        // then - the delegation is the contract under test: either HAPI resolves the primitive
        // definition ("string") or it reports "unknown" through an empty Optional, but the
        // underlying IllegalArgumentException must never escape.
        assertNotNull(result, "The returned Optional must never be null.");
        result.ifPresent(definition -> assertEquals(EXPECTED_PRIMITIVE_STRING_ELEMENT_NAME, definition.getName(), "A data type must be resolved with its primitive element name."));
    }

    @Test
    @DisplayName("getElementDefinition(Class) hands the definition of the context back unchanged (identity)")
    @SuppressWarnings("rawtypes")
    void test_GetElementDefinition_DelegatesLookupToTheFhirContext() {
        // given - a context which delivers a recognisable definition instance
        final FhirContext mockedContext = Mockito.mock(FhirContext.class);
        final BaseRuntimeElementDefinition<?> definition = Mockito.mock(BaseRuntimeElementDefinition.class);
        // doReturn(...) is used instead of when(...).thenReturn(...) because the wildcard
        // return type would otherwise trigger incompatible generic captures.
        Mockito.lenient().doReturn(definition).when(mockedContext).getElementDefinition(Patient.class);
        givenContextReplacement(mockedContext);
        // when
        final Optional<BaseRuntimeElementDefinition<?>> result = underTest.getElementDefinition(Patient.class);
        // then - the very same instance is returned and the lookup happened exactly once
        assertTrue(result.isPresent(), "The stubbed definition must be wrapped into a present Optional.");
        assertSame(definition, result.orElseThrow(), "logger.exit(...) must forward the Optional without wrapping or copying its content.");
        Mockito.verify(mockedContext).getElementDefinition(Patient.class);
    }

    @ParameterizedTest(name = "[{index}] a null definition is reported as Optional.empty()")
    @MethodSource("typesResolvedAsNullByTheContext")
    @DisplayName("getElementDefinition(Class) returns an empty Optional when the context resolves nothing")
    void test_GetElementDefinition_EmptyWhenContextResolvesNullDefinition(final Class<? extends IBase> theElementType) {
        // given - a context whose lookup succeeds but answers null
        final FhirContext mockedContext = Mockito.mock(FhirContext.class);
        Mockito.lenient().doReturn(null).when(mockedContext).getElementDefinition(theElementType);
        givenContextReplacement(mockedContext);
        // when
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition(theElementType));
        // then - Optional.ofNullable(null) => empty, and no debug logging happens
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isEmpty(), "A null definition must be translated into an empty Optional instead of an exception.");
    }

    @Test
    @DisplayName("getElementDefinition(Class) swallows the error raised for an IBase subtype unknown to HAPI")
    void test_GetElementDefinition_EmptyForIbaseTypeUnknownToTheContext() {
        // given - a dynamically created IBase implementation which no structure definition knows
        givenConfiguredFhirVersion();
        final Class<? extends IBase> unknownType = anyUnknownIbaseType();
        // when
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition(unknownType));
        // then - the IllegalArgumentException of the context is caught and mapped to empty
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isEmpty(), "An unregistered IBase subtype must degrade into an empty Optional.");
    }

    @Test
    @DisplayName("getElementDefinition(Class) tolerates an unusable (null) internal FhirContext")
    void test_GetElementDefinition_EmptyWhenInternalContextIsUnavailable() {
        // given - the private get() is forced to deliver null
        givenContextReplacement(null);
        // when
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition(Patient.class));
        // then - the resulting NullPointerException is caught internally
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isEmpty(), "A missing FhirContext must not abort the caller with a runtime exception.");
    }

    @Test
    @DisplayName("getElementDefinition(Class) swallows an arbitrary RuntimeException of the context lookup")
    void test_GetElementDefinition_EmptyWhenContextThrowsRuntimeException() {
        // given
        final FhirContext mockedContext = Mockito.mock(FhirContext.class);
        Mockito.lenient().doThrow(new RuntimeException("boom")).when(mockedContext).getElementDefinition(Mockito.<Class<? extends IBase>>any());
        givenContextReplacement(mockedContext);
        // when
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition(Patient.class));
        // then - "boom" is logged at debug level and never rethrown
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isEmpty(), "Unchecked exceptions of the lookup must be mapped to an empty Optional.");
    }

    @Test
    @DisplayName("getElementDefinition(Class) degrades gracefully on a SecurityException of the context")
    void test_GetElementDefinition_EmptyWhenContextRejectsWithSecurityException() {
        // given - restricted sandbox / OSGi style permission failure
        final FhirContext mockedContext = Mockito.mock(FhirContext.class);
        Mockito.lenient().doThrow(new SecurityException("access denied to StructureDefinitions")).when(mockedContext).getElementDefinition(Mockito.<Class<? extends IBase>>any());
        givenContextReplacement(mockedContext);
        // when
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition(Patient.class));
        // then
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isEmpty(), "A SecurityException is a RuntimeException and must be handled by the catch clause.");
    }

    @Test
    @DisplayName("@XSlf4j wires an initialised logger into the provider (precondition for entry/exit/debug)")
    void test_LoggingContract_LoggerInfrastructureIsAvailable() {
        // given / when - the Lombok generated logger field must exist and be initialised
        final Field loggerField = findStaticLoggerField();
        Assumptions.assumeTrue(loggerField != null, "No static logger field generated by @XSlf4j detected - logging assertions are skipped.");
        final Object logger = assertDoesNotThrow(() -> {
            loggerField.setAccessible(true);
            return loggerField.get(null);
        });
        // then
        assertNotNull(logger, "@XSlf4j must initialise the logger eagerly so entry/exit/debug can be used.");
    }

    @Test
    @DisplayName("Logging contract: the success path completes entry/exit and returns the untouched Optional")
    void test_LoggingContract_SuccessPathCompletesEntryAndExit() {
        // given
        givenConfiguredFhirVersion();
        // when
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition(Patient.class));
        // then - logger.entry(...) accepted the raw argument and logger.exit(...) forwarded the
        // Optional unchanged; a repeated invocation therefore delivers an equivalent Optional and
        // no debug noise (debug is reserved for the failure branch) can be observed.
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isPresent(), "A definition for Patient must be resolvable.");
        assertEquals(EXPECTED_PATIENT_ELEMENT_NAME, result.orElseThrow().getName());
        assertEquals(result, underTest.getElementDefinition(Patient.class), "logger.exit(...) must not alter the Optional on its way back to the caller.");
    }

    @Test
    @DisplayName("Logging contract: a null argument is tolerated by logger.entry and still ends with exit(empty)")
    void test_LoggingContract_NullArgumentDoesNotBreakTheLoggingHelpers() {
        // given
        givenConfiguredFhirVersion();
        // when - XSlf4j accepts a null argument without throwing
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition((Class<? extends IBase>) null));
        // then - the failure path emitted the debug message and terminated with an empty Optional
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isEmpty(), "The terminating logger.exit(...) call must hand back an empty Optional.");
    }

    @Test
    @DisplayName("Logging contract: the failure branch is terminated by an empty Optional although debug was logged")
    void test_LoggingContract_FailurePathIsTerminatedByAnEmptyOptional() {
        // given
        givenConfiguredFhirVersion();
        final Class<? extends IBase> unknownType = anyUnknownIbaseType();
        // when - the context throws, logger.debug("Unable to load element definition for {}", ...) runs
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> underTest.getElementDefinition(unknownType));
        // then
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isEmpty(), "Even after the debug statement the method must terminate with logger.exit(Optional.empty()).");
    }

    @Test
    @DisplayName("A transient failure leaves no cached negative state - the next lookup succeeds")
    void test_Recovery_NoNegativeCachingAfterTransientFailure() {
        // given
        givenConfiguredFhirVersion();
        // when - first a lookup which fails, afterwards a valid one on the very same instance
        final Optional<BaseRuntimeElementDefinition<?>> failingCall = underTest.getElementDefinition(anyUnknownIbaseType());
        final Optional<BaseRuntimeElementDefinition<?>> succeedingCall = underTest.getElementDefinition(Patient.class);
        // then
        assertTrue(failingCall.isEmpty(), "The failing lookup must be reported as empty.");
        assertTrue(succeedingCall.isPresent(), "The singleton must not remember the previous failure.");
        assertEquals(EXPECTED_PATIENT_ELEMENT_NAME, succeedingCall.orElseThrow().getName());
    }

    @Test
    @DisplayName("A re-stubbed context turns a failing lookup into a succeeding one on the same mock")
    @SuppressWarnings("rawtypes")
    void test_Recovery_MockedContextSwitchesFromFailureToSuccess() {
        // given - one mock which initially explodes
        final FhirContext mockedContext = Mockito.mock(FhirContext.class);
        Mockito.lenient().doThrow(new RuntimeException("transient")).when(mockedContext).getElementDefinition(Mockito.<Class<? extends IBase>>any());
        givenContextReplacement(mockedContext);
        // when - first invocation fails ...
        final Optional<BaseRuntimeElementDefinition<?>> firstCall = underTest.getElementDefinition(Patient.class);
        // ... and the very same mock is re-stubbed to deliver a definition
        final BaseRuntimeElementDefinition<?> patientDefinition = Mockito.mock(BaseRuntimeElementDefinition.class);
        Mockito.lenient().doReturn(EXPECTED_PATIENT_ELEMENT_NAME).when(patientDefinition).getName();
        Mockito.reset(mockedContext);
        // doReturn(...) avoids the incompatible generic capture of the wildcard return type
        Mockito.lenient().doReturn(patientDefinition).when(mockedContext).getElementDefinition(Patient.class);
        final Optional<BaseRuntimeElementDefinition<?>> secondCall = underTest.getElementDefinition(Patient.class);
        // then
        assertTrue(firstCall.isEmpty(), "The failing invocation must yield an empty Optional.");
        assertTrue(secondCall.isPresent(), "The recovered invocation must yield the definition again.");
        assertEquals(EXPECTED_PATIENT_ELEMENT_NAME, secondCall.orElseThrow().getName());
    }

    @Test
    @DisplayName("Eight parallel lookups on the shared singleton neither interfere nor leak exceptions")
    void test_Concurrency_ParallelLookupsOnTheSharedSingleton() throws Exception {
        // given
        givenConfiguredFhirVersion();
        final ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_LOOKUP_COUNT);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<Optional<BaseRuntimeElementDefinition<?>>>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < CONCURRENT_LOOKUP_COUNT; i++) {
                final Callable<Optional<BaseRuntimeElementDefinition<?>>> task = () -> {
                    startGate.await();
                    return underTest.getElementDefinition(Patient.class);
                };
                futures.add(executor.submit(task));
            }
            // when - all threads fire simultaneously
            startGate.countDown();
            // then - every thread receives a usable Optional, none of them sees an exception
            int resolved = 0;
            for (final Future<Optional<BaseRuntimeElementDefinition<?>>> future : futures) {
                final Optional<BaseRuntimeElementDefinition<?>> result = future.get(ASYNC_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                assertNotNull(result, "Every thread must receive a non-null Optional.");
                if (result.isPresent()) {
                    resolved++;
                    assertEquals(EXPECTED_PATIENT_ELEMENT_NAME, result.orElseThrow().getName());
                }
            }
            assertEquals(CONCURRENT_LOOKUP_COUNT, resolved, "With a healthy FhirContext every parallel lookup must resolve the Patient definition.");
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("Parallel lookups against a flapping context are isolated per invocation")
    @SuppressWarnings("rawtypes")
    void test_Concurrency_FlappingContextIsIsolatedPerInvocation() throws Exception {
        // given - a context which alternates between throwing and answering
        final AtomicInteger invocations = new AtomicInteger();
        final BaseRuntimeElementDefinition<?> definition = Mockito.mock(BaseRuntimeElementDefinition.class);
        final FhirContext flappingContext = Mockito.mock(FhirContext.class);
        Mockito.lenient().when(flappingContext.getElementDefinition(Mockito.<Class<? extends IBase>>any())).thenAnswer(invocation -> {
            if (invocations.getAndIncrement() % 2 == 0) {
                throw new IllegalStateException("flapping context");
            }
            return definition;
        });
        givenContextReplacement(flappingContext);
        final ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_LOOKUP_COUNT);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<Optional<BaseRuntimeElementDefinition<?>>>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < CONCURRENT_LOOKUP_COUNT; i++) {
                final Callable<Optional<BaseRuntimeElementDefinition<?>>> task = () -> {
                    startGate.await();
                    return underTest.getElementDefinition(Patient.class);
                };
                futures.add(executor.submit(task));
            }
            // when
            startGate.countDown();
            // then - each invocation is answered individually, no exception escapes any thread
            int succeeded = 0;
            int degraded = 0;
            for (final Future<Optional<BaseRuntimeElementDefinition<?>>> future : futures) {
                final Optional<BaseRuntimeElementDefinition<?>> result = future.get(ASYNC_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                assertNotNull(result, "Every thread must receive a non-null Optional.");
                if (result.isPresent()) {
                    succeeded++;
                } else {
                    degraded++;
                }
            }
            assertEquals(CONCURRENT_LOOKUP_COUNT, succeeded + degraded, "No invocation may be lost.");
            assertTrue(succeeded > 0, "At least one lookup must be reported as successful.");
            assertTrue(degraded > 0, "At least one lookup must degrade into an empty Optional.");
        } finally {
            executor.shutdownNow();
        }
    }
}
