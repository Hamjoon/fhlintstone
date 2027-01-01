package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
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
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class FrameworkTypeLocatorBase_makeAbsoluteValueSetReference_Test {

    private static final String EXPECTED_VALUE_SET_PREFIX = "http://hl7.org/fhir/ValueSet/";

    private MockitoSession mockito;

    @Mock
    IContextProvider contextProvider;

    FrameworkTypeLocatorBase locator;

    @BeforeEach
    void setupBeforeEach() {
        this.mockito = Mockito.mockitoSession().initMocks(this).strictness(Strictness.LENIENT).startMocking();
        // The class under test is abstract, so a partial mock that delegates to the
        // real implementation is used. The constructor requires an IContextProvider.
        this.locator = mock(FrameworkTypeLocatorBase.class, withSettings().useConstructor(this.contextProvider).defaultAnswer(CALLS_REAL_METHODS));
    }

    @AfterEach
    void teardownAfterEach() {
        if (this.mockito != null) {
            this.mockito.finishMocking();
            this.mockito = null;
        }
        this.locator = null;
        this.contextProvider = null;
    }

    /**
     * Relative (non absolute) references: the HL7 value set prefix has to be prepended.
     */
    static Stream<Arguments> relativeReferenceProvider() {
        return Stream.of(// simple identifier
        Arguments.of("Patient-name", EXPECTED_VALUE_SET_PREFIX + "Patient-name"), // multi segment relative path
        Arguments.of("value-set/Some-ValueSet", EXPECTED_VALUE_SET_PREFIX + "value-set/Some-ValueSet"), // network-path relative reference (leading slash, no scheme)
        Arguments.of("/ValueSet/Foo", EXPECTED_VALUE_SET_PREFIX + "/ValueSet/Foo"), // relative reference carrying a fragment
        Arguments.of("Some-ValueSet#fragment", EXPECTED_VALUE_SET_PREFIX + "Some-ValueSet#fragment"));
    }

    /**
     * Absolute references (a scheme is present): they must be returned untouched.
     */
    static Stream<Arguments> absoluteReferenceProvider() {
        return Stream.of(Arguments.of("http://hl7.org/fhir/ValueSet/Patient-name"), Arguments.of("https://example.org/fhir/ValueSet/Custom-ValueSet"), // opaque URI with a scheme -> isAbsolute() == true
        Arguments.of("urn:oid:2.16.840.1.113883.2.4.3.2.10.16.1"), // query component has to survive untouched
        Arguments.of("http://example.org/ValueSet/Foo?version=1"));
    }

    @Test
    void test_MakeAbsoluteValueSetReference_ForAlreadyAbsoluteReference() throws URISyntaxException {
        // given
        final var reference = "http://hl7.org/fhir/ValueSet/SomeValueSetName";
        final var expectedUri = URI.create(reference);
        // when
        final var result = this.locator.makeAbsoluteValueSetReference(reference);
        // then
        assertThat(result).isEqualTo(expectedUri);
        assertThat(result.isAbsolute()).isTrue();
        verifyNoInteractions(this.contextProvider);
    }

    @Test
    void test_MakeAbsoluteValueSetReference_ForAbsoluteReferenceOfForeignScheme() throws URISyntaxException {
        // given
        final var reference = "https://some.other.host/fhir/ValueSet/SomeValueSetName";
        final var expectedUri = URI.create(reference);
        // when
        final var result = this.locator.makeAbsoluteValueSetReference(reference);
        // then
        assertThat(result).isEqualTo(expectedUri);
        verifyNoInteractions(this.contextProvider);
    }

    @Test
    void test_MakeAbsoluteValueSetReference_ForRelativeReference() throws URISyntaxException {
        // given
        final var reference = "SomeValueSetName";
        final var expectedUri = URI.create(EXPECTED_VALUE_SET_PREFIX + reference);
        // when
        final var result = this.locator.makeAbsoluteValueSetReference(reference);
        // then
        assertThat(result).isEqualTo(expectedUri);
        assertThat(result.toString()).startsWith(EXPECTED_VALUE_SET_PREFIX);
        verifyNoInteractions(this.contextProvider);
    }

    @Test
    void test_MakeAbsoluteValueSetReference_ForRelativeReferenceContainingSpecialCharacters() throws URISyntaxException {
        // given
        final var reference = "value.set-1_2#fragment";
        final var expectedUri = URI.create(EXPECTED_VALUE_SET_PREFIX + reference);
        // when
        final var result = this.locator.makeAbsoluteValueSetReference(reference);
        // then
        assertThat(result).isEqualTo(expectedUri);
    }

    @Test
    void test_MakeAbsoluteValueSetReference_ForIllegalReference() {
        // given
        final var reference = "Some Illegal Value Set Reference";
        // when / then
        assertThrows(URISyntaxException.class, () -> this.locator.makeAbsoluteValueSetReference(reference));
    }

    @Test
    void test_MakeAbsoluteValueSetReference_PrefixIsConsistentWithConstant() throws URISyntaxException {
        // given
        final var reference = "AnotherValueSetName";
        // when
        final var result = this.locator.makeAbsoluteValueSetReference(reference);
        // then
        assertEquals(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX, EXPECTED_VALUE_SET_PREFIX);
        assertEquals(URI.create(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + reference), result);
    }

    /**
     * Covers the "not absolute" branch for a variety of relative references: the prefix is
     * prepended exactly once and the resulting URI is absolute with scheme "http".
     */
    @ParameterizedTest(name = "[{index}] \"{0}\" -> \"{1}\"")
    @MethodSource("relativeReferenceProvider")
    void test_MakeAbsoluteValueSetReference_ForRelativeReferences_PrependsHl7ValueSetPrefix(final String reference, final String expectedUriString) throws URISyntaxException {
        // when
        final var result = this.locator.makeAbsoluteValueSetReference(reference);
        // then
        assertThat(result).isEqualTo(URI.create(expectedUriString));
        assertThat(result.isAbsolute()).isTrue();
        assertThat(result.getScheme()).isEqualTo("http");
    }

    /**
     * A reference that already carries the "http" scheme (here a StructureDefinition URL) is
     * absolute, therefore the value set prefix is <b>not</b> prepended and the StructureDefinition
     * URL is not rewritten: the method relies solely on {@code URI.isAbsolute()} and does not
     * special-case the StructureDefinition prefix.
     */
    @Test
    void test_MakeAbsoluteValueSetReference_ForStructureDefinitionReference_DoesNotRewritePrefix() throws URISyntaxException {
        // given
        final var reference = "http://hl7.org/fhir/StructureDefinition/Patient";
        // when
        final var result = this.locator.makeAbsoluteValueSetReference(reference);
        // then
        assertThat(result).isEqualTo(URI.create(reference));
        assertThat(result.isAbsolute()).isTrue();
        assertThat(result.toString()).doesNotStartWith(EXPECTED_VALUE_SET_PREFIX);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" is returned unchanged")
    @MethodSource("absoluteReferenceProvider")
    void test_MakeAbsoluteValueSetReference_ForAbsoluteReferences_ReturnsReferenceUnchanged(final String reference) throws URISyntaxException {
        // when
        final var result = this.locator.makeAbsoluteValueSetReference(reference);
        // then
        assertThat(result).isEqualTo(URI.create(reference));
        assertThat(result.isAbsolute()).isTrue();
        assertThat(result.toString()).doesNotStartWith(EXPECTED_VALUE_SET_PREFIX + "http");
    }

    /**
     * Feeding the method's own output back in must not prepend the prefix a second time.
     */
    @Test
    void test_MakeAbsoluteValueSetReference_IsIdempotentForAbsoluteResult() throws URISyntaxException {
        // given
        final var relativeReference = "Patient-name";
        // when
        final var firstResult = this.locator.makeAbsoluteValueSetReference(relativeReference);
        final var secondResult = this.locator.makeAbsoluteValueSetReference(firstResult.toString());
        // then
        assertThat(firstResult.isAbsolute()).isTrue();
        assertThat(secondResult).isEqualTo(firstResult);
        assertThat(secondResult.toString()).doesNotContain(EXPECTED_VALUE_SET_PREFIX + EXPECTED_VALUE_SET_PREFIX);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @ValueSource(strings = { // illegal character ' '
    "not a valid uri", // illegal character '|'
    "http://hl7.org/fhir/ValueSet/invalid|reference", // malformed IPv6 literal / authority
    "http://[invalid", // illegal escape sequence
    "%zz" })
    void test_MakeAbsoluteValueSetReference_ForMalformedReferences_ThrowsUriSyntaxException(final String reference) {
        // when / then - the URI constructor rejects the input before any prefix handling happens
        assertThrows(URISyntaxException.class, () -> this.locator.makeAbsoluteValueSetReference(reference));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @ValueSource(strings = { // backslash
    "Some\\ValueSet", // caret
    "Some^ValueSet", // double quote
    "Some\"ValueSet", // curly braces (unresolved template placeholder)
    "Some{ValueSet}", // angle brackets
    "Some<ValueSet>", // square brackets outside an IPv6 literal
    "Some[ValueSet]", // non ASCII characters
    "ValueSet\u00e4\u00f6\u00fc", // tabulator
    "Some\tValueSet", // line feed
    "Some\nValueSet", // truncated escape sequence at end of input
    "50%", // escape sequence without two hexadecimal digits
    "ValueSet%2" })
    void test_MakeAbsoluteValueSetReference_ForIllegalCharacters_ThrowsUriSyntaxException(final String reference) {
        // when / then - the input is neither sanitized nor encoded before parsing
        assertThrows(URISyntaxException.class, () -> this.locator.makeAbsoluteValueSetReference(reference));
    }

    @Test
    void test_MakeAbsoluteValueSetReference_ForEmptyReference_ReturnsBarePrefix() throws URISyntaxException {
        // given - an empty string is a valid, but not absolute, URI reference
        // when
        final var result = this.locator.makeAbsoluteValueSetReference("");
        // then
        assertThat(result).isEqualTo(URI.create(EXPECTED_VALUE_SET_PREFIX));
        assertThat(result.toString()).isEqualTo(EXPECTED_VALUE_SET_PREFIX);
        assertThat(result.isAbsolute()).isTrue();
    }

    @Test
    void test_MakeAbsoluteValueSetReference_ForLongRelativeReference_PrependsPrefixExactlyOnce() throws URISyntaxException {
        // given
        final var reference = "A-Very-Long-Value-Set-Name-With-Many-Dashes-0123456789";
        // when
        final var result = this.locator.makeAbsoluteValueSetReference(reference);
        // then
        assertThat(result).isEqualTo(URI.create(EXPECTED_VALUE_SET_PREFIX + reference));
        assertThat(result.toString()).doesNotContain(EXPECTED_VALUE_SET_PREFIX + EXPECTED_VALUE_SET_PREFIX);
    }

    @Test
    void test_MakeAbsoluteValueSetReference_ForRelativeReferenceWithSubDelimiters_PreservesCharacters() throws URISyntaxException {
        // given
        final var reference = "ValueSet-with_underscore.and-dots";
        // when
        final var result = this.locator.makeAbsoluteValueSetReference(reference);
        // then
        assertThat(result).isEqualTo(URI.create(EXPECTED_VALUE_SET_PREFIX + reference));
        assertThat(result.getPath()).endsWith(reference);
    }

    @Test
    void test_MakeAbsoluteValueSetReference_UsesPublicPrefixConstantAsBase() throws URISyntaxException {
        // given
        final var reference = "some-ValueSet";
        // when
        final var result = this.locator.makeAbsoluteValueSetReference(reference);
        // then - the public constant is the exact base used for relative references
        assertEquals(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX, EXPECTED_VALUE_SET_PREFIX);
        assertThat(result.toString()).startsWith(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX);
        assertThat(result.getScheme()).isEqualTo("http");
    }

    /**
     * Documents the null-handling contract: the argument is dereferenced inside the URI
     * constructor, so a null reference produces an unchecked {@link NullPointerException}
     * instead of a checked {@link URISyntaxException}.
     */
    @Test
    void test_MakeAbsoluteValueSetReference_ForNullReference_ThrowsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> this.locator.makeAbsoluteValueSetReference(null));
    }
}
