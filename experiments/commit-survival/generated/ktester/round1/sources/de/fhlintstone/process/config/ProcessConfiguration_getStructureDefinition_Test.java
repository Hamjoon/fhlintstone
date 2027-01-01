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
package de.fhlintstone.process.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.lenient;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URISyntaxException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ProcessConfiguration_getStructureDefinition_Test {

    /**
     * The configuration under test.
     */
    private static ProcessConfiguration processConfiguration;

    /**
     * A second (unused) configuration used for the negative test cases.
     */
    private static ProcessConfiguration emptyProcessConfiguration;

    /**
     * Known structure definition URI provided by the mocked configuration entry.
     */
    private static URI knownStructureDefinitionUri;

    /**
     * An URI which is not part of any configured structure definition.
     */
    private static URI unknownStructureDefinitionUri;

    /**
     * Dependency of the target class - one single entry of the configuration.
     */
    @Mock
    private StructureDefinitionClassConfiguration structureDefinitionClassConfiguration;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialize the URIs which are used by all test cases.
        knownStructureDefinitionUri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        unknownStructureDefinitionUri = URI.create("http://hl7.org/fhir/StructureDefinition/Encounter");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a configuration entry returning the known structure definition URI
        when(structureDefinitionClassConfiguration.getStructureDefinition()).thenReturn(knownStructureDefinitionUri);
        // Given: a configuration containing exactly one structure definition entry
        processConfiguration = ProcessConfiguration.builder().withStructureDefinitionClass(structureDefinitionClassConfiguration).build();
        // Given: a configuration without any structure definition entry
        emptyProcessConfiguration = ProcessConfiguration.builder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        processConfiguration = null;
        emptyProcessConfiguration = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        knownStructureDefinitionUri = null;
        unknownStructureDefinitionUri = null;
    }

    private static void assertThatContains(final Optional<StructureDefinitionClassConfiguration> actual, final StructureDefinitionClassConfiguration expected) {
        assertNotNull(actual);
        assertTrue(actual.isPresent());
        assertEquals(expected, actual.get());
    }

    /**
     * Provides all URI strings which must <strong>not</strong> match the registered
     * {@value #KNOWN_URI_DESCRIPTION}.
     */
    static Stream<String> nonMatchingUris() {
        return Stream.of(// a completely different FHIR resource
        "http://hl7.org/fhir/StructureDefinition/Questionnaire", // the path component is case sensitive
        "http://hl7.org/fhir/StructureDefinition/patient", // a different scheme is not matched
        "https://hl7.org/fhir/StructureDefinition/Patient", // an explicit default port is compared literally (80 != null)
        "http://hl7.org:80/fhir/StructureDefinition/Patient", // a fragment identifier is part of URI equality
        "http://hl7.org/fhir/StructureDefinition/Patient#admin+xml", // a query string is part of URI equality
        "http://hl7.org/fhir/StructureDefinition/Patient?name=Patient", // a trailing path separator changes the encoded path
        "http://hl7.org/fhir/StructureDefinition/Patient/", // an opaque URN never equals a hierarchical HTTP URI
        "urn:oid:2.16.756.5.5.4", // a relative reference never equals an absolute URI
        "StructureDefinition/Patient", // degenerate boundary value: the empty URI
        "");
    }

    /**
     * Provides URI forms without scheme/authority or with a degenerate value.
     */
    static Stream<URI> specialUriForms() {
        return Stream.of(// opaque (scheme specific, unparsed) URI - an OID based identifier
        URI.create("urn:oid:2.16.756.5.5.4"), // relative reference without scheme and authority
        URI.create("StructureDefinition/Patient"), // degenerate but non null empty string URI
        URI.create(""));
    }

    /**
     * Creates a mocked configuration entry exposing the given structure definition URI.
     *
     * @param structureDefinitionUri the URI the mocked entry reports
     * @return a new mock, stubbed leniently because {@code findAny()} may short circuit before it is queried
     */
    private static StructureDefinitionClassConfiguration structureDefinitionEntry(final URI structureDefinitionUri) {
        final StructureDefinitionClassConfiguration entry = mock(StructureDefinitionClassConfiguration.class);
        lenient().when(entry.getStructureDefinition()).thenReturn(structureDefinitionUri);
        return entry;
    }

    /**
     * Verifies the precondition of the shared fixture. Test cases which intentionally bypass the configuration
     * under test (builder guards, reflective null injection) still rely on a correctly wired fixture.
     */
    private void ensureSharedFixtureIsWired() {
        assertEquals(knownStructureDefinitionUri, structureDefinitionClassConfiguration.getStructureDefinition());
    }

    @Test
    void testGetStructureDefinition_WithMatchingStructureDefinition() {
        // When: searching for a structure definition which is part of the configuration
        final Optional<StructureDefinitionClassConfiguration> result = processConfiguration.getStructureDefinition(knownStructureDefinitionUri);
        // Then: the matching configuration entry is returned
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(structureDefinitionClassConfiguration, result.get());
        verify(structureDefinitionClassConfiguration).getStructureDefinition();
    }

    @Test
    void testGetStructureDefinition_WithoutAnyConfiguredEntry() {
        // Given: the shared fixture is wired correctly (precondition of this test case)
        ensureSharedFixtureIsWired();
        // When: searching within a configuration without any entry
        final Optional<StructureDefinitionClassConfiguration> result = emptyProcessConfiguration.getStructureDefinition(knownStructureDefinitionUri);
        // Then: no configuration entry is returned
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetStructureDefinition_WithUnknownStructureDefinition() {
        // When: searching for a structure definition which is not configured
        final Optional<StructureDefinitionClassConfiguration> result = processConfiguration.getStructureDefinition(unknownStructureDefinitionUri);
        // Then: no configuration entry is returned
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetStructureDefinition_WithNullStructureDefinition() {
        // When: searching with a null URI
        final Optional<StructureDefinitionClassConfiguration> result = processConfiguration.getStructureDefinition(null);
        // Then: no configuration entry is returned and no exception is thrown
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetStructureDefinition_IsIdempotent() {
        // When / Then: repeated lookups always return the same result
        final Optional<StructureDefinitionClassConfiguration> firstResult = processConfiguration.getStructureDefinition(knownStructureDefinitionUri);
        final Optional<StructureDefinitionClassConfiguration> secondResult = processConfiguration.getStructureDefinition(knownStructureDefinitionUri);
        assertEquals(firstResult, secondResult);
        assertTrue(secondResult.isPresent());
    }

    @Test
    void testGetStructureDefinition_WithAdditionalEntries() {
        // Given: an additional configuration entry pointing to another structure definition
        final StructureDefinitionClassConfiguration additionalEntry = mock(StructureDefinitionClassConfiguration.class);
        final URI additionalUri = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        when(additionalEntry.getStructureDefinition()).thenReturn(additionalUri);
        final ProcessConfiguration configuration = ProcessConfiguration.builder().withStructureDefinitionClass(structureDefinitionClassConfiguration).withStructureDefinitionClass(additionalEntry).build();
        // When / Then: every configured structure definition can be resolved
        assertThatContains(configuration.getStructureDefinition(knownStructureDefinitionUri), structureDefinitionClassConfiguration);
        assertThatContains(configuration.getStructureDefinition(additionalUri), additionalEntry);
    }

    /**
     * Several entries are registered and the queried URI belongs to the middle element: verifies that the
     * stream filter selects the correct element out of several candidates.
     */
    @Test
    void testGetStructureDefinition_SelectsTheMatchingEntryOutOfSeveral() {
        // Given: Patient (shared fixture), Encounter and Observation are registered
        final URI encounterUri = URI.create("http://hl7.org/fhir/StructureDefinition/Encounter");
        final URI observationUri = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        final StructureDefinitionClassConfiguration encounterEntry = structureDefinitionEntry(encounterUri);
        final StructureDefinitionClassConfiguration observationEntry = structureDefinitionEntry(observationUri);
        final ProcessConfiguration configuration = ProcessConfiguration.builder().withStructureDefinitionClass(structureDefinitionClassConfiguration).withStructureDefinitionClass(encounterEntry).withStructureDefinitionClass(observationEntry).build();
        // When / Then: every registered structure definition can be resolved
        assertThatContains(configuration.getStructureDefinition(encounterUri), encounterEntry);
        assertThatContains(configuration.getStructureDefinition(observationUri), observationEntry);
        assertThatContains(configuration.getStructureDefinition(knownStructureDefinitionUri), structureDefinitionClassConfiguration);
    }

    /**
     * Two entries share the very same structure definition URI: verifies that {@code findAny()} short circuits
     * and still yields a present {@link Optional} holding one of both entries.
     */
    @Test
    void testGetStructureDefinition_WithDuplicateStructureDefinitionUris() {
        // Given: two entries pointing to the identical structure definition URI
        final StructureDefinitionClassConfiguration duplicateEntry = structureDefinitionEntry(knownStructureDefinitionUri);
        final ProcessConfiguration configuration = ProcessConfiguration.builder().withStructureDefinitionClass(structureDefinitionClassConfiguration).withStructureDefinitionClass(duplicateEntry).build();
        // When: searching for the duplicated URI
        final Optional<StructureDefinitionClassConfiguration> result = configuration.getStructureDefinition(knownStructureDefinitionUri);
        // Then: a present Optional holding one of the two identical entries is returned
        assertTrue(result.isPresent());
        assertTrue(result.get() == structureDefinitionClassConfiguration || result.get() == duplicateEntry);
    }

    /**
     * The queried URI is created through a different construction path but is semantically equal:
     * verifies that the lookup relies on {@link URI#equals(Object)} and not on instance identity.
     */
    @Test
    void testGetStructureDefinition_MatchesUriCreatedFromItsComponents() throws URISyntaxException {
        // Given: the very same URI built from its components instead of URI.create(...)
        final URI uriFromComponents = new URI("http", "hl7.org", "/fhir/StructureDefinition/Patient", null, null);
        assertEquals(knownStructureDefinitionUri, uriFromComponents);
        // When: searching with the component built URI
        final Optional<StructureDefinitionClassConfiguration> result = processConfiguration.getStructureDefinition(uriFromComponents);
        // Then: the entry is found although the URI instances are different objects
        assertThatContains(result, structureDefinitionClassConfiguration);
    }

    /**
     * All URIs which are <em>not</em> equal to the registered one must be rejected. The set covers a completely
     * different resource, a different path casing, a different scheme, an explicit default port, appended
     * fragments/queries, a trailing path separator, opaque URNs, relative references and the empty URI.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("nonMatchingUris")
    void testGetStructureDefinition_WithNonMatchingUris(final String queriedUri) {
        // When: searching with a URI which differs from the registered one
        final Optional<StructureDefinitionClassConfiguration> result = processConfiguration.getStructureDefinition(URI.create(queriedUri));
        // Then: the filter rejects the entry and an empty Optional is returned
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * Contract check: the method accepts exactly one {@link URI} parameter and always returns a non null
     * {@link Optional}, so callers can safely chain {@code map}/{@code orElseGet}.
     */
    @Test
    void testGetStructureDefinition_AlwaysReturnsANonNullOptional() throws NoSuchMethodException {
        // Given: the published signature of the focal method
        final Method method = ProcessConfiguration.class.getMethod("getStructureDefinition", URI.class);
        // Then: one URI parameter and an Optional return type
        assertEquals(1, method.getParameterCount());
        assertEquals(URI.class, method.getParameterTypes()[0]);
        assertEquals(Optional.class, method.getReturnType());
        // And: a non null Optional is returned for a populated as well as for an empty configuration
        assertNotNull(processConfiguration.getStructureDefinition(knownStructureDefinitionUri));
        assertNotNull(emptyProcessConfiguration.getStructureDefinition(knownStructureDefinitionUri));
    }

    /**
     * The Lombok generated {@code @Singular} adder rejects {@code null} elements, therefore a configuration
     * holding a {@code null} entry (which would make the filter predicate dereference a {@code null} URI)
     * can never be created through the public builder API.
     */
    @Test
    void testGetStructureDefinition_NullElementCannotBeRegisteredThroughTheBuilder() {
        // Given: the shared fixture is wired correctly (precondition of this test case)
        ensureSharedFixtureIsWired();
        // When / Then: registering a null element fails fast - neither the singular nor the plural adder of
        //              the @Singular builder is able to place a null into the backing list.
        assertThrows(NullPointerException.class, () -> ProcessConfiguration.builder().withStructureDefinitionClass((StructureDefinitionClassConfiguration) null).build());
    }

    /**
     * Proves that the focal method has no null guard on the backing collection: the {@link NullPointerException}
     * originates from the receiver of {@code stream()} and is therefore raised <em>before</em> the filter predicate
     * is evaluated for any element. This state is only reachable by bypassing the builder.
     */
    @Test
    void testGetStructureDefinition_WithNullBackingCollectionThrowsNullPointerException() throws ReflectiveOperationException {
        // Given: the shared fixture is wired correctly (precondition of this test case)
        ensureSharedFixtureIsWired();
        // Given: a configuration whose private final backing collection is forced to null via reflection
        final ProcessConfiguration configuration = ProcessConfiguration.builder().withStructureDefinitionClass(structureDefinitionClassConfiguration).build();
        final Field backingCollection = ProcessConfiguration.class.getDeclaredField("structureDefinitionClasses");
        backingCollection.setAccessible(true);
        backingCollection.set(configuration, null);
        // When / Then: the NPE is thrown while streaming the null collection, no element is inspected
        assertThrows(NullPointerException.class, () -> configuration.getStructureDefinition(knownStructureDefinitionUri));
    }

    /**
     * Opaque URIs (OID/URN), relative references and the degenerate empty URI are keys as well: the lookup
     * handles them exactly like regular hierarchical FHIR URLs.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("specialUriForms")
    void testGetStructureDefinition_ResolvesSpecialUriForms(final URI specialUri) {
        // Given: an additional entry registered with a special URI form
        final StructureDefinitionClassConfiguration specialEntry = structureDefinitionEntry(specialUri);
        final ProcessConfiguration configuration = ProcessConfiguration.builder().withStructureDefinitionClass(structureDefinitionClassConfiguration).withStructureDefinitionClass(specialEntry).build();
        // When / Then: the special URI form is resolved by URI equality
        assertThatContains(configuration.getStructureDefinition(specialUri), specialEntry);
        // And: the regular entry of the shared fixture is still resolvable from the same configuration
        assertThatContains(configuration.getStructureDefinition(knownStructureDefinitionUri), structureDefinitionClassConfiguration);
    }

    /**
     * Documents that the lookup fully delegates to {@link URI#equals(Object)}: whatever {@code java.net.URI}
     * decides about the equality of two URI instances (e.g. the case handling of the host component required by
     * RFC 3986) is applied 1:1 by the filter predicate of the focal method.
     */
    @Test
    void testGetStructureDefinition_DelegatesEqualitySemanticsToUri() {
        // Given: a URI which differs from the registered one only by the casing of the host component
        final URI upperCaseHostUri = URI.create("http://HL7.ORG/fhir/StructureDefinition/Patient");
        // When: searching with that URI
        final boolean found = processConfiguration.getStructureDefinition(upperCaseHostUri).isPresent();
        // Then: the result is exactly what java.net.URI equality prescribes
        assertEquals(knownStructureDefinitionUri.equals(upperCaseHostUri), found);
    }
}
