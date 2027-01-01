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
        // first character is upper case -> it has to be converted to lower case,
        // all remaining characters stay untouched
        assertEquals("string", StringUtilities.toFirstLower("String"));
        assertEquals("sTRING", StringUtilities.toFirstLower("STRING"));
        assertEquals("hello World", StringUtilities.toFirstLower("Hello World"));
        // only the very first character is lowered, the rest of the string stays untouched
        assertEquals("camelCaseString", StringUtilities.toFirstLower("CamelCaseString"));

        // first character already is lower case -> the input is returned unchanged
        assertEquals("string", StringUtilities.toFirstLower("string"));
        assertEquals("hELLO", StringUtilities.toFirstLower("hELLO"));

        // single character input
        assertEquals("a", StringUtilities.toFirstLower("A"));

        // input without a letter (no first character that could be lowered)
        assertEquals("123", StringUtilities.toFirstLower("123"));

        // the result is never null and keeps the length of the input
        String result = StringUtilities.toFirstLower("CamelCase");
        assertNotNull("toFirstLower must not return null", result);
        assertEquals("toFirstLower must not change the length", 9, result.length());
        assertThat(result, Matchers.is(Matchers.not(result.toUpperCase())));
    }
}
