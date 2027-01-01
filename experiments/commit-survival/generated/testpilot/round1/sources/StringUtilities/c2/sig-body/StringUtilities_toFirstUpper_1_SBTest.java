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

        // single character is upper-cased completely
        assertEquals("A", StringUtilities.toFirstUpper("a"));
        assertEquals("Z", StringUtilities.toFirstUpper("z"));
        assertEquals("A", StringUtilities.toFirstUpper("A"));

        // first character is upper-cased, the rest stays untouched
        assertEquals("Hello", StringUtilities.toFirstUpper("hello"));
        assertEquals("Hello", StringUtilities.toFirstUpper("hELLO"));
        assertEquals("World", StringUtilities.toFirstUpper("world"));
        assertEquals("Hello world", StringUtilities.toFirstUpper("hello world"));

        // non letter first character remains unchanged
        assertEquals("1abc", StringUtilities.toFirstUpper("1abc"));
        assertEquals(" abc", StringUtilities.toFirstUpper(" abc"));

        // umlauts / special characters are handled by toUpperCase
        assertEquals("Äpfel", StringUtilities.toFirstUpper("äpfel"));
        assertEquals("Étage", StringUtilities.toFirstUpper("étage"));

        // two character input
        assertEquals("AB", StringUtilities.toFirstUpper("ab"));

        // result must not be null and the original value must not be modified
        String original = "jUnit";
        String result = StringUtilities.toFirstUpper(original);
        assertThat(result, Matchers.notNullValue());
        assertEquals("JUnit", result);
        assertEquals("jUnit", original);
    }
}
