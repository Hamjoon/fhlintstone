package de.fhlintstone.generator.valueset;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FilterCalculator}.
 *
 * <p>All required accessor interfaces are implemented as lightweight concrete
 * classes inside the test file – no mocking frameworks are used, respecting the
 * requirement to construct real objects.</p>
 */
public class FilterCalculatorTest {

    /* ----------------------------------------------------------------------
     * Helper concrete implementations for the accessor interfaces
     * ---------------------------------------------------------------------- */

    /** Simple implementation of {@link IPrimitiveTypeAccessor}. */
    private static class SimplePrimitive implements IPrimitiveTypeAccessor {
        private final PrimitiveDatatype datatype;
        private final String value; // the raw string representation

        SimplePrimitive(PrimitiveDatatype datatype, String value) {
            this.datatype = datatype;
            this.value = value;
        }

        @Override
        public boolean isType(PrimitiveDatatype type) {
            return this.datatype == type;
        }

        @Override
        public Optional<StringifiedValue> getStringifiedValue() {
            return Optional.of(new StringifiedValue(value));
        }

        // ----- methods from super‑interfaces (no‑op for the test) -----
        @Override public IBackboneElementAccessor getBackboneElement() { return null; }
    }

    /** Simple implementation of {@link IConceptPropertyComponentAccessor}. */
    private static class SimpleProperty implements IConceptPropertyComponentAccessor {
        private final String code;                     // property name
        private final IPrimitiveTypeAccessor value;    // primitive value (may be null)

        SimpleProperty(String code, IPrimitiveTypeAccessor value) {
            this.code = code;
            this.value = value;
        }

        @Override
        public Optional<String> getCode() {
            return Optional.ofNullable(code);
        }

        @Override
        public Optional<ITypeAccessor> getValue() {
            return Optional.ofNullable(value);
        }

        // ----- methods from super‑interfaces (no‑op for the test) -----
        @Override public IBackboneElementAccessor getBackboneElement() { return null; }
    }

    /** Simple implementation of {@link IConceptDefinitionComponentAccessor}. */
    private static class SimpleConcept implements IConceptDefinitionComponentAccessor {
        private final String code;
        private final List<IConceptPropertyComponentAccessor> properties = new ArrayList<>();
        private final List<IConceptDefinitionComponentAccessor> children = new ArrayList<>();

        SimpleConcept(String code) {
            this.code = code;
        }

        SimpleConcept addProperty(IConceptPropertyComponentAccessor prop) {
            properties.add(prop);
            return this;
        }

        SimpleConcept addChild(SimpleConcept child) {
            children.add(child);
            return this;
        }

        @Override
        public Optional<String> getCode() {
            return Optional.ofNullable(code);
        }

        @Override
        public Optional<String> getDisplay() {
            return Optional.empty();
        }

        @Override
        public ImmutableList<IConceptPropertyComponentAccessor> getProperty() {
            return ImmutableList.copyOf(properties);
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() {
            return ImmutableList.copyOf(children);
        }

        // ----- methods from super‑interfaces (no‑op for the test) -----
        @Override public IBackboneElementAccessor getBackboneElement() { return null; }
    }

    /** Simple implementation of {@link ICodeSystemAccessor}. */
    private static class SimpleCodeSystem implements ICodeSystemAccessor {
        private final ImmutableList<IConceptDefinitionComponentAccessor> concepts;

        SimpleCodeSystem(ImmutableList<IConceptDefinitionComponentAccessor> concepts) {
            this.concepts = concepts;
        }

        @Override public Optional<String> getName() { return Optional.empty(); }
        @Override public Optional<String> getUrl() { return Optional.empty(); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getConcept() { return concepts; }

        // ----- methods from super‑interfaces (no‑op for the test) -----
        @Override public IBackboneElementAccessor getBackboneElement() { return null; }
        @Override public IMetadataResourceAccessor getMetadataResource() { return null; }
    }

    /** Simple implementation of {@link IConceptSetFilterComponentAccessor}. */
    private static class SimpleFilter implements IConceptSetFilterComponentAccessor {
        private final FilterOperator op;
        private final String property;
        private final String value;

        SimpleFilter(FilterOperator op, String property, String value) {
            this.op = op;
            this.property = property;
            this.value = value;
        }

        @Override public Optional<FilterOperator> getOp() { return Optional.ofNullable(op); }
        @Override public Optional<String> getProperty() { return Optional.ofNullable(property); }
        @Override public Optional<String> getValue() { return Optional.ofNullable(value); }

        // ----- methods from super‑interfaces (no‑op for the test) -----
        @Override public IBackboneElementAccessor getBackboneElement() { return null; }
    }

    /* ----------------------------------------------------------------------
     * Factory helpers used by many tests
     * ---------------------------------------------------------------------- */

    private static FilterCalculator newCalculator() {
        return new FilterCalculator();
    }

    private static ImmutableList<IConceptDefinitionComponentAccessor> conceptList(IConceptDefinitionComponentAccessor... concepts) {
        return ImmutableList.copyOf(concepts);
    }

    /* ----------------------------------------------------------------------
     * 1. Tests for getMatchingConcepts – happy paths for each operator
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualFilterMatchesStringProperty() throws Exception {
        // concept with a string property "color" = "red"
        SimpleConcept concept = new SimpleConcept("c1")
                .addProperty(new SimpleProperty("color",
                        new SimplePrimitive(PrimitiveDatatype.STRING, "red")));

        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(concept));

        SimpleFilter filter = new SimpleFilter(FilterOperator.EQUAL, "color", "red");

        FilterCalculator calc = newCalculator();
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs://test", filter, cs);

        assertEquals(1, result.size());
        assertEquals("c1", result.get(0).getCode().orElse(null));
    }

    @Test
    public void testIsAFilterReturnsConceptAndChildren() throws Exception {
        SimpleConcept child = new SimpleConcept("child");
        SimpleConcept parent = new SimpleConcept("parent").addChild(child);
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(parent, child));

        SimpleFilter filter = new SimpleFilter(FilterOperator.ISA, "concept", "parent");

        FilterCalculator calc = newCalculator();
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs://test", filter, cs);

        // parent + its transitive child
        assertThat(result.size(), org.hamcrest.Matchers.is(2));
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("parent")));
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("child")));
    }

    @Test
    public void testDescendentOfFilterReturnsOnlyChildren() throws Exception {
        SimpleConcept leaf = new SimpleConcept("leaf");
        SimpleConcept child = new SimpleConcept("child").addChild(leaf);
        SimpleConcept parent = new SimpleConcept("parent").addChild(child);
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(parent, child, leaf));

        SimpleFilter filter = new SimpleFilter(FilterOperator.DESCENDENTOF, "concept", "parent");

        FilterCalculator calc = newCalculator();
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs://test", filter, cs);

        // only transitive children (child + leaf)
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("child")));
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("leaf")));
    }

    @Test
    public void testIsNotAFilterExcludesConceptAndChildren() throws Exception {
        SimpleConcept leaf = new SimpleConcept("leaf");
        SimpleConcept child = new SimpleConcept("child").addChild(leaf);
        SimpleConcept other = new SimpleConcept("other");
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(parentConcept("parent", child, leaf), other));

        SimpleFilter filter = new SimpleFilter(FilterOperator.ISNOTA, "concept", "parent");

        FilterCalculator calc = newCalculator();
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs://test", filter, cs);

        // only "other" should survive
        assertEquals(1, result.size());
        assertEquals("other", result.get(0).getCode().orElse(null));
    }

    @Test
    public void testRegexFilterOnCodeMatches() throws Exception {
        SimpleConcept a = new SimpleConcept("apple");
        SimpleConcept b = new SimpleConcept("banana");
        SimpleConcept c = new SimpleConcept("apricot");
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(a, b, c));

        SimpleFilter filter = new SimpleFilter(FilterOperator.REGEX, "code", "^ap.*");

        FilterCalculator calc = newCalculator();
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs://test", filter, cs);

        // apple and apricot match
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(con -> con.getCode().orElse("").equals("apple")));
        assertTrue(result.stream().anyMatch(con -> con.getCode().orElse("").equals("apricot")));
    }

    @Test
    public void testInFilterMatchesMultipleValues() throws Exception {
        SimpleConcept c1 = new SimpleConcept("c1")
                .addProperty(new SimpleProperty("status", new SimplePrimitive(PrimitiveDatatype.STRING, "active")));
        SimpleConcept c2 = new SimpleConcept("c2")
                .addProperty(new SimpleProperty("status", new SimplePrimitive(PrimitiveDatatype.STRING, "inactive")));
        SimpleConcept c3 = new SimpleConcept("c3")
                .addProperty(new SimpleProperty("status", new SimplePrimitive(PrimitiveDatatype.STRING, "active")));

        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(c1, c2, c3));

        SimpleFilter filter = new SimpleFilter(FilterOperator.IN, "status", "active , inactive");

        FilterCalculator calc = newCalculator();
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs://test", filter, cs);

        // all three concepts have a status that appears in the list
        assertEquals(3, result.size());
    }

    @Test
    public void testNotInFilterExcludesListedValues() throws Exception {
        SimpleConcept c1 = new SimpleConcept("c1")
                .addProperty(new SimpleProperty("type", new SimplePrimitive(PrimitiveDatatype.STRING, "A")));
        SimpleConcept c2 = new SimpleConcept("c2")
                .addProperty(new SimpleProperty("type", new SimplePrimitive(PrimitiveDatatype.STRING, "B")));
        SimpleConcept c3 = new SimpleConcept("c3")
                .addProperty(new SimpleProperty("type", new SimplePrimitive(PrimitiveDatatype.STRING, "C")));

        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(c1, c2, c3));

        SimpleFilter filter = new SimpleFilter(FilterOperator.NOTIN, "type", "B , C");

        FilterCalculator calc = newCalculator();
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs://test", filter, cs);

        // only c1 should survive
        assertEquals(1, result.size());
        assertEquals("c1", result.get(0).getCode().orElse(null));
    }

    @Test
    public void testGeneralizesFilterReturnsParents() throws Exception {
        // Build a tiny hierarchy: grandparent -> parent -> child
        SimpleConcept child = new SimpleConcept("child");
        SimpleConcept parent = new SimpleConcept("parent").addChild(child);
        SimpleConcept grandparent = new SimpleConcept("grandparent").addChild(parent);
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(grandparent, parent, child));

        SimpleFilter filter = new SimpleFilter(FilterOperator.GENERALIZES, "concept", "child");

        FilterCalculator calc = newCalculator();
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs://test", filter, cs);

        // child + its two ancestors
        assertEquals(3, result.size());
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("child")));
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("parent")));
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("grandparent")));
    }

    @Test
    public void testChildOfFilterReturnsDirectChildren() throws Exception {
        SimpleConcept child1 = new SimpleConcept("c1");
        SimpleConcept child2 = new SimpleConcept("c2");
        SimpleConcept parent = new SimpleConcept("parent")
                .addChild(child1)
                .addChild(child2);
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(parent, child1, child2));

        SimpleFilter filter = new SimpleFilter(FilterOperator.CHILDOF, "concept", "parent");

        FilterCalculator calc = newCalculator();
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs://test", filter, cs);

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("c1")));
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("c2")));
    }

    @Test
    public void testDescendentLeafFilterReturnsLeafChildren() throws Exception {
        SimpleConcept leafA = new SimpleConcept("leafA");
        SimpleConcept leafB = new SimpleConcept("leafB");
        SimpleConcept intermediate = new SimpleConcept("inter").addChild(leafA);
        SimpleConcept parent = new SimpleConcept("parent")
                .addChild(intermediate)
                .addChild(leafB);
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(parent, intermediate, leafA, leafB));

        SimpleFilter filter = new SimpleFilter(FilterOperator.DESCENDENTLEAF, "concept", "parent");

        FilterCalculator calc = newCalculator();
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs://test", filter, cs);

        // leafA and leafB are leaf children of "parent"
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("leafA")));
        assertTrue(result.stream().anyMatch(c -> c.getCode().orElse("").equals("leafB")));
    }

    @Test
    public void testExistsFilterTrueMatchesWhenPropertyPresent() throws Exception {
        SimpleConcept c1 = new SimpleConcept("c1")
                .addProperty(new SimpleProperty("category", new SimplePrimitive(PrimitiveDatatype.STRING, "X")));
        SimpleConcept c2 = new SimpleConcept("c2"); // no property
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(c1, c2));

        SimpleFilter filter = new SimpleFilter(FilterOperator.EXISTS, "category", "true");

        FilterCalculator calc = newCalculator();
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs://test", filter, cs);

        assertEquals(1, result.size());
        assertEquals("c1", result.get(0).getCode().orElse(null));
    }

    @Test
    public void testExistsFilterFalseMatchesWhenPropertyAbsent() throws Exception {
        SimpleConcept c1 = new SimpleConcept("c1")
                .addProperty(new SimpleProperty("category", new SimplePrimitive(PrimitiveDatatype.STRING, "X")));
        SimpleConcept c2 = new SimpleConcept("c2"); // no property
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(c1, c2));

        SimpleFilter filter = new SimpleFilter(FilterOperator.EXISTS, "category", "false");

        FilterCalculator calc = newCalculator();
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs://test", filter, cs);

        assertEquals(1, result.size());
        assertEquals("c2", result.get(0).getCode().orElse(null));
    }

    /* ----------------------------------------------------------------------
     * 2. Edge‑case & exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = GeneratorException.class)
    public void testGetMatchingConceptsThrowsWhenFilterMissingFields() throws Exception {
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList());
        // filter with missing property (null)
        SimpleFilter filter = new SimpleFilter(FilterOperator.EQUAL, null, "value");
        newCalculator().getMatchingConcepts("vs://test", filter, cs);
    }

    @Test(expected = GeneratorException.class)
    public void testEqualFilterThrowsOnDesignationProperty() throws Exception {
        SimpleConcept concept = new SimpleConcept("c");
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(concept));
        SimpleFilter filter = new SimpleFilter(FilterOperator.EQUAL, "designation", "any");
        newCalculator().getMatchingConcepts("vs://test", filter, cs);
    }

    @Test(expected = GeneratorException.class)
    public void testRegexFilterThrowsOnInvalidPattern() throws Exception {
        SimpleConcept concept = new SimpleConcept("c");
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(concept));
        SimpleFilter filter = new SimpleFilter(FilterOperator.REGEX, "code", "[unclosed");
        newCalculator().getMatchingConcepts("vs://test", filter, cs);
    }

    @Test(expected = GeneratorException.class)
    public void testCheckFilterPropertyIsOnlyConceptThrowsWhenWrongProperty() throws Exception {
        // Directly invoke the private method via reflection to test its guard.
        // (Alternative: trigger through a public filter that uses the guard.)
        SimpleConcept concept = new SimpleConcept("c");
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(concept));
        SimpleFilter filter = new SimpleFilter(FilterOperator.ISA, "code", "c");
        newCalculator().getMatchingConcepts("vs://test", filter, cs);
    }

    @Test(expected = GeneratorException.class)
    public void testPropertyEqualityThrowsOnUnsupportedDatatype() throws Exception {
        // Integer type with a search‑semantic prefix (e.g., "gt") – not supported yet.
        SimpleConcept concept = new SimpleConcept("c")
                .addProperty(new SimpleProperty("age",
                        new SimplePrimitive(PrimitiveDatatype.INTEGER, "gt5")));
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(concept));
        SimpleFilter filter = new SimpleFilter(FilterOperator.EQUAL, "age", "gt5");
        newCalculator().getMatchingConcepts("vs://test", filter, cs);
    }

    @Test(expected = GeneratorException.class)
    public void testNonPrimitivePropertyThrows() throws Exception {
        // Simulate a non‑primitive value by returning null from getValue()
        IConceptPropertyComponentAccessor nonPrimitive = new IConceptPropertyComponentAccessor() {
            @Override public Optional<String> getCode() { return Optional.of("prop"); }
            @Override public Optional<ITypeAccessor> getValue() { return Optional.empty(); }
            @Override public IBackboneElementAccessor getBackboneElement() { return null; }
        };
        SimpleConcept concept = new SimpleConcept("c")
                .addProperty(nonPrimitive);
        SimpleCodeSystem cs = new SimpleCodeSystem(conceptList(concept));
        SimpleFilter filter = new SimpleFilter(FilterOperator.EQUAL, "prop", "any");
        newCalculator().getMatchingConcepts("vs://test", filter, cs);
    }

    /* ----------------------------------------------------------------------
     * Helper method used in a few tests
     * ---------------------------------------------------------------------- */
    private static SimpleConcept parentConcept(String code, SimpleConcept... children) {
        SimpleConcept parent = new SimpleConcept(code);
        for (SimpleConcept child : children) {
            parent.addChild(child);
        }
        return parent;
    }
}
