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
// public static String separatorToCamelCase(String input, String separator)
public class StringUtilities_separatorToCamelCase_3_STest {

    @Test
    public void testSeparatorToCamelCase() {
        // every separator is replaced by the capitalised first letter of the following part
        assertEquals("someRandomString",
                StringUtilities.separatorToCamelCase("some_random_string", "_"));

        // works with any separator, not only the underscore
        assertEquals("helloWorldAgain",
                StringUtilities.separatorToCamelCase("hello-world-again", "-"));

        // a single separator only affects the following part
        assertEquals("oneTwo",
                StringUtilities.separatorToCamelCase("one_two", "_"));

        // a string without any separator is returned unchanged
        assertEquals("alreadyCamelCase",
                StringUtilities.separatorToCamelCase("alreadyCamelCase", "_"));

        // a single word without separator is returned unchanged
        assertEquals("word",
                StringUtilities.separatorToCamelCase("word", "_"));

        // the result never contains the separator any more
        assertThat(StringUtilities.separatorToCamelCase("a_b_c_d", "_"),
                Matchers.not(Matchers.containsString("_")));

        // the result starts with a lower case letter (as the input did)
        assertThat(StringUtilities.separatorToCamelCase("some_random_string", "_"),
                Matchers.startsWith("s"));

        // the input string is not modified by the call
        String input = "some_random_string";
        StringUtilities.separatorToCamelCase(input, "_");
        assertEquals("some_random_string", input);
    }
}
