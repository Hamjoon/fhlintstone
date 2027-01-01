/*
 * Tests for {@link StringUtilities}.
 */
package de.fhlintstone.utilities;

import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive unit tests for {@link StringUtilities}:
 * <ul>
 *     <li>{@code toFirstUpper(String)}</li>
 *     <li>{@code toFirstLower(String)}</li>
 *     <li>{@code separatorToCamelCase(String, String)}</li>
 * </ul>
 */
public class StringUtilitiesTest {

    // ------------------------------------------------------------------
    // toFirstUpper
    // ------------------------------------------------------------------

    @Test
    public void toFirstUpperShouldReturnEmptyStringForEmptyInput() {
        assertEquals("", StringUtilities.toFirstUpper(""));
    }

    @Test
    public void toFirstUpperShouldConvertSingleLowerCaseCharacter() {
        assertEquals("A", StringUtilities.toFirstUpper("a"));
        assertEquals("Z", StringUtilities.toFirstUpper("z"));
    }

    @Test
    public void toFirstUpperShouldKeepSingleUpperCaseCharacterUnchanged() {
        assertEquals("B", StringUtilities.toFirstUpper("B"));
    }

    @Test
    public void toFirstUpperShouldLeaveNonLetterSingleCharactersUnchanged() {
        assertEquals("1", StringUtilities.toFirstUpper("1"));
        assertEquals("#", StringUtilities.toFirstUpper("#"));
        assertEquals(" ", StringUtilities.toFirstUpper(" "));
        assertEquals("\t", StringUtilities.toFirstUpper("\t"));
        assertEquals("-", StringUtilities.toFirstUpper("-"));
    }

    @Test
    public void toFirstUpperShouldConvertTwoCharacterWord() {
        assertEquals("Ab", StringUtilities.toFirstUpper("ab"));
        assertEquals("Ab", StringUtilities.toFirstUpper("aB"));
    }

    @Test
    public void toFirstUpperShouldConvertFirstLetterOfSentence() {
        assertEquals("Hello world", StringUtilities.toFirstUpper("hello world"));
        assertEquals("This is a test", StringUtilities.toFirstUpper("this is a test"));
    }

    @Test
    public void toFirstUpperShouldLeaveAlreadyUpperCasedFirstLetterUnchanged() {
        assertEquals("Hello world", StringUtilities.toFirstUpper("Hello world"));
        assertEquals("ABC", StringUtilities.toFirstUpper("ABC"));
    }

    @Test
    public void toFirstUpperShouldNotModifyTheRemainderOfTheString() {
        assertEquals("ABcDeF", StringUtilities.toFirstUpper("aBcDeF"));
        assertEquals("mYvariableNAME", StringUtilities.toFirstUpper("mYvariableNAME"));
        assertEquals("HelloWorld!", StringUtilities.toFirstUpper("helloWorld!"));
    }

    @Test
    public void toFirstUpperShouldLeaveLeadingWhitespaceUnchanged() {
        // a blank cannot be upper cased, so the string stays as it is
        assertEquals(" hello", StringUtilities.toFirstUpper(" hello"));
        assertEquals("  Hello", StringUtilities.toFirstUpper("  Hello"));
    }

    @Test
    public void toFirstUpperShouldHandleDigitsAsFirstCharacter() {
        assertEquals("1abc", StringUtilities.toFirstUpper("1abc"));
        assertEquals("2ndTime", StringUtilities.toFirstUpper("2ndTime"));
    }

    @Test
    public void toFirstUpperShouldHandleAccentedCharacterAsFirstCharacter() {
        assertEquals("Ärling", StringUtilities.toFirstUpper("ärling"));
    }

    @Test(expected = NullPointerException.class)
    public void toFirstUpperShouldThrowNullPointerExceptionForNullInput() {
        StringUtilities.toFirstUpper(null);
    }

    // ------------------------------------------------------------------
    // toFirstLower
    // ------------------------------------------------------------------

    @Test
    public void toFirstLowerShouldReturnEmptyStringForEmptyInput() {
        assertEquals("", StringUtilities.toFirstLower(""));
    }

    @Test
    public void toFirstLowerShouldConvertSingleUpperCaseCharacter() {
        assertEquals("a", StringUtilities.toFirstLower("A"));
        assertEquals("z", StringUtilities.toFirstLower("Z"));
    }

    @Test
    public void toFirstLowerShouldKeepSingleLowerCaseCharacterUnchanged() {
        assertEquals("b", StringUtilities.toFirstLower("b"));
    }

    @Test
    public void toFirstLowerShouldLeaveNonLetterSingleCharactersUnchanged() {
        assertEquals("7", StringUtilities.toFirstLower("7"));
        assertEquals("%", StringUtilities.toFirstLower("%"));
        assertEquals(" ", StringUtilities.toFirstLower(" "));
    }

    @Test
    public void toFirstLowerShouldConvertFirstLetterOfCamelCaseName() {
        assertEquals("helloWorld", StringUtilities.toFirstLower("HelloWorld"));
        assertEquals("my favouriteValue", StringUtilities.toFirstLower("My favouriteValue"));
    }

    @Test
    public void toFirstLowerShouldLeaveAlreadyLowerCasedFirstLetterUnchanged() {
        assertEquals("helloWorld", StringUtilities.toFirstLower("helloWorld"));
        assertEquals("abc", StringUtilities.toFirstLower("abc"));
    }

    @Test
    public void toFirstLowerShouldNotModifyTheRemainderOfTheString() {
        assertEquals("abCDeF", StringUtilities.toFirstLower("AbCDeF"));
        assertEquals("xMLParser", StringUtilities.toFirstLower("XMLParser"));
    }

    @Test
    public void toFirstLowerShouldLeaveLeadingWhitespaceUnchanged() {
        assertEquals(" Hello", StringUtilities.toFirstLower(" Hello"));
    }

    @Test
    public void toFirstLowerShouldHandleDigitsAsFirstCharacter() {
        assertEquals("1stClass", StringUtilities.toFirstLower("1stClass"));
    }

    @Test(expected = NullPointerException.class)
    public void toFirstLowerShouldThrowNullPointerExceptionForNullInput() {
        StringUtilities.toFirstLower(null);
    }

    // ------------------------------------------------------------------
    // toFirstUpper / toFirstLower round trips
    // ------------------------------------------------------------------

    @Test
    public void firstUpperFollowedByFirstLowerShouldRestoreOriginalCamelCase() {
        final var original = "helloWorld";
        assertEquals(original, StringUtilities.toFirstLower(StringUtilities.toFirstUpper(original)));
    }

    @Test
    public void firstLowerFollowedByFirstUpperShouldRestoreOriginalPascalCase() {
        final var original = "HelloWorld";
        assertEquals(original, StringUtilities.toFirstUpper(StringUtilities.toFirstLower(original)));
    }

    // ------------------------------------------------------------------
    // separatorToCamelCase
    // ------------------------------------------------------------------

    @Test
    public void separatorToCamelCaseShouldConvertSnakeCaseToLowerCamelCase() {
        assertEquals("stringWithSeparatedWords",
                StringUtilities.separatorToCamelCase("string_with_separated_words", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldConvertKebabCaseToCamelCase() {
        assertEquals("someVeryLongClassName",
                StringUtilities.separatorToCamelCase("some-very-long-class-name", "-"));
    }

    @Test
    public void separatorToCamelCaseShouldKeepSingleWordUnchanged() {
        assertEquals("word", StringUtilities.separatorToCamelCase("word", "_"));
        assertEquals("HelloWorld", StringUtilities.separatorToCamelCase("HelloWorld", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldReturnEmptyStringForEmptyInput() {
        assertEquals("", StringUtilities.separatorToCamelCase("", "_"));
        assertEquals("", StringUtilities.separatorToCamelCase("", "--"));
    }

    @Test
    public void separatorToCamelCaseShouldRemoveLeadingSeparator() {
        assertEquals("Leading", StringUtilities.separatorToCamelCase("_leading", "_"));
        assertEquals("Leading", StringUtilities.separatorToCamelCase("__leading", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldRemoveTrailingSeparator() {
        assertEquals("trailing", StringUtilities.separatorToCamelCase("trailing_", "_"));
        assertEquals("trailing", StringUtilities.separatorToCamelCase("trailing__", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldCollapseConsecutiveSeparators() {
        assertEquals("aB", StringUtilities.separatorToCamelCase("a__b", "_"));
        assertEquals("aB", StringUtilities.separatorToCamelCase("a___b", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldSupportMultiCharacterSeparators() {
        assertEquals("someOtherWords",
                StringUtilities.separatorToCamelCase("some--other--words", "--"));
        assertEquals("oneTwoThree",
                StringUtilities.separatorToCamelCase("one::two::three", "::"));
    }

    @Test
    public void separatorToCamelCaseShouldTreatSeparatorLiterallyAndNotAsRegex() {
        assertEquals("myVarName", StringUtilities.separatorToCamelCase("my.var.name", "."));
        assertEquals("aBc", StringUtilities.separatorToCamelCase("a*b*c", "*"));
        assertEquals("aBc", StringUtilities.separatorToCamelCase("a$b$c", "$"));
        assertEquals("aBc", StringUtilities.separatorToCamelCase("a(b)c", "("));
    }

    @Test
    public void separatorToCamelCaseShouldSupportTabAndSpaceSeparators() {
        assertEquals("firstSecond", StringUtilities.separatorToCamelCase("first\tsecond", "\t"));
        assertEquals("firstSecondThird", StringUtilities.separatorToCamelCase("first second third", " "));
    }

    @Test
    public void separatorToCamelCaseShouldHandleDigitsAfterSeparator() {
        assertEquals("value1Value2",
                StringUtilities.separatorToCamelCase("value_1_value_2", "_"));
    }

    @Test
    public void separatorToCamelCaseShouldReturnEmptyStringIfInputConsistsOnlyOfSeparators() {
        assertEquals("", StringUtilities.separatorToCamelCase("___", "_"));
        assertEquals("", StringUtilities.separatorToCamelCase("_", "_"));
        assertEquals("", StringUtilities.separatorToCamelCase("--", "--"));
    }

    @Test
    public void separatorToCamelCaseShouldBeIdempotent() {
        final var once = StringUtilities.separatorToCamelCase("string_with_separated_words", "_");
        final var twice = StringUtilities.separatorToCamelCase(once, "_");
        assertEquals(once, twice);
    }

    @Test
    public void separatorToCamelCaseShouldNotRemoveAnyOtherCharacters() {
        assertThat(StringUtilities.separatorToCamelCase("a_1-b_c.d", "_"),
                Matchers.is("a1-bC.d"));
    }

    @Test
    public void separatorToCamelCaseShouldThrowIllegalArgumentExceptionForNullOrEmptySeparator() {
        try {
            StringUtilities.separatorToCamelCase("string_with_words", null);
            fail("Expected IllegalArgumentException for a null separator");
        } catch (IllegalArgumentException e) {
            assertEquals("Separator must be specified", e.getMessage());
        }

        try {
            StringUtilities.separatorToCamelCase("string_with_words", "");
            fail("Expected IllegalArgumentException for an empty separator");
        } catch (IllegalArgumentException e) {
            assertEquals("Separator must be specified", e.getMessage());
        }
    }

    @Test
    public void separatorToCamelCaseShouldValidateSeparatorBeforeTouchingTheInput() {
        // even an empty input must fail because the separator is missing
        try {
            StringUtilities.separatorToCamelCase("", "");
            fail("Expected IllegalArgumentException for an empty separator");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.is("Separator must be specified"));
        }
    }

    @Test(expected = NullPointerException.class)
    public void separatorToCamelCaseShouldThrowNullPointerExceptionForNullInput() {
        StringUtilities.separatorToCamelCase(null, "_");
    }
}
