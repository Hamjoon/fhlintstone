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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class FrameworkTypeLocatorBase_makeAbsoluteStructureDefinitionReference_Test {

    /**
     * Same prefix that is used by the implementation for relative references.
     */
    private static final String EXPECTED_STRUCTURE_DEFINITION_PREFIX = "http://hl7.org/fhir/StructureDefinition/";

    @Mock
    private IContextProvider contextProvider;

    /**
     * The class under test (abstract base class, so a partial mock is required).
     */
    private FrameworkTypeLocatorBase locator;

    @BeforeEach
    void setupBeforeEach() {
        // given: a partially mocked instance of the abstract base class, wired with a mocked
        // context provider (the constructor of FrameworkTypeLocatorBase expects one)
        this.locator = mock(FrameworkTypeLocatorBase.class, withSettings().useConstructor(this.contextProvider).defaultAnswer(CALLS_REAL_METHODS));
    }

    @AfterEach
    void teardownAfterEach() {
        // release the reference to the class under test
        this.locator = null;
    }

    static Stream<Arguments> relativeReferenceProvider() {
        return Stream.of(// plain resource name
        Arguments.of("Patient", EXPECTED_STRUCTURE_DEFINITION_PREFIX + "Patient"), // hyphen is a legal character within a URI path segment
        Arguments.of("observation-lab", EXPECTED_STRUCTURE_DEFINITION_PREFIX + "observation-lab"), // multi segment relative path stays intact
        Arguments.of("my/profile/path", EXPECTED_STRUCTURE_DEFINITION_PREFIX + "my/profile/path"), // boundary: an empty string is a (non absolute) relative reference
        Arguments.of("", EXPECTED_STRUCTURE_DEFINITION_PREFIX), // query and fragment components survive the prefixing
        Arguments.of("Patient?name=foo#frag", EXPECTED_STRUCTURE_DEFINITION_PREFIX + "Patient?name=foo#frag"), // protocol relative reference has no scheme -> prefix branch is taken although the
        // input starts with "//" (documents the current blind concatenation behaviour)
        Arguments.of("//example.com/StructureDefinition/Custom", EXPECTED_STRUCTURE_DEFINITION_PREFIX + "//example.com/StructureDefinition/Custom"));
    }

    static Stream<Arguments> absoluteReferenceProvider() {
        return Stream.of(// absolute HL7 reference
        Arguments.of("http://hl7.org/fhir/StructureDefinition/Patient"), // absolute reference with foreign scheme/host
        Arguments.of("https://example.com/fhir/StructureDefinition/MyProfile"), // opaque URI with a scheme counts as absolute
        Arguments.of("urn:oid:1.2.276.0.76"), // additional absolute scheme (guard relies on the presence of a scheme, not on "http")
        Arguments.of("mailto:someone@example.com"), // absolute file scheme
        Arguments.of("file:/tmp/profile.json"));
    }

    static Stream<Arguments> malformedReferenceProvider() {
        return Stream.of(// blank makes the string an invalid URI
        Arguments.of("Patient Profile"), // absolute looking but syntactically broken authority
        Arguments.of("http://ex ample.com/StructureDefinition/X"), // invalid port number in the authority
        Arguments.of("http://host:notaport/profile"), // embedded NUL / control character (octal escape keeps the source free of raw NULs)
        Arguments.of("Patient\0Name"));
    }

    static Stream<Arguments> unusualRelativeReferenceProvider() {
        return Stream.of(// leading digit -> cannot be a scheme
        Arguments.of("2023-patient-baseline", EXPECTED_STRUCTURE_DEFINITION_PREFIX + "2023-patient-baseline"), // leading hyphen -> invalid scheme start
        Arguments.of("-draft-profile", EXPECTED_STRUCTURE_DEFINITION_PREFIX + "-draft-profile"), // underscores are legal URI characters
        Arguments.of("my_profile_v2", EXPECTED_STRUCTURE_DEFINITION_PREFIX + "my_profile_v2"), // a dot does not make a URI absolute (no colon -> no scheme)
        Arguments.of("Patient.xml", EXPECTED_STRUCTURE_DEFINITION_PREFIX + "Patient.xml"), // documents the blind concatenation: the segment appears twice
        Arguments.of("StructureDefinition/Patient", EXPECTED_STRUCTURE_DEFINITION_PREFIX + "StructureDefinition/Patient"));
    }

    static Stream<Arguments> illegalCharacterReferenceProvider() {
        return Stream.of(// non ASCII character (IRI not supported by java.net.URI)
        Arguments.of("Patient\u00e4"), // '|' is excluded from RFC 3986 pchar
        Arguments.of("Patient|Profile"), // Windows style backslash separated logical name
        Arguments.of("Patient\\Profile"), // angle brackets copied from XML markup
        Arguments.of("<Patient>"), // quoted logical name
        Arguments.of("\"Patient\""), // template like reference with curly braces
        Arguments.of("{Patient}"), // square brackets are only legal inside an IPv6 literal
        Arguments.of("Patient[1]"), // caret is not part of the reserved/unreserved set
        Arguments.of("Patient^Profile"), // illegal character inside the fragment component
        Arguments.of("Patient#frag ment"), // illegal character inside the query component
        Arguments.of("Patient?query= a"));
    }

    /**
     * Counts how often {@code needle} occurs in {@code haystack} (used to assert that the prefix is
     * applied exactly once).
     */
    private static int countOccurrences(final String haystack, final String needle) {
        int count = 0;
        int idx = haystack.indexOf(needle);
        while (idx >= 0) {
            count++;
            idx = haystack.indexOf(needle, idx + needle.length());
        }
        return count;
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_ForRelativeReference() throws URISyntaxException {
        // given
        final var relativeReference = "SomeElement";
        // when
        final var result = this.locator.makeAbsoluteStructureDefinitionReference(relativeReference);
        // then
        assertNotNull(result);
        assertTrue(result.isAbsolute(), "the resulting URI must be absolute");
        assertEquals(URI.create(EXPECTED_STRUCTURE_DEFINITION_PREFIX + relativeReference), result);
        assertEquals(URI.create(EXPECTED_STRUCTURE_DEFINITION_PREFIX + relativeReference).toString(), result.toString());
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_ForAlreadyAbsoluteReference() throws URISyntaxException {
        // given
        final var absoluteReference = "http://example.com/fhir/StructureDefinition/SomeElement";
        // when
        final var result = this.locator.makeAbsoluteStructureDefinitionReference(absoluteReference);
        // then
        assertNotNull(result);
        assertTrue(result.isAbsolute(), "the resulting URI must be absolute");
        assertEquals(URI.create(absoluteReference), result);
        // the prefix must not be prepended twice
        assertEquals(absoluteReference, result.toString());
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_ForAbsoluteHl7Reference() throws URISyntaxException {
        // given
        final var absoluteReference = "http://hl7.org/fhir/StructureDefinition/Patient";
        // when
        final var result = this.locator.makeAbsoluteStructureDefinitionReference(absoluteReference);
        // then
        assertEquals(URI.create(absoluteReference), result);
        assertTrue(result.toString().startsWith(EXPECTED_STRUCTURE_DEFINITION_PREFIX));
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_ForCanonicalUrlWithoutSpaces() throws URISyntaxException {
        // given
        final var canonicalUrl = "Patient-example";
        // when
        final var result = this.locator.makeAbsoluteStructureDefinitionReference(canonicalUrl);
        // then
        assertEquals(URI.create(EXPECTED_STRUCTURE_DEFINITION_PREFIX + canonicalUrl), result);
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_ForIllegalReference() {
        // given
        final var illegalReference = "not a valid uri";
        // when / then
        assertThrows(URISyntaxException.class, () -> this.locator.makeAbsoluteStructureDefinitionReference(illegalReference));
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_IsIdempotent() throws URISyntaxException {
        // given
        final var relativeReference = "AnotherElement";
        // when
        final var first = this.locator.makeAbsoluteStructureDefinitionReference(relativeReference);
        final var second = this.locator.makeAbsoluteStructureDefinitionReference(first.toString());
        // then
        assertEquals(first, second);
    }

    @Test
    void test_MakeAbsoluteStructureDefinitionReference_DoesNotUseContextProvider() throws URISyntaxException {
        // given
        final var reference = "SomeOtherElement";
        // when
        final var result = this.locator.makeAbsoluteStructureDefinitionReference(reference);
        // then: the focal method works without touching any dependency
        assertEquals(URI.create(EXPECTED_STRUCTURE_DEFINITION_PREFIX + reference), result);
        assertNull(this.locator.determineType(URI.create(reference)), "an unstubbed determination must yield an empty optional");
    }

    /**
     * Scenario: the prefix used by the implementation is exactly the documented HL7 prefix.
     */
    @Test
    void test_MakeAbsoluteStructureDefinitionReference_UsesDocumentedHl7Prefix() {
        assertEquals(EXPECTED_STRUCTURE_DEFINITION_PREFIX, FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX);
    }

    /**
     * Group: "Relative references get the HL7 StructureDefinition prefix prepended".
     *
     * <p>A plain relative logical name has no scheme, so {@code isAbsolute()} is {@code false} and
     * {@code HL7_STRUCTURE_DEFINITION_PREFIX} is concatenated in front of it. Query, fragment and
     * multi segment paths survive the concatenation unchanged.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\" -> \"{1}\"")
    @MethodSource("relativeReferenceProvider")
    void test_MakeAbsoluteStructureDefinitionReference_ForRelativeReferences_PrependsPrefix(final String reference, final String expectedUriString) throws URISyntaxException {
        // when
        final var result = this.locator.makeAbsoluteStructureDefinitionReference(reference);
        // then
        assertNotNull(result);
        assertTrue(result.isAbsolute(), "the resulting URI must be absolute");
        assertEquals(expectedUriString, result.toString());
        assertEquals(URI.create(expectedUriString), result);
    }

    /**
     * Group: "Already absolute references are returned unchanged".
     *
     * <p>Covers the {@code else}-path of the {@code isAbsolute()} guard: any URI carrying a scheme
     * (http, https, urn, mailto, file, ...) is returned verbatim, so the prefix is never added twice.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\" stays unchanged")
    @MethodSource("absoluteReferenceProvider")
    void test_MakeAbsoluteStructureDefinitionReference_ForAbsoluteReferences_ReturnsUnchanged(final String reference) throws URISyntaxException {
        // when
        final var result = this.locator.makeAbsoluteStructureDefinitionReference(reference);
        // then
        assertNotNull(result);
        assertTrue(result.isAbsolute(), "the input URI is absolute by definition");
        assertEquals(reference, result.toString());
        assertEquals(URI.create(reference), result);
        // the prefix must not appear twice for an already absolute HL7 reference
        if (reference.startsWith(EXPECTED_STRUCTURE_DEFINITION_PREFIX)) {
            assertEquals(1, countOccurrences(result.toString(), EXPECTED_STRUCTURE_DEFINITION_PREFIX), "the HL7 prefix must be applied exactly once");
        }
    }

    /**
     * Group: "Malformed input raises URISyntaxException".
     *
     * <p>Proves that the URI parsing happens <em>before</em> the {@code isAbsolute()} check: broken
     * syntax (spaces, illegal control characters, invalid ports) fails during the very first
     * {@code new URI(reference)} call.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\" is rejected")
    @MethodSource("malformedReferenceProvider")
    void test_MakeAbsoluteStructureDefinitionReference_ForMalformedReferences_ThrowsUriSyntaxException(final String reference) {
        // when / then
        assertThrows(URISyntaxException.class, () -> this.locator.makeAbsoluteStructureDefinitionReference(reference));
    }

    /**
     * Group: "Null handling".
     *
     * <p>A {@code null} reference cannot be evaluated by neither the relative nor the absolute
     * branch; the URI parser dereferences the argument and a {@link NullPointerException} escapes
     * (instead of a {@link URISyntaxException}).
     */
    @Test
    void test_MakeAbsoluteStructureDefinitionReference_ForNullReference_ThrowsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> this.locator.makeAbsoluteStructureDefinitionReference(null));
    }

    /**
     * Group: "Idempotency / repeated invocation consistency".
     *
     * <p>The method is invoked twice - once with the relative name and once with its own output -
     * to prove the absolute branch prevents repeated prefix concatenation.
     */
    @Test
    void test_MakeAbsoluteStructureDefinitionReference_RepeatedInvocation_AppliesPrefixExactlyOnce() throws URISyntaxException {
        // given
        final var relativeReference = "Patient";
        final var expected = EXPECTED_STRUCTURE_DEFINITION_PREFIX + relativeReference;
        // when
        final var first = this.locator.makeAbsoluteStructureDefinitionReference(relativeReference);
        final var second = this.locator.makeAbsoluteStructureDefinitionReference(first.toString());
        // then
        assertEquals(expected, first.toString());
        assertEquals(first, second);
        assertEquals(expected, second.toString());
        assertEquals(1, countOccurrences(second.toString(), EXPECTED_STRUCTURE_DEFINITION_PREFIX), "the prefix must be applied exactly once");
    }

    /**
     * Group: "Relative references with unusual leading characters, digits and file-like suffixes".
     *
     * <p>None of these names can be interpreted as a URI scheme (a scheme requires a leading letter
     * followed by a colon), hence {@code isAbsolute()} is {@code false} and the prefix is prepended.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\" -> \"{1}\"")
    @MethodSource("unusualRelativeReferenceProvider")
    void test_MakeAbsoluteStructureDefinitionReference_ForUnusualRelativeReferences_PrependsPrefix(final String reference, final String expectedUriString) throws URISyntaxException {
        // when
        final var result = this.locator.makeAbsoluteStructureDefinitionReference(reference);
        // then
        assertNotNull(result);
        assertTrue(result.isAbsolute(), "the resulting URI must be absolute");
        assertEquals(expectedUriString, result.toString());
        assertEquals(URI.create(expectedUriString), result);
    }

    /**
     * Group: "Illegal characters in relative references raise URISyntaxException".
     *
     * <p>{@code java.net.URI} does not support IRIs, therefore non ASCII names and characters outside
     * the RFC 3986 character sets fail during the first {@code new URI(reference)} call - the HL7
     * prefix is never applied for such input.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\" is rejected")
    @MethodSource("illegalCharacterReferenceProvider")
    void test_MakeAbsoluteStructureDefinitionReference_ForIllegalCharacters_ThrowsUriSyntaxException(final String reference) {
        // when / then
        assertThrows(URISyntaxException.class, () -> this.locator.makeAbsoluteStructureDefinitionReference(reference));
    }
}
