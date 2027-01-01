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

        // single character is converted completely
        assertEquals("a", StringUtilities.toFirstLower("A"));
        assertEquals("z", StringUtilities.toFirstLower("Z"));
        assertEquals("7", StringUtilities.toFirstLower("7"));

        // only the first character is lowercased, the rest keeps its case
        assertEquals("hello", StringUtilities.toFirstLower("Hello"));
        assertEquals("hello World", StringUtilities.toFirstLower("Hello World"));
        assertEquals("hELLO wORLD", StringUtilities.toFirstLower("HELLO WORLD"));
        assertEquals("aBcDeF", StringUtilities.toFirstLower("AbCdEf"));

        // strings whose first character is already lowercase are returned unchanged
        assertEquals("already", StringUtilities.toFirstLower("already"));
        assertEquals("lowercase text", StringUtilities.toFirstLower("lowercase text"));

        // first character is not a letter -> result is unchanged
        assertEquals("1st try", StringUtilities.toFirstLower("1st try"));
        assertEquals("_private", StringUtilities.toFirstLower("_private"));

        // two characters
        assertEquals("ab", StringUtilities.toFirstLower("AB"));

        // the original argument must not be modified
        String original = "MixedCase";
        String result = StringUtilities.toFirstLower(original);
        assertEquals("mixedCase", result);
        assertEquals("MixedCase", original);

        // convenient matcher based assertions
        assertThat(StringUtilities.toFirstLower("CamelCase"), Matchers.is("camelCase"));
        assertThat(StringUtilities.toFirstLower(""), Matchers.is(Matchers.emptyString()));
    }
}
