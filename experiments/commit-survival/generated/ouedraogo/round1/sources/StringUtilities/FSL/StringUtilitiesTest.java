package de.fhlintstone.utilities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

/**
 * Tests for {@link StringUtilities}.
 */
public class StringUtilitiesTest {

    // ------------------------------------------------------------------
    // toFirstUpper
    // ------------------------------------------------------------------

    @Test
    public void testToFirstUpperEmptyString() {
        assertEquals("", StringUtilities.toFirstUpper(""));
    }

    @Test
    public void testToFirstUpperSingleCharacter() {
        assertEquals("A", StringUtilities.toFirstUpper("a"));
        assertEquals("Z", StringUtilities.toFirstUpper("z"));
        assertEquals("A", StringUtilities.toFirstUpper("A"));
        assertEquals("Z", StringUtilities.toFirstUpper("Z"));
        assertEquals("1", StringUtilities.toFirstUpper("1"));
        assertEquals("!", StringUtilities.toFirstUpper("!"));
        assertEquals("_", StringUtilities.toFirstUpper("_"));
        assertEquals(" ", StringUtilities.toFirstUpper(" "));
    }

    @Test
    public void testToFirstUpperSeveralCharacters() {
        assertEquals("Hello", StringUtilities.toFirstUpper("hello"));
        assertEquals("Hello world", StringUtilities.toFirstUpper("hello world"));
        assertEquals("Hello", StringUtilities.toFirstUpper("hELLO"));
        assertEquals("oxygen", StringUtilities.toFirstUpper("oxygen"));
    }

    @Test
    public void testToFirstUpperLeavesRemainingCharactersUntouched() {
        assertEquals("ABcd", StringUtilities.toFirstUpper("aBCd"));
        assertEquals("AbCdef", StringUtilities.toFirstUpper("AbCdef"));
        assertEquals("Hello WORLD", StringUtilities.toFirstUpper("hello WORLD"));
    }

    @Test
    public void testToFirstUpperAlreadyUpperCased() {
        assertEquals("Hello", StringUtilities.toFirstUpper("Hello"));
        assertEquals("HELLO", StringUtilities.toFirstUpper("HELLO"));
    }

    @Test
    public void testToFirstUpperWithNonLetterStart() {
        assertEquals("1stLine", StringUtilities.toFirstUpper("1stLine"));
        assertEquals("_isOdd", StringUtilities.toFirstUpper("_isOdd"));
        assertEquals("$value", StringUtilities.toFirstUpper("$value"));
        assertEquals(" prefixed", StringUtilities.toFirstUpper(" prefixed"));
        assertEquals("\ttabbed", StringUtilities.toFirstUpper("\ttabbed"));
    }

    @Test
    public void testToFirstUpperIsIdempotent() {
        final String once = StringUtilities.toFirstUpper("some value");
        assertEquals("Some value", once);
        assertEquals(once, StringUtilities.toFirstUpper(once));
    }

    @Test(expected = NullPointerException.class)
    public void testToFirstUpperWithNullThrowsNullPointerException() {
        StringUtilities.toFirstUpper(null);
    }

    // ------------------------------------------------------------------
    // toFirstLower
    // ------------------------------------------------------------------

    @Test
    public void testToFirstLowerEmptyString() {
        assertEquals("", StringUtilities.toFirstLower(""));
    }

    @Test
    public void testToFirstLowerSingleCharacter() {
        assertEquals("a", StringUtilities.toFirstLower("A"));
        assertEquals("z", StringUtilities.toFirstLower("Z"));
        assertEquals("a", StringUtilities.toFirstLower("a"));
        assertEquals("1", StringUtilities.toFirstLower("1"));
        assertEquals("!", StringUtilities.toFirstLower("!"));
        assertEquals("_", StringUtilities.toFirstLower("_"));
        assertEquals(" ", StringUtilities.toFirstLower(" "));
    }

    @Test
    public void testToFirstLowerSeveralCharacters() {
        assertEquals("hello", StringUtilities.toFirstLower("Hello"));
        assertEquals("hello world", StringUtilities.toFirstLower("Hello World"));
        assertEquals("hELLO", StringUtilities.toFirstLower("HELLO"));
    }

    @Test
    public void testToFirstLowerLeavesRemainingCharactersUntouched() {
        assertEquals("aBCd", StringUtilities.toFirstLower("ABCd"));
        assertEquals("abcDef", StringUtilities.toFirstLower("abcDef"));
    }

    @Test
    public void testToFirstLowerAlreadyLowerCased() {
        assertEquals("hello", StringUtilities.toFirstLower("hello"));
        assertEquals("hELLO", StringUtilities.toFirstLower("hELLO"));
    }

    @Test
    public void testToFirstLowerWithNonLetterStart() {
        assertEquals("1stLine", StringUtilities.toFirstLower("1stLine"));
        assertEquals("_isOdd", StringUtilities.toFirstLower("_isOdd"));
        assertEquals("$Value", StringUtilities.toFirstLower("$Value"));
        assertEquals(" Prefixed", StringUtilities.toFirstLower(" Prefixed"));
    }

    @Test
    public void testToFirstLowerIsIdempotent() {
        final String once = StringUtilities.toFirstLower("Some Value");
        assertEquals("some Value", once);
        assertEquals(once, StringUtilities.toFirstLower(once));
    }

    @Test
    public void testToFirstUpperAndLowerAreComplementaryForSingleLetters() {
        assertEquals("A", StringUtilities.toFirstUpper(StringUtilities.toFirstLower("a")));
        assertEquals("a", StringUtilities.toFirstLower(StringUtilities.toFirstUpper("A")));
    }

    @Test(expected = NullPointerException.class)
    public void testToFirstLowerWithNullThrowsNullPointerException() {
        StringUtilities.toFirstLower(null);
    }

    // ------------------------------------------------------------------
    // separatorToCamelCase
    // ------------------------------------------------------------------

    @Test
    public void testSeparatorToCamelCaseSnakeCase() {
        assertEquals("stringWithSeparatedWords",
                StringUtilities.separatorToCamelCase("string_with_separated_words", "_"));
    }

    @Test
    public void testSeparatorToCamelCaseKebabCase() {
        assertEquals("someVeryLongVariableName",
                StringUtilities.separatorToCamelCase("some-very-long-variable-name", "-"));
    }

    @Test
    public void testSeparatorToCamelCaseDotSeparated() {
        assertEquals("pathToFile", StringUtilities.separatorToCamelCase("path/to/file", "/"));
        assertEquals("comExampleFoo", StringUtilities.separatorToCamelCase("com.example.foo", "."));
    }

    @Test
    public void testSeparatorToCamelCaseBlankSeparated() {
        assertEquals("helloWorldFoo",
                StringUtilities.separatorToCamelCase("hello world foo", " "));
        assertEquals("firstSecond", StringUtilities.separatorToCamelCase("first\tsecond", "\t"));
    }

    @Test
    public void testSeparatorToCamelCaseMultiCharacterSeparator() {
        assertEquals("fooBarBaz", StringUtilities.separatorToCamelCase("foo--bar--baz", "--"));
        assertEquals("oneTwoThree", StringUtilities.separatorToCamelCase("one::two::three", "::"));
    }

    @Test
    public void testSeparatorToCamelCaseWithoutSeparatorReturnsInput() {
        assertEquals("simple", StringUtilities.separatorToCamelCase("simple", "_"));
        assertEquals("alreadyCamelCase",
                StringUtilities.separatorToCamelCase("alreadyCamelCase", "_"));
        assertEquals("kebab-case", StringUtilities.separatorToCamelCase("kebab-case", "_"));
    }

    @Test
    public void testSeparatorToCamelCaseKeepsExistingCapitalizationAfterSeparator() {
        assertEquals("someKey", StringUtilities.separatorToCamelCase("some_Key", "_"));
        assertEquals("XMLHttpRequest",
                StringUtilities.separatorToCamelCase("XML_http_request", "_"));
    }

    @Test
    public void testSeparatorToCamelCaseOnlyRemovesTheGivenSeparator() {
        assertEquals("my-fileName", StringUtilities.separatorToCamelCase("my-file_name", "_"));
        assertEquals("a_bc", StringUtilities.separatorToCamelCase("a_bc", "-"));
    }

    @Test
    public void testSeparatorToCamelCaseWithLeadingSeparator() {
        assertEquals("Foo", StringUtilities.separatorToCamelCase("_foo", "_"));
        assertEquals("FooBar", StringUtilities.separatorToCamelCase("-foo-bar", "-"));
    }

    @Test
    public void testSeparatorToCamelCaseWithTrailingSeparator() {
        assertEquals("foo", StringUtilities.separatorToCamelCase("foo_", "_"));
        assertEquals("foo", StringUtilities.separatorToCamelCase("foo-", "-"));
        assertEquals("fooBar", StringUtilities.separatorToCamelCase("foo--", "--"));
    }

    @Test
    public void testSeparatorToCamelCaseWithConsecutiveSeparators() {
        assertEquals("aB", StringUtilities.separatorToCamelCase("a__b", "_"));
        assertEquals("aBC", StringUtilities.separatorToCamelCase("a__b__c", "_"));
    }

    @Test
    public void testSeparatorToCamelCaseWithOnlySeparators() {
        assertEquals("", StringUtilities.separatorToCamelCase("_", "_"));
        assertEquals("", StringUtilities.separatorToCamelCase("___", "_"));
        assertEquals("", StringUtilities.separatorToCamelCase("--", "--"));
    }

    @Test
    public void testSeparatorToCamelCaseWithEmptyInput() {
        assertEquals("", StringUtilities.separatorToCamelCase("", "_"));
        assertEquals("", StringUtilities.separatorToCamelCase("", "--"));
    }

    @Test
    public void testSeparatorToCamelCaseIsIdempotent() {
        final String once = StringUtilities.separatorToCamelCase("some_other_value", "_");
        assertEquals("someOtherValue", once);
        assertEquals(once, StringUtilities.separatorToCamelCase(once, "_"));
    }

    @Test
    public void testSeparatorToCamelCaseRejectsNullSeparator() {
        try {
            StringUtilities.separatorToCamelCase("foo_bar", null);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertEquals("Separator must be specified", e.getMessage());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSeparatorToCamelCaseWithEmptySeparatorThrowsIllegalArgumentException() {
        StringUtilities.separatorToCamelCase("foo_bar", "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSeparatorToCamelCaseWithEmptySeparatorAndEmptyInputThrowsIllegalArgumentException() {
        StringUtilities.separatorToCamelCase("", "");
    }

    @Test(expected = NullPointerException.class)
    public void testSeparatorToCamelCaseWithNullInputThrowsNullPointerException() {
        StringUtilities.separatorToCamelCase(null, "_");
    }
}
