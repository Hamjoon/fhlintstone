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
//      * Converts a string_with_separated_words into a stringWithSeparatedWords.
//      *
//      * @param input     the input string to translate
//      * @param separator the separator to remove
//      * @return the translated string
//      */
// de.fhlintstone.utilities.StringUtilities
// public static String separatorToCamelCase(String input, String separator)
public class StringUtilities_separatorToCamelCase_3_SDTest {

    @Test
    public void testSeparatorToCamelCase() {
        // documented example: underscore separated words become camel case
        assertEquals("stringWithSeparatedWords",
                StringUtilities.separatorToCamelCase("string_with_separated_words", "_"));

        // the same conversion works with any other separator
        assertEquals("someOtherValue",
                StringUtilities.separatorToCamelCase("some-other-value", "-"));

        // the resulting camel case string must not contain the separator anymore
        String result = StringUtilities.separatorToCamelCase("a_b_c_d", "_");
        assertThat(result, Matchers.not(Matchers.containsString("_")));
        assertThat(result, Matchers.is("aBCD"));

        // the translation does not modify the passed in arguments
        String input = "another_test_string";
        String separator = "_";
        StringUtilities.separatorToCamelCase(input, separator);
        assertEquals("another_test_string", input);
        assertEquals("_", separator);
    }
}
