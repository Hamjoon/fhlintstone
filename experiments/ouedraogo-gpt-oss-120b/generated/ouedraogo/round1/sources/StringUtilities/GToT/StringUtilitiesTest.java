package de.fhlintstone.utilities;

import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringUtilitiesTest {

    /* -------------------------------------------------
     * Tests for toFirstUpper(String)
     * ------------------------------------------------- */

    @Test
    public void toFirstUpper_WithEmptyString_ReturnsEmpty() {
        assertEquals("", StringUtilities.toFirstUpper(""));
    }

    @Test
    public void toFirstUpper_WithSingleCharacter_ReturnsUpperCase() {
        assertEquals("A", StringUtilities.toFirstUpper("a"));
        assertEquals("1", StringUtilities.toFirstUpper("1")); // non‑letter stays unchanged
    }

    @Test
    public void toFirstUpper_WithMultipleCharacters_UppercasesFirstOnly() {
        assertEquals("Hello", StringUtilities.toFirstUpper("hello"));
        assertEquals("Java", StringUtilities.toFirstUpper("java"));
        assertEquals("Äbc", StringUtilities.toFirstUpper("äbc")); // Unicode handling
    }

    /* -------------------------------------------------
     * Tests for toFirstLower(String)
     * ------------------------------------------------- */

    @Test
    public void toFirstLower_WithEmptyString_ReturnsEmpty() {
        assertEquals("", StringUtilities.toFirstLower(""));
    }

    @Test
    public void toFirstLower_WithSingleCharacter_ReturnsLowerCase() {
        assertEquals("a", StringUtilities.toFirstLower("A"));
        assertEquals("1", StringUtilities.toFirstLower("1")); // non‑letter stays unchanged
    }

    @Test
    public void toFirstLower_WithMultipleCharacters_LowercasesFirstOnly() {
        assertEquals("hello", StringUtilities.toFirstLower("Hello"));
        assertEquals("java", StringUtilities.toFirstLower("Java"));
        assertEquals("ßbc", StringUtilities.toFirstLower("ßbc")); // already lower case
    }

    /* -------------------------------------------------
     * Tests for separatorToCamelCase(String, String)
     * ------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void separatorToCamelCase_NullSeparator_ThrowsException() {
        StringUtilities.separatorToCamelCase("any_input", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void separatorToCamelCase_EmptySeparator_ThrowsException() {
        StringUtilities.separatorToCamelCase("any_input", "");
    }

    @Test
    public void separatorToCamelCase_NoSeparatorPresent_ReturnsInputUnchanged() {
        String input = "simpleString";
        assertEquals(input, StringUtilities.separatorToCamelCase(input, "_"));
    }

    @Test
    public void separatorToCamelCase_SingleSeparator_ConvertsCorrectly() {
        assertEquals("helloWorld", StringUtilities.separatorToCamelCase("hello_world", "_"));
        assertEquals("HelloWorld", StringUtilities.separatorToCamelCase("Hello_World", "_"));
    }

    @Test
    public void separatorToCamelCase_MultipleSeparators_ConvertsAllOccurrences() {
        String result = StringUtilities.separatorToCamelCase("one_two_three_four", "_");
        assertEquals("oneTwoThreeFour", result);
    }

    @Test
    public void separatorToCamelCase_LeadingSeparator_IgnoresEmptySegment() {
        // Leading separator means left part is empty; should just capitalize the following part
        assertEquals("HelloWorld", StringUtilities.separatorToCamelCase("_hello_world", "_"));
    }

    @Test
    public void separatorToCamelCase_TrailingSeparator_IgnoresEmptySegment() {
        // Trailing separator leaves an empty right segment; it should be removed
        assertEquals("helloWorld", StringUtilities.separatorToCamelCase("hello_world_", "_"));
    }

    @Test
    public void separatorToCamelCase_MultiCharSeparator_HandlesCorrectly() {
        assertEquals("pathToFile", StringUtilities.separatorToCamelCase("path--to--file", "--"));
    }

    @Test
    public void separatorToCamelCase_SeparatorAppearsConsecutively_TreatsAsEmptySegments() {
        // Two consecutive separators produce an empty segment which is ignored
        assertEquals("abC", StringUtilities.separatorToCamelCase("ab__c", "__"));
    }

    @Test
    public void separatorToCamelCase_InputIsEmpty_ReturnsEmpty() {
        assertEquals("", StringUtilities.separatorToCamelCase("", "_"));
    }

    @Test
    public void separatorToCamelCase_InputContainsOnlySeparators_ReturnsEmpty() {
        assertEquals("", StringUtilities.separatorToCamelCase("___", "_"));
    }

    @Test
    public void separatorToCamelCase_CasePreservationOutsideSeparator() {
        // Characters not immediately after a separator must stay unchanged
        assertEquals("XMLHttpRequest", StringUtilities.separatorToCamelCase("XML_http_request", "_"));
    }

    @Test
    public void separatorToCamelCase_UnicodeCharacters() {
        // Ensure Unicode letters are handled correctly
        assertEquals("äöÜ", StringUtilities.separatorToCamelCase("äö_ü", "_"));
    }

    @Test
    public void separatorToCamelCase_SeparatorLongerThanOneChar_ComplexScenario() {
        String input = "first--second---third";
        // "--" is the separator, the "---" contains an empty segment between two separators
        String expected = "firstSecondThird";
        assertEquals(expected, StringUtilities.separatorToCamelCase(input, "--"));
    }

    @Test
    public void separatorToCamelCase_SeparatorNotFound_ReturnsOriginalString() {
        String input = "nosuchseparatorhere";
        assertEquals(input, StringUtilities.separatorToCamelCase(input, "#"));
    }

    @Test
    public void separatorToCamelCase_VerifyNoSideEffectsOnOriginalString() {
        String original = "a_b_c";
        String copy = new String(original);
        StringUtilities.separatorToCamelCase(original, "_");
        assertEquals(copy, original); // original string should stay unchanged (strings are immutable)
    }
}
