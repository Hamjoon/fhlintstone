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
public class StringUtilities_toFirstUpper_1_STest {

    @Test
    public void testToFirstUpper() {
        // a leading lower case letter is converted to its upper case equivalent
        assertEquals("Hello", StringUtilities.toFirstUpper("hello"));

        // a single character is capitalised as well
        assertEquals("A", StringUtilities.toFirstUpper("a"));

        // a string that already starts with an upper case letter stays unchanged
        assertEquals("Hello", StringUtilities.toFirstUpper("Hello"));

        // only the first character is modified, the rest of the string keeps its case
        assertEquals("Hello world, this is a TEST",
                StringUtilities.toFirstUpper("hello world, this is a TEST"));

        // umlauts / special characters are handled by the character conversion
        assertEquals("Ärger", StringUtilities.toFirstUpper("ärger"));

        // the original argument is not modified
        String original = "hello";
        String result = StringUtilities.toFirstUpper(original);
        assertEquals("hello", original);
        assertNotSame(original, result);
    }
}
