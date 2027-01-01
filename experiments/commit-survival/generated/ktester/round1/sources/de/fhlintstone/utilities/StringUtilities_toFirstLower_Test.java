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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
// Add other imports if necessary
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringUtilities_toFirstLower_Test {

    // given: the values used as input for the focal method
    private static final String EMPTY_STRING = "";

    private static final String SINGLE_LOWER_CASE = "a";

    private static final String SINGLE_UPPER_CASE = "Z";

    private static final String MULTI_LOWER_CASE = "abc";

    private static final String MIXED_CASE = "ZyZzyx";

    /**
     * Minimal helper so that the assertions above read naturally without
     * pulling in additional assertion libraries.
     */
    private static <T> T assertThat(T actual) {
        return actual;
    }

    private static Stream<Arguments> singleCharacterArguments() {
        return Stream.of(// upper case letter
        arguments("A", "a"), // upper case letter
        arguments(SINGLE_UPPER_CASE, "z"), // already lower case -> unchanged
        arguments("b", "b"), // already lower case -> unchanged
        arguments(SINGLE_LOWER_CASE, "a"), // digit -> unchanged
        arguments("7", "7"));
    }

    private static Stream<Arguments> multipleCharacterArguments() {
        return Stream.of(// typical camel case identifier: first letter is lower-cased
        arguments("Hello", "hello"), // only the first character is affected, the remainder is kept exactly
        arguments("hELLO wORLD", "hELLO wORLD"), // already lower-cased first character -> idempotent
        arguments("hello", "hello"), // leading digit: toLowerCase() leaves it untouched
        arguments("1stPlace", "1stPlace"), // leading special character: unaffected
        arguments("_Value", "_Value"), // all upper case characters: only index 0 is converted
        arguments("ABC", "aBC"), // non-ASCII upper case first character (locale independent lower casing)
        arguments("\u00C4pple", "\u00E4pple"), // constants of the test framework
        arguments(MIXED_CASE, "zyZzyx"), arguments(MULTI_LOWER_CASE, "abc"));
    }

    private static Stream<Arguments> twoCharacterBoundaryArguments() {
        return Stream.of(// both characters end up lower case
        arguments("Ab", "ab"), // only the first character is changed
        arguments("AB", "aB"), // first character already lower case
        arguments("aB", "aB"), // whitespace only content
        arguments("  ", "  "));
    }

    private static Stream<Arguments> supplementaryCharacterArguments() {
        // U+1F600 GRINNING FACE (emoji) followed by "ello"
        final String emojiWord = new String(Character.toChars(0x1F600)) + "ello";
        // U+1D51B MATHEMATICAL FRAKTUR CAPITAL B followed by "c"
        final String frakturWord = new String(Character.toChars(0x1D51B)) + "c";
        return Stream.of(arguments(emojiWord, emojiWord), arguments(frakturWord, frakturWord));
    }

    @Test
    void testToFirstLower_emptyString() {
        // given
        final String input = EMPTY_STRING;
        // when
        final String result = StringUtilities.toFirstLower(input);
        // then
        assertNotNull(result, "an empty string must not be translated into null");
        assertTrue(result.isEmpty(), "the empty string branch must return an empty string");
        assertEquals("", result);
    }

    @Test
    void testToFirstLower_singleLowerCaseCharacter() {
        // given
        final String input = SINGLE_LOWER_CASE;
        // when
        final String result = StringUtilities.toFirstLower(input);
        // then
        assertEquals("a", result);
    }

    @Test
    void testToFirstLower_singleUpperCaseCharacter() {
        // given
        final String input = SINGLE_UPPER_CASE;
        // when
        final String result = StringUtilities.toFirstLower(input);
        // then
        assertEquals("z", result);
    }

    @Test
    void testToFirstLower_multipleLowerCaseCharacters() {
        // given
        final String input = MULTI_LOWER_CASE;
        // when
        final String result = StringUtilities.toFirstLower(input);
        // then
        assertEquals("abc", result);
    }

    @Test
    void testToFirstLower_mixedCase() {
        // given
        final String input = MIXED_CASE;
        // when
        final String result = StringUtilities.toFirstLower(input);
        // then
        assertEquals("zyZzyx", result);
    }

    /**
     * Covers the {@code case 1 :} branch: the complete input is returned via
     * {@code input.toLowerCase()}.
     *
     * <ul>
     *     <li>"A"  -> "a" (upper case letter is converted)</li>
     *     <li>"Z"  -> "z" (second upper case letter is converted)</li>
     *     <li>"b"  -> "b" (already lower case, result stays identical)</li>
     *     <li>"a"  -> "a" (already lower case, result stays identical)</li>
     *     <li>"7"  -> "7" (non-alphabetic character is untouched by toLowerCase())</li>
     * </ul>
     */
    @ParameterizedTest(name = "toFirstLower(\"{0}\") == \"{1}\"")
    @MethodSource("singleCharacterArguments")
    void testToFirstLower_singleCharacter(final String input, final String expected) {
        // when
        final String result = StringUtilities.toFirstLower(input);
        // then
        assertEquals(expected, result);
        assertEquals(input.length(), result.length(), "the length must not change");
    }

    /**
     * Covers the {@code default :} branch: only the first character is lower-cased
     * ({@code input.substring(0, 1).toLowerCase()}), everything behind the first
     * character is appended verbatim ({@code input.substring(1)}).
     */
    @ParameterizedTest(name = "toFirstLower(\"{0}\") == \"{1}\"")
    @MethodSource("multipleCharacterArguments")
    void testToFirstLower_multipleCharacters(final String input, final String expected) {
        // when
        final String result = StringUtilities.toFirstLower(input);
        // then
        assertEquals(expected, result);
        assertEquals(input.length(), result.length(), "the length must not change");
    }

    /**
     * Verifies the actual (undocumented) behaviour for a {@code null} argument: because
     * {@code input.length()} is invoked directly on the reference, a
     * {@link NullPointerException} is raised - no defensive null check exists.
     */
    @Test
    void testToFirstLower_nullInputThrowsNullPointerException() {
        // given / when / then
        assertThrows(NullPointerException.class, () -> StringUtilities.toFirstLower(null), "calling length() on a null reference must raise a NullPointerException");
    }

    /**
     * Boundary test directly above the {@code case 1 :} branch: a string of length 2 is
     * the shortest input reaching the {@code default :} branch. It verifies that only
     * index 0 is transformed while index 1 is copied verbatim.
     *
     * <ul>
     *     <li>"Ab" -> "ab"</li>
     *     <li>"AB" -> "aB" (index 1 is NOT lower-cased)</li>
     *     <li>"aB" -> "aB" (idempotent for this shape)</li>
     *     <li>"  " -> "  " (whitespace is neither trimmed nor altered)</li>
     * </ul>
     */
    @ParameterizedTest(name = "toFirstLower(\"{0}\") == \"{1}\"")
    @MethodSource("twoCharacterBoundaryArguments")
    void testToFirstLower_twoCharacterBoundary(final String input, final String expected) {
        // when
        final String result = StringUtilities.toFirstLower(input);
        // then
        assertEquals(expected, result);
        assertEquals(2, result.length(), "a two character input must stay two characters long");
    }

    /**
     * The first UTF-16 code unit of a supplementary character (e.g. an emoji) is a lone
     * high surrogate. {@code input.substring(0, 1)} therefore splits the surrogate pair
     * and {@code toLowerCase()} cannot modify a surrogate. This test guarantees that the
     * default branch reassembles the string correctly via {@code input.substring(1)} -
     * i.e. no corruption and no {@code StringIndexOutOfBoundsException}.
     */
    @ParameterizedTest(name = "[{index}] surrogate pair first character stays unchanged")
    @MethodSource("supplementaryCharacterArguments")
    void testToFirstLower_supplementaryFirstCharacterIsPreserved(final String input, final String expected) {
        // sanity check of the fixture: the input really starts with a surrogate pair
        assertTrue(Character.isHighSurrogate(input.charAt(0)), "the test fixture must start with a high surrogate");
        assertEquals(2, input.codePointCount(0, 2), "the test fixture must start with a supplementary code point");
        // when
        final String result = assertDoesNotThrow(() -> StringUtilities.toFirstLower(input), "no index or surrogate related exception may be thrown");
        // then
        assertEquals(expected, result);
        assertEquals(input.length(), result.length(), "no character may be lost or added");
        assertEquals(input.codePointCount(0, input.length()), result.codePointCount(0, result.length()), "the number of code points must stay identical");
    }
}
