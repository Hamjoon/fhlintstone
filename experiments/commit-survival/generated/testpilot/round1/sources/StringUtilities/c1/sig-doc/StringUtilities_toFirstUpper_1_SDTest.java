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
public class StringUtilities_toFirstUpper_1_SDTest {

    @Test
    public void testToFirstUpper() {
        // a lower case first character is converted to upper case
        assertEquals("Hello world", StringUtilities.toFirstUpper("hello world"));

        // only the very first character is modified, the rest stays untouched
        assertEquals("HELLO wORLD", StringUtilities.toFirstUpper("hELLO wORLD"));

        // a value that already starts with an upper case character is returned unchanged
        assertEquals("Hello world", StringUtilities.toFirstUpper("Hello world"));

        // single character input
        assertEquals("A", StringUtilities.toFirstUpper("a"));
        assertEquals("A", StringUtilities.toFirstUpper("A"));

        // the method is static and does not modify the given instance/state
        assertThat(StringUtilities.toFirstUpper("jUnit"), Matchers.is("JUnit"));
        assertNotSame("jUnit", StringUtilities.toFirstUpper("jUnit"));

        // a string whose first character is not a letter keeps its first character
        assertEquals("1st try", StringUtilities.toFirstUpper("1st try"));
    }
}
