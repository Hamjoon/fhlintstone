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
        // a leading lower case letter is converted to its upper case form,
        // the remaining characters stay untouched
        assertEquals("Hello", StringUtilities.toFirstUpper("hello"));
        assertThat(StringUtilities.toFirstUpper("hello"), Matchers.is("Hello"));

        // a single character is upper cased as well
        assertEquals("A", StringUtilities.toFirstUpper("a"));

        // a value that already starts with an upper case letter is returned unchanged
        assertEquals("Hello", StringUtilities.toFirstUpper("Hello"));
        assertEquals("Hello World", StringUtilities.toFirstUpper("Hello World"));

        // only the first character is affected, the rest of the string is kept as it is
        assertEquals("HELLO", StringUtilities.toFirstUpper("hELLO"));
        assertEquals("Hello world", StringUtilities.toFirstUpper("hello world"));

        // a leading non letter character cannot be upper cased and is kept
        assertEquals("1abc", StringUtilities.toFirstUpper("1abc"));
        assertEquals(" hello", StringUtilities.toFirstUpper(" hello"));

        // the method must not modify the passed in value
        String input = "hello";
        String result = StringUtilities.toFirstUpper(input);
        assertEquals("hello", input);
        assertNotSame("Hello", input);
        assertEquals("Hello", result);
    }
}
