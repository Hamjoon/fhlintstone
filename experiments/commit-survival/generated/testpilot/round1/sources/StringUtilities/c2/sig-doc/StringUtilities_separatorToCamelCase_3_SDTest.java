package de.fhlintstone.utilities;

import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_separatorToCamelCase_3_SDTest {

    @Test
    public void testSeparatorToCamelCase() {
        // Documented example: underscores are removed and following words are capitalized.
        assertEquals("stringWithSeparatedWords",
                StringUtilities.separatorToCamelCase("string_with_separated_words", "_"));

        // A different separator works the same way.
        assertEquals("fooBarBaz",
                StringUtilities.separatorToCamelCase("foo-bar-baz", "-"));

        // When the separator does not occur, the input is returned unchanged.
        assertEquals("noSeparator",
                StringUtilities.separatorToCamelCase("noSeparator", "_"));

        // A single word with no separator stays as-is.
        assertEquals("hello",
                StringUtilities.separatorToCamelCase("hello", "_"));
    }
}
