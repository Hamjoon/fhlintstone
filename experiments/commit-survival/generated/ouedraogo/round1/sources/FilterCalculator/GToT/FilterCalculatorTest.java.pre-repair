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
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.generator.GeneratorException;
import java.util.Optional;
import java.util.regex.PatternSyntaxException;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * JUnit 4 test suite for {@link FilterCalculator}.
 *
 * <p>Only two members of the class are public:
 * <ul>
 *   <li>{@code public FilterCalculator()}</li>
 *   <li>{@code public ImmutableList<IConceptDefinitionComponentAccessor> getMatchingConcepts(
 *       String, IConceptSetFilterComponentAccessor, ICodeSystemAccessor) throws GeneratorException}</li>
 * </ul>
 * Every private {@code calculate*Filter} routine is therefore exercised through
 * {@code getMatchingConcepts} by varying the {@link FilterOperator} of the filter.
 */
public class FilterCalculatorTest {

    private static final String VALUE_SET_URL = "http://example.org/fhir/ValueSet/test-codes";

    private FilterCalculator calculator;

    @Before
    public void setUp() {
        calculator = new FilterCalculator();
    }

    // ----------------------------------------------------------------------------------
    // Public method: FilterCalculator()
    // ----------------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesFilterCalculator() {
        final FilterCalculator instance = new FilterCalculator();

        assertNotNull("A freshly constructed FilterCalculator must not be null", instance);
        assertTrue("FilterCalculator must implement IFilterCalculator",
                instance instanceof IFilterCalculator);
    }

    // ----------------------------------------------------------------------------------
    // Public method: getMatchingConcepts(...) - happy paths (one per filter operator)
    // ----------------------------------------------------------------------------------

    @Test
    public void testGetMatchingConceptsWithEqualFilterOnStringProperty() throws Exception {
        final var matching = concept("1",
                ImmutableList.of(property("code", "xyz"), property("code", "abc")));
        final var other = concept("2", ImmutableList.of(property("code", "nope")));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.EQUAL, "code", "abc"),
                codeSystem(ImmutableList.of(matching, other)));

        assertThat("Only the concept with the matching property value is returned",
                result, contains(matching));
    }

    @Test
    public void testGetMatchingConceptsWithEqualFilterOnIntegerProperty() throws Exception {
        final var matching = concept("1",
                ImmutableList.of(property("version", PrimitiveDatatype.INTEGER, "42")));
        final var other = concept("2",
                ImmutableList.of(property("version", PrimitiveDatatype.INTEGER, "7")));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.EQUAL, "version", "42"),
                codeSystem(ImmutableList.of(matching, other)));

        assertThat(result, contains(matching));
    }

    @Test
    public void testGetMatchingConceptsWithEqualFilterReturnsEmptyListWhenNothingMatches()
            throws Exception {
        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.EQUAL, "code", "does-not-exist"),
                codeSystem(ImmutableList.of(concept("1", ImmutableList.of(property("code", "abc"))))));

        assertThat("No concept matches, therefore the result must be empty", result, empty());
    }

    @Test
    public void testGetMatchingConceptsWithIsAFilterReturnsConceptAndAllDescendants()
            throws Exception {
        final var grandChild = concept("grand");
        final var child = concept("child", ImmutableList.of(), ImmutableList.of(grandChild));
        final var parent = concept("parent", ImmutableList.of(), ImmutableList.of(child));
        final var unrelated = concept("unrelated");

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.ISA, "concept", "parent"),
                codeSystem(ImmutableList.of(parent, unrelated)));

        assertThat("is-a returns the concept plus all transitive children",
                result, containsInAnyOrder(parent, child, grandChild));
    }

    @Test
    public void testGetMatchingConceptsWithDescendentOfFilterExcludesTheConceptItself()
            throws Exception {
        final var grandChild = concept("grand");
        final var child = concept("child", ImmutableList.of(), ImmutableList.of(grandChild));
        final var parent = concept("parent", ImmutableList.of(), ImmutableList.of(child));
        final var unrelated = concept("unrelated");

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.DESCENDENTOF, "concept", "parent"),
                codeSystem(ImmutableList.of(parent, unrelated)));

        assertThat("descendent-of returns only the transitive children",
                result, containsInAnyOrder(child, grandChild));
    }

    @Test
    public void testGetMatchingConceptsWithIsNotAFilterRemovesConceptAndDescendants()
            throws Exception {
        final var grandChild = concept("grand");
        final var child = concept("child", ImmutableList.of(), ImmutableList.of(grandChild));
        final var parent = concept("parent", ImmutableList.of(), ImmutableList.of(child));
        final var unrelated = concept("unrelated");
        final var otherTopLevel = concept("other");

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.ISNOTA, "concept", "parent"),
                codeSystem(ImmutableList.of(parent, unrelated, otherTopLevel)));

        assertThat("is-not-a removes the concept and its whole subtree",
                result, containsInAnyOrder(unrelated, otherTopLevel));
    }

    @Test
    public void testGetMatchingConceptsWithRegexFilterOnCode() throws Exception {
        final var matching = concept("abc-1");
        final var other = concept("xyz-1");

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.REGEX, "code", "abc-.*"),
                codeSystem(ImmutableList.of(matching, other)));

        assertThat(result, contains(matching));
    }

    @Test
    public void testGetMatchingConceptsWithRegexFilterOnProperty() throws Exception {
        final var matching = concept("1", ImmutableList.of(property("code", "alpha-42")));
        final var other = concept("2", ImmutableList.of(property("code", "beta-42")));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.REGEX, "code", "alpha-\\d+"),
                codeSystem(ImmutableList.of(matching, other)));

        assertThat(result, contains(matching));
    }

    @Test
    public void testGetMatchingConceptsWithInFilterHandlesCommaAndBlanks() throws Exception {
        final var alpha = concept("1", ImmutableList.of(property("code", "alpha")));
        final var beta = concept("2", ImmutableList.of(property("code", "beta")));
        final var gamma = concept("3", ImmutableList.of(property("code", "gamma")));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.IN, "code", " alpha , beta "),
                codeSystem(ImmutableList.of(alpha, beta, gamma)));

        assertThat("Surrounding blanks around the comma are trimmed away",
                result, containsInAnyOrder(alpha, beta));
    }

    @Test
    public void testGetMatchingConceptsWithNotInFilterHandlesCommaAndBlanks() throws Exception {
        final var alpha = concept("1", ImmutableList.of(property("code", "alpha")));
        final var beta = concept("2", ImmutableList.of(property("code", "beta")));
        final var gamma = concept("3", ImmutableList.of(property("code", "gamma")));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.NOTIN, "code", "alpha,beta"),
                codeSystem(ImmutableList.of(alpha, beta, gamma)));

        assertThat(result, contains(gamma));
    }

    @Test
    public void testGetMatchingConceptsWithGeneralizesFilterReturnsConceptAndParents()
            throws Exception {
        final var grandChild = concept("grand");
        final var child = concept("child", ImmutableList.of(), ImmutableList.of(grandChild));
        final var parent = concept("parent", ImmutableList.of(), ImmutableList.of(child));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.GENERALIZES, "concept", "grand"),
                codeSystem(ImmutableList.of(parent)));

        assertThat("generalizes returns the concept plus all transitive parents",
                result, containsInAnyOrder(grandChild, child, parent));
    }

    @Test
    public void testGetMatchingConceptsWithChildOfFilterReturnsDirectChildrenOnly()
            throws Exception {
        final var grandChild = concept("grand");
        final var childA = concept("childA", ImmutableList.of(), ImmutableList.of(grandChild));
        final var childB = concept("childB");
        final var parent = concept("parent", ImmutableList.of(), ImmutableList.of(childA, childB));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.CHILDOF, "concept", "parent"),
                codeSystem(ImmutableList.of(parent)));

        assertThat("child-of returns only the direct children",
                result, containsInAnyOrder(childA, childB));
    }

    @Test
    public void testGetMatchingConceptsWithDescendentLeafFilterReturnsLeafChildrenOnly()
            throws Exception {
        final var grandChild = concept("grand");
        final var childA = concept("childA", ImmutableList.of(), ImmutableList.of(grandChild));
        final var childB = concept("childB");
        final var parent = concept("parent", ImmutableList.of(), ImmutableList.of(childA, childB));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.DESCENDENTLEAF, "concept", "parent"),
                codeSystem(ImmutableList.of(parent)));

        assertThat("descendent-leaf returns only concepts without children",
                result, containsInAnyOrder(grandChild, childB));
    }

    @Test
    public void testGetMatchingConceptsWithExistsFilterTrue() throws Exception {
        final var withProperty = concept("1", ImmutableList.of(property("code", "abc")));
        final var withoutProperty = concept("2", ImmutableList.of());

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.EXISTS, "code", "true"),
                codeSystem(ImmutableList.of(withProperty, withoutProperty)));

        assertThat(result, contains(withProperty));
    }

    @Test
    public void testGetMatchingConceptsWithExistsFilterFalseIsCaseInsensitive() throws Exception {
        final var withProperty = concept("1", ImmutableList.of(property("code", "abc")));
        final var differentProperty = concept("2",
                ImmutableList.of(property("display-name", "some name")));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.EXISTS, "code", "FALSE"),
                codeSystem(ImmutableList.of(withProperty, differentProperty)));

        assertTrue("Concepts having the property must not be returned",
                result.contains(differentProperty));
        assertFalse("Concepts having the property must not be returned",
                result.contains(withProperty));
    }

    @Test
    public void testGetMatchingConceptsWithEmptyCodeSystemReturnsEmptyList() throws Exception {
        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.EQUAL, "code", "abc"),
                codeSystem(ImmutableList.of()));

        assertThat("An empty code system can never produce a match", result, empty());
    }

    // ----------------------------------------------------------------------------------
    // Edge / error scenarios
    // ----------------------------------------------------------------------------------

    @Test
    public void testGetMatchingConceptsWithoutFilterOperatorThrowsGeneratorException() {
        final var incompleteFilter = mock(IConceptSetFilterComponentAccessor.class);
        when(incompleteFilter.getOp()).thenReturn(Optional.empty());
        when(incompleteFilter.getProperty()).thenReturn(Optional.of("code"));
        when(incompleteFilter.getValue()).thenReturn(Optional.of("abc"));

        assertInvalidFilter(incompleteFilter);
    }

    @Test
    public void testGetMatchingConceptsWithoutFilterPropertyThrowsGeneratorException() {
        final var incompleteFilter = mock(IConceptSetFilterComponentAccessor.class);
        when(incompleteFilter.getOp()).thenReturn(Optional.of(FilterOperator.EQUAL));
        when(incompleteFilter.getProperty()).thenReturn(Optional.empty());
        when(incompleteFilter.getValue()).thenReturn(Optional.of("abc"));

        assertInvalidFilter(incompleteFilter);
    }

    @Test
    public void testGetMatchingConceptsWithoutFilterValueThrowsGeneratorException() {
        final var incompleteFilter = mock(IConceptSetFilterComponentAccessor.class);
        when(incompleteFilter.getOp()).thenReturn(Optional.of(FilterOperator.EQUAL));
        when(incompleteFilter.getProperty()).thenReturn(Optional.of("code"));
        when(incompleteFilter.getValue()).thenReturn(Optional.empty());

        assertInvalidFilter(incompleteFilter);
    }

    @Test
    public void testGetMatchingConceptsWithEqualFilterOnDesignationThrowsGeneratorException() {
        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filter(FilterOperator.EQUAL, "designation", "abc"),
                    codeSystem(ImmutableList.of(concept("1"))));
            fail("Expected a GeneratorException for an equal filter on designations");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(),
                    e.getMessage().contains("not supported"));
        }
    }

    @Test
    public void testGetMatchingConceptsWithRegexFilterOnDesignationThrowsGeneratorException() {
        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filter(FilterOperator.REGEX, "designation", "abc.*"),
                    codeSystem(ImmutableList.of(concept("1"))));
            fail("Expected a GeneratorException for a regex filter on designations");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(),
                    e.getMessage().contains("not supported"));
        }
    }

    @Test
    public void testGetMatchingConceptsWithNonPrimitivePropertyValueThrowsGeneratorException() {
        final var nonPrimitive = concept("1", ImmutableList.of(propertyWithNonPrimitiveValue()));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filter(FilterOperator.EQUAL, "code", "abc"),
                    codeSystem(ImmutableList.of(nonPrimitive)));
            fail("Expected a GeneratorException for non primitive property values");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(),
                    e.getMessage().contains("Non-primitive values are not supported"));
        }
    }

    @Test
    public void testGetMatchingConceptsWithPropertyWithoutValueThrowsGeneratorException() {
        final var valuelessProperty = concept("1", ImmutableList.of(propertyWithoutValue("code")));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filter(FilterOperator.EQUAL, "code", "abc"),
                    codeSystem(ImmutableList.of(valuelessProperty)));
            fail("Expected a GeneratorException for a property without a value");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(),
                    e.getMessage().contains("Non-primitive values are not supported"));
        }
    }

    @Test
    public void testGetMatchingConceptsWithUnsupportedDatatypeThrowsGeneratorException() {
        final var booleanProperty = concept("1",
                ImmutableList.of(property("flag", PrimitiveDatatype.BOOLEAN, "true")));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filter(FilterOperator.EQUAL, "flag", "true"),
                    codeSystem(ImmutableList.of(booleanProperty)));
            fail("Expected a GeneratorException for an unsupported property data type");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(),
                    e.getMessage().contains("StringType and IntegerType"));
        }
    }

    @Test
    public void testGetMatchingConceptsWithSearchSemanticsOnIntegerThrowsGeneratorException() {
        final var searchSemanticsProperty = concept("1",
                ImmutableList.of(property("gt", PrimitiveDatatype.INTEGER, "5")));

        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filter(FilterOperator.EQUAL, "gt", "5"),
                    codeSystem(ImmutableList.of(searchSemanticsProperty)));
            fail("Expected a GeneratorException for unsupported search semantics");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(),
                    e.getMessage().contains("Search semantics are currently not supported"));
        }
    }

    @Test
    public void testConceptHierarchyFiltersRejectAnyPropertyOtherThanConcept() {
        final FilterOperator[] conceptOnlyOperators = {
            FilterOperator.ISA,
            FilterOperator.DESCENDENTOF,
            FilterOperator.ISNOTA,
            FilterOperator.GENERALIZES,
            FilterOperator.CHILDOF,
            FilterOperator.DESCENDENTLEAF
        };

        for (final var operator : conceptOnlyOperators) {
            try {
                calculator.getMatchingConcepts(VALUE_SET_URL,
                        filter(operator, "code", "abc"),
                        codeSystem(ImmutableList.of(concept("abc"))));
                fail("Expected a GeneratorException for operator " + operator);
            } catch (final GeneratorException e) {
                assertTrue("Unexpected message for operator " + operator + ": " + e.getMessage(),
                        e.getMessage().contains("only allowed for property 'concept'"));
            }
        }
    }

    @Test
    public void testGetMatchingConceptsWithInvalidRegexThrowsGeneratorException() {
        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filter(FilterOperator.REGEX, "code", "[invalid("),
                    codeSystem(ImmutableList.of(concept("abc"))));
            fail("Expected a GeneratorException for an invalid regex");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(),
                    e.getMessage().contains("is not a valid regex"));
            assertTrue("The pattern syntax error must be kept as cause",
                    e.getCause() instanceof PatternSyntaxException);
        }
    }

    @Test
    public void testGetMatchingConceptsWithInvalidExistsValueThrowsGeneratorException() {
        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    filter(FilterOperator.EXISTS, "code", "maybe"),
                    codeSystem(ImmutableList.of(concept("1"))));
            fail("Expected a GeneratorException for an invalid exists value");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(),
                    e.getMessage().contains("must be 'true' or 'false'"));
        }
    }

    @Test
    public void testGetMatchingConceptsWithConceptWithoutCodeIsIgnored() throws Exception {
        final var conceptWithoutCode = concept(null);

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.ISA, "concept", "abc"),
                codeSystem(ImmutableList.of(conceptWithoutCode)));

        assertThat("Concepts without a code can never match", result, empty());
        assertThat(result, not(contains(conceptWithoutCode)));
    }

    @Test
    public void testGetMatchingConceptsWithPropertyWithoutCodeIsIgnored() throws Exception {
        final var propertyWithoutCode = propertyWithoutCode(primitive(PrimitiveDatatype.STRING, "abc"));
        final var conceptWithCodelessProperty = concept("1", ImmutableList.of(propertyWithoutCode));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.EQUAL, "code", "abc"),
                codeSystem(ImmutableList.of(conceptWithCodelessProperty)));

        assertThat("A property without a code must not produce a match", result, empty());
    }

    @Test
    public void testGetMatchingConceptsWithPropertyWithoutStringifiedValueDoesNotMatch()
            throws Exception {
        final var conceptWithEmptyValue = concept("1",
                ImmutableList.of(propertyWithoutStringifiedValue("code")));

        final var result = calculator.getMatchingConcepts(VALUE_SET_URL,
                filter(FilterOperator.EQUAL, "code", "abc"),
                codeSystem(ImmutableList.of(conceptWithEmptyValue)));

        assertThat("A property without a stringified value must not produce a match",
                result, empty());
    }

    // ----------------------------------------------------------------------------------
    // Fixtures / helpers
    // ----------------------------------------------------------------------------------

    private void assertInvalidFilter(final IConceptSetFilterComponentAccessor incompleteFilter) {
        try {
            calculator.getMatchingConcepts(VALUE_SET_URL,
                    incompleteFilter,
                    codeSystem(ImmutableList.of()));
            fail("Expected a GeneratorException for an incomplete filter");
        } catch (final GeneratorException e) {
            assertTrue("Unexpected message: " + e.getMessage(), e.getMessage().contains("is invalid"));
        }
    }

    private IConceptSetFilterComponentAccessor filter(
            final FilterOperator op, final String property, final String value) {
        final var filter = mock(IConceptSetFilterComponentAccessor.class);
        when(filter.getOp()).thenReturn(Optional.ofNullable(op));
        when(filter.getProperty()).thenReturn(Optional.ofNullable(property));
        when(filter.getValue()).thenReturn(Optional.ofNullable(value));
        return filter;
    }

    private ICodeSystemAccessor codeSystem(
            final ImmutableList<IConceptDefinitionComponentAccessor> concepts) {
        final var codeSystem = mock(ICodeSystemAccessor.class);
        when(codeSystem.getConcept()).thenReturn(concepts);
        return codeSystem;
    }

    private IConceptDefinitionComponentAccessor concept(final String code) {
        return concept(code, ImmutableList.of(), ImmutableList.of());
    }

    private IConceptDefinitionComponentAccessor concept(
            final String code,
            final ImmutableList<IConceptPropertyComponentAccessor> properties,
            final ImmutableList<IConceptDefinitionComponentAccessor> children) {
        final var concept = mock(IConceptDefinitionComponentAccessor.class);
        when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        when(concept.getDisplay()).thenReturn(Optional.empty());
        when(concept.getProperty()).thenReturn(properties);
        when(concept.getChildConcept()).thenReturn(children);
        return concept;
    }

    private IConceptPropertyComponentAccessor property(final String code, final String value) {
        return property(code, PrimitiveDatatype.STRING, value);
    }

    private IConceptPropertyComponentAccessor property(
            final String code, final PrimitiveDatatype type, final String value) {
        final var property = mock(IConceptPropertyComponentAccessor.class);
        when(property.getCode()).thenReturn(Optional.ofNullable(code));
        when(property.getValue()).thenReturn(Optional.of(primitive(type, value)));
        return property;
    }

    private IConceptPropertyComponentAccessor propertyWithoutCode(
            final IPrimitiveTypeAccessor value) {
        final var property = mock(IConceptPropertyComponentAccessor.class);
        when(property.getCode()).thenReturn(Optional.empty());
        when(property.getValue()).thenReturn(Optional.of(value));
        return property;
    }

    private IConceptPropertyComponentAccessor propertyWithoutValue(final String code) {
        final var property = mock(IConceptPropertyComponentAccessor.class);
        when(property.getCode()).thenReturn(Optional.of(code));
        when(property.getValue()).thenReturn(Optional.empty());
        return property;
    }

    private IConceptPropertyComponentAccessor propertyWithNonPrimitiveValue() {
        final var property = mock(IConceptPropertyComponentAccessor.class);
        when(property.getCode()).thenReturn(Optional.of("code"));
        when(property.getValue()).thenReturn(Optional.of(mock(ITypeAccessor.class)));
        return property;
    }

    private IPrimitiveTypeAccessor primitive(final PrimitiveDatatype type, final String value) {
        final var primitive = mock(IPrimitiveTypeAccessor.class);
        when(primitive.isType(type)).thenReturn(true);
        try {
            when(primitive.getStringifiedValue()).thenReturn(Optional.of(stringifiedValue(value)));
        } catch (final UnsupportedTypeException e) {
            throw new IllegalStateException(e);
        }
        return primitive;
    }

    private IConceptPropertyComponentAccessor propertyWithoutStringifiedValue(final String code) {
        final var primitive = mock(IPrimitiveTypeAccessor.class);
        when(primitive.isType(PrimitiveDatatype.STRING)).thenReturn(true);
        try {
            when(primitive.getStringifiedValue()).thenReturn(Optional.empty());
        } catch (final UnsupportedTypeException e) {
            throw new IllegalStateException(e);
        }
        final var property = mock(IConceptPropertyComponentAccessor.class);
        when(property.getCode()).thenReturn(Optional.of(code));
        when(property.getValue()).thenReturn(Optional.of(primitive));
        return property;
    }

    private StringifiedValue stringifiedValue(final String value) {
        final var stringified = mock(StringifiedValue.class);
        when(stringified.getValue()).thenReturn(value);
        return stringified;
    }
}
