package de.fhlintstone.generator.valueset;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.generator.GeneratorException;
import java.util.Arrays;
import java.util.Optional;
import java.util.regex.PatternSyntaxException;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link FilterCalculator}.
 *
 * <p>All behaviour of the calculator is reachable through the single public method
 * {@link IFilterCalculator#getMatchingConcepts(String, IConceptSetFilterComponentAccessor, ICodeSystemAccessor)},
 * therefore every test drives the private filter implementations through that entry point.</p>
 */
public class FilterCalculatorTest {

    private static final String VALUE_SET_URL = "http://fhlintstone.example.org/ValueSet/TestValueSet";

    private IFilterCalculator calculator;
    private ICodeSystemAccessor codeSystemAccessor;

    @Before
    public void setUp() {
        calculator = new FilterCalculator();
        codeSystemAccessor = Mockito.mock(ICodeSystemAccessor.class);
    }

    // ------------------------------------------------------------------------
    // getMatchingConcepts - validation of the filter component
    // ------------------------------------------------------------------------

    @Test
    public void testGetMatchingConceptsThrowsWhenOperatorIsMissing() throws Exception {
        final var filter = filterAccessor(null, "concept", "A");

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystemAccessor);
            fail("Expected a GeneratorException when the filter operator is missing");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("is invalid"));
        }
    }

    @Test
    public void testGetMatchingConceptsThrowsWhenPropertyIsMissing() throws Exception {
        final var filter = filterAccessor(FilterOperator.ISA, null, "A");

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystemAccessor);
            fail("Expected a GeneratorException when the filter property is missing");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("is invalid"));
        }
    }

    @Test
    public void testGetMatchingConceptsThrowsWhenValueIsMissing() throws Exception {
        final var filter = filterAccessor(FilterOperator.ISA, "concept", null);

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystemAccessor);
            fail("Expected a GeneratorException when the filter value is missing");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("is invalid"));
        }
    }

    // ------------------------------------------------------------------------
    // equal filter
    // ------------------------------------------------------------------------

    @Test
    public void testEqualFilterRejectsDesignationProperty() throws Exception {
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept("A")));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.EQUAL, "designation", "something"), codeSystemAccessor);
            fail("Expected a GeneratorException for an equal filter on designations");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("Equal filter on designations are currently not supported"));
        }
    }

    @Test
    public void testEqualFilterReturnsEmptyResultForEmptyCodeSystem() throws Exception {
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of());

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.EQUAL, "status", "active"), codeSystemAccessor);

        assertTrue("Expected an empty result but got " + result, result.isEmpty());
    }

    @Test
    public void testEqualFilterIgnoresPropertiesWithADifferentCode() throws Exception {
        final var concept = conceptWithProperties("A", property("other", primitive(PrimitiveDatatype.STRING)));
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.EQUAL, "status", "active"), codeSystemAccessor);

        assertTrue("Expected no matching concepts but got " + result, result.isEmpty());
    }

    @Test
    public void testEqualFilterIgnoresConceptsWithoutProperties() throws Exception {
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept("A")));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.EQUAL, "status", "active"), codeSystemAccessor);

        assertTrue("Expected no matching concepts but got " + result, result.isEmpty());
    }

    @Test
    public void testEqualFilterThrowsForNonPrimitivePropertyValue() throws Exception {
        final var concept = conceptWithProperties("A", property("status", Mockito.mock(ITypeAccessor.class)));
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.EQUAL, "status", "active"), codeSystemAccessor);
            fail("Expected a GeneratorException for a non primitive property value");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("Non-primitive values are not supported"));
        }
    }

    @Test
    public void testEqualFilterThrowsForUnsupportedDatatype() throws Exception {
        final var concept = conceptWithProperties("A", property("status", primitive(PrimitiveDatatype.CODE)));
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.EQUAL, "status", "active"), codeSystemAccessor);
            fail("Expected a GeneratorException for an unsupported property datatype");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(),
                    containsString("Currently only StringType and IntegerType are supported for filter"));
        }
    }

    @Test
    public void testEqualFilterThrowsForSearchSemanticsOnIntegerProperty() throws Exception {
        final var concept = conceptWithProperties("gt", primitive(PrimitiveDatatype.INTEGER));
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.EQUAL, "gt", "5"), codeSystemAccessor);
            fail("Expected a GeneratorException for search semantics on an integer property");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("Search semantics are currently not supported"));
        }
    }

    // ------------------------------------------------------------------------
    // is-a filter
    // ------------------------------------------------------------------------

    @Test
    public void testIsAFilterReturnsTheConceptAndAllItsDescendants() throws Exception {
        final var leaf = concept("C1a");
        final var child = conceptWithChildren("C1", leaf);
        final var root = conceptWithChildren("C", child);
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(root));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.ISA, "concept", "C"), codeSystemAccessor);

        assertThat(result, containsInAnyOrder(root, child, leaf));
    }

    @Test
    public void testIsAFilterReturnsEmptyResultForUnknownCode() throws Exception {
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept("A")));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.ISA, "concept", "unknown"), codeSystemAccessor);

        assertTrue("Expected an empty result but got " + result, result.isEmpty());
    }

    @Test
    public void testIsAFilterThrowsWhenPropertyIsNotConcept() throws Exception {
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept("A")));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.ISA, "code", "A"), codeSystemAccessor);
            fail("Expected a GeneratorException for an is-a filter on a non concept property");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("only allowed for property 'concept'"));
            assertThat(e.getMessage(), containsString("but provided 'code'"));
        }
    }

    // ------------------------------------------------------------------------
    // descendent-of filter
    // ------------------------------------------------------------------------

    @Test
    public void testDescendentOfFilterReturnsOnlyTheTransitiveChildren() throws Exception {
        final var leaf = concept("C1a");
        final var child = conceptWithChildren("C1", leaf);
        final var root = conceptWithChildren("C", child);
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(root));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.DESCENDENTOF, "concept", "C"), codeSystemAccessor);

        assertThat(result, containsInAnyOrder(child, leaf));
    }

    // ------------------------------------------------------------------------
    // is-not-a filter
    // ------------------------------------------------------------------------

    @Test
    public void testIsNotAFilterRemovesTheConceptAndItsDescendants() throws Exception {
        final var leaf = concept("A1a");
        final var child = conceptWithChildren("A1", leaf);
        final var root = conceptWithChildren("A", child);
        final var other = concept("B");
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(root, other));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.ISNOTA, "concept", "A"), codeSystemAccessor);

        assertThat(result, containsInAnyOrder(other));
    }

    // ------------------------------------------------------------------------
    // regex filter
    // ------------------------------------------------------------------------

    @Test
    public void testRegexFilterMatchesWholeConceptCodes() throws Exception {
        final var match = concept("ABC");
        final var noMatch = concept("XYZ");
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(match, noMatch));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.REGEX, "code", "A.*"), codeSystemAccessor);

        assertThat(result, containsInAnyOrder(match));
    }

    @Test
    public void testRegexFilterThrowsForInvalidRegex() throws Exception {
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept("A")));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.REGEX, "code", "[invalid"), codeSystemAccessor);
            fail("Expected a GeneratorException for an invalid regex");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("is not a valid regex"));
            assertTrue("Expected a PatternSyntaxException as cause",
                    e.getCause() instanceof PatternSyntaxException);
        }
    }

    @Test
    public void testRegexFilterRejectsDesignationProperty() throws Exception {
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept("A")));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.REGEX, "designation", ".*"), codeSystemAccessor);
            fail("Expected a GeneratorException for a regex filter on designations");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("Regex filter on designations are currently not supported"));
        }
    }

    @Test
    public void testRegexFilterOnPropertyIgnoresPropertiesWithADifferentCode() throws Exception {
        final var concept = conceptWithProperties("A", property("other", primitive(PrimitiveDatatype.STRING)));
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.REGEX, "status", "act.*"), codeSystemAccessor);

        assertTrue("Expected no matching concepts but got " + result, result.isEmpty());
    }

    @Test
    public void testRegexFilterOnPropertyThrowsForUnsupportedDatatype() throws Exception {
        final var concept = conceptWithProperties("A", property("status", primitive(PrimitiveDatatype.CODE)));
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.REGEX, "status", "act.*"), codeSystemAccessor);
            fail("Expected a GeneratorException for an unsupported property datatype");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(),
                    containsString("Currently only StringType and IntegerType are supported for filter"));
        }
    }

    // ------------------------------------------------------------------------
    // in / not-in filters
    // ------------------------------------------------------------------------

    @Test
    public void testInFilterReturnsEmptyWhenNoPropertyCodeMatches() throws Exception {
        final var concept = conceptWithProperties("A", property("other", primitive(PrimitiveDatatype.STRING)));
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.IN, "level", "1, 2 ,3"), codeSystemAccessor);

        assertTrue("Expected no matching concepts but got " + result, result.isEmpty());
    }

    @Test
    public void testInFilterThrowsForNonPrimitivePropertyValue() throws Exception {
        final var concept = conceptWithProperties("A", property("level", Mockito.mock(ITypeAccessor.class)));
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.IN, "level", "1,2"), codeSystemAccessor);
            fail("Expected a GeneratorException for a non primitive property value");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("Non-primitive values are not supported"));
        }
    }

    @Test
    public void testNotInFilterReturnsConceptsWithNonMatchingPropertyCode() throws Exception {
        final var concept = conceptWithProperties("A", property("status", primitive(PrimitiveDatatype.STRING)));
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.NOTIN, "level", "1, 2"), codeSystemAccessor);

        assertThat(result, containsInAnyOrder(concept));
    }

    @Test
    public void testNotInFilterThrowsForUnsupportedDatatype() throws Exception {
        final var concept = conceptWithProperties("A", property("level", primitive(PrimitiveDatatype.BOOLEAN)));
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.NOTIN, "level", "1,2"), codeSystemAccessor);
            fail("Expected a GeneratorException for an unsupported property datatype");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(),
                    containsString("Currently only StringType and IntegerType are supported for filter"));
        }
    }

    // ------------------------------------------------------------------------
    // generalizes filter
    // ------------------------------------------------------------------------

    @Test
    public void testGeneralizesFilterReturnsTheConceptAndAllItsParents() throws Exception {
        final var leaf = concept("C1a");
        final var child = conceptWithChildren("C1", leaf);
        final var root = conceptWithChildren("C", child);
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(root));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.GENERALIZES, "concept", "C1a"), codeSystemAccessor);

        assertThat(result, containsInAnyOrder(leaf, child, root));
    }

    @Test
    public void testGeneralizesFilterThrowsWhenPropertyIsNotConcept() throws Exception {
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept("A")));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.GENERALIZES, "version", "A"), codeSystemAccessor);
            fail("Expected a GeneratorException for a generalizes filter on a non concept property");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("only allowed for property 'concept'"));
        }
    }

    // ------------------------------------------------------------------------
    // child-of filter
    // ------------------------------------------------------------------------

    @Test
    public void testChildOfFilterReturnsOnlyDirectChildren() throws Exception {
        final var leaf = concept("C1a");
        final var child = conceptWithChildren("C1", leaf);
        final var root = conceptWithChildren("C", child);
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(root));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.CHILDOF, "concept", "C"), codeSystemAccessor);

        assertThat(result, containsInAnyOrder(child));
    }

    @Test
    public void testChildOfFilterThrowsWhenPropertyIsNotConcept() throws Exception {
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept("A")));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.CHILDOF, "code", "A"), codeSystemAccessor);
            fail("Expected a GeneratorException for a child-of filter on a non concept property");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("only allowed for property 'concept'"));
        }
    }

    // ------------------------------------------------------------------------
    // descendent-leaf filter
    // ------------------------------------------------------------------------

    @Test
    public void testDescendentLeafFilterReturnsOnlyLeafConcepts() throws Exception {
        final var leaf1 = concept("C1a");
        final var child = conceptWithChildren("C1", leaf1);
        final var leaf2 = concept("C2");
        final var root = conceptWithChildren("C", child, leaf2);
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(root));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.DESCENDENTLEAF, "concept", "C"), codeSystemAccessor);

        assertThat(result, containsInAnyOrder(leaf1, leaf2));
    }

    @Test
    public void testDescendentLeafFilterThrowsWhenPropertyIsNotConcept() throws Exception {
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept("A")));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.DESCENDENTLEAF, "display", "A"), codeSystemAccessor);
            fail("Expected a GeneratorException for a descendent-leaf filter on a non concept property");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("only allowed for property 'concept'"));
        }
    }

    // ------------------------------------------------------------------------
    // exists filter
    // ------------------------------------------------------------------------

    @Test
    public void testExistsFilterTrueReturnsOnlyConceptsWithTheProperty() throws Exception {
        final var withProperty = conceptWithProperties("A", property("status", primitive(PrimitiveDatatype.STRING)));
        final var withOtherProperty =
                conceptWithProperties("B", property("other", primitive(PrimitiveDatatype.STRING)));
        final var withoutProperty = concept("C");
        Mockito.when(codeSystemAccessor.getConcept())
                .thenReturn(ImmutableList.of(withProperty, withOtherProperty, withoutProperty));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.EXISTS, "status", "true"), codeSystemAccessor);

        assertThat(result, containsInAnyOrder(withProperty));
    }

    @Test
    public void testExistsFilterFalseReturnsConceptsWithoutTheProperty() throws Exception {
        final var withProperty = conceptWithProperties("A", property("status", primitive(PrimitiveDatatype.STRING)));
        final var withOtherProperty =
                conceptWithProperties("B", property("other", primitive(PrimitiveDatatype.STRING)));
        final var withoutProperty = concept("C");
        Mockito.when(codeSystemAccessor.getConcept())
                .thenReturn(ImmutableList.of(withProperty, withOtherProperty, withoutProperty));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.EXISTS, "status", "false"), codeSystemAccessor);

        // 'withoutProperty' has no property at all, therefore the property loop never adds it
        assertThat(result, containsInAnyOrder(withOtherProperty));
    }

    @Test
    public void testExistsFilterValueIsCaseInsensitive() throws Exception {
        final var withProperty = conceptWithProperties("A", property("status", primitive(PrimitiveDatatype.STRING)));
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(withProperty));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.EXISTS, "status", "TRUE"), codeSystemAccessor);

        assertThat(result, containsInAnyOrder(withProperty));
    }

    @Test
    public void testExistsFilterThrowsForInvalidValue() throws Exception {
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept("A")));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filterAccessor(FilterOperator.EXISTS, "status", "yes"), codeSystemAccessor);
            fail("Expected a GeneratorException for an invalid exists value");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("must be 'true' or 'false'"));
            assertThat(e.getMessage(), containsString("was 'yes'"));
        }
    }

    // ------------------------------------------------------------------------
    // common behaviour / edge cases
    // ------------------------------------------------------------------------

    @Test
    public void testConceptOnlyFiltersRejectAnyNonConceptProperty() throws Exception {
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(concept("A")));

        final var conceptOnlyOperators = ImmutableList.of(
                FilterOperator.ISA,
                FilterOperator.DESCENDENTOF,
                FilterOperator.ISNOTA,
                FilterOperator.GENERALIZES,
                FilterOperator.CHILDOF,
                FilterOperator.DESCENDENTLEAF);

        for (final var operator : conceptOnlyOperators) {
            try {
                calculator.getMatchingConcepts(VALUE_SET_URL,
                        filterAccessor(operator, "code", "A"), codeSystemAccessor);
                fail("Expected a GeneratorException for the operator " + operator);
            } catch (final GeneratorException e) {
                assertThat(e.getMessage(), containsString("only allowed for property 'concept'"));
            }
        }
    }

    @Test
    public void testConceptsWithoutACodeAreIgnored() throws Exception {
        final var withoutCode = concept(null);
        final var withCode = concept("A");
        Mockito.when(codeSystemAccessor.getConcept()).thenReturn(ImmutableList.of(withoutCode, withCode));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filterAccessor(FilterOperator.ISA, "concept", "A"), codeSystemAccessor);

        assertThat(result, containsInAnyOrder(withCode));
    }

    // ------------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------------

    private IConceptSetFilterComponentAccessor filterAccessor(final FilterOperator op, final String property,
            final String value) {
        final var accessor = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(accessor.getOp()).thenReturn(Optional.ofNullable(op));
        Mockito.when(accessor.getProperty()).thenReturn(Optional.ofNullable(property));
        Mockito.when(accessor.getValue()).thenReturn(Optional.ofNullable(value));
        return accessor;
    }

    private IConceptDefinitionComponentAccessor concept(final String code) {
        return buildConcept(code, ImmutableList.of());
    }

    private IConceptDefinitionComponentAccessor conceptWithChildren(final String code,
            final IConceptDefinitionComponentAccessor... children) {
        return buildConcept(code, ImmutableList.copyOf(Arrays.asList(children)));
    }

    private IConceptDefinitionComponentAccessor conceptWithProperties(final String code,
            final IConceptPropertyComponentAccessor... properties) {
        final var concept = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(concept.getChildConcept()).thenReturn(ImmutableList.of());
        Mockito.when(concept.getProperty()).thenReturn(ImmutableList.copyOf(Arrays.asList(properties)));
        return concept;
    }

    private IConceptDefinitionComponentAccessor buildConcept(final String code,
            final ImmutableList<IConceptDefinitionComponentAccessor> children) {
        final var concept = Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(concept.getChildConcept()).thenReturn(children);
        Mockito.when(concept.getProperty()).thenReturn(ImmutableList.of());
        return concept;
    }

    private IConceptPropertyComponentAccessor property(final String code, final ITypeAccessor value) {
        final var property = Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(property.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(property.getValue()).thenReturn(Optional.ofNullable(value));
        return property;
    }

    /**
     * A primitive property value without a stringified representation, so that the property can never
     * match a filter value.
     */
    private IPrimitiveTypeAccessor primitive(final PrimitiveDatatype type) throws UnsupportedTypeException {
        final var primitive = Mockito.mock(IPrimitiveTypeAccessor.class);
        Mockito.when(primitive.isType(type)).thenReturn(true);
        Mockito.when(primitive.getStringifiedValue()).thenReturn(Optional.empty());
        return primitive;
    }
}
