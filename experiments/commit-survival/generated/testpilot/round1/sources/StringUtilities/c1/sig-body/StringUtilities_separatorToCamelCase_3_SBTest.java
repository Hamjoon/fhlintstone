// Use this package and copy the imports your test needs.
package de.fhlintstone.utilities;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
public class StringUtilities_separatorToCamelCase_3_SBTest {

    @Test
    public void testSeparatorToCamelCase() {
        // single separator
        assertEquals("helloWorld", StringUtilities.separatorToCamelCase("hello_world", "_"));

        // several separators
        assertEquals("helloWorldFooBar",
                StringUtilities.separatorToCamelCase("hello-world-foo-bar", "-"));

        // separator at the beginning is removed, the following word is upper-cased
        assertEquals("HelloWorld", StringUtilities.separatorToCamelCase("_hello_world", "_"));

        // input without any separator is returned unchanged
        assertEquals("alreadyCamelCase",
                StringUtilities.separatorToCamelCase("alreadyCamelCase", "_"));

        // empty input stays empty
        assertEquals("", StringUtilities.separatorToCamelCase("", "_"));

        // a missing (null or empty) separator is rejected
        try {
            StringUtilities.separatorToCamelCase("hello_world", "");
            fail("Expected an IllegalArgumentException for an empty separator");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), Matchers.is("Separator must be specified"));
        }

        try {
            StringUtilities.separatorToCamelCase("hello_world", null);
            fail("Expected an IllegalArgumentException for a null separator");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(), Matchers.is("Separator must be specified"));
        }
    }
}
