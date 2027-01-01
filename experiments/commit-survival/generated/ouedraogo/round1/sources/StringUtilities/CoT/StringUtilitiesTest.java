package de.fhlintstone.utilities;

import de.fhlintstone.utilities.StringUtilities;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit 4 test suite for {@link StringUtilities}.
 *
 * <p>{@code StringUtilities} is a final utility class with a private constructor, therefore all
 * operations under test are static, stateless and need neither fixtures nor mocks.</p>
 */
public class StringUtilitiesTest {

    /** The exact message used by the implementation for an invalid separator. */
    private static final String INVALID_SEPARATOR_MESSAGE = "Separator must be specified";

    // ======================================================================
    // toFirstUpper(String) - basic functionality
    // ======================================================================

    @Test
    public void toFirstUpper_withLowerCaseWord_upperCasesFirstLetterOnly() {
        assertEquals("Hello", StringUtilities.toFirstUpper("hello"));
    }

    @Test
    public void toFirstUpper_withAlreadyUpperCaseFirstLetter_returnsUnchangedInput() {
        assertEquals("Hello", StringUtilities.toFirstUpper("Hello"));
    }

    @Test
    public void toFirstUpper_withAllUpperCaseInput_returnsUnchangedInput() {
        assertEquals("HELLO", StringUtilities.toFirstUpper("HELLO"));
    }

    @Test
    public void toFirstUpper_changesOnlyTheFirstCharacter() {
        assertEquals("HELLO wORLD", StringUtilities.toFirstUpper("hELLO wORLD"));
    }

    @Test
    public void toFirstUpper_withSingleLowerCaseCharacter_returnsUpperCase() {
        assertEquals("A", StringUtilities.toFirstUpper("a"));
    }

    @Test
    public void toFirstUpper_withSingleUpperCaseCharacter_returnsSameCharacter() {
        assertEquals("A", StringUtilities.toFirstUpper("A"));
    }

    @Test
    public void toFirstUpper_withEmptyString_returnsEmptyString() {
        assertEquals("", StringUtilities.toFirstUpper(""));
        assertThat(StringUtilities.toFirstUpper(""), is(""));
    }

    @Test
    public void toFirstUpper_isIdempotent() {
        final String once = StringUtilities.toFirstUpper("some text");
        assertEquals("Some text", once);
        assertEquals(once, StringUtilities.toFirstUpper(once));
    }

    // ======================================================================
    // toFirstLower(String) - basic functionality
    // ======================================================================

    @Test
    public void toFirstLower_withUpperCaseWord_lowerCasesFirstLetterOnly() {
        assertEquals("hello", StringUtilities.toFirstLower("Hello"));
    }

    @Test
    public void toFirstLower_withAlreadyLowerCaseFirstLetter_returnsUnchangedInput() {
        assertEquals("hello", StringUtilities.toFirstLower("hello"));
    }

    @Test
    public void toFirstLower_withAllUpperCaseInput_lowerCasesOnlyFirstLetter() {
        assertEquals("hELLO", StringUtilities.toFirstLower("HELLO"));
    }

    @Test
    public void toFirstLower_changesOnlyTheFirstCharacter() {
        assertEquals("hELLO wORLD", StringUtilities.toFirstLower("HELLO wORLD"));
    }

    @Test
    public void toFirstLower_withSingleUpperCaseCharacter_returnsLowerCase() {
        assertEquals("a", StringUtilities.toFirstLower("A"));
    }

    @Test
    public void toFirstLower_withSingleLowerCaseCharacter_returnsSameCharacter() {
        assertEquals("a", StringUtilities.toFirstLower("a"));
    }

    @Test
    public void toFirstLower_withEmptyString_returnsEmptyString() {
        assertEquals("", StringUtilities.toFirstLower(""));
        assertThat(StringUtilities.toFirstLower(""), is(""));
    }

    @Test
    public void toFirstLower_isIdempotent() {
        final String once = StringUtilities.toFirstLower("SOME Text");
        assertEquals("sOME Text", once);
        assertEquals(once, StringUtilities.toFirstLower(once));
    }

    // ======================================================================
    // separatorToCamelCase(String, String) - basic functionality
    // ======================================================================

    @Test
    public void separatorToCamelCase_withTwoWords_convertsToCamelCase() {
        assertEquals("someString", StringUtilities.separatorToCamelCase("some_string", "_"));
    }

    @Test
    public void separatorToCamelCase_withMultipleWords_convertsAllSeparators() {
        assertEquals("someOtherString", StringUtilities.separatorToCamelCase("some_other_string", "_"));
    }

    @Test
    public void separatorToCamelCase_withoutSeparator_returnsInputUnchanged() {
        assertEquals("somestring", StringUtilities.separatorToCamelCase("somestring", "_"));
    }

    @Test
    public void separatorToCamelCase_withAlreadyCamelCasedInput_returnsInputUnchanged() {
        assertEquals("someString", StringUtilities.separatorToCamelCase("someString", "_"));
    }

    @Test
    public void separatorToCamelCase_withSingleWord_returnsInputUnchanged() {
        assertEquals("word", StringUtilities.separatorToCamelCase("word", "_"));
    }

    @Test
    public void separatorToCamelCase_resultNeverContainsTheSeparator() {
        final String result = StringUtilities.separatorToCamelCase("a_first_second_third", "_");
        assertThat(result, notNullValue());
        assertFalse("Result must not contain the separator: " + result, result.contains("_"));
        assertEquals("aFirstSecondThird", result);
    }

    // ======================================================================
    // Edge cases: toFirstUpper / toFirstLower
    // ======================================================================

    @Test
    public void toFirstUpper_withFirstCharacterBeingADigit_returnsInputUnchanged() {
        assertEquals("1abc", StringUtilities.toFirstUpper("1abc"));
        assertEquals("1abc", StringUtilities.toFirstLower("1abc"));
    }

    @Test
    public void toFirstUpper_withFirstCharacterBeingPunctuation_returnsInputUnchanged() {
        assertEquals("!hello", StringUtilities.toFirstUpper("!hello"));
        assertEquals("_hello", StringUtilities.toFirstUpper("_hello"));
        assertEquals(" hello", StringUtilities.toFirstUpper(" hello"));
    }

    @Test
    public void toFirstLower_withFirstCharacterBeingSymbol_returnsInputUnchanged() {
        assertEquals("%ABC", StringUtilities.toFirstLower("%ABC"));
    }

    @Test
    public void toFirstUpper_withOnlySeparators_returnsInputUnchanged() {
        assertEquals("___", StringUtilities.toFirstUpper("___"));
        assertEquals("---", StringUtilities.toFirstLower("---"));
    }

    @Test
    public void toFirstUpper_withAccentedCharacter_mapsFirstCharacter() {
        assertEquals("Éclair", StringUtilities.toFirstUpper("éclair"));
    }

    @Test
    public void toFirstLower_withAccentedCharacter_mapsFirstCharacter() {
        assertEquals("éclair", StringUtilities.toFirstLower("Éclair"));
    }

    @Test
    public void toFirstUpper_withLongInput_processesWholeString() {
        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("abc");
        }
        final String expected = "Abc" + sb.substring(3);
        assertEquals(expected, StringUtilities.toFirstUpper(sb.toString()));
        assertEquals(expected.toLowerCase(), StringUtilities.toFirstLower(expected));
    }

    @Test
    public void toFirstUpper_withNullInput_throwsNullPointerException() {
        try {
            StringUtilities.toFirstUpper(null);
            fail("Expected a NullPointerException for a null input.");
        } catch (NullPointerException expected) {
            // expected: the implementation reads input.length()
        }
    }

    @Test
    public void toFirstLower_withNullInput_throwsNullPointerException() {
        try {
            StringUtilities.toFirstLower(null);
            fail("Expected a NullPointerException for a null input.");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test(expected = NullPointerException.class)
    public void toFirstUpper_withNullInput_shortForm_expectsNpe() {
        StringUtilities.toFirstUpper(null);
    }

    @Test(expected = NullPointerException.class)
    public void toFirstLower_withNullInput_shortForm_expectsNpe() {
        StringUtilities.toFirstLower(null);
    }

    // ======================================================================
    // Edge cases: separatorToCamelCase - separators at boundaries
    // ======================================================================

    @Test
    public void separatorToCamelCase_withLeadingSeparator_upperCasesFirstWord() {
        assertEquals("Leading", StringUtilities.separatorToCamelCase("_leading", "_"));
    }

    @Test
    public void separatorToCamelCase_withSeveralLeadingSeparators_upperCasesFirstWord() {
        assertEquals("Leading", StringUtilities.separatorToCamelCase("__leading", "_"));
    }

    @Test
    public void separatorToCamelCase_withTrailingSeparator_dropsTrailingSeparator() {
        assertEquals("trailing", StringUtilities.separatorToCamelCase("trailing_", "_"));
    }

    @Test
    public void separatorToCamelCase_withLeadingAndTrailingSeparator_handlesBoth() {
        assertEquals("Some", StringUtilities.separatorToCamelCase("_some_", "_"));
    }

    @Test
    public void separatorToCamelCase_withConsecutiveSeparators_collapsesThem() {
        assertEquals("doubleSep", StringUtilities.separatorToCamelCase("double__sep", "_"));
    }

    @Test
    public void separatorToCamelCase_withSeparatorInBetweenWords_upperCasesEveryFragment() {
        assertEquals("aBC", StringUtilities.separatorToCamelCase("a_b_c", "_"));
    }

    @Test
    public void separatorToCamelCase_withMultiCharacterSeparator_removesWholeSeparator() {
        assertEquals("aBC", StringUtilities.separatorToCamelCase("a::b::c", "::"));
    }

    @Test
    public void separatorToCamelCase_withBlankSeparator_convertsSpaceSeparatedWords() {
        assertEquals("someTextHere", StringUtilities.separatorToCamelCase("some text here", " "));
    }

    @Test
    public void separatorToCamelCase_isCaseSensitive_forTheSeparatorItself() {
        // '-' is not '_' => nothing is converted
        assertEquals("some-string", StringUtilities.separatorToCamelCase("some-string", "_"));
        assertEquals("SomeString", StringUtilities.separatorToCamelCase("Some_String", "_"));
    }

    // ======================================================================
    // Edge cases: separatorToCamelCase - degenerate inputs
    // ======================================================================

    @Test
    public void separatorToCamelCase_withEmptyInput_returnsEmptyString() {
        assertEquals("", StringUtilities.separatorToCamelCase("", "_"));
        assertThat(StringUtilities.separatorToCamelCase("", "_"), is(""));
    }

    @Test
    public void separatorToCamelCase_withInputEqualToSeparator_returnsEmptyString() {
        assertEquals("", StringUtilities.separatorToCamelCase("_", "_"));
        assertEquals("", StringUtilities.separatorToCamelCase("__", "__"));
    }

    @Test
    public void separatorToCamelCase_withSeparatorLongerThanInput_returnsInputUnchanged() {
        assertEquals("abc", StringUtilities.separatorToCamelCase("abc", "abcd"));
        assertEquals("a", StringUtilities.separatorToCamelCase("a", "____"));
    }

    @Test
    public void separatorToCamelCase_preservesCaseOfRemainingCharacters() {
        assertEquals("someSTRING", StringUtilities.separatorToCamelCase("some_STRING", "_"));
        assertEquals("someString", StringUtilities.separatorToCamelCase("some_String", "_"));
    }

    @Test
    public void separatorToCamelCase_isIdempotent() {
        final String once = StringUtilities.separatorToCamelCase("some_other_string", "_");
        assertEquals("someOtherString", once);
        assertEquals(once, StringUtilities.separatorToCamelCase(once, "_"));
    }

    // ======================================================================
    // Exception handling: invalid separator
    // ======================================================================

    @Test
    public void separatorToCamelCase_withNullSeparator_throwsIllegalArgumentExceptionWithMessage() {
        try {
            StringUtilities.separatorToCamelCase("some_string", null);
            fail("Expected an IllegalArgumentException for a null separator.");
        } catch (IllegalArgumentException e) {
            assertEquals(INVALID_SEPARATOR_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void separatorToCamelCase_withEmptySeparator_throwsIllegalArgumentExceptionWithMessage() {
        try {
            StringUtilities.separatorToCamelCase("some_string", "");
            fail("Expected an IllegalArgumentException for an empty separator.");
        } catch (IllegalArgumentException e) {
            assertEquals(INVALID_SEPARATOR_MESSAGE, e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void separatorToCamelCase_withNullSeparator_shortForm_expectsIllegalArgument() {
        StringUtilities.separatorToCamelCase("some_string", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void separatorToCamelCase_withEmptySeparator_shortForm_expectsIllegalArgument() {
        StringUtilities.separatorToCamelCase("", "");
    }

    @Test
    public void separatorToCamelCase_validatesSeparatorBeforeDereferencingInput() {
        // null input + null separator => separator validation wins, so IllegalArgumentException
        try {
            StringUtilities.separatorToCamelCase(null, null);
            fail("Expected an IllegalArgumentException, not a NullPointerException.");
        } catch (IllegalArgumentException e) {
            assertEquals(INVALID_SEPARATOR_MESSAGE, e.getMessage());
        }
    }

    @Test(expected = NullPointerException.class)
    public void separatorToCamelCase_withNullInputAndValidSeparator_throwsNullPointerException() {
        StringUtilities.separatorToCamelCase(null, "_");
    }
}
