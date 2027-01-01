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

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class StringUtilities_toFirstUpper_Test {

    /**
     * Given values used throughout the tests.
     */
    private static final String EMPTY = "";

    private static final String SINGLE_LOWER = "a";

    private static final String SINGLE_UPPER = "Z";

    private static final String MULTI_LOWER = "abc";

    private static final String MULTI_MIXED = "ZyZzyx";

    /**
     * Expected results for the given values.
     */
    private static final String EMPTY_EXPECTED = "";

    private static final String SINGLE_LOWER_EXPECTED = "A";

    private static final String SINGLE_UPPER_EXPECTED = "Z";

    private static final String MULTI_LOWER_EXPECTED = "Abc";

    private static final String MULTI_MIXED_EXPECTED = "ZyZzyx";

    /**
     * Size of the stress test payload used by the robustness group.
     */
    private static final int LARGE_INPUT_LENGTH = 1_000_000;

    /**
     * Provides the empty-string boundary cases: the real empty string (length 0, {@code case 0})
     * and a whitespace-only string, which is <em>not</em> empty and therefore falls through to the
     * {@code default} branch.
     */
    static Stream<Arguments> emptyStringProvider() {
        return Stream.of(// case 0: length == 0 -> "" is returned verbatim
        Arguments.of(EMPTY, EMPTY), // length == 3 -> default branch; upper-casing a blank yields the blank itself
        Arguments.of("   ", "   "));
    }

    /**
     * Provides single-character inputs hitting {@code case 1}, i.e. the whole string is passed to
     * {@link String#toUpperCase()}.
     */
    static Stream<Arguments> singleCharacterProvider() {
        return Stream.of(// lower-case letter is converted
        Arguments.of("a", "A"), // already upper-case: toUpperCase() is idempotent
        Arguments.of("Z", "Z"), // digit: no upper-case form exists
        Arguments.of("5", "5"), // special character: returned as-is
        Arguments.of("_", "_"));
    }

    /**
     * Provides multi-character inputs hitting the {@code default} branch, where only
     * {@code substring(0, 1)} is upper-cased and the remainder is appended verbatim.
     */
    static Stream<Arguments> multipleCharactersProvider() {
        return Stream.of(// lower-case start gets capitalised
        Arguments.of("hello world", "Hello world"), // already capitalised -> unchanged
        Arguments.of("Hello world", "Hello world"), // tail casing is preserved exactly
        Arguments.of("hELLO wORLD", "HELLO wORLD"), // minimal default-branch length (2)
        Arguments.of("ab", "Ab"), // leading '_' cannot be capitalised
        Arguments.of("_privateField", "_privateField"), // leading digit cannot be capitalised
        Arguments.of("1st place", "1st place"), // non-ASCII lower-case start ('äther')
        Arguments.of("\u00E4ther", "\u00C4ther"));
    }

    /**
     * Provides Unicode edge cases. All of them are asserted under {@link Locale#ROOT} so that the
     * expectations are deterministic on every machine (see the locale group for the locale
     * dependent variants).
     */
    static Stream<Arguments> unicodeProvider() {
        return Stream.of(// case 1 branch with a non-ASCII lower-case letter
        Arguments.of("\u00F6", "\u00D6"), // case 1 branch where toUpperCase() expands one character into two ('\u00DF' -> "SS")
        Arguments.of("\u00DF", "SS"), // default branch: only the first code unit is converted, the tail stays verbatim
        Arguments.of("stra\u00DFe", "Stra\u00DFe"), // Greek final sigma is mapped to its capital form by toUpperCase()
        Arguments.of("\u03C2", "\u03A3"), // default branch with the Turkish dotless 'ı' as first character (ROOT locale)
        Arguments.of("\u0131stanbul", "Istanbul"), // surrogate pair safety: splitting at index 0 rebuilds the original string
        Arguments.of("\uD83D\uDE00ello", "\uD83D\uDE00ello"), // decomposed grapheme: base letter is capitalised, combining mark is preserved
        Arguments.of("e\u0301lan", "E\u0301lan"));
    }

    /**
     * Provides structurally unusual (malformed UTF-16, control characters, leading blanks).
     */
    static Stream<Arguments> unusualStructureProvider() {
        return Stream.of(// unpaired low surrogate behind a normal letter
        Arguments.of("a\uDCA9", "A\uDCA9"), // a whole string consisting of exactly one surrogate pair (length == 2)
        Arguments.of("\uD83D\uDE00", "\uD83D\uDE00"), // embedded NUL character behaves like any other code unit
        Arguments.of("a\u0000bc", "A\u0000bc"), // leading BEL control character has no upper-case form
        Arguments.of("\u0007ello", "\u0007ello"), // leading standalone combining mark is neither changed nor reordered
        Arguments.of("\u0301llo", "\u0301llo"), // a leading blank blocks capitalisation and is never trimmed
        Arguments.of(" hello", " hello"));
    }

    /**
     * Builds a String consisting of {@code times} copies of {@code c}.
     */
    private static String repeat(final char c, final int times) {
        final char[] payload = new char[times];
        Arrays.fill(payload, c);
        return new String(payload);
    }

    /**
     * Provides inputs whose case conversion changes the number of characters.
     */
    static Stream<Arguments> expansionProvider() {
        return Stream.of(// minimal length-2 default branch where the first character expands
        Arguments.of("\u00DFx", "SSx"), // case 1 branch with a Unicode title-case digraph (U+01C5 -> U+01C4)
        Arguments.of("\u01C5", "\u01C4"), // case 1 branch with the small three-letter digraph (U+01C6 -> U+01C4)
        Arguments.of("\u01C6", "\u01C4"), // case 1 branch with an already capitalised dotted 'I' (idempotency)
        Arguments.of("\u0130", "\u0130"), // default branch with repeated expanding characters: exactly ONE expansion occurs
        Arguments.of("\u00DF\u00DF\u00DF\u00DF", "SS\u00DF\u00DF\u00DF"));
    }

    /**
     * Provides the locale dependent scenarios. {@link String#toUpperCase()} without a locale
     * argument uses the JVM default locale, which is a behavioural risk of the current
     * implementation.
     */
    static Stream<Arguments> localeSensitiveProvider() {
        final var turkish = Locale.forLanguageTag("tr-TR");
        return Stream.of(// case 1 branch under the Turkish locale: 'i' becomes the dotted capital 'İ'
        Arguments.of(turkish, "i", "\u0130"), // default branch under the Turkish locale: dotless 'ı' becomes 'İ'
        Arguments.of(turkish, "\u0131stanbul", "\u0130stanbul"), // explicit ROOT locale pins the result to the plain 'I'
        Arguments.of(Locale.ROOT, "i", "I"));
    }

    @Test
    @DisplayName("toFirstUpper returns an empty string for an empty input")
    void testToFirstUpperEmpty() {
        // given
        final var input = EMPTY;
        // when
        final var actual = StringUtilities.toFirstUpper(input);
        // then
        assertEquals(EMPTY_EXPECTED, actual);
        assertTrue(actual.isEmpty());
    }

    @Test
    @DisplayName("toFirstUpper uppercases a single character")
    void testToFirstUpperSingleCharacter() {
        // given / when / then
        assertEquals(SINGLE_LOWER_EXPECTED, StringUtilities.toFirstUpper(SINGLE_LOWER));
        assertEquals(SINGLE_UPPER_EXPECTED, StringUtilities.toFirstUpper(SINGLE_UPPER));
    }

    @Test
    @DisplayName("toFirstUpper uppercases only the first character of a longer input")
    void testToFirstUpperMultipleCharacters() {
        // given
        final var lowerCaseInput = MULTI_LOWER;
        final var mixedCaseInput = MULTI_MIXED;
        // when
        final var upperFirstOfLower = StringUtilities.toFirstUpper(lowerCaseInput);
        final var unchangedMixed = StringUtilities.toFirstUpper(mixedCaseInput);
        // then
        assertEquals(MULTI_LOWER_EXPECTED, upperFirstOfLower);
        assertEquals(MULTI_MIXED_EXPECTED, unchangedMixed);
    }

    @Test
    @DisplayName("toFirstUpper rejects a null input")
    void testToFirstUpperNull() {
        // given
        final String input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StringUtilities.toFirstUpper(input));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" -> \"{1}\"")
    @MethodSource("emptyStringProvider")
    @DisplayName("toFirstUpper handles the empty string (switch case 0) and whitespace-only strings")
    void testEmptyStringHandling(final String input, final String expected) {
        // when - no exception may be thrown for any of these inputs
        final var actual = assertDoesNotThrow(() -> StringUtilities.toFirstUpper(input));
        // then
        assertEquals(expected, actual);
        if (input.isEmpty()) {
            assertTrue(actual.isEmpty(), "an empty input must produce an empty result");
        }
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" -> \"{1}\"")
    @MethodSource("singleCharacterProvider")
    @DisplayName("toFirstUpper upper-cases (or keeps) a single character via switch case 1")
    void testSingleCharacterHandling(final String input, final String expected) {
        // when
        final var actual = assertDoesNotThrow(() -> StringUtilities.toFirstUpper(input));
        // then - the single-character branch delegates the whole string to toUpperCase()
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" -> \"{1}\"")
    @MethodSource("multipleCharactersProvider")
    @DisplayName("toFirstUpper upper-cases only the first character of longer inputs (default branch)")
    void testMultipleCharactersHandling(final String input, final String expected) {
        // when
        final var actual = assertDoesNotThrow(() -> StringUtilities.toFirstUpper(input));
        // then
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("toFirstUpper throws a NullPointerException for a null argument (no null check)")
    void testNullInputHandling() {
        // given
        final String input = null;
        // when / then - the method evaluates input.length() without any guard clause
        final var exception = assertThrows(NullPointerException.class, () -> StringUtilities.toFirstUpper(input));
        // the failure originates from the length evaluation, not from substring/toUpperCase
        assertEquals(NullPointerException.class, exception.getClass());
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" -> \"{1}\"")
    @MethodSource("unicodeProvider")
    @DisplayName("toFirstUpper handles Unicode / non-ASCII inputs deterministically under Locale.ROOT")
    void testUnicodeEdgeCases(final String input, final String expected) {
        // given - pin the JVM default locale so the assertions are machine independent
        final var originalLocale = Locale.getDefault();
        // when / then
        try {
            Locale.setDefault(Locale.ROOT);
            final var actual = assertDoesNotThrow(() -> StringUtilities.toFirstUpper(input));
            assertEquals(expected, actual);
        } finally {
            Locale.setDefault(originalLocale);
        }
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" -> \"{1}\"")
    @MethodSource("unusualStructureProvider")
    @DisplayName("toFirstUpper tolerates malformed UTF-16, control characters and leading blanks")
    void testUnusualStructuralInputs(final String input, final String expected) {
        // when - substring()/toUpperCase() must tolerate these inputs without throwing
        final var actual = assertDoesNotThrow(() -> StringUtilities.toFirstUpper(input));
        // then
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("toFirstUpper scales linearly and stays exception free for very large inputs")
    void testVeryLargeInput() {
        // given - a String of 1,000,000 repetitions of 'x'
        final var input = repeat('x', LARGE_INPUT_LENGTH);
        assertEquals(LARGE_INPUT_LENGTH, input.length());
        // when - the two substring() calls plus concatenation must not blow up
        final var actual = assertDoesNotThrow(() -> StringUtilities.toFirstUpper(input));
        // then - only the very first character differs, the length is preserved
        assertEquals(LARGE_INPUT_LENGTH, actual.length());
        assertEquals('X', actual.charAt(0));
        assertEquals(input.substring(1), actual.substring(1));
        // and the operation is idempotent for this input
        assertEquals(actual, StringUtilities.toFirstUpper(actual));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" -> \"{1}\"")
    @MethodSource("expansionProvider")
    @DisplayName("toFirstUpper relies on toUpperCase() semantics even when the length changes")
    void testCaseConversionExpansion(final String input, final String expected) {
        // when
        final var actual = assertDoesNotThrow(() -> StringUtilities.toFirstUpper(input));
        // then - the method performs no length assumption whatsoever
        assertEquals(expected, actual);
        assertEquals(expected.length(), actual.length());
    }

    @ParameterizedTest(name = "[{index}] locale={0}, \"{1}\" -> \"{2}\"")
    @MethodSource("localeSensitiveProvider")
    @DisplayName("toFirstUpper inherits the JVM default locale of String.toUpperCase()")
    void testLocaleSensitivity(final Locale locale, final String input, final String expected) {
        // given - remember and temporarily replace the machine default locale
        final var originalLocale = Locale.getDefault();
        try {
            Locale.setDefault(locale);
            // when - no exception is raised, the conversion simply follows the active locale
            final var actual = assertDoesNotThrow(() -> StringUtilities.toFirstUpper(input));
            // then
            assertEquals(expected, actual);
        } finally {
            // always restore, so that no other test is influenced by this scenario
            Locale.setDefault(originalLocale);
        }
    }
}
