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
public class StringUtilities_toFirstLower_2_SDTest {

    @Test
    public void testToFirstLower() {
        // already lower case at position 0 -> unchanged
        assertEquals("hello", StringUtilities.toFirstLower("hello"));

        // upper case first letter -> only that letter is converted
        assertEquals("hello", StringUtilities.toFirstLower("Hello"));
        assertEquals("hELLO", StringUtilities.toFirstLower("HELLO"));
        assertEquals("h", StringUtilities.toFirstLower("H"));

        // remaining characters keep their original case
        assertEquals("hELLO world", StringUtilities.toFirstLower("HELLO world"));
        // the first character is a digit, so nothing is converted
        assertEquals("1Hello", StringUtilities.toFirstLower("1Hello"));

        // empty string stays empty
        assertEquals("", StringUtilities.toFirstLower(""));

        // hamcrest style verification
        assertThat(StringUtilities.toFirstLower("World"), Matchers.is("world"));
        assertThat(StringUtilities.toFirstLower("mRd"), Matchers.equalTo("mrD"));
    }
}
