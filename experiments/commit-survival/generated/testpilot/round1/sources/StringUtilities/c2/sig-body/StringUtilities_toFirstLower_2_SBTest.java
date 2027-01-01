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
// public static String toFirstLower(String input)
// public static String toFirstLower(String input) {
//         switch (input.length()) {
//             case 0:
//                 return "";
//             case 1:
//                 return input.toLowerCase();
//             default:
//                 return input.substring(0, 1).toLowerCase() + input.substring(1);
//         }
//     }
public class StringUtilities_toFirstLower_2_SBTest {

    @Test
    public void testToFirstLower() {
        // empty string stays empty
        assertEquals("", StringUtilities.toFirstLower(""));

        // single character is converted to lower case
        assertEquals("a", StringUtilities.toFirstLower("A"));
        assertEquals("z", StringUtilities.toFirstLower("Z"));
        assertEquals("5", StringUtilities.toFirstLower("5"));

        // first character of a longer string is lowered, the rest stays untouched
        assertEquals("hello", StringUtilities.toFirstLower("HELLO"));
        assertEquals("hELLO", StringUtilities.toFirstLower("hELLO"));
        assertEquals("Hello", StringUtilities.toFirstLower("Hello"));
        assertEquals("hello world", StringUtilities.toFirstLower("HELLO WORLD"));
        assertEquals("1abc", StringUtilities.toFirstLower("1ABC"));
        assertEquals("a b", StringUtilities.toFirstLower("A B"));

        // only the very first character is affected
        assertThat(StringUtilities.toFirstLower("Abcdef"), Matchers.is("abcdef"));
        assertThat(StringUtilities.toFirstLower("ABCdefGHI"), Matchers.is("aBCdefGHI"));

        // result length is unchanged
        String input = "Sample Text";
        String result = StringUtilities.toFirstLower(input);
        assertEquals(input.length(), result.length());
        assertEquals("sample Text", result);
    }
}
