// Use this package and copy the imports your test needs.
package de.fhlintstone.utilities;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// /**
//      * Converts a string_with_separated_words into a stringWithSeparatedWords.
//      *
//      * @param input     the input string to translate
//      * @param separator the separator to remove
//      * @return the translated string
//      */
// de.fhlintstone.utilities.StringUtilities
// public static String separatorToCamelCase(String input, String separator)
// public static String separatorToCamelCase(String input, String separator) {
//         if (Strings.isNullOrEmpty(separator)) {
//             throw new IllegalArgumentException("Separator must be specified");
//         }
//         var temp = input;
//         var separatorPos = temp.indexOf(separator);
//         while (separatorPos >= 0) {
//             final var left = (separatorPos == 0) ? "" : temp.substring(0, separatorPos);
//             final var right = temp.substring(separatorPos + separator.length());
//             temp = left + toFirstUpper(right);
//             separatorPos = temp.indexOf(separator);
//         }
//         return temp;
//     }
public class StringUtilities_separatorToCamelCase_3_SBDTest {

    @Test
    public void testSeparatorToCamelCase() {
        // documented example: underscore separated words become camel case
        assertEquals("stringWithSeparatedWords",
                StringUtilities.separatorToCamelCase("string_with_separated_words", "_"));

        // a different (single character) separator works the same way
        assertEquals("someOtherValue",
                StringUtilities.separatorToCamelCase("some-other-value", "-"));

        // a multi character separator is removed completely
        assertEquals("aBCdef",
                StringUtilities.separatorToCamelCase("a__BCdef", "__"));

        // several consecutive separators collapse into one transition
        assertEquals("aB",
                StringUtilities.separatorToCamelCase("a___b", "_"));

        // a leading separator makes the first following word start upper case
        assertEquals("Abc",
                StringUtilities.separatorToCamelCase("_abc", "_"));

        // strings that contain no separator are returned unchanged
        assertEquals("noSeparatorsHere",
                StringUtilities.separatorToCamelCase("noSeparatorsHere", "_"));

        // a single word without any separator is returned unchanged
        assertEquals("word",
                StringUtilities.separatorToCamelCase("word", "_"));

        // an already camel cased value is returned unchanged
        assertEquals("alreadyCamelCased",
                StringUtilities.separatorToCamelCase("alreadyCamelCased", "_"));

        // an empty input results in an empty output
        assertEquals("",
                StringUtilities.separatorToCamelCase("", "_"));

        // an empty separator is rejected
        try {
            StringUtilities.separatorToCamelCase("some_input", "");
            fail("Expected an IllegalArgumentException for an empty separator");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), Matchers.containsString("Separator must be specified"));
        }

        // a null separator is rejected as well
        try {
            StringUtilities.separatorToCamelCase("some_input", null);
            fail("Expected an IllegalArgumentException for a null separator");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), Matchers.containsString("Separator must be specified"));
        }
    }
}
