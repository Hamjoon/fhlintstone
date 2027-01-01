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
 * See the License ResourceUtilities_parseResourceURI_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.fhir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.net.URI;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URISyntaxException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ResourceUtilities_parseResourceURI_Test {

    private static final String RESOURCE_URL = "http://foo.bar/baz";

    private static final String RESOURCE_VERSION = "1.2.3";

    private static final String INVALID_RESOURCE_URL = "T0tAlLy-$%&$%$%&-bR0kEn";

    /**
     * Instance under test.
     */
    private static ResourceUtilities sharedResourceUtilities;

    /**
     * Fresh instance used by each individual test.
     */
    private ResourceUtilities resourceUtilities;

    /**
     * Blank (whitespace only) resource URL - NOT treated as "empty" by the method.
     */
    private static final String BLANK_RESOURCE_URL = "   ";

    @BeforeAll
    static void setupBeforeAll() {
        // The focal class has no constructor arguments and no external dependencies
        // that need to be resolved once ResourceUtilities_parseResourceURI_Testthe whole test class.
        sharedResourceUtilities = new ResourceUtilities();
        assertNotNull(sharedResourceUtilities);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Provide a fresh instance of the class under test ResourceUtilities_parseResourceURI_Testevery test case.
        this.resourceUtilities = new ResourceUtilities();
        assertNotNull(this.resourceUtilities);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to close / release ResourceUtilities_parseResourceURI_Testthe class under test.
        this.resourceUtilities = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedResourceUtilities = null;
    }

    /**
     * Asserts that the given input is parsed successfully into a URI (and optionally a version).
     *
     * @param resourceURL       the raw input handed to the focal method
     * @param expectedUriString the expected {@code toString()} of the parsed {@link URI},
     *                          {@code null} if the URI optional is expected to be EMPTY
     * @param expectedVersion   the expected version token, {@code null} if the version optional
     *                          is expected to be EMPTY
     */
    private void assertParsed(final String resourceURL, final String expectedUriString, final String expectedVersion) {
        final var uriContents = this.resourceUtilities.parseResourceURI(resourceURL);
        assertNotNull(uriContents, "The returned ResourceURIContents must never be null.");
        if (expectedUriString == null) {
            assertFalse(uriContents.uri().isPresent(), "URI optional must be empty.");
        } else {
            assertTrue(uriContents.uri().isPresent(), "URI optional must be present.");
            assertEquals(URI.create(expectedUriString), uriContents.uri().get(), "Parsed URI does not match.");
            assertEquals(expectedUriString, uriContents.uri().get().toString());
        }
        if (expectedVersion == null) {
            assertFalse(uriContents.version().isPresent(), "Version optional must be empty.");
        } else {
            assertTrue(uriContents.version().isPresent(), "Version optional must be present.");
            assertEquals(expectedVersion, uriContents.version().get());
        }
    }

    /**
     * Asserts that the given input triggers the {@code URISyntaxException -> IllegalArgumentException}
     * translation, including the exact error message and the preserved cause.
     *
     * @param resourceURL              the raw (malformed) input
     * @param expectedUriPartInMessage the URI portion that must appear in the error message
     *                                 (i.e. WITHOUT any {@code |version} suffix)
     */
    private void assertMalformedUri(final String resourceURL, final String expectedUriPartInMessage) {
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> this.resourceUtilities.parseResourceURI(resourceURL));
        assertEquals("Malformed resource URI: " + expectedUriPartInMessage, thrown.getMessage());
        assertTrue(thrown.getCause() instanceof URISyntaxException, "Cause must be a URISyntaxException but was: " + thrown.getCause());
    }

    static Stream<Arguments> validUrisWithoutVersionSuffix() {
        return Stream.of(// absolute FHIR resource URL
        Arguments.of("http://example.org/fhir/Patient/123"), // relative reference with history section
        Arguments.of("Patient/123/_history/1"), // non-hierarchical URN (uuid)
        Arguments.of("urn:uuid:9f1c2e6a-1b7d-4c1e-8f0a-2f6d1a3b4c5d"), // URL with query string, no pipe character
        Arguments.of("https://server.org/fhir/Observation?code=1234&patient=abc"));
    }

    static Stream<Arguments> validUrisWithVersionSuffix() {
        return Stream.of(// classic absolute URL + semantic version
        Arguments.of("http://example.org/fhir/Patient/123|4.0.1", "http://example.org/fhir/Patient/123", "4.0.1"), // relative reference + FHIR version token
        Arguments.of("Observation/xyz|STU3", "Observation/xyz", "STU3"), // multiple pipes: only the FIRST pipe index is used
        Arguments.of("http://example.org/fhir/Patient/123|R4|extra", "http://example.org/fhir/Patient/123", "R4|extra"), // trailing pipe -> version optional present but empty
        Arguments.of("http://example.org/fhir/Patient/123|", "http://example.org/fhir/Patient/123", ""));
    }

    static Stream<Arguments> emptyUriParts() {
        return Stream.of(// only a version suffix -> remaining uriString is empty
        Arguments.of("|4.0.1", null, "4.0.1"), // completely empty input -> both optionals stay empty
        Arguments.of("", null, null), // single pipe -> empty version token, no URI parsing at all
        Arguments.of("|", null, ""));
    }

    static Stream<Arguments> malformedUris() {
        return Stream.of(// illegal space character
        Arguments.of("http://example.org/fhir/Patient 123", "http://example.org/fhir/Patient 123"), // malformed URI WITH version suffix -> message shows truncated URI only
        Arguments.of("invalid uri with spaces|3.0.0", "invalid uri with spaces"), // illegal bracket characters
        Arguments.of("http://ex.org/foo[bar]", "http://ex.org/foo[bar]"));
    }

    static Stream<Arguments> additionalValidUris() {
        return Stream.of(// fragment identifier retained
        Arguments.of("http://example.org/fhir/Patient/123/_history/1#text"), // percent-encoded pipe must NOT be treated as a version separator
        Arguments.of("http://example.org/fhir/Patient%7C123"), // userinfo + port + host
        Arguments.of("http://admin:secret@example.org:8080/fhir/Patient/1"), // IPv6 literal host in brackets
        Arguments.of("http://[::1]:8080/fhir/Patient/1"), // upper-case scheme/host: no normalization performed
        Arguments.of("HTTP://EXAMPLE.ORG/FHIR/Patient/123"), // relative reference with query AND fragment
        Arguments.of("Patient/123?_lastUpdated=lt2020-01-01&_format=json#summary"), // OID based URN
        Arguments.of("urn:oid:2.16.840.1.113883.3.719"), // network-path reference (authority without scheme)
        Arguments.of("//example.org/fhir/Patient/1"));
    }

    static Stream<Arguments> moreMalformedUris() {
        return Stream.of(// unsubstituted FHIR template placeholder
        Arguments.of("http://example.org/fhir/Patient/{id}", "http://example.org/fhir/Patient/{id}"), // non-ASCII character (outside US-ASCII syntax)
        Arguments.of("http://example.org/fhir/Patient/Müller", "http://example.org/fhir/Patient/Müller"), // forbidden backslash (Windows style path)
        Arguments.of("http://example.org/fhir/Patient\\123", "http://example.org/fhir/Patient\\123"), // embedded TAB control character
        Arguments.of("http://example.org/fhir/Patient\t123", "http://example.org/fhir/Patient\t123"), // invalid percent-escape sequence
        Arguments.of("http://example.org/fhir/Patient/123/_history/%zz", "http://example.org/fhir/Patient/123/_history/%zz"), // minimal malformed input: a lone percent sign
        Arguments.of("%", "%"));
    }

    static Stream<Arguments> malformedUrisWithVersionSuffix() {
        return Stream.of(// illegal placeholder + version suffix
        Arguments.of("http://example.org/fhir/Patient/{id}|4.0.1", "http://example.org/fhir/Patient/{id}"), // invalid percent escape + version token
        Arguments.of("http://example.org/fhir/Patient/123/_history/%zz|R4", "http://example.org/fhir/Patient/123/_history/%zz"));
    }

    static Stream<Arguments> unvalidatedVersionTokens() {
        return Stream.of(// characters that would break a URI are fine inside the version token
        Arguments.of("http://example.org/fhir/Patient/123|not a version!", "http://example.org/fhir/Patient/123", "not a version!"), // trailing blank after the pipe is retained (no trim())
        Arguments.of("http://example.org/fhir/Patient/123|R4 ", "http://example.org/fhir/Patient/123", "R4 "), // pipe inside a query component: split is purely positional
        Arguments.of("http://example.org/fhir/Observation?code=blood-pressure|4.0.1", "http://example.org/fhir/Observation?code=blood-pressure", "4.0.1"), // second pipe stays inside the version token
        Arguments.of("http://example.org/fhir/Patient/1||R4", "http://example.org/fhir/Patient/1", "|R4"), // empty URI guard + otherwise illegal token -> no exception possible
        Arguments.of("|{id}", null, "{id}"));
    }

    @Test
    void test_ParseResourceURI_WithURL() {
        // given
        final var url = RESOURCE_URL;
        // when
        final var uriContents = this.resourceUtilities.parseResourceURI(url);
        // then
        assertNotNull(uriContents);
        assertTrue(uriContents.uri().isPresent());
        assertEquals(RESOURCE_URL, uriContents.uri().get().toString());
        assertFalse(uriContents.version().isPresent());
    }

    @Test
    void test_ParseResourceURI_WithURLAndVersion() {
        // given
        final var url = RESOURCE_URL + "|" + RESOURCE_VERSION;
        // when
        final var uriContents = this.resourceUtilities.parseResourceURI(url);
        // then
        assertNotNull(uriContents);
        assertTrue(uriContents.uri().isPresent());
        assertEquals(RESOURCE_URL, uriContents.uri().get().toString());
        assertTrue(uriContents.version().isPresent());
        assertEquals(RESOURCE_VERSION, uriContents.version().get());
    }

    @Test
    void test_ParseResourceURI_WithOnlyVersion() {
        // given
        final var url = "|" + RESOURCE_VERSION;
        // when
        final var uriContents = this.resourceUtilities.parseResourceURI(url);
        // then
        assertNotNull(uriContents);
        assertFalse(uriContents.uri().isPresent());
        assertTrue(uriContents.version().isPresent());
        assertEquals(RESOURCE_VERSION, uriContents.version().get());
    }

    @Test
    void test_ParseResourceURI_WithEmptyString() {
        // given
        final var url = "";
        // when
        final var uriContents = this.resourceUtilities.parseResourceURI(url);
        // then
        assertNotNull(uriContents);
        assertFalse(uriContents.uri().isPresent());
        assertFalse(uriContents.version().isPresent());
    }

    @Test
    void test_ParseResourceURI_WithRelativeUri() {
        // given
        final var url = "relative/path";
        // when
        final var uriContents = this.resourceUtilities.parseResourceURI(url);
        // then
        assertNotNull(uriContents);
        assertTrue(uriContents.uri().isPresent());
        assertEquals(url, uriContents.uri().get().toString());
        assertFalse(uriContents.version().isPresent());
    }

    @Test
    void test_ParseResourceURI_MustThrowException_OnInvalidURL() {
        // given
        final var url = INVALID_RESOURCE_URL;
        // when / then
        assertThrows(IllegalArgumentException.class, () -> this.resourceUtilities.parseResourceURI(url));
    }

    @Test
    void test_ParseResourceURI_ReturnsParsedJavaNetUri() {
        // given
        final var url = RESOURCE_URL + "|" + RESOURCE_VERSION;
        // when
        final var uriContents = this.resourceUtilities.parseResourceURI(url);
        // then
        final URI expectedUri = URI.create(RESOURCE_URL);
        assertTrue(uriContents.uri().isPresent());
        assertEquals(expectedUri, uriContents.uri().get());
    }

    /**
     * Group: {@code parseResourceURI} - URI without version suffix ({@code pipeIndex < 0}).
     * Verifies the successful {@code new URI(...)} branch while the version optional stays empty.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("validUrisWithoutVersionSuffix")
    void test_ParseResourceURI_WithoutVersionSuffix_PopulatesUriOnly(final String resourceURL) {
        // given / when / then
        this.assertParsed(resourceURL, resourceURL, null);
    }

    /**
     * Group: {@code parseResourceURI} - URI with version suffix ({@code pipeIndex >= 0}).
     * Verifies splitting at the FIRST {@code '|'}, successful URI parsing and version extraction.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("validUrisWithVersionSuffix")
    void test_ParseResourceURI_WithVersionSuffix_SplitsAtFirstPipe(final String resourceURL, final String expectedUri, final String expectedVersion) {
        // given / when / then
        this.assertParsed(resourceURL, expectedUri, expectedVersion);
    }

    /**
     * Group: {@code parseResourceURI} - empty URI part ({@code !uriString.isEmpty()} guard).
     * Verifies that no URI construction happens (and therefore no exception) when nothing is left.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("emptyUriParts")
    void test_ParseResourceURI_WithEmptyUriPart_SkipsUriConstruction(final String resourceURL, final String ignoredUnused, final String expectedVersion) {
        // given / when / then (URI optional must always be EMPTY for this group)
        this.assertParsed(resourceURL, null, expectedVersion);
    }

    /**
     * Group: {@code parseResourceURI} - malformed URI.
     * Verifies the catch block rethrows the {@link URISyntaxException} wrapped in an
     * {@link IllegalArgumentException} with the formatted message and the original exception as cause.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("malformedUris")
    void test_ParseResourceURI_OnMalformedUri_ThrowsIllegalArgumentException(final String resourceURL, final String expectedUriInMessage) {
        // given / when / then
        this.assertMalformedUri(resourceURL, expectedUriInMessage);
    }

    /**
     * Group: {@code parseResourceURI} - defensive / boundary behaviour.
     *
     * <ol>
     *   <li>{@code null}: the method performs NO null check before {@code indexOf('|')},
     *       hence a {@link NullPointerException} escapes (documented current behaviour).</li>
     *   <li>Whitespace only: blanks are not "empty", so URI parsing is attempted and fails,
     *       resulting in the translated {@link IllegalArgumentException}.</li>
     * </ol>
     */
    @Test
    void test_ParseResourceURI_DefensiveBehaviour_OnNullAndBlankInput() {
        // scenario 1: null argument -> NullPointerException (no guard implemented)
        final String nullUrl = null;
        assertThrows(NullPointerException.class, () -> this.resourceUtilities.parseResourceURI(nullUrl), "A null resource URL must raise a NullPointerException because no null check exists.");
        // scenario 2: whitespace-only argument -> URI parsing attempted and failed
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> this.resourceUtilities.parseResourceURI(BLANK_RESOURCE_URL));
        assertEquals("Malformed resource URI: " + BLANK_RESOURCE_URL, thrown.getMessage());
        assertTrue(thrown.getCause() instanceof URISyntaxException, "Cause must be a URISyntaxException but was: " + thrown.getCause());
    }

    /**
     * Group: {@code parseResourceURI} - additional valid URI forms without version suffix.
     * All these inputs must be accepted verbatim (no normalization) and yield an empty version.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("additionalValidUris")
    void test_ParseResourceURI_AdditionalValidForms_AcceptedVerbatim(final String resourceURL) {
        // given / when / then
        this.assertParsed(resourceURL, resourceURL, null);
    }

    /**
     * Group: {@code parseResourceURI} - malformed URI caused by further illegal character classes.
     * Each of these inputs makes {@code new URI(...)} throw, which must be translated into an
     * {@link IllegalArgumentException} carrying the formatted message.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("moreMalformedUris")
    void test_ParseResourceURI_MoreIllegalCharacterClasses_ThrowsIllegalArgumentException(final String resourceURL, final String expectedUriInMessage) {
        // given / when / then
        this.assertMalformedUri(resourceURL, expectedUriInMessage);
    }

    /**
     * Group: {@code parseResourceURI} - malformed URI combined with a version suffix.
     * Because {@code uriString} was reassigned BEFORE parsing, the error message reports only the
     * URI portion - the version token is silently discarded together with the exception.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("malformedUrisWithVersionSuffix")
    void test_ParseResourceURI_MalformedUriWithVersionSuffix_MessageContainsTruncatedUriOnly(final String resourceURL, final String expectedUriInMessage) {
        // given / when / then
        this.assertMalformedUri(resourceURL, expectedUriInMessage);
    }

    /**
     * Group: {@code parseResourceURI} - no syntax validation applied to the version token.
     * Contrast case to the malformed-URI tests: only the substring BEFORE the first pipe reaches
     * the URI parser, therefore the version part is accepted verbatim (no trim, no validation).
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("unvalidatedVersionTokens")
    void test_ParseResourceURI_VersionTokenIsNeverValidated(final String resourceURL, final String expectedUri, final String expectedVersion) {
        // given / when / then
        this.assertParsed(resourceURL, expectedUri, expectedVersion);
    }
}
