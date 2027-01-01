// Use this package and copy the imports your test needs.
package de.fhlintstone.utilities;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_toFirstLower_2_SBDTest {

    @Test
    public void testToFirstLower() {
        // empty string stays empty
        assertEquals("", StringUtilities.toFirstLower(""));

        // single character is converted to lower case
        assertEquals("a", StringUtilities.toFirstLower("A"));
        assertEquals("z", StringUtilities.toFirstLower("Z"));

        // first character becomes lower case, the rest stays untouched
        assertEquals("hello", StringUtilities.toFirstLower("Hello"));
        assertEquals("wORLD", StringUtilities.toFirstLower("WORLD"));
        assertEquals("Java", StringUtilities.toFirstLower("JAVA"));
        assertEquals("mOOC", StringUtilities.toFirstLower("mOOC"));

        // strings that already start with a lower case letter are unchanged
        assertEquals("string", StringUtilities.toFirstLower("string"));

        // characters other than letters are left alone
        assertEquals("1abc", StringUtilities.toFirstLower("1ABC"));
        assertEquals(" abc", StringUtilities.toFirstLower(" ABC"));
        assertEquals("_Value", StringUtilities.toFirstLower("_VALUE"));

        // umlauts / special characters
        assertEquals("äther", StringUtilities.toFirstLower("Äther"));
    }
}
