package de.fhlintstone.utilities;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringUtilitiesTest {

    /* --------------------------------------------------------------------
     *  PUBLIC METHODS OF StringUtilities (for reference)
     * --------------------------------------------------------------------
     *  public static String toFirstUpper(String input)
     *  public static String toFirstLower(String input)
     *  public static String separatorToCamelCase(String input, String separator)
     * -------------------------------------------------------------------- */

    /* --------------------------- toFirstUpper --------------------------- */

    @Test
    public void testToFirstUpperTypical() {
        assertEquals("Hello", StringUtilities.toFirstUpper("hello"));
        assertEquals("Hello World", StringUtilities.toFirstUpper("hello World"));
        assertEquals("Java", StringUtilities.toFirstUpper("java"));
    }

    @Test
    public void testToFirstUpperSingleCharacter() {
        assertEquals("A", StringUtilities.toFirstUpper("a"));
        assertEquals("Z", StringUtilities.toFirstUpper("z"));
        assertEquals("X", StringUtilities.toFirstUpper("X"));   // already upper
    }

    @Test
    public void testToFirstUpperEmptyString() {
        assertEquals("", StringUtilities.toFirstUpper(""));
    }

    @Test(expected = NullPointerException.class)
    public void testToFirstUpperNullInput() {
        StringUtilities.toFirstUpper(null);
    }

    /* --------------------------- toFirstLower --------------------------- */

    @Test
    public void testToFirstLowerTypical() {
        assertEquals("hello", StringUtilities.toFirstLower("Hello"));
        assertEquals("java", StringUtilities.toFirstLower("Java"));
        assertEquals("aBc", StringUtilities.toFirstLower("ABc"));
    }

    @Test
    public void testToFirstLowerSingleCharacter() {
        assertEquals("a", StringUtilities.toFirstLower("A"));
        assertEquals("z", StringUtilities.toFirstLower("z"));
    }

    @Test
    public void testToFirstLowerEmptyString() {
        assertEquals("", StringUtilities.toFirstLower(""));
    }

    @Test(expected = NullPointerException.class)
    public void testToFirstLowerNullInput() {
        StringUtilities.toFirstLower(null);
    }

    /* ---------------------- separatorToCamelCase ----------------------- */

    @Test
    public void testSeparatorToCamelCaseSimple() {
        assertEquals("helloWorld", StringUtilities.separatorToCamelCase("hello_world", "_"));
        assertEquals("myVariableName", StringUtilities.separatorToCamelCase("my_variable_name", "_"));
    }

    @Test
    public void testSeparatorToCamelCaseNoSeparatorPresent() {
        String input = "alreadyCamelCase";
        assertSame("When separator not found the original string must be returned unchanged",
                input,
                StringUtilities.separatorToCamelCase(input, "_"));
    }

    @Test
    public void testSeparatorToCamelCaseSeparatorAtStart() {
        assertEquals("Abc", StringUtilities.separatorToCamelCase("_abc", "_"));
    }

    @Test
    public void testSeparatorToCamelCaseSeparatorAtEnd() {
        assertEquals("abc", StringUtilities.separatorToCamelCase("abc_", "_"));
    }

    @Test
    public void testSeparatorToCamelCaseConsecutiveSeparators() {
        // "a__b" -> first '_' makes "a_b", second '_' makes "aB"
        assertEquals("aB", StringUtilities.separatorToCamelCase("a__b", "_"));
    }

    @Test
    public void testSeparatorToCamelCaseMultiCharSeparator() {
        assertEquals("pathToFile", StringUtilities.separatorToCamelCase("path--to--file", "--"));
    }

    @Test
    public void testSeparatorToCamelCaseEmptyInput() {
        assertEquals("", StringUtilities.separatorToCamelCase("", "_"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSeparatorToCamelCaseNullSeparator() {
        StringUtilities.separatorToCamelCase("some_text", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSeparatorToCamelCaseEmptySeparator() {
        StringUtilities.separatorToCamelCase("some_text", "");
    }

    @Test(expected = NullPointerException.class)
    public void testSeparatorToCamelCaseNullInput() {
        StringUtilities.separatorToCamelCase(null, "_");
    }

    /* --------------------------------------------------------------------
     *  Additional assertions using Hamcrest (optional, just to show usage)
     * -------------------------------------------------------------------- */
    @Test
    public void testSeparatorToCamelCaseHamcrest() {
        String result = StringUtilities.separatorToCamelCase("first_second_third", "_");
        assertThat(result, both(startsWith("first"))
                           .and(containsString("Second"))
                           .and(containsString("Third"))
                           .and(not(containsString("_"))));
    }
}
