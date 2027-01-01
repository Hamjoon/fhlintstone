package de.fhlintstone.utilities;

import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class StringUtilities_toFirstUpper_1_SDTest {

    @Test
    public void testToFirstUpper() {
        // first character in lower case -> should be converted to upper case
        assertEquals("Hello world", StringUtilities.toFirstUpper("hello world"));

        // single character
        assertEquals("A", StringUtilities.toFirstUpper("a"));

        // first character already in upper case -> unchanged
        assertEquals("Hello", StringUtilities.toFirstUpper("Hello"));

        // remaining characters are not modified
        assertEquals("ABC def", StringUtilities.toFirstUpper("aBC def"));

        // digits / special characters in front stay untouched
        assertEquals("123abc", StringUtilities.toFirstUpper("123abc"));
    }
}
