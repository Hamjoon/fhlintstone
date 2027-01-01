package de.fhlintstone.utilities;

import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StringUtilitiesTest {

    /* -------------------------------------------------
     * Tests for toFirstUpper
     * ------------------------------------------------- */

    @Test
    public void toFirstUpper_emptyString_returnsEmpty() {
        assertEquals("", StringUtilities.toFirstUpper(""));
    }

    @Test
    public void toFirstUpper_singleLowercaseLetter() {
        assertEquals("A", StringUtilities.toFirstUpper("a"));
    }

    @Test
    public void toFirstUpper_singleUppercaseLetter() {
        assertEquals("Z", StringUtilities.toFirstUpper("Z"));
    }

    @Test
    public void toFirstUpper_multipleCharacters_firstCharLowercase() {
        assertEquals("Hello", StringUtilities.toFirstUpper("hello"));
    }

    @Test
    public void toFirstUpper_multipleCharacters_firstCharAlreadyUppercase() {
        assertEquals("World", StringUtilities.toFirstUpper("World"));
    }

    @Test
    public void toFirstUpper_nonAsciiLowercaseLetter() {
        assertEquals("Äbc", StringUtilities.toFirstUpper("äbc"));
    }

    @Test
    public void toFirstUpper_germanSharpS() {
        // "ß".toUpperCase() yields "SS"
        assertEquals("SS", StringUtilities.toFirstUpper("ß"));
    }

    @Test
    public void toFirstUpper_mixedCaseString() {
        assertEquals("Java", StringUtilities.toFirstUpper("jAvA"));
    }

    @Test
    public void toFirstUpper_nullInput_throwsNPE() {
        try {
            StringUtilities.toFirstUpper(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /* -------------------------------------------------
     * Tests for toFirstLower
     * ------------------------------------------------- */

    @Test
    public void toFirstLower_emptyString_returnsEmpty() {
        assertEquals("", StringUtilities.toFirstLower(""));
    }

    @Test
    public void toFirstLower_singleUppercaseLetter() {
        assertEquals("a", StringUtilities.toFirstLower("A"));
    }

    @Test
    public void toFirstLower_singleLowercaseLetter() {
        assertEquals("z", StringUtilities.toFirstLower("z"));
    }

    @Test
    public void toFirstLower_multipleCharacters_firstCharUppercase() {
        assertEquals("hello", StringUtilities.toFirstLower("Hello"));
    }

    @Test
    public void toFirstLower_multipleCharacters_firstCharAlreadyLowercase() {
        assertEquals("world", StringUtilities.toFirstLower("world"));
    }

    @Test
    public void toFirstLower_nonAsciiUppercaseLetter() {
        assertEquals("äbc", StringUtilities.toFirstLower("Äbc"));
    }

    @Test
    public void toFirstLower_germanSharpS() {
        // "SS".toLowerCase() yields "ss"
        assertEquals("ss", StringUtilities.toFirstLower("SS"));
    }

    @Test
    public void toFirstLower_mixedCaseString() {
        assertEquals("jAvA", StringUtilities.toFirstLower("JAvA"));
    }

    @Test
    public void toFirstLower_nullInput_throwsNPE() {
        try {
            StringUtilities.toFirstLower(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /* -------------------------------------------------
     * Tests for separatorToCamelCase
     * ------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void separatorToCamelCase_nullSeparator_throwsException() {
        StringUtilities.separatorToCamelCase("any", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void separatorToCamelCase_emptySeparator_throwsException() {
        StringUtilities.separatorToCamelCase("any", "");
    }

    @Test
    public void separatorToCamelCase_nullInput_throwsNPE() {
        try {
            StringUtilities.separatorToCamelCase(null, "_");
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void separatorToCamelCase_noSeparator_returnsOriginal() {
        assertEquals("foobar", StringUtilities.separatorToCamelCase("foobar", "_"));
    }

    @Test
    public void separatorToCamelCase_simpleConversion() {
        assertEquals("fooBar", StringUtilities.separatorToCamelCase("foo_bar", "_"));
    }

    @Test
    public void separatorToCamelCase_multipleOccurrences() {
        assertEquals("fooBarBaz", StringUtilities.separatorToCamelCase("foo_bar_baz", "_"));
    }

    @Test
    public void separatorToCamelCase_consecutiveSeparators() {
        // "foo__bar" -> "fooBar"
        assertEquals("fooBar", StringUtilities.separatorToCamelCase("foo__bar", "_"));
    }

    @Test
    public void separatorToCamelCase_leadingSeparator() {
        // "_foo_bar" -> "FooBar"
        assertEquals("FooBar", StringUtilities.separatorToCamelCase("_foo_bar", "_"));
    }

    @Test
    public void separatorToCamelCase_trailingSeparator() {
        // "foo_bar_" -> "fooBar"
        assertEquals("fooBar", StringUtilities.separatorToCamelCase("foo_bar_", "_"));
    }

    @Test
    public void separatorToCamelCase_multiCharSeparator() {
        assertEquals("fooBarBaz", StringUtilities.separatorToCamelCase("foo--bar--baz", "--"));
    }

    @Test
    public void separatorToCamelCase_separatorLongerThanOneChar_notFound() {
        assertEquals("foobar", StringUtilities.separatorToCamelCase("foobar", "--"));
    }

    @Test
    public void separatorToCamelCase_unicodeCharacters() {
        // "über_größer" -> "überGrößer"
        assertEquals("überGrößer", StringUtilities.separatorToCamelCase("über_größer", "_"));
    }

    @Test
    public void separatorToCamelCase_emptyInput() {
        assertEquals("", StringUtilities.separatorToCamelCase("", "_"));
    }

    @Test
    public void separatorToCamelCase_separatorAtEveryPosition() {
        // "_" separator, input "___" -> after processing should become "" (all parts empty)
        assertEquals("", StringUtilities.separatorToCamelCase("___", "_"));
    }

    @Test
    public void separatorToCamelCase_rightPartEmptyAfterSeparator() {
        // "foo_" -> "foo"
        assertEquals("foo", StringUtilities.separatorToCamelCase("foo_", "_"));
    }

    @Test
    public void separatorToCamelCase_leftPartEmptyAndRightPartEmpty() {
        // "_" -> "" (both sides empty)
        assertEquals("", StringUtilities.separatorToCamelCase("_", "_"));
    }

    @Test
    public void separatorToCamelCase_complexMixedCase() {
        // "XML_http_request" -> "XMLHttpRequest"
        assertEquals("XMLHttpRequest", StringUtilities.separatorToCamelCase("XML_http_request", "_"));
    }
}
