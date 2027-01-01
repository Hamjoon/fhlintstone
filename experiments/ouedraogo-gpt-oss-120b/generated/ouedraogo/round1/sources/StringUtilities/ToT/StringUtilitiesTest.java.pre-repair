package de.fhlintstone.utilities;

import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringUtilities}.
 *
 * The tests cover:
 * <ul>
 *   <li>Typical usage of each method.</li>
 *   <li>Edge cases such as empty strings and single‑character strings.</li>
 *   <li>Invalid arguments that should trigger exceptions.</li>
 *   <li>Complex scenarios for {@code separatorToCamelCase} (multiple separators,
 *       leading/trailing separators, multi‑character separators).</li>
 * </ul>
 *
 * No external mocking or subclassing is required – the class under test is a pure
 * static utility class.
 */
public class StringUtilitiesTest {

    /* -------------------------------------------------
     * Tests for toFirstUpper
     * ------------------------------------------------- */

    @Test
    public void toFirstUpper_emptyString_returnsEmpty() {
        assertEquals("", StringUtilities.toFirstUpper(""));
    }

    @Test
    public void toFirstUpper_singleChar_lowercase_convertedToUpper() {
        assertEquals("A", StringUtilities.toFirstUpper("a"));
    }

    @Test
    public void toFirstUpper_singleChar_uppercase_unchanged() {
        assertEquals("Z", StringUtilities.toFirstUpper("Z"));
    }

    @Test
    public void toFirstUpper_multipleChars_firstCharConvertedOnly() {
        assertEquals("Hello", StringUtilities.toFirstUpper("hello"));
        assertEquals("Java", StringUtilities.toFirstUpper("java"));
        assertEquals("JAVa", StringUtilities.toFirstUpper("jAVa"));
    }

    @Test(expected = NullPointerException.class)
    public void toFirstUpper_nullInput_throwsNPE() {
        StringUtilities.toFirstUpper(null);
    }

    /* -------------------------------------------------
     * Tests for toFirstLower
     * ------------------------------------------------- */

    @Test
    public void toFirstLower_emptyString_returnsEmpty() {
        assertEquals("", StringUtilities.toFirstLower(""));
    }

    @Test
    public void toFirstLower_singleChar_uppercase_convertedToLower() {
        assertEquals("a", StringUtilities.toFirstLower("A"));
    }

    @Test
    public void toFirstLower_singleChar_lowercase_unchanged() {
        assertEquals("z", StringUtilities.toFirstLower("z"));
    }

    @Test
    public void toFirstLower_multipleChars_firstCharConvertedOnly() {
        assertEquals("hello", StringUtilities.toFirstLower("Hello"));
        assertEquals("java", StringUtilities.toFirstLower("Java"));
        assertEquals("jAVa", StringUtilities.toFirstLower("JAVa"));
    }

    @Test(expected = NullPointerException.class)
    public void toFirstLower_nullInput_throwsNPE() {
        StringUtilities.toFirstLower(null);
    }

    /* -------------------------------------------------
     * Tests for separatorToCamelCase
     * ------------------------------------------------- */

    @Test
    public void separatorToCamelCase_simpleConversion() {
        String input = "my_variable_name";
        String expected = "myVariableName";
        assertEquals(expected, StringUtilities.separatorToCamelCase(input, "_"));
    }

    @Test
    public void separatorToCamelCase_multipleOccurrences() {
        String input = "a-b-c-d";
        String expected = "aBCD";
        assertEquals(expected, StringUtilities.separatorToCamelCase(input, "-"));
    }

    @Test
    public void separatorToCamelCase_leadingSeparator() {
        String input = "_leading";
        String expected = "Leading";
        assertEquals(expected, StringUtilities.separatorToCamelCase(input, "_"));
    }

    @Test
    public void separatorToCamelCase_trailingSeparator() {
        String input = "trailing_";
        String expected = "trailing";
        assertEquals(expected, StringUtilities.separatorToCamelCase(input, "_"));
    }

    @Test
    public void separatorToCamelCase_noSeparatorInInput_returnsUnchanged() {
        String input = "nospacehere";
        assertEquals(input, StringUtilities.separatorToCamelCase(input, "_"));
    }

    @Test
    public void separatorToCamelCase_multiCharSeparator() {
        String input = "one--two--three";
        String expected = "oneTwoThree";
        assertEquals(expected, StringUtilities.separatorToCamelCase(input, "--"));
    }

    @Test
    public void separatorToCamelCase_adjacentSeparators() {
        // Two separators next to each other should collapse the empty segment.
        String input = "a__b";
        String expected = "aB";
        assertEquals(expected, StringUtilities.separatorToCamelCase(input, "_"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void separatorToCamelCase_nullSeparator_throwsIllegalArgument() {
        StringUtilities.separatorToCamelCase("any", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void separatorToCamelCase_emptySeparator_throwsIllegalArgument() {
        StringUtilities.separatorToCamelCase("any", "");
    }

    @Test(expected = NullPointerException.class)
    public void separatorToCamelCase_nullInput_throwsNPE() {
        StringUtilities.separatorToCamelCase(null, "_");
    }

    @Test
    public void separatorToCamelCase_complexMixedCase() {
        String input = "XML_http_request";
        // Expected: XMLHttpRequest (first segment unchanged, subsequent parts capitalised)
        String expected = "XMLHttpRequest";
        assertEquals(expected, StringUtilities.separatorToCamelCase(input, "_"));
    }

    @Test
    public void separatorToCamelCase_separatorIsSpace() {
        String input = "hello world test";
        String expected = "helloWorldTest";
        assertEquals(expected, StringUtilities.separatorToCamelCase(input, " "));
    }

    @Test
    public void separatorToCamelCase_inputIsOnlySeparator_returnsEmpty() {
        String input = "_";
        String expected = "";
        assertEquals(expected, StringUtilities.separatorToCamelCase(input, "_"));
    }

    @Test
    public void separatorToCamelCase_inputEndsWithMultipleSeparators() {
        String input = "end___";
        String expected = "end";
        assertEquals(expected, StringUtilities.separatorToCamelCase(input, "_"));
    }

    @Test
    public void separatorToCamelCase_inputStartsWithMultipleSeparators() {
        String input = "___start";
        String expected = "Start";
        assertEquals(expected, StringUtilities.separatorToCamelCase(input, "_"));
    }
}
