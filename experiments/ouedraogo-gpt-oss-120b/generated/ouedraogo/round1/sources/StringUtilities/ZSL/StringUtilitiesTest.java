package de.fhlintstone.utilities;

import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link StringUtilities}.
 *
 * These tests cover:
 * <ul>
 *   <li>toFirstUpper – empty, single‑character, normal strings and null handling.</li>
 *   <li>toFirstLower – empty, single‑character, normal strings and null handling.</li>
 *   <li>separatorToCamelCase – validation of separator argument, strings without the separator,
 *       strings with one or many separators, leading/trailing separators and multi‑character separators.</li>
 * </ul>
 */
public class StringUtilitiesTest {

    /* ------------------------------ toFirstUpper ------------------------------ */

    @Test
    public void toFirstUpper_EmptyString_ReturnsEmpty() {
        assertEquals("", StringUtilities.toFirstUpper(""));
    }

    @Test
    public void toFirstUpper_SingleLowercaseChar_ReturnsUppercase() {
        assertEquals("A", StringUtilities.toFirstUpper("a"));
    }

    @Test
    public void toFirstUpper_SingleUppercaseChar_ReturnsSame() {
        assertEquals("Z", StringUtilities.toFirstUpper("Z"));
    }

    @Test
    public void toFirstUpper_MultiCharString_OnlyFirstCharUppercased() {
        assertEquals("Hello world", StringUtilities.toFirstUpper("hello world"));
        assertEquals("Java", StringUtilities.toFirstUpper("java"));
        // When the first character is already upper case the string stays the same
        assertEquals("AlreadyUpper", StringUtilities.toFirstUpper("AlreadyUpper"));
    }

    @Test(expected = NullPointerException.class)
    public void toFirstUpper_NullInput_ThrowsNullPointerException() {
        StringUtilities.toFirstUpper(null);
    }

    /* ------------------------------ toFirstLower ------------------------------ */

    @Test
    public void toFirstLower_EmptyString_ReturnsEmpty() {
        assertEquals("", StringUtilities.toFirstLower(""));
    }

    @Test
    public void toFirstLower_SingleUppercaseChar_ReturnsLowercase() {
        assertEquals("b", StringUtilities.toFirstLower("B"));
    }

    @Test
    public void toFirstLower_SingleLowercaseChar_ReturnsSame() {
        assertEquals("x", StringUtilities.toFirstLower("x"));
    }

    @Test
    public void toFirstLower_MultiCharString_OnlyFirstCharLowercased() {
        assertEquals("java is fun", StringUtilities.toFirstLower("Java is fun"));
        assertEquals("alreadylower", StringUtilities.toFirstLower("alreadylower"));
        assertEquals("tEST", StringUtilities.toFirstLower("TEST"));
    }

    @Test(expected = NullPointerException.class)
    public void toFirstLower_NullInput_ThrowsNullPointerException() {
        StringUtilities.toFirstLower(null);
    }

    /* -------------------------- separatorToCamelCase -------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void separatorToCamelCase_NullSeparator_ThrowsIllegalArgumentException() {
        StringUtilities.separatorToCamelCase("any_input", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void separatorToCamelCase_EmptySeparator_ThrowsIllegalArgumentException() {
        StringUtilities.separatorToCamelCase("any_input", "");
    }

    @Test
    public void separatorToCamelCase_NoSeparator_ReturnsOriginalString() {
        String input = "noSeparatorHere";
        assertSame("When separator is not present the original string must be returned unchanged",
                input,
                StringUtilities.separatorToCamelCase(input, "_"));
    }

    @Test
    public void separatorToCamelCase_SingleSeparator_ConvertsCorrectly() {
        assertEquals("helloWorld", StringUtilities.separatorToCamelCase("hello_world", "_"));
        assertEquals("FooBar", StringUtilities.separatorToCamelCase("Foo-bar", "-"));
    }

    @Test
    public void separatorToCamelCase_MultipleSeparators_AllConverted() {
        assertEquals("oneTwoThreeFour", StringUtilities.separatorToCamelCase("one_two_three_four", "_"));
        assertEquals("aBcDeF", StringUtilities.separatorToCamelCase("a-b-c-d-e-f", "-"));
    }

    @Test
    public void separatorToCamelCase_LeadingSeparator_IsHandledGracefully() {
        // Leading separator results in the first character being upper‑cased
        assertEquals("HelloWorld", StringUtilities.separatorToCamelCase("_hello_world", "_"));
        // Two leading separators – the first yields an empty left part, the second behaves like a normal separator
        assertEquals("HelloWorld", StringUtilities.separatorToCamelCase("__hello_world", "_"));
    }

    @Test
    public void separatorToCamelCase_TrailingSeparator_IsRemoved() {
        assertEquals("trailing", StringUtilities.separatorToCamelCase("trailing_", "_"));
        // Multiple trailing separators – all are stripped because the right part after each is empty
        assertEquals("multiple", StringUtilities.separatorToCamelCase("multiple___", "_"));
    }

    @Test
    public void separatorToCamelCase_MultiCharSeparator_ConvertedProperly() {
        assertEquals("abCdEf", StringUtilities.separatorToCamelCase("ab--cd--ef", "--"));
        // Separator appears only once
        assertEquals("prefixSuffix", StringUtilities.separatorToCamelCase("prefix##suffix", "##"));
    }

    @Test
    public void separatorToCamelCase_SeparatorAppearsInResult_ShouldNotBeReprocessed() {
        // After replacement the new string no longer contains the original separator
        String result = StringUtilities.separatorToCamelCase("x_y_z", "_");
        assertEquals("xYz", result);
        // Ensure the method does not accidentally re‑introduce the separator
        assertFalse("Result must not contain the original separator", result.contains("_"));
    }

    @Test
    public void separatorToCamelCase_InputIsEmpty_ReturnsEmpty() {
        assertEquals("", StringUtilities.separatorToCamelCase("", "_"));
    }

    @Test
    public void separatorToCamelCase_InputOnlySeparator_ReturnsEmpty() {
        assertEquals("", StringUtilities.separatorToCamelCase("_", "_"));
        assertEquals("", StringUtilities.separatorToCamelCase("---", "---"));
    }

    @Test
    public void separatorToCamelCase_NullInput_ThrowsNullPointerException() {
        try {
            StringUtilities.separatorToCamelCase(null, "_");
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
