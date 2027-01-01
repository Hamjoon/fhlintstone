/*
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
 */
package de.fhlintstone.utilities;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 tests for {@link StringUtilities}.
 *
 * <p>Covers, for each public static method:</p>
 * <ul>
 *   <li>the documented happy path,</li>
 *   <li>all internal branches (length 0 / length 1 / default, separator found / not found,
 *       separator at position 0, empty remainder, consecutive separators,
 *       multi-character separators),</li>
 *   <li>error handling ({@code IllegalArgumentException} for a missing separator,
 *       {@code NullPointerException} for a {@code null} input).</li>
 * </ul>
 *
 * <p>All fixtures deliberately avoid locale-sensitive characters, because
 * {@code String#toUpperCase()} / {@code String#toLowerCase()} resolve against the
 * default locale.</p>
 */
public class StringUtilitiesTest {

    private static final String SEPARATOR_MESSAGE = "Separator must be specified";

    // ==================================================================
    // toFirstUpper(String)
    // ==================================================================

    @Test
    public void toFirstUpperShouldUpperCaseTheFirstLetter() {
        assertEquals("Hello", StringUtilities.toFirstUpper("hello"));
    }

    @Test
    public void toFirstUpperShouldChangeOnlyTheFirstCharacter() {
        assertEquals("HELLO world", StringUtilities.toFirstUpper("hELLO world"));
        assertEquals("Hello World", StringUtilities.toFirstUpper("Hello World"));
    }

    @Test
    public void toFirstUpperShouldReturnAlreadyCapitalisedStringUnchanged() {
        assertEquals("Hello", StringUtilities.toFirstUpper("Hello"));
    }

    @Test
    public void toFirstUpperShouldReturnEmptyStringForEmptyInput() {
        assertEquals("", StringUtilities.toFirstUpper(""));
    }

    @Test
    public void toFirstUpperShouldUpperCaseASingleLowerCaseCharacter() {
        assertEquals("A", StringUtilities.toFirstUpper("a"));
    }

    @Test
    public void toFirstUpperShouldKeepASingleUpperCaseCharacter() {
        assertEquals("A", StringUtilities.toFirstUpper("A"));
    }

    @Test
    public void toFirstUpperShouldLeaveNonCasedFirstCharacterUnchanged() {
        assertEquals("1st value", StringUtilities.toFirstUpper("1st value"));
        assertEquals("-value", StringUtilities.toFirstUpper("-value"));
        assertEquals(" hello", StringUtilities.toFirstUpper(" hello"));
        assertEquals("_value", StringUtilities.toFirstUpper("_value"));
    }

    @Test
    public void toFirstUpperShouldHandleAccentedCharacter() {
        assertEquals("\u00c4rger", StringUtilities.toFirstUpper("\u00e4rger"));
    }

    @Test
    public void toFirstUpperShouldThrowNullPointerExceptionForNullInput() {
        try {
            StringUtilities.toFirstUpper(null);
            fail("Expected a NullPointerException for a null input");
        } catch (NullPointerException e) {
            // expected: input.length() dereferences null
        }
    }

    // ==================================================================
    // toFirstLower(String)
    // ==================================================================

    @Test
    public void toFirstLowerShouldLowerCaseTheFirstLetter() {
        assertEquals("hello", StringUtilities.toFirstLower("Hello"));
    }

    @Test
    public void toFirstLowerShouldChangeOnlyTheFirstCharacter() {
        assertEquals("hELLO WORLD", StringUtilities.toFirstLower("hELLO WORLD"));
        assertEquals("Hello World", StringUtilities.toFirstLower("Hello World"));
    }

    @Test
    public void toFirstLowerShouldReturnAlreadyLowerCasedStringUnchanged() {
        assertEquals("hello", StringUtilities.toFirstLower("hello"));
    }

    @Test
    public void toFirstLowerShouldReturnEmptyStringForEmptyInput() {
        assertEquals("", StringUtilities.toFirstLower(""));
    }

    @Test
    public void toFirstLowerShouldLowerCaseASingleUpperCaseCharacter() {
        assertEquals("a", StringUtilities.toFirstLower("A"));
    }

    @Test
    public void toFirstLowerShouldKeepASingleLowerCaseCharacter() {
        assertEquals("a", StringUtilities.toFirstLower("a"));
    }

    @Test
    public void toFirstLowerShouldLeaveNonCasedFirstCharacterUnchanged() {
        assertEquals("1st value", StringUtilities.toFirstLower("1st value"));
        assertEquals("-value", StringUtilities.toFirstLower("-value"));
        assertEquals(" hello", StringUtilities.toFirstLower(" hello"));
    }

    @Test
    public void toFirstLowerShouldHandleAccentedCharacter() {
        assertEquals("\u00e4rger", StringUtilities.toFirstLower("\u00c4rger"));
    }

    @Test
    public void toFirstLowerShouldThrowNullPointerExceptionForNullInput() {
        try {
            StringUtilities.toFirstLower(null);
            fail("Expected a NullPointerException for a null input");
        } catch (NullPointerException e) {
            // expected: input.length() dereferences null
        }
    }

    // ==================================================================
    // separatorToCamelCase(String, String)
    // ==================================================================

    @Test
    public void separatorToCamelCaseShouldConvertSnakeCaseToCamelCase() {
        assertEquals("stringWithSeparatedWords",
                StringUtilities.separatorToCamelCase("string_with_separated_words", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldConvertSeveralWords() {
        assertEquals("myFieldNumber2",
                StringUtilities.separatorToCamelCase("my_field_number_2", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldRemoveWhitespaceAsWell() {
        assertEquals("helloWorld",
                StringUtilities.separatorToCamelCase("hello world", " "));
    }

    @Test
    public void separatorToCamelCaseShouldReturnInputUnchangedWithoutSeparator() {
        assertEquals("stringWithSeparatedWords",
                StringUtilities.separatorToCamelCase("stringWithSeparatedWords", "_"));
        assertEquals("", StringUtilities.separatorToCamelCase("", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldHandleSeparatorAtStart() {
        assertEquals("fooBar", StringUtilities.separatorToCamelCase("_foo_bar", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldHandleSeparatorAtEnd() {
        assertEquals("foo", StringUtilities.separatorToCamelCase("foo_", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldHandleLeadingAndTrailingSeparators() {
        assertEquals("foo", StringUtilities.separatorToCamelCase("_foo_", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldCollapseMultipleTrailingSeparators() {
        assertEquals("foo", StringUtilities.separatorToCamelCase("foo___", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldHandleConsecutiveSeparators() {
        assertEquals("fooBar", StringUtilities.separatorToCamelCase("foo__bar", "_"));
        assertEquals("fooBar", StringUtilities.separatorToCamelCase("__foo__bar__", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldSupportMultiCharacterSeparator() {
        assertEquals("snakeCase", StringUtilities.separatorToCamelCase("snake__case", "__"));
        assertEquals("twoWords", StringUtilities.separatorToCamelCase("two----words", "--"));
    }

    @Test
    public void separatorToCamelCaseShouldHandleOverlappingRepeatingSeparator() {
        assertEquals("A", StringUtilities.separatorToCamelCase("aaa", "aa"));
    }

    @Test
    public void separatorToCamelCaseShouldReturnEmptyStringIfInputEqualsSeparator() {
        assertEquals("", StringUtilities.separatorToCamelCase("_", "_"));
        assertEquals("", StringUtilities.separatorToCamelCase("__", "__"));
    }

    @Test
    public void separatorToCamelCaseShouldNotLeaveAnySeparatorBehind() {
        final String result = StringUtilities.separatorToCamelCase("a_long_field_name_here", "_");
        assertEquals("aLongFieldNameHere", result);
        assertFalse("result must not contain the separator", result.contains("_"));
    }

    @Test
    public void separatorToCamelCaseShouldBeIdempotent() {
        final String once = StringUtilities.separatorToCamelCase("some_other_value", "_");
        final String twice = StringUtilities.separatorToCamelCase(once, "_");
        assertEquals("someOtherValue", once);
        assertEquals(once, twice);
    }

    @Test
    public void separatorToCamelCaseShouldRejectNullSeparator() {
        try {
            StringUtilities.separatorToCamelCase("foo_bar", null);
            fail("Expected an IllegalArgumentException for a null separator");
        } catch (IllegalArgumentException e) {
            assertEquals(SEPARATOR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void separatorToCamelCaseShouldRejectEmptySeparator() {
        try {
            StringUtilities.separatorToCamelCase("foo_bar", "");
            fail("Expected an IllegalArgumentException for an empty separator");
        } catch (IllegalArgumentException e) {
            assertEquals(SEPARATOR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void separatorToCamelCaseShouldRejectNullSeparatorEvenForEmptyInput() {
        try {
            StringUtilities.separatorToCamelCase("", null);
            fail("Expected an IllegalArgumentException for a null separator");
        } catch (IllegalArgumentException e) {
            assertEquals(SEPARATOR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void separatorToCamelCaseShouldValidateSeparatorBeforeDereferencingInput() {
        try {
            StringUtilities.separatorToCamelCase(null, "");
            fail("Expected an IllegalArgumentException for an empty separator");
        } catch (IllegalArgumentException e) {
            assertEquals(SEPARATOR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void separatorToCamelCaseShouldThrowNullPointerExceptionForNullInput() {
        try {
            StringUtilities.separatorToCamelCase(null, "_");
            fail("Expected a NullPointerException for a null input");
        } catch (NullPointerException e) {
            // expected: temp.indexOf(separator) dereferences null
        }
    }
}
