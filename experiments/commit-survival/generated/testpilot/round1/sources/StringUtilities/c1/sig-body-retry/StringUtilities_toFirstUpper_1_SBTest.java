package de.fhlintstone.utilities;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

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
public class StringUtilities_toFirstUpper_1_SBTest {

    @Test
    public void testToFirstUpper() {
        // empty string stays empty
        assertEquals("", StringUtilities.toFirstUpper(""));

        // single character is uppercased completely
        assertEquals("A", StringUtilities.toFirstUpper("a"));
        assertEquals("Z", StringUtilities.toFirstUpper("z"));
        assertEquals("7", StringUtilities.toFirstUpper("7"));

        // first character of a longer string is uppercased, the rest stays untouched
        assertEquals("Hello", StringUtilities.toFirstUpper("hello"));
        assertEquals("Hello world", StringUtilities.toFirstUpper("hello world"));
        assertEquals("HELLO WORLD", StringUtilities.toFirstUpper("hELLO WORLD"));
        assertEquals("ABC", StringUtilities.toFirstUpper("aBC"));

        // strings that already start with an upper case letter are returned unchanged
        assertEquals("Hello", StringUtilities.toFirstUpper("Hello"));
        assertEquals("Two words", StringUtilities.toFirstUpper("Two words"));

        // leading non-letter characters are not modified
        assertEquals("  hello", StringUtilities.toFirstUpper("  hello"));
        assertEquals("-hello", StringUtilities.toFirstUpper("-hello"));
        assertEquals("123abc", StringUtilities.toFirstUpper("123abc"));

        // the original argument must not be modified
        String original = "hello";
        String result = StringUtilities.toFirstUpper(original);
        assertEquals("Hello", result);
        assertEquals("hello", original);
    }
}
