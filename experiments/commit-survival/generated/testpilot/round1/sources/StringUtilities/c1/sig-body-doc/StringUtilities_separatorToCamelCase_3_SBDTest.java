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
        // documented example: every separator is removed and the following word starts upper case
        assertEquals("stringWithSeparatedWords",
                StringUtilities.separatorToCamelCase("string_with_separated_words", "_"));

        // a single separator is handled the same way
        assertEquals("helloWorld",
                StringUtilities.separatorToCamelCase("hello_world", "_"));

        // separators other than the underscore are supported as well
        assertEquals("someOtherValue",
                StringUtilities.separatorToCamelCase("some-other-value", "-"));

        // a string that does not contain the separator is returned unchanged
        assertEquals("unchanged",
                StringUtilities.separatorToCamelCase("unchanged", "_"));

        // an empty input stays empty
        assertEquals("",
                StringUtilities.separatorToCamelCase("", "_"));

        // a missing (null or empty) separator is rejected
        try {
            StringUtilities.separatorToCamelCase("some_string", "");
            fail("expected an IllegalArgumentException for an empty separator");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Separator must be specified"));
        }

        try {
            StringUtilities.separatorToCamelCase("some_string", null);
            fail("expected an IllegalArgumentException for a null separator");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Separator must be specified"));
        }
    }
}
