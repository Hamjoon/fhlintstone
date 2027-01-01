package de.fhlintstone.generator.valueset;
import de.fhlintstone.accessors.model.ITypeAccessor;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.FilterOperator;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class FilterCalculatorTest {

    /* ----------------------------------------------------------------------
     * Simple concrete implementations of the library interfaces.
     * ---------------------------------------------------------------------- */

    /** Minimal implementation of {@link IPrimitiveTypeAccessor}. */
    private static class SimplePrimitiveType implements IPrimitiveTypeAccessor {
        private final PrimitiveDatatype type;
        private final String value;

        SimplePrimitiveType(PrimitiveDatatype type, String value) {
            this.type = type;
            this.value = value;
        }

        @Override
        public boolean isType(PrimitiveDatatype type) {
            return this.type == type;
        }

        @Override
        public Optional<StringifiedValue> getStringifiedValue() {
            // The real library provides a concrete StringifiedValue – we assume a
            // public constructor that takes the raw string.
            return Optional.of(new StringifiedValue(value));
        }

        // The remaining methods belong to ITypeAccessor – they are not used by the
        // code under test, therefore we provide dummy implementations.
        @Override public Object getValue() { return value; }
        @Override public String getId() { return null; }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Minimal implementation of {@link IConceptPropertyComponentAccessor}. */
    private static class SimpleConceptProperty implements IConceptPropertyComponentAccessor {
        private final String code;
        private final IPrimitiveTypeAccessor value;

        SimpleConceptProperty(String code, IPrimitiveTypeAccessor value) {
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

        // IBackboneElementAccessor methods – not needed for the tests.
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Minimal implementation of {@link IConceptDefinitionComponentAccessor}. */
    private static class SimpleConceptDefinition implements IConceptDefinitionComponentAccessor {
        private final String code;
        private final List<IConceptPropertyComponentAccessor> properties;
        private final List<IConceptDefinitionComponentAccessor> children = new ArrayList<>();

        SimpleConceptDefinition(String code, IConceptPropertyComponentAccessor... props) {
            this.code = code;
            this.properties = Arrays.asList(props);
        }

        SimpleConceptDefinition addChild(SimpleConceptDefinition child) {
            this.children.add(child);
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

        // IBackboneElementAccessor methods – not needed for the tests.
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Minimal implementation of {@link ICodeSystemAccessor}. */
    private static class SimpleCodeSystem implements ICodeSystemAccessor {
        private final List<IConceptDefinitionComponentAccessor> concepts;

        SimpleCodeSystem(IConceptDefinitionComponentAccessor... concepts) {
            this.concepts = Arrays.asList(concepts);
        }

        @Override public Optional<String> getName() { return Optional.empty(); }
        @Override public Optional<String> getUrl() { return Optional.empty(); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getConcept() {
            return ImmutableList.copyOf(concepts);
        }

        // IMetadataResourceAccessor methods – not needed for the tests.
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Minimal implementation of {@link IConceptSetFilterComponentAccessor}. */
    private static class SimpleFilterAccessor implements IConceptSetFilterComponentAccessor {
        private final FilterOperator op;
        private final String property;
        private final String value;

        SimpleFilterAccessor(FilterOperator op, String property, String value) {
            this.op = op;
            this.property = property;
            this.value = value;
        }

        @Override public Optional<FilterOperator> getOp() { return Optional.ofNullable(op); }
        @Override public Optional<String> getProperty() { return Optional.ofNullable(property); }
        @Override public Optional<String> getValue() { return Optional.ofNullable(value); }

        // IBackboneElementAccessor methods – not needed for the tests.
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /* ----------------------------------------------------------------------
     * Helper methods to build a tiny hierarchy used by many tests.
     * ---------------------------------------------------------------------- */

    /**
     * Builds the following hierarchy (flat for most tests):
     *
     * <pre>
     *    A
     *   / \
     *  B   C
     *       \
     *        D (leaf)
     * </pre>
     *
     * Each concept carries a single property "prop" with a string value equal
     * to its code (e.g. concept A has property prop = "A").
     */
    private static SimpleConceptDefinition buildHierarchy() {
        SimpleConceptDefinition d = new SimpleConceptDefinition("D",
                new SimpleConceptProperty("prop", new SimplePrimitiveType(PrimitiveDatatype.STRING, "D")));
        SimpleConceptDefinition c = new SimpleConceptDefinition("C",
                new SimpleConceptProperty("prop", new SimplePrimitiveType(PrimitiveDatatype.STRING, "C")))
                .addChild(d);
        SimpleConceptDefinition b = new SimpleConceptDefinition("B",
                new SimpleConceptProperty("prop", new SimplePrimitiveType(PrimitiveDatatype.STRING, "B")));
        SimpleConceptDefinition a = new SimpleConceptDefinition("A",
                new SimpleConceptProperty("prop", new SimplePrimitiveType(PrimitiveDatatype.STRING, "A")))
                .addChild(b)
                .addChild(c);
        return a;
    }

    /* ----------------------------------------------------------------------
     * Test cases
     * ---------------------------------------------------------------------- */

    @Test
    public void testCalculateEqualFilterMatchesProperty() throws Exception {
        // Arrange
        SimpleConceptDefinition concept = new SimpleConceptDefinition("X",
                new SimpleConceptProperty("myProp", new SimplePrimitiveType(PrimitiveDatatype.STRING, "match")));
        SimpleCodeSystem cs = new SimpleCodeSystem(concept);
        FilterCalculator calc = new FilterCalculator();

        SimpleFilterAccessor filter = new SimpleFilterAccessor(
                FilterOperator.EQUAL, "myProp", "match");

        // Act
        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("http://vs", filter, cs);

        // Assert
        assertEquals(1, result.size());
        assertEquals("X", result.get(0).getCode().orElse(null));
    }

    @Test(expected = GeneratorException.class)
    public void testCalculateEqualFilterDesignationsNotSupported() throws Exception {
        SimpleConceptDefinition concept = new SimpleConceptDefinition("Z");
        SimpleCodeSystem cs = new SimpleCodeSystem(concept);
        FilterCalculator calc = new FilterCalculator();

        SimpleFilterAccessor filter = new SimpleFilterAccessor(
                FilterOperator.EQUAL, "designation", "anything");

        // Should throw because designation filtering is not implemented.
        calc.getMatchingConcepts("http://vs", filter, cs);
    }

    @Test
    public void testCalculateIsAFilterIncludesChildren() throws Exception {
        SimpleConceptDefinition root = buildHierarchy(); // A with children B and C (C has D)
        SimpleCodeSystem cs = new SimpleCodeSystem(root);
        FilterCalculator calc = new FilterCalculator();

        SimpleFilterAccessor filter = new SimpleFilterAccessor(
                FilterOperator.ISA, "concept", "C");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        // C and its transitive child D should be returned.
        Set<String> codes = new HashSet<>();
        for (IConceptDefinitionComponentAccessor c : result) {
            codes.add(c.getCode().orElse(""));
        }
        assertTrue(codes.containsAll(Arrays.asList("C", "D")));
        assertEquals(2, codes.size());
    }

    @Test
    public void testCalculateDescendentOfFilterOnlyChildren() throws Exception {
        SimpleConceptDefinition root = buildHierarchy(); // A -> B, C -> D
        SimpleCodeSystem cs = new SimpleCodeSystem(root);
        FilterCalculator calc = new FilterCalculator();

        SimpleFilterAccessor filter = new SimpleFilterAccessor(
                FilterOperator.DESCENDENTOF, "concept", "C");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        // Only D (descendant of C) should be returned.
        assertEquals(1, result.size());
        assertEquals("D", result.get(0).getCode().orElse(null));
    }

    @Test
    public void testCalculateIsNotAFilterExcludesConceptAndChildren() throws Exception {
        SimpleConceptDefinition root = buildHierarchy(); // A -> B, C -> D
        SimpleCodeSystem cs = new SimpleCodeSystem(root);
        FilterCalculator calc = new FilterCalculator();

        SimpleFilterAccessor filter = new SimpleFilterAccessor(
                FilterOperator.ISNOTA, "concept", "C");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        // Should contain A and B only (C and D removed)
        Set<String> codes = new HashSet<>();
        for (IConceptDefinitionComponentAccessor c : result) {
            codes.add(c.getCode().orElse(""));
        }
        assertTrue(codes.containsAll(Arrays.asList("A", "B")));
        assertFalse(codes.contains("C"));
        assertFalse(codes.contains("D"));
        assertEquals(2, codes.size());
    }

    @Test(expected = GeneratorException.class)
    public void testCalculateRegexFilterInvalidPatternThrows() throws Exception {
        SimpleConceptDefinition concept = new SimpleConceptDefinition("X");
        SimpleCodeSystem cs = new SimpleCodeSystem(concept);
        FilterCalculator calc = new FilterCalculator();

        SimpleFilterAccessor filter = new SimpleFilterAccessor(
                FilterOperator.REGEX, "code", "*invalid[");

        calc.getMatchingConcepts("vs", filter, cs);
    }

    @Test
    public void testCalculateRegexFilterMatchesCode() throws Exception {
        SimpleConceptDefinition concept1 = new SimpleConceptDefinition("ABCD");
        SimpleConceptDefinition concept2 = new SimpleConceptDefinition("XYZ");
        SimpleCodeSystem cs = new SimpleCodeSystem(concept1, concept2);
        FilterCalculator calc = new FilterCalculator();

        SimpleFilterAccessor filter = new SimpleFilterAccessor(
                FilterOperator.REGEX, "code", "A.*");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        assertEquals(1, result.size());
        assertEquals("ABCD", result.get(0).getCode().orElse(null));
    }

    @Test
    public void testCalculateInFilterMatchesValues() throws Exception {
        SimpleConceptDefinition a = new SimpleConceptDefinition("A",
                new SimpleConceptProperty("prop", new SimplePrimitiveType(PrimitiveDatatype.STRING, "alpha")));
        SimpleConceptDefinition b = new SimpleConceptDefinition("B",
                new SimpleConceptProperty("prop", new SimplePrimitiveType(PrimitiveDatatype.STRING, "beta")));
        SimpleConceptDefinition c = new SimpleConceptDefinition("C",
                new SimpleConceptProperty("prop", new SimplePrimitiveType(PrimitiveDatatype.STRING, "gamma")));

        SimpleCodeSystem cs = new SimpleCodeSystem(a, b, c);
        FilterCalculator calc = new FilterCalculator();

        SimpleFilterAccessor filter = new SimpleFilterAccessor(
                FilterOperator.IN, "prop", "alpha, gamma");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        Set<String> codes = new HashSet<>();
        for (IConceptDefinitionComponentAccessor cdef : result) {
            codes.add(cdef.getCode().orElse(""));
        }
        assertTrue(codes.containsAll(Arrays.asList("A", "C")));
        assertEquals(2, codes.size());
    }

    @Test
    public void testCalculateNotInFilterExcludesMatchingValues() throws Exception {
        SimpleConceptDefinition a = new SimpleConceptDefinition("A",
                new SimpleConceptProperty("prop", new SimplePrimitiveType(PrimitiveDatatype.STRING, "alpha")));
        SimpleConceptDefinition b = new SimpleConceptDefinition("B",
                new SimpleConceptProperty("prop", new SimplePrimitiveType(PrimitiveDatatype.STRING, "beta")));
        SimpleConceptDefinition c = new SimpleConceptDefinition("C",
                new SimpleConceptProperty("prop", new SimplePrimitiveType(PrimitiveDatatype.STRING, "gamma")));

        SimpleCodeSystem cs = new SimpleCodeSystem(a, b, c);
        FilterCalculator calc = new FilterCalculator();

        SimpleFilterAccessor filter = new SimpleFilterAccessor(
                FilterOperator.NOTIN, "prop", "beta");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        Set<String> codes = new HashSet<>();
        for (IConceptDefinitionComponentAccessor cdef : result) {
            codes.add(cdef.getCode().orElse(""));
        }
        assertTrue(codes.containsAll(Arrays.asList("A", "C")));
        assertFalse(codes.contains("B"));
        assertEquals(2, codes.size());
    }

    @Test
    public void testCalculateGeneralizesFilterReturnsParents() throws Exception {
        SimpleConceptDefinition root = buildHierarchy(); // A -> B, C -> D
        SimpleCodeSystem cs = new SimpleCodeSystem(root);
        FilterCalculator calc = new FilterCalculator();

        SimpleFilterAccessor filter = new SimpleFilterAccessor(
                FilterOperator.GENERALIZES, "concept", "D");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        // D, its direct parent C, and the top‑level parent A should be present.
        Set<String> codes = new HashSet<>();
        for (IConceptDefinitionComponentAccessor cdef : result) {
            codes.add(cdef.getCode().orElse(""));
        }
        assertTrue(codes.containsAll(Arrays.asList("D", "C", "A")));
        assertEquals(3, codes.size());
    }

    @Test
    public void testCalculateChildOfFilterReturnsDirectChildren() throws Exception {
        SimpleConceptDefinition root = buildHierarchy(); // A -> B, C
        SimpleCodeSystem cs = new SimpleCodeSystem(root);
        FilterCalculator calc = new FilterCalculator();

        SimpleFilterAccessor filter = new SimpleFilterAccessor(
                FilterOperator.CHILDOF, "concept", "A");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        // Direct children of A are B and C.
        Set<String> codes = new HashSet<>();
        for (IConceptDefinitionComponentAccessor cdef : result) {
            codes.add(cdef.getCode().orElse(""));
        }
        assertTrue(codes.containsAll(Arrays.asList("B", "C")));
        assertEquals(2, codes.size());
    }

    @Test
    public void testCalculateDescendentLeafFilterReturnsLeafChildrenOnly() throws Exception {
        SimpleConceptDefinition root = buildHierarchy(); // A -> B, C -> D
        SimpleCodeSystem cs = new SimpleCodeSystem(root);
        FilterCalculator calc = new FilterCalculator();

        SimpleFilterAccessor filter = new SimpleFilterAccessor(
                FilterOperator.DESCENDENTLEAF, "concept", "A");

        ImmutableList<IConceptDefinitionComponentAccessor> result =
                calc.getMatchingConcepts("vs", filter, cs);

        // Leaf descendants of A are B and D.
        Set<String> codes = new HashSet<>();
        for (IConceptDefinitionComponentAccessor cdef : result) {
            codes.add(cdef.getCode().orElse(""));
        }
        assertTrue(codes.containsAll(Arrays.asList("B", "D")));
        assertEquals(2, codes.size());
    }

    @Test
    public void testCalculateExistsFilterTrueAndFalse() throws Exception {
        SimpleConceptDefinition hasProp = new SimpleConceptDefinition("X",
                new SimpleConceptProperty("myProp", new SimplePrimitiveType(PrimitiveDatatype.STRING, "val")));
        SimpleConceptDefinition noProp = new SimpleConceptDefinition("Y");
        SimpleCodeSystem cs = new SimpleCodeSystem(hasProp, noProp);
        FilterCalculator calc = new FilterCalculator();

        // Exists = true – only X should be returned.
        SimpleFilterAccessor filterTrue = new SimpleFilterAccessor(
                FilterOperator.EXISTS, "myProp", "true");
        ImmutableList<IConceptDefinitionComponentAccessor> resultTrue =
                calc.getMatchingConcepts("vs", filterTrue, cs);
        assertEquals(1, resultTrue.size());
        assertEquals("X", resultTrue.get(0).getCode().orElse(null));

        // Exists = false – only Y should be returned.
        SimpleFilterAccessor filterFalse = new SimpleFilterAccessor(
                FilterOperator.EXISTS, "myProp", "false");
        ImmutableList<IConceptDefinitionComponentAccessor> resultFalse =
                calc.getMatchingConcepts("vs", filterFalse, cs);
        assertEquals(1, resultFalse.size());
        assertEquals("Y", resultFalse.get(0).getCode().orElse(null));
    }

    @Test(expected = GeneratorException.class)
    public void testCheckFilterPropertyIsOnlyConceptInvalidPropertyThrows() throws Exception {
        SimpleConceptDefinition root = buildHierarchy();
        SimpleCodeSystem cs = new SimpleCodeSystem(root);
        FilterCalculator calc = new FilterCalculator();

        // Use an invalid property for an ISA filter – should trigger the private
        // validation and result in GeneratorException.
        SimpleFilterAccessor filter = new SimpleFilterAccessor(
                FilterOperator.ISA, "invalidProperty", "A");

        calc.getMatchingConcepts("vs", filter, cs);
    }

    @Test(expected = GeneratorException.class)
    public void testGetMatchingConceptsMissingFilterPartsThrows() throws Exception {
        SimpleConceptDefinition concept = new SimpleConceptDefinition("Z");
        SimpleCodeSystem cs = new SimpleCodeSystem(concept);
        FilterCalculator calc = new FilterCalculator();

        // Missing value (empty Optional) – should cause validation failure.
        IConceptSetFilterComponentAccessor filter = new IConceptSetFilterComponentAccessor() {
            @Override public Optional<FilterOperator> getOp() { return Optional.of(FilterOperator.EQUAL); }
            @Override public Optional<String> getProperty() { return Optional.of("prop"); }
            @Override public Optional<String> getValue() { return Optional.empty(); }
            @Override public Optional<String> getId() { return Optional.empty(); }
            @Override public Optional<String> getExtension() { return Optional.empty(); }
        };

        calc.getMatchingConcepts("vs", filter, cs);
    }
}
