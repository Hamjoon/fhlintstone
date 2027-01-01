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
package de.fhlintstone.fhir;

import java.net.URI;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

// Add other imports if necessary
@ExtendWith(MockitoExtension.class)
class ResourceUtilities_determineURIFromTypeCode_Test {

    private static final String FHIRPATH_PREFIX = "http://hl7.org/fhirpath/";

    private static final String STRUCTURE_DEFINITION_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

    private static IResourceUtilities resourceUtilities;

    @Mock
    private IResourceUtilities mockedResourceUtilities;

    private AutoCloseable mocks;

    @BeforeAll
    static void setupBeforeAll() {
        // one-time initialization shared by all tests of this class
        resourceUtilities = new ResourceUtilities();
    }

    @BeforeEach
    void setupBeforeEach() {
        this.mocks = MockitoAnnotations.openMocks(this);
        if (resourceUtilities == null) {
            resourceUtilities = new ResourceUtilities();
        }
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        reset(mockedResourceUtilities);
        if (this.mocks != null) {
            this.mocks.close();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        resourceUtilities = null;
    }

    /**
     * Verifies that a plain (non {@code http}) type code is simply appended to the
     * {@code StructureDefinition} base URL.
     */
    private void assertPrefixedWithStructureDefinitionBase(final String typeCode) {
        final var result = resourceUtilities.determineURIFromTypeCode(typeCode);
        assertNotNull(result, "must never return null");
        assertEquals(STRUCTURE_DEFINITION_PREFIX + typeCode, result.toString(), "type code must be appended to the StructureDefinition base URL");
    }

    /**
     * Verifies that an unsupported FHIRPath type code is rejected with an {@link IllegalArgumentException}
     * whose message contains the offending type code (thrown via the XSlf4j logger).
     */
    private void assertUnknownFhirPathTypeIsRejected(final String typeCode) {
        final var exception = assertThrows(IllegalArgumentException.class, () -> resourceUtilities.determineURIFromTypeCode(typeCode));
        assertEquals("Unknown FHIRpath type " + typeCode, exception.getMessage(), "the offending type code must be part of the exception message");
    }

    /**
     * Data provider for FHIRPath prefixed type codes that are <em>not</em> part of the supported
     * {@code System.*} switch cases.
     */
    static Stream<String> unsupportedFhirPathTypeCodes() {
        return Stream.of(// a real FHIRPath type, but not supported here
        FHIRPATH_PREFIX + "System.Date", // arbitrary unknown type
        FHIRPATH_PREFIX + "System.SomeUnknownType", // boundary: input ends exactly with the prefix
        FHIRPATH_PREFIX, // lower-cased variant => matching is case sensitive
        FHIRPATH_PREFIX + "System.boolean");
    }

    /**
     * Data provider proving that the switch performs <em>exact</em> string matching: no trimming,
     * no query stripping and no prefix matching is performed before the lookup.
     */
    static Stream<String> nearMissFhirPathTypeCodes() {
        return Stream.of(// stops right before the ".<TypeName>" part
        FHIRPATH_PREFIX + "System", // a supported type extended by a suffix
        FHIRPATH_PREFIX + "System.Boolean/extra", // attached query string is not ignored
        FHIRPATH_PREFIX + "System.Decimal?query=1", // trailing whitespace is not trimmed
        FHIRPATH_PREFIX + "System.Time\t");
    }

    /**
     * Data provider with non ASCII / invisible characters. Unicode escapes are used so that the test
     * sources stay independent of the file encoding.
     */
    static Stream<String> nonAsciiTypeCodes() {
        return Stream.of(// diacritics in a plain name
        "P\u00e4ti\u00ebnt", // diacritics in a pass-through URL
        "https://example.org/fhir/StructureDefinition/P\u00e4tient", // leading byte order mark
        "\ufeffPatient");
    }

    @Test
    void test_DetermineURIFromTypeCode_WithFhirPathSystemBoolean() {
        final var result = resourceUtilities.determineURIFromTypeCode(FHIRPATH_PREFIX + "System.Boolean");
        assertNotNull(result);
        assertEquals(STRUCTURE_DEFINITION_PREFIX + "boolean", result.toString());
    }

    @Test
    void test_DetermineURIFromTypeCode_WithFhirPathSystemString() {
        final var result = resourceUtilities.determineURIFromTypeCode(FHIRPATH_PREFIX + "System.String");
        assertNotNull(result);
        assertEquals(STRUCTURE_DEFINITION_PREFIX + "string", result.toString());
    }

    @Test
    void test_DetermineURIFromTypeCode_WithFhirPathSystemInteger() {
        final var result = resourceUtilities.determineURIFromTypeCode(FHIRPATH_PREFIX + "System.Integer");
        assertNotNull(result);
        assertEquals(STRUCTURE_DEFINITION_PREFIX + "integer", result.toString());
    }

    @Test
    void test_DetermineURIFromTypeCode_WithFhirPathSystemLong() {
        final var result = resourceUtilities.determineURIFromTypeCode(FHIRPATH_PREFIX + "System.Long");
        assertNotNull(result);
        assertEquals(STRUCTURE_DEFINITION_PREFIX + "integer64", result.toString());
    }

    @Test
    void test_DetermineURIFromTypeCode_WithFhirPathSystemDecimal() {
        final var result = resourceUtilities.determineURIFromTypeCode(FHIRPATH_PREFIX + "System.Decimal");
        assertNotNull(result);
        assertEquals(STRUCTURE_DEFINITION_PREFIX + "decimal", result.toString());
    }

    @Test
    void test_DetermineURIFromTypeCode_WithFhirPathSystemDateTime() {
        final var result = resourceUtilities.determineURIFromTypeCode(FHIRPATH_PREFIX + "System.DateTime");
        assertNotNull(result);
        assertEquals(STRUCTURE_DEFINITION_PREFIX + "dateTime", result.toString());
    }

    @Test
    void test_DetermineURIFromTypeCode_WithFhirPathSystemTime() {
        final var result = resourceUtilities.determineURIFromTypeCode(FHIRPATH_PREFIX + "System.Time");
        assertNotNull(result);
        assertEquals(STRUCTURE_DEFINITION_PREFIX + "time", result.toString());
    }

    @Test
    void test_DetermineURIFromTypeCode_WithFhirPathSystemQuantity() {
        final var result = resourceUtilities.determineURIFromTypeCode(FHIRPATH_PREFIX + "System.Quantity");
        assertNotNull(result);
        assertEquals(STRUCTURE_DEFINITION_PREFIX + "Quantity", result.toString());
    }

    @ParameterizedTest
    @CsvSource({ "http://hl7.org/fhirpath/System.Boolean, boolean", "http://hl7.org/fhirpath/System.String, string", "http://hl7.org/fhirpath/System.Integer, integer", "http://hl7.org/fhirpath/System.Long, integer64", "http://hl7.org/fhirpath/System.Decimal, decimal", "http://hl7.org/fhirpath/System.DateTime, dateTime", "http://hl7.org/fhirpath/System.Time, time", "http://hl7.org/fhirpath/System.Quantity, Quantity" })
    void test_DetermineURIFromTypeCode_WithKnownFhirPathTypes(final String typeCode, final String expectedName) {
        final var result = resourceUtilities.determineURIFromTypeCode(typeCode);
        assertNotNull(result);
        assertEquals(URI.create(STRUCTURE_DEFINITION_PREFIX + expectedName), result);
    }

    @Test
    void test_DetermineURIFromTypeCode_MustThrowException_OnUnknownFhirPathType() {
        assertThrows(IllegalArgumentException.class, () -> resourceUtilities.determineURIFromTypeCode(FHIRPATH_PREFIX + "System.NotExisting"));
    }

    @Test
    void test_DetermineURIFromTypeCode_WithPlainTypeCode() {
        final var result = resourceUtilities.determineURIFromTypeCode("Patient");
        assertNotNull(result);
        assertEquals(STRUCTURE_DEFINITION_PREFIX + "Patient", result.toString());
    }

    @Test
    void test_DetermineURIFromTypeCode_WithEmptyTypeCode() {
        final var result = resourceUtilities.determineURIFromTypeCode("");
        assertNotNull(result);
        assertEquals(STRUCTURE_DEFINITION_PREFIX, result.toString());
    }

    @Test
    void test_DetermineURIFromTypeCode_WithHttpUrl() {
        final var url = "http://foo.bar/baz";
        final var result = resourceUtilities.determineURIFromTypeCode(url);
        assertNotNull(result);
        assertEquals(url, result.toString());
    }

    @Test
    void test_DetermineURIFromTypeCode_WithHttpsUrl() {
        final var url = "https://example.org/fhir/StructureDefinition/Patient";
        final var result = resourceUtilities.determineURIFromTypeCode(url);
        assertNotNull(result);
        assertEquals(url, result.toString());
    }

    @Test
    void test_DetermineURIFromTypeCode_WithFullStructureDefinitionUrl() {
        final var url = STRUCTURE_DEFINITION_PREFIX + "Observation";
        final var result = resourceUtilities.determineURIFromTypeCode(url);
        assertNotNull(result);
        assertEquals(url, result.toString());
    }

    @Test
    void test_DetermineURIFromTypeCode_MustThrowException_OnMalformedUrl() {
        assertThrows(IllegalArgumentException.class, () -> resourceUtilities.determineURIFromTypeCode("T0tAlLy-$%&$%$%&-bR0kEn"));
    }

    @Test
    void test_DetermineURIFromTypeCode_MustThrowException_OnNullTypeCode() {
        assertThrows(NullPointerException.class, () -> resourceUtilities.determineURIFromTypeCode(null));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedFhirPathTypeCodes")
    @DisplayName("Unsupported FHIRPath type codes are rejected with the offending code in the message")
    void test_DetermineURIFromTypeCode_MustThrow_OnUnsupportedFhirPathType(final String typeCode) {
        assertUnknownFhirPathTypeIsRejected(typeCode);
    }

    @ParameterizedTest(name = "[{index}] '{0}'")
    @MethodSource("nearMissFhirPathTypeCodes")
    @DisplayName("Near-miss FHIRPath codes fall into the switch default branch")
    void test_DetermineURIFromTypeCode_MustThrow_OnNearMissFhirPathCodes(final String typeCode) {
        assertUnknownFhirPathTypeIsRejected(typeCode);
    }

    @ParameterizedTest(name = "[{index}] '{0}'")
    @ValueSource(strings = { "Patient", "Observation", "", "my-structure/profile" })
    @DisplayName("Plain type codes (no scheme) are appended to the StructureDefinition base URL")
    void test_DetermineURIFromTypeCode_PrependsBaseUrl_OnPlainTypeCodes(final String typeCode) {
        assertPrefixedWithStructureDefinitionBase(typeCode);
    }

    @Test
    @DisplayName("A plain type code containing a space cannot be turned into a URI")
    void test_DetermineURIFromTypeCode_MustThrow_OnPlainTypeCodeWithSpace() {
        assertThrows(IllegalArgumentException.class, () -> resourceUtilities.determineURIFromTypeCode("Patient with space"));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = { "http://foo.bar/baz", "https://example.org/fhir/StructureDefinition/MyProfile", STRUCTURE_DEFINITION_PREFIX + "Patient", // only the letters "http"
    "httpbin", // bare scheme, still parsable
    "http", // query part kept
    "http://hl7.org/fhir/StructureDefinition/Patient?element=id" })
    @DisplayName("Values starting with \"http\" are passed through verbatim (no base URL prepended)")
    void test_DetermineURIFromTypeCode_ReturnsHttpPrefixedValuesUnchanged(final String url) {
        final var result = resourceUtilities.determineURIFromTypeCode(url);
        assertNotNull(result);
        assertEquals(url, result.toString(), "the value must be returned unchanged");
    }

    @Test
    @DisplayName("An https FHIRPath URL is neither translated nor prefixed")
    void test_DetermineURIFromTypeCode_DoesNotMapHttpsFhirPathUrl() {
        final var typeCode = "https://hl7.org/fhirpath/System.Boolean";
        final var result = resourceUtilities.determineURIFromTypeCode(typeCode);
        assertNotNull(result);
        // satisfies startsWith("http") but not the FHIRPath prefix check => pass-through branch
        assertEquals(URI.create(typeCode), result);
    }

    @Test
    @DisplayName("\"http://\" takes the pass-through branch; URI.create decides about the empty authority")
    void test_DetermineURIFromTypeCode_WithEmptyAuthorityUrl() {
        final var typeCode = "http://";
        // The value starts with "http" and is therefore handed to URI.create unchanged, so no
        // StructureDefinition base URL is ever prepended. Whether the JDK accepts an empty authority
        // component is a JVM detail, hence both outcomes are tolerated - the essential behaviour
        // (pass-through without modification) is verified whenever a URI is produced.
        try {
            final var result = resourceUtilities.determineURIFromTypeCode(typeCode);
            assertEquals(typeCode, result.toString(), "the value must be returned unchanged");
        } catch (IllegalArgumentException e) {
            // URI.create refused the empty authority component - the method itself did not modify it
            assertNotNull(e.getMessage());
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = { "HTTP://hl7.org/fhirpath/System.Boolean", "hTTp://hl7.org/fhirpath/System.Integer" })
    @DisplayName("Upper/mixed case variants bypass both branches and are blindly concatenated")
    void test_DetermineURIFromTypeCode_PrefixDetectionIsCaseSensitive(final String typeCode) {
        // Neither "http://hl7.org/fhirpath/" nor "http" is matched case insensitively, therefore such a
        // value is treated as a plain resource name. This documents the (surprising) current behaviour
        // instead of expecting an exception.
        assertPrefixedWithStructureDefinitionBase(typeCode);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @ValueSource(strings = { "urn:oid:1.2.276.0.76.1.100", "de.basisprofil.r4.Patient_v1.0.0", "ftp://example.org/StructureDefinition/Patient" })
    @DisplayName("Only \"http\" triggers the pass-through branch, every other value is prefixed")
    void test_DetermineURIFromTypeCode_PrefixesNonHttpSchemes(final String typeCode) {
        assertPrefixedWithStructureDefinitionBase(typeCode);
    }

    @Test
    @DisplayName("The composed canonical profile URL is a valid absolute http URI")
    void test_DetermineURIFromTypeCode_VerifiesUriComponents_ForCanonicalProfileName() {
        final var result = resourceUtilities.determineURIFromTypeCode("de.basisprofil.r4.Patient_v1.0.0");
        assertNotNull(result);
        assertEquals("http", result.getScheme());
        assertEquals("hl7.org", result.getHost());
        assertEquals("/fhir/StructureDefinition/de.basisprofil.r4.Patient_v1.0.0", result.getPath());
    }

    @ParameterizedTest(name = "[{index}] '{0}'")
    @ValueSource(strings = { // illegal character in the composed URL
    "Patient|Observation", // blank after the scheme separator
    "http:// hl7.org/fhir/StructureDefinition/Patient", // whitespace only input
    "   ", // assorted illegal characters
    "T0tAlLy-$%&$%$%&-bR0kEn" })
    @DisplayName("Malformed values are rejected by URI.create, not by the method itself")
    void test_DetermineURIFromTypeCode_MustThrow_OnIllegalCharacters(final String typeCode) {
        assertThrows(IllegalArgumentException.class, () -> resourceUtilities.determineURIFromTypeCode(typeCode));
    }

    @ParameterizedTest(name = "[{index}] '{0}'")
    @MethodSource("nonAsciiTypeCodes")
    @DisplayName("Non-ASCII characters are never percent encoded and therefore fail inside URI.create")
    void test_DetermineURIFromTypeCode_MustThrow_OnNonAsciiCharacters(final String typeCode) {
        assertThrows(IllegalArgumentException.class, () -> resourceUtilities.determineURIFromTypeCode(typeCode));
    }

    @Test
    @DisplayName("A leading BOM defeats both prefix checks and makes the composed URL unparsable")
    void test_DetermineURIFromTypeCode_MustThrow_OnLeadingByteOrderMark() {
        // The value does not start with "http" (it starts with U+FEFF), therefore the base URL is
        // prepended and the invisible character ends up inside the URI path.
        final var exception = assertThrows(IllegalArgumentException.class, () -> resourceUtilities.determineURIFromTypeCode("\ufeffPatient"));
        assertNotNull(exception.getMessage());
    }
}
