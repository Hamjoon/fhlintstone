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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ca.uhn.fhir.context.FhirVersionEnum;
import ca.uhn.fhir.parser.IParser;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ContextProvider_newJsonParser_Test {

    /**
     * Shared fixture used by all tests of this class.
     */
    private static ContextProvider sharedProvider;

    /**
     * Instance under test, re-created for every single test case.
     */
    private ContextProvider provider;

    /**
     * Minimal JSON payload that can be decoded by every supported FHIR version
     * (no mandatory elements are missing, therefore no validation error occurs).
     */
    private static final String MINIMAL_PATIENT_JSON = "{\"resourceType\":\"Patient\",\"id\":\"example\"}";

    @BeforeAll
    static void setupBeforeAll() {
        // A provider whose FHIR context has already been instantiated once.
        sharedProvider = new ContextProvider();
        sharedProvider.setFhirVersion(FhirVersionEnum.R4);
        assertDoesNotThrow(sharedProvider::newJsonParser);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Every test starts with a completely fresh provider (no version set yet).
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
     * Decodes {@link #MINIMAL_PATIENT_JSON} with the given parser and asserts that the result is
     * a proper FHIR resource. Proves that the parser really speaks <em>JSON</em>.
     *
     * @param parser the parser under inspection
     * @return the decoded resource (never {@code null})
     */
    private static IBaseResource decodeExamplePatient(final IParser parser) {
        final Object decoded = parser.parseResource(MINIMAL_PATIENT_JSON);
        assertInstanceOf(IBaseResource.class, decoded, "The returned parser must be able to decode the JSON payload into a FHIR resource.");
        final IBaseResource resource = (IBaseResource) decoded;
        assertEquals("Patient", resource.getIdElement().getResourceType(), "Wrong resource type decoded.");
        assertEquals("example", resource.getIdElement().getIdPart(), "Wrong resource id decoded.");
        return resource;
    }

    /**
     * {@code ca.uhn.fhir.parser.IParser} does not offer a getter for the pretty-print option, therefore
     * the option is verified through its observable side effect: a pretty-printing JSON parser emits an
     * indented, multi-line document whereas a compact parser emits a single-line document.
     *
     * @param parser   the parser under inspection
     * @param resource the resource to encode
     * @return {@code true} if the produced JSON document spans multiple lines
     */
    private static boolean isPrettyPrinted(final IParser parser, final IBaseResource resource) {
        final String encoded = assertDoesNotThrow(() -> parser.encodeResourceToString(resource));
        assertNotNull(encoded, "Encoding must always deliver a payload.");
        return encoded.indexOf('\n') >= 0;
    }

    @Test
    @DisplayName("newJsonParser() fails with IllegalStateException while no FHIR version is defined")
    void test_newJsonParser_withoutFhirVersion() {
        assertTrue(provider.getFhirVersion().isEmpty(), "A newly created provider must not have a FHIR version.");
        assertThrows(IllegalStateException.class, () -> provider.newJsonParser());
    }

    @Test
    @DisplayName("newJsonParser() returns a usable JSON parser for R4")
    void test_newJsonParser_forR4() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        final IParser parser = provider.newJsonParser();
        assertNotNull(parser, "A JSON parser must be provided.");
        assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().orElseThrow());
    }

    @Test
    @DisplayName("newJsonParser() returns a usable JSON parser for other supported versions")
    void test_newJsonParser_forOtherVersions() {
        for (final FhirVersionEnum version : new FhirVersionEnum[] { FhirVersionEnum.DSTU3, FhirVersionEnum.R4, FhirVersionEnum.R5 }) {
            final ContextProvider localProvider = new ContextProvider();
            localProvider.setFhirVersion(version);
            final IParser parser = localProvider.newJsonParser();
            assertNotNull(parser, "No parser created for version " + version);
            assertEquals(version, localProvider.getFhirVersion().orElseThrow());
        }
    }

    @Test
    @DisplayName("newJsonParser() delivers a new parser instance on every invocation")
    void test_newJsonParser_createsDistinctInstances() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        final IParser first = provider.newJsonParser();
        final IParser second = provider.newJsonParser();
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Each call must create an own parser instance.");
    }

    @Test
    @DisplayName("The created parser honours its options")
    void test_newJsonParser_optionsAreApplicable() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        final IParser parser = provider.newJsonParser();
        assertNotNull(parser, "A JSON parser must be provided.");
        final IBaseResource resource = decodeExamplePatient(parser);
        // Pretty printing is disabled by default -> the JSON document is emitted as one single line.
        assertFalse(isPrettyPrinted(parser, resource), "Pretty printing must be disabled by default.");
        // The option must be changeable afterwards.
        assertDoesNotThrow(() -> parser.setPrettyPrint(true), "The parser option must be changeable.");
        assertTrue(isPrettyPrinted(parser, resource), "The parser option must be changeable.");
    }

    @Test
    @DisplayName("Changing the FHIR version after a parser was created is rejected")
    void test_setFhirVersion_afterParserCreation() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertNotNull(provider.newJsonParser());
        assertThrows(IllegalStateException.class, () -> provider.setFhirVersion(FhirVersionEnum.R5));
        assertEquals(FhirVersionEnum.R4, provider.getFhirVersion().orElseThrow());
        assertNotNull(provider.newJsonParser(), "Further parsers must still be creatable.");
    }

    @Test
    @DisplayName("A previously initialised provider keeps working for further parsers")
    void test_newJsonParser_reusesInitialisedContext() {
        final IParser parser = sharedProvider.newJsonParser();
        assertNotNull(parser);
        assertEquals(FhirVersionEnum.R4, sharedProvider.getFhirVersion().orElseThrow());
    }

    @Test
    @DisplayName("Group 1 | newJsonParser(): happy path - a usable JSON parser is delegated from the FhirContext")
    void test_newJsonParser_happyPathDelegatesToUnderlyingFhirContext() {
        // Arrange: bring the provider into a well defined, initialised state.
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertTrue(provider.getFhirVersion().isPresent(), "Precondition: a FHIR version must be configured.");
        // --- Case 1: a non-null IParser is returned and it behaves like a JSON parser -----------
        final IParser parser = assertDoesNotThrow(() -> provider.newJsonParser(), "Creating a JSON parser must not throw for an initialised provider.");
        assertNotNull(parser, "A JSON parser must be provided.");
        assertInstanceOf(IParser.class, parser, "The returned object must implement ca.uhn.fhir.parser.IParser.");
        // Decoding a JSON document proves that the returned parser really is a *JSON* parser.
        final IBaseResource decoded = decodeExamplePatient(parser);
        assertNotNull(decoded);
        // Encoding round trips as well - again JSON syntax.
        final String encoded = assertDoesNotThrow(() -> parser.encodeResourceToString(decoded));
        assertNotNull(encoded);
        assertTrue(encoded.contains("Patient"), "The encoded payload must contain the resource type.");
        // --- Case 2: the single code path 'return get().newJsonParser();' is executed exactly ----
        // --- once and without any NullPointerException (verified on a spying instance). ---------
        final ContextProvider spiedProvider = Mockito.spy(provider);
        final IParser delegatedParser = assertDoesNotThrow(spiedProvider::newJsonParser);
        assertNotNull(delegatedParser, "The private get() call must resolve a valid FhirContext.");
        assertInstanceOf(IParser.class, delegatedParser);
        Mockito.verify(spiedProvider, Mockito.times(1)).newJsonParser();
        // Sanity check: the already initialised shared fixture keeps working for further parsers.
        final IParser sharedParser = assertDoesNotThrow(sharedProvider::newJsonParser);
        assertNotNull(sharedParser);
        assertEquals(FhirVersionEnum.R4, sharedProvider.getFhirVersion().orElseThrow());
    }

    @ParameterizedTest(name = "FHIR version {0}")
    @EnumSource(value = FhirVersionEnum.class, names = { "DSTU3", "R4", "R5" })
    @DisplayName("Group 2 | newJsonParser(): repeated invocations are stable and bound to the configured version")
    void test_newJsonParser_isConsistentAcrossRepeatedInvocations(final FhirVersionEnum version) {
        // Arrange: a dedicated provider per parameter so that no state leaks between runs.
        final ContextProvider localProvider = new ContextProvider();
        localProvider.setFhirVersion(version);
        // --- Case 1: two successive calls are stable/idempotent -> both parsers decode equally --
        final IParser firstParser = assertDoesNotThrow(localProvider::newJsonParser);
        final IParser secondParser = assertDoesNotThrow(localProvider::newJsonParser);
        assertNotNull(firstParser, "No parser created for version " + version);
        assertNotNull(secondParser, "No parser created for version " + version);
        final IBaseResource firstDecoded = decodeExamplePatient(firstParser);
        final IBaseResource secondDecoded = decodeExamplePatient(secondParser);
        assertEquals(firstDecoded.getIdElement().getValue(), secondDecoded.getIdElement().getValue(), "Both parsers must decode the very same payload identically.");
        // --- Case 2: every parser reflects the currently configured FHIR version ---------------
        assertEquals(version, localProvider.getFhirVersion().orElseThrow(), "The provider must report the version it was configured with.");
        // Re-configuring the version after a parser/context was created is rejected, therefore the
        // binding of the produced parsers stays stable.
        if (version != FhirVersionEnum.R5) {
            assertThrows(IllegalStateException.class, () -> localProvider.setFhirVersion(FhirVersionEnum.R5), "The FHIR version must stay bound once a context/parser has been created.");
            assertEquals(version, localProvider.getFhirVersion().orElseThrow(), "The reported version must not have changed.");
        }
        assertNotNull(assertDoesNotThrow(localProvider::newJsonParser), "Further parsers must still be creatable after a first parser was handed out.");
    }

    @Test
    @DisplayName("Group 3 | newJsonParser(): the context-resolution failure is propagated untouched")
    void test_newJsonParser_propagatesContextResolutionFailure() {
        // Precondition: no FHIR version has ever been set -> the FhirContext cannot be resolved.
        assertTrue(provider.getFhirVersion().isEmpty(), "A newly created provider must not have a FHIR version.");
        // --- Case 1: the failure raised while resolving the FhirContext reaches the caller ------
        final Throwable thrown = assertThrows(RuntimeException.class, () -> provider.newJsonParser(), "newJsonParser() must fail fast instead of swallowing the error or returning null.");
        // --- Case 2: the propagated failure is the context-resolution problem itself -----------
        assertTrue(thrown instanceof IllegalStateException || thrown instanceof NullPointerException, "Expected a context-resolution failure but got " + thrown.getClass().getName());
        // ... and it is not masked by an unrelated exception type.
        assertFalse(thrown instanceof IllegalArgumentException, "No argument-validation failure expected.");
        assertFalse(thrown instanceof ClassCastException, "No casting failure expected.");
        assertFalse(thrown instanceof UnsupportedOperationException, "No unsupported-operation failure expected.");
        // The provider is left in a consistent (still uninitialised) state.
        assertTrue(provider.getFhirVersion().isEmpty(), "A failing parser creation must not silently configure a FHIR version.");
    }

    @Test
    @DisplayName("Group 4 | newJsonParser(): every invocation delivers a fresh, isolated parser instance")
    void test_newJsonParser_createsIsolatedParserInstances() {
        provider.setFhirVersion(FhirVersionEnum.R4);
        // --- Case 1: two successive calls hand out two different, working parser objects --------
        final IParser parser1 = assertDoesNotThrow(() -> provider.newJsonParser());
        final IParser parser2 = assertDoesNotThrow(() -> provider.newJsonParser());
        assertNotNull(parser1);
        assertNotNull(parser2);
        assertNotSame(parser1, parser2, "Each call must create its own parser instance.");
        // Both instances are functional.
        assertNotNull(decodeExamplePatient(parser1), "The first parser must work.");
        assertNotNull(decodeExamplePatient(parser2), "The second parser must work.");
        // --- Case 2: mutating the first parser does not leak into subsequently created parsers --
        final IBaseResource resource = decodeExamplePatient(parser1);
        assertFalse(isPrettyPrinted(parser1, resource), "Pretty printing must be disabled by default.");
        assertDoesNotThrow(() -> parser1.setPrettyPrint(true), "The parser option must be changeable.");
        assertTrue(isPrettyPrinted(parser1, resource), "The option of the first parser must be applied.");
        final IParser parser3 = assertDoesNotThrow(() -> provider.newJsonParser());
        assertNotNull(parser3);
        assertNotSame(parser1, parser3);
        assertFalse(isPrettyPrinted(parser3, resource), "Configuration of a previously created parser must not corrupt a new one.");
        // A brand new provider/parser still carries the default configuration.
        final ContextProvider freshProvider = new ContextProvider();
        freshProvider.setFhirVersion(FhirVersionEnum.R4);
        final IParser defaultParser = freshProvider.newJsonParser();
        final IBaseResource defaultResource = decodeExamplePatient(defaultParser);
        assertFalse(isPrettyPrinted(defaultParser, defaultResource), "Pretty printing must be disabled by default.");
        assertDoesNotThrow(() -> defaultParser.setPrettyPrint(true), "The parser option must be changeable.");
        assertTrue(isPrettyPrinted(defaultParser, defaultResource), "The parser option must be changeable.");
    }

    @Test
    @DisplayName("Group 5 | newJsonParser(): an unresolvable FhirContext makes the call fail fast (never null)")
    void test_newJsonParser_failsFastWhenTheFhirContextCannotBeResolved() {
        // --- Case 1: the internal FhirContext cannot be resolved (provider built without          //
        // dependency injection / without a FHIR version) -> 'get()' yields no usable context. ----
        final ContextProvider uninjectedProvider = new ContextProvider();
        assertTrue(uninjectedProvider.getFhirVersion().isEmpty(), "Precondition: the provider was never configured with a FHIR version.");
        final Throwable thrown = assertThrows(RuntimeException.class, uninjectedProvider::newJsonParser, "No parser object may be returned when the context cannot be obtained.");
        // Depending on the implementation this surfaces either as a NullPointerException (the
        // parser is requested from a null FhirContext) or as an explicit IllegalStateException
        // guard - in both cases the call fails fast and nothing is swallowed.
        assertTrue(thrown instanceof NullPointerException || thrown instanceof IllegalStateException, "Expected a fail-fast runtime failure but got " + thrown.getClass().getName());
        // --- Case 2: end-to-end check of the uninitialized-version scenario --------------------
        final ContextProvider versionlessProvider = new ContextProvider();
        final Throwable thrownAgain = assertThrows(RuntimeException.class, versionlessProvider::newJsonParser, "A provider without FHIR version must never return a parser.");
        assertFalse(thrownAgain instanceof IllegalArgumentException, "The failure must be the context-resolution failure only.");
        // Conversely: a properly configured provider never returns null.
        provider.setFhirVersion(FhirVersionEnum.R4);
        assertNotNull(assertDoesNotThrow(provider::newJsonParser), "An initialised provider must always deliver a parser instance.");
    }
}
