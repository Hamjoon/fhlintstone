// Use this package and copy the imports your test needs.
package de.fhlintstone.utilities;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_toFirstUpper_1_SBDTest {

    @Test
    public void testToFirstUpper() {
        // empty string stays empty
        assertEquals("", StringUtilities.toFirstUpper(""));

        // single character is converted to upper case
        assertEquals("A", StringUtilities.toFirstUpper("a"));
        assertEquals("Z", StringUtilities.toFirstUpper("z"));

        // first letter of a longer string is upper cased, the rest stays untouched
        assertEquals("Hello", StringUtilities.toFirstUpper("hello"));
        assertEquals("Hello world", StringUtilities.toFirstUpper("hello world"));
        assertEquals("Java", StringUtilities.toFirstUpper("jAVa"));

        // already upper cased strings are returned unchanged
        assertEquals("Hello", StringUtilities.toFirstUpper("Hello"));

        // strings that do not start with a letter are returned unchanged
        assertEquals("1abc", StringUtilities.toFirstUpper("1abc"));
        assertEquals(" abc", StringUtilities.toFirstUpper(" abc"));

        // the original string must not be modified
        String original = "hello";
        StringUtilities.toFirstUpper(original);
        assertEquals("hello", original);
    }
}
