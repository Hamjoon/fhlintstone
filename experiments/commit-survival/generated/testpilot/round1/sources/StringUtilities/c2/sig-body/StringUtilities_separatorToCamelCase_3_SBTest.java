// Use this package and copy the imports your test needs.
package de.fhlintstone.utilities;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_separatorToCamelCase_3_SBTest {

    @Test
    public void testSeparatorToCamelCase() {
        // a single separator: the part behind it starts with an upper case letter
        assertThat(StringUtilities.separatorToCamelCase("hello_world", "_"),
                Matchers.is("helloWorld"));

        // several separators are removed one after another
        assertThat(StringUtilities.separatorToCamelCase("hello_world_of_everyone", "_"),
                Matchers.is("helloWorldOfEveryone"));

        // another separator character works the same way
        assertThat(StringUtilities.separatorToCamelCase("no-separator-here", "-"),
                Matchers.is("noSeparatorHere"));

        // if the separator does not occur at all the input is returned unchanged
        assertThat(StringUtilities.separatorToCamelCase("alreadyCamelCase", "_"),
                Matchers.is("alreadyCamelCase"));

        // an empty separator is rejected
        try {
            StringUtilities.separatorToCamelCase("hello_world", "");
            fail("An empty separator must be rejected with an IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.is("Separator must be specified"));
        }

        // a null separator is rejected as well
        try {
            StringUtilities.separatorToCamelCase("hello_world", null);
            fail("A null separator must be rejected with an IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.is("Separator must be specified"));
        }
    }
}
