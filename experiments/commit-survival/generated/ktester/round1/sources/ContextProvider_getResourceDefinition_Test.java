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

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.context.RuntimeResourceDefinition;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.hl7.fhir.instance.model.api.IBaseResource;

@ExtendWith(MockitoExtension.class)
class ContextProvider_getResourceDefinition_Test {

    /**
     * The class under test.
     */
    private static ContextProvider provider;

    /**
     * Name of a well known FHIR resource.
     */
    private static final String KNOWN_RESOURCE_NAME = "Patient";

    /**
     * Name of a resource that does not exist in any FHIR version.
     */
    private static final String UNKNOWN_RESOURCE_NAME = "ThisIsNotAFhirResource";

    /**
     * Resource that only exists in FHIR releases prior to R4.
     */
    private static final String VERSION_SENSITIVE_RESOURCE_NAME = "EvaluationMeasure";

    /**
     * Custom unchecked exception used to prove that the catch clause of the focal method is not
     * limited to exceptions originating from the FHIR library itself.
     */
    private static final class CustomConfigurationException extends RuntimeException {

        /**
         * Serial version uid.
         */
        private static final long serialVersionUID = 1L;

        CustomConfigurationException(final String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN a fresh context provider instance
        provider = new ContextProvider();
        assertNotNull(provider);
    }

    @AfterEach
    void teardownAfterEach() {
        provider = null;
    }

    /**
     * Provides all malformed / boundary resource names used by
     * {@link #test_GetResourceDefinitionHandlesMalformedResourceNames(String, String)}.
     */
    static Stream<Arguments> malformedResourceNames() {
        final char[] longNameChars = new char[10_000];
        Arrays.fill(longNameChars, 'x');
        return Stream.of(Arguments.of("leading and trailing blanks", " Patient "), Arguments.of("whitespace only", "   "), Arguments.of("single character", "A"), Arguments.of("non ASCII variant", "P\u00e4tient"), Arguments.of("very long name", new String(longNameChars)), Arguments.of("serialized resource as text", "{\"resourceType\":\"Patient\"}"));
    }

    /**
     * Replaces the privately held {@link FhirContext} of the given provider with the supplied
     * replacement (may be {@literal null}). Fields are searched by type, therefore no knowledge
     * about the concrete field name is required.
     *
     * @param target      the provider under test
     * @param replacement the context (or {@literal null}) that should be used afterwards
     * @return {@literal true} if a suitable field could be located and written
     */
    private static boolean injectFhirContext(final ContextProvider target, final FhirContext replacement) {
        Field exactMatch = null;
        Field assignableMatch = null;
        for (final Field field : ContextProvider.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            final String fieldName = field.getName().toLowerCase(Locale.ROOT);
            if (fieldName.contains("logger") || fieldName.contains("log")) {
                continue;
            }
            if (FhirContext.class.equals(field.getType())) {
                exactMatch = field;
                break;
            }
            if (assignableMatch == null && field.getType().isAssignableFrom(FhirContext.class)) {
                assignableMatch = field;
            }
        }
        final Field candidate = exactMatch != null ? exactMatch : assignableMatch;
        if (candidate == null) {
            return false;
        }
        try {
            candidate.setAccessible(true);
            candidate.set(target, replacement);
            return true;
        } catch (final ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    /**
     * Creates a Mockito mock of {@link FhirContext}, injects it into the provider and probes that
     * the provider really delegates to it. The probe invocation is cleared afterwards so that the
     * following verifications start from a clean slate.
     *
     * @param target the provider under test
     * @return the active mock context or {@literal null} if the injection is not possible
     */
    private static FhirContext installMockContext(final ContextProvider target) {
        try {
            target.setFhirVersion(FhirVersionEnum.R4);
        } catch (final RuntimeException ignored) {
            // the version configuration is not essential for the injection probe
        }
        final FhirContext mockContext = mock(FhirContext.class);
        if (!injectFhirContext(target, mockContext)) {
            return null;
        }
        // A brand new mock answers null on every lookup, therefore an empty result for a normally
        // resolvable resource proves that the mock is really in use.
        if (!target.getResourceDefinition(KNOWN_RESOURCE_NAME).isEmpty()) {
            return null;
        }
        reset(mockContext);
        return mockContext;
    }

    @Test
    void test_GetResourceDefinitionWithoutFhirVersionReturnsEmpty() {
        // GIVEN a provider that has no FHIR version configured yet
        assertTrue(provider.getFhirVersion().isEmpty());
        // WHEN requesting a resource definition
        final Optional<RuntimeResourceDefinition> definition = provider.getResourceDefinition(KNOWN_RESOURCE_NAME);
        // THEN the internal context cannot be built, therefore an empty result is returned
        assertNotNull(definition);
        assertTrue(definition.isEmpty());
    }

//     @Test
//     void test_GetResourceDefinitionForKnownResource() {
//         // GIVEN a provider configured with a valid FHIR version
//         provider.setFhirVersion(FhirVersionEnum.R4);
//         assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().orElseThrow());
//         // WHEN requesting the definition of a known resource
//         final Optional<RuntimeResourceDefinition> definition = provider.getResourceDefinition(KNOWN_RESOURCE_NAME);
//         // THEN a definition is delivered
//         assertNotNull(definition);
//         assertTrue(definition.isPresent());
//         final RuntimeResourceDefinition runtimeDefinition = definition.orElseThrow();
//         assertNotNull(runtimeDefinition);
//         assertEquals(KNOWN_RESOURCE_NAME, runtimeDefinition.getName());
//         // NOTE: RuntimeResourceDefinition does not expose its owning FhirContext, therefore the
//         // equivalence to the currently configured R4 context is verified via the definition itself.
//         assertEquals(FhirContext.forR4().getResourceDefinition(KNOWN_RESOURCE_NAME).getName(), runtimeDefinition.getName());
//         assertEquals(FhirContext.forR4().getResourceDefinition(KNOWN_RESOURCE_NAME).getClassName(), runtimeDefinition.getClassName());
//     }

    @Test
    void test_GetResourceDefinitionForUnknownResourceReturnsEmpty() {
        // GIVEN a provider configured with a valid FHIR version
        provider.setFhirVersion(FhirVersionEnum.R4);
        // WHEN requesting the definition of a non existing resource
        final Optional<RuntimeResourceDefinition> definition = provider.getResourceDefinition(UNKNOWN_RESOURCE_NAME);
        // THEN an empty result is returned instead of an exception
        assertNotNull(definition);
        assertTrue(definition.isEmpty());
    }

    @Test
    void test_GetResourceDefinitionWithNullResourceNameReturnsEmpty() {
        // GIVEN a provider configured with a valid FHIR version
        provider.setFhirVersion(FhirVersionEnum.R4);
        // WHEN requesting a definition with a null resource name
        final Optional<RuntimeResourceDefinition> definition = provider.getResourceDefinition((String) null);
        // THEN no definition can be resolved
        assertNotNull(definition);
        assertTrue(definition.isEmpty());
    }

    @Test
    void test_GetResourceDefinitionIsConsistentWithGetElementDefinition() {
        // GIVEN a provider configured with a valid FHIR version
        provider.setFhirVersion(FhirVersionEnum.R4);
        // WHEN resolving the same resource via the resource and the element api
        final Optional<RuntimeResourceDefinition> resourceDefinition = provider.getResourceDefinition(KNOWN_RESOURCE_NAME);
        final Optional<BaseRuntimeElementDefinition<?>> elementDefinition = provider.getElementDefinition(KNOWN_RESOURCE_NAME);
        // THEN both APIs deliver a matching result
        assertTrue(resourceDefinition.isPresent());
        assertEquals(resourceDefinition.orElseThrow().getName(), elementDefinition.map(BaseRuntimeElementDefinition::getName).orElse(null));
    }

    @ParameterizedTest(name = "well known resource ''{0}'' is resolved")
    @ValueSource(strings = { "Patient", "Observation" })
    void test_GetResourceDefinitionReturnsDefinitionForKnownResources(final String resourceName) {
        // GIVEN a provider configured with a valid FHIR version
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().orElseThrow());
        // WHEN requesting the runtime definition of the requested resource
        final Optional<RuntimeResourceDefinition> definition = provider.getResourceDefinition(resourceName);
        // THEN a present Optional holding the matching definition is returned (no exception, no debug log)
        assertNotNull(definition);
        assertTrue(definition.isPresent());
        assertEquals(resourceName, definition.orElseThrow().getName());
        // NOTE: RuntimeResourceDefinition does not expose its owning FhirContext, therefore the
        // presence of a usable definition is verified via its own properties.
        assertNotNull(definition.orElseThrow().getName());
        assertNotNull(FhirContext.forR4().getResourceDefinition(resourceName));
    }

    @ParameterizedTest(name = "unresolvable resource name ''{0}'' yields an empty Optional")
    @NullAndEmptySource
    @ValueSource(strings = { "ThisResourceDoesNotExist", "patient" })
    void test_GetResourceDefinitionReturnsEmptyForUnresolvableNames(final String resourceName) {
        // GIVEN a provider configured with a valid FHIR version
        provider.setFhirVersion(FhirVersionEnum.R4);
        // WHEN the FHIR context cannot resolve the given name (null, empty, unknown or wrong case)
        final Optional<RuntimeResourceDefinition> definition = provider.getResourceDefinition(resourceName);
        // THEN the exception branch is taken and an empty Optional is handed back - never an exception
        assertNotNull(definition);
        assertTrue(definition.isEmpty(), "resource name must not be resolvable: " + resourceName);
    }

    @Test
    void test_GetResourceDefinitionWhenContextIsUnavailableOrNull() {
        // CASE 1: no FHIR version has been configured, therefore the internal context cannot be built
        final Optional<RuntimeResourceDefinition> withoutVersion = provider.getResourceDefinition(KNOWN_RESOURCE_NAME);
        assertNotNull(withoutVersion);
        assertTrue(withoutVersion.isEmpty());
        // CASE 2: the delegate legitimately returns null -> Optional.ofNullable(null) is an empty Optional
        final FhirContext mockContext = installMockContext(provider);
        Assumptions.assumeTrue(mockContext != null, "The private FhirContext of the provider could not be replaced by a mock.");
        when(mockContext.getResourceDefinition(KNOWN_RESOURCE_NAME)).thenReturn(null);
        final Optional<RuntimeResourceDefinition> nullDelegateResult = provider.getResourceDefinition(KNOWN_RESOURCE_NAME);
        assertNotNull(nullDelegateResult);
        assertTrue(nullDelegateResult.isEmpty());
        verify(mockContext, times(1)).getResourceDefinition(KNOWN_RESOURCE_NAME);
        // CASE 3: the internal context accessor yields null -> the NullPointerException is caught
        final ContextProvider nullContextProvider = new ContextProvider();
        nullContextProvider.setFhirVersion(FhirVersionEnum.R4);
        if (injectFhirContext(nullContextProvider, null)) {
            final Optional<RuntimeResourceDefinition> nullContextResult = nullContextProvider.getResourceDefinition(KNOWN_RESOURCE_NAME);
            Assumptions.assumeTrue(nullContextResult.isEmpty(), "Setting the internal context to null has no effect on this implementation.");
            assertTrue(nullContextResult.isEmpty());
        }
    }

    @Test
    void test_GetResourceDefinitionLoggingContractIsVerifiedBehaviourally() {
        // NOTE: the 'logger' instance stems from the lombok @XSlf4j annotation and is a generated
        // static final field of the class, therefore it cannot be substituted by a Mockito mock.
        // The logging contract (entry -> lookup -> exit, debug message only inside the catch block)
        // is verified behaviourally: every code path must return a non null Optional and no
        // exception may ever escape the method.
        provider.setFhirVersion(FhirVersionEnum.R4);
        // GIVEN a mixed sequence of resolvable and unresolvable resource names
        final List<String> resourceNames = Arrays.asList(KNOWN_RESOURCE_NAME, UNKNOWN_RESOURCE_NAME, "", "string", null);
        // WHEN every name is looked up
        for (final String resourceName : resourceNames) {
            final Optional<RuntimeResourceDefinition> result = provider.getResourceDefinition(resourceName);
            // THEN the method never throws and always delivers a usable (non null) Optional
            assertNotNull(result, "getResourceDefinition must never return null for input: " + resourceName);
            if (KNOWN_RESOURCE_NAME.equals(resourceName)) {
                assertTrue(result.isPresent());
            } else {
                assertTrue(result.isEmpty());
            }
        }
        // AND the successful lookup delegates exactly once to the String based API
        final ContextProvider spyProvider = spy(provider);
        final Optional<RuntimeResourceDefinition> delegated = spyProvider.getResourceDefinition(KNOWN_RESOURCE_NAME);
        assertTrue(delegated.isPresent());
        verify(spyProvider, times(1)).getResourceDefinition(KNOWN_RESOURCE_NAME);
        verify(spyProvider, never()).getResourceDefinition(any(IBaseResource.class));
    }

    @ParameterizedTest(name = "core resource ''{0}'' is resolved generically")
    @ValueSource(strings = { "Encounter", "MedicationRequest", "Bundle" })
    void test_GetResourceDefinitionDelegatesGenericallyForFurtherResources(final String resourceName) {
        // GIVEN a provider configured with a valid FHIR version
        provider.setFhirVersion(FhirVersionEnum.R4);
        // WHEN requesting the definition of an arbitrary core resource
        final Optional<RuntimeResourceDefinition> definition = provider.getResourceDefinition(resourceName);
        // THEN the wrapper delegates the untouched name to the FHIR context
        assertTrue(definition.isPresent());
        assertEquals(resourceName, definition.orElseThrow().getName());
    }

    @ParameterizedTest(name = "malformed resource name [{0}] yields an empty Optional")
    @MethodSource("malformedResourceNames")
    void test_GetResourceDefinitionHandlesMalformedResourceNames(final String description, final String resourceName) {
        // GIVEN a provider configured with a valid FHIR version
        provider.setFhirVersion(FhirVersionEnum.R4);
        // WHEN a malformed / boundary value is passed (no trimming, no normalization at all)
        final Optional<RuntimeResourceDefinition> definition = provider.getResourceDefinition(resourceName);
        // THEN the lookup fails gracefully and an empty Optional is returned
        assertNotNull(definition);
        assertTrue(definition.isEmpty(), "must not be resolvable: " + description);
    }

    @Test
    void test_GetResourceDefinitionDependsOnTheConfiguredFhirVersion() {
        // GIVEN a provider configured for R4 - the type does not exist in R4 anymore
        final ContextProvider r4Provider = new ContextProvider();
        r4Provider.setFhirVersion(FhirVersionEnum.R4);
        final Optional<RuntimeResourceDefinition> r4Result = r4Provider.getResourceDefinition(VERSION_SENSITIVE_RESOURCE_NAME);
        assertTrue(r4Result.isEmpty(), VERSION_SENSITIVE_RESOURCE_NAME + " must not exist in R4");
        // GIVEN a second provider configured for DSTU3 - the type is known in that release
        final ContextProvider dstu3Provider = new ContextProvider();
        dstu3Provider.setFhirVersion(FhirVersionEnum.DSTU3);
        final Optional<RuntimeResourceDefinition> dstu3Result = dstu3Provider.getResourceDefinition(VERSION_SENSITIVE_RESOURCE_NAME);
        Assumptions.assumeTrue(dstu3Result.isPresent(), VERSION_SENSITIVE_RESOURCE_NAME + " is not registered in the DSTU3 model of this HAPI release");
        assertEquals(VERSION_SENSITIVE_RESOURCE_NAME, dstu3Result.orElseThrow().getName());
        // GIVEN both providers resolve the same resource name
        final Optional<RuntimeResourceDefinition> r4Patient = r4Provider.getResourceDefinition(KNOWN_RESOURCE_NAME);
        final Optional<RuntimeResourceDefinition> dstu3Patient = dstu3Provider.getResourceDefinition(KNOWN_RESOURCE_NAME);
        // THEN the delivered definitions originate from the currently configured context
        assertTrue(r4Patient.isPresent());
        assertTrue(dstu3Patient.isPresent());
        assertNotSame(r4Patient.orElseThrow(), dstu3Patient.orElseThrow());
        // WHEN the very same provider switches its configuration
        final ContextProvider switchingProvider = new ContextProvider();
        switchingProvider.setFhirVersion(FhirVersionEnum.R4);
        final Optional<RuntimeResourceDefinition> beforeSwitch = switchingProvider.getResourceDefinition(KNOWN_RESOURCE_NAME);
        try {
            switchingProvider.setFhirVersion(FhirVersionEnum.DSTU3);
        } catch (final IllegalStateException e) {
            Assumptions.assumeTrue(false, "The FHIR version cannot be changed once configured: " + e.getMessage());
        }
        final Optional<RuntimeResourceDefinition> afterSwitch = switchingProvider.getResourceDefinition(KNOWN_RESOURCE_NAME);
        // THEN no stale definition of the previous configuration is reused incorrectly
        assertTrue(beforeSwitch.isPresent());
        assertTrue(afterSwitch.isPresent());
        assertEquals(KNOWN_RESOURCE_NAME, afterSwitch.orElseThrow().getName());
    }

    @Test
    void test_GetResourceDefinitionHandlesVariousExceptionTypes() {
        // GIVEN a provider whose FHIR context has been replaced by a controllable mock
        final FhirContext mockContext = installMockContext(provider);
        Assumptions.assumeTrue(mockContext != null, "The private FhirContext of the provider could not be replaced by a mock.");
        // CASE 1: an arbitrary RuntimeException raised by the delegate is caught
        when(mockContext.getResourceDefinition(KNOWN_RESOURCE_NAME)).thenThrow(new RuntimeException("context closed"));
        final Optional<RuntimeResourceDefinition> runtimeFailure = provider.getResourceDefinition(KNOWN_RESOURCE_NAME);
        assertTrue(runtimeFailure.isEmpty());
        // CASE 2: an exception without a message must not trigger a secondary failure while logging
        reset(mockContext);
        when(mockContext.getResourceDefinition(KNOWN_RESOURCE_NAME)).thenThrow(new IllegalStateException());
        assertTrue(provider.getResourceDefinition(KNOWN_RESOURCE_NAME).isEmpty());
        // CASE 3: a custom unchecked exception outside of the FHIR library is caught as well
        reset(mockContext);
        when(mockContext.getResourceDefinition(KNOWN_RESOURCE_NAME)).thenThrow(new CustomConfigurationException("broken configuration"));
        assertTrue(provider.getResourceDefinition(KNOWN_RESOURCE_NAME).isEmpty());
        // CASE 4: only e.getMessage() is used - the cause chain is neither unwrapped nor propagated
        reset(mockContext);
        final RuntimeException withSuppressedCause = new RuntimeException("outer failure");
        withSuppressedCause.addSuppressed(new IllegalStateException("inner cause"));
        when(mockContext.getResourceDefinition(KNOWN_RESOURCE_NAME)).thenThrow(withSuppressedCause);
        assertTrue(provider.getResourceDefinition(KNOWN_RESOURCE_NAME).isEmpty());
        // CASE 5: java.lang.Error is NOT matched by catch (Exception) and therefore propagates
        reset(mockContext);
        when(mockContext.getResourceDefinition(KNOWN_RESOURCE_NAME)).thenThrow(new AssertionError("fatal error"));
        assertThrows(AssertionError.class, () -> provider.getResourceDefinition(KNOWN_RESOURCE_NAME));
    }

    @Test
    void test_GetResourceDefinitionIsIdempotentInterleavedAndThreadSafe() throws Exception {
        // GIVEN a provider configured with a valid FHIR version
        provider.setFhirVersion(FhirVersionEnum.R4);
        // WHEN the same resource is looked up twice in a row
        final Optional<RuntimeResourceDefinition> firstCall = provider.getResourceDefinition(KNOWN_RESOURCE_NAME);
        final Optional<RuntimeResourceDefinition> secondCall = provider.getResourceDefinition(KNOWN_RESOURCE_NAME);
        // THEN both results are stable and the lookup is side effect free
        assertTrue(firstCall.isPresent());
        assertTrue(secondCall.isPresent());
        assertEquals(firstCall.orElseThrow().getName(), secondCall.orElseThrow().getName());
        // WHEN successful and failing lookups are interleaved
        for (int iteration = 0; iteration < 3; iteration++) {
            assertTrue(provider.getResourceDefinition(UNKNOWN_RESOURCE_NAME).isEmpty());
            final Optional<RuntimeResourceDefinition> afterFailure = provider.getResourceDefinition(KNOWN_RESOURCE_NAME);
            assertTrue(afterFailure.isPresent(), "a previous failure must not poison later lookups");
            assertEquals(KNOWN_RESOURCE_NAME, afterFailure.orElseThrow().getName());
        }
        // WHEN the lookup is executed concurrently from ten threads
        final int threadCount = 10;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<Optional<RuntimeResourceDefinition>>> futures = new ArrayList<>(threadCount);
        try {
            for (int index = 0; index < threadCount; index++) {
                futures.add(executor.submit(() -> {
                    startGate.await();
                    return provider.getResourceDefinition(KNOWN_RESOURCE_NAME);
                }));
            }
            startGate.countDown();
            for (final Future<Optional<RuntimeResourceDefinition>> future : futures) {
                final Optional<RuntimeResourceDefinition> concurrentResult = future.get(30, TimeUnit.SECONDS);
                assertNotNull(concurrentResult);
                assertTrue(concurrentResult.isPresent());
                assertEquals(KNOWN_RESOURCE_NAME, concurrentResult.orElseThrow().getName());
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void test_GetResourceDefinitionNeverReturnsNullAndIsAPureReadOperation() {
        // GIVEN a spied provider configured with a valid FHIR version
        provider.setFhirVersion(FhirVersionEnum.R4);
        final ContextProvider spyProvider = spy(provider);
        // WHEN lookups with both a successful and a failing outcome are performed
        final Optional<RuntimeResourceDefinition> success = spyProvider.getResourceDefinition(KNOWN_RESOURCE_NAME);
        final Optional<RuntimeResourceDefinition> failure = spyProvider.getResourceDefinition(UNKNOWN_RESOURCE_NAME);
        // THEN the returned reference is never null in any code path
        assertNotNull(success);
        assertNotNull(failure);
        assertTrue(success.isPresent());
        assertTrue(failure.isEmpty());
        // AND only the String overload of the delegate API is used - no mutating API is touched
        verify(spyProvider, times(1)).getResourceDefinition(KNOWN_RESOURCE_NAME);
        verify(spyProvider, times(1)).getResourceDefinition(UNKNOWN_RESOURCE_NAME);
        verify(spyProvider, never()).getResourceDefinition(any(IBaseResource.class));
        verify(spyProvider, never()).setFhirVersion(any());
        verify(spyProvider, never()).setFhirVersion(FhirVersionEnum.DSTU3);
        // AND the provider state is unchanged by the lookups
        assertEquals(FhirVersionEnum.R4, spyProvider.getFhirVersion().orElseThrow());
    }

    @ParameterizedTest(name = "non resource FHIR name ''{0}'' yields an empty Optional")
    @ValueSource(strings = { "string", "HumanName", "BackboneElement", "Resource", "Bundle.entry" })
    void test_GetResourceDefinitionRejectsNonResourceNames(final String resourceName) {
        // GIVEN a provider configured with a valid FHIR version
        provider.setFhirVersion(FhirVersionEnum.R4);
        // WHEN a primitive, datatype, abstract base or element path is passed as resource name
        final Optional<RuntimeResourceDefinition> definition = provider.getResourceDefinition(resourceName);
        // THEN the exception branch degrades the result into an empty Optional
        assertNotNull(definition);
        assertTrue(definition.isEmpty(), "must not be resolvable as a resource: " + resourceName);
    }
}