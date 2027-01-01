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
        // an upper case first letter is translated into its lower case equivalent,
        // everything else stays untouched
        assertEquals("hello World", StringUtilities.toFirstLower("Hello World"));
        assertEquals("fHINTSTONE", StringUtilities.toFirstLower("FHINTSTONE"));
        assertEquals("tO_FIRST_LOWER", StringUtilities.toFirstLower("TO_FIRST_LOWER"));

        // a first letter that already is in lower case is not modified
        assertEquals("hello", StringUtilities.toFirstLower("hello"));
        assertEquals("hello World", StringUtilities.toFirstLower("hello World"));

        // a single character is handled as well
        assertEquals("a", StringUtilities.toFirstLower("A"));
        assertEquals("z", StringUtilities.toFirstLower("z"));

        // a first character without a letter case (e.g. a digit) is kept as it is
        assertEquals("1stClass", StringUtilities.toFirstLower("1stClass"));

        // the result always starts with a lower case letter and keeps the remaining length
        String result = StringUtilities.toFirstLower("StringUtilities");
        assertTrue(result.length() == "StringUtilities".length());
        assertThat(result, Matchers.is("stringUtilities"));
        assertThat(result.charAt(0), Matchers.is(Matchers.equalTo('s')));
        assertThat(result, Matchers.startsWith("s"));
        assertThat(result, Matchers.not(Matchers.containsString("S")));
    }
}
