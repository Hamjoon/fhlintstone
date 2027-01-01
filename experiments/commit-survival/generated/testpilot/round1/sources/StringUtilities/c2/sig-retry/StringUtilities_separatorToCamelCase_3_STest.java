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
        // A single separator between two words: the separator is dropped and the
        // following word starts with an upper case character.
        assertEquals("someString", StringUtilities.separatorToCamelCase("some_string", "_"));

        // Several separators: every following word is capitalised.
        assertEquals("someOtherStringHere",
                StringUtilities.separatorToCamelCase("some_other_string_here", "_"));

        // A different separator character works the same way.
        assertEquals("helloWorld", StringUtilities.separatorToCamelCase("hello-world", "-"));
        // "a" + "bB" -> "BB" + "bC" -> "BC" + "cc" -> "Cc"
        assertEquals("aBBBCCc", StringUtilities.separatorToCamelCase("a.bB.bC.cc", "."));

        // A string without the separator is returned unchanged.
        assertEquals("alreadyCamelCase",
                StringUtilities.separatorToCamelCase("alreadyCamelCase", "_"));

        // The result must never contain the separator any more.
        String result = StringUtilities.separatorToCamelCase("one_two_three", "_");
        assertThat(result, Matchers.not(Matchers.containsString("_")));
        assertThat(result, Matchers.is("oneTwoThree"));
    }
}
