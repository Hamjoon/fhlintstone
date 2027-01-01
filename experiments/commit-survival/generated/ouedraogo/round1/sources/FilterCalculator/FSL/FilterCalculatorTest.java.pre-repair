package de.fhlintstone.generator.valueset;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableList;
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
import org.junit.Test;

/**
 * Tests for {@link FilterCalculator}.
 */
public class FilterCalculatorTest {

    private static final String VALUE_SET_URL = "http://fhlintstone.example.de/ValueSet/TestValueSet";

    private final IFilterCalculator calculator = new FilterCalculator();

    // ------------------------------------------------------------------
    // helper methods
    // ------------------------------------------------------------------

    private static IConceptSetFilterComponentAccessor mockFilter(FilterOperator op, String property, String value) {
        final IConceptSetFilterComponentAccessor filter = mock(IConceptSetFilterComponentAccessor.class);
        when(filter.getOp()).thenReturn(Optional.ofNullable(op));
        when(filter.getProperty()).thenReturn(Optional.ofNullable(property));
        when(filter.getValue()).thenReturn(Optional.ofNullable(value));
        return filter;
    }

    private static ICodeSystemAccessor codeSystem(IConceptDefinitionComponentAccessor... concepts) {
        final ICodeSystemAccessor codeSystem = mock(ICodeSystemAccessor.class);
        when(codeSystem.getConcept()).thenReturn(ImmutableList.copyOf(concepts));
        return codeSystem;
    }

    private static IConceptDefinitionComponentAccessor concept(String code) {
        return concept(code, new IConceptPropertyComponentAccessor[0]);
    }

    private static IConceptDefinitionComponentAccessor concept(
            String code, IConceptPropertyComponentAccessor... properties) {
        final IConceptDefinitionComponentAccessor concept = mock(IConceptDefinitionComponentAccessor.class);
        when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        when(concept.getProperty()).thenReturn(ImmutableList.copyOf(properties));
        when(concept.getChildConcept()).thenReturn(ImmutableList.of());
        return concept;
    }

    private static IConceptDefinitionComponentAccessor conceptWithChildren(
            String code, IConceptDefinitionComponentAccessor... children) {
        final IConceptDefinitionComponentAccessor concept = mock(IConceptDefinitionComponentAccessor.class);
        when(concept.getCode()).thenReturn(Optional.ofNullable(code));
        when(concept.getProperty()).thenReturn(ImmutableList.of());
        when(concept.getChildConcept()).thenReturn(ImmutableList.copyOf(children));
        return concept;
    }

    private static IConceptPropertyComponentAccessor property(String code, PrimitiveDatatype type, String value)
            throws Exception {
        final IConceptPropertyComponentAccessor property = mock(IConceptPropertyComponentAccessor.class);
        when(property.getCode()).thenReturn(Optional.ofNullable(code));
        final IPrimitiveTypeAccessor primitive = mock(IPrimitiveTypeAccessor.class);
        when(primitive.isType(type)).thenReturn(true);
        when(primitive.getStringifiedValue()).thenReturn(Optional.of(stringifiedValue(value)));
        when(property.getValue()).thenReturn(Optional.of(primitive));
        return property;
    }

    private static StringifiedValue stringifiedValue(String value) {
        final StringifiedValue stringifiedValue = mock(StringifiedValue.class);
        when(stringifiedValue.getValue()).thenReturn(value);
        return stringifiedValue;
    }

    private void assertInvalidFilter(final IConceptSetFilterComponentAccessor filter) throws Exception {
        try {
            calculator.getMatchingConcepts(VALUE_SET_URL, filter, codeSystem(concept("a")));
            fail("Expected a GeneratorException for an invalid filter");
        } catch (final GeneratorException e) {
            assertTrue(String.valueOf(e.getMessage()), e.getMessage().contains("is invalid"));
        }
    }

    // ------------------------------------------------------------------
    // invalid filters
    // ------------------------------------------------------------------

    @Test
    public void testGetMatchingConceptsWithoutOpThrows() throws Exception {
        assertInvalidFilter(mockFilter(null, "concept", "a"));
    }

    @Test
    public void testGetMatchingConceptsWithoutPropertyThrows() throws Exception {
        assertInvalidFilter(mockFilter(FilterOperator.EQUAL, null, "a"));
    }

    @Test
    public void testGetMatchingConceptsWithoutValueThrows() throws Exception {
        assertInvalidFilter(mockFilter(FilterOperator.EQUAL, "concept", null));
    }

    // ------------------------------------------------------------------
    // equal filter
    // ------------------------------------------------------------------

    @Test
    public void testEqualFilterMatchesProperty() throws Exception {
        final IConceptDefinitionComponentAccessor active =
                concept("a", property("status", PrimitiveDatatype.STRING, "active"));
        final IConceptDefinitionComponentAccessor retired =
                concept("b", property("status", PrimitiveDatatype.STRING, "retired"));

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.EQUAL, "status", "active"), codeSystem(active, retired));

        assertEquals(1, result.size());
        assertTrue(result.contains(active));
        assertFalse(result.contains(retired));
    }

    @Test
    public void testEqualFilterOnIntegerProperty() throws Exception {
        final IConceptDefinitionComponentAccessor level =
                concept("a", property("level", PrimitiveDatatype.INTEGER, "3"));

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.EQUAL, "level", "3"), codeSystem(level));

        assertEquals(1, result.size());
        assertTrue(result.contains(level));
    }

    @Test
    public void testEqualFilterWithoutMatchReturnsEmpty() throws Exception {
        final IConceptDefinitionComponentAccessor active =
                concept("a", property("status", PrimitiveDatatype.STRING, "active"));

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.EQUAL, "status", "unknown"), codeSystem(active));

        assertTrue(result.isEmpty());
    }

    @Test
    public void testEqualFilterOnOtherPropertyReturnsEmpty() throws Exception {
        final IConceptDefinitionComponentAccessor other =
                concept("a", property("other", PrimitiveDatatype.STRING, "active"));

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.EQUAL, "status", "active"), codeSystem(other));

        assertTrue(result.isEmpty());
    }

    @Test
    public void testEqualFilterOnDesignationThrows() throws Exception {
        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL,
                    mockFilter(FilterOperator.EQUAL, "designation", "active"),
                    codeSystem(concept("a")));
            fail("Expected a GeneratorException for a designation equal filter");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("Equal filter on designations are currently not supported"));
        }
    }

    @Test
    public void testEqualFilterOnUnsupportedDatatypeThrows() throws Exception {
        final IConceptDefinitionComponentAccessor amount =
                concept("a", property("amount", PrimitiveDatatype.DECIMAL, "1.5"));
        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL, mockFilter(FilterOperator.EQUAL, "amount", "1.5"), codeSystem(amount));
            fail("Expected a GeneratorException for an unsupported datatype");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("Currently only StringType and IntegerType are supported for filter"));
        }
    }

    @Test
    public void testEqualFilterWithNonPrimitiveValueThrows() throws Exception {
        final IConceptPropertyComponentAccessor nonPrimitive = mock(IConceptPropertyComponentAccessor.class);
        when(nonPrimitive.getCode()).thenReturn(Optional.of("status"));
        when(nonPrimitive.getValue()).thenReturn(Optional.of(mock(ITypeAccessor.class)));
        final IConceptDefinitionComponentAccessor concept = concept("a", nonPrimitive);

        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL, mockFilter(FilterOperator.EQUAL, "status", "active"), codeSystem(concept));
            fail("Expected a GeneratorException for a non primitive value");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("Non-primitive values are not supported"));
        }
    }

    @Test
    public void testEqualFilterWithSearchSemanticsThrows() throws Exception {
        final IConceptDefinitionComponentAccessor concept =
                concept("a", property("gt", PrimitiveDatatype.INTEGER, "1"));
        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL, mockFilter(FilterOperator.EQUAL, "gt", "1"), codeSystem(concept));
            fail("Expected a GeneratorException for search semantics");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("Search semantics are currently not supported"));
        }
    }

    // ------------------------------------------------------------------
    // is-a filter
    // ------------------------------------------------------------------

    @Test
    public void testIsAFilterReturnsConceptAndAllDescendants() throws Exception {
        final IConceptDefinitionComponentAccessor grandChild = concept("grandChild");
        final IConceptDefinitionComponentAccessor child = conceptWithChildren("child", grandChild);
        final IConceptDefinitionComponentAccessor root = conceptWithChildren("root", child);

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.ISA, "concept", "root"), codeSystem(root));

        assertEquals(3, result.size());
        assertTrue(result.contains(root));
        assertTrue(result.contains(child));
        assertTrue(result.contains(grandChild));
    }

    @Test
    public void testIsAFilterWithoutMatchReturnsEmpty() throws Exception {
        final IConceptDefinitionComponentAccessor root = conceptWithChildren("root", concept("child"));

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.ISA, "concept", "unknown"), codeSystem(root));

        assertTrue(result.isEmpty());
    }

    @Test
    public void testIsAFilterWithWrongPropertyThrows() throws Exception {
        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL,
                    mockFilter(FilterOperator.ISA, "status", "root"),
                    codeSystem(concept("root")));
            fail("Expected a GeneratorException for a wrong filter property");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("only allowed for property 'concept'"));
        }
    }

    // ------------------------------------------------------------------
    // descendent-of filter
    // ------------------------------------------------------------------

    @Test
    public void testDescendentOfFilterReturnsOnlyDescendants() throws Exception {
        final IConceptDefinitionComponentAccessor grandChild = concept("grandChild");
        final IConceptDefinitionComponentAccessor child = conceptWithChildren("child", grandChild);
        final IConceptDefinitionComponentAccessor root = conceptWithChildren("root", child);

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.DESCENDENTOF, "concept", "root"), codeSystem(root));

        assertEquals(2, result.size());
        assertFalse(result.contains(root));
        assertTrue(result.contains(child));
        assertTrue(result.contains(grandChild));
    }

    @Test
    public void testDescendentOfFilterWithWrongPropertyThrows() throws Exception {
        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL,
                    mockFilter(FilterOperator.DESCENDENTOF, "code", "root"),
                    codeSystem(concept("root")));
            fail("Expected a GeneratorException for a wrong filter property");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("only allowed for property 'concept'"));
        }
    }

    // ------------------------------------------------------------------
    // is-not-a filter
    // ------------------------------------------------------------------

    @Test
    public void testIsNotAFilterRemovesConceptAndDescendants() throws Exception {
        final IConceptDefinitionComponentAccessor grandChild = concept("grandChild");
        final IConceptDefinitionComponentAccessor child = conceptWithChildren("child", grandChild);
        final IConceptDefinitionComponentAccessor root = conceptWithChildren("root", child);
        final IConceptDefinitionComponentAccessor other = concept("other");

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.ISNOTA, "concept", "root"), codeSystem(root, other));

        assertEquals(1, result.size());
        assertTrue(result.contains(other));
        assertFalse(result.contains(root));
        assertFalse(result.contains(child));
        assertFalse(result.contains(grandChild));
    }

    @Test
    public void testIsNotAFilterWithoutMatchReturnsAllConcepts() throws Exception {
        final IConceptDefinitionComponentAccessor a = concept("a");
        final IConceptDefinitionComponentAccessor b = concept("b");

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.ISNOTA, "concept", "unknown"), codeSystem(a, b));

        assertEquals(2, result.size());
        assertTrue(result.contains(a));
        assertTrue(result.contains(b));
    }

    // ------------------------------------------------------------------
    // regex filter
    // ------------------------------------------------------------------

    @Test
    public void testRegexFilterOnCode() throws Exception {
        final IConceptDefinitionComponentAccessor abc = concept("abc");
        final IConceptDefinitionComponentAccessor abd = concept("abd");
        final IConceptDefinitionComponentAccessor xyz = concept("xyz");

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.REGEX, "code", "a.c"), codeSystem(abc, abd, xyz));

        assertEquals(2, result.size());
        assertTrue(result.contains(abc));
        assertTrue(result.contains(abd));
        assertFalse(result.contains(xyz));
    }

    @Test
    public void testRegexFilterOnProperty() throws Exception {
        final IConceptDefinitionComponentAccessor active =
                concept("a", property("status", PrimitiveDatatype.STRING, "active"));
        final IConceptDefinitionComponentAccessor inactive =
                concept("b", property("status", PrimitiveDatatype.STRING, "inactive"));

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.REGEX, "status", "active"), codeSystem(active, inactive));

        assertEquals(1, result.size());
        assertTrue(result.contains(active));
        assertFalse(result.contains(inactive));
    }

    @Test
    public void testRegexFilterWithInvalidRegexThrows() throws Exception {
        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL, mockFilter(FilterOperator.REGEX, "code", "[unclosed"), codeSystem(concept("a")));
            fail("Expected a GeneratorException for an invalid regex");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("is not a valid regex"));
        }
    }

    @Test
    public void testRegexFilterOnDesignationThrows() throws Exception {
        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL, mockFilter(FilterOperator.REGEX, "designation", "a.*"), codeSystem(concept("a")));
            fail("Expected a GeneratorException for a designation regex filter");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("Regex filter on designations are currently not supported"));
        }
    }

    @Test
    public void testRegexFilterOnUnsupportedDatatypeThrows() throws Exception {
        final IConceptDefinitionComponentAccessor amount =
                concept("a", property("amount", PrimitiveDatatype.DECIMAL, "1.5"));
        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL, mockFilter(FilterOperator.REGEX, "amount", "1\\..*"), codeSystem(amount));
            fail("Expected a GeneratorException for an unsupported datatype");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("Currently only StringType and IntegerType are supported for filter"));
        }
    }

    // ------------------------------------------------------------------
    // in / not-in filter
    // ------------------------------------------------------------------

    @Test
    public void testInFilterMatchesCommaSeparatedValues() throws Exception {
        final IConceptDefinitionComponentAccessor active =
                concept("a", property("status", PrimitiveDatatype.STRING, "active"));
        final IConceptDefinitionComponentAccessor retired =
                concept("b", property("status", PrimitiveDatatype.STRING, "retired"));
        final IConceptDefinitionComponentAccessor pending =
                concept("c", property("status", PrimitiveDatatype.STRING, "pending"));

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL,
                mockFilter(FilterOperator.IN, "status", " active , retired "),
                codeSystem(active, retired, pending));

        assertEquals(2, result.size());
        assertTrue(result.contains(active));
        assertTrue(result.contains(retired));
        assertFalse(result.contains(pending));
    }

    @Test
    public void testInFilterWithoutMatchReturnsEmpty() throws Exception {
        final IConceptDefinitionComponentAccessor active =
                concept("a", property("status", PrimitiveDatatype.STRING, "active"));

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.IN, "status", "x,y"), codeSystem(active));

        assertTrue(result.isEmpty());
    }

    @Test
    public void testNotInFilterExcludesMatchingConcepts() throws Exception {
        final IConceptDefinitionComponentAccessor active =
                concept("a", property("status", PrimitiveDatatype.STRING, "active"));
        final IConceptDefinitionComponentAccessor pending =
                concept("b", property("status", PrimitiveDatatype.STRING, "pending"));

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.NOTIN, "status", "active"), codeSystem(active, pending));

        assertEquals(1, result.size());
        assertTrue(result.contains(pending));
        assertFalse(result.contains(active));
    }

    @Test
    public void testNotInFilterWithNonPrimitiveValueThrows() throws Exception {
        final IConceptPropertyComponentAccessor nonPrimitive = mock(IConceptPropertyComponentAccessor.class);
        when(nonPrimitive.getCode()).thenReturn(Optional.of("status"));
        when(nonPrimitive.getValue()).thenReturn(Optional.of(mock(ITypeAccessor.class)));

        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL,
                    mockFilter(FilterOperator.NOTIN, "status", "active"),
                    codeSystem(concept("a", nonPrimitive)));
            fail("Expected a GeneratorException for a non primitive value");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("Non-primitive values are not supported"));
        }
    }

    // ------------------------------------------------------------------
    // generalizes filter
    // ------------------------------------------------------------------

    @Test
    public void testGeneralizesFilterReturnsConceptAndParents() throws Exception {
        final IConceptDefinitionComponentAccessor child = concept("child");
        final IConceptDefinitionComponentAccessor root = conceptWithChildren("root", child);

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.GENERALIZES, "concept", "child"), codeSystem(root));

        assertTrue(result.contains(child));
        assertTrue(result.contains(root));
    }

    @Test
    public void testGeneralizesFilterOnRootReturnsRootOnly() throws Exception {
        final IConceptDefinitionComponentAccessor child = concept("child");
        final IConceptDefinitionComponentAccessor root = conceptWithChildren("root", child);

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.GENERALIZES, "concept", "root"), codeSystem(root));

        assertEquals(1, result.size());
        assertTrue(result.contains(root));
    }

    @Test
    public void testGeneralizesFilterWithWrongPropertyThrows() throws Exception {
        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL,
                    mockFilter(FilterOperator.GENERALIZES, "status", "root"),
                    codeSystem(concept("root")));
            fail("Expected a GeneratorException for a wrong filter property");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("only allowed for property 'concept'"));
        }
    }

    // ------------------------------------------------------------------
    // child-of filter
    // ------------------------------------------------------------------

    @Test
    public void testChildOfFilterReturnsDirectChildren() throws Exception {
        final IConceptDefinitionComponentAccessor child1 = concept("child1");
        final IConceptDefinitionComponentAccessor child2 = concept("child2");
        final IConceptDefinitionComponentAccessor root = conceptWithChildren("root", child1, child2);

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.CHILDOF, "concept", "root"), codeSystem(root));

        assertEquals(2, result.size());
        assertTrue(result.contains(child1));
        assertTrue(result.contains(child2));
        assertFalse(result.contains(root));
    }

    @Test
    public void testChildOfFilterWithWrongPropertyThrows() throws Exception {
        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL,
                    mockFilter(FilterOperator.CHILDOF, "code", "root"),
                    codeSystem(concept("root")));
            fail("Expected a GeneratorException for a wrong filter property");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("only allowed for property 'concept'"));
        }
    }

    // ------------------------------------------------------------------
    // descendent-leaf filter
    // ------------------------------------------------------------------

    @Test
    public void testDescendentLeafFilterReturnsLeafConcepts() throws Exception {
        final IConceptDefinitionComponentAccessor grandChild = concept("grandChild");
        final IConceptDefinitionComponentAccessor child = conceptWithChildren("child", grandChild);
        final IConceptDefinitionComponentAccessor other = concept("other");
        final IConceptDefinitionComponentAccessor root = conceptWithChildren("root", child, other);

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.DESCENDENTLEAF, "concept", "root"), codeSystem(root));

        assertEquals(2, result.size());
        assertTrue(result.contains(other));
        assertTrue(result.contains(grandChild));
        assertFalse(result.contains(child));
        assertFalse(result.contains(root));
    }

    @Test
    public void testDescendentLeafFilterWithWrongPropertyThrows() throws Exception {
        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL,
                    mockFilter(FilterOperator.DESCENDENTLEAF, "code", "root"),
                    codeSystem(concept("root")));
            fail("Expected a GeneratorException for a wrong filter property");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("only allowed for property 'concept'"));
        }
    }

    // ------------------------------------------------------------------
    // exists filter
    // ------------------------------------------------------------------

    @Test
    public void testExistsFilterWithTrue() throws Exception {
        final IConceptDefinitionComponentAccessor withStatus =
                concept("a", property("status", PrimitiveDatatype.STRING, "active"));
        final IConceptDefinitionComponentAccessor withoutStatus =
                concept("b", property("other", PrimitiveDatatype.STRING, "x"));

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.EXISTS, "status", "true"), codeSystem(withStatus, withoutStatus));

        assertEquals(1, result.size());
        assertTrue(result.contains(withStatus));
        assertFalse(result.contains(withoutStatus));
    }

    @Test
    public void testExistsFilterWithFalseIgnoringCase() throws Exception {
        final IConceptDefinitionComponentAccessor withStatus =
                concept("a", property("status", PrimitiveDatatype.STRING, "active"));
        final IConceptDefinitionComponentAccessor withoutStatus =
                concept("b", property("other", PrimitiveDatatype.STRING, "x"));

        final ImmutableList<IConceptDefinitionComponentAccessor> result = calculator.getMatchingConcepts(
                VALUE_SET_URL, mockFilter(FilterOperator.EXISTS, "status", "FALSE"), codeSystem(withStatus, withoutStatus));

        assertEquals(1, result.size());
        assertTrue(result.contains(withoutStatus));
        assertFalse(result.contains(withStatus));
    }

    @Test
    public void testExistsFilterWithInvalidValueThrows() throws Exception {
        try {
            calculator.getMatchingConcepts(
                    VALUE_SET_URL,
                    mockFilter(FilterOperator.EXISTS, "status", "maybe"),
                    codeSystem(concept("a", property("status", PrimitiveDatatype.STRING, "active"))));
            fail("Expected a GeneratorException for an invalid exists value");
        } catch (final GeneratorException e) {
            assertTrue(
                    String.valueOf(e.getMessage()),
                    e.getMessage().contains("must be 'true' or 'false'"));
        }
    }
}
