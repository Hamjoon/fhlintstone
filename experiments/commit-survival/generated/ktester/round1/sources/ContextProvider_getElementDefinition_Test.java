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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ca.uhn.fhir.context.BaseRuntimeElementDefinition;
import ca.uhn.fhir.context.FhirVersionEnum;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import ca.uhn.fhir.context.FhirContext;
import static org.junit.jupiter.api.Assertions.assertFalse;

@ExtendWith(MockitoExtension.class)
class ContextProvider_getElementDefinition_Test {

    /**
     * Element name that is known in every supported FHIR version used below.
     */
    private static final String KNOWN_ELEMENT_NAME = "Patient";

    /**
     * Element name that cannot be resolved by any FHIR version.
     */
    private static final String UNKNOWN_ELEMENT_NAME = "DezzNbElementThatDoesNotExist";

    /**
     * The object under test - created fresh before every single test.
     */
    private ContextProvider provider;

    /**
     * Whitespace only element name - neither trimmed nor validated by the method.
     */
    private static final String WHITESPACE_ELEMENT_NAME = "   ";

    /**
     * FHIR version that is used whenever a functioning context is required.
     */
    private static final FhirVersionEnum TEST_FHIR_VERSION = FhirVersionEnum.R4;

    /**
     * Complex/composite data types that are candidates for the "successful resolution" group. They
     * are registered under a lower case name inside the FHIR context.
     */
    private static final String[] COMPLEX_DATA_TYPE_NAMES = { "humanname", "identifier", "codeableconcept", "reference", "period", "quantity", "coding", "address", "attachment", "meta" };

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN a brand new provider without any FHIR version configured
        provider = new ContextProvider();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference so a leaked instance can never influence
        // another test case.
        provider = null;
    }

    /**
     * Supplies all element names that the underlying FHIR context is able to resolve: two well
     * known resources ({@code Patient}, {@code Observation}) and one complex/composite data type
     * ({@code humanname}) which is registered under a lower case name.
     */
    static Stream<Arguments> resolvableElementNames() {
        final FhirContext referenceContext = FhirContext.forR4();
        return Stream.of(COMPLEX_DATA_TYPE_NAMES).filter(theName -> lookupDirectly(referenceContext, theName).isPresent()).map(theName -> Arguments.of(theName, theName));
    }

    /**
     * Reads the lazily created {@link FhirContext} of the object under test. The accessor
     * {@code get()} is private, therefore it is reached through reflection - the production code
     * itself is never modified for testing purposes.
     *
     * @param providerUnderTest
     *         the object under test, must already own a usable FHIR version
     * @return the internally used FHIR context
     */
    private static FhirContext readInternalFhirContext(final ContextProvider providerUnderTest) {
        try {
            final Method accessor = ContextProvider.class.getDeclaredMethod("get");
            accessor.setAccessible(true);
            return (FhirContext) accessor.invoke(providerUnderTest);
        } catch (final ReflectiveOperationException | RuntimeException e) {
            throw new AssertionError("The internal FhirContext could not be read", e);
        }
    }

    /**
     * Supplies the element names that are exercised by the generic consistency test. Resources are
     * deliberately part of the list as well: the assertion does not assume resolvability, it only
     * verifies that the provider never delivers anything the internal {@link FhirContext} does not
     * know - and never hides something the context is able to deliver.
     */
    static Stream<Arguments> elementNamesUnderTest() {
        return Stream.of(Arguments.of("humanname"), Arguments.of("identifier"), Arguments.of("codeableconcept"), Arguments.of("Patient"), Arguments.of("Observation"));
    }

    /**
     * Performs the very same lookup directly on the given {@link FhirContext}. Depending on the
     * FHIR version and on the kind of the supplied name the underlying context either delivers a
     * definition, delivers {@code null} or throws - all three outcomes are normalised into an
     * {@link Optional} here.
     *
     * @param theContext
     *         the context to query, never {@code null}
     * @param theElementName
     *         the element name to look up
     * @return the definition found by the context or an empty {@link Optional}
     */
    private static Optional<BaseRuntimeElementDefinition<?>> lookupDirectly(final FhirContext theContext, final String theElementName) {
        try {
            return Optional.ofNullable(theContext.getElementDefinition(theElementName));
        } catch (final RuntimeException e) {
            return Optional.empty();
        }
    }

    @Test
    @DisplayName("Returns an empty Optional when no FHIR version has been set")
    void test_GetElementDefinition_WithoutFhirVersion() {
        // GIVEN a provider that was never initialised with a FHIR version
        // WHEN requesting an element definition
        final Optional<BaseRuntimeElementDefinition<?>> result = provider.getElementDefinition(KNOWN_ELEMENT_NAME);
        // THEN the internal failure is translated into an empty Optional
        assertNotNull(result, "The returned Optional must never be null");
        assertTrue(result.isEmpty(), "Expected an empty Optional because no FHIR context could be built");
    }

    @Test
    @DisplayName("Returns the runtime element definition for a known element")
    void test_GetElementDefinition_KnownElement() {
        // GIVEN a provider with a usable FHIR version
        provider.setFhirVersion(FhirVersionEnum.R4);
        // WHEN requesting the definition of a well known element
        final Optional<BaseRuntimeElementDefinition<?>> result = provider.getElementDefinition(KNOWN_ELEMENT_NAME);
        // THEN the definition is present and describes the requested element
        assertNotNull(result, "The returned Optional must never be null");
        assertTrue(result.isPresent(), "Expected a definition for '" + KNOWN_ELEMENT_NAME + "'");
        final BaseRuntimeElementDefinition<?> definition = result.orElseThrow();
        assertNotNull(definition, "The Optional must not contain null");
        // The composite type is registered lower case - therefore the comparison ignores case.
        assertTrue(KNOWN_ELEMENT_NAME.equalsIgnoreCase(definition.getName()), "Expected definition name '" + KNOWN_ELEMENT_NAME + "' but got '" + definition.getName() + "'");
        // AND the definition really originates from the internally used FHIR context
        final FhirContext internalContext = readInternalFhirContext(provider);
        final BaseRuntimeElementDefinition<?> expected = lookupDirectly(internalContext, KNOWN_ELEMENT_NAME).orElseThrow();
        assertNotNull(expected, "The internal context must know '" + KNOWN_ELEMENT_NAME + "'");
        assertEquals(expected.getName(), definition.getName());
    }

    @Test
    @DisplayName("Returns an empty Optional for an unknown element name")
    void test_GetElementDefinition_UnknownElement() {
        // GIVEN a provider with a usable FHIR version
        provider.setFhirVersion(FhirVersionEnum.R5);
        // WHEN requesting a definition that cannot be resolved
        final Optional<BaseRuntimeElementDefinition<?>> result = provider.getElementDefinition(UNKNOWN_ELEMENT_NAME);
        // THEN an empty Optional is returned instead of an exception
        assertNotNull(result, "The returned Optional must never be null");
        assertTrue(result.isEmpty(), "Expected an empty Optional for an unresolvable element name");
    }

    @Test
    @DisplayName("Repeated lookups deliver stable results")
    void test_GetElementDefinition_CalledTwice() {
        // GIVEN a provider with a usable FHIR version
        provider.setFhirVersion(FhirVersionEnum.R4);
        // WHEN the same element is resolved twice
        final Optional<BaseRuntimeElementDefinition<?>> first = provider.getElementDefinition(KNOWN_ELEMENT_NAME);
        final Optional<BaseRuntimeElementDefinition<?>> second = provider.getElementDefinition(KNOWN_ELEMENT_NAME);
        // THEN both calls deliver the very same definition instance
        assertTrue(first.isPresent(), "Expected a definition for '" + KNOWN_ELEMENT_NAME + "'");
        assertTrue(second.isPresent(), "Expected a definition for '" + KNOWN_ELEMENT_NAME + "'");
        assertSame(first.orElseThrow(), second.orElseThrow(), "The cached runtime definition must be reused");
    }

    @Test
    @DisplayName("Never propagates an exception although the input is invalid")
    void test_GetElementDefinition_NeverThrows() {
        // GIVEN a provider - even in an unusable state
        // WHEN looking up definitions with odd arguments
        // THEN no exception escapes the method
        assertDoesNotThrow(() -> provider.getElementDefinition((String) null), "A null element name must not break the contract");
        assertDoesNotThrow(() -> provider.getElementDefinition(""), "An empty element name must not break the contract");
        assertDoesNotThrow(() -> provider.getElementDefinition(WHITESPACE_ELEMENT_NAME), "A whitespace only element name must not break the contract");
        assertDoesNotThrow(() -> provider.getElementDefinition(UNKNOWN_ELEMENT_NAME), "An unknown element name must not break the contract");
    }

    @ParameterizedTest(name = "[{index}] Element ''{0}'' is resolved to a definition")
    @DisplayName("Group: Successful element definition resolution")
    @MethodSource("resolvableElementNames")
    void test_GetElementDefinition_ResolvableElementNames(final String theElementName, final String expectedDefinitionName) {
        // GIVEN a provider with a usable FHIR version
        provider.setFhirVersion(TEST_FHIR_VERSION);
        // WHEN requesting the definition of the given element
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> provider.getElementDefinition(theElementName), "The happy path must never throw");
        // THEN the definition is present and describes the requested element
        assertNotNull(result, "The returned Optional must never be null");
        assertTrue(result.isPresent(), "Expected a definition for '" + theElementName + "'");
        final BaseRuntimeElementDefinition<?> definition = result.orElseThrow();
        assertNotNull(definition, "The Optional must not contain null");
        // The composite type is registered lower case - therefore the comparison is performed
        // ignoring case.
        assertTrue(expectedDefinitionName.equalsIgnoreCase(definition.getName()), "Expected definition name '" + expectedDefinitionName + "' but got '" + definition.getName() + "'");
        // AND the very same definition is delivered by the internally used FhirContext
        final FhirContext internalContext = readInternalFhirContext(provider);
        final BaseRuntimeElementDefinition<?> expected = internalContext.getElementDefinition(theElementName);
        assertNotNull(expected, "The internal context must know '" + theElementName + "'");
        assertEquals(expected.getName(), definition.getName(), "The definition must originate from the internal FhirContext");
    }

    @ParameterizedTest(name = "[{index}] Element ''{0}'' yields an empty Optional")
    @DisplayName("Group: Null and blank element names are handled without propagating exceptions")
    @NullAndEmptySource
    @ValueSource(strings = { WHITESPACE_ELEMENT_NAME })
    void test_GetElementDefinition_NullOrBlankElementName_ReturnsEmptyOptional(final String theElementName) {
        // GIVEN a provider with a functioning FHIR context, so that the lookup really reaches
        //       the context implementation
        provider.setFhirVersion(TEST_FHIR_VERSION);
        // WHEN requesting a definition with a null, empty or whitespace only name
        // THEN no exception escapes the method ...
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> provider.getElementDefinition(theElementName), "A null/blank element name must not break the contract");
        // ... and the failure is translated into an empty Optional
        assertNotNull(result, "The returned Optional must never be null");
        assertTrue(result.isEmpty(), "Expected an empty Optional for element name '" + theElementName + "'");
    }

    @ParameterizedTest(name = "[{index}] Element ''{0}'' is delivered exactly as the internal FhirContext provides it")
    @DisplayName("Group: Element definition resolution mirrors the internal FHIR context")
    @MethodSource("elementNamesUnderTest")
    void test_GetElementDefinition_MirrorsInternalFhirContext(final String theElementName) {
        // GIVEN a provider with a usable FHIR version
        provider.setFhirVersion(TEST_FHIR_VERSION);
        // WHEN requesting the definition of the given element
        final Optional<BaseRuntimeElementDefinition<?>> result = assertDoesNotThrow(() -> provider.getElementDefinition(theElementName), "The lookup must never throw");
        // THEN the returned Optional itself is never null
        assertNotNull(result, "The returned Optional must never be null");
        final FhirContext internalContext = readInternalFhirContext(provider);
        final Optional<BaseRuntimeElementDefinition<?>> expected = lookupDirectly(internalContext, theElementName);
        if (expected.isPresent()) {
            // The context knows the element - therefore the provider must deliver it as well
            assertTrue(result.isPresent(), "Expected a definition for '" + theElementName + "'");
            final BaseRuntimeElementDefinition<?> definition = result.orElseThrow();
            assertNotNull(definition, "The Optional must not contain null");
            assertEquals(expected.get().getName(), definition.getName(), "The definition must originate from the internal FhirContext");
            assertSame(expected.get(), definition, "The definition must be the very instance held by the internal FhirContext");
        } else {
            // The context cannot resolve the name - the provider must not invent a definition
            assertTrue(result.isEmpty(), "Expected an empty Optional for '" + theElementName + "'");
            assertFalse(lookupDirectly(internalContext, theElementName).isPresent(), "The internal context must not know '" + theElementName + "'");
        }
    }
}
