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
public class StringUtilities_toFirstLower_2_STest {

    @Test
    public void testToFirstLower() {
        // A fully upper-case word: only the first character is converted to lower case,
        // all remaining characters stay untouched.
        assertEquals("sTRING", StringUtilities.toFirstLower("STRING"));

        // A mixed-case word: the leading upper-case letter becomes lower case,
        // the rest of the string is kept exactly as it was.
        assertEquals("hELLO World", StringUtilities.toFirstLower("HELLO World"));

        // A single character: it is simply lower-cased.
        assertEquals("a", StringUtilities.toFirstLower("A"));

        // A string whose first character is already lower case must not be changed.
        String alreadyLower = "string";
        assertEquals(alreadyLower, StringUtilities.toFirstLower(alreadyLower));

        // The result must never be null for a non-null argument and must always
        // have the same length as the input.
        String result = StringUtilities.toFirstLower("mIXEDcase");
        assertNotNull(result);
        assertThat(result.length(), Matchers.equalTo("mIXEDcase".length()));
        assertThat(result, Matchers.startsWith("m"));
    }
}
