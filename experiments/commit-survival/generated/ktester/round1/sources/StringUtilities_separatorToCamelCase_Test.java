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
package de.fhlintstone.utilities;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.stream.Stream;
// Add other imports if necessary
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class StringUtilities_separatorToCamelCase_Test {

    /**
     * Separator used by the majority of the test cases.
     */
    private static final String DASH_SEPARATOR = "-";

    /**
     * Input without any separator occurrence.
     */
    private static final String INPUT_WITHOUT_SEPARATOR = "foobar";

    /**
     * Input containing several separator occurrences.
     */
    private static final String INPUT_MULTI_SEPARATOR = "abc-def-g-hi-jkl";

    /**
     * Input whose segments already contain upper case characters.
     */
    private static final String INPUT_MIXED_CASE = "abC-dEf-Ghi";

    /**
     * Multi character separator.
     */
    private static final String MULTI_CHAR_SEPARATOR = "<>";

    /**
     * Input combined with the multi character separator.
     */
    private static final String INPUT_MULTI_CHAR_SEPARATOR = "abc<def<>ghi>jkl";

    /**
     * Underscore separator used by the snake_case based test cases.
     */
    private static final String UNDERSCORE_SEPARATOR = "_";

    /**
     * The NUL character - built explicitly to avoid unicode-escape pitfalls in the sources.
     */
    private static final String NUL_CHARACTER = String.valueOf((char) 0);

    /**
     * Non ASCII whitespace (EM SPACE) used as a valid, but unusual separator.
     */
    private static final String EM_SPACE = "\u2003";

    /**
     * Convenience wrapper: converts {@code input} using {@code separator} and asserts the result.
     */
    private static void assertConversion(final String input, final String separator, final String expected) {
        assertEquals(expected, StringUtilities.separatorToCamelCase(input, separator), () -> "separatorToCamelCase(\"" + input + "\", \"" + separator + "\") returned an unexpected result");
    }

    /**
     * Data provider for the invalid separator cases: {@code null} and the empty string.
     */
    static Stream<Arguments> invalidSeparators() {
        return Stream.of(// null separator -> true branch of the null-check
        Arguments.of("hello_world", null), // empty separator -> true branch of the empty-check (indexOf("") would always be 0)
        Arguments.of("hello_world", ""));
    }

    /**
     * Data provider for inputs that do not contain the separator at all.
     */
    static Stream<Arguments> inputsWithoutSeparator() {
        return Stream.of(// separatorPos is -1 immediately -> loop skipped
        Arguments.of("helloWorld", UNDERSCORE_SEPARATOR, "helloWorld"), // empty input -> indexOf returns -1 -> empty string returned
        Arguments.of("", UNDERSCORE_SEPARATOR, ""), // similar looking, but non matching separator (space instead of underscore)
        Arguments.of("hello world", UNDERSCORE_SEPARATOR, "hello world"));
    }

    /**
     * Data provider for a single separator located in the middle of the input.
     */
    static Stream<Arguments> singleSeparatorInMiddle() {
        return Stream.of(// basic camelCase conversion
        Arguments.of("hello_world", UNDERSCORE_SEPARATOR, "helloWorld"), // right part already starts upper case -> toFirstUpper leaves it untouched
        Arguments.of("hello_World", UNDERSCORE_SEPARATOR, "helloWorld"), // multi character separator that does not occur -> loop never entered
        Arguments.of("hello_world", "--", "hello_world"));
    }

    /**
     * Data provider for inputs starting with the separator.
     */
    static Stream<Arguments> separatorAtPositionZero() {
        return Stream.of(// leading separator: left = "" and the first word gets upper-cased,
        // the remaining separator is handled in a second iteration
        Arguments.of("_hello_world", UNDERSCORE_SEPARATOR, "HelloWorld"), // input consists only of the separator -> result is the empty string
        Arguments.of("_", UNDERSCORE_SEPARATOR, ""), // multi character separator at index 0 -> offset uses separator.length()
        Arguments.of("--hello", "--", "Hello"));
    }

    /**
     * Data provider for inputs containing several separators.
     */
    static Stream<Arguments> multipleSeparators() {
        return Stream.of(// three separators -> three loop iterations until indexOf returns -1
        Arguments.of("hello_world_of_java", UNDERSCORE_SEPARATOR, "helloWorldOfJava"), // single character words joined by separators
        Arguments.of("a_b_c", UNDERSCORE_SEPARATOR, "aBC"), // consecutive separators collapse without producing an empty word
        Arguments.of("hello__world", UNDERSCORE_SEPARATOR, "helloWorld"));
    }

    /**
     * Data provider for separators at the very end of the input.
     *
     * <p>Note: for {@code ("hello_", "lo_")} the separator starts at index 3, therefore
     * {@code left == "hel"} and {@code right == substring(3 + 3) == ""}. The resulting
     * string is consequently {@code "hel"} (the last two characters of the input are
     * consumed by the matched separator).</p>
     */
    static Stream<Arguments> boundaryPositions() {
        return Stream.of(// trailing separator -> right part is empty, result is the left part
        Arguments.of("hello_", UNDERSCORE_SEPARATOR, "hello"), // multi character separator adjacent to the end of the input
        Arguments.of("hello_", "lo_", "hel"));
    }

    /**
     * Data provider verifying that the right part always starts at {@code separatorPos + separator.length()}.
     */
    static Stream<Arguments> consistentMultiCharacterUsage() {
        return Stream.of(// typical kebab-case conversion with three occurrences
        Arguments.of("some-long-variable-name", DASH_SEPARATOR, "someLongVariableName"), // two character separator in the middle -> offset must be +2, not +1
        Arguments.of("foo--bar", "--", "fooBar"), // only exact multi character matches count; the single '.' survives
        Arguments.of("a..b.c", "..", "aB.c"), // segments that already start upper case stay untouched
        Arguments.of("snake_Case_Mixed", UNDERSCORE_SEPARATOR, "snakeCaseMixed"));
    }

    /**
     * Data provider proving that the separator is matched literally (indexOf), not as a regular expression.
     */
    static Stream<Arguments> regexLookingSeparators() {
        return Stream.of(// dot separator is handled literally -> fully merged camelCase
        Arguments.of("com.example.StringUtilities", ".", "comExampleStringUtilities"), // '$' is a regex metacharacter but must be matched literally
        Arguments.of("user$name", "$", "userName"), // multi character separator containing regex metacharacters
        Arguments.of("a.*b", ".*", "aB"), // pipe separator with two occurrences
        Arguments.of("a|b|c", "|", "aBC"));
    }

    /**
     * Data provider for right segments whose first character cannot be upper-cased.
     */
    static Stream<Arguments> nonLetterRightSegments() {
        return Stream.of(// digit as first character of the right part
        Arguments.of("hello_1world", UNDERSCORE_SEPARATOR, "hello1world"), // blank character stays -> no camel hump is created
        Arguments.of("foo_ bar", UNDERSCORE_SEPARATOR, "foo bar"), // symbol as first character of the right part
        Arguments.of("test_-value", UNDERSCORE_SEPARATOR, "test-value"));
    }

    /**
     * Data provider for unicode inputs.
     */
    static Stream<Arguments> unicodeInputs() {
        return Stream.of(// German sharp-s must not change the length unexpectedly
        Arguments.of("straße_fluss", UNDERSCORE_SEPARATOR, "straßeFluss"), // umlauts are preserved, second word is upper-cased
        Arguments.of("größe_gewicht", UNDERSCORE_SEPARATOR, "größeGewicht"), // characters without case distinction -> toFirstUpper is a no-op
        Arguments.of("日本語_测试".replace("测试", "テスト"), UNDERSCORE_SEPARATOR, "日本語" + "テスト"));
    }

    /**
     * Data provider for repeated leading/trailing separators.
     */
    static Stream<Arguments> repeatedSeparators() {
        return Stream.of(// three leading separators -> three iterations of the separatorPos == 0 branch
        Arguments.of("___a", UNDERSCORE_SEPARATOR, "A"), // input consisting only of separators shrinks to the empty string
        Arguments.of("___", UNDERSCORE_SEPARATOR, ""), // trailing doubled separator converges after two iterations
        Arguments.of("a__", UNDERSCORE_SEPARATOR, "a"), // leading, doubled inner and trailing separators across six iterations
        Arguments.of("__hello__world__", UNDERSCORE_SEPARATOR, "HelloWorld"));
    }

    /**
     * Data provider for separators that are ordinary letters.
     */
    static Stream<Arguments> letterSeparators() {
        return Stream.of(// documents the destructive behaviour of a single upper case letter separator
        Arguments.of("helloWorld", "W", "helloOrld"), // PascalCase segments joined by a separator stay untouched on the right side
        Arguments.of("Hello_World", UNDERSCORE_SEPARATOR, "HelloWorld"), // mixed camelCase prefix followed by a separated word
        Arguments.of("myVarName_extra", UNDERSCORE_SEPARATOR, "myVarNameExtra"));
    }

    /**
     * Data provider where the separator can never be found.
     */
    static Stream<Arguments> separatorLongerThanInput() {
        return Stream.of(// separator longer than the input
        Arguments.of("a", "ab", "a"), // separator only partially matches the input text
        Arguments.of("ab", "abc", "ab"), // empty input combined with a valid multi character separator
        Arguments.of("", "abc", ""));
    }

    /**
     * Data provider for whitespace based separators.
     */
    static Stream<Arguments> whitespaceSeparators() {
        return Stream.of(// a single space passes the isNullOrEmpty check
        Arguments.of("hello world foo", " ", "helloWorldFoo"), // leading space triggers the separatorPos == 0 branch, inner space a second iteration
        Arguments.of(" leading space", " ", "LeadingSpace"), // two consecutive spaces collapse in the second iteration
        Arguments.of("double  space", " ", "doubleSpace"), // tab character is accepted as well
        Arguments.of("a\tb", "\t", "aB"));
    }

    /**
     * Data provider for one-character alphabetic separators that survive upper-casing.
     */
    static Stream<Arguments> repeatingSingleLetterSeparators() {
        return Stream.of(// every iteration consumes one occurrence -> empty result
        Arguments.of("AA", "A", ""), // four identical characters with a one character separator must not hang
        Arguments.of("AAAA", "A", ""), // separator at position 0 -> left is "" and the rest is upper-cased
        Arguments.of("Ab", "A", "B"), // letter separator at the end -> right part is empty
        Arguments.of("aA", "A", "a"));
    }

    /**
     * Data provider documenting that only {@code null} and {@code ""} are rejected.
     */
    static Stream<Arguments> controlCharacterSeparators() {
        return Stream.of(// newline is a single, non-empty character -> valid separator
        Arguments.of("line1\nline2", "\n", "line1Line2"), // NUL character is not treated as 'empty'
        Arguments.of("col1" + NUL_CHARACTER + "col2", NUL_CHARACTER, "col1Col2"), // multi character blank separator is valid and matched literally
        Arguments.of("multi   space", "   ", "multiSpace"), // non ASCII whitespace (EM SPACE) is a valid separator, no trimming occurs
        Arguments.of("a" + EM_SPACE + "b", EM_SPACE, "aB"));
    }

    @Test
    void testSeparatorToCamelCase_throwsExceptionForEmptySeparator() {
        assertThrows(IllegalArgumentException.class, () -> StringUtilities.separatorToCamelCase(INPUT_WITHOUT_SEPARATOR, ""));
    }

    @Test
    void testSeparatorToCamelCase_throwsExceptionForNullSeparator() {
        assertThrows(IllegalArgumentException.class, () -> StringUtilities.separatorToCamelCase(INPUT_WITHOUT_SEPARATOR, null));
    }

    @Test
    void testSeparatorToCamelCase_returnsEmptyStringForEmptyInput() {
        assertEquals("", StringUtilities.separatorToCamelCase("", DASH_SEPARATOR));
        assertEquals("", StringUtilities.separatorToCamelCase("", MULTI_CHAR_SEPARATOR));
    }

    @Test
    void testSeparatorToCamelCase_returnsUnchangedInputWithoutSeparator() {
        assertEquals(INPUT_WITHOUT_SEPARATOR, StringUtilities.separatorToCamelCase(INPUT_WITHOUT_SEPARATOR, DASH_SEPARATOR));
    }

    @Test
    void testSeparatorToCamelCase_convertsSingleSeparator() {
        assertEquals("abcDef", StringUtilities.separatorToCamelCase("abc-def", DASH_SEPARATOR));
    }

    @Test
    void testSeparatorToCamelCase_convertsMultipleSeparators() {
        assertEquals("abcDefGHiJkl", StringUtilities.separatorToCamelCase(INPUT_MULTI_SEPARATOR, DASH_SEPARATOR));
    }

    @Test
    void testSeparatorToCamelCase_keepsExistingUpperCaseCharacters() {
        assertEquals("abCDEfGhi", StringUtilities.separatorToCamelCase(INPUT_MIXED_CASE, DASH_SEPARATOR));
    }

    @Test
    void testSeparatorToCamelCase_supportsOtherSeparators() {
        assertEquals("abcDef", StringUtilities.separatorToCamelCase("abc_def", "_"));
    }

    @Test
    void testSeparatorToCamelCase_supportsMultiCharacterSeparator() {
        assertEquals("abc<defGhi>jkl", StringUtilities.separatorToCamelCase(INPUT_MULTI_CHAR_SEPARATOR, MULTI_CHAR_SEPARATOR));
    }

    @Test
    void testSeparatorToCamelCase_handlesLeadingAndTrailingSeparators() {
        assertEquals("AbcDef", StringUtilities.separatorToCamelCase("-abc-def", DASH_SEPARATOR));
        assertEquals("abcDef", StringUtilities.separatorToCamelCase("abc-def-", DASH_SEPARATOR));
    }

    @ParameterizedTest(name = "[{index}] input=\"{0}\", separator={1}")
    @MethodSource("invalidSeparators")
    void testSeparatorToCamelCase_throwsExceptionForNullOrEmptySeparator(final String input, final String separator) {
        // Both variants must be rejected before any processing takes place.
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> StringUtilities.separatorToCamelCase(input, separator));
        assertEquals("Separator must be specified", exception.getMessage());
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" remains \"{2}\"")
    @MethodSource("inputsWithoutSeparator")
    void testSeparatorToCamelCase_returnsUnchangedInputWithoutSeparatorOccurrence(final String input, final String separator, final String expected) {
        assertConversion(input, separator, expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" -> \"{2}\"")
    @MethodSource("singleSeparatorInMiddle")
    void testSeparatorToCamelCase_convertsSingleSeparatorInMiddle(final String input, final String separator, final String expected) {
        assertConversion(input, separator, expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" -> \"{2}\"")
    @MethodSource("separatorAtPositionZero")
    void testSeparatorToCamelCase_handlesSeparatorAtPositionZero(final String input, final String separator, final String expected) {
        assertConversion(input, separator, expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" -> \"{2}\"")
    @MethodSource("boundaryPositions")
    void testSeparatorToCamelCase_handlesBoundaryPositions(final String input, final String separator, final String expected) {
        assertConversion(input, separator, expected);
    }

    @Test
    void testSeparatorToCamelCase_throwsNullPointerExceptionForNullInput() {
        // The current implementation performs no null check on the input,
        // hence temp.indexOf(separator) raises a NullPointerException.
        assertThrows(NullPointerException.class, () -> StringUtilities.separatorToCamelCase(null, UNDERSCORE_SEPARATOR));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" -> \"{2}\"")
    @MethodSource("consistentMultiCharacterUsage")
    void testSeparatorToCamelCase_supportsConsistentMultiCharacterSeparator(final String input, final String separator, final String expected) {
        assertConversion(input, separator, expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" -> \"{2}\"")
    @MethodSource("regexLookingSeparators")
    void testSeparatorToCamelCase_treatsRegexMetacharactersLiterally(final String input, final String separator, final String expected) {
        assertConversion(input, separator, expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" -> \"{2}\"")
    @MethodSource("nonLetterRightSegments")
    void testSeparatorToCamelCase_rightSegmentStartsWithNonLetter(final String input, final String separator, final String expected) {
        assertConversion(input, separator, expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" -> \"{2}\"")
    @MethodSource("unicodeInputs")
    void testSeparatorToCamelCase_supportsUnicodeContent(final String input, final String separator, final String expected) {
        assertConversion(input, separator, expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" -> \"{2}\"")
    @MethodSource("repeatedSeparators")
    void testSeparatorToCamelCase_collapsesRepeatedSeparators(final String input, final String separator, final String expected) {
        assertConversion(input, separator, expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" -> \"{2}\"")
    @MethodSource("letterSeparators")
    void testSeparatorToCamelCase_separatorMatchesLettersOfCamelCasedString(final String input, final String separator, final String expected) {
        assertConversion(input, separator, expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" -> \"{2}\"")
    @MethodSource("separatorLongerThanInput")
    void testSeparatorToCamelCase_returnsInputIfSeparatorCannotMatch(final String input, final String separator, final String expected) {
        assertConversion(input, separator, expected);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" -> \"{2}\"")
    @MethodSource("whitespaceSeparators")
    void testSeparatorToCamelCase_acceptsWhitespaceSeparators(final String input, final String separator, final String expected) {
        assertConversion(input, separator, expected);
    }

    @Timeout(value = 5, unit = java.util.concurrent.TimeUnit.SECONDS)
    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" -> \"{2}\"")
    @MethodSource("repeatingSingleLetterSeparators")
    void testSeparatorToCamelCase_terminatesForRepeatingSingleLetterSeparator(final String input, final String separator, final String expected) {
        assertConversion(input, separator, expected);
    }

    @Test
    void testSeparatorToCamelCase_validatesSeparatorBeforeTouchingNullInput() {
        // The separator guard is evaluated first -> IllegalArgumentException wins over a potential NPE.
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> StringUtilities.separatorToCamelCase(null, ""));
        assertEquals("Separator must be specified", exception.getMessage());
        // A blank separator is NOT considered empty by Strings.isNullOrEmpty,
        // therefore processing continues and the null input causes an NPE.
        assertThrows(NullPointerException.class, () -> StringUtilities.separatorToCamelCase(null, "   "));
    }

    @Test
    void testSeparatorToCamelCase_isIdempotent() {
        final String once = StringUtilities.separatorToCamelCase("alreadyCamel_noSep", UNDERSCORE_SEPARATOR);
        assertEquals("alreadyCamelNoSep", once);
        // Once all separators are consumed, further calls cannot change the result.
        final String twice = StringUtilities.separatorToCamelCase(once, UNDERSCORE_SEPARATOR);
        assertEquals(once, twice);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" with separator \"{1}\" -> \"{2}\"")
    @MethodSource("controlCharacterSeparators")
    void testSeparatorToCamelCase_acceptsControlCharacterSeparators(final String input, final String separator, final String expected) {
        assertDoesNotThrow(() -> StringUtilities.separatorToCamelCase(input, separator));
        assertConversion(input, separator, expected);
    }
}
