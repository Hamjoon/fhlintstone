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
//      * @param input the input string to translate
//      * @return the input string with the first letter in upper case
//      */
// de.fhlintstone.utilities.StringUtilities
// public static String toFirstUpper(String input)
// public static String toFirstUpper(String input) {
//         switch (input.length()) {
//             case 0:
//                 return "";
//             case 1:
//                 return input.toUpperCase();
//             default:
//                 return input.substring(0, 1).toUpperCase() + input.substring(1);
//         }
//     }
public class StringUtilities_toFirstUpper_1_SBDTest {

    @Test
    public void testToFirstUpper() {
        // empty string is returned unchanged
        assertEquals("", StringUtilities.toFirstUpper(""));

        // a single character is upper cased
        assertEquals("A", StringUtilities.toFirstUpper("a"));
        assertEquals("Z", StringUtilities.toFirstUpper("z"));

        // a single character that already is upper cased stays the same
        assertEquals("A", StringUtilities.toFirstUpper("A"));

        // the first character of a longer string is upper cased,
        // the remaining characters keep their original case
        assertEquals("Hello world", StringUtilities.toFirstUpper("hello world"));
        assertEquals("Hello", StringUtilities.toFirstUpper("Hello"));
        assertEquals("hELLO", StringUtilities.toFirstUpper("hELLO"));
        assertEquals("mIxEd CaSe", StringUtilities.toFirstUpper("mIxEd CaSe"));

        // a character that has no upper case variant is left untouched
        assertEquals("1abc", StringUtilities.toFirstUpper("1abc"));
        assertEquals(" abc", StringUtilities.toFirstUpper(" abc"));

        // the result is a new string, the input is not modified
        String input = "jUnit";
        String result = StringUtilities.toFirstUpper(input);
        assertEquals("JUnit", result);
        assertEquals("jUnit", input);
        assertNotSame(input, result);

        // the result is never null
        assertThat(StringUtilities.toFirstUpper("test"), Matchers.notNullValue(String.class));
    }
}
