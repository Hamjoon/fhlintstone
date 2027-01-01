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
//      * @return the input string with the first letter in lower case
//      */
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
public class StringUtilities_toFirstLower_2_SBDTest {

    @Test
    public void testToFirstLower() {
        // empty string stays empty (length 0 branch)
        assertEquals("", StringUtilities.toFirstLower(""));

        // single character is only lower cased (length 1 branch)
        assertEquals("a", StringUtilities.toFirstLower("A"));
        assertEquals("z", StringUtilities.toFirstLower("z"));
        assertEquals("7", StringUtilities.toFirstLower("7"));

        // first character is lower cased, the rest stays untouched (default branch)
        assertEquals("stringUtilities", StringUtilities.toFirstLower("StringUtilities"));
        assertEquals("s", StringUtilities.toFirstLower("String"));
        assertEquals("aBcDeF", StringUtilities.toFirstLower("aBcDeF"));

        // only the very first character is changed, remaining upper case letters are kept
        assertEquals("hELLO", StringUtilities.toFirstLower("HELLO"));
        assertEquals("hELLO world", StringUtilities.toFirstLower("HELLO world"));

        // leading non letter characters are not modified
        assertEquals("1abc", StringUtilities.toFirstLower("1abc"));
        assertEquals(" abc", StringUtilities.toFirstLower(" abc"));
        assertEquals("_Value", StringUtilities.toFirstLower("_Value"));

        // already lower case input is returned unchanged
        assertEquals("alreadyLower", StringUtilities.toFirstLower("alreadyLower"));

        // result is never null and keeps the original length
        String result = StringUtilities.toFirstLower("SomeLongCamelCaseName");
        assertNotNull(result);
        assertEquals("SomeLongCamelCaseName".length(), result.length());
        assertThat(result, Matchers.startsWith("s"));
    }
}
