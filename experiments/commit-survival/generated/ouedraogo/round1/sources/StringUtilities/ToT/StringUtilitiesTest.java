
package de.fhlintstone.utilities;

import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit 4 tests for {@link StringUtilities}.
 *
 * <p>Covers the typical use cases, the boundaries of the
 * {@code switch (input.length())} branches, the iteration behaviour of the
 * separator loop and the two genuine error paths of the class.</p>
 */
public class StringUtilitiesTest {

    private static final String SEPARATOR_REQUIRED_MESSAGE = "Separator must be specified";

    // ==================================================================
    // toFirstUpper
    // ==================================================================

    @Test
    public void toFirstUpperUppercasesFirstLetterOfTypicalInput() {
        assertEquals("Hello world", StringUtilities.toFirstUpper("hello world"));
        assertEquals("HelloWorld", StringUtilities.toFirstUpper("helloWorld"));
        assertEquals("Value quantity", StringUtilities.toFirstUpper("value quantity"));
    }

    @Test
    public void toFirstUpperKeepsAllRemainingCharactersUntouched() {
        assertEquals("HELLO wORLD", StringUtilities.toFirstUpper("hELLO wORLD"));
        assertEquals("CamelCaseIsPreserved", StringUtilities.toFirstUpper("camelCaseIsPreserved"));
        assertEquals("Already ok", StringUtilities.toFirstUpper("Already ok"));
    }

    @Test
    public void toFirstUpperHandlesSingleCharacterInput() {
        // exercises the "case 1:" branch (whole-string toUpperCase)
        assertEquals("A", StringUtilities.toFirstUpper("a"));
        assertEquals("A", StringUtilities.toFirstUpper("A"));
        assertEquals("Z", StringUtilities.toFirstUpper("z"));
    }

    @Test
    public void toFirstUpperReturnsNonLetterStartsWithoutChange() {
        assertEquals("1", StringUtilities.toFirstUpper("1"));
        assertEquals(" ", StringUtilities.toFirstUpper(" "));
        assertEquals("-x", StringUtilities.toFirstUpper("-x"));
        assertEquals("_privateField", StringUtilities.toFirstUpper("_privateField"));
        assertEquals("2ndElement", StringUtilities.toFirstUpper("2ndElement"));
    }

    @Test
    public void toFirstUpperReturnsEmptyStringForEmptyInput() {
        // exercises the "case 0:" branch
        assertEquals("", StringUtilities.toFirstUpper(""));
        assertThat(StringUtilities.toFirstUpper(""), Matchers.is(Matchers.emptyString()));
    }

    @Test
    public void toFirstUpperSupportsUnicode() {
        assertEquals("Äpfel", StringUtilities.toFirstUpper("äpfel"));
        assertEquals("École", StringUtilities.toFirstUpper("école"));
    }

    @Test
    public void toFirstUpperIsIdempotent() {
        final String once = StringUtilities.toFirstUpper("hello world");
        assertEquals("Hello world", once);
        assertEquals(once, StringUtilities.toFirstUpper(once));
    }

    @Test
    public void toFirstUpperWithNullThrowsNullPointerException() {
        try {
            StringUtilities.toFirstUpper(null);
            fail("Expected NullPointerException because input.length() dereferences null");
        } catch (NullPointerException e) {
            assertNotNull(e);
        }
    }

    // ==================================================================
    // toFirstLower
    // ==================================================================

    @Test
    public void toFirstLowerLowercasesFirstLetterOfTypicalInput() {
        assertEquals("hello world", StringUtilities.toFirstLower("Hello world"));
        assertEquals("helloWorld", StringUtilities.toFirstLower("HelloWorld"));
        assertEquals("value quantity", StringUtilities.toFirstLower("Value quantity"));
    }

    @Test
    public void toFirstLowerKeepsAllRemainingCharactersUntouched() {
        assertEquals("hELLO wORLD", StringUtilities.toFirstLower("HELLO wORLD"));
        assertEquals("camelCaseIsPreserved", StringUtilities.toFirstLower("CamelCaseIsPreserved"));
        assertEquals("already ok", StringUtilities.toFirstLower("already ok"));
    }

    @Test
    public void toFirstLowerHandlesSingleCharacterInput() {
        assertEquals("a", StringUtilities.toFirstLower("A"));
        assertEquals("a", StringUtilities.toFirstLower("a"));
        assertEquals("z", StringUtilities.toFirstLower("Z"));
    }

    @Test
    public void toFirstLowerReturnsNonLetterStartsWithoutChange() {
        assertEquals("1", StringUtilities.toFirstLower("1"));
        assertEquals("_privateField", StringUtilities.toFirstLower("_privateField"));
        assertEquals("2ndElement", StringUtilities.toFirstLower("2ndElement"));
    }

    @Test
    public void toFirstLowerReturnsEmptyStringForEmptyInput() {
        assertEquals("", StringUtilities.toFirstLower(""));
        assertThat(StringUtilities.toFirstLower(""), Matchers.is(Matchers.emptyString()));
    }

    @Test
    public void toFirstLowerSupportsUnicode() {
        assertEquals("äpfel", StringUtilities.toFirstLower("Äpfel"));
        assertEquals("école", StringUtilities.toFirstLower("École"));
    }

    @Test
    public void toFirstLowerIsIdempotent() {
        final String once = StringUtilities.toFirstLower("HelloWorld");
        assertEquals("helloWorld", once);
        assertEquals(once, StringUtilities.toFirstLower(once));
    }

    @Test
    public void toFirstLowerWithNullThrowsNullPointerException() {
        try {
            StringUtilities.toFirstLower(null);
            fail("Expected NullPointerException because input.length() dereferences null");
        } catch (NullPointerException e) {
            assertNotNull(e);
        }
    }

    // ==================================================================
    // separatorToCamelCase - typical use cases
    // ==================================================================

    @Test
    public void separatorToCamelCaseConvertsSnakeCaseToCamelCase() {
        assertEquals("stringWithSeparatedWords",
                StringUtilities.separatorToCamelCase("string_with_separated_words", "_"));
        assertEquals("valueQuantity",
                StringUtilities.separatorToCamelCase("value_quantity", "_"));
        assertEquals("identifierSystem",
                StringUtilities.separatorToCamelCase("identifier_system", "_"));
    }

    @Test
    public void separatorToCamelCasePreservesExistingCapitalisation() {
        assertEquals("FHIRResourceType",
                StringUtilities.separatorToCamelCase("FHIR_resource_Type", "_"));
        assertEquals("oneTwoTHREE",
                StringUtilities.separatorToCamelCase("one_two_THREE", "_"));
    }

    @Test
    public void separatorToCamelCaseLeavesInputWithoutSeparatorUnchanged() {
        assertEquals("plainString", StringUtilities.separatorToCamelCase("plainString", "_"));
        assertEquals("stringWithSeparatedWords",
                StringUtilities.separatorToCamelCase("stringWithSeparatedWords", "_"));
    }

    @Test
    public void separatorToCamelCaseHandlesDigitsAsWordPart() {
        assertEquals("element2Test",
                StringUtilities.separatorToCamelCase("element_2_test", "_"));
    }

    // ==================================================================
    // separatorToCamelCase - boundaries of the removal loop
    // ==================================================================

    @Test
    public void separatorToCamelCaseReturnsEmptyStringForEmptyInput() {
        assertEquals("", StringUtilities.separatorToCamelCase("", "_"));
        assertThat(StringUtilities.separatorToCamelCase("", "_"), Matchers.is(Matchers.emptyString()));
    }

    @Test
    public void separatorToCamelCaseRemovesLeadingSeparator() {
        assertEquals("Leading", StringUtilities.separatorToCamelCase("_leading", "_"));
    }

    @Test
    public void separatorToCamelCaseRemovesTrailingSeparator() {
        assertEquals("trailing", StringUtilities.separatorToCamelCase("trailing_", "_"));
    }

    @Test
    public void separatorToCamelCaseCollapsesConsecutiveSeparators() {
        // the loop restarts after every replacement, so "a__b" ends up as "aB"
        assertEquals("aB", StringUtilities.separatorToCamelCase("a__b", "_"));
        assertEquals("snakeCaseExample",
                StringUtilities.separatorToCamelCase("snake__case_example", "_"));
    }

    @Test
    public void separatorToCamelCaseSupportsMultiCharacterSeparators() {
        assertEquals("alphaBetaGamma",
                StringUtilities.separatorToCamelCase("alpha--beta--gamma", "--"));
        assertEquals("aB", StringUtilities.separatorToCamelCase("a--b", "--"));
        assertEquals("A", StringUtilities.separatorToCamelCase("aaa", "aa"));
    }

    @Test
    public void separatorToCamelCaseDocumentsBehaviourForShortSegmentsAroundSeparators() {
        // "a--b--c": the left part keeps its original case, only the right part is upper-cased
        assertEquals("aBC", StringUtilities.separatorToCamelCase("a--b--c", "--"));
        // "_a_b_": leading, inner and trailing separator are all consumed
        assertEquals("AB", StringUtilities.separatorToCamelCase("_a_b_", "_"));
    }

    @Test
    public void separatorToCamelCaseIsIdempotent() {
        final String camel = StringUtilities.separatorToCamelCase("string_with_separated_words", "_");
        assertEquals("stringWithSeparatedWords", camel);
        assertEquals(camel, StringUtilities.separatorToCamelCase(camel, "_"));
    }

    // ==================================================================
    // separatorToCamelCase - error scenarios
    // ==================================================================

    @Test
    public void separatorToCamelCaseWithNullSeparatorThrowsIllegalArgument() {
        try {
            StringUtilities.separatorToCamelCase("string_with_words", null);
            fail("Expected IllegalArgumentException for a null separator");
        } catch (IllegalArgumentException e) {
            assertEquals(SEPARATOR_REQUIRED_MESSAGE, e.getMessage());
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }

    @Test
    public void separatorToCamelCaseWithEmptySeparatorThrowsIllegalArgument() {
        try {
            StringUtilities.separatorToCamelCase("string_with_words", "");
            fail("Expected IllegalArgumentException for an empty separator");
        } catch (IllegalArgumentException e) {
            assertEquals(SEPARATOR_REQUIRED_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void separatorToCamelCaseRejectsInvalidSeparatorEvenForEmptyInput() {
        try {
            StringUtilities.separatorToCamelCase("", "");
            fail("Expected IllegalArgumentException even when the input is empty");
        } catch (IllegalArgumentException e) {
            assertEquals(SEPARATOR_REQUIRED_MESSAGE, e.getMessage());
        }
    }

    @Test
    public void separatorToCamelCaseWithNullInputThrowsNullPointerException() {
        try {
            StringUtilities.separatorToCamelCase(null, "_");
            fail("Expected NullPointerException because temp.indexOf(separator) dereferences null");
        } catch (NullPointerException e) {
            assertNotNull(e);
        }
    }
}

