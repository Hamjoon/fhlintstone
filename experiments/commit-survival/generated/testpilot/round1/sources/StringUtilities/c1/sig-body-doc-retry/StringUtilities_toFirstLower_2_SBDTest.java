package de.fhlintstone.utilities;

import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_toFirstLower_2_SBDTest {

    @Test
    public void testToFirstLower() {
        // empty string stays empty (length 0 branch)
        assertEquals("", StringUtilities.toFirstLower(""));

        // single character is only lower cased (length 1 branch)
        assertEquals("a", StringUtilities.toFirstLower("A"));
        assertEquals("z", StringUtilities.toFirstLower("z"));
        assertEquals("7", StringUtilities.toFirstLower("7"));

        // first character is lower cased, the rest stays untouched (default branch)
        assertEquals("stringUtilities", StringUtilities.toFirstLower("StringUtilities"));
        assertEquals("string", StringUtilities.toFirstLower("String"));
        assertEquals("aBcDeF", StringUtilities.toFirstLower("aBcDeF"));

        // only the very first character is changed, remaining upper case letters are kept
        assertEquals("hELLO", StringUtilities.toFirstLower("HELLO"));
        assertEquals("hELLO world", StringUtilities.toFirstLower("HELLO world"));

        // leading non letter characters are not modified
        assertEquals("1abc", StringUtilities.toFirstLower("1abc"));
        assertEquals(" abc", StringUtilities.toFirstLower(" abc"));
        assertEquals("_Value", StringUtilities.toFirstLower("_Value"));

        // already lower case input is returned unchanged
        assertEquals("alreadyLower", StringUtilities.toFirstLower("alreadyLower"));

        // result is never null and keeps the original length
        String result = StringUtilities.toFirstLower("SomeLongCamelCaseName");
        assertNotNull(result);
        assertEquals("SomeLongCamelCaseName".length(), result.length());
        assertThat(result, Matchers.startsWith("s"));
    }
}
