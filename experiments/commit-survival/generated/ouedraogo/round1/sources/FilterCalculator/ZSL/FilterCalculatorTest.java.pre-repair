/*
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 */
package de.fhlintstone.generator.valueset;

import com.google.common.collect.ImmutableList;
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
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import org.junit.Assert;
import org.mockito.Mockito;

/**
 * Tests for {@link FilterCalculator}.
 */
public class FilterCalculatorTest {

    private static final String VALUE_SET_URL = "http://example.org/fhir/ValueSet/test-valueset";

    /**
     * Small functional interface allowing lambdas that throw the checked
     * {@link GeneratorException}.
     */
    @FunctionalInterface
    private interface ThrowingCalculationCall {
        ImmutableList<IConceptDefinitionComponentAccessor> call() throws GeneratorException;
    }

    private final IFilterCalculator calculator = new FilterCalculator();

    // ------------------------------------------------------------------
    // helper / factory methods
    // ------------------------------------------------------------------

    private static IConceptSetFilterComponentAccessor mockFilter(
            final FilterOperator operator, final String property, final String value) {
        final IConceptSetFilterComponentAccessor accessor =
                Mockito.mock(IConceptSetFilterComponentAccessor.class);
        Mockito.when(accessor.getOp()).thenReturn(Optional.ofNullable(operator));
        Mockito.when(accessor.getProperty()).thenReturn(Optional.ofNullable(property));
        Mockito.when(accessor.getValue()).thenReturn(Optional.ofNullable(value));
        return accessor;
    }

    private static ICodeSystemAccessor mockCodeSystem(
            final IConceptDefinitionComponentAccessor... concepts) {
        final ICodeSystemAccessor accessor = Mockito.mock(ICodeSystemAccessor.class);
        Mockito.when(accessor.getConcept())
                .thenReturn(ImmutableList.copyOf(Arrays.asList(concepts)));
        return accessor;
    }

    private static IConceptDefinitionComponentAccessor mockConcept(
            final String code, final IConceptDefinitionComponentAccessor... children) {
        final IConceptDefinitionComponentAccessor concept =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(concept.getProperty()).thenReturn(ImmutableList.of());
        Mockito.when(concept.getChildConcept())
                .thenReturn(ImmutableList.copyOf(Arrays.asList(children)));
        return concept;
    }

    private static IConceptDefinitionComponentAccessor mockConceptWithProperties(
            final String code, final IConceptPropertyComponentAccessor... properties) {
        final IConceptDefinitionComponentAccessor concept =
                Mockito.mock(IConceptDefinitionComponentAccessor.class);
        Mockito.when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(concept.getProperty())
                .thenReturn(ImmutableList.copyOf(Arrays.asList(properties)));
        Mockito.when(concept.getChildConcept()).thenReturn(ImmutableList.of());
        return concept;
    }

    private static IConceptPropertyComponentAccessor mockPrimitiveProperty(
            final String code, final PrimitiveDatatype datatype) throws Exception {
        final IConceptPropertyComponentAccessor property =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(property.getCode()).thenReturn(Optional.ofNullable(code));

        final IPrimitiveTypeAccessor primitiveValue = Mockito.mock(IPrimitiveTypeAccessor.class);
        Mockito.when(primitiveValue.isType(datatype)).thenReturn(true);
        Mockito.when(primitiveValue.getStringifiedValue()).thenReturn(Optional.empty());

        final Optional<ITypeAccessor> value = Optional.of(primitiveValue);
        Mockito.when(property.getValue()).thenReturn(value);
        return property;
    }

    private static IConceptPropertyComponentAccessor mockStringProperty(final String code)
            throws Exception {
        return mockPrimitiveProperty(code, PrimitiveDatatype.STRING);
    }

    private static IConceptPropertyComponentAccessor mockPropertyWithoutValue(final String code) {
        final IConceptPropertyComponentAccessor property =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(property.getCode()).thenReturn(Optional.ofNullable(code));
        Mockito.when(property.getValue()).thenReturn(Optional.<ITypeAccessor>empty());
        return property;
    }

    private static IConceptPropertyComponentAccessor mockPropertyWithoutCode() {
        final IConceptPropertyComponentAccessor property =
                Mockito.mock(IConceptPropertyComponentAccessor.class);
        Mockito.when(property.getCode()).thenReturn(Optional.empty());
        Mockito.when(property.getValue()).thenReturn(Optional.<ITypeAccessor>empty());
        return property;
    }

    private static GeneratorException expectGeneratorException(final ThrowingCalculationCall call) {
        try {
            call.call();
        } catch (final GeneratorException e) {
            return e;
        } catch (final Exception e) {
            throw new AssertionError("Expected a GeneratorException but got " + e, e);
        }
        throw new AssertionError("Expected a GeneratorException to be thrown");
    }

    // ------------------------------------------------------------------
    // construction
    // ------------------------------------------------------------------

    @Test
    public void testDefaultConstructorCreatesCalculator() {
        final FilterCalculator instance = new FilterCalculator();
        Assert.assertNotNull(instance);
        Assert.assertThat(instance, instanceOf(IFilterCalculator.class));
    }

    // ------------------------------------------------------------------
    // input validation
    // ------------------------------------------------------------------

    @Test
    public void testGetMatchingConceptsThrowsIfOperatorIsMissing() {
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(null, "concept", "codeA");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(mockConcept("codeA"));

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e, instanceOf(GeneratorException.class));
        Assert.assertThat(e.getMessage(), containsString("is invalid"));
    }

    @Test
    public void testGetMatchingConceptsThrowsIfPropertyIsMissing() {
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.ISA, null, "codeA");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(mockConcept("codeA"));

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("is invalid"));
    }

    @Test
    public void testGetMatchingConceptsThrowsIfValueIsMissing() {
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.ISA, "concept", null);
        final ICodeSystemAccessor codeSystem = mockCodeSystem(mockConcept("codeA"));

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("is invalid"));
    }

    // ------------------------------------------------------------------
    // equal filter
    // ------------------------------------------------------------------

    @Test
    public void testEqualFilterOnDesignationIsNotSupported() {
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.EQUAL, "designation", "test");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(mockConcept("codeA"));

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("designations are currently not supported"));
    }

    @Test
    public void testEqualFilterThrowsOnNonPrimitivePropertyValue() throws Exception {
        final IConceptPropertyComponentAccessor property = mockPropertyWithoutValue("level");
        final IConceptDefinitionComponentAccessor concept =
                mockConceptWithProperties("codeA", property);
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.EQUAL, "level", "high");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("Non-primitive values are not supported"));
    }

    @Test
    public void testEqualFilterThrowsOnUnsupportedDatatype() throws Exception {
        final IConceptPropertyComponentAccessor property =
                mockPrimitiveProperty("level", PrimitiveDatatype.BOOLEAN);
        final IConceptDefinitionComponentAccessor concept =
                mockConceptWithProperties("codeA", property);
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.EQUAL, "level", "true");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(),
                containsString("Currently only StringType and IntegerType are supported for filter"));
    }

    @Test
    public void testEqualFilterThrowsOnSearchSemanticsPrefixForInteger() throws Exception {
        final IConceptPropertyComponentAccessor property =
                mockPrimitiveProperty("gt", PrimitiveDatatype.INTEGER);
        final IConceptDefinitionComponentAccessor concept =
                mockConceptWithProperties("codeA", property);
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.EQUAL, "gt", "5");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("Search semantics are currently not supported"));
    }

    @Test
    public void testEqualFilterReturnsEmptyResultIfNothingMatches() throws Exception {
        final IConceptPropertyComponentAccessor property = mockStringProperty("level");
        final IConceptDefinitionComponentAccessor concept =
                mockConceptWithProperties("codeA", property);
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.EQUAL, "otherProperty", "high");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertNotNull(result);
        Assert.assertThat(result, empty());
    }

    @Test
    public void testEqualFilterReturnsEmptyResultForConceptWithoutProperties() {
        final IConceptDefinitionComponentAccessor concept = mockConcept("codeA");
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.EQUAL, "level", "high");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, empty());
    }

    // ------------------------------------------------------------------
    // regex filter
    // ------------------------------------------------------------------

    @Test
    public void testRegexFilterThrowsOnInvalidRegex() {
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.REGEX, "code", "[invalid(");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(mockConcept("codeA"));

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("is not a valid regex"));
        Assert.assertThat(e.getCause(), instanceOf(PatternSyntaxException.class));
    }

    @Test
    public void testRegexFilterOnDesignationIsNotSupported() {
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.REGEX, "designation", "abc.*");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(mockConcept("codeA"));

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("Regex filter on designations are currently not supported"));
    }

    @Test
    public void testRegexFilterOnCodeReturnsMatchingConcepts() {
        final IConceptDefinitionComponentAccessor first = mockConcept("ABC-1");
        final IConceptDefinitionComponentAccessor second = mockConcept("XYZ-2");
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.REGEX, "code", "ABC-.*");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(first, second);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, org.hamcrest.Matchers.containsInAnyOrder(first));
    }

    @Test
    public void testRegexFilterOnCodeSkipsConceptsWithoutCode() {
        final IConceptDefinitionComponentAccessor withoutCode = mockConcept(null);
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.REGEX, "code", ".*");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(withoutCode);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, empty());
    }

    @Test
    public void testRegexFilterOnPropertyThrowsOnUnsupportedDatatype() throws Exception {
        final IConceptPropertyComponentAccessor property =
                mockPrimitiveProperty("level", PrimitiveDatatype.DECIMAL);
        final IConceptDefinitionComponentAccessor concept =
                mockConceptWithProperties("codeA", property);
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.REGEX, "level", "\\d+");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(),
                containsString("Currently only StringType and IntegerType are supported for filter"));
    }

    @Test
    public void testRegexFilterOnPropertyReturnsEmptyResultIfNothingMatches() throws Exception {
        final IConceptPropertyComponentAccessor property = mockStringProperty("level");
        final IConceptDefinitionComponentAccessor concept =
                mockConceptWithProperties("codeA", property);
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.REGEX, "level", "high");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, empty());
    }

    // ------------------------------------------------------------------
    // in / not-in filters
    // ------------------------------------------------------------------

    @Test
    public void testInFilterReturnsEmptyResultIfNothingMatches() throws Exception {
        final IConceptPropertyComponentAccessor property = mockStringProperty("level");
        final IConceptDefinitionComponentAccessor concept =
                mockConceptWithProperties("codeA", property);
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.IN, "level", "low , high");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, empty());
    }

    @Test
    public void testInFilterThrowsOnUnsupportedDatatype() throws Exception {
        final IConceptPropertyComponentAccessor property =
                mockPrimitiveProperty("level", PrimitiveDatatype.URI);
        final IConceptDefinitionComponentAccessor concept =
                mockConceptWithProperties("codeA", property);
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.IN, "level", "a,b");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(),
                containsString("Currently only StringType and IntegerType are supported for filter"));
    }

    @Test
    public void testNotInFilterIncludesConceptsWithUnmatchedPropertyValues() throws Exception {
        final IConceptPropertyComponentAccessor property = mockStringProperty("level");
        final IConceptDefinitionComponentAccessor concept =
                mockConceptWithProperties("codeA", property);
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.NOTIN, "level", "low,high");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, org.hamcrest.Matchers.hasSize(1));
        Assert.assertThat(result.get(0), sameInstance(concept));
    }

    // ------------------------------------------------------------------
    // exists filter
    // ------------------------------------------------------------------

    @Test
    public void testExistsFilterThrowsOnInvalidValue() {
        final IConceptDefinitionComponentAccessor concept = mockConcept("codeA");
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.EXISTS, "level", "maybe");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("must be 'true' or 'false'"));
    }

    @Test
    public void testExistsFilterTrueReturnsConceptsHavingTheProperty() throws Exception {
        final IConceptPropertyComponentAccessor property = mockStringProperty("level");
        final IConceptDefinitionComponentAccessor concept =
                mockConceptWithProperties("codeA", property);
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.EXISTS, "level", "TRUE");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, org.hamcrest.Matchers.hasSize(1));
        Assert.assertThat(result.get(0), sameInstance(concept));
    }

    @Test
    public void testExistsFilterFalseExcludesConceptsWithTheProperty() throws Exception {
        final IConceptPropertyComponentAccessor property = mockStringProperty("level");
        final IConceptDefinitionComponentAccessor concept =
                mockConceptWithProperties("codeA", property);
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.EXISTS, "level", "false");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, empty());
    }

    @Test
    public void testExistsFilterFalseIncludesConceptsWithoutTheProperty() throws Exception {
        final IConceptPropertyComponentAccessor property = mockPropertyWithoutCode();
        final IConceptDefinitionComponentAccessor concept =
                mockConceptWithProperties("codeA", property);
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.EXISTS, "level", "False");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, org.hamcrest.Matchers.hasSize(1));
        Assert.assertThat(result.get(0), sameInstance(concept));
    }

    // ------------------------------------------------------------------
    // hierarchy filters - property validation
    // ------------------------------------------------------------------

    @Test
    public void testIsAFilterRequiresConceptProperty() {
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.ISA, "code", "codeA");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(mockConcept("codeA"));

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("filter are only allowed for property 'concept'"));
    }

    @Test
    public void testDescendentOfFilterRequiresConceptProperty() {
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.DESCENDENTOF, "code", "codeA");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(mockConcept("codeA"));

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("filter are only allowed for property 'concept'"));
    }

    @Test
    public void testIsNotAFilterRequiresConceptProperty() {
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.ISNOTA, "code", "codeA");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(mockConcept("codeA"));

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("filter are only allowed for property 'concept'"));
    }

    @Test
    public void testGeneralizesFilterRequiresConceptProperty() {
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.GENERALIZES, "code", "codeA");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(mockConcept("codeA"));

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("filter are only allowed for property 'concept'"));
    }

    @Test
    public void testChildOfFilterRequiresConceptProperty() {
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.CHILDOF, "code", "codeA");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(mockConcept("codeA"));

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("filter are only allowed for property 'concept'"));
    }

    @Test
    public void testDescendentLeafFilterRequiresConceptProperty() {
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.DESCENDENTLEAF, "code", "codeA");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(mockConcept("codeA"));

        final GeneratorException e = expectGeneratorException(
                () -> calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem));
        Assert.assertThat(e.getMessage(), containsString("filter are only allowed for property 'concept'"));
    }

    // ------------------------------------------------------------------
    // hierarchy filters - behaviour
    // ------------------------------------------------------------------

    @Test
    public void testIsAFilterReturnsConceptAndTransitiveChildren() {
        final IConceptDefinitionComponentAccessor leaf = mockConcept("G");
        final IConceptDefinitionComponentAccessor middle = mockConcept("A", leaf);
        final IConceptDefinitionComponentAccessor sibling = mockConcept("B");
        final IConceptDefinitionComponentAccessor root = mockConcept("P", middle, sibling);

        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.ISA, "concept", "P");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(root);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result,
                org.hamcrest.Matchers.containsInAnyOrder(root, middle, leaf, sibling));
    }

    @Test
    public void testDescendentOfFilterReturnsTransitiveChildrenOnly() {
        final IConceptDefinitionComponentAccessor leaf = mockConcept("G");
        final IConceptDefinitionComponentAccessor middle = mockConcept("A", leaf);
        final IConceptDefinitionComponentAccessor sibling = mockConcept("B");
        final IConceptDefinitionComponentAccessor root = mockConcept("P", middle, sibling);

        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.DESCENDENTOF, "concept", "P");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(root);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result,
                org.hamcrest.Matchers.containsInAnyOrder(middle, leaf, sibling));
    }

    @Test
    public void testIsNotAFilterExcludesConceptAndItsChildren() {
        final IConceptDefinitionComponentAccessor leaf = mockConcept("G");
        final IConceptDefinitionComponentAccessor middle = mockConcept("A", leaf);
        final IConceptDefinitionComponentAccessor excludedRoot = mockConcept("P", middle);
        final IConceptDefinitionComponentAccessor otherRoot = mockConcept("Q");

        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.ISNOTA, "concept", "P");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(excludedRoot, otherRoot);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, org.hamcrest.Matchers.containsInAnyOrder(otherRoot));
    }

    @Test
    public void testChildOfFilterReturnsDirectChildrenOnly() {
        final IConceptDefinitionComponentAccessor leaf = mockConcept("G");
        final IConceptDefinitionComponentAccessor middle = mockConcept("A", leaf);
        final IConceptDefinitionComponentAccessor sibling = mockConcept("B");
        final IConceptDefinitionComponentAccessor root = mockConcept("P", middle, sibling);

        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.CHILDOF, "concept", "P");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(root);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, org.hamcrest.Matchers.containsInAnyOrder(middle, sibling));
    }

    @Test
    public void testDescendentLeafFilterReturnsOnlyLeafChildren() {
        final IConceptDefinitionComponentAccessor leaf = mockConcept("G");
        final IConceptDefinitionComponentAccessor middle = mockConcept("A", leaf);
        final IConceptDefinitionComponentAccessor otherLeaf = mockConcept("B");
        final IConceptDefinitionComponentAccessor root = mockConcept("P", middle, otherLeaf);

        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.DESCENDENTLEAF, "concept", "P");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(root);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, org.hamcrest.Matchers.containsInAnyOrder(leaf, otherLeaf));
    }

    @Test
    public void testGeneralizesFilterReturnsConceptAndTransitiveParents() {
        final IConceptDefinitionComponentAccessor leaf = mockConcept("G");
        final IConceptDefinitionComponentAccessor middle = mockConcept("A", leaf);
        final IConceptDefinitionComponentAccessor sibling = mockConcept("B");
        final IConceptDefinitionComponentAccessor root = mockConcept("P", middle, sibling);

        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.GENERALIZES, "concept", "G");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(root, middle, leaf, sibling);

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, org.hamcrest.Matchers.containsInAnyOrder(leaf, middle, root));
    }

    @Test
    public void testHierarchyFiltersReturnEmptyResultForUnknownCode() {
        final IConceptDefinitionComponentAccessor concept = mockConcept("A", mockConcept("B"));
        final ICodeSystemAccessor codeSystem = mockCodeSystem(concept);

        for (final FilterOperator operator : new FilterOperator[] {
                FilterOperator.ISA, FilterOperator.DESCENDENTOF, FilterOperator.CHILDOF,
                FilterOperator.DESCENDENTLEAF }) {
            final IConceptSetFilterComponentAccessor filter =
                    mockFilter(operator, "concept", "doesNotExist");
            final ImmutableList<IConceptDefinitionComponentAccessor> result =
                    calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
            Assert.assertThat("Unexpected result for operator " + operator, result, empty());
        }
    }

    @Test
    public void testIsNotAFilterReturnsAllConceptsIfCodeIsUnknown() {
        final IConceptDefinitionComponentAccessor first = mockConcept("A");
        final IConceptDefinitionComponentAccessor second = mockConcept("B");
        final ICodeSystemAccessor codeSystem = mockCodeSystem(first, second);

        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.ISNOTA, "concept", "doesNotExist");
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result,
                org.hamcrest.Matchers.containsInAnyOrder(first, second));
    }

    @Test
    public void testGetMatchingConceptsReturnsNotNullForEmptyCodeSystem() {
        final IConceptSetFilterComponentAccessor filter =
                mockFilter(FilterOperator.EXISTS, "level", "true");
        final ICodeSystemAccessor codeSystem = mockCodeSystem();

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem);
        Assert.assertThat(result, notNullValue());
        Assert.assertThat(result, empty());
    }
}
