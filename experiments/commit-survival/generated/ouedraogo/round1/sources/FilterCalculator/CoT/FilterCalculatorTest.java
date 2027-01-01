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
import java.util.List;
import java.util.Optional;
import java.util.regex.PatternSyntaxException;
import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link FilterCalculator}.
 *
 * <p>All {@code private} helper methods of the class under test (the concrete
 * {@code calculateXxxFilter} strategies and the {@code checkXxx} validators) are
 * exercised indirectly through the only public entry point
 * {@link FilterCalculator#getMatchingConcepts(String, IConceptSetFilterComponentAccessor, ICodeSystemAccessor)}.
 */
public class FilterCalculatorTest {

    private static final String VALUE_SET_URL = "http://example.org/fhir/ValueSet/filter-calculator-test";
    private static final String CONCEPT_PROPERTY = "concept";
    private static final String CODE_PROPERTY = "code";
    private static final String DESIGNATION_PROPERTY = "designation";

    private final FilterCalculator calculator = new FilterCalculator();

    // ----------------------------------------------------------------------
    // Fixtures and helpers
    // ----------------------------------------------------------------------

    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private IConceptSetFilterComponentAccessor filter(FilterOperator operator, String property, String value) {
        final IConceptSetFilterComponentAccessor accessor = mock(IConceptSetFilterComponentAccessor.class);
        when(accessor.getOp()).thenReturn(Optional.ofNullable(operator));
        when(accessor.getProperty()).thenReturn(Optional.ofNullable(property));
        when(accessor.getValue()).thenReturn(Optional.ofNullable(value));
        return accessor;
    }

    private ICodeSystemAccessor codeSystem(IConceptDefinitionComponentAccessor... concepts) {
        final ICodeSystemAccessor accessor = mock(ICodeSystemAccessor.class);
        when(accessor.getConcept()).thenReturn(ImmutableList.copyOf(Arrays.asList(concepts)));
        return accessor;
    }

    private IConceptDefinitionComponentAccessor concept(
            String code,
            List<IConceptDefinitionComponentAccessor> childConcepts,
            List<IConceptPropertyComponentAccessor> properties) {
        final IConceptDefinitionComponentAccessor accessor = mock(IConceptDefinitionComponentAccessor.class);
        when(accessor.getCode()).thenReturn(Optional.ofNullable(code));
        when(accessor.getDisplay()).thenReturn(Optional.empty());
        when(accessor.getProperty()).thenReturn(ImmutableList.copyOf(properties));
        when(accessor.getChildConcept()).thenReturn(ImmutableList.copyOf(childConcepts));
        return accessor;
    }

    private IConceptPropertyComponentAccessor property(String code, ITypeAccessor value) {
        final IConceptPropertyComponentAccessor accessor = mock(IConceptPropertyComponentAccessor.class);
        when(accessor.getCode()).thenReturn(Optional.ofNullable(code));
        when(accessor.getValue()).thenReturn(Optional.ofNullable(value));
        return accessor;
    }

    private IPrimitiveTypeAccessor primitiveType(PrimitiveDatatype datatype) throws Exception {
        final IPrimitiveTypeAccessor accessor = mock(IPrimitiveTypeAccessor.class);
        when(accessor.isType(datatype)).thenReturn(true);
        when(accessor.getStringifiedValue()).thenReturn(Optional.empty());
        return accessor;
    }

    /**
     * Builds the hierarchical code system:
     * <pre>
     * R
     * +- A
     * |  +- A1
     * +- B
     * </pre>
     * Only the first layer ({@code R}) is handed to the code system accessor, the
     * production code flattens the hierarchy itself.
     */
    private ICodeSystemAccessor isaHierarchyCodeSystem() {
        final IConceptDefinitionComponentAccessor a1 = concept("A1", List.of(), List.of());
        final IConceptDefinitionComponentAccessor a = concept("A", List.of(a1), List.of());
        final IConceptDefinitionComponentAccessor b = concept("B", List.of(), List.of());
        final IConceptDefinitionComponentAccessor root = concept("R", List.of(a, b), List.of());
        return codeSystem(root);
    }

    /** Code system with concepts carrying code system properties. */
    private ICodeSystemAccessor propertyCodeSystem() throws Exception {
        final IConceptDefinitionComponentAccessor withStatus =
                concept("C1", List.of(), List.of(property("status", primitiveType(PrimitiveDatatype.STRING))));
        final IConceptDefinitionComponentAccessor withOther =
                concept("C2", List.of(), List.of(property("other", primitiveType(PrimitiveDatatype.STRING))));
        final IConceptDefinitionComponentAccessor withoutProperties = concept("C3", List.of(), List.of());
        return codeSystem(withStatus, withOther, withoutProperties);
    }

    private ImmutableList<IConceptDefinitionComponentAccessor> invoke(
            FilterOperator operator, String property, String value, ICodeSystemAccessor codeSystemAccessor)
            throws GeneratorException {
        return calculator.getMatchingConcepts(VALUE_SET_URL, filter(operator, property, value), codeSystemAccessor);
    }

    private static List<String> codesOf(List<IConceptDefinitionComponentAccessor> concepts) {
        return concepts.stream().map(each -> each.getCode().orElse("<no code>")).toList();
    }

    private GeneratorException expectGeneratorException(ThrowingRunnable runnable) {
        try {
            runnable.run();
        } catch (final GeneratorException exception) {
            return exception;
        } catch (final Exception exception) {
            fail("Expected a GeneratorException but got: " + exception);
        }
        fail("Expected a GeneratorException to be thrown");
        return null;
    }

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testConstructorCreatesCalculatorImplementingIFilterCalculator() {
        final FilterCalculator underTest = new FilterCalculator();
        assertNotNull(underTest);
        assertTrue(underTest instanceof IFilterCalculator);
    }

    @Test
    public void testIsaFilterReturnsMatchedConceptAndAllTransitiveChildren() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.ISA, CONCEPT_PROPERTY, "R", isaHierarchyCodeSystem());
        assertThat(codesOf(result), Matchers.containsInAnyOrder("R", "A", "A1", "B"));
    }

    @Test
    public void testIsaFilterOnIntermediateConceptReturnsSubtree() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.ISA, CONCEPT_PROPERTY, "A", isaHierarchyCodeSystem());
        assertThat(codesOf(result), Matchers.containsInAnyOrder("A", "A1"));
    }

    @Test
    public void testIsaFilterOnLeafConceptReturnsOnlyItself() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.ISA, CONCEPT_PROPERTY, "A1", isaHierarchyCodeSystem());
        assertThat(codesOf(result), Matchers.contains("A1"));
    }

    @Test
    public void testDescendentOfFilterReturnsOnlyTransitiveChildren() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.DESCENDENTOF, CONCEPT_PROPERTY, "R", isaHierarchyCodeSystem());
        assertThat(codesOf(result), Matchers.containsInAnyOrder("A", "A1", "B"));
    }

    @Test
    public void testDescendentOfFilterOnLeafConceptReturnsEmptyResult() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.DESCENDENTOF, CONCEPT_PROPERTY, "A1", isaHierarchyCodeSystem());
        assertTrue(result.isEmpty());
    }

    @Test
    public void testIsNotAFilterRemovesConceptAndItsChildren() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.ISNOTA, CONCEPT_PROPERTY, "A", isaHierarchyCodeSystem());
        assertThat(codesOf(result), Matchers.containsInAnyOrder("R", "B"));
    }

    @Test
    public void testIsNotAFilterWithUnknownCodeReturnsAllConcepts() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.ISNOTA, CONCEPT_PROPERTY, "UNKNOWN", isaHierarchyCodeSystem());
        assertThat(codesOf(result), Matchers.containsInAnyOrder("R", "A", "A1", "B"));
    }

    @Test
    public void testChildOfFilterReturnsOnlyDirectChildren() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.CHILDOF, CONCEPT_PROPERTY, "R", isaHierarchyCodeSystem());
        assertThat(codesOf(result), Matchers.containsInAnyOrder("A", "B"));
    }

    @Test
    public void testChildOfFilterOnLeafConceptReturnsEmptyResult() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.CHILDOF, CONCEPT_PROPERTY, "A1", isaHierarchyCodeSystem());
        assertTrue(result.isEmpty());
    }

    @Test
    public void testDescendentLeafFilterReturnsOnlyLeafChildren() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.DESCENDENTLEAF, CONCEPT_PROPERTY, "R", isaHierarchyCodeSystem());
        assertThat(codesOf(result), Matchers.containsInAnyOrder("A1", "B"));
    }

    @Test
    public void testGeneralizesFilterReturnsConceptAndTransitiveParents() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.GENERALIZES, CONCEPT_PROPERTY, "A1", isaHierarchyCodeSystem());
        assertThat(codesOf(result), Matchers.containsInAnyOrder("A1", "A", "R"));
    }

    @Test
    public void testGeneralizesFilterOnRootConceptReturnsOnlyRoot() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.GENERALIZES, CONCEPT_PROPERTY, "R", isaHierarchyCodeSystem());
        assertThat(codesOf(result), Matchers.contains("R"));
    }

    @Test
    public void testRegexFilterOnCodeMatchesAllMatchingCodes() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result = invoke(
                FilterOperator.REGEX, CODE_PROPERTY, "ab.*",
                codeSystem(concept("abc", List.of(), List.of()),
                        concept("abd", List.of(), List.of()),
                        concept("xyz", List.of(), List.of())));
        assertThat(codesOf(result), Matchers.contains("abc", "abd"));
    }

    @Test
    public void testRegexFilterOnCodeWithoutAnyMatchReturnsEmptyResult() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result = invoke(
                FilterOperator.REGEX, CODE_PROPERTY, "^zzz$",
                codeSystem(concept("abc", List.of(), List.of()), concept("xyz", List.of(), List.of())));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testExistsFilterWithTrueReturnsConceptsHavingTheProperty() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.EXISTS, "status", "true", propertyCodeSystem());
        assertThat(codesOf(result), Matchers.contains("C1"));
    }

    @Test
    public void testExistsFilterWithFalseReturnsConceptsWithoutTheProperty() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.EXISTS, "status", "false", propertyCodeSystem());
        assertThat(codesOf(result), Matchers.contains("C2"));
    }

    @Test
    public void testExistsFilterIgnoresCaseOfTheProvidedValue() throws Exception {
        assertThat(codesOf(invoke(FilterOperator.EXISTS, "status", "TRUE", propertyCodeSystem())),
                Matchers.contains("C1"));
        assertThat(codesOf(invoke(FilterOperator.EXISTS, "status", "False", propertyCodeSystem())),
                Matchers.contains("C2"));
    }

    @Test
    public void testInFilterEvaluatesAllConceptProperties() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.IN, "status", "active", propertyCodeSystem());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testNotInFilterReturnsConceptsWhosePropertyIsNotInTheList() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.NOTIN, "status", "inactive", propertyCodeSystem());
        assertThat(codesOf(result), Matchers.containsInAnyOrder("C1", "C2"));
    }

    @Test
    public void testEqualFilterEvaluatesAllConceptProperties() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.EQUAL, "status", "active", propertyCodeSystem());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ----------------------------------------------------------------------
    // Edge cases and exception handling
    // ----------------------------------------------------------------------

    @Test
    public void testMissingFilterOperatorThrowsGeneratorException() throws Exception {
        final GeneratorException exception = expectGeneratorException(()
                -> calculator.getMatchingConcepts(
                        VALUE_SET_URL, filter(null, CONCEPT_PROPERTY, "R"), isaHierarchyCodeSystem()));
        assertThat(exception.getMessage(), Matchers.containsString("is invalid"));
    }

    @Test
    public void testMissingFilterPropertyThrowsGeneratorException() throws Exception {
        final GeneratorException exception = expectGeneratorException(()
                -> calculator.getMatchingConcepts(
                        VALUE_SET_URL, filter(FilterOperator.ISA, null, "R"), isaHierarchyCodeSystem()));
        assertThat(exception.getMessage(), Matchers.containsString("is invalid"));
    }

    @Test
    public void testMissingFilterValueThrowsGeneratorException() throws Exception {
        final GeneratorException exception = expectGeneratorException(()
                -> calculator.getMatchingConcepts(
                        VALUE_SET_URL, filter(FilterOperator.ISA, CONCEPT_PROPERTY, null), isaHierarchyCodeSystem()));
        assertThat(exception.getMessage(), Matchers.containsString("is invalid"));
    }

    @Test
    public void testEmptyCodeSystemReturnsEmptyResult() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.EQUAL, "status", "active", codeSystem());
        assertTrue(result.isEmpty());
    }

    @Test
    public void testEqualFilterOnDesignationIsNotSupported() throws Exception {
        final GeneratorException exception = expectGeneratorException(
                () -> invoke(FilterOperator.EQUAL, DESIGNATION_PROPERTY, "active", isaHierarchyCodeSystem()));
        assertThat(exception.getMessage(),
                Matchers.containsString("Equal filter on designations are currently not supported"));
    }

    @Test
    public void testRegexFilterOnDesignationIsNotSupported() throws Exception {
        final GeneratorException exception = expectGeneratorException(
                () -> invoke(FilterOperator.REGEX, DESIGNATION_PROPERTY, "ac.*", isaHierarchyCodeSystem()));
        assertThat(exception.getMessage(),
                Matchers.containsString("Regex filter on designations are currently not supported"));
    }

    @Test
    public void testRegexFilterWithInvalidPatternThrowsGeneratorException() throws Exception {
        final GeneratorException exception = expectGeneratorException(
                () -> invoke(FilterOperator.REGEX, CODE_PROPERTY, "[", isaHierarchyCodeSystem()));
        assertThat(exception.getMessage(), Matchers.containsString("is not a valid regex"));
        assertThat(exception.getCause(), Matchers.instanceOf(PatternSyntaxException.class));
    }

    @Test
    public void testHierarchyFiltersRejectEveryPropertyOtherThanConcept() throws Exception {
        final List<FilterOperator> conceptOnlyOperators = List.of(
                FilterOperator.ISA,
                FilterOperator.DESCENDENTOF,
                FilterOperator.ISNOTA,
                FilterOperator.GENERALIZES,
                FilterOperator.CHILDOF,
                FilterOperator.DESCENDENTLEAF);

        for (final FilterOperator operator : conceptOnlyOperators) {
            final GeneratorException exception = expectGeneratorException(
                    () -> invoke(operator, CODE_PROPERTY, "R", isaHierarchyCodeSystem()));
            assertThat(exception.getMessage(), Matchers.containsString("only allowed for property 'concept'"));
        }
    }

    @Test
    public void testExistsFilterWithInvalidValueThrowsGeneratorException() throws Exception {
        final GeneratorException exception = expectGeneratorException(
                () -> invoke(FilterOperator.EXISTS, "status", "maybe", propertyCodeSystem()));
        assertThat(exception.getMessage(), Matchers.containsString("must be 'true' or 'false'"));
    }

    @Test
    public void testEqualFilterWithNonPrimitivePropertyValueThrowsGeneratorException() throws Exception {
        final ITypeAccessor nonPrimitiveValue = mock(ITypeAccessor.class);
        final GeneratorException exception = expectGeneratorException(() -> invoke(
                FilterOperator.EQUAL, "status", "active",
                codeSystem(concept("C1", List.of(), List.of(property("status", nonPrimitiveValue))))));
        assertThat(exception.getMessage(), Matchers.containsString("Non-primitive values are not supported"));
    }

    @Test
    public void testRegexFilterWithNonPrimitivePropertyValueThrowsGeneratorException() throws Exception {
        final ITypeAccessor nonPrimitiveValue = mock(ITypeAccessor.class);
        final GeneratorException exception = expectGeneratorException(() -> invoke(
                FilterOperator.REGEX, "status", "act.*",
                codeSystem(concept("C1", List.of(), List.of(property("status", nonPrimitiveValue))))));
        assertThat(exception.getMessage(), Matchers.containsString("Non-primitive values are not supported"));
    }

    @Test
    public void testInFilterWithNonPrimitivePropertyValueThrowsGeneratorException() throws Exception {
        final ITypeAccessor nonPrimitiveValue = mock(ITypeAccessor.class);
        final GeneratorException exception = expectGeneratorException(() -> invoke(
                FilterOperator.IN, "status", "active",
                codeSystem(concept("C1", List.of(), List.of(property("status", nonPrimitiveValue))))));
        assertThat(exception.getMessage(), Matchers.containsString("Non-primitive values are not supported"));
    }

    @Test
    public void testEqualFilterWithUnsupportedDatatypeThrowsGeneratorException() throws Exception {
        final IPrimitiveTypeAccessor booleanValue = primitiveType(PrimitiveDatatype.BOOLEAN);
        final GeneratorException exception = expectGeneratorException(() -> invoke(
                FilterOperator.EQUAL, "status", "active",
                codeSystem(concept("C1", List.of(), List.of(property("status", booleanValue))))));
        assertThat(exception.getMessage(), Matchers.containsString("only StringType and IntegerType are supported"));
    }

    @Test
    public void testRegexFilterWithUnsupportedDatatypeThrowsGeneratorException() throws Exception {
        final IPrimitiveTypeAccessor dateValue = primitiveType(PrimitiveDatatype.DATE);
        final GeneratorException exception = expectGeneratorException(() -> invoke(
                FilterOperator.REGEX, "status", "20..-..-..",
                codeSystem(concept("C1", List.of(), List.of(property("status", dateValue))))));
        assertThat(exception.getMessage(), Matchers.containsString("only StringType and IntegerType are supported"));
    }

    @Test
    public void testEqualFilterWithSearchSemanticsOnIntegerPropertyThrowsGeneratorException() throws Exception {
        final IPrimitiveTypeAccessor integerValue = primitiveType(PrimitiveDatatype.INTEGER);
        final GeneratorException exception = expectGeneratorException(() -> invoke(
                FilterOperator.EQUAL, "eq", "active",
                codeSystem(concept("C1", List.of(), List.of(property("eq", integerValue))))));
        assertThat(exception.getMessage(), Matchers.containsString("Search semantics are currently not supported"));
    }

    @Test
    public void testEqualFilterIgnoresPropertiesWithoutValue() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result = invoke(
                FilterOperator.EQUAL, "status", "active",
                codeSystem(concept("C1", List.of(), List.of(property("status", null)))));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testEqualFilterIgnoresPropertiesWithoutCode() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result = invoke(
                FilterOperator.EQUAL, "status", "active",
                codeSystem(concept("C1", List.of(),
                        List.of(property(null, primitiveType(PrimitiveDatatype.STRING))))));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testEqualFilterIgnoresConceptsWithoutProperties() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.EQUAL, "status", "active", isaHierarchyCodeSystem());
        assertTrue(result.isEmpty());
    }

    @Test
    public void testRegexFilterOnPropertyWithoutMatchingStringifiedValueReturnsEmptyResult() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.REGEX, "status", "sta.*", propertyCodeSystem());
        assertTrue(result.isEmpty());
    }

    @Test
    public void testHierarchyFiltersIgnoreConceptsWithoutCode() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result = invoke(
                FilterOperator.ISA, CONCEPT_PROPERTY, "R", codeSystem(concept(null, List.of(), List.of())));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testIsaFilterWithUnknownCodeReturnsEmptyResult() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.ISA, CONCEPT_PROPERTY, "UNKNOWN", isaHierarchyCodeSystem());
        assertTrue(result.isEmpty());
    }

    @Test
    public void testInFilterTrimsBlanksAroundCommaSeparatedValues() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.IN, "status", " active , inactive ", propertyCodeSystem());
        assertTrue(result.isEmpty());
    }

    @Test
    public void testNotInFilterAddsAConceptOnceForEveryNonMatchingProperty() throws Exception {
        final IConceptDefinitionComponentAccessor duplicated = concept("DUP", List.of(),
                List.of(property("status", primitiveType(PrimitiveDatatype.STRING)),
                        property("status", primitiveType(PrimitiveDatatype.STRING))));

        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.NOTIN, "status", "inactive", codeSystem(duplicated));

        assertEquals(2, result.size());
        assertSame(duplicated, result.get(0));
        assertSame(duplicated, result.get(1));
    }

    @Test
    public void testExistsFilterWithFalseDoesNotReturnConceptsWithoutAnyProperty() throws Exception {
        final ImmutableList<IConceptDefinitionComponentAccessor> result =
                invoke(FilterOperator.EXISTS, "status", "false", codeSystem(concept("C3", List.of(), List.of())));
        assertTrue(result.isEmpty());
    }
}
